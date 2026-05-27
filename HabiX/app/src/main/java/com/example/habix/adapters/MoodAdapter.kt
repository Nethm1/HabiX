package com.example.habix.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView
import com.example.habix.models.MoodEntry
import com.example.habix.R

/**
 * Adapter for displaying mood history in RecyclerView
 * Features:
 * - Display mood emoji, note, date, and time
 * - Different card colors based on mood
 * - Clean, modern design
 */
class MoodAdapter(
    private var moods: List<MoodEntry>
) : RecyclerView.Adapter<MoodAdapter.MoodViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoodViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mood_history, parent, false)
        return MoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoodViewHolder, position: Int) {
        holder.bind(moods[position])
    }

    override fun getItemCount(): Int = moods.size

    /**
     * Update the moods list
     */
    fun updateMoods(newMoods: List<MoodEntry>) {
        moods = newMoods
        notifyDataSetChanged()
    }

    /**
     * ViewHolder for mood items
     */
    inner class MoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: MaterialCardView = itemView.findViewById(R.id.card_mood)
        private val tvEmoji: TextView = itemView.findViewById(R.id.tv_mood_emoji)
        private val tvNote: TextView = itemView.findViewById(R.id.tv_mood_note)
        private val tvDateTime: TextView = itemView.findViewById(R.id.tv_mood_datetime)

        fun bind(mood: MoodEntry) {
            // Set mood details
            tvEmoji.text = mood.emoji
            tvNote.text = mood.note.ifEmpty { "No note" }
            tvDateTime.text = "${mood.date} at ${mood.time}"

            // Set card color based on mood
            setMoodCardColor(mood.emoji)
        }

        /**
         * Set card color based on mood emoji
         */
        private fun setMoodCardColor(emoji: String) {
            val colorRes = when (emoji) {
                "😄" -> R.color.light_pink
                "😊" -> R.color.light_blue
                "😐" -> R.color.gray_light
                "😢" -> R.color.light_blue
                "😡" -> R.color.light_purple
                "😴" -> R.color.gray_light
                else -> R.color.gray_light
            }

            cardView.setCardBackgroundColor(itemView.context.getColor(colorRes))
        }
    }
}