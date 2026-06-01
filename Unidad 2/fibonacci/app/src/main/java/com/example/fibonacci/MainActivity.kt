package com.example.fibonacci

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.fibonacci.ui.theme.FibonacciTheme
import kotlin.time.Duration
import kotlin.time.measureTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FibonacciTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    FibonacciUI(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

fun fibo(num: Long): Long {
    if (num <= 1) return num
    return fibo(num - 1) + fibo(num - 2)
}

tailrec fun fiboTail(n: Long, a: Long = 0, b: Long = 1): Long {
    if (n == 0L) return a
    if (n == 1L) return b
    return fiboTail(n - 1, b, a + b)
}

fun tiempoDeEjecucion(bloque: () -> Unit): Duration = measureTime { bloque() }

@Composable
fun FibonacciUI(modifier: Modifier = Modifier) {
    var inputSimple by remember { mutableStateOf("") }
    var inputTail   by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Fibonacci", style = MaterialTheme.typography.headlineMedium)

        // ── Simple ────────────────────────────────────────────────────────
        Text(text = "Simple (recursivo)", style = MaterialTheme.typography.titleSmall)

        OutlinedTextField(
            value = inputSimple,
            onValueChange = { inputSimple = it },
            label = { Text("Ingresa un número") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        val numSimple = inputSimple.toLongOrNull()
        when {
            numSimple != null && numSimple >= 0 -> {
                val resultado = fibo(numSimple)
                val tiempo = tiempoDeEjecucion { fibo(numSimple) }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "fibo($numSimple) = $resultado")
                        Text(text = "Tiempo: $tiempo")
                    }
                }
            }
            inputSimple.isNotEmpty() ->
                Text(text = "Ingresa un número ≥ 0", color = MaterialTheme.colorScheme.error)
        }

        HorizontalDivider()

        // ── Tailrec ───────────────────────────────────────────────────────
        Text(text = "Tailrec (optimizado)", style = MaterialTheme.typography.titleSmall)

        OutlinedTextField(
            value = inputTail,
            onValueChange = { inputTail = it },
            label = { Text("Ingresa un número") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        val numTail = inputTail.toLongOrNull()
        when {
            numTail != null && numTail >= 0 -> {
                val resultado = fiboTail(numTail)
                val tiempo = tiempoDeEjecucion { fiboTail(numTail) }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "fiboTail($numTail) = $resultado")
                        Text(text = "Tiempo: $tiempo")
                    }
                }
            }
            inputTail.isNotEmpty() ->
                Text(text = "Ingresa un número ≥ 0", color = MaterialTheme.colorScheme.error)
        }
    }
}