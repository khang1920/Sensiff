package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.sin

@Composable
fun InteractiveWaveform(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    barCount: Int = 12,
    color: Color = Color(0xFF10E39F) // Neon Mint Green
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")

    // Animated phase offset to slide the sine wave
    val animatedPhase = if (isPlaying) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phase"
        ).value
    } else {
        0f
    }

    Canvas(
        modifier = modifier
            .width((barCount * 4).dp)
            .height(16.dp)
    ) {
        val width = size.width
        val height = size.height
        val barWidth = width / barCount
        val gap = 2f // distance between bars
        val actualBarWidth = barWidth - gap

        for (i in 0 until barCount) {
            // Compute height based on sine function and phase
            val normX = i.toFloat() / barCount
            val sinVal = sin(normX * 2 * Math.PI + animatedPhase)
            val amplitude = if (isPlaying) {
                0.3f + 0.7f * Math.abs(sinVal).toFloat()
            } else {
                0.15f
            }

            val barHeight = height * amplitude
            val topLeftX = i * barWidth
            val topLeftY = (height - barHeight) / 2f

            drawRoundRect(
                color = color,
                topLeft = Offset(topLeftX, topLeftY),
                size = Size(actualBarWidth, barHeight),
                cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            )
        }
    }
}

@Composable
fun AssistantWaveform(
    modifier: Modifier = Modifier,
    color1: Color = Color(0xFF4285F4), // Google Blue
    color2: Color = Color(0xFFEA4335), // Google Red
    color3: Color = Color(0xFFFBBC05), // Google Yellow
    color4: Color = Color(0xFF34A853)  // Google Green
) {
    val infiniteTransition = rememberInfiniteTransition(label = "assistant_pulse")

    val pulseScale1 = infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse1"
    ).value

    val pulseScale2 = infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse2"
    ).value

    val pulseScale3 = infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(470, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse3"
    ).value

    val pulseScale4 = infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(620, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse4"
    ).value

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val bars = listOf(
            color1 to pulseScale1,
            color2 to pulseScale2,
            color3 to pulseScale3,
            color4 to pulseScale4
        )
        for ((color, scale) in bars) {
            Canvas(
                modifier = Modifier
                    .width(6.dp)
                    .height(24.dp)
            ) {
                val h = size.height * scale
                val top = (size.height - h) / 2f
                drawRoundRect(
                    color = color,
                    topLeft = Offset(0f, top),
                    size = Size(size.width - 2.dp.toPx(), h),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
            }
        }
    }
}
