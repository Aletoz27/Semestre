package com.example.calculadora.unidad1

class Calculadora {

    // Suma
    fun sum(a: Double, b: Double): Double {
        return a + b
    }

    // Resta
    fun restar(a: Double, b: Double): Double {
        return a - b
    }

    // Multiplicación
    fun multiplicar(a: Double, b: Double): Double {
        return a * b
    }

    // División
    fun divide(a: Double, b: Double): Double {
        return if (b != 0.0) {
            a / b
        } else {
            println("Error: No se permite la división entre cero")
            Double.NaN
        }
    }
}