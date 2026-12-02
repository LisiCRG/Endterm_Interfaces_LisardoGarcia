package com.dam.showstream.domain

/** Modelo limpio que las pantallas pueden presentar sin conocer JSON ni Room. */
data class Show(
    val id: Int,
    val name: String,
    val genres: List<String>,
    val language: String?,
    val premiered: String?,
    val status: String?,
    val summary: String?,
    val runtime: Int?,
    val networkName: String?,
    val imageMedium: String?,
    val imageOriginal: String?,
    val average: Double?,
    val officialSite: String?
)
