package com.example.habix.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.habix.models.Habit
import com.example.habix.R
import com.google.android.material.card.MaterialCardView
import com.google.android.material.checkbox.MaterialCheckBox

class HabitAdapter(
    private var habits: List<Habit>,
    private val onHabitToggle: (Habit, Boolean) -> Unit,
    private val onHabitEdit: (Habit) -> Unit,
    private val onHabitDelete: (Habit) -> Unit
) : RecyclerView.Adapter<HabitAdapter.HabitViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HabitViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_habit, parent, false)
        return HabitViewHolder(view)
    }

    override fun onBindViewHolder(holder: HabitViewHolder, position: Int) {
        holder.bind(habits[position])
    }

    override fun getItemCount(): Int = habits.size

    fun updateHabits(newHabits: List<Habit>) {
        habits = newHabits
        notifyDataSetChanged()
    }

    inner class HabitViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: MaterialCardView = itemView.findViewById(R.id.card_habit)
        private val tvName: TextView = itemView.findViewById(R.id.tv_habit_name)
        private val tvDescription: TextView = itemView.findViewById(R.id.tv_habit_description)
        private val tvCategory: TextView = itemView.findViewById(R.id.tv_habit_category)
        private val cbCompleted: MaterialCheckBox = itemView.findViewById(R.id.cb_habit_completed)
        private val btnEdit: ImageView = itemView.findViewById(R.id.btn_edit_habit)
        private val btnDelete: ImageView = itemView.findViewById(R.id.btn_delete_habit)

        fun bind(habit: Habit) {
            tvName.text = habit.name
            tvDescription.text = habit.description
            tvCategory.text = habit.category
            cbCompleted.isChecked = habit.isCompletedToday

            cbCompleted.setOnCheckedChangeListener { _, isChecked ->
                onHabitToggle(habit, isChecked)
            }
            btnEdit.setOnClickListener { onHabitEdit(habit) }
            btnDelete.setOnClickListener { onHabitDelete(habit) }
            cardView.setOnClickListener { cbCompleted.isChecked = !cbCompleted.isChecked }
        }
    }
}