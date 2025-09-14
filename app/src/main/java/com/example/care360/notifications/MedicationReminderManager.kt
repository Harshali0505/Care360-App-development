package com.example.care360.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.care360.data.local.Medicine
import java.util.*

class MedicationReminderManager(private val context: Context) {
    
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    
    fun scheduleMedicationReminder(medicine: Medicine) {
        val reminderTimes = getReminderTimesForTimeOfDay(medicine.timeOfDay)
        
        reminderTimes.forEach { time ->
            val intent = Intent(context, MedicationReminderReceiver::class.java).apply {
                putExtra("medicine_id", medicine.id)
                putExtra("medicine_name", medicine.medicineName)
                putExtra("dosage", medicine.dosage)
                putExtra("time_of_day", medicine.timeOfDay)
            }
            
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                (medicine.id + time.hashCode()).toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, time.first)
                set(Calendar.MINUTE, time.second)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                
                // If the time has already passed today, schedule for tomorrow
                if (timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_MONTH, 1)
                }
            }
            
            alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        }
    }
    
    fun cancelMedicationReminder(medicine: Medicine) {
        val reminderTimes = getReminderTimesForTimeOfDay(medicine.timeOfDay)
        
        reminderTimes.forEach { time ->
            val intent = Intent(context, MedicationReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                (medicine.id + time.hashCode()).toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            
            alarmManager.cancel(pendingIntent)
        }
    }
    
    fun rescheduleAllReminders(medicines: List<Medicine>) {
        // Cancel all existing reminders
        medicines.forEach { cancelMedicationReminder(it) }
        
        // Schedule new reminders for active medicines
        val currentDate = Medicine.getCurrentDate()
        medicines.filter { medicine ->
            currentDate >= medicine.startDate && currentDate <= medicine.endDate
        }.forEach { scheduleMedicationReminder(it) }
    }
    
    private fun getReminderTimesForTimeOfDay(timeOfDay: String): List<Pair<Int, Int>> {
        return when (timeOfDay.lowercase()) {
            "morning" -> listOf(Pair(8, 0), Pair(8, 30)) // 8:00 AM and 8:30 AM
            "afternoon" -> listOf(Pair(14, 0), Pair(14, 30)) // 2:00 PM and 2:30 PM
            "evening" -> listOf(Pair(18, 0), Pair(18, 30)) // 6:00 PM and 6:30 PM
            "night" -> listOf(Pair(21, 0), Pair(21, 30)) // 9:00 PM and 9:30 PM
            else -> listOf(Pair(8, 0)) // Default to morning
        }
    }
}
