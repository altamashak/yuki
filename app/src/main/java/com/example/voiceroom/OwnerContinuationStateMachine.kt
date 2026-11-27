package com.example.voiceroom

import com.example.model.*

/**
 * Deterministic Owner Departure & Admin Continuation state machine (§5.4).
 *
 * Pure state transitions guarantee idempotency, version ordering, and full unit-testability
 * across owner explicit leave, unexpected disconnect grace (30s), admin handover,
 * 60s closing countdown, and owner/admin return cancellation.
 */
object OwnerContinuationStateMachine {

    const val OWNER_DISCONNECT_GRACE_MS = 30_000L
    const val ROOM_CLOSING_COUNTDOWN_MS = 60_000L
    const val HANDOVER_BANNER_DURATION_MS = 6_000L

    data class TransitionResult(
        val snapshot: RoomSessionSnapshot,
        val banner: RoomBannerState? = null,
        val systemMessage: String? = null
    )

    data class AuthorisedAdmin(
        val userId: String,
        val name: String,
        val joinedAtMillis: Long
    )

    fun eligibleAdmins(
        room: VoiceRoom,
        members: List<VoiceRoomMember>,
        bannedUserIds: Set<String> = emptySet()
    ): List<AuthorisedAdmin> {
        return members
            .asSequence()
            .filter { member ->
                member.active &&
                    member.userId != room.ownerId &&
                    member.userId !in bannedUserIds &&
                    room.isAdmin(member.userId) &&
                    room.hasAdminPermission(member.userId, AdminPermission.HOST_ROOM)
            }
            .sortedWith(
                compareBy<VoiceRoomMember> {
                    it.joinedAt?.toDate()?.time ?: Long.MAX_VALUE
                }.thenBy { it.userId }
            )
            .map {
                AuthorisedAdmin(
                    userId = it.userId,
                    name = it.name.ifBlank { "Admin" },
                    joinedAtMillis = it.joinedAt?.toDate()?.time ?: Long.MAX_VALUE
                )
            }
            .toList()
    }

    fun onOwnerExplicitLeave(
        current: RoomSessionSnapshot,
        authorisedAdmins: List<AuthorisedAdmin>,
        nowMillis: Long,
        incomingVersion: Long = current.version + 1L
    ): TransitionResult {
        if (incomingVersion <= current.version || current.state == OwnerSessionState.ENDED) {
            return TransitionResult(current)
        }
        val chosen = authorisedAdmins.firstOrNull()
        return if (chosen != null) {
            val msg = "The Owner has left. ${chosen.name} (Admin) is now managing the room."
            TransitionResult(
                snapshot = current.copy(
                    state = OwnerSessionState.LIVE_ADMIN_HOSTING,
                    ownerPresence = OwnerPresenceStatus.LEFT,
                    hostingAdminId = chosen.userId,
                    hostingAdminName = chosen.name,
                    ownerDisconnectDeadlineMillis = null,
                    closingAtMillis = null,
                    version = incomingVersion
                ),
                banner = RoomBannerState(
                    type = RoomBannerType.ADMIN_HOSTING,
                    message = msg,
                    expiresAtMillis = nowMillis + HANDOVER_BANNER_DURATION_MS
                ),
                systemMessage = msg
            )
        } else {
            val closingAt = nowMillis + ROOM_CLOSING_COUNTDOWN_MS
            val msg = "No admin is available. Room closes in 0:60."
            TransitionResult(
                snapshot = current.copy(
                    state = OwnerSessionState.CLOSING,
                    ownerPresence = OwnerPresenceStatus.LEFT,
                    hostingAdminId = null,
                    hostingAdminName = null,
                    ownerDisconnectDeadlineMillis = null,
                    closingAtMillis = closingAt,
                    version = incomingVersion
                ),
                banner = RoomBannerState(
                    type = RoomBannerType.CLOSING_COUNTDOWN,
                    message = msg,
                    expiresAtMillis = closingAt
                ),
                systemMessage = msg
            )
        }
    }

    fun onOwnerEndRoomForEveryone(
        current: RoomSessionSnapshot,
        incomingVersion: Long = current.version + 1L
    ): TransitionResult {
        if (incomingVersion <= current.version || current.state == OwnerSessionState.ENDED) {
            return TransitionResult(current)
        }
        return TransitionResult(
            snapshot = current.copy(
                state = OwnerSessionState.ENDED,
                ownerPresence = OwnerPresenceStatus.LEFT,
                hostingAdminId = null,
                hostingAdminName = null,
                ownerDisconnectDeadlineMillis = null,
                closingAtMillis = null,
                version = incomingVersion
            ),
            banner = null,
            systemMessage = "The Owner ended the room."
        )
    }

    fun onOwnerDisconnectStart(
        current: RoomSessionSnapshot,
        nowMillis: Long,
        incomingVersion: Long = current.version + 1L
    ): TransitionResult {
        if (incomingVersion <= current.version ||
            current.state == OwnerSessionState.ENDED ||
            current.ownerPresence == OwnerPresenceStatus.LEFT
        ) {
            return TransitionResult(current)
        }
        return TransitionResult(
            snapshot = current.copy(
                ownerPresence = OwnerPresenceStatus.RECONNECTING,
                ownerDisconnectDeadlineMillis = nowMillis + OWNER_DISCONNECT_GRACE_MS,
                version = incomingVersion
            )
        )
    }

