package com.example.yamasofttask.domain

import com.example.yamasofttask.domain.model.Place

interface PlacesRepository {
    suspend fun discoverPlaces(
        swCorner: String,
        neCorner: String,
        pageSize: Int = 50
    ): List<Place>

    suspend fun toggleFavorite(placeId: Long): Boolean

    suspend fun getFavorites(
        swCorner: String,
        neCorner: String,
        pageSize: Int = 50
    ): List<Place>
}
