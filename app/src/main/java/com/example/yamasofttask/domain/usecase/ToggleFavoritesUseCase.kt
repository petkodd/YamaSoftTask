package com.example.yamasofttask.domain.usecase

import com.example.yamasofttask.domain.PlacesRepository
import javax.inject.Inject

class ToggleFavoritePlaceUseCase @Inject constructor(
    private val repository: PlacesRepository
) {
    suspend operator fun invoke(placeId: Long): Boolean = repository.toggleFavorite(placeId)
}
