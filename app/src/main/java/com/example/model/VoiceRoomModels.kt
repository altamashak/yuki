package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class DiscoverPrimaryTab(val label: String) {
    RELATED("Related"),
    ALL("All"),
    POPULAR("Popular")
}

enum class RelatedSubTab(val label: String) {
    RECENTS("Recents"),
    JOINED("I joined"),
    FOLLOWING("Following")
}

enum class RoomCategory(val wireValue: String, val displayLabel: String = wireValue) {
    FRIENDS("Friends"),
    PK("PK"),
    MUSIC("Music"),
    VIDEO("Video"),
    GAME("Game"),
    CHAT("Chat", "Chats");

    companion object {
        val selectableTags: List<RoomCategory> = listOf(FRIENDS, MUSIC, GAME, CHAT)

        fun fromWire(value: String?): RoomCategory = when {
            value.equals("Chat", ignoreCase = true) || value.equals("Chats", ignoreCase = true) -> CHAT
            else -> entries.find { it.wireValue.equals(value, ignoreCase = true) } ?: CHAT
        }
    }
}

enum class RoomMode(val wireValue: String, val subtitle: String, val isNew: Boolean = false) {
    NORMAL("Normal", "Balanced room audio for voice conversation"),
    ACQUAINT("Acquaint", "Icebreaker pairing & relaxed social chat"),
    AUCTION("Auction", "Interactive room bidding & stage showcase"),
    VIDEO("Video", "Watch together & live video stream"),
    GAMES("Games", "Party mini-games with friends", isNew = true),
    MUSIC("Music", "Enhanced audio pickup for music & singing");

    companion object {
        val gridModes: List<RoomMode> = listOf(NORMAL, ACQUAINT, AUCTION, VIDEO, GAMES)

        fun fromWire(value: String?): RoomMode =
            entries.find { it.wireValue.equals(value, ignoreCase = true) } ?: NORMAL
    }
}

enum class RoomBackground(val wireValue: String, val displayName: String) {
    BRIEF("brief", "Brief"),
    MIDNIGHT("midnight", "Violet Glow"),
    SAKURA("sakura", "Rose"),
    MIST("mist", "Ember");

    companion object {
        fun fromWire(value: String?): RoomBackground = when {
            value.equals("bamboo", ignoreCase = true) -> MIDNIGHT
            value.equals("ember", ignoreCase = true) -> MIST
            else -> entries.find { it.wireValue.equals(value, ignoreCase = true) } ?: BRIEF
        }
    }
}

enum class RoomVisibility(val wireValue: String) {
    PUBLIC("PUBLIC"),
    PRIVATE("PRIVATE");

    companion object {
        fun fromWire(value: String?): RoomVisibility =
            entries.find { it.wireValue.equals(value, ignoreCase = true) } ?: PUBLIC
    }
}

enum class SeatPermission(val wireValue: String, val label: String) {
    ANYONE("ANYONE", "Anyone in room"),
    INVITED_ONLY("INVITED_ONLY", "Invited / Approved only");

    companion object {
        fun fromWire(value: String?): SeatPermission =
            entries.find { it.wireValue.equals(value, ignoreCase = true) } ?: ANYONE
    }
}

enum class RoomRole(val wireValue: String, val displayLabel: String) {
    OWNER("OWNER", "Owner"),
    ADMIN("ADMIN", "Admin"),
    MEMBER("MEMBER", "Speaker"),
    LISTENER("LISTENER", "Listener");

    companion object {
        fun fromWire(value: String?): RoomRole =
            entries.find { it.wireValue.equals(value, ignoreCase = true) } ?: MEMBER
    }
}

enum class RoomMessageType(val wireValue: String) {
    TEXT("TEXT"),
    EMOJI("EMOJI"),
    IMAGE("IMAGE"),
    GIFT("GIFT"),
    SYSTEM("SYSTEM");

    companion object {
        fun fromWire(value: String?): RoomMessageType =
            entries.find { it.wireValue.equals(value, ignoreCase = true) } ?: TEXT
    }
}

enum class OwnerSessionState {
    LIVE_OWNER_PRESENT,
    LIVE_ADMIN_HOSTING,
    CLOSING,
    ENDED
}

