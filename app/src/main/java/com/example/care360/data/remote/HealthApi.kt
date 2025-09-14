package com.example.care360.data.remote

import okhttp3.OkHttpClient
import okhttp3.Request

data class HealthArticle(val title: String, val url: String)

object HealthApi {
    private val client = OkHttpClient()

    fun fetchSampleArticles(): List<HealthArticle> {
        // Placeholder: returns static list to avoid API keys
        return listOf(
            HealthArticle("5 Tips for Healthy Living", "https://www.who.int"),
            HealthArticle("Understanding Blood Pressure", "https://www.cdc.gov"),
            HealthArticle("Managing Diabetes", "https://www.niddk.nih.gov")
        )
    }
}


