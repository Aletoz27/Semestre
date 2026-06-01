package com.example.notaria.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla de notarios que autorizan los actos
// Relación: uno a muchos con RegistroEntity
@Entity(tableName = "notario")
data class NotarioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val numeroNotaria: String   // número oficial de la notaría
)