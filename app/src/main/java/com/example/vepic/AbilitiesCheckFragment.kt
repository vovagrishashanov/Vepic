package com.example.vepic

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.vepic.adapters.AbilitiesAdapter
import com.example.vepic.models.Ability

class AbilitiesCheckFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AbilitiesAdapter
    private lateinit var textViewSelectedCount: TextView
    private lateinit var textViewSelectAll: TextView
    private lateinit var buttonSave: Button
    private lateinit var buttonSkip: Button

    private var userId: String = ""
    private val abilitiesList = mutableListOf<Ability>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_abilities_check, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            userId = it.getString("user_id", "")
        }

        recyclerView = view.findViewById(R.id.recyclerViewAbilities)
        textViewSelectedCount = view.findViewById(R.id.textViewSelectedCount)
        textViewSelectAll = view.findViewById(R.id.textViewSelectAll)
        buttonSave = view.findViewById(R.id.buttonSaveAbilities)
        buttonSkip = view.findViewById(R.id.buttonSkip)

        loadAbilities()

        adapter = AbilitiesAdapter(abilitiesList) { _, _ ->
            updateSelectedCount()
        }
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = adapter

        updateSelectedCount()

        textViewSelectAll.setOnClickListener {
            toggleSelectAll()
        }

        buttonSave.setOnClickListener {
            saveAbilities()
        }

        buttonSkip.setOnClickListener {
            navigateToNextScreen()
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
            abilitiesList.add(Ability(index + 1, name, false))
        }
    }

    private fun updateSelectedCount() {
        val selected = abilitiesList.count { it.isChecked }
        textViewSelectedCount.text = "Выбрано: $selected из ${abilitiesList.size}"

        if (selected == abilitiesList.size) {
            textViewSelectAll.text = "Снять все"
        } else {
            textViewSelectAll.text = "Выбрать все"
        }
    }

    private fun toggleSelectAll() {
        val allChecked = abilitiesList.all { it.isChecked }
        abilitiesList.forEach { it.isChecked = !allChecked }
        adapter.notifyDataSetChanged()
        updateSelectedCount()
    }

    private fun saveAbilities() {
        val selected = abilitiesList.filter { it.isChecked }

        if (selected.isEmpty()) {
            Toast.makeText(context, "Вы не выбрали ни одного упражнения", Toast.LENGTH_SHORT).show()
            return
        }

        saveToSharedPreferences(selected)

        Toast.makeText(
            context,
            "Сохранено ${selected.size} упражнений!",
            Toast.LENGTH_SHORT
        ).show()

        navigateToNextScreen()
    }

    private fun saveToSharedPreferences(selected: List<Ability>) {
        val prefs = requireContext().getSharedPreferences("abilities_prefs", android.content.Context.MODE_PRIVATE)
        val editor = prefs.edit()

        val abilityNames = selected.map { it.name }
        editor.putString("user_${userId}_abilities", abilityNames.joinToString(","))
        editor.apply()
    }

    private fun navigateToNextScreen() {
        parentFragmentManager.popBackStack()
    }

    companion object {
        fun newInstance(userId: String): AbilitiesCheckFragment {
            val fragment = AbilitiesCheckFragment()
            val args = Bundle()
            args.putString("user_id", userId)
            fragment.arguments = args
            return fragment
        }
    }
}