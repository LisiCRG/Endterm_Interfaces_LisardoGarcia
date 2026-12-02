package com.dam.showstream.data.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface TvMazeService {
    @GET("shows")
    suspend fun getShows(): List<ShowDto>
}

interface AuthService {
    @POST("login")
    suspend fun login(@Body credentials: LoginRequest): LoginResponse
}