enum class OwnerPresenceStatus {
    ONLINE,
    RECONNECTING,
    LEFT
}

enum class AdminPermission(val wireValue: String, val label: String) {
    MODERATE_AUDIO("moderate_audio", "Mute / unmute speakers"),
    MANAGE_SEATS("manage_seats", "Lock / assign seats"),
    REMOVE_USERS("remove_users", "Remove / ban users"),
    MODERATE_CHAT("moderate_chat", "Moderate room chat"),
    EDIT_ANNOUNCEMENT("edit_announcement", "Edit announcement"),
    EDIT_ROOM("edit_room", "Edit room settings"),
    HOST_ROOM("host_room", "Host room if Owner leaves");

    companion object {
        val DEFAULT_ADMIN_PERMISSIONS: Set<AdminPermission> = setOf(
            MODERATE_AUDIO,
            MANAGE_SEATS,
            REMOVE_USERS,
            MODERATE_CHAT,
            EDIT_ANNOUNCEMENT,
            HOST_ROOM
        )

        fun fromWireList(values: List<String>?): Set<AdminPermission> {
            if (values == null) return DEFAULT_ADMIN_PERMISSIONS
            return values.mapNotNull { wire ->
                entries.find { it.wireValue.equals(wire, ignoreCase = true) }
            }.toSet()
        }
    }
}

enum class RoomBannerType {
    ADMIN_HOSTING,
    CLOSING_COUNTDOWN,
    OWNER_RETURNED
}

data class RoomBannerState(
    val type: RoomBannerType,
    val message: String,
    val expiresAtMillis: Long? = null
)

data class RoomSessionSnapshot(
    val roomId: String,
    val sessionId: String = roomId,
    val state: OwnerSessionState = OwnerSessionState.LIVE_OWNER_PRESENT,
    val ownerId: String = "",
    val ownerPresence: OwnerPresenceStatus = OwnerPresenceStatus.ONLINE,
    val hostingAdminId: String? = null,
    val hostingAdminName: String? = null,
    val ownerDisconnectDeadlineMillis: Long? = null,
    val closingAtMillis: Long? = null,
    val version: Long = 1L
)

