package com.example.notaria.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.notaria.data.dao.ClienteDao
import com.example.notaria.data.dao.NotarioDao
import com.example.notaria.data.dao.RegistroDao
import com.example.notaria.data.dao.TipoActoDao
import com.example.notaria.data.entities.ClienteEntity
import com.example.notaria.data.entities.NotarioEntity
import com.example.notaria.data.entities.RegistroClienteCrossRef
import com.example.notaria.data.entities.RegistroEntity
import com.example.notaria.data.entities.TipoActoEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Base de datos principal de la aplicación
// Incluye todas las entidades y sus relaciones
@Database(
    entities = [
        TipoActoEntity::class,
        NotarioEntity::class,
        ClienteEntity::class,
        RegistroEntity::class,
        RegistroClienteCrossRef::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NotariaDatabase : RoomDatabase() {

    abstract fun tipoActoDao(): TipoActoDao
    abstract fun notarioDao(): NotarioDao
    abstract fun clienteDao(): ClienteDao
    abstract fun registroDao(): RegistroDao

    companion object {
        @Volatile
        private var INSTANCE: NotariaDatabase? = null

        fun getDatabase(context: Context): NotariaDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    NotariaDatabase::class.java,
                    "notaria_db"
                )
                    .addCallback(object : Callback() {
                        // Pobla el catálogo de tipos de acto al crear la BD por primera vez
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.let { database ->
                                    val tiposIniciales = listOf(
                                        "Autorización",
                                        "Poder Especial",
                                        "Poder General para Pleitos y Cobranzas",
                                        "Poder General para Actos de Administración",
                                        "Poder General para Actos de Dominio",
                                        "Información Ad Perpetuam",
                                        "Cesión Onerosa de Derechos",
                                        "Constitutiva",
                                        "Fe de Hechos",
                                        "Compraventa",
                                        "Donación",
                                        "Testamento",
                                        "Otro"
                                    )
                                    tiposIniciales.forEach { nombre ->
                                        database.tipoActoDao().insert(TipoActoEntity(nombre = nombre))
                                    }
                                }
                            }
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}