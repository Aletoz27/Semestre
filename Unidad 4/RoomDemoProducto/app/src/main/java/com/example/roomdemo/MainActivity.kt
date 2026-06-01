package com.example.roomdemo

import android.app.Application
import android.app.DatePickerDialog
import android.icu.util.Calendar
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.roomdemo.ui.theme.RoomDemoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RoomDemoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colors.background
                ) {
                    val owner = LocalViewModelStoreOwner.current
                    owner?.let {
                        val viewModel: MainViewModel = viewModel(
                            it,
                            "MainViewModel",
                            MainViewModelFactory(
                                LocalContext.current.applicationContext as Application
                            )
                        )
                        ScreenSetup(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun ScreenSetup(viewModel: MainViewModel) {
    val allProducts by viewModel.allProducts.observeAsState(listOf())
    val searchResults by viewModel.searchResults.observeAsState(listOf())
    MainScreen(
        allProducts = allProducts,
        searchResults = searchResults,
        viewModel = viewModel
    )
}

@Composable
fun MainScreen(
    allProducts: List<Persona>,
    searchResults: List<Persona>,
    viewModel: MainViewModel
) {
    // campos del formulario — ahora con nombres de producto
    var nombre           by remember { mutableStateOf("") }  // Nombre del producto
    var curp             by remember { mutableStateOf("") }  // Código
    var apellidoPaterno  by remember { mutableStateOf("") }  // Categoría
    var apellidoMaterno  by remember { mutableStateOf("") }  // Marca
    var curpPaterna      by remember { mutableStateOf("") }  // Precio
    var curpMaterna      by remember { mutableStateOf("") }  // Stock
    var fechaNacimiento  by remember { mutableStateOf("") }  // Fecha ingreso
    var searching        by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LazyColumn(
        horizontalAlignment = CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {

        // ── Título ────────────────────────────────────────────────────────
        item {
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Registro de Productos",
                style = TextStyle(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = MaterialTheme.colors.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )
        }

        // ── Campos ────────────────────────────────────────────────────────
        item {
            CustomTextField(
                title = "Nombre del producto",
                textState = nombre,
                onTextChange = { nombre = it },
                keyboardType = KeyboardType.Text
            )
            Spacer(Modifier.height(8.dp))
        }
        item {
            CustomTextField(
                title = "Código (ID único)",
                textState = curp,
                onTextChange = { curp = it },
                keyboardType = KeyboardType.Text
            )
            Spacer(Modifier.height(8.dp))
        }
        item {
            CustomTextField(
                title = "Categoría",
                textState = apellidoPaterno,
                onTextChange = { apellidoPaterno = it },
                keyboardType = KeyboardType.Text
            )
            Spacer(Modifier.height(8.dp))
        }
        item {
            CustomTextField(
                title = "Marca",
                textState = apellidoMaterno,
                onTextChange = { apellidoMaterno = it },
                keyboardType = KeyboardType.Text
            )
            Spacer(Modifier.height(8.dp))
        }
        item {
            CustomTextField(
                title = "Precio",
                textState = curpPaterna,
                onTextChange = { curpPaterna = it },
                keyboardType = KeyboardType.Number
            )
            Spacer(Modifier.height(8.dp))
        }
        item {
            CustomTextField(
                title = "Stock",
                textState = curpMaterna,
                onTextChange = { curpMaterna = it },
                keyboardType = KeyboardType.Number
            )
            Spacer(Modifier.height(8.dp))
        }

        // ── Selector de fecha de ingreso ──────────────────────────────────
        item {
            OutlinedButton(
                onClick = {
                    val calendar = Calendar.getInstance()
                    DatePickerDialog(
                        context, { _, year, month, day ->
                            fechaNacimiento = "$day/${month + 1}/$year"
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(
                    Icons.Default.DateRange,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = fechaNacimiento.ifEmpty { "Seleccionar fecha de ingreso" },
                    fontSize = 16.sp
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        // ── Botones ───────────────────────────────────────────────────────
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        if (curp.isNotEmpty()) {
                            viewModel.insertProduct(
                                Persona(
                                    nombre, curp, apellidoPaterno, apellidoMaterno,
                                    curpPaterna, curpMaterna, fechaNacimiento
                                )
                            )
                            searching = false
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Agregar", fontSize = 13.sp) }

                Button(
                    onClick = { searching = true; viewModel.findProduct(curp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Buscar", fontSize = 13.sp) }

                Button(
                    onClick = { searching = false; viewModel.deleteProduct(curp) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFB00020)),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Eliminar", fontSize = 13.sp, color = Color.White) }

                Button(
                    onClick = {
                        searching = false
                        nombre = ""; curp = ""; apellidoPaterno = ""; apellidoMaterno = ""
                        curpPaterna = ""; curpMaterna = ""; fechaNacimiento = ""
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF555555)),
                    shape = RoundedCornerShape(8.dp)
                ) { Text("Limpiar", fontSize = 13.sp, color = Color.White) }
            }
            Spacer(Modifier.height(20.dp))
        }

        // ── Tabla ─────────────────────────────────────────────────────────
        item {
            Text(
                text = "Productos registrados",
                style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            val list = if (searching) searchResults else allProducts

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colors.surface)
            ) {
                Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {

                    // Encabezado
                    Row(
                        modifier = Modifier
                            .background(MaterialTheme.colors.primary)
                            .padding(vertical = 10.dp, horizontal = 4.dp)
                    ) {
                        TableHeaderCell("Código")
                        TableHeaderCell("Nombre")
                        TableHeaderCell("Categoría")
                        TableHeaderCell("Marca")
                        TableHeaderCell("Precio")
                        TableHeaderCell("Stock")
                        TableHeaderCell("Fecha Ing.")
                    }

                    // Filas
                    if (list.isEmpty()) {
                        Text(
                            text = "Sin productos registrados",
                            modifier = Modifier
                                .padding(16.dp)
                                .width(500.dp),
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    } else {
                        list.forEachIndexed { index, producto ->
                            val bgColor = if (index % 2 == 0)
                                MaterialTheme.colors.surface
                            else
                                MaterialTheme.colors.onSurface.copy(alpha = 0.05f)

                            Row(
                                modifier = Modifier
                                    .background(bgColor)
                                    .padding(vertical = 8.dp, horizontal = 4.dp)
                            ) {
                                TableCell(producto.curp)
                                TableCell(producto.nombre)
                                TableCell(producto.apellidoPaterno)
                                TableCell(producto.apellidoMaterno)
                                TableCell(producto.curpPaterna)
                                TableCell(producto.curpMaterna)
                                TableCell(producto.fechaNacimiento)
                            }

                            Divider(color = MaterialTheme.colors.onSurface.copy(alpha = 0.08f))
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun TableHeaderCell(text: String) {
    Text(
        text = text,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .width(110.dp)
            .padding(horizontal = 6.dp)
    )
}

@Composable
fun TableCell(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .width(110.dp)
            .padding(horizontal = 6.dp)
    )
}

@Composable
fun CustomTextField(
    title: String,
    textState: String,
    onTextChange: (String) -> Unit,
    keyboardType: KeyboardType
) {
    OutlinedTextField(
        value = textState,
        onValueChange = { onTextChange(it) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        label = { Text(title, fontSize = 14.sp) },
        modifier = Modifier.fillMaxWidth(),
        textStyle = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp),
        shape = RoundedCornerShape(8.dp)
    )
}

class MainViewModelFactory(val application: Application) :
    ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(application) as T
    }
}