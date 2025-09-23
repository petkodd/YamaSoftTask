package com.example.yamasofttask.presentation.garage

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.yamasofttask.domain.model.Vehicle
import coil.compose.AsyncImage
import androidx.compose.ui.res.stringResource
import com.example.yamasofttask.R
import androidx.compose.foundation.clickable
import androidx.compose.material3.ExperimentalMaterial3Api

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun GarageScreen(viewModel: GarageViewModel = hiltViewModel()) {
    val vehicles by viewModel.vehicles.collectAsState()

    var showSheet by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Vehicle?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editing = null
                showSheet = true
            }) {
                Text(stringResource(R.string.garage_fab_add))
            }
        }
    ) { padding ->
        if (vehicles.isEmpty()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(stringResource(R.string.garage_empty_message))
            }
        } else {
            LazyColumn(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(vehicles) { vehicle ->
                    VehicleCard(
                        vehicle = vehicle,
                        onDelete = { viewModel.delete(vehicle.id) },
                        onClick = {
                            editing = vehicle
                            showSheet = true
                        }
                    )
                }
            }
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState
        ) {
            VehicleEditSheet(
                initial = editing,
                onDismiss = { showSheet = false },
                onSave = { vehicle ->
                    viewModel.addOrUpdate(vehicle)
                    showSheet = false
                }
            )
        }
    }
}

@Composable
fun VehicleCard(vehicle: Vehicle, onDelete: () -> Unit, onClick: () -> Unit) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick() }
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image preview if available
            if (!vehicle.heroUrl.isNullOrBlank()) {
                AsyncImage(
                    model = vehicle.heroUrl,
                    contentDescription = "Vehicle image",
                    modifier = Modifier
                        .size(64.dp)
                        .padding(end = 12.dp)
                )
            }

            Column(Modifier.weight(1f)) {
                Text("${vehicle.make} ${vehicle.model}", style = MaterialTheme.typography.titleMedium)
                Text("Year: ${vehicle.year}")
                Text("VIN: ${vehicle.vin}")
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.garage_delete_vehicle_cd))
            }
        }
    }
}
