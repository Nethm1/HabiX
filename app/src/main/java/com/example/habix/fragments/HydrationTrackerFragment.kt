package com.example.habix.fragments

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.CircularProgressIndicator
import com.google.android.material.switchmaterial.SwitchMaterial
import com.example.habix.R
import com.example.habix.receivers.WaterReminderReceiver
import java.text.SimpleDateFormat
import java.util.*

class HydrationTrackerFragment : Fragment() {

    private lateinit var ivWaterBottle: ImageView
    private lateinit var progressCircular: CircularProgressIndicator
    private lateinit var tvWaterCount: TextView
    private lateinit var tvWaterGoal: TextView
    private lateinit var btnAddGlass: MaterialButton
    private lateinit var btnResetDay: MaterialButton
    private lateinit var switchNotifications: SwitchMaterial
    private lateinit var tvMotivation: TextView
    private lateinit var sharedPreferences: SharedPreferences

    private var waterCount = 0
    private val maxWater = 10
    private val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // Request notification permission
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            scheduleWaterReminders()
            Toast.makeText(context, "Reminders enabled! 💧", Toast.LENGTH_SHORT).show()
        } else {
            switchNotifications.isChecked = false
            Toast.makeText(context, "Permission denied. Cannot send reminders.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_hydration_tracker, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sharedPreferences = requireContext().getSharedPreferences("HabiX_Prefs", Context.MODE_PRIVATE)
        initializeViews(view)
        setupClickListeners()
        loadWaterData()
        updateUI()
    }

    private fun initializeViews(view: View) {
        ivWaterBottle = view.findViewById(R.id.iv_water_bottle)
        progressCircular = view.findViewById(R.id.progress_circular)
        tvWaterCount = view.findViewById(R.id.tv_water_count)
        tvWaterGoal = view.findViewById(R.id.tv_water_goal)
        btnAddGlass = view.findViewById(R.id.btn_add_glass)
        btnResetDay = view.findViewById(R.id.btn_reset_day)
        switchNotifications = view.findViewById(R.id.switch_notifications)
        tvMotivation = view.findViewById(R.id.tv_motivation)
    }

    private fun setupClickListeners() {
        btnAddGlass.setOnClickListener { addGlass() }
        btnResetDay.setOnClickListener { resetDay() }

        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) requestNotificationPermissionAndSchedule()
            else cancelWaterReminders()
            saveNotificationPreference(isChecked)
        }
    }

    private fun requestNotificationPermissionAndSchedule() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                        == PackageManager.PERMISSION_GRANTED -> scheduleWaterReminders()
                else -> notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else scheduleWaterReminders()
    }

    /** ✅ Schedule hydration reminders with AlarmManager */
    private fun scheduleWaterReminders() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), WaterReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(), 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val intervalMillis = 2 * 60 * 60 * 1000L // ⏰ every 2 hours
        val triggerAt = System.currentTimeMillis() + 5000 // start after 5 sec for test

        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            intervalMillis,
            pendingIntent
        )

        Toast.makeText(context, "Hydration reminders set every 2 hours 💧", Toast.LENGTH_SHORT).show()
    }

    private fun cancelWaterReminders() {
        val alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(requireContext(), WaterReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            requireContext(), 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        Toast.makeText(context, "Reminders cancelled.", Toast.LENGTH_SHORT).show()
    }

    private fun addGlass() {
        if (waterCount < maxWater) {
            waterCount++
            saveWaterData()
            updateUI()
            Toast.makeText(context, "Great! Keep drinking! 💧", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "You've reached your goal! 🎉", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resetDay() {
        waterCount = 0
        saveWaterData()
        updateUI()
        Toast.makeText(context, "Day reset! Start fresh! 💧", Toast.LENGTH_SHORT).show()
    }

    private fun updateUI() {
        tvWaterCount.text = waterCount.toString()
        tvWaterGoal.text = "/ $maxWater L"
        progressCircular.progress = (waterCount * 100) / maxWater
    }

    private fun loadWaterData() {
        waterCount = sharedPreferences.getInt("water_count_$currentDate", 0)
        switchNotifications.isChecked = sharedPreferences.getBoolean("hydration_notifications", true)
    }

    private fun saveWaterData() {
        sharedPreferences.edit().putInt("water_count_$currentDate", waterCount).apply()
    }

    private fun saveNotificationPreference(enabled: Boolean) {
        sharedPreferences.edit().putBoolean("hydration_notifications", enabled).apply()
    }
}
