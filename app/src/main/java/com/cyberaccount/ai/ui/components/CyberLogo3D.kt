package com.cyberaccount.ai.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cyberaccount.ai.ui.theme.CyberColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CyberLogo3D(
    modifier: Modifier = Modifier,
    size: Dp = 52.dp
) {
    val transition = rememberInfiniteTransition(label = "cyberLogo3D")

    val phaseRadians by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitPhase"
    )

    val scanProgress by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanLine"
    )

    val cameraDist = with(LocalDensity.current) { 12f * density }
    val tiltY = sin(phaseRadians) * 20f
    val tiltX = cos(phaseRadians) * 9f

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Outer 3D wireframe ring
        Canvas(
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    cameraDistance = cameraDist
                    rotationY = -tiltY * 0.7f
                    rotationX = tiltX * 0.7f
                }
        ) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val radius = w * 0.45f

            val hexPath = Path()
            for (i in 0 until 6) {
                val angle = (i * 60.0 - 90.0) * PI / 180.0 + (phaseRadians * 0.15)
                val px = cx + (radius * cos(angle)).toFloat()
                val py = cy + (radius * sin(angle)).toFloat()
                if (i == 0) hexPath.moveTo(px, py) else hexPath.lineTo(px, py)
            }
            hexPath.close()

            drawPath(
                path = hexPath,
                color = CyberColors.BorderGreen,
                style = Stroke(width = 1.4f, join = StrokeJoin.Miter)
            )
        }

        // Inner 3D rotating cyber shield + >_ prompt + scanline
        Canvas(
            modifier = Modifier
                .size(size * 0.78f)
                .graphicsLayer {
                    cameraDistance = cameraDist
                    rotationY = tiltY
                    rotationX = tiltX
                }
        ) {
            val w = this.size.width
            val h = this.size.height

            val shield = Path().apply {
                moveTo(w * 0.50f, h * 0.08f)
                lineTo(w * 0.90f, h * 0.24f)
                lineTo(w * 0.90f, h * 0.58f)
                lineTo(w * 0.50f, h * 0.92f)
                lineTo(w * 0.10f, h * 0.58f)
                lineTo(w * 0.10f, h * 0.24f)
                close()
            }

            drawPath(path = shield, color = CyberColors.PanelBackground)
            drawPath(
                path = shield,
                color = CyberColors.PrimaryNeonGreen,
                style = Stroke(width = 2.2f, join = StrokeJoin.Miter)
            )

            // Terminal prompt >_
            val prompt = Path().apply {
                moveTo(w * 0.30f, h * 0.40f)
                lineTo(w * 0.46f, h * 0.51f)
                lineTo(w * 0.30f, h * 0.62f)
            }
            drawPath(
                path = prompt,
                color = CyberColors.TerminalText,
                style = Stroke(width = 2.4f, cap = StrokeCap.Square, join = StrokeJoin.Miter)
            )
            drawLine(
                color = CyberColors.PrimaryNeonGreen,
                start = Offset(w * 0.53f, h * 0.62f),
                end = Offset(w * 0.72f, h * 0.62f),
                strokeWidth = 2.4f,
                cap = StrokeCap.Square
            )

            // Holographic scanline sweep
            val scanY = h * scanProgress
            drawLine(
                color = CyberColors.PrimaryNeonGreen.copy(alpha = 0.55f),
                start = Offset(w * 0.16f, scanY),
                end = Offset(w * 0.84f, scanY),
                strokeWidth = 1.4f
            )
        }
    }
}
