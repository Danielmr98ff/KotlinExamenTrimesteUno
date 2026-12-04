package com.example.kotlin_examen_1tri

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.kotlin_examen_1tri.databinding.ActivityPlantaDetalleBinding

class PlantaDetalleActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPlantaDetalleBinding
    private lateinit var planta: Planta
    private lateinit var estadoActual: EstadoSalud

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPlantaDetalleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val recibida = intent.getPlantaExtra()
        if (recibida == null) {
            finish()
            return
        }
        planta = recibida
        estadoActual = savedInstanceState?.getString(KEY_ESTADO)
            ?.let { EstadoSalud.valueOf(it) }
            ?: planta.estadoSalud

        binding.toolbar.setNavigationOnClickListener { finish() }
        mostrarPlanta()
        binding.btnCambiarEstado.setOnClickListener { cambiarEstado() }
        binding.btnGuardar.setOnClickListener { guardarCambios() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::estadoActual.isInitialized) {
            outState.putString(KEY_ESTADO, estadoActual.name)
        }
    }

    private fun mostrarPlanta() {
        binding.tvNombre.text = planta.nombre
        binding.tvUbicacion.text = planta.ubicacion
        binding.tvUltimoRiego.text = planta.textoUltimoRiego(this)
        binding.tvNotas.text = planta.notas.ifBlank { getString(R.string.sin_notas) }
        binding.ivPlanta.setImageResource(ImagenesPlanta.recurso(planta.imagen))
        actualizarEstado()
    }

    private fun actualizarEstado() {
        binding.tvEstado.mostrarEstado(estadoActual)
        binding.btnCambiarEstado.setText(
            if (estadoActual == EstadoSalud.SALUDABLE) R.string.marcar_necesita_atencion
            else R.string.marcar_saludable
        )
    }

    private fun cambiarEstado() {
        estadoActual = if (estadoActual == EstadoSalud.SALUDABLE) {
            EstadoSalud.NECESITA_ATENCION
        } else {
            EstadoSalud.SALUDABLE
        }
        actualizarEstado()
    }

    private fun guardarCambios() {
        val resultado = Intent().putExtra(Extras.PLANTA, planta.copy(estadoSalud = estadoActual))
        setResult(RESULT_OK, resultado)
        finish()
    }

    companion object {
        private const val KEY_ESTADO = "estado_actual"
    }
}