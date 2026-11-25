package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.*
import com.example.model.*
import com.example.ui.components.CallOverlay
import com.example.ui.components.VoiceRoomMiniPlayer
import com.example.ui.components.YukiBottomNavBar
import com.example.ui.components.YukiBottomNavItemData
import com.example.ui.components.YukiLoading
import com.example.ui.screens.*
import com.example.ui.screens.voiceroom.*
import com.example.ui.theme.*
import com.example.voiceroom.VoiceRoomDiscoverViewModel
import com.example.voiceroom.VoiceRoomForegroundService
import com.example.voiceroom.VoiceRoomSessionManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)

        val app = application as YukiApplication
        setContent {
            val themeMode by app.yukiRepository.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode.lowercase()) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }
            YukiTheme(darkTheme = darkTheme) {
                YukiRootContent(app = app)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        if (intent?.getBooleanExtra(VoiceRoomForegroundService.EXTRA_OPEN_ACTIVE_ROOM, false) == true) {
            (application as? YukiApplication)?.voiceRoomSessionManager?.expandRoom()
        }
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

@Composable
fun YukiRootContent(app: YukiApplication) {
    val auth = remember { FirebaseAuth.getInstance() }
    val firebaseUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    LaunchedEffect(firebaseUser?.uid) {
        app.yukiRepository.syncAuthenticatedUser(firebaseUser)
    }

    val user = firebaseUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                app.yukiRepository.syncAuthenticatedUser(FirebaseAuth.getInstance().currentUser)
            }
        )
    } else {
        key(user.uid) {
            val discoverViewModel: VoiceRoomDiscoverViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val application = this[APPLICATION_KEY] as YukiApplication
                        VoiceRoomDiscoverViewModel(
                            repository = application.voiceRoomRepository,
                            currentUserId = user.uid
                        )
                    }
                }
            )
            YukiApp(
                currentUserId = user.uid,
                repository = app.yukiRepository,
                voiceRoomRepository = app.voiceRoomRepository,
                sessionManager = app.voiceRoomSessionManager,
                discoverViewModel = discoverViewModel
            )
        }
    }
}

enum class YukiNavTab {
    HOME, VOICE_ROOMS, CHATS, MOMENTS, PROFILE
}

enum class SubScreen {
    NONE,
    CALLS,
    SEARCH_GROUPS,
    INVITE_FRIENDS_TO_ROOM,
    CONVERSATION,
    USER_PROFILE,
    ADD_CONTACT,
    MEMBER_PREVIEW,
    QR_PROFILE,
    QR_SCANNER,
    NEW_GROUP,
    NEW_COMMUNITY,
    CONTACTS_LIST,
    VISITORS_LIST,
    EDIT_PROFILE,
    SAVED_MOMENTS,
    CREATE_STORY,
    STORY_VIEWER,
    MOMENT_COMPOSER,
    PRIVACY_SECURITY_HUB,
    PRIVACY_PROFILE_VISIBILITY,
    PRIVACY_LAST_SEEN,
    PRIVACY_WHO_CAN_CONTACT,
    PRIVACY_MOMENTS,
    PRIVACY_STORY,
    PRIVACY_DISAPPEARING,
    PRIVACY_BLOCKED_USERS,
    SECURITY_APP_LOCK,
    SECURITY_ACTIVE_SESSIONS,
    SECURITY_LOGIN_INFO,
    SETTINGS_NOTIFICATIONS,
    SETTINGS_APPEARANCE,
    SETTINGS_STORAGE,
    SETTINGS_HUB,
    SETTINGS_HELP,
    SETTINGS_ABOUT,
    LEGAL_DOCUMENT,
    HIDDEN_CHATS,
    CREATE_VOICE_ROOM,
    VOICE_ROOM_ACTIVE,
    VOICE_ROOM_SETTINGS
}

