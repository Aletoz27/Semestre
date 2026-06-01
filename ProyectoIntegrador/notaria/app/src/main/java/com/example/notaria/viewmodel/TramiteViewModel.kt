package com.example.notaria.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.notaria.data.MergeSort
import com.example.notaria.data.NotariaDatabase
import com.example.notaria.data.entities.ClienteEntity
import com.example.notaria.data.entities.NotarioEntity
import com.example.notaria.data.entities.RegistroEntity
import com.example.notaria.data.entities.TipoActoEntity
import com.example.notaria.data.relations.RegistroConRelaciones
import com.example.notaria.repository.NotariaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Criterios de orden disponibles para la tabla
enum class CriterioOrden(val label: String) {
    NUMERO("No."), FECHA("Fecha"), ESC("ESC"), VOL("VOL"), ACTO("Acto")
}

class TramiteViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = NotariaRepository(
        NotariaDatabase.getDatabase(application)
    )

    // Estados de ordenamiento y búsqueda
    private val _criterio   = MutableStateFlow(CriterioOrden.NUMERO)
    private val _ascendente = MutableStateFlow(true)
    private val _busqueda   = MutableStateFlow("")

    val criterio   = _criterio.asStateFlow()
    val ascendente = _ascendente.asStateFlow()

    // Catálogos observables para los dropdowns del formulario
    val tiposActo = repo.getTiposActo()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notarios = repo.getNotarios()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Lista de registros filtrada y ordenada con MergeSort
    val registros = combine(
        repo.getRegistros(), _criterio, _ascendente, _busqueda
    ) { lista, criterio, asc, busqueda ->
        val filtrada = if (busqueda.isBlank()) lista
        else lista.filter {
            it.tipoActo.nombre.contains(busqueda, ignoreCase = true) ||
                    it.clientes.any { c -> c.nombre.contains(busqueda, ignoreCase = true) } ||
                    it.registro.folios.contains(busqueda) ||
                    it.registro.esc.contains(busqueda)
        }
        MergeSort.ordenar(filtrada, criterio, asc)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setCriterio(c: CriterioOrden) {
        if (_criterio.value == c) _ascendente.value = !_ascendente.value
        else { _criterio.value = c; _ascendente.value = true }
    }

    fun setBusqueda(q: String) { _busqueda.value = q }

    // Guarda un registro completo con todos sus comparecientes
    fun guardarRegistro(
        folios: String, esc: String, vol: String, fecha: String,
        observacion: String, tipoActoId: Int, notarioId: Int,
        comparecientes: List<Pair<ClienteEntity, String>>
    ) = viewModelScope.launch {
        val siguiente = repo.getSiguienteNumero()
        repo.insertRegistroCompleto(
            registro = RegistroEntity(
                numero      = siguiente,
                folios      = folios,
                esc         = esc,
                vol         = vol,
                fecha       = fecha,
                observacion = observacion,
                tipoActoId  = tipoActoId,
                notarioId   = notarioId
            ),
            clientes = comparecientes
        )
    }

    // Inserta un notario nuevo si no existe
    fun guardarNotario(nombre: String, numeroNotaria: String) =
        viewModelScope.launch {
            repo.insertNotario(NotarioEntity(nombre = nombre, numeroNotaria = numeroNotaria))
        }

    fun eliminarRegistro(registro: RegistroConRelaciones) =
        viewModelScope.launch { repo.deleteRegistro(registro.registro) }
}

// Extensión de MergeSort para RegistroConRelaciones
fun MergeSort.ordenar(
    lista: List<RegistroConRelaciones>,
    criterio: CriterioOrden,
    ascendente: Boolean
): List<RegistroConRelaciones> {
    val sorted = when (criterio) {
        CriterioOrden.NUMERO -> lista.sortedBy { it.registro.numero }
        CriterioOrden.FECHA  -> lista.sortedBy { it.registro.fecha }
        CriterioOrden.ESC    -> lista.sortedBy { it.registro.esc.padStart(10, '0') }
        CriterioOrden.VOL    -> lista.sortedBy { it.registro.vol.padStart(10, '0') }
        CriterioOrden.ACTO   -> lista.sortedBy { it.tipoActo.nombre }
    }
    return if (ascendente) sorted else sorted.reversed()
}

private fun <T> MutableStateFlow<T>.asStateFlow() = this as kotlinx.coroutines.flow.StateFlow<T>