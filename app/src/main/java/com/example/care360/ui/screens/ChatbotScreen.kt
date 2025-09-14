package com.example.care360.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ChatbotScreen() {
    val input = remember { mutableStateOf("") }
    val reply = remember { mutableStateOf("Ask about meds, vitals, or SOS.") }

    fun respond(q: String): String = when {
        q.contains("med", ignoreCase = true) -> "You can log medicines in the Medication tab."
        q.contains("vital", ignoreCase = true) -> "Vitals can be added from the Vitals screen."
        q.contains("sos", ignoreCase = true) -> "Use the SOS tab to send your location via SMS."
        else -> "Sorry, I didn't get that. Try 'med', 'vital', or 'sos'."
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(reply.value)
        OutlinedTextField(value = input.value, onValueChange = { input.value = it }, label = { Text("Ask Care 360") })
        Button(onClick = { reply.value = respond(input.value) }) { Text("Send") }
    }
}


