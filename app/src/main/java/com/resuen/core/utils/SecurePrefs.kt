package com.resuen.core.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys

class SecurePrefs(context: Context) {

    private val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)

    private val sharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
        "secret_shared_prefs",
        masterKeyAlias,
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    companion object {
        private const val KEY_GEMINI_API_KEY = "gemini_api_key"
        private const val KEY_CLERK_PUBLISHABLE_KEY = "clerk_publishable_key"
        private const val KEY_CLERK_SESSION_TOKEN = "clerk_session_token"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_SUPABASE_URL = "supabase_url"
        private const val KEY_SUPABASE_KEY = "supabase_key"
    }

    fun saveGeminiApiKey(key: String) {
        sharedPreferences.edit().putString(KEY_GEMINI_API_KEY, key).apply()
    }

    fun getGeminiApiKey(): String {
        val saved = sharedPreferences.getString(KEY_GEMINI_API_KEY, "") ?: ""
        return if (saved.isNotBlank()) saved else "AQ.Ab8RN6LjZ4L4kvvAHgbLS0XFGIqhVpIRzZRV9DqMHLC75fptRw"
    }

    fun saveClerkKey(key: String) {
        sharedPreferences.edit().putString(KEY_CLERK_PUBLISHABLE_KEY, key).apply()
    }

    fun getClerkKey(): String {
        val saved = sharedPreferences.getString(KEY_CLERK_PUBLISHABLE_KEY, "") ?: ""
        return if (saved.isNotBlank()) saved else "pk_test_ZXRlcm5hbC1waXBlZmlzaC05Mi5jbGVyay5hY2NvdW50cy5kZXYk"
    }

    fun getSupabaseUrl(): String {
        val saved = sharedPreferences.getString(KEY_SUPABASE_URL, "") ?: ""
        return if (saved.isNotBlank()) saved else "https://yxecnvuzxioqexhzszla.supabase.co"
    }

    fun getSupabaseKey(): String {
        val saved = sharedPreferences.getString(KEY_SUPABASE_KEY, "") ?: ""
        return if (saved.isNotBlank()) saved else "sb_publishable_iYLp5oBi1bl5MTFI1OH0Yw_oRblvvl8"
    }


    fun saveClerkSessionToken(token: String) {
        sharedPreferences.edit().putString(KEY_CLERK_SESSION_TOKEN, token).apply()
    }

    fun getClerkSessionToken(): String {
        return sharedPreferences.getString(KEY_CLERK_SESSION_TOKEN, "") ?: ""
    }

    fun saveUserData(email: String, name: String) {
        sharedPreferences.edit()
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_USER_NAME, name)
            .apply()
    }

    fun getUserEmail(): String {
        return sharedPreferences.getString(KEY_USER_EMAIL, "") ?: ""
    }

    fun getUserName(): String {
        return sharedPreferences.getString(KEY_USER_NAME, "") ?: ""
    }

    fun clearAll() {
        sharedPreferences.edit().clear().apply()
    }
}
