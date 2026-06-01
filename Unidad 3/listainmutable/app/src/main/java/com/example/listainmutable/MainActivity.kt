package com.example.listainmutable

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.listainmutable.ui.theme.ListainmutableTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ListainmutableTheme() {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ListaInmutableUI(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// ─── Lista inmutable base — no se puede modificar en runtime ─────────────────
val listaBase: List<String> = listOf("Manzana", "Banana", "Cereza", "Durazno", "Uva")

// Operaciones que devuelven NUEVAS listas (la original nunca cambia)
fun agregarElemento(lista: List<String>, elemento: String): List<String> =
    lista + elemento                         // + crea una nueva lista

fun eliminarElemento(lista: List<String>, elemento: String): List<String> =
    lista.filter { it != elemento }          // filter devuelve una nueva lista

fun buscarElemento(lista: List<String>, query: String): List<String> =
    lista.filter { it.contains(query, ignoreCase = true) }

@Composable
fun ListaInmutableUI(modifier: Modifier = Modifier) {

    // 'lista' es el estado reactivo; cada operación reemplaza la lista completa
    var lista by remember { mutableStateOf(listaBase) }
    var inputAgregar by remember { mutableStateOf("") }
    var inputBuscar  by remember { mutableStateOf("") }
    var inputEliminar by remember { mutableStateOf("") }

    val listaVisible = if (inputBuscar.isNotEmpty())
        buscarElemento(lista, inputBuscar) else lista

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Lista Inmutable", style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold)

        Text(
            text = "La lista original nunca se modifica. Cada operación genera una nueva lista.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider()

        // ── Agregar ───────────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputAgregar,
                onValueChange = { inputAgregar = it },
                label = { Text("Nuevo elemento") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Button(
                onClick = {
                    if (inputAgregar.isNotBlank()) {
                        lista = agregarElemento(lista, inputAgregar.trim())
                        inputAgregar = ""
                    }
                }
            ) { Text("Agregar") }
        }

        // ── Eliminar ──────────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputEliminar,
                onValueChange = { inputEliminar = it },
                label = { Text("Elemento a eliminar") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Button(
                onClick = {
                    if (inputEliminar.isNotBlank()) {
                        lista = eliminarElemento(lista, inputEliminar.trim())
                        inputEliminar = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) { Text("Eliminar") }
        }

        // ── Buscar ────────────────────────────────────────────────────────
        OutlinedTextField(
            value = inputBuscar,
            onValueChange = { inputBuscar = it },
            label = { Text("Buscar elemento") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // ── Botón reset ───────────────────────────────────────────────────
        OutlinedButton(
            onClick = { lista = listaBase; inputBuscar = "" },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Restaurar lista original") }

        HorizontalDivider()

        // ── Lista ─────────────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Elementos", fontWeight = FontWeight.SemiBold)
            Text(
                text = "${listaVisible.size} / ${lista.size}",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodySmall
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(listaVisible) { elemento ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = elemento)
                        Text(
                            text = "#${lista.indexOf(elemento) + 1}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            if (listaVisible.isEmpty()) {
                item {
                    Text(
                        text = if (inputBuscar.isNotEmpty()) "Sin resultados para \"$inputBuscar\""
                        else "La lista está vacía",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}