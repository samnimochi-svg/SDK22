package com.example.security

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppIntegrityGuardTest {

    @Test
    fun `xorDecodeHex correctly decodes obfuscated UTF-8 package name`() {
        val original = "com.aistudio.apksideloader.vskqz".toByteArray(Charsets.UTF_8)
        val mask = ByteArray(original.size) { i -> ((i * 37 + 19) and 0xFF).toByte() }
        val masked = ByteArray(original.size) { i -> (original[i].toInt() xor mask[i].toInt()).toByte() }

        val hexA = masked.joinToString("") { "%02x".format(it) }
        val hexB = mask.joinToString("") { "%02x".format(it) }

        val decoded = AppIntegrityGuard.xorDecodeHex(hexA, hexB)
        assertArrayEquals(original, decoded)
        assertEquals("com.aistudio.apksideloader.vskqz", String(decoded!!, Charsets.UTF_8))
    }

    @Test
    fun `xorDecodeHex returns null on mismatched or invalid hex inputs`() {
        assertNull(AppIntegrityGuard.xorDecodeHex("", ""))
        assertNull(AppIntegrityGuard.xorDecodeHex("ab", "abcd"))
        assertNull(AppIntegrityGuard.xorDecodeHex("abc", "def"))
        assertNull(AppIntegrityGuard.xorDecodeHex("zz", "00"))
    }
}
