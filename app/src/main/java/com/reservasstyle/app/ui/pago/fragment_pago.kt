package com.reservasstyle.app.ui.pago

import android.R
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.reservasstyle.app.databinding.FragmentPagoBinding

class PagoFragment : Fragment() {

    private var _binding: FragmentPagoBinding? = null
    private val binding get() = _binding!!

    // 1. Creamos un diccionario (Map) que relaciona el servicio con su precio
    private val catalogoPrecios = mapOf(
        "Cita: Corte Clásico" to "250.00",
        "Servicio: Tinte/Decoloración" to "850.00",
        "Cita: Arreglo de Barba" to "150.00",
        "Producto: Cera/Gel" to "120.00"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPagoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 2. Extraemos solo los nombres de los servicios para mostrarlos en la lista
        val nombresServicios = catalogoPrecios.keys.toTypedArray()

        val adapter = ArrayAdapter(
            requireContext(),
            R.layout.simple_dropdown_item_1line,
            nombresServicios
        )
        binding.autoCompleteTipoPago.setAdapter(adapter)

        // 3. Detectar cuando se selecciona una opción
        binding.autoCompleteTipoPago.setOnItemClickListener { parent, _, position, _ ->
            // Obtener el nombre del servicio que el usuario acaba de tocar
            val servicioSeleccionado = parent.getItemAtPosition(position) as String

            // Buscar el precio correspondiente en nuestro diccionario
            val precioAutomatico = catalogoPrecios[servicioSeleccionado]

            // Autocompletar el campo del monto
            binding.etMontoPago.setText(precioAutomatico)
        }


        // 4. Configurar la acción del botón de Cobro
        binding.btnRegistrarPago.setOnClickListener {
            val concepto = binding.autoCompleteTipoPago.text.toString()
            val montoStr = binding.etMontoPago.text.toString()

            val metodoPago = when (binding.chipGroupMetodoPago.checkedChipId) {
                binding.chipEfectivo.id -> "Efectivo"
                binding.chipTarjeta.id -> "Tarjeta"
                binding.chipTransferencia.id -> "Transferencia"
                else -> "No seleccionado"
            }

            if (concepto.isEmpty() || montoStr.isEmpty()) {
                Toast.makeText(requireContext(), "Faltan datos por llenar", Toast.LENGTH_SHORT).show()
            } else {
                val mensaje = "Cobro de $$montoStr procesado en $metodoPago"
                Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show()

                // Limpiar campos
                binding.autoCompleteTipoPago.text.clear()
                binding.etMontoPago.text?.clear()
                binding.chipEfectivo.isChecked = true
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}