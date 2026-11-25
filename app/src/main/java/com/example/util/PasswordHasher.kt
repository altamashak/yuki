package com.example.util

import java.security.MessageDigest

object PasswordHasher {
    fun sha256Hex(rawPassword: String, roomId: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val input = "yuki_vr_v1:$roomId:${rawPassword.trim()}".toByteArray(Charsets.UTF_8)
        return digest.digest(input).joinToString("") { "%02x".format(it) }
    }
}
