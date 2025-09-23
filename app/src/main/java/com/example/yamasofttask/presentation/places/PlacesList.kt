package com.example.yamasofttask.presentation.places

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.yamasofttask.domain.model.Place

@Composable
fun PlacesList(
    items: List<Place>,
    onToggleFavorite: (Long) -> Unit
) {
    if (items.isEmpty()) {
        BoxFill {
            Text("No places yet")
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(items, key = { it.id }) { place ->
                PlaceCard(
                    place = place,
                    onToggleFavorite = onToggleFavorite
                )
            }
        }
    }
}

@Composable
private fun BoxFill(content: @Composable () -> Unit) =
    Box(
        Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) { content() }
