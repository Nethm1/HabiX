package com.example.habix.fragments

import android.content.SharedPreferences
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.habix.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * FocusProductivityFragment - Focus and meditation timer
 * Features:
 * - Timer functionality (15, 25, 30 minutes)
 * - Start/Stop/Reset buttons
 * - Circular progress indicator
 * - Breathing animation
 * - Session history tracking
 * - Data persistence using SharedPreferences
 */
class FocusProductivityFragment : Fragment() {

    // UI Components
    private lateinit var progressCircular: CircularProgressIndicator
    private lateinit var tvTimer: TextView
    private lateinit var tvSessionType: TextView
    private lateinit var btnStart: MaterialButton
    private lateinit var btnStop: MaterialButton
    private lateinit var btnReset: MaterialButton
    private lateinit var btn15Min: MaterialButton
    private lateinit var btn25Min: MaterialButton
    private lateinit var btn30Min: MaterialButton
    private lateinit var ivBreathing: ImageView
    private lateinit var tvMotivation: TextView

    // SharedPreferences
    private lateinit var sharedPreferences: SharedPreferences

    // Timer variables
    private var countDownTimer: CountDownTimer? = null
    private var timeLeftInMillis = 0L
    private var totalTimeInMillis = 0L
    private var isRunning = false
    private var selectedDuration = 15 // Default 15 minutes

    // Session tracking
    private var sessionCount = 0
    private val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // Motivational messages
    private val motivationalMessages = listOf(
        "Focus on your breath 🌬️",
        "You're doing great! 💪",
        "Stay present in the moment 🧘",
        "Breathe deeply and relax 😌",
        "You've got this! 🌟",
        "Peace and tranquility 🕊️"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_focus_productivity, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize SharedPreferences
        sharedPreferences = requireContext().getSharedPreferences("HabiX_Prefs", 0)

        // Initialize views
        initializeViews(view)

        // Setup click listeners
        setupClickListeners()

        // Load session data
        loadSessionData()

        // Update UI
        updateUI()
    }

    /**
     * Initialize all UI components
     */
    private fun initializeViews(view: View) {
        progressCircular = view.findViewById(R.id.progress_circular)
        tvTimer = view.findViewById(R.id.tv_timer)
        tvSessionType = view.findViewById(R.id.tv_session_type)
        btnStart = view.findViewById(R.id.btn_start)
        btnStop = view.findViewById(R.id.btn_stop)
        btnReset = view.findViewById(R.id.btn_reset)
        btn15Min = view.findViewById(R.id.btn_15_min)
        btn25Min = view.findViewById(R.id.btn_25_min)
        btn30Min = view.findViewById(R.id.btn_30_min)
        ivBreathing = view.findViewById(R.id.iv_breathing)
        tvMotivation = view.findViewById(R.id.tv_motivation)
    }

    /**
     * Setup click listeners
     */
    private fun setupClickListeners() {
        btnStart.setOnClickListener {
            startTimer()
        }

        btnStop.setOnClickListener {
            stopTimer()
        }

        btnReset.setOnClickListener {
            resetTimer()
        }

        btn15Min.setOnClickListener {
            selectDuration(15)
        }

        btn25Min.setOnClickListener {
            selectDuration(25)
        }

        btn30Min.setOnClickListener {
            selectDuration(30)
        }
    }

    /**
     * Select focus duration
     */
    private fun selectDuration(minutes: Int) {
        selectedDuration = minutes
        resetTimer()
        updateUI()
    }

    /**
     * Start the timer
     */
    private fun startTimer() {
        if (!isRunning) {
            isRunning = true
            startCountDownTimer()
            startBreathingAnimation()
            updateUI()
        }
    }

    /**
     * Stop the timer
     */
    private fun stopTimer() {
        if (isRunning) {
            isRunning = false
            countDownTimer?.cancel()
            stopBreathingAnimation()
            updateUI()
        }
    }

    /**
     * Reset the timer
     */
    private fun resetTimer() {
        isRunning = false
        countDownTimer?.cancel()
        timeLeftInMillis = selectedDuration * 60 * 1000L
        totalTimeInMillis = timeLeftInMillis
        stopBreathingAnimation()
        updateUI()
    }

