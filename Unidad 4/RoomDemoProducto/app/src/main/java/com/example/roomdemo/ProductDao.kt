package com.example.roomdemo

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ProductDao {

    @Insert
    fun insertProduct(product: Persona)

    @Query("SELECT * FROM productos WHERE curp = :curp")
    fun findProduct(curp: String): List<Persona>

    @Query("DELETE FROM productos WHERE curp = :curp")
    fun deleteProduct(curp: String)

    @Query("SELECT * FROM productos")
    fun getAllProducts(): LiveData<List<Persona>>
}