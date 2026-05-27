package com.example.habix.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.habix.R

/**
 * OnboardingAdapter - Adapter for ViewPager2 to display onboarding screens
 * Features:
 * - 3 onboarding screens with different content
 * - Beautiful illustrations and descriptions
 * - Feature highlights for each screen
 */
class OnboardingAdapter : RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder>() {

    // Onboarding screen data
    private val onboardingScreens = listOf(
        OnboardingScreen(
            title = R.string.onboarding_1_title,
            description = R.string.onboarding_1_description,
            illustration = R.drawable.ic_habit_tracker,
            background = R.color.light_pink
        ),
        OnboardingScreen(
            title = R.string.onboarding_2_title,
            description = R.string.onboarding_2_description,
            illustration = R.drawable.ic_mood_journal,
            background = R.color.light_blue
        ),
        OnboardingScreen(
            title = R.string.onboarding_3_title,
            description = R.string.onboarding_3_description,
            illustration = R.drawable.ic_hydration,
            background = R.color.light_purple
        )
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OnboardingViewHolder {
        val layoutId = when (viewType) {
            0 -> R.layout.fragment_onboarding_1
            1 -> R.layout.fragment_onboarding_2
            2 -> R.layout.fragment_onboarding_3
            else -> R.layout.fragment_onboarding_1
        }

        val view = LayoutInflater.from(parent.context).inflate(layoutId, parent, false)
        return OnboardingViewHolder(view)
    }

    override fun onBindViewHolder(holder: OnboardingViewHolder, position: Int) {
        val screen = onboardingScreens[position]
        holder.bind(screen)
    }

    override fun getItemCount(): Int = onboardingScreens.size

    override fun getItemViewType(position: Int): Int = position

    /**
     * ViewHolder for onboarding screens
     */
    class OnboardingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        fun bind(screen: OnboardingScreen) {
            // The layout is already set up with the correct content
            // No additional binding needed as content is in XML
        }
    }

    /**
     * Data class for onboarding screen information
     */
    data class OnboardingScreen(
        val title: Int,
        val description: Int,
        val illustration: Int,
        val background: Int
    )
}