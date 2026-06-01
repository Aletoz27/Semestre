package com.example.notaria.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.notaria.data.entities.RegistroClienteCrossRef
import com.example.notaria.data.entities.RegistroEntity
import com.example.notaria.data.relations.RegistroConRelaciones
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistroDao {

    // Obtiene todos los registros con sus relaciones (JOIN automático)
    // @Transaction garantiza que Room lea el registro y sus relaciones en una sola operación
    @Transaction
    @Query("SELECT * FROM registro ORDER BY fechaRegistro DESC")
    fun getAllConRelaciones(): Flow<List<RegistroConRelaciones>>

    // Obtiene el número más alto para autoincremento
    @Query("SELECT COALESCE(MAX(numero), 0) FROM registro")
    suspend fun getMaxNumero(): Int

    // Inserta un registro y devuelve su ID generado
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(registro: RegistroEntity): Long

    // Elimina un registro (las referencias en registro_cliente se eliminan por CASCADE)
    @Delete
    suspend fun delete(registro: RegistroEntity)

    // Inserta una relación registro-cliente en la tabla intermedia
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrossRef(crossRef: RegistroClienteCrossRef)

    // Elimina todas las referencias de un registro (para actualizar comparecientes)
    @Query("DELETE FROM registro_cliente WHERE registroId = :registroId")
    suspend fun deleteCrossRefs(registroId: Int)
}