package com.example.ml

import android.content.Context
import com.example.data.model.ClassMetric
import com.example.data.model.FeatureLabels
import com.example.data.model.FeatureRank
import com.example.data.model.MlEvaluationMetrics
import com.example.data.model.MlModelInfo
import com.example.data.model.PredictionResult
import com.example.data.model.SensorReading
import com.example.data.model.SeverityLevel
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.exp

/**
 * Loads the trained Hybrid RF-RFE + Deep MLP model from assets/roadsafe_ml_model.json
 * and performs real on-device neural network forward-pass inference (no hardcoded outputs).
 */
class SeverityPredictor(context: Context) {

    private val modelInfoInternal: MlModelInfo
    val modelInfo: MlModelInfo get() = modelInfoInternal

    private val selectedFeatures: List<String>
    private val classes: List<String>
    private val scalerMean: DoubleArray
    private val scalerStd: DoubleArray
    private val w1: Array<DoubleArray>
    private val b1: DoubleArray
    private val w2: Array<DoubleArray>
    private val b2: DoubleArray
    private val w3: Array<DoubleArray>
    private val b3: DoubleArray

    init {
        val raw = context.assets.open("roadsafe_ml_model.json").bufferedReader().use { it.readText() }
        val root = JSONObject(raw)

        selectedFeatures = root.getJSONArray("selectedFeatures").toStringList()
        classes = root.getJSONArray("classes").toStringList()
        scalerMean = root.getJSONArray("scalerMean").toDoubleArray()
        scalerStd = root.getJSONArray("scalerStd").toDoubleArray()

        val weights = root.getJSONObject("weights")
        w1 = weights.getJSONArray("w1").toMatrix()
        b1 = weights.getJSONArray("b1").toDoubleArray()
        w2 = weights.getJSONArray("w2").toMatrix()
        b2 = weights.getJSONArray("b2").toDoubleArray()
        w3 = weights.getJSONArray("w3").toMatrix()
        b3 = weights.getJSONArray("b3").toDoubleArray()

        val rankingJson = root.getJSONArray("rfeRanking")
        val rfeList = (0 until rankingJson.length()).map { i ->
            val obj = rankingJson.getJSONObject(i)
            val key = obj.getString("feature")
            FeatureRank(
                feature = key,
                displayName = FeatureLabels.displayName(key),
                importance = obj.getDouble("importance"),
                initialImportance = obj.getDouble("initialImportance"),
                rfeRank = obj.getInt("rfeRank"),
                selected = obj.getBoolean("selected")
            )
        }

        modelInfoInternal = MlModelInfo(
            modelName = root.getString("modelName"),
            version = root.getString("version"),
            architecture = root.getString("architecture"),
            datasetDescription = root.getString("datasetDescription"),
            totalSamples = root.getInt("totalSamples"),
            trainSamples = root.getInt("trainSamples"),
            testSamples = root.getInt("testSamples"),
            missingValuesFound = root.getInt("missingValuesFound"),
            selectedFeatures = selectedFeatures,
            rfeRanking = rfeList,
            trainMetrics = parseMetrics(root.getJSONObject("trainMetrics")),
            testMetrics = parseMetrics(root.getJSONObject("testMetrics"))
        )
    }

    fun predict(reading: SensorReading): PredictionResult {
        val startNs = System.nanoTime()
        val inputsMap = linkedMapOf<String, Double>()
        val x = DoubleArray(selectedFeatures.size) { idx ->
            val feat = selectedFeatures[idx]
            val rawVal = reading.featureValue(feat)
            inputsMap[feat] = rawVal
            val std = if (scalerStd[idx] > 1e-9) scalerStd[idx] else 1.0
            (rawVal - scalerMean[idx]) / std
        }

        // Hidden layer 1: ReLU(W1 * x + b1)
        val a1 = DoubleArray(b1.size) { i ->
            var sum = b1[i]
            val row = w1[i]
            for (j in x.indices) sum += row[j] * x[j]
            if (sum > 0.0) sum else 0.0
        }

        // Hidden layer 2: ReLU(W2 * a1 + b2)
        val a2 = DoubleArray(b2.size) { i ->
            var sum = b2[i]
            val row = w2[i]
            for (j in a1.indices) sum += row[j] * a1[j]
            if (sum > 0.0) sum else 0.0
        }

        // Output layer: Softmax(W3 * a2 + b3)
        val logits = DoubleArray(b3.size) { i ->
            var sum = b3[i]
            val row = w3[i]
            for (j in a2.indices) sum += row[j] * a2[j]
            sum
        }
        val probs = softmax(logits)
        val elapsedMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)

        var bestIdx = 0
        for (i in 1 until probs.size) {
            if (probs[i] > probs[bestIdx]) bestIdx = i
        }

        val severity = SeverityLevel.fromLabel(classes.getOrElse(bestIdx) { "Minor" })
        return PredictionResult(
            severity = severity,
            confidence = probs[bestIdx],
            probMinor = probs.getOrElse(0) { 0.0 },
            probModerate = probs.getOrElse(1) { 0.0 },
            probSevere = probs.getOrElse(2) { 0.0 },
            selectedFeatureInputs = inputsMap,
            inferenceSource = "On-Device RF-RFE + Deep MLP",
            inferenceTimeMs = elapsedMs
        )
    }

    private fun softmax(logits: DoubleArray): DoubleArray {
        var maxLogit = Double.NEGATIVE_INFINITY
        for (v in logits) if (v > maxLogit) maxLogit = v
        val exps = DoubleArray(logits.size) { exp(logits[it] - maxLogit) }
        val sum = exps.sum().coerceAtLeast(1e-12)
        return DoubleArray(exps.size) { exps[it] / sum }
    }

    private fun parseMetrics(obj: JSONObject): MlEvaluationMetrics {
        val cmArr = obj.getJSONArray("confusionMatrix")
        val cm = (0 until cmArr.length()).map { r ->
            val row = cmArr.getJSONArray(r)
            (0 until row.length()).map { c -> row.getInt(c) }
        }
        val pcArr = obj.getJSONArray("perClass")
        val pc = (0 until pcArr.length()).map { i ->
            val item = pcArr.getJSONObject(i)
            ClassMetric(
                className = item.getString("className"),
                precision = item.getDouble("precision"),
                recall = item.getDouble("recall"),
                f1 = item.getDouble("f1"),
                support = item.getInt("support")
            )
        }
        return MlEvaluationMetrics(
            accuracy = obj.getDouble("accuracy"),
            loss = obj.getDouble("loss"),
            macroPrecision = obj.getDouble("macroPrecision"),
            macroRecall = obj.getDouble("macroRecall"),
            macroF1 = obj.getDouble("macroF1"),
            confusionMatrix = cm,
            perClass = pc,
            testSamples = obj.getInt("testSamples")
        )
    }

    private fun JSONArray.toStringList(): List<String> =
        (0 until length()).map { getString(it) }

    private fun JSONArray.toDoubleArray(): DoubleArray =
        DoubleArray(length()) { getDouble(it) }

    private fun JSONArray.toMatrix(): Array<DoubleArray> =
        Array(length()) { r -> getJSONArray(r).toDoubleArray() }
}
