package com.example.habix.activities

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.habix.activities.MainActivity
import com.example.habix.R
import com.example.habix.activities.SignUpActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

/**
 * LoginActivity - User authentication screen with validations
 * Features:
 * - Username and password input with validation
 * - Remember me functionality using SharedPreferences
 * - Form validation with error messages
 * - Beautiful Material Design UI
 * - Demo credentials for testing
 */
class LoginActivity : AppCompatActivity() {

    // UI Components
    private lateinit var etUsername: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var tilUsername: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var cbRememberMe: MaterialCheckBox
    private lateinit var btnLogin: MaterialButton
    private lateinit var tvForgotPassword: View
    private lateinit var tvSignUp: View

    // SharedPreferences for storing user data
    private lateinit var sharedPreferences: SharedPreferences

    // Demo credentials (for testing purposes)
    private val demoUsername = "user"
    private val demoPassword = "password123"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("HabiX_Prefs", MODE_PRIVATE)

        // Initialize views
        initializeViews()

        // Setup click listeners
        setupClickListeners()

        // Setup text watchers for real-time validation
        setupTextWatchers()

        // Check if user should be remembered
        checkRememberMe()
    }

    /**
     * Initialize all UI components
     */
    private fun initializeViews() {
        etUsername = findViewById(R.id.et_username)
        etPassword = findViewById(R.id.et_password)
        tilUsername = findViewById(R.id.til_username)
        tilPassword = findViewById(R.id.til_password)
        cbRememberMe = findViewById(R.id.cb_remember_me)
        btnLogin = findViewById(R.id.btn_login)
        tvForgotPassword = findViewById(R.id.tv_forgot_password)
        tvSignUp = findViewById(R.id.tv_sign_up)
    }

    /**
     * Setup click listeners for buttons and links
     */
    private fun setupClickListeners() {
        btnLogin.setOnClickListener {
            performLogin()
        }

        tvForgotPassword.setOnClickListener {
            showForgotPasswordMessage()
        }

        tvSignUp.setOnClickListener {
            showSignUpMessage()
        }
    }

    /**
     * Setup text watchers for real-time validation
     */
    private fun setupTextWatchers() {
        etUsername.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                clearUsernameError()
            }
        })

        etPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                clearPasswordError()
            }
        })
    }

    /**
     * Check if user should be remembered and auto-fill credentials
     */
    private fun checkRememberMe() {
        val isRemembered = sharedPreferences.getBoolean("remember_me", false)
        if (isRemembered) {
            val savedUsername = sharedPreferences.getString("saved_username", "")
            val savedPassword = sharedPreferences.getString("saved_password", "")

            if (!savedUsername.isNullOrEmpty()) {
                etUsername.setText(savedUsername)
                cbRememberMe.isChecked = true
            }
            if (!savedPassword.isNullOrEmpty()) {
                etPassword.setText(savedPassword)
            }
        }
    }

    /**
     * Perform login validation and authentication
     */
    private fun performLogin() {
        val username = etUsername.text.toString().trim()
        val password = etPassword.text.toString().trim()

        // Clear previous errors
        clearAllErrors()

        // Validate inputs
        if (!validateInputs(username, password)) {
            return
        }

        // Simulate login process
        btnLogin.isEnabled = false
        btnLogin.text = "Signing In..."

        // Simulate network delay
        etUsername.postDelayed({
            if (authenticateUser(username, password)) {
                // Save credentials if remember me is checked
                if (cbRememberMe.isChecked) {
                    saveCredentials(username, password)
                } else {
                    clearSavedCredentials()
                }

                // Show success message (use applicationContext so it isn't cut off when Activity finishes)
                Toast.makeText(applicationContext, getString(R.string.login_success), Toast.LENGTH_LONG).show()

                // Navigate to main activity
                navigateToMainActivity()
            } else {
                // Show error message
                tilPassword.error = getString(R.string.error_invalid_credentials)
                btnLogin.isEnabled = true
                btnLogin.text = getString(R.string.login_button)
            }
        }, 1500) // 1.5 second delay to simulate network call
    }

    /**
     * Validate user inputs
     */
    private fun validateInputs(username: String, password: String): Boolean {
        var isValid = true

        // Validate username
        if (username.isEmpty()) {
            tilUsername.error = getString(R.string.error_username_required)
            isValid = false
        } else if (username.length < 3) {
            tilUsername.error = getString(R.string.error_username_too_short)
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

        return isValid
    }

    /**
     * Authenticate user credentials
     */
    private fun authenticateUser(username: String, password: String): Boolean {
        // Check demo credentials first
        if (username == demoUsername && password == demoPassword) {
            return true
        }

        // Check registered users from SharedPreferences
        val savedPassword = sharedPreferences.getString("user_${username}_password", "")
        return savedPassword == password
    }

    /**
     * Save user credentials to SharedPreferences
     */
    private fun saveCredentials(username: String, password: String) {
        val editor = sharedPreferences.edit()
        editor.putBoolean("remember_me", true)
        editor.putString("saved_username", username)
        editor.putString("saved_password", password)
        editor.putString("current_user", username)
        editor.putString("login_username", username) // Save for profile display
        editor.putString("username", username) // Save for general use
        editor.putBoolean("user_logged_in", true)
        editor.apply()
    }

    /**
     * Clear saved credentials from SharedPreferences
     */
    private fun clearSavedCredentials() {
        val editor = sharedPreferences.edit()
        editor.putBoolean("remember_me", false)
        editor.remove("saved_username")
        editor.remove("saved_password")
        editor.apply()
    }

    /**
     * Navigate to main activity
     */
    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        // Start the main screen but do NOT finish() here to avoid closing the app
        startActivity(intent)
    }

    /**
     * Show forgot password screen
     */
    private fun showForgotPasswordMessage() {
        val intent = Intent(this, ForgotPasswordActivity::class.java)
        startActivity(intent)
    }

    /**
     * Show sign up screen
     */
    private fun showSignUpMessage() {
        val intent = Intent(this, SignUpActivity::class.java)
        startActivity(intent)
    }

    /**
     * Clear username error
     */
    private fun clearUsernameError() {
        tilUsername.error = null
    }

    /**
     * Clear password error
     */
    private fun clearPasswordError() {
        tilPassword.error = null
    }

    /**
     * Clear all errors
     */
    private fun clearAllErrors() {
        clearUsernameError()
        clearPasswordError()
    }
}