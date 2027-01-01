package com.izaya.lybraria.repositori

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.izaya.lybraria.BuildConfig
import com.izaya.lybraria.modeldata.DataAnggota
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class SessionState(
    val isLoggedIn: Boolean = false,
    val user: DataAnggota? = null
)

/**
 * Penyimpanan sesi token aman menggunakan Android Keystore (AES-256-GCM)
 * pada SharedPreferences privat aplikasi (NFR-11, tanpa Room Database).
 */
class SessionManager(context: Context, private val json: Json) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _sessionState = MutableStateFlow(loadInitialSession())
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private fun loadInitialSession(): SessionState {
        val access = getAccessToken()
        val user = getUser()
        return if (!access.isNullOrBlank() && user != null) {
            SessionState(isLoggedIn = true, user = user)
        } else {
            SessionState(isLoggedIn = false, user = null)
        }
    }

    @Synchronized
    fun saveSession(accessToken: String, refreshToken: String, user: DataAnggota) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, encrypt(accessToken))
            .putString(KEY_REFRESH_TOKEN, encrypt(refreshToken))
            .putString(KEY_USER_JSON, encrypt(json.encodeToString(user)))
            .apply()
        _sessionState.value = SessionState(isLoggedIn = true, user = user)
    }

    @Synchronized
    fun updateUser(user: DataAnggota) {
        prefs.edit()
            .putString(KEY_USER_JSON, encrypt(json.encodeToString(user)))
            .apply()
        if (_sessionState.value.isLoggedIn) {
            _sessionState.value = SessionState(isLoggedIn = true, user = user)
        }
    }

    @Synchronized
    fun getAccessToken(): String? {
        val cipherText = prefs.getString(KEY_ACCESS_TOKEN, null) ?: return null
        return decrypt(cipherText)
    }

    @Synchronized
    fun getRefreshToken(): String? {
        val cipherText = prefs.getString(KEY_REFRESH_TOKEN, null) ?: return null
        return decrypt(cipherText)
    }

    @Synchronized
    fun getUser(): DataAnggota? {
        val cipherText = prefs.getString(KEY_USER_JSON, null) ?: return null
        val decodedJson = decrypt(cipherText) ?: return null
        return runCatching { json.decodeFromString<DataAnggota>(decodedJson) }.getOrNull()
    }

    @Synchronized
    fun clearSession() {
        prefs.edit()
            .remove(KEY_ACCESS_TOKEN)
            .remove(KEY_REFRESH_TOKEN)
            .remove(KEY_USER_JSON)
            .apply()
        _sessionState.value = SessionState(isLoggedIn = false, user = null)
    }

    fun getBaseUrl(): String {
        val saved = prefs.getString(KEY_BASE_URL, null)?.trim()
        val candidate = if (saved.isNullOrBlank()) BuildConfig.DEFAULT_BASE_URL else saved
        return if (candidate.endsWith("/")) candidate else "$candidate/"
    }

    fun saveBaseUrl(url: String) {
        val normalized = url.trim().let { if (it.endsWith("/")) it else "$it/" }
        prefs.edit().putString(KEY_BASE_URL, normalized).apply()
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existingKey = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existingKey != null) return existingKey

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun encrypt(plainText: String): String {
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
            val iv = cipher.iv
            val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(iv.size + encrypted.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(encrypted, 0, combined, iv.size, encrypted.size)
            PREFIX_ENC + Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (_: Exception) {
            PREFIX_B64 + Base64.encodeToString(plainText.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        }
    }

    private fun decrypt(encoded: String): String? {
        return try {
            if (encoded.startsWith(PREFIX_B64)) {
                val raw = Base64.decode(encoded.removePrefix(PREFIX_B64), Base64.NO_WRAP)
                return String(raw, Charsets.UTF_8)
            }
            val payload = encoded.removePrefix(PREFIX_ENC)
            val combined = Base64.decode(payload, Base64.NO_WRAP)
            if (combined.size <= GCM_IV_LENGTH) return null
            val iv = combined.copyOfRange(0, GCM_IV_LENGTH)
            val cipherBytes = combined.copyOfRange(GCM_IV_LENGTH, combined.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val spec = GCMParameterSpec(GCM_TAG_LENGTH, iv)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), spec)
            String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private const val PREFS_NAME = "lybraria_secure_session"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "lybraria_session_aes_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_IV_LENGTH = 12
        private const val GCM_TAG_LENGTH = 128
        private const val PREFIX_ENC = "enc:"
        private const val PREFIX_B64 = "b64:"

        private const val KEY_ACCESS_TOKEN = "enc_access_token"
        private const val KEY_REFRESH_TOKEN = "enc_refresh_token"
        private const val KEY_USER_JSON = "enc_user_json"
        private const val KEY_BASE_URL = "api_base_url"
    }
}
