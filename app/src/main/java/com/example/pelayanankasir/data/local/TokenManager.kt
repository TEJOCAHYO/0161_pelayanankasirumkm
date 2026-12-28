package com.example.pelayanankasir.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.pelayanankasir.data.model.UserDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.pelayananKasirDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pelayanankasir_session"
)

class TokenManager(private val context: Context) {

    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_USER_ID = longPreferencesKey("user_id")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_USER_ROLE = stringPreferencesKey("user_role")
        private val KEY_USER_ACTIVE = booleanPreferencesKey("user_active")
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
    }

    private val dataStore: DataStore<Preferences>
        get() = context.pelayananKasirDataStore

    val accessTokenFlow: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_ACCESS_TOKEN]
    }

    val refreshTokenFlow: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_REFRESH_TOKEN]
    }

    val userRoleFlow: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_USER_ROLE] ?: "KASIR"
    }

    val userNameFlow: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_USER_NAME] ?: "Pengguna"
    }

    val isLoggedInFlow: Flow<Boolean> = dataStore.data.map { prefs ->
        (prefs[KEY_IS_LOGGED_IN] ?: false) && !prefs[KEY_ACCESS_TOKEN].isNullOrBlank()
    }

    val currentUserFlow: Flow<UserDto?> = dataStore.data.map { prefs ->
        val loggedIn = prefs[KEY_IS_LOGGED_IN] ?: false
        val token = prefs[KEY_ACCESS_TOKEN]
        if (!loggedIn || token.isNullOrBlank()) {
            null
        } else {
            UserDto(
                id = prefs[KEY_USER_ID] ?: 0L,
                name = prefs[KEY_USER_NAME].orEmpty(),
                username = prefs[KEY_USERNAME].orEmpty(),
                role = prefs[KEY_USER_ROLE] ?: "KASIR",
                isActive = prefs[KEY_USER_ACTIVE] ?: true
            )
        }
    }

    suspend fun getAccessToken(): String? = dataStore.data.first()[KEY_ACCESS_TOKEN]
    suspend fun getRefreshToken(): String? = dataStore.data.first()[KEY_REFRESH_TOKEN]
    suspend fun getUserId(): Long = dataStore.data.first()[KEY_USER_ID] ?: 0L
    suspend fun getUserRole(): String = dataStore.data.first()[KEY_USER_ROLE] ?: "KASIR"
    suspend fun getUserName(): String = dataStore.data.first()[KEY_USER_NAME] ?: "Pengguna"

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        user: UserDto?
    ) {
        dataStore.edit { prefs ->
            if (accessToken.isNotBlank()) {
                prefs[KEY_ACCESS_TOKEN] = accessToken
            }
            if (refreshToken.isNotBlank()) {
                prefs[KEY_REFRESH_TOKEN] = refreshToken
            }
            prefs[KEY_IS_LOGGED_IN] = accessToken.isNotBlank()
            if (user != null) {
                prefs[KEY_USER_ID] = user.id
                prefs[KEY_USER_NAME] = user.name
                prefs[KEY_USERNAME] = user.username
                prefs[KEY_USER_ROLE] = user.role
                prefs[KEY_USER_ACTIVE] = user.isActive
            }
        }
    }

    suspend fun updateTokens(accessToken: String, refreshToken: String) {
        dataStore.edit { prefs ->
            if (accessToken.isNotBlank()) prefs[KEY_ACCESS_TOKEN] = accessToken
            if (refreshToken.isNotBlank()) prefs[KEY_REFRESH_TOKEN] = refreshToken
            prefs[KEY_IS_LOGGED_IN] = !prefs[KEY_ACCESS_TOKEN].isNullOrBlank()
        }
    }

    // Hanya menandai keluar sesi UI; token tetap tersimpan di DataStore
    suspend fun markLoggedOutKeepToken() {
        dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = false
        }
    }

    suspend fun clearSession() {
        markLoggedOutKeepToken()
    }
}
