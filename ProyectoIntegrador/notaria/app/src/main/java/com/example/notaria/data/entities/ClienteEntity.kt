package com.example.notaria.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla de clientes/comparecientes
// Relación: muchos a muchos con RegistroEntity via RegistroClienteCrossRef
@Entity(tableName = "cliente")
data class ClienteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val rfc: String = "",
    val curp: String = "",
    val direccion: String = ""
)