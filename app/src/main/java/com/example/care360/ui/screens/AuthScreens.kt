package com.example.care360.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.care360.ui.navigation.Routes
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.care360.data.remote.FirebaseAuthRepo

@Composable
fun LoginScreen(navController: NavController) {
    val email = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val error = remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Welcome back", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = email.value,
            onValueChange = { email.value = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password.value,
            onValueChange = { password.value = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            error.value = null
            scope.launch {
                val repo = runCatching { FirebaseAuthRepo() }.getOrNull()
                if (repo == null) {
                    error.value = "Firebase not configured. Add google-services.json."
                    return@launch
                }
                val res = repo.signIn(email.value.trim(), password.value)
                if (res.isSuccess) navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } }
                else error.value = res.exceptionOrNull()?.localizedMessage ?: "Login failed"
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Login") }
        Spacer(Modifier.height(8.dp))
        Button(onClick = { navController.navigate(Routes.SIGNUP) }, modifier = Modifier.fillMaxWidth()) {
            Text("Create account")
        }
        error.value?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
fun SignupScreen(navController: NavController) {
    val email = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val error = remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Create your account", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = email.value,
            onValueChange = { email.value = it },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password.value,
            onValueChange = { password.value = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            error.value = null
            scope.launch {
                val repo = runCatching { FirebaseAuthRepo() }.getOrNull()
                if (repo == null) {
                    error.value = "Firebase not configured. Add google-services.json."
                    return@launch
                }
                val res = repo.signUp(email.value.trim(), password.value)
                if (res.isSuccess) navController.navigate(Routes.HOME) { popUpTo(Routes.SIGNUP) { inclusive = true } }
                else error.value = res.exceptionOrNull()?.localizedMessage ?: "Signup failed"
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Sign up") }
        Spacer(Modifier.height(8.dp))
        Button(onClick = { navController.navigate(Routes.LOGIN) }, modifier = Modifier.fillMaxWidth()) {
            Text("Back to login")
        }
        error.value?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}


