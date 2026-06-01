package com.example.calculadora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculadora.ui.theme.CalculadoraTheme
import com.example.calculadora.unidad1.Calculadora

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Permite que la interfaz use toda la pantalla
        enableEdgeToEdge()
        setContent {
            CalculadoraTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    // Llamamos a nuestra interfaz principal
                    CalculadoraUI(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CalculadoraUI(modifier: Modifier = Modifier) {

    // Creamos una instancia de la clase Calculadora
    val calculadora = Calculadora()

    // Variables de estado para guardar lo que escribe el usuario
    var numero1 by remember { mutableStateOf("") }
    var numero2 by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }

    // Organiza los elementos en forma vertical
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // Título de la aplicación
        MiTexto1("Calculadora Unidad 1")

        Spacer(modifier = Modifier.height(16.dp))

        // Campo de texto para el primer número
        OutlinedTextField(
            value = numero1,
            onValueChange = { numero1 = it },
            label = { Text("Número 1") }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Campo de texto para el segundo número
        OutlinedTextField(
            value = numero2,
            onValueChange = { numero2 = it },
            label = { Text("Número 2") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Fila horizontal para los botones
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            // Botón de suma
            Button(onClick = {
                resultado = calculadora.sum(
                    numero1.toDouble(),
                    numero2.toDouble()
                ).toString()
            }) { Text("+") }

            // Botón de resta
            Button(onClick = {
                resultado = calculadora.restar(
                    numero1.toDouble(),
                    numero2.toDouble()
                ).toString()
            }) { Text("-") }

            // Botón de multiplicación
            Button(onClick = {
                resultado = calculadora.multiplicar(
                    numero1.toDouble(),
                    numero2.toDouble()
                ).toString()
            }) { Text("×") }

            // Botón de división
            Button(onClick = {
                resultado = calculadora.divide(
                    numero1.toDouble(),
                    numero2.toDouble()
                ).toString()
            }) { Text("÷") }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Muestra el resultado en pantalla
        MiTexto2("Resultado: $resultado")
    }
}

// Función composable personalizada para el título
@Composable
fun MiTexto1(texto: String) {
    Text(
        text = texto,
        fontSize = 24.sp
    )
}

// Función composable personalizada para mostrar el resultado
@Composable
fun MiTexto2(texto: String) {
    Text(
        text = texto,
        fontSize = 20.sp
    )
}