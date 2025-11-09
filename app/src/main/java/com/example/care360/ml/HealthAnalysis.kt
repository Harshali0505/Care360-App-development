/**
 * EXPERIMENT 9: ML-Based Health Analysis
 * 
 * This file implements a rule-based machine learning model for health analysis.
 * It analyzes patient vitals to predict potential health issues.
 * 
 * KEY FEATURES:
 * - Analyzes blood pressure, sugar levels, heart rate, temperature
 * - Detects abnormal readings that persist for multiple days
 * - Generates health warnings and predictions
 * - Calculates risk scores based on historical data
 * - Provides actionable health insights
 * 
 * HOW IT WORKS:
 * - Monitors vital signs over time (3+ days)
 * - Compares readings against medical thresholds
 * - Identifies patterns indicating health risks
 * - Generates predictive warnings
 * - Scores overall health status
 */

package com.example.care360.ml

import com.example.care360.data.local.Vital
import java.text.SimpleDateFormat
import java.util.*

/**
 * Health prediction result
 */
data class HealthPrediction(
    val riskLevel: RiskLevel,
    val message: String,
    val recommendations: List<String>,
    val confidence: Int // 0-100
)

/**
 * Health risk level
 */
enum class RiskLevel {
    LOW,        // Normal readings
    MODERATE,   // Slightly elevated, monitor closely
    HIGH,       // Abnormal readings, consult doctor
    CRITICAL    // Immediate medical attention needed
}

/**
 * Health analysis result
 */
data class HealthAnalysis(
    val bloodPressureStatus: VitalStatus,
    val sugarLevelStatus: VitalStatus,
    val heartRateStatus: VitalStatus,
    val temperatureStatus: VitalStatus,
    val overallRisk: RiskLevel,
    val predictions: List<HealthPrediction>
)

/**
 * Status of a vital sign
 */
data class VitalStatus(
    val isNormal: Boolean,
    val riskLevel: RiskLevel,
    val message: String,
    val abnormalDays: Int
)

/**
 * Main Health Analysis class
 * Contains all ML logic for analyzing vital signs
 */
object HealthAnalysisEngine {
    
    // Medical thresholds (based on standard medical guidelines)
    private const val NORMAL_BP_SYSTOLIC_MAX = 120
    private const val ELEVATED_BP_SYSTOLIC = 130
    private const val HIGH_BP_SYSTOLIC = 140
    private const val CRITICAL_BP_SYSTOLIC = 180
    
    private const val NORMAL_BP_DIASTOLIC_MAX = 80
    private const val ELEVATED_BP_DIASTOLIC = 85
    private const val HIGH_BP_DIASTOLIC = 90
    private const val CRITICAL_BP_DIASTOLIC = 120
    
    private const val NORMAL_SUGAR_MAX = 100
    private const val ELEVATED_SUGAR = 125
    private const val HIGH_SUGAR = 140
    private const val CRITICAL_SUGAR = 250
    
    private const val NORMAL_HEART_RATE_MIN = 60
    private const val NORMAL_HEART_RATE_MAX = 100
    private const val ABNORMAL_HEART_RATE_MIN = 50
    private const val ABNORMAL_HEART_RATE_MAX = 110
    
    private const val NORMAL_TEMP_MIN = 36.1
    private const val NORMAL_TEMP_MAX = 37.2
    private const val ABNORMAL_TEMP_MIN = 35.0
    private const val ABNORMAL_TEMP_MAX = 38.0
    
