package com.reservasstyle.app.ui.usuarios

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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.reservasstyle.app.MainActivity
import com.reservasstyle.app.R
import com.reservasstyle.app.data.remote.dto.UsuarioResponse
import com.reservasstyle.app.domain.model.UserRole
import com.reservasstyle.app.ui.common.GenericViewModelFactory
import com.reservasstyle.app.ui.common.renderUiState
import kotlinx.coroutines.launch

/**
 * Pantalla de administración de usuarios (solo ADMINISTRADOR, filtrado en
 * MainContainerFragment). Reemplaza a UsuariosScreen.kt (Compose Scaffold +
 * FAB + LazyColumn) con CoordinatorLayout + FAB + RecyclerView + XML.
 * El FAB queda listo para navegar al formulario de "nuevo usuario" cuando
 * se implemente (mismo TODO que tenía la versión Compose).
 */
class UsuariosFragment : Fragment(R.layout.fragment_usuarios) {

    private val viewModel: UsuariosViewModel by viewModels {
        val container = (requireActivity() as MainActivity).container
        GenericViewModelFactory { UsuariosViewModel(container.usuarioRepository) }
    }

    private val adapter = UsuarioAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerUsuarios)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        val textVacio = view.findViewById<TextView>(R.id.textVacio)
        val progressBar = view.findViewById<ProgressBar>(R.id.progressBar)
        val layoutError = view.findViewById<View>(R.id.layoutError)
        val textError = view.findViewById<TextView>(R.id.textError)
        val buttonReintentar = view.findViewById<Button>(R.id.buttonReintentar)

        view.findViewById<FloatingActionButton>(R.id.fabAgregarUsuario).setOnClickListener {
            // TODO: navegar a "nuevo usuario" (mismo pendiente que en la versión Compose)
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
                        onRetry = viewModel::cargarUsuarios,
                        contentViews = listOf(recycler, textVacio)
                    ) { usuarios ->
                        if (usuarios.isEmpty()) {
                            textVacio.visibility = View.VISIBLE
                            recycler.visibility = View.GONE
                        } else {
                            textVacio.visibility = View.GONE
                            recycler.visibility = View.VISIBLE
                            adapter.submitList(usuarios)
                        }
                    }
                }
            }
        }
    }
}

private class UsuarioAdapter : RecyclerView.Adapter<UsuarioAdapter.UsuarioViewHolder>() {

    private var items: List<UsuarioResponse> = emptyList()

    fun submitList(newItems: List<UsuarioResponse>) {
        items = newItems
        notifyDataSetChanged()
    }

    class UsuarioViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nombre: TextView = view.findViewById(R.id.textNombre)
        val email: TextView = view.findViewById(R.id.textEmail)
        val rol: Chip = view.findViewById(R.id.chipRol)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UsuarioViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_usuario, parent, false)
        return UsuarioViewHolder(view)
    }

    override fun onBindViewHolder(holder: UsuarioViewHolder, position: Int) {
        val usuario = items[position]
        val context = holder.itemView.context
        holder.nombre.text = context.getString(R.string.usuario_nombre_formato, usuario.nombre, usuario.apellido)
        holder.email.text = usuario.email
        holder.rol.text = UserRole.fromIdRol(usuario.idRol).name
    }

    override fun getItemCount(): Int = items.size
}
