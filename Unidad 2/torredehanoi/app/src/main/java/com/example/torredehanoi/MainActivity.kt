package com.example.torredehanoi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.torredehanoi.ui.theme.TorredehanoiTheme
import kotlin.time.Duration
import kotlin.time.measureTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TorredehanoiTheme() {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    HanoiUI(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

fun torreDeHanoi(
    n: Int,
    origen: String,
    destino: String,
    auxiliar: String,
    pasos: MutableList<String>
) {
    if (n == 1) {
        pasos.add("Mover disco 1 de $origen a $destino")
        return
    }
    torreDeHanoi(n - 1, origen, auxiliar, destino, pasos)
    pasos.add("Mover disco $n de $origen a $destino")
    torreDeHanoi(n - 1, auxiliar, destino, origen, pasos)
}

fun tiempoDeEjecucion(bloque: () -> Unit): Duration = measureTime { bloque() }

@Composable
fun HanoiUI(modifier: Modifier = Modifier) {
    var input by remember { mutableStateOf("") }
    val pasos = remember { mutableStateListOf<String>() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Torre de Hanoi", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = input,
            onValueChange = { nuevoValor ->
                input = nuevoValor
                val n = nuevoValor.toIntOrNull()
                pasos.clear()
                if (n != null && n >= 1)
                    torreDeHanoi(n, "A", "C", "B", pasos)
            },
            label = { Text("Número de discos") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        val n = input.toIntOrNull()
        when {
            n != null && n >= 1 -> {
                val tiempo = tiempoDeEjecucion {
                    torreDeHanoi(n, "A", "C", "B", mutableListOf())
                }
                Text(text = "${pasos.size} movimientos  •  Tiempo: $tiempo")

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(pasos.toList()) { paso ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = paso,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
            input.isNotEmpty() ->
                Text(text = "Ingresa un número válido mayor o igual a 1",
                    color = MaterialTheme.colorScheme.error)
        }
    }
}