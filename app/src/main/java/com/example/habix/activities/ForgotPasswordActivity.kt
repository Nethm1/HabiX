package com.example.habix.activities

import android.content.SharedPreferences
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.habix.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/**
 * ForgotPasswordActivity - Password reset screen
 * Features:
 * - Email input with validation
 * - Check if email exists in SharedPreferences
 * - Simulate password reset process
 * - Beautiful Material Design UI
 */
class ForgotPasswordActivity : AppCompatActivity() {

    // UI Components
    private lateinit var etEmail: TextInputEditText
    private lateinit var tilEmail: TextInputLayout
    private lateinit var btnSendReset: MaterialButton

    // SharedPreferences for checking user data
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("HabiX_Prefs", MODE_PRIVATE)

        // Initialize views
        initializeViews()

        // Setup click listeners
        setupClickListeners()

        // Setup text watchers
        setupTextWatchers()
    }

    /**
     * Initialize all UI components
     */
    private fun initializeViews() {
        etEmail = findViewById(R.id.et_email)
        tilEmail = findViewById(R.id.til_email)
        btnSendReset = findViewById(R.id.btn_send_reset)
    }

    /**
     * Setup click listeners
     */
    private fun setupClickListeners() {
        btnSendReset.setOnClickListener {
            performPasswordReset()
        }

        // Back to login
        findViewById<TextView>(R.id.tv_back_to_login).setOnClickListener {
            finish() // Go back to login screen
        }
    }

    /**
     * Setup text watchers for real-time validation
     */
    private fun setupTextWatchers() {
        etEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                clearEmailError()
            }
        })
    }

    /**
     * Perform password reset process
     */
    private fun performPasswordReset() {
        val email = etEmail.text.toString().trim()

        // Clear previous errors
        clearEmailError()

        // Validate email
        if (!validateEmail(email)) {
            return
        }

        // Check if email exists
        if (!checkEmailExists(email)) {
            tilEmail.error = getString(R.string.forgot_password_error)
            return
        }

        // Simulate password reset process
        btnSendReset.isEnabled = false
        btnSendReset.text = "Sending..."

        // Simulate network delay
        etEmail.postDelayed({
            // Simulate successful reset
            Toast.makeText(this, getString(R.string.forgot_password_success), Toast.LENGTH_LONG).show()

            // Go back to login screen
            finish()
        }, 2000) // 2 second delay to simulate network call
    }

    /**
     * Validate email input
     */
    private fun validateEmail(email: String): Boolean {
        if (email.isEmpty()) {
            tilEmail.error = getString(R.string.error_email_required)
            return false
        }

        if (!isValidEmail(email)) {
            tilEmail.error = getString(R.string.error_email_invalid)
            return false
        }

        return true
    }

    /**
     * Check if email is valid format
     */
    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    /**
     * Check if email exists in SharedPreferences
     */
    private fun checkEmailExists(email: String): Boolean {
        val savedEmails = sharedPreferences.getStringSet("saved_emails", emptySet()) ?: emptySet()
        return savedEmails.contains(email)
    }

    /**
     * Clear email error
     */
    private fun clearEmailError() {
        tilEmail.error = null
    }
}