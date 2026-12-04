package com.example.kotlin_examen_1tri



import android.content.Context
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

object FechasUtil {
    private val FORMATO_PANTALLA = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm")


    fun formatearFecha(fecha: LocalDate): String = fecha.format(FORMATO_PANTALLA)


    fun fechaIso(fecha: LocalDate): String = fecha.toString()


    fun formatearHora(hora: LocalTime): String = hora.format(FORMATO_HORA)
}


fun Planta.textoUltimoRiego(context: Context): String =
    context.getString(
        R.string.ultimo_riego,
        FechasUtil.formatearFecha(LocalDate.parse(fechaUltimoRiego)),
        horaUltimoRiego
    )