    /**
     * Start countdown timer
     */
    private fun startCountDownTimer() {
        countDownTimer = object : CountDownTimer(timeLeftInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                updateTimerDisplay()
            }

            override fun onFinish() {
                onTimerFinished()
            }
        }.start()
    }

    /**
     * Update timer display
     */
    private fun updateTimerDisplay() {
        val minutes = (timeLeftInMillis / 1000) / 60
        val seconds = (timeLeftInMillis / 1000) % 60
        val timeFormatted = String.format("%02d:%02d", minutes, seconds)
        tvTimer.text = timeFormatted

        // Update progress
        val progress = ((totalTimeInMillis - timeLeftInMillis) * 100 / totalTimeInMillis).toInt()
        progressCircular.progress = progress
    }

    /**
     * Handle timer completion
     */
    private fun onTimerFinished() {
        isRunning = false
        timeLeftInMillis = 0
        sessionCount++
        saveSessionData()

        // Show completion message
        Toast.makeText(context, "Great session! 🎉", Toast.LENGTH_LONG).show()

        // Update UI
        updateUI()

        // Show motivational message
        showMotivationalMessage()
    }

    /**
     * Start breathing animation
     */
    private fun startBreathingAnimation() {
        ivBreathing.animate()
            .scaleX(1.2f)
            .scaleY(1.2f)
            .setDuration(3000)
            .withEndAction {
                ivBreathing.animate()
                    .scaleX(1.0f)
                    .scaleY(1.0f)
                    .setDuration(3000)
                    .withEndAction {
                        if (isRunning) {
                            startBreathingAnimation()
                        }
                    }
                    .start()
            }
            .start()
    }

    /**
     * Stop breathing animation
     */
    private fun stopBreathingAnimation() {
        ivBreathing.animate().cancel()
        ivBreathing.scaleX = 1.0f
        ivBreathing.scaleY = 1.0f
    }

    /**
     * Update UI based on current state
     */
    private fun updateUI() {
        // Update timer display
        updateTimerDisplay()

        // Update session type
        tvSessionType.text = "${selectedDuration}-minute Focus Session"

        // Update button states
        btnStart.isEnabled = !isRunning && timeLeftInMillis > 0
        btnStop.isEnabled = isRunning
        btnReset.isEnabled = !isRunning

        // Update duration buttons
        updateDurationButtons()

        // Update motivation text
        updateMotivationText()
    }

    /**
     * Update duration button states
     */
    private fun updateDurationButtons() {
        btn15Min.isEnabled = !isRunning
        btn25Min.isEnabled = !isRunning
        btn30Min.isEnabled = !isRunning

        // Highlight selected duration
        btn15Min.setBackgroundColor(if (selectedDuration == 15) requireContext().getColor(R.color.primary_pink) else requireContext().getColor(
            R.color.gray_light))
        btn25Min.setBackgroundColor(if (selectedDuration == 25) requireContext().getColor(R.color.primary_pink) else requireContext().getColor(
            R.color.gray_light))
        btn30Min.setBackgroundColor(if (selectedDuration == 30) requireContext().getColor(R.color.primary_pink) else requireContext().getColor(
            R.color.gray_light))
    }

    /**
     * Update motivation text
     */
    private fun updateMotivationText() {
        val message = when {
            !isRunning && timeLeftInMillis == totalTimeInMillis -> "Choose your focus duration and begin! 🧘"
            isRunning -> "Focus on your breath and stay present 🌬️"
            timeLeftInMillis == 0L -> "Session complete! Great job! 🎉"
            else -> "Take a deep breath and relax 😌"
        }

        tvMotivation.text = message
    }

    /**
     * Show motivational message
     */
    private fun showMotivationalMessage() {
        val message = motivationalMessages.random()
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    /**
     * Load session data from SharedPreferences
     */
    private fun loadSessionData() {
        sessionCount = sharedPreferences.getInt("focus_sessions_$currentDate", 0)
    }

    /**
     * Save session data to SharedPreferences
     */
    private fun saveSessionData() {
        sharedPreferences.edit()
            .putInt("focus_sessions_$currentDate", sessionCount)
            .apply()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}