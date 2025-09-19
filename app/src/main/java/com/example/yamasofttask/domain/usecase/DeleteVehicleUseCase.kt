package com.example.yamasofttask.domain.usecase

import com.example.yamasofttask.domain.VehicleRepository
import javax.inject.Inject

class DeleteVehicleUseCase @Inject constructor(
    private val repository: VehicleRepository
) {
    suspend operator fun invoke(id: Int) = repository.deleteVehicle(id)
}
