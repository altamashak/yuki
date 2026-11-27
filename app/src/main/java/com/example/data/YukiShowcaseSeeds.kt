package com.example.data

import com.example.R
import com.example.model.*

/**
 * Typed showcase fixtures mirroring S1, S4, S5, S6–S8, S13–S14, and §7.4 inferred screens.
 * Uses local generated/bundled drawables (`res://drawable/...` URI scheme resolved by avatar/media helpers)
 * and preserves exact Unicode seed strings (Bengali, Kannada, Japanese, Mathematical Fraktur, emoji).
 */
object YukiShowcaseSeeds {

    fun drawableUri(resId: Int): String = "res://drawable/$resId"

    val defaultMoments: List<Moment> by lazy {
        val now = System.currentTimeMillis()
        val winking = drawableUri(R.drawable.img_feed_winking_girl)
        val maskedBoy = drawableUri(R.drawable.img_avatar_masked_boy)
        val neonGirl = drawableUri(R.drawable.img_call_neon_girl)
        val mascotRobot = drawableUri(R.drawable.img_banner_robot_mascot)
        val mystery = drawableUri(R.drawable.img_mystery_society_cover)
        val carousel16 = List(16) { idx ->
            when (idx % 4) {
                0 -> winking
                1 -> maskedBoy
                2 -> neonGirl
                else -> mystery
            }
        }
        listOf(
            Moment(
                id = "seed_moment_1",
                userId = "u_anime_lover",
                userName = "Anime_Lover",
                userUsername = "@anime_lover",
                userAvatar = winking,
                imageUrl = carousel16.joinToString(","),
                imageUrls = carousel16,
                caption = "Good Vibes Only 💙✨",
                timestamp = now - 2 * 3_600_000L,
                likeCount = 12_500,
                isLiked = true,
                commentsCount = 842,
                reactionCount = 398,
                hasReacted = false,
                isSaved = false,
                isFollowingAuthor = false,
                isVerified = true,
                likerAvatars = listOf(winking, maskedBoy, neonGirl)
            ),
            Moment(
                id = "seed_moment_2",
                userId = "u_gojo_fan",
                userName = "Gojo_Fan",
                userUsername = "@gojo_fan",
                userAvatar = maskedBoy,
                imageUrl = maskedBoy,
                imageUrls = listOf(maskedBoy, neonGirl, winking),
                caption = "Late night studio vibes 🎧🌙",
                timestamp = now - 4 * 3_600_000L,
                likeCount = 4_210,
                isLiked = false,
                commentsCount = 128,
                reactionCount = 94,
                isSaved = false,
                isFollowingAuthor = true,
                isVerified = true,
                likerAvatars = listOf(maskedBoy, mascotRobot, winking)
            )
        )
    }

    val defaultStories: List<Story> by lazy {
        val now = System.currentTimeMillis()
        val masked = drawableUri(R.drawable.img_avatar_masked_boy)
        val neon = drawableUri(R.drawable.img_call_neon_girl)
        val wink = drawableUri(R.drawable.img_feed_winking_girl)
        val robot = drawableUri(R.drawable.img_banner_robot_mascot)
        val mystery = drawableUri(R.drawable.img_mystery_society_cover)
        listOf(
            Story("st_kasim", "u_kasim", "Kasim", masked, masked, "Midnight voice lounge 🎙️", now - 2_000_000L),
            Story("st_danger", "u_danger", "Danger", neon, neon, "Neon room live!", now - 3_600_000L),
            Story("st_zain", "u_zain", "Zain", wink, wink, "Morning coffee ☕", now - 5_400_000L),
            Story("st_sharma", "u_sharma", "Sharma ji", robot, robot, "Official announcement", now - 7_200_000L),
            Story("st_alex", "u_alex", "Alex", mystery, mystery, "Mystery night", now - 9_000_000L)
        )
    }

