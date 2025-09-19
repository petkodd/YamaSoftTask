package com.example.yamasofttask.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.yamasofttask.data.local.entity.FavoritePlaceEntity

@Dao
interface FavoritePlaceDao {
    @Query("SELECT * FROM favorite_places")
    suspend fun getAll(): List<FavoritePlaceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoritePlaceEntity)

    @Query("DELETE FROM favorite_places WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_places WHERE id = :id)")
    suspend fun isFavorite(id: Long): Boolean
}
