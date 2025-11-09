package com.example.care360.data.remote

import android.util.Log
import com.example.care360.data.local.Medicine
import com.example.care360.data.local.Vital
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object FirestoreSync {
    @Volatile
    private var firestoreInstance: FirebaseFirestore? = null
    private val initLock = Any()
    
    private fun dbOrNull(): FirebaseFirestore? = synchronized(initLock) {
        if (firestoreInstance != null) {
            return firestoreInstance
        }
        
        return try {
            // Try to get Firestore instance with error handling
            val instance = FirebaseFirestore.getInstance()
            firestoreInstance = instance
            instance
        } catch (e: NoClassDefFoundError) {
            Log.e("FirestoreSync", "gRPC classes not found - Firestore disabled", e)
            null
        } catch (t: Throwable) {
            Log.w("FirestoreSync", "Failed to initialize Firestore", t)
            null
        }
    }

    // Vitals Sync
    suspend fun pushVital(userId: String, vital: Vital) {
        val db = dbOrNull() ?: return
        runCatching { 
            db.collection("users")
                .document(userId)
                .collection("vitals")
                .document(vital.id.toString())
                .set(vital)
                .await() 
        }
        .onFailure { Log.w("FirestoreSync", "pushVital failed", it) }
        .onSuccess { Log.d("FirestoreSync", "Vital synced successfully") }
    }

    suspend fun pullVitals(userId: String): List<Vital> {
        val db = dbOrNull() ?: return emptyList()
        return runCatching {
            db.collection("users")
                .document(userId)
                .collection("vitals")
                .get()
                .await()
                .toObjects(Vital::class.java)
        }
        .onFailure { Log.w("FirestoreSync", "pullVitals failed", it) }
        .getOrElse { emptyList() }
    }

    suspend fun deleteVital(userId: String, vitalId: Long) {
        val db = dbOrNull() ?: return
        runCatching {
            db.collection("users")
                .document(userId)
                .collection("vitals")
                .document(vitalId.toString())
                .delete()
                .await()
        }
        .onFailure { Log.w("FirestoreSync", "deleteVital failed", it) }
    }

    // Medicines Sync
    suspend fun pushMedicine(userId: String, medicine: Medicine) {
        val db = dbOrNull() ?: return
        runCatching { 
            db.collection("users")
                .document(userId)
                .collection("medicines")
                .document(medicine.id.toString())
                .set(medicine)
                .await() 
        }
        .onFailure { Log.w("FirestoreSync", "pushMedicine failed", it) }
        .onSuccess { Log.d("FirestoreSync", "Medicine synced successfully") }
    }

    suspend fun pullMedicines(userId: String): List<Medicine> {
        val db = dbOrNull() ?: return emptyList()
        return runCatching {
            db.collection("users")
                .document(userId)
                .collection("medicines")
                .get()
                .await()
                .toObjects(Medicine::class.java)
        }
        .onFailure { Log.w("FirestoreSync", "pullMedicines failed", it) }
        .getOrElse { emptyList() }
    }

    suspend fun deleteMedicine(userId: String, medicineId: Long) {
        val db = dbOrNull() ?: return
        runCatching {
            db.collection("users")
                .document(userId)
                .collection("medicines")
                .document(medicineId.toString())
                .delete()
                .await()
        }
        .onFailure { Log.w("FirestoreSync", "deleteMedicine failed", it) }
    }

    // Batch Sync
    suspend fun syncAllData(userId: String, vitals: List<Vital>, medicines: List<Medicine>) {
        Log.d("FirestoreSync", "Starting batch sync for user: $userId")
        
        // Sync vitals
        vitals.forEach { vital ->
            pushVital(userId, vital)
        }
        
        // Sync medicines
        medicines.forEach { medicine ->
            pushMedicine(userId, medicine)
        }
        
        Log.d("FirestoreSync", "Batch sync completed")
    }

    // Check sync status
    suspend fun isOnline(): Boolean {
        return try {
            val db = dbOrNull()
            db != null
        } catch (e: Exception) {
            false
        }
    }
}


