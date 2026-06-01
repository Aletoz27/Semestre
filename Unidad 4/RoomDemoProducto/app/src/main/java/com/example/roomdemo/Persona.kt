package com.example.roomdemo

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "productos")
class Persona {

    @PrimaryKey
    var curp: String           // ahora es el código del producto

    var nombre: String         // nombre del producto
    var apellidoPaterno: String  // categoría
    var apellidoMaterno: String  // marca
    var curpPaterna: String    // precio
    var curpMaterna: String    // stock
    var fechaNacimiento: String  // fecha de ingreso

    constructor(
        nombre: String,
        curp: String,
        apellidoPaterno: String,
        apellidoMaterno: String,
        curpPaterna: String,
        curpMaterna: String,
        fechaNacimiento: String
    ) {
        this.nombre = nombre
        this.curp = curp
        this.apellidoPaterno = apellidoPaterno
        this.apellidoMaterno = apellidoMaterno
        this.curpPaterna = curpPaterna
        this.curpMaterna = curpMaterna
        this.fechaNacimiento = fechaNacimiento
    }
}