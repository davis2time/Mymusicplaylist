package com.example.mymusicplaylist.backend

import android.content.Context
import android.content.SharedPreferences

class LocalDatabase(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("MusicPrefs", Context.MODE_PRIVATE)

    fun registerUser(user: String, pass: String): Boolean {
        if (prefs.contains("user_$user")) return false
        prefs.edit().putString("user_$user", pass).apply()
        return true
    }

    fun loginUser(user: String, pass: String): Boolean {
        return prefs.getString("user_$user", null) == pass
    }

    fun createPlaylist(user: String, name: String) {
        val existing = prefs.getStringSet("playlists_$user", mutableSetOf()) ?: mutableSetOf()
        val updated = existing.toMutableSet().apply { add(name) }
        prefs.edit().putStringSet("playlists_$user", updated).apply()
    }

    fun getPlaylistsForUser(user: String): List<String> {
        return prefs.getStringSet("playlists_$user", emptySet())?.toList()?.sorted() ?: emptyList()
    }

    fun deletePlaylist(user: String, name: String) {
        val existing = prefs.getStringSet("playlists_$user", emptySet()) ?: emptySet()
        val updated = existing.toMutableSet().apply { remove(name) }
        prefs.edit().putStringSet("playlists_$user", updated).apply()
    }
}
