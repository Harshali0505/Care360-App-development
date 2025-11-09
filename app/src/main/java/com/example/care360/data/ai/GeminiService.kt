package com.example.care360.data.ai

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Service for interacting with Google's Gemini AI API using REST API
 * Provides health-related AI assistance for the chatbot
 */
@Singleton
class GeminiService @Inject constructor() {
    
    private var apiKey: String? = null
    private val client = OkHttpClient()
    private val mediaType = "application/json".toMediaType()
    
    /**
     * Initialize the Gemini service with API key
     */
    fun initialize(apiKey: String) {
        try {
            if (apiKey.isEmpty() || apiKey == "YOUR_GEMINI_API_KEY") {
                Log.w("GeminiService", "Invalid or placeholder API key provided")
                return
            }
            
            this.apiKey = apiKey
            Log.d("GeminiService", "Gemini service initialized successfully")
        } catch (e: Exception) {
            Log.e("GeminiService", "Failed to initialize Gemini service: ${e.message}", e)
            this.apiKey = null
        }
    }
    
    /**
     * Generate a health-related response using Gemini AI REST API
     * 
     * @param userQuery The user's health question
     * @param conversationHistory Previous messages for context
     * @return AI-generated response or null if error
     */
    suspend fun generateHealthResponse(
        userQuery: String,
        conversationHistory: List<Pair<String, String>> = emptyList()
    ): String? = withContext(Dispatchers.IO) {
        try {
            val key = apiKey
            if (key == null) {
                Log.w("GeminiService", "Gemini API key not initialized")
                return@withContext null
            }
            
            // Build the prompt with context
            val systemPrompt = """
                You are Care360, a friendly and professional health assistant. 
                Your role is to provide accurate, helpful health information and guidance.
                
                Guidelines:
                - Provide clear, concise, and medically sound advice
                - Focus on general health information, diet, exercise, and medication tips
                - Always remind users to consult healthcare professionals for medical concerns
                - Be empathetic and supportive
                - Keep responses under 300 words when possible
                - Use bullet points for lists when helpful
                
                Respond to the user's question in a helpful and professional manner.
            """.trimIndent()
            
            // Build conversation context
            val conversationContext = conversationHistory
                .takeLast(5) // Use last 5 messages for context
                .joinToString("\n") { (role, message) ->
                    "${role}: $message"
                }
            
            val fullPrompt = if (conversationContext.isNotEmpty()) {
                "$systemPrompt\n\nPrevious conversation:\n$conversationContext\n\nUser: $userQuery\n\nCare360:"
            } else {
                "$systemPrompt\n\nUser: $userQuery\n\nCare360:"
            }
            
            // Build JSON request body (correct format for Gemini API)
            val requestBody = JSONObject().apply {
                put("contents", org.json.JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", org.json.JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", fullPrompt)
                            })
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("temperature", 0.7)
                    put("topK", 40)
                    put("topP", 0.95)
                    put("maxOutputTokens", 1024)
                })
            }
            
            // Use gemini-1.5-flash model via REST API (v1 endpoint, not v1beta)
            val url = "https://generativelanguage.googleapis.com/v1/models/gemini-1.5-flash:generateContent?key=$key"
            
            val request = Request.Builder()
                .url(url)
                .post(requestBody.toString().toRequestBody(mediaType))
                .addHeader("Content-Type", "application/json")
                .build()
            
            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()
            
            if (!response.isSuccessful || responseBody == null) {
                Log.e("GeminiService", "API request failed: ${response.code} - $responseBody")
                return@withContext null
            }
            
            // Parse JSON response
            val jsonResponse = JSONObject(responseBody)
            val candidates = jsonResponse.optJSONArray("candidates")
            
            if (candidates == null || candidates.length() == 0) {
                Log.w("GeminiService", "No candidates in response: $responseBody")
                return@withContext null
            }
            
            val candidate = candidates.getJSONObject(0)
            val content = candidate.getJSONObject("content")
            val parts = content.getJSONArray("parts")
            val text = parts.getJSONObject(0).getString("text")
            
            if (text.isNullOrEmpty()) {
                Log.w("GeminiService", "Received empty response from Gemini API")
                return@withContext null
            }
            
            Log.d("GeminiService", "Generated response successfully (length: ${text.length})")
            text
            
        } catch (e: Exception) {
            Log.e("GeminiService", "Error generating response: ${e.message}", e)
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Check if Gemini is initialized
     */
    fun isInitialized(): Boolean = apiKey != null
}

