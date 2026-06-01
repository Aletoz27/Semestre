package com.example.ciclos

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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ciclos.ui.theme.CiclosTheme

var n = 4

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CiclosTheme {
                CiclosApp()
            }
        }
    }
}

// ─── Funciones de ciclos (sin cambios) ───────────────────────────────────────

fun cicloA(n: Int) {
    for (i in 0 until n)
        for (j in 0 until n)
            println("$i $j")
}

fun cicloB(n: Int) {
    for (i in 0 until n)
        for (j in 0 until 2)
            println("$i $j")
}

fun cicloC(n: Int) {
    for (i in 0 until n)
        for (j in (n - 1) downTo i)
            println("$i $j")
}

fun cicloD(n: Int) {
    for (i in 1 until n)
        for (j in 0 until i)
            if (j % i == 0)
                println("$i $j")
}

// ─── Versiones que retornan lista de strings para mostrar en UI ───────────────

fun cicloAResult(n: Int): List<String> {
    val result = mutableListOf<String>()
    for (i in 0 until n)
        for (j in 0 until n)
            result.add("$i  $j")
    return result
}

fun cicloBResult(n: Int): List<String> {
    val result = mutableListOf<String>()
    for (i in 0 until n)
        for (j in 0 until 2)
            result.add("$i  $j")
    return result
}

fun cicloCResult(n: Int): List<String> {
    val result = mutableListOf<String>()
    for (i in 0 until n)
        for (j in (n - 1) downTo i)
            result.add("$i  $j")
    return result
}

fun cicloDResult(n: Int): List<String> {
    val result = mutableListOf<String>()
    for (i in 1 until n)
        for (j in 0 until i)
            if (j % i == 0)
                result.add("$i  $j")
    return result
}

// ─── UI ───────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CiclosApp() {
    var inputN by remember { mutableStateOf(n.toString()) }
    var valorN by remember { mutableIntStateOf(n) }
    var cicloSeleccionado by remember { mutableStateOf("A") }

    val ciclos = listOf("A", "B", "C", "D")

    val resultado: List<String> = remember(valorN, cicloSeleccionado) {
        when (cicloSeleccionado) {
            "A" -> cicloAResult(valorN)
            "B" -> cicloBResult(valorN)
            "C" -> cicloCResult(valorN)
            "D" -> cicloDResult(valorN)
            else -> emptyList()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Visualizador de Ciclos", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // ── Control de N ──────────────────────────────────────────────
            Card(
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = inputN,
                        onValueChange = { inputN = it },
                        label = { Text("Valor de n") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val parsed = inputN.toIntOrNull()
                            if (parsed != null && parsed > 0) {
                                valorN = parsed
                                n = parsed
                            }
                        }
                    ) {
                        Text("Aplicar")
                    }
                }
            }

            // ── Selector de ciclo ─────────────────────────────────────────
            Card(
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ciclos.forEach { ciclo ->
                        val seleccionado = ciclo == cicloSeleccionado
                        Button(
                            onClick = { cicloSeleccionado = ciclo },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (seleccionado)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (seleccionado)
                                    Color.White
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Ciclo $ciclo", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // ── Info del ciclo seleccionado ───────────────────────────────
            val descripcion = when (cicloSeleccionado) {
                "A" -> "i: 0..n-1  |  j: 0..n-1  →  n² iteraciones"
                "B" -> "i: 0..n-1  |  j: 0..1  →  2n iteraciones"
                "C" -> "i: 0..n-1  |  j: n-1 downTo i"
                "D" -> "i: 1..n-1  |  j: 0..i-1  si j%i==0 → solo j=0"
                else -> ""
            }
            Text(
                text = descripcion,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // ── Contador de resultados ────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Salida  (n = $valorN)",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Text(
                    text = "${resultado.size} líneas",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // ── Output estilo terminal ────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                if (resultado.isEmpty()) {
                    Text(
                        text = "// Sin salida para n=$valorN",
                        color = Color(0xFF888888),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        items(resultado.indices.toList()) { idx ->
                            Row {
                                // número de línea
                                Text(
                                    text = "%3d".format(idx + 1),
                                    color = Color(0xFF555555),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp,
                                    modifier = Modifier.width(36.dp)
                                )
                                Text(
                                    text = resultado[idx],
                                    color = Color(0xFF9CDCFE),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}