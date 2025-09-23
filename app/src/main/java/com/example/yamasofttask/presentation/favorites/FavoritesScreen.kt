package com.example.yamasofttask.presentation.favorites

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.yamasofttask.common.ui.CommonResult
import com.example.yamasofttask.presentation.places.PlacesList

@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    when (state) {
        is CommonResult.Loading -> Centered { CircularProgressIndicator() }
        is CommonResult.Error -> Centered { Text("Failed to load favorites") }
        is CommonResult.Success -> {
            val items = (state as CommonResult.Success<List<com.example.yamasofttask.domain.model.Place>>).data
            PlacesList(
                items = items,
                onToggleFavorite = { viewModel.onToggleFavorite(it) }
            )
        }
    }
}

@Composable
private fun Centered(content: @Composable () -> Unit) =
    androidx.compose.foundation.layout.Box(
        modifier = androidx.compose.ui.Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) { content() }
