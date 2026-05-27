package com.example.habix.fragments

import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habix.models.Habit
import com.example.habix.adapters.HabitAdapter
import com.example.habix.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class HabitsFragment : Fragment() {

    private lateinit var recyclerHabits: RecyclerView
    private lateinit var fabAddHabit: FloatingActionButton
    private lateinit var layoutEmptyState: View
    private lateinit var tvTodayProgress: TextView
    private lateinit var progressToday: ProgressBar

    private lateinit var habitAdapter: HabitAdapter
    private val habits = mutableListOf<Habit>()

    private lateinit var sharedPreferences: SharedPreferences
    private val gson: Gson = Gson()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_habits, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferences = requireContext().getSharedPreferences("HabiX_Prefs", 0)

        initializeViews(view)
        setupRecyclerView()
        setupClickListeners()
        loadHabits()
    }

    private fun initializeViews(view: View) {
        recyclerHabits = view.findViewById(R.id.recycler_habits)
        fabAddHabit = view.findViewById(R.id.fab_add_habit)
        layoutEmptyState = view.findViewById(R.id.layout_empty_state)
        tvTodayProgress = view.findViewById(R.id.tv_today_progress)
        progressToday = view.findViewById(R.id.progress_today)
    }

    private fun setupRecyclerView() {
        habitAdapter = HabitAdapter(
            habits = habits,
            onHabitToggle = { habit, isCompleted ->
                toggleHabitCompletion(habit, isCompleted)
            },
            onHabitEdit = { habit ->
                showHabitDialog(habit)
            },
            onHabitDelete = { habit ->
                showDeleteConfirmation(habit)
            }
        )

        recyclerHabits.layoutManager = LinearLayoutManager(requireContext())
        recyclerHabits.adapter = habitAdapter
    }

    private fun setupClickListeners() {
        fabAddHabit.setOnClickListener {
            showHabitDialog()
        }
    }

    private fun loadHabits() {
        val habitsJson = sharedPreferences.getString("habits", null)
        if (habitsJson != null) {
            val type = object : TypeToken<List<Habit>>() {}.type
            val savedHabits: List<Habit> = gson.fromJson(habitsJson, type)
            habits.clear()
            habits.addAll(savedHabits)
        }

        updateUI()
    }

    private fun saveHabits() {
        val habitsJson = gson.toJson(habits)
        sharedPreferences.edit()
            .putString("habits", habitsJson)
            .apply()
    }

    private fun updateUI() {
        habitAdapter.updateHabits(habits)

        if (habits.isEmpty()) {
            recyclerHabits.visibility = View.GONE
            layoutEmptyState.visibility = View.VISIBLE
        } else {
            recyclerHabits.visibility = View.VISIBLE
            layoutEmptyState.visibility = View.GONE
        }

        updateProgress()
    }

    private fun updateProgress() {
        val completedToday = habits.count { it.isCompletedToday }
        val totalHabits = habits.size

        tvTodayProgress.text = "$completedToday/$totalHabits"

        val progress = if (totalHabits > 0) {
            (completedToday * 100) / totalHabits
        } else {
            0
        }

        progressToday.progress = progress

        updateHomeScreenData(completedToday, totalHabits)
    }

    private fun updateHomeScreenData(completed: Int, total: Int) {
        val currentDate = Habit.Companion.getCurrentDate()
        sharedPreferences.edit()
            .putInt("completed_habits_$currentDate", completed)
            .putInt("total_habits", total)
            .apply()
    }

    private fun toggleHabitCompletion(habit: Habit, isCompleted: Boolean) {
        val habitIndex = habits.indexOfFirst { it.id == habit.id }
        if (habitIndex != -1) {
            val updatedHabit = if (isCompleted) {
                val currentDate = Habit.Companion.getCurrentDate()
                val newCompletedDates = habit.completedDates + currentDate
                habit.copy(
                    isCompletedToday = true,
                    completedDates = newCompletedDates
                )
            } else {
                val currentDate = Habit.Companion.getCurrentDate()
                val newCompletedDates = habit.completedDates - currentDate
                habit.copy(
                    isCompletedToday = false,
                    completedDates = newCompletedDates
                )
            }

            habits[habitIndex] = updatedHabit
            saveHabits()
            updateUI()

            val message = if (isCompleted) "Great job! ✅" else "Habit unchecked"
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showHabitDialog(habit: Habit? = null) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_habit, null)
        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        val etName = dialogView.findViewById<TextInputEditText>(R.id.et_habit_name)
        val etDescription = dialogView.findViewById<TextInputEditText>(R.id.et_habit_description)
        val actvCategory = dialogView.findViewById<AutoCompleteTextView>(R.id.actv_habit_category)
        val btnSave = dialogView.findViewById<MaterialButton>(R.id.btn_save)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btn_cancel)

        val categories = listOf("Health", "Work", "Personal", "Social", "Hobbies", "Other")
        val categoryAdapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        actvCategory.setAdapter(categoryAdapter)

        if (habit != null) {
            etName.setText(habit.name)
            etDescription.setText(habit.description)
            actvCategory.setText(habit.category, false)
        } else {
            actvCategory.setText("Other", false)
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val category = actvCategory.text.toString().trim()

            if (name.isNotEmpty()) {
                if (habit != null) {
                    editHabit(habit, name, description, category)
                } else {
                    addHabit(name, description, category)
                }
                dialog.dismiss()
            } else {
                Toast.makeText(context, "Please enter a habit name", Toast.LENGTH_SHORT).show()
            }
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun addHabit(name: String, description: String, category: String) {
        val newHabit = Habit(
            name = name,
            description = description,
            category = category
        )

        habits.add(newHabit)
        saveHabits()
        updateUI()

        Toast.makeText(context, "Habit added! 🎯", Toast.LENGTH_SHORT).show()
    }

    private fun editHabit(habit: Habit, name: String, description: String, category: String) {
        val habitIndex = habits.indexOfFirst { it.id == habit.id }
        if (habitIndex != -1) {
            val updatedHabit = habit.copy(
                name = name,
                description = description,
                category = category
            )

            habits[habitIndex] = updatedHabit
            saveHabits()
            updateUI()

            Toast.makeText(context, "Habit updated! ✏️", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDeleteConfirmation(habit: Habit) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete \"${habit.name}\"?")
            .setPositiveButton("Delete") { _, _ ->
                deleteHabit(habit)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteHabit(habit: Habit) {
        habits.removeAll { it.id == habit.id }
        saveHabits()
        updateUI()

        Toast.makeText(context, "Habit deleted", Toast.LENGTH_SHORT).show()
    }
}