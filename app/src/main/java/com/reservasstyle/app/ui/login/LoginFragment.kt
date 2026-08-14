package com.reservasstyle.app.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.reservasstyle.app.MainActivity
import com.reservasstyle.app.R
import com.reservasstyle.app.ui.common.GenericViewModelFactory
import kotlinx.coroutines.launch

/**
 * Pantalla de login. Reemplaza a LoginScreen.kt (Compose) con un layout XML
 * (fragment_login.xml) inflado e interactuado mediante findViewById.
 */
class LoginFragment : Fragment(R.layout.fragment_login) {

    private val viewModel: LoginViewModel by viewModels {
        val container = (requireActivity() as MainActivity).container
        GenericViewModelFactory { LoginViewModel(container.sessionManager, container.authRepository) }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val editEmail = view.findViewById<android.widget.EditText>(R.id.editEmail)
        val editPassword = view.findViewById<android.widget.EditText>(R.id.editPassword)
        val textError = view.findViewById<android.widget.TextView>(R.id.textError)
        val buttonLogin = view.findViewById<android.widget.Button>(R.id.buttonLogin)
        val progressLogin = view.findViewById<android.widget.ProgressBar>(R.id.progressLogin)

        buttonLogin.setOnClickListener { viewModel.login() }

        view.findViewById<android.widget.TextView>(R.id.textCrearCuenta).setOnClickListener {
            findNavController().navigate(R.id.registerFragment)
        }

        editEmail.doAfterTextChangedCompat { viewModel.onEmailChange(it) }
        editPassword.doAfterTextChangedCompat { viewModel.onPasswordChange(it) }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    if (editEmail.text.toString() != state.email) editEmail.setText(state.email)
                    if (editPassword.text.toString() != state.password) editPassword.setText(state.password)

                    textError.text = state.errorMessage
                    textError.visibility = if (state.errorMessage != null) View.VISIBLE else View.GONE

                    buttonLogin.isEnabled = !state.isLoading
                    progressLogin.visibility = if (state.isLoading) View.VISIBLE else View.GONE
                    buttonLogin.text = if (state.isLoading) "" else getString(R.string.login_boton)

                    state.loggedInSession?.let { session ->
                        // 1. Suscribir el celular al Topic de Firebase
                        com.google.firebase.messaging.FirebaseMessaging.getInstance()
                            .subscribeToTopic("empleado_${session.idUsuario}")
                            
                        // 2. Avisar al reloj (Wear OS) por Bluetooth
                        val context = requireContext().applicationContext
                        com.google.android.gms.wearable.Wearable.getNodeClient(context).connectedNodes.addOnSuccessListener { nodes ->
                            val payload = session.idUsuario.toString().toByteArray(Charsets.UTF_8)
                            val messageClient = com.google.android.gms.wearable.Wearable.getMessageClient(context)
                            for (node in nodes) {
                                messageClient.sendMessage(node.id, "/sync_login", payload)
                            }
                        }

                        findNavController().navigate(
                            R.id.mainContainerFragment,
                            null,
                            androidx.navigation.navOptions {
                                popUpTo(R.id.loginFragment) { inclusive = true }
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun android.widget.EditText.doAfterTextChangedCompat(action: (String) -> Unit) {
    addTextChangedListener(object : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: android.text.Editable?) {
            action(s?.toString().orEmpty())
        }
    })
}
