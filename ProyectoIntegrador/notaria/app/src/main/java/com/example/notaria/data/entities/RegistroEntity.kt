package com.example.notaria.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Tabla principal de registros notariales
// Relaciones:
//   - N:1 con TipoActoEntity  (un registro tiene un tipo de acto)
//   - N:1 con NotarioEntity   (un registro es autorizado por un notario)
//   - N:M con ClienteEntity   (un registro puede tener varios comparecientes)
@Entity(
    tableName = "registro",
    foreignKeys = [
        ForeignKey(
            entity = TipoActoEntity::class,
            parentColumns = ["id"],
            childColumns = ["tipoActoId"],
            onDelete = ForeignKey.RESTRICT   // no eliminar tipo si tiene registros
        ),
        ForeignKey(
            entity = NotarioEntity::class,
            parentColumns = ["id"],
            childColumns = ["notarioId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("tipoActoId"),
        Index("notarioId")
    ]
)
data class RegistroEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val numero: Int = 0,        // número autoincremental del libro
    val folios: String = "",
    val esc: String = "",
    val vol: String = "",
    val fecha: String = "",
    val observacion: String = "",
    val tipoActoId: Int,        // FK -> TipoActoEntity
    val notarioId: Int,         // FK -> NotarioEntity
    val fechaRegistro: Long = System.currentTimeMillis()
)