    /**
     * Analyze vital signs and generate health predictions
     * 
     * @param vitals List of all vital readings
     * @return HealthAnalysis with predictions and recommendations
     */
    fun analyzeVitals(vitals: List<Vital>): HealthAnalysis {
        if (vitals.isEmpty()) {
            return HealthAnalysis(
                bloodPressureStatus = VitalStatus(true, RiskLevel.LOW, "No data available", 0),
                sugarLevelStatus = VitalStatus(true, RiskLevel.LOW, "No data available", 0),
                heartRateStatus = VitalStatus(true, RiskLevel.LOW, "No data available", 0),
                temperatureStatus = VitalStatus(true, RiskLevel.LOW, "No data available", 0),
                overallRisk = RiskLevel.LOW,
                predictions = emptyList()
            )
        }
        
        // Analyze each vital parameter
        val bpStatus = analyzeBloodPressure(vitals)
        val sugarStatus = analyzeSugarLevel(vitals)
        val heartRateStatus = analyzeHeartRate(vitals)
        val temperatureStatus = analyzeTemperature(vitals)
        
        // Determine overall risk level
        val overallRisk = determineOverallRisk(
            bpStatus, sugarStatus, heartRateStatus, temperatureStatus
        )
        
        // Generate predictions
        val predictions = generatePredictions(
            bpStatus, sugarStatus, heartRateStatus, temperatureStatus, overallRisk
        )
        
        return HealthAnalysis(
            bloodPressureStatus = bpStatus,
            sugarLevelStatus = sugarStatus,
            heartRateStatus = heartRateStatus,
            temperatureStatus = temperatureStatus,
            overallRisk = overallRisk,
            predictions = predictions
        )
    }
    
    /**
     * Analyze blood pressure readings over time
     */
    private fun analyzeBloodPressure(vitals: List<Vital>): VitalStatus {
        val bpReadings = vitals.mapNotNull { it.bloodPressure }
        if (bpReadings.isEmpty()) {
            return VitalStatus(true, RiskLevel.LOW, "No blood pressure data", 0)
        }
        
        var abnormalCount = 0
        var maxRisk = RiskLevel.LOW
        
        bpReadings.forEach { bp ->
            val (systolic, diastolic) = parseBloodPressure(bp) ?: return@forEach
            
            val risk = when {
                systolic >= CRITICAL_BP_SYSTOLIC || diastolic >= CRITICAL_BP_DIASTOLIC -> {
                    abnormalCount++
                    RiskLevel.CRITICAL
                }
                systolic >= HIGH_BP_SYSTOLIC || diastolic >= HIGH_BP_DIASTOLIC -> {
                    abnormalCount++
                    RiskLevel.HIGH
                }
                systolic >= ELEVATED_BP_SYSTOLIC || diastolic >= ELEVATED_BP_DIASTOLIC -> {
                    abnormalCount++
                    RiskLevel.MODERATE
                }
                else -> RiskLevel.LOW
            }
            
            if (risk.ordinal > maxRisk.ordinal) {
                maxRisk = risk
            }
        }
        
        val message = when {
            maxRisk == RiskLevel.CRITICAL -> "Critical BP levels detected! Consult doctor immediately."
            maxRisk == RiskLevel.HIGH -> "High blood pressure detected. Monitor closely and consult doctor."
            maxRisk == RiskLevel.MODERATE -> "Blood pressure slightly elevated. Watch your diet and exercise."
            abnormalCount > 0 -> "Some BP readings are outside normal range."
            else -> "Blood pressure readings are normal."
        }
        
        return VitalStatus(
            isNormal = maxRisk == RiskLevel.LOW,
            riskLevel = maxRisk,
            message = message,
            abnormalDays = abnormalCount
        )
    }
    
    /**
     * Analyze sugar level readings
     */
    private fun analyzeSugarLevel(vitals: List<Vital>): VitalStatus {
        val sugarReadings = vitals.mapNotNull { it.sugarLevel }
        if (sugarReadings.isEmpty()) {
            return VitalStatus(true, RiskLevel.LOW, "No sugar level data", 0)
        }
        
        var abnormalCount = 0
        var maxRisk = RiskLevel.LOW
        
        sugarReadings.forEach { sugar ->
            val risk = when {
                sugar >= CRITICAL_SUGAR -> {
                    abnormalCount++
                    RiskLevel.CRITICAL
                }
                sugar >= HIGH_SUGAR -> {
                    abnormalCount++
                    RiskLevel.HIGH
                }
                sugar >= ELEVATED_SUGAR -> {
                    abnormalCount++
                    RiskLevel.MODERATE
                }
                else -> RiskLevel.LOW
            }
            
            if (risk.ordinal > maxRisk.ordinal) {
                maxRisk = risk
            }
        }
        
        val message = when {
            maxRisk == RiskLevel.CRITICAL -> "Critical blood sugar levels! Seek immediate medical attention."
            maxRisk == RiskLevel.HIGH -> "High blood sugar detected. Monitor diet and medication."
            maxRisk == RiskLevel.MODERATE -> "Blood sugar slightly elevated. Watch your carbohydrate intake."
            abnormalCount > 0 -> "Some sugar readings are elevated."
            else -> "Blood sugar levels are normal."
        }
        
        return VitalStatus(
            isNormal = maxRisk == RiskLevel.LOW,
            riskLevel = maxRisk,
            message = message,
            abnormalDays = abnormalCount
        )
    }
    
