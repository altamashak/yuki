package com.example.voiceroom

import android.content.Context
import com.example.data.VoiceRoomRepository
import com.example.model.*
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PendingRoomJoin(
    val targetRoom: VoiceRoom,
    val passwordProof: String = ""
)

class VoiceRoomSessionManager(
    private val appContext: Context,
    private val repository: VoiceRoomRepository,
    private val audioEngine: VoiceRoomAudioEngine
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _activeSession = MutableStateFlow<ActiveVoiceRoomSession?>(null)
    val activeSession: StateFlow<ActiveVoiceRoomSession?> = _activeSession.asStateFlow()

    private val _seats = MutableStateFlow<List<VoiceRoomSeat>>((0..7).map { VoiceRoomSeat(id = it.toString(), seatIndex = it) })
    val seats: StateFlow<List<VoiceRoomSeat>> = _seats.asStateFlow()

    private val _members = MutableStateFlow<List<VoiceRoomMember>>(emptyList())
    val members: StateFlow<List<VoiceRoomMember>> = _members.asStateFlow()

    private val _messages = MutableStateFlow<List<VoiceRoomMessage>>(emptyList())
    val messages: StateFlow<List<VoiceRoomMessage>> = _messages.asStateFlow()

    private val _uiNotice = MutableStateFlow<String?>(null)
    val uiNotice: StateFlow<String?> = _uiNotice.asStateFlow()

    private val _pendingRoomSwitch = MutableStateFlow<PendingRoomJoin?>(null)
    val pendingRoomSwitch: StateFlow<PendingRoomJoin?> = _pendingRoomSwitch.asStateFlow()

    private val _pendingPasswordRoom = MutableStateFlow<VoiceRoom?>(null)
    val pendingPasswordRoom: StateFlow<VoiceRoom?> = _pendingPasswordRoom.asStateFlow()

    private var currentUserSnapshot: User? = null
    private var roomJob: Job? = null
    private var seatsJob: Job? = null
    private var membersJob: Job? = null
    private var messagesJob: Job? = null
    private var banJob: Job? = null
    private var heartbeatJob: Job? = null
    private var audioStateSyncJob: Job? = null

    private var savedMiniXFraction = 0.94f
    private var savedMiniYFraction = 0.72f

    fun clearNotice() {
        _uiNotice.value = null
    }

    fun requestPasswordForRoom(room: VoiceRoom) {
        _pendingPasswordRoom.value = room
    }

    fun dismissPasswordPrompt() {
        _pendingPasswordRoom.value = null
    }

    fun dismissPendingSwitch() {
        _pendingRoomSwitch.value = null
    }

    suspend fun enterRoom(
        room: VoiceRoom,
        user: User,
        passwordProof: String = ""
    ): Result<Unit> {
        val current = _activeSession.value
        if (current != null) {
            if (current.roomId == room.id) {
                expandRoom()
                return Result.success(Unit)
            }
            _pendingRoomSwitch.value = PendingRoomJoin(room, passwordProof)
            return Result.success(Unit)
        }
        return joinInternal(room, user, passwordProof)
    }

    fun confirmSwitchRoom(user: User) {
        val pending = _pendingRoomSwitch.value ?: return
        _pendingRoomSwitch.value = null
        scope.launch {
            leaveActiveRoomSuspend()
            val result = joinInternal(pending.targetRoom, user, pending.passwordProof)
            if (result.isFailure) {
                _uiNotice.value = result.exceptionOrNull()?.message ?: "Could not switch rooms."
            }
        }
    }

    private suspend fun joinInternal(
        room: VoiceRoom,
        user: User,
        passwordProof: String
    ): Result<Unit> {
        val joinResult = repository.joinRoom(room.id, user, passwordProof)
        if (joinResult.isFailure) {
            return Result.failure(joinResult.exceptionOrNull() ?: IllegalStateException("Failed to join room"))
        }
        val latestRoom = joinResult.getOrNull() ?: room
        currentUserSnapshot = user

        _seats.value = (0..7).map { VoiceRoomSeat(id = it.toString(), seatIndex = it) }
        _members.value = emptyList()
        _messages.value = emptyList()

        _activeSession.value = ActiveVoiceRoomSession(
            roomId = latestRoom.id,
            room = latestRoom,
            currentUserSeatIndex = null,
            micEnabled = false,
            speakerMuted = false,
            isMinimised = false,
            connectionHealth = ConnectionHealth.CONNECTING,
            miniPlayerXFraction = savedMiniXFraction,
            miniPlayerYFraction = savedMiniYFraction,
            activeAudioRoute = audioEngine.activeRoute.value,
            availableAudioRoutes = audioEngine.availableRoutes.value
        )

        startRoomObservers(latestRoom.id, user.id)
        audioEngine.startSession(
            roomId = latestRoom.id,
            uid = user.id,
            initialMicEnabled = false,
            speakerMuted = false,
            onPermissionRevoked = {
                scope.launch { handleMicPermissionRevokedMidSession() }
            },
            onReconnectNeeded = {
                scope.launch { handleReconnectAfterNetworkChange() }
            }
        )
        runCatching {
            VoiceRoomForegroundService.sync(
                context = appContext,
                roomTitle = latestRoom.title,
                isSeated = false,
                micEnabled = false
            )
        }
        return Result.success(Unit)
    }

    private fun startRoomObservers(roomId: String, uid: String) {
        stopRoomObservers()

        roomJob = scope.launch {
            repository.observeRoom(roomId)
                .catch { e ->
                    if (e is CancellationException) throw e
                    _uiNotice.value = e.message ?: "Lost room sync"
                }
                .collectLatest { updatedRoom ->
                    if (updatedRoom == null || updatedRoom.status != "ACTIVE") {
                        _uiNotice.value = "This Voice Room has been closed by the host."
                        leaveActiveRoomSuspend(skipLeaveWrite = true)
                        return@collectLatest
                    }
                    val prev = _activeSession.value ?: return@collectLatest
                    if (prev.roomId == roomId) {
                        _activeSession.value = prev.copy(room = updatedRoom)
                        runCatching {
                            VoiceRoomForegroundService.sync(
                                appContext,
                                updatedRoom.title,
                                prev.currentUserSeatIndex != null,
                                prev.micEnabled
                            )
                        }
                    }
                }
        }

        seatsJob = scope.launch {
            repository.observeSeats(roomId)
                .catch { e -> if (e is CancellationException) throw e }
                .collectLatest { seatList ->
                    _seats.value = seatList
                    val prev = _activeSession.value ?: return@collectLatest
                    val mySeat = seatList.find { it.occupantId == uid }
                    val newSeatIdx = mySeat?.seatIndex
                    val newMutedByAdmin = mySeat?.mutedByAdmin ?: false
                    val newMicEnabled = if (mySeat != null && !mySeat.mutedByAdmin) {
                        mySeat.micEnabled && audioEngine.hasRecordAudioPermission()
                    } else {
                        false
                    }
                    if (newMutedByAdmin && !prev.mutedByAdmin) {
                        _uiNotice.value = "You were muted by a room admin."
                    } else if (prev.currentUserSeatIndex != null && newSeatIdx == null) {
                        _uiNotice.value = "You moved off the speaker seat."
                    }
                    _activeSession.value = prev.copy(
                        currentUserSeatIndex = newSeatIdx,
                        micEnabled = newMicEnabled,
                        mutedByAdmin = newMutedByAdmin
                    )
                    audioEngine.updateAudioStates(newMicEnabled, prev.speakerMuted)
                    runCatching {
                        VoiceRoomForegroundService.sync(
                            appContext,
                            prev.room.title,
                            newSeatIdx != null,
                            newMicEnabled
                        )
                    }
                }
        }

        membersJob = scope.launch {
            repository.observeMembers(roomId)
                .catch { e -> if (e is CancellationException) throw e }
                .collectLatest { memberList ->
                    _members.value = memberList
                    audioEngine.syncParticipants(memberList.map { it.userId }.toSet())
                }
        }

        messagesJob = scope.launch {
            repository.observeMessages(roomId)
                .catch { e -> if (e is CancellationException) throw e }
                .collectLatest { msgs ->
                    _messages.value = msgs
                }
        }

        banJob = scope.launch {
            repository.observeMyBan(roomId, uid)
                .catch { e -> if (e is CancellationException) throw e }
                .collectLatest { banned ->
                    if (banned) {
                        _uiNotice.value = "You have been removed from this Voice Room."
                        leaveActiveRoomSuspend(skipLeaveWrite = true)
                    }
                }
        }

        heartbeatJob = scope.launch {
            while (isActive) {
                delay(20_000L)
                val session = _activeSession.value ?: break
                val liveCount = _members.value.size.coerceAtLeast(1)
                repository.sendHeartbeat(session.roomId, liveCount)
            }
        }

        audioStateSyncJob = scope.launch {
            launch {
                audioEngine.speakingLevels.collectLatest { levels ->
                    _activeSession.value = _activeSession.value?.copy(speakingLevels = levels)
                }
            }
            launch {
                audioEngine.availableRoutes.collectLatest { routes ->
                    _activeSession.value = _activeSession.value?.copy(availableAudioRoutes = routes)
                }
            }
            launch {
                audioEngine.activeRoute.collectLatest { route ->
                    _activeSession.value = _activeSession.value?.copy(activeAudioRoute = route)
                }
            }
            launch {
                audioEngine.connectionHealth.collectLatest { health ->
                    _activeSession.value = _activeSession.value?.copy(
                        connectionHealth = health
                    )
                }
            }
        }
    }

    private fun stopRoomObservers() {
        roomJob?.cancel(); roomJob = null
        seatsJob?.cancel(); seatsJob = null
        membersJob?.cancel(); membersJob = null
        messagesJob?.cancel(); messagesJob = null
        banJob?.cancel(); banJob = null
        heartbeatJob?.cancel(); heartbeatJob = null
        audioStateSyncJob?.cancel(); audioStateSyncJob = null
    }

    // Back / Tab Navigation ONLY minimises; NEVER disconnects
    fun minimiseRoom() {
        _activeSession.value = _activeSession.value?.copy(
            isMinimised = true,
            showLeaveConfirmDialog = false
        )
    }

    fun expandRoom() {
        _activeSession.value = _activeSession.value?.copy(
            isMinimised = false,
            showLeaveConfirmDialog = false
        )
    }

    fun saveChatScrollPosition(index: Int, offset: Int) {
        _activeSession.value = _activeSession.value?.copy(
            chatScrollIndex = index,
            chatScrollOffset = offset
        )
    }

    fun saveMiniPlayerPosition(xFraction: Float, yFraction: Float) {
        savedMiniXFraction = xFraction.coerceIn(0.02f, 0.98f)
        savedMiniYFraction = yFraction.coerceIn(0.05f, 0.92f)
        _activeSession.value = _activeSession.value?.copy(
            miniPlayerXFraction = savedMiniXFraction,
            miniPlayerYFraction = savedMiniYFraction
        )
    }

    fun requestLeaveConfirm() {
        _activeSession.value = _activeSession.value?.copy(showLeaveConfirmDialog = true)
    }

    fun dismissLeaveConfirm() {
        _activeSession.value = _activeSession.value?.copy(showLeaveConfirmDialog = false)
    }

    fun leaveActiveRoom() {
        scope.launch {
            leaveActiveRoomSuspend()
        }
    }

    suspend fun leaveActiveRoomSuspend(skipLeaveWrite: Boolean = false) {
        val current = _activeSession.value ?: return
        val userName = currentUserSnapshot?.name ?: "Member"
        val remainingMemberCount = _members.value.size
        stopRoomObservers()
        audioEngine.stopSession()
        runCatching { VoiceRoomForegroundService.stop(appContext) }
        _activeSession.value = null
        _seats.value = (0..7).map { VoiceRoomSeat(id = it.toString(), seatIndex = it) }
        _members.value = emptyList()
        _messages.value = emptyList()

        if (!skipLeaveWrite && FirebaseAuth.getInstance().currentUser != null) {
            repository.leaveRoom(
                roomId = current.roomId,
                userName = userName,
                seatIndex = current.currentUserSeatIndex,
                remainingCount = remainingMemberCount
            )
        }
    }

    // -------------------------------------------------------------------------
    // Seat & Audio Controls
    // -------------------------------------------------------------------------

    fun claimSeat(seatIndex: Int, user: User) {
        val session = _activeSession.value ?: return
        val hasMic = audioEngine.hasRecordAudioPermission()
        scope.launch {
            val res = repository.claimSeat(
                roomId = session.roomId,
                seatIndex = seatIndex,
                user = user,
                previousSeatIndex = session.currentUserSeatIndex,
                micEnabled = hasMic
            )
            if (res.isFailure) {
                _uiNotice.value = res.exceptionOrNull()?.message ?: "Could not take seat."
            }
        }
    }

    fun leaveCurrentSeat() {
        val session = _activeSession.value ?: return
        val seatIdx = session.currentUserSeatIndex ?: return
        scope.launch {
            val res = repository.releaseSeat(session.roomId, seatIdx)
            if (res.isFailure) {
                _uiNotice.value = res.exceptionOrNull()?.message ?: "Could not leave seat."
            }
        }
    }

    fun toggleSelfMic() {
        val session = _activeSession.value ?: return
        val seatIdx = session.currentUserSeatIndex ?: run {
            _uiNotice.value = "Take an open speaker seat to use your microphone."
            return
        }
        if (session.mutedByAdmin) {
            _uiNotice.value = "You were muted by the room host or an admin."
            return
        }
        val targetState = !session.micEnabled
        if (targetState && !audioEngine.hasRecordAudioPermission()) {
            _activeSession.value = session.copy(micPermissionDenied = true)
            return
        }
        scope.launch {
            val res = repository.toggleSelfMic(session.roomId, seatIdx, targetState)
            if (res.isFailure) {
                _uiNotice.value = res.exceptionOrNull()?.message ?: "Could not update mic state."
            }
        }
    }

    fun onMicPermissionGranted(user: User, pendingSeatIndex: Int?) {
        _activeSession.value = _activeSession.value?.copy(micPermissionDenied = false)
        val session = _activeSession.value ?: return
        if (pendingSeatIndex != null) {
            claimSeat(pendingSeatIndex, user)
        } else if (session.currentUserSeatIndex != null && !session.mutedByAdmin) {
            scope.launch {
                repository.toggleSelfMic(session.roomId, session.currentUserSeatIndex, true)
            }
        }
    }

    fun onMicPermissionDenied() {
        _activeSession.value = _activeSession.value?.copy(micPermissionDenied = true)
    }

    fun toggleSpeakerMute() {
        val session = _activeSession.value ?: return
        val nextMuted = !session.speakerMuted
        _activeSession.value = session.copy(speakerMuted = nextMuted)
        audioEngine.updateAudioStates(session.micEnabled, nextMuted)
    }

    fun selectAudioRoute(route: AudioRouteType) {
        audioEngine.selectAudioRoute(route)
    }

    private suspend fun handleMicPermissionRevokedMidSession() {
        val session = _activeSession.value ?: return
        _activeSession.value = session.copy(
            micEnabled = false,
            micPermissionDenied = true
        )
        _uiNotice.value = "Microphone permission was revoked. Mic transmission stopped."
        val seatIdx = session.currentUserSeatIndex
        if (seatIdx != null) {
            repository.toggleSelfMic(session.roomId, seatIdx, false)
        }
    }

    private suspend fun handleReconnectAfterNetworkChange() {
        val session = _activeSession.value ?: return
        val user = currentUserSnapshot ?: return
        if (FirebaseAuth.getInstance().currentUser == null) return

        repository.joinRoom(session.roomId, user)
        val prevSeat = session.currentUserSeatIndex
        if (prevSeat != null) {
            val currentSeat = _seats.value.find { it.seatIndex == prevSeat }
            if (currentSeat != null && currentSeat.occupantId.isBlank() && !currentSeat.locked) {
                repository.claimSeat(
                    roomId = session.roomId,
                    seatIndex = prevSeat,
                    user = user,
                    previousSeatIndex = null,
                    micEnabled = session.micEnabled && audioEngine.hasRecordAudioPermission()
                )
            }
        }
        audioEngine.triggerReconnect()
    }
}