    fun onOwnerDisconnectGraceExpired(
        current: RoomSessionSnapshot,
        authorisedAdmins: List<AuthorisedAdmin>,
        nowMillis: Long,
        incomingVersion: Long = current.version + 1L
    ): TransitionResult {
        if (incomingVersion <= current.version || current.ownerPresence != OwnerPresenceStatus.RECONNECTING) {
            return TransitionResult(current)
        }
        val deadline = current.ownerDisconnectDeadlineMillis ?: return TransitionResult(current)
        if (nowMillis < deadline) return TransitionResult(current)
        return onOwnerExplicitLeave(current, authorisedAdmins, nowMillis, incomingVersion)
    }

    fun onOwnerReturn(
        current: RoomSessionSnapshot,
        nowMillis: Long,
        incomingVersion: Long = current.version + 1L
    ): TransitionResult {
        if (incomingVersion <= current.version || current.state == OwnerSessionState.ENDED) {
            return TransitionResult(current)
        }
        val wasAway = current.state != OwnerSessionState.LIVE_OWNER_PRESENT ||
            current.ownerPresence != OwnerPresenceStatus.ONLINE
        val next = current.copy(
            state = OwnerSessionState.LIVE_OWNER_PRESENT,
            ownerPresence = OwnerPresenceStatus.ONLINE,
            hostingAdminId = null,
            hostingAdminName = null,
            ownerDisconnectDeadlineMillis = null,
            closingAtMillis = null,
            version = incomingVersion
        )
        return if (wasAway && current.state != OwnerSessionState.LIVE_OWNER_PRESENT) {
            val msg = "The Owner is back."
            TransitionResult(
                snapshot = next,
                banner = RoomBannerState(
                    type = RoomBannerType.OWNER_RETURNED,
                    message = msg,
                    expiresAtMillis = nowMillis + 4_000L
                ),
                systemMessage = msg
            )
        } else {
            TransitionResult(snapshot = next)
        }
    }

    fun onAdminJoined(
        current: RoomSessionSnapshot,
        admin: AuthorisedAdmin,
        nowMillis: Long,
        incomingVersion: Long = current.version + 1L
    ): TransitionResult {
        if (incomingVersion <= current.version) return TransitionResult(current)
        if (current.state != OwnerSessionState.CLOSING) return TransitionResult(current)
        val msg = "The Owner has left. ${admin.name} (Admin) is now managing the room."
        return TransitionResult(
            snapshot = current.copy(
                state = OwnerSessionState.LIVE_ADMIN_HOSTING,
                hostingAdminId = admin.userId,
                hostingAdminName = admin.name,
                closingAtMillis = null,
                version = incomingVersion
            ),
            banner = RoomBannerState(
                type = RoomBannerType.ADMIN_HOSTING,
                message = msg,
                expiresAtMillis = nowMillis + HANDOVER_BANNER_DURATION_MS
            ),
            systemMessage = msg
        )
    }

    fun onAdminLeftOrRevoked(
        current: RoomSessionSnapshot,
        leftAdminId: String,
        remainingAuthorisedAdmins: List<AuthorisedAdmin>,
        nowMillis: Long,
        incomingVersion: Long = current.version + 1L
    ): TransitionResult {
        if (incomingVersion <= current.version || current.state != OwnerSessionState.LIVE_ADMIN_HOSTING) {
            return TransitionResult(current)
        }
        if (current.hostingAdminId != leftAdminId) {
            return TransitionResult(current)
        }
        val nextAdmin = remainingAuthorisedAdmins.firstOrNull { it.userId != leftAdminId }
        return if (nextAdmin != null) {
            val msg = "${nextAdmin.name} (Admin) is now managing the room."
            TransitionResult(
                snapshot = current.copy(
                    hostingAdminId = nextAdmin.userId,
                    hostingAdminName = nextAdmin.name,
                    version = incomingVersion
                ),
                banner = RoomBannerState(
                    type = RoomBannerType.ADMIN_HOSTING,
                    message = msg,
                    expiresAtMillis = nowMillis + HANDOVER_BANNER_DURATION_MS
                ),
                systemMessage = msg
            )
        } else {
            val closingAt = nowMillis + ROOM_CLOSING_COUNTDOWN_MS
            val msg = "No admin is available. Room closes in 0:60."
            TransitionResult(
                snapshot = current.copy(
                    state = OwnerSessionState.CLOSING,
                    hostingAdminId = null,
                    hostingAdminName = null,
                    closingAtMillis = closingAt,
                    version = incomingVersion
                ),
                banner = RoomBannerState(
                    type = RoomBannerType.CLOSING_COUNTDOWN,
                    message = msg,
                    expiresAtMillis = closingAt
                ),
                systemMessage = msg
            )
        }
    }

    fun onClosingCountdownExpired(
        current: RoomSessionSnapshot,
        nowMillis: Long,
        incomingVersion: Long = current.version + 1L
    ): TransitionResult {
        if (incomingVersion <= current.version || current.state != OwnerSessionState.CLOSING) {
            return TransitionResult(current)
        }
        val closingAt = current.closingAtMillis ?: return TransitionResult(current)
        if (nowMillis < closingAt) return TransitionResult(current)
        return TransitionResult(
            snapshot = current.copy(
                state = OwnerSessionState.ENDED,
                hostingAdminId = null,
                hostingAdminName = null,
                closingAtMillis = null,
                version = incomingVersion
            ),
            banner = null,
            systemMessage = "This room has ended."
        )
    }
}
