package com.example.yamasofttask.presentation.garage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yamasofttask.common.ui.AppCoroutineDispatchers
import com.example.yamasofttask.domain.model.Vehicle
import com.example.yamasofttask.domain.usecase.DeleteVehicleUseCase
import com.example.yamasofttask.domain.usecase.GetVehiclesUseCase
import com.example.yamasofttask.domain.usecase.UpsertVehicleUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GarageViewModel @Inject constructor(
    private val getVehiclesUseCase: GetVehiclesUseCase,
    private val upsertVehicleUseCase: UpsertVehicleUseCase,
    private val deleteVehicleUseCase: DeleteVehicleUseCase,
    private val dispatchers: AppCoroutineDispatchers
) : ViewModel() {

    private val _vehicles = MutableStateFlow<List<Vehicle>>(emptyList())
    val vehicles: StateFlow<List<Vehicle>> = _vehicles

    init {
        loadVehicles()
    }

    fun loadVehicles() {
        viewModelScope.launch(dispatchers.io) {
            _vehicles.value = getVehiclesUseCase()
        }
    }

    fun addOrUpdate(vehicle: Vehicle) {
        viewModelScope.launch(dispatchers.io) {
            upsertVehicleUseCase(vehicle)
            loadVehicles()
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch(dispatchers.io) {
            deleteVehicleUseCase(id)
            loadVehicles()
        }
    }
}
