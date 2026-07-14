package com.reservasstyle.app.ui.servicios

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.reservasstyle.app.MainActivity
import com.reservasstyle.app.R
import com.reservasstyle.app.data.remote.dto.ServicioDetalleResponse
import com.reservasstyle.app.ui.common.GenericViewModelFactory
import com.reservasstyle.app.ui.common.renderUiState
import kotlinx.coroutines.launch

/**
 * Catálogo de servicios cargado desde la API real (GET /api/Servicios/detalle)
 * vía ServiciosViewModel. Reemplaza a ServiciosScreen.kt (Compose
 * LazyVerticalGrid) con RecyclerView + GridLayoutManager(2) + XML.
 */
class ServiciosFragment : Fragment(R.layout.fragment_servicios) {

    private val viewModel: ServiciosViewModel by viewModels {
        val container = (requireActivity() as MainActivity).container
        GenericViewModelFactory { ServiciosViewModel(container.servicioRepository) }
    }

    private val adapter = ServicioAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerServicios)
        recycler.layoutManager = GridLayoutManager(requireContext(), 2)
        recycler.adapter = adapter

        val textVacio = view.findViewById<TextView>(R.id.textVacio)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)
        val layoutError = view.findViewById<View>(R.id.layoutError)
        val textError = view.findViewById<TextView>(R.id.textError)
        val buttonReintentar = view.findViewById<Button>(R.id.buttonReintentar)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    renderUiState(
                        state = state,
                        progressBar = progressBar,
                        errorContainer = layoutError,
                        errorText = textError,
                        retryButton = buttonReintentar,
                        onRetry = viewModel::cargarServicios,
                        contentViews = listOf(recycler, textVacio)
                    ) { servicios ->
                        if (servicios.isEmpty()) {
                            textVacio.visibility = View.VISIBLE
                            recycler.visibility = View.GONE
                        } else {
                            textVacio.visibility = View.GONE
                            recycler.visibility = View.VISIBLE
                            adapter.submitList(servicios)
                        }
                    }
                }
            }
        }
    }
}

private class ServicioAdapter : RecyclerView.Adapter<ServicioAdapter.ServicioViewHolder>() {

    private var items: List<ServicioDetalleResponse> = emptyList()

    fun submitList(newItems: List<ServicioDetalleResponse>) {
        items = newItems
        notifyDataSetChanged()
    }

    class ServicioViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nombre: TextView = view.findViewById(R.id.textNombre)
        val sucursal: TextView = view.findViewById(R.id.textSucursal)
        val precio: TextView = view.findViewById(R.id.textPrecio)
        val horario: TextView = view.findViewById(R.id.textHorario)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ServicioViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_servicio, parent, false)
        return ServicioViewHolder(view)
    }

    override fun onBindViewHolder(holder: ServicioViewHolder, position: Int) {
        val servicio = items[position]
        val context = holder.itemView.context
        holder.nombre.text = servicio.nombreServicio
        holder.sucursal.text = servicio.sucursal
        holder.precio.text = context.getString(R.string.servicio_precio_formato, servicio.precio.toString())
        holder.horario.text = context.getString(
            R.string.servicio_horario_formato,
            servicio.horaApertura,
            servicio.horaCierre
        )
    }

    override fun getItemCount(): Int = items.size
}
