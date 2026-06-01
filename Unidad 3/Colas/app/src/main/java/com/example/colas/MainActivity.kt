package com.example.colas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.colas.ui.theme.ColasTheme

// 1. Clase del Nodo para la Cola
class NodoCola(var dato: Int) {
    var siguiente: NodoCola? = null
}

// 2. Clase controladora de la Cola
class ColaControlador {
    private var frente: NodoCola? = null // El primero de la fila
    private var final: NodoCola? = null  // El último de la fila

    // --- OPERACIONES BÁSICAS DE COLAS ---

    // Encolar (Enqueue): Siempre se agrega al final
    fun agregarCola(valor: Int) {
        val nuevo = NodoCola(valor)
        if (final == null) {
            frente = nuevo
            final = nuevo
        } else {
            final?.siguiente = nuevo
            final = nuevo
        }
    }

    // Desencolar (Dequeue): Siempre se elimina el primero (frente)
    fun eliminarUltimo(): String {
        if (frente == null) return "La cola está vacía"

        val valorEliminado = frente?.dato
        frente = frente?.siguiente

        if (frente == null) {
            final = null
        }

        return "Se atendió (eliminó) el: $valorEliminado"
    }

    // --- MÉTODOS COMPLEMENTARIOS ---

    fun insertarInicio(valor: Int) = agregarCola(valor)
    fun insertarFinal(valor: Int) = agregarCola(valor)
    fun insertarEnmedio(valor: Int) = agregarCola(valor)

    // --- MÉTODO DE IMPRESIÓN ---

    fun obtenerTextoParaPantalla(): String {
        if (frente == null) return "Cola vacía"
        var temporal = frente
        var resultado = "FRENTE -> "
        while (temporal != null) {
            resultado += "[${temporal.dato}] "
            temporal = temporal.siguiente
        }
        resultado += "<- FINAL"
        return resultado
    }
}

class MainActivity : ComponentActivity() {
    private val controlador = ColaControlador()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ColasTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PantallaColas(controlador)
                }
            }
        }
    }
}

@Composable
fun PantallaColas(controlador: ColaControlador) {
    var textoPantalla by remember { mutableStateOf(controlador.obtenerTextoParaPantalla()) }
    var mensaje by remember { mutableStateOf("") }
    var valorInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Control de Colas", style = MaterialTheme.typography.headlineMedium)
        
        Spacer(modifier = Modifier.height(20.dp))

        TextField(
            value = valorInput,
            onValueChange = { valorInput = it },
            label = { Text("Ingresa un número") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .padding(vertical = 16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = {
                val valor = valorInput.toIntOrNull()
                if (valor != null) {
                    controlador.agregarCola(valor)
                    textoPantalla = controlador.obtenerTextoParaPantalla()
                    mensaje = "Agregado: $valor"
                    valorInput = ""
                } else {
                    mensaje = "Por favor ingresa un número válido"
                }
            }) {
                Text("Agregar")
            }

            Button(onClick = {
                mensaje = controlador.eliminarUltimo()
                textoPantalla = controlador.obtenerTextoParaPantalla()
            }) {
                Text("Eliminar")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Estado de la Cola:", style = MaterialTheme.typography.titleMedium)
                Text(text = textoPantalla, style = MaterialTheme.typography.bodyLarge)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        
        if (mensaje.isNotEmpty()) {
            Text(text = mensaje, color = MaterialTheme.colorScheme.primary)
        }
    }
}
