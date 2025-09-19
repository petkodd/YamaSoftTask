package com.example.yamasofttask.data.local

import com.example.yamasofttask.data.local.dao.VehicleDao

interface YamaSoftTaskDB {
    fun vehicleDao(): VehicleDao
}
