package com.reservasstyle.app.ui.categorias

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.reservasstyle.app.R

class CategoriaAdapter(
    private val categorias: List<String>,
    private val onCategoriaClick: (String) -> Unit // <-- 1. Agregamos el listener aquí
) : RecyclerView.Adapter<CategoriaAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtCategoria: TextView =
            view.findViewById(R.id.txtCategoria)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_categoria, parent, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val categoria = categorias[position]
        holder.txtCategoria.text = categoria

        // <-- 2. Configuramos el clic para cada categoría
        holder.itemView.setOnClickListener {
            onCategoriaClick(categoria)
        }
    }

    override fun getItemCount(): Int {
        return categorias.size
    }
}