package com.example.habix.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.habix.R

/**
 * SplashActivity - The first screen shown when the app launches
 * Features:
 * - Beautiful gradient background
 * - App logo with animation
 * - 3-second delay before navigation
 * - Full screen immersive experience
 */
class SplashActivity : AppCompatActivity() {

    // Splash screen duration in milliseconds
    private val SPLASH_DURATION = 3000L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Make the activity full screen
        setupFullScreen()

        // Set content view
        setContentView(R.layout.activity_splash)

        // Start animations
        startAnimations()

        // Navigate to next screen after delay
        navigateToNextScreen()
    }

    /**
     * Setup full screen immersive experience
     */
    private fun setupFullScreen() {
        // Hide status bar and navigation bar
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        // Keep screen on during splash
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    /**
     * Start entrance animations for logo and text
     */
    private fun startAnimations() {
        // Find views
        val ivAppLogo = findViewById<ImageView>(R.id.iv_app_logo)
        val tvAppName = findViewById<TextView>(R.id.tv_app_name)
        val tvAppTagline = findViewById<TextView>(R.id.tv_app_tagline)
        val progressBar = findViewById<ProgressBar>(R.id.progress_bar)
        val tvLoading = findViewById<TextView>(R.id.tv_loading)

        // Logo fade in and scale animation
        val logoAnimation = AnimationUtils.loadAnimation(this, R.anim.splash_logo_animation)
        ivAppLogo.startAnimation(logoAnimation)

        // App name slide up animation
        val nameAnimation = AnimationUtils.loadAnimation(this, R.anim.splash_text_animation)
        tvAppName.startAnimation(nameAnimation)

        // Tagline fade in animation with delay
        val taglineAnimation = AnimationUtils.loadAnimation(this, R.anim.splash_fade_in)
        taglineAnimation.startOffset = 500
        tvAppTagline.startAnimation(taglineAnimation)

        // Progress bar animation
        val progressAnimation = AnimationUtils.loadAnimation(this, R.anim.splash_fade_in)
        progressAnimation.startOffset = 1000
        progressBar.startAnimation(progressAnimation)
        tvLoading.startAnimation(progressAnimation)
    }

    /**
     * Navigate to the next screen after splash duration
     */
    private fun navigateToNextScreen() {
        Handler(Looper.getMainLooper()).postDelayed({
            // TODO: Check if user is logged in and navigate accordingly
            // For now, navigate to OnboardingActivity
            val intent = Intent(this, OnboardingActivity::class.java)
            startActivity(intent)
            finish()
        }, SPLASH_DURATION)
    }

    override fun onDestroy() {
        super.onDestroy()
        // Clear any pending callbacks
        Handler(Looper.getMainLooper()).removeCallbacksAndMessages(null)
    }
}