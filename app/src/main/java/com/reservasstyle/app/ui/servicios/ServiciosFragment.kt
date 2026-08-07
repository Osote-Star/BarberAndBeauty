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
import androidx.recyclerview.widget.LinearLayoutManager
import com.reservasstyle.app.data.remote.dto.ServicioDetalleResponse
import com.reservasstyle.app.ui.categorias.CategoriaAdapter
import com.reservasstyle.app.ui.common.GenericViewModelFactory
import com.reservasstyle.app.ui.common.UiState
import com.reservasstyle.app.ui.common.renderUiState
import kotlinx.coroutines.launch


class ServiciosFragment : Fragment(R.layout.fragment_servicios) {

    private val viewModel: ServiciosViewModel by viewModels {
        val container = (requireActivity() as MainActivity).container
        GenericViewModelFactory { ServiciosViewModel(container.servicioRepository) }
    }

    private lateinit var rvCategorias: RecyclerView
    private lateinit var rvServicios: RecyclerView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        android.util.Log.d("SERVICIOS", "Fragment cargado")

        // RecyclerViews
        rvCategorias = view.findViewById(R.id.rvCategorias)
        rvServicios = view.findViewById(R.id.rvServicios)

        // CATEGORÍAS

        rvCategorias.layoutManager =
            LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )

        rvCategorias.addItemDecoration(
            object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(
                    outRect: android.graphics.Rect,
                    view: View,
                    parent: RecyclerView,
                    state: RecyclerView.State
                ) {
                    outRect.right = 12
                }
            }
        )

        rvCategorias.setHasFixedSize(true)

        val categorias = listOf(
            "Corte Hombre",
            "Corte Mujer",
            "Barbería",
            "Spa",
            "Manicure"
        )

        rvCategorias.adapter = CategoriaAdapter(categorias)

        // SERVICIOS

        rvServicios.layoutManager = GridLayoutManager(requireContext(), 2)
        rvServicios.setHasFixedSize(true)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.state.collect { state ->

                    when (state) {

                        is UiState.Loading -> {
                            // Aquí puedes mostrar un ProgressBar si tienes uno
                        }

                        is UiState.Success -> {

                            android.util.Log.d(
                                "SERVICIOS",
                                "Cantidad de servicios: ${state.data.size}"
                            )

                            rvServicios.adapter = ServicioAdapter(state.data)
                        }

                        is UiState.Error -> {
                            android.util.Log.e("SERVICIOS", state.message)
                        }
                    }
                }
            }
        }
    }
}