    val defaultContacts: List<Contact> by lazy {
        val masked = drawableUri(R.drawable.img_avatar_masked_boy)
        val neon = drawableUri(R.drawable.img_call_neon_girl)
        val wink = drawableUri(R.drawable.img_feed_winking_girl)
        val robot = drawableUri(R.drawable.img_banner_robot_mascot)
        val mystery = drawableUri(R.drawable.img_mystery_society_cover)
        listOf(
            Contact(
                id = "u_danger",
                name = "⚜ DANGER ⚜",
                yukiId = "599 229 233",
                username = "@danger",
                bio = "Voice room host & PK captain",
                avatarUrl = neon,
                isOnline = true,
                gender = "Male",
                level = 2,
                starLevel = 3,
                vipTier = "V1",
                familyName = "FAMILY",
                medals = listOf(0, 1, 2)
            ),
            Contact(
                id = "u_crocodile",
                name = "ᶻ®Crocodile",
                yukiId = "599 229 233",
                username = "@crocodile",
                bio = "Voice Room host",
                avatarUrl = masked,
                isOnline = true,
                gender = "Male",
                level = 2,
                starLevel = 3,
                vipTier = "V1",
                familyName = "FAMILY",
                medals = listOf(0, 1, 2)
            ),
            Contact(
                id = "u_kasim",
                name = "Kasim",
                yukiId = "412 889 102",
                username = "@kasim",
                bio = "Chill beats & chat",
                avatarUrl = masked,
                isOnline = true,
                gender = "Male",
                level = 4,
                starLevel = 2,
                vipTier = "V1"
            ),
            Contact(
                id = "u_sharma",
                name = "Sharma ji",
                yukiId = "100 000 001",
                username = "@sharma_official",
                bio = "雪 YUKI Official Community Host",
                avatarUrl = robot,
                isOnline = true,
                gender = "Male",
                level = 8,
                starLevel = 5,
                vipTier = "V2"
            ),
            Contact(
                id = "u_bishal",
                name = "☠BISHAL🍀",
                yukiId = "771 204 889",
                username = "@bishal",
                bio = "Room Co-Admin",
                avatarUrl = mystery,
                isOnline = false,
                gender = "Male",
                level = 5,
                starLevel = 4,
                vipTier = "V2"
            ),
            Contact(
                id = "u_xhori",
                name = "xhori🍼",
                yukiId = "664 119 305",
                username = "@xhori",
                bio = "Music & late talks",
                avatarUrl = wink,
                isOnline = true,
                gender = "Female",
                level = 3,
                starLevel = 2,
                vipTier = "V1"
            )
        )
    }

