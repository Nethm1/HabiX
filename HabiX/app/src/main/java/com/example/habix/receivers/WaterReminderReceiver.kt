package com.example.habix.receivers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.habix.R
import com.example.habix.activities.MainActivity

class WaterReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val channelId = "hydration_reminder_channel"
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // 🔔 Create Notification Channel (for Android 8+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Hydration Reminders",
                NotificationManager.IMPORTANCE_HIGH // 👈 Popup level importance
            )
            channel.description = "Reminds you to drink water regularly."
            notificationManager.createNotificationChannel(channel)
        }

        // 📱 Intent: Open app when user taps the notification
        val intentToOpen = Intent(context, MainActivity::class.java)
        intentToOpen.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intentToOpen,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 🎵 Add sound & popup priority
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        // 💧 Build the Notification
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_hydration) // make sure this icon exists
            .setContentTitle("💧 Time to Hydrate!")
            .setContentText("Stay healthy! Drink a glass of water now 🥤")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("💦 Stay hydrated! Your body will thank you for it.")
            )
            .setSound(soundUri)
            .setPriority(NotificationCompat.PRIORITY_HIGH) // 👈 ensures popup / heads-up
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        // 🚀 Show Notification (popup)
        notificationManager.notify(101, notification)
    }
}
