package com.example.yamasofttask.data.mappers

import com.example.yamasofttask.data.local.entity.VehicleEntity
import com.example.yamasofttask.domain.model.Vehicle

fun VehicleEntity.toDomain(): Vehicle =
    Vehicle(
        id = id,
        name = name,
        make = make,
        model = model,
        year = year,
        vin = vin,
        fuelType = fuelType
    )

fun Vehicle.toEntity(): VehicleEntity =
    VehicleEntity(
        id = id,
        name = name,
        make = make,
        model = model,
        year = year,
        vin = vin,
        fuelType = fuelType
    )
