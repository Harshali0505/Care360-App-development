package com.example.care360.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import com.example.care360.data.local.AppDatabase
import com.example.care360.data.local.EmergencyContact
import com.example.care360.ui.navigation.Routes
import androidx.navigation.NavController
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.google.firebase.auth.FirebaseAuth

/**
 * SOS Screen - Feature 6 Enhanced
 * Emergency SOS with contact selection and nearby hospitals
 */
@Composable
fun SosScreen(navController: NavController? = null) {
    val context = LocalContext.current
    val db = AppDatabase.getInstance(context)
    val emergencyContactDao = db.emergencyContactDao()
    val fused = LocationServices.getFusedLocationProviderClient(context)
    val scope = rememberCoroutineScope()
    
    val lastLoc = remember { mutableStateOf<Location?>(null) }
    val emergencyContacts = remember { mutableStateOf<List<EmergencyContact>>(emptyList()) }
    val selectedContact = remember { mutableStateOf<EmergencyContact?>(null) }
    var showAddContactDialog by remember { mutableStateOf(false) }
    
    // Get current user ID
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: "default"
    
    // Load emergency contacts
    LaunchedEffect(currentUserId) {
        emergencyContactDao.getAll(currentUserId).collect { contacts ->
            emergencyContacts.value = contacts
            // Set primary contact as default
            if (selectedContact.value == null && contacts.isNotEmpty()) {
                selectedContact.value = contacts.firstOrNull { it.isPrimary } ?: contacts.first()
            }
        }
    }
    
    val locPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) fused.lastLocation.addOnSuccessListener { lastLoc.value = it }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "🚨 Emergency SOS",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(Modifier.height(16.dp))
        
        // Emergency Contact Selection (Feature 6 Enhancement)
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Emergency Contact",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { showAddContactDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Contact")
                    }
                }
                
                if (emergencyContacts.value.isEmpty()) {
                    Text(
                        "No emergency contacts. Add one to use SOS.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Button(onClick = { showAddContactDialog = true }) {
                        Text("Add Emergency Contact")
                    }
                } else {
                    Spacer(Modifier.height(8.dp))
                    emergencyContacts.value.forEach { contact ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedContact.value?.id == contact.id,
                                onClick = { selectedContact.value = contact }
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = contact.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (contact.isPrimary) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    text = contact.phone,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (contact.isPrimary) {
                                Text(
                                    "Primary",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        // Location and SOS Actions
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Emergency Actions",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                // Get Location Button
                Button(
                    onClick = {
                        val perm = ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                        if (perm == PackageManager.PERMISSION_GRANTED) {
                            fused.lastLocation.addOnSuccessListener { lastLoc.value = it }
                        } else {
                            locPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = "Location")
                    Spacer(Modifier.width(8.dp))
                    Text("Get My Location")
                }
                
                if (lastLoc.value != null) {
                    Text(
                        "Location: ${lastLoc.value!!.latitude}, ${lastLoc.value!!.longitude}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                
                // Send SOS SMS Button
                Button(
                    onClick = {
                        val contact = selectedContact.value ?: EmergencyContact(
                            name = "Emergency",
                            phone = "112"
                        )
                        val loc = lastLoc.value
                        val body = if (loc != null) {
                            "🚨 EMERGENCY SOS! My location: ${loc.latitude},${loc.longitude}\nPlease help!"
                        } else {
                            "🚨 EMERGENCY SOS! Please contact me immediately!"
                        }
                        val uri = Uri.parse("smsto:${contact.phone}")
                        val intent = Intent(Intent.ACTION_SENDTO, uri).putExtra("sms_body", body)
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Sos, contentDescription = "SOS")
                    Spacer(Modifier.width(8.dp))
                    Text("Send SOS SMS", fontWeight = FontWeight.Bold)
                }
                
                // Nearby Hospitals Button (Feature 6 Enhancement)
                OutlinedButton(
                    onClick = { navController?.navigate(Routes.NEARBY) },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Icon(Icons.Default.LocalHospital, contentDescription = "Hospitals")
                    Spacer(Modifier.width(8.dp))
                    Text("Find Nearby Hospitals")
                }
            }
        }
    }
    
    // Add Emergency Contact Dialog
    if (showAddContactDialog) {
        AddEmergencyContactDialog(
            onDismiss = { showAddContactDialog = false },
            onAdd = { name, phone, isPrimary ->
                scope.launch {
                    if (isPrimary) {
                        emergencyContactDao.clearPrimary(currentUserId)
                    }
                    emergencyContactDao.insert(EmergencyContact(
                        userId = currentUserId,
                        name = name,
                        phone = phone,
                        isPrimary = isPrimary
                    ))
                }
                showAddContactDialog = false
            }
        )
    }
}

@Composable
private fun AddEmergencyContactDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var isPrimary by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Emergency Contact") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Contact Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isPrimary,
                        onCheckedChange = { isPrimary = it }
                    )
                    Text("Set as primary emergency contact")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAdd(name, phone, isPrimary) },
                enabled = name.isNotBlank() && phone.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


