package com.example.roomdemo

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.sql.Date

@Entity(tableName = "personas")
class Persona {

    var nombre: String
    var apellidoPaterno: String
    var apellidoMaterno: String
    var curpPaterna: String
    var curpMaterna: String
    var fechaNacimiento: String
    @PrimaryKey
    var curp: String

    constructor(nombre: String, curp: String, apellidoPaterno: String, apellidoMaterno: String, curpPaterna: String, curpMaterna: String, fechaNacimiento: String) {
        this.nombre = nombre
        this.curp = curp
        this.apellidoPaterno = apellidoPaterno
        this.apellidoMaterno = apellidoMaterno
        this.curpPaterna = curpPaterna
        this.curpMaterna = curpMaterna
        this.fechaNacimiento = fechaNacimiento
    }
}