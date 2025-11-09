package com.example.care360.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.*

@Entity(tableName = "vitals")
data class Vital(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String = "default", // Firebase user ID - ensures data is user-specific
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
    val userId: String = "default", // Firebase user ID - ensures data is user-specific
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

/**
 * Medicine Taken History - Feature 4 Enhancement
 * Tracks when medicines are taken or missed
 */
@Entity(tableName = "medicine_taken")
data class MedicineTaken(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String = "default", // Firebase user ID - ensures data is user-specific
    val medicineId: Long, // Foreign key to medicines table
    val medicineName: String, // Store medicine name for history
    val dosage: String, // Store dosage for history
    val date: String, // TEXT format: "2024-01-15"
    val timeOfDay: String, // morning/afternoon/evening/night
    val status: String, // "taken" or "missed"
    val takenDateTime: String? // When it was marked as taken, null if missed
) {
    companion object {
        fun getCurrentDateTime(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            return sdf.format(Date())
        }
    }
}

/**
 * Emergency Contact - Feature 6 Enhancement
 * Stores emergency contact information for SOS
 */
@Entity(tableName = "emergency_contacts")
data class EmergencyContact(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String = "default", // Firebase user ID - ensures data is user-specific
    val name: String, // Contact name
    val phone: String, // Phone number
    val isPrimary: Boolean = false // Primary emergency contact
)

/**
 * User Profile - Stores user health details
 * Used in Profile Screen
 */
@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val userId: String = "default", // Firebase user ID or default
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val age: Int? = null,
    val dateOfBirth: String = "",
    val bloodType: String = "",
    val healthCondition: String = "",
    val emergencyContact: String = "",
    val emergencyContactPhone: String = "",
    val height: String = "",
    val weight: String = "",
    val bmi: String = ""
)


