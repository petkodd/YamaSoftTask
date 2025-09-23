package com.example.yamasofttask.presentation.places

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.yamasofttask.common.ui.CommonResult
import com.example.yamasofttask.domain.model.Place

import androidx.compose.material3.ExperimentalMaterial3Api

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun PlacesScreen(viewModel: PlacesViewModel = hiltViewModel()) {
    val placesState by viewModel.places.collectAsState()
    var selectedTab by remember { mutableStateOf(0) } // 0 = List, 1 = Map
    var selectedPlaceId by remember { mutableStateOf<Long?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    LaunchedEffect(Unit) {
        viewModel.loadPlaces()
        viewModel.refreshFavorites()
    }

    when (val state = placesState) {
        is CommonResult.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is CommonResult.Error -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Failed to load places")
            }
        }

        is CommonResult.Success -> {
            val places = state.data
            val selectedPlace: Place? by remember(places, selectedPlaceId) {
                mutableStateOf(places.firstOrNull { it.id == selectedPlaceId })
            }

            Column(Modifier.fillMaxSize()) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("List") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Map") })
                }

                when (selectedTab) {
                    0 -> {
                        if (places.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No places found")
                            }
                        } else {
                            LazyColumn(
                                Modifier
                                    .fillMaxSize()
                                    .padding(8.dp)
                            ) {
                                items(places) { place ->
                                    PlaceCard(
                                        place = place,
                                        onToggleFavorite = { id -> viewModel.toggleFavorite(id) },
                                        onClick = { p -> selectedPlaceId = p.id }
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        if (places.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No places on map")
                            }
                        } else {
                            PlacesMap(
                                items = places,
                                onToggleFavorite = { id -> viewModel.toggleFavorite(id) }
                            )
                        }
                    }
                }
            }

            if (selectedPlace != null) {
                ModalBottomSheet(
                    onDismissRequest = { selectedPlaceId = null },
                    sheetState = sheetState
                ) {
                    PlaceDetailsSheet(
                        place = selectedPlace!!,
                        onToggleFavorite = { viewModel.toggleFavorite(it) }
                    )
                }
            }
        }
    }
}


