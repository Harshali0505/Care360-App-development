package com.example.care360.data.repository

import com.example.care360.data.local.AppDatabase
import com.example.care360.data.local.Medicine
import com.example.care360.data.local.Vital

class VitalRepository(private val db: AppDatabase) {
    val vitals = db.vitalDao().getAll()
    suspend fun add(vital: Vital) = db.vitalDao().insert(vital)
}

class MedicineRepository(private val db: AppDatabase) {
    val medicines = db.medicineDao().getAll()
    suspend fun add(medicine: Medicine) = db.medicineDao().insert(medicine)
}


