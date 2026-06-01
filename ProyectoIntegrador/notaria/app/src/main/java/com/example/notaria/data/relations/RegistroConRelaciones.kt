package com.example.notaria.data.relations

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import com.example.notaria.data.entities.ClienteEntity
import com.example.notaria.data.entities.NotarioEntity
import com.example.notaria.data.entities.RegistroClienteCrossRef
import com.example.notaria.data.entities.RegistroEntity
import com.example.notaria.data.entities.TipoActoEntity

// Clase que representa un registro con todas sus relaciones resueltas
// Room la llena automáticamente con las consultas JOIN
data class RegistroConRelaciones(
    @Embedded
    val registro: RegistroEntity,

    // Relación N:1 — tipo de acto del registro
    @Relation(
        parentColumn = "tipoActoId",
        entityColumn = "id"
    )
    val tipoActo: TipoActoEntity,

    // Relación N:1 — notario que autoriza
    @Relation(
        parentColumn = "notarioId",
        entityColumn = "id"
    )
    val notario: NotarioEntity,

    // Relación N:M — comparecientes via tabla intermedia
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = RegistroClienteCrossRef::class,
            parentColumn = "registroId",
            entityColumn = "clienteId"
        )
    )
    val clientes: List<ClienteEntity>
)