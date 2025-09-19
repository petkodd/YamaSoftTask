package com.example.yamasofttask.domain.usecase

import com.example.yamasofttask.domain.PlacesRepository
import com.example.yamasofttask.domain.model.Place
import javax.inject.Inject

class DiscoverPlacesUseCase @Inject constructor(
    private val repository: PlacesRepository
) {
    suspend operator fun invoke(
        swCorner: String,
        neCorner: String,
        pageSize: Int = 50
    ): List<Place> = repository.discoverPlaces(swCorner, neCorner, pageSize)
}