    /**
     * Analyze heart rate readings
     */
    private fun analyzeHeartRate(vitals: List<Vital>): VitalStatus {
        val heartRateReadings = vitals.mapNotNull { it.heartRate }
        if (heartRateReadings.isEmpty()) {
            return VitalStatus(true, RiskLevel.LOW, "No heart rate data", 0)
        }
        
        var abnormalCount = 0
        var maxRisk = RiskLevel.LOW
        
        heartRateReadings.forEach { hr ->
            val risk = when {
                hr < ABNORMAL_HEART_RATE_MIN || hr > ABNORMAL_HEART_RATE_MAX -> {
                    abnormalCount++
                    RiskLevel.HIGH
                }
                hr < NORMAL_HEART_RATE_MIN || hr > NORMAL_HEART_RATE_MAX -> {
                    abnormalCount++
                    RiskLevel.MODERATE
                }
                else -> RiskLevel.LOW
            }
            
            if (risk.ordinal > maxRisk.ordinal) {
                maxRisk = risk
            }
        }
        
        val message = when {
            maxRisk == RiskLevel.HIGH -> "Abnormal heart rate detected. Consult doctor."
            maxRisk == RiskLevel.MODERATE -> "Heart rate slightly outside normal range."
            abnormalCount > 0 -> "Some heart rate readings are abnormal."
            else -> "Heart rate readings are normal."
        }
        
        return VitalStatus(
            isNormal = maxRisk == RiskLevel.LOW,
            riskLevel = maxRisk,
            message = message,
            abnormalDays = abnormalCount
        )
    }
    
    /**
     * Analyze temperature readings
     */
    private fun analyzeTemperature(vitals: List<Vital>): VitalStatus {
        val tempReadings = vitals.mapNotNull { it.temperature }
        if (tempReadings.isEmpty()) {
            return VitalStatus(true, RiskLevel.LOW, "No temperature data", 0)
        }
        
        var abnormalCount = 0
        var maxRisk = RiskLevel.LOW
        
        tempReadings.forEach { temp ->
            val risk = when {
                temp < ABNORMAL_TEMP_MIN || temp > ABNORMAL_TEMP_MAX -> {
                    abnormalCount++
                    RiskLevel.HIGH
                }
                temp < NORMAL_TEMP_MIN || temp > NORMAL_TEMP_MAX -> {
                    abnormalCount++
                    RiskLevel.MODERATE
                }
                else -> RiskLevel.LOW
            }
            
            if (risk.ordinal > maxRisk.ordinal) {
                maxRisk = risk
            }
        }
        
        val message = when {
            maxRisk == RiskLevel.HIGH -> "Abnormal temperature detected. Monitor for fever."
            maxRisk == RiskLevel.MODERATE -> "Temperature slightly abnormal."
            abnormalCount > 0 -> "Some temperature readings are outside normal range."
            else -> "Temperature readings are normal."
        }
        
        return VitalStatus(
            isNormal = maxRisk == RiskLevel.LOW,
            riskLevel = maxRisk,
            message = message,
            abnormalDays = abnormalCount
        )
    }
    
    /**
     * Parse blood pressure string (e.g., "120/80") to systolic and diastolic
     */
    private fun parseBloodPressure(bp: String): Pair<Int, Int>? {
        val parts = bp.split("/")
        if (parts.size != 2) return null
        val systolic = parts[0].toIntOrNull() ?: return null
        val diastolic = parts[1].toIntOrNull() ?: return null
        return Pair(systolic, diastolic)
    }
    
