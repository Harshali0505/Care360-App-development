/**
 * EXPERIMENT 8: AI Chatbot Integration with Gemini AI
 * 
 * This file implements an AI-powered health chatbot using Google's Gemini AI.
 * 
 * KEY FEATURES:
 * - Powered by Google Gemini AI for intelligent responses
 * - Answers questions about diet, exercise, and medication timing
 * - Provides general health information and advice
 * - Assists with app navigation and features
 * - Maintains conversation history for context
 * - Falls back to rule-based responses if AI is unavailable
 * - Chat interface with message history
 */

package com.example.care360.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.care360.R
import com.example.care360.data.ai.GeminiService
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * Data class representing a chat message
 */
data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
)

/**
 * Main Chatbot Screen with Gemini AI Integration
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatbotScreen() {
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf<ChatMessage>()) }
    var isLoading by remember { mutableStateOf(false) }
    var useAi by remember { mutableStateOf(false) }
    
    val geminiService = remember { GeminiService() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    
    // Initialize Gemini and welcome message
    LaunchedEffect(Unit) {
        val apiKey = context.getString(R.string.gemini_api_key)
        android.util.Log.d("ChatbotScreen", "API Key check: isEmpty=${apiKey.isEmpty()}, length=${apiKey.length}, startsWithAIza=${apiKey.startsWith("AIza")}")
        
        if (apiKey != "YOUR_GEMINI_API_KEY" && apiKey.isNotEmpty() && apiKey.startsWith("AIza")) {
            android.util.Log.d("ChatbotScreen", "Initializing Gemini with API key...")
            geminiService.initialize(apiKey)
            // Wait a bit for initialization
            kotlinx.coroutines.delay(100)
            useAi = geminiService.isInitialized()
            android.util.Log.d("ChatbotScreen", "Gemini initialized: $useAi")
        } else {
            android.util.Log.w("ChatbotScreen", "Gemini API key not configured correctly. Key: ${if (apiKey.length > 10) apiKey.take(10) + "..." else apiKey}")
            useAi = false
        }
        
        messages = listOf(ChatMessage(
            if (useAi) {
                "Hello! I'm Care360 AI Assistant powered by Gemini AI. I can help you with:\n" +
                "• Health and diet advice\n" +
                "• Exercise recommendations\n" +
                "• Medication timing tips\n" +
                "• Vitals interpretation\n" +
                "• General health questions\n\nAsk me anything!"
            } else {
                "Hello! I'm Care360 Assistant. I can help you with:\n" +
                "• Health and diet advice\n" +
                "• Exercise recommendations\n" +
                "• Medication timing tips\n" +
                "• Vitals interpretation\n" +
                "• App navigation\n\n" +
                "Note: AI features require API key setup. Using rule-based responses for now.\n\n" +
                "To enable AI: Add your Gemini API key in strings.xml (gemini_api_key)"
            },
            isUser = false
        ))
        
        // Scroll to bottom
        scope.launch {
            listState.animateScrollToItem(messages.size - 1)
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Care360 AI Assistant") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                actions = {
                    if (useAi) {
                        Surface(
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "AI Powered",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Chat messages list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { message ->
                    MessageBubble(message = message)
                }
                
                if (isLoading) {
                    item {
                        MessageBubble(
                            message = ChatMessage(
                                "Thinking...",
                                isUser = false
                            ),
                            isLoading = true
                        )
                    }
                }
            }
            
            // Input area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ask a health question...") },
                    maxLines = 3,
                    enabled = !isLoading
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                FloatingActionButton(
                    onClick = {
                        if (input.trim().isNotEmpty() && !isLoading) {
                            val userQuery = input.trim()
                            val userMessage = ChatMessage(userQuery, isUser = true)
                            messages = messages + userMessage
                            input = ""
                            isLoading = true
                            
                            // Scroll to bottom
                            scope.launch {
                                listState.animateScrollToItem(messages.size)
                            }
                            
                            scope.launch {
                                var response = ""
                                
                                if (useAi) {
                                    // Build conversation history
                                    val conversationHistory = messages
                                        .dropLast(1) // Exclude the current message
                                        .map { message ->
                                            if (message.isUser) {
                                                Pair("User", message.text)
                                            } else {
                                                Pair("Care360", message.text)
                                            }
                                        }
                                    
                                    android.util.Log.d("ChatbotScreen", "Calling Gemini API with query: $userQuery")
                                    
                                    // Try Gemini AI
                                    val aiResponse = geminiService.generateHealthResponse(
                                        userQuery,
                                        conversationHistory
                                    )
                                    
                                    if (aiResponse != null && aiResponse.isNotEmpty()) {
                                        android.util.Log.d("ChatbotScreen", "Received AI response (length: ${aiResponse.length})")
                                        response = aiResponse
                                    } else {
                                        android.util.Log.w("ChatbotScreen", "AI response was null or empty, falling back to rule-based")
                                        response = processQuery(userQuery)
                                    }
                                } else {
                                    android.util.Log.d("ChatbotScreen", "AI not enabled, using rule-based response")
                                    response = processQuery(userQuery)
                                }
                                
                                val botMessage = ChatMessage(response, isUser = false)
                                messages = messages + botMessage
                                isLoading = false
                                
                                // Scroll to bottom after response
                                scope.launch {
                                    listState.animateScrollToItem(messages.size - 1)
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .size(56.dp)
                        .then(
                            if (!isLoading && input.trim().isNotEmpty()) {
                                Modifier
                            } else {
                                Modifier.alpha(0.6f)
                            }
                        )
                ) {
                    FloatingActionButtonContent(isLoading = isLoading)
                }
            }
        }
    }
}

/**
 * FloatingActionButton content composable
 */
