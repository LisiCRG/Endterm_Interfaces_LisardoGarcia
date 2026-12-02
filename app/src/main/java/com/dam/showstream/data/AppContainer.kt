package com.dam.showstream.data

import android.content.Context
import androidx.room.Room
import com.dam.showstream.BuildConfig
import com.dam.showstream.data.local.ShowDatabase
import com.dam.showstream.data.network.AuthService
import com.dam.showstream.data.network.TvMazeService
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class AppContainer(context: Context) {
    val sessionStore = SessionStore(context)
    private val showDb = Room.databaseBuilder(context, ShowDatabase::class.java, "showstream.db").build()

    // Son dos servidores diferentes: no se mezclan las cabeceras de autenticación con TVMaze.
    private val authHttp = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("X-Api-Key", BuildConfig.AUTH_API_KEY)
                .build()
            chain.proceed(request)
        }.build()

    private val authService = Retrofit.Builder()
        .baseUrl("https://authfunction-vqjksimkta-ew.a.run.app/")
        .client(authHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build().create(AuthService::class.java)

    private val tvService = Retrofit.Builder()
        .baseUrl("https://api.tvmaze.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build().create(TvMazeService::class.java)

    val authRepository = AuthRepository(authService, sessionStore)
    val showsRepository = ShowsRepository(tvService, showDb)

    suspend fun logout() {
        // Requisito T2: se borran la sesión y los datos locales de series.
        showsRepository.clearAll()
        authRepository.clearSession()
    }
}
