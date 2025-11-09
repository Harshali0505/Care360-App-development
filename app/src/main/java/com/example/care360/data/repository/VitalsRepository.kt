package com.example.care360.data.repository

import com.example.care360.data.local.Vital
import com.example.care360.data.local.VitalDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VitalsRepository @Inject constructor(
    private val vitalDao: VitalDao
) {
    fun getAllVitals(userId: String): Flow<List<Vital>> = vitalDao.getAll(userId)
    
    suspend fun insertVital(vital: Vital) = vitalDao.insert(vital)
    
    suspend fun updateVital(vital: Vital) = vitalDao.update(vital)
    
    suspend fun deleteVital(vital: Vital) = vitalDao.delete(vital)
    
    suspend fun deleteVitalById(id: Long, userId: String) = vitalDao.deleteById(id, userId)
    
    suspend fun getVitalById(id: Long, userId: String): Vital? = vitalDao.getById(id, userId)
    
    fun getVitalsByDateRange(userId: String, startDate: String, endDate: String): Flow<List<Vital>> = 
        vitalDao.getByDateRange(userId, startDate, endDate)
    
    fun getVitalsByDate(userId: String, date: String): Flow<List<Vital>> = 
        vitalDao.getByDate(userId, date)
    
    fun getSugarLevels(userId: String): Flow<List<Vital>> = vitalDao.getSugarLevels(userId)
    
    fun getHeartRates(userId: String): Flow<List<Vital>> = vitalDao.getHeartRates(userId)
    
    fun getBloodPressures(userId: String): Flow<List<Vital>> = vitalDao.getBloodPressures(userId)
    
    suspend fun deleteAllVitals(userId: String) = vitalDao.deleteAll(userId)
    
    // Helper function to create a new vital with current timestamp
    fun createVital(
        userId: String,
        bloodPressure: String? = null,
        sugarLevel: Double? = null,
        heartRate: Int? = null,
        spo2: Int? = null,
        temperature: Double? = null
    ): Vital {
        return Vital(
            userId = userId,
            dateTime = Vital.getCurrentDateTime(),
            bloodPressure = bloodPressure,
            sugarLevel = sugarLevel,
            heartRate = heartRate,
            spo2 = spo2,
            temperature = temperature
        )
    }
}
