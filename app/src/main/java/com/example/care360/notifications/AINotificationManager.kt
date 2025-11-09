/**
 * EXPERIMENT 10: AI-Based Notifications & Alerts
 * 
 * This file implements an intelligent notification system that:
 * 1. Reminds about medicines at scheduled times
 * 2. Warns about abnormal health readings (from ML module)
 * 3. Alerts for upcoming doctor appointments
 * 
 * KEY FEATURES:
 * - Medication reminders based on user's schedule
 * - Health alerts from ML analysis of vitals
 * - Appointment reminders
 * - Smart notification timing
 * - Priority-based notification system
 * 
 * HOW IT WORKS:
 * - Uses AlarmManager for scheduled reminders
 * - Analyzes vitals using ML to generate health alerts
 * - Manages notification channels for different types
 * - Provides actionable notifications with context
 */

package com.example.care360.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.care360.MainActivity
import com.example.care360.R
import com.example.care360.ml.HealthAnalysis
import com.example.care360.ml.RiskLevel
import java.util.*

/**
 * AI Notification Manager
 * Manages all intelligent notifications in the app
 */
class AINotificationManager(private val context: Context) {
    
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    
    companion object {
        // Notification channels
        const val CHANNEL_MEDICATION = "medication_reminders"
        const val CHANNEL_HEALTH_ALERT = "health_alerts"
        const val CHANNEL_APPOINTMENT = "appointment_reminders"
        const val CHANNEL_GENERAL = "general_notifications"
        
        // Notification IDs
        const val NOTIFICATION_ID_MEDICATION_BASE = 1000
        const val NOTIFICATION_ID_HEALTH_ALERT = 2000
        const val NOTIFICATION_ID_APPOINTMENT = 3000
        const val NOTIFICATION_ID_GENERAL = 4000
    }
    
    init {
        createNotificationChannels()
    }
    
    /**
     * Create notification channels for different notification types
     * Required for Android Oreo (API 26+) and above
     */
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Medication reminders channel
            val medChannel = NotificationChannel(
                CHANNEL_MEDICATION,
                "Medication Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for taking your medications"
                enableVibration(true)
                enableLights(true)
            }
            
            // Health alerts channel
            val healthChannel = NotificationChannel(
                CHANNEL_HEALTH_ALERT,
                "Health Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts for abnormal health readings"
                enableVibration(true)
                enableLights(true)
                setShowBadge(true)
            }
            
            // Appointment reminders channel
            val appointmentChannel = NotificationChannel(
                CHANNEL_APPOINTMENT,
                "Appointment Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders for upcoming appointments"
                enableVibration(true)
            }
            
            // General notifications channel
            val generalChannel = NotificationChannel(
                CHANNEL_GENERAL,
                "General Notifications",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "General app notifications"
            }
            
            notificationManager.createNotificationChannels(
                listOf(medChannel, healthChannel, appointmentChannel, generalChannel)
            )
        }
    }
    
    /**
     * Show medication reminder notification
     * Called by AlarmManager at scheduled times
     */
    fun showMedicationReminder(medicineName: String, dosage: String, medicineId: Long) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("action", "open_medication")
            putExtra("medicine_id", medicineId)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            medicineId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_MEDICATION)
            .setSmallIcon(android.R.drawable.ic_menu_compass) // Use appropriate icon
            .setContentTitle("💊 Medication Reminder")
            .setContentText("Time to take $medicineName ($dosage)")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("It's time to take your medication.\n\nMedicine: $medicineName\nDosage: $dosage\n\nTap to log or update"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()
        
        notificationManager.notify(
            (NOTIFICATION_ID_MEDICATION_BASE + medicineId).toInt(),
            notification
        )
    }
    
    /**
     * Show health alert notification based on ML analysis
     * Triggered when vital signs are abnormal
     */
    fun showHealthAlert(analysis: HealthAnalysis) {
        val riskLevel = analysis.overallRisk
        val title = when (riskLevel) {
            RiskLevel.CRITICAL -> "🚨 Critical Health Alert"
            RiskLevel.HIGH -> "⚠️ Health Warning"
            RiskLevel.MODERATE -> "📊 Health Monitoring"
            RiskLevel.LOW -> "✅ Health Status"
        }
        
        val message = buildAlertMessage(analysis)
        
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("action", "open_vitals")
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_HEALTH_ALERT,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_HEALTH_ALERT)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText(buildDetailedAlertMessage(analysis)))
            .setPriority(getPriorityForRiskLevel(riskLevel))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()
        
        notificationManager.notify(NOTIFICATION_ID_HEALTH_ALERT, notification)
    }
    
    /**
     * Show appointment reminder notification
     */
    fun showAppointmentReminder(
        appointmentTitle: String,
        appointmentDate: String,
        appointmentTime: String,
        appointmentId: Long
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("action", "open_appointments")
            putExtra("appointment_id", appointmentId)
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            appointmentId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_APPOINTMENT)
            .setSmallIcon(android.R.drawable.ic_menu_my_calendar)
            .setContentTitle("📅 Appointment Reminder")
            .setContentText("Upcoming: $appointmentTitle")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("You have an appointment:\n\nTitle: $appointmentTitle\nDate: $appointmentDate\nTime: $appointmentTime"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .build()
        
        notificationManager.notify(
            (NOTIFICATION_ID_APPOINTMENT + appointmentId).toInt(),
            notification
        )
    }
    
    /**
     * Schedule health check reminder
     * Reminds user to log their vital signs
     */
    fun scheduleHealthCheckReminder() {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 9) // 9 AM
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            
            // If time has passed, schedule for tomorrow
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }
        
        val intent = Intent(context, HealthCheckReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        alarmManager.setRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }
    
    /**
     * Build alert message from health analysis
     */
    private fun buildAlertMessage(analysis: HealthAnalysis): String {
        val issues = mutableListOf<String>()
        
        if (!analysis.bloodPressureStatus.isNormal) {
            issues.add("Blood Pressure")
        }
        if (!analysis.sugarLevelStatus.isNormal) {
            issues.add("Blood Sugar")
        }
        if (!analysis.heartRateStatus.isNormal) {
            issues.add("Heart Rate")
        }
        if (!analysis.temperatureStatus.isNormal) {
            issues.add("Temperature")
        }
        
        return when {
            issues.isEmpty() -> "All vital signs are normal."
            issues.size == 1 -> "${issues[0]} readings are abnormal."
            else -> "Multiple vital signs need attention: ${issues.joinToString(", ")}"
        }
    }
    
    /**
     * Build detailed alert message with recommendations
     */
    private fun buildDetailedAlertMessage(analysis: HealthAnalysis): String {
        val builder = StringBuilder()
        
        builder.append("Health Analysis Results:\n\n")
        
        if (!analysis.bloodPressureStatus.isNormal) {
            builder.append("Blood Pressure: ${analysis.bloodPressureStatus.message}\n")
        }
        if (!analysis.sugarLevelStatus.isNormal) {
            builder.append("Blood Sugar: ${analysis.sugarLevelStatus.message}\n")
        }
        if (!analysis.heartRateStatus.isNormal) {
            builder.append("Heart Rate: ${analysis.heartRateStatus.message}\n")
        }
        if (!analysis.temperatureStatus.isNormal) {
            builder.append("Temperature: ${analysis.temperatureStatus.message}\n")
        }
        
        if (analysis.predictions.isNotEmpty()) {
            builder.append("\nRecommendations:\n")
            analysis.predictions.firstOrNull()?.recommendations?.take(2)?.forEach { rec ->
                builder.append("• $rec\n")
            }
        }
        
        return builder.toString()
    }
    
    /**
     * Get notification priority based on risk level
     */
    private fun getPriorityForRiskLevel(riskLevel: RiskLevel): Int {
        return when (riskLevel) {
            RiskLevel.CRITICAL -> NotificationCompat.PRIORITY_MAX
            RiskLevel.HIGH -> NotificationCompat.PRIORITY_HIGH
            RiskLevel.MODERATE -> NotificationCompat.PRIORITY_DEFAULT
            RiskLevel.LOW -> NotificationCompat.PRIORITY_LOW
        }
    }
    
    /**
     * Show health check reminder notification
     * Daily reminder to log vital signs
     */
    fun showHealthCheckReminder() {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("action", "open_vitals")
        }
        
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_GENERAL,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, CHANNEL_GENERAL)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle("💚 Daily Health Check")
            .setContentText("Remember to log your vital signs today")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("It's time for your daily health check!\n\nLog your blood pressure, sugar levels, and other vital signs to track your health progress."))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
        
        notificationManager.notify(NOTIFICATION_ID_GENERAL, notification)
    }
    
    /**
     * Cancel all medication reminders for a specific medicine
     */
    fun cancelMedicationReminders(medicineId: Long) {
        notificationManager.cancel((NOTIFICATION_ID_MEDICATION_BASE + medicineId).toInt())
    }
    
    /**
     * Cancel appointment reminder
     */
    fun cancelAppointmentReminder(appointmentId: Long) {
        notificationManager.cancel((NOTIFICATION_ID_APPOINTMENT + appointmentId).toInt())
    }
}

