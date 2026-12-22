package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import com.example.ui.components.AmbientNavyBackdrop
import com.example.ui.components.SimulatedSensorBadge
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.TelemetryCyan

@Composable
fun SplashScreen() {
    val transition = rememberInfiniteTransition(label = "splash_pulse")
    val pulseScale by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse_scale"
    )
    val sweep by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1550, easing = LinearEasing)),
        label = "ecg_sweep"
    )
    val haloExpand by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "halo_expand"
    )
    val haloAlpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "halo_alpha"
    )

    AmbientNavyBackdrop(topGlowColor = EmergencyRed) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            SimulatedSensorBadge(text = "OFFLINE IOT · HYBRID RF-RFE + MLP")
            Spacer(Modifier.height(34.dp))

            Box(
                modifier = Modifier.size(210.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val r = size.minDimension * 0.42f
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(EmergencyRed.copy(alpha = 0.24f), TelemetryCyan.copy(alpha = 0.08f), Color.Transparent)
                        ),
                        radius = size.minDimension * 0.56f
                    )
                    drawCircle(
                        color = TelemetryCyan.copy(alpha = haloAlpha),
                        radius = r * haloExpand,
                        style = Stroke(width = 2.5f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.09f),
                        radius = r * 1.12f,
                        style = Stroke(width = 1.5f)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(34.dp),
                    border = BorderStroke(
                        1.5.dp,
                        Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.45f), TelemetryCyan.copy(alpha = 0.35f), EmergencyRed.copy(alpha = 0.45f))
                        )
                    ),
                    shadowElevation = 18.dp,
                    modifier = Modifier
                        .size(134.dp)
                        .scale(pulseScale)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.roadsafe_app_icon_1797917321651),
                        contentDescription = "RoadSafe AI Logo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Text(
                text = "RoadSafe AI",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Smart Accident Detection & Emergency Response",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFBAC8DF),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(44.dp)
            ) {
                val w = size.width
                val midY = size.height / 2f
                val path = Path().apply {
                    moveTo(0f, midY)
                    lineTo(w * 0.28f, midY)
                    lineTo(w * 0.36f, midY - 10f)
                    lineTo(w * 0.44f, midY + 13f)
                    lineTo(w * 0.51f, midY - 21f)
                    lineTo(w * 0.59f, midY + 17f)
                    lineTo(w * 0.66f, midY)
                    lineTo(w, midY)
                }
                drawPath(path, color = EmergencyRed.copy(alpha = 0.28f), style = Stroke(width = 8f, cap = StrokeCap.Round))
                drawPath(path, color = EmergencyRed, style = Stroke(width = 3f, cap = StrokeCap.Round))
                drawCircle(color = TelemetryCyan.copy(alpha = 0.35f), radius = 11f, center = Offset(w * sweep, midY))
                drawCircle(color = Color.White, radius = 4f, center = Offset(w * sweep, midY))
            }

            Spacer(Modifier.height(24.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth(0.56f)
                    .height(5.dp)
                    .clip(CircleShape),
                color = EmergencyRed,
                trackColor = Color(0xFF1A2E52)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Booting On-Device RF-RFE + Deep MLP…",
                style = MaterialTheme.typography.labelMedium,
                color = SlateMuted
            )
        }
    }
}
