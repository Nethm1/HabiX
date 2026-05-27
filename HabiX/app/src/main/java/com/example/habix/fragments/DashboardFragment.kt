package com.example.habix.fragments

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.habix.R
import com.example.habix.models.MoodEntry
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

class DashboardFragment : Fragment() {

    private lateinit var lineChartMood: LineChart
    private lateinit var barChartHabits: BarChart
    private lateinit var pieChartHydration: PieChart
    private lateinit var tvWeekStats: TextView
    private lateinit var btnShareProgress: MaterialButton
    private lateinit var sharedPreferences: SharedPreferences
    private val gson = Gson()

    private val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    private val moodData = mutableListOf<Float>()
    private val habitData = mutableListOf<Float>()
    private val hydrationData = mutableListOf<Float>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_dashboard, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sharedPreferences = requireContext().getSharedPreferences("HabiX_Prefs", 0)

        lineChartMood = view.findViewById(R.id.line_chart_mood)
        barChartHabits = view.findViewById(R.id.bar_chart_habits)
        pieChartHydration = view.findViewById(R.id.pie_chart_hydration)
        tvWeekStats = view.findViewById(R.id.tv_week_stats)
        btnShareProgress = view.findViewById(R.id.btn_share_progress)

        btnShareProgress.setOnClickListener { shareProgress() }

