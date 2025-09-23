package com.example.yamasofttask.presentation.places

import app.cash.turbine.test
import com.example.yamasofttask.common.ui.AppCoroutineDispatchers
import com.example.yamasofttask.common.ui.CommonResult
import com.example.yamasofttask.domain.model.Place
import com.example.yamasofttask.domain.usecase.DiscoverPlacesUseCase
import com.example.yamasofttask.domain.usecase.GetFavoritesUseCase
import com.example.yamasofttask.domain.usecase.ToggleFavoritePlaceUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlacesViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val dispatchers = AppCoroutineDispatchers(
        io = testDispatcher,
        main = testDispatcher,
        default = testDispatcher
    )

    private val discoverPlacesUseCase: DiscoverPlacesUseCase = mockk()
    private val toggleFavoritePlaceUseCase: ToggleFavoritePlaceUseCase = mockk(relaxed = true)
    private val getFavoritesUseCase: GetFavoritesUseCase = mockk()

    private fun vm() = PlacesViewModel(
        discoverPlacesUseCase,
        toggleFavoritePlaceUseCase,
        getFavoritesUseCase,
        dispatchers
    )

    @Test
    fun `loadPlaces emits Success with data`() = runTest(testDispatcher) {
        val places = listOf(
            Place(1, "A", "Cat", 4.5, null, "", lon = 1.0, lat = 2.0, isFavorite = false)
        )
        coEvery { discoverPlacesUseCase(any(), any(), any()) } returns places

        val vm = vm()
        vm.loadPlaces()

        assertEquals(CommonResult.Success(places), vm.places.value)
    }

    @Test
    fun `toggleFavorite updates local state and calls use case`() = runTest(testDispatcher) {
        val items = listOf(
            Place(1, "A", null, null, null, "", 0.0, 0.0, false),
            Place(2, "B", null, null, null, "", 0.0, 0.0, false)
        )
        coEvery { discoverPlacesUseCase(any(), any(), any()) } returns items
        coEvery { getFavoritesUseCase(any(), any(), any()) } returns emptyList()

        val vm = vm()
        vm.loadPlaces()
        vm.toggleFavorite(2)

        val state = vm.places.value as CommonResult.Success
        val updated = state.data.first { it.id == 2L }
        assertEquals(true, updated.isFavorite)
        coVerify { toggleFavoritePlaceUseCase(2) }
    }

    @Test
    fun `refreshFavorites updates favorites state`() = runTest(testDispatcher) {
        val favs = listOf(
            Place(99, "Fav", null, null, null, "", 0.0, 0.0, true)
        )
        coEvery { getFavoritesUseCase(any(), any(), any()) } returns favs

        val vm = vm()
        vm.refreshFavorites()

        assertEquals(favs, vm.favorites.value)
    }
}
