package com.dam.showstream.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "showstream_session")

/** Guarda una marca de sesión docente. El token del enunciado no es JWT. */
class SessionStore(private val context: Context) {
    private val tokenKey = stringPreferencesKey("session_token")
    suspend fun hasSession(): Boolean = context.sessionDataStore.data
        .map { !it[tokenKey].isNullOrBlank() }.first()
    suspend fun saveSession(token: String) {
        context.sessionDataStore.edit { it[tokenKey] = token }
    }
    suspend fun clearSession() {
        context.sessionDataStore.edit { it.clear() }
    }
}
