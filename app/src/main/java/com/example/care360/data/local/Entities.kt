package com.example.care360.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.*

@Entity(tableName = "vitals")
data class Vital(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateTime: String, // TEXT format: "2024-01-15 14:30:00"
    val bloodPressure: String?, // TEXT format: "120/80"
    val sugarLevel: Double?, // REAL
    val heartRate: Int?, // INTEGER
    val spo2: Int?, // INTEGER
    val temperature: Double? // REAL
) {
    companion object {
        fun getCurrentDateTime(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            return sdf.format(Date())
        }
    }
}

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicineName: String, // TEXT
    val dosage: String, // TEXT format: "500mg"
    val timeOfDay: String, // TEXT: morning/afternoon/evening/night
    val startDate: String, // TEXT format: "2024-01-15"
    val endDate: String // TEXT format: "2024-02-15"
) {
    companion object {
        fun getCurrentDate(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return sdf.format(Date())
        }
        
        fun getTimeOfDay(): String {
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            return when (hour) {
                in 5..11 -> "morning"
                in 12..16 -> "afternoon"
                in 17..20 -> "evening"
                else -> "night"
            }
        }
    }
}


