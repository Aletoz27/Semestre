package com.example.notaria.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla catálogo de tipos de acto notarial
// Relación: uno a muchos con RegistroEntity
@Entity(tableName = "tipo_acto")
data class TipoActoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String      // ej: "Poder Especial", "Constitutiva"
)