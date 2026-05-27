package com.example.habix.fragments

import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.habix.R
import com.google.android.material.button.MaterialButton
import java.util.Locale

/**
 * ScreenBreakFragment - Pomodoro-style timer for screen breaks
 * Features:
 * - 20-minute work sessions
 * - 10-minute break periods
 * - Start/Pause/Reset controls
 * - Automatic switching between work and break
 * - Toast notifications
 */
class ScreenBreakFragment : Fragment() {

    // UI Components
    private lateinit var tvTimerDisplay: TextView
    private lateinit var tvTimerStatus: TextView
    private lateinit var btnStartTimer: MaterialButton
    private lateinit var btnResetTimer: MaterialButton

    // Timer variables
    private var countDownTimer: CountDownTimer? = null
    private var isTimerRunning = false
    private var isBreakTime = false
    private var timeLeftInMillis: Long = 1200000 // 20 minutes in milliseconds
    private val workDuration: Long = 1200000 // 20 minutes
    private val breakDuration: Long = 600000 // 10 minutes

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_screen_break, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views
        initializeViews(view)

        // Setup click listeners
        setupClickListeners()

        // Update initial display
        updateTimerDisplay()
    }

    /**
     * Initialize all UI components
     */
    private fun initializeViews(view: View) {
        tvTimerDisplay = view.findViewById(R.id.tv_timer_display)
        tvTimerStatus = view.findViewById(R.id.tv_timer_status)
        btnStartTimer = view.findViewById(R.id.btn_start_timer)
        btnResetTimer = view.findViewById(R.id.btn_reset_timer)
    }

    /**
     * Setup click listeners
     */
    private fun setupClickListeners() {
        btnStartTimer.setOnClickListener {
            if (isTimerRunning) {
                pauseTimer()
            } else {
                startTimer()
            }
        }

        btnResetTimer.setOnClickListener {
            resetTimer()
        }
    }

    /**
     * Start the countdown timer
     */
    private fun startTimer() {
        countDownTimer = object : CountDownTimer(timeLeftInMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeftInMillis = millisUntilFinished
                updateTimerDisplay()
            }

            override fun onFinish() {
                isTimerRunning = false
                btnStartTimer.text = "Start"

                if (isBreakTime) {
                    // Break finished, switch to work
                    Toast.makeText(context, "Break time over! Back to work! 💪", Toast.LENGTH_LONG).show()
                    isBreakTime = false
                    timeLeftInMillis = workDuration
                    tvTimerStatus.text = "Work Time"
                } else {
                    // Work finished, switch to break
                    Toast.makeText(context, "Great work! Take a 10-minute break! 😊☕", Toast.LENGTH_LONG).show()
                    isBreakTime = true
                    timeLeftInMillis = breakDuration
                    tvTimerStatus.text = "Break Time"
                }
                updateTimerDisplay()
            }
        }.start()

        isTimerRunning = true
        btnStartTimer.text = "Pause"
    }

    /**
     * Pause the timer
     */
    private fun pauseTimer() {
        countDownTimer?.cancel()
        isTimerRunning = false
        btnStartTimer.text = "Start"
    }

    /**
     * Reset the timer
     */
    private fun resetTimer() {
        countDownTimer?.cancel()
        isTimerRunning = false
        isBreakTime = false
        timeLeftInMillis = workDuration
        btnStartTimer.text = "Start"
        tvTimerStatus.text = "Work Time"
        updateTimerDisplay()
        Toast.makeText(context, "Timer reset to 20 minutes", Toast.LENGTH_SHORT).show()
    }

    /**
     * Update timer display
     */
    private fun updateTimerDisplay() {
        val minutes = (timeLeftInMillis / 1000) / 60
        val seconds = (timeLeftInMillis / 1000) % 60
        val timeFormatted = String.Companion.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
        tvTimerDisplay.text = timeFormatted
    }

    override fun onDestroyView() {
        super.onDestroyView()
        countDownTimer?.cancel()
    }
}