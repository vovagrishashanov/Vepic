package com.example.vepic.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vepic.R
import com.example.vepic.models.Ability

class AbilitiesAdapter(
    private var abilities: List<Ability>,
    private val onItemChecked: (Ability, Boolean) -> Unit
) : RecyclerView.Adapter<AbilitiesAdapter.AbilityViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AbilityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ability, parent, false)
        return AbilityViewHolder(view)
    }

    override fun onBindViewHolder(holder: AbilityViewHolder, position: Int) {
        val ability = abilities[position]
        holder.bind(ability, onItemChecked)
    }

    override fun getItemCount(): Int = abilities.size

    class AbilityViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textViewName: TextView = itemView.findViewById(R.id.textViewAbilityName)
        private val textViewNumber: TextView = itemView.findViewById(R.id.textViewAbilityNumber)
        private val checkBox: CheckBox = itemView.findViewById(R.id.checkBoxAbility)

        fun bind(ability: Ability, onItemChecked: (Ability, Boolean) -> Unit) {
            textViewName.text = ability.name
            textViewNumber.text = "#${ability.id}"
            checkBox.isChecked = ability.isChecked

            checkBox.setOnCheckedChangeListener { _, isChecked ->
                ability.isChecked = isChecked
                onItemChecked(ability, isChecked)
            }

            itemView.setOnClickListener {
                checkBox.isChecked = !checkBox.isChecked
            }
        }
    }
}