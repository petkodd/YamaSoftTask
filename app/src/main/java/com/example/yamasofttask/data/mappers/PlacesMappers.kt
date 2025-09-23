package com.example.yamasofttask.data.mappers

import com.example.yamasofttask.data.remote.PoiDto
import com.example.yamasofttask.domain.model.Place

fun PoiDto.toDomain(isFavorite: Boolean): Place {
    val lonLat = loc ?: listOf()
    val lon = lonLat.getOrNull(0) ?: 0.0
    val lat = lonLat.getOrNull(1) ?: 0.0

    return Place(
        id = id,
        name = name,
        category = primaryCategoryDisplayName,
        rating = rating,
        imageUrl = v320Url ?: largeImageUrl,
        url = url ?: "",
        lon = lon,
        lat = lat,
        isFavorite = isFavorite
    )
}

