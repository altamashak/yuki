package com.example.model

enum class MessageStatus {
    SENDING, SENT, DELIVERED, READ
}

enum class MessageType {
    TEXT, IMAGE, VOICE, LOCATION, SYSTEM
}

data class Message(
    val id: String,
    val conversationId: String,
    val senderId: String,
    val senderName: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: MessageStatus = MessageStatus.READ,
    val type: MessageType = MessageType.TEXT,
    val mediaUrl: String? = null,
    val voiceDurationSec: Int = 0,
    val replyToId: String? = null,
    val replyToText: String? = null,
    val isSelf: Boolean = false,
    val expiresAt: Long? = null
)

data class User(
    val id: String,
    val name: String,
    val yukiId: String, // e.g. "839 204 182" or "YK-839204182"
    val username: String,
    val bio: String,
    val avatarUrl: String,
    val email: String,
    val qrToken: String,
    val gender: String = "",
    val ageRange: String = "",
    val onboardingCompleted: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val level: Int = 2,
    val starLevel: Int = 3,
    val familyName: String = "FAMILY",
    val vipTier: String = "V1",
    val medals: List<Int> = listOf(0, 1, 2)
) {
    val maskedYukiId: String
        get() = formatMaskedYukiId(yukiId)
}

enum class RelationshipStatus {
    SELF, NONE, REQUEST_SENT, REQUEST_RECEIVED, CONTACT, BLOCKED_BY_ME, BLOCKED_ME
}

data class Contact(
    val id: String,
    val name: String,
    val yukiId: String,
    val username: String,
    val bio: String,
    val avatarUrl: String,
    val isOnline: Boolean = false,
    val lastSeen: String = "recently",
    val hasMoment: Boolean = false,
    val momentImageUrl: String? = null,
    val momentCaption: String? = null,
    val relationship: RelationshipStatus = RelationshipStatus.CONTACT,
    val canMessage: Boolean = true,
    val canCall: Boolean = true,
    val mutualContactsCount: Int = 0,
    val sharedGroupsCount: Int = 0,
    val storiesVisible: Boolean = true,
    val momentsVisible: Boolean = true,
    val isHidden: Boolean = false,
    val gender: String = "Male",
    val level: Int = 2,
    val starLevel: Int = 3,
    val vipTier: String = "V1",
    val familyName: String = "FAMILY",
    val medals: List<Int> = listOf(0, 1)
) {
    val maskedYukiId: String
        get() = formatMaskedYukiId(yukiId)
}

data class Conversation(
    val id: String,
    val isGroup: Boolean = false,
    val title: String,
    val subtitle: String = "",
    val avatarUrl: String,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val isArchived: Boolean = false,
    val isHidden: Boolean = false,
    val unreadCount: Int = 0,
    val disappearingTtlSeconds: Long = 0,
    val lastMessageText: String = "",
    val lastMessageTime: String = "",
    val isOnline: Boolean = false,
    val hasUnseenMoment: Boolean = false,
    val memberCount: Int = 1,
    val isOfficial: Boolean = false,
    val tagLabel: String = "",
    val nameHighlightHex: Long? = null,
    val groupMosaicAvatars: List<String> = emptyList()
)

data class Moment(
    val id: String,
    val userId: String,
    val userName: String,
    val userUsername: String = "@user",
    val userAvatar: String,
    val imageUrl: String,
    val caption: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isViewed: Boolean = false,
    val likeCount: Int = 0,
    val isLiked: Boolean = false,
    val commentsCount: Int = 0,
    val isSaved: Boolean = false,
    val isFollowingAuthor: Boolean = false,
    val audience: String = "Public", // Public, Followers, Contacts
    val reactionCount: Int = 0,
    val hasReacted: Boolean = false,
    val imageUrls: List<String> = emptyList(),
    val isVerified: Boolean = false,
    val likerAvatars: List<String> = emptyList()
)

data class MomentComment(
    val id: String,
    val momentId: String,
    val userId: String,
    val userName: String,
    val userAvatar: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class Story(
    val id: String,
    val userId: String,
    val userName: String,
    val userAvatar: String,
    val mediaUrl: String,
    val caption: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + 86400000L,
    val isViewed: Boolean = false,
    val isOwn: Boolean = false,
    val viewersCount: Int = 0
)

data class ProfileVisitor(
    val id: String,
    val visitorId: String,
    val name: String,
    val avatarUrl: String,
    val timeAgo: String = "Just now",
    val timestamp: Long = System.currentTimeMillis()
)

data class LocalMediaItem(
    val id: String,
    val uri: String,
    val isVideo: Boolean = false,
    val durationText: String = "",
    val durationSeconds: Int = 0
)

enum class CallType {
    VOICE, VIDEO
}

enum class CallDirection {
    INCOMING, OUTGOING, MISSED
}

data class CallRecord(
    val id: String,
    val contactId: String,
    val contactName: String,
    val contactAvatar: String,
    val type: CallType,
    val direction: CallDirection,
    val timestamp: Long = System.currentTimeMillis(),
    val durationText: String = "0:45"
)

data class PrivacySettings(
    val profileVisibility: String = "Everyone",
    val lastSeen: String = "Contacts Only",
    val readReceipts: Boolean = true,
    val typingIndicators: Boolean = true,
    val findByYukiId: Boolean = true,
    val whoCanContactMe: String = "Everyone",
    val storyVisibility: String = "Everyone",
    val appearInVisitors: Boolean = true,
    val showStoryViews: Boolean = true,
    val disappearingDefaultTtl: Long = 0L,
    val autoCleanup24h: Boolean = false,
    val cleanupScope: String = "Selected chats",
    val appLockEnabled: Boolean = false,
    val pinCode: String = "123456",
    val biometricsEnabled: Boolean = false,
    val shakeToUnlockEnabled: Boolean = false,
    val notificationMode: String = "Show full content"
)

data class Community(
    val id: String,
    val name: String,
    val description: String,
    val avatarUrl: String,
    val memberCount: Int,
    val announcement: String,
    val channels: List<String>
)

data class ActiveSession(
    val id: String,
    val deviceName: String,
    val platform: String,
    val lastActive: String,
    val isCurrentDevice: Boolean = false
)

data class ReportSubmission(
    val id: String,
    val targetType: String,
    val targetId: String,
    val targetName: String,
    val reason: String,
    val note: String,
    val timestamp: Long = System.currentTimeMillis()
)

// INFERRED models for §7.4 destinations (Wallet, Ranking, Tasks, Events)
data class WalletTransaction(
    val id: String,
    val title: String,
    val subtitle: String,
    val deltaCoins: Int,
    val timestampText: String
)

data class DailyTaskItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val rewardCoins: Int,
    val progress: Int,
    val target: Int,
    val claimed: Boolean = false
)

data class RankingEntry(
    val rank: Int,
    val userId: String,
    val name: String,
    val avatarUrl: String,
    val score: Int,
    val level: Int,
    val medals: List<Int> = emptyList(),
    val isWeekly: Boolean = false
)

data class YukiEvent(
    val id: String,
    val title: String,
    val subtitle: String,
    val timeLabel: String,
    val participants: Int,
    val joined: Boolean = false
)

fun formatMaskedYukiId(rawId: String): String {
    val clean = rawId.replace("YK-", "").replace(" ", "").trim()
    if (clean.length < 4) return "YK-$clean"
    val first2 = clean.take(2)
    val last2 = clean.takeLast(2)
    return "YK-$first2••••$last2"
}
