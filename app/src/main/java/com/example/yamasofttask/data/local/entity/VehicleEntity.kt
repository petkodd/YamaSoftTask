package com.example.yamasofttask.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.yamasofttask.domain.model.Vehicle

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val make: String,
    val model: String,
    val year: Int,
    val vin: String,
    val fuelType: String,
    val heroUrl: String? = null
)

fun VehicleEntity.toDomain(): Vehicle = Vehicle(
    id = id,
    name = name,
    make = make,
    model = model,
    year = year,
    vin = vin,
    fuelType = fuelType,
    heroUrl = heroUrl
)

fun Vehicle.toEntity(): VehicleEntity = VehicleEntity(
    id = id,
    name = name,
    make = make,
    model = model,
    year = year,
    vin = vin,
    fuelType = fuelType,
    heroUrl = heroUrl
)
