package com.example.yamasofttask.data.repository

import com.example.yamasofttask.data.local.dao.FavoritePlaceDao
import com.example.yamasofttask.data.local.entity.FavoritePlaceEntity
import com.example.yamasofttask.data.remote.DiscoverResponse
import com.example.yamasofttask.data.remote.PoiDto
import com.example.yamasofttask.data.remote.RoadtrippersApi
import com.example.yamasofttask.domain.model.Place
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlacesRepositoryImplTest {

    private val api: RoadtrippersApi = mockk()
    private val favDao: FavoritePlaceDao = mockk()
    private val repo = PlacesRepositoryImpl(api, favDao)

    @Test
    fun `discoverPlaces maps and flags favorites`() = runBlocking {
        val poi = PoiDto(
            id = 10L,
            name = "Test",
            url = null,
            rating = 4.0,
            primaryCategoryDisplayName = "Park",
            v320Url = null,
            largeImageUrl = null,
            loc = listOf(-81.0, 40.0)
        )
        coEvery { favDao.getAll() } returns listOf(FavoritePlaceEntity(10L))
        coEvery { api.discover(any(), any(), any()) } returns DiscoverResponse(listOf(poi))

        val res: List<Place> = repo.discoverPlaces("sw", "ne", 50)
        assertEquals(1, res.size)
        assertTrue(res.first().isFavorite)
    }

    @Test
    fun `toggleFavorite inserts or deletes`() = runBlocking {
        coEvery { favDao.isFavorite(5L) } returns false
        coEvery { favDao.insert(any()) } returns Unit
        coEvery { favDao.delete(any()) } returns Unit

        val afterAdd = repo.toggleFavorite(5L)
        assertTrue(afterAdd)
        coVerify { favDao.insert(FavoritePlaceEntity(5L)) }

        coEvery { favDao.isFavorite(5L) } returns true
        val afterRemove = repo.toggleFavorite(5L)
        assertTrue(!afterRemove)
        coVerify { favDao.delete(5L) }
    }

    @Test
    fun `getFavorites filters by favorite ids and retries with larger page size when empty`() = runBlocking {
        val favoriteIds = listOf(1L, 2L).map { FavoritePlaceEntity(it) }
        coEvery { favDao.getAll() } returns favoriteIds
        // First response with unrelated POIs
        coEvery { api.discover(any(), any(), 100) } returns DiscoverResponse(listOf(
            PoiDto(10L, "X", null, null, null, null, null, listOf(-81.0, 40.0))
        ))
        // Retry with 200 returns a match
        coEvery { api.discover(any(), any(), 200) } returns DiscoverResponse(listOf(
            PoiDto(2L, "Fav", null, null, null, null, null, listOf(-81.0, 40.0))
        ))

        val list = repo.getFavorites("sw", "ne", 100)
        assertEquals(1, list.size)
        assertEquals(2L, list.first().id)
        assertTrue(list.first().isFavorite)
    }
}
