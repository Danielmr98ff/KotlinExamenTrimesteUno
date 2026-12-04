package com.example.kotlin_examen_1tri



import androidx.annotation.DrawableRes
import androidx.annotation.StringRes



object ImagenesPlanta {

    private const val PREFIJO_DRAWABLE = "drawable:"
    const val NOMBRE_GENERICA = "ic_plant"


    data class Opcion(@StringRes val etiqueta: Int, val drawable: String)


    val OPCIONES = listOf(
        Opcion(R.string.imagen_generica, NOMBRE_GENERICA),
        Opcion(R.string.opcion_monstera, "planta_monstera"),
        Opcion(R.string.opcion_sansevieria, "planta_sansevieria"),
        Opcion(R.string.opcion_pothos, "planta_pothos"),
        Opcion(R.string.opcion_ficus, "planta_ficus"),
        Opcion(R.string.opcion_cactus, "planta_cactus")
    )

    private val RECURSOS = mapOf(
        NOMBRE_GENERICA to R.drawable.ic_plant,
        "planta_monstera" to R.drawable.planta_monstera,
        "planta_sansevieria" to R.drawable.planta_sansevieria,
        "planta_pothos" to R.drawable.planta_pothos,
        "planta_ficus" to R.drawable.planta_ficus,
        "planta_cactus" to R.drawable.planta_cactus
    )


    fun imagenDrawable(nombreRecurso: String): String = PREFIJO_DRAWABLE + nombreRecurso


    @DrawableRes
    fun recurso(imagen: String): Int =
        RECURSOS[imagen.removePrefix(PREFIJO_DRAWABLE)] ?: R.drawable.ic_plant
}