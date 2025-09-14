package com.example.care360.data.repository

import com.example.care360.data.local.Medicine
import com.example.care360.data.local.MedicineDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MedicinesRepository @Inject constructor(
    private val medicineDao: MedicineDao
) {
    fun getAllMedicines(): Flow<List<Medicine>> = medicineDao.getAll()
    
    suspend fun insertMedicine(medicine: Medicine) = medicineDao.insert(medicine)
    
    suspend fun updateMedicine(medicine: Medicine) = medicineDao.update(medicine)
    
    suspend fun deleteMedicine(medicine: Medicine) = medicineDao.delete(medicine)
    
    suspend fun deleteMedicineById(id: Long) = medicineDao.deleteById(id)
    
    suspend fun getMedicineById(id: Long): Medicine? = medicineDao.getById(id)
    
    fun getMedicinesByDateRange(startDate: String, endDate: String): Flow<List<Medicine>> = 
        medicineDao.getByDateRange(startDate, endDate)
    
    fun getMedicinesByDate(date: String): Flow<List<Medicine>> = 
        medicineDao.getByDate(date)
    
    fun getCurrentMedicines(currentDate: String): Flow<List<Medicine>> = 
        medicineDao.getCurrentMedicines(currentDate)
    
    suspend fun deleteAllMedicines() = medicineDao.deleteAll()
    
    // Helper function to create a new medicine
    fun createMedicine(
        medicineName: String,
        dosage: String,
        timeOfDay: String,
        startDate: String,
        endDate: String
    ): Medicine {
        return Medicine(
            medicineName = medicineName,
            dosage = dosage,
            timeOfDay = timeOfDay,
            startDate = startDate,
            endDate = endDate
        )
    }
}