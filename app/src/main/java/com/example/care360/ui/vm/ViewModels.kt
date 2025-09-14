package com.example.care360.ui.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.care360.data.local.AppDatabase
import com.example.care360.data.local.Medicine
import com.example.care360.data.local.Vital
import com.example.care360.notifications.MedicationReminderManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VitalsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val vitalDao = db.vitalDao()
    val vitals = vitalDao.getAll().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val sugarLevels = vitalDao.getSugarLevels().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val heartRates = vitalDao.getHeartRates().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val bloodPressures = vitalDao.getBloodPressures().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addSample() {
        viewModelScope.launch {
            val vital = Vital(
                dateTime = Vital.getCurrentDateTime(),
                bloodPressure = "120/80",
                sugarLevel = 95.0,
                heartRate = 72,
                spo2 = 98,
                temperature = 36.7
            )
            vitalDao.insert(vital)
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
            val vital = Vital(
                dateTime = Vital.getCurrentDateTime(),
                bloodPressure = bloodPressure,
                sugarLevel = sugarLevel,
                heartRate = heartRate,
                spo2 = spo2,
                temperature = temperature
            )
            vitalDao.insert(vital)
        }
    }
    
    fun updateVital(vital: Vital) {
        viewModelScope.launch {
            vitalDao.update(vital)
        }
    }
    
    fun deleteVital(vital: Vital) {
        viewModelScope.launch {
            vitalDao.delete(vital)
        }
    }
    
    fun deleteVitalById(id: Long) {
        viewModelScope.launch {
            vitalDao.deleteById(id)
        }
    }
}

class MedicinesViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val medicineDao = db.medicineDao()
    private val reminderManager = MedicationReminderManager(application)
    
    val medicines = medicineDao.getAll().stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val activeMedicines = medicineDao.getActiveMedicines(Medicine.getCurrentDate()).stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addSample() {
        viewModelScope.launch {
            val medicine = Medicine(
                medicineName = "Paracetamol",
                dosage = "500mg",
                timeOfDay = "morning",
                startDate = Medicine.getCurrentDate(),
                endDate = Medicine.getCurrentDate()
            )
            medicineDao.insert(medicine)
            reminderManager.scheduleMedicationReminder(medicine)
        }
    }
    
    fun addMedicine(
        medicineName: String,
        dosage: String,
        timeOfDay: String = Medicine.getTimeOfDay(),
        endDate: String
    ) {
        viewModelScope.launch {
            val medicine = Medicine(
                medicineName = medicineName,
                dosage = dosage,
                timeOfDay = timeOfDay,
                startDate = Medicine.getCurrentDate(),
                endDate = endDate
            )
            medicineDao.insert(medicine)
            reminderManager.scheduleMedicationReminder(medicine)
        }
    }
    
    fun updateMedicine(medicine: Medicine) {
        viewModelScope.launch {
            medicineDao.update(medicine)
            // Reschedule reminder for updated medicine
            reminderManager.cancelMedicationReminder(medicine)
            val currentDate = Medicine.getCurrentDate()
            if (currentDate >= medicine.startDate && currentDate <= medicine.endDate) {
                reminderManager.scheduleMedicationReminder(medicine)
            }
        }
    }
    
    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch {
            reminderManager.cancelMedicationReminder(medicine)
            medicineDao.delete(medicine)
        }
    }
    
    fun deleteMedicineById(id: Long) {
        viewModelScope.launch {
            val medicine = medicineDao.getById(id)
            medicine?.let {
                reminderManager.cancelMedicationReminder(it)
                medicineDao.deleteById(id)
            }
        }
    }
    
    fun rescheduleAllReminders() {
        viewModelScope.launch {
            val allMedicines = medicines.value
            reminderManager.rescheduleAllReminders(allMedicines)
        }
    }
}


