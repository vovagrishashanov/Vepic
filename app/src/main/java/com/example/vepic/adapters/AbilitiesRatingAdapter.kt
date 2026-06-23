package com.example.vepic.adapters

import android.util.SparseArray
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vepic.R
import com.example.vepic.models.AbilityWithRating

class AbilitiesRatingAdapter(
    private var abilities: List<AbilityWithRating>,
    private val onRatingChanged: (AbilityWithRating, Int) -> Unit
) : RecyclerView.Adapter<AbilitiesRatingAdapter.ViewHolder>() {

    // ⭐ Сохраняем состояния отдельно
    private val ratings = SparseArray<Int>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ability_with_rating, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ability = abilities[position]

        // ⭐ Восстанавливаем сохранённую оценку
        val savedRating = ratings.get(position, ability.rating)
        ability.rating = savedRating

        holder.bind(ability, position) { rating ->
            // ⭐ Сохраняем оценку при изменении
            ratings.put(position, rating)
            ability.rating = rating
            onRatingChanged(ability, rating)
        }
    }

    override fun getItemCount(): Int = abilities.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textViewName: TextView = itemView.findViewById(R.id.textViewAbilityName)
        private val radioGroup: RadioGroup = itemView.findViewById(R.id.radioGroupRating)
        private val radio1: RadioButton = itemView.findViewById(R.id.radio1)
        private val radio2: RadioButton = itemView.findViewById(R.id.radio2)
        private val radio3: RadioButton = itemView.findViewById(R.id.radio3)
        private val radio4: RadioButton = itemView.findViewById(R.id.radio4)
        private val radio5: RadioButton = itemView.findViewById(R.id.radio5)

        private var currentPosition: Int = -1
        private var onRatingChangedListener: ((Int) -> Unit)? = null

        init {
            radioGroup.setOnCheckedChangeListener { _, checkedId ->
                val rating = when (checkedId) {
                    R.id.radio1 -> 1
                    R.id.radio2 -> 2
                    R.id.radio3 -> 3
                    R.id.radio4 -> 4
                    R.id.radio5 -> 5
                    else -> 0
                }
                onRatingChangedListener?.invoke(rating)
            }
        }

        fun bind(ability: AbilityWithRating, position: Int, onRatingChanged: (Int) -> Unit) {
            currentPosition = position
            this.onRatingChangedListener = onRatingChanged

            textViewName.text = "${ability.id}. ${ability.name}"

            // ⭐ Временно отключаем слушатель
            radioGroup.setOnCheckedChangeListener(null)

            when (ability.rating) {
                1 -> radio1.isChecked = true
                2 -> radio2.isChecked = true
                3 -> radio3.isChecked = true
                4 -> radio4.isChecked = true
                5 -> radio5.isChecked = true
                else -> radioGroup.clearCheck()
            }

            // ⭐ Включаем слушатель обратно
            radioGroup.setOnCheckedChangeListener { _, checkedId ->
                val rating = when (checkedId) {
                    R.id.radio1 -> 1
                    R.id.radio2 -> 2
                    R.id.radio3 -> 3
                    R.id.radio4 -> 4
                    R.id.radio5 -> 5
                    else -> 0
                }
                onRatingChangedListener?.invoke(rating)
            }
        }
    }
}