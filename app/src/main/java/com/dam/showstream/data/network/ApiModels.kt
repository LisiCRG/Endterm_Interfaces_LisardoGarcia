package com.dam.showstream.data.network

import com.google.gson.annotations.SerializedName

/** DTO: representa el contrato externo. No lo usamos directamente en Compose. */
data class ImageDto(val medium: String?, val original: String?)
data class RatingDto(val average: Double?)
data class NetworkDto(val name: String?)
data class ShowDto(
    val id: Int,
    val name: String?,
    val genres: List<String>?,
    val language: String?,
    val premiered: String?,
    val status: String?,
    val summary: String?,
    val runtime: Int?,
    val network: NetworkDto?,
    val image: ImageDto?,
    val rating: RatingDto?,
    @SerializedName("officialSite") val officialSite: String?
)

data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val ok: Boolean, val message: String?, val token: String?)
