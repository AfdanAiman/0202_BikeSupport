package com.example.bikesupport.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

import androidx.datastore.preferences.preferencesDataStore


private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bikesupport_session_prefs"
)

/**
 * Data sesi pengguna yang tersimpan di Preferences DataStore.
 */
data class UserSession(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val userId: Int = 0,
    val userName: String = "",
    val userEmail: String = "",
    val userRole: String = "",
    val userStatus: String = ""
) {
    val isLoggedIn: Boolean
        get() = !accessToken.isNullOrBlank() && userRole.isNotBlank()
}
