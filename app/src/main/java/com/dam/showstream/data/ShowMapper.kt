package com.dam.showstream.data

import com.dam.showstream.data.local.ShowEntity
import com.dam.showstream.data.network.ShowDto
import com.dam.showstream.domain.Show

fun ShowDto.toEntity() = ShowEntity(
    id = id,
    name = name?.ifBlank { "Título no disponible" } ?: "Título no disponible",
    genresDelimited = genres.orEmpty().joinToString("|"),
    language = language,
    premiered = premiered,
    status = status,
    summary = summary,
    runtime = runtime,
    networkName = network?.name,
    imageMedium = image?.medium,
    imageOriginal = image?.original,
    average = rating?.average,
    officialSite = officialSite
)

fun ShowEntity.toDomain() = Show(
    id = id,
    name = name,
    genres = genresDelimited.split('|').filter { it.isNotBlank() },
    language = language,
    premiered = premiered,
    status = status,
    summary = summary,
    runtime = runtime,
    networkName = networkName,
    imageMedium = imageMedium,
    imageOriginal = imageOriginal,
    average = average,
    officialSite = officialSite
)
