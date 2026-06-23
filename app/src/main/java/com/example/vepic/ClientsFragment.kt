package com.example.vepic

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vepic.adapters.ClientAdapter
import com.example.vepic.data.DataManager
import com.example.vepic.models.Client
import com.example.vepic.models.Training
import com.example.vepic.utils.DateUtils
import java.util.*

class ClientsFragment : Fragment(R.layout.fragment_clients) {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ClientAdapter
    private var clients = listOf<Client>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewClients)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = ClientAdapter(
            onPersonalClick = { client -> scheduleTraining(client, "PERSONAL") },
            onGroupClick = { client -> scheduleTraining(client, "GROUP") },
            onShareClick = { client -> shareClientInfo(client) },
            onDeleteClick = { client -> confirmDeleteClient(client) },
            onItemClick = { client -> showClientInfo(client) }
        )

        recyclerView.adapter = adapter
        loadClients()
    }

    private fun loadClients() {
        clients = DataManager.loadClients(requireContext())
        adapter.submitList(clients)
    }

    private fun confirmDeleteClient(client: Client) {
        AlertDialog.Builder(requireContext())
            .setTitle("🗑️ Удалить клиента?")
            .setMessage("Вы уверены, что хотите удалить ${client.fullName}?\nВсе тренировки клиента тоже будут удалены.")
            .setPositiveButton("Удалить") { _, _ ->
                DataManager.deleteClient(requireContext(), client.id)
                loadClients()
                Toast.makeText(requireContext(), "Клиент удалён", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    // ⭐ ИСПРАВЛЕННЫЙ МЕТОД: ТРЕНИРОВКИ СВЕРХУ, ТЕСТИРОВАНИЕ СНИЗУ
    private fun showClientInfo(client: Client) {
        val trainings = DataManager.loadTrainings(requireContext())
            .filter { it.clientId == client.id }
            .sortedByDescending { it.date }

        val abilitiesResult = getAbilitiesFromPrefs(client.id)

        val message = buildString {
            append("👤 ${client.fullName}\n")
            append("📞 ${client.phone}\n")
            append("🎯 Цель: ${client.goal.ifEmpty { "Не указана" }}\n")
            append("⚠️ Травмы: ${client.injuries.ifEmpty { "Нет" }}\n")
            append("💭 Пожелания: ${client.wishes.ifEmpty { "Нет" }}\n\n")

            // ⭐ 1. СНАЧАЛА ТРЕНИРОВКИ
            if (trainings.isNotEmpty()) {
                append("📋 ТРЕНИРОВКИ:\n")
                append("${"=".repeat(30)}\n")
                trainings.forEach { training ->
                    append("  📅 ${DateUtils.formatDateTime(training.date)}\n")
                    append("     ${if (training.type == "PERSONAL") "🏋️ Персональная" else "👥 ${training.groupName}"}\n")
                }
                append("\n")
            } else {
                append("📋 Нет записей о тренировках\n\n")
            }

            // ⭐ 2. ПОТОМ ТЕСТИРОВАНИЕ (ВНИЗУ)
            if (abilitiesResult.isNotEmpty()) {
                append("📊 РЕЗУЛЬТАТЫ ТЕСТИРОВАНИЯ:\n")
                append("${"=".repeat(30)}\n")
                abilitiesResult.forEach { (name, rating) ->
                    val stars = when (rating) {
                        1 -> "⭐"
                        2 -> "⭐⭐"
                        3 -> "⭐⭐⭐"
                        4 -> "⭐⭐⭐⭐"
                        5 -> "⭐⭐⭐⭐⭐"
                        else -> "❌"
                    }
                    append("  $name: $stars ($rating/5)\n")
                }
            } else {
                append("📊 Тестирование не пройдено")
            }
        }

        AlertDialog.Builder(requireContext())
            .setTitle("👤 Информация о клиенте")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .setNeutralButton("🔄 Пройти тест заново") { _, _ ->
                openAbilitiesTest(client.id, client.fullName)
            }
            .show()
    }

    private fun getAbilitiesFromPrefs(clientId: String): Map<String, Int> {
        val prefs = requireContext().getSharedPreferences("abilities_prefs", android.content.Context.MODE_PRIVATE)
        val json = prefs.getString("user_${clientId}_abilities", "") ?: ""

        if (json.isEmpty()) return emptyMap()

        return try {
            val cleaned = json.removeSurrounding("{", "}")
            if (cleaned.isEmpty()) return emptyMap()

            val result = mutableMapOf<String, Int>()
            cleaned.split(", ").forEach { pair ->
                val keyValue = pair.split("=")
                if (keyValue.size == 2) {
                    val key = keyValue[0]
                    val value = keyValue[1].toIntOrNull()
                    if (value != null && value > 0) {
                        result[key] = value
                    }
                }
            }
            result
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun showAddClientDialog() {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 20, 50, 20)
        }

        val nameInput = EditText(requireContext()).apply { hint = "ФИО" }
        val phoneInput = EditText(requireContext()).apply { hint = "Телефон" }
        val injuriesInput = EditText(requireContext()).apply { hint = "Травмы/проблемы" }
        val goalInput = EditText(requireContext()).apply { hint = "Цель" }
        val wishesInput = EditText(requireContext()).apply { hint = "Пожелания" }

        layout.addView(nameInput)
        layout.addView(phoneInput)
        layout.addView(injuriesInput)
        layout.addView(goalInput)
        layout.addView(wishesInput)

        AlertDialog.Builder(requireContext())
            .setTitle("➕ Новый клиент")
            .setView(layout)
            .setPositiveButton("Добавить") { _, _ ->
                val name = nameInput.text.toString().trim()
                if (name.isEmpty()) {
                    Toast.makeText(requireContext(), "Введите ФИО", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val client = Client(
                    fullName = name,
                    phone = phoneInput.text.toString().trim(),
                    injuries = injuriesInput.text.toString().trim(),
                    goal = goalInput.text.toString().trim(),
                    wishes = wishesInput.text.toString().trim()
                )

                val clientId = DataManager.addClient(requireContext(), client)
                loadClients()
                Toast.makeText(requireContext(), "Клиент добавлен", Toast.LENGTH_SHORT).show()

                openAbilitiesTest(clientId, client.fullName)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun openAbilitiesTest(clientId: String, clientName: String) {
        val intent = Intent(requireContext(), AbilitiesTestActivity::class.java)
        intent.putExtra(AbilitiesTestActivity.EXTRA_USER_ID, clientId)
        intent.putExtra(AbilitiesTestActivity.EXTRA_CLIENT_NAME, clientName)
        startActivity(intent)
    }

    private fun scheduleTraining(client: Client, type: String) {
        val calendar = Calendar.getInstance()

        android.app.DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                calendar.set(year, month, day)

                android.app.TimePickerDialog(
                    requireContext(),
                    { _, hour, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hour)
                        calendar.set(Calendar.MINUTE, minute)

                        if (type == "GROUP") {
                            val input = EditText(requireContext())
                            input.hint = "Название группы"
                            AlertDialog.Builder(requireContext())
                                .setTitle("👥 Групповое занятие")
                                .setView(input)
                                .setPositiveButton("OK") { _, _ ->
                                    saveTraining(client, calendar.timeInMillis, type, input.text.toString().trim())
                                }
                                .setNegativeButton("Отмена", null)
                                .show()
                        } else {
                            saveTraining(client, calendar.timeInMillis, type)
                        }
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun saveTraining(client: Client, date: Long, type: String, groupName: String = "") {
        val training = Training(
            clientId = client.id,
            clientName = client.fullName,
            date = date,
            type = type,
            groupName = groupName
        )

        DataManager.addTraining(requireContext(), training)

        val message = if (type == "PERSONAL") {
            "${client.fullName}, у вас персональная тренировка ${DateUtils.formatDateTime(date)}"
        } else {
            "${client.fullName}, у вас групповое занятие \"$groupName\" ${DateUtils.formatDateTime(date)}"
        }

        Toast.makeText(requireContext(), "✅ Записано!", Toast.LENGTH_SHORT).show()

        AlertDialog.Builder(requireContext())
            .setTitle("📤 Поделиться")
            .setMessage(message)
            .setPositiveButton("Поделиться") { _, _ ->
                shareText(message)
            }
            .setNegativeButton("Закрыть", null)
            .show()
    }

    private fun shareClientInfo(client: Client) {
        val info = """
            👤 ${client.fullName}
            📞 ${client.phone}
            🎯 Цель: ${client.goal.ifEmpty { "Не указана" }}
            ⚠️ Травмы: ${client.injuries.ifEmpty { "Нет" }}
            💭 Пожелания: ${client.wishes.ifEmpty { "Нет" }}
        """.trimIndent()
        shareText(info)
    }

    private fun shareText(text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, "Поделиться"))
    }
}