package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.SimulatedSensorBadge
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.TelemetryCyan

@Composable
fun SplashScreen() {
    val transition = rememberInfiniteTransition(label = "splash_pulse")
    val pulseScale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(950), RepeatMode.Reverse),
        label = "pulse_scale"
    )
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
        label = "ecg_sweep"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NavyDeep, NavyPrimary, Color(0xFF0E1D3A))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SimulatedSensorBadge(text = "ACADEMIC PROTOTYPE · OFFLINE IOT")
            Spacer(Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .size(136.dp)
                    .scale(pulseScale)
                    .clip(RoundedCornerShape(30.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.roadsafe_app_icon_1797917321651),
                    contentDescription = "RoadSafe AI Logo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(Modifier.height(26.dp))
            Text(
                text = "RoadSafe AI",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Smart Accident Detection & Emergency Response",
                style = MaterialTheme.typography.bodyLarge,
                color = SlateMuted,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(26.dp))
            // Animated ECG / Impact Telemetry Line
            Canvas(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(40.dp)
            ) {
                val w = size.width
                val midY = size.height / 2f
                val path = Path().apply {
                    moveTo(0f, midY)
                    lineTo(w * 0.28f, midY)
                    lineTo(w * 0.36f, midY - 8f)
                    lineTo(w * 0.44f, midY + 12f)
                    lineTo(w * 0.51f, midY - 19f)
                    lineTo(w * 0.59f, midY + 15f)
                    lineTo(w * 0.66f, midY)
                    lineTo(w, midY)
                }
                drawPath(path, color = EmergencyRed.copy(alpha = 0.28f), style = Stroke(width = 4f, cap = StrokeCap.Round))
                drawPath(path, color = EmergencyRed, style = Stroke(width = 2.8f, cap = StrokeCap.Round))
                drawCircle(color = TelemetryCyan, radius = 5f, center = Offset(w * sweep, midY))
            }

            Spacer(Modifier.height(22.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = EmergencyRed,
                trackColor = Color(0xFF1A2E52)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Initializing RF-RFE + Deep MLP Engine…",
                style = MaterialTheme.typography.labelMedium,
                color = SlateMuted
            )
        }
    }
}
