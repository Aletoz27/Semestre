package com.example.notaria.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.notaria.data.entities.ClienteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClienteDao {

    // Obtiene todos los clientes ordenados por nombre
    @Query("SELECT * FROM cliente ORDER BY nombre ASC")
    fun getAll(): Flow<List<ClienteEntity>>

    // Busca clientes por nombre (para autocompletar)
    @Query("SELECT * FROM cliente WHERE nombre LIKE '%' || :query || '%' ORDER BY nombre ASC")
    fun buscar(query: String): Flow<List<ClienteEntity>>

    // Obtiene un cliente por ID
    @Query("SELECT * FROM cliente WHERE id = :id")
    suspend fun getById(id: Int): ClienteEntity?

    // Inserta o actualiza un cliente
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cliente: ClienteEntity): Long
}