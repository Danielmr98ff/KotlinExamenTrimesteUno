package com.example.kotlin_examen_1tri

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.example.kotlin_examen_1tri.databinding.ActivityNuevaPlantaBinding
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

class NuevaPlantaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNuevaPlantaBinding
    private var fecha: LocalDate? = null
    private var hora: LocalTime? = null
    private var opcionSeleccionada = 0 // 0 = imagen genérica

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityNuevaPlantaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val barras = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        restaurarEstado(savedInstanceState)
        binding.toolbar.setNavigationOnClickListener { finish() }
        initDesplegableImagen(savedInstanceState != null)
        initValidacionEnVivo()
        actualizarVistaPrevia()
        actualizarBotonesFechaHora()

        binding.btnFecha.setOnClickListener { mostrarSelectorFecha() }
        binding.btnHora.setOnClickListener { mostrarSelectorHora() }
        binding.btnGuardar.setOnClickListener { validarYGuardar() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_FECHA, fecha?.toString())
        outState.putString(KEY_HORA, hora?.toString())
        outState.putInt(KEY_IMAGEN, opcionSeleccionada)
    }

    private fun restaurarEstado(savedInstanceState: Bundle?) {
        savedInstanceState ?: return
        fecha = savedInstanceState.getString(KEY_FECHA)?.let { LocalDate.parse(it) }
        hora = savedInstanceState.getString(KEY_HORA)?.let { LocalTime.parse(it) }
        opcionSeleccionada = savedInstanceState.getInt(KEY_IMAGEN, 0)
    }

    private fun initDesplegableImagen(restaurando: Boolean) {
        val etiquetas = ImagenesPlanta.OPCIONES.map { getString(it.etiqueta) }
        binding.actvImagen.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, etiquetas)
        )

        if (restaurando && opcionSeleccionada > 0) {
            binding.actvImagen.setText(etiquetas[opcionSeleccionada], false)
        }
        binding.actvImagen.setOnItemClickListener { _, _, posicion, _ ->
            opcionSeleccionada = posicion
            actualizarVistaPrevia()
        }
    }

    private fun actualizarVistaPrevia() {
        val opcion = ImagenesPlanta.OPCIONES[opcionSeleccionada]
        binding.ivPreview.setImageResource(
            ImagenesPlanta.recurso(ImagenesPlanta.imagenDrawable(opcion.drawable))
        )
    }

    private fun mostrarSelectorFecha() {
        val base = fecha ?: LocalDate.now()
        DatePickerDialog(
            this,
            { _, anho, mes, dia ->
                fecha = LocalDate.of(anho, mes + 1, dia)
                actualizarBotonesFechaHora()
            },
            base.year,
            base.monthValue - 1,
            base.dayOfMonth
        ).show()
    }

    private fun mostrarSelectorHora() {
        val base = hora ?: LocalTime.now()
        TimePickerDialog(
            this,
            { _, horas, minutos ->
                hora = LocalTime.of(horas, minutos)
                actualizarBotonesFechaHora()
            },
            base.hour,
            base.minute,
            true
        ).show()
    }

    private fun actualizarBotonesFechaHora() {
        binding.btnFecha.text = fecha?.let {
            getString(R.string.fecha_seleccionada, FechasUtil.formatearFecha(it))
        } ?: getString(R.string.seleccionar_fecha)
        binding.btnHora.text = hora?.let {
            getString(R.string.hora_seleccionada, FechasUtil.formatearHora(it))
        } ?: getString(R.string.seleccionar_hora)

        if (fecha != null && hora != null) {
            binding.tvErrorRiego.visibility = View.GONE
        }
    }

    private fun initValidacionEnVivo() {
        binding.etNombre.doAfterTextChanged { binding.tilNombre.error = null }
        binding.etUbicacion.doAfterTextChanged { binding.tilUbicacion.error = null }
    }

    /** Nombre, ubicación, fecha y hora son obligatorios; las notas y la imagen son opcionales. */
    private fun validarYGuardar() {
        val nombre = binding.etNombre.text.toString().trim()
        val ubicacion = binding.etUbicacion.text.toString().trim()
        val notas = binding.etNotas.text.toString().trim()
        val fechaElegida = fecha
        val horaElegida = hora

        binding.tilNombre.error =
            if (nombre.isEmpty()) getString(R.string.error_obligatorio) else null
        binding.tilUbicacion.error =
            if (ubicacion.isEmpty()) getString(R.string.error_obligatorio) else null
        val faltaRiego = fechaElegida == null || horaElegida == null
        binding.tvErrorRiego.visibility = if (faltaRiego) View.VISIBLE else View.GONE

        if (nombre.isEmpty() || ubicacion.isEmpty() || fechaElegida == null || horaElegida == null) {
            return
        }

        val opcion = ImagenesPlanta.OPCIONES[opcionSeleccionada]
        val planta = Planta(
            id = UUID.randomUUID().toString(),
            nombre = nombre,
            ubicacion = ubicacion,
            notas = notas,
            fechaUltimoRiego = FechasUtil.fechaIso(fechaElegida),
            horaUltimoRiego = FechasUtil.formatearHora(horaElegida),
            estadoSalud = EstadoSalud.SALUDABLE,
            imagen = ImagenesPlanta.imagenDrawable(opcion.drawable)
        )
        setResult(RESULT_OK, Intent().putExtra(Extras.PLANTA, planta))
        finish()
    }

    companion object {
        private const val KEY_FECHA = "fecha"
        private const val KEY_HORA = "hora"
        private const val KEY_IMAGEN = "imagen"
    }
}