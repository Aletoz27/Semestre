package com.example.factorial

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
import com.example.factorial.ui.theme.FactorialTheme
import java.math.BigInteger
import kotlin.time.Duration
import kotlin.time.measureTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FactorialTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    FactorialUI(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

fun factorial(num: Long): BigInteger {
    if (num <= 1) return BigInteger.ONE
    return factorial(num - 1).multiply(BigInteger.valueOf(num))
}

fun tiempoDeEjecucion(bloque: () -> Unit): Duration = measureTime { bloque() }

@Composable
fun FactorialUI(modifier: Modifier = Modifier) {
    var input by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Factorial", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Ingresa un número") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        val num = input.toLongOrNull()
        when {
            num != null && num >= 1 -> {
                val resultado = factorial(num)
                val tiempo = tiempoDeEjecucion { factorial(num) }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Factorial de $num:")
                        Text(text = "$resultado", style = MaterialTheme.typography.bodySmall)
                        Text(text = "Tiempo: $tiempo")
                    }
                }
            }
            input.isNotEmpty() ->
                Text(text = "Ingresa un número válido mayor o igual a 1",
                    color = MaterialTheme.colorScheme.error)
        }
    }
}