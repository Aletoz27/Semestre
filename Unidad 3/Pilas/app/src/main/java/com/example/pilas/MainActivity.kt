package com.example.pilas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// --- Paleta de Colores ---
val PurplePrimary = Color(0xFF6200EE)
val PurpleLight = Color(0xFFF3E5F5)
val SuccessGreen = Color(0xFF4CAF50)
val ErrorRed = Color(0xFFD32F2F)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF5F5F5) // Fondo gris muy claro
                ) {
                    ValidadorPilasScreen()
                }
            }
        }
    }
}

@Composable
fun ValidadorPilasScreen() {
    var expresion by remember { mutableStateOf("") }
    val esValida = remember(expresion) { validarEstructura(expresion) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Validador de Paréntesis",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = PurplePrimary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = expresion,
                    onValueChange = { expresion = it },
                    label = { Text("Ingresa tu expresión") },
                    placeholder = { Text("Ej: ([{}])") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurplePrimary,
                        focusedLabelColor = PurplePrimary
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Indicador de si es estructura correcta o incorrecta
                if (expresion.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (esValida) SuccessGreen.copy(alpha = 0.1f) else ErrorRed.copy(alpha = 0.1f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (esValida) "✓ Estructura Correcta" else "✗ Estructura Inválida",
                            color = if (esValida) SuccessGreen else ErrorRed,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                } else {
                    Text(
                        text = "Escribe algo para validar",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Botón para limpiar
        TextButton(onClick = { expresion = "" }) {
            Text("Limpiar entrada", color = PurplePrimary)
        }
    }
}

/**
 * Lógica principal usando una Pila (Stack)
 */
fun validarEstructura(texto: String): Boolean {
    if (texto.isEmpty()) return false

    val pila = mutableListOf<Char>()

    // Mapa de parejas
    val parejas = mapOf(')' to '(', ']' to '[', '}' to '{')

    for (caracter in texto) {
        // Si es un símbolo de apertura, lo metemos a la pila
        if (caracter == '(' || caracter == '[' || caracter == '{') {
            pila.add(caracter)
        }
        // Si es un símbolo de cierre
        else if (parejas.containsKey(caracter)) {
            // Si la pila está vacía o el último que abrimos no coincide con este cierre
            if (pila.isEmpty() || pila.removeAt(pila.size - 1) != parejas[caracter]) {
                return false
            }
        }
    }

    // La pila debe estar vacía para ser válida
    return pila.isEmpty()
}