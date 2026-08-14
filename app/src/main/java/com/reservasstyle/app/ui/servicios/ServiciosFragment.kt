package com.reservasstyle.app.ui.servicios

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.reservasstyle.app.MainActivity
import com.reservasstyle.app.R
import androidx.recyclerview.widget.LinearLayoutManager
import com.reservasstyle.app.data.remote.dto.ServicioDetalleResponse
import com.reservasstyle.app.ui.categorias.CategoriaAdapter
import com.reservasstyle.app.ui.common.GenericViewModelFactory
import com.reservasstyle.app.ui.common.UiState
import kotlinx.coroutines.launch

class ServiciosFragment : Fragment(R.layout.fragment_servicios) {

    private val viewModel: ServiciosViewModel by viewModels {
        val container = (requireActivity() as MainActivity).container
        GenericViewModelFactory { ServiciosViewModel(container.servicioRepository) }
    }

    private lateinit var rvCategorias: RecyclerView
    private lateinit var rvServicios: RecyclerView
    private lateinit var edtBuscar: EditText

    // Variables de estado para los filtros
    private var listaOriginal: List<ServicioDetalleResponse> = emptyList()
    private var categoriaActual: String = ""
    private var textoBusquedaActual: String = ""
    private var servicioAdapter: ServicioAdapter? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvCategorias = view.findViewById(R.id.rvCategorias)
        rvServicios = view.findViewById(R.id.rvServicios)
        edtBuscar = view.findViewById(R.id.edtBuscar)

        configurarBuscador()
        configurarCategorias()
        configurarServicios()
        observarViewModel()
    }

    private fun configurarBuscador() {
        edtBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                textoBusquedaActual = s.toString()
                aplicarFiltros()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun configurarCategorias() {
        rvCategorias.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rvCategorias.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(outRect: android.graphics.Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                outRect.right = 12
            }
        })
        rvCategorias.setHasFixedSize(true)

        val categorias = listOf("Corte Hombre", "Corte Mujer", "Barbería", "Spa", "Manicure")

        // Pasamos una función lambda al CategoriaAdapter para detectar clics
        rvCategorias.adapter = CategoriaAdapter(categorias) { categoriaSeleccionada ->
            // Si el usuario toca la misma categoría, la deseleccionamos
            categoriaActual = if (categoriaActual == categoriaSeleccionada) "" else categoriaSeleccionada
            aplicarFiltros()
        }
    }

    private fun configurarServicios() {
        rvServicios.layoutManager = GridLayoutManager(requireContext(), 2)
        rvServicios.setHasFixedSize(true)
    }

    private fun observarViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                viewModel.state.collect { state ->
                    when (state) {
                        is UiState.Loading -> {
                            // Mostrar loader
                        }
                        is UiState.Success -> {
                            // Guardamos la lista original que viene de la API
                            listaOriginal = state.data

                            // Inicializamos el adapter si aún no existe
                            if (servicioAdapter == null) {
                                servicioAdapter = ServicioAdapter(listaOriginal)
                                rvServicios.adapter = servicioAdapter
                            }

                            // Aplicamos filtros por si la API respondió después de que el usuario escribió algo
                            aplicarFiltros()
                        }
                        is UiState.Error -> {
                            android.util.Log.e("SERVICIOS", state.message)
                        }
                    }
                }
            }
        }
    }

    private fun aplicarFiltros() {
        var listaFiltrada = listaOriginal

        // 1. Filtrar por categoría
        if (categoriaActual.isNotEmpty()) {
            listaFiltrada = listaFiltrada.filter { servicio ->
                // Como ServicioDetalleResponse no tiene campo 'categoria', buscamos coincidencia en el nombre.
                // Si en el futuro agregas un campo 'categoria' a tu DTO, cámbialo a: servicio.categoria == categoriaActual
                servicio.nombreServicio.contains(categoriaActual, ignoreCase = true)
            }
        }

        // 2. Filtrar por texto del buscador
        if (textoBusquedaActual.isNotEmpty()) {
            listaFiltrada = listaFiltrada.filter { servicio ->
                servicio.nombreServicio.contains(textoBusquedaActual, ignoreCase = true)
            }
        }

        // 3. Enviar lista filtrada al Adapter
        servicioAdapter?.updateData(listaFiltrada)
    }
}