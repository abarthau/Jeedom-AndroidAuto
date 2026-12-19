package fr.jeedomauto.app.data

import android.content.Context

/** Réglages stockés dans le stockage privé de l'application. */
class Settings(context: Context) {
    private val prefs = context.applicationContext
        .getSharedPreferences("jeedom_settings", Context.MODE_PRIVATE)

    var url: String
        get() = prefs.getString(KEY_URL, "") ?: ""
        set(v) = prefs.edit().putString(KEY_URL, v.trim().trimEnd('/')).apply()

    var apiKey: String
        get() = prefs.getString(KEY_API, "") ?: ""
        set(v) = prefs.edit().putString(KEY_API, v.trim()).apply()

    var objectIds: String
        get() = prefs.getString(KEY_OBJECTS, "") ?: ""
        set(v) = prefs.edit().putString(KEY_OBJECTS, v.trim()).apply()

    var favoriteIds: String
        get() = prefs.getString(KEY_FAVORITES, "") ?: ""
        set(v) = prefs.edit().putString(KEY_FAVORITES, v.trim()).apply()

    val isConfigured get() = url.isNotBlank() && apiKey.isNotBlank()

    fun objectIdList() = parseIds(objectIds)
    fun favoriteIdList() = parseIds(favoriteIds)

    private fun parseIds(s: String) =
        s.split(',', ';', ' ').map { it.trim() }.filter { it.isNotEmpty() }

    companion object {
        private const val KEY_URL = "url"
        private const val KEY_API = "apikey"
        private const val KEY_OBJECTS = "objects"
        private const val KEY_FAVORITES = "favorites"
    }
}
