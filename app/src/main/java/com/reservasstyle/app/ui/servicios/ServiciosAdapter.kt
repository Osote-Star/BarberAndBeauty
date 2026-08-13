package com.reservasstyle.app.ui.servicios

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.reservasstyle.app.R
import com.reservasstyle.app.data.remote.dto.ServicioDetalleResponse

class ServicioAdapter(
    private var lista: List<ServicioDetalleResponse> // <-- 1. Cambiamos 'val' por 'var'
) : RecyclerView.Adapter<ServicioAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val nombre: TextView = view.findViewById(R.id.textNombre)
        val sucursal: TextView = view.findViewById(R.id.textSucursal)
        val precio: TextView = view.findViewById(R.id.textPrecio)
        val horario: TextView = view.findViewById(R.id.textHorario)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_servicio, parent, false)

        return ViewHolder(view)
    }

    override fun getItemCount() = lista.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val servicio = lista[position]

        holder.nombre.text = servicio.nombreServicio
        holder.sucursal.text = servicio.sucursal
        holder.precio.text = "$${servicio.precio}"
        holder.horario.text =
            "${servicio.diaSemana} ${servicio.horaApertura} - ${servicio.horaCierre}"
    }

    // <-- 2. Agregamos esta función para refrescar la lista al filtrar
    fun updateData(nuevaLista: List<ServicioDetalleResponse>) {
        this.lista = nuevaLista
        notifyDataSetChanged()
    }
}