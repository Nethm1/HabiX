package com.example.habix.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.habix.fragments.MoodJournalFragment
import com.example.habix.R
import com.example.habix.fragments.SettingsFragment
import com.example.habix.fragments.HabitsFragment
import com.example.habix.fragments.HomeFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

/**
 * MainActivity - Main dashboard/home screen of the app
 * Features:
 * - Personalized greeting with user name
 * - Today's progress overview cards
 * - Quick action buttons
 * - Bottom navigation with fragments
 * - Data from SharedPreferences
 */
class MainActivity : AppCompatActivity() {
    private lateinit var bottomNavigation: BottomNavigationView
    private var currentFragment: Fragment? = null
    private var isUpdatingNavigation = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        initializeViews()

        // Setup bottom navigation
        setupBottomNavigation()

        // Show home fragment by default
        showFragment(HomeFragment())
    }

    /**
     * Initialize all UI components
     */
    private fun initializeViews() {
        bottomNavigation = findViewById(R.id.bottom_navigation)
    }

    /**
     * Setup bottom navigation
     */
    private fun setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener { item ->
            if (isUpdatingNavigation) {
                return@setOnItemSelectedListener true
            }

            when (item.itemId) {
                R.id.nav_home -> {
                    showFragment(HomeFragment(), false)
                    true
                }
                R.id.nav_habits -> {
                    showFragment(HabitsFragment(), false)
                    true
                }
                R.id.nav_mood -> {
                    showFragment(MoodJournalFragment(), false)
                    true
                }
                R.id.nav_profile -> {
                    showFragment(SettingsFragment(), false)
                    true
                }
                else -> false
            }
        }
    }

    /**
     * Show fragment in container
     */
    fun showFragment(fragment: Fragment, updateNav: Boolean = true) {
        currentFragment = fragment
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()

        // Update bottom navigation selection if needed
        if (updateNav) {
            updateBottomNavSelection(fragment)
        }
    }

    /**
     * Update bottom navigation selection based on current fragment
     */
    private fun updateBottomNavSelection(fragment: Fragment) {
        val itemId = when (fragment) {
            is HomeFragment -> R.id.nav_home
            is HabitsFragment -> R.id.nav_habits
            is MoodJournalFragment -> R.id.nav_mood
            is SettingsFragment -> R.id.nav_profile
            else -> return
        }

        if (bottomNavigation.selectedItemId != itemId) {
            isUpdatingNavigation = true
            bottomNavigation.selectedItemId = itemId
            isUpdatingNavigation = false
        }
    }

    /**
     * Handle back button press
     */
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (currentFragment !is HomeFragment) {
            showFragment(HomeFragment(), true)
        } else {
            super.onBackPressed()
        }
    }


}