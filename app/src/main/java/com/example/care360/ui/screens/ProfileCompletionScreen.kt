package com.example.care360.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.care360.data.local.AppDatabase
import com.example.care360.data.local.UserProfile
import com.example.care360.ui.navigation.Routes
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch

/**
 * Profile Completion Screen for new users
 * Forces new users to fill essential health information before using the app
 */
@Composable
fun ProfileCompletionScreen(navController: NavController) {
    val context = LocalContext.current
    val db = AppDatabase.getInstance(context)
    val userProfileDao = db.userProfileDao()
    val scope = rememberCoroutineScope()
    
    val currentUser = FirebaseAuth.getInstance().currentUser
    val userId = currentUser?.uid ?: "default"
    
    // Form fields
    var name by remember { mutableStateOf(currentUser?.displayName ?: "") }
    var age by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("") }
    var bloodType by remember { mutableStateOf("") }
    var healthCondition by remember { mutableStateOf("") }
    var emergencyContact by remember { mutableStateOf("") }
    var emergencyContactPhone by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Load existing profile if available
    LaunchedEffect(userId) {
        val existingProfile = userProfileDao.getByUserId(userId)
        existingProfile?.let {
            name = it.name
            age = it.age?.toString() ?: ""
            dateOfBirth = it.dateOfBirth
            bloodType = it.bloodType
            healthCondition = it.healthCondition
            emergencyContact = it.emergencyContact
            emergencyContactPhone = it.emergencyContactPhone
            height = it.height
            weight = it.weight
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Enhanced Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                MaterialTheme.colorScheme.background
                            )
                        )
                    )
                    .padding(24.dp, 32.dp, 24.dp, 24.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "👋",
                            style = MaterialTheme.typography.displayMedium
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Welcome to Care360!",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Let's set up your profile",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Info Message
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Complete your profile",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Required fields are marked with *",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
        
                    // Name
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
        
                    // Age
                    OutlinedTextField(
                        value = age,
                        onValueChange = { age = it },
                        label = { Text("Age *") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    // Date of Birth
                    OutlinedTextField(
                        value = dateOfBirth,
                        onValueChange = { dateOfBirth = it },
                        label = { Text("Date of Birth (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("2000-01-15") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    // Blood Type
                    OutlinedTextField(
                        value = bloodType,
                        onValueChange = { bloodType = it },
                        label = { Text("Blood Type") },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("A+, B+, O+, AB+, etc.") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    // Health Condition
                    OutlinedTextField(
                        value = healthCondition,
                        onValueChange = { healthCondition = it },
                        label = { Text("Health Conditions") },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Diabetes, Hypertension, etc.") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    // Height
                    OutlinedTextField(
                        value = height,
                        onValueChange = { height = it },
                        label = { Text("Height") },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("170 cm or 5'7\"") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    // Weight
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = { Text("Weight") },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("70 kg or 154 lbs") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    // Emergency Contact Name
                    OutlinedTextField(
                        value = emergencyContact,
                        onValueChange = { emergencyContact = it },
                        label = { Text("Emergency Contact Name *") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    // Emergency Contact Phone
                    OutlinedTextField(
                        value = emergencyContactPhone,
                        onValueChange = { emergencyContactPhone = it },
                        label = { Text("Emergency Contact Phone *") },
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    
                    // Error message
                    errorMessage?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    
                    Spacer(Modifier.height(8.dp))
                    
                    // Save and Continue Button
                    Button(
                        onClick = {
                            // Validate required fields
                            if (name.isBlank()) {
                                errorMessage = "Please enter your name"
                                return@Button
                            }
                            if (age.isBlank() || age.toIntOrNull() == null) {
                                errorMessage = "Please enter a valid age"
                                return@Button
                            }
                            if (emergencyContact.isBlank()) {
                                errorMessage = "Please enter emergency contact name"
                                return@Button
                            }
                            if (emergencyContactPhone.isBlank()) {
                                errorMessage = "Please enter emergency contact phone"
                                return@Button
                            }
                            
                            errorMessage = null
                            isLoading = true
                            
                            scope.launch {
                                try {
                                    // Calculate BMI if height and weight are provided
                                    val bmi = if (height.isNotEmpty() && weight.isNotEmpty()) {
                                        calculateBMI(height, weight)
                                    } else ""
                                    
                                    val profile = UserProfile(
                                        userId = userId,
                                        name = name,
                                        email = currentUser?.email ?: "",
                                        phone = currentUser?.phoneNumber ?: "",
                                        age = age.toIntOrNull(),
                                        dateOfBirth = dateOfBirth,
                                        bloodType = bloodType,
                                        healthCondition = healthCondition,
                                        emergencyContact = emergencyContact,
                                        emergencyContactPhone = emergencyContactPhone,
                                        height = height,
                                        weight = weight,
                                        bmi = bmi
                                    )
                                    
                                    userProfileDao.insert(profile)
                                    
                                    // Navigate to home
                                    navController.navigate(Routes.HOME) {
                                        popUpTo(Routes.PROFILE_COMPLETION) { inclusive = true }
                                    }
                                } catch (e: Exception) {
                                    errorMessage = "Error saving profile: ${e.message}"
                                    isLoading = false
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text(
                                "Save and Continue",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = "Continue")
                        }
                    }
                }
            }
        }
    }
}

private fun calculateBMI(height: String, weight: String): String {
    return try {
        val h = height.replace("'", "").replace("\"", "").replace("cm", "").replace("m", "").toDoubleOrNull() ?: 0.0
        val w = weight.replace("kg", "").replace("lbs", "").toDoubleOrNull() ?: 0.0
        if (h > 0 && w > 0) {
            val heightInMeters = if (h > 3) h / 100.0 else h
            val bmi = w / (heightInMeters * heightInMeters)
            String.format("%.1f", bmi)
        } else ""
    } catch (e: Exception) {
        ""
    }
}

