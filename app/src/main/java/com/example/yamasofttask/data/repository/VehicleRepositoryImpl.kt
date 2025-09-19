package com.example.yamasofttask.data.repository

import com.example.yamasofttask.data.local.dao.VehicleDao
import com.example.yamasofttask.data.local.entity.toDomain
import com.example.yamasofttask.data.local.entity.toEntity
import com.example.yamasofttask.domain.model.Vehicle
import com.example.yamasofttask.domain.VehicleRepository
import javax.inject.Inject

class VehicleRepositoryImpl @Inject constructor(
    private val dao: VehicleDao
) : VehicleRepository {

    override suspend fun getVehicles(): List<Vehicle> {
        return dao.getAll().map { it.toDomain() }
    }

    override suspend fun upsertVehicle(vehicle: Vehicle) {
        dao.upsert(vehicle.toEntity())
    }

    override suspend fun deleteVehicle(id: Int) {
        dao.delete(id)
    }
}
