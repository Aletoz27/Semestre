package com.example.notaria.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

// Tabla intermedia para la relación N:M entre Registro y Cliente
// Un registro puede tener varios comparecientes
// Un cliente puede aparecer en varios registros
@Entity(
    tableName = "registro_cliente",
    primaryKeys = ["registroId", "clienteId"],
    foreignKeys = [
        ForeignKey(
            entity = RegistroEntity::class,
            parentColumns = ["id"],
            childColumns = ["registroId"],
            onDelete = ForeignKey.CASCADE   // si se elimina el registro, se eliminan las referencias
        ),
        ForeignKey(
            entity = ClienteEntity::class,
            parentColumns = ["id"],
            childColumns = ["clienteId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("clienteId")]
)
data class RegistroClienteCrossRef(
    val registroId: Int,
    val clienteId: Int,
    val rol: String = "Compareciente"  // ej: Vendedor, Comprador, Testigo, Poderdante
)