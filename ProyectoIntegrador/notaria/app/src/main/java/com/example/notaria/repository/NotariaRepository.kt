package com.example.notaria.repository

import com.example.notaria.data.NotariaDatabase
import com.example.notaria.data.entities.ClienteEntity
import com.example.notaria.data.entities.NotarioEntity
import com.example.notaria.data.entities.RegistroClienteCrossRef
import com.example.notaria.data.entities.RegistroEntity
import com.example.notaria.data.entities.TipoActoEntity
import com.example.notaria.data.relations.RegistroConRelaciones
import kotlinx.coroutines.flow.Flow

// Repositorio central que coordina el acceso a todos los DAOs
// El ViewModel solo interactúa con este repositorio
class NotariaRepository(private val db: NotariaDatabase) {

    // ── Tipos de Acto ────────────────────────────────────────────────────────
    fun getTiposActo(): Flow<List<TipoActoEntity>> = db.tipoActoDao().getAll()

    // ── Notarios ─────────────────────────────────────────────────────────────
    fun getNotarios(): Flow<List<NotarioEntity>> = db.notarioDao().getAll()

    suspend fun insertNotario(notario: NotarioEntity): Long =
        db.notarioDao().insert(notario)

    // ── Clientes ─────────────────────────────────────────────────────────────
    fun getClientes(): Flow<List<ClienteEntity>> = db.clienteDao().getAll()

    fun buscarClientes(query: String): Flow<List<ClienteEntity>> =
        db.clienteDao().buscar(query)

    suspend fun insertCliente(cliente: ClienteEntity): Long =
        db.clienteDao().insert(cliente)

    // ── Registros ────────────────────────────────────────────────────────────
    fun getRegistros(): Flow<List<RegistroConRelaciones>> =
        db.registroDao().getAllConRelaciones()

    suspend fun getSiguienteNumero(): Int =
        db.registroDao().getMaxNumero() + 1

    // Guarda un registro completo con sus comparecientes en una transacción
    // 1. Inserta o reutiliza cada cliente
    // 2. Inserta el registro
    // 3. Vincula clientes con el registro en la tabla intermedia
    suspend fun insertRegistroCompleto(
        registro: RegistroEntity,
        clientes: List<Pair<ClienteEntity, String>> // Pair<cliente, rol>
    ) {
        // Inserta el registro y obtiene su ID generado
        val registroId = db.registroDao().insert(registro).toInt()

        // Para cada cliente, inserta o reutiliza y vincula
        clientes.forEach { (cliente, rol) ->
            val clienteId = db.clienteDao().insert(cliente).toInt()
            db.registroDao().insertCrossRef(
                RegistroClienteCrossRef(
                    registroId = registroId,
                    clienteId = clienteId,
                    rol = rol
                )
            )
        }
    }

    // Elimina un registro (las referencias N:M se eliminan por CASCADE)
    suspend fun deleteRegistro(registro: RegistroEntity) =
        db.registroDao().delete(registro)
}