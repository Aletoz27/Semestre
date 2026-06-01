package com.example.notaria.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.notaria.data.entities.NotarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotarioDao {

    // Obtiene todos los notarios
    @Query("SELECT * FROM notario ORDER BY nombre ASC")
    fun getAll(): Flow<List<NotarioEntity>>

    // Obtiene un notario por ID
    @Query("SELECT * FROM notario WHERE id = :id")
    suspend fun getById(id: Int): NotarioEntity?

    // Inserta un notario
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(notario: NotarioEntity): Long
}