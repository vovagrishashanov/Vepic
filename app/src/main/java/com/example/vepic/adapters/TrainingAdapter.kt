package com.example.vepic.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vepic.R
import com.example.vepic.models.Client
import com.example.vepic.models.Training
import com.example.vepic.utils.DateUtils

class TrainingAdapter(
    private val clients: List<Client>,
    private val onRemindClick: (Training) -> Unit,
    private val onShareClick: (Training) -> Unit,
    private val onDeleteClick: (Training) -> Unit
) : RecyclerView.Adapter<TrainingAdapter.ViewHolder>() {

    private var trainings = listOf<Training>()

    fun submitList(list: List<Training>) {
        trainings = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_training, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(trainings[position])
    }

    override fun getItemCount() = trainings.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameText: TextView = itemView.findViewById(R.id.textViewClientName)
        private val timeText: TextView = itemView.findViewById(R.id.textViewTime)
        private val typeText: TextView = itemView.findViewById(R.id.textViewType)
        private val btnRemind: ImageButton = itemView.findViewById(R.id.buttonRemind)
        private val btnShare: ImageButton = itemView.findViewById(R.id.buttonShareTraining)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.buttonDeleteTraining)

        fun bind(training: Training) {
            val client = clients.find { it.id == training.clientId }
            nameText.text = client?.fullName ?: training.clientName
            timeText.text = DateUtils.formatDateTime(training.date)

            typeText.text = if (training.type == "PERSONAL") {
                "🏋️ Персональная"
            } else {
                "👥 ${training.groupName.ifEmpty { "Групповая" }}"
            }

            btnRemind.setOnClickListener { onRemindClick(training) }
            btnShare.setOnClickListener { onShareClick(training) }
            btnDelete.setOnClickListener { onDeleteClick(training) }
        }
    }
}