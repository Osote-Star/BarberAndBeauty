package com.reservasstyle.app.ui.reservar

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.datepicker.MaterialDatePicker
import com.reservasstyle.app.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReservarCitaFragment : Fragment(R.layout.fragment_reservar_cita) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Botón regresar
        val btnBack = view.findViewById<ImageButton>(R.id.btnBack)

        btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        // Campo de fecha
        val editFecha = view.findViewById<EditText>(R.id.editFecha)

        // Abrir calendario al tocar el campo
        editFecha.setOnClickListener {

            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Selecciona una fecha")
                .build()

            datePicker.show(parentFragmentManager, "DATE_PICKER")

            datePicker.addOnPositiveButtonClickListener { selectedDate ->

                val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val fecha = formato.format(Date(selectedDate))

                editFecha.setText(fecha)
            }
        }
    }
}