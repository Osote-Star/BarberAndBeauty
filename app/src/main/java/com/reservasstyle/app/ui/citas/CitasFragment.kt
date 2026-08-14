package com.reservasstyle.app.ui.citas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.reservasstyle.app.MainActivity
import com.reservasstyle.app.R
import com.reservasstyle.app.data.remote.dto.CitaResponse
import com.reservasstyle.app.ui.common.GenericViewModelFactory
import com.reservasstyle.app.ui.common.renderUiState
import kotlinx.coroutines.launch

/**
 * Lista de citas cargada desde la API real (GET /api/Cita) vía CitasViewModel.
 */
class CitasFragment : Fragment(R.layout.fragment_citas) {

    private val viewModel: CitasViewModel by viewModels {
        val container = (requireActivity() as MainActivity).container
        GenericViewModelFactory {
            CitasViewModel(container.citaRepository)
        }
    }

    private val adapter = CitaAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerCitas)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        val layoutEmpty = view.findViewById<LinearLayout>(R.id.layoutEmpty)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)
        val layoutError = view.findViewById<View>(R.id.layoutError)
        val textError = view.findViewById<TextView>(R.id.textError)
        val buttonReintentar = view.findViewById<Button>(R.id.buttonReintentar)

        val fabNuevaCita = view.findViewById<View>(R.id.fabNuevaCita)
        fabNuevaCita.setOnClickListener {
            findNavController().navigate(R.id.reservarCitaFragment)
        }

        val btnPagar = view.findViewById<View>(R.id.buttonPagar)
        btnPagar.setOnClickListener {
            findNavController().navigate(R.id.action_citasFragment_to_pagoFragment)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.state.collect { state ->

                    renderUiState(
                        state = state,
                        progressBar = progressBar,
                        errorContainer = layoutError,
                        errorText = textError,
                        retryButton = buttonReintentar,
                        onRetry = viewModel::cargarCitas,
                        contentViews = listOf(recycler, layoutEmpty)
                    ) { citas ->

                        if (citas.isEmpty()) {
                            layoutEmpty.visibility = View.VISIBLE
                            recycler.visibility = View.GONE
                        } else {
                            layoutEmpty.visibility = View.GONE
                            recycler.visibility = View.VISIBLE
                            adapter.submitList(citas)
                        }
                    }
                }
            }
        }
    }
}

private class CitaAdapter :
    RecyclerView.Adapter<CitaAdapter.CitaViewHolder>() {

    private var items: List<CitaResponse> = emptyList()

    fun submitList(newItems: List<CitaResponse>) {
        items = newItems
        notifyDataSetChanged()
    }

    class CitaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nombreServicio: TextView = view.findViewById(R.id.textNombreServicio)
        val barbero: TextView = view.findViewById(R.id.textBarbero)
        val estado: TextView = view.findViewById(R.id.chipEstado)
        val fechaHora: TextView = view.findViewById(R.id.textFechaHora)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CitaViewHolder {
        val view = LayoutInflater
            .from(parent.context)
            .inflate(R.layout.item_cita, parent, false)
        return CitaViewHolder(view)
    }

    override fun onBindViewHolder(holder: CitaViewHolder, position: Int) {
        val cita = items[position]

        holder.nombreServicio.text = "Corte de Cabello"
        holder.barbero.text = "Atiende: Barbero #${cita.idEmpleado}"

        // Limpieza de formato para fecha y horas
        val fechaLimpia = cita.fecha.split("T").first()
        val hInicio = if (cita.horaInicio.length >= 5) cita.horaInicio.substring(0, 5) else cita.horaInicio
        val hFin = if (cita.horaFin.length >= 5) cita.horaFin.substring(0, 5) else cita.horaFin

        holder.fechaHora.text = "$fechaLimpia  •  $hInicio - $hFin"
        holder.estado.text = cita.estado
    }

    override fun getItemCount(): Int = items.size
}