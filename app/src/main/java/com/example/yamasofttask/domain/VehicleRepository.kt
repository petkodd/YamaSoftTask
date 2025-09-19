package com.example.yamasofttask.domain

import com.example.yamasofttask.domain.model.Vehicle

interface VehicleRepository {
    suspend fun getVehicles(): List<Vehicle>
    suspend fun upsertVehicle(vehicle: Vehicle)
    suspend fun deleteVehicle(id: Int)
}