    val defaultConversations: List<Conversation> by lazy {
        val masked = drawableUri(R.drawable.img_avatar_masked_boy)
        val neon = drawableUri(R.drawable.img_call_neon_girl)
        val wink = drawableUri(R.drawable.img_feed_winking_girl)
        val robot = drawableUri(R.drawable.img_banner_robot_mascot)
        val mystery = drawableUri(R.drawable.img_mystery_society_cover)
        listOf(
            Conversation(
                id = "conv_danger",
                isGroup = false,
                title = "⚜ DANGER ⚜",
                subtitle = "Online",
                avatarUrl = neon,
                isPinned = true,
                unreadCount = 54,
                lastMessageText = "Nice! 😍",
                lastMessageTime = "21:30",
                isOnline = true,
                hasUnseenMoment = true
            ),
            Conversation(
                id = "conv_zoekans",
                isGroup = false,
                title = "Zo.EKANS",
                subtitle = "Online",
                avatarUrl = masked,
                unreadCount = 0,
                lastMessageText = "🚩 Let's run a match tonight",
                lastMessageTime = "16:12",
                isOnline = true
            ),
            Conversation(
                id = "conv_support_pk",
                isGroup = true,
                title = "Support & Gift Pk invite",
                subtitle = "18 members",
                avatarUrl = mystery,
                unreadCount = 48,
                lastMessageText = "[Voice Room] Join the PK finals!",
                lastMessageTime = "15:48",
                memberCount = 18,
                groupMosaicAvatars = listOf(neon, masked, wink, mystery)
            ),
            Conversation(
                id = "conv_nitesh",
                isGroup = false,
                title = "999+NITESH_x!!",
                subtitle = "Playing Games",
                avatarUrl = mystery,
                unreadCount = 1,
                lastMessageText = "[Games] Ready for round 2?",
                lastMessageTime = "14:20",
                nameHighlightHex = 0xFFF0502EL
            ),
            Conversation(
                id = "conv_sameer",
                isGroup = false,
                title = "Sameer",
                subtitle = "Recently active",
                avatarUrl = masked,
                unreadCount = 1,
                lastMessageText = "See you in NIKHIL VILLA later",
                lastMessageTime = "12:05"
            ),
            Conversation(
                id = "conv_sharlet",
                isGroup = false,
                title = "Sharlet",
                subtitle = "Online",
                avatarUrl = wink,
                unreadCount = 1,
                lastMessageText = "Sent you a voice clip 🎵",
                lastMessageTime = "10:42",
                isOnline = true
            ),
            Conversation(
                id = "conv_shinobu",
                isGroup = false,
                title = "Shinobu",
                subtitle = "Last seen yesterday",
                avatarUrl = neon,
                unreadCount = 0,
                lastMessageText = "Goodnight! 🌙",
                lastMessageTime = "22:50 yesterday"
            ),
            Conversation(
                id = "conv_iv",
                isGroup = false,
                title = "IV",
                subtitle = "Offline",
                avatarUrl = mystery,
                unreadCount = 0,
                lastMessageText = "GG! Well played",
                lastMessageTime = "yesterday"
            ),
            Conversation(
                id = "conv_sharma",
                isGroup = false,
                title = "Sharma ji",
                subtitle = "Official",
                avatarUrl = robot,
                unreadCount = 0,
                lastMessageText = "Welcome to 雪 YUKI Official Events",
                lastMessageTime = "yesterday",
                isOnline = true,
                isOfficial = true
            )
        )
    }

    val defaultMessages: Map<String, List<Message>> by lazy {
        val now = System.currentTimeMillis()
        val masked = drawableUri(R.drawable.img_avatar_masked_boy)
        mapOf(
            "conv_danger" to listOf(
                Message(
                    id = "m_sys_friends",
                    conversationId = "conv_danger",
                    senderId = "system",
                    senderName = "System",
                    text = "You are now friends. Say hello! 💙",
                    timestamp = now - 6 * 60_000L,
                    type = MessageType.SYSTEM
                ),
                Message(
                    id = "m_d1",
                    conversationId = "conv_danger",
                    senderId = "me",
                    senderName = "Altamash",
                    text = "Hey! What's up? 👋",
                    timestamp = now - 5 * 60_000L,
                    status = MessageStatus.READ,
                    isSelf = true
                ),
                Message(
                    id = "m_d2",
                    conversationId = "conv_danger",
                    senderId = "u_danger",
                    senderName = "⚜ DANGER ⚜",
                    text = "Hello bro! How are you? ❤️",
                    timestamp = now - 4 * 60_000L,
                    status = MessageStatus.READ,
                    isSelf = false
                ),
                Message(
                    id = "m_d3",
                    conversationId = "conv_danger",
                    senderId = "me",
                    senderName = "Altamash",
                    text = "I'm good! Let's join a voice room 🔥",
                    timestamp = now - 3 * 60_000L,
                    status = MessageStatus.READ,
                    isSelf = true
                ),
                Message(
                    id = "m_d4",
                    conversationId = "conv_danger",
                    senderId = "u_danger",
                    senderName = "⚜ DANGER ⚜",
                    text = "Voice note",
                    type = MessageType.VOICE,
                    voiceDurationSec = 12,
                    timestamp = now - 2 * 60_000L,
                    status = MessageStatus.READ,
                    isSelf = false
                ),
                Message(
                    id = "m_d5",
                    conversationId = "conv_danger",
                    senderId = "me",
                    senderName = "Altamash",
                    text = "Photo",
                    type = MessageType.IMAGE,
                    mediaUrl = masked,
                    timestamp = now - 60_000L,
                    status = MessageStatus.READ,
                    isSelf = true
                ),
                Message(
                    id = "m_d6",
                    conversationId = "conv_danger",
                    senderId = "u_danger",
                    senderName = "⚜ DANGER ⚜",
                    text = "Nice! 😍",
                    timestamp = now,
                    status = MessageStatus.READ,
                    isSelf = false
                )
            )
        )
    }

