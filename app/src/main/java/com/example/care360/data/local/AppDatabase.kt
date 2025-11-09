package com.example.care360.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Vital::class, Medicine::class, MedicineTaken::class, EmergencyContact::class, UserProfile::class], version = 6, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun vitalDao(): VitalDao
    abstract fun medicineDao(): MedicineDao
    abstract fun medicineTakenDao(): MedicineTakenDao
    abstract fun emergencyContactDao(): EmergencyContactDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "care360.db"
            ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
        }
    }
}


