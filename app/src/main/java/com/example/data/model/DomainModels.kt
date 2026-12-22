package com.example.data.model

import kotlin.math.sqrt

enum class SeverityLevel(val label: String, val priority: Int) {
    MINOR("Minor", 1),
    MODERATE("Moderate", 2),
    SEVERE("Severe", 3);

    companion object {
        fun fromLabel(label: String): SeverityLevel =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: MINOR
    }
}

enum class SimulationScenario(
    val title: String,
    val shortLabel: String,
    val subtitle: String,
    val isAccidentDemo: Boolean
) {
    NORMAL(
        title = "Normal Driving",
        shortLabel = "Normal",
        subtitle = "Steady highway cruise · No alert",
        isAccidentDemo = false
    ),
    SUDDEN_BRAKING(
        title = "Sudden Braking",
        shortLabel = "Hard Brake",
        subtitle = "ABS deceleration · False-alarm check",
        isAccidentDemo = false
    ),
    MINOR_ACCIDENT(
        title = "Minor Accident",
        shortLabel = "Minor",
        subtitle = "Low-speed fender impact (~3.4G)",
        isAccidentDemo = true
    ),
    MODERATE_ACCIDENT(
        title = "Moderate Accident",
        shortLabel = "Moderate",
        subtitle = "Mid-speed side/front collision (~6.5G)",
        isAccidentDemo = true
    ),
    SEVERE_ACCIDENT(
        title = "Severe Accident",
        shortLabel = "Severe",
        subtitle = "High-energy crash impulse (~11.0G)",
        isAccidentDemo = true
    )
}

data class SensorReading(
    val timestampMs: Long = System.currentTimeMillis(),
    val accelX: Double = -0.3,
    val accelY: Double = 0.2,
    val accelZ: Double = 9.81,
    val vibration: Double = 8.5,
    val impactIntensity: Double = 1.02,
    val jerkRate: Double = 2.4,
    val speedKmh: Double = 48.0,
    val movementStatus: String = "Cruising",
    val isSimulated: Boolean = true,
    val scenario: SimulationScenario = SimulationScenario.NORMAL
) {
    val accelMagnitude: Double
        get() = sqrt(accelX * accelX + accelY * accelY + accelZ * accelZ)

    fun featureValue(name: String): Double = when (name) {
        "impact_intensity" -> impactIntensity
        "accel_magnitude" -> accelMagnitude
        "vibration" -> vibration
        "jerk_rate" -> jerkRate
        "accel_x" -> accelX
        "accel_y" -> accelY
        "accel_z" -> accelZ
        "speed_kmh" -> speedKmh
        else -> 0.0
    }
}

data class DetectionOutcome(
    val isAccidentDetected: Boolean,
    val triggerReason: String,
    val detectedAtMs: Long,
    val reading: SensorReading,
    val suppressedAsDuplicate: Boolean = false
)

data class FeatureRank(
    val feature: String,
    val displayName: String,
    val importance: Double,
    val initialImportance: Double,
    val rfeRank: Int,
    val selected: Boolean
)

data class ClassMetric(
    val className: String,
    val precision: Double,
    val recall: Double,
    val f1: Double,
    val support: Int
)

data class MlEvaluationMetrics(
    val accuracy: Double,
    val loss: Double,
    val macroPrecision: Double,
    val macroRecall: Double,
    val macroF1: Double,
    val confusionMatrix: List<List<Int>>,
    val perClass: List<ClassMetric>,
    val testSamples: Int
)

data class MlModelInfo(
    val modelName: String,
    val version: String,
    val architecture: String,
    val datasetDescription: String,
    val totalSamples: Int,
    val trainSamples: Int,
    val testSamples: Int,
    val missingValuesFound: Int,
    val selectedFeatures: List<String>,
    val rfeRanking: List<FeatureRank>,
    val trainMetrics: MlEvaluationMetrics,
    val testMetrics: MlEvaluationMetrics
)

data class PredictionResult(
    val severity: SeverityLevel,
    val confidence: Double,
    val probMinor: Double,
    val probModerate: Double,
    val probSevere: Double,
    val selectedFeatureInputs: Map<String, Double>,
    val inferenceSource: String = "On-Device RF-RFE + Deep MLP",
    val inferenceTimeMs: Long = 1L
)

data class PendingDetection(
    val detection: DetectionOutcome,
    val prediction: PredictionResult,
    val secondsRemaining: Int,
    val totalSeconds: Int
)

data class UserSession(
    val userId: Long,
    val name: String,
    val email: String,
    val vehicleModel: String,
    val vehiclePlate: String,
    val isDemoAccount: Boolean
)

data class NetworkStatus(
    val hasSystemNetwork: Boolean,
    val simulatedOffline: Boolean
) {
    val isEffectivelyOnline: Boolean
        get() = hasSystemNetwork && !simulatedOffline

    val statusLabel: String
        get() = when {
            simulatedOffline -> "Offline (Demo Toggle)"
            !hasSystemNetwork -> "No Internet Connection"
            else -> "Online & Connected"
        }
}

object FeatureLabels {
    fun displayName(key: String): String = when (key) {
        "impact_intensity" -> "Impact Intensity (G)"
        "accel_magnitude" -> "Accel Magnitude (m/s²)"
        "vibration" -> "Vibration RMS (%)"
        "jerk_rate" -> "Jerk Rate (m/s³)"
        "accel_x" -> "Longitudinal Accel X"
        "accel_y" -> "Lateral Accel Y"
        "accel_z" -> "Vertical Accel Z"
        "speed_kmh" -> "Pre-Impact Speed (km/h)"
        else -> key
    }
}
