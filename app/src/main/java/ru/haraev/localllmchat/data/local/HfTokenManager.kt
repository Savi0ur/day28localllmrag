package ru.haraev.localllmchat.data.local

import android.content.Context
import android.content.SharedPreferences

class HfTokenManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getToken(): String? {
        return prefs.getString(KEY_HF_TOKEN, null)?.takeIf { it.isNotBlank() }
    }

    fun saveToken(token: String) {
        prefs.edit().putString(KEY_HF_TOKEN, token.trim()).apply()
    }

    fun clearToken() {
        prefs.edit().remove(KEY_HF_TOKEN).apply()
    }

    fun hasToken(): Boolean = getToken() != null

    companion object {
        private const val PREFS_NAME = "hf_token_prefs"
        private const val KEY_HF_TOKEN = "hf_access_token"
    }
}
