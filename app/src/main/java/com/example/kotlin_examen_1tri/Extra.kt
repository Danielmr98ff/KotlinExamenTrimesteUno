package com.example.kotlin_examen_1tri

import android.content.Intent
import android.os.Build


object Extras {
    const val PLANTA = "planta"
}

fun Intent.getPlantaExtra(): Planta? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getSerializableExtra(Extras.PLANTA, Planta::class.java)
    } else {
        @Suppress("DEPRECATION")
        getSerializableExtra(Extras.PLANTA) as? Planta
    }