@Composable
fun YukiApp(
    currentUserId: String,
    repository: YukiRepository,
    voiceRoomRepository: VoiceRoomRepository,
    sessionManager: VoiceRoomSessionManager,
    discoverViewModel: VoiceRoomDiscoverViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    // State flows from repository
    val currentUser by repository.currentUser.collectAsStateWithLifecycle()
    val conversations by repository.conversations.collectAsStateWithLifecycle()
    val hiddenConversations by repository.hiddenConversations.collectAsStateWithLifecycle()
    val messages by repository.messages.collectAsStateWithLifecycle()
    val contacts by repository.contacts.collectAsStateWithLifecycle()
    val blockedUsers by repository.blockedUsers.collectAsStateWithLifecycle()
    val stories by repository.stories.collectAsStateWithLifecycle()
    val moments by repository.moments.collectAsStateWithLifecycle()
    val momentComments by repository.momentComments.collectAsStateWithLifecycle()
    val savedMoments by repository.savedMoments.collectAsStateWithLifecycle()
    val calls by repository.calls.collectAsStateWithLifecycle()
    val privacySettings by repository.privacySettings.collectAsStateWithLifecycle()
    val communities by repository.communities.collectAsStateWithLifecycle()
    val activeSessions by repository.activeSessions.collectAsStateWithLifecycle()
    val visitors by repository.visitors.collectAsStateWithLifecycle()
    val isSearchActive by repository.isSearchActive.collectAsStateWithLifecycle()
    val searchQuery by repository.searchQuery.collectAsStateWithLifecycle()
    val themeMode by repository.themeMode.collectAsStateWithLifecycle()
    val chatBackground by repository.chatBackground.collectAsStateWithLifecycle()
    val notifMessages by repository.notifMessages.collectAsStateWithLifecycle()
    val notifSound by repository.notifSound.collectAsStateWithLifecycle()
    val notifVibrate by repository.notifVibrate.collectAsStateWithLifecycle()

    // Voice Room session state
    val activeVoiceSession by sessionManager.activeSession.collectAsStateWithLifecycle()
    val voiceRoomSeats by sessionManager.seats.collectAsStateWithLifecycle()
    val voiceRoomMembers by sessionManager.members.collectAsStateWithLifecycle()
    val voiceRoomMessages by sessionManager.messages.collectAsStateWithLifecycle()
    val pendingRoomSwitch by sessionManager.pendingRoomSwitch.collectAsStateWithLifecycle()
    val pendingPasswordRoom by sessionManager.pendingPasswordRoom.collectAsStateWithLifecycle()
    val sessionNotice by sessionManager.uiNotice.collectAsStateWithLifecycle()

    // Discover ViewModel states
    val discoverState by discoverViewModel.discoverState.collectAsStateWithLifecycle()
    val discoverTab by discoverViewModel.selectedTab.collectAsStateWithLifecycle()
    val discoverRelatedSubTab by discoverViewModel.relatedSubTab.collectAsStateWithLifecycle()
    val discoverCategory by discoverViewModel.selectedCategory.collectAsStateWithLifecycle()
    val discoverSearchOpen by discoverViewModel.isSearchOpen.collectAsStateWithLifecycle()
    val discoverSearchQuery by discoverViewModel.searchQuery.collectAsStateWithLifecycle()
    val discoverRefreshing by discoverViewModel.isRefreshing.collectAsStateWithLifecycle()

    LaunchedEffect(contacts) {
        discoverViewModel.updateKnownContactIds(contacts.map { it.id }.toSet())
    }

    LaunchedEffect(sessionNotice) {
        if (!sessionNotice.isNullOrBlank()) {
            Toast.makeText(context, sessionNotice, Toast.LENGTH_SHORT).show()
            sessionManager.clearNotice()
        }
    }

    // Onboarding state (A2)
    val isOnboardingComplete by repository.isOnboardingComplete.collectAsStateWithLifecycle()

    // Navigation state — exact 5-tab order starts on Home
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { YukiNavTab.entries.size })
    var currentTab by remember { mutableStateOf(YukiNavTab.HOME) }
    var subScreen by remember { mutableStateOf(SubScreen.NONE) }
    var activeConversation by remember { mutableStateOf<Conversation?>(null) }
    var activeProfileUserId by remember { mutableStateOf<String?>(null) }
    var fallbackProfileContact by remember { mutableStateOf<Contact?>(null) }
    var returnToVoiceRoomAfterProfile by remember { mutableStateOf(false) }
    var previewContact by remember { mutableStateOf<Contact?>(null) }
    var activeStoryIndex by remember { mutableIntStateOf(0) }
    var activeLegalDocType by remember { mutableStateOf("privacy") }

    LaunchedEffect(pagerState.currentPage) {
        currentTab = YukiNavTab.entries[pagerState.currentPage]
    }
    LaunchedEffect(currentTab, subScreen) {
        val targetIndex = currentTab.ordinal
        if (subScreen == SubScreen.NONE && pagerState.currentPage != targetIndex) {
            pagerState.animateScrollToPage(targetIndex)
        }
    }

    BackHandler(enabled = subScreen == SubScreen.NONE && pagerState.currentPage != 0) {
        scope.launch {
            pagerState.animateScrollToPage(0)
        }
    }

    // Password dialog state
    var passwordVerifying by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    // Sync active room expand/close with subScreen
    LaunchedEffect(activeVoiceSession?.roomId, activeVoiceSession?.isMinimised) {
        val session = activeVoiceSession
        if (session == null) {
            if (subScreen == SubScreen.VOICE_ROOM_ACTIVE ||
                subScreen == SubScreen.VOICE_ROOM_SETTINGS ||
                subScreen == SubScreen.INVITE_FRIENDS_TO_ROOM
            ) {
                subScreen = SubScreen.NONE
            }
        } else if (!session.isMinimised &&
            subScreen != SubScreen.VOICE_ROOM_SETTINGS &&
            subScreen != SubScreen.USER_PROFILE &&
            subScreen != SubScreen.INVITE_FRIENDS_TO_ROOM
        ) {
            subScreen = SubScreen.VOICE_ROOM_ACTIVE
        }
    }

    // Active 1-to-1 call state
    var activeCallContact by remember { mutableStateOf<Contact?>(null) }
    var activeCallType by remember { mutableStateOf(CallType.VOICE) }

    // App Lock state
    var isAppLocked by remember { mutableStateOf(privacySettings.appLockEnabled) }

    DisposableEffect(privacySettings.shakeToUnlockEnabled, hiddenConversations.size) {
        if (privacySettings.shakeToUnlockEnabled && hiddenConversations.isNotEmpty()) {
            val detector = com.example.util.ShakeDetector(context) {
                subScreen = SubScreen.HIDDEN_CHATS
            }
            detector.startListening()
            onDispose {
                detector.stopListening()
            }
        } else {
            onDispose {}
        }
    }

    LaunchedEffect(privacySettings.appLockEnabled) {
        if (!privacySettings.appLockEnabled) {
            isAppLocked = false
        }
    }

    if (isOnboardingComplete == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(YukiThemeTokens.colors.canvas),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            YukiLoading()
        }
        return
    }

    if (isOnboardingComplete == false) {
        CompleteProfileScreen(
            user = currentUser,
            onCompleteProfile = { name, gender, ageRange, avatarUrl ->
                repository.completeUserOnboarding(name, gender, ageRange, avatarUrl)
            },
            onBack = {
                GoogleSignInHelper.signOut(
                    credentialManager = credentialManager,
                    scope = scope,
                    beforeSignOutCleanup = { sessionManager.leaveActiveRoomSuspend() },
                    onSignOutComplete = {}
                )
            }
        )
        return
    }

    if (isAppLocked) {
        AppLockScreen(
            correctPin = privacySettings.pinCode,
            onUnlocked = { isAppLocked = false }
        )
        return
    }

    // Active 1-to-1 Call Overlay
    if (activeCallContact != null) {
        CallOverlay(
            contact = activeCallContact!!,
            callType = activeCallType,
            onEndCall = { duration ->
                repository.recordCall(activeCallContact!!, activeCallType, CallDirection.OUTGOING, duration)
                activeCallContact = null
            }
        )
        return
    }

    val effectiveUser = currentUser ?: User(
        id = currentUserId,
        name = "YUKI Member",
        yukiId = "100 000 000",
        username = "@yuki",
        bio = "",
        avatarUrl = "",
        email = "",
        qrToken = ""
    )

    val attemptJoinRoom: (VoiceRoom) -> Unit = { room ->
        val existing = activeVoiceSession
        if (existing != null && existing.roomId == room.id) {
            sessionManager.expandRoom()
            subScreen = SubScreen.VOICE_ROOM_ACTIVE
        } else if (room.hasPassword && !room.isAdmin(currentUserId)) {
            passwordError = null
            sessionManager.requestPasswordForRoom(room)
        } else {
            scope.launch {
                val res = sessionManager.enterRoom(room, effectiveUser)
                if (res.isFailure) {
                    Toast.makeText(
                        context,
                        res.exceptionOrNull()?.message ?: "Could not enter room",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = YukiThemeTokens.colors.canvas,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (subScreen == SubScreen.NONE) {
                    val totalUnread = remember(conversations) {
                        conversations.filterNot { it.isHidden }.sumOf { it.unreadCount }
                    }
                    val hasUnviewedMoment = remember(moments) {
                        moments.any { !it.isViewed }
                    }
                    YukiBottomNavBar(
                        items = listOf(
                            YukiBottomNavItemData(
                                id = YukiNavTab.HOME.name,
                                label = "Home",
                                selectedIcon = Icons.Filled.Home,
                                unselectedIcon = Icons.Outlined.Home,
                                selectedIconRes = R.drawable.ic_nav_home_filled,
                                unselectedIconRes = R.drawable.ic_nav_home
                            ),
                            YukiBottomNavItemData(
                                id = YukiNavTab.VOICE_ROOMS.name,
                                label = "Voice Rooms",
                                selectedIcon = Icons.Filled.GraphicEq,
                                unselectedIcon = Icons.Outlined.GraphicEq,
                                selectedIconRes = R.drawable.ic_nav_voice_room_filled,
                                unselectedIconRes = R.drawable.ic_nav_voice_room
                            ),
                            YukiBottomNavItemData(
                                id = YukiNavTab.CHATS.name,
                                label = "Chats",
                                selectedIcon = Icons.Filled.ChatBubble,
                                unselectedIcon = Icons.Outlined.ChatBubbleOutline,
                                unreadCount = totalUnread,
                                selectedIconRes = R.drawable.ic_nav_chats_filled,
                                unselectedIconRes = R.drawable.ic_nav_chats
                            ),
                            YukiBottomNavItemData(
                                id = YukiNavTab.MOMENTS.name,
                                label = "Moments",
                                selectedIcon = Icons.Filled.Explore,
                                unselectedIcon = Icons.Outlined.Explore,
                                showDot = hasUnviewedMoment,
                                selectedIconRes = R.drawable.ic_nav_moments_filled,
                                unselectedIconRes = R.drawable.ic_nav_moments
                            ),
                            YukiBottomNavItemData(
                                id = YukiNavTab.PROFILE.name,
                                label = "Profile",
                                selectedIcon = Icons.Filled.Person,
                                unselectedIcon = Icons.Outlined.PersonOutline,
                                selectedIconRes = R.drawable.ic_nav_profile_filled,
                                unselectedIconRes = R.drawable.ic_nav_profile
                            )
                        ),
                        selectedId = currentTab.name,
                        currentPageOffset = pagerState.currentPage + pagerState.currentPageOffsetFraction,
                        onSelect = { selectedId ->
                            subScreen = SubScreen.NONE
                            val targetTab = YukiNavTab.valueOf(selectedId)
                            currentTab = targetTab
                            scope.launch {
                                pagerState.animateScrollToPage(targetTab.ordinal)
                            }
                        }
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                AnimatedContent(
                    targetState = subScreen,
                    transitionSpec = {
                        if (targetState == SubScreen.NONE) {
                            (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { -it / 6 }) togetherWith
                                (fadeOut(tween(180)) + slideOutHorizontally(tween(240)) { it / 3 })
                        } else {
                            (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 4 }) togetherWith
                                (fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { -it / 6 })
                        }
                    },
                    label = "subscreen_transition"
                ) { targetSubScreen ->
                when (targetSubScreen) {
                    SubScreen.CALLS -> {
                        CallsScreen(
                            calls = calls,
                            contacts = contacts,
                            onStartCall = { contact, type ->
                                activeCallContact = contact
                                activeCallType = type
                            },
                            onOpenUserProfile = { userId ->
                                activeProfileUserId = userId
                                returnToVoiceRoomAfterProfile = false
                                subScreen = SubScreen.USER_PROFILE
                            },
                            onBack = { subScreen = SubScreen.NONE }
                        )
                    }

                    SubScreen.SEARCH_GROUPS -> {
                        SearchGroupScreen(
                            conversations = conversations,
                            communities = communities,
                            onOpenGroup = { conv ->
                                activeConversation = conv
                                subScreen = SubScreen.CONVERSATION
                            },
                            onOpenCommunity = { comm ->
                                val group = conversations.find { it.isGroup && it.title.equals(comm.name, ignoreCase = true) }
                                    ?: conversations.find { it.isGroup }
                                if (group != null) {
                                    activeConversation = group
                                    subScreen = SubScreen.CONVERSATION
                                } else {
                                    Toast.makeText(context, "${comm.name} community", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onBack = { subScreen = SubScreen.NONE }
                        )
                    }

                    SubScreen.INVITE_FRIENDS_TO_ROOM -> {
                        val session = activeVoiceSession
                        if (session != null) {
                            SelectFriendsScreen(
                                contacts = contacts,
                                title = "Invite Friends",
                                confirmLabelPrefix = "Invite",
                                onConfirmSelection = { chosen ->
                                    val room = session.room
                                    val inviteMsg = "Join my Voice Room \"${room.title}\" (ID: ${room.publicRoomId})"
                                    var sentCount = 0
                                    chosen.forEach { friend ->
                                        var conv = repository.conversations.value.find { !it.isGroup && it.title == friend.name }
                                        if (conv == null) {
                                            repository.addContact(friend)
                                            conv = repository.conversations.value.find { !it.isGroup && it.title == friend.name }
                                        }
                                        if (conv != null) {
                                            repository.sendMessage(
                                                conversationId = conv.id,
                                                text = inviteMsg,
                                                type = MessageType.TEXT
                                            )
                                            sentCount++
                                        }
                                    }
                                    Toast.makeText(
                                        context,
                                        if (sentCount > 0) "Invited $sentCount friend${if (sentCount == 1) "" else "s"}" else "No invitations sent",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    subScreen = SubScreen.VOICE_ROOM_ACTIVE
                                },
                                onBack = { subScreen = SubScreen.VOICE_ROOM_ACTIVE }
                            )
                        } else {
                            LaunchedEffect(Unit) { subScreen = SubScreen.NONE }
                        }
                    }

                    SubScreen.CREATE_VOICE_ROOM -> {
                        CreateVoiceRoomScreen(
                            onCreateRoom = { title, desc, category, coverUrl, visibility, rawPass, seatPerm ->
                                voiceRoomRepository.createVoiceRoom(
                                    owner = effectiveUser,
                                    title = title,
                                    description = desc,
                                    category = category,
                                    coverUrl = coverUrl,
                                    visibility = visibility,
                                    rawPassword = rawPass,
                                    seatPermission = seatPerm
                                )
                            },
                            onRoomCreated = { createdRoom ->
                                scope.launch {
                                    val joinRes = sessionManager.enterRoom(createdRoom, effectiveUser)
                                    if (joinRes.isSuccess) {
                                        subScreen = SubScreen.VOICE_ROOM_ACTIVE
                                    } else {
                                        Toast.makeText(
                                            context,
                                            joinRes.exceptionOrNull()?.message ?: "Room created",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        subScreen = SubScreen.NONE
                                    }
                                }
                            },
                            onBack = { subScreen = SubScreen.NONE },
                            defaultOwnerName = effectiveUser.name,
                            onUpdateRoomModeAfterCreate = { roomId, mode ->
                                voiceRoomRepository.updateRoomSettings(roomId = roomId, roomMode = mode)
                            }
                        )
                    }

                    SubScreen.VOICE_ROOM_ACTIVE -> {
                        val session = activeVoiceSession
                        if (session != null) {
                            VoiceRoomScreen(
                                session = session,
                                seats = voiceRoomSeats,
                                members = voiceRoomMembers,
                                messages = voiceRoomMessages,
                                currentUser = effectiveUser,
                                conversations = conversations,
                                sessionManager = sessionManager,
                                repository = voiceRoomRepository,
                                onMinimise = {
                                    subScreen = SubScreen.NONE
                                },
                                onOpenSettings = {
                                    subScreen = SubScreen.VOICE_ROOM_SETTINGS
                                },
                                onOpenUserProfile = { uid, displayName, avatarUrl ->
                                    activeProfileUserId = uid
                                    fallbackProfileContact = Contact(
                                        id = uid,
                                        name = displayName,
                                        yukiId = "000 000 000",
                                        username = "@${displayName.lowercase().replace(" ", "_")}",
                                        bio = "Voice Room participant on 雪 YUKI",
                                        avatarUrl = avatarUrl,
                                        isOnline = true,
                                        relationship = if (uid == effectiveUser.id) RelationshipStatus.SELF else RelationshipStatus.NONE
                                    )
                                    returnToVoiceRoomAfterProfile = true
                                    subScreen = SubScreen.USER_PROFILE
                                },
                                onShareToChat = { conv, room ->
                                    repository.sendMessage(
                                        conversationId = conv.id,
                                        text = "Join my Voice Room \"${room.title}\" (ID: ${room.publicRoomId})",
                                        type = MessageType.TEXT
                                    )
                                    Toast.makeText(context, "Invite sent to ${conv.title}", Toast.LENGTH_SHORT).show()
                                },
                                onOpenInviteFriends = {
                                    subScreen = SubScreen.INVITE_FRIENDS_TO_ROOM
                                }
                            )
                        } else {
                            LaunchedEffect(Unit) { subScreen = SubScreen.NONE }
                        }
                    }

                    SubScreen.VOICE_ROOM_SETTINGS -> {
                        val session = activeVoiceSession
                        if (session != null) {
                            RoomSettingsScreen(
                                room = session.room,
                                currentUserId = effectiveUser.id,
                                onUpdateSettings = { title, announcement, postMsg, mode, tag, bg, banText, banPhoto ->
                                    voiceRoomRepository.updateRoomSettings(
                                        roomId = session.roomId,
                                        title = title,
                                        announcement = announcement,
                                        postAnnouncementAsMessage = postMsg,
                                        roomMode = mode,
                                        categoryTag = tag,
                                        background = bg,
                                        banTextChat = banText,
                                        banPhotoChat = banPhoto
                                    )
                                },
                                onUpdatePassword = { enabled, rawPass ->
                                    voiceRoomRepository.updateRoomPassword(session.roomId, enabled, rawPass)
                                },
                                onCloseRoom = {
                                    val res = voiceRoomRepository.closeRoom(session.roomId)
                                    if (res.isSuccess) {
                                        sessionManager.leaveActiveRoomSuspend(skipLeaveWrite = true)
                                        subScreen = SubScreen.NONE
                                    }
                                    res
                                },
                                onBack = { subScreen = SubScreen.VOICE_ROOM_ACTIVE }
                            )
                        } else {
                            LaunchedEffect(Unit) { subScreen = SubScreen.NONE }
                        }
                    }

                    SubScreen.CONVERSATION -> {
                        activeConversation?.let { conv ->
                            val liveConv = conversations.find { it.id == conv.id }
                                ?: hiddenConversations.find { it.id == conv.id }
                                ?: conv
                            val convMessages = messages[conv.id] ?: emptyList()
                            ConversationScreen(
                                conversation = liveConv,
                                messages = convMessages,
                                onBack = {
                                    subScreen = SubScreen.NONE
                                    activeConversation = null
                                },
                                onOpenProfile = {
                                    val c = contacts.find { it.name == liveConv.title }
                                    if (c != null) {
                                        activeProfileUserId = c.id
                                        returnToVoiceRoomAfterProfile = false
                                        subScreen = SubScreen.USER_PROFILE
                                    }
                                },
                                onSendMessage = { text, type, mediaUrl, duration, replyTo ->
                                    repository.sendMessage(liveConv.id, text, type, mediaUrl, duration, replyTo)
                                },
                                onVoiceCall = {
                                    val c = contacts.find { it.name == liveConv.title } ?: Contact(
                                        id = liveConv.id,
                                        name = liveConv.title,
                                        yukiId = "000 000 000",
                                        username = "@contact",
                                        bio = "",
                                        avatarUrl = liveConv.avatarUrl
                                    )
                                    activeCallContact = c
                                    activeCallType = CallType.VOICE
                                },
                                onVideoCall = {
                                    val c = contacts.find { it.name == liveConv.title } ?: Contact(
                                        id = liveConv.id,
                                        name = liveConv.title,
                                        yukiId = "000 000 000",
                                        username = "@contact",
                                        bio = "",
                                        avatarUrl = liveConv.avatarUrl
                                    )
                                    activeCallContact = c
                                    activeCallType = CallType.VIDEO
                                },
                                onSetDisappearingTtl = { ttl ->
                                    repository.setDisappearingTtl(liveConv.id, ttl)
                                },
                                onClearChat = {
                                    repository.clearChat(liveConv.id)
                                },
                                onDeleteChat = {
                                    repository.deleteConversation(liveConv.id)
                                },
                                onHideChat = {
                                    repository.hideConversation(liveConv.id)
                                },
                                chatBackground = chatBackground,
                                contacts = contacts
                            )
                        }
                    }

                    SubScreen.USER_PROFILE -> {
                        val targetContact = activeProfileUserId?.let { repository.getUserProfile(it) }
                            ?: fallbackProfileContact
                        if (targetContact != null) {
                            if (targetContact.relationship == RelationshipStatus.SELF) {
                                if (returnToVoiceRoomAfterProfile && activeVoiceSession != null) {
                                    sessionManager.minimiseRoom()
                                }
                                returnToVoiceRoomAfterProfile = false
                                currentTab = YukiNavTab.PROFILE
                                subScreen = SubScreen.NONE
                            } else {
                                val currentRoomSession = activeVoiceSession
                                val inActiveRoom = currentRoomSession != null &&
                                    voiceRoomMembers.any { it.userId == targetContact.id && it.active }
                                UserProfileScreen(
                                    contact = targetContact,
                                    moments = moments,
                                    stories = stories,
                                    onBack = {
                                        if (returnToVoiceRoomAfterProfile && activeVoiceSession != null) {
                                            returnToVoiceRoomAfterProfile = false
                                            subScreen = SubScreen.VOICE_ROOM_ACTIVE
                                        } else {
                                            subScreen = SubScreen.NONE
                                        }
                                    },
                                    onMessageClick = {
                                        var conv = conversations.find { it.title == targetContact.name }
                                        if (conv == null) {
                                            repository.addContact(targetContact)
                                            conv = repository.conversations.value.find { it.title == targetContact.name }
                                        }
                                        returnToVoiceRoomAfterProfile = false
                                        if (activeVoiceSession != null) sessionManager.minimiseRoom()
                                        activeConversation = conv
                                        subScreen = SubScreen.CONVERSATION
                                    },
                                    onVoiceCallClick = {
                                        activeCallContact = targetContact
                                        activeCallType = CallType.VOICE
                                    },
                                    onVideoCallClick = {
                                        activeCallContact = targetContact
                                        activeCallType = CallType.VIDEO
                                    },
                                    onAddContact = {
                                        repository.addContact(targetContact)
                                        Toast.makeText(context, "${targetContact.name} added to contacts", Toast.LENGTH_SHORT).show()
                                    },
                                    onRemoveContact = {
                                        repository.removeContact(targetContact.id)
                                        Toast.makeText(context, "Contact removed", Toast.LENGTH_SHORT).show()
                                    },
                                    onBlockUser = {
                                        repository.blockUser(targetContact)
                                        Toast.makeText(context, "User blocked", Toast.LENGTH_SHORT).show()
                                    },
                                    onUnblockUser = {
                                        repository.unblockUser(targetContact.id)
                                        Toast.makeText(context, "User unblocked", Toast.LENGTH_SHORT).show()
                                    },
                                    onReportUser = { reason, note ->
                                        repository.reportUserOrContent("user", targetContact.id, targetContact.name, reason, note)
                                    },
                                    onViewStory = {
                                        val idx = stories.indexOfFirst { it.userId == targetContact.id }
                                        if (idx >= 0) {
                                            activeStoryIndex = idx
                                            subScreen = SubScreen.STORY_VIEWER
                                        }
                                    },
                                    activeRoomTitle = if (inActiveRoom) currentRoomSession?.room?.title else null,
                                    onJoinRoomClick = if (inActiveRoom) {
                                        {
                                            returnToVoiceRoomAfterProfile = false
                                            sessionManager.expandRoom()
                                            subScreen = SubScreen.VOICE_ROOM_ACTIVE
                                        }
                                    } else null
                                )
                            }
                        } else {
                            LaunchedEffect(Unit) { subScreen = SubScreen.NONE }
                        }
                    }

                    SubScreen.ADD_CONTACT -> {
                        AddContactScreen(
                            currentUserId = currentUser?.id ?: "",
                            currentUserYukiId = currentUser?.yukiId ?: "",
                            contacts = contacts,
                            blockedUsers = blockedUsers,
                            onLookup = { query -> repository.lookupYukiUser(query) },
                            onMemberFound = { contact ->
                                previewContact = contact
                                subScreen = SubScreen.MEMBER_PREVIEW
                            },
                            onOpenQrScanner = { subScreen = SubScreen.QR_SCANNER },
                            onNewGroup = { subScreen = SubScreen.NEW_GROUP },
                            onNewCommunity = { subScreen = SubScreen.NEW_COMMUNITY },
                            onBack = { subScreen = SubScreen.NONE },
                            onOpenMyQr = { subScreen = SubScreen.QR_PROFILE },
                            onLookupRemote = { query -> repository.lookupYukiUserRemote(query) }
                        )
                    }

                    SubScreen.MEMBER_PREVIEW -> {
                        previewContact?.let { contact ->
                            MemberPreviewScreen(
                                contact = contact,
                                isAlreadyContact = contacts.any { it.id == contact.id || it.name == contact.name },
                                onAddContact = { c ->
                                    repository.addContact(c)
                                },
                                onMessageClick = { c ->
                                    val conv = repository.conversations.value.find { it.title == c.name }
                                    if (conv != null) {
                                        activeConversation = conv
                                        subScreen = SubScreen.CONVERSATION
                                    } else {
                                        repository.addContact(c)
                                        val newConv = repository.conversations.value.find { it.title == c.name }
                                        activeConversation = newConv
                                        subScreen = SubScreen.CONVERSATION
                                    }
                                },
                                onBlockUser = { c ->
                                    repository.blockUser(c)
                                },
                                onReportUser = { c, reason ->
                                    repository.reportUserOrContent("user", c.id, c.name, reason, "")
                                },
                                onDone = {
                                    subScreen = SubScreen.NONE
                                },
                                onBack = {
                                    subScreen = SubScreen.ADD_CONTACT
                                }
                            )
                        }
                    }

                    SubScreen.QR_PROFILE -> {
                        QrProfileScreen(
                            user = currentUser,
                            onResetQr = { repository.resetQrToken() },
                            onScanQr = { subScreen = SubScreen.QR_SCANNER },
                            onBack = { subScreen = SubScreen.NONE }
                        )
                    }

                    SubScreen.QR_SCANNER -> {
                        QrScannerScreen(
                            onQrScanned = { token ->
                                scope.launch {
                                    val clean = token.trim().removePrefix("yuki://user/").removePrefix("YK-")
                                    val found = repository.lookupYukiUserRemote(clean).getOrNull()
                                    if (found != null) {
                                        previewContact = found
                                        subScreen = SubScreen.MEMBER_PREVIEW
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "No YUKI account matches that code",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            onEnterIdInstead = { subScreen = SubScreen.ADD_CONTACT },
                            onBack = { subScreen = SubScreen.NONE },
                            onOpenMyQr = { subScreen = SubScreen.QR_PROFILE }
                        )
                    }

                    SubScreen.NEW_GROUP -> {
                        NewGroupScreen(
                            contacts = contacts,
                            onCreateGroup = { name, memberIds ->
                                val groupConv = repository.createGroup(name, memberIds)
                                activeConversation = groupConv
                                subScreen = SubScreen.CONVERSATION
                            },
                            onBack = { subScreen = SubScreen.NONE }
                        )
                    }

                    SubScreen.NEW_COMMUNITY -> {
                        NewCommunityScreen(
                            onCreateCommunity = { name, desc ->
                                repository.createCommunity(name, desc)
                                subScreen = SubScreen.NONE
                            },
                            onBack = { subScreen = SubScreen.NONE }
                        )
                    }

                    SubScreen.CONTACTS_LIST -> {
                        ContactsListScreen(
                            contacts = contacts,
                            onOpenAddContact = { subScreen = SubScreen.ADD_CONTACT },
                            onOpenUserProfile = { userId ->
                                activeProfileUserId = userId
                                returnToVoiceRoomAfterProfile = false
                                subScreen = SubScreen.USER_PROFILE
                            },
                            onRemoveContact = { repository.removeContact(it) },
                            onBack = { subScreen = SubScreen.NONE },
                            groupConversations = conversations.filter { it.isGroup },
                            communities = communities,
                            onOpenGroup = { grp ->
                                activeConversation = grp
                                subScreen = SubScreen.CONVERSATION
                            },
                            onAcceptContact = { c ->
                                repository.addContact(c)
                            }
                        )
                    }

                    SubScreen.VISITORS_LIST -> {
                        VisitorsScreen(
                            visitors = visitors,
                            appearInVisitors = privacySettings.appearInVisitors,
                            onToggleAppearInVisitors = {
                                repository.updatePrivacySettings(privacySettings.copy(appearInVisitors = it))
                            },
                            onOpenProfile = { userId ->
                                activeProfileUserId = userId
                                returnToVoiceRoomAfterProfile = false
                                subScreen = SubScreen.USER_PROFILE
                            },
                            onBack = { subScreen = SubScreen.NONE },
                            currentUserName = effectiveUser.name
                        )
                    }

                    SubScreen.EDIT_PROFILE -> {
                        EditProfileScreen(
                            user = currentUser,
                            onSaveProfile = { name, username, bio, avatarUrl ->
                                repository.updateUserProfile(name, username, bio, avatarUrl)
                            },
                            onBack = { subScreen = SubScreen.NONE }
                        )
                    }

                    SubScreen.SAVED_MOMENTS -> {
                        SavedMomentsScreen(
                            savedMoments = savedMoments,
                            onUnsaveMoment = { repository.toggleSaveMoment(it) },
                            onBack = { subScreen = SubScreen.NONE }
                        )
                    }

                    SubScreen.CREATE_STORY -> {
                        CreateStoryFlowScreen(
                            onPublishStory = { mediaUrl: String, caption: String ->
                                repository.postStory(mediaUrl, caption)
                            },
                            onOpenSettings = { subScreen = SubScreen.PRIVACY_STORY },
                            onBack = { subScreen = SubScreen.NONE }
                        )
                    }

                    SubScreen.STORY_VIEWER -> {
                        StoryViewerScreen(
                            stories = stories,
                            initialIndex = activeStoryIndex,
                            onOpenProfile = { userId ->
                                activeProfileUserId = userId
                                returnToVoiceRoomAfterProfile = false
                                subScreen = SubScreen.USER_PROFILE
                            },
                            onDeleteStory = { repository.deleteOwnStory(it) },
                            onClose = { subScreen = SubScreen.NONE }
                        )
                    }

                    SubScreen.MOMENT_COMPOSER -> {
                        MomentComposerScreen(
                            onPostMoment = { img, caption, _ ->
                                repository.postMoment(img, caption)
                            },
                            onOpenCameraCapture = {
                                subScreen = SubScreen.CREATE_STORY
                            },
                            onBack = { subScreen = SubScreen.NONE }
                        )
                    }

                    SubScreen.PRIVACY_SECURITY_HUB -> {
                        PrivacySecurityHubScreen(
                            settings = privacySettings,
                            blockedUsersCount = blockedUsers.size,
                            activeSessionsCount = activeSessions.size,
                            hiddenChatsCount = hiddenConversations.size,
                            onUpdateSettings = { repository.updatePrivacySettings(it) },
                            onOpenProfileVisibility = { subScreen = SubScreen.PRIVACY_PROFILE_VISIBILITY },
                            onOpenLastSeen = { subScreen = SubScreen.PRIVACY_LAST_SEEN },
                            onOpenWhoCanContactMe = { subScreen = SubScreen.PRIVACY_WHO_CAN_CONTACT },
                            onOpenMomentsPrivacy = { subScreen = SubScreen.PRIVACY_MOMENTS },
                            onOpenStoryPrivacy = { subScreen = SubScreen.PRIVACY_STORY },
                            onOpenDisappearingDefault = { subScreen = SubScreen.PRIVACY_DISAPPEARING },
                            onOpenBlockedUsers = { subScreen = SubScreen.PRIVACY_BLOCKED_USERS },
                            onOpenAppLock = { subScreen = SubScreen.SECURITY_APP_LOCK },
                            onOpenActiveSessions = { subScreen = SubScreen.SECURITY_ACTIVE_SESSIONS },
                            onOpenLoginSecurity = { subScreen = SubScreen.SECURITY_LOGIN_INFO },
                            onOpenHiddenChats = { subScreen = SubScreen.HIDDEN_CHATS },
                            onBack = { subScreen = SubScreen.NONE }
                        )
                    }

                    SubScreen.PRIVACY_PROFILE_VISIBILITY -> {
                        ProfileVisibilityScreen(
                            currentVisibility = privacySettings.profileVisibility,
                            onSave = { repository.updatePrivacySettings(privacySettings.copy(profileVisibility = it)) },
                            onBack = { subScreen = SubScreen.PRIVACY_SECURITY_HUB }
                        )
                    }

                    SubScreen.PRIVACY_LAST_SEEN -> {
                        LastSeenScreen(
                            currentLastSeen = privacySettings.lastSeen,
                            onSave = { repository.updatePrivacySettings(privacySettings.copy(lastSeen = it)) },
                            onBack = { subScreen = SubScreen.PRIVACY_SECURITY_HUB }
                        )
                    }

                    SubScreen.PRIVACY_WHO_CAN_CONTACT -> {
                        WhoCanContactMeScreen(
                            currentSetting = privacySettings.whoCanContactMe,
                            onSave = { repository.updatePrivacySettings(privacySettings.copy(whoCanContactMe = it)) },
                            onBack = { subScreen = SubScreen.PRIVACY_SECURITY_HUB }
                        )
                    }

                    SubScreen.PRIVACY_MOMENTS -> {
                        StoryPrivacyScreen(
                            currentPrivacy = "Followers",
                            onSave = { repository.updatePrivacySettings(privacySettings.copy(storyVisibility = it)) },
                            onBack = { subScreen = SubScreen.PRIVACY_SECURITY_HUB }
                        )
                    }

                    SubScreen.PRIVACY_STORY -> {
                        StoryPrivacyScreen(
                            currentPrivacy = privacySettings.storyVisibility,
                            onSave = { repository.updatePrivacySettings(privacySettings.copy(storyVisibility = it)) },
                            onBack = { subScreen = SubScreen.PRIVACY_SECURITY_HUB }
                        )
                    }

                    SubScreen.PRIVACY_DISAPPEARING -> {
                        DisappearingDefaultScreen(
                            currentTtl = privacySettings.disappearingDefaultTtl,
                            onSave = { repository.updatePrivacySettings(privacySettings.copy(disappearingDefaultTtl = it)) },
                            onBack = { subScreen = SubScreen.PRIVACY_SECURITY_HUB }
                        )
                    }

                    SubScreen.PRIVACY_BLOCKED_USERS -> {
                        BlockedUsersScreen(
                            blockedUsers = blockedUsers,
                            onUnblock = { repository.unblockUser(it) },
                            onBack = { subScreen = SubScreen.PRIVACY_SECURITY_HUB }
                        )
                    }

                    SubScreen.SECURITY_APP_LOCK -> {
                        AppLockSettingsScreen(
                            settings = privacySettings,
                            onUpdateSettings = { repository.updatePrivacySettings(it) },
                            onBack = { subScreen = SubScreen.PRIVACY_SECURITY_HUB }
                        )
                    }

                    SubScreen.SECURITY_ACTIVE_SESSIONS -> {
                        ActiveSessionsScreen(
                            sessions = activeSessions,
                            onSignOutOtherSessions = { repository.signOutOtherSessions() },
                            onBack = { subScreen = SubScreen.PRIVACY_SECURITY_HUB }
                        )
                    }

                    SubScreen.SECURITY_LOGIN_INFO -> {
                        LoginSecurityScreen(
                            user = currentUser,
                            onBack = { subScreen = SubScreen.PRIVACY_SECURITY_HUB }
                        )
                    }

                    SubScreen.SETTINGS_NOTIFICATIONS -> {
                        NotificationSettingsScreen(
                            onBack = { subScreen = SubScreen.NONE },
                            messagesEnabled = notifMessages,
                            soundEnabled = notifSound,
                            vibrateEnabled = notifVibrate,
                            onUpdatePrefs = { msg, snd, vib ->
                                repository.setNotificationPrefs(msg, snd, vib)
                            }
                        )
                    }

                    SubScreen.SETTINGS_APPEARANCE -> {
                        AppearanceSettingsScreen(
                            onBack = { subScreen = SubScreen.NONE },
                            selectedThemeMode = themeMode,
                            onSelectThemeMode = { repository.setThemeMode(it) },
                            selectedChatBg = chatBackground,
                            onSelectChatBg = { repository.setChatBackground(it) }
                        )
                    }

                    SubScreen.SETTINGS_STORAGE -> {
                        StorageSettingsScreen(onBack = { subScreen = SubScreen.NONE })
                    }

                    SubScreen.SETTINGS_HUB -> {
                        SettingsHubScreen(
                            user = currentUser,
                            onOpenPrivacy = { subScreen = SubScreen.PRIVACY_SECURITY_HUB },
                            onOpenNotifications = { subScreen = SubScreen.SETTINGS_NOTIFICATIONS },
                            onOpenAppearance = { subScreen = SubScreen.SETTINGS_APPEARANCE },
                            onOpenStorage = { subScreen = SubScreen.SETTINGS_STORAGE },
                            onSignOut = {
                                GoogleSignInHelper.signOut(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    beforeSignOutCleanup = {
                                        sessionManager.leaveActiveRoomSuspend()
                                    },
                                    onSignOutComplete = {
                                        Toast.makeText(context, "Signed out of 雪 YUKI", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            },
                            onDeleteAccount = {
                                scope.launch {
                                    sessionManager.leaveActiveRoomSuspend()
                                    repository.deleteAccount {
                                        Toast.makeText(context, "Account session cleared", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            onBack = { subScreen = SubScreen.NONE },
                            onOpenHelp = { subScreen = SubScreen.SETTINGS_HELP },
                            onOpenLegalDocument = { docType ->
                                activeLegalDocType = docType
                                subScreen = SubScreen.LEGAL_DOCUMENT
                            },
                            onOpenAbout = { subScreen = SubScreen.SETTINGS_ABOUT }
                        )
                    }

                    SubScreen.SETTINGS_HELP -> {
                        HelpSupportScreen(onBack = { subScreen = SubScreen.NONE })
                    }

                    SubScreen.SETTINGS_ABOUT -> {
                        AboutYukiScreen(
                            onOpenTerms = {
                                activeLegalDocType = "terms"
                                subScreen = SubScreen.LEGAL_DOCUMENT
                            },
                            onOpenPrivacy = {
                                activeLegalDocType = "privacy"
                                subScreen = SubScreen.LEGAL_DOCUMENT
                            },
                            onBack = { subScreen = SubScreen.NONE }
                        )
                    }

                    SubScreen.LEGAL_DOCUMENT -> {
                        val doc = when (activeLegalDocType) {
                            "terms" -> LegalRepository.termsAndConditions
                            "guidelines" -> LegalRepository.communityGuidelines
                            "safety" -> LegalRepository.safetyInformation
                            "licenses" -> LegalDocument(
                                type = "licenses",
                                title = "Open-Source Licenses",
                                sections = LegalRepository.openSourceLicenses.mapIndexed { idx: Int, lic: String ->
                                    LegalSection(idx.toString(), lic, "Licensed under Apache License 2.0 / MIT.")
                                }
                            )
                            else -> LegalRepository.privacyPolicy
                        }
                        LegalDocumentScreen(
                            document = doc,
                            onBack = { subScreen = SubScreen.NONE }
                        )
                    }

                    SubScreen.HIDDEN_CHATS -> {
                        HiddenChatsScreen(
                            hiddenConversations = hiddenConversations,
                            onOpenConversation = { conv ->
                                activeConversation = conv
                                subScreen = SubScreen.CONVERSATION
                            },
                            onUnhideConversation = { convId ->
                                repository.unhideConversation(convId)
                            },
                            onLockNow = { subScreen = SubScreen.NONE },
                            onBack = { subScreen = SubScreen.NONE }
                        )
                    }

                    SubScreen.NONE -> {
                        HorizontalPager(
                            state = pagerState,
                            beyondViewportPageCount = 1,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            when (YukiNavTab.entries[page]) {
                                YukiNavTab.HOME -> {
                                    val discoverRooms = when (val state = discoverState) {
                                        is UiState.Success -> state.data
                                        else -> emptyList()
                                    }
                                    HomeFeedScreen(
                                        currentUser = currentUser,
                                        contacts = contacts,
                                        conversations = conversations,
                                        stories = stories,
                                        voiceRooms = discoverRooms,
                                        moments = moments,
                                        calls = calls,
                                        onConversationClick = { conv ->
                                            activeConversation = conv
                                            subScreen = SubScreen.CONVERSATION
                                        },
                                        onSeeAllChats = { currentTab = YukiNavTab.CHATS },
                                        onVoiceRoomClick = attemptJoinRoom,
                                        onSeeAllVoiceRooms = { currentTab = YukiNavTab.VOICE_ROOMS },
                                        onSeeAllMoments = { currentTab = YukiNavTab.MOMENTS },
                                        onOpenUserProfile = { userId ->
                                            activeProfileUserId = userId
                                            returnToVoiceRoomAfterProfile = false
                                            subScreen = SubScreen.USER_PROFILE
                                        },
                                        onAddStoryClick = { subScreen = SubScreen.CREATE_STORY },
                                        onViewStoryClick = { story ->
                                            val idx = stories.indexOf(story).coerceAtLeast(0)
                                            activeStoryIndex = idx
                                            subScreen = SubScreen.STORY_VIEWER
                                        },
                                        onOpenCalls = { subScreen = SubScreen.CALLS },
                                        onOpenAddContact = { subScreen = SubScreen.ADD_CONTACT },
                                        onOpenQrScanner = { subScreen = SubScreen.QR_SCANNER },
                                        onCreateVoiceRoom = { subScreen = SubScreen.CREATE_VOICE_ROOM },
                                        onCreateMoment = { subScreen = SubScreen.MOMENT_COMPOSER },
                                        onOpenContacts = { subScreen = SubScreen.CONTACTS_LIST },
                                        commentsMap = momentComments,
                                        onLikeMoment = { repository.toggleLikeMoment(it) },
                                        onSaveMoment = { repository.toggleSaveMoment(it) },
                                        onAddComment = { momentId, text -> repository.addMomentComment(momentId, text) },
                                        onFollowToggle = { repository.toggleFollowUser(it) },
                                        onDeleteOwnMoment = { repository.deleteOwnMoment(it) }
                                    )
                                }

                            YukiNavTab.VOICE_ROOMS -> {
                                VoiceRoomDiscoverScreen(
                                    uiState = discoverState,
                                    selectedTab = discoverTab,
                                    selectedCategory = discoverCategory,
                                    isSearchOpen = discoverSearchOpen,
                                    searchQuery = discoverSearchQuery,
                                    isRefreshing = discoverRefreshing,
                                    activeSession = activeVoiceSession,
                                    onSelectTab = discoverViewModel::selectTab,
                                    onSelectCategory = discoverViewModel::selectCategory,
                                    onOpenSearch = discoverViewModel::openSearch,
                                    onCloseSearch = discoverViewModel::closeSearch,
                                    onSearchQueryChange = discoverViewModel::setSearchQuery,
                                    onLookupRoomByCode = { code ->
                                        scope.launch {
                                            val res = voiceRoomRepository.lookupRoomByIdOrCode(code)
                                            val found = res.getOrNull()
                                            if (found != null) {
                                                attemptJoinRoom(found)
                                            } else {
                                                Toast.makeText(
                                                    context,
                                                    res.exceptionOrNull()?.message ?: "No active room found for ID $code",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    },
                                    onRefresh = discoverViewModel::refresh,
                                    onRetry = discoverViewModel::retry,
                                    onLoadMore = discoverViewModel::loadMore,
                                    onJoinRoom = attemptJoinRoom,
                                    onResumeActiveRoom = {
                                        sessionManager.expandRoom()
                                        subScreen = SubScreen.VOICE_ROOM_ACTIVE
                                    },
                                    onCreateRoomClick = {
                                        subScreen = SubScreen.CREATE_VOICE_ROOM
                                    },
                                    relatedSubTab = discoverRelatedSubTab,
                                    onSelectRelatedSubTab = discoverViewModel::selectRelatedSubTab,
                                    currentUserId = effectiveUser.id,
                                    currentUserAvatar = effectiveUser.avatarUrl,
                                    onSearchRoomAsync = { q -> voiceRoomRepository.lookupRoomByIdOrCode(q) },
                                    onSearchUserAsync = { q -> repository.lookupYukiUserRemote(q) },
                                    onOpenFoundRoom = attemptJoinRoom,
                                    onOpenFoundUser = { found ->
                                        previewContact = found
                                        subScreen = SubScreen.MEMBER_PREVIEW
                                    }
                                )
                            }

                            YukiNavTab.CHATS -> {
                                HomeScreen(
                                    conversations = conversations,
                                    contacts = contacts,
                                    stories = stories,
                                    communities = communities,
                                    isSearchActive = isSearchActive,
                                    searchQuery = searchQuery,
                                    onSearchClick = { repository.setSearchQuery(" ") },
                                    onSearchQueryChange = { repository.setSearchQuery(it) },
                                    onCloseSearch = { repository.clearSearch() },
                                    onAddStoryClick = {
                                        subScreen = SubScreen.CREATE_STORY
                                    },
                                    onViewStoryClick = { story ->
                                        val idx = stories.indexOf(story).coerceAtLeast(0)
                                        activeStoryIndex = idx
                                        subScreen = SubScreen.STORY_VIEWER
                                    },
                                    onOpenUserProfile = { userId ->
                                        activeProfileUserId = userId
                                        returnToVoiceRoomAfterProfile = false
                                        subScreen = SubScreen.USER_PROFILE
                                    },
                                    onConversationClick = { conv ->
                                        activeConversation = conv
                                        subScreen = SubScreen.CONVERSATION
                                    },
                                    onHideConversation = { conv ->
                                        repository.hideConversation(conv.id)
                                    },
                                    onNewChatClick = {
                                        subScreen = SubScreen.ADD_CONTACT
                                    },
                                    onCommunityClick = { _ ->
                                        val group = conversations.find { it.isGroup }
                                        if (group != null) {
                                            activeConversation = group
                                            subScreen = SubScreen.CONVERSATION
                                        }
                                    },
                                    onOpenHiddenChats = { subScreen = SubScreen.HIDDEN_CHATS },
                                    onOpenCalls = { subScreen = SubScreen.CALLS },
                                    onOpenContacts = { subScreen = SubScreen.CONTACTS_LIST },
                                    onSearchGroup = { subScreen = SubScreen.SEARCH_GROUPS },
                                    onNewGroup = { subScreen = SubScreen.NEW_GROUP },
                                    onNewCommunity = { subScreen = SubScreen.NEW_COMMUNITY },
                                    onScanQr = { subScreen = SubScreen.QR_SCANNER },
                                    onTogglePinConversation = { conv -> repository.togglePinConversation(conv.id) },
                                    onToggleMuteConversation = { conv -> repository.toggleMuteConversation(conv.id) },
                                    onMarkConversationRead = { conv -> repository.markConversationRead(conv.id) },
                                    onDeleteConversation = { conv -> repository.deleteConversation(conv.id) },
                                    currentUserAvatarUrl = effectiveUser.avatarUrl,
                                    currentUserName = effectiveUser.name
                                )
                            }

                            YukiNavTab.MOMENTS -> {
                                MomentsFeedScreen(
                                    moments = moments,
                                    commentsMap = momentComments,
                                    onLikeClick = { repository.toggleLikeMoment(it) },
                                    onSaveClick = { repository.toggleSaveMoment(it) },
                                    onAddComment = { momentId, text -> repository.addMomentComment(momentId, text) },
                                    onFollowToggle = { repository.toggleFollowUser(it) },
                                    onDeleteOwnMoment = { repository.deleteOwnMoment(it) },
                                    onReportMoment = { moment, reason ->
                                        repository.reportUserOrContent("moment", moment.id, moment.userName, reason, "")
                                    },
                                    onOpenUserProfile = { userId ->
                                        activeProfileUserId = userId
                                        returnToVoiceRoomAfterProfile = false
                                        subScreen = SubScreen.USER_PROFILE
                                    },
                                    onPostMoment = { img, caption ->
                                        repository.postMoment(img, caption)
                                    },
                                    onCreateMomentClick = {
                                        subScreen = SubScreen.MOMENT_COMPOSER
                                    }
                                )
                            }

                            YukiNavTab.PROFILE -> {
                                ProfileScreen(
                                    user = currentUser,
                                    onOpenAddContact = { subScreen = SubScreen.ADD_CONTACT },
                                    onShowQr = { subScreen = SubScreen.QR_PROFILE },
                                    onOpenEditProfile = { subScreen = SubScreen.EDIT_PROFILE },
                                    onOpenMoments = { currentTab = YukiNavTab.MOMENTS },
                                    onOpenSavedMoments = { subScreen = SubScreen.SAVED_MOMENTS },
                                    onOpenVisitors = { subScreen = SubScreen.VISITORS_LIST },
                                    onOpenContacts = { subScreen = SubScreen.CONTACTS_LIST },
                                    onSwitchToChatsTab = { currentTab = YukiNavTab.CHATS },
                                    onSwitchToCallsTab = { subScreen = SubScreen.CALLS },
                                    onOpenPrivacySecurity = { subScreen = SubScreen.PRIVACY_SECURITY_HUB },
                                    onOpenNotifications = { subScreen = SubScreen.SETTINGS_NOTIFICATIONS },
                                    onOpenAppearance = { subScreen = SubScreen.SETTINGS_APPEARANCE },
                                    onOpenStorage = { subScreen = SubScreen.SETTINGS_STORAGE },
                                    onOpenSettingsHub = { subScreen = SubScreen.SETTINGS_HUB },
                                    onOpenHelpSupport = { subScreen = SubScreen.SETTINGS_HELP },
                                    onOpenAboutYuki = { subScreen = SubScreen.SETTINGS_ABOUT },
                                    onOpenLegalDocument = { docType ->
                                        activeLegalDocType = docType
                                        subScreen = SubScreen.LEGAL_DOCUMENT
                                    },
                                    onOpenHiddenChats = { subScreen = SubScreen.HIDDEN_CHATS },
                                    hasLowAccountSecurity = !privacySettings.appLockEnabled,
                                    onUpdateAvatar = { url ->
                                        repository.updateUserProfile(
                                            name = currentUser?.name ?: "",
                                            username = currentUser?.username ?: "",
                                            bio = currentUser?.bio ?: "",
                                            avatarUrl = url
                                        )
                                    }
                                )
                            }
                        }
                    }
                    }
                }
                }
            }
        }

        // Persistent Draggable Mini-Player Overlay across all main tabs & sub-screens when minimised
        val minimisedSession = activeVoiceSession
        if (minimisedSession != null &&
            minimisedSession.isMinimised &&
            subScreen != SubScreen.VOICE_ROOM_SETTINGS &&
            subScreen != SubScreen.INVITE_FRIENDS_TO_ROOM
        ) {
            VoiceRoomMiniPlayer(
                session = minimisedSession,
                hasBottomBar = subScreen == SubScreen.NONE,
                onExpand = {
                    sessionManager.expandRoom()
                    subScreen = SubScreen.VOICE_ROOM_ACTIVE
                },
                onRequestLeave = {
                    sessionManager.requestLeaveConfirm()
                },
                onPositionChanged = { xFrac, yFrac ->
                    sessionManager.saveMiniPlayerPosition(xFrac, yFrac)
                }
            )
        }

        // Global Leave Confirmation ("Leave <Room Name>?")
        if (minimisedSession != null && minimisedSession.showLeaveConfirmDialog) {
            LeaveRoomConfirmDialog(
                roomTitle = minimisedSession.room.title,
                onConfirmLeave = {
                    sessionManager.dismissLeaveConfirm()
                    sessionManager.leaveActiveRoom()
                    if (subScreen == SubScreen.VOICE_ROOM_ACTIVE ||
                        subScreen == SubScreen.VOICE_ROOM_SETTINGS ||
                        subScreen == SubScreen.INVITE_FRIENDS_TO_ROOM
                    ) {
                        subScreen = SubScreen.NONE
                    }
                },
                onDismiss = { sessionManager.dismissLeaveConfirm() }
            )
        }

        // Global Switch Room Confirmation (Only one active room at a time)
        pendingRoomSwitch?.let { pending ->
            SwitchRoomConfirmDialog(
                currentRoomTitle = activeVoiceSession?.room?.title ?: "current room",
                targetRoomTitle = pending.targetRoom.title,
                onConfirmSwitch = {
                    sessionManager.confirmSwitchRoom(effectiveUser)
                    subScreen = SubScreen.VOICE_ROOM_ACTIVE
                },
                onDismiss = { sessionManager.dismissPendingSwitch() }
            )
        }

        // Global Password Prompt for Password-Protected Rooms
        pendingPasswordRoom?.let { lockedRoom ->
            RoomPasswordDialog(
                roomTitle = lockedRoom.title,
                isVerifying = passwordVerifying,
                errorText = passwordError,
                onConfirm = { rawPass ->
                    passwordVerifying = true
                    passwordError = null
                    scope.launch {
                        val verifyRes = voiceRoomRepository.verifyRoomPassword(lockedRoom.id, rawPass)
                        passwordVerifying = false
                        if (verifyRes.isSuccess) {
                            val proof = verifyRes.getOrThrow()
                            sessionManager.dismissPasswordPrompt()
                            val enterRes = sessionManager.enterRoom(lockedRoom, effectiveUser, proof)
                            if (enterRes.isFailure) {
                                Toast.makeText(
                                    context,
                                    enterRes.exceptionOrNull()?.message ?: "Could not join room",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } else {
                            passwordError = verifyRes.exceptionOrNull()?.message ?: "Incorrect password."
                        }
                    }
                },
                onDismiss = {
                    passwordVerifying = false
                    passwordError = null
                    sessionManager.dismissPasswordPrompt()
                }
            )
        }
    }
}
