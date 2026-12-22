package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.FeatureLabels
import com.example.data.model.MlModelInfo
import com.example.data.model.PredictionResult
import com.example.ui.components.AmbientNavyBackdrop
import com.example.ui.components.ProbabilityRow
import com.example.ui.components.SeverityPill
import com.example.ui.components.SimulatedSensorBadge
import com.example.ui.components.TelemetryCard
import com.example.ui.components.TopScreenHeader
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.MinorAmber
import com.example.ui.theme.ModerateOrange
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SevereCrimson
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TelemetryPurple

@Composable
fun MlPredictionScreen(
    modelInfo: MlModelInfo,
    lastPrediction: PredictionResult?
) {
    AmbientNavyBackdrop(topGlowColor = TelemetryPurple) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopScreenHeader(
                title = "ML Severity Lab",
                subtitle = "Hybrid RF-RFE + Deep Learning (On-Device)"
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Visual 5-Stage Pipeline Strip
                item {
                    TelemetryCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = TelemetryCyan.copy(alpha = 0.48f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Memory, contentDescription = null, tint = TelemetryCyan)
                                Text(modelInfo.modelName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PipelineNode("1. IMU", TelemetryCyan)
                                PipelineArrow()
                                PipelineNode("2. Gate", MinorAmber)
                                PipelineArrow()
                                PipelineNode("3. RF-RFE", TelemetryPurple)
                                PipelineArrow()
                                PipelineNode("4. MLP", SafeEmerald)
                                PipelineArrow()
                                PipelineNode("5. Softmax", EmergencyRed)
                            }
                            Text(
                                text = "Topology: ${modelInfo.architecture} · Executed locally from trained JSON weights.",
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateMuted
                            )
                        }
                    }
                }

                // Latest Inference Output
                item {
                    TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Latest Softmax Output", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                if (lastPrediction != null) SeverityPill(lastPrediction.severity.label)
                            }
                            if (lastPrediction == null) {
                                Text("Run a scenario in Sensors to inspect live probabilities.", style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                            } else {
                                Text(
                                    text = "Confidence ${String.format("%.2f%%", lastPrediction.confidence * 100)} · ${lastPrediction.inferenceTimeMs} ms on-device",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TelemetryCyan
                                )
                                ProbabilityRow("Minor", lastPrediction.probMinor, MinorAmber, lastPrediction.severity.label == "Minor")
                                ProbabilityRow("Moderate", lastPrediction.probModerate, ModerateOrange, lastPrediction.severity.label == "Moderate")
                                ProbabilityRow("Severe", lastPrediction.probSevere, SevereCrimson, lastPrediction.severity.label == "Severe")

                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = NavyDeep,
                                    border = BorderStroke(1.dp, NavyOutline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Selected Feature Vector", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                        lastPrediction.selectedFeatureInputs.forEach { (key, value) ->
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Text(FeatureLabels.displayName(key), style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                                                Text(String.format("%.3f", value), style = MaterialTheme.typography.labelMedium, color = TelemetryCyan)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2x2 Glowing Accent Metric Cards
                item {
                    val tm = modelInfo.testMetrics
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Held-Out Test Evaluation (${tm.testSamples} unseen samples)",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AccentMetricCard("Accuracy", String.format("%.1f%%", tm.accuracy * 100), SafeEmerald, Modifier.weight(1f))
                            AccentMetricCard("Macro F1", String.format("%.1f%%", tm.macroF1 * 100), TelemetryCyan, Modifier.weight(1f))
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AccentMetricCard("Precision", String.format("%.1f%%", tm.macroPrecision * 100), TelemetryPurple, Modifier.weight(1f))
                            AccentMetricCard("Recall", String.format("%.1f%%", tm.macroRecall * 100), MinorAmber, Modifier.weight(1f))
                        }
                    }
                }

                // RF-RFE Ranking Chart
                item {
                    TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("RF-RFE Feature Importance", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text("Top 6 retained by Recursive Feature Elimination (Gini importance).", style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                            val maxImp = modelInfo.rfeRanking.maxOfOrNull { it.importance }?.coerceAtLeast(0.01) ?: 1.0
                            modelInfo.rfeRanking.forEach { rank ->
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(
                                            "#${rank.rfeRank} ${rank.displayName}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (rank.selected) Color.White else SlateMuted,
                                            fontWeight = if (rank.selected) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                        Text(
                                            if (rank.selected) "KEPT · ${String.format("%.1f%%", rank.importance * 100)}" else "DROPPED",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (rank.selected) SafeEmerald else SlateMuted,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(9.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(Color(0xFF050B18))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth((rank.importance / maxImp).toFloat().coerceIn(0.04f, 1f))
                                                .height(9.dp)
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(
                                                    if (rank.selected) Brush.horizontalGradient(listOf(TelemetryPurple, TelemetryCyan))
                                                    else Brush.horizontalGradient(listOf(SlateMuted.copy(0.35f), SlateMuted.copy(0.25f)))
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Vibrant 3x3 Confusion Matrix Heatmap
                item {
                    val cm = modelInfo.testMetrics.confusionMatrix
                    val maxVal = cm.flatten().maxOrNull()?.coerceAtLeast(1) ?: 1
                    val labels = listOf("Minor", "Mod", "Severe")
                    TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Confusion Matrix Heatmap", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Row(Modifier.fillMaxWidth()) {
                                Spacer(Modifier.width(54.dp))
                                labels.forEach { lbl ->
                                    Text(lbl, style = MaterialTheme.typography.labelSmall, color = SlateMuted, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                                }
                            }
                            cm.forEachIndexed { r, row ->
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(labels.getOrElse(r) { "" }, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.width(46.dp))
                                    row.forEachIndexed { c, count ->
                                        val isDiag = r == c
                                        val intensity = (count.toFloat() / maxVal).coerceIn(0.08f, 1f)
                                        val bg = when {
                                            isDiag -> SafeEmerald.copy(alpha = 0.16f + intensity * 0.45f)
                                            count > 0 -> MinorAmber.copy(alpha = 0.28f)
                                            else -> Color(0xFF050B18)
                                        }
                                        Surface(
                                            modifier = Modifier.weight(1f).height(48.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            color = bg,
                                            border = BorderStroke(1.dp, if (isDiag) SafeEmerald.copy(0.6f) else NavyOutline)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    count.toString(),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = if (isDiag) Color.White else if (count > 0) MinorAmber else SlateMuted,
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

                // Benchmark Transparency Banner
                item {
                    TelemetryCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = MinorAmber.copy(alpha = 0.45f)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = MinorAmber)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SimulatedSensorBadge(text = "SYNTHETIC BENCHMARK DISCLOSURE")
                                Text(modelInfo.datasetDescription, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(18.dp)) }
            }
        }
    }
}

@Composable
private fun PipelineNode(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun PipelineArrow() {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = SlateMuted,
        modifier = Modifier.size(14.dp)
    )
}

@Composable
private fun AccentMetricCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    TelemetryCard(modifier = modifier, borderColor = color.copy(alpha = 0.42f), cornerRadius = 16.dp) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(color)
            )
            Text(value, style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = color)
        }
    }
}
