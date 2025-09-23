package com.example.yamasofttask.presentation.places

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedCard
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.yamasofttask.domain.model.Place
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapEffect
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.MapsComposeExperimentalApi
import com.example.yamasofttask.presentation.places.PlaceCard

@OptIn(MapsComposeExperimentalApi::class)
@Composable
fun PlacesMap(
    items: List<Place>,
    onToggleFavorite: (Long) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val cameraPositionState = rememberCameraPositionState()
    var selected by remember { mutableStateOf<Place?>(null) }

    // Keep selected reference in sync with latest list (e.g., after favorite toggle)
    LaunchedEffect(items, selected?.id) {
        val selId = selected?.id
        if (selId != null) {
            selected = items.find { it.id == selId }
        }
    }

    Box(modifier = Modifier.fillMaxSize().padding(contentPadding)) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
        ) {
            // Fit all markers into view once (must be inside GoogleMap scope)
            MapEffect(items) { map ->
                if (items.isNotEmpty()) {
                    val builder = LatLngBounds.builder()
                    items.forEach { builder.include(LatLng(it.lat, it.lon)) }
                    val bounds = builder.build()
                    map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 100))
                }
            }

            items.forEach { place ->
                val position = LatLng(place.lat, place.lon)
                Marker(
                    state = MarkerState(position = position),
                    title = place.name,
                    snippet = place.category ?: "",
                    onClick = {
                        selected = place
                        true
                    }
                )
            }
        }

        // Selected place preview overlay using the shared PlaceCard UI
        selected?.let { place ->
            ElevatedCard(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
            ) {
                PlaceCard(
                    place = place,
                    onToggleFavorite = { id -> onToggleFavorite(id) }
                )
            }
        }
    }
}
