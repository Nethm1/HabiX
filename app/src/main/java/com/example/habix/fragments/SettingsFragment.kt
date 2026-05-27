package com.example.habix.fragments

import android.Manifest
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.habix.R
import com.example.habix.activities.LoginActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import java.io.File

/**
 * SettingsFragment - App settings and profile management
 * Features:
 * - Profile photo (optional)
 * - Username editing
 * - Dark mode toggle
 * - Notification preferences
 * - Clear all data
 * - Logout functionality
 * - Data persistence using SharedPreferences
 */
class SettingsFragment : Fragment() {

    // UI Components
    private lateinit var ivProfilePhoto: ImageView
    private lateinit var etUsername: TextInputEditText
    private lateinit var switchDarkMode: SwitchMaterial
    private lateinit var switchHabitReminders: SwitchMaterial
    private lateinit var switchMoodReminders: SwitchMaterial
    private lateinit var switchHydrationReminders: SwitchMaterial
    private lateinit var btnSaveProfile: MaterialButton
    private lateinit var btnClearData: MaterialButton
    private lateinit var btnLogout: MaterialButton
    private lateinit var cardProfile: MaterialCardView
    private lateinit var cardNotifications: MaterialCardView
    private lateinit var cardData: MaterialCardView

    // SharedPreferences
    private lateinit var sharedPreferences: SharedPreferences

    // User data
    private var currentUsername = ""
    private var isDarkMode = false
    private var habitReminders = true
    private var moodReminders = true
    private var hydrationReminders = true

    // Photo URI
    private var photoUri: Uri? = null

