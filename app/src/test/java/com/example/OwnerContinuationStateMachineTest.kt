package com.example

import com.example.model.*
import com.example.voiceroom.OwnerContinuationStateMachine
import com.google.firebase.Timestamp
import org.junit.Assert.*
import org.junit.Test
import java.util.Date

class OwnerContinuationStateMachineTest {

    private fun sampleSnapshot(
        state: OwnerSessionState = OwnerSessionState.LIVE_OWNER_PRESENT,
        presence: OwnerPresenceStatus = OwnerPresenceStatus.ONLINE,
        version: Long = 1L
    ) = RoomSessionSnapshot(
        roomId = "room_1",
        ownerId = "owner_1",
        state = state,
        ownerPresence = presence,
        version = version
    )

    private fun admin(id: String, name: String, joinedMs: Long) =
        OwnerContinuationStateMachine.AuthorisedAdmin(
            userId = id,
            name = name,
            joinedAtMillis = joinedMs
        )

    @Test
    fun `owner explicit leave hands over to earliest authorised admin`() {
        val now = 100_000L
        val admins = listOf(
            admin("adm_2", "AdminTwo", 2_000L),
            admin("adm_1", "AdminOne", 1_000L)
        )
        val room = VoiceRoom(
            id = "room_1",
            ownerId = "owner_1",
            adminUids = listOf("adm_1", "adm_2"),
            adminPermissions = mapOf(
                "adm_1" to setOf(AdminPermission.HOST_ROOM),
                "adm_2" to setOf(AdminPermission.HOST_ROOM)
            )
        )
        val members = listOf(
            VoiceRoomMember(userId = "owner_1", name = "Owner", active = true, joinedAt = Timestamp(Date(500L))),
            VoiceRoomMember(userId = "adm_2", name = "AdminTwo", active = true, joinedAt = Timestamp(Date(2_000L))),
            VoiceRoomMember(userId = "adm_1", name = "AdminOne", active = true, joinedAt = Timestamp(Date(1_000L)))
        )

        val eligible = OwnerContinuationStateMachine.eligibleAdmins(room, members)
        assertEquals(listOf("adm_1", "adm_2"), eligible.map { it.userId })

        val result = OwnerContinuationStateMachine.onOwnerExplicitLeave(
            current = sampleSnapshot(),
            authorisedAdmins = eligible,
            nowMillis = now
        )

        assertEquals(OwnerSessionState.LIVE_ADMIN_HOSTING, result.snapshot.state)
        assertEquals(OwnerPresenceStatus.LEFT, result.snapshot.ownerPresence)
        assertEquals("adm_1", result.snapshot.hostingAdminId)
        assertEquals("AdminOne", result.snapshot.hostingAdminName)
        assertEquals(RoomBannerType.ADMIN_HOSTING, result.banner?.type)
        assertTrue(result.systemMessage?.contains("AdminOne") == true)
    }

    @Test
    fun `owner explicit leave starts 60s closing countdown when no admin has HOST_ROOM`() {
        val now = 50_000L
        val room = VoiceRoom(
            id = "room_1",
            ownerId = "owner_1",
            adminUids = listOf("adm_no_host"),
            adminPermissions = mapOf(
                "adm_no_host" to setOf(AdminPermission.MODERATE_AUDIO)
            )
        )
        val members = listOf(
            VoiceRoomMember(userId = "adm_no_host", name = "ModeratorOnly", active = true)
        )

        val eligible = OwnerContinuationStateMachine.eligibleAdmins(room, members)
        assertTrue(eligible.isEmpty())

        val result = OwnerContinuationStateMachine.onOwnerExplicitLeave(
            current = sampleSnapshot(),
            authorisedAdmins = eligible,
            nowMillis = now
        )

        assertEquals(OwnerSessionState.CLOSING, result.snapshot.state)
        assertEquals(OwnerPresenceStatus.LEFT, result.snapshot.ownerPresence)
        assertEquals(now + OwnerContinuationStateMachine.ROOM_CLOSING_COUNTDOWN_MS, result.snapshot.closingAtMillis)
        assertEquals(RoomBannerType.CLOSING_COUNTDOWN, result.banner?.type)
    }

    @Test
    fun `owner disconnect grants 30s grace and return cancels it`() {
        val t0 = 10_000L
        val disconnected = OwnerContinuationStateMachine.onOwnerDisconnectStart(
            current = sampleSnapshot(),
            nowMillis = t0
        ).snapshot

        assertEquals(OwnerPresenceStatus.RECONNECTING, disconnected.ownerPresence)
        assertEquals(t0 + 30_000L, disconnected.ownerDisconnectDeadlineMillis)

        // Before 30s expires, grace expiration check is a no-op
        val stillGrace = OwnerContinuationStateMachine.onOwnerDisconnectGraceExpired(
            current = disconnected,
            authorisedAdmins = emptyList(),
            nowMillis = t0 + 29_999L
        ).snapshot
        assertEquals(OwnerPresenceStatus.RECONNECTING, stillGrace.ownerPresence)

        // Owner returns before 30s
        val returned = OwnerContinuationStateMachine.onOwnerReturn(
            current = disconnected,
            nowMillis = t0 + 15_000L
        ).snapshot
        assertEquals(OwnerSessionState.LIVE_OWNER_PRESENT, returned.state)
        assertEquals(OwnerPresenceStatus.ONLINE, returned.ownerPresence)
        assertNull(returned.ownerDisconnectDeadlineMillis)
    }

