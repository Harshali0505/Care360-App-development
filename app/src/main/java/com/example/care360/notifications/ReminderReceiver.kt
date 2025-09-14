package com.example.care360.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.care360.MainActivity
import com.example.care360.R

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "Care 360 Reminder"
        val message = intent.getStringExtra("message") ?: "Time for your medication"

        createNotificationChannel(context)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        with(NotificationManagerCompat.from(context)) {
            notify(title.hashCode(), builder.build())
        }
    }
    
    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Care 360 Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "General reminders for Care 360 app"
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    companion object {
        private const val CHANNEL_ID = "care360_reminders"
    }
}

class MedicationReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medicineId = intent.getLongExtra("medicine_id", -1)
        val medicineName = intent.getStringExtra("medicine_name") ?: "Unknown Medicine"
        val dosage = intent.getStringExtra("dosage") ?: ""
        val timeOfDay = intent.getStringExtra("time_of_day") ?: ""
        
        if (medicineId != -1L) {
            showMedicationReminder(context, medicineId, medicineName, dosage, timeOfDay)
        }
    }
    
    private fun showMedicationReminder(
        context: Context,
        medicineId: Long,
        medicineName: String,
        dosage: String,
        timeOfDay: String
    ) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                MEDICATION_CHANNEL_ID,
                "Medication Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for taking medications"
                enableVibration(true)
                enableLights(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
        
        // Create intent to open the app when notification is tapped
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("open_medication_screen", true)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            medicineId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, MEDICATION_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher) // Using launcher icon for now
            .setContentTitle("💊 Time for your medication!")
            .setContentText("$medicineName ($dosage) - $timeOfDay")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("It's time to take your $timeOfDay medication: $medicineName ($dosage)"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVibrate(longArrayOf(0, 1000, 500, 1000))
            .setLights(0xFF69B4, 1000, 1000)
            .build()
        
        notificationManager.notify(medicineId.toInt(), notification)
    }
    
    companion object {
        private const val MEDICATION_CHANNEL_ID = "medication_reminders"
    }
}


