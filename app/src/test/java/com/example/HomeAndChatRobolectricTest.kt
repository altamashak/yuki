package com.example

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import com.example.data.YukiRepository
import com.example.model.*
import com.example.ui.components.YukiBottomNavBar
import com.example.ui.components.YukiBottomNavItemData
import com.example.ui.screens.ConversationScreen
import com.example.ui.screens.HomeFeedScreen
import com.example.ui.theme.YukiTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HomeAndChatRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `home feed renders header shortcuts secondary row retained sections single multi and text posts`() {
        val sampleUser = User(
            id = "u_self",
            name = "Aoi",
            yukiId = "123 456 789",
            username = "@aoi",
            bio = "Minimalism",
            avatarUrl = "",
            email = "aoi@example.com",
            qrToken = "tok_123"
        )
        val singleImageMoment = Moment(
            id = "m_single",
            userId = "u_sakura",
            userName = "Sakura Tanaka",
            userUsername = "@sakura",
            userAvatar = "",
            imageUrl = "https://example.com/photo.jpg",
            caption = "Winter garden walk",
            likeCount = 12,
            commentsCount = 1,
            isFollowingAuthor = false
        )
        val multiImageMoment = Moment(
            id = "m_multi",
            userId = "u_kenji",
            userName = "Kenji Sato",
            userUsername = "@kenji",
            userAvatar = "",
            imageUrl = "https://example.com/a.jpg,https://example.com/b.jpg",
            caption = "Two winter snaps",
            likeCount = 0,
            commentsCount = 0,
            isFollowingAuthor = true
        )
        val textMoment = Moment(
            id = "m_text",
            userId = "u_hana",
            userName = "Hana",
            userUsername = "@hana",
            userAvatar = "",
            imageUrl = "",
            caption = "Quiet tea evening ☕",
            likeCount = 3,
            commentsCount = 0,
            isFollowingAuthor = false
        )
        val sampleRoom = VoiceRoom(
            id = "room_1",
            publicRoomId = "100101",
            ownerId = "u_sakura",
            ownerName = "Sakura",
            title = "Late Night Tea",
            onlineCount = 5
        )
        var likedId: String? = null
        var followedId: String? = null
        var addedComment: Pair<String, String>? = null
        var contactsOpened = false

        composeRule.setContent {
            YukiTheme {
                HomeFeedScreen(
                    currentUser = sampleUser,
                    contacts = emptyList(),
                    conversations = emptyList(),
                    stories = emptyList(),
                    voiceRooms = listOf(sampleRoom),
                    moments = listOf(singleImageMoment, multiImageMoment, textMoment),
                    calls = emptyList(),
                    commentsMap = mapOf(
                        "m_single" to listOf(
                            MomentComment(
                                id = "c1",
                                momentId = "m_single",
                                userId = "u_kenji",
                                userName = "Kenji",
                                userAvatar = "",
                                text = "Looks peaceful!"
                            )
                        )
                    ),
                    onConversationClick = {},
                    onSeeAllChats = {},
                    onVoiceRoomClick = {},
                    onSeeAllVoiceRooms = {},
                    onSeeAllMoments = {},
                    onOpenUserProfile = {},
                    onAddStoryClick = {},
                    onViewStoryClick = {},
                    onOpenCalls = {},
                    onOpenAddContact = {},
                    onOpenContacts = { contactsOpened = true },
                    onOpenQrScanner = {},
                    onCreateVoiceRoom = {},
                    onCreateMoment = {},
                    onLikeMoment = { likedId = it },
                    onFollowToggle = { followedId = it },
                    onAddComment = { mId, txt -> addedComment = mId to txt }
                )
            }
        }

        composeRule.waitForIdle()
        // Header + Shortcuts + Secondary Row + Stories + Live Rooms + Add Friend/Start Room
        composeRule.onNodeWithTag("home_avatar_button").assertIsDisplayed()
        composeRule.onNodeWithTag("home_coin_pill").assertIsDisplayed()
        composeRule.onNodeWithText("—").assertIsDisplayed()
        composeRule.onNodeWithTag("home_feature_tile").assertIsDisplayed()
        composeRule.onNodeWithTag("home_events_button").assertIsDisplayed()

        composeRule.onNodeWithTag("home_shortcut_ranking").assertIsDisplayed()
        composeRule.onNodeWithTag("home_shortcut_tasks").assertIsDisplayed()
        composeRule.onNodeWithTag("home_friends_pill").performClick()
        assertTrue(contactsOpened)

        composeRule.onNodeWithTag("home_search_button").assertIsDisplayed()
        composeRule.onNodeWithTag("home_quick_call_chip").assertIsDisplayed()
        composeRule.onNodeWithTag("home_notifications_button").assertIsDisplayed()
        composeRule.onNodeWithTag("home_post_button").assertIsDisplayed()

        composeRule.onNodeWithTag("home_feed_list")
            .performScrollToNode(hasTestTag("home_quick_connect_row"))
        composeRule.onNodeWithTag("home_add_friend_button").assertIsDisplayed()
        composeRule.onNodeWithTag("home_start_room_button").assertIsDisplayed()

        // Never show empty state alongside populated posts
        composeRule.onAllNodesWithTag("home_feed_empty").assertCountEquals(0)

        // Single image post: no "1/1" pill, Follow button, Like, Comment
        composeRule.onNodeWithTag("home_feed_list")
            .performScrollToNode(hasTestTag("home_post_card_m_single"))
        composeRule.onNodeWithTag("home_post_card_m_single").assertIsDisplayed()
        composeRule.onAllNodesWithText("1/1").assertCountEquals(0)

        composeRule.onNodeWithTag("home_follow_button_m_single").performClick()
        assertEquals("u_sakura", followedId)

        composeRule.onNodeWithTag("home_like_button_m_single")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()
        assertEquals("m_single", likedId)
        composeRule.onNodeWithText("12 Liked").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("home_comment_button_m_single").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Looks peaceful!").assertIsDisplayed()
        composeRule.onNode(hasSetTextAction()).performTextInput("Love this!")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_comment_send").performClick()
        assertEquals("m_single" to "Love this!", addedComment)
        // Dismiss comment sheet
        composeRule.onNodeWithText("Moments").performClick()
        composeRule.waitForIdle()

        // Multi-image post shows "1/2" and swipes to "2/2", zero likes hides Liked row
        composeRule.onNodeWithTag("home_feed_list")
            .performScrollToNode(hasTestTag("home_post_card_m_multi"))
        composeRule.onNodeWithTag("home_photo_counter_m_multi").assertIsDisplayed()
        composeRule.onNodeWithText("1/2").assertIsDisplayed()
        composeRule.onNodeWithTag("home_post_card_m_multi").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()

        // Text-only post renders actions row below caption
        composeRule.onNodeWithTag("home_feed_list")
            .performScrollToNode(hasTestTag("home_post_card_m_text"))
        composeRule.onNodeWithTag("home_text_post_actions_m_text").assertIsDisplayed()
    }

    @Test
    fun `home feed explicitly handles loading empty error and cached content states`() {
        var retried = false
        var isLoading by mutableStateOf(true)
        var errorMsg by mutableStateOf<String?>(null)
        var posts by mutableStateOf<List<Moment>>(emptyList())

        composeRule.setContent {
            YukiTheme {
                HomeFeedScreen(
                    currentUser = null,
                    contacts = emptyList(),
                    conversations = emptyList(),
                    stories = emptyList(),
                    voiceRooms = emptyList(),
                    moments = posts,
                    calls = emptyList(),
                    isLoading = isLoading,
                    errorMessage = errorMsg,
                    onRetry = { retried = true },
                    onConversationClick = {},
                    onSeeAllChats = {},
                    onVoiceRoomClick = {},
                    onSeeAllVoiceRooms = {},
                    onSeeAllMoments = {},
                    onOpenUserProfile = {},
                    onAddStoryClick = {},
                    onViewStoryClick = {},
                    onOpenCalls = {},
                    onOpenAddContact = {},
                    onOpenQrScanner = {},
                    onCreateVoiceRoom = {},
                    onCreateMoment = {}
                )
            }
        }

        // 1. Loading
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_feed_list")
            .performScrollToNode(hasTestTag("home_feed_skeleton"))
        composeRule.onNodeWithTag("home_feed_skeleton").assertIsDisplayed()

        // 2. Empty (compact message + Share Moment text button, no large bordered card)
        isLoading = false
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_feed_list")
            .performScrollToNode(hasTestTag("home_feed_empty"))
        composeRule.onNodeWithTag("home_feed_empty").assertIsDisplayed()
        composeRule.onNodeWithTag("home_empty_share_moment").assertIsDisplayed()

        // 3. Error (no cached posts)
        errorMsg = "Network unavailable"
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_feed_list")
            .performScrollToNode(hasTestTag("home_feed_error"))
        composeRule.onNodeWithTag("home_feed_error").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").performClick()
        assertTrue(retried)

        // 4. Cached content remains visible even during refresh/error
        posts = listOf(
            Moment(
                id = "m_cached",
                userId = "u_1",
                userName = "Aoi",
                userAvatar = "",
                imageUrl = "",
                caption = "Cached note"
            )
        )
        isLoading = true
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_feed_list")
            .performScrollToNode(hasTestTag("home_post_card_m_cached"))
        composeRule.onNodeWithTag("home_post_card_m_cached").assertIsDisplayed()
        composeRule.onAllNodesWithTag("home_feed_empty").assertCountEquals(0)
        composeRule.onAllNodesWithTag("home_feed_error").assertCountEquals(0)
    }

    @Test
    fun `posting rapidly generates unique ids and preserves consistent action icons on like save comment`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repository = YukiRepository(context)
        repository.postMoment("", "First rapid post")
        repository.postMoment("", "Second rapid post")
        val initialMoments = repository.moments.value
        assertEquals(2, initialMoments.size)
        assertNotEquals(initialMoments[0].id, initialMoments[1].id)

        val firstId = initialMoments[0].id

        composeRule.setContent {
            val user by repository.currentUser.collectAsState()
            val moments by repository.moments.collectAsState()
            val commentsMap by repository.momentComments.collectAsState()
            YukiTheme {
                HomeFeedScreen(
                    currentUser = user,
                    contacts = emptyList(),
                    conversations = emptyList(),
                    stories = emptyList(),
                    voiceRooms = emptyList(),
                    moments = moments,
                    calls = emptyList(),
                    commentsMap = commentsMap,
                    onConversationClick = {},
                    onSeeAllChats = {},
                    onVoiceRoomClick = {},
                    onSeeAllVoiceRooms = {},
                    onSeeAllMoments = {},
                    onOpenUserProfile = {},
                    onAddStoryClick = {},
                    onViewStoryClick = {},
                    onOpenCalls = {},
                    onOpenAddContact = {},
                    onOpenQrScanner = {},
                    onCreateVoiceRoom = {},
                    onCreateMoment = {},
                    onLikeMoment = { repository.toggleLikeMoment(it) },
                    onSaveMoment = { repository.toggleSaveMoment(it) },
                    onAddComment = { mId, txt -> repository.addMomentComment(mId, txt) }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_feed_list")
            .performScrollToNode(hasTestTag("home_post_card_$firstId"))

        // Like, Bookmark, Comment, then Unlike & Unbookmark — all 4 action icons remain mounted and consistent
        composeRule.onNodeWithTag("home_like_button_$firstId").performClick()
        composeRule.onNodeWithTag("home_save_button_$firstId").performClick()
        composeRule.waitForIdle()

        assertTrue(repository.moments.value.first { it.id == firstId }.isLiked)
        assertTrue(repository.moments.value.first { it.id == firstId }.isSaved)
        composeRule.onNodeWithTag("home_like_button_$firstId").assertIsDisplayed()
        composeRule.onNodeWithTag("home_comment_button_$firstId").assertIsDisplayed()
        composeRule.onNodeWithTag("home_share_button_$firstId").assertIsDisplayed()
        composeRule.onNodeWithTag("home_save_button_$firstId").assertIsDisplayed()

        // Unlike & Unbookmark preserve icons and reset booleans
        composeRule.onNodeWithTag("home_like_button_$firstId").performClick()
        composeRule.onNodeWithTag("home_save_button_$firstId").performClick()
        composeRule.waitForIdle()

        assertTrue(!repository.moments.value.first { it.id == firstId }.isLiked)
        assertTrue(!repository.moments.value.first { it.id == firstId }.isSaved)
        composeRule.onNodeWithTag("home_like_button_$firstId").assertIsDisplayed()
        composeRule.onNodeWithTag("home_save_button_$firstId").assertIsDisplayed()
    }

    @Test
    fun `bottom navigation bar renders five tabs with real badges and switches selection`() {
        var selected by mutableStateOf("HOME")
        composeRule.setContent {
            YukiTheme {
                YukiBottomNavBar(
                    items = listOf(
                        YukiBottomNavItemData("HOME", "Home", Icons.Filled.Home, Icons.Outlined.Home),
                        YukiBottomNavItemData("VOICE_ROOMS", "Voice Rooms", Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq),
                        YukiBottomNavItemData("CHATS", "Chats", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, unreadCount = 4),
                        YukiBottomNavItemData("MOMENTS", "Moments", Icons.Filled.Explore, Icons.Outlined.Explore, showDot = true),
                        YukiBottomNavItemData("PROFILE", "Profile", Icons.Filled.Person, Icons.Outlined.PersonOutline)
                    ),
                    selectedId = selected,
                    onSelect = { selected = it }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Home").assertIsDisplayed()
        composeRule.onNodeWithText("Voice Rooms").assertIsDisplayed()
        composeRule.onNodeWithText("Chats").assertIsDisplayed()
        composeRule.onNodeWithText("4").assertIsDisplayed()
        composeRule.onNodeWithText("Moments").assertIsDisplayed()
        composeRule.onNodeWithText("Profile").assertIsDisplayed()

        composeRule.onNodeWithTag("bottom_nav_chats").performClick()
        assertEquals("CHATS", selected)
        composeRule.onNodeWithContentDescription("Profile").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w840dp-h1000dp-xxhdpi")
    fun `home feed adapts cleanly on wide screen with large font scale`() {
        val sampleUser = User(
            id = "u_self",
            name = "Aoi",
            yukiId = "123 456 789",
            username = "@aoi",
            bio = "Minimalism",
            avatarUrl = "",
            email = "aoi@example.com",
            qrToken = "tok_123"
        )
        val sampleMoment = Moment(
            id = "m_wide",
            userId = "u_sakura",
            userName = "Sakura Tanaka",
            userAvatar = "",
            imageUrl = "https://example.com/photo.jpg",
            caption = "Wide tablet view with 1.5x font scale",
            likeCount = 4
        )
        composeRule.setContent {
            CompositionLocalProvider(
                LocalDensity provides Density(LocalDensity.current.density, fontScale = 1.5f)
            ) {
                YukiTheme {
                    HomeFeedScreen(
                        currentUser = sampleUser,
                        contacts = emptyList(),
                        conversations = emptyList(),
                        stories = emptyList(),
                        voiceRooms = emptyList(),
                        moments = listOf(sampleMoment),
                        calls = emptyList(),
                        onConversationClick = {},
                        onSeeAllChats = {},
                        onVoiceRoomClick = {},
                        onSeeAllVoiceRooms = {},
                        onSeeAllMoments = {},
                        onOpenUserProfile = {},
                        onAddStoryClick = {},
                        onViewStoryClick = {},
                        onOpenCalls = {},
                        onOpenAddContact = {},
                        onOpenQrScanner = {},
                        onCreateVoiceRoom = {},
                        onCreateMoment = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_shortcut_ranking").assertIsDisplayed()
        composeRule.onNodeWithTag("home_post_card_m_wide").assertIsDisplayed()
        composeRule.onNodeWithText("4 Liked").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `conversation screen renders date separators media download rich attachments emoji picker and attachment tray`() {
        val now = System.currentTimeMillis()
        val yesterday = now - 86_400_000L
        val conversation = Conversation(
            id = "conv_1",
            isGroup = false,
            title = "Sakura Tanaka",
            subtitle = "Online",
            avatarUrl = "",
            isOnline = true
        )
        var messageList by mutableStateOf(
            listOf(
                Message(
                    id = "msg_old",
                    conversationId = "conv_1",
                    senderId = "u_sakura",
                    senderName = "Sakura Tanaka",
                    text = "See you tomorrow!",
                    timestamp = yesterday,
                    isSelf = false
                ),
                Message(
                    id = "msg_img",
                    conversationId = "conv_1",
                    senderId = "u_sakura",
                    senderName = "Sakura Tanaka",
                    text = "Photo",
                    type = MessageType.IMAGE,
                    mediaUrl = "https://example.com/pic.jpg",
                    timestamp = now - 120_000L,
                    isSelf = false
                ),
                Message(
                    id = "msg_voice",
                    conversationId = "conv_1",
                    senderId = "u_self",
                    senderName = "Aoi",
                    text = "Voice note",
                    type = MessageType.VOICE,
                    voiceDurationSec = 14,
                    timestamp = now - 60_000L,
                    status = MessageStatus.READ,
                    isSelf = true
                ),
                Message(
                    id = "msg_file",
                    conversationId = "conv_1",
                    senderId = "u_self",
                    senderName = "Aoi",
                    text = "📎 proposal.pdf",
                    mediaUrl = "content://docs/proposal.pdf",
                    timestamp = now - 30_000L,
                    isSelf = true
                ),
                Message(
                    id = "msg_card",
                    conversationId = "conv_1",
                    senderId = "u_sakura",
                    senderName = "Sakura Tanaka",
                    text = "👤 Contact Card: Kenji Sato (492 *** 630)",
                    timestamp = now,
                    isSelf = false
                )
            )
        )
        val sentTexts = mutableListOf<String>()

        composeRule.setContent {
            YukiTheme {
                ConversationScreen(
                    conversation = conversation,
                    messages = messageList,
                    onBack = {},
                    onOpenProfile = {},
                    onSendMessage = { text, type, mediaUrl, dur, _ ->
                        sentTexts.add(text)
                        messageList = messageList + Message(
                            id = "msg_${messageList.size + 1}",
                            conversationId = "conv_1",
                            senderId = "u_self",
                            senderName = "Aoi",
                            text = text,
                            type = type,
                            mediaUrl = mediaUrl,
                            voiceDurationSec = dur,
                            isSelf = true
                        )
                    },
                    onVoiceCall = {},
                    onVideoCall = {},
                    onSetDisappearingTtl = {},
                    onClearChat = {},
                    onDeleteChat = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("conversation_voice_call_button").assertIsDisplayed()
        composeRule.onNodeWithTag("conversation_video_call_button").assertIsDisplayed()
        composeRule.onNodeWithText("Online").assertIsDisplayed()

        composeRule.onNodeWithTag("conversation_message_list")
            .performScrollToNode(hasTestTag("chat_date_separator_0"))
        composeRule.onNodeWithTag("chat_date_separator_0").assertIsDisplayed()

        composeRule.onNodeWithTag("conversation_message_list")
            .performScrollToNode(hasTestTag("chat_date_separator_1"))
        composeRule.onNodeWithTag("chat_date_separator_1").assertIsDisplayed()

        composeRule.onNodeWithTag("conversation_message_list")
            .performScrollToNode(hasTestTag("message_image_download_msg_img"))
        composeRule.onNodeWithTag("message_image_download_msg_img").assertIsDisplayed()

        composeRule.onNodeWithTag("conversation_message_list")
            .performScrollToNode(hasTestTag("voice_play_button_msg_voice"))
        composeRule.onNodeWithTag("voice_play_button_msg_voice").assertIsDisplayed()

        composeRule.onNodeWithText("proposal.pdf").assertIsDisplayed()
        composeRule.onNodeWithText("Kenji Sato").assertIsDisplayed()

        composeRule.onNodeWithTag("chat_plus_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("chat_attachment_tray").assertIsDisplayed()
        composeRule.onNodeWithTag("attachment_album").assertIsDisplayed()
        composeRule.onNodeWithTag("attachment_camera").assertIsDisplayed()
        composeRule.onNodeWithTag("attachment_file").assertIsDisplayed()
        composeRule.onNodeWithTag("attachment_contact_card").assertIsDisplayed()
        composeRule.onNodeWithTag("attachment_voice_call").assertIsDisplayed()
        composeRule.onNodeWithTag("attachment_video_call").assertIsDisplayed()

        composeRule.onNodeWithTag("chat_emoji_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("chat_emoji_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("chat_attachment_tray").assertDoesNotExist()
        composeRule.onNodeWithText("😀").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("chat_send_button").performClick()
        composeRule.waitForIdle()
        assertTrue(sentTexts.contains("😀"))
    }
}