    @Test
    fun `owner disconnect expiry triggers handover or closing`() {
        val t0 = 20_000L
        val disconnected = OwnerContinuationStateMachine.onOwnerDisconnectStart(
            current = sampleSnapshot(),
            nowMillis = t0
        ).snapshot

        val expired = OwnerContinuationStateMachine.onOwnerDisconnectGraceExpired(
            current = disconnected,
            authorisedAdmins = listOf(admin("adm_1", "Mira", 1_000L)),
            nowMillis = t0 + 30_000L
        )
        assertEquals(OwnerSessionState.LIVE_ADMIN_HOSTING, expired.snapshot.state)
        assertEquals("adm_1", expired.snapshot.hostingAdminId)
    }

    @Test
    fun `multi-admin failover and last admin departure transitions to closing then return cancels`() {
        val t0 = 100_000L
        val hostingFirst = OwnerContinuationStateMachine.onOwnerExplicitLeave(
            current = sampleSnapshot(),
            authorisedAdmins = listOf(admin("adm_1", "Alpha", 1_000L), admin("adm_2", "Beta", 2_000L)),
            nowMillis = t0
        ).snapshot

        // Display admin Alpha leaves -> Beta takes over
        val failover = OwnerContinuationStateMachine.onAdminLeftOrRevoked(
            current = hostingFirst,
            leftAdminId = "adm_1",
            remainingAuthorisedAdmins = listOf(admin("adm_2", "Beta", 2_000L)),
            nowMillis = t0 + 5_000L
        )
        assertEquals(OwnerSessionState.LIVE_ADMIN_HOSTING, failover.snapshot.state)
        assertEquals("adm_2", failover.snapshot.hostingAdminId)

        // Last admin Beta leaves -> CLOSING 60s countdown
        val closing = OwnerContinuationStateMachine.onAdminLeftOrRevoked(
            current = failover.snapshot,
            leftAdminId = "adm_2",
            remainingAuthorisedAdmins = emptyList(),
            nowMillis = t0 + 10_000L
        )
        assertEquals(OwnerSessionState.CLOSING, closing.snapshot.state)
        assertNotNull(closing.snapshot.closingAtMillis)

        // Admin joins during CLOSING -> cancels countdown and becomes host
        val resumedByAdmin = OwnerContinuationStateMachine.onAdminJoined(
            current = closing.snapshot,
            admin = admin("adm_3", "Gamma", t0 + 20_000L),
            nowMillis = t0 + 20_000L
        )
        assertEquals(OwnerSessionState.LIVE_ADMIN_HOSTING, resumedByAdmin.snapshot.state)
        assertEquals("adm_3", resumedByAdmin.snapshot.hostingAdminId)
        assertNull(resumedByAdmin.snapshot.closingAtMillis)

        // Owner returns -> LIVE_OWNER_PRESENT + banner
        val ownerReturned = OwnerContinuationStateMachine.onOwnerReturn(
            current = resumedByAdmin.snapshot,
            nowMillis = t0 + 30_000L
        )
        assertEquals(OwnerSessionState.LIVE_OWNER_PRESENT, ownerReturned.snapshot.state)
        assertEquals(RoomBannerType.OWNER_RETURNED, ownerReturned.banner?.type)
        assertEquals("The Owner is back.", ownerReturned.systemMessage)
    }

    @Test
    fun `closing countdown expiration ends room and rejects stale versions`() {
        val t0 = 50_000L
        val closing = OwnerContinuationStateMachine.onOwnerExplicitLeave(
            current = sampleSnapshot(version = 5L),
            authorisedAdmins = emptyList(),
            nowMillis = t0,
            incomingVersion = 6L
        ).snapshot

        // Stale incoming version is ignored
        val stale = OwnerContinuationStateMachine.onClosingCountdownExpired(
            current = closing,
            nowMillis = t0 + 70_000L,
            incomingVersion = 6L
        )
        assertEquals(OwnerSessionState.CLOSING, stale.snapshot.state)

        // Valid expiry ends room
        val ended = OwnerContinuationStateMachine.onClosingCountdownExpired(
            current = closing,
            nowMillis = t0 + 60_000L,
            incomingVersion = 7L
        )
        assertEquals(OwnerSessionState.ENDED, ended.snapshot.state)
        assertNull(ended.snapshot.closingAtMillis)

        // Explicit end for everyone is idempotent once ENDED
        val endedAgain = OwnerContinuationStateMachine.onOwnerEndRoomForEveryone(
            current = ended.snapshot,
            incomingVersion = 8L
        )
        assertEquals(OwnerSessionState.ENDED, endedAgain.snapshot.state)
        assertEquals(7L, endedAgain.snapshot.version)
    }
}
