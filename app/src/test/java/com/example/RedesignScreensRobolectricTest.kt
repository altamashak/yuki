package com.example

import android.content.Context
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.YukiRepository
import com.example.data.YukiShowcaseSeeds
import com.example.model.*
import com.example.ui.components.FloatingChatBubble
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.GoldPurchaseScreen
import com.example.ui.screens.GoldShopScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RankingScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.voiceroom.RoomInfoSheet
import com.example.ui.screens.voiceroom.VoiceRoomSeatStage
import com.example.ui.theme.YukiTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RedesignScreensRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `voice room seat stage renders 9 standard seats and away scrim`() {
        val room = VoiceRoom(
            id = "room_9",
            publicRoomId = "900111",
            ownerId = "owner_1",
            ownerName = "Altamash",
            title = "Chill Stage",
            partnerSeatMode = "OFF",
            awayUserIds = listOf("u_away")
        )
        val seats = (1..8).map { idx ->
            when (idx) {
                1 -> VoiceRoomSeat(
                    id = "1",
                    seatIndex = 1,
                    occupantId = "u_away",
                    occupantName = "Kenji",
                    micEnabled = false
                )
                2 -> VoiceRoomSeat(
                    id = "2",
                    seatIndex = 2,
                    locked = true
                )
                else -> VoiceRoomSeat(id = idx.toString(), seatIndex = idx)
            }
        }

        composeRule.setContent {
            YukiTheme {
                VoiceRoomSeatStage(
                    room = room,
                    seats = seats,
                    speakingLevels = emptyMap(),
                    currentUserId = "owner_1",
                    ownerReconnecting = false,
                    ownerLeft = false,
                    hasSecondaryChip = true,
                    onTopHostClick = {},
                    onPartnerSeatClick = {},
                    onSeatClick = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("voice_room_host_card").assertIsDisplayed()
        composeRule.onNodeWithText("Leave").assertIsDisplayed()
        for (idx in 1..8) {
            composeRule.onNodeWithTag("voice_room_seat_$idx").assertExists()
        }
        composeRule.onAllNodesWithContentDescription("Locked seat").assertCountEquals(1)
        composeRule.onAllNodesWithContentDescription("Open seat").assertCountEquals(6)
        assertEquals(0, composeRule.onAllNodes(hasTestTag("voice_room_partner_seat")).fetchSemanticsNodes().size)
    }

    @Test
    fun `voice room seat stage renders 10 seats in partner mode`() {
        val room = VoiceRoom(
            id = "room_10",
            publicRoomId = "900222",
            ownerId = "owner_1",
            ownerName = "Altamash",
            title = "Partner Stage",
            partnerSeatMode = "ENABLED"
        )
        val seats = (1..8).map { VoiceRoomSeat(id = it.toString(), seatIndex = it) }

        composeRule.setContent {
            YukiTheme {
                VoiceRoomSeatStage(
                    room = room,
                    seats = seats,
                    speakingLevels = emptyMap(),
                    currentUserId = "owner_1",
                    ownerReconnecting = false,
                    ownerLeft = false,
                    hasSecondaryChip = false,
                    onTopHostClick = {},
                    onPartnerSeatClick = {},
                    onSeatClick = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("voice_room_host_card").assertIsDisplayed()
        composeRule.onNodeWithTag("voice_room_partner_seat").assertIsDisplayed()
        composeRule.onNodeWithTag("voice_room_seat_8").assertExists()
    }

    @Test
    fun `room info sheet shows follow and join for non-member and gear for edit admin`() {
        val room = VoiceRoom(
            id = "room_info",
            publicRoomId = "3515133",
            ownerId = "owner_1",
            ownerName = "Kuro",
            title = "Midnight Lounge",
            membersCount = 24,
            adminUids = listOf("admin_edit"),
            adminPermissions = mapOf("admin_edit" to setOf(AdminPermission.EDIT_ROOM))
        )
        val members = listOf(
            VoiceRoomMember(userId = "owner_1", name = "Kuro", role = RoomRole.OWNER.wireValue),
            VoiceRoomMember(userId = "admin_edit", name = "Sora", role = RoomRole.ADMIN.wireValue)
        )

        composeRule.setContent {
            YukiTheme {
                RoomInfoSheet(
                    room = room,
                    members = members,
                    seats = emptyList(),
                    currentUserId = "admin_edit",
                    conversations = emptyList(),
                    isFollowingRoom = false,
                    isJoinedMember = false,
                    onDismiss = {},
                    onOpenSettings = {},
                    onOpenUserProfile = { _, _, _ -> },
                    onShareToChat = {},
                    onAdminInviteToSeat = { _, _ -> },
                    onAdminMuteMember = { _, _, _ -> },
                    onAdminRemoveFromSeat = { _, _ -> },
                    onAdminToggleRole = { _, _ -> },
                    onAdminKickBan = { _, _, _ -> }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("room_info_settings_button").assertIsDisplayed()
        composeRule.onNodeWithTag("room_info_follow_button").assertIsDisplayed()
        composeRule.onNodeWithTag("room_info_join_button").assertIsDisplayed()
        composeRule.onNodeWithTag("room_info_online_row").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("room_info_members_row").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `floating chat bubble hides when unread count is zero`() {
        composeRule.setContent {
            YukiTheme {
                FloatingChatBubble(
                    visible = true,
                    totalUnread = 0,
                    normX = 0.85f,
                    normY = 0.55f,
                    reservedZones = emptyList(),
                    hasBottomBar = true,
                    onPositionChanged = { _, _ -> },
                    onClick = {}
                )
            }
        }

        composeRule.waitForIdle()
        assertEquals(0, composeRule.onAllNodes(hasTestTag("floating_chat_bubble")).fetchSemanticsNodes().size)
    }

    @Test
    fun `floating chat bubble renders and caps badge at 99 plus when unread exceeds 99`() {
        composeRule.setContent {
            YukiTheme {
                FloatingChatBubble(
                    visible = true,
                    totalUnread = 128,
                    normX = 0.85f,
                    normY = 0.55f,
                    reservedZones = emptyList(),
                    hasBottomBar = true,
                    onPositionChanged = { _, _ -> },
                    onClick = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("floating_chat_bubble").assertIsDisplayed()
        composeRule.onNodeWithTag("floating_chat_bubble_badge", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("99+", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `gold shop renders all 6 tiers without dollar sign and blocks checkout when flag is disabled`() {
        composeRule.setContent {
            YukiTheme {
                GoldShopScreen(
                    coinBalance = 350,
                    config = GoldShopFeatureConfig(qrPaymentEnabled = false, qrAssetPresent = false),
                    onSelectPackage = {},
                    onOpenHistory = {},
                    onBack = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gold_shop_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("gold_shop_disabled_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("gold_package_gold_1500").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("gold_package_gold_75000").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("₹99", useUnmergedTree = true).assertExists()
        assertEquals(0, composeRule.onAllNodesWithText("$", substring = true).fetchSemanticsNodes().size)

        composeRule.onNodeWithTag("gold_package_gold_1500").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Payment unavailable").assertIsDisplayed()
    }

    @Test
    fun `gold purchase proof validation rejects invalid input and never auto-credits coins`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = YukiRepository(context)
        val initialCoins = repo.coinBalance.value

        val disabledRes = repo.createGoldOrder(YUKI_GOLD_PACKAGES.first())
        assertTrue(disabledRes.isFailure)

        assertTrue(repo.validateProofAttachment("image/png", 1024L, "UTR12345678", confirmedPaid = false).isFailure)
        assertTrue(repo.validateProofAttachment("image/png", 1024L, "123", confirmedPaid = true).isFailure)
        assertTrue(repo.validateProofAttachment("image/png", 9L * 1024L * 1024L, "UTR12345678", confirmedPaid = true).isFailure)
        assertTrue(repo.validateProofAttachment("application/pdf", 1024L, "UTR12345678", confirmedPaid = true).isFailure)
        assertTrue(repo.validateProofAttachment("image/png", 2048L, "UTR1234567890", confirmedPaid = true).isSuccess)
        assertEquals(initialCoins, repo.coinBalance.value)
    }

    @Test
    fun `gold purchase screen renders after paying divider and selected package totals`() {
        val order = GoldOrder(
            id = "YKG-1001",
            userId = "u_1",
            packageId = "gold_7500",
            baseGold = 7500,
            bonusGold = 450,
            totalGold = 7950,
            amountPaise = 49900L,
            priceInr = 499,
            status = GoldOrderStatus.AWAITING_PAYMENT
        )

        composeRule.setContent {
            YukiTheme {
                GoldPurchaseScreen(
                    order = order,
                    coinBalance = 500,
                    config = GoldShopFeatureConfig(qrPaymentEnabled = true, qrAssetPresent = false),
                    onSubmitProof = { _, _, _, _, _, _, _ -> Result.success(order) },
                    onExpireCheck = {},
                    onOpenHistory = {},
                    onBack = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("7500 Gold").assertIsDisplayed()
        composeRule.onNodeWithText("+450 bonus · 7950 total").assertIsDisplayed()
        composeRule.onNodeWithTag("gold_qr_unavailable_plate").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("AFTER PAYING").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `profile screen renders redesigned R10 shortcuts and Free badge`() {
        val testUser = User(
            id = "u_me",
            name = "Altamash",
            yukiId = "100 200 300",
            username = "@altamash",
            bio = "Voice & Moments",
            avatarUrl = "",
            email = "altamash@example.com",
            qrToken = "qr_me",
            level = 4
        )
        composeRule.setContent {
            YukiTheme {
                ProfileScreen(
                    user = testUser,
                    onOpenAddContact = {},
                    onShowQr = {},
                    onOpenEditProfile = {},
                    onOpenMoments = {},
                    onOpenSavedMoments = {},
                    onOpenVisitors = {},
                    onOpenContacts = {},
                    onSwitchToChatsTab = {},
                    onSwitchToCallsTab = {},
                    onOpenPrivacySecurity = {},
                    onOpenNotifications = {},
                    onOpenAppearance = {},
                    onOpenStorage = {},
                    onOpenSettingsHub = {},
                    onOpenHelpSupport = {},
                    onOpenAboutYuki = {},
                    onOpenLegalDocument = {},
                    coinBalance = 1280L,
                    visitorsCount = 5
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("me_shortcut_vip").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("me_shortcut_shop").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("me_shortcut_play_show").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("me_shortcut_my_home").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Free", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithText("VIP Center", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `ranking screen renders segmented Weekly and Global tabs`() {
        composeRule.setContent {
            YukiTheme {
                RankingScreen(
                    entries = YukiShowcaseSeeds.defaultRankingEntries,
                    currentUserId = "u_danger",
                    onUserClick = {},
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Weekly").assertIsDisplayed()
        composeRule.onNodeWithText("Global").assertIsDisplayed()
    }

    @Test
    fun `tasks screen renders claimable daily tasks`() {
        composeRule.setContent {
            YukiTheme {
                TasksScreen(
                    tasks = YukiShowcaseSeeds.defaultDailyTasks,
                    coinBalance = 350,
                    onClaimTask = {},
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("task_claim_tk_1").assertIsDisplayed()
    }

    @Test
    fun `friends screen renders Friends Requests and Following tabs`() {
        composeRule.setContent {
            YukiTheme {
                FriendsScreen(
                    contacts = YukiShowcaseSeeds.defaultContacts,
                    onOpenProfile = {},
                    onMessageContact = {},
                    onAddFriend = {},
                    onBack = {}
                )
            }
        }
        composeRule.waitForIdle()
        composeRule.onAllNodesWithText("Friends").assertCountEquals(2)
        composeRule.onNodeWithText("Requests").assertIsDisplayed()
        composeRule.onNodeWithText("Following").assertIsDisplayed()
    }
}