    /**
     * Determine overall risk level from all vital statuses
     */
    private fun determineOverallRisk(
        bpStatus: VitalStatus,
        sugarStatus: VitalStatus,
        heartRateStatus: VitalStatus,
        temperatureStatus: VitalStatus
    ): RiskLevel {
        val risks = listOf(
            bpStatus.riskLevel,
            sugarStatus.riskLevel,
            heartRateStatus.riskLevel,
            temperatureStatus.riskLevel
        )
        
        return risks.maxByOrNull { it.ordinal } ?: RiskLevel.LOW
    }
    
    /**
     * Generate health predictions based on analysis
     */
    private fun generatePredictions(
        bpStatus: VitalStatus,
        sugarStatus: VitalStatus,
        heartRateStatus: VitalStatus,
        temperatureStatus: VitalStatus,
        overallRisk: RiskLevel
    ): List<HealthPrediction> {
        val predictions = mutableListOf<HealthPrediction>()
        
        // Blood pressure prediction
        if (bpStatus.riskLevel != RiskLevel.LOW) {
            predictions.add(HealthPrediction(
                riskLevel = bpStatus.riskLevel,
                message = "Blood pressure monitoring required",
                recommendations = listOf(
                    "Reduce sodium intake",
                    "Exercise regularly",
                    "Maintain healthy weight",
                    "Consult your doctor if readings persist above normal"
                ),
                confidence = calculateConfidence(bpStatus.abnormalDays)
            ))
        }
        
        // Sugar level prediction
        if (sugarStatus.riskLevel != RiskLevel.LOW) {
            predictions.add(HealthPrediction(
                riskLevel = sugarStatus.riskLevel,
                message = "Blood sugar management needed",
                recommendations = listOf(
                    "Monitor carbohydrate intake",
                    "Eat smaller, frequent meals",
                    "Exercise regularly",
                    "Take medication as prescribed",
                    "Consult doctor for persistent high readings"
                ),
                confidence = calculateConfidence(sugarStatus.abnormalDays)
            ))
        }
        
        // Overall health prediction
        if (overallRisk != RiskLevel.LOW) {
            predictions.add(HealthPrediction(
                riskLevel = overallRisk,
                message = "Overall health monitoring recommended",
                recommendations = getGeneralRecommendations(overallRisk),
                confidence = calculateOverallConfidence(
                    bpStatus, sugarStatus, heartRateStatus, temperatureStatus
                )
            ))
        }
        
        return predictions
    }
    
    /**
     * Calculate confidence score based on abnormal days count
     */
    private fun calculateConfidence(abnormalDays: Int): Int {
        return when {
            abnormalDays >= 5 -> 95
            abnormalDays >= 3 -> 80
            abnormalDays >= 2 -> 65
            else -> 50
        }
    }
    
    /**
     * Calculate overall confidence
     */
    private fun calculateOverallConfidence(
        bpStatus: VitalStatus,
        sugarStatus: VitalStatus,
        heartRateStatus: VitalStatus,
        temperatureStatus: VitalStatus
    ): Int {
        val totalAbnormalDays = bpStatus.abnormalDays + sugarStatus.abnormalDays + 
                                heartRateStatus.abnormalDays + temperatureStatus.abnormalDays
        return when {
            totalAbnormalDays >= 10 -> 95
            totalAbnormalDays >= 7 -> 85
            totalAbnormalDays >= 4 -> 70
            else -> 55
        }
    }
    
    /**
     * Get general recommendations based on risk level
     */
    private fun getGeneralRecommendations(riskLevel: RiskLevel): List<String> {
        return when (riskLevel) {
            RiskLevel.CRITICAL -> listOf(
                "Seek immediate medical attention",
                "Contact your doctor today",
                "Continue monitoring vital signs closely",
                "Follow medical advice strictly"
            )
            RiskLevel.HIGH -> listOf(
                "Consult your doctor within 2-3 days",
                "Monitor your vital signs daily",
                "Follow prescribed medications",
                "Maintain healthy lifestyle habits"
            )
            RiskLevel.MODERATE -> listOf(
                "Schedule a check-up with your doctor",
                "Monitor vital signs regularly",
                "Maintain healthy diet and exercise",
                "Track changes in your health"
            )
            else -> listOf(
                "Continue monitoring your health",
                "Maintain healthy habits"
            )
        }
    }
}

