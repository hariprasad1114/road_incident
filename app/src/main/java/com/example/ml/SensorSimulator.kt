package com.example.ml

import com.example.data.model.SensorReading
import com.example.data.model.SimulationScenario
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates deterministic + lightly jittered IoT telemetry streams.
 * IMPORTANT: Never injects random accident spikes during normal driving
 * so faculty demonstrations remain predictable and reproducible.
 */
class SensorSimulator {

    private var tick: Long = 0L
    private val rng = Random(2026)

    fun nextReading(scenario: SimulationScenario): SensorReading {
        tick++
        val wave = sin(tick * 0.45)
        val jitter = (rng.nextDouble() - 0.5)

        return when (scenario) {
            SimulationScenario.NORMAL -> SensorReading(
                timestampMs = System.currentTimeMillis(),
                accelX = -0.25 + wave * 0.45 + jitter * 0.25,
                accelY = 0.15 + sin(tick * 0.3) * 0.35 + jitter * 0.2,
                accelZ = 9.81 + jitter * 0.22,
                vibration = (9.0 + abs(wave) * 4.5 + jitter * 2.0).coerceIn(3.0, 18.0),
                impactIntensity = (1.03 + abs(jitter) * 0.16).coerceIn(0.95, 1.35),
                jerkRate = (2.8 + abs(wave) * 2.2 + abs(jitter) * 1.4).coerceIn(1.0, 8.0),
                speedKmh = (54.0 + wave * 4.0 + jitter * 1.5).coerceIn(40.0, 68.0),
                movementStatus = "Cruising",
                isSimulated = true,
                scenario = scenario
            )

            SimulationScenario.SUDDEN_BRAKING -> SensorReading(
                timestampMs = System.currentTimeMillis(),
                accelX = -7.6 + wave * 0.9 + jitter * 0.6,
                accelY = 0.8 + jitter * 0.6,
                accelZ = 9.95 + jitter * 0.35,
                vibration = (22.0 + abs(wave) * 4.0 + jitter * 2.0).coerceIn(16.0, 29.0),
                impactIntensity = (1.92 + abs(jitter) * 0.28).coerceIn(1.6, 2.35),
                jerkRate = (14.5 + abs(wave) * 3.0 + jitter * 2.0).coerceIn(10.0, 20.0),
                speedKmh = (42.0 - (tick % 6) * 2.5).coerceIn(18.0, 52.0),
                movementStatus = "Sudden Braking (ABS)",
                isSimulated = true,
                scenario = scenario
            )

            SimulationScenario.MINOR_ACCIDENT -> SensorReading(
                timestampMs = System.currentTimeMillis(),
                accelX = -11.4 + jitter * 1.6,
                accelY = 5.8 + jitter * 1.8,
                accelZ = 9.8 + jitter * 0.9,
                vibration = (34.0 + jitter * 6.0).coerceIn(24.0, 44.0),
                impactIntensity = (3.4 + jitter * 0.45).coerceIn(2.85, 4.1),
                jerkRate = (25.5 + jitter * 4.0).coerceIn(19.0, 32.0),
                speedKmh = (31.0 + jitter * 4.0).coerceIn(22.0, 42.0),
                movementStatus = "Low-Speed Impact",
                isSimulated = true,
                scenario = scenario
            )

            SimulationScenario.MODERATE_ACCIDENT -> SensorReading(
                timestampMs = System.currentTimeMillis(),
                accelX = -22.5 + jitter * 2.5,
                accelY = 12.2 + jitter * 2.4,
                accelZ = 11.4 + jitter * 1.4,
                vibration = (62.0 + jitter * 7.0).coerceIn(50.0, 74.0),
                impactIntensity = (6.5 + jitter * 0.7).coerceIn(5.4, 7.6),
                jerkRate = (56.0 + jitter * 7.5).coerceIn(44.0, 68.0),
                speedKmh = (59.0 + jitter * 6.0).coerceIn(46.0, 72.0),
                movementStatus = "Moderate Collision",
                isSimulated = true,
                scenario = scenario
            )

            SimulationScenario.SEVERE_ACCIDENT -> SensorReading(
                timestampMs = System.currentTimeMillis(),
                accelX = -38.2 + jitter * 3.5,
                accelY = 19.6 + jitter * 3.2,
                accelZ = 14.9 + jitter * 2.1,
                vibration = (89.0 + jitter * 6.5).coerceIn(78.0, 99.0),
                impactIntensity = (11.2 + jitter * 1.1).coerceIn(9.4, 13.8),
                jerkRate = (96.0 + jitter * 11.0).coerceIn(78.0, 120.0),
                speedKmh = (91.0 + jitter * 8.0).coerceIn(75.0, 114.0),
                movementStatus = "Severe Crash Impulse",
                isSimulated = true,
                scenario = scenario
            )
        }
    }

    fun oneShotScenario(scenario: SimulationScenario): SensorReading {
        return when (scenario) {
            SimulationScenario.NORMAL -> SensorReading(
                accelX = -0.3, accelY = 0.2, accelZ = 9.81,
                vibration = 9.5, impactIntensity = 1.04, jerkRate = 3.1, speedKmh = 56.0,
                movementStatus = "Cruising", isSimulated = true, scenario = scenario
            )
            SimulationScenario.SUDDEN_BRAKING -> SensorReading(
                accelX = -7.8, accelY = 0.9, accelZ = 9.95,
                vibration = 21.5, impactIntensity = 1.98, jerkRate = 15.2, speedKmh = 38.0,
                movementStatus = "Sudden Braking (ABS)", isSimulated = true, scenario = scenario
            )
            SimulationScenario.MINOR_ACCIDENT -> SensorReading(
                accelX = -11.2, accelY = 5.9, accelZ = 9.85,
                vibration = 33.0, impactIntensity = 3.35, jerkRate = 24.8, speedKmh = 30.0,
                movementStatus = "Low-Speed Impact", isSimulated = true, scenario = scenario
            )
            SimulationScenario.MODERATE_ACCIDENT -> SensorReading(
                accelX = -22.4, accelY = 12.1, accelZ = 11.6,
                vibration = 61.5, impactIntensity = 6.45, jerkRate = 55.2, speedKmh = 58.0,
                movementStatus = "Moderate Collision", isSimulated = true, scenario = scenario
            )
            SimulationScenario.SEVERE_ACCIDENT -> SensorReading(
                accelX = -38.6, accelY = 19.4, accelZ = 15.1,
                vibration = 88.5, impactIntensity = 11.1, jerkRate = 94.5, speedKmh = 92.0,
                movementStatus = "Severe Crash Impulse", isSimulated = true, scenario = scenario
            )
        }
    }
}
