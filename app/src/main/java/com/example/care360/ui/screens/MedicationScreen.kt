package com.example.care360.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.care360.data.local.Medicine
import com.example.care360.ui.vm.MedicinesViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MedicationScreen() {
    val context = LocalContext.current
    val viewModel: MedicinesViewModel = viewModel { MedicinesViewModel(context.applicationContext as android.app.Application) }
    val medicines by viewModel.medicines.collectAsState()
    val todayMedicinesTaken by viewModel.todayMedicinesTaken.collectAsState()
    val scope = rememberCoroutineScope()
    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var selectedMedicine by remember { mutableStateOf<Medicine?>(null) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Add Medicine Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Medicine")
                Spacer(Modifier.width(8.dp))
                Text("Add Medicine")
            }
        }
        
        Spacer(Modifier.height(8.dp))
        
        // Today's Medications
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Today's Schedule",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                val todayMedicines = medicines.filter { medicine ->
                    val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    medicine.startDate <= today && medicine.endDate >= today
                }
                
                if (todayMedicines.isEmpty()) {
                    Text(
                        text = "No medications scheduled for today",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    todayMedicines.forEach { medicine ->
                        val status = remember { 
                            mutableStateOf<String?>(null)
                        }
                        
                        // Load status for this medicine from todayMedicinesTaken
                        LaunchedEffect(medicine.id, medicine.timeOfDay, todayMedicinesTaken) {
                            // First check from todayMedicinesTaken flow
                            todayMedicinesTaken.firstOrNull { 
                                it.medicineId == medicine.id && it.timeOfDay == medicine.timeOfDay 
                            }?.status?.let { 
                                status.value = it
                            } ?: run {
                                // If not found, check database
                                scope.launch {
                                    status.value = viewModel.getTodayMedicineStatus(medicine.id, medicine.timeOfDay)
                                }
                            }
                        }
                        
                        // Also update if todayMedicinesTaken changes
                        todayMedicinesTaken.firstOrNull { 
                            it.medicineId == medicine.id && it.timeOfDay == medicine.timeOfDay 
                        }?.status?.let { 
                            status.value = it
                        }
                        
                        MedicineScheduleItem(
                            medicine = medicine,
                            status = status.value,
                            onTaken = { 
                                viewModel.markMedicineTaken(medicine)
                                status.value = "taken"
                            },
                            onMissed = { 
                                viewModel.markMedicineMissed(medicine)
                                status.value = "missed"
                            },
                            onEdit = {
                                selectedMedicine = medicine
                                showEditDialog = true
                            },
                            onDelete = { viewModel.deleteMedicine(medicine) }
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        // All Medications
        Text(
            text = "All Medications",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(medicines) { medicine ->
                MedicineCard(
                    medicine = medicine,
                    onEdit = {
                        selectedMedicine = medicine
                        showEditDialog = true
                    },
                    onDelete = { viewModel.deleteMedicine(medicine) }
                )
            }
        }
    }
    
    // Add Medicine Dialog
    if (showAddDialog) {
        AddMedicineDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name, dosage, timeOfDay, startDate, endDate ->
                viewModel.addMedicine(name, dosage, timeOfDay, endDate)
                showAddDialog = false
            }
        )
    }
    
    // Edit Medicine Dialog
    if (showEditDialog && selectedMedicine != null) {
        EditMedicineDialog(
            medicine = selectedMedicine!!,
            onDismiss = {
                showEditDialog = false
                selectedMedicine = null
            },
            onUpdate = { updatedMedicine ->
                viewModel.updateMedicine(updatedMedicine)
                showEditDialog = false
                selectedMedicine = null
            }
        )
    }
}

@Composable
private fun MedicineCard(
    medicine: Medicine,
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Medication,
                contentDescription = "Medicine",
                modifier = Modifier.size(36.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = medicine.medicineName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Dosage: ${medicine.dosage}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Time: ${medicine.timeOfDay.replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Period: ${medicine.startDate} to ${medicine.endDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Spacer(Modifier.width(8.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

/**
 * Medicine Schedule Item with Taken/Missed buttons (Feature 4 Enhancement)
 */
@Composable
private fun MedicineScheduleItem(
    medicine: Medicine,
    status: String?,
    onTaken: () -> Unit,
    onMissed: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = when(status) {
                "taken" -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                "missed" -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Schedule,
                contentDescription = "Schedule",
                modifier = Modifier.size(28.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            
            Spacer(Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = medicine.medicineName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${medicine.dosage} - ${medicine.timeOfDay.replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                status?.let {
                    Text(
                        text = "Status: ${it.replaceFirstChar { char -> char.uppercase() }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = when(it) {
                            "taken" -> MaterialTheme.colorScheme.primary
                            "missed" -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            // Taken/Missed buttons (Feature 4)
            if (status == null) {
                Spacer(Modifier.width(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(
                        onClick = onTaken,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = "Taken",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Taken", style = MaterialTheme.typography.bodySmall)
                    }
                    
                    OutlinedButton(
                        onClick = onMissed,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Missed",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Missed", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                Spacer(Modifier.width(8.dp))
            }
            
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Edit",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                if (status == null) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddMedicineDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var timeOfDay by remember { mutableStateOf("morning") }
    var startDate by remember { mutableStateOf(Medicine.getCurrentDate()) }
    var endDate by remember { mutableStateOf(Medicine.getCurrentDate()) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Medicine") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Medicine Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it },
                    label = { Text("Dosage (e.g., 500mg)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                
                // Time of day selection
                Text("Time of Day:", style = MaterialTheme.typography.bodyMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("morning", "afternoon", "evening", "night").forEach { time ->
                        FilterChip(
                            onClick = { timeOfDay = time },
                            label = { Text(time.replaceFirstChar { it.uppercase() }) },
                            selected = timeOfDay == time
                        )
                    }
                }
                
                Spacer(Modifier.height(8.dp))
                
                // End date input
                OutlinedTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = { Text("End Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Text(
                    text = "Start Date: $startDate",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAdd(name, dosage, timeOfDay, startDate, endDate) },
                enabled = name.isNotBlank() && dosage.isNotBlank() && endDate.isNotBlank()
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
private fun EditMedicineDialog(
    medicine: Medicine,
    onDismiss: () -> Unit,
    onUpdate: (Medicine) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Medicine") },
        text = { Text("Medicine editing functionality would be implemented here.") },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}