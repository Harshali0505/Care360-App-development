package com.example.care360.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * EXPERIMENT 6 & 7: Google Maps Integration & GPS Location Tracking
 * 
 * Placeholder screen shown until Google Maps API key is configured
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyScreen() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nearby Medical Facilities") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    "📍 Maps Feature",
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "To enable Maps and GPS features:",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(24.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Step 1: Get Google Maps API Key",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("• Go to Google Cloud Console")
                        Text("• Enable Maps SDK for Android")
                        Text("• Create API key")
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Step 2: Add to AndroidManifest.xml",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Replace YOUR_GOOGLE_MAPS_API_KEY")
                        Text("with your actual key")
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Step 3: Test Features",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("• Find nearby hospitals & pharmacies")
                        Text("• Get current location")
                        Text("• Calculate distances")
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    "✅ Other features work without API key!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Try Chatbot, ML Analysis & Notifications",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// Uncomment below and comment above once API key is configured:
// @Composable
// fun NearbyScreen() {
//     MapsScreen()
// }
