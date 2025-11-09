package com.example.care360.ui.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.care360.data.local.AppDatabase
import com.example.care360.data.local.Medicine
import com.example.care360.data.local.MedicineTaken
import com.example.care360.data.local.Vital
import com.example.care360.notifications.MedicationReminderManager
import com.example.care360.ml.HealthAnalysisEngine
import com.example.care360.ml.HealthAnalysis
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import com.google.firebase.auth.FirebaseAuth
import com.example.care360.data.remote.FirestoreSync

class VitalsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val vitalDao = db.vitalDao()
    
    // Get current user ID
    private fun getCurrentUserId(): String {
        return FirebaseAuth.getInstance().currentUser?.uid ?: "default"
    }
    
    private val currentUserId = getCurrentUserId()
    
    val vitals = vitalDao.getAll(currentUserId).stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val sugarLevels = vitalDao.getSugarLevels(currentUserId).stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val heartRates = vitalDao.getHeartRates(currentUserId).stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val bloodPressures = vitalDao.getBloodPressures(currentUserId).stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    
    // ML Health Analysis - automatically updates when vitals change
    val healthAnalysis = vitals.map { vitalsList ->
        HealthAnalysisEngine.analyzeVitals(vitalsList)
    }.stateIn(viewModelScope, SharingStarted.Lazily, HealthAnalysisEngine.analyzeVitals(emptyList()))

    fun addSample() {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            val vital = Vital(
                userId = userId,
                dateTime = Vital.getCurrentDateTime(),
                bloodPressure = "120/80",
                sugarLevel = 95.0,
                heartRate = 72,
                spo2 = 98,
                temperature = 36.7
            )
            vitalDao.insert(vital)
            // Push to Firestore if user logged in
            if (userId != "default") {
                FirestoreSync.pushVital(userId, vital)
            }
        }
    }
    
    fun addVital(
        bloodPressure: String? = null,
        sugarLevel: Double? = null,
        heartRate: Int? = null,
        spo2: Int? = null,
        temperature: Double? = null
    ) {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            val vital = Vital(
                userId = userId,
                dateTime = Vital.getCurrentDateTime(),
                bloodPressure = bloodPressure,
                sugarLevel = sugarLevel,
                heartRate = heartRate,
                spo2 = spo2,
                temperature = temperature
            )
            vitalDao.insert(vital)
            // Push to Firestore if user logged in
            if (userId != "default") {
                FirestoreSync.pushVital(userId, vital)
            }
        }
    }
    
    fun updateVital(vital: Vital) {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            vitalDao.update(vital)
            if (userId != "default") {
                FirestoreSync.pushVital(userId, vital)
            }
        }
    }
    
    fun deleteVital(vital: Vital) {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            vitalDao.delete(vital)
            if (userId != "default") {
                FirestoreSync.deleteVital(userId, vital.id)
            }
        }
    }
    
    fun deleteVitalById(id: Long) {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            vitalDao.deleteById(id, userId)
        }
    }
}

class MedicinesViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val medicineDao = db.medicineDao()
    private val medicineTakenDao = db.medicineTakenDao()
    private val reminderManager = MedicationReminderManager(application)
    
    // Get current user ID
    private fun getCurrentUserId(): String {
        return FirebaseAuth.getInstance().currentUser?.uid ?: "default"
    }
    
    private val currentUserId = getCurrentUserId()
    private val currentDate = Medicine.getCurrentDate()
    
    val medicines = medicineDao.getAll(currentUserId).stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val activeMedicines = medicineDao.getActiveMedicines(currentUserId, currentDate).stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    
    // Medicine Taken Tracking (Feature 4 Enhancement)
    val medicinesTaken = medicineTakenDao.getAll(currentUserId).stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val todayMedicinesTaken = medicineTakenDao.getByDate(currentUserId, currentDate).stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addSample() {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            val medicine = Medicine(
                userId = userId,
                medicineName = "Paracetamol",
                dosage = "500mg",
                timeOfDay = "morning",
                startDate = Medicine.getCurrentDate(),
                endDate = Medicine.getCurrentDate()
            )
            medicineDao.insert(medicine)
            reminderManager.scheduleMedicationReminder(medicine)
            if (userId != "default") {
                FirestoreSync.pushMedicine(userId, medicine)
            }
        }
    }
    
    fun addMedicine(
        medicineName: String,
        dosage: String,
        timeOfDay: String = Medicine.getTimeOfDay(),
        endDate: String
    ) {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            val medicine = Medicine(
                userId = userId,
                medicineName = medicineName,
                dosage = dosage,
                timeOfDay = timeOfDay,
                startDate = Medicine.getCurrentDate(),
                endDate = endDate
            )
            medicineDao.insert(medicine)
            reminderManager.scheduleMedicationReminder(medicine)
            if (userId != "default") {
                FirestoreSync.pushMedicine(userId, medicine)
            }
        }
    }
    
    fun updateMedicine(medicine: Medicine) {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            medicineDao.update(medicine)
            // Reschedule reminder for updated medicine
            reminderManager.cancelMedicationReminder(medicine)
            val currentDate = Medicine.getCurrentDate()
            if (currentDate >= medicine.startDate && currentDate <= medicine.endDate) {
                reminderManager.scheduleMedicationReminder(medicine)
            }
            if (userId != "default") {
                FirestoreSync.pushMedicine(userId, medicine)
            }
        }
    }
    
    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            reminderManager.cancelMedicationReminder(medicine)
            medicineDao.delete(medicine)
            if (userId != "default") {
                FirestoreSync.deleteMedicine(userId, medicine.id)
            }
        }
    }
    
    fun deleteMedicineById(id: Long) {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            val medicine = medicineDao.getById(id, userId)
            medicine?.let {
                reminderManager.cancelMedicationReminder(it)
                medicineDao.deleteById(id, userId)
            }
        }
    }
    
    fun rescheduleAllReminders() {
        viewModelScope.launch {
            val allMedicines = medicines.value
            reminderManager.rescheduleAllReminders(allMedicines)
        }
    }
    
    // Mark medicine as taken (Feature 4 Enhancement)
    fun markMedicineTaken(medicine: Medicine) {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            val today = Medicine.getCurrentDate()
            val existing = medicineTakenDao.getByMedicineDateAndTime(userId, medicine.id, today, medicine.timeOfDay)
            
            if (existing != null) {
                // Update existing record
                medicineTakenDao.update(existing.copy(
                    status = "taken",
                    takenDateTime = MedicineTaken.getCurrentDateTime()
                ))
            } else {
                // Create new record
                val medicineTaken = MedicineTaken(
                    userId = userId,
                    medicineId = medicine.id,
                    medicineName = medicine.medicineName,
                    dosage = medicine.dosage,
                    date = today,
                    timeOfDay = medicine.timeOfDay,
                    status = "taken",
                    takenDateTime = MedicineTaken.getCurrentDateTime()
                )
                medicineTakenDao.insert(medicineTaken)
            }
        }
    }
    
    // Mark medicine as missed (Feature 4 Enhancement)
    fun markMedicineMissed(medicine: Medicine) {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            val today = Medicine.getCurrentDate()
            val existing = medicineTakenDao.getByMedicineDateAndTime(userId, medicine.id, today, medicine.timeOfDay)
            
            if (existing != null) {
                // Update existing record
                medicineTakenDao.update(existing.copy(
                    status = "missed",
                    takenDateTime = null
                ))
            } else {
                // Create new record
                val medicineTaken = MedicineTaken(
                    userId = userId,
                    medicineId = medicine.id,
                    medicineName = medicine.medicineName,
                    dosage = medicine.dosage,
                    date = today,
                    timeOfDay = medicine.timeOfDay,
                    status = "missed",
                    takenDateTime = null
                )
                medicineTakenDao.insert(medicineTaken)
            }
        }
    }
    
    // Get status for today's medicine
    suspend fun getTodayMedicineStatus(medicineId: Long, timeOfDay: String): String? {
        val userId = getCurrentUserId()
        val today = Medicine.getCurrentDate()
        val existing = medicineTakenDao.getByMedicineDateAndTime(userId, medicineId, today, timeOfDay)
        return existing?.status
    }
    
    // Get medicine history
    fun getMedicineHistory(medicineId: Long) = medicineTakenDao.getByMedicineId(getCurrentUserId(), medicineId)
}


