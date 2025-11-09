package com.example.care360.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.care360.ui.navigation.Routes
import kotlinx.coroutines.delay
import com.example.care360.data.remote.FirebaseAuthRepo
import com.example.care360.data.remote.FirestoreSync
import com.example.care360.data.local.AppDatabase
import androidx.compose.ui.platform.LocalContext

@Composable
fun SplashScreen(navController: NavController) {
    val visible = remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        visible.value = true
        delay(1600)
        val repo = runCatching { FirebaseAuthRepo() }.getOrNull()
        val isLoggedIn = repo?.isLoggedIn() == true
        if (isLoggedIn) {
            // Pull user-specific data before entering the app
            val uid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
            if (uid != null) {
                val vitals = FirestoreSync.pullVitals(uid)
                val meds = FirestoreSync.pullMedicines(uid)
                val db = AppDatabase.getInstance(context)
                // Update vitals with userId before inserting
                vitals.forEach { vital ->
                    db.vitalDao().insert(vital.copy(userId = uid))
                }
                // Update medicines with userId before inserting
                meds.forEach { medicine ->
                    db.medicineDao().insert(medicine.copy(userId = uid))
                }
                
                // Check if profile is complete
                val profile = db.userProfileDao().getByUserId(uid)
                if (profile == null || profile.name.isBlank() || profile.age == null || profile.emergencyContact.isBlank()) {
                    navController.navigate(Routes.PROFILE_COMPLETION) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                    return@LaunchedEffect
                }
            }
            navController.navigate(Routes.HOME) {
                popUpTo(Routes.SPLASH) { inclusive = true }
            }
        } else {
            navController.navigate(Routes.LOGIN) {
                popUpTo(Routes.SPLASH) { inclusive = true }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedVisibility(visible.value, enter = fadeIn() + scaleIn()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Care 360",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Your Health, Simplified",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontSize = 18.sp
                )
            }
        }
    }
}


