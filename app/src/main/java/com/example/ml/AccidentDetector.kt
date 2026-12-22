package com.example.ml

import com.example.data.model.DetectionOutcome
import com.example.data.model.SensorReading

/**
 * Separated Accident Detection stage (distinct from ML Severity Classification).
 * Applies deterministic multi-sensor threshold fusion plus cooldown deduplication
 * so a single impact event never triggers duplicate alerts.
 */
class AccidentDetector(
    private val cooldownMs: Long = 8_000L
) {
    private var lastTriggerMs: Long = 0L

    fun evaluate(reading: SensorReading, bypassCooldown: Boolean = false): DetectionOutcome {
        val now = reading.timestampMs

        val severeImpulse = reading.impactIntensity >= 2.8
        val highJerkAndVib = reading.jerkRate >= 22.0 && reading.vibration >= 26.0
        val highDecelImpact = reading.accelMagnitude >= 14.5 && reading.impactIntensity >= 2.4

        val potentialAccident = severeImpulse || highJerkAndVib || highDecelImpact
        if (!potentialAccident) {
            return DetectionOutcome(
                isAccidentDetected = false,
                triggerReason = if (reading.accelX <= -5.5) {
                    "Sudden braking detected — below collision impulse threshold"
                } else {
                    "Normal driving envelope — no collision signature"
                },
                detectedAtMs = now,
                reading = reading
            )
        }

        if (!bypassCooldown && lastTriggerMs > 0L && (now - lastTriggerMs) < cooldownMs) {
            val remainingSec = ((cooldownMs - (now - lastTriggerMs)) / 1000L).coerceAtLeast(1L)
            return DetectionOutcome(
                isAccidentDetected = false,
                triggerReason = "Duplicate impact suppressed (cooldown ${remainingSec}s remaining)",
                detectedAtMs = now,
                reading = reading,
                suppressedAsDuplicate = true
            )
        }

        val reason = buildString {
            when {
                reading.impactIntensity >= 8.0 -> append("Critical G-force spike (")
                reading.impactIntensity >= 4.8 -> append("High impact impulse (")
                else -> append("Impact threshold exceeded (")
            }
            append(String.format("%.1fG", reading.impactIntensity))
            append(") · Vib ")
            append(String.format("%.0f%%", reading.vibration))
            append(" · Jerk ")
            append(String.format("%.0f m/s³", reading.jerkRate))
        }

        lastTriggerMs = now
        return DetectionOutcome(
            isAccidentDetected = true,
            triggerReason = reason,
            detectedAtMs = now,
            reading = reading
        )
    }

    fun resetCooldown() {
        lastTriggerMs = 0L
    }
}
