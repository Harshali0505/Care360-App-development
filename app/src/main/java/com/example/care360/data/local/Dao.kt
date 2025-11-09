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

    @Query("SELECT * FROM vitals WHERE userId = :userId ORDER BY dateTime DESC")
    fun getAll(userId: String): Flow<List<Vital>>

    @Query("SELECT * FROM vitals WHERE id = :id AND userId = :userId")
    suspend fun getById(id: Long, userId: String): Vital?

    @Query("SELECT * FROM vitals WHERE userId = :userId AND dateTime BETWEEN :startDate AND :endDate ORDER BY dateTime DESC")
    fun getByDateRange(userId: String, startDate: String, endDate: String): Flow<List<Vital>>

    @Query("SELECT * FROM vitals WHERE userId = :userId AND dateTime LIKE :date || '%' ORDER BY dateTime DESC")
    fun getByDate(userId: String, date: String): Flow<List<Vital>>

    @Query("SELECT * FROM vitals WHERE userId = :userId AND sugarLevel IS NOT NULL ORDER BY dateTime DESC")
    fun getSugarLevels(userId: String): Flow<List<Vital>>

    @Query("SELECT * FROM vitals WHERE userId = :userId AND heartRate IS NOT NULL ORDER BY dateTime DESC")
    fun getHeartRates(userId: String): Flow<List<Vital>>

    @Query("SELECT * FROM vitals WHERE userId = :userId AND bloodPressure IS NOT NULL ORDER BY dateTime DESC")
    fun getBloodPressures(userId: String): Flow<List<Vital>>

    @Query("DELETE FROM vitals WHERE id = :id AND userId = :userId")
    suspend fun deleteById(id: Long, userId: String)

    @Query("DELETE FROM vitals WHERE userId = :userId")
    suspend fun deleteAll(userId: String)
}

@Dao
interface MedicineDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(medicine: Medicine)

    @Update
    suspend fun update(medicine: Medicine)

    @Delete
    suspend fun delete(medicine: Medicine)

    @Query("SELECT * FROM medicines WHERE userId = :userId ORDER BY startDate DESC")
    fun getAll(userId: String): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE id = :id AND userId = :userId")
    suspend fun getById(id: Long, userId: String): Medicine?

    @Query("SELECT * FROM medicines WHERE userId = :userId AND startDate <= :currentDate AND endDate >= :currentDate ORDER BY timeOfDay")
    fun getActiveMedicines(userId: String, currentDate: String): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE userId = :userId AND timeOfDay = :timeOfDay AND startDate <= :currentDate AND endDate >= :currentDate ORDER BY startDate DESC")
    fun getMedicinesByTimeOfDay(userId: String, timeOfDay: String, currentDate: String): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE userId = :userId AND startDate BETWEEN :startDate AND :endDate ORDER BY startDate DESC")
    fun getByDateRange(userId: String, startDate: String, endDate: String): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE userId = :userId AND startDate LIKE :date || '%' ORDER BY startDate DESC")
    fun getByDate(userId: String, date: String): Flow<List<Medicine>>

    @Query("SELECT * FROM medicines WHERE userId = :userId AND startDate <= :currentDate AND endDate >= :currentDate ORDER BY timeOfDay")
    fun getCurrentMedicines(userId: String, currentDate: String): Flow<List<Medicine>>

    @Query("DELETE FROM medicines WHERE id = :id AND userId = :userId")
    suspend fun deleteById(id: Long, userId: String)

    @Query("DELETE FROM medicines WHERE userId = :userId")
    suspend fun deleteAll(userId: String)

    @Query("SELECT COUNT(*) FROM medicines WHERE userId = :userId AND startDate <= :currentDate AND endDate >= :currentDate")
    suspend fun getActiveMedicineCount(userId: String, currentDate: String): Int
}

/**
 * DAO for MedicineTaken tracking (Feature 4 Enhancement)
 */
