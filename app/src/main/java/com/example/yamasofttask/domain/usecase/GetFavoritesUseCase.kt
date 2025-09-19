package com.example.yamasofttask.domain.usecase

import com.example.yamasofttask.domain.PlacesRepository
import com.example.yamasofttask.domain.model.Place
import javax.inject.Inject

class GetFavoritesUseCase @Inject constructor(
    private val repository: PlacesRepository
) {
    suspend operator fun invoke(): List<Place> = repository.getFavorites()
}
