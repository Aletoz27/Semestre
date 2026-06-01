package com.example.classpersona

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.classpersona.persona.Persona
import com.example.classpersona.ui.theme.ClassPersonaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClassPersonaTheme {
                PersonaApp()
            }
        }
    }
}

// ─── Estado global de la lista ───────────────────────────────────────────────

val personaList = mutableListOf<Persona>()

fun addPersona(nom: String, curp: String, edad: Int) {
    val newPersona = Persona(nom, curp, edad)
    personaList.add(newPersona)
}

fun delPersona(curp: String) {
    personaList.removeIf { it.curp == curp }
}

fun modificarPersona(curp: String, newNombre: String, newEdad: Int) {
    val persona = personaList.find { it.curp == curp }
    persona?.let {
        it.nombre = newNombre
        it.edad = newEdad
    }
}

fun verPersona() {
    for (persona in personaList) {
        println("Nombre: ${persona.nombre}, CURP: ${persona.curp}, Edad: ${persona.edad}")
    }
}

// ─── UI Principal ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonaApp() {
    // Estado reactivo para refrescar la lista en pantalla
    var personas by remember { mutableStateOf(personaList.toList()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var personaAEditar by remember { mutableStateOf<Persona?>(null) }
    var snackbarMessage by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    // Mostrar snackbar cuando hay mensaje
    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage.isNotEmpty()) {
            snackbarHostState.showSnackbar(snackbarMessage)
            snackbarMessage = ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Gestión de Personas",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Text(text = "+", fontSize = 24.sp, color = Color.White)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            if (personas.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay personas registradas.\nPresiona + para agregar.",
                        color = Color.Gray,
                        fontSize = 16.sp,
                        lineHeight = 24.sp
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(personas) { persona ->
                        PersonaCard(
                            persona = persona,
                            onEliminar = {
                                delPersona(persona.curp)
                                personas = personaList.toList()
                                snackbarMessage = "Persona eliminada"
                                verPersona()
                            },
                            onEditar = {
                                personaAEditar = persona
                            }
                        )
                    }
                }
            }
        }

        // Diálogo para AGREGAR
        if (showAddDialog) {
            PersonaDialog(
                titulo = "Nueva Persona",
                onDismiss = { showAddDialog = false },
                onConfirmar = { nombre, curp, edad ->
                    if (personaList.any { it.curp == curp }) {
                        snackbarMessage = "Ya existe una persona con esa CURP"
                    } else {
                        addPersona(nombre, curp, edad)
                        personas = personaList.toList()
                        snackbarMessage = "Persona agregada correctamente"
                        verPersona()
                    }
                    showAddDialog = false
                }
            )
        }

        // Diálogo para EDITAR
        personaAEditar?.let { p ->
            PersonaDialog(
                titulo = "Modificar Persona",
                nombreInicial = p.nombre,
                curpInicial = p.curp,
                edadInicial = p.edad.toString(),
                curpEditable = false,
                onDismiss = { personaAEditar = null },
                onConfirmar = { nombre, _, edad ->
                    modificarPersona(p.curp, nombre, edad)
                    personas = personaList.toList()
                    snackbarMessage = "Persona modificada"
                    verPersona()
                    personaAEditar = null
                }
            )
        }
    }
}

// ─── Tarjeta de cada Persona ──────────────────────────────────────────────────

@Composable
fun PersonaCard(
    persona: Persona,
    onEliminar: () -> Unit,
    onEditar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ícono con inicial del nombre
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = persona.nombre.first().uppercaseChar().toString(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = persona.nombre, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text(text = "CURP: ${persona.curp}", fontSize = 12.sp, color = Color.Gray)
                Text(text = "Edad: ${persona.edad} años", fontSize = 13.sp)
            }

            IconButton(onClick = onEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
            }
        }
    }
}

// ─── Diálogo reutilizable (Agregar / Editar) ──────────────────────────────────

@Composable
fun PersonaDialog(
    titulo: String,
    nombreInicial: String = "",
    curpInicial: String = "",
    edadInicial: String = "",
    curpEditable: Boolean = true,
    onDismiss: () -> Unit,
    onConfirmar: (nombre: String, curp: String, edad: Int) -> Unit
) {
    var nombre by remember { mutableStateOf(nombreInicial) }
    var curp by remember { mutableStateOf(curpInicial) }
    var edad by remember { mutableStateOf(edadInicial) }
    var errorMsg by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = titulo, fontWeight = FontWeight.Bold, fontSize = 18.sp)

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = curp,
                    onValueChange = { if (curpEditable) curp = it.uppercase() },
                    label = { Text("CURP") },
                    singleLine = true,
                    enabled = curpEditable,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = edad,
                    onValueChange = { edad = it },
                    label = { Text("Edad") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMsg.isNotEmpty()) {
                    Text(text = errorMsg, color = Color.Red, fontSize = 12.sp)
                }

                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        val edadInt = edad.toIntOrNull()
                        when {
                            nombre.isBlank() -> errorMsg = "El nombre no puede estar vacío"
                            curp.isBlank() -> errorMsg = "La CURP no puede estar vacía"
                            edadInt == null || edadInt <= 0 -> errorMsg = "Ingresa una edad válida"
                            else -> onConfirmar(nombre.trim(), curp.trim(), edadInt)
                        }
                    }) {
                        Text("Guardar")
                    }
                }
            }
        }
    }
}