    val defaultWalletTransactions: List<WalletTransaction> = listOf(
        WalletTransaction("wt_1", "Daily Check-in Bonus", "Reward claimed", +25, "Today, 09:15"),
        WalletTransaction("wt_2", "Voice Room Gift", "Sent Lavender Crown", -50, "Yesterday, 22:10"),
        WalletTransaction("wt_3", "Recharge Pack", "Starter 100 Coins", +100, "2 days ago")
    )

    val defaultDailyTasks: List<DailyTaskItem> = listOf(
        DailyTaskItem("tk_1", "Daily Sign-in", "Open 雪 YUKI & check in", 20, 1, 1, claimed = false),
        DailyTaskItem("tk_2", "Join a Voice Room", "Stay in any room for 5 mins", 30, 1, 1, claimed = false),
        DailyTaskItem("tk_3", "Send a Friendly Message", "Chat with a friend in Chats", 15, 0, 1, claimed = false),
        DailyTaskItem("tk_4", "Like 3 Moments", "Show appreciation in 雪 YUKI feed", 25, 2, 3, claimed = false)
    )

    val defaultRankingEntries: List<RankingEntry> by lazy {
        val masked = drawableUri(R.drawable.img_avatar_masked_boy)
        val neon = drawableUri(R.drawable.img_call_neon_girl)
        val wink = drawableUri(R.drawable.img_feed_winking_girl)
        val mystery = drawableUri(R.drawable.img_mystery_society_cover)
        listOf(
            RankingEntry(1, "u_danger", "⚜ DANGER ⚜", neon, 98420, 8, listOf(0, 1, 2), isWeekly = false),
            RankingEntry(2, "u_anime", "Anime_Lover", wink, 84210, 7, listOf(0, 2), isWeekly = false),
            RankingEntry(3, "u_gojo", "Gojo_Fan", masked, 76500, 6, listOf(1, 2), isWeekly = false),
            RankingEntry(4, "u_bishal", "☠BISHAL🍀", mystery, 64320, 5, listOf(0), isWeekly = false),
            RankingEntry(1, "u_gojo", "Gojo_Fan", masked, 412900, 6, listOf(0, 1, 2), isWeekly = true),
            RankingEntry(2, "u_danger", "⚜ DANGER ⚜", neon, 389100, 8, listOf(0, 1), isWeekly = true),
            RankingEntry(3, "u_xhori", "xhori🍼", wink, 315400, 5, listOf(2), isWeekly = true)
        )
    }

    val defaultEvents: List<YukiEvent> = listOf(
        YukiEvent("ev_1", "PK Fun Clash Finals", "Top voice hosts battle live for seasonal medals", "Tonight · 20:00", 198, joined = false),
        YukiEvent("ev_2", "Mystery Society Night", "Solve clues with friends in themed voice rooms", "Sat · 21:30", 84, joined = true),
        YukiEvent("ev_3", "Acoustic Open Mic", "Share songs & win Gift Packs in Music rooms", "Sun · 19:00", 142, joined = false)
    )

    // Seed rooms for S6–S8 Voice Room Discover preview (used cleanly when live rooms empty or showcase)
    val seedVoiceRooms: List<VoiceRoom> by lazy {
        val neon = drawableUri(R.drawable.img_call_neon_girl)
        val masked = drawableUri(R.drawable.img_avatar_masked_boy)
        val wink = drawableUri(R.drawable.img_feed_winking_girl)
        val mystery = drawableUri(R.drawable.img_mystery_society_cover)
        val robot = drawableUri(R.drawable.img_banner_robot_mascot)
        listOf(
            VoiceRoom(
                id = "seed_nikhil_villa",
                publicRoomId = "783105",
                ownerId = "u_nikhil",
                ownerName = "Nikhil",
                coverUrl = neon,
                title = "NIKHIL VILLA",
                category = RoomCategory.MUSIC.wireValue,
                roomTag = RoomCategory.MUSIC.wireValue,
                onlineCount = 4,
                hasPk = true,
                medals = listOf(0, 1, 2)
            ),
            VoiceRoom(
                id = "seed_dark_room",
                publicRoomId = "760601",
                ownerId = "u_dark",
                ownerName = "Dark",
                coverUrl = mystery,
                title = "DARK ROOM ✝",
                category = RoomCategory.FRIENDS.wireValue,
                roomTag = RoomCategory.FRIENDS.wireValue,
                onlineCount = 0,
                isOffline = true
            ),
            VoiceRoom(
                id = "seed_undrwld",
                publicRoomId = "760606",
                ownerId = "u_crocodile",
                ownerName = "ᶻ®Crocodile",
                coverUrl = mystery,
                title = "☠UNDRWLD",
                category = RoomCategory.FRIENDS.wireValue,
                roomTag = RoomCategory.FRIENDS.wireValue,
                onlineCount = 0,
                isOffline = true,
                adminUids = listOf("u_crocodile", "u_bishal", "u_xhori"),
                medals = listOf(0, 2)
            ),
            VoiceRoom(
                id = "seed_cozyvintage",
                publicRoomId = "760609",
                ownerId = "u_cozy",
                ownerName = "Cozy",
                coverUrl = wink,
                title = "Cozyvintage🍂",
                category = RoomCategory.MUSIC.wireValue,
                roomTag = RoomCategory.MUSIC.wireValue,
                onlineCount = 0,
                isOffline = true
            ),
            VoiceRoom(
                id = "seed_darkside",
                publicRoomId = "760612",
                ownerId = "u_darkside",
                ownerName = "Darkside",
                coverUrl = masked,
                title = "\uD835\uDD07ARKSIDE",
                category = RoomCategory.CHAT.wireValue,
                roomTag = RoomCategory.CHAT.wireValue,
                onlineCount = 3,
                medals = listOf(1)
            ),
            VoiceRoom(
                id = "seed_bengali",
                publicRoomId = "760618",
                ownerId = "u_bangla",
                ownerName = "Aritra",
                coverUrl = wink,
                title = "আমি শুধু চেয়েছি তোমায়",
                category = RoomCategory.FRIENDS.wireValue,
                roomTag = RoomCategory.FRIENDS.wireValue,
                onlineCount = 5,
                medals = listOf(0, 1)
            ),
            VoiceRoom(
                id = "seed_kannada",
                publicRoomId = "760622",
                ownerId = "u_karnataka",
                ownerName = "Kiran",
                coverUrl = masked,
                title = "ಕನ್ನಡಿಗ💛❤️",
                category = RoomCategory.FRIENDS.wireValue,
                roomTag = RoomCategory.FRIENDS.wireValue,
                onlineCount = 2,
                medals = listOf(2)
            ),
            VoiceRoom(
                id = "seed_beast_wars",
                publicRoomId = "800198",
                ownerId = "u_sharma",
                ownerName = "Sharma ji",
                coverUrl = robot,
                title = "Beast Wars",
                category = "Official",
                roomTag = "Beast Wars",
                onlineCount = 198,
                medals = listOf(0, 1, 2)
            ),
            VoiceRoom(
                id = "seed_pk_room",
                publicRoomId = "800030",
                ownerId = "u_sharma",
                ownerName = "Sharma ji",
                coverUrl = neon,
                title = "PK ROOM",
                category = "Official",
                roomTag = "Official",
                onlineCount = 30,
                hasPk = true,
                medals = listOf(0, 2)
            ),
            VoiceRoom(
                id = "seed_sartaj",
                publicRoomId = "800333",
                ownerId = "u_sartaj",
                ownerName = "Sartaj",
                coverUrl = mystery,
                title = "᪥♛ Sartaj Empire ♛",
                category = RoomCategory.MUSIC.wireValue,
                roomTag = RoomCategory.MUSIC.wireValue,
                onlineCount = 3,
                medals = listOf(0)
            ),
            VoiceRoom(
                id = "seed_me_you",
                publicRoomId = "800444",
                ownerId = "u_me_you",
                ownerName = "MeYou",
                coverUrl = wink,
                title = "🎀me_you_baby💞",
                category = RoomCategory.MUSIC.wireValue,
                roomTag = RoomCategory.MUSIC.wireValue,
                onlineCount = 1
            )
        )
    }

