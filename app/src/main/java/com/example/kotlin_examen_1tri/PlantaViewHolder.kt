package com.example.kotlin_examen_1tri

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.kotlin_examen_1tri.databinding.ItemPlantaBinding

class PlantaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
    private val binding = ItemPlantaBinding.bind(view)

    fun render(planta: Planta, onClickListener: (Planta) -> Unit) {
        binding.tvNombre.text = planta.nombre
        binding.tvUbicacion.text = planta.ubicacion
        binding.tvUltimoRiego.text = planta.textoUltimoRiego(binding.root.context)
        binding.tvEstado.mostrarEstado(planta.estadoSalud)
        binding.ivPlanta.setImageResource(ImagenesPlanta.recurso(planta.imagen))
        itemView.setOnClickListener { onClickListener(planta) }
    }
}


