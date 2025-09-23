package com.example.yamasofttask.domain.usecase

import com.example.yamasofttask.domain.PlacesRepository
import com.example.yamasofttask.domain.model.Place
import javax.inject.Inject

class GetFavoritesUseCase @Inject constructor(
    private val repository: PlacesRepository
) {
    suspend operator fun invoke(
        swCorner: String = "-125.0,24.0",
        neCorner: String = "-66.0,49.0",
        pageSize: Int = 100
    ): List<Place> = repository.getFavorites(swCorner, neCorner, pageSize)
}
