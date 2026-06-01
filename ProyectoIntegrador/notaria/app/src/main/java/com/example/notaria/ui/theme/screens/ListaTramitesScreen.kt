package com.example.notaria.ui.theme.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notaria.data.relations.RegistroConRelaciones
import com.example.notaria.viewmodel.CriterioOrden
import com.example.notaria.viewmodel.TramiteViewModel

private val COL_DEL    = 44.dp
private val COL_NO     = 48.dp
private val COL_FOLIOS = 100.dp
private val COL_ESC    = 65.dp
private val COL_VOL    = 55.dp
private val COL_FECHA  = 95.dp
private val COL_ACTO   = 180.dp
private val COL_COMP   = 180.dp
private val COL_OBS    = 100.dp

private val ANCHO_TOTAL = COL_DEL + COL_NO + COL_FOLIOS + COL_ESC + COL_VOL +
        COL_FECHA + COL_ACTO + COL_COMP + COL_OBS

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaTramitesScreen(
    viewModel: TramiteViewModel,
    onBack: () -> Unit
) {
    val registros  by viewModel.registros.collectAsStateWithLifecycle()
    val criterio   by viewModel.criterio.collectAsStateWithLifecycle()
    val ascendente by viewModel.ascendente.collectAsStateWithLifecycle()
    var busqueda   by remember { mutableStateOf("") }
    var registroAEliminar by remember { mutableStateOf<RegistroConRelaciones?>(null) }

    val scrollHorizontal = rememberScrollState()

    registroAEliminar?.let { r ->
        AlertDialog(
            onDismissRequest = { registroAEliminar = null },
            title = { Text("Eliminar registro") },
            text = { Text("¿Eliminar el registro No. ${r.registro.numero}?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarRegistro(r)
                    registroAEliminar = null
                }) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { registroAEliminar = null }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Libro de Registros", fontWeight = FontWeight.Bold) },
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
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it; viewModel.setBusqueda(it) },
                label = { Text("Buscar") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (busqueda.isNotEmpty()) {
                        IconButton(onClick = { busqueda = ""; viewModel.setBusqueda("") }) {
                            Icon(Icons.Default.Clear, null)
                        }
                    }
                }
            )

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val minAncho = if (this.maxWidth > ANCHO_TOTAL) this.maxWidth else ANCHO_TOTAL

                Box(modifier = Modifier.fillMaxSize().horizontalScroll(scrollHorizontal)) {
                    Column(modifier = Modifier.width(minAncho)) {

                        Row(
                            modifier = Modifier.width(minAncho)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(Modifier.width(COL_DEL))
                            EncabezadoCol("No.",           COL_NO,     criterio, CriterioOrden.NUMERO, ascendente) { viewModel.setCriterio(CriterioOrden.NUMERO) }
                            EncabezadoCol("Folios",        COL_FOLIOS, criterio, null,                 ascendente) {}
                            EncabezadoCol("ESC",           COL_ESC,    criterio, CriterioOrden.ESC,    ascendente) { viewModel.setCriterio(CriterioOrden.ESC) }
                            EncabezadoCol("VOL",           COL_VOL,    criterio, CriterioOrden.VOL,    ascendente) { viewModel.setCriterio(CriterioOrden.VOL) }
                            EncabezadoCol("Fecha",         COL_FECHA,  criterio, CriterioOrden.FECHA,  ascendente) { viewModel.setCriterio(CriterioOrden.FECHA) }
                            EncabezadoCol("Acto",          COL_ACTO,   criterio, CriterioOrden.ACTO,   ascendente) { viewModel.setCriterio(CriterioOrden.ACTO) }
                            EncabezadoCol("Compareciente", COL_COMP,   criterio, null,                 ascendente) {}
                            EncabezadoCol("Obs.",          COL_OBS,    criterio, null,                 ascendente) {}
                        }

                        HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.primary)

                        if (registros.isEmpty()) {
                            Box(
                                modifier = Modifier.width(minAncho).height(200.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.Inbox, null,
                                        modifier = Modifier.size(64.dp),
                                        tint = MaterialTheme.colorScheme.outlineVariant)
                                    Spacer(Modifier.height(8.dp))
                                    Text("Sin registros", color = MaterialTheme.colorScheme.outline)
                                }
                            }
                        } else {
                            LazyColumn(modifier = Modifier.width(minAncho)) {
                                items(registros, key = { it.registro.id }) { registro ->
                                    FilaRegistro(
                                        registro = registro,
                                        anchoTotal = minAncho,
                                        onEliminar = { registroAEliminar = registro }
                                    )
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EncabezadoCol(
    texto: String, ancho: Dp,
    criterioActual: CriterioOrden, criterio: CriterioOrden?,
    ascendente: Boolean, onClick: () -> Unit
) {
    val activo = criterio != null && criterioActual == criterio
    TextButton(
        onClick = onClick, modifier = Modifier.width(ancho),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Text(texto, fontSize = 11.sp,
            fontWeight = if (activo) FontWeight.Bold else FontWeight.SemiBold,
            color = if (activo) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface,
            maxLines = 1)
        if (activo) {
            Icon(if (ascendente) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                null, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun FilaRegistro(
    registro: RegistroConRelaciones,
    anchoTotal: Dp,
    onEliminar: () -> Unit
) {
    // Muestra todos los comparecientes con su rol separados por coma
    val comparecientesTexto = registro.clientes.joinToString(", ") { it.nombre }

    Row(
        modifier = Modifier.width(anchoTotal).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onEliminar, modifier = Modifier.width(COL_DEL)) {
            Icon(Icons.Default.Delete, null,
                tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
        }
        CeldaTexto(registro.registro.numero.toString(), COL_NO,     TextAlign.Center)
        CeldaTexto(registro.registro.folios,            COL_FOLIOS, TextAlign.Center)
        CeldaTexto(registro.registro.esc,               COL_ESC,    TextAlign.Center)
        CeldaTexto(registro.registro.vol,               COL_VOL,    TextAlign.Center)
        CeldaTexto(registro.registro.fecha,             COL_FECHA,  TextAlign.Center)
        CeldaTexto(registro.tipoActo.nombre,            COL_ACTO,   TextAlign.Start)
        CeldaTexto(comparecientesTexto,                 COL_COMP,   TextAlign.Start)
        CeldaTexto(registro.registro.observacion,       COL_OBS,    TextAlign.Start)
    }
}

@Composable
private fun CeldaTexto(texto: String, ancho: Dp, align: TextAlign = TextAlign.Start) {
    Text(text = texto,
        modifier = Modifier.width(ancho).padding(horizontal = 4.dp),
        fontSize = 12.sp, maxLines = 2,
        overflow = TextOverflow.Ellipsis, textAlign = align)
}