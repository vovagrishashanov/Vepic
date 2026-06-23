package com.example.vepic

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vepic.adapters.TrainingAdapter
import com.example.vepic.data.DataManager
import com.example.vepic.models.Training
import com.example.vepic.utils.DateUtils
import java.util.*

class CalendarFragment : Fragment(R.layout.fragment_calendar) {

    private lateinit var textViewDate: TextView
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TrainingAdapter
    private var currentDate = Calendar.getInstance()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        textViewDate = view.findViewById(R.id.textViewDate)
        recyclerView = view.findViewById(R.id.recyclerViewTrainings)

        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        loadTrainings()

        view.findViewById<View>(R.id.buttonPrevDay).setOnClickListener {
            currentDate.add(Calendar.DAY_OF_MONTH, -1)
            updateDateDisplay()
            loadTrainings()
        }

        view.findViewById<View>(R.id.buttonNextDay).setOnClickListener {
            currentDate.add(Calendar.DAY_OF_MONTH, 1)
            updateDateDisplay()
            loadTrainings()
        }

        updateDateDisplay()
    }

    private fun updateDateDisplay() {
        textViewDate.text = DateUtils.formatDate(currentDate.timeInMillis)
    }

    private fun loadTrainings() {
        val clients = DataManager.loadClients(requireContext())
        val trainings = DataManager.getTrainingsForDate(requireContext(), currentDate.timeInMillis)

        adapter = TrainingAdapter(
            clients = clients,
            onRemindClick = { training ->
                Toast.makeText(requireContext(), "Напоминание: ${training.clientName}", Toast.LENGTH_SHORT).show()
            },
            onShareClick = { training ->
                shareTraining(training)
            },
            onDeleteClick = { training ->
                confirmDeleteTraining(training)
            }
        )

        recyclerView.adapter = adapter
        adapter.submitList(trainings)
    }

    private fun confirmDeleteTraining(training: Training) {
        AlertDialog.Builder(requireContext())
            .setTitle("🗑️ Удалить тренировку?")
            .setMessage("Вы уверены, что хотите удалить тренировку ${training.clientName}?")
            .setPositiveButton("Удалить") { _, _ ->
                val trainings = DataManager.loadTrainings(requireContext())
                    .filter { it.id != training.id }
                DataManager.saveTrainings(requireContext(), trainings)
                loadTrainings()
                Toast.makeText(requireContext(), "Тренировка удалена", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun shareTraining(training: Training) {
        val message = """
            🏋️ Тренировка Vepic
            
            👤 ${training.clientName}
            📅 ${DateUtils.formatDateTime(training.date)}
            📌 ${if (training.type == "PERSONAL") "Персональная" else "Групповая: ${training.groupName}"}
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        startActivity(Intent.createChooser(intent, "Поделиться"))
    }
}