@Dao
interface MedicineTakenDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(medicineTaken: MedicineTaken)

    @Update
    suspend fun update(medicineTaken: MedicineTaken)

    @Delete
    suspend fun delete(medicineTaken: MedicineTaken)

    @Query("SELECT * FROM medicine_taken WHERE userId = :userId ORDER BY date DESC, timeOfDay DESC")
    fun getAll(userId: String): Flow<List<MedicineTaken>>

    @Query("SELECT * FROM medicine_taken WHERE userId = :userId AND medicineId = :medicineId ORDER BY date DESC")
    fun getByMedicineId(userId: String, medicineId: Long): Flow<List<MedicineTaken>>

    @Query("SELECT * FROM medicine_taken WHERE userId = :userId AND date = :date ORDER BY timeOfDay DESC")
    fun getByDate(userId: String, date: String): Flow<List<MedicineTaken>>

    @Query("SELECT * FROM medicine_taken WHERE userId = :userId AND date BETWEEN :startDate AND :endDate ORDER BY date DESC, timeOfDay DESC")
    fun getByDateRange(userId: String, startDate: String, endDate: String): Flow<List<MedicineTaken>>

    @Query("SELECT * FROM medicine_taken WHERE userId = :userId AND medicineId = :medicineId AND date = :date AND timeOfDay = :timeOfDay LIMIT 1")
    suspend fun getByMedicineDateAndTime(userId: String, medicineId: Long, date: String, timeOfDay: String): MedicineTaken?

    @Query("SELECT * FROM medicine_taken WHERE userId = :userId AND status = :status ORDER BY date DESC")
    fun getByStatus(userId: String, status: String): Flow<List<MedicineTaken>>

    @Query("DELETE FROM medicine_taken WHERE id = :id AND userId = :userId")
    suspend fun deleteById(id: Long, userId: String)

    @Query("DELETE FROM medicine_taken WHERE userId = :userId AND medicineId = :medicineId")
    suspend fun deleteByMedicineId(userId: String, medicineId: Long)

    @Query("DELETE FROM medicine_taken WHERE userId = :userId")
    suspend fun deleteAll(userId: String)
}

/**
 * DAO for Emergency Contacts (Feature 6 Enhancement)
 */
@Dao
interface EmergencyContactDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contact: EmergencyContact)

    @Update
    suspend fun update(contact: EmergencyContact)

    @Delete
    suspend fun delete(contact: EmergencyContact)

    @Query("SELECT * FROM emergency_contacts WHERE userId = :userId ORDER BY isPrimary DESC, name ASC")
    fun getAll(userId: String): Flow<List<EmergencyContact>>

    @Query("SELECT * FROM emergency_contacts WHERE id = :id AND userId = :userId")
    suspend fun getById(id: Long, userId: String): EmergencyContact?

    @Query("SELECT * FROM emergency_contacts WHERE userId = :userId AND isPrimary = 1 LIMIT 1")
    suspend fun getPrimary(userId: String): EmergencyContact?

    @Query("UPDATE emergency_contacts SET isPrimary = 0 WHERE userId = :userId")
    suspend fun clearPrimary(userId: String)

    @Query("DELETE FROM emergency_contacts WHERE id = :id AND userId = :userId")
    suspend fun deleteById(id: Long, userId: String)

    @Query("DELETE FROM emergency_contacts WHERE userId = :userId")
    suspend fun deleteAll(userId: String)
}

/**
 * DAO for User Profile
 */
@Dao
interface UserProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: UserProfile)

    @Update
    suspend fun update(profile: UserProfile)

    @Query("SELECT * FROM user_profile WHERE userId = :userId LIMIT 1")
    suspend fun getByUserId(userId: String): UserProfile?

    @Query("SELECT * FROM user_profile WHERE userId = 'default' LIMIT 1")
    suspend fun getDefault(): UserProfile?

    @Query("DELETE FROM user_profile WHERE userId = :userId")
    suspend fun deleteByUserId(userId: String)

    @Query("DELETE FROM user_profile")
    suspend fun deleteAll()
}


