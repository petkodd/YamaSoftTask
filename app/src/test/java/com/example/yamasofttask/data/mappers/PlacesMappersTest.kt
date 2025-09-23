package com.example.yamasofttask.data.mappers

import com.example.yamasofttask.data.remote.PoiDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlacesMappersTest {

    @Test
    fun `toDomain maps all fields correctly with image preference and coords`() {
        val dto = PoiDto(
            id = 123L,
            name = "Test Place",
            url = "https://example.com",
            rating = 4.5,
            primaryCategoryDisplayName = "Cafe",
            v320Url = null,
            largeImageUrl = "https://example.com/img.jpg",
            loc = listOf(23.321, 42.697)
        )

        val place = dto.toDomain(isFavorite = true)

        assertEquals(123L, place.id)
        assertEquals("Test Place", place.name)
        assertEquals("Cafe", place.category)
        assertEquals(4.5, place.rating!!, 0.0)
        assertEquals("https://example.com/img.jpg", place.imageUrl)
        assertEquals("https://example.com", place.url)
        assertEquals(23.321, place.lon, 0.0)
        assertEquals(42.697, place.lat, 0.0)
        assertEquals(true, place.isFavorite)
    }

    @Test
    fun `toDomain safely handles nulls and missing loc`() {
        val dto = PoiDto(
            id = 1L,
            name = "",
            url = null,
            rating = null,
            primaryCategoryDisplayName = null,
            v320Url = null,
            largeImageUrl = null,
            loc = null
        )

        val place = dto.toDomain(isFavorite = false)

        assertEquals(0.0, place.lon, 0.0)
        assertEquals(0.0, place.lat, 0.0)
        assertNull(place.rating)
        assertNull(place.category)
        assertNull(place.imageUrl)
        assertEquals("", place.url)
        assertEquals(false, place.isFavorite)
    }
}
