package com.example.listadoblecontrolador

//clase del Nodo
class NodoDoble(var dato: Int) {
    var siguiente: NodoDoble? = null
    var anterior: NodoDoble? = null
}

// 2. La clase que controla la Lista Doble y la Cola
class ListaDobleControlador {
    var inicio: NodoDoble? = null
    var fin: NodoDoble? = null

    // --- MÉTODOS DE LA LISTA DOBLEMENTE LIGADA ---

    fun insertarInicio(valor: Int) {
        val nuevo = NodoDoble(valor)
        if (inicio == null) {
            inicio = nuevo
            fin = nuevo
        } else {
            nuevo.siguiente = inicio
            inicio?.anterior = nuevo
            inicio = nuevo
        }
    }

    fun insertarFinal(valor: Int) {
        val nuevo = NodoDoble(valor)
        if (fin == null) {
            inicio = nuevo
            fin = nuevo
        } else {
            fin?.siguiente = nuevo
            nuevo.anterior = fin
            fin = nuevo
        }
    }

    fun insertarEnmedio(valor: Int) {
        // Para este ejemplo, lo insertaremos siempre después del primer nodo (si existe)
        if (inicio == null || inicio?.siguiente == null) {
            insertarFinal(valor) // Si hay 0 o 1 elemento, lo mandamos al final
            return
        }
        val nuevo = NodoDoble(valor)
        val segundoNodo = inicio?.siguiente

        nuevo.siguiente = segundoNodo
        nuevo.anterior = inicio
        inicio?.siguiente = nuevo
        segundoNodo?.anterior = nuevo
    }

    // metodos de cola

    // En una cola, se agrega al final
    fun agregarCola(valor: Int) {
        insertarFinal(valor)
    }

    // Eliminar el último (haciendo la lógica manual para evitar errores de funciones predefinidas)
    fun eliminarUltimo(): String {
        if (fin == null) return "La estructura está vacía"

        val valorEliminado = fin?.dato

        if (inicio == fin) {
            // Solo había un elemento
            inicio = null
            fin = null
        } else {
            // Movemos el final un nodo hacia atrás y cortamos el enlace
            fin = fin?.anterior
            fin?.siguiente = null
        }
        return "Se eliminó el: $valorEliminado"
    }

    // metodo de impresion

    fun obtenerTextoParaPantalla(): String {
        if (inicio == null) return "Vacío"
        var temporal = inicio
        var resultado = ""
        while (temporal != null) {
            resultado += "[${temporal.dato}] "
            if (temporal.siguiente != null) resultado += "⇄ "
            temporal = temporal.siguiente
        }
        return resultado
    }
}
