package com.reservasstyle.app.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.reservasstyle.app.MainActivity
import com.reservasstyle.app.R

private data class QuickStat(val label: String, val value: String)

/**
 * Pantalla de bienvenida / dashboard. Solo UI, con datos de ejemplo (mock),
 * igual que HomeScreen.kt (Compose), pero ahora con RecyclerView + XML.
 */
class HomeFragment : Fragment(R.layout.fragment_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val session = (requireActivity() as MainActivity).container.sessionManager.getSession()

        view.findViewById<TextView>(R.id.textSaludo).text =
            getString(R.string.home_saludo_formato, session?.email ?: "usuario")

        val stats = listOf(
            QuickStat(getString(R.string.home_stat_citas_hoy), "5"),
            QuickStat(getString(R.string.home_stat_servicios_activos), "8"),
            QuickStat(getString(R.string.home_stat_rol), session?.role?.name ?: "—")
        )

        val recyclerStats = view.findViewById<RecyclerView>(R.id.recyclerStats)
        recyclerStats.layoutManager = LinearLayoutManager(requireContext())
        recyclerStats.adapter = StatsAdapter(stats)
    }
}

private class StatsAdapter(private val items: List<QuickStat>) :
    RecyclerView.Adapter<StatsAdapter.StatViewHolder>() {

    class StatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val label: TextView = view.findViewById(R.id.textStatLabel)
        val value: TextView = view.findViewById(R.id.textStatValue)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_stat, parent, false)
        return StatViewHolder(view)
    }

    override fun onBindViewHolder(holder: StatViewHolder, position: Int) {
        val item = items[position]
        holder.label.text = item.label
        holder.value.text = item.value
    }

    override fun getItemCount(): Int = items.size
}
