package com.example.habix.fragments

import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.habix.fragments.HydrationTrackerFragment
import com.example.habix.activities.MainActivity
import com.example.habix.fragments.MoodJournalFragment
import com.example.habix.R
import com.example.habix.fragments.ScreenBreakFragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * HomeFragment - Main dashboard/home screen fragment
 * Features:
 * - Personalized greeting with user name
 * - Today's progress overview cards
 * - Quick action buttons
 * - Data from SharedPreferences
 */
class HomeFragment : Fragment() {

    // UI Components
    private lateinit var tvGreeting: TextView
    private lateinit var tvUserName: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvHabitsCount: TextView
    private var tvMoodEmoji: TextView? = null
    private lateinit var tvWaterCount: TextView
    private lateinit var progressWater: ProgressBar
    private lateinit var progressHabits: ProgressBar

    private lateinit var btnAddHabit: MaterialButton
    private lateinit var btnLogMood: MaterialButton
    private lateinit var btnDrinkWater: MaterialButton
    private lateinit var btnViewDashboard: MaterialButton

    private lateinit var cardHabits: MaterialCardView
    private lateinit var cardMood: MaterialCardView
    private lateinit var cardHydration: MaterialCardView
    private lateinit var cardCounseling: MaterialCardView
    private lateinit var cardScreenTimer: MaterialCardView

    // SharedPreferences for data
    private lateinit var sharedPreferences: SharedPreferences

    // Data variables
    private var waterCount = 0
    private val maxWater = 10

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize SharedPreferences
        sharedPreferences = requireContext().getSharedPreferences("HabiX_Prefs", 0)

        // Initialize views
        initializeViews(view)

        // Setup click listeners
        setupClickListeners()

        // Load user data
        loadUserData()

        // Update progress
        updateProgress()
    }

    /**
     * Initialize all UI components
     */
    private fun initializeViews(view: View) {
        tvGreeting = view.findViewById(R.id.tv_greeting)
        tvUserName = view.findViewById(R.id.tv_user_name)
        tvDate = view.findViewById(R.id.tv_date)
        tvHabitsCount = view.findViewById(R.id.tv_habits_count)
        tvMoodEmoji = view.findViewById(R.id.tv_mood_emoji) // May be null if not in layout
        tvWaterCount = view.findViewById(R.id.tv_water_count)
        progressWater = view.findViewById(R.id.progress_water)
        progressHabits = view.findViewById(R.id.progress_habits)

        btnAddHabit = view.findViewById(R.id.btn_add_habit)
        btnLogMood = view.findViewById(R.id.btn_log_mood)
        btnDrinkWater = view.findViewById(R.id.btn_drink_water)
        btnViewDashboard = view.findViewById(R.id.btn_view_dashboard)

        cardHabits = view.findViewById(R.id.card_habits)
        cardMood = view.findViewById(R.id.card_mood)
        cardHydration = view.findViewById(R.id.card_hydration)
        cardCounseling = view.findViewById(R.id.card_counseling)
        cardScreenTimer = view.findViewById(R.id.card_screen_timer)
    }

    /**
     * Setup click listeners for buttons
     */
    private fun setupClickListeners() {
        btnAddHabit.setOnClickListener {
            (requireActivity() as MainActivity).showFragment(HabitsFragment())
        }

        btnLogMood.setOnClickListener {
            // Switch to mood fragment
            (requireActivity() as MainActivity).showFragment(MoodJournalFragment())
        }

        btnDrinkWater.setOnClickListener {
            drinkWater()
        }

        btnViewDashboard.setOnClickListener {
            // Switch to dashboard fragment
            (requireActivity() as MainActivity).showFragment(DashboardFragment())
        }

        // Card click listeners
        cardHabits.setOnClickListener {
            (requireActivity() as MainActivity).showFragment(HabitsFragment())
        }

        cardMood.setOnClickListener {
            (requireActivity() as MainActivity).showFragment(MoodJournalFragment())
        }

        cardHydration.setOnClickListener {
            (requireActivity() as MainActivity).showFragment(HydrationTrackerFragment())
        }

        cardCounseling.setOnClickListener {
            (requireActivity() as MainActivity).showFragment(CounselingTipsFragment())
        }

        cardScreenTimer.setOnClickListener {
            (requireActivity() as MainActivity).showFragment(ScreenBreakFragment())
        }
    }

    /**
     * Load user data from SharedPreferences
     */
    private fun loadUserData() {
        // Get current user
        val currentUser = sharedPreferences.getString("current_user", "User")
        tvUserName.text = currentUser ?: "User"

        // Set greeting based on time of day
        setGreeting()

        // Set current date
        val currentDate = SimpleDateFormat(
            "EEEE, MMMM dd, yyyy",
            Locale.getDefault()
        ).format(Date())
        tvDate.text = currentDate

        // Load water count
        waterCount = sharedPreferences.getInt("water_count_${getCurrentDate()}", 0)

        // Load today's mood
        val todayMood = sharedPreferences.getString("mood_${getCurrentDate()}", "😊")
        // Set mood emoji if view exists in layout
        tvMoodEmoji?.text = todayMood ?: "😊"
    }

    /**
     * Set greeting based on time of day
     */
    private fun setGreeting() {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)

        val greeting = when (hour) {
            in 5..11 -> "Good Morning"
            in 12..17 -> "Good Afternoon"
            in 18..21 -> "Good Evening"
            else -> "Good Night"
        }

        tvGreeting.text = greeting
    }

    /**
     * Update progress displays
     */
    private fun updateProgress() {
        // Update habits count and progress
        val completedHabits = sharedPreferences.getInt("completed_habits_${getCurrentDate()}", 0)
        val totalHabits = sharedPreferences.getInt("total_habits", 0)
        tvHabitsCount.text = "$completedHabits/$totalHabits"

        val habitProgress = if (totalHabits > 0) {
            (completedHabits * 100) / totalHabits
        } else {
            0
        }
        progressHabits.progress = habitProgress

        // Update water progress
        tvWaterCount.text = "$waterCount/$maxWater"
        val waterProgress = (waterCount * 100) / maxWater
        progressWater.progress = waterProgress
    }

    /**
     * Drink water action
     */
    private fun drinkWater() {
        if (waterCount < maxWater) {
            waterCount++
            sharedPreferences.edit()
                .putInt("water_count_${getCurrentDate()}", waterCount)
                .apply()

            updateProgress()
            Toast.makeText(context, "Great! Stay hydrated! 💧", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "You've reached your daily goal! 🎉", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Get current date as string
     */
    private fun getCurrentDate(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }
}