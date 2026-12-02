package com.dam.showstream.data

import androidx.room.withTransaction
import com.dam.showstream.data.local.ShowDatabase
import com.dam.showstream.data.network.AuthService
import com.dam.showstream.data.network.LoginRequest
import com.dam.showstream.data.network.TvMazeService
import com.dam.showstream.domain.Show
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(private val service: AuthService, private val session: SessionStore) {
    suspend fun login(email: String, password: String) {
        val answer = service.login(LoginRequest(email.trim(), password))
        if (!answer.ok || answer.token.isNullOrBlank()) error("No se pudo iniciar sesión")
        session.saveSession(answer.token)
    }
    suspend fun isLoggedIn() = session.hasSession()
    suspend fun clearSession() = session.clearSession()
}

class ShowsRepository(private val service: TvMazeService, private val db: ShowDatabase) {
    private val dao = db.showDao()

    fun observeShows(): Flow<List<Show>> = dao.observeAll().map { rows -> rows.map { it.toDomain() } }
    fun observeShow(id: Int): Flow<Show?> = dao.observeById(id).map { it?.toDomain() }

    suspend fun synchronize() {
        // Primero validamos la respuesta; solo después reemplazamos la caché en una transacción.
        val rows = service.getShows().map { it.toEntity() }
        db.withTransaction {
            dao.deleteAll()
            dao.upsertAll(rows)
        }
    }

    suspend fun clearAll() = dao.deleteAll()
}
