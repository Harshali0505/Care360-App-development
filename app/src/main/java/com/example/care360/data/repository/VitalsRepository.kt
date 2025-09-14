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
    fun getAllVitals(): Flow<List<Vital>> = vitalDao.getAll()
    
    suspend fun insertVital(vital: Vital) = vitalDao.insert(vital)
    
    suspend fun updateVital(vital: Vital) = vitalDao.update(vital)
    
    suspend fun deleteVital(vital: Vital) = vitalDao.delete(vital)
    
    suspend fun deleteVitalById(id: Long) = vitalDao.deleteById(id)
    
    suspend fun getVitalById(id: Long): Vital? = vitalDao.getById(id)
    
    fun getVitalsByDateRange(startDate: String, endDate: String): Flow<List<Vital>> = 
        vitalDao.getByDateRange(startDate, endDate)
    
    fun getVitalsByDate(date: String): Flow<List<Vital>> = 
        vitalDao.getByDate(date)
    
    fun getSugarLevels(): Flow<List<Vital>> = vitalDao.getSugarLevels()
    
    fun getHeartRates(): Flow<List<Vital>> = vitalDao.getHeartRates()
    
    fun getBloodPressures(): Flow<List<Vital>> = vitalDao.getBloodPressures()
    
    suspend fun deleteAllVitals() = vitalDao.deleteAll()
    
    // Helper function to create a new vital with current timestamp
    fun createVital(
        bloodPressure: String? = null,
        sugarLevel: Double? = null,
        heartRate: Int? = null,
        spo2: Int? = null,
        temperature: Double? = null
    ): Vital {
        return Vital(
            dateTime = Vital.getCurrentDateTime(),
            bloodPressure = bloodPressure,
            sugarLevel = sugarLevel,
            heartRate = heartRate,
            spo2 = spo2,
            temperature = temperature
        )
    }
}