    // Activity result launchers
    private val takePictureLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && photoUri != null) {
            ivProfilePhoto.setImageURI(photoUri)
            saveProfilePhoto(photoUri.toString())
            Toast.makeText(context, "Photo captured!", Toast.LENGTH_SHORT).show()
        }
    }

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            ivProfilePhoto.setImageURI(it)
            saveProfilePhoto(it.toString())
            Toast.makeText(context, "Photo selected!", Toast.LENGTH_SHORT).show()
        }
    }

    private val cameraPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            openCamera()
        } else {
            Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize SharedPreferences
        sharedPreferences = requireContext().getSharedPreferences("HabiX_Prefs", 0)

        // Initialize views
        initializeViews(view)

        // Setup click listeners
        setupClickListeners()

        // Load user settings
        loadUserSettings()

        // Load profile photo
        loadProfilePhoto()

        // Update UI
        updateUI()
    }

    /**
     * Initialize all UI components
     */
    private fun initializeViews(view: View) {
        ivProfilePhoto = view.findViewById(R.id.iv_profile_photo)
        etUsername = view.findViewById(R.id.et_username)
        switchDarkMode = view.findViewById(R.id.switch_dark_mode)
        switchHabitReminders = view.findViewById(R.id.switch_habit_reminders)
        switchMoodReminders = view.findViewById(R.id.switch_mood_reminders)
        switchHydrationReminders = view.findViewById(R.id.switch_hydration_reminders)
        btnSaveProfile = view.findViewById(R.id.btn_save_profile)
        btnClearData = view.findViewById(R.id.btn_clear_data)
        btnLogout = view.findViewById(R.id.btn_logout)
        cardProfile = view.findViewById(R.id.card_profile)
        cardNotifications = view.findViewById(R.id.card_notifications)
        cardData = view.findViewById(R.id.card_data)
    }

    /**
     * Setup click listeners
     */
    private fun setupClickListeners() {
        // Make the entire FrameLayout clickable for better UX
        view?.findViewById<FrameLayout>(R.id.frame_profile_photo)?.setOnClickListener {
            showProfilePhotoDialog()
        }

        ivProfilePhoto.setOnClickListener {
            showProfilePhotoDialog()
        }

        btnSaveProfile.setOnClickListener {
            saveProfile()
        }

        btnClearData.setOnClickListener {
            showClearDataDialog()
        }

        btnLogout.setOnClickListener {
            showLogoutDialog()
        }

        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            toggleDarkMode(isChecked)
        }

        switchHabitReminders.setOnCheckedChangeListener { _, isChecked ->
            saveNotificationPreference("habit_reminders", isChecked)
        }

        switchMoodReminders.setOnCheckedChangeListener { _, isChecked ->
            saveNotificationPreference("mood_reminders", isChecked)
        }

        switchHydrationReminders.setOnCheckedChangeListener { _, isChecked ->
            saveNotificationPreference("hydration_reminders", isChecked)
        }
    }

    /**
     * Load user settings from SharedPreferences
     */
    private fun loadUserSettings() {
        // Get username from login or current_user
        val loginUsername = sharedPreferences.getString("login_username", null)
        val currentUser = sharedPreferences.getString("current_user", null)
        currentUsername = loginUsername ?: currentUser ?: sharedPreferences.getString("username", "User") ?: "User"

        isDarkMode = sharedPreferences.getBoolean("dark_mode", false)
        habitReminders = sharedPreferences.getBoolean("habit_reminders", true)
        moodReminders = sharedPreferences.getBoolean("mood_reminders", true)
        hydrationReminders = sharedPreferences.getBoolean("hydration_reminders", true)
    }

    /**
     * Update UI based on current settings
     */
    private fun updateUI() {
        etUsername.setText(currentUsername)
        switchDarkMode.isChecked = isDarkMode
        switchHabitReminders.isChecked = habitReminders
        switchMoodReminders.isChecked = moodReminders
        switchHydrationReminders.isChecked = hydrationReminders
    }

    /**
     * Show profile photo selection dialog
     */
    private fun showProfilePhotoDialog() {
        val options = arrayOf("Take Photo", "Choose from Gallery", "Remove Photo")

        AlertDialog.Builder(requireContext())
            .setTitle("Profile Photo")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> checkCameraPermissionAndOpen()
                    1 -> openGallery()
                    2 -> removeProfilePhoto()
                }
            }
            .show()
    }

    /**
     * Check camera permission and open camera
     */
    private fun checkCameraPermissionAndOpen() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                openCamera()
            }
            else -> {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    /**
     * Open camera to take photo
     */
    private fun openCamera() {
        try {
            val photoFile =
                File(requireContext().cacheDir, "profile_${System.currentTimeMillis()}.jpg")
            photoUri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                photoFile
            )
            takePictureLauncher.launch(photoUri)
        } catch (e: Exception) {
            Toast.makeText(context, "Error opening camera: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Open gallery to choose photo
     */
    private fun openGallery() {
        pickImageLauncher.launch("image/*")
    }

    /**
     * Save profile photo URI
     */
    private fun saveProfilePhoto(uri: String) {
        sharedPreferences.edit()
            .putString("profile_photo_uri", uri)
            .apply()
    }

    /**
     * Load profile photo
     */
    private fun loadProfilePhoto() {
        val photoUriString = sharedPreferences.getString("profile_photo_uri", null)
        if (photoUriString != null && photoUriString.isNotEmpty()) {
            try {
                val uri = Uri.parse(photoUriString)
                // Verify the URI is still valid
                requireContext().contentResolver.openInputStream(uri)?.close()
                ivProfilePhoto.setImageURI(uri)
            } catch (e: Exception) {
                // If loading fails, show default icon
                ivProfilePhoto.setImageResource(R.drawable.ic_user)
            }
        } else {
            // No custom photo, show default user icon
            ivProfilePhoto.setImageResource(R.drawable.ic_user)
        }
    }

    /**
     * Remove profile photo
     */
    private fun removeProfilePhoto() {
        ivProfilePhoto.setImageResource(R.drawable.ic_user)
        sharedPreferences.edit()
            .remove("profile_photo_uri")
            .apply()
        Toast.makeText(context, "Profile photo removed", Toast.LENGTH_SHORT).show()
    }

    /**
     * Save profile information
     */
    private fun saveProfile() {
        val newUsername = etUsername.text.toString().trim()

        if (newUsername.isEmpty()) {
            Toast.makeText(context, "Please enter a username", Toast.LENGTH_SHORT).show()
            return
        }

        if (newUsername.length < 3) {
            Toast.makeText(context, "Username must be at least 3 characters", Toast.LENGTH_SHORT).show()
            return
        }

        currentUsername = newUsername
        sharedPreferences.edit()
            .putString("username", currentUsername)
            .apply()
        Toast.makeText(context, "Profile saved successfully!", Toast.LENGTH_SHORT).show()
    }

    /**
     * Toggle dark mode
     */
    private fun toggleDarkMode(enabled: Boolean) {
        isDarkMode = enabled
        sharedPreferences.edit()
            .putBoolean("dark_mode", enabled)
            .apply()

        // Apply dark mode immediately
        if (enabled) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            Toast.makeText(context, "Dark mode enabled \uD83C\uDF1A", Toast.LENGTH_SHORT).show()
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            Toast.makeText(context, "Dark mode disabled \uD83C\uDF1B", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Save notification preference
     */
    private fun saveNotificationPreference(key: String, enabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(key, enabled)
            .apply()

        val message = when (key) {
            "habit_reminders" -> if (enabled) "Habit reminders enabled" else "Habit reminders disabled"
            "mood_reminders" -> if (enabled) "Mood reminders enabled" else "Mood reminders disabled"
            "hydration_reminders" -> if (enabled) "Hydration reminders enabled" else "Hydration reminders disabled"
            else -> "Setting updated"
        }

        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    /**
     * Show clear data confirmation dialog
     */
    private fun showClearDataDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Clear All Data")
            .setMessage("Are you sure you want to clear all your data? This action cannot be undone.")
            .setPositiveButton("Clear All") { _, _ ->
                clearAllData()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Clear all app data
     */
    private fun clearAllData() {
        sharedPreferences.edit().clear().apply()

        // Reset UI
        currentUsername = "User"
        isDarkMode = false
        habitReminders = true
        moodReminders = true
        hydrationReminders = true

        updateUI()

        Toast.makeText(context, "All data cleared successfully", Toast.LENGTH_SHORT).show()
    }

    /**
     * Show logout confirmation dialog
     */
    private fun showLogoutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                logout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    /**
     * Logout user
     */
    private fun logout() {
        sharedPreferences.edit()
            .putBoolean("user_logged_in", false)
            .apply()

        // Navigate to login screen
        requireActivity().finish()
        startActivity(Intent(requireContext(), LoginActivity::class.java))
    }
}