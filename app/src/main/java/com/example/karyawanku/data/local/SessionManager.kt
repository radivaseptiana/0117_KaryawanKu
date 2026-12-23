package com.example.karyawanku.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.sessionDataStore by preferencesDataStore(
    name = "session"
)

data class SessionTokens(
    val accessToken: String?,
    val refreshToken: String?
)

class SessionManager(context: Context) {

    private val dataStore = context.applicationContext.sessionDataStore

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }

    // Membaca token yang tersimpan
    val tokens: Flow<SessionTokens> = dataStore.data
        .catch { error ->
            if (error is IOException) {
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { preferences ->
            SessionTokens(
                accessToken = preferences[ACCESS_TOKEN],
                refreshToken = preferences[REFRESH_TOKEN]
            )
        }

    // Mengambil token
    suspend fun getTokens(): SessionTokens {
        return tokens.first()
    }

    // Menyimpan token
    suspend fun saveTokens(
        accessToken: String,
        refreshToken: String
    ) {
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN] = accessToken
            preferences[REFRESH_TOKEN] = refreshToken
        }
    }

    // Menghapus token ketika logout
    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN)
            preferences.remove(REFRESH_TOKEN)
        }
    }
}
