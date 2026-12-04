package com.example.kotlin_examen_1tri

import android.os.Build
import androidx.annotation.RequiresApi
import java.io.Serializable
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class Planta(
    val id: String,
    val nombre: String,
    val ubicacion: String,
    val notas: String,
    val fechaUltimoRiego: String,
    val horaUltimoRiego: String,
    val estadoSalud: EstadoSalud,
    val imagen: String
) : Serializable {

    val fechaHoraUltimoRiego: LocalDateTime
        @RequiresApi(Build.VERSION_CODES.O)
        get() = LocalDateTime.of(
            LocalDate.parse(fechaUltimoRiego),
            LocalTime.parse(horaUltimoRiego)
        )

    companion object {
        private const val serialVersionUID = 1L
    }
}