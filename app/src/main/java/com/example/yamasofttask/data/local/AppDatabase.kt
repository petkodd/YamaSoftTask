package com.example.yamasofttask.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.yamasofttask.data.local.dao.FavoritePlaceDao
import com.example.yamasofttask.data.local.dao.VehicleDao
import com.example.yamasofttask.data.local.entity.FavoritePlaceEntity
import com.example.yamasofttask.data.local.entity.VehicleEntity

@Database(
    entities = [
        VehicleEntity::class,
        FavoritePlaceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
    abstract fun favoritePlaceDao(): FavoritePlaceDao
}
