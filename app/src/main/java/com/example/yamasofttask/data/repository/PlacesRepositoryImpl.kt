package com.example.yamasofttask.data.repository

import android.database.sqlite.SQLiteException
import com.example.yamasofttask.common.ui.AppError
import com.example.yamasofttask.data.local.dao.FavoritePlaceDao
import com.example.yamasofttask.data.local.entity.FavoritePlaceEntity
import com.example.yamasofttask.data.mappers.toDomain
import com.example.yamasofttask.data.remote.RoadtrippersApi
import com.example.yamasofttask.domain.PlacesRepository
import com.example.yamasofttask.domain.model.Place
import java.io.IOException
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
        return try {
            val favoriteIds = favoriteDao.getAll().map { it.id }.toSet()
            val pois = api.discover(swCorner, neCorner, pageSize).pois
            pois.map { it.toDomain(isFavorite = favoriteIds.contains(it.id)) }
        } catch (e: IOException) {
            throw AppError.NetworkError("Failed to fetch places from API: ${e.message}")
        } catch (e: SQLiteException) {
            throw AppError.DatabaseError("Failed to fetch favorites from DB: ${e.message}")
        } catch (e: Exception) {
            throw AppError.UnknownError("Unknown error occurred: ${e.message}")
        }
    }

    override suspend fun toggleFavorite(placeId: Long): Boolean {
        return try {
            if (favoriteDao.isFavorite(placeId)) {
                favoriteDao.delete(placeId)
                false
            } else {
                favoriteDao.insert(FavoritePlaceEntity(placeId))
                true
            }
        } catch (e: SQLiteException) {
            throw AppError.DatabaseError("Failed to toggle favorite: ${e.message}")
        }
    }

    override suspend fun getFavorites(
        swCorner: String,
        neCorner: String,
        pageSize: Int
    ): List<Place> {
        return try {
            val favoriteIds = favoriteDao.getAll().map { it.id }.toSet()
            if (favoriteIds.isEmpty()) return emptyList()

            var pois = api.discover(swCorner, neCorner, pageSize).pois
            var matched = pois.filter { favoriteIds.contains(it.id) }

            if (matched.isEmpty()) {
                // Retry with larger page size to increase coverage
                val largerSize = maxOf(pageSize, 200)
                pois = api.discover(swCorner, neCorner, largerSize).pois
                matched = pois.filter { favoriteIds.contains(it.id) }
            }

            println("[PlacesRepositoryImpl] favoritesIds=${'$'}{favoriteIds.size}, pois=${'$'}{pois.size}, matched=${'$'}{matched.size}")
            matched.map { it.toDomain(isFavorite = true) }
        } catch (e: IOException) {
            throw AppError.NetworkError("Failed to fetch data from network: ${e.message}")
        } catch (e: SQLiteException) {
            throw AppError.DatabaseError("Failed to fetch favorites from DB: ${e.message}")
        } catch (e: Exception) {
            throw AppError.UnknownError("Unexpected error: ${e.message}")
        }
    }
}

