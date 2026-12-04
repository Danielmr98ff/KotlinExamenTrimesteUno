package com.example.kotlin_examen_1tri

    import android.view.LayoutInflater
    import android.view.ViewGroup
    import androidx.recyclerview.widget.DiffUtil
    import androidx.recyclerview.widget.ListAdapter

    class PlantaAdapter(private val onClickListener: (Planta) -> Unit) :
        ListAdapter<Planta, PlantaViewHolder>(DIFF_CALLBACK) {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlantaViewHolder {
            val layoutInflater = LayoutInflater.from(parent.context)
            return PlantaViewHolder(layoutInflater.inflate(R.layout.item_planta, parent, false))
        }

        override fun onBindViewHolder(holder: PlantaViewHolder, position: Int) {
            holder.render(getItem(position), onClickListener)
        }

        companion object {
            private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Planta>() {
                override fun areItemsTheSame(oldItem: Planta, newItem: Planta) =
                    oldItem.id == newItem.id

                override fun areContentsTheSame(oldItem: Planta, newItem: Planta) =
                    oldItem == newItem
            }
        }
    }