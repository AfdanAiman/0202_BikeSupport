package com.example.bikesupport.data.local


import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.bikesupport.data.remote.dto.UserDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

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

class TokenManager(private val context: Context) {

    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_USER_ID = intPreferencesKey("user_id")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        private val KEY_USER_ROLE = stringPreferencesKey("user_role")
        private val KEY_USER_STATUS = stringPreferencesKey("user_status")
    }

    val sessionFlow: Flow<UserSession> = context.sessionDataStore.data.map { prefs ->
        UserSession(
            accessToken = prefs[KEY_ACCESS_TOKEN],
            refreshToken = prefs[KEY_REFRESH_TOKEN],
            userId = prefs[KEY_USER_ID] ?: 0,
            userName = prefs[KEY_USER_NAME] ?: "",
            userEmail = prefs[KEY_USER_EMAIL] ?: "",
            userRole = prefs[KEY_USER_ROLE] ?: "",
            userStatus = prefs[KEY_USER_STATUS] ?: ""
        )
    }

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        user: UserDto
    ) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs[KEY_REFRESH_TOKEN] = refreshToken
            prefs[KEY_USER_ID] = user.id
            prefs[KEY_USER_NAME] = user.name
            prefs[KEY_USER_EMAIL] = user.email
            prefs[KEY_USER_ROLE] = user.role
            prefs[KEY_USER_STATUS] = user.status
        }
    }
    suspend fun updateTokens(accessToken: String, refreshToken: String? = null) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            if (!refreshToken.isNullOrBlank()) {
                prefs[KEY_REFRESH_TOKEN] = refreshToken
            }
        }
    }

    suspend fun updateUserInfo(user: UserDto) {
        context.sessionDataStore.edit { prefs ->
            prefs[KEY_USER_ID] = user.id
            prefs[KEY_USER_NAME] = user.name
            prefs[KEY_USER_EMAIL] = user.email
            prefs[KEY_USER_ROLE] = user.role
            prefs[KEY_USER_STATUS] = user.status
        }
    }

    suspend fun getAccessToken(): String? {
        return context.sessionDataStore.data.first()[KEY_ACCESS_TOKEN]
    }

    suspend fun getRefreshToken(): String? {
        return context.sessionDataStore.data.first()[KEY_REFRESH_TOKEN]
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}

