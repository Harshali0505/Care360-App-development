package com.example.care360.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.care360.ui.vm.VitalsViewModel
import com.example.care360.data.remote.FirestoreSync
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun VitalsScreen() {
    val vm: VitalsViewModel = viewModel()
    val vitals = vm.vitals.collectAsState()
    val scope = rememberCoroutineScope()
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedVital by remember { mutableStateOf<com.example.care360.data.local.Vital?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Vitals History", style = MaterialTheme.typography.titleLarge)
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.padding(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Vital")
                Spacer(Modifier.width(8.dp))
                Text("Add Vital")
            }
        }
        
        Spacer(Modifier.height(12.dp))
        
        // Chart Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Vitals Trends", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
        SimpleHeartRateChart(vitals.value.take(20).reversed())
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        // Vitals List
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(vitals.value) { vital ->
                VitalCard(
                    vital = vital,
                    onEdit = { 
                        selectedVital = vital
                        showEditDialog = true 
                    },
                    onDelete = { vm.deleteVital(vital) }
                )
            }
        }
    }
    
    // Add Vital Dialog
    if (showAddDialog) {
        AddVitalDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { bloodPressure, sugarLevel, heartRate, spo2, temperature ->
                vm.addVital(bloodPressure, sugarLevel, heartRate, spo2, temperature)
                showAddDialog = false
            }
        )
    }
    
    // Edit Vital Dialog
    if (showEditDialog && selectedVital != null) {
        EditVitalDialog(
            vital = selectedVital!!,
            onDismiss = { 
                showEditDialog = false
                selectedVital = null
            },
            onUpdate = { updatedVital ->
                vm.updateVital(updatedVital)
                showEditDialog = false
                selectedVital = null
            }
        )
    }
}

@Composable
fun VitalCard(
    vital: com.example.care360.data.local.Vital,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = vital.dateTime,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    vital.bloodPressure?.let { 
                        Text("BP: $it", style = MaterialTheme.typography.bodyMedium) 
                    }
                    vital.heartRate?.let { 
                        Text("HR: $it", style = MaterialTheme.typography.bodyMedium) 
                    }
                }
                
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    vital.spo2?.let { 
                        Text("SpO₂: $it%", style = MaterialTheme.typography.bodyMedium) 
                    }
                    vital.sugarLevel?.let { 
                        Text("Sugar: $it mg/dL", style = MaterialTheme.typography.bodyMedium) 
                    }
                    vital.temperature?.let { 
                        Text("Temp: $it°C", style = MaterialTheme.typography.bodyMedium) 
                    }
                }
            }
            
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }
        }
    }
}

@Composable
fun AddVitalDialog(
    onDismiss: () -> Unit,
    onAdd: (String?, Double?, Int?, Int?, Double?) -> Unit
) {
    var bloodPressure by remember { mutableStateOf("") }
    var sugarLevel by remember { mutableStateOf("") }
    var heartRate by remember { mutableStateOf("") }
    var spo2 by remember { mutableStateOf("") }
    var temperature by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Vital") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = bloodPressure,
                    onValueChange = { bloodPressure = it },
                    label = { Text("Blood Pressure (e.g., 120/80)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sugarLevel,
                    onValueChange = { sugarLevel = it },
                    label = { Text("Sugar Level (mg/dL)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = heartRate,
                    onValueChange = { heartRate = it },
                    label = { Text("Heart Rate (BPM)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = spo2,
                    onValueChange = { spo2 = it },
                    label = { Text("SpO₂ (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = temperature,
                    onValueChange = { temperature = it },
                    label = { Text("Temperature (°C)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onAdd(
                        bloodPressure.takeIf { it.isNotEmpty() },
                        sugarLevel.toDoubleOrNull(),
                        heartRate.toIntOrNull(),
                        spo2.toIntOrNull(),
                        temperature.toDoubleOrNull()
                    )
                }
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

@Composable
fun EditVitalDialog(
    vital: com.example.care360.data.local.Vital,
    onDismiss: () -> Unit,
    onUpdate: (com.example.care360.data.local.Vital) -> Unit
) {
    var bloodPressure by remember { mutableStateOf(vital.bloodPressure ?: "") }
    var sugarLevel by remember { mutableStateOf(vital.sugarLevel?.toString() ?: "") }
    var heartRate by remember { mutableStateOf(vital.heartRate?.toString() ?: "") }
    var spo2 by remember { mutableStateOf(vital.spo2?.toString() ?: "") }
    var temperature by remember { mutableStateOf(vital.temperature?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Vital") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = bloodPressure,
                    onValueChange = { bloodPressure = it },
                    label = { Text("Blood Pressure (e.g., 120/80)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sugarLevel,
                    onValueChange = { sugarLevel = it },
                    label = { Text("Sugar Level (mg/dL)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = heartRate,
                    onValueChange = { heartRate = it },
                    label = { Text("Heart Rate (BPM)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = spo2,
                    onValueChange = { spo2 = it },
                    label = { Text("SpO₂ (%)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = temperature,
                    onValueChange = { temperature = it },
                    label = { Text("Temperature (°C)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val updatedVital = vital.copy(
                        bloodPressure = bloodPressure.takeIf { it.isNotEmpty() },
                        sugarLevel = sugarLevel.toDoubleOrNull(),
                        heartRate = heartRate.toIntOrNull(),
                        spo2 = spo2.toIntOrNull(),
                        temperature = temperature.toDoubleOrNull()
                    )
                    onUpdate(updatedVital)
                }
            ) {
                Text("Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}


