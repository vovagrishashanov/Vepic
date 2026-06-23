package com.example.vepic

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vepic.adapters.AbilitiesRatingAdapter
import com.example.vepic.models.AbilityWithRating

class AbilitiesTestActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AbilitiesRatingAdapter
    private lateinit var textViewClientName: TextView
    private lateinit var textViewProgress: TextView
    private lateinit var buttonSave: Button
    private lateinit var buttonSkip: Button

    private var userId: String = ""
    private var clientName: String = ""
    private val abilitiesList = mutableListOf<AbilityWithRating>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_abilities_test)

        userId = intent.getStringExtra("user_id") ?: ""
        clientName = intent.getStringExtra("client_name") ?: "Клиент"

        recyclerView = findViewById(R.id.recyclerViewAbilities)
        textViewClientName = findViewById(R.id.textViewClientName)
        textViewProgress = findViewById(R.id.textViewProgress)
        buttonSave = findViewById(R.id.buttonSave)
        buttonSkip = findViewById(R.id.buttonSkip)

        textViewClientName.text = "Клиент: $clientName"

        loadAbilities()

        adapter = AbilitiesRatingAdapter(abilitiesList) { _, _ ->
            updateProgress()
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        updateProgress()

        buttonSave.setOnClickListener {
            saveAbilities()
        }

        buttonSkip.setOnClickListener {
            finish()
        }
    }

    private fun loadAbilities() {
        val exercises = listOf(
            "Half Squat",
            "Full squat",
            "Heel Raise",
            "Goal Post",
            "Long Sit",
            "Seated Hip Abduction",
            "Z-Sitting",
            "Roll Up",
            "Hundred",
            "Side Lift",
            "Push Up",
            "Superman",
            "Prone Shoulder Flexion",
            "Prone Press Up",
            "Prone Knee Bent"
        )

        abilitiesList.clear()
        exercises.forEachIndexed { index, name ->
            abilitiesList.add(AbilityWithRating(index + 1, name, 0))
        }
    }

    private fun updateProgress() {
        val rated = abilitiesList.count { it.rating > 0 }
        textViewProgress.text = "$rated/${abilitiesList.size}"
    }

    private fun saveAbilities() {
        val rated = abilitiesList.filter { it.rating > 0 }
        val total = abilitiesList.size
        val ratedCount = rated.size

        // ⭐ Проверяем, все ли упражнения оценены
        if (ratedCount < total) {
            Toast.makeText(
                this,
                "⚠️ Оценено только $ratedCount из $total упражнений!\nПрокрутите список и оцените все.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        saveToSharedPreferences(rated)

        val avg = rated.map { it.rating }.average()

        Toast.makeText(
            this,
            "✅ Оценено $total упражнений!\nСредний балл: ${String.format("%.1f", avg)}",
            Toast.LENGTH_LONG
        ).show()

        finish()
    }

    private fun saveToSharedPreferences(selected: List<AbilityWithRating>) {
        val prefs = getSharedPreferences("abilities_prefs", MODE_PRIVATE)
        val editor = prefs.edit()

        val ratingsMap = selected.associate { it.name to it.rating }
        val json = ratingsMap.toString()
        editor.putString("user_${userId}_abilities", json)
        editor.apply()
    }

    companion object {
        const val EXTRA_USER_ID = "user_id"
        const val EXTRA_CLIENT_NAME = "client_name"
    }
}