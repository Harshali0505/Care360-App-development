package com.example.care360

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import com.example.care360.ui.theme.Care360Theme
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.care360.ui.navigation.Routes
import com.example.care360.ui.screens.*
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Care360Theme {
                val navController = rememberNavController()
                val context = LocalContext.current
                LaunchedEffect(Unit) {
                    val channel = NotificationChannel(
                        "care360_reminders",
                        "Care 360 Reminders",
                        NotificationManager.IMPORTANCE_HIGH
                    )
                    val nm = context.getSystemService(NotificationManager::class.java)
                    nm.createNotificationChannel(channel)
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = true,
                                onClick = { navController.navigate(Routes.HOME) },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                label = { Text("Home") }
                            )
                            NavigationBarItem(
                                selected = false,
                                onClick = { navController.navigate(Routes.VITALS) },
                                icon = { Icon(Icons.Default.Speed, contentDescription = "Vitals") },
                                label = { Text("Vitals") }
                            )
                            NavigationBarItem(
                                selected = false,
                                onClick = { navController.navigate(Routes.MEDICATION) },
                                icon = { Icon(Icons.Default.Medication, contentDescription = "Medication") },
                                label = { Text("Meds") }
                            )
                            NavigationBarItem(
                                selected = false,
                                onClick = { navController.navigate(Routes.HEALTH_INFO) },
                                icon = { Icon(Icons.Default.Info, contentDescription = "Info") },
                                label = { Text("Info") }
                            )
                            NavigationBarItem(
                                selected = false,
                                onClick = { navController.navigate(Routes.NEARBY) },
                                icon = { Icon(Icons.Default.LocalHospital, contentDescription = "Nearby") },
                                label = { Text("Nearby") }
                            )
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Routes.SPLASH,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Routes.SPLASH) { SplashScreen(navController) }
                        composable(Routes.HOME) { HomeScreen(navController) }
                        composable(Routes.PROFILE) { ProfileScreen() }
                        composable(Routes.VITALS) { VitalsScreen() }
                        composable(Routes.MEDICATION) { MedicationScreen() }
                        composable(Routes.HEALTH_INFO) { HealthInfoScreen() }
                        composable(Routes.CHATBOT) { ChatbotScreen() }
                        composable(Routes.NEARBY) { NearbyScreen() }
                        composable(Routes.SOS) { SosScreen() }
                        composable(Routes.LOGIN) { LoginScreen(navController) }
                        composable(Routes.SIGNUP) { SignupScreen(navController) }
                    }
                }
            }
        }
    }
}
