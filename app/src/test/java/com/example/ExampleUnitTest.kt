package com.example

import com.example.model.*
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testYukiIdFormat() {
        val yukiId = "819 402 771"
        val clean = yukiId.replace(" ", "")
        assertEquals(9, clean.length)
        assertTrue(clean.first() != '0')
        assertTrue(clean.all { it.isDigit() })
    }

    @Test
    fun testMaskedYukiIdFormat() {
        val raw = "819 402 771"
        val masked = formatMaskedYukiId(raw)
        assertEquals("YK-81••••71", masked)

        val rawWithPrefix = "YK-819402771"
        val maskedWithPrefix = formatMaskedYukiId(rawWithPrefix)
        assertEquals("YK-81••••71", maskedWithPrefix)
    }

    @Test
    fun testAutoChatCleanupFilter() {
        val now = System.currentTimeMillis()
        val oldMsg = Message(
            id = "old",
            conversationId = "conv1",
            senderId = "u1",
            senderName = "User 1",
            text = "Old message from 2 days ago",
            timestamp = now - 172800000L
        )
        val freshMsg = Message(
            id = "new",
            conversationId = "conv1",
            senderId = "u1",
            senderName = "User 1",
            text = "Fresh message within 24h",
            timestamp = now - 3600000L
        )

        val messages = listOf(oldMsg, freshMsg)
        val cutoff = now - 86400000L
        val cleaned = messages.filter { it.timestamp > cutoff }

        assertEquals(1, cleaned.size)
        assertEquals("new", cleaned.first().id)
    }

    @Test
    fun testDisappearingTtlCalculation() {
        val now = System.currentTimeMillis()
        val ttl24h = 86400L * 1000L
        val expiresAt = now + ttl24h
        assertTrue(expiresAt > now)
        assertEquals(86400000L, expiresAt - now)
    }

    @Test
    fun testStoryTtl24h() {
        val now = System.currentTimeMillis()
        val story = Story(
            id = "s1",
            userId = "u1",
            userName = "User",
            userAvatar = "",
            mediaUrl = "",
            timestamp = now,
            expiresAt = now + 86400000L
        )
        assertEquals(86400000L, story.expiresAt - story.timestamp)
    }

    @Test
    fun testRelationshipStatusStates() {
        val none = RelationshipStatus.NONE
        val contact = RelationshipStatus.CONTACT
        val blocked = RelationshipStatus.BLOCKED_BY_ME
        assertNotEquals(none, contact)
        assertNotEquals(contact, blocked)
    }
}
