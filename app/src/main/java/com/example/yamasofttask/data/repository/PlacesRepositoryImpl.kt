package com.example.yamasofttask.data.repository

import com.example.yamasofttask.data.local.dao.FavoritePlaceDao
import com.example.yamasofttask.data.local.entity.FavoritePlaceEntity
import com.example.yamasofttask.data.remote.RoadtrippersApi
import com.example.yamasofttask.domain.model.Place
import com.example.yamasofttask.domain.PlacesRepository
import javax.inject.Inject

class PlacesRepositoryImpl @Inject constructor(
    private val api: RoadtrippersApi,
    private val favoriteDao: FavoritePlaceDao
) : PlacesRepository {

    override suspend fun discoverPlaces(
        swCorner: String,
        neCorner: String,
        pageSize: Int
    ): List<Place> {
        val favorites = favoriteDao.getAll().map { it.id }.toSet()

        return api.discover(swCorner, neCorner, pageSize).pois.map { dto ->
            Place(
                id = dto.id,
                name = dto.name,
                category = dto.primaryCategory,
                rating = dto.rating,
                imageUrl = dto.imageUrl,
                url = dto.url,
                lon = dto.loc.getOrNull(0) ?: 0.0,
                lat = dto.loc.getOrNull(1) ?: 0.0,
                isFavorite = favorites.contains(dto.id)
            )
        }
    }

    override suspend fun toggleFavorite(placeId: Long): Boolean {
        return if (favoriteDao.isFavorite(placeId)) {
            favoriteDao.delete(placeId)
            false
        } else {
            favoriteDao.insert(FavoritePlaceEntity(placeId))
            true
        }
    }

    override suspend fun getFavorites(): List<Place> {
        val ids = favoriteDao.getAll().map { it.id }.toSet()
        // ⚠️ тук реално бихме взели Place от remote + filter по favorites
        // за простота връщаме само "dummy" Place обекти с ID
        return ids.map { id ->
            Place(
                id = id,
                name = "Favorite #$id",
                category = null,
                rating = null,
                imageUrl = null,
                url = "",
                lon = 0.0,
                lat = 0.0,
                isFavorite = true
            )
        }
    }
}
