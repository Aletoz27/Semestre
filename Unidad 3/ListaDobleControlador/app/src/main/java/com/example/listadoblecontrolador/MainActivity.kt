package com.example.listadoblecontrolador

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

//Lista Doblemente Ligada combinada con la Cola

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Llamamos a nuestra pantalla principal
            MiPantallaDeListas()
        }
    }
}

@Composable
fun MiPantallaDeListas() {
    // Instanciamos nuestra clase controladora de Estructuras.kt
    val miControlador = remember { ListaDobleControlador() }

    // Variables para guardar lo que se escribe y lo que se muestra
    var numeroIngresado by remember { mutableStateOf("") }
    var textoPantalla by remember { mutableStateOf("Vacío") }
    var mensajeAccion by remember { mutableStateOf("Esperando...") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Listas Dobles y Colas")
        Spacer(modifier = Modifier.height(16.dp))

        // TextField normal, sin estilos raros
        TextField(
            value = numeroIngresado,
            onValueChange = { numeroIngresado = it },
            label = { Text("Escribe un número") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Botones de la Lista Doblemente Ligada
        Text("Operaciones Lista Doble")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (numeroIngresado.isNotEmpty()) {
                    miControlador.insertarInicio(numeroIngresado.toInt())
                    textoPantalla = miControlador.obtenerTextoParaPantalla()
                    mensajeAccion = "Insertado al inicio"
                    numeroIngresado = ""
                }
            }) { Text("Inicio") }

            Button(onClick = {
                if (numeroIngresado.isNotEmpty()) {
                    miControlador.insertarEnmedio(numeroIngresado.toInt())
                    textoPantalla = miControlador.obtenerTextoParaPantalla()
                    mensajeAccion = "Insertado en medio"
                    numeroIngresado = ""
                }
            }) { Text("Enmedio") }

            Button(onClick = {
                if (numeroIngresado.isNotEmpty()) {
                    miControlador.insertarFinal(numeroIngresado.toInt())
                    textoPantalla = miControlador.obtenerTextoParaPantalla()
                    mensajeAccion = "Insertado al final"
                    numeroIngresado = ""
                }
            }) { Text("Final") }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botones de la Cola
        Text("Operaciones de Cola")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (numeroIngresado.isNotEmpty()) {
                    miControlador.agregarCola(numeroIngresado.toInt())
                    textoPantalla = miControlador.obtenerTextoParaPantalla()
                    mensajeAccion = "Agregado a la cola"
                    numeroIngresado = ""
                }
            }) { Text("Agregar a Cola") }

            Button(onClick = {
                mensajeAccion = miControlador.eliminarUltimo()
                textoPantalla = miControlador.obtenerTextoParaPantalla()
            }) { Text("Eliminar Último") }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Resultado visual
        Text("Estado de la memoria:")
        Text(textoPantalla, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))
        Text(mensajeAccion)
    }
}
