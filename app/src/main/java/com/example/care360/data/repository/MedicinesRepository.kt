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
    fun getAllMedicines(userId: String): Flow<List<Medicine>> = medicineDao.getAll(userId)
    
    suspend fun insertMedicine(medicine: Medicine) = medicineDao.insert(medicine)
    
    suspend fun updateMedicine(medicine: Medicine) = medicineDao.update(medicine)
    
    suspend fun deleteMedicine(medicine: Medicine) = medicineDao.delete(medicine)
    
    suspend fun deleteMedicineById(id: Long, userId: String) = medicineDao.deleteById(id, userId)
    
    suspend fun getMedicineById(id: Long, userId: String): Medicine? = medicineDao.getById(id, userId)
    
    fun getMedicinesByDateRange(userId: String, startDate: String, endDate: String): Flow<List<Medicine>> = 
        medicineDao.getByDateRange(userId, startDate, endDate)
    
    fun getMedicinesByDate(userId: String, date: String): Flow<List<Medicine>> = 
        medicineDao.getByDate(userId, date)
    
    fun getCurrentMedicines(userId: String, currentDate: String): Flow<List<Medicine>> = 
        medicineDao.getCurrentMedicines(userId, currentDate)
    
    suspend fun deleteAllMedicines(userId: String) = medicineDao.deleteAll(userId)
    
    // Helper function to create a new medicine
    fun createMedicine(
        userId: String,
        medicineName: String,
        dosage: String,
        timeOfDay: String,
        startDate: String,
        endDate: String
    ): Medicine {
        return Medicine(
            userId = userId,
            medicineName = medicineName,
            dosage = dosage,
            timeOfDay = timeOfDay,
            startDate = startDate,
            endDate = endDate
        )
    }
}