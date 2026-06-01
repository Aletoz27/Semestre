package com.example.metodosdeordenamiento

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.metodosdeordenamiento.ui.theme.MetodosDeOrdenamientoTheme

// ── Métodos de ordenamiento ──────────────────────────────────────────────────

fun bubbleSort(arr: IntArray): Pair<IntArray, Int> {
    val a = arr.copyOf(); var steps = 0
    for (i in a.indices) for (j in 0 until a.size - i - 1) {
        steps++
        if (a[j] > a[j + 1]) { val t = a[j]; a[j] = a[j + 1]; a[j + 1] = t }
    }
    return Pair(a, steps)
}

fun selectionSort(arr: IntArray): Pair<IntArray, Int> {
    val a = arr.copyOf(); var steps = 0
    for (i in a.indices) {
        var minIdx = i
        for (j in i + 1 until a.size) { steps++; if (a[j] < a[minIdx]) minIdx = j }
        val t = a[minIdx]; a[minIdx] = a[i]; a[i] = t
    }
    return Pair(a, steps)
}

fun insertionSort(arr: IntArray): Pair<IntArray, Int> {
    val a = arr.copyOf(); var steps = 0
    for (i in 1 until a.size) {
        val key = a[i]; var j = i - 1
        while (j >= 0 && a[j] > key) { steps++; a[j + 1] = a[j]; j-- }
        a[j + 1] = key
    }
    return Pair(a, steps)
}

fun shellSort(arr: IntArray): Pair<IntArray, Int> {
    val a = arr.copyOf(); var steps = 0; var gap = a.size / 2
    while (gap > 0) {
        for (i in gap until a.size) {
            val temp = a[i]; var j = i
            while (j >= gap && a[j - gap] > temp) { steps++; a[j] = a[j - gap]; j -= gap }
            a[j] = temp
        }
        gap /= 2
    }
    return Pair(a, steps)
}

fun mergeSort(arr: IntArray): Pair<IntArray, Int> {
    var steps = 0
    fun merge(left: IntArray, right: IntArray): IntArray {
        val result = IntArray(left.size + right.size); var i = 0; var j = 0; var k = 0
        while (i < left.size && j < right.size) {
            steps++
            if (left[i] <= right[j]) result[k++] = left[i++] else result[k++] = right[j++]
        }
        while (i < left.size) result[k++] = left[i++]
        while (j < right.size) result[k++] = right[j++]
        return result
    }
    fun sort(a: IntArray): IntArray {
        if (a.size <= 1) return a
        val mid = a.size / 2
        return merge(sort(a.copyOfRange(0, mid)), sort(a.copyOfRange(mid, a.size)))
    }
    return Pair(sort(arr), steps)
}

// ── Datos de cada método ─────────────────────────────────────────────────────

data class SortMethod(
    val name: String,
    val complexity: String,
    val stable: String,
    val fn: (IntArray) -> Pair<IntArray, Int>
)

val methods = listOf(
    SortMethod("Burbuja",   "O(n²)",      "Sí",  ::bubbleSort),
    SortMethod("Selección", "O(n²)",      "No",  ::selectionSort),
    SortMethod("Inserción", "O(n²)",      "Sí",  ::insertionSort),
    SortMethod("Shell",     "O(n log n)", "No",  ::shellSort),
    SortMethod("Merge",     "O(n log n)", "Sí",  ::mergeSort),
)

// ── Colores ───────────────────────────────────────────────────────────────────

val BgDark      = Color(0xFF1E1E2E)
val BgPanel     = Color(0xFF1A1B2E)
val BgCard      = Color(0xFF292E42)
val AccentBlue  = Color(0xFF7AA2F7)
val AccentGreen = Color(0xFF9ECE6A)
val AccentAmber = Color(0xFFE0AF68)
val AccentViolet= Color(0xFFBB9AF7)
val TextMuted   = Color(0xFF9AA5CE)
val BorderColor = Color(0xFF3B4261)

// ── UI ────────────────────────────────────────────────────────────────────────

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MetodosDeOrdenamientoTheme {
                SortingApp()
            }
        }
    }
}

@Composable
fun SortingApp() {
    var inputText    by remember { mutableStateOf("64, 34, 25, 12, 22, 11, 90") }
    var selectedIdx  by remember { mutableIntStateOf(0) }
    var sortedArray  by remember { mutableStateOf<IntArray?>(null) }
    var steps        by remember { mutableIntStateOf(0) }

    val method = methods[selectedIdx]

    fun parseInput(): IntArray? = try {
        inputText.split(",").map { it.trim().toInt() }.toIntArray()
            .takeIf { it.isNotEmpty() }
    } catch (_: Exception) { null }

    fun randomArray() {
        inputText = (1..8).map { (1..99).random() }.joinToString(", ")
        sortedArray = null
    }

    fun runSort() {
        parseInput()?.let { arr ->
            val (result, count) = method.fn(arr)
            sortedArray = result
            steps = count
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Título
        Text(
            "Sorting Visualizer",
            color = Color(0xFFC0CAF5),
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        // Input + botón aleatorio
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it; sortedArray = null },
                modifier = Modifier.weight(1f),
                label = { Text("Números (separados por coma)", color = TextMuted, fontSize = 12.sp) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = AccentBlue,
                    unfocusedBorderColor = BorderColor,
                    focusedTextColor     = AccentAmber,
                    unfocusedTextColor   = AccentAmber,
                    cursorColor          = AccentBlue
                ),
                singleLine = true
            )
            Button(
                onClick = ::randomArray,
                colors = ButtonDefaults.buttonColors(containerColor = BgCard),
                modifier = Modifier.align(Alignment.CenterVertically)
            ) { Text("🎲", fontSize = 18.sp) }
        }

        // Chips de métodos
        Text("Método", color = TextMuted, fontSize = 12.sp)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            methods.forEachIndexed { i, m ->
                val active = i == selectedIdx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (active) AccentBlue else BgCard)
                        .border(1.dp, if (active) AccentBlue else BorderColor, RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .then(
                            if (!active) Modifier else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    TextButton(
                        onClick = { selectedIdx = i; sortedArray = null },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(IntrinsicSize.Min)
                    ) {
                        Text(
                            m.name,
                            color = if (active) Color(0xFF1A1B2E) else TextMuted,
                            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Badges complejidad / estabilidad
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoBadge("Complejidad: ${method.complexity}", AccentViolet)
            InfoBadge("Estable: ${method.stable}", AccentGreen)
        }

        // Arreglo original
        ArrayCard(
            label = "Arreglo original",
            values = parseInput(),
            boxColor = AccentAmber
        )

        // Botón ordenar
        Button(
            onClick = ::runSort,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentGreen)
        ) {
            Text(
                "▶  Ordenar con ${method.name}",
                color = Color(0xFF1A1B2E),
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        // Resultado
        if (sortedArray != null) {
            ArrayCard(
                label = "Resultado ordenado",
                values = sortedArray,
                boxColor = AccentGreen
            )
            Text(
                "Comparaciones aprox: $steps",
                color = TextMuted,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

@Composable
fun InfoBadge(text: String, accentColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(BgCard)
            .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, color = accentColor, fontSize = 12.sp)
    }
}

@Composable
fun ArrayCard(label: String, values: IntArray?, boxColor: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BgPanel)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, color = TextMuted, fontSize = 11.sp)
        if (values == null) {
            Text("Ingresa números válidos", color = Color(0xFFE06C75), fontSize = 13.sp)
        } else {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                values.forEach { n ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(BgCard)
                            .border(1.dp, BorderColor, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(n.toString(), color = boxColor, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}