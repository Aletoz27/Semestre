package com.example

// Importaciones necesarias para Android y Jetpack Compose
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Define el contenido visual usando Jetpack Compose
        setContent {

            MaterialTheme {

                // Superficie principal de la pantalla
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {

                    // Llama a la pantalla principal
                    BusquedaScreen()
                }
            }
        }
    }
}

// Función composable que crea la interfaz de búsqueda
@Composable
fun BusquedaScreen() {

    // Lista de números donde se realizará la búsqueda secuencial
    val lista = remember { intArrayOf(45, 12, 67, 3, 89, 23, 5, 38, 16, 2) }

    // Variable que guarda lo escrito por el usuario
    var textoBusqueda by remember { mutableStateOf("") }

    // Variable que almacena el resultado mostrado en pantalla
    var resultado by remember { mutableStateOf("Resultado: ") }

    // Columna principal para organizar elementos verticalmente
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Búsqueda Secuencial",
            style = MaterialTheme.typography.headlineMedium
        )

        // Muestra la lista completa de números
        Text(text = "Lista: ${lista.joinToString(", ")}")

        // Campo de texto para ingresar el número a buscar
        OutlinedTextField(

            // Valor actual escrito
            value = textoBusqueda,

            // Actualiza el valor cuando el usuario escribe
            onValueChange = { textoBusqueda = it },

            label = { Text("Ingrese el número a buscar") },

            // Configura teclado numérico
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),

            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(

            onClick = {

                // Convierte el texto ingresado a número entero
                val objetivo = textoBusqueda.toIntOrNull()

                // Verifica que el dato sea válido
                if (objetivo != null) {

                    // Guarda la posición encontrada (-1 significa no encontrado)
                    var encontradoAt = -1

                    // Recorre toda la lista numero
                    for (i in lista.indices) {

                        // Compara los numeros
                        if (lista[i] == objetivo) {

                            // Guarda el índice donde se encontró
                            encontradoAt = i

                            break
                        }
                    }

                    // Muestra el resultado de la búsqueda
                    resultado = if (encontradoAt != -1) {

                        "Elemento $objetivo encontrado en el índice $encontradoAt"

                    } else {

                        // Si no se encontró
                        "Elemento $objetivo no encontrado"
                    }

                } else {

                    // Mensaje de error si el usuario no escribió un número válido
                    resultado = "Por favor, ingrese un número válido"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Buscar")
        }

        // Tarjeta para mostrar el resultado
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {

            // Texto que muestra el resultado final
            Text(
                text = resultado,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}