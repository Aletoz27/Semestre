package com.example.busqueda_binaria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BinarySearchScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun BinarySearchScreen(modifier: Modifier = Modifier) {
    var text by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("El resultado aparecerá aquí") }
    val lista = remember { intArrayOf(2, 5, 8, 12, 16, 23, 38, 45, 67, 89) }

    Column(
        modifier = modifier
            .padding(16.dp)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Búsqueda Binaria",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Lista ordenada: ${lista.joinToString(", ")}",
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Número a buscar") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val objetivo = text.toIntOrNull()
                if (objetivo != null) {
                    var inicio = 0
                    var fin = lista.size - 1
                    var index = -1
                    while (inicio <= fin) {
                        val medio = (inicio + fin) / 2
                        when {
                            lista[medio] == objetivo -> {
                                index = medio
                                break
                            }
                            lista[medio] < objetivo -> inicio = medio + 1
                            else -> fin = medio - 1
                        }
                    }
                    result = if (index != -1) {
                        "Elemento $objetivo encontrado en el índice $index"
                    } else {
                        "Elemento $objetivo no encontrado"
                    }
                } else {
                    result = "Ingrese un número válido"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Buscar")
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.  cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Text(
                text = result,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
