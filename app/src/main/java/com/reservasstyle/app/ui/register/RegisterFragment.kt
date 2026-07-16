package com.reservasstyle.app.ui.register

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.reservasstyle.app.MainActivity
import com.reservasstyle.app.R
import com.reservasstyle.app.domain.model.UserRole
import com.reservasstyle.app.ui.common.GenericViewModelFactory
import kotlinx.coroutines.launch

class RegisterFragment : Fragment(R.layout.fragment_register) {

    private val viewModel: RegisterViewModel by viewModels {
        val container = (requireActivity() as MainActivity).container
        GenericViewModelFactory { RegisterViewModel(container.authRepository) }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val editNombre = view.findViewById<android.widget.EditText>(R.id.editNombre)
        val editApellido = view.findViewById<android.widget.EditText>(R.id.editApellido)
        val editEmail = view.findViewById<android.widget.EditText>(R.id.editEmail)
        val editPassword = view.findViewById<android.widget.EditText>(R.id.editPassword)
        val editTelefono = view.findViewById<android.widget.EditText>(R.id.editTelefono)
        val dropdownRol = view.findViewById<AutoCompleteTextView>(R.id.dropdownRol)
        val textError = view.findViewById<android.widget.TextView>(R.id.textError)
        val buttonRegistrar = view.findViewById<android.widget.Button>(R.id.buttonRegistrar)
        val progress = view.findViewById<android.widget.ProgressBar>(R.id.progressRegister)

        // --- Dropdown de roles: Admin / Cliente / Empleado ---
        val roles = UserRole.seleccionables()
        dropdownRol.setAdapter(
            ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, roles.map { it.etiqueta })
        )
        dropdownRol.setText(roles.first { it == UserRole.CLIENTE }.etiqueta, false) // valor por defecto
        dropdownRol.setOnItemClickListener { _, _, position, _ ->
            viewModel.onRolSeleccionado(roles[position])
        }

        editNombre.doAfterTextChanged { viewModel.onNombreChange(it) }
        editApellido.doAfterTextChanged { viewModel.onApellidoChange(it) }
        editEmail.doAfterTextChanged { viewModel.onEmailChange(it) }
        editPassword.doAfterTextChanged { viewModel.onPasswordChange(it) }
        editTelefono.doAfterTextChanged { viewModel.onTelefonoChange(it) }

        buttonRegistrar.setOnClickListener { viewModel.registrar() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    textError.text = state.errorMessage
                    textError.visibility = if (state.errorMessage != null) View.VISIBLE else View.GONE

                    buttonRegistrar.isEnabled = !state.isLoading
                    progress.visibility = if (state.isLoading) View.VISIBLE else View.GONE
                    buttonRegistrar.text = if (state.isLoading) "" else getString(R.string.register_boton)

                    if (state.registroExitoso) {
                        Toast.makeText(requireContext(), R.string.register_exito, Toast.LENGTH_LONG).show()
                        findNavController().popBackStack()
                    }
                }
            }
        }
    }
}

private fun android.widget.EditText.doAfterTextChanged(action: (String) -> Unit) {
    addTextChangedListener(object : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: android.text.Editable?) { action(s?.toString().orEmpty()) }
    })
}