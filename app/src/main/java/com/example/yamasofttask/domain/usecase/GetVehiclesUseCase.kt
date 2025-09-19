package com.example.yamasofttask.domain.usecase

import com.example.yamasofttask.domain.VehicleRepository
import com.example.yamasofttask.domain.model.Vehicle
import javax.inject.Inject

class GetVehiclesUseCase @Inject constructor(
    private val repository: VehicleRepository
) {
    suspend operator fun invoke(): List<Vehicle> = repository.getVehicles()
}