@Keep
@IgnoreExtraProperties
data class VoiceRoom(
    @DocumentId val id: String = "",
    val publicRoomId: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val ownerAvatar: String = "",
    val title: String = "",
    val description: String = "",
    val coverUrl: String = "",
    val category: String = RoomCategory.CHAT.wireValue,
    val roomMode: String = RoomMode.NORMAL.wireValue,
    val roomTag: String = "",
    val backgroundId: String = RoomBackground.BRIEF.wireValue,
    val visibility: String = RoomVisibility.PUBLIC.wireValue,
    val hasPassword: Boolean = false,
    val seatPermission: String = SeatPermission.ANYONE.wireValue,
    val partnerSeatMode: String = "DISABLED",
    val announcement: String = "",
    val banTextChat: Boolean = false,
    val banPhotoChat: Boolean = false,
    val banRedPacket: Boolean = false,
    val manageEventEnabled: Boolean = true,
    val membershipFee: Int = 30,
    val status: String = "ACTIVE",
    val onlineCount: Int = 0,
    val hasPk: Boolean = false,
    val isOffline: Boolean = false,
    val medals: List<Int> = emptyList(),
    val adminUids: List<String> = emptyList(),
    val invitedSeatUids: List<String> = emptyList(),
    val roomLevel: Int = 1,
    val expToday: Int = 0,
    val fansCount: Int = 0,
    val membersCount: Int = 0,
    val region: String = "Global",
    val partnerSeatUserId: String = "",
    val partnerSeatUserName: String = "",
    val partnerSeatUserAvatar: String = "",
    val awayUserIds: List<String> = emptyList(),
    val adminPermissions: Map<String, Set<AdminPermission>> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun categoryEnum(): RoomCategory = RoomCategory.fromWire(category)
    fun modeEnum(): RoomMode = RoomMode.fromWire(roomMode)
    fun backgroundEnum(): RoomBackground = RoomBackground.fromWire(backgroundId)
    fun visibilityEnum(): RoomVisibility = RoomVisibility.fromWire(visibility)
    fun seatPermissionEnum(): SeatPermission = SeatPermission.fromWire(seatPermission)
    fun isOwner(uid: String?): Boolean = !uid.isNullOrBlank() && ownerId == uid
    fun isAdmin(uid: String?): Boolean = !uid.isNullOrBlank() && (ownerId == uid || uid in adminUids)

    fun permissionsFor(uid: String?): Set<AdminPermission> {
        if (uid.isNullOrBlank()) return emptySet()
        if (ownerId == uid) return AdminPermission.entries.toSet()
        if (uid !in adminUids) return emptySet()
        return adminPermissions[uid] ?: AdminPermission.DEFAULT_ADMIN_PERMISSIONS
    }

    fun hasAdminPermission(uid: String?, permission: AdminPermission): Boolean {
        return permission in permissionsFor(uid)
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): VoiceRoom? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            val rawAdminPerms = data["adminPermissions"] as? Map<*, *>
            val parsedPerms: Map<String, Set<AdminPermission>> = rawAdminPerms?.mapNotNull { (k, v) ->
                val adminUid = k as? String ?: return@mapNotNull null
                val list = (v as? List<*>)?.mapNotNull { it as? String }
                adminUid to AdminPermission.fromWireList(list)
            }?.toMap() ?: emptyMap()

            return VoiceRoom(
                id = doc.id,
                publicRoomId = data["publicRoomId"] as? String ?: doc.id.removePrefix("room_"),
                ownerId = data["ownerId"] as? String ?: "",
                ownerName = data["ownerName"] as? String ?: "Host",
                ownerAvatar = data["ownerAvatar"] as? String ?: "",
                title = data["title"] as? String ?: "",
                description = data["description"] as? String ?: "",
                coverUrl = data["coverUrl"] as? String ?: "",
                category = data["category"] as? String ?: RoomCategory.CHAT.wireValue,
                roomMode = data["roomMode"] as? String ?: RoomMode.NORMAL.wireValue,
                roomTag = data["roomTag"] as? String ?: "",
                backgroundId = data["backgroundId"] as? String ?: RoomBackground.BRIEF.wireValue,
                visibility = data["visibility"] as? String ?: RoomVisibility.PUBLIC.wireValue,
                hasPassword = data["hasPassword"] as? Boolean ?: false,
                seatPermission = data["seatPermission"] as? String ?: SeatPermission.ANYONE.wireValue,
                partnerSeatMode = data["partnerSeatMode"] as? String ?: "DISABLED",
                announcement = data["announcement"] as? String ?: "",
                banTextChat = data["banTextChat"] as? Boolean ?: false,
                banPhotoChat = data["banPhotoChat"] as? Boolean ?: false,
                banRedPacket = data["banRedPacket"] as? Boolean ?: false,
                manageEventEnabled = data["manageEventEnabled"] as? Boolean ?: true,
                membershipFee = (data["membershipFee"] as? Number)?.toInt() ?: 30,
                status = data["status"] as? String ?: "ACTIVE",
                onlineCount = (data["onlineCount"] as? Number)?.toInt() ?: 0,
                hasPk = data["hasPk"] as? Boolean ?: false,
                isOffline = data["isOffline"] as? Boolean ?: false,
                medals = (data["medals"] as? List<*>)?.mapNotNull { (it as? Number)?.toInt() } ?: emptyList(),
                adminUids = (data["adminUids"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                invitedSeatUids = (data["invitedSeatUids"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                roomLevel = (data["roomLevel"] as? Number)?.toInt() ?: 1,
                expToday = (data["expToday"] as? Number)?.toInt() ?: 0,
                fansCount = (data["fansCount"] as? Number)?.toInt() ?: 0,
                membersCount = (data["membersCount"] as? Number)?.toInt() ?: 0,
                region = data["region"] as? String ?: "Global",
                partnerSeatUserId = data["partnerSeatUserId"] as? String ?: "",
                partnerSeatUserName = data["partnerSeatUserName"] as? String ?: "",
                partnerSeatUserAvatar = data["partnerSeatUserAvatar"] as? String ?: "",
                awayUserIds = (data["awayUserIds"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                adminPermissions = parsedPerms,
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class VoiceRoomSeat(
    @DocumentId val id: String = "",
    val seatIndex: Int = 0,
    val occupantId: String = "",
    val occupantName: String = "",
    val occupantAvatar: String = "",
    val locked: Boolean = false,
    val micEnabled: Boolean = false,
    val mutedByAdmin: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val isOccupied: Boolean get() = occupantId.isNotBlank()

    companion object {
        fun initialSeatsForOwner(
            ownerId: String,
            ownerName: String,
            ownerAvatar: String
        ): List<VoiceRoomSeat> {
            val cleanName = ownerName.take(60).ifBlank { "Host" }
            val cleanAvatar = ownerAvatar.take(800)
            return (0..7).map { idx ->
                if (idx == 0 && ownerId.isNotBlank()) {
                    VoiceRoomSeat(
                        id = idx.toString(),
                        seatIndex = idx,
                        occupantId = ownerId,
                        occupantName = cleanName,
                        occupantAvatar = cleanAvatar,
                        locked = false,
                        micEnabled = false,
                        mutedByAdmin = false
                    )
                } else {
                    VoiceRoomSeat(
                        id = idx.toString(),
                        seatIndex = idx
                    )
                }
            }
        }

        fun vacatedSeatIndicesForUser(
            seats: List<VoiceRoomSeat>,
            userId: String,
            targetSeatIndex: Int
        ): List<Int> {
            if (userId.isBlank()) return emptyList()
            return seats
                .filter { it.seatIndex != targetSeatIndex && it.occupantId == userId }
                .map { it.seatIndex }
        }

        fun fromSnapshot(doc: DocumentSnapshot): VoiceRoomSeat? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            val idx = (data["seatIndex"] as? Number)?.toInt() ?: doc.id.toIntOrNull() ?: 0
            return VoiceRoomSeat(
                id = doc.id,
                seatIndex = idx,
                occupantId = data["occupantId"] as? String ?: "",
                occupantName = data["occupantName"] as? String ?: "",
                occupantAvatar = data["occupantAvatar"] as? String ?: "",
                locked = data["locked"] as? Boolean ?: false,
                micEnabled = data["micEnabled"] as? Boolean ?: false,
                mutedByAdmin = data["mutedByAdmin"] as? Boolean ?: false,
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class VoiceRoomMember(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val avatarUrl: String = "",
    val role: String = RoomRole.MEMBER.wireValue,
    val active: Boolean = true,
    val mutedByAdmin: Boolean = false,
    @ServerTimestamp val joinedAt: Timestamp? = null,
    @ServerTimestamp val lastSeenAt: Timestamp? = null
) {
    fun roleEnum(): RoomRole = RoomRole.fromWire(role)

    fun isRecentlyActive(nowMillis: Long = System.currentTimeMillis(), timeoutMs: Long = 65_000L): Boolean {
        if (!active) return false
        val seenMs = lastSeenAt?.toDate()?.time ?: return true
        return (nowMillis - seenMs) <= timeoutMs
    }

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): VoiceRoomMember? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            return VoiceRoomMember(
                id = doc.id,
                userId = data["userId"] as? String ?: doc.id,
                name = data["name"] as? String ?: "Member",
                avatarUrl = data["avatarUrl"] as? String ?: "",
                role = data["role"] as? String ?: RoomRole.MEMBER.wireValue,
                active = data["active"] as? Boolean ?: true,
                mutedByAdmin = data["mutedByAdmin"] as? Boolean ?: false,
                joinedAt = doc.getTimestamp("joinedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                lastSeenAt = doc.getTimestamp("lastSeenAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class VoiceRoomMessage(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderAvatar: String = "",
    val type: String = RoomMessageType.TEXT.wireValue,
    val body: String = "",
    val mediaUrl: String? = null,
    val giftName: String? = null,
    val giftValue: Int? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    fun typeEnum(): RoomMessageType = RoomMessageType.fromWire(type)

    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): VoiceRoomMessage? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            return VoiceRoomMessage(
                id = doc.id,
                roomId = data["roomId"] as? String ?: "",
                senderId = data["senderId"] as? String ?: "",
                senderName = data["senderName"] as? String ?: "Member",
                senderAvatar = data["senderAvatar"] as? String ?: "",
                type = data["type"] as? String ?: RoomMessageType.TEXT.wireValue,
                body = data["body"] as? String ?: "",
                mediaUrl = data["mediaUrl"] as? String,
                giftName = data["giftName"] as? String,
                giftValue = (data["giftValue"] as? Number)?.toInt(),
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class VoiceRoomSignal(
    @DocumentId val id: String = "",
    val roomId: String = "",
    val fromUid: String = "",
    val toUid: String = "",
    val type: String = "",
    val sdp: String? = null,
    val iceCandidate: String? = null,
    val iceSdpMid: String? = null,
    val iceSdpMLineIndex: Int? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    companion object {
        fun fromSnapshot(doc: DocumentSnapshot): VoiceRoomSignal? {
            if (!doc.exists()) return null
            val data = doc.data ?: return null
            return VoiceRoomSignal(
                id = doc.id,
                roomId = data["roomId"] as? String ?: "",
                fromUid = data["fromUid"] as? String ?: "",
                toUid = data["toUid"] as? String ?: "",
                type = data["type"] as? String ?: "",
                sdp = data["sdp"] as? String,
                iceCandidate = data["iceCandidate"] as? String,
                iceSdpMid = data["iceSdpMid"] as? String,
                iceSdpMLineIndex = (data["iceSdpMLineIndex"] as? Number)?.toInt(),
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class VoiceRoomBan(
    @DocumentId val id: String = "",
    val targetUid: String = "",
    val targetName: String = "",
    val bannedBy: String = "",
    val reason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

val YUKI_ROOM_EMOJIS = listOf(
    "😊", "😂", "🥰", "😎", "🤩", "🥳",
    "👏", "🙌", "🔥", "✨", "💙", "🤍",
    "🎵", "🎶", "🎙️", "🎧", "❄️", "🌸",
    "🌙", "⭐", "☕", "🍵", "🎉", "👋"
)

enum class AudioRouteType(val label: String) {
    SPEAKER("Speaker"),
    EARPIECE("Earpiece"),
    WIRED_HEADSET("Wired Headset"),
    BLUETOOTH("Bluetooth")
}

enum class ConnectionHealth {
    CONNECTED,
    CONNECTING,
    RECONNECTING,
    DISCONNECTED
}

data class ActiveVoiceRoomSession(
    val roomId: String,
    val room: VoiceRoom,
    val currentUserSeatIndex: Int? = null,
    val micEnabled: Boolean = false,
    val speakerMuted: Boolean = false,
    val mutedByAdmin: Boolean = false,
    val isMinimised: Boolean = false,
    val connectionHealth: ConnectionHealth = ConnectionHealth.CONNECTING,
    val micPermissionDenied: Boolean = false,
    val showLeaveConfirmDialog: Boolean = false,
    val chatScrollIndex: Int = 0,
    val chatScrollOffset: Int = 0,
    val miniPlayerXFraction: Float = 0.94f,
    val miniPlayerYFraction: Float = 0.72f,
    val activeAudioRoute: AudioRouteType = AudioRouteType.SPEAKER,
    val availableAudioRoutes: List<AudioRouteType> = listOf(AudioRouteType.SPEAKER, AudioRouteType.EARPIECE),
    val speakingLevels: Map<String, Float> = emptyMap(),
    val sessionState: OwnerSessionState = OwnerSessionState.LIVE_OWNER_PRESENT,
    val ownerPresence: OwnerPresenceStatus = OwnerPresenceStatus.ONLINE,
    val hostingAdminId: String? = null,
    val hostingAdminName: String? = null,
    val ownerDisconnectDeadlineMillis: Long? = null,
    val closingAtMillis: Long? = null,
    val sessionVersion: Long = 1L,
    val bannerState: RoomBannerState? = null,
    val showOwnerEndConfirmDialog: Boolean = false
) {
    fun toSnapshot(): RoomSessionSnapshot = RoomSessionSnapshot(
        roomId = roomId,
        sessionId = roomId,
        state = sessionState,
        ownerId = room.ownerId,
        ownerPresence = ownerPresence,
        hostingAdminId = hostingAdminId,
        hostingAdminName = hostingAdminName,
        ownerDisconnectDeadlineMillis = ownerDisconnectDeadlineMillis,
        closingAtMillis = closingAtMillis,
        version = sessionVersion
    )
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val isOffline: Boolean = false) : UiState<Nothing>
}
