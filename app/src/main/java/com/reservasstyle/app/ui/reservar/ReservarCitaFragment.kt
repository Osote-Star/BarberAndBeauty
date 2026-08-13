package com.reservasstyle.app.ui.reservar

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.reservasstyle.app.MainActivity
import com.reservasstyle.app.R
import com.reservasstyle.app.ui.common.GenericViewModelFactory
import com.reservasstyle.app.ui.common.UiState
import kotlinx.coroutines.launch
import java.util.Calendar

class ReservarCitaFragment : Fragment(R.layout.fragment_reservar_cita) {

    private val viewModel: ReservarCitaViewModel by viewModels {
        val container = (requireActivity() as MainActivity).container
        GenericViewModelFactory { ReservarCitaViewModel(container.citaRepository) }
    }

    // Vistas de la pantalla
    private lateinit var btnBack: ImageButton
    private lateinit var autoServicio: AutoCompleteTextView
    private lateinit var autoBarbero: AutoCompleteTextView
    private lateinit var editFecha: EditText
    private lateinit var chipGroupHorarios: ChipGroup
    private lateinit var editNotas: TextInputEditText
    private lateinit var buttonReservar: MaterialButton

    // Variables de estado (Usamos Int para los IDs que enviaremos a la API)
    private var idServicioSeleccionado: Int? = null
    private var idBarberoSeleccionado: Int? = null
    private var fechaSeleccionada: String = ""
    private var horaSeleccionada: String = ""

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Vincular las vistas
        btnBack = view.findViewById(R.id.btnBack)
        autoServicio = view.findViewById(R.id.autoServicio)
        autoBarbero = view.findViewById(R.id.autoBarbero)
        editFecha = view.findViewById(R.id.editFecha)
        chipGroupHorarios = view.findViewById(R.id.chipGroupHorarios)
        editNotas = view.findViewById(R.id.editNotas)
        buttonReservar = view.findViewById(R.id.buttonReservar)

        // 2. Configurar los componentes
        configurarBotonAtras()
        configurarDropdowns()
        configurarSelectorFecha()
        configurarSeleccionHorario()
        configurarBotonReserva()

        // 3. Empezar a escuchar al ViewModel
        observarViewModel()
    }

    private fun configurarBotonAtras() {
        btnBack.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun configurarDropdowns() {
        val servicios = listOf("Corte Hombre Clásico", "Corte Mujer en Capas", "Perfilado de Barbería")
        val adapterServicios = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, servicios)
        autoServicio.setAdapter(adapterServicios)

        autoServicio.setOnItemClickListener { _, _, position, _ ->
            idServicioSeleccionado = position + 1
        }

        val barberos = listOf("Carlos", "Luis", "Ana")
        val adapterBarberos = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, barberos)
        autoBarbero.setAdapter(adapterBarberos)

        autoBarbero.setOnItemClickListener { _, _, position, _ ->
            idBarberoSeleccionado = position + 1
            simularBusquedaDeHorarios()
        }
    }

    private fun configurarSelectorFecha() {
        editFecha.setOnClickListener {
            val calendario = Calendar.getInstance()
            val datePickerDialog = DatePickerDialog(
                requireContext(),
                { _, anio, mes, dia ->
                    val fechaFormateada = String.format("%04d-%02d-%02d", anio, mes + 1, dia)
                    fechaSeleccionada = fechaFormateada
                    editFecha.setText(fechaFormateada)

                    simularBusquedaDeHorarios()
                },
                calendario.get(Calendar.YEAR),
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000
            datePickerDialog.show()
        }
    }

    private fun configurarSeleccionHorario() {
        chipGroupHorarios.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chipSeleccionado = group.findViewById<Chip>(checkedIds.first())
                horaSeleccionada = chipSeleccionado.text.toString()
            } else {
                horaSeleccionada = ""
            }
        }
    }

    private fun simularBusquedaDeHorarios() {
        if (idBarberoSeleccionado != null && fechaSeleccionada.isNotEmpty()) {
            viewModel.obtenerHorariosDisponibles(idBarberoSeleccionado!!, fechaSeleccionada)
        }
    }

    private fun configurarBotonReserva() {
        buttonReservar.setOnClickListener {
            if (validarFormulario()) {
                buttonReservar.isEnabled = false

                viewModel.crearReserva(
                    idServicio = idServicioSeleccionado!!,
                    idBarbero = idBarberoSeleccionado!!,
                    fecha = fechaSeleccionada,
                    horaInicio = horaSeleccionada
                )
            } else {
                Toast.makeText(requireContext(), "Por favor, completa todos los campos", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun validarFormulario(): Boolean {
        return idServicioSeleccionado != null &&
                idBarberoSeleccionado != null &&
                fechaSeleccionada.isNotEmpty() &&
                horaSeleccionada.isNotEmpty()
    }

    private fun observarViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // Escuchamos los cambios en los horarios
                launch {
                    viewModel.horariosState.collect { state ->
                        when (state) {
                            is UiState.Loading -> {
                                chipGroupHorarios.removeAllViews()
                            }
                            is UiState.Success -> {
                                dibujarChipsDeHorario(state.data)
                            }
                            is UiState.Error -> {
                                Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }

                // Escuchamos si la reserva fue exitosa
                launch {
                    viewModel.reservaState.collect { state ->
                        when (state) {
                            null -> { }
                            is UiState.Loading -> { }
                            is UiState.Success -> {
                                if (state.data == true) {
                                    // Limpiamos el estado inmediatamente para evitar re-emisiones
                                    viewModel.limpiarEstadoReserva()

                                    Toast.makeText(requireContext(), "¡Cita reservada con éxito!", Toast.LENGTH_LONG).show()

                                    // Regresamos a la pantalla anterior con seguridad
                                    view?.post {
                                        if (isAdded) {
                                            requireActivity().onBackPressedDispatcher.onBackPressed()
                                        }
                                    }
                                }
                            }
                            is UiState.Error -> {
                                viewModel.limpiarEstadoReserva()
                                buttonReservar.isEnabled = true
                                Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun dibujarChipsDeHorario(horarios: List<String>) {
        chipGroupHorarios.removeAllViews()
        for (hora in horarios) {
            val chip = layoutInflater.inflate(R.layout.item_chip_horario, chipGroupHorarios, false) as Chip
            chip.text = hora
            chipGroupHorarios.addView(chip)
        }
    }
}