@Composable
private fun FloatingActionButtonContent(isLoading: Boolean) {
    if (isLoading) {
        CircularProgressIndicator(
            modifier = Modifier.size(24.dp),
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onPrimary
        )
    } else {
        Icon(Icons.Default.Send, contentDescription = "Send")
    }
}

/**
 * Message bubble composable
 */
@Composable
fun MessageBubble(message: ChatMessage, isLoading: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (message.isUser) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                )
                .padding(12.dp),
            horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
        ) {
            if (isLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(3) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(8.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }
            } else {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (message.isUser) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    }
                )
                Text(
                    text = message.timestamp,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp),
                    color = if (message.isUser) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    }
                )
            }
        }
    }
}

/**
 * Fallback rule-based chatbot logic
 * Used when AI is unavailable or fails
 */
private fun processQuery(query: String): String {
    val lowerQuery = query.lowercase()
    
    // Diet and nutrition queries
    if (lowerQuery.contains("diet") || lowerQuery.contains("food") || lowerQuery.contains("eat") || lowerQuery.contains("nutrition")) {
        return when {
            lowerQuery.contains("diabetes") || lowerQuery.contains("sugar") -> 
                "For diabetes management:\n" +
                "• Choose whole grains, vegetables, fruits\n" +
                "• Avoid sugary drinks and processed foods\n" +
                "• Eat smaller, frequent meals\n" +
                "• Monitor blood sugar regularly\n" +
                "• Consult your doctor for a personalized diet plan"
            
            lowerQuery.contains("blood pressure") || lowerQuery.contains("bp") || lowerQuery.contains("hypertension") ->
                "For healthy blood pressure:\n" +
                "• Reduce sodium intake (salt)\n" +
                "• Eat potassium-rich foods (bananas, spinach)\n" +
                "• Limit processed foods\n" +
                "• Include lean proteins and whole grains\n" +
                "• Avoid excessive alcohol"
            
            else ->
                "General healthy eating tips:\n" +
                "• Eat a variety of fruits and vegetables\n" +
                "• Include whole grains in your diet\n" +
                "• Choose lean proteins\n" +
                "• Limit processed and sugary foods\n" +
                "• Stay hydrated with water\n" +
                "• Control portion sizes"
        }
    }
    
    // Exercise queries
    if (lowerQuery.contains("exercise") || lowerQuery.contains("workout") || lowerQuery.contains("fitness")) {
        return "General exercise recommendations:\n" +
                "• 150 minutes of moderate activity per week\n" +
                "• Mix cardio, strength, and flexibility\n" +
                "• Start with 10-15 minutes daily\n" +
                "• Find activities you enjoy\n" +
                "• Stay consistent for best results"
    }
    
    // Medication queries
    if (lowerQuery.contains("medication") || lowerQuery.contains("medicine")) {
        return "Medication safety tips:\n" +
                "• Take medications at the same time daily\n" +
                "• Store medicines in a cool, dry place\n" +
                "• Keep track of expiration dates\n" +
                "• Never share medications\n" +
                "• Follow dosage instructions carefully\n" +
                "• Use the Medication tab to log your medicines"
    }
    
    // Default response
    return "I understand you're asking about: \"$query\"\n\n" +
            "I can help with:\n" +
            "• Diet and nutrition advice\n" +
            "• Exercise recommendations\n" +
            "• Medication timing and safety\n" +
            "• Vital signs interpretation\n" +
            "• General health questions\n\n" +
            "Please try rephrasing your question or ask about one of the topics above."
}
