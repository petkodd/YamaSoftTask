package com.example.yamasofttask.domain.model

data class Place(
    val id: Long, val name: String, val category: String?, val rating: Int?,
    val imageUrl: String?, val url: String, val lon: Double, val lat: Double, val isFavorite: Boolean = false
)
