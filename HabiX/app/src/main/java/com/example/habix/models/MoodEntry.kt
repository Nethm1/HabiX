package com.example.habix.models

/**
 * Data class for mood entries
 */
data class MoodEntry(
    val id: String,
    val emoji: String,
    val note: String,
    val date: String,
    val time: String
)
