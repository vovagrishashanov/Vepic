package com.example.vepic.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vepic.R
import com.example.vepic.models.Client

class ClientAdapter(
    private val onPersonalClick: (Client) -> Unit,
    private val onGroupClick: (Client) -> Unit,
    private val onShareClick: (Client) -> Unit,
    private val onDeleteClick: (Client) -> Unit,
    private val onItemClick: (Client) -> Unit
) : RecyclerView.Adapter<ClientAdapter.ViewHolder>() {

    private var clients = listOf<Client>()

    fun submitList(list: List<Client>) {
        clients = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_client, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(clients[position])
    }

    override fun getItemCount() = clients.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameText: TextView = itemView.findViewById(R.id.textViewName)
        private val phoneText: TextView = itemView.findViewById(R.id.textViewPhone)
        private val goalText: TextView = itemView.findViewById(R.id.textViewGoal)
        private val injuriesText: TextView = itemView.findViewById(R.id.textViewInjuries)
        private val btnPersonal: Button = itemView.findViewById(R.id.buttonPersonal)
        private val btnGroup: Button = itemView.findViewById(R.id.buttonGroup)
        private val btnShare: Button = itemView.findViewById(R.id.buttonShare)
        private val btnDelete: Button = itemView.findViewById(R.id.buttonDelete)

        fun bind(client: Client) {
            nameText.text = client.fullName
            phoneText.text = client.phone
            goalText.text = "Цель: ${client.goal.ifEmpty { "Не указана" }}"

            if (client.injuries.isNotEmpty()) {
                injuriesText.text = "⚠️ ${client.injuries}"
                injuriesText.visibility = View.VISIBLE
            } else {
                injuriesText.visibility = View.GONE
            }

            btnPersonal.setOnClickListener { onPersonalClick(client) }
            btnGroup.setOnClickListener { onGroupClick(client) }
            btnShare.setOnClickListener { onShareClick(client) }
            btnDelete.setOnClickListener { onDeleteClick(client) }
            itemView.setOnClickListener { onItemClick(client) }
        }
    }
}