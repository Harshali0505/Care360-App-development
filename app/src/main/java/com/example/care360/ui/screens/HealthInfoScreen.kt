package com.example.care360.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.care360.data.sync.SyncService
import com.example.care360.data.sync.SyncStatus
import com.example.care360.ui.vm.VitalsViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@Composable
fun HealthInfoScreen() {
    val scope = rememberCoroutineScope()
    var showSyncDialog by remember { mutableStateOf(false) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Text(
            text = "Health Information",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        // Sync Status Card
        SyncStatusCard(
            onSyncClick = { showSyncDialog = true }
        )
        
        Spacer(Modifier.height(16.dp))
        
        // Health Tips Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Health Tips",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                val healthTips = listOf(
                    "Drink at least 8 glasses of water daily",
                    "Get 7-8 hours of sleep each night",
                    "Exercise for at least 30 minutes daily",
                    "Eat a balanced diet with fruits and vegetables",
                    "Take medications as prescribed",
                    "Monitor your vital signs regularly"
                )
                
                healthTips.forEach { tip ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Tip",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        // App Features Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "App Features",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                val features = listOf(
                    "Vital Signs Tracking" to "Monitor your health metrics",
                    "Medication Reminders" to "Never miss a dose",
                    "Health Charts" to "Visualize your data trends",
                    "Cloud Sync" to "Access data anywhere",
                    "Offline Support" to "Works without internet",
                    "Emergency Contacts" to "Quick access to help"
                )
                
                features.forEach { (title, description) ->
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        // Technical Info Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Technical Information",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                Text(
                    text = "This app demonstrates all 5 mobile development experiments:",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                val experiments = listOf(
                    "1. UI Basics" to "Material Design 3 components and layouts",
                    "2. Navigation" to "Multi-screen navigation with bottom bar",
                    "3. Local Database" to "Room database for data persistence",
                    "4. Firebase Sync" to "Cloud data synchronization",
                    "5. Network Connectivity" to "Real-time network status monitoring"
                )
                
                experiments.forEach { (number, description) ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = number,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
    
    // Sync Dialog
    if (showSyncDialog) {
        SyncDialog(
            onDismiss = { showSyncDialog = false },
            onSync = { 
                scope.launch {
                    // Simulate sync
                    showSyncDialog = false
                }
            }
        )
    }
}

@Composable
private fun SyncStatusCard(
    onSyncClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Data Sync",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                
                Button(
                    onClick = onSyncClick,
                    modifier = Modifier.padding(8.dp)
                ) {
                    Icon(Icons.Default.Sync, contentDescription = "Sync")
                    Spacer(Modifier.width(8.dp))
                    Text("Sync Now")
                }
            }
            
            Spacer(Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SyncStatusItem("Local Data", "Available", Icons.Default.Storage)
                SyncStatusItem("Cloud Sync", "Enabled", Icons.Default.Cloud)
                SyncStatusItem("Network", "Connected", Icons.Default.Wifi)
            }
        }
    }
}

@Composable
private fun SyncStatusItem(
    label: String,
    status: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            contentDescription = label,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = status,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SyncDialog(
    onDismiss: () -> Unit,
    onSync: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sync Data") },
        text = { Text("This will synchronize your local data with the cloud. Continue?") },
        confirmButton = {
            TextButton(onClick = onSync) {
                Text("Sync")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}