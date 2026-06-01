package com.example.listamutable

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.listamutable.ui.theme.ListamutableTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ListamutableTheme() {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ListaMutableUI(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun ListaMutableUI(modifier: Modifier = Modifier) {

    // mutableStateListOf → Compose detecta add/remove/set sin reasignar la lista
    val lista = remember {
        mutableStateListOf("Kotlin", "Jetpack Compose", "Android Studio", "Room", "Retrofit")
    }

    var inputAgregar   by remember { mutableStateOf("") }
    var inputBuscar    by remember { mutableStateOf("") }
    var itemAEditar    by remember { mutableStateOf<String?>(null) }
    var inputEditar    by remember { mutableStateOf("") }
    val snackbarHost   = remember { SnackbarHostState() }
    var snackMsg       by remember { mutableStateOf("") }

    LaunchedEffect(snackMsg) {
        if (snackMsg.isNotEmpty()) {
            snackbarHost.showSnackbar(snackMsg)
            snackMsg = ""
        }
    }

    val listaVisible = if (inputBuscar.isNotEmpty())
        lista.filter { it.contains(inputBuscar, ignoreCase = true) } else lista.toList()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* scroll to top si quieres */ }) {
                Text("${lista.size}", fontWeight = FontWeight.Bold)
            }
        }
    ) { scaffoldPadding ->

        Column(
            modifier = modifier
                .padding(scaffoldPadding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Lista Mutable", style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold)

            Text(
                text = "La lista se modifica directamente: add, remove y set operan sobre el mismo objeto.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            // ── Agregar ───────────────────────────────────────────────────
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
                        val nuevo = inputAgregar.trim()
                        if (nuevo.isNotBlank()) {
                            lista.add(nuevo)           // modifica la misma lista
                            inputAgregar = ""
                            snackMsg = "\"$nuevo\" agregado"
                        }
                    }
                ) { Text("Agregar") }
            }

            // ── Buscar ────────────────────────────────────────────────────
            OutlinedTextField(
                value = inputBuscar,
                onValueChange = { inputBuscar = it },
                label = { Text("Buscar") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // ── Botón limpiar todo ────────────────────────────────────────
            OutlinedButton(
                onClick = { lista.clear(); snackMsg = "Lista limpiada" },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) { Text("Limpiar lista") }

            HorizontalDivider()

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

            // ── Lista ─────────────────────────────────────────────────────
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(listaVisible) { elemento ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = elemento,
                                modifier = Modifier.weight(1f)
                            )
                            // Editar
                            IconButton(onClick = {
                                itemAEditar = elemento
                                inputEditar = elemento
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Editar",
                                    tint = MaterialTheme.colorScheme.primary)
                            }
                            // Eliminar
                            IconButton(onClick = {
                                lista.remove(elemento)   // remove directo sobre la lista
                                snackMsg = "\"$elemento\" eliminado"
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar",
                                    tint = MaterialTheme.colorScheme.error)
                            }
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

    // ── Diálogo de edición ────────────────────────────────────────────────────
    itemAEditar?.let { original ->
        Dialog(onDismissRequest = { itemAEditar = null }) {
            Card(shape = MaterialTheme.shapes.large) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Editar elemento", fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = inputEditar,
                        onValueChange = { inputEditar = it },
                        label = { Text("Nuevo valor") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = { itemAEditar = null }) { Text("Cancelar") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {
                            val idx = lista.indexOf(original)
                            if (idx != -1 && inputEditar.isNotBlank()) {
                                lista[idx] = inputEditar.trim()  // set directo por índice
                                snackMsg = "Elemento actualizado"
                            }
                            itemAEditar = null
                        }) { Text("Guardar") }
                    }
                }
            }
        }
    }
}