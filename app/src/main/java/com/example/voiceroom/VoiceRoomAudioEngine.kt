package com.example.voiceroom

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.data.FirestoreErrorHandler
import com.example.data.OperationType
import com.example.model.AudioRouteType
import com.example.model.ConnectionHealth
import com.example.model.VoiceRoomSignal
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.webrtc.AudioSource
import org.webrtc.AudioTrack
import org.webrtc.DataChannel
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RtpReceiver
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.audio.JavaAudioDeviceModule
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.sqrt

class VoiceRoomAudioEngine(
    private val appContext: Context,
    private val db: FirebaseFirestore
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val connectivityManager = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private var factory: PeerConnectionFactory? = null
    private var audioDeviceModule: JavaAudioDeviceModule? = null
    private var localAudioSource: AudioSource? = null
    private var localAudioTrack: AudioTrack? = null

    private val peerConnections = ConcurrentHashMap<String, PeerConnection>()
    private val remoteAudioTracks = ConcurrentHashMap<String, AudioTrack>()
    private val pendingIce = ConcurrentHashMap<String, MutableList<IceCandidate>>()

    private var signalListener: ListenerRegistration? = null
    private var statsJob: Job? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var audioDeviceCallback: AudioDeviceCallback? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var previousAudioMode: Int = AudioManager.MODE_NORMAL

    private var currentRoomId: String? = null
    private var currentUid: String? = null
    private var micWantedEnabled: Boolean = false
    private var deafenEnabled: Boolean = false
    private var focusSuspendedMic: Boolean = false

    private val _speakingLevels = MutableStateFlow<Map<String, Float>>(emptyMap())
    val speakingLevels: StateFlow<Map<String, Float>> = _speakingLevels.asStateFlow()

    private val _availableRoutes = MutableStateFlow(listOf(AudioRouteType.SPEAKER, AudioRouteType.EARPIECE))
    val availableRoutes: StateFlow<List<AudioRouteType>> = _availableRoutes.asStateFlow()

    private val _activeRoute = MutableStateFlow(AudioRouteType.SPEAKER)
    val activeRoute: StateFlow<AudioRouteType> = _activeRoute.asStateFlow()

    private val _connectionHealth = MutableStateFlow(ConnectionHealth.DISCONNECTED)
    val connectionHealth: StateFlow<ConnectionHealth> = _connectionHealth.asStateFlow()

    private var onRecordPermissionRevoked: (() -> Unit)? = null
    private var onNetworkRestored: (() -> Unit)? = null

    private val audioFocusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                focusSuspendedMic = true
                applyTrackStates()
                setAllRemoteVolume(0.0)
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                setAllRemoteVolume(0.25)
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                focusSuspendedMic = false
                applyTrackStates()
                setAllRemoteVolume(if (deafenEnabled) 0.0 else 1.0)
            }
        }
    }

    fun startSession(
        roomId: String,
        uid: String,
        initialMicEnabled: Boolean,
        speakerMuted: Boolean,
        onPermissionRevoked: () -> Unit,
        onReconnectNeeded: () -> Unit
    ) {
        if (currentRoomId == roomId && currentUid == uid && factory != null) {
            updateAudioStates(initialMicEnabled, speakerMuted)
            return
        }
        stopSession()

        currentRoomId = roomId
        currentUid = uid
        micWantedEnabled = initialMicEnabled
        deafenEnabled = speakerMuted
        onRecordPermissionRevoked = onPermissionRevoked
        onNetworkRestored = onReconnectNeeded
        _connectionHealth.value = ConnectionHealth.CONNECTING

        configureAudioSession()
        initWebRtcFactory()
        startLocalAudioCaptureIfPermitted()
        startSignalListener(roomId, uid)
        startStatsPolling(uid)
        registerNetworkObserver()

        _connectionHealth.value = ConnectionHealth.CONNECTED
    }

    fun updateAudioStates(micEnabled: Boolean, speakerMuted: Boolean) {
        micWantedEnabled = micEnabled
        deafenEnabled = speakerMuted
        if (micEnabled && localAudioTrack == null && hasRecordAudioPermission()) {
            startLocalAudioCaptureIfPermitted()
            // Re-attach track to existing peer connections
            val track = localAudioTrack
            if (track != null) {
                peerConnections.values.forEach { pc ->
                    runCatching { pc.addTrack(track, listOf("yuki_audio_stream")) }
                }
            }
        }
        applyTrackStates()
        setAllRemoteVolume(if (speakerMuted || focusSuspendedMic) 0.0 else 1.0)
        if (!micEnabled || !hasRecordAudioPermission()) {
            currentUid?.let { uid ->
                _speakingLevels.value = _speakingLevels.value - uid
            }
        }
    }

    fun syncParticipants(participantUids: Set<String>) {
        val roomId = currentRoomId ?: return
        val myUid = currentUid ?: return
        val targetPeers = participantUids.filter { it.isNotBlank() && it != myUid }.toSet()

        // Tear down connections for departed members
        val departed = peerConnections.keys.filter { it !in targetPeers }
        departed.forEach { peerId ->
            remoteAudioTracks.remove(peerId)
            pendingIce.remove(peerId)
            peerConnections.remove(peerId)?.close()
            _speakingLevels.value = _speakingLevels.value - peerId
        }

        // Create PeerConnections for new members; deterministic tie-breaker decides offerer
        targetPeers.forEach { peerId ->
            if (!peerConnections.containsKey(peerId)) {
                val pc = createPeerConnection(roomId, myUid, peerId)
                if (pc != null && myUid < peerId) {
                    sendOffer(pc, roomId, myUid, peerId)
                }
            }
        }
    }

    fun selectAudioRoute(route: AudioRouteType) {
        _activeRoute.value = route
        applyCommunicationRoute(route)
    }

    fun triggerReconnect() {
        val roomId = currentRoomId ?: return
        val myUid = currentUid ?: return
        _connectionHealth.value = ConnectionHealth.RECONNECTING
        val peers = peerConnections.keys.toList()
        peers.forEach { peerId ->
            val pc = peerConnections[peerId]
            if (pc != null && myUid < peerId) {
                sendOffer(pc, roomId, myUid, peerId, iceRestart = true)
            }
        }
        _connectionHealth.value = ConnectionHealth.CONNECTED
    }

    fun stopSession() {
        statsJob?.cancel()
        statsJob = null

        signalListener?.remove()
        signalListener = null

        unregisterNetworkObserver()
        releaseAudioSession()

        peerConnections.values.forEach { runCatching { it.close() } }
        peerConnections.clear()
        remoteAudioTracks.clear()
        pendingIce.clear()

        runCatching { localAudioTrack?.dispose() }
        localAudioTrack = null
        runCatching { localAudioSource?.dispose() }
        localAudioSource = null
        runCatching { audioDeviceModule?.release() }
        audioDeviceModule = null
        runCatching { factory?.dispose() }
        factory = null

        currentRoomId = null
        currentUid = null
        micWantedEnabled = false
        deafenEnabled = false
        focusSuspendedMic = false
        _speakingLevels.value = emptyMap()
        _connectionHealth.value = ConnectionHealth.DISCONNECTED
    }

    // -------------------------------------------------------------------------
    // Audio Focus, Device Routing & Permission Check
    // -------------------------------------------------------------------------

    fun hasRecordAudioPermission(): Boolean =
        ContextCompat.checkSelfPermission(appContext, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED

    private fun hasBluetoothConnectPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.BLUETOOTH_CONNECT) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun configureAudioSession() {
        previousAudioMode = audioManager.mode
        audioManager.mode = AudioManager.MODE_IN_COMMUNICATION

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setOnAudioFocusChangeListener(audioFocusListener)
                .build()
            audioFocusRequest = req
            audioManager.requestAudioFocus(req)
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                audioFocusListener,
                AudioManager.STREAM_VOICE_CALL,
                AudioManager.AUDIOFOCUS_GAIN
            )
        }

        val callback = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
                refreshAvailableRoutes()
            }

            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
                refreshAvailableRoutes()
            }
        }
        audioDeviceCallback = callback
        audioManager.registerAudioDeviceCallback(callback, null)
        refreshAvailableRoutes(autoSelectConnectedExternal = true)
    }

    private fun releaseAudioSession() {
        audioDeviceCallback?.let { runCatching { audioManager.unregisterAudioDeviceCallback(it) } }
        audioDeviceCallback = null

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching { audioManager.clearCommunicationDevice() }
        } else {
            @Suppress("DEPRECATION")
            audioManager.isBluetoothScoOn = false
            @Suppress("DEPRECATION")
            audioManager.stopBluetoothSco()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { runCatching { audioManager.abandonAudioFocusRequest(it) } }
            audioFocusRequest = null
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(audioFocusListener)
        }
        audioManager.mode = previousAudioMode
    }

    private fun refreshAvailableRoutes(autoSelectConnectedExternal: Boolean = false) {
        val routes = linkedSetOf<AudioRouteType>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val devices = runCatching { audioManager.availableCommunicationDevices }.getOrDefault(emptyList())
            devices.forEach { d ->
                when (d.type) {
                    AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
                    AudioDeviceInfo.TYPE_BLE_HEADSET -> if (hasBluetoothConnectPermission()) routes.add(AudioRouteType.BLUETOOTH)
                    AudioDeviceInfo.TYPE_WIRED_HEADSET,
                    AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
                    AudioDeviceInfo.TYPE_USB_HEADSET -> routes.add(AudioRouteType.WIRED_HEADSET)
                    AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> routes.add(AudioRouteType.SPEAKER)
                    AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> routes.add(AudioRouteType.EARPIECE)
                }
            }
        } else {
            val outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            outputs.forEach { d ->
                when (d.type) {
                    AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
                    AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> routes.add(AudioRouteType.BLUETOOTH)
                    AudioDeviceInfo.TYPE_WIRED_HEADSET,
                    AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
                    AudioDeviceInfo.TYPE_USB_HEADSET -> routes.add(AudioRouteType.WIRED_HEADSET)
                    AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> routes.add(AudioRouteType.SPEAKER)
                    AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> routes.add(AudioRouteType.EARPIECE)
                }
            }
        }
        if (routes.isEmpty()) {
            routes.add(AudioRouteType.SPEAKER)
            routes.add(AudioRouteType.EARPIECE)
        }
        val list = routes.toList()
        _availableRoutes.value = list

        val chosen = when {
            autoSelectConnectedExternal && AudioRouteType.BLUETOOTH in list -> AudioRouteType.BLUETOOTH
            autoSelectConnectedExternal && AudioRouteType.WIRED_HEADSET in list -> AudioRouteType.WIRED_HEADSET
            _activeRoute.value in list -> _activeRoute.value
            AudioRouteType.SPEAKER in list -> AudioRouteType.SPEAKER
            else -> list.first()
        }
        if (chosen != _activeRoute.value || autoSelectConnectedExternal) {
            _activeRoute.value = chosen
            applyCommunicationRoute(chosen)
        }
    }

    private fun applyCommunicationRoute(route: AudioRouteType) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val devices = runCatching { audioManager.availableCommunicationDevices }.getOrDefault(emptyList())
            val match = when (route) {
                AudioRouteType.BLUETOOTH -> devices.firstOrNull {
                    it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO || it.type == AudioDeviceInfo.TYPE_BLE_HEADSET
                }
                AudioRouteType.WIRED_HEADSET -> devices.firstOrNull {
                    it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                        it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                        it.type == AudioDeviceInfo.TYPE_USB_HEADSET
                }
                AudioRouteType.EARPIECE -> devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_EARPIECE }
                AudioRouteType.SPEAKER -> devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
            }
            if (match != null) {
                runCatching { audioManager.setCommunicationDevice(match) }
            }
        } else {
            @Suppress("DEPRECATION")
            when (route) {
                AudioRouteType.BLUETOOTH -> {
                    audioManager.isSpeakerphoneOn = false
                    audioManager.startBluetoothSco()
                    audioManager.isBluetoothScoOn = true
                }
                AudioRouteType.WIRED_HEADSET, AudioRouteType.EARPIECE -> {
                    audioManager.isBluetoothScoOn = false
                    audioManager.stopBluetoothSco()
                    audioManager.isSpeakerphoneOn = false
                }
                AudioRouteType.SPEAKER -> {
                    audioManager.isBluetoothScoOn = false
                    audioManager.stopBluetoothSco()
                    audioManager.isSpeakerphoneOn = true
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // WebRTC Setup & Real Audio Metering
    // -------------------------------------------------------------------------

    private fun initWebRtcFactory() {
        runCatching {
            PeerConnectionFactory.initialize(
                PeerConnectionFactory.InitializationOptions.builder(appContext)
                    .setEnableInternalTracer(false)
                    .createInitializationOptions()
            )
        }

        val adm = JavaAudioDeviceModule.builder(appContext)
            .setUseHardwareAcousticEchoCanceler(true)
            .setUseHardwareNoiseSuppressor(true)
            .setSamplesReadyCallback { samples ->
                val uid = currentUid ?: return@setSamplesReadyCallback
                if (!micWantedEnabled || focusSuspendedMic || !hasRecordAudioPermission()) {
                    _speakingLevels.value = _speakingLevels.value - uid
                    return@setSamplesReadyCallback
                }
                val rms = computeNormalizedPcmRms(samples.data)
                val level = if (rms > 0.025f) rms.coerceIn(0f, 1f) else 0f
                _speakingLevels.value = _speakingLevels.value + (uid to level)
            }
            .setAudioRecordErrorCallback(object : JavaAudioDeviceModule.AudioRecordErrorCallback {
                override fun onWebRtcAudioRecordInitError(errorMessage: String?) {
                    Log.w(TAG, "AudioRecord init error: $errorMessage")
                    if (!hasRecordAudioPermission()) {
                        onRecordPermissionRevoked?.invoke()
                    }
                }

                override fun onWebRtcAudioRecordStartError(
                    errorCode: JavaAudioDeviceModule.AudioRecordStartErrorCode?,
                    errorMessage: String?
                ) {
                    Log.w(TAG, "AudioRecord start error ($errorCode): $errorMessage")
                    if (!hasRecordAudioPermission()) {
                        onRecordPermissionRevoked?.invoke()
                    }
                }

                override fun onWebRtcAudioRecordError(errorMessage: String?) {
                    Log.w(TAG, "AudioRecord runtime error: $errorMessage")
                    if (!hasRecordAudioPermission()) {
                        onRecordPermissionRevoked?.invoke()
                    }
                }
            })
            .createAudioDeviceModule()

        audioDeviceModule = adm
        factory = PeerConnectionFactory.builder()
            .setAudioDeviceModule(adm)
            .createPeerConnectionFactory()
    }

    private fun startLocalAudioCaptureIfPermitted() {
        val pcFactory = factory ?: return
        if (!hasRecordAudioPermission()) return
        if (localAudioSource != null && localAudioTrack != null) {
            applyTrackStates()
            return
        }
        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("googEchoCancellation", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("googAutoGainControl", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("googNoiseSuppression", "true"))
        }
        localAudioSource = pcFactory.createAudioSource(constraints)
        localAudioTrack = pcFactory.createAudioTrack("yuki_local_audio", localAudioSource)
        applyTrackStates()
    }

    private fun applyTrackStates() {
        val permitted = hasRecordAudioPermission()
        if (micWantedEnabled && !permitted) {
            micWantedEnabled = false
            onRecordPermissionRevoked?.invoke()
        }
        val activeMic = micWantedEnabled && permitted && !focusSuspendedMic
        localAudioTrack?.setEnabled(activeMic)
    }

    private fun setAllRemoteVolume(volume: Double) {
        remoteAudioTracks.values.forEach { track ->
            runCatching { track.setVolume(volume) }
        }
    }

    private fun createPeerConnection(roomId: String, myUid: String, peerUid: String): PeerConnection? {
        val pcFactory = factory ?: return null
        val iceServers = listOf(
            PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
            PeerConnection.IceServer.builder("stun:stun1.l.google.com:19302").createIceServer()
        )
        val rtcConfig = PeerConnection.RTCConfiguration(iceServers).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
            continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
        }

        val pc = pcFactory.createPeerConnection(rtcConfig, object : PeerConnection.Observer {
            override fun onSignalingChange(state: PeerConnection.SignalingState?) {}
            override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) {
                when (state) {
                    PeerConnection.IceConnectionState.CONNECTED,
                    PeerConnection.IceConnectionState.COMPLETED -> _connectionHealth.value = ConnectionHealth.CONNECTED
                    PeerConnection.IceConnectionState.DISCONNECTED -> _connectionHealth.value = ConnectionHealth.RECONNECTING
                    PeerConnection.IceConnectionState.FAILED -> {
                        _connectionHealth.value = ConnectionHealth.RECONNECTING
                        if (myUid < peerUid) {
                            peerConnections[peerUid]?.let { existing ->
                                sendOffer(existing, roomId, myUid, peerUid, iceRestart = true)
                            }
                        }
                    }
                    else -> Unit
                }
            }
            override fun onIceConnectionReceivingChange(receiving: Boolean) {}
            override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) {}
            override fun onIceCandidate(candidate: IceCandidate?) {
                if (candidate == null) return
                writeSignal(
                    roomId = roomId,
                    fromUid = myUid,
                    toUid = peerUid,
                    type = "ICE",
                    iceCandidate = candidate.sdp,
                    iceSdpMid = candidate.sdpMid,
                    iceSdpMLineIndex = candidate.sdpMLineIndex
                )
            }
            override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {}
            override fun onAddStream(stream: MediaStream?) {
                stream?.audioTracks?.firstOrNull()?.let { track ->
                    track.setEnabled(true)
                    track.setVolume(if (deafenEnabled || focusSuspendedMic) 0.0 else 1.0)
                    remoteAudioTracks[peerUid] = track
                }
            }
            override fun onRemoveStream(stream: MediaStream?) {}
            override fun onDataChannel(channel: DataChannel?) {}
            override fun onRenegotiationNeeded() {}
            override fun onAddTrack(receiver: RtpReceiver?, mediaStreams: Array<out MediaStream>?) {
                val track = receiver?.track() as? AudioTrack
                if (track != null) {
                    track.setEnabled(true)
                    track.setVolume(if (deafenEnabled || focusSuspendedMic) 0.0 else 1.0)
                    remoteAudioTracks[peerUid] = track
                }
            }
        }) ?: return null

        localAudioTrack?.let { track ->
            pc.addTrack(track, listOf("yuki_audio_stream"))
        }
        peerConnections[peerUid] = pc
        return pc
    }

    private fun sendOffer(
        pc: PeerConnection,
        roomId: String,
        myUid: String,
        peerUid: String,
        iceRestart: Boolean = false
    ) {
        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
            if (iceRestart) {
                mandatory.add(MediaConstraints.KeyValuePair("IceRestart", "true"))
            }
        }
        pc.createOffer(object : SdpObserverAdapter() {
            override fun onCreateSuccess(sdp: SessionDescription?) {
                if (sdp == null) return
                pc.setLocalDescription(object : SdpObserverAdapter() {
                    override fun onSetSuccess() {
                        writeSignal(
                            roomId = roomId,
                            fromUid = myUid,
                            toUid = peerUid,
                            type = "OFFER",
                            sdp = sdp.description
                        )
                    }
                }, sdp)
            }
        }, constraints)
    }

    private fun startSignalListener(roomId: String, myUid: String) {
        val signalsRef = db.collection("voice_rooms").document(roomId).collection("signals")
        signalListener = signalsRef.whereEqualTo("toUid", myUid)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    FirestoreErrorHandler.logFirestoreError(error, OperationType.LIST, signalsRef.path)
                    return@addSnapshotListener
                }
                snapshots?.documentChanges?.forEach { change ->
                    if (change.type == DocumentChange.Type.ADDED) {
                        val signal = VoiceRoomSignal.fromSnapshot(change.document) ?: return@forEach
                        handleIncomingSignal(roomId, myUid, signal)
                        change.document.reference.delete()
                    }
                }
            }
    }

    private fun handleIncomingSignal(roomId: String, myUid: String, signal: VoiceRoomSignal) {
        val peerUid = signal.fromUid
        if (peerUid.isBlank() || peerUid == myUid) return
        val pc = peerConnections[peerUid] ?: createPeerConnection(roomId, myUid, peerUid) ?: return

        when (signal.type) {
            "OFFER" -> {
                val sdpText = signal.sdp ?: return
                val remoteSdp = SessionDescription(SessionDescription.Type.OFFER, sdpText)
                pc.setRemoteDescription(object : SdpObserverAdapter() {
                    override fun onSetSuccess() {
                        flushPendingIce(peerUid, pc)
                        val answerConstraints = MediaConstraints().apply {
                            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
                        }
                        pc.createAnswer(object : SdpObserverAdapter() {
                            override fun onCreateSuccess(answerSdp: SessionDescription?) {
                                if (answerSdp == null) return
                                pc.setLocalDescription(object : SdpObserverAdapter() {
                                    override fun onSetSuccess() {
                                        writeSignal(
                                            roomId = roomId,
                                            fromUid = myUid,
                                            toUid = peerUid,
                                            type = "ANSWER",
                                            sdp = answerSdp.description
                                        )
                                    }
                                }, answerSdp)
                            }
                        }, answerConstraints)
                    }
                }, remoteSdp)
            }
            "ANSWER" -> {
                val sdpText = signal.sdp ?: return
                val remoteSdp = SessionDescription(SessionDescription.Type.ANSWER, sdpText)
                pc.setRemoteDescription(object : SdpObserverAdapter() {
                    override fun onSetSuccess() {
                        flushPendingIce(peerUid, pc)
                    }
                }, remoteSdp)
            }
            "ICE" -> {
                val candSdp = signal.iceCandidate ?: return
                val cand = IceCandidate(
                    signal.iceSdpMid ?: "0",
                    signal.iceSdpMLineIndex ?: 0,
                    candSdp
                )
                if (pc.remoteDescription != null) {
                    pc.addIceCandidate(cand)
                } else {
                    pendingIce.getOrPut(peerUid) { mutableListOf() }.add(cand)
                }
            }
        }
    }

    private fun flushPendingIce(peerUid: String, pc: PeerConnection) {
        pendingIce.remove(peerUid)?.forEach { pc.addIceCandidate(it) }
    }

    private fun writeSignal(
        roomId: String,
        fromUid: String,
        toUid: String,
        type: String,
        sdp: String? = null,
        iceCandidate: String? = null,
        iceSdpMid: String? = null,
        iceSdpMLineIndex: Int? = null
    ) {
        val docRef = db.collection("voice_rooms").document(roomId).collection("signals").document()
        val payload = mutableMapOf<String, Any>(
            "roomId" to roomId,
            "fromUid" to fromUid,
            "toUid" to toUid,
            "type" to type,
            "createdAt" to FieldValue.serverTimestamp()
        )
        sdp?.let { payload["sdp"] = it.take(20000) }
        iceCandidate?.let { payload["iceCandidate"] = it.take(2000) }
        iceSdpMid?.let { payload["iceSdpMid"] = it.take(64) }
        iceSdpMLineIndex?.let { payload["iceSdpMLineIndex"] = it.coerceAtLeast(0) }

        docRef.set(payload).addOnFailureListener { e ->
            FirestoreErrorHandler.logFirestoreError(e, OperationType.CREATE, docRef.path)
        }
    }

    private fun startStatsPolling(myUid: String) {
        statsJob?.cancel()
        statsJob = scope.launch {
            while (isActive) {
                delay(260L)
                // Re-verify runtime mic permission hasn't been revoked mid-session
                if (micWantedEnabled && !hasRecordAudioPermission()) {
                    micWantedEnabled = false
                    localAudioTrack?.setEnabled(false)
                    onRecordPermissionRevoked?.invoke()
                }
                peerConnections.forEach { (peerUid, pc) ->
                    pc.getStats { report ->
                        var maxRemoteLevel = 0f
                        report.statsMap.values.forEach { stats ->
                            if (stats.type == "inbound-rtp" || stats.type == "media-source") {
                                val rawLevel = (stats.members["audioLevel"] as? Number)?.toFloat() ?: 0f
                                if (rawLevel > maxRemoteLevel) maxRemoteLevel = rawLevel
                            }
                        }
                        val current = _speakingLevels.value.toMutableMap()
                        if (maxRemoteLevel > 0.02f && !deafenEnabled) {
                            current[peerUid] = maxRemoteLevel.coerceIn(0f, 1f)
                        } else {
                            current.remove(peerUid)
                        }
                        // Preserve local mic level computed by audio callback
                        _speakingLevels.value[myUid]?.let { current[myUid] = it }
                        _speakingLevels.value = current
                    }
                }
            }
        }
    }

    private fun registerNetworkObserver() {
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                if (_connectionHealth.value == ConnectionHealth.RECONNECTING) {
                    _connectionHealth.value = ConnectionHealth.CONNECTED
                    onNetworkRestored?.invoke()
                }
            }

            override fun onLost(network: Network) {
                _connectionHealth.value = ConnectionHealth.RECONNECTING
            }
        }
        networkCallback = cb
        val req = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        runCatching { connectivityManager.registerNetworkCallback(req, cb) }
    }

    private fun unregisterNetworkObserver() {
        networkCallback?.let { runCatching { connectivityManager.unregisterNetworkCallback(it) } }
        networkCallback = null
    }

    private fun computeNormalizedPcmRms(bytes: ByteArray): Float {
        if (bytes.size < 2) return 0f
        val shortBuffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
        val count = shortBuffer.remaining()
        if (count == 0) return 0f
        var sumSq = 0.0
        for (i in 0 until count) {
            val s = shortBuffer.get(i).toDouble()
            sumSq += s * s
        }
        val rms = sqrt(sumSq / count)
        return (rms / 8500.0).toFloat().coerceIn(0f, 1f)
    }

    private open class SdpObserverAdapter : SdpObserver {
        override fun onCreateSuccess(sdp: SessionDescription?) {}
        override fun onSetSuccess() {}
        override fun onCreateFailure(error: String?) {
            Log.w(TAG, "SDP create failure: $error")
        }
        override fun onSetFailure(error: String?) {
            Log.w(TAG, "SDP set failure: $error")
        }
    }

    companion object {
        private const val TAG = "VoiceRoomAudioEngine"
    }
}
