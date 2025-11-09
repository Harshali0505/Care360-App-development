package com.example.care360

import androidx.multidex.MultiDexApplication
import com.google.firebase.FirebaseApp

class Care360App : MultiDexApplication() {
    override fun onCreate() {
        super.onCreate()
        // Initialize Firebase once, app-wide
        FirebaseApp.initializeApp(this)
    }
}