        refreshDashboard()
    }

    override fun onResume() {
        super.onResume()
        refreshDashboard()
    }

    private fun refreshDashboard() {
        moodData.clear()
        habitData.clear()
        hydrationData.clear()

        loadWeeklyData()
        setupCharts()
        updateUI()
    }

    /** ----------------- Load Weekly Data ----------------- **/
    private fun loadWeeklyData() {
        val calendar = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        for (i in 6 downTo 0) {
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_MONTH, -i)
            val date = dateFormat.format(calendar.time)

            moodData.add(getMoodScoreForDate(date))
            habitData.add(getHabitScoreForDate(date))
            hydrationData.add(getHydrationScoreForDate(date))
        }
    }

    private fun getMoodScoreForDate(date: String): Float {
        val moodJson = sharedPreferences.getString("mood_history", null)
        if (moodJson != null) {
            val type = object : TypeToken<List<MoodEntry>>() {}.type
            val moodHistory: List<MoodEntry> = gson.fromJson(moodJson, type)
            val dayMoods = moodHistory.filter { it.date == date }

            if (dayMoods.isNotEmpty()) {
                return when (dayMoods.last().emoji) {
                    "😄" -> 5f
                    "😊" -> 4f
                    "😐" -> 3f
                    "😢" -> 2f
                    "😡" -> 1f
                    "😴" -> 2.5f
                    else -> 3f
                }
            }
        }
        return 3f
    }

    private fun getHabitScoreForDate(date: String): Float {
        val completed = sharedPreferences.getInt("completed_habits_$date", 0)
        val total = sharedPreferences.getInt("total_habits", 0)
        return if (total > 0) (completed * 100f) / total else 0f
    }

    private fun getHydrationScoreForDate(date: String): Float {
        val waterCount = sharedPreferences.getInt("water_count_$date", 0)
        return (waterCount * 100f) / 8
    }

    /** ----------------- Setup Charts ----------------- **/
    private fun setupCharts() {
        setupMoodChart()
        setupHabitChart()
        setupHydrationChart()
    }

    /** --- Mood Trend LineChart --- **/
    private fun setupMoodChart() {
        val entries = moodData.mapIndexed { index, value -> Entry(index.toFloat(), value) }

        val dataSet = LineDataSet(entries, "Mood Trend").apply {
            color = ContextCompat.getColor(requireContext(), R.color.primary_purple)
            setCircleColor(ContextCompat.getColor(requireContext(), R.color.primary_purple))
            lineWidth = 2.5f
            circleRadius = 5f
            setDrawFilled(true)
            fillColor = ContextCompat.getColor(requireContext(), R.color.light_purple)
            mode = LineDataSet.Mode.CUBIC_BEZIER
            valueTextColor = ContextCompat.getColor(requireContext(), R.color.gray_dark)
            valueTextSize = 10f
        }

        lineChartMood.apply {
            data = LineData(dataSet)
            description.isEnabled = false
            legend.isEnabled = false
            axisRight.isEnabled = false
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                valueFormatter = IndexAxisValueFormatter(weekDays)
                granularity = 1f
                setDrawGridLines(false)
            }
            axisLeft.apply {
                axisMinimum = 0f
                axisMaximum = 5.5f
                setDrawGridLines(false)
            }
            animateY(1000)
            invalidate()
        }
    }

    /** --- Habit Completion BarChart --- **/
    private fun setupHabitChart() {
        val entries = habitData.mapIndexed { index, value -> BarEntry(index.toFloat(), value) }

        val dataSet = BarDataSet(entries, "Habits").apply {
            color = ContextCompat.getColor(requireContext(), R.color.primary_pink)
            valueTextSize = 10f
            valueTextColor = ContextCompat.getColor(requireContext(), R.color.gray_dark)
        }

        barChartHabits.apply {
            data = BarData(dataSet)
            description.isEnabled = false
            legend.isEnabled = false
            axisRight.isEnabled = false
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                valueFormatter = IndexAxisValueFormatter(weekDays)
                granularity = 1f
                setDrawGridLines(false)
            }
            axisLeft.apply {
                axisMinimum = 0f
                axisMaximum = 100f
                setDrawGridLines(false)
            }
            animateY(1000)
            invalidate()
        }
    }

    /** --- Hydration PieChart --- **/
    private fun setupHydrationChart() {
        val avgHydration = if (hydrationData.isNotEmpty())
            hydrationData.average().toFloat() else 0f

        val entries = listOf(
            PieEntry(avgHydration, "Hydrated"),
            PieEntry(100f - avgHydration, "Remaining")
        )

        val dataSet = PieDataSet(entries, "").apply {
            colors = listOf(
                ContextCompat.getColor(requireContext(), R.color.primary_blue),
                ContextCompat.getColor(requireContext(), R.color.gray_light)
            )
            valueTextColor = ContextCompat.getColor(requireContext(), R.color.gray_dark)
            valueTextSize = 12f
        }

        pieChartHydration.apply {
            data = PieData(dataSet)
            description.isEnabled = false
            legend.isEnabled = false
            isDrawHoleEnabled = true
            holeRadius = 60f
            setHoleColor(ContextCompat.getColor(requireContext(), R.color.white))
            transparentCircleRadius = 64f
            animateY(1000)
            invalidate()
        }
    }

    /** ----------------- Weekly Summary + Share ----------------- **/
    private fun updateUI() {
        val avgMood = if (moodData.isNotEmpty()) moodData.average() else 0.0
        val avgHabits = if (habitData.isNotEmpty()) habitData.average() else 0.0
        val avgHydration = if (hydrationData.isNotEmpty()) hydrationData.average() else 0.0

        tvWeekStats.text = """
            📅 Weekly Summary:
            • Mood: ${String.format("%.1f", avgMood)}/5.0
            • Habits: ${String.format("%.1f", avgHabits)}%
            • Hydration: ${String.format("%.1f", avgHydration)}%
        """.trimIndent()
    }

    private fun shareProgress() {
        val avgMood = if (moodData.isNotEmpty()) moodData.average() else 0.0
        val avgHabits = if (habitData.isNotEmpty()) habitData.average() else 0.0
        val avgHydration = if (hydrationData.isNotEmpty()) hydrationData.average() else 0.0

        val shareText = """
            🌟 My HabiX Weekly Progress 🌟
            
            💖 Mood: ${String.format("%.1f", avgMood)}/5.0
            ✅ Habits: ${String.format("%.1f", avgHabits)}%
            💧 Hydration: ${String.format("%.1f", avgHydration)}%
            
            Building better habits every day with HabiX! 💪
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(intent, "Share via"))
    }
}
