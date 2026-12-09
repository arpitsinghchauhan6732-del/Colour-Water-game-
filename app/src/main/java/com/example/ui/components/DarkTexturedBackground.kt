package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.DeepCharcoal
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DarkTexturedBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1E2128),
                        DeepCharcoal,
                        Color(0xFF0B0C0E)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellSize = 110f
            val cols = (size.width / cellSize).toInt() + 2
            val rows = (size.height / cellSize).toInt() + 2
            val strokeColor = Color.White.copy(alpha = 0.032f)
            val stroke = Stroke(width = 2.2f)

            for (r in 0..rows) {
                for (c in 0..cols) {
                    val cx = c * cellSize + if (r % 2 == 0) 0f else cellSize * 0.5f
                    val cy = r * cellSize
                    val kind = (r * 7 + c * 13) % 4

                    when (kind) {
                        0 -> {
                            // Subtle rosette/flower motif matching the textured dark game backdrop
                            drawCircle(
                                color = strokeColor,
                                radius = 22f,
                                center = Offset(cx, cy),
                                style = stroke
                            )
                            drawCircle(
                                color = strokeColor,
                                radius = 7f,
                                center = Offset(cx, cy),
                                style = stroke
                            )
                            for (p in 0 until 6) {
                                val angle = (p * 60f) * (Math.PI / 180.0)
                                val px = cx + (15f * cos(angle)).toFloat()
                                val py = cy + (15f * sin(angle)).toFloat()
                                drawCircle(
                                    color = strokeColor,
                                    radius = 5f,
                                    center = Offset(px, py),
                                    style = stroke
                                )
                            }
                        }
                        1 -> {
                            // Leaf / droplet motif
                            rotate(degrees = ((r + c) * 28f) % 360f, pivot = Offset(cx, cy)) {
                                val leafPath = Path().apply {
                                    moveTo(cx, cy - 22f)
                                    quadraticTo(cx + 16f, cy, cx, cy + 22f)
                                    quadraticTo(cx - 16f, cy, cx, cy - 22f)
                                }
                                drawPath(path = leafPath, color = strokeColor, style = stroke)
                                drawLine(
                                    color = strokeColor,
                                    start = Offset(cx, cy - 16f),
                                    end = Offset(cx, cy + 16f),
                                    strokeWidth = 1.6f
                                )
                            }
                        }
                        2 -> {
                            // Concentric ripples
                            drawCircle(
                                color = strokeColor,
                                radius = 16f,
                                center = Offset(cx, cy),
                                style = stroke
                            )
                            drawCircle(
                                color = strokeColor,
                                radius = 28f,
                                center = Offset(cx, cy),
                                style = stroke
                            )
                        }
                        else -> {
                            // Organic swirl dots
                            drawArc(
                                color = strokeColor,
                                startAngle = 20f,
                                sweepAngle = 220f,
                                useCenter = false,
                                topLeft = Offset(cx - 18f, cy - 18f),
                                size = androidx.compose.ui.geometry.Size(36f, 36f),
                                style = stroke
                            )
                            drawCircle(
                                color = strokeColor,
                                radius = 4f,
                                center = Offset(cx + 18f, cy - 12f),
                                style = stroke
                            )
                        }
                    }
                }
            }
        }
        content()
    }
}
