package com.example.notaria.ui.theme.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notaria.data.entities.ClienteEntity
import com.example.notaria.viewmodel.TramiteViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevoTramiteScreen(
    viewModel: TramiteViewModel,
    onGuardar: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope   = rememberCoroutineScope()

    // Catálogos de la BD
    val tiposActo by viewModel.tiposActo.collectAsStateWithLifecycle()
    val notarios  by viewModel.notarios.collectAsStateWithLifecycle()

    // Campos del formulario
    var folios       by remember { mutableStateOf("") }
    var esc          by remember { mutableStateOf("") }
    var vol          by remember { mutableStateOf("") }
    var fecha        by remember { mutableStateOf("") }
    var observacion  by remember { mutableStateOf("") }
    var errorMsg     by remember { mutableStateOf("") }

    // Selección de tipo de acto
    var tipoActoExpanded   by remember { mutableStateOf(false) }
    var tipoActoSeleccionado by remember { mutableStateOf<com.example.notaria.data.entities.TipoActoEntity?>(null) }

    // Selección de notario
    var notarioExpanded    by remember { mutableStateOf(false) }
    var notarioSeleccionado by remember { mutableStateOf<com.example.notaria.data.entities.NotarioEntity?>(null) }
    var mostrarDialogoNotario by remember { mutableStateOf(false) }
    var nuevoNotarioNombre by remember { mutableStateOf("") }
    var nuevoNotarioNumero by remember { mutableStateOf("") }

    // Comparecientes (lista de pares cliente + rol)
    var comparecientes by remember { mutableStateOf(listOf<Pair<ClienteEntity, String>>()) }
    var mostrarDialogoCliente by remember { mutableStateOf(false) }
    var nuevoClienteNombre by remember { mutableStateOf("") }
    var nuevoClienteRol    by remember { mutableStateOf("Compareciente") }

    // DatePicker
    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            fecha = "%02d/%02d/%04d".format(day, month + 1, year)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    // Diálogo para agregar notario nuevo
    if (mostrarDialogoNotario) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoNotario = false },
            title = { Text("Nuevo Notario") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nuevoNotarioNombre,
                        onValueChange = { nuevoNotarioNombre = it },
                        label = { Text("Nombre del notario") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nuevoNotarioNumero,
                        onValueChange = { nuevoNotarioNumero = it },
                        label = { Text("Número de notaría") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (nuevoNotarioNombre.isNotBlank()) {
                        viewModel.guardarNotario(nuevoNotarioNombre.trim(), nuevoNotarioNumero.trim())
                        nuevoNotarioNombre = ""; nuevoNotarioNumero = ""
                        mostrarDialogoNotario = false
                    }
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoNotario = false }) { Text("Cancelar") }
            }
        )
    }

    // Diálogo para agregar compareciente
    if (mostrarDialogoCliente) {
        val roles = listOf("Compareciente", "Vendedor", "Comprador", "Testigo", "Poderdante", "Apoderado")
        var rolExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { mostrarDialogoCliente = false },
            title = { Text("Agregar compareciente") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nuevoClienteNombre,
                        onValueChange = { nuevoClienteNombre = it },
                        label = { Text("Nombre completo") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    ExposedDropdownMenuBox(
                        expanded = rolExpanded,
                        onExpandedChange = { rolExpanded = !rolExpanded }
                    ) {
                        OutlinedTextField(
                            value = nuevoClienteRol,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Rol") },
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = rolExpanded,
                            onDismissRequest = { rolExpanded = false }
                        ) {
                            roles.forEach { rol ->
                                DropdownMenuItem(
                                    text = { Text(rol) },
                                    onClick = { nuevoClienteRol = rol; rolExpanded = false }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (nuevoClienteNombre.isNotBlank()) {
                        comparecientes = comparecientes + Pair(
                            ClienteEntity(nombre = nuevoClienteNombre.trim()),
                            nuevoClienteRol
                        )
                        nuevoClienteNombre = ""; nuevoClienteRol = "Compareciente"
                        mostrarDialogoCliente = false
                    }
                }) { Text("Agregar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoCliente = false }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuevo Registro", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 66.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                // ── Fecha ─────────────────────────────────────
                OutlinedTextField(
                    value = fecha, onValueChange = {},
                    label = { Text("Fecha") },
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true,
                    singleLine = true,
                    placeholder = { Text("Selecciona una fecha") },
                    trailingIcon = {
                        IconButton(onClick = { datePickerDialog.show() }) {
                            Icon(Icons.Default.CalendarMonth, null)
                        }
                    }
                )

                // ── Folios, ESC, VOL ──────────────────────────
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = folios,
                        onValueChange = { if (it.all { c -> c.isDigit() || c == '-' }) folios = it },
                        label = { Text("Folios") }, modifier = Modifier.weight(2f),
                        singleLine = true, placeholder = { Text("ej: 9628-9629") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = esc,
                        onValueChange = { if (it.all { c -> c.isDigit() }) esc = it },
                        label = { Text("ESC") }, modifier = Modifier.weight(1f), singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = vol,
                        onValueChange = { if (it.all { c -> c.isDigit() }) vol = it },
                        label = { Text("VOL") }, modifier = Modifier.weight(1f), singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                // ── Tipo de Acto (de la BD) ───────────────────
                ExposedDropdownMenuBox(
                    expanded = tipoActoExpanded,
                    onExpandedChange = { tipoActoExpanded = !tipoActoExpanded }
                ) {
                    OutlinedTextField(
                        value = tipoActoSeleccionado?.nombre ?: "Selecciona un tipo",
                        onValueChange = {}, readOnly = true,
                        label = { Text("Tipo de Acto") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = tipoActoExpanded,
                        onDismissRequest = { tipoActoExpanded = false }
                    ) {
                        tiposActo.forEach { tipo ->
                            DropdownMenuItem(
                                text = { Text(tipo.nombre) },
                                onClick = { tipoActoSeleccionado = tipo; tipoActoExpanded = false }
                            )
                        }
                    }
                }

                // ── Notario ───────────────────────────────────
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ExposedDropdownMenuBox(
                        expanded = notarioExpanded,
                        onExpandedChange = { notarioExpanded = !notarioExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = notarioSeleccionado?.nombre ?: "Selecciona notario",
                            onValueChange = {}, readOnly = true,
                            label = { Text("Notario") },
                            trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = notarioExpanded,
                            onDismissRequest = { notarioExpanded = false }
                        ) {
                            notarios.forEach { notario ->
                                DropdownMenuItem(
                                    text = { Text("${notario.nombre} — No. ${notario.numeroNotaria}") },
                                    onClick = { notarioSeleccionado = notario; notarioExpanded = false }
                                )
                            }
                        }
                    }
                    IconButton(onClick = { mostrarDialogoNotario = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Nuevo notario",
                            tint = MaterialTheme.colorScheme.primary)
                    }
                }

                // ── Comparecientes ────────────────────────────
                Text("Comparecientes", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)

                comparecientes.forEachIndexed { index, (cliente, rol) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("[$rol] ${cliente.nombre}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f))
                        IconButton(onClick = {
                            comparecientes = comparecientes.toMutableList().also { it.removeAt(index) }
                        }) {
                            Icon(Icons.Default.Delete, null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp))
                        }
                    }
                }

                OutlinedButton(
                    onClick = { mostrarDialogoCliente = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PersonAdd, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Agregar compareciente")
                }

                // ── Observación ───────────────────────────────
                OutlinedTextField(
                    value = observacion, onValueChange = { observacion = it },
                    label = { Text("Observación") },
                    modifier = Modifier.fillMaxWidth().height(80.dp), maxLines = 3
                )

                if (errorMsg.isNotEmpty()) {
                    Text(errorMsg, color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall)
                }
            }

            // ── Botón guardar fijo ─────────────────────────────
            Button(
                onClick = {
                    if (fecha.isBlank()) { errorMsg = "Selecciona una fecha."; return@Button }
                    if (tipoActoSeleccionado == null) { errorMsg = "Selecciona el tipo de acto."; return@Button }
                    if (notarioSeleccionado == null) { errorMsg = "Selecciona el notario."; return@Button }
                    if (comparecientes.isEmpty()) { errorMsg = "Agrega al menos un compareciente."; return@Button }

                    viewModel.guardarRegistro(
                        folios      = folios.trim(),
                        esc         = esc.trim(),
                        vol         = vol.trim(),
                        fecha       = fecha.trim(),
                        observacion = observacion.trim(),
                        tipoActoId  = tipoActoSeleccionado!!.id,
                        notarioId   = notarioSeleccionado!!.id,
                        comparecientes = comparecientes
                    )
                    onGuardar()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
                    .align(Alignment.BottomCenter).padding(horizontal = 16.dp)
            ) {
                Text("Guardar Registro")
            }
        }
    }
}