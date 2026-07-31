package com.example.mymusicplaylist.backend

object UserSession {
    var activeUsername: String? = null

    fun isLoggedIn(): Boolean = activeUsername != null

    fun logout() {
        activeUsername = null
    }
}