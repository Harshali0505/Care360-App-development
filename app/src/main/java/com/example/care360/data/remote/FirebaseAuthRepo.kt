package com.example.care360.data.remote

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepo(private val auth: FirebaseAuth = FirebaseAuth.getInstance()) {
    suspend fun signIn(email: String, password: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    suspend fun signUp(email: String, password: String): Result<Unit> = runCatching {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    fun isLoggedIn(): Boolean = auth.currentUser != null
    fun signOut() = auth.signOut()
}


