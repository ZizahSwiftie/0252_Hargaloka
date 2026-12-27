package com.example.hargaloka.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.hargaloka.data.remote.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.sessionDataStore by preferencesDataStore(name = "hargaloka_session")

// Menyimpan token dan data user di DataStore (SRS 4.3: DataStore untuk token)
class TokenStore(private val context: Context) {

    private object Keys {
        val ACCESS = stringPreferencesKey("access_token")
        val REFRESH = stringPreferencesKey("refresh_token")
        val USER_ID = intPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
    }

    val accessToken: Flow<String?> = context.sessionDataStore.data.map { it[Keys.ACCESS] }
    val userId: Flow<Int?> = context.sessionDataStore.data.map { it[Keys.USER_ID] }
    val userName: Flow<String?> = context.sessionDataStore.data.map { it[Keys.USER_NAME] }
    val userEmail: Flow<String?> = context.sessionDataStore.data.map { it[Keys.USER_EMAIL] }

    suspend fun getAccessToken(): String? = accessToken.first()
    suspend fun getRefreshToken(): String? = context.sessionDataStore.data.map { it[Keys.REFRESH] }.first()
    suspend fun getUserId(): Int? = userId.first()

    // Dipakai oleh interceptor OkHttp (thread background)
    fun accessTokenBlocking(): String? = runBlocking { getAccessToken() }

    suspend fun saveSession(access: String, refresh: String, user: User) {
        context.sessionDataStore.edit { prefs ->
            prefs[Keys.ACCESS] = access
            prefs[Keys.REFRESH] = refresh
            prefs[Keys.USER_ID] = user.id
            prefs[Keys.USER_NAME] = user.name
            prefs[Keys.USER_EMAIL] = user.email
        }
    }

    suspend fun saveTokens(access: String, refresh: String) {
        context.sessionDataStore.edit {
            it[Keys.ACCESS] = access
            it[Keys.REFRESH] = refresh
        }
    }

    suspend fun saveUser(user: User) {
        context.sessionDataStore.edit {
            it[Keys.USER_ID] = user.id
            it[Keys.USER_NAME] = user.name
            it[Keys.USER_EMAIL] = user.email
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}
