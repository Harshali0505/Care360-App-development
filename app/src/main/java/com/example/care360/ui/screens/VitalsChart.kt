package com.example.care360.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.care360.data.local.Vital
import kotlin.math.max
import kotlin.math.min

@Composable
fun SimpleHeartRateChart(data: List<Vital>) {
    if (data.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "No data available",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }
    
    val heartRateData = data.filter { it.heartRate != null }
    val sugarData = data.filter { it.sugarLevel != null }
    val temperatureData = data.filter { it.temperature != null }
    
    Column(modifier = Modifier.fillMaxWidth()) {
        // Chart Tabs
        var selectedTab by remember { mutableIntStateOf(0) }
        val tabs = listOf("Heart Rate", "Sugar Level", "Temperature")
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { index, tab ->
                FilterChip(
                    onClick = { selectedTab = index },
                    label = { 
                        Text(
                            tab,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selectedTab == index) FontWeight.SemiBold else FontWeight.Normal
                        )
                    },
                    selected = selectedTab == index,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
        
        Spacer(Modifier.height(12.dp))
        
        // Chart based on selected tab
        when (selectedTab) {
            0 -> HeartRateChart(heartRateData)
            1 -> SugarLevelChart(sugarData)
            2 -> TemperatureChart(temperatureData)
        }
    }
}

@Composable
fun HeartRateChart(data: List<Vital>) {
    if (data.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No heart rate data")
        }
        return
    }
    
    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
        val heartRates = data.mapNotNull { it.heartRate }
        val max = (heartRates.maxOrNull() ?: 0) + 10
        val min = maxOf((heartRates.minOrNull() ?: 0) - 10, 0)
        val range = max - min
        
        drawChart(
            data = data,
            valueExtractor = { it.heartRate?.toFloat() },
            min = min.toFloat(),
            range = range.toFloat(),
            color = Color(0xFFFF69B4),
            label = "BPM"
        )
    }
}

@Composable
fun SugarLevelChart(data: List<Vital>) {
    if (data.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No sugar level data")
        }
        return
    }
    
    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
        val sugarLevels = data.mapNotNull { it.sugarLevel }
        val max = (sugarLevels.maxOrNull() ?: 0.0) + 20.0
        val min = maxOf((sugarLevels.minOrNull() ?: 0.0) - 20.0, 0.0)
        val range = max - min
        
        drawChart(
            data = data,
            valueExtractor = { it.sugarLevel?.toFloat() },
            min = min.toFloat(),
            range = range.toFloat(),
            color = Color(0xFFFFA500),
            label = "mg/dL"
        )
    }
}

@Composable
fun TemperatureChart(data: List<Vital>) {
    if (data.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("No temperature data")
        }
        return
    }
    
    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
        val temperatures = data.mapNotNull { it.temperature }
        val max = (temperatures.maxOrNull() ?: 0.0) + 2.0
        val min = maxOf((temperatures.minOrNull() ?: 0.0) - 2.0, 0.0)
        val range = max - min
        
        drawChart(
            data = data,
            valueExtractor = { it.temperature?.toFloat() },
            min = min.toFloat(),
            range = range.toFloat(),
            color = Color(0xFF69B4FF),
            label = "°C"
        )
    }
}

private fun DrawScope.drawChart(
    data: List<Vital>,
    valueExtractor: (Vital) -> Float?,
    min: Float,
    range: Float,
    color: Color,
    label: String
) {
    val validData = data.filter { valueExtractor(it) != null }
    if (validData.isEmpty()) return
    
    val stepX = size.width / (validData.size.coerceAtLeast(2) - 1)
    val path = Path()
    
    // Draw grid lines
    val gridColor = Color.Gray.copy(alpha = 0.3f)
    for (i in 0..4) {
        val y = (size.height / 4) * i
        drawLine(
            color = gridColor,
            start = androidx.compose.ui.geometry.Offset(0f, y),
            end = androidx.compose.ui.geometry.Offset(size.width, y),
            strokeWidth = 1.dp.toPx()
        )
    }
    
    // Draw data line
    validData.forEachIndexed { index, vital ->
        val value = valueExtractor(vital) ?: return@forEachIndexed
        val y = size.height - ((value - min) / range) * size.height
        val x = stepX * index
        
        if (index == 0) {
            path.moveTo(x, y)
        } else {
            path.lineTo(x, y)
        }
        
        // Draw data points
        drawCircle(
            color = color,
            radius = 4.dp.toPx(),
            center = androidx.compose.ui.geometry.Offset(x, y)
        )
    }
    
    drawPath(
        path = path, 
        color = color, 
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
    )
    
    // Note: Y-axis labels removed due to canvas text drawing limitations
    // The chart will still show the data line and points without text labels
}


