package com.reservasstyle.app.ui.main

import android.os.Bundle
import android.view.View
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.reservasstyle.app.MainActivity
import com.reservasstyle.app.R
import com.reservasstyle.app.domain.model.UserRole

/**
 * Contenedor post-login: Toolbar + BottomNavigationView + NavHost anidado.
 * Reemplaza a MainScreen.kt (Compose Scaffold + NavigationBar + NavHost).
 * La pestaña "Usuarios" solo aparece si el rol autenticado es ADMINISTRADOR,
 * igual que antes.
 */
class MainContainerFragment : Fragment(R.layout.fragment_main_container) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val container = (requireActivity() as MainActivity).container
        val session = container.sessionManager.getSession()

        val appBarLayout = view.findViewById<AppBarLayout>(R.id.appBarLayout)
        val toolbar = view.findViewById<Toolbar>(R.id.toolbar)

        // En Android moderno (edge-to-edge forzado) el contenido se dibuja
        // debajo de la barra de estado. Sin este ajuste, el ícono de logout
        // del toolbar queda pegado al borde superior y el gesto para abrir
        // notificaciones lo termina "tapando"/interceptando. Empujamos el
        // AppBarLayout hacia abajo exactamente lo que mide la barra de estado.
        ViewCompat.setOnApplyWindowInsetsListener(appBarLayout) { v, insets ->
            val statusBarInset = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            v.setPadding(v.paddingLeft, statusBarInset.top, v.paddingRight, v.paddingBottom)
            insets
        }

        toolbar.inflateMenu(R.menu.menu_toolbar)
        toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_logout) {
                com.reservasstyle.app.data.notifications.PushRegistration(requireContext()).unregisterCurrentDevice()
                com.reservasstyle.app.data.session.WearSessionSync.publish(requireContext(), null)
                container.sessionManager.clearSession()
                findNavController().navigate(
                    R.id.loginFragment,
                    null,
                    androidx.navigation.navOptions {
                        popUpTo(R.id.mainContainerFragment) { inclusive = true }
                    }
                )
                true
            } else {
                false
            }
        }

        val bottomNav = view.findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        if (session?.role != UserRole.ADMINISTRADOR) {
            bottomNav.menu.findItem(R.id.usuariosFragment)?.isVisible = false
        }

        val nestedNavHost = childFragmentManager
            .findFragmentById(R.id.nav_host_fragment_main) as NavHostFragment
        bottomNav.setupWithNavController(nestedNavHost.navController)
    }
}
