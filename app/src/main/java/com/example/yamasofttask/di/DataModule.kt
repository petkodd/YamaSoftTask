package com.example.yamasofttask.di

import android.content.Context
import androidx.room.Room
import com.example.yamasofttask.data.local.AppDatabase
import com.example.yamasofttask.data.local.dao.FavoritePlaceDao
import com.example.yamasofttask.data.local.dao.VehicleDao
import com.example.yamasofttask.data.repository.PlacesRepositoryImpl
import com.example.yamasofttask.data.repository.VehicleRepositoryImpl
import com.example.yamasofttask.domain.PlacesRepository
import com.example.yamasofttask.domain.VehicleRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindVehicleRepository(
        impl: VehicleRepositoryImpl
    ): VehicleRepository

    @Binds
    abstract fun bindPlacesRepository(
        impl: PlacesRepositoryImpl
    ): PlacesRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "vehicle_companion.db"
        ).build()

    @Provides
    fun provideVehicleDao(db: AppDatabase): VehicleDao = db.vehicleDao()

    @Provides
    fun provideFavoritePlaceDao(db: AppDatabase): FavoritePlaceDao = db.favoritePlaceDao()

}
