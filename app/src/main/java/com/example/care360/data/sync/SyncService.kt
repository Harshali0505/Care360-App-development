package com.example.care360.data.sync

import android.util.Log
import com.example.care360.data.local.Medicine
import com.example.care360.data.local.Vital
import com.example.care360.data.network.NetworkManager
import com.example.care360.data.remote.FirestoreSync
import com.example.care360.data.repository.MedicinesRepository
import com.example.care360.data.repository.VitalsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncService @Inject constructor(
    private val networkManager: NetworkManager,
    private val vitalsRepository: VitalsRepository,
    private val medicinesRepository: MedicinesRepository
) {
    
    private val _syncStatus = kotlinx.coroutines.flow.MutableStateFlow(SyncStatus.IDLE)
    val syncStatus: Flow<SyncStatus> = _syncStatus.asStateFlow()
    
    private val _lastSyncTime = kotlinx.coroutines.flow.MutableStateFlow<Long?>(null)
    val lastSyncTime: Flow<Long?> = _lastSyncTime.asStateFlow()
    
    suspend fun syncData(userId: String) {
        if (!networkManager.isConnectedToInternet()) {
            _syncStatus.value = SyncStatus.NO_NETWORK
            Log.w("SyncService", "No internet connection available")
            return
        }
        
        try {
            _syncStatus.value = SyncStatus.SYNCING
            
            // Get local data
            val localVitals = vitalsRepository.getAllVitals(userId)
            val localMedicines = medicinesRepository.getAllMedicines(userId)
            
            // Convert Flow to List (in a real app, you'd handle this differently)
            val vitalsList = mutableListOf<Vital>()
            val medicinesList = mutableListOf<Medicine>()
            
            localVitals.collect { vitalsList.addAll(it) }
            localMedicines.collect { medicinesList.addAll(it) }
            
            // Sync to Firebase
            FirestoreSync.syncAllData(userId, vitalsList, medicinesList)
            
            // Pull remote data
            val remoteVitals = FirestoreSync.pullVitals(userId)
            val remoteMedicines = FirestoreSync.pullMedicines(userId)
            
            // Update local database with remote data
            // Ensure userId is set on pulled data
            remoteVitals.forEach { vital ->
                vitalsRepository.insertVital(vital.copy(userId = userId))
            }
            
            remoteMedicines.forEach { medicine ->
                medicinesRepository.insertMedicine(medicine.copy(userId = userId))
            }
            
            _syncStatus.value = SyncStatus.SUCCESS
            _lastSyncTime.value = System.currentTimeMillis()
            
            Log.d("SyncService", "Sync completed successfully")
            
        } catch (e: Exception) {
            _syncStatus.value = SyncStatus.ERROR
            Log.e("SyncService", "Sync failed", e)
        }
    }
    
    suspend fun syncVital(userId: String, vital: Vital) {
        if (!networkManager.isConnectedToInternet()) {
            Log.w("SyncService", "No internet connection for vital sync")
            return
        }
        
        try {
            FirestoreSync.pushVital(userId, vital)
            Log.d("SyncService", "Vital synced successfully")
        } catch (e: Exception) {
            Log.e("SyncService", "Vital sync failed", e)
        }
    }
    
    suspend fun syncMedicine(userId: String, medicine: Medicine) {
        if (!networkManager.isConnectedToInternet()) {
            Log.w("SyncService", "No internet connection for medicine sync")
            return
        }
        
        try {
            FirestoreSync.pushMedicine(userId, medicine)
            Log.d("SyncService", "Medicine synced successfully")
        } catch (e: Exception) {
            Log.e("SyncService", "Medicine sync failed", e)
        }
    }
    
    fun isOnline(): Boolean {
        return networkManager.isConnectedToInternet()
    }
    
    fun getNetworkType(): String {
        return networkManager.getNetworkType().name
    }
    
    fun getConnectionSpeed(): String {
        return networkManager.getConnectionSpeed().name
    }
}

enum class SyncStatus {
    IDLE,
    SYNCING,
    SUCCESS,
    ERROR,
    NO_NETWORK
}
