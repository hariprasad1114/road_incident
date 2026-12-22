package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.FeatureLabels
import com.example.data.model.MlModelInfo
import com.example.data.model.PredictionResult
import com.example.ui.components.ProbabilityRow
import com.example.ui.components.SeverityPill
import com.example.ui.components.SimulatedSensorBadge
import com.example.ui.components.TelemetryCard
import com.example.ui.components.TopScreenHeader
import com.example.ui.theme.MinorAmber
import com.example.ui.theme.ModerateOrange
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SevereCrimson
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.TelemetryCyan

@Composable
fun MlPredictionScreen(
    modelInfo: MlModelInfo,
    lastPrediction: PredictionResult?
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TopScreenHeader(
            title = "ML Severity Engine",
            subtitle = "Hybrid RF-RFE + Deep Learning (On-Device)"
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Architecture Summary Banner
            item {
                TelemetryCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = TelemetryCyan.copy(alpha = 0.5f)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Memory, contentDescription = null, tint = TelemetryCyan)
                            Text(
                                text = modelInfo.modelName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Architecture: ${modelInfo.architecture}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TelemetryCyan
                        )
                        Text(
                            text = "Trained offline in Python & exported to assets/roadsafe_ml_model.json. Real matrix multiplication + ReLU + Softmax runs directly on the device.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                    }
                }
            }

            // Latest Inference Output Card
            item {
                TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Latest Inference Result",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (lastPrediction != null) {
                                SeverityPill(lastPrediction.severity.label)
                            }
                        }
                        if (lastPrediction == null) {
                            Text(
                                text = "Run a simulation or manual test from the Sensors screen to inspect live softmax probabilities.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted
                            )
                        } else {
                            Text(
                                text = "Confidence: ${String.format("%.2f%%", lastPrediction.confidence * 100)} · ${lastPrediction.inferenceSource} · ${lastPrediction.inferenceTimeMs} ms",
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateMuted
                            )
                            ProbabilityRow("Minor", lastPrediction.probMinor, MinorAmber, lastPrediction.severity.label == "Minor")
                            ProbabilityRow("Moderate", lastPrediction.probModerate, ModerateOrange, lastPrediction.severity.label == "Moderate")
                            ProbabilityRow("Severe", lastPrediction.probSevere, SevereCrimson, lastPrediction.severity.label == "Severe")

                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Selected Feature Vector Fed to Deep MLP",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            lastPrediction.selectedFeatureInputs.forEach { (key, value) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(FeatureLabels.displayName(key), style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                                    Text(String.format("%.3f", value), style = MaterialTheme.typography.labelMedium, color = TelemetryCyan)
                                }
                            }
                        }
                    }
                }
            }

            // Held-out Test Evaluation Metrics
            item {
                val tm = modelInfo.testMetrics
                TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Held-Out Test Metrics (${tm.testSamples} samples)",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricBox("Accuracy", String.format("%.1f%%", tm.accuracy * 100), SafeEmerald, Modifier.weight(1f))
                            MetricBox("Precision", String.format("%.1f%%", tm.macroPrecision * 100), TelemetryCyan, Modifier.weight(1f))
                            MetricBox("Recall", String.format("%.1f%%", tm.macroRecall * 100), MinorAmber, Modifier.weight(1f))
                            MetricBox("Macro F1", String.format("%.1f%%", tm.macroF1 * 100), SafeEmerald, Modifier.weight(1f))
                        }
                        Text(
                            text = "Split: ${modelInfo.trainSamples} train / ${modelInfo.testSamples} test (${modelInfo.totalSamples} total · ${modelInfo.missingValuesFound} missing values) · Cross-Entropy Loss: ${tm.loss}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateMuted
                        )
                    }
                }
            }

            // RF-RFE Selected Features & Ranking
            item {
                TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Random Forest RFE Feature Ranking",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Top 6 features retained via Recursive Feature Elimination (Gini importance). Eliminated features were excluded from the MLP input layer.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                        val maxImp = modelInfo.rfeRanking.maxOfOrNull { it.importance }?.coerceAtLeast(0.01) ?: 1.0
                        modelInfo.rfeRanking.forEach { rank ->
                            val barColor = if (rank.selected) TelemetryCyan else SlateMuted.copy(alpha = 0.5f)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "#${rank.rfeRank} ${rank.displayName}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (rank.selected) MaterialTheme.colorScheme.onSurface else SlateMuted,
                                        fontWeight = if (rank.selected) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                    Text(
                                        text = if (rank.selected) "SELECTED · ${String.format("%.1f%%", rank.importance * 100)}" else "DROPPED",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (rank.selected) SafeEmerald else SlateMuted,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(NavyDeep)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth((rank.importance / maxImp).toFloat().coerceIn(0.04f, 1f))
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(barColor)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3x3 Confusion Matrix
            item {
                val cm = modelInfo.testMetrics.confusionMatrix
                val labels = listOf("Minor", "Mod", "Severe")
                TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Test Confusion Matrix (Actual vs Pred)",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Spacer(Modifier.width(56.dp))
                            labels.forEach { lbl ->
                                Text(
                                    text = "Pred\n$lbl",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateMuted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        cm.forEachIndexed { r, row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = labels.getOrElse(r) { "" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.width(50.dp)
                                )
                                row.forEachIndexed { c, count ->
                                    val isDiag = r == c
                                    val bg = when {
                                        isDiag -> SafeEmerald.copy(alpha = 0.24f)
                                        count > 0 -> MinorAmber.copy(alpha = 0.22f)
                                        else -> NavyDeep
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        color = bg,
                                        border = BorderStroke(1.dp, if (isDiag) SafeEmerald.copy(alpha = 0.6f) else NavyOutline)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = count.toString(),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (isDiag) SafeEmerald else if (count > 0) MinorAmber else SlateMuted,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Honest Dataset Transparency Card
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NavyDeep,
                    border = BorderStroke(1.dp, MinorAmber.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Filled.Info, contentDescription = null, tint = MinorAmber)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            SimulatedSensorBadge(text = "ACADEMIC BENCHMARK TRANSPARENCY")
                            Text(
                                text = modelInfo.datasetDescription,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MetricBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
        }
    }
}
