package com.example.listasimple

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.listasimple.ui.theme.ListaSimpleTheme

// 1. Definición del Nodo
class NodoSimple(var dato: Int) {
    var siguiente: NodoSimple? = null
}

// 2. Controlador de la Lista
class ListaSimpleControlador {
    var inicio: NodoSimple? = null

    // Variable que hará que la pantalla se refresque automáticamente
    var textoEstado by mutableStateOf("Vacío")

    fun insertarInicio(valor: Int) {
        val nuevo = NodoSimple(valor)
        nuevo.siguiente = inicio
        inicio = nuevo
        actualizarTexto()
    }

    fun insertarFinal(valor: Int) {
        val nuevo = NodoSimple(valor)
        if (inicio == null) {
            inicio = nuevo
        } else {
            var temp = inicio
            while (temp?.siguiente != null) temp = temp.siguiente
            temp?.siguiente = nuevo
        }
        actualizarTexto()
    }

    // NUEVA FUNCIÓN: Insertar en medio (después de un valor específico o en la mitad)
    // En este caso, lo haremos por posición aproximada (mitad) para simplificar
    fun insertarEnMedio(valor: Int) {
        if (inicio == null || inicio?.siguiente == null) {
            insertarFinal(valor)
            return
        }

        val nuevo = NodoSimple(valor)
        var lento = inicio
        var rapido = inicio

        // Usamos técnica de puntero lento y rápido para hallar la mitad
        while (rapido?.siguiente != null && rapido.siguiente?.siguiente != null) {
            lento = lento?.siguiente
            rapido = rapido.siguiente?.siguiente
        }

        // Insertamos después de 'lento'
        nuevo.siguiente = lento?.siguiente
        lento?.siguiente = nuevo
        
        actualizarTexto()
    }

    fun eliminarUltimo() {
        if (inicio == null) return
        if (inicio?.siguiente == null) {
            inicio = null
        } else {
            var temp = inicio
            while (temp?.siguiente?.siguiente != null) temp = temp.siguiente
            temp?.siguiente = null
        }
        actualizarTexto()
    }

    private fun actualizarTexto() {
        if (inicio == null) {
            textoEstado = "Vacío"
            return
        }
        var res = ""
        var temp = inicio
        while (temp != null) {
            res += "[${temp.dato}]"
            if (temp.siguiente != null) res += " → "
            temp = temp.siguiente
        }
        textoEstado = res
    }
}

// 3. La Actividad Principal
class MainActivity : ComponentActivity() {
    private val controlador = ListaSimpleControlador()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ListaSimpleTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PantallaLista(controlador)
                }
            }
        }
    }
}

// 4. Interfaz de Usuario (UI)
@Composable
fun PantallaLista(controlador: ListaSimpleControlador) {
    var valorInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Estructura de Datos: Lista Simple",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = valorInput,
            onValueChange = { valorInput = it },
            label = { Text("Ingresa un número") },
            modifier = Modifier.fillMaxWidth()
        )

        // Botones de Inserción
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    valorInput.toIntOrNull()?.let {
                        controlador.insertarInicio(it)
                        valorInput = ""
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Inicio", maxLines = 1)
            }

            Button(
                onClick = {
                    valorInput.toIntOrNull()?.let {
                        controlador.insertarEnMedio(it)
                        valorInput = ""
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("En Medio", maxLines = 1)
            }

            Button(
                onClick = {
                    valorInput.toIntOrNull()?.let {
                        controlador.insertarFinal(it)
                        valorInput = ""
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Final", maxLines = 1)
            }
        }

        // Botón Eliminar
        Button(
            onClick = { controlador.eliminarUltimo() },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Eliminar Último")
        }

        Spacer(modifier = Modifier.height(20.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Estado de la Lista:", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = controlador.textoEstado,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
