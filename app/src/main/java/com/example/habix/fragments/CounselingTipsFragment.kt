package com.example.habix.fragments

import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.habix.models.MoodEntry
import com.example.habix.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * CounselingTipsFragment - AI-generated motivational tips based on mood
 * Features:
 * - Reads last mood from SharedPreferences
 * - Generates appropriate motivational quotes
 * - Refresh button for new tips
 * - Animated character illustration
 * - Tip history tracking
 * - Data persistence using SharedPreferences
 */
class CounselingTipsFragment : Fragment() {

    // UI Components
    private lateinit var tvTipTitle: TextView
    private lateinit var tvTipContent: TextView
    private lateinit var btnRefreshTip: MaterialButton
    private lateinit var ivCharacter: ImageView
    private lateinit var tvLastMood: TextView
    private lateinit var cardTip: MaterialCardView
    private lateinit var tvMotivation: TextView

    // SharedPreferences
    private lateinit var sharedPreferences: SharedPreferences
    private val gson: Gson = Gson()

    // Current mood and tips
    private var lastMood: String = "😊"
    private var currentTip: String = ""
    private val tipHistory = mutableListOf<String>()

    // Motivational quotes based on mood
    private val happyQuotes = listOf(
        "Keep smiling, your positivity inspires others! 😊",
        "Your happiness is contagious - spread it around! 🌟",
        "You're doing amazing! Keep up the great energy! 💪",
        "Your positive attitude is your superpower! ⚡",
        "The world needs more people like you! 🌍",
        "Your joy is a gift to everyone around you! 🎁"
    )

    private val sadQuotes = listOf(
        "Every day may not be good, but there's something good in every day. 🌅",
        "This feeling is temporary, but your strength is permanent. 💪",
        "You've overcome challenges before, and you'll overcome this too. 🌟",
        "It's okay to not be okay. Take your time to heal. 🤗",
        "You are stronger than you think and braver than you believe. 🦁",
        "The sun will shine again, and so will you. ☀️"
    )

    private val angryQuotes = listOf(
        "Take a deep breath. You have the power to choose your response. 🌬️",
        "Anger is temporary, but peace of mind is priceless. 🕊️",
        "Channel this energy into something positive. You've got this! ⚡",
        "Remember, you're in control of your emotions. 💪",
        "Every challenge is an opportunity to grow stronger. 🌱",
        "Your calm mind is your greatest weapon. 🧘"
    )

    private val tiredQuotes = listOf(
        "Rest is not giving up, it's preparing for the next challenge. 😴",
        "Your body is your temple - treat it with kindness. 🏛️",
        "Sometimes the most productive thing you can do is rest. 🌙",
        "You deserve a break. Listen to your body. 👂",
        "Tomorrow is a new day with new possibilities. 🌅",
        "Self-care is not selfish, it's essential. 💚"
    )

    private val neutralQuotes = listOf(
        "Every moment is a chance to make a positive choice. 🤔",
        "Life is a journey, not a destination. Enjoy the ride! 🚗",
        "You're exactly where you need to be right now. 🎯",
        "Small steps lead to big changes. Keep moving forward! 👣",
        "Your potential is limitless. Believe in yourself! 🌟",
        "Today is a blank canvas - paint it beautifully! 🎨"
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_counseling_tips, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize SharedPreferences
        sharedPreferences = requireContext().getSharedPreferences("HabiX_Prefs", 0)

        // Initialize views
        initializeViews(view)

        // Setup click listeners
        setupClickListeners()

        // Load mood data
        loadMoodData()

        // Generate initial tip
        generateTip()

        // Update UI
        updateUI()
    }

    /**
     * Initialize all UI components
     */
    private fun initializeViews(view: View) {
        tvTipTitle = view.findViewById(R.id.tv_tip_title)
        tvTipContent = view.findViewById(R.id.tv_tip_content)
        btnRefreshTip = view.findViewById(R.id.btn_refresh_tip)
        ivCharacter = view.findViewById(R.id.iv_character)
        tvLastMood = view.findViewById(R.id.tv_last_mood)
        cardTip = view.findViewById(R.id.card_tip)
        tvMotivation = view.findViewById(R.id.tv_motivation)
    }

    /**
     * Setup click listeners
     */
    private fun setupClickListeners() {
        btnRefreshTip.setOnClickListener {
            generateTip()
        }
    }

    /**
     * Load mood data from SharedPreferences
     */
    private fun loadMoodData() {
        val moodJson = sharedPreferences.getString("mood_history", null)
        if (moodJson != null) {
            val type = object : TypeToken<List<MoodEntry>>() {}.type
            val moodHistory: List<MoodEntry> = gson.fromJson(moodJson, type)
            if (moodHistory.isNotEmpty()) {
                lastMood = moodHistory.first().emoji
            }
        }
    }

    /**
     * Generate a new tip based on current mood
     */
    private fun generateTip() {
        val quotes = when (lastMood) {
            "😄" -> happyQuotes
            "😊" -> happyQuotes
            "😐" -> neutralQuotes
            "😢" -> sadQuotes
            "😡" -> angryQuotes
            "😴" -> tiredQuotes
            else -> neutralQuotes
        }

        // Get a random quote that hasn't been shown recently
        val availableQuotes = quotes.filter { it !in tipHistory }
        currentTip = if (availableQuotes.isNotEmpty()) {
            availableQuotes.random()
        } else {
            // If all quotes have been shown, reset history and pick any
            tipHistory.clear()
            quotes.random()
        }

        // Add to history
        tipHistory.add(currentTip)

        // Update UI
        updateUI()

        // Animate tip appearance
        animateTipAppearance()
    }

    /**
     * Update UI based on current data
     */
    private fun updateUI() {
        // Update tip content
        tvTipContent.text = currentTip

        // Update last mood display
        tvLastMood.text = "Based on your last mood: $lastMood"

        // Update character image based on mood
        updateCharacterImage()

        // Update motivation text
        updateMotivationText()

        // Update card color based on mood
        updateCardColor()
    }

    /**
     * Update character image based on mood
     */
    private fun updateCharacterImage() {
        val imageRes = when (lastMood) {
            // Fallback to existing generic person icon for all moods
            "😄", "😊", "😐", "😢", "😡", "😴" -> R.drawable.ic_person
            else -> R.drawable.ic_person
        }

        ivCharacter.setImageResource(imageRes)
    }

    /**
     * Update motivation text
     */
    private fun updateMotivationText() {
        val message = when (lastMood) {
            "😄", "😊" -> "Your positive energy is amazing! Keep shining! ✨"
            "😐" -> "Every day is a new opportunity to grow! 🌱"
            "😢" -> "You're stronger than you know. This too shall pass. 💪"
            "😡" -> "Take a moment to breathe. You're in control. 🌬️"
            "😴" -> "Rest is important. Listen to your body. 😌"
            else -> "You're doing great! Keep taking care of yourself! 💚"
        }

        tvMotivation.text = message
    }

    /**
     * Update card color based on mood
     */
    private fun updateCardColor() {
        val colorRes = when (lastMood) {
            "😄", "😊" -> R.color.light_pink
            "😐" -> R.color.gray_light
            "😢" -> R.color.light_blue
            "😡" -> R.color.light_purple
            "😴" -> R.color.gray_light
            else -> R.color.light_blue
        }

        cardTip.setCardBackgroundColor(requireContext().getColor(colorRes))
    }

    /**
     * Animate tip appearance
     */
    private fun animateTipAppearance() {
        cardTip.alpha = 0f
        cardTip.scaleX = 0.8f
        cardTip.scaleY = 0.8f

        cardTip.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(500)
            .start()
    }
}