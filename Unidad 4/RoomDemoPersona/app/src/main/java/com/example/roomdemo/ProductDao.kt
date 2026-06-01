package com.example.roomdemo

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ProductDao {

    @Insert
    fun insertProduct(product: Persona)

    @Query("SELECT * FROM personas WHERE curp = :curp")
    fun findProduct(curp: String): List<Persona>

    @Query("DELETE FROM personas WHERE curp = :curp")
    fun deleteProduct(curp: String)

    @Query("SELECT * FROM personas")
    fun getAllProducts(): LiveData<List<Persona>>

}