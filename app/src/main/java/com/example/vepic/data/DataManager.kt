package com.example.vepic.data

import android.content.Context
import com.example.vepic.models.Client
import com.example.vepic.models.Training
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.util.UUID

object DataManager {

    private const val CLIENTS_FILE = "clients.json"
    private const val TRAININGS_FILE = "trainings.json"
    private val gson = Gson()

    // ========== CLIENTS ==========

    fun saveClients(context: Context, clients: List<Client>) {
        val json = gson.toJson(clients)
        context.openFileOutput(CLIENTS_FILE, Context.MODE_PRIVATE).use {
            it.write(json.toByteArray())
        }
    }

    fun loadClients(context: Context): List<Client> {
        val file = File(context.filesDir, CLIENTS_FILE)
        if (!file.exists()) return emptyList()

        val json = file.readText()
        val type = object : TypeToken<List<Client>>() {}.type
        return gson.fromJson(json, type)
    }

    // ⭐ ИЗМЕНЕНО: теперь возвращает ID клиента (String)
    fun addClient(context: Context, client: Client): String {
        val clients = loadClients(context).toMutableList()
        // Генерируем уникальный ID, если его нет
        val newClient = if (client.id.isEmpty()) {
            client.copy(id = UUID.randomUUID().toString())
        } else {
            client
        }
        clients.add(newClient)
        saveClients(context, clients)
        return newClient.id // Возвращаем ID
    }

    fun updateClient(context: Context, client: Client) {
        val clients = loadClients(context).toMutableList()
        val index = clients.indexOfFirst { it.id == client.id }
        if (index != -1) {
            clients[index] = client
            saveClients(context, clients)
        }
    }

    fun deleteClient(context: Context, clientId: String) {
        val clients = loadClients(context).filter { it.id != clientId }
        saveClients(context, clients)

        val trainings = loadTrainings(context).filter { it.clientId != clientId }
        saveTrainings(context, trainings)
    }

    // ========== TRAININGS ==========

    fun saveTrainings(context: Context, trainings: List<Training>) {
        val json = gson.toJson(trainings)
        context.openFileOutput(TRAININGS_FILE, Context.MODE_PRIVATE).use {
            it.write(json.toByteArray())
        }
    }

    fun loadTrainings(context: Context): List<Training> {
        val file = File(context.filesDir, TRAININGS_FILE)
        if (!file.exists()) return emptyList()

        val json = file.readText()
        val type = object : TypeToken<List<Training>>() {}.type
        return gson.fromJson(json, type)
    }

    fun addTraining(context: Context, training: Training) {
        val trainings = loadTrainings(context).toMutableList()
        trainings.add(training)
        saveTrainings(context, trainings)
    }

    fun getTrainingsForDate(context: Context, date: Long): List<Training> {
        val start = getStartOfDay(date)
        val end = getEndOfDay(date)
        return loadTrainings(context).filter { it.date in start..end }
    }

    private fun getStartOfDay(timestamp: Long): Long {
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun getEndOfDay(timestamp: Long): Long {
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = timestamp
        cal.set(java.util.Calendar.HOUR_OF_DAY, 23)
        cal.set(java.util.Calendar.MINUTE, 59)
        cal.set(java.util.Calendar.SECOND, 59)
        cal.set(java.util.Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }
}