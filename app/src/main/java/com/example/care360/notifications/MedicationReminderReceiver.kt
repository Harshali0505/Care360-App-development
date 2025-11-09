/**
 * Medication Reminder Receiver
 * Broadcast receiver for medication reminders
 */

package com.example.care360.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class MedicationReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medicineName = intent.getStringExtra("medicine_name") ?: ""
        val dosage = intent.getStringExtra("dosage") ?: ""
        val medicineId = intent.getLongExtra("medicine_id", 0L)
        
        // Show medication reminder notification
        val notificationManager = AINotificationManager(context)
        notificationManager.showMedicationReminder(medicineName, dosage, medicineId)
    }
}

