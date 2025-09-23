package com.example.yamasofttask.data.remote

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException

/**
 * Simple unit tests for a mocked implementation of [RoadtrippersApi]
 * covering successful, empty, and error responses.
 */
class PlaceServiceTest {

    private class MockPlaceApiService(
        private val mode: Mode,
        private val pois: List<PoiDto> = emptyList(),
        private val error: Throwable = IOException("Network error")
    ) : RoadtrippersApi {
        enum class Mode { SUCCESS, EMPTY, ERROR }

        override suspend fun discover(swCorner: String, neCorner: String, pageSize: Int): DiscoverResponse {
            return when (mode) {
                Mode.SUCCESS -> DiscoverResponse(pois)
                Mode.EMPTY -> DiscoverResponse(emptyList())
                Mode.ERROR -> throw error
            }
        }
    }

    @Test
    fun `discover success returns POIs`() = runBlocking {
        val poi = PoiDto(
            id = 42L,
            name = "Test Place",
            url = "https://example.com",
            rating = 4.5,
            primaryCategoryDisplayName = "Park",
            v320Url = null,
            largeImageUrl = null,
            loc = listOf(-81.0, 40.0)
        )
        val api = MockPlaceApiService(
            mode = MockPlaceApiService.Mode.SUCCESS,
            pois = listOf(poi)
        )

        val res = api.discover("sw", "ne", 50)
        assertEquals(1, res.pois.size)
        assertEquals(42L, res.pois.first().id)
        assertEquals("Test Place", res.pois.first().name)
    }

    @Test
    fun `discover empty returns empty list`() = runBlocking {
        val api = MockPlaceApiService(mode = MockPlaceApiService.Mode.EMPTY)
        val res = api.discover("sw", "ne", 50)
        assertEquals(0, res.pois.size)
    }

    @Test
    fun `discover error throws`() {
        val api = MockPlaceApiService(mode = MockPlaceApiService.Mode.ERROR, error = IOException("Boom"))
        assertThrows(IOException::class.java) {
            runBlocking { api.discover("sw", "ne", 50) }
        }
    }
}
