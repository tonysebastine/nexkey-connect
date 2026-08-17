package com.example.security

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object CryptoManager {
    private const val KEY_SIZE = 256
    private const val IV_SIZE = 16
    private const val SALT_SIZE = 16
    private const val GCM_TAG_SIZE = 16
    private const val ITERATIONS = 65535
    private const val CRYPT_PACKET_TIMEOUT = 10000 // 10 seconds

    private val random = SecureRandom()

    fun sha256(text: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(text.toByteArray(Charsets.UTF_8))
        return hash.joinToString("") { "%02x".format(it) }
    }

    private fun generateKey(password: String, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_SIZE)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val keyBytes = factory.generateSecret(spec).encoded
        return SecretKeySpec(keyBytes, "AES")
    }

    fun encryptAESPacket(data: ByteArray, password: String): ByteArray {
        val iv = ByteArray(IV_SIZE).apply { random.nextBytes(this) }
        val salt = ByteArray(SALT_SIZE).apply { random.nextBytes(this) }
        val key = generateKey(password, salt)

        val timestamp = System.currentTimeMillis()
        val timeBuf = ByteBuffer.allocate(8).order(ByteOrder.BIG_ENDIAN).putLong(timestamp).array()

        val payload = ByteArray(timeBuf.size + data.size)
        System.arraycopy(timeBuf, 0, payload, 0, timeBuf.size)
        System.arraycopy(data, 0, payload, timeBuf.size, data.size)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_SIZE * 8, iv))
        val encryptedData = cipher.doFinal(payload)

        val result = ByteArray(IV_SIZE + SALT_SIZE + encryptedData.size)
        System.arraycopy(iv, 0, result, 0, IV_SIZE)
        System.arraycopy(salt, 0, result, IV_SIZE, SALT_SIZE)
        System.arraycopy(encryptedData, 0, result, IV_SIZE + SALT_SIZE, encryptedData.size)

        return result
    }

    fun decryptAESPacket(data: ByteArray, password: String): ByteArray? {
        if (data.size < IV_SIZE + SALT_SIZE + GCM_TAG_SIZE) return null

        val iv = ByteArray(IV_SIZE)
        val salt = ByteArray(SALT_SIZE)
        val encryptedData = ByteArray(data.size - IV_SIZE - SALT_SIZE)

        System.arraycopy(data, 0, iv, 0, IV_SIZE)
        System.arraycopy(data, IV_SIZE, salt, 0, SALT_SIZE)
        System.arraycopy(data, IV_SIZE + SALT_SIZE, encryptedData, 0, encryptedData.size)

        val key = generateKey(password, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_SIZE * 8, iv))

        val decryptedPayload = cipher.doFinal(encryptedData)
        if (decryptedPayload.size <= 8) return null

        val timeBuf = ByteArray(8)
        System.arraycopy(decryptedPayload, 0, timeBuf, 0, 8)
        val timestamp = ByteBuffer.wrap(timeBuf).order(ByteOrder.BIG_ENDIAN).long

        val timeDiff = System.currentTimeMillis() - timestamp
        if (timeDiff < -CRYPT_PACKET_TIMEOUT || timeDiff > CRYPT_PACKET_TIMEOUT) {
            return null // Timestamp verification failed (possible replay attack)
        }

        val result = ByteArray(decryptedPayload.size - 8)
        System.arraycopy(decryptedPayload, 8, result, 0, result.size)
        return result
    }
}
