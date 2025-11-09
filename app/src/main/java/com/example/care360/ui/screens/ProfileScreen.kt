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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.example.care360.data.local.AppDatabase
import com.example.care360.data.local.UserProfile
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.navigation.NavController
import com.example.care360.ui.navigation.Routes
import com.example.care360.data.remote.FirebaseAuthRepo

@Composable
fun ProfileScreen(navController: NavController? = null) {
    val context = LocalContext.current
    val db = AppDatabase.getInstance(context)
    val userProfileDao = db.userProfileDao()
    val scope = rememberCoroutineScope()
    
    val currentUser = remember { FirebaseAuth.getInstance().currentUser }
    val userId = currentUser?.uid ?: "default"
    
    var showEditDialog by remember { mutableStateOf(false) }
    var userProfile by remember { mutableStateOf<UserProfile?>(null) }
    
    // Load user profile
    LaunchedEffect(userId) {
        val profile = userProfileDao.getByUserId(userId) ?: userProfileDao.getDefault()
        if (profile == null) {
            // Create default profile from Firebase user
            val defaultProfile = UserProfile(
                userId = userId,
                name = currentUser?.displayName ?: "",
                email = currentUser?.email ?: "",
                phone = currentUser?.phoneNumber ?: ""
            )
            userProfileDao.insert(defaultProfile)
            userProfile = defaultProfile
        } else {
            userProfile = profile
        }
    }
    
    val displayName = userProfile?.name?.takeIf { it.isNotEmpty() } ?: currentUser?.displayName ?: "User"
    val email = userProfile?.email?.takeIf { it.isNotEmpty() } ?: currentUser?.email ?: "Not available"
    val phone = userProfile?.phone?.takeIf { it.isNotEmpty() } ?: currentUser?.phoneNumber ?: "Not available"
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Text(
            text = "My Profile",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        // Profile Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                // Profile Picture Placeholder
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .align(Alignment.CenterHorizontally),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Profile Picture",
                        modifier = Modifier.size(60.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                
                Spacer(Modifier.height(16.dp))
                
                // Profile Information
                ProfileInfoItem("Name", displayName)
                ProfileInfoItem("Email", email)
                ProfileInfoItem("Phone", phone)
                ProfileInfoItem("Date of Birth", userProfile?.dateOfBirth ?: "Not set")
                ProfileInfoItem("Age", userProfile?.age?.toString() ?: "Not set")
                ProfileInfoItem("Blood Type", userProfile?.bloodType ?: "Not set")
                ProfileInfoItem("Health Condition", userProfile?.healthCondition ?: "Not set")
                ProfileInfoItem("Emergency Contact", userProfile?.emergencyContact ?: "Not set")
                
                Spacer(Modifier.height(16.dp))
                
                // Edit Button
                Button(
                    onClick = { showEditDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                    Spacer(Modifier.width(8.dp))
                    Text("Edit Profile")
                }
            }
        }
        
        Spacer(Modifier.height(24.dp))
        
        // Health Stats Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = "Health Statistics",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    HealthStatItem("Height", userProfile?.height ?: "Not set", Icons.Default.Height)
                    HealthStatItem("Weight", userProfile?.weight ?: "Not set", Icons.Default.Scale)
                    HealthStatItem("BMI", userProfile?.bmi ?: "Not set", Icons.Default.TrendingUp)
                }
            }
        }
        
        Spacer(Modifier.height(24.dp))
        
        // Logout Button
        if (navController != null) {
            Button(
                onClick = {
                    scope.launch {
                        try {
                            FirebaseAuthRepo().signOut()
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        } catch (e: Exception) {
                            // Handle error if needed
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                Spacer(Modifier.width(8.dp))
                Text("Logout")
            }
        }
    }
    
    // Edit Profile Dialog
    if (showEditDialog && userProfile != null) {
        EditProfileDialog(
            profile = userProfile!!,
            onDismiss = { showEditDialog = false },
            onSave = { updatedProfile ->
                scope.launch {
                    userProfileDao.update(updatedProfile)
                    userProfile = updatedProfile
                }
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun ProfileInfoItem(label: String, value: String) {
    Column(
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun HealthStatItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            contentDescription = label,
            modifier = Modifier.size(32.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var phone by remember { mutableStateOf(profile.phone) }
    var dateOfBirth by remember { mutableStateOf(profile.dateOfBirth) }
    var age by remember { mutableStateOf(profile.age?.toString() ?: "") }
    var bloodType by remember { mutableStateOf(profile.bloodType) }
    var healthCondition by remember { mutableStateOf(profile.healthCondition) }
    var emergencyContact by remember { mutableStateOf(profile.emergencyContact) }
    var emergencyContactPhone by remember { mutableStateOf(profile.emergencyContactPhone) }
    var height by remember { mutableStateOf(profile.height) }
    var weight by remember { mutableStateOf(profile.weight) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateOfBirth,
                    onValueChange = { dateOfBirth = it },
                    label = { Text("Date of Birth (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = age,
                    onValueChange = { age = it },
                    label = { Text("Age") },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bloodType,
                    onValueChange = { bloodType = it },
                    label = { Text("Blood Type") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = healthCondition,
                    onValueChange = { healthCondition = it },
                    label = { Text("Health Condition") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = emergencyContact,
                    onValueChange = { emergencyContact = it },
                    label = { Text("Emergency Contact Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = emergencyContactPhone,
                    onValueChange = { emergencyContactPhone = it },
                    label = { Text("Emergency Contact Phone") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it },
                    label = { Text("Height") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Weight") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(profile.copy(
                        name = name,
                        phone = phone,
                        dateOfBirth = dateOfBirth,
                        age = age.toIntOrNull(),
                        bloodType = bloodType,
                        healthCondition = healthCondition,
                        emergencyContact = emergencyContact,
                        emergencyContactPhone = emergencyContactPhone,
                        height = height,
                        weight = weight,
                        bmi = if (height.isNotEmpty() && weight.isNotEmpty()) {
                            calculateBMI(height, weight)
                        } else ""
                    ))
                }
            ) {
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

private fun calculateBMI(height: String, weight: String): String {
    // Simple BMI calculation (assuming height in cm and weight in kg)
    // For more accurate calculation, you'd need to parse the height/weight properly
    return try {
        val h = height.replace("'", "").replace("\"", "").replace("cm", "").replace("m", "").toDoubleOrNull() ?: 0.0
        val w = weight.replace("kg", "").replace("lbs", "").toDoubleOrNull() ?: 0.0
        if (h > 0 && w > 0) {
            // If height is in meters (like 1.7), use it directly, else convert cm to meters
            val heightInMeters = if (h > 3) h / 100.0 else h
            val bmi = w / (heightInMeters * heightInMeters)
            String.format("%.1f", bmi)
        } else ""
    } catch (e: Exception) {
        ""
    }
}
