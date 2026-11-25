package com.example.ui.screens.voiceroom

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.VoiceRoomRepository
import com.example.model.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.voiceroom.VoiceRoomSessionManager
import kotlinx.coroutines.launch

private data class RoomPopupTarget(
    val userId: String,
    val name: String,
    val avatarUrl: String,
    val seatIndex: Int?,
    val isMuted: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceRoomScreen(
    session: ActiveVoiceRoomSession,
    seats: List<VoiceRoomSeat>,
    members: List<VoiceRoomMember>,
    messages: List<VoiceRoomMessage>,
    currentUser: User,
    conversations: List<Conversation>,
    sessionManager: VoiceRoomSessionManager,
    repository: VoiceRoomRepository,
    onMinimise: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenUserProfile: (userId: String, displayName: String, avatarUrl: String) -> Unit,
    onShareToChat: (conversation: Conversation, room: VoiceRoom) -> Unit,
    modifier: Modifier = Modifier,
    onOpenInviteFriends: (() -> Unit)? = null,
    onOpenEvents: () -> Unit = {},
    coinBalance: Long = 0L,
    onSpendCoins: (Long) -> Boolean = { true }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val room = session.room
    val isOwner = room.isOwner(currentUser.id)
    val isAdmin = room.isAdmin(currentUser.id)
    val isSeated = session.currentUserSeatIndex != null

    SystemBarsEffect(darkIcons = false)

    BackHandler {
        sessionManager.minimiseRoom()
        onMinimise()
    }

    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = session.chatScrollIndex,
        initialFirstVisibleItemScrollOffset = session.chatScrollOffset
    )
    DisposableEffect(listState) {
        onDispose {
            sessionManager.saveChatScrollPosition(
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset
            )
        }
    }

    var showRoomInfoSheet by remember { mutableStateOf(false) }
    var openOnlineUsersDirectly by remember { mutableStateOf(false) }
    var showTopSheet by remember { mutableStateOf(false) }
    var showAudioRouteSheet by remember { mutableStateOf(false) }
    var showEmojiBar by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showGuidelinesDialog by remember { mutableStateOf(false) }
    var showInviteFallbackSheet by remember { mutableStateOf(false) }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showTreasureSheet by remember { mutableStateOf(false) }
    var showPkWidget by remember { mutableStateOf(true) }
    var showTowerWidget by remember { mutableStateOf(true) }
    var selectedSeatForAction by remember { mutableStateOf<VoiceRoomSeat?>(null) }
    var userPopupTarget by remember { mutableStateOf<RoomPopupTarget?>(null) }
    var hostCardProfileOpen by remember { mutableStateOf(false) }
    var pendingSeatToClaim by remember { mutableStateOf<Int?>(null) }
    var showMicRationaleDialog by remember { mutableStateOf(false) }

    val uiNotice by sessionManager.uiNotice.collectAsState()
    LaunchedEffect(uiNotice) {
        if (!uiNotice.isNullOrBlank()) {
            Toast.makeText(context, uiNotice, Toast.LENGTH_SHORT).show()
            sessionManager.clearNotice()
        }
    }

    val notificationPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }
    LaunchedEffect(room.id) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val recordAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val seatIdx = pendingSeatToClaim
        pendingSeatToClaim = null
        if (granted) {
            showMicRationaleDialog = false
            sessionManager.onMicPermissionGranted(currentUser, seatIdx)
        } else {
            sessionManager.onMicPermissionDenied()
            showMicRationaleDialog = true
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = repository.sendRoomMessage(
                    roomId = room.id,
                    sender = currentUser,
                    type = RoomMessageType.IMAGE,
                    body = "Shared a photo",
                    mediaUrl = uri.toString()
                )
                if (res.isFailure) {
                    Toast.makeText(context, res.exceptionOrNull()?.message ?: "Photo blocked", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    RoomBackgroundCanvas(
        background = room.backgroundEnum(),
        modifier = modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (session.connectionHealth == ConnectionHealth.RECONNECTING) {
                    Surface(
                        color = SpecOrange.copy(alpha = 0.92f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .displayCutoutPadding()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Reconnecting audio…",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }

                // S10/S15 Top Bar: back chevron | room pill (name + ID + Group badge) | online count pill | Share / More / Power
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (session.connectionHealth != ConnectionHealth.RECONNECTING) {
                                Modifier.statusBarsPadding().displayCutoutPadding()
                            } else Modifier
                        )
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            sessionManager.minimiseRoom()
                            onMinimise()
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("voice_room_minimise_button")
                    ) {
                        AppIcon(
                            name = YukiIconName.BACK_CHEVRON,
                            contentDescription = "Minimize room",
                            tint = Color.White,
                            size = 18.dp
                        )
                    }

                    // Name + ID pill -> opens S11 Room Info Sheet
                    Surface(
                        shape = CircleShape,
                        color = Color(0x33FFFFFF),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(CircleShape)
                            .clickable {
                                openOnlineUsersDirectly = false
                                showRoomInfoSheet = true
                            }
                            .testTag("voice_room_header_info_trigger")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            YukiCoverImage(
                                imageUrl = room.coverUrl,
                                contentDescription = room.title,
                                size = 30.dp,
                                cornerRadius = 15.dp
                            )
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = room.title,
                                        fontFamily = PoppinsFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (room.hasPassword) {
                                        AppIcon(
                                            name = YukiIconName.LOCK_OUTLINE,
                                            contentDescription = "Locked",
                                            tint = SpecCyan,
                                            size = 12.dp
                                        )
                                    }
                                }
                                Text(
                                    text = "ID: ${room.publicRoomId}",
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 10.sp,
                                    color = Color.White.copy(alpha = 0.72f),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Group pill
                    Surface(
                        shape = CircleShape,
                        color = Color(0x28FFFFFF),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                openOnlineUsersDirectly = true
                                showRoomInfoSheet = true
                            }
                    ) {
                        Text(
                            text = "Group",
                            fontFamily = PoppinsFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // Online count pill -> opens Online Members
                    Surface(
                        shape = CircleShape,
                        color = Color(0x33FFFFFF),
                        modifier = Modifier
                            .heightIn(min = 28.dp)
                            .clip(CircleShape)
                            .clickable {
                                openOnlineUsersDirectly = true
                                showRoomInfoSheet = true
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AppIcon(
                                name = YukiIconName.PERSON_COUNT,
                                contentDescription = null,
                                tint = Color.White,
                                size = 12.dp
                            )
                            Text(
                                text = "${members.size.coerceAtLeast(1)}",
                                fontFamily = PoppinsFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }

                    IconButton(
                        onClick = { showTopSheet = true },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("voice_room_more_button")
                    ) {
                        AppIcon(
                            name = YukiIconName.MORE_HORIZ,
                            contentDescription = "Room options",
                            tint = Color.White,
                            size = 20.dp
                        )
                    }
                }

                // Sub-strip: diamond room badge (S15) + category pill
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HexLevelBadge(level = 4, isDiamond = true, size = 18.dp)
                    Surface(
                        shape = CircleShape,
                        color = Color(0x28FFFFFF)
                    ) {
                        Text(
                            text = room.roomTag.ifBlank { room.categoryEnum().displayLabel },
                            fontFamily = PoppinsFontFamily,
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                // Host Avatar (73dp) with Gold Laurel Wing Frame
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    HostAreaCard(
                        room = room,
                        speakingLevel = session.speakingLevels[room.ownerId] ?: 0f,
                        onHostClick = {
                            userPopupTarget = RoomPopupTarget(
                                userId = room.ownerId,
                                name = room.ownerName,
                                avatarUrl = room.ownerAvatar,
                                seatIndex = null,
                                isMuted = false
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 2x4 Seat Grid or S15 paired speaker stage
                VoiceRoomSeatGrid(
                    seats = seats,
                    speakingLevels = session.speakingLevels,
                    currentUserId = currentUser.id,
                    onSeatClick = { seat ->
                        if (!seat.isOccupied && !seat.locked) {
                            val hasMic = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (!hasMic) {
                                pendingSeatToClaim = seat.seatIndex
                                recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            } else {
                                sessionManager.claimSeat(seat.seatIndex, currentUser)
                            }
                        } else if (seat.isOccupied && seat.occupantId != currentUser.id) {
                            userPopupTarget = RoomPopupTarget(
                                userId = seat.occupantId,
                                name = seat.occupantName,
                                avatarUrl = seat.occupantAvatar,
                                seatIndex = seat.seatIndex,
                                isMuted = seat.mutedByAdmin
                            )
                        } else {
                            selectedSeatForAction = seat
                        }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Live Messages Stream + S10/S15 floating promo widgets
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 12.dp, end = 66.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            VoiceRoomMessageRow(
                                message = msg,
                                roomOwnerId = room.ownerId,
                                adminUids = room.adminUids,
                                onGuidelineClick = { showGuidelinesDialog = true },
                                onSenderClick = {
                                    if (msg.senderId.isNotBlank()) {
                                        val seat = seats.find { it.occupantId == msg.senderId }
                                        userPopupTarget = RoomPopupTarget(
                                            userId = msg.senderId,
                                            name = msg.senderName,
                                            avatarUrl = msg.senderAvatar,
                                            seatIndex = seat?.seatIndex,
                                            isMuted = seat?.mutedByAdmin == true
                                        )
                                    }
                                }
                            )
                        }
                    }

                    // Right-rail floating widgets (PK Fun Clash, Teal Tower, Navy Envelope)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 10.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (showPkWidget) {
                            FloatingWidget(
                                onClick = {
                                    Toast.makeText(context, "PK Fun Clash lobby opened", Toast.LENGTH_SHORT).show()
                                    onOpenEvents()
                                },
                                onDismiss = { showPkWidget = false }
                            ) {
                                PkFunClashArt()
                            }
                        }
                        if (showTowerWidget) {
                            FloatingWidget(
                                onClick = { showTreasureSheet = true },
                                showRedDot = true
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    TealTowerWidgetArt()
                                    NavyEnvelopePromoArt(modifier = Modifier.size(34.dp))
                                }
                            }
                        }
                    }
                }

                if (showEmojiBar) {
                    VoiceRoomEmojiStrip(
                        onSelectEmoji = { emoji ->
                            scope.launch {
                                val res = repository.sendRoomMessage(
                                    roomId = room.id,
                                    sender = currentUser,
                                    type = RoomMessageType.EMOJI,
                                    body = emoji
                                )
                                if (res.isFailure) {
                                    Toast.makeText(context, res.exceptionOrNull()?.message ?: "Unable to send", Toast.LENGTH_SHORT).show()
                                }
                            }
                            showEmojiBar = false
                        },
                        onDismiss = { showEmojiBar = false }
                    )
                }

                VoiceRoomBottomControlBar(
                    isSeated = isSeated,
                    micEnabled = session.micEnabled,
                    mutedByAdmin = session.mutedByAdmin,
                    speakerMuted = session.speakerMuted,
                    banTextForMe = room.banTextChat && !isAdmin,
                    banPhotoForMe = room.banPhotoChat && !isAdmin,
                    onToggleMic = {
                        val hasMic = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (!hasMic && isSeated) {
                            pendingSeatToClaim = null
                            recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        } else {
                            sessionManager.toggleSelfMic()
                        }
                    },
                    onToggleSpeaker = { sessionManager.toggleSpeakerMute() },
                    onPickPhoto = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onOpenEmojiBar = { showEmojiBar = !showEmojiBar },
                    onSendMessage = { text ->
                        scope.launch {
                            val res = repository.sendRoomMessage(
                                roomId = room.id,
                                sender = currentUser,
                                type = RoomMessageType.TEXT,
                                body = text
                            )
                            if (res.isFailure) {
                                Toast.makeText(context, res.exceptionOrNull()?.message ?: "Message blocked", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onOpenGiftSheet = { showGiftSheet = true },
                    onOpenTreasureChest = { showTreasureSheet = true },
                    onOpenMoreTools = { showTopSheet = true }
                )
            }

            // Top-anchored "⋯" sheet overlay
            if (showTopSheet) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.scrim)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { showTopSheet = false }
                        )
                )
            }
            AnimatedVisibility(
                visible = showTopSheet,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                VoiceRoomTopMenuSheet(
                    room = room,
                    isOwner = isOwner,
                    isAdmin = isAdmin,
                    activeAudioRoute = session.activeAudioRoute,
                    onSelectMode = { mode ->
                        scope.launch {
                            repository.updateRoomSettings(roomId = room.id, roomMode = mode)
                        }
                    },
                    onSelectTag = { cat ->
                        scope.launch {
                            repository.updateRoomSettings(roomId = room.id, categoryTag = cat)
                        }
                    },
                    onInviteFriends = {
                        showTopSheet = false
                        if (onOpenInviteFriends != null) {
                            onOpenInviteFriends()
                        } else {
                            showInviteFallbackSheet = true
                        }
                    },
                    onReportRoom = {
                        showTopSheet = false
                        showReportDialog = true
                    },
                    onExitRoom = {
                        showTopSheet = false
                        sessionManager.requestLeaveConfirm()
                    },
                    onOpenSettings = {
                        showTopSheet = false
                        onOpenSettings()
                    },
                    onOpenAudioRoute = {
                        showTopSheet = false
                        showAudioRouteSheet = true
                    }
                )
            }
        }
    }

    // S11 Room Info Sheet (+ Online Members)
    if (showRoomInfoSheet) {
        RoomInfoSheet(
            room = room,
            members = members,
            seats = seats,
            currentUserId = currentUser.id,
            conversations = conversations,
            startWithMembersSheet = openOnlineUsersDirectly,
            onDismiss = { showRoomInfoSheet = false },
            onOpenSettings = onOpenSettings,
            onOpenUserProfile = { uid, name, avatar ->
                showRoomInfoSheet = false
                onOpenUserProfile(uid, name, avatar)
            },
            onShareToChat = { conv -> onShareToChat(conv, room) },
            onAdminInviteToSeat = { targetUid, targetName ->
                scope.launch { repository.adminInviteUserToSeat(room.id, targetUid, targetName) }
            },
            onAdminMuteMember = { seatIndex, muted, targetName ->
                scope.launch { repository.adminMuteSeat(room.id, seatIndex, muted, targetName) }
            },
            onAdminRemoveFromSeat = { seatIndex, targetName ->
                scope.launch { repository.adminRemoveFromSeat(room.id, seatIndex, targetName) }
            },
            onAdminToggleRole = { targetUid, makeAdmin ->
                scope.launch { repository.toggleAdminRole(room.id, targetUid, makeAdmin) }
            },
            onAdminKickBan = { targetUid, targetName, seatIdx ->
                scope.launch { repository.adminKickAndBanUser(room.id, targetUid, targetName, "Removed by room admin", seatIdx) }
            }
        )
    }

    // S15 Interactive User Popup Modal
    userPopupTarget?.let { target ->
        UserPopup(
            name = target.name,
            userId = target.userId.ifBlank { "599 229 233" },
            avatarUrl = target.avatarUrl,
            isFemale = false,
            level = 2,
            familyName = "FAMILY",
            onDismiss = { userPopupTarget = null },
            onCopyId = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("User ID", target.userId))
                Toast.makeText(context, "Copied ID", Toast.LENGTH_SHORT).show()
            },
            onMessageClick = {
                userPopupTarget = null
                onOpenUserProfile(target.userId, target.name, target.avatarUrl)
            },
            onGiftClick = {
                userPopupTarget = null
                showGiftSheet = true
            },
            onMuteClick = {
                val idx = target.seatIndex
                if (isAdmin && idx != null) {
                    scope.launch {
                        repository.adminMuteSeat(room.id, idx, !target.isMuted, target.name)
                    }
                    Toast.makeText(context, if (target.isMuted) "Unmuted ${target.name}" else "Muted ${target.name}", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Host/Admin mic moderation required", Toast.LENGTH_SHORT).show()
                }
                userPopupTarget = null
            },
            onLiftUpClick = {
                val idx = target.seatIndex
                if (isAdmin && idx != null) {
                    scope.launch { repository.adminRemoveFromSeat(room.id, idx, target.name) }
                } else if (isAdmin) {
                    scope.launch { repository.adminInviteUserToSeat(room.id, target.userId, target.name) }
                } else {
                    Toast.makeText(context, "Invited ${target.name} to speaker", Toast.LENGTH_SHORT).show()
                }
                userPopupTarget = null
            },
            onChangeUserClick = {
                val nextMember = members.firstOrNull { it.userId != target.userId && it.userId.isNotBlank() }
                if (nextMember != null) {
                    val seat = seats.find { it.occupantId == nextMember.userId }
                    userPopupTarget = RoomPopupTarget(
                        userId = nextMember.userId,
                        name = nextMember.name,
                        avatarUrl = nextMember.avatarUrl,
                        seatIndex = seat?.seatIndex,
                        isMuted = seat?.mutedByAdmin == true
                    )
                } else {
                    userPopupTarget = null
                }
            },
            onMoreClick = {
                val uid = target.userId
                val name = target.name
                val avatar = target.avatarUrl
                userPopupTarget = null
                onOpenUserProfile(uid, name, avatar)
            }
        )
    }

    // Room Gift Sheet
    if (showGiftSheet) {
        val gifts = remember {
            listOf(
                Triple("Cyan Crown", 49L, YukiIconName.FEED_CROWN),
                Triple("Star Wand", 99L, YukiIconName.FEED_EVENTS_STAR),
                Triple("Gift Pack", 299L, YukiIconName.VOICE_PROMO_GIFT_299),
                Triple("Mystery Box", 499L, YukiIconName.TREASURE_CHEST)
            )
        }
        SpecBottomSheet(onDismiss = { showGiftSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Send Room Gift",
                        fontFamily = NunitoFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SpecNavy,
                        modifier = Modifier.weight(1f)
                    )
                    CoinPill(balance = coinBalance.toString(), onClick = {})
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gifts.forEach { (label, cost, icon) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SpecBgAlt,
                            border = BorderStroke(1.dp, SpecCardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    if (onSpendCoins(cost)) {
                                        scope.launch {
                                            repository.sendRoomMessage(
                                                roomId = room.id,
                                                sender = currentUser,
                                                type = RoomMessageType.GIFT,
                                                body = "Sent $label",
                                                giftName = label,
                                                giftValue = cost.toInt()
                                            )
                                        }
                                        showGiftSheet = false
                                        Toast.makeText(context, "Sent $label!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Not enough coins", Toast.LENGTH_SHORT).show()
                                    }
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AppIcon(name = icon, contentDescription = label, size = 28.dp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(label, fontFamily = PoppinsFontFamily, fontSize = 11.sp, color = SpecNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("$cost", fontFamily = PoppinsFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SpecGoldCoin)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Treasure Chest Rewards Sheet
    if (showTreasureSheet) {
        SpecModal(onDismiss = { showTreasureSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppIcon(name = YukiIconName.TREASURE_CHEST, contentDescription = null, size = 44.dp)
                Text(
                    text = "Room Treasure Chest",
                    fontFamily = NunitoFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SpecNavy
                )
                Text(
                    text = "Stay on mic or chat with friends to unlock daily room coin chests.",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 13.sp,
                    color = SpecSlate
                )
                PrimaryButton(
                    text = "Claim Bonus",
                    variant = PrimaryButtonVariant.CYAN,
                    onClick = {
                        showTreasureSheet = false
                        Toast.makeText(context, "Daily room activity tracked!", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }

    // Host Profile Dialog
    if (hostCardProfileOpen) {
        YukiDialog(
            onDismissRequest = { hostCardProfileOpen = false },
            title = room.ownerName,
            message = room.description.ifBlank { "Host of ${room.title}" },
            confirmText = "View Profile",
            cancelText = "Close",
            onConfirm = {
                hostCardProfileOpen = false
                onOpenUserProfile(room.ownerId, room.ownerName, room.ownerAvatar)
            }
        ) {
            YukiAvatar(
                imageUrl = room.ownerAvatar,
                name = room.ownerName,
                size = 64.dp
            )
        }
    }

    // Self / Empty-Locked Seat Action Dialog
    selectedSeatForAction?.let { seat ->
        AlertDialog(
            onDismissRequest = { selectedSeatForAction = null },
            containerColor = SpecBg,
            title = {
                Text(
                    text = if (seat.isOccupied) "${seat.occupantName} (Seat #${seat.seatIndex + 1})" else "Seat #${seat.seatIndex + 1}",
                    style = typo.heading17,
                    color = SpecNavy
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (seat.isOccupied && seat.occupantId == currentUser.id) {
                        TextButton(onClick = {
                            sessionManager.toggleSelfMic()
                            selectedSeatForAction = null
                        }) {
                            Text(if (session.micEnabled) "Mute My Mic" else "Unmute My Mic", color = SpecCyan)
                        }
                        TextButton(onClick = {
                            sessionManager.leaveCurrentSeat()
                            selectedSeatForAction = null
                        }) {
                            Text("Leave Seat", color = SpecOrange)
                        }
                    } else if (seat.isOccupied) {
                        TextButton(onClick = {
                            val uid = seat.occupantId
                            val name = seat.occupantName
                            val avatar = seat.occupantAvatar
                            selectedSeatForAction = null
                            onOpenUserProfile(uid, name, avatar)
                        }) {
                            Text("View Profile", color = SpecNavy)
                        }
                        if (isAdmin && seat.occupantId != room.ownerId) {
                            TextButton(onClick = {
                                scope.launch {
                                    repository.adminMuteSeat(room.id, seat.seatIndex, !seat.mutedByAdmin, seat.occupantName)
                                }
                                selectedSeatForAction = null
                            }) {
                                Text(if (seat.mutedByAdmin) "Allow Speaker Unmute" else "Mute Speaker", color = SpecNavy)
                            }
                            TextButton(onClick = {
                                scope.launch { repository.adminRemoveFromSeat(room.id, seat.seatIndex, seat.occupantName) }
                                selectedSeatForAction = null
                            }) {
                                Text("Remove from Seat", color = SpecOrange)
                            }
                            TextButton(onClick = {
                                scope.launch { repository.adminKickAndBanUser(room.id, seat.occupantId, seat.occupantName, "Removed by admin", seat.seatIndex) }
                                selectedSeatForAction = null
                            }) {
                                Text("Kick & Ban from Room", color = SpecRed)
                            }
                        }
                    }

                    if (isAdmin && !seat.isOccupied) {
                        TextButton(onClick = {
                            scope.launch { repository.adminLockSeat(room.id, seat.seatIndex, !seat.locked) }
                            selectedSeatForAction = null
                        }) {
                            Text(if (seat.locked) "Unlock Seat" else "Lock Seat", color = SpecCyan)
                        }
                    } else if (!seat.isOccupied && seat.locked && !isAdmin) {
                        Text("This seat is currently locked by the host.", style = typo.body14, color = SpecSlate)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedSeatForAction = null }) {
                    Text("Close", color = SpecCyan)
                }
            }
        )
    }

    // Audio Output Route Dialog
    if (showAudioRouteSheet) {
        AlertDialog(
            onDismissRequest = { showAudioRouteSheet = false },
            containerColor = SpecBg,
            title = { Text("Audio Output Route", style = typo.heading17, color = SpecNavy) },
            text = {
                Column {
                    session.availableAudioRoutes.forEach { route ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    sessionManager.selectAudioRoute(route)
                                    showAudioRouteSheet = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = session.activeAudioRoute == route,
                                onClick = {
                                    sessionManager.selectAudioRoute(route)
                                    showAudioRouteSheet = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = SpecCyan)
                            )
                            Text(route.label, style = typo.body14, color = SpecNavy)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAudioRouteSheet = false }) {
                    Text("Done", color = SpecCyan)
                }
            }
        )
    }

    // Fallback Invite Sheet (when callback not provided)
    if (showInviteFallbackSheet) {
        ModalBottomSheet(
            onDismissRequest = { showInviteFallbackSheet = false },
            containerColor = SpecBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Invite Friends", style = typo.heading17, color = SpecNavy)
                if (conversations.isEmpty()) {
                    Text("No active chats yet.", style = typo.body14, color = SpecSlate)
                } else {
                    conversations.take(8).forEach { conv ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onShareToChat(conv, room)
                                    showInviteFallbackSheet = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            YukiAvatar(imageUrl = conv.avatarUrl, name = conv.title, size = 40.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(conv.title, style = typo.body16, color = SpecNavy, modifier = Modifier.weight(1f))
                            Text("Invite", style = typo.body14.copy(fontWeight = FontWeight.SemiBold), color = SpecCyan)
                        }
                    }
                }
            }
        }
    }

    if (showGuidelinesDialog) {
        YukiDialog(
            onDismissRequest = { showGuidelinesDialog = false },
            title = "Regulations Of The Voice Room",
            message = "Keep conversations respectful, avoid harassment or spam, and report violations via the room menu.",
            confirmText = "Got it",
            cancelText = "Close",
            onConfirm = { showGuidelinesDialog = false }
        )
    }

    if (showMicRationaleDialog || session.micPermissionDenied) {
        YukiDialog(
            onDismissRequest = { showMicRationaleDialog = false },
            title = "Microphone access",
            message = "Microphone access lets you speak when holding a stage seat in Voice Rooms.",
            confirmText = "Open Settings",
            cancelText = "Not now",
            onConfirm = {
                showMicRationaleDialog = false
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            }
        )
    }

    if (showReportDialog) {
        ReportRoomDialog(
            targetName = room.title,
            onSubmitReport = { reason, details ->
                showReportDialog = false
                scope.launch {
                    val res = repository.reportRoomOrUser(room.id, room.id, reason, details)
                    Toast.makeText(
                        context,
                        if (res.isSuccess) "Report submitted" else "Unable to submit report",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onDismiss = { showReportDialog = false }
        )
    }
}

@Composable
private fun VoiceRoomTopMenuSheet(
    room: VoiceRoom,
    isOwner: Boolean,
    isAdmin: Boolean,
    activeAudioRoute: AudioRouteType,
    onSelectMode: (RoomMode) -> Unit,
    onSelectTag: (RoomCategory) -> Unit,
    onInviteFriends: () -> Unit,
    onReportRoom: () -> Unit,
    onExitRoom: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAudioRoute: () -> Unit
) {
    Surface(
        color = SpecRoomBg,
        shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp),
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .displayCutoutPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isOwner) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Room mode",
                        fontFamily = PoppinsFontFamily,
                        fontSize = 12.sp,
                        color = Color(0xFF9EA2B3)
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoomMode.gridModes.forEach { mode ->
                            val selected = room.modeEnum() == mode
                            Surface(
                                shape = CircleShape,
                                color = if (selected) Color(0xFF3E404C) else Color(0xFF31323A),
                                border = if (selected) BorderStroke(1.dp, SpecCyan) else null,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onSelectMode(mode) }
                            ) {
                                Text(
                                    text = mode.wireValue,
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoomCategory.selectableTags.forEach { cat ->
                            val selected = room.categoryEnum() == cat
                            Surface(
                                shape = CircleShape,
                                color = if (selected) SpecCyan.copy(alpha = 0.2f) else Color(0xFF31323A),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) SpecCyan else Color(0xFF454752)
                                ),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onSelectTag(cat) }
                            ) {
                                Text(
                                    text = cat.displayLabel,
                                    fontFamily = PoppinsFontFamily,
                                    fontSize = 12.sp,
                                    color = if (selected) SpecCyan else Color(0xFFB5B8C6),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Room function",
                    fontFamily = PoppinsFontFamily,
                    fontSize = 12.sp,
                    color = Color(0xFF9EA2B3)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TopSheetFunctionItem(
                        icon = YukiIconName.PERSON_ADD,
                        label = "Invite Friends",
                        onClick = onInviteFriends,
                        modifier = Modifier.weight(1f)
                    )
                    TopSheetFunctionItem(
                        icon = YukiIconName.FLAG_OUTLINE,
                        label = "Report Room",
                        onClick = onReportRoom,
                        modifier = Modifier.weight(1f)
                    )
                    TopSheetFunctionItem(
                        icon = YukiIconName.POWER_OFF,
                        label = "Exit",
                        tint = SpecRed,
                        onClick = onExitRoom,
                        modifier = Modifier.weight(1f)
                    )
                    if (isAdmin) {
                        TopSheetFunctionItem(
                            icon = YukiIconName.SETTINGS_GEAR,
                            label = "Settings",
                            onClick = onOpenSettings,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        TopSheetFunctionItem(
                            icon = YukiIconName.SPEAKER_WAVES,
                            label = activeAudioRoute.label,
                            onClick = onOpenAudioRoute,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopSheetFunctionItem(
    icon: YukiIconName,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.White
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0xFF33343B)),
            contentAlignment = Alignment.Center
        ) {
            AppIcon(
                name = icon,
                contentDescription = label,
                tint = tint,
                size = 20.dp
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontFamily = PoppinsFontFamily,
            fontSize = 11.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
