package com.example.therapyflow.data.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

object PasswordHasher {
    private const val PREFIX = "sha256"
    private const val SEPARATOR = ":"
    private const val SALT_BYTES = 16

    fun hash(password: String): String {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val digest = digest(salt, password)
        return listOf(
            PREFIX,
            salt.encode(),
            digest.encode()
        ).joinToString(SEPARATOR)
    }

    fun verify(password: String, storedPassword: String): Boolean {
        val parts = storedPassword.split(SEPARATOR)
        if (parts.size != 3 || parts.first() != PREFIX) {
            return password == storedPassword
        }

        val salt = runCatching { Base64.decode(parts[1], Base64.NO_WRAP) }.getOrNull() ?: return false
        val expected = runCatching { Base64.decode(parts[2], Base64.NO_WRAP) }.getOrNull() ?: return false
        val actual = digest(salt, password)
        return constantTimeEquals(expected, actual)
    }

    fun needsUpgrade(storedPassword: String): Boolean {
        return !storedPassword.startsWith("$PREFIX$SEPARATOR")
    }

    private fun digest(salt: ByteArray, password: String): ByteArray {
        val messageDigest = MessageDigest.getInstance("SHA-256")
        messageDigest.update(salt)
        messageDigest.update(password.toByteArray(Charsets.UTF_8))
        return messageDigest.digest()
    }

    private fun ByteArray.encode(): String {
        return Base64.encodeToString(this, Base64.NO_WRAP)
    }

    private fun constantTimeEquals(expected: ByteArray, actual: ByteArray): Boolean {
        if (expected.size != actual.size) return false
        var result = 0
        expected.indices.forEach { index ->
            result = result or (expected[index].toInt() xor actual[index].toInt())
        }
        return result == 0
    }
}
