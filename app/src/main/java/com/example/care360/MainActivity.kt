package com.example.care360

import android.app.Application
import android.os.Build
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
import com.example.care360.ui.components.CommonTopBar
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.care360.ui.navigation.Routes
import com.example.care360.ui.screens.*
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.FirebaseApp

class MainActivity :
    ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Enable edge-to-edge only on supported Android versions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            enableEdgeToEdge()
        }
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

                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route

                val showBottomBar = when (currentRoute) {
                    Routes.HOME, Routes.VITALS, Routes.MEDICATION, Routes.HEALTH_INFO, Routes.NEARBY -> true
                    else -> false
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        if (showBottomBar) {
                            val topBarTitle = when (currentRoute) {
                                Routes.HOME -> "Home"
                                Routes.VITALS -> "Vitals History"
                                Routes.MEDICATION -> "Medications"
                                Routes.HEALTH_INFO -> "Health Info"
                                Routes.NEARBY -> "Nearby"
                                else -> "Care360"
                            }
                            CommonTopBar(
                                title = topBarTitle,
                                navController = navController
                            )
                        }
                    },
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = currentRoute == Routes.HOME,
                                    onClick = { navController.navigate(Routes.HOME) },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    label = { Text("Home") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == Routes.VITALS,
                                    onClick = { navController.navigate(Routes.VITALS) },
                                    icon = { Icon(Icons.Default.Speed, contentDescription = "Vitals") },
                                    label = { Text("Vitals") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == Routes.MEDICATION,
                                    onClick = { navController.navigate(Routes.MEDICATION) },
                                    icon = { Icon(Icons.Default.Medication, contentDescription = "Medication") },
                                    label = { Text("Meds") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == Routes.HEALTH_INFO,
                                    onClick = { navController.navigate(Routes.HEALTH_INFO) },
                                    icon = { Icon(Icons.Default.Info, contentDescription = "Info") },
                                    label = { Text("Info") }
                                )
                                NavigationBarItem(
                                    selected = currentRoute == Routes.NEARBY,
                                    onClick = { navController.navigate(Routes.NEARBY) },
                                    icon = { Icon(Icons.Default.LocalHospital, contentDescription = "Nearby") },
                                    label = { Text("Nearby") }
                                )
                            }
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
                        composable(Routes.PROFILE) { ProfileScreen(navController) }
                        composable(Routes.PROFILE_COMPLETION) { ProfileCompletionScreen(navController) }
                        composable(Routes.VITALS) { VitalsScreen() }
                        composable(Routes.MEDICATION) { MedicationScreen() }
                        composable(Routes.HEALTH_INFO) { HealthInfoScreen() }
                        composable(Routes.CHATBOT) { ChatbotScreen() }
                        composable(Routes.NEARBY) { NearbyScreen() }
                        composable(Routes.SOS) { SosScreen(navController) }
                        composable(Routes.LOGIN) { LoginScreen(navController) }
                        composable(Routes.SIGNUP) { SignupScreen(navController) }
                    }
                }
            }
        }
    }
}

