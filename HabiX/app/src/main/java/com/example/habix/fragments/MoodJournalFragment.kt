package com.example.habix.fragments

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.habix.adapters.MoodAdapter
import com.example.habix.models.MoodEntry
import com.example.habix.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

/**
 * MoodJournalFragment - Track emotional well-being
 * Features:
 * - Emoji selector for mood selection
 * - Text field for mood notes
 * - Mood history with RecyclerView
 * - Different background gradients for different moods
 * - Data persistence using SharedPreferences
 */
class MoodJournalFragment : androidx.fragment.app.Fragment() {

    // UI Components
    private lateinit var emojiSelector: LinearLayout
    private lateinit var etMoodNote: EditText
    private lateinit var btnSaveMood: MaterialButton
    private lateinit var btnShareMood: MaterialButton
    private lateinit var recyclerMoodHistory: RecyclerView
    private lateinit var layoutEmptyState: View
    private lateinit var rootLayout: ViewGroup

    // Adapter and data
    private lateinit var moodAdapter: MoodAdapter
    private val moodHistory = mutableListOf<MoodEntry>()

    // SharedPreferences
    private lateinit var sharedPreferences: SharedPreferences
    private val gson: Gson = Gson()

    // Current selected mood
    private var selectedMood: String = "😊"

    // Mood emojis
    private val moodEmojis = listOf("😄", "😊", "😐", "😢", "😡", "😴")
    private val moodNames = listOf("Happy", "Good", "Neutral", "Sad", "Angry", "Tired")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(_root_ide_package_.com.example.habix.R.layout.fragment_mood_journal, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize SharedPreferences
        sharedPreferences = requireContext().getSharedPreferences("HabiX_Prefs", 0)

        // Initialize views
        initializeViews(view)

        // Setup emoji selector
        setupEmojiSelector()

        // Setup RecyclerView
        setupRecyclerView()

        // Setup click listeners
        setupClickListeners()

        // Load mood history
        loadMoodHistory()

        // Update background based on current mood
        updateBackground()
    }

    /**
     * Initialize all UI components
     */
    private fun initializeViews(view: View) {
        emojiSelector = view.findViewById(_root_ide_package_.com.example.habix.R.id.emoji_selector)
        etMoodNote = view.findViewById(_root_ide_package_.com.example.habix.R.id.et_mood_note)
        btnSaveMood = view.findViewById(_root_ide_package_.com.example.habix.R.id.btn_save_mood)
        btnShareMood = view.findViewById(_root_ide_package_.com.example.habix.R.id.btn_share_mood)
        recyclerMoodHistory = view.findViewById(_root_ide_package_.com.example.habix.R.id.recycler_mood_history)
        layoutEmptyState = view.findViewById(_root_ide_package_.com.example.habix.R.id.layout_empty_state)
        rootLayout = view.findViewById(_root_ide_package_.com.example.habix.R.id.root_layout)
    }

    /**
     * Setup emoji selector with clickable emojis
     */
    private fun setupEmojiSelector() {
        emojiSelector.removeAllViews()

        moodEmojis.forEachIndexed { index, emoji ->
            val emojiButton = createEmojiButton(emoji, moodNames[index])
            emojiSelector.addView(emojiButton)
        }
    }

    /**
     * Create emoji button
     */
    private fun createEmojiButton(emoji: String, moodName: String): View {
        val button = LayoutInflater.from(context).inflate(_root_ide_package_.com.example.habix.R.layout.item_emoji_selector, emojiSelector, false)
        val emojiText = button.findViewById<TextView>(_root_ide_package_.com.example.habix.R.id.tv_emoji)
        val moodText = button.findViewById<TextView>(_root_ide_package_.com.example.habix.R.id.tv_mood_name)
        val cardView = button.findViewById<MaterialCardView>(_root_ide_package_.com.example.habix.R.id.card_emoji)

        emojiText.text = emoji
        moodText.text = moodName

        // Set click listener
        cardView.setOnClickListener {
            selectMood(emoji, cardView)
        }

        return button
    }

