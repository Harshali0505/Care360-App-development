package com.example.care360.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface VitalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vital: Vital)

    @Update
    suspend fun update(vital: Vital)

    @Delete
    suspend fun delete(vital: Vital)

    @Query("SELECT * FROM vitals ORDER BY dateTime DESC")
    fun getAll(): Flow<List<Vital>>

    @Query("SELECT * FROM vitals WHERE id = :id")
    suspend fun getById(id: Long): Vital?

    @Query("SELECT * FROM vitals WHERE dateTime BETWEEN :startDate AND :endDate ORDER BY dateTime DESC")
    fun getByDateRange(startDate: String, endDate: String): Flow<List<Vital>>

    @Query("SELECT * FROM vitals WHERE dateTime LIKE :date || '%' ORDER BY dateTime DESC")
    fun getByDate(date: String): Flow<List<Vital>>

    @Query("SELECT * FROM vitals WHERE sugarLevel IS NOT NULL ORDER BY dateTime DESC")
    fun getSugarLevels(): Flow<List<Vital>>

    @Query("SELECT * FROM vitals WHERE heartRate IS NOT NULL ORDER BY dateTime DESC")
    fun getHeartRates(): Flow<List<Vital>>

    @Query("SELECT * FROM vitals WHERE bloodPressure IS NOT NULL ORDER BY dateTime DESC")
    fun getBloodPressures(): Flow<List<Vital>>

    @Query("DELETE FROM vitals WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM vitals")
    suspend fun deleteAll()
}

@Dao
interface MedicineDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(medicine: Medicine)

    @Update
    suspend fun update(medicine: Medicine)

    @Delete
    suspend fun delete(medicine: Medicine)

    @Query("SELECT * FROM medicines ORDER BY startDate DESC")
    fun getAll(): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE id = :id")
    suspend fun getById(id: Long): Medicine?

    @Query("SELECT * FROM medicines WHERE startDate <= :currentDate AND endDate >= :currentDate ORDER BY timeOfDay")
    fun getActiveMedicines(currentDate: String): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE timeOfDay = :timeOfDay AND startDate <= :currentDate AND endDate >= :currentDate ORDER BY startDate DESC")
    fun getMedicinesByTimeOfDay(timeOfDay: String, currentDate: String): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE startDate BETWEEN :startDate AND :endDate ORDER BY startDate DESC")
    fun getByDateRange(startDate: String, endDate: String): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE startDate LIKE :date || '%' ORDER BY startDate DESC")
    fun getByDate(date: String): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE startDate <= :currentDate AND endDate >= :currentDate ORDER BY timeOfDay")
    fun getCurrentMedicines(currentDate: String): Flow<List<Medicine>>

    @Query("DELETE FROM medicines WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM medicines")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM medicines WHERE startDate <= :currentDate AND endDate >= :currentDate")
    suspend fun getActiveMedicineCount(currentDate: String): Int
}


