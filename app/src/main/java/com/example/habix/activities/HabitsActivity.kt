package com.example.habix.activities

import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habix.models.Habit
import com.example.habix.R
import com.example.habix.adapters.HabitAdapter
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * HabitsActivity - Main habit tracking screen
 * Features:
 * - Add, edit, delete habits
 * - Mark habits as complete/incomplete
 * - Progress tracking and statistics
 * - Data persistence using SharedPreferences
 */
class HabitsActivity : AppCompatActivity() {

    // UI Components
    private lateinit var recyclerHabits: RecyclerView
    private lateinit var fabAddHabit: FloatingActionButton
    private lateinit var layoutEmptyState: View
    private lateinit var tvTodayProgress: TextView
    private lateinit var progressToday: ProgressBar

    // Adapter and data
    private lateinit var habitAdapter: HabitAdapter
    private val habits = mutableListOf<Habit>()

    // SharedPreferences
    private lateinit var sharedPreferences: SharedPreferences
    private val gson: Gson = Gson()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_habits)

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("HabiX_Prefs", MODE_PRIVATE)

        // Initialize views
        initializeViews()

        // Setup RecyclerView
        setupRecyclerView()

        // Setup click listeners
        setupClickListeners()

        // Load habits
        loadHabits()
    }

    /**
     * Initialize all UI components
     */
    private fun initializeViews() {
        recyclerHabits = findViewById(R.id.recycler_habits)
        fabAddHabit = findViewById(R.id.fab_add_habit)
        layoutEmptyState = findViewById(R.id.layout_empty_state)
        tvTodayProgress = findViewById(R.id.tv_today_progress)
        progressToday = findViewById(R.id.progress_today)

        // Setup back button
        findViewById<ImageView>(R.id.btn_back).setOnClickListener {
            finish()
        }
    }

    /**
     * Setup RecyclerView with adapter
     */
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

        recyclerHabits.layoutManager = LinearLayoutManager(this)
        recyclerHabits.adapter = habitAdapter
    }

    /**
     * Setup click listeners
     */
    private fun setupClickListeners() {
        fabAddHabit.setOnClickListener {
            showHabitDialog()
        }
    }

    /**
     * Load habits from SharedPreferences
     */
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

    /**
     * Save habits to SharedPreferences
     */
    private fun saveHabits() {
        val habitsJson = gson.toJson(habits)
        sharedPreferences.edit()
            .putString("habits", habitsJson)
            .apply()
    }

    /**
     * Update UI based on current data
     */
    private fun updateUI() {
        habitAdapter.updateHabits(habits)

        // Show/hide empty state
        if (habits.isEmpty()) {
            recyclerHabits.visibility = View.GONE
            layoutEmptyState.visibility = View.VISIBLE
        } else {
            recyclerHabits.visibility = View.VISIBLE
            layoutEmptyState.visibility = View.GONE
        }

        // Update progress
        updateProgress()
    }

    /**
     * Update today's progress
     */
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

        // Update home screen data
        updateHomeScreenData(completedToday, totalHabits)
    }

    /**
     * Update home screen data in SharedPreferences
     */
    private fun updateHomeScreenData(completed: Int, total: Int) {
        val currentDate = Habit.Companion.getCurrentDate()
        sharedPreferences.edit()
            .putInt("completed_habits_$currentDate", completed)
            .putInt("total_habits", total)
            .apply()
    }

    /**
     * Toggle habit completion
     */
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

            // Show feedback
            val message = if (isCompleted) {
                getString(R.string.habit_completed)
            } else {
                getString(R.string.habit_incomplete)
            }
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Show habit dialog for add/edit
     */
    private fun showHabitDialog(habit: Habit? = null) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_habit, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        // Initialize dialog views
        val etName = dialogView.findViewById<TextInputEditText>(R.id.et_habit_name)
        val etDescription = dialogView.findViewById<TextInputEditText>(R.id.et_habit_description)
        val actvCategory = dialogView.findViewById<AutoCompleteTextView>(R.id.actv_habit_category)
        val btnSave = dialogView.findViewById<MaterialButton>(R.id.btn_save)
        val btnCancel = dialogView.findViewById<MaterialButton>(R.id.btn_cancel)

        // Setup category dropdown
        val categories = listOf(
            getString(R.string.category_health),
            getString(R.string.category_work),
            getString(R.string.category_personal),
            getString(R.string.category_social),
            getString(R.string.category_hobbies),
            getString(R.string.category_other)
        )

        val categoryAdapter =
            ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categories)
        actvCategory.setAdapter(categoryAdapter)

        // Pre-fill if editing
        if (habit != null) {
            etName.setText(habit.name)
            etDescription.setText(habit.description)
            actvCategory.setText(habit.category, false)
        } else {
            actvCategory.setText(getString(R.string.category_other), false)
        }

        // Setup click listeners
        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val description = etDescription.text.toString().trim()
            val category = actvCategory.text.toString().trim()

            if (validateHabitInput(name)) {
                if (habit != null) {
                    // Edit existing habit
                    editHabit(habit, name, description, category)
                } else {
                    // Add new habit
                    addHabit(name, description, category)
                }
                dialog.dismiss()
            }
        }

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    /**
     * Validate habit input
     */
    private fun validateHabitInput(name: String): Boolean {
        return when {
            name.isEmpty() -> {
                Toast.makeText(this, getString(R.string.error_habit_name_required), Toast.LENGTH_SHORT).show()
                false
            }
            name.length < 2 -> {
                Toast.makeText(this, getString(R.string.error_habit_name_too_short), Toast.LENGTH_SHORT).show()
                false
            }
            name.length > 50 -> {
                Toast.makeText(this, getString(R.string.error_habit_name_too_long), Toast.LENGTH_SHORT).show()
                false
            }
            else -> true
        }
    }

    /**
     * Add new habit
     */
    private fun addHabit(name: String, description: String, category: String) {
        val newHabit = Habit(
            name = name,
            description = description,
            category = category
        )

        habits.add(newHabit)
        saveHabits()
        updateUI()

        Toast.makeText(this, getString(R.string.habit_saved), Toast.LENGTH_SHORT).show()
    }

    /**
     * Edit existing habit
     */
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

            Toast.makeText(this, getString(R.string.habit_saved), Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Show delete confirmation dialog
     */
    private fun showDeleteConfirmation(habit: Habit) {
        AlertDialog.Builder(this)
            .setTitle("Delete Habit")
            .setMessage("Are you sure you want to delete \"${habit.name}\"?")
            .setPositiveButton("Delete") { _, _ ->
                deleteHabit(habit)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Delete habit
     */
    private fun deleteHabit(habit: Habit) {
        habits.removeAll { it.id == habit.id }
        saveHabits()
        updateUI()

        Toast.makeText(this, getString(R.string.habit_deleted), Toast.LENGTH_SHORT).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}