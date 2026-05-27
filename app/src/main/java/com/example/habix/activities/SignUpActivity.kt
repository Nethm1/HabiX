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
 * SignUpActivity - User registration screen with validations
 * Features:
 * - Full name, username, email, password, and confirm password fields
 * - Comprehensive form validation
 * - Data storage using SharedPreferences (no database)
 * - Duplicate username/email checking
 * - Beautiful Material Design UI
 */
class SignUpActivity : AppCompatActivity() {

    // UI Components
    private lateinit var etFullName: TextInputEditText
    private lateinit var etUsername: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etConfirmPassword: TextInputEditText

    private lateinit var tilFullName: TextInputLayout
    private lateinit var tilUsername: TextInputLayout
    private lateinit var tilEmail: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var tilConfirmPassword: TextInputLayout

    private lateinit var btnSignUp: MaterialButton

    // SharedPreferences for storing user data
    private lateinit var sharedPreferences: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("HabiX_Prefs", MODE_PRIVATE)

        // Initialize views
        initializeViews()

        // Setup click listeners
        setupClickListeners()

        // Setup text watchers for real-time validation
        setupTextWatchers()
    }

    /**
     * Initialize all UI components
     */
    private fun initializeViews() {
        etFullName = findViewById(R.id.et_full_name)
        etUsername = findViewById(R.id.et_username)
        etEmail = findViewById(R.id.et_email)
        etPassword = findViewById(R.id.et_password)
        etConfirmPassword = findViewById(R.id.et_confirm_password)

        tilFullName = findViewById(R.id.til_full_name)
        tilUsername = findViewById(R.id.til_username)
        tilEmail = findViewById(R.id.til_email)
        tilPassword = findViewById(R.id.til_password)
        tilConfirmPassword = findViewById(R.id.til_confirm_password)

        btnSignUp = findViewById(R.id.btn_signup)
    }

    /**
     * Setup click listeners
     */
    private fun setupClickListeners() {
        btnSignUp.setOnClickListener {
            performSignUp()
        }

        // Back to login
        findViewById<TextView>(R.id.tv_sign_in).setOnClickListener {
            finish() // Go back to login screen
        }
    }

    /**
     * Setup text watchers for real-time validation
     */
    private fun setupTextWatchers() {
        etFullName.addTextChangedListener(createTextWatcher { clearFullNameError() })
        etUsername.addTextChangedListener(createTextWatcher { clearUsernameError() })
        etEmail.addTextChangedListener(createTextWatcher { clearEmailError() })
        etPassword.addTextChangedListener(createTextWatcher { clearPasswordError() })
        etConfirmPassword.addTextChangedListener(createTextWatcher { clearConfirmPasswordError() })
    }

    /**
     * Create a text watcher with the given action
     */
    private fun createTextWatcher(action: () -> Unit): TextWatcher {
        return object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                action()
            }
        }
    }

    /**
     * Perform sign up validation and registration
     */
    private fun performSignUp() {
        val fullName = etFullName.text.toString().trim()
        val username = etUsername.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val confirmPassword = etConfirmPassword.text.toString().trim()

        // Clear previous errors
        clearAllErrors()

        // Validate inputs
        if (!validateInputs(fullName, username, email, password, confirmPassword)) {
            return
        }

        // Check for duplicate username/email
        if (!checkForDuplicates(username, email)) {
            return
        }

        // Simulate sign up process
        btnSignUp.isEnabled = false
        btnSignUp.text = "Creating Account..."

        // Simulate network delay
        etFullName.postDelayed({
            // Save user data to SharedPreferences
            saveUserData(fullName, username, email, password)

            // Show success message
            Toast.makeText(this, getString(R.string.signup_success), Toast.LENGTH_SHORT).show()

            // Navigate back to login
            finish()
        }, 1500) // 1.5 second delay to simulate network call
    }

    /**
     * Validate all input fields
     */
    private fun validateInputs(
        fullName: String,
        username: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        var isValid = true

        // Validate full name
        if (fullName.isEmpty()) {
            tilFullName.error = getString(R.string.error_full_name_required)
            isValid = false
        }

        // Validate username
        if (username.isEmpty()) {
            tilUsername.error = getString(R.string.error_username_required)
            isValid = false
        } else if (username.length < 3) {
            tilUsername.error = getString(R.string.error_username_too_short)
            isValid = false
        }

        // Validate email
        if (email.isEmpty()) {
            tilEmail.error = getString(R.string.error_email_required)
            isValid = false
        } else if (!isValidEmail(email)) {
            tilEmail.error = getString(R.string.error_email_invalid)
            isValid = false
        }

        // Validate password
        if (password.isEmpty()) {
            tilPassword.error = getString(R.string.error_password_required)
            isValid = false
        } else if (password.length < 6) {
            tilPassword.error = getString(R.string.error_password_too_short)
            isValid = false
        }

        // Validate confirm password
        if (confirmPassword.isEmpty()) {
            tilConfirmPassword.error = getString(R.string.error_confirm_password_required)
            isValid = false
        } else if (password != confirmPassword) {
            tilConfirmPassword.error = getString(R.string.error_passwords_not_match)
            isValid = false
        }

        return isValid
    }

    /**
     * Check if email is valid
     */
    private fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    /**
     * Check for duplicate username and email
     */
    private fun checkForDuplicates(username: String, email: String): Boolean {
        val savedUsernames = sharedPreferences.getStringSet("saved_usernames", emptySet()) ?: emptySet()
        val savedEmails = sharedPreferences.getStringSet("saved_emails", emptySet()) ?: emptySet()

        if (savedUsernames.contains(username)) {
            tilUsername.error = getString(R.string.error_username_exists)
            return false
        }

        if (savedEmails.contains(email)) {
            tilEmail.error = getString(R.string.error_email_exists)
            return false
        }

        return true
    }

    /**
     * Save user data to SharedPreferences
     */
    private fun saveUserData(fullName: String, username: String, email: String, password: String) {
        val editor = sharedPreferences.edit()

        // Save user credentials
        editor.putString("user_${username}_fullname", fullName)
        editor.putString("user_${username}_email", email)
        editor.putString("user_${username}_password", password)

        // Add to username and email sets for duplicate checking
        val savedUsernames = sharedPreferences.getStringSet("saved_usernames", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        val savedEmails = sharedPreferences.getStringSet("saved_emails", mutableSetOf())?.toMutableSet() ?: mutableSetOf()

        savedUsernames.add(username)
        savedEmails.add(email)

        editor.putStringSet("saved_usernames", savedUsernames)
        editor.putStringSet("saved_emails", savedEmails)

        editor.apply()
    }

    /**
     * Clear all error messages
     */
    private fun clearAllErrors() {
        clearFullNameError()
        clearUsernameError()
        clearEmailError()
        clearPasswordError()
        clearConfirmPasswordError()
    }

    private fun clearFullNameError() { tilFullName.error = null }
    private fun clearUsernameError() { tilUsername.error = null }
    private fun clearEmailError() { tilEmail.error = null }
    private fun clearPasswordError() { tilPassword.error = null }
    private fun clearConfirmPasswordError() { tilConfirmPassword.error = null }
}