package com.lia.assistant.data
import android.content.Context
object ApiKeyStore {
    private const val PREFS = "lia_private_settings"
    private const val KEY = "gemini_api_key"
    fun get(context: Context): String = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "").orEmpty()
    fun save(context: Context, value: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, value.trim()).apply()
    }
}
