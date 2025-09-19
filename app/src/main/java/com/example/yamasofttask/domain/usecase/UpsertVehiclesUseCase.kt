package com.example.yamasofttask.domain.usecase

import com.example.yamasofttask.domain.model.Vehicle
import com.example.yamasofttask.domain.VehicleRepository
import javax.inject.Inject

class UpsertVehicleUseCase @Inject constructor(
    private val repository: VehicleRepository
) {
    suspend operator fun invoke(vehicle: Vehicle) = repository.upsertVehicle(vehicle)
}
