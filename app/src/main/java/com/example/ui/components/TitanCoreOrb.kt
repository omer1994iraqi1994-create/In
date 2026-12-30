package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom animated TITAN X ∞ AI Core rendered with Jetpack Compose Canvas.
 */
@Composable
fun TitanCoreOrb(
    size: Dp = 74.dp,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val infinite = rememberInfiniteTransition(label = "titan_core")

    val rotationOuter by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "rot_outer"
    )
    val rotationInner by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing)),
        label = "rot_inner"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val radius = this.size.minDimension / 2f

        // Outer volumetric glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.42f * pulse), secondary.copy(alpha = 0.14f), Color.Transparent),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )

        // Outer rotating arc ring
        rotate(rotationOuter, pivot = center) {
            drawArc(
                brush = Brush.sweepGradient(listOf(primary, secondary, Color.Transparent, primary)),
                startAngle = 0f,
                sweepAngle = 280f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.84f, center.y - radius * 0.84f),
                size = androidx.compose.ui.geometry.Size(radius * 1.68f, radius * 1.68f),
                style = Stroke(width = radius * 0.08f, cap = StrokeCap.Round)
            )
            // Orbiting energy node
            val nodeX = center.x + radius * 0.84f
            drawCircle(color = Color.White, radius = radius * 0.065f, center = Offset(nodeX, center.y))
            drawCircle(color = secondary.copy(alpha = 0.6f), radius = radius * 0.11f, center = Offset(nodeX, center.y))
        }

        // Inner counter-rotating arc ring
        rotate(rotationInner, pivot = center) {
            drawArc(
                brush = Brush.sweepGradient(listOf(secondary, primary, Color.Transparent, secondary)),
                startAngle = 45f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.62f, center.y - radius * 0.62f),
                size = androidx.compose.ui.geometry.Size(radius * 1.24f, radius * 1.24f),
                style = Stroke(width = radius * 0.06f, cap = StrokeCap.Round)
            )
            val angleRad = Math.toRadians(45.0)
            val nx = center.x + (radius * 0.62f * cos(angleRad)).toFloat()
            val ny = center.y + (radius * 0.62f * sin(angleRad)).toFloat()
            drawCircle(color = primary, radius = radius * 0.055f, center = Offset(nx, ny))
        }

        // Pulsing crystal core
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.92f), secondary.copy(alpha = 0.85f), primary.copy(alpha = 0.95f)),
                center = Offset(center.x - radius * 0.08f, center.y - radius * 0.08f),
                radius = radius * 0.42f * pulse
            ),
            radius = radius * 0.36f * pulse,
            center = center
        )
    }
}
