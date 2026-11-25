package com.example

import com.example.model.*
import com.example.util.PasswordHasher
import com.google.firebase.Timestamp
import org.junit.Assert.*
import org.junit.Test
import java.util.Date

class VoiceRoomUnitTest {

    @Test
    fun `password hasher produces room-salted sha256 digest`() {
        val hashA1 = PasswordHasher.sha256Hex("yuki2026", "room_100001")
        val hashA2 = PasswordHasher.sha256Hex("yuki2026", "room_100001")
        val hashB = PasswordHasher.sha256Hex("yuki2026", "room_100002")

        assertEquals(64, hashA1.length)
        assertEquals(hashA1, hashA2)
        assertNotEquals(hashA1, hashB)
        assertTrue(hashA1.all { it in '0'..'9' || it in 'a'..'f' })
    }

    @Test
    fun `voice room role and safe enum parsing handles unknown server values`() {
        val room = VoiceRoom(
            id = "room_847291",
            publicRoomId = "847291",
            ownerId = "uid_owner",
            adminUids = listOf("uid_admin"),
            category = "Music",
            roomMode = "Music",
            backgroundId = "bamboo",
            visibility = "PRIVATE",
            seatPermission = "INVITED_ONLY"
        )

        assertTrue(room.isOwner("uid_owner"))
        assertTrue(room.isAdmin("uid_owner"))
        assertTrue(room.isAdmin("uid_admin"))
        assertFalse(room.isAdmin("uid_listener"))
        assertEquals(RoomCategory.MUSIC, room.categoryEnum())
        assertEquals(RoomMode.MUSIC, room.modeEnum())
        assertEquals(RoomBackground.MIDNIGHT, room.backgroundEnum())
        assertEquals(RoomVisibility.PRIVATE, room.visibilityEnum())
        assertEquals(SeatPermission.INVITED_ONLY, room.seatPermissionEnum())

        val drifted = VoiceRoom(
            category = "UNKNOWN_CAT",
            roomMode = "UNKNOWN_MODE",
            backgroundId = "UNKNOWN_BG"
        )
        assertEquals(RoomCategory.CHAT, drifted.categoryEnum())
        assertEquals(RoomMode.NORMAL, drifted.modeEnum())
        assertEquals(RoomBackground.BRIEF, drifted.backgroundEnum())
    }

    @Test
    fun `member heartbeat timeout accurately distinguishes live vs stale presence`() {
        val now = 1_700_000_000_000L
        val liveMember = VoiceRoomMember(
            userId = "u1",
            name = "Live User",
            active = true,
            lastSeenAt = Timestamp(Date(now - 15_000L))
        )
        val staleMember = VoiceRoomMember(
            userId = "u2",
            name = "Stale User",
            active = true,
            lastSeenAt = Timestamp(Date(now - 90_000L))
        )
        val inactiveMember = VoiceRoomMember(
            userId = "u3",
            name = "Inactive User",
            active = false,
            lastSeenAt = Timestamp(Date(now - 5_000L))
        )

        assertTrue(liveMember.isRecentlyActive(nowMillis = now))
        assertFalse(staleMember.isRecentlyActive(nowMillis = now))
        assertFalse(inactiveMember.isRecentlyActive(nowMillis = now))
    }

    @Test
    fun `seat occupancy and active session state defaults work cleanly`() {
        val emptySeat = VoiceRoomSeat(id = "0", seatIndex = 0)
        assertFalse(emptySeat.isOccupied)

        val occupiedSeat = VoiceRoomSeat(
            id = "0",
            seatIndex = 0,
            occupantId = "uid_speaker",
            occupantName = "Kenji",
            micEnabled = true,
            mutedByAdmin = false
        )
        assertTrue(occupiedSeat.isOccupied)

        val session = ActiveVoiceRoomSession(
            roomId = "room_847291",
            room = VoiceRoom(id = "room_847291", title = "Evening Lounge"),
            currentUserSeatIndex = 0,
            micEnabled = true,
            isMinimised = true,
            chatScrollIndex = 12,
            chatScrollOffset = 48
        )
        assertTrue(session.isMinimised)
        assertEquals(12, session.chatScrollIndex)
        assertEquals(48, session.chatScrollOffset)
    }

    @Test
    fun `owner auto-seat initializes seat zero and single-seat eviction clears stale seats`() {
        val seats = VoiceRoomSeat.initialSeatsForOwner(
            ownerId = "uid_owner",
            ownerName = "YukiHost",
            ownerAvatar = "https://example.com/host.png"
        )
        assertEquals(8, seats.size)
        assertTrue(seats[0].isOccupied)
        assertEquals("uid_owner", seats[0].occupantId)
        assertEquals("YukiHost", seats[0].occupantName)
        assertFalse(seats[0].micEnabled)
        assertFalse(seats[0].locked)
        assertTrue((1..7).all { !seats[it].isOccupied })

        val duplicateSeats = seats.mapIndexed { idx, seat ->
            if (idx == 4) seat.copy(occupantId = "uid_owner", occupantName = "YukiHost") else seat
        }
        val toVacate = VoiceRoomSeat.vacatedSeatIndicesForUser(
            seats = duplicateSeats,
            userId = "uid_owner",
            targetSeatIndex = 2
        )
        assertEquals(listOf(0, 4), toVacate)
    }
}
