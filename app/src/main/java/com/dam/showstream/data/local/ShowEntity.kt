package com.dam.showstream.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Una fila de Room conserva los datos que la UI necesita también sin conexión. */
@Entity(tableName = "shows")
data class ShowEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val genresDelimited: String,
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
