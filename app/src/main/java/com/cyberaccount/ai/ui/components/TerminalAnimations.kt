package com.cyberaccount.ai.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cyberaccount.ai.ui.theme.CyberColors
import kotlinx.coroutines.delay

@Composable
fun BlinkingTerminalCursor(
    modifier: Modifier = Modifier,
    color: Color = CyberColors.PrimaryNeonGreen
) {
    val transition = rememberInfiniteTransition(label = "cursorBlink")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursorAlpha"
    )

    Text(
        text = "█",
        style = MaterialTheme.typography.bodyMedium.copy(color = color.copy(alpha = alpha)),
        modifier = modifier
    )
}

@Composable
fun TypingTerminalText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    charDelayMs: Long = 18L,
    showCursor: Boolean = true
) {
    var visibleCount by remember(text) { mutableIntStateOf(0) }

    LaunchedEffect(text) {
        visibleCount = 0
        for (i in 1..text.length) {
            visibleCount = i
            delay(charDelayMs)
        }
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text.take(visibleCount),
            style = style
        )
        if (showCursor) {
            BlinkingTerminalCursor(color = style.color)
        }
    }
}

@Composable
fun AnimatedTerminalProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
    barColor: Color = CyberColors.PrimaryNeonGreen
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = 360, easing = LinearEasing),
        label = "terminalProgress"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .border(1.dp, CyberColors.BorderGreen)
    ) {
        drawRect(color = CyberColors.PanelBackground, size = size)
        val fillWidth = size.width * animatedProgress
        if (fillWidth > 0f) {
            drawRect(
                color = barColor,
                topLeft = Offset.Zero,
                size = Size(width = fillWidth, height = size.height)
            )
        }
    }
}

@Composable
fun PulseStatusDot(
    color: Color,
    isPulsing: Boolean = true,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp
) {
    val transition = rememberInfiniteTransition(label = "statusDot")
    val pulseAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (isPulsing) 0.25f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dotAlpha"
    )

    Canvas(modifier = modifier.size(size)) {
        drawRect(
            color = color.copy(alpha = pulseAlpha),
            topLeft = Offset.Zero,
            size = this.size
        )
    }
}
