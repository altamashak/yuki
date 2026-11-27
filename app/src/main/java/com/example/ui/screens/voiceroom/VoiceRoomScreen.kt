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
import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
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
    onOpenGoldShop: () -> Unit = {},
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
    val canEditRoom = isOwner || room.hasAdminPermission(currentUser.id, AdminPermission.EDIT_ROOM)
    val isSeated = session.currentUserSeatIndex != null
    val isEnded = session.sessionState == OwnerSessionState.ENDED

    SystemBarsEffect(darkIcons = false)

    // Back / Tab Navigation ONLY minimises; NEVER disconnects (§5.2)
    BackHandler {
        if (!isEnded) {
            sessionManager.minimiseRoom()
            onMinimise()
        } else {
            sessionManager.leaveActiveRoom()
            onMinimise()
        }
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

    // Track bottom scroll position for smart auto-scroll vs "New messages" chip (§4.6)
    val isAtBottom by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            layoutInfo.totalItemsCount == 0 || lastVisible >= layoutInfo.totalItemsCount - 2
        }
    }
    var unseenMessageCount by remember { mutableIntStateOf(0) }
    var lastSeenSize by remember { mutableIntStateOf(messages.size) }
    LaunchedEffect(messages.size) {
        if (messages.size > lastSeenSize) {
            if (isAtBottom) {
                unseenMessageCount = 0
                if (messages.isNotEmpty()) {
                    listState.animateScrollToItem(messages.lastIndex)
                }
            } else {
                unseenMessageCount += (messages.size - lastSeenSize)
            }
        }
        lastSeenSize = messages.size
    }
    LaunchedEffect(isAtBottom) {
        if (isAtBottom) unseenMessageCount = 0
    }

    var showRoomInfoSheet by remember { mutableStateOf(false) }
    var openMemberTab by remember { mutableStateOf(MemberListTab.ONLINE) }
    var openOnlineUsersDirectly by remember { mutableStateOf(false) }
    var isFollowingRoom by remember { mutableStateOf(false) }
    var isJoinedMember by remember(isOwner) { mutableStateOf(isOwner) }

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

    val themeBg = room.backgroundEnum()
    val isCharcoalBg = themeBg == RoomBackground.BRIEF || themeBg == RoomBackground.MIST
    val headerPillColor = if (isCharcoalBg) SpecRoomCardDark else Color.Black.copy(alpha = 0.22f)
    val hasSecondaryChip = session.sessionState == OwnerSessionState.LIVE_ADMIN_HOSTING ||
        room.hasPk || room.roomTag.isNotBlank()

    RoomBackgroundCanvas(
        background = themeBg,
        modifier = modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (session.connectionHealth == ConnectionHealth.RECONNECTING && !isEnded) {
                    Surface(
                        color = SpecMembersFg.copy(alpha = 0.92f),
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
                                fontFamily = FigtreeFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }
                }

                // §4.3 Exact Top Bar:
                // Back chevron (48dp) | 32dp capsule (cover + diamond + title + Category ID) | Follow pill | "–" 26dp | Count 27dp | Three-dots
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (session.connectionHealth != ConnectionHealth.RECONNECTING || isEnded) {
                                Modifier.statusBarsPadding().displayCutoutPadding()
                            } else Modifier
                        )
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (!isEnded) sessionManager.minimiseRoom()
                            onMinimise()
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("voice_room_minimise_button")
                    ) {
                        AppIcon(
                            name = YukiIconName.BACK_CHEVRON,
                            contentDescription = "Minimize room",
                            tint = Color.White,
                            size = 18.dp
                        )
                    }

                    // 32dp translucent room title capsule
                    Surface(
                        shape = CircleShape,
                        color = headerPillColor,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .height(34.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !isEnded) {
                                openOnlineUsersDirectly = false
                                showRoomInfoSheet = true
                            }
                            .testTag("voice_room_header_info_trigger")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            YukiCoverImage(
                                imageUrl = room.coverUrl,
                                contentDescription = room.title,
                                size = 26.dp,
                                cornerRadius = 13.dp
                            )
                            CyanLevelDiamond(level = room.roomLevel, size = 16.dp)
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = room.title,
                                        fontFamily = FigtreeFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (room.hasPassword) {
                                        AppIcon(
                                            name = YukiIconName.LOCK_OUTLINE,
                                            contentDescription = "Locked",
                                            tint = SpecPrimaryCyan,
                                            size = 11.dp
                                        )
                                    }
                                }
                                Text(
                                    text = "${room.categoryEnum().displayLabel} ID:${room.publicRoomId}",
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 9.sp,
                                    lineHeight = 11.sp,
                                    color = Color.White.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Follow cyan heart pill for non-members/non-owner
                    if (!isOwner && !isFollowingRoom) {
                        Surface(
                            shape = CircleShape,
                            color = SpecPrimaryCyan,
                            modifier = Modifier
                                .height(27.dp)
                                .clip(CircleShape)
                                .clickable(enabled = !isEnded) {
                                    isFollowingRoom = true
                                    Toast.makeText(context, "Followed ${room.title}", Toast.LENGTH_SHORT).show()
                                }
                                .testTag("voice_room_header_follow_pill")
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Follow",
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    // "–" 26dp minimise circle (in 38dp hit wrapper)
                    Box(
                        modifier = Modifier
                            .size(34.dp, 44.dp)
                            .clickable(enabled = !isEnded) {
                                sessionManager.minimiseRoom()
                                onMinimise()
                            }
                            .testTag("voice_room_dash_minimise"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(headerPillColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "–",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Online count 27dp pill -> opens Member List sheet to Online tab
                    Surface(
                        shape = CircleShape,
                        color = headerPillColor,
                        modifier = Modifier
                            .height(27.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !isEnded) {
                                openMemberTab = MemberListTab.ONLINE
                                openOnlineUsersDirectly = true
                                showRoomInfoSheet = true
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            AppIcon(
                                name = YukiIconName.PERSON_COUNT,
                                contentDescription = "Online members",
                                tint = Color.White,
                                size = 12.dp
                            )
                            Text(
                                text = "${members.size.coerceAtLeast(1)}",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }
                    }

                    // Three-dots overflow
                    IconButton(
                        onClick = { showTopSheet = true },
                        enabled = !isEnded,
                        modifier = Modifier
                            .size(44.dp)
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

                // Secondary Header Chips (Admin managing / Room tag / Group)
                if (hasSecondaryChip) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (session.sessionState == OwnerSessionState.LIVE_ADMIN_HOSTING) {
                            Surface(
                                color = SpecOwnerBg.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, SpecOwnerFg),
                                shape = CircleShape,
                                modifier = Modifier.testTag("admin_managing_chip")
                            ) {
                                Text(
                                    text = "Admin managing",
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = SpecOwnerFg,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = headerPillColor,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(enabled = !isEnded) {
                                    openMemberTab = MemberListTab.MEMBERS
                                    openOnlineUsersDirectly = true
                                    showRoomInfoSheet = true
                                }
                        ) {
                            Text(
                                text = room.roomTag.ifBlank { "Group" },
                                fontFamily = FigtreeFontFamily,
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.88f),
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Owner Departure / Admin Handover / Closing Countdown Banner (§5.4)
                session.bannerState?.let { banner ->
                    val isClosing = banner.type == RoomBannerType.CLOSING_COUNTDOWN
                    Surface(
                        color = if (isClosing) SpecAmberPending.copy(alpha = 0.94f) else SpecRoomCardDark,
                        border = BorderStroke(1.dp, if (isClosing) SpecAmberPending else SpecOwnerFg),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                            .testTag(
                                if (isClosing) "room_closing_banner" else "room_handover_banner"
                            )
                    ) {
                        Text(
                            text = banner.message,
                            fontFamily = FigtreeFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }

                // 9- or 10-Seat Stage (§4.4–§4.5)
                VoiceRoomSeatStage(
                    room = room,
                    seats = seats,
                    speakingLevels = session.speakingLevels,
                    currentUserId = currentUser.id,
                    ownerReconnecting = session.ownerPresence == OwnerPresenceStatus.RECONNECTING,
                    ownerLeft = session.ownerPresence == OwnerPresenceStatus.LEFT,
                    hasSecondaryChip = hasSecondaryChip,
                    onTopHostClick = {
                        if (isEnded) return@VoiceRoomSeatStage
                        if (session.ownerPresence != OwnerPresenceStatus.LEFT) {
                            userPopupTarget = RoomPopupTarget(
                                userId = room.ownerId,
                                name = room.ownerName,
                                avatarUrl = room.ownerAvatar,
                                seatIndex = null,
                                isMuted = false
                            )
                        }
                    },
                    onPartnerSeatClick = {
                        if (isEnded) return@VoiceRoomSeatStage
                        if (room.partnerSeatUserId.isNotBlank()) {
                            userPopupTarget = RoomPopupTarget(
                                userId = room.partnerSeatUserId,
                                name = room.partnerSeatUserName,
                                avatarUrl = room.partnerSeatUserAvatar,
                                seatIndex = null,
                                isMuted = false
                            )
                        } else if (isAdmin) {
                            Toast.makeText(context, "Invite a partner via Online Members", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onSeatClick = { seat ->
                        if (isEnded) return@VoiceRoomSeatStage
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
                    }
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Live Messages Stream + Right-rail promo widgets (§4.6)
                val feedFadeModifier = if (!isCharcoalBg) {
                    Modifier
                        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                        .drawWithContent {
                            drawContent()
                            drawRect(
                                brush = Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.14f to Color.Black,
                                    1f to Color.Black
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                } else Modifier

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(feedFadeModifier)
                            .padding(start = 12.dp, end = 66.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(messages, key = { it.id }) { msg ->
                            VoiceRoomMessageRow(
                                message = msg,
                                roomOwnerId = room.ownerId,
                                adminUids = room.adminUids,
                                showCardBackground = isCharcoalBg,
                                onGuidelineClick = { showGuidelinesDialog = true },
                                onSenderClick = {
                                    if (!isEnded && msg.senderId.isNotBlank()) {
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

                    // "New messages" chip when scrolled up
                    if (unseenMessageCount > 0) {
                        Surface(
                            color = SpecPrimaryCyan,
                            shape = CircleShape,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 14.dp, bottom = 10.dp)
                                .clip(CircleShape)
                                .clickable {
                                    unseenMessageCount = 0
                                    if (messages.isNotEmpty()) {
                                        scope.launch { listState.animateScrollToItem(messages.lastIndex) }
                                    }
                                }
                                .testTag("voice_room_new_messages_chip")
                        ) {
                            Text(
                                text = "New messages",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Right-rail floating widgets (PK Fun Clash, Teal Tower, Navy Envelope)
                    if (!isEnded) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 10.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (showPkWidget) {
                                FloatingWidget(
                                    onClick = { onOpenEvents() },
                                    onDismiss = { showPkWidget = false }
                                ) {
                                    PkFunClashArt()
                                }
                            }
                            if (showTowerWidget) {
                                FloatingWidget(
                                    onClick = { showTreasureSheet = true },
                                    showRedDot = false
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        TealTowerWidgetArt()
                                        NavyEnvelopePromoArt(modifier = Modifier.size(34.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                if (showEmojiBar && !isEnded) {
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
                    enabled = !isEnded,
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

            // ENDED Room State Overlay (§5.4)
            if (isEnded) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.72f))
                        .clickable(enabled = false) {}
                        .testTag("room_ended_overlay"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = SpecRoomCardDark,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, SpecRoomRaisedRim),
                        modifier = Modifier
                            .padding(horizontal = 32.dp)
                            .widthIn(max = 360.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AppIcon(
                                name = YukiIconName.POWER_GLYPH,
                                contentDescription = null,
                                tint = SpecPrimaryCyan,
                                size = 34.dp
                            )
                            Text(
                                text = "This room has ended",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Audio has been disconnected. You can browse active Voice Rooms.",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 13.sp,
                                color = Color(0xFF9D9EA3)
                            )
                            Button(
                                onClick = {
                                    sessionManager.leaveActiveRoom()
                                    onMinimise()
                                },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = SpecPrimaryCyan),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("room_ended_back_button")
                            ) {
                                Text(
                                    text = "Back to rooms",
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // Top-anchored "⋯" sheet overlay
            if (showTopSheet && !isEnded) {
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
                visible = showTopSheet && !isEnded,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                VoiceRoomTopMenuSheet(
                    room = room,
                    isOwner = isOwner,
                    canEditRoom = canEditRoom,
                    banPhotoForMe = room.banPhotoChat && !isAdmin,
                    activeAudioRoute = session.activeAudioRoute,
                    onSelectMode = { mode ->
                        scope.launch { repository.updateRoomSettings(roomId = room.id, roomMode = mode) }
                    },
                    onSelectTag = { cat ->
                        scope.launch { repository.updateRoomSettings(roomId = room.id, categoryTag = cat) }
                    },
                    onInviteFriends = {
                        showTopSheet = false
                        if (onOpenInviteFriends != null) onOpenInviteFriends() else showInviteFallbackSheet = true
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
                    onPickPhoto = {
                        showTopSheet = false
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onOpenTreasureChest = {
                        showTopSheet = false
                        showTreasureSheet = true
                    },
                    onOpenAudioRoute = {
                        showTopSheet = false
                        showAudioRouteSheet = true
                    }
                )
            }
        }
    }

    // R01–R03 Room Info Sheet (+ Tabbed Online/Members List)
    if (showRoomInfoSheet) {
        RoomInfoSheet(
            room = room,
            members = members,
            seats = seats,
            currentUserId = currentUser.id,
            conversations = conversations,
            isFollowingRoom = isFollowingRoom,
            isJoinedMember = isJoinedMember,
            onToggleFollowRoom = { isFollowingRoom = !isFollowingRoom },
            onJoinMembership = {
                isJoinedMember = true
                Toast.makeText(context, "Joined ${room.title}", Toast.LENGTH_SHORT).show()
            },
            onLeaveMembership = { isJoinedMember = false },
            startWithMembersSheet = openOnlineUsersDirectly,
            initialMemberTab = openMemberTab,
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

    // Interactive User Popup Modal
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
                if (isAdmin && idx != null && room.hasAdminPermission(currentUser.id, AdminPermission.MODERATE_AUDIO)) {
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
                if (isAdmin && idx != null && room.hasAdminPermission(currentUser.id, AdminPermission.MANAGE_SEATS)) {
                    scope.launch { repository.adminRemoveFromSeat(room.id, idx, target.name) }
                } else if (isAdmin && room.hasAdminPermission(currentUser.id, AdminPermission.MANAGE_SEATS)) {
                    scope.launch { repository.adminInviteUserToSeat(room.id, target.userId, target.name) }
                } else {
                    Toast.makeText(context, "Seat permission required", Toast.LENGTH_SHORT).show()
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

    // §4.6 Dark Gift Sheet (#212227, 4-col grid, 1.5dp #00CCF9 border, quantity selector, "Top up" -> Gold Shop)
    if (showGiftSheet) {
        val gifts = remember {
            listOf(
                Triple("Cyan Crown", 49L, YukiIconName.FEED_CROWN),
                Triple("Star Wand", 99L, YukiIconName.FEED_EVENTS_STAR),
                Triple("Gift Pack", 299L, YukiIconName.VOICE_PROMO_GIFT_299),
                Triple("Mystery Box", 499L, YukiIconName.TREASURE_CHEST)
            )
        }
        var selectedGiftIdx by remember { mutableIntStateOf(0) }
        var quantity by remember { mutableIntStateOf(1) }

        ModalBottomSheet(
            onDismissRequest = { showGiftSheet = false },
            containerColor = SpecRoomCardDark,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 6.dp)
                        .size(width = 36.dp, height = 4.dp)
                        .background(SpecRoomRaisedRim, CircleShape)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Send Room Gift",
                        fontFamily = FigtreeFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = SpecRoomCharcoal,
                        shape = CircleShape,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                showGiftSheet = false
                                onOpenGoldShop()
                            }
                            .testTag("gift_sheet_top_up")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            AppIcon(
                                name = YukiIconName.GOLD_COIN_SINGLE,
                                contentDescription = null,
                                size = 16.dp
                            )
                            Text(
                                text = "$coinBalance",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Top up",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = SpecPrimaryCyan
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gifts.forEachIndexed { idx, (label, cost, icon) ->
                        val selected = selectedGiftIdx == idx
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SpecRoomCharcoal,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 0.5.dp,
                                color = if (selected) SpecPrimaryCyan else SpecRoomRaisedRim
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedGiftIdx = idx }
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AppIcon(name = icon, contentDescription = label, size = 28.dp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = label,
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    AppIcon(name = YukiIconName.GOLD_COIN_SINGLE, contentDescription = null, size = 11.dp)
                                    Text(
                                        text = "$cost",
                                        fontFamily = FigtreeFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SpecSystemYellow
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1, 5, 10).forEach { q ->
                        val qSelected = quantity == q
                        Surface(
                            color = if (qSelected) SpecPrimaryCyan.copy(alpha = 0.20f) else SpecRoomCharcoal,
                            border = BorderStroke(1.dp, if (qSelected) SpecPrimaryCyan else SpecRoomRaisedRim),
                            shape = CircleShape,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { quantity = q }
                        ) {
                            Text(
                                text = "x$q",
                                fontFamily = FigtreeFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (qSelected) SpecPrimaryCyan else Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    val (label, cost, _) = gifts[selectedGiftIdx]
                    val totalCost = cost * quantity
                    Button(
                        onClick = {
                            if (onSpendCoins(totalCost)) {
                                scope.launch {
                                    repository.sendRoomMessage(
                                        roomId = room.id,
                                        sender = currentUser,
                                        type = RoomMessageType.GIFT,
                                        body = "Sent $label x$quantity",
                                        giftName = "$label x$quantity",
                                        giftValue = totalCost.toInt()
                                    )
                                }
                                showGiftSheet = false
                                Toast.makeText(context, "Sent $label x$quantity!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Insufficient Gold balance", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = SpecPrimaryCyan),
                        modifier = Modifier.heightIn(min = 40.dp)
                    ) {
                        Text(
                            text = "Send",
                            fontFamily = FigtreeFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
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
                    color = SpecTextPrimaryDark
                )
                Text(
                    text = "Stay on mic or chat with friends to unlock daily room activity rewards.",
                    fontFamily = FigtreeFontFamily,
                    fontSize = 13.sp,
                    color = SpecTextMutedContrast
                )
                PrimaryButton(
                    text = "OK",
                    variant = PrimaryButtonVariant.CYAN,
                    onClick = { showTreasureSheet = false }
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
            YukiAvatar(imageUrl = room.ownerAvatar, name = room.ownerName, size = 64.dp)
        }
    }

    // Self / Occupied / Locked Seat Action Dialog (includes non-destructive Away "Leave" toggle)
    selectedSeatForAction?.let { seat ->
        val isSelfAway = currentUser.id in room.awayUserIds
        AlertDialog(
            onDismissRequest = { selectedSeatForAction = null },
            containerColor = SpecBg,
            title = {
                Text(
                    text = if (seat.isOccupied) seat.occupantName else "Open Seat",
                    style = typo.heading17,
                    color = SpecTextPrimaryDark
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (seat.isOccupied && seat.occupantId == currentUser.id) {
                        TextButton(onClick = {
                            sessionManager.toggleSelfMic()
                            selectedSeatForAction = null
                        }) {
                            Text(if (session.micEnabled) "Mute My Mic" else "Unmute My Mic", color = SpecPrimaryCyan)
                        }
                        TextButton(onClick = {
                            scope.launch { repository.setUserAwayStatus(room.id, currentUser.id, !isSelfAway) }
                            selectedSeatForAction = null
                        }) {
                            Text(
                                text = if (isSelfAway) "Return to Seat" else "Step Away (Show Leave)",
                                color = SpecTextPrimaryDark
                            )
                        }
                        TextButton(onClick = {
                            sessionManager.leaveCurrentSeat()
                            selectedSeatForAction = null
                        }) {
                            Text("Leave Seat", color = SpecMembersFg)
                        }
                    } else if (seat.isOccupied) {
                        TextButton(onClick = {
                            val uid = seat.occupantId
                            val name = seat.occupantName
                            val avatar = seat.occupantAvatar
                            selectedSeatForAction = null
                            onOpenUserProfile(uid, name, avatar)
                        }) {
                            Text("View Profile", color = SpecTextPrimaryDark)
                        }
                        if (isAdmin && seat.occupantId != room.ownerId) {
                            if (room.hasAdminPermission(currentUser.id, AdminPermission.MODERATE_AUDIO)) {
                                TextButton(onClick = {
                                    scope.launch {
                                        repository.adminMuteSeat(room.id, seat.seatIndex, !seat.mutedByAdmin, seat.occupantName)
                                    }
                                    selectedSeatForAction = null
                                }) {
                                    Text(if (seat.mutedByAdmin) "Allow Speaker Unmute" else "Mute Speaker", color = SpecTextPrimaryDark)
                                }
                            }
                            if (room.hasAdminPermission(currentUser.id, AdminPermission.MANAGE_SEATS)) {
                                TextButton(onClick = {
                                    scope.launch { repository.adminRemoveFromSeat(room.id, seat.seatIndex, seat.occupantName) }
                                    selectedSeatForAction = null
                                }) {
                                    Text("Remove from Seat", color = SpecMembersFg)
                                }
                            }
                            if (room.hasAdminPermission(currentUser.id, AdminPermission.REMOVE_USERS)) {
                                TextButton(onClick = {
                                    scope.launch {
                                        repository.adminKickAndBanUser(room.id, seat.occupantId, seat.occupantName, "Removed by admin", seat.seatIndex)
                                    }
                                    selectedSeatForAction = null
                                }) {
                                    Text("Kick & Ban from Room", color = SpecBadgeRed)
                                }
                            }
                        }
                    }

                    if (isAdmin && !seat.isOccupied && room.hasAdminPermission(currentUser.id, AdminPermission.MANAGE_SEATS)) {
                        TextButton(onClick = {
                            scope.launch { repository.adminLockSeat(room.id, seat.seatIndex, !seat.locked) }
                            selectedSeatForAction = null
                        }) {
                            Text(if (seat.locked) "Unlock Seat" else "Lock Seat", color = SpecPrimaryCyan)
                        }
                    } else if (!seat.isOccupied && seat.locked && !isAdmin) {
                        Text("This seat is currently locked by the host.", style = typo.body14, color = SpecTextMutedContrast)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedSeatForAction = null }) {
                    Text("Close", color = SpecPrimaryCyan)
                }
            }
        )
    }

    if (showAudioRouteSheet) {
        AlertDialog(
            onDismissRequest = { showAudioRouteSheet = false },
            containerColor = SpecBg,
            title = { Text("Audio Output Route", style = typo.heading17, color = SpecTextPrimaryDark) },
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
                                colors = RadioButtonDefaults.colors(selectedColor = SpecPrimaryCyan)
                            )
                            Text(route.label, style = typo.body14, color = SpecTextPrimaryDark)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAudioRouteSheet = false }) {
                    Text("Done", color = SpecPrimaryCyan)
                }
            }
        )
    }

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
                Text("Invite Friends", style = typo.heading17, color = SpecTextPrimaryDark)
                if (conversations.isEmpty()) {
                    Text("No active chats yet.", style = typo.body14, color = SpecTextMutedContrast)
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
                            Text(conv.title, style = typo.body16, color = SpecTextPrimaryDark, modifier = Modifier.weight(1f))
                            Text("Invite", style = typo.body14.copy(fontWeight = FontWeight.SemiBold), color = SpecPrimaryCyan)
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
    canEditRoom: Boolean,
    banPhotoForMe: Boolean,
    activeAudioRoute: AudioRouteType,
    onSelectMode: (RoomMode) -> Unit,
    onSelectTag: (RoomCategory) -> Unit,
    onInviteFriends: () -> Unit,
    onReportRoom: () -> Unit,
    onExitRoom: () -> Unit,
    onOpenSettings: () -> Unit,
    onPickPhoto: () -> Unit,
    onOpenTreasureChest: () -> Unit,
    onOpenAudioRoute: () -> Unit
) {
    Surface(
        color = SpecRoomCardDark,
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
                        fontFamily = FigtreeFontFamily,
                        fontSize = 12.sp,
                        color = Color(0xFF9D9EA3)
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RoomMode.gridModes.forEach { mode ->
                            val selected = room.modeEnum() == mode
                            Surface(
                                shape = CircleShape,
                                color = if (selected) Color(0xFF3E404C) else SpecRoomCharcoal,
                                border = if (selected) BorderStroke(1.dp, SpecPrimaryCyan) else null,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onSelectMode(mode) }
                            ) {
                                Text(
                                    text = mode.wireValue,
                                    fontFamily = FigtreeFontFamily,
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
                                color = if (selected) SpecPrimaryCyan.copy(alpha = 0.2f) else SpecRoomCharcoal,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) SpecPrimaryCyan else SpecRoomRaisedRim
                                ),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onSelectTag(cat) }
                            ) {
                                Text(
                                    text = cat.displayLabel,
                                    fontFamily = FigtreeFontFamily,
                                    fontSize = 12.sp,
                                    color = if (selected) SpecPrimaryCyan else Color(0xFFB5B8C6),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Room tools",
                    fontFamily = FigtreeFontFamily,
                    fontSize = 12.sp,
                    color = Color(0xFF9D9EA3)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (!banPhotoForMe) {
                        TopSheetFunctionItem(
                            icon = YukiIconName.GALLERY_OUTLINE,
                            label = "Photo",
                            onClick = onPickPhoto,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    TopSheetFunctionItem(
                        icon = YukiIconName.TREASURE_CHEST,
                        label = "Chest",
                        onClick = onOpenTreasureChest,
                        modifier = Modifier.weight(1f)
                    )
                    TopSheetFunctionItem(
                        icon = YukiIconName.PERSON_ADD,
                        label = "Invite",
                        onClick = onInviteFriends,
                        modifier = Modifier.weight(1f)
                    )
                    TopSheetFunctionItem(
                        icon = YukiIconName.SPEAKER_WAVES,
                        label = activeAudioRoute.label,
                        onClick = onOpenAudioRoute,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TopSheetFunctionItem(
                        icon = YukiIconName.FLAG_OUTLINE,
                        label = "Report",
                        onClick = onReportRoom,
                        modifier = Modifier.weight(1f)
                    )
                    TopSheetFunctionItem(
                        icon = YukiIconName.POWER_GLYPH,
                        label = "Exit",
                        tint = SpecBadgeRed,
                        onClick = onExitRoom,
                        modifier = Modifier.weight(1f)
                    )
                    if (canEditRoom) {
                        TopSheetFunctionItem(
                            icon = YukiIconName.SETTINGS_GEAR,
                            label = "Settings",
                            onClick = onOpenSettings,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.weight(1f))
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
                .background(SpecRoomCharcoal)
                .border(1.dp, SpecRoomRaisedRim, CircleShape),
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
            fontFamily = FigtreeFontFamily,
            fontSize = 11.sp,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
