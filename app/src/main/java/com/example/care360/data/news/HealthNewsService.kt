package com.example.care360.data.news

import android.util.Log
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Data class representing a health news article
 */
data class HealthArticle(
    val title: String,
    val description: String,
    val url: String,
    val imageUrl: String?,
    val publishedAt: String,
    val source: String
)

/**
 * Service for fetching health-related news articles
 * Uses NewsAPI.org or similar service to fetch health news
 */
@Singleton
class HealthNewsService @Inject constructor(
    private val okHttpClient: OkHttpClient
) {
    
    /**
     * Fetch health-related news articles
     * 
     * @param apiKey NewsAPI API key
     * @param country Optional country code (e.g., "us", "in")
     * @param pageSize Number of articles to fetch (default: 10)
     * @return List of health articles
     */
    suspend fun fetchHealthNews(
        apiKey: String,
        country: String = "us",
        pageSize: Int = 10
    ): List<HealthArticle> = withContext(Dispatchers.IO) {
        try {
            // Using NewsAPI.org for health news
            val url = "https://newsapi.org/v2/top-headlines?country=$country&category=health&pageSize=$pageSize&apiKey=$apiKey"
            
            val request = Request.Builder()
                .url(url)
                .get()
                .build()
            
            val response = okHttpClient.newCall(request).execute()
            
            if (!response.isSuccessful) {
                Log.e("HealthNewsService", "API request failed: ${response.code}")
                return@withContext getMockHealthArticles()
            }
            
            val responseBody = response.body?.string()
            if (responseBody == null) {
                Log.w("HealthNewsService", "Empty response body")
                return@withContext getMockHealthArticles()
            }
            
            val jsonObject = JSONObject(responseBody)
            val articlesArray = jsonObject.getJSONArray("articles")
            
            val articles = mutableListOf<HealthArticle>()
            
            for (i in 0 until articlesArray.length()) {
                val articleObj = articlesArray.getJSONObject(i)
                
                try {
                    val title = articleObj.getString("title") ?: "No Title"
                    val description = articleObj.optString("description", "No description available")
                    val url = articleObj.getString("url") ?: ""
                    val imageUrl = articleObj.optString("urlToImage")
                    val publishedAt = articleObj.optString("publishedAt", "")
                    val sourceObj = articleObj.getJSONObject("source")
                    val source = sourceObj.optString("name", "Unknown Source")
                    
                    if (title != "null" && url.isNotEmpty()) {
                        articles.add(
                            HealthArticle(
                                title = title,
                                description = description,
                                url = url,
                                imageUrl = if (imageUrl != "null" && imageUrl.isNotEmpty()) imageUrl else null,
                                publishedAt = publishedAt,
                                source = source
                            )
                        )
                    }
                } catch (e: Exception) {
                    Log.w("HealthNewsService", "Error parsing article", e)
                }
            }
            
            if (articles.isEmpty()) {
                Log.w("HealthNewsService", "No articles found, using mock data")
                return@withContext getMockHealthArticles()
            }
            
            Log.d("HealthNewsService", "Fetched ${articles.size} health articles")
            articles
            
        } catch (e: Exception) {
            Log.e("HealthNewsService", "Error fetching health news", e)
            getMockHealthArticles()
        }
    }
    
    /**
     * Mock health articles for offline/fallback use
     */
    private fun getMockHealthArticles(): List<HealthArticle> {
        return listOf(
            HealthArticle(
                title = "10 Simple Ways to Improve Your Heart Health",
                description = "Regular exercise, a balanced diet, and stress management can significantly improve your cardiovascular health.",
                url = "https://example.com/heart-health",
                imageUrl = null,
                publishedAt = Date().toString(),
                source = "Care360 Health"
            ),
            HealthArticle(
                title = "The Importance of Regular Health Checkups",
                description = "Preventive care through regular checkups can help detect health issues early and improve outcomes.",
                url = "https://example.com/checkups",
                imageUrl = null,
                publishedAt = Date().toString(),
                source = "Care360 Health"
            ),
            HealthArticle(
                title = "Understanding and Managing Stress",
                description = "Chronic stress can impact your physical and mental health. Learn effective stress management techniques.",
                url = "https://example.com/stress-management",
                imageUrl = null,
                publishedAt = Date().toString(),
                source = "Care360 Health"
            ),
            HealthArticle(
                title = "Healthy Sleep Habits for Better Health",
                description = "Quality sleep is essential for physical recovery, mental clarity, and overall well-being.",
                url = "https://example.com/sleep-habits",
                imageUrl = null,
                publishedAt = Date().toString(),
                source = "Care360 Health"
            ),
            HealthArticle(
                title = "Nutrition Tips for a Balanced Diet",
                description = "Discover how to build a nutritious diet that supports your health goals and provides essential nutrients.",
                url = "https://example.com/nutrition-tips",
                imageUrl = null,
                publishedAt = Date().toString(),
                source = "Care360 Health"
            )
        )
    }
    
    /**
     * Format date string to readable format
     */
    fun formatDate(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
            val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            date?.let { outputFormat.format(it) } ?: dateString
        } catch (e: Exception) {
            dateString
        }
    }
}

