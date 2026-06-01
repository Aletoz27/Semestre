package com.example.notaria.data

import com.example.notaria.data.relations.RegistroConRelaciones
import com.example.notaria.viewmodel.CriterioOrden

// Merge Sort para ordenar registros con relaciones
// Se mantiene O(n log n) estable en todos los casos
object MergeSort {

    fun ordenar(
        lista: List<RegistroConRelaciones>,
        criterio: CriterioOrden,
        ascendente: Boolean = true
    ): List<RegistroConRelaciones> {
        val resultado = mergeSort(lista, criterio)
        return if (ascendente) resultado else resultado.reversed()
    }

    private fun mergeSort(lista: List<RegistroConRelaciones>, criterio: CriterioOrden): List<RegistroConRelaciones> {
        if (lista.size <= 1) return lista
        val mid = lista.size / 2
        val izq = mergeSort(lista.subList(0, mid), criterio)
        val der = mergeSort(lista.subList(mid, lista.size), criterio)
        return merge(izq, der, criterio)
    }

    private fun merge(
        izq: List<RegistroConRelaciones>,
        der: List<RegistroConRelaciones>,
        criterio: CriterioOrden
    ): List<RegistroConRelaciones> {
        val result = mutableListOf<RegistroConRelaciones>()
        var i = 0; var j = 0
        while (i < izq.size && j < der.size) {
            if (comparar(izq[i], der[j], criterio) <= 0) result.add(izq[i++])
            else result.add(der[j++])
        }
        while (i < izq.size) result.add(izq[i++])
        while (j < der.size) result.add(der[j++])
        return result
    }

    private fun comparar(a: RegistroConRelaciones, b: RegistroConRelaciones, criterio: CriterioOrden): Int {
        return when (criterio) {
            CriterioOrden.NUMERO -> a.registro.numero.compareTo(b.registro.numero)
            CriterioOrden.FECHA  -> a.registro.fecha.compareTo(b.registro.fecha)
            CriterioOrden.ESC    -> a.registro.esc.padStart(10, '0').compareTo(b.registro.esc.padStart(10, '0'))
            CriterioOrden.VOL    -> a.registro.vol.padStart(10, '0').compareTo(b.registro.vol.padStart(10, '0'))
            CriterioOrden.ACTO   -> a.tipoActo.nombre.compareTo(b.tipoActo.nombre)
        }
    }
}