package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.model.*
import com.example.ui.components.VoiceRoomMiniPlayer
import com.example.ui.components.YukiBottomNavBar
import com.example.ui.components.YukiBottomNavItemData
import com.example.ui.components.YukiIconName
import com.example.ui.components.YukiPinBoxes
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CompleteProfileScreen
import com.example.ui.screens.NotificationSettingsScreen
import com.example.ui.screens.groupContactsAlphabetically
import com.example.ui.screens.voiceroom.CreateVoiceRoomScreen
import com.example.ui.screens.voiceroom.OwnerEndRoomConfirmDialog
import com.example.ui.screens.voiceroom.OwnerLeaveRoomDialog
import com.example.ui.screens.voiceroom.RoomSettingsScreen
import com.example.ui.screens.voiceroom.VoiceRoomDiscoverScreen
import com.example.ui.theme.YukiTheme
import com.example.util.PasswordHasher
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VoiceRoomRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `firestore database resource and password hashing are deterministic`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbId = context.getString(R.string.firestore_database_id)
        assertEquals("ai-studio-android-yuki-27d8f311-1996-43b6-b048-36e559306c83", dbId)

        val h1 = PasswordHasher.sha256Hex("secret123", "room_100001")
        val h2 = PasswordHasher.sha256Hex("secret123", "room_100001")
        val h3 = PasswordHasher.sha256Hex("secret123", "room_100002")
        assertEquals(64, h1.length)
        assertEquals(h1, h2)
        assertNotEquals(h1, h3)
    }

    @Test
    fun `voice room model roles and safe enum parsing`() {
        val room = VoiceRoom(
            id = "room_847291",
            publicRoomId = "847291",
            ownerId = "owner_1",
            adminUids = listOf("admin_2"),
            category = "Music",
            backgroundId = "unknown_future_bg"
        )
        assertTrue(room.isOwner("owner_1"))
        assertTrue(room.isAdmin("owner_1"))
        assertTrue(room.isAdmin("admin_2"))
        assertFalse(room.isAdmin("listener_3"))
        assertEquals(RoomCategory.MUSIC, room.categoryEnum())
        assertEquals(RoomBackground.BRIEF, room.backgroundEnum())
        assertEquals("Chat", RoomCategory.CHAT.wireValue)
        assertEquals("Chats", RoomCategory.CHAT.displayLabel)
        assertFalse(RoomCategory.selectableTags.isEmpty())
        assertEquals("mist", RoomBackground.MIST.wireValue)
    }

    @Test
    fun `alphabetical contact grouping filters queries and buckets non-letters under hash`() {
        val sample = listOf(
            Contact(id = "1", name = "Akira", yukiId = "100 200 300", username = "@akira", bio = "", avatarUrl = ""),
            Contact(id = "2", name = "99Bot", yukiId = "400 500 600", username = "@99bot", bio = "", avatarUrl = ""),
            Contact(id = "3", name = "Mina", yukiId = "700 800 900", username = "@mina", bio = "", avatarUrl = "")
        )
        val allGrouped = groupContactsAlphabetically(sample, "")
        assertEquals(listOf("1"), allGrouped["A"]?.map { it.id })
        assertEquals(listOf("3"), allGrouped["M"]?.map { it.id })
        assertEquals(listOf("2"), allGrouped["#"]?.map { it.id })

        val filtered = groupContactsAlphabetically(sample, "700")
        assertEquals(1, filtered.size)
        assertEquals(listOf("3"), filtered["M"]?.map { it.id })
    }

    @Test
    fun `five tab bottom navigation renders exact order and switches tabs`() {
        var selectedId by mutableStateOf("HOME")
        val items = listOf(
            YukiBottomNavItemData(
                id = "HOME",
                label = "Home",
                selectedIcon = YukiIconName.NAV_WEPLAY,
                unselectedIcon = YukiIconName.NAV_WEPLAY,
                selectedIconRes = R.drawable.ic_nav_home_filled,
                unselectedIconRes = R.drawable.ic_nav_home
            ),
            YukiBottomNavItemData(
                id = "VOICE_ROOMS",
                label = "Voice Rooms",
                selectedIcon = YukiIconName.NAV_VOICE_ROOM,
                unselectedIcon = YukiIconName.NAV_VOICE_ROOM,
                selectedIconRes = R.drawable.ic_nav_voice_room_filled,
                unselectedIconRes = R.drawable.ic_nav_voice_room
            ),
            YukiBottomNavItemData(
                id = "CHATS",
                label = "Chats",
                selectedIcon = YukiIconName.NAV_CHATS,
                unselectedIcon = YukiIconName.NAV_CHATS,
                unreadCount = 3,
                selectedIconRes = R.drawable.ic_nav_chats_filled,
                unselectedIconRes = R.drawable.ic_nav_chats
            ),
            YukiBottomNavItemData(
                id = "MOMENTS",
                label = "Moments",
                selectedIcon = YukiIconName.NAV_DISCOVER,
                unselectedIcon = YukiIconName.NAV_DISCOVER,
                showDot = true,
                selectedIconRes = R.drawable.ic_nav_moments_filled,
                unselectedIconRes = R.drawable.ic_nav_moments
            ),
            YukiBottomNavItemData(
                id = "PROFILE",
                label = "Profile",
                selectedIcon = YukiIconName.NAV_ME,
                unselectedIcon = YukiIconName.NAV_ME,
                selectedIconRes = R.drawable.ic_nav_profile_filled,
                unselectedIconRes = R.drawable.ic_nav_profile
            )
        )

        composeRule.setContent {
            YukiTheme {
                YukiBottomNavBar(
                    items = items,
                    selectedId = selectedId,
                    onSelect = { selectedId = it }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bottom_nav_home").assertIsDisplayed()
        composeRule.onNodeWithTag("bottom_nav_voice_rooms").assertIsDisplayed()
        composeRule.onNodeWithTag("bottom_nav_chats").assertIsDisplayed()
        composeRule.onNodeWithTag("bottom_nav_moments").assertIsDisplayed()
        composeRule.onNodeWithTag("bottom_nav_profile").assertIsDisplayed()
        composeRule.onNodeWithText("Home").assertIsDisplayed()
        composeRule.onNodeWithText("Voice Rooms").assertIsDisplayed()
        composeRule.onNodeWithText("Chats").assertIsDisplayed()
        composeRule.onNodeWithText("Moments").assertIsDisplayed()
        composeRule.onNodeWithText("Profile").assertIsDisplayed()

        composeRule.onNodeWithTag("bottom_nav_voice_rooms").performClick()
        assertEquals("VOICE_ROOMS", selectedId)
        composeRule.onNodeWithTag("bottom_nav_profile").performClick()
        assertEquals("PROFILE", selectedId)
    }

    @Test
    fun `pin boxes filter non-digits and fire completion after four digits`() {
        var pinValue by mutableStateOf("")
        var completedPin: String? = null

        composeRule.setContent {
            YukiTheme {
                YukiPinBoxes(
                    value = pinValue,
                    onValueChange = { pinValue = it },
                    masked = true,
                    autoFocus = false,
                    onComplete = { completedPin = it }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("pin_box_0").assertIsDisplayed()
        composeRule.onNodeWithTag("pin_box_3").assertIsDisplayed()
        composeRule.onNode(hasSetTextAction()).performTextInput("1a2b3c4d")
        composeRule.waitForIdle()

        assertEquals("1234", pinValue)
        assertEquals("1234", completedPin)
    }

    @Test
    fun `create voice room validates empty room name`() {
        composeRule.setContent {
            YukiTheme {
                CreateVoiceRoomScreen(
                    onCreateRoom = { _, _, _, _, _, _, _ -> Result.failure(IllegalStateException("unused")) },
                    onRoomCreated = {},
                    onBack = {},
                    defaultOwnerName = ""
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("submit_create_room_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("create_room_name_error").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `discover screen hides create bar when room session is active and triggers tab callbacks`() {
        val room = VoiceRoom(
            id = "room_204182",
            publicRoomId = "204182",
            ownerId = "host_1",
            ownerName = "Sakura",
            title = "Tokyo Acoustic Lounge",
            category = "Music",
            onlineCount = 7
        )
        var selectedTab = DiscoverPrimaryTab.ALL
        var joinedRoom: VoiceRoom? = null

        composeRule.setContent {
            YukiTheme {
                VoiceRoomDiscoverScreen(
                    uiState = UiState.Success(listOf(room)),
                    selectedTab = selectedTab,
                    selectedCategory = null,
                    isSearchOpen = false,
                    searchQuery = "",
                    isRefreshing = false,
                    activeSession = ActiveVoiceRoomSession(roomId = room.id, room = room, isMinimised = true),
                    onSelectTab = { selectedTab = it },
                    onSelectCategory = {},
                    onOpenSearch = {},
                    onCloseSearch = {},
                    onSearchQueryChange = {},
                    onLookupRoomByCode = {},
                    onRefresh = {},
                    onRetry = {},
                    onLoadMore = {},
                    onJoinRoom = { joinedRoom = it },
                    onResumeActiveRoom = {},
                    onCreateRoomClick = {}
                )
            }
        }

        composeRule.onAllNodesWithText("Tokyo Acoustic Lounge").onFirst().assertIsDisplayed()
        composeRule.onNodeWithTag("active_room_discover_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("discover_tab_popular").performClick()
        assertEquals(DiscoverPrimaryTab.POPULAR, selectedTab)
        composeRule.onNodeWithTag("voice_room_card_204182").performClick()
        assertEquals("room_204182", joinedRoom?.id)
    }

    @Test
    fun `mini player renders live indicator and invokes expand and leave confirm`() {
        val room = VoiceRoom(
            id = "room_990011",
            publicRoomId = "990011",
            ownerId = "host_1",
            title = "Anime Discussion"
        )
        var expanded = false
        var leaveRequested = false

        composeRule.setContent {
            YukiTheme {
                VoiceRoomMiniPlayer(
                    session = ActiveVoiceRoomSession(
                        roomId = room.id,
                        room = room,
                        micEnabled = true,
                        isMinimised = true
                    ),
                    hasBottomBar = true,
                    onExpand = { expanded = true },
                    onRequestLeave = { leaveRequested = true },
                    onPositionChanged = { _, _ -> }
                )
            }
        }

        composeRule.onNodeWithText("Anime Discussion").assertIsDisplayed()
        composeRule.onNodeWithTag("mini_player_live_dot", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("mini_player_close_button").performClick()
        assertTrue(leaveRequested)
        composeRule.onNodeWithTag("voice_room_mini_player").performClick()
        assertTrue(expanded)
    }

    @Test
    fun `room settings includes partner seat and displays supported controls for owner`() {
        val room = VoiceRoom(
            id = "room_551234",
            publicRoomId = "551234",
            ownerId = "owner_uid",
            title = "Late Night Tea"
        )

        composeRule.setContent {
            YukiTheme {
                RoomSettingsScreen(
                    room = room,
                    currentUserId = "owner_uid",
                    onUpdateSettings = { _, _, _, _, _, _, _, _ -> Result.success(Unit) },
                    onUpdatePassword = { _, _ -> Result.success(Unit) },
                    onCloseRoom = { Result.success(Unit) },
                    onBack = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_room_title_row").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_partner_seat_row").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_partner_seat_switch").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_ban_text_switch").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_ban_photo_switch").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_password_switch").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `room settings shows permission denial message for regular listener`() {
        val room = VoiceRoom(
            id = "room_551234",
            publicRoomId = "551234",
            ownerId = "owner_uid",
            title = "Late Night Tea"
        )

        composeRule.setContent {
            YukiTheme {
                RoomSettingsScreen(
                    room = room,
                    currentUserId = "listener_uid",
                    onUpdateSettings = { _, _, _, _, _, _, _, _ -> Result.success(Unit) },
                    onUpdatePassword = { _, _ -> Result.success(Unit) },
                    onCloseRoom = { Result.success(Unit) },
                    onBack = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Only the room owner or authorized admins can change settings.")
            .assertIsDisplayed()
    }

    @Test
    fun `notification settings renders toggles and persists user updates`() {
        var msgPref: Boolean? = null
        var soundPref: Boolean? = null
        composeRule.setContent {
            YukiTheme {
                NotificationSettingsScreen(
                    onBack = {},
                    messagesEnabled = true,
                    soundEnabled = true,
                    vibrateEnabled = false,
                    onUpdatePrefs = { msg, snd, _ ->
                        msg?.let { msgPref = it }
                        snd?.let { soundPref = it }
                    }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Notify me when I receive a message").assertIsDisplayed()
        composeRule.onNodeWithText("Sound").assertIsDisplayed()
        composeRule.onNodeWithText("Vibration").assertIsDisplayed()
        composeRule.onAllNodes(isToggleable())[0].performClick()
        composeRule.onAllNodes(isToggleable())[1].performClick()
        composeRule.waitForIdle()
        assertEquals(false, msgPref)
        assertEquals(false, soundPref)
    }

    @Test
    fun `auth screen renders Yuki branding, Google CTA, Help, and legal links`() {
        composeRule.setContent {
            YukiTheme {
                AuthScreen(
                    onAuthSuccess = {},
                    skipSessionCheckForPreview = true
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Yuki").assertIsDisplayed()
        composeRule.onNodeWithText("Connect • Chat • Have Fun").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_help_button").assertIsDisplayed()
        composeRule.onNodeWithTag("google_sign_in_button").assertIsDisplayed()
        composeRule.onNodeWithText("Sign in with Google").assertIsDisplayed()
        composeRule.onNodeWithText("Terms of Service").assertIsDisplayed()
        composeRule.onNodeWithText("Privacy Policy").assertIsDisplayed()
    }

    @Test
    fun `complete profile validates name and gender before enabling Continue`() {
        var submittedName: String? = null
        var submittedGender: String? = null
        var submittedAge: String? = null

        composeRule.setContent {
            YukiTheme {
                CompleteProfileScreen(
                    user = User(
                        id = "u_1",
                        name = "",
                        yukiId = "100200300",
                        username = "@yuki",
                        bio = "",
                        avatarUrl = "",
                        email = "yuki@example.com",
                        qrToken = "qr_u_1"
                    ),
                    onCompleteProfile = { name, gender, ageRange, _ ->
                        submittedName = name
                        submittedGender = gender
                        submittedAge = ageRange
                        Result.success(Unit)
                    },
                    onBack = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("complete_profile_continue").assertIsNotEnabled()

        composeRule.onNodeWithTag("complete_profile_name_input").performScrollTo().performTextInput("YukiChan")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("complete_profile_continue").assertIsNotEnabled()

        composeRule.onNodeWithTag("gender_option_female").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("complete_profile_continue").performScrollTo().assertIsEnabled()

        composeRule.onNodeWithTag("complete_profile_continue").performClick()
        composeRule.waitForIdle()
        assertEquals("YukiChan", submittedName)
        assertEquals("Female", submittedGender)
        assertEquals("18+", submittedAge)
    }

    @Test
    fun `owner leave dialog presents leave room and end room for everyone options`() {
        var leftRoom = false
        var endedRoom = false

        composeRule.setContent {
            YukiTheme {
                OwnerLeaveRoomDialog(
                    hasAuthorisedAdmin = true,
                    onLeave = { leftRoom = true },
                    onEndRoomForEveryone = { endedRoom = true },
                    onDismiss = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Leave Voice Room?").assertIsDisplayed()
        composeRule.onNodeWithTag("owner_dialog_leave_button").performClick()
        assertTrue(leftRoom)
        composeRule.onNodeWithTag("owner_dialog_end_all_button").performClick()
        assertTrue(endedRoom)
    }

    @Test
    fun `owner end room confirm dialog triggers endRoomForEveryone`() {
        var confirmedEnd = false

        composeRule.setContent {
            YukiTheme {
                OwnerEndRoomConfirmDialog(
                    onConfirmEndForEveryone = { confirmedEnd = true },
                    onDismiss = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("End room for everyone?").assertIsDisplayed()
        composeRule.onNodeWithText("End room").performClick()
        assertTrue(confirmedEnd)
    }
}
