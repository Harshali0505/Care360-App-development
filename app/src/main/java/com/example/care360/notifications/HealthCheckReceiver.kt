/**
 * Health Check Receiver
 * Broadcast receiver for health check reminders
 */

package com.example.care360.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class HealthCheckReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Show notification reminding user to log their vital signs
        val aiNotificationManager = AINotificationManager(context)
        aiNotificationManager.showHealthCheckReminder()
    }
}