    /**
     * Select mood and update UI
     */
    private fun selectMood(emoji: String, selectedCard: MaterialCardView) {
        selectedMood = emoji

        // Update all emoji cards
        for (i in 0 until emojiSelector.childCount) {
            val child = emojiSelector.getChildAt(i)
            val card = child.findViewById<MaterialCardView>(_root_ide_package_.com.example.habix.R.id.card_emoji)
            if (card == selectedCard) {
                card.setCardBackgroundColor(requireContext().getColor(_root_ide_package_.com.example.habix.R.color.primary_pink))
            } else {
                card.setCardBackgroundColor(requireContext().getColor(_root_ide_package_.com.example.habix.R.color.white))
            }
        }

        // Update background
        updateBackground()
    }

    /**
     * Update background gradient based on selected mood
     */
    private fun updateBackground() {
        // Fallback to no special gradient; keep default background
        // You can replace with gradients later under res/drawable
    }

    /**
     * Setup RecyclerView for mood history
     */
    private fun setupRecyclerView() {
        moodAdapter = MoodAdapter(moodHistory)
        recyclerMoodHistory.layoutManager = LinearLayoutManager(context)
        recyclerMoodHistory.adapter = moodAdapter
    }

    /**
     * Setup click listeners
     */
    private fun setupClickListeners() {
        btnSaveMood.setOnClickListener {
            saveMood()
        }
        
        btnShareMood.setOnClickListener {
            shareMoodSummary()
        }
    }
    
    /**
     * Share mood summary using implicit intent
     */
    private fun shareMoodSummary() {
        if (moodHistory.isEmpty()) {
            Toast.makeText(context, "No mood entries to share", Toast.LENGTH_SHORT).show()
            return
        }
        
        // Create mood summary
        val summary = buildMoodSummary()
        
        // Create implicit intent to share
        val shareIntent = Intent().apply {
            this.action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, summary)
            this.type = "text/plain"
        }
        
        // Show share dialog
        startActivity(Intent.createChooser(shareIntent, "Share Mood Summary"))
    }
    
    /**
     * Build mood summary text
     */
    private fun buildMoodSummary(): String {
        val recentMoods = moodHistory.take(7) // Last 7 entries
        val summary = StringBuilder()
        summary.append("📊 My Mood Summary - HabiX App\n\n")
        
        recentMoods.forEach { mood ->
            summary.append("${mood.emoji} ${mood.date} at ${mood.time}\n")
            if (mood.note.isNotEmpty()) {
                summary.append("   \"${mood.note}\"\n")
            }
            summary.append("\n")
        }
        
        summary.append("Track your wellness with HabiX! 🌟")
        return summary.toString()
    }

    /**
     * Save current mood
     */
    private fun saveMood() {
        val note = etMoodNote.text.toString().trim()
        val currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        val moodEntry = MoodEntry(
            id = UUID.randomUUID().toString(),
            emoji = selectedMood,
            note = note,
            date = currentDate,
            time = currentTime
        )

        moodHistory.add(0, moodEntry) // Add to beginning
        saveMoodHistory()
        updateUI()

        // Clear input
        etMoodNote.text.clear()

        // Show feedback
        Toast.makeText(context, "Mood saved! 😊", Toast.LENGTH_SHORT).show()
    }

    /**
     * Load mood history from SharedPreferences
     */
    private fun loadMoodHistory() {
        val moodJson = sharedPreferences.getString("mood_history", null)
        if (moodJson != null) {
            val type = object : com.google.gson.reflect.TypeToken<List<MoodEntry>>() {}.type
            val savedMoods: List<MoodEntry> = gson.fromJson(moodJson, type)
            moodHistory.clear()
            moodHistory.addAll(savedMoods)
        }

        updateUI()
    }

    /**
     * Save mood history to SharedPreferences
     */
    private fun saveMoodHistory() {
        val moodJson = gson.toJson(moodHistory)
        sharedPreferences.edit()
            .putString("mood_history", moodJson)
            .apply()
    }

    /**
     * Update UI based on current data
     */
    private fun updateUI() {
        moodAdapter.updateMoods(moodHistory)

        // Show/hide empty state
        if (moodHistory.isEmpty()) {
            recyclerMoodHistory.visibility = View.GONE
            layoutEmptyState.visibility = View.VISIBLE
        } else {
            recyclerMoodHistory.visibility = View.VISIBLE
            layoutEmptyState.visibility = View.GONE
        }
    }
}
