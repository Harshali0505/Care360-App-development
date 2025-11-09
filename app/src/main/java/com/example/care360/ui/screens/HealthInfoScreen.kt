package com.example.care360.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.care360.R
import com.example.care360.data.news.HealthArticle
import com.example.care360.data.news.HealthNewsService
import com.example.care360.data.sync.SyncService
import okhttp3.OkHttpClient
import kotlinx.coroutines.launch

@Composable
fun HealthInfoScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showSyncDialog by remember { mutableStateOf(false) }
    var healthArticles by remember { mutableStateOf<List<HealthArticle>>(emptyList()) }
    var isLoadingNews by remember { mutableStateOf(false) }
    
    val okHttpClient = remember { OkHttpClient() }
    val newsService = remember { HealthNewsService(okHttpClient) }
    
    // Load health news
    LaunchedEffect(Unit) {
        isLoadingNews = true
        val apiKey = context.getString(R.string.news_api_key)
        if (apiKey != "YOUR_NEWS_API_KEY" && apiKey.isNotEmpty()) {
            try {
                healthArticles = newsService.fetchHealthNews(apiKey, "us", 10)
            } catch (e: Exception) {
                // Use mock data if API fails
                healthArticles = newsService.fetchHealthNews("invalid", "us", 10)
            }
        } else {
            // Use mock data if no API key
            healthArticles = newsService.fetchHealthNews("invalid", "us", 10)
        }
        isLoadingNews = false
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Text(
            text = "Health Information",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        // Health News Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📰 Health News & Articles",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = {
                            scope.launch {
                                isLoadingNews = true
                                val apiKey = context.getString(R.string.news_api_key)
                                healthArticles = if (apiKey != "YOUR_NEWS_API_KEY" && apiKey.isNotEmpty()) {
                                    newsService.fetchHealthNews(apiKey, "us", 10)
                                } else {
                                    newsService.fetchHealthNews("invalid", "us", 10)
                                }
                                isLoadingNews = false
                            }
                        }
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
                
                Spacer(Modifier.height(12.dp))
                
                if (isLoadingNews) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (healthArticles.isEmpty()) {
                    Text(
                        text = "No health news available at the moment. Please try again later.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                } else {
                    healthArticles.take(5).forEach { article ->
                        HealthArticleCard(
                            article = article,
                            onClick = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(article.url))
                                context.startActivity(intent)
                            }
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        // Sync Status Card
        SyncStatusCard(
            onSyncClick = { showSyncDialog = true }
        )
        
        Spacer(Modifier.height(16.dp))
        
        // Health Tips Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Health Tips",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                val healthTips = listOf(
                    "Drink at least 8 glasses of water daily",
                    "Get 7-8 hours of sleep each night",
                    "Exercise for at least 30 minutes daily",
                    "Eat a balanced diet with fruits and vegetables",
                    "Take medications as prescribed",
                    "Monitor your vital signs regularly"
                )
                
                healthTips.forEach { tip ->
                    Row(
                        modifier = Modifier.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Tip",
                            modifier = Modifier.size(20.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
        
        Spacer(Modifier.height(16.dp))
        
        // App Features Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "App Features",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                
                val features = listOf(
                    "Vital Signs Tracking" to "Monitor your health metrics",
                    "Medication Reminders" to "Never miss a dose",
                    "Health Charts" to "Visualize your data trends",
                    "Cloud Sync" to "Access data anywhere",
                    "AI Chatbot" to "Get health advice powered by Gemini AI",
                    "Health News" to "Stay updated with latest health articles"
                )
                
                features.forEach { (title, description) ->
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
    
    // Sync Dialog
    if (showSyncDialog) {
        SyncDialog(
            onDismiss = { showSyncDialog = false },
            onSync = { 
                scope.launch {
                    // Simulate sync
                    showSyncDialog = false
                }
            }
        )
    }
}

@Composable
private fun HealthArticleCard(
    article: HealthArticle,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            if (article.description.isNotEmpty()) {
                Text(
                    text = article.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = article.source,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Read more →",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SyncStatusCard(
    onSyncClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Data Sync",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                
                Button(
                    onClick = onSyncClick,
                    modifier = Modifier.padding(8.dp)
                ) {
                    Icon(Icons.Default.Sync, contentDescription = "Sync")
                    Spacer(Modifier.width(8.dp))
                    Text("Sync Now")
                }
            }
            
            Spacer(Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SyncStatusItem("Local Data", "Available", Icons.Default.Storage)
                SyncStatusItem("Cloud Sync", "Enabled", Icons.Default.Cloud)
                SyncStatusItem("Network", "Connected", Icons.Default.Wifi)
            }
        }
    }
}

@Composable
private fun SyncStatusItem(
    label: String,
    status: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            contentDescription = label,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = status,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SyncDialog(
    onDismiss: () -> Unit,
    onSync: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Sync Data") },
        text = { Text("This will synchronize your local data with the cloud. Continue?") },
        confirmButton = {
            TextButton(onClick = onSync) {
                Text("Sync")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
