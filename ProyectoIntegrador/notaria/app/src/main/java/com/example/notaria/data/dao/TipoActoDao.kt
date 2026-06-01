package com.example.notaria.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.notaria.data.entities.TipoActoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TipoActoDao {

    // Obtiene todos los tipos de acto ordenados por nombre
    @Query("SELECT * FROM tipo_acto ORDER BY nombre ASC")
    fun getAll(): Flow<List<TipoActoEntity>>

    // Obtiene un tipo por su ID
    @Query("SELECT * FROM tipo_acto WHERE id = :id")
    suspend fun getById(id: Int): TipoActoEntity?

    // Busca tipo por nombre exacto (para evitar duplicados)
    @Query("SELECT * FROM tipo_acto WHERE nombre = :nombre LIMIT 1")
    suspend fun getByNombre(nombre: String): TipoActoEntity?

    // Inserta un tipo de acto, ignora si ya existe
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(tipoActo: TipoActoEntity): Long
}