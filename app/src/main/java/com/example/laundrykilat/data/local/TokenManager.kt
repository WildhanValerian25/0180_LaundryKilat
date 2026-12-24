package com.example.laundrykilat.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.laundrykilat.data.model.LoginData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

data class Session(
    val accessToken: String,
    val refreshToken: String,
    val role: String,
    val nama: String
)

// Menyimpan token dan data user yang login di DataStore (bukan Room)
class TokenManager(private val context: Context) {

    private companion object {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val ROLE = stringPreferencesKey("role")
        val NAMA = stringPreferencesKey("nama")
    }

    val session: Flow<Session?> = context.dataStore.data.map { pref ->
        val access = pref[ACCESS_TOKEN]
        if (access.isNullOrEmpty()) {
            null
        } else {
            Session(
                accessToken = access,
                refreshToken = pref[REFRESH_TOKEN] ?: "",
                role = pref[ROLE] ?: "",
                nama = pref[NAMA] ?: ""
            )
        }
    }

    suspend fun save(data: LoginData) {
        context.dataStore.edit { pref ->
            pref[ACCESS_TOKEN] = data.accessToken
            pref[REFRESH_TOKEN] = data.refreshToken
            pref[ROLE] = data.user.role
            pref[NAMA] = data.user.nama
        }
    }

    // Dipanggil setelah access token diperbarui lewat endpoint /auth/refresh
    suspend fun updateAccessToken(token: String) {
        context.dataStore.edit { pref -> pref[ACCESS_TOKEN] = token }
    }

    // Dipanggil setelah nama diubah di halaman Profil
    suspend fun updateNama(nama: String) {
        context.dataStore.edit { pref -> pref[NAMA] = nama }
    }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
