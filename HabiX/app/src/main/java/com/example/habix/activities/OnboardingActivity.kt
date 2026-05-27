package com.example.habix.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.example.habix.adapters.OnboardingAdapter
import com.example.habix.R
import com.google.android.material.button.MaterialButton

/**
 * OnboardingActivity - 3-screen onboarding flow introducing app features
 * Features:
 * - ViewPager2 with smooth transitions
 * - Page indicators
 * - Navigation buttons (Next, Previous, Skip, Get Started)
 * - Beautiful illustrations and descriptions
 */
class OnboardingActivity : AppCompatActivity() {

    private lateinit var viewPager: ViewPager2
    private lateinit var indicatorContainer: LinearLayout
    private lateinit var btnSkip: TextView
    private lateinit var btnPrevious: TextView
    private lateinit var btnNext: MaterialButton

    private lateinit var onboardingAdapter: OnboardingAdapter
    private var currentPage = 0
    private val totalPages = 3

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        // Initialize views
        initializeViews()

        // Setup ViewPager2
        setupViewPager()

        // Setup page indicators
        setupPageIndicators()

        // Setup button listeners
        setupButtonListeners()

        // Update UI for first page
        updateUI()
    }

    /**
     * Initialize all views
     */
    private fun initializeViews() {
        viewPager = findViewById(R.id.viewPager)
        indicatorContainer = findViewById(R.id.indicator_container)
        btnSkip = findViewById(R.id.btn_skip)
        btnPrevious = findViewById(R.id.btn_previous)
        btnNext = findViewById(R.id.btn_next)
    }

    /**
     * Setup ViewPager2 with adapter
     */
    private fun setupViewPager() {
        onboardingAdapter = OnboardingAdapter()
        viewPager.adapter = onboardingAdapter

        // Listen for page changes
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                currentPage = position
                updateUI()
                updatePageIndicators(position)
            }
        })
    }

    /**
     * Setup page indicators (dots)
     */
    private fun setupPageIndicators() {
        for (i in 0 until totalPages) {
            val indicator = TextView(this).apply {
                text = "●"
                textSize = 16f
                setTextColor(ContextCompat.getColor(this@OnboardingActivity, R.color.gray_light))
                setPadding(8, 0, 8, 0)
            }
            indicatorContainer.addView(indicator)
        }

        // Highlight first indicator
        updatePageIndicators(0)
    }

    /**
     * Update page indicators based on current page
     */
    private fun updatePageIndicators(position: Int) {
        for (i in 0 until indicatorContainer.childCount) {
            val indicator = indicatorContainer.getChildAt(i) as TextView
            if (i == position) {
                indicator.setTextColor(ContextCompat.getColor(this, R.color.primary_pink))
                indicator.textSize = 20f
            } else {
                indicator.setTextColor(ContextCompat.getColor(this, R.color.gray_light))
                indicator.textSize = 16f
            }
        }
    }

    /**
     * Setup button click listeners
     */
    private fun setupButtonListeners() {
        btnSkip.setOnClickListener {
            navigateToLogin()
        }

        btnPrevious.setOnClickListener {
            if (currentPage > 0) {
                viewPager.currentItem = currentPage - 1
            }
        }

        btnNext.setOnClickListener {
            if (currentPage < totalPages - 1) {
                viewPager.currentItem = currentPage + 1
            } else {
                navigateToLogin()
            }
        }
    }

    /**
     * Update UI based on current page
     */
    private fun updateUI() {
        when (currentPage) {
            0 -> {
                // First page - Green theme
                btnSkip.visibility = View.VISIBLE
                btnPrevious.visibility = View.GONE
                btnNext.text = getString(R.string.onboarding_next)
                btnNext.backgroundTintList = ContextCompat.getColorStateList(this, R.color.primary_pink)
                btnPrevious.setTextColor(ContextCompat.getColor(this, R.color.primary_pink))
            }
            1 -> {
                // Second page - Blue theme
                btnSkip.visibility = View.VISIBLE
                btnPrevious.visibility = View.VISIBLE
                btnNext.text = getString(R.string.onboarding_next)
                btnNext.backgroundTintList = ContextCompat.getColorStateList(this, R.color.primary_blue)
                btnPrevious.setTextColor(ContextCompat.getColor(this, R.color.primary_blue))
            }
            totalPages - 1 -> {
                // Last page - Purple theme
                btnSkip.visibility = View.GONE
                btnPrevious.visibility = View.VISIBLE
                btnNext.text = getString(R.string.onboarding_get_started)
                btnNext.backgroundTintList = ContextCompat.getColorStateList(this, R.color.primary_purple)
                btnPrevious.setTextColor(ContextCompat.getColor(this, R.color.primary_purple))
            }
            else -> {
                // Middle pages
                btnSkip.visibility = View.VISIBLE
                btnPrevious.visibility = View.VISIBLE
                btnNext.text = getString(R.string.onboarding_next)
            }
        }
    }

    /**
     * Navigate to login screen
     */
    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}