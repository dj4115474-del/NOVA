package com.nova.money.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class LocalSecurity(context: Context) {
    private val key = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "nova_local_lock",
        key,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun isConfigured() = prefs.contains("credential_hash")

    fun configure(password: String, pin: String) {
        require(password.length >= 8) { "Password must be at least 8 characters." }
        require(pin.length >= 4 && pin.all(Char::isDigit)) { "PIN must be at least 4 digits." }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        prefs.edit()
            .putString("salt", salt.joinToString("") { "%02x".format(it) })
            .putString("credential_hash", derive(password + ":" + pin, salt))
            .apply()
    }

    fun verify(password: String, pin: String): Boolean {
        val saltText = prefs.getString("salt", null) ?: return false
        val expected = prefs.getString("credential_hash", null) ?: return false
        val salt = saltText.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val actual = derive(password + ":" + pin, salt)
        return MessageDigest.isEqual(expected.toByteArray(), actual.toByteArray())
    }

    private fun derive(value: String, salt: ByteArray): String {
        val spec = PBEKeySpec(value.toCharArray(), salt, 180_000, 256)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec).encoded.joinToString("") { "%02x".format(it) }
        } finally {
            spec.clearPassword()
        }
    }
}
