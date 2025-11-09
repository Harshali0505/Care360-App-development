package com.example.care360.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.care360.data.local.Medicine
import com.example.care360.data.repository.MedicinesRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MedicationViewModel(
    private val medicinesRepository: MedicinesRepository
) : ViewModel() {
    
    private val _medicines = MutableStateFlow<List<Medicine>>(emptyList())
    val medicines: StateFlow<List<Medicine>> = _medicines.asStateFlow()
    
    private fun getCurrentUserId(): String {
        return FirebaseAuth.getInstance().currentUser?.uid ?: "default"
    }
    
    init {
        loadMedicines()
    }
    
    private fun loadMedicines() {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            medicinesRepository.getAllMedicines(userId).collect { medicinesList ->
                _medicines.value = medicinesList
            }
        }
    }
    
    fun addMedicine(
        name: String,
        dosage: String,
        timeOfDay: String,
        startDate: String,
        endDate: String
    ) {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            val medicine = Medicine(
                userId = userId,
                medicineName = name,
                dosage = dosage,
                timeOfDay = timeOfDay,
                startDate = startDate,
                endDate = endDate
            )
            medicinesRepository.insertMedicine(medicine)
        }
    }
    
    fun updateMedicine(medicine: Medicine) {
        viewModelScope.launch {
            medicinesRepository.updateMedicine(medicine)
        }
    }
    
    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch {
            medicinesRepository.deleteMedicine(medicine)
        }
    }
    
    fun deleteMedicineById(id: Long) {
        viewModelScope.launch {
            val userId = getCurrentUserId()
            medicinesRepository.deleteMedicineById(id, userId)
        }
    }
}
