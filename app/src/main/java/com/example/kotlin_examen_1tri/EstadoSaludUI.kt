package com.example.kotlin_examen_1tri



import android.widget.TextView
import androidx.core.content.ContextCompat
fun TextView.mostrarEstado(estado: EstadoSalud) {
    when (estado) {
        EstadoSalud.SALUDABLE -> {
            setText(R.string.estado_saludable)
            setBackgroundResource(R.drawable.bg_status_healthy)
            setTextColor(ContextCompat.getColor(context, R.color.verde_oscuro))
        }
        EstadoSalud.NECESITA_ATENCION -> {
            setText(R.string.estado_necesita_atencion)
            setBackgroundResource(R.drawable.bg_status_warning)
            setTextColor(ContextCompat.getColor(context, R.color.aviso_texto))
        }
    }
}