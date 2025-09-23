package com.example.yamasofttask.presentation.places

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yamasofttask.common.ui.AppCoroutineDispatchers
import com.example.yamasofttask.common.ui.AppError
import com.example.yamasofttask.common.ui.CommonResult
import com.example.yamasofttask.domain.model.Place
import com.example.yamasofttask.domain.usecase.DiscoverPlacesUseCase
import com.example.yamasofttask.domain.usecase.GetFavoritesUseCase
import com.example.yamasofttask.domain.usecase.ToggleFavoritePlaceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlacesViewModel @Inject constructor(
    private val discoverPlacesUseCase: DiscoverPlacesUseCase,
    private val toggleFavoritePlaceUseCase: ToggleFavoritePlaceUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val dispatchers: AppCoroutineDispatchers
) : ViewModel() {

    private val _places = MutableStateFlow<CommonResult<List<Place>>>(CommonResult.Loading)
    val places: StateFlow<CommonResult<List<Place>>> = _places

    private val _favorites = MutableStateFlow<List<Place>>(emptyList())
    val favorites: StateFlow<List<Place>> = _favorites

    fun loadPlaces(
        // Broader bounding box across continental US to increase results
        swCorner: String = "-125.0,24.0",
        neCorner: String = "-66.0,49.0",
        pageSize: Int = 100
    ) {
        viewModelScope.launch(dispatchers.io) {
            try {
                var result = discoverPlacesUseCase(swCorner, neCorner, pageSize)
                if (result.isEmpty()) {
                    // Fallback to a smaller bbox around Cincinnati area known to have POIs
                    val fallbackSw = "-84.540499,39.079888"
                    val fallbackNe = "-84.494260,39.113254"
                    result = discoverPlacesUseCase(fallbackSw, fallbackNe, pageSize)
                }
                println("[PlacesViewModel] Loaded places count: ${'$'}{result.size}")
                _places.value = CommonResult.Success(
                    result.sortedByDescending { it.isFavorite }
                )
            } catch (e: Exception) {
                _places.value = CommonResult.Error(
                    AppError.NetworkError(e.message)
                )
            }
        }
    }

    fun toggleFavorite(placeId: Long) {
        viewModelScope.launch(dispatchers.io) {
            // 1) ако имаме вече списък с places → ъпдейтваме го локално
            val current = _places.value
            if (current is CommonResult.Success) {
                val updated = current.data
                    .map { if (it.id == placeId) it.copy(isFavorite = !it.isFavorite) else it }
                    .sortedByDescending { it.isFavorite }
                _places.value = CommonResult.Success(updated)
            }

            // 2) реален toggle в базата
            toggleFavoritePlaceUseCase(placeId)

            // 3) рефрешваме favorites, за да е консистентно
            refreshFavorites()
        }
    }

    fun refreshFavorites(
        swCorner: String = "-84.540499,39.079888",
        neCorner: String = "-84.494260,39.113254",
        pageSize: Int = 50
    ) {
        viewModelScope.launch(dispatchers.io) {
            _favorites.value = getFavoritesUseCase(swCorner, neCorner, pageSize)
        }
    }
}