    // S13 / S14 admin candidates with exact seed strings
    data class AdminCandidateSeed(
        val id: String,
        val name: String,
        val avatarUrl: String,
        val gender: String,
        val level: Int,
        val starLevel: Int,
        val vipTier: String,
        val medals: List<Int>,
        val hasGoldFrame: Boolean = false
    )

    val seedAdminsCurrent: List<AdminCandidateSeed> by lazy {
        val masked = drawableUri(R.drawable.img_avatar_masked_boy)
        val neon = drawableUri(R.drawable.img_call_neon_girl)
        val wink = drawableUri(R.drawable.img_feed_winking_girl)
        val mystery = drawableUri(R.drawable.img_mystery_society_cover)
        listOf(
            AdminCandidateSeed("adm_1", "~\"", neon, "Male", 6, 4, "V2", listOf(0, 1, 2), hasGoldFrame = false),
            AdminCandidateSeed("adm_2", "ᶻ®Crocodile", masked, "Male", 2, 3, "V1", listOf(0, 1, 2), hasGoldFrame = true),
            AdminCandidateSeed("adm_3", "☠BISHAL🍀", mystery, "Male", 5, 4, "V2", listOf(0, 1), hasGoldFrame = true),
            AdminCandidateSeed("adm_4", "xhori🍼", wink, "Female", 3, 2, "V1", listOf(0, 2), hasGoldFrame = false)
        )
    }

    val seedAdminCandidates: List<AdminCandidateSeed> by lazy {
        val masked = drawableUri(R.drawable.img_avatar_masked_boy)
        val neon = drawableUri(R.drawable.img_call_neon_girl)
        val wink = drawableUri(R.drawable.img_feed_winking_girl)
        val mystery = drawableUri(R.drawable.img_mystery_society_cover)
        val robot = drawableUri(R.drawable.img_banner_robot_mascot)
        listOf(
            AdminCandidateSeed("cand_1", "Mysterious", mystery, "Male", 4, 2, "V2", listOf(0, 1)),
            AdminCandidateSeed("cand_2", "ⓧRyker 🔥OM", neon, "Male", 7, 5, "V2", listOf(0, 1, 2)),
            AdminCandidateSeed("cand_3", "\\ROCKY/ ☠", masked, "Male", 3, 3, "V1", listOf(1, 2)),
            AdminCandidateSeed("cand_4", "NEXXER", robot, "Male", 5, 4, "V2", listOf(0)),
            AdminCandidateSeed("cand_5", "Lamaoo 🇳🇵Baje", masked, "Male", 2, 2, "V1", listOf(0, 1)),
            AdminCandidateSeed("cand_6", "Mashaaaa 🌸🌻🐬", wink, "Female", 6, 4, "V2", listOf(0, 1, 2)),
            AdminCandidateSeed("cand_7", "❀にゃあ❀", wink, "Female", 4, 3, "V1", listOf(2))
        )
    }
}
