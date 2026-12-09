package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.Tube
import com.example.game.TubeStyle
import com.example.game.WaterColor
import com.example.game.WaterSortEngine
import com.example.ui.theme.GoldStar
import kotlin.math.roundToInt
import kotlin.math.sin

data class PourAnimationState(
    val fromIndex: Int,
    val toIndex: Int,
    val color: WaterColor,
    val amount: Int,
    val progress: Float // 0f -> 1f
)

@Composable
fun GlassTubeView(
    index: Int,
    tube: Tube,
    tubeWidth: Dp,
    tubeHeight: Dp,
    tubeStyle: TubeStyle,
    isSelected: Boolean,
    isHintSource: Boolean,
    isHintTarget: Boolean,
    invalidShakeTrigger: Int,
    colorblindMode: Boolean,
    pourState: PourAnimationState?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val liftDp by animateDpAsState(
        targetValue = when {
            pourState?.fromIndex == index -> (-16).dp
            isSelected -> (-16).dp
            else -> 0.dp
        },
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "tube_lift"
    )

    val tiltDegrees by animateFloatAsState(
        targetValue = if (pourState?.fromIndex == index) {
            if (pourState.toIndex > pourState.fromIndex) 28f else -28f
        } else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "tube_tilt"
    )

    val shakeAnim = remember { Animatable(0f) }
    LaunchedEffect(invalidShakeTrigger) {
        if (invalidShakeTrigger > 0) {
            val offsets = listOf(-12f, 12f, -8f, 8f, -4f, 0f)
            for (v in offsets) {
                shakeAnim.animateTo(v, animationSpec = tween(42))
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "tube_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hint_pulse"
    )
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1800),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val textMeasurer = rememberTextMeasurer()
    val description = buildString {
        append("Tube ${index + 1}")
        if (tube.isEmpty) {
            append(", empty")
        } else {
            append(", ${tube.size} units, top color ${tube.topColor?.label}")
            if (tube.isCompleted) append(", completed")
        }
    }

    Box(
        modifier = modifier
            .size(width = tubeWidth, height = tubeHeight)
            .offset {
                IntOffset(
                    x = shakeAnim.value.roundToInt(),
                    y = liftDp.roundToPx()
                )
            }
            .graphicsLayer {
                rotationZ = tiltDegrees
            }
            .testTag("tube_$index")
            .semantics { contentDescription = description }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val rimHeight = (h * 0.068f).coerceAtLeast(10f)
            val rimExtend = w * 0.09f
            val bodyLeft = rimExtend
            val bodyRight = w - rimExtend
            val bodyWidth = bodyRight - bodyLeft
            val bodyTop = rimHeight * 0.85f
            val bodyBottom = h - 4f
            val bottomRadius = bodyWidth / 2f

            // Outer selection / hint / completion aura
            if (isSelected || isHintSource || isHintTarget || tube.isCompleted) {
                val auraColor = when {
                    isHintSource -> GoldStar.copy(alpha = pulseAlpha * 0.45f)
                    isHintTarget -> Color(0xFF42D6F5).copy(alpha = pulseAlpha * 0.45f)
                    isSelected -> Color.White.copy(alpha = 0.25f)
                    tube.isCompleted -> (tube.topColor?.primaryColor ?: GoldStar).copy(alpha = 0.24f)
                    else -> Color.Transparent
                }
                val auraPath = Path().apply {
                    addRoundRect(
                        RoundRect(
                            rect = Rect(bodyLeft - 5f, bodyTop - 2f, bodyRight + 5f, bodyBottom + 4f),
                            topLeft = CornerRadius(4f, 4f),
                            topRight = CornerRadius(4f, 4f),
                            bottomLeft = CornerRadius(bottomRadius + 5f, bottomRadius + 5f),
                            bottomRight = CornerRadius(bottomRadius + 5f, bottomRadius + 5f)
                        )
                    )
                }
                drawPath(path = auraPath, color = auraColor, style = Stroke(width = 7f))
            }

            // Glass tube inner path (flat top below rim, circular rounded U-bottom)
            val tubeBodyPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(bodyLeft, bodyTop, bodyRight, bodyBottom),
                        topLeft = CornerRadius(2f, 2f),
                        topRight = CornerRadius(2f, 2f),
                        bottomLeft = CornerRadius(bottomRadius, bottomRadius),
                        bottomRight = CornerRadius(bottomRadius, bottomRadius)
                    )
                )
            }

            // Dark translucent glass backing
            drawPath(
                path = tubeBodyPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        tubeStyle.glassFill,
                        Color.Black.copy(alpha = 0.35f),
                        tubeStyle.glassFill
                    )
                )
            )

            // Liquid fill area inside the tube (with tiny glass wall padding)
            val wallInset = 3.5f
            val liquidClipPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(
                            bodyLeft + wallInset,
                            bodyTop + rimHeight * 0.35f,
                            bodyRight - wallInset,
                            bodyBottom - wallInset
                        ),
                        topLeft = CornerRadius(2f, 2f),
                        topRight = CornerRadius(2f, 2f),
                        bottomLeft = CornerRadius(bottomRadius - wallInset, bottomRadius - wallInset),
                        bottomRight = CornerRadius(bottomRadius - wallInset, bottomRadius - wallInset)
                    )
                )
            }

            val innerTop = bodyTop + rimHeight * 1.15f
            val innerBottom = bodyBottom - wallInset
            val fillableHeight = innerBottom - innerTop
            val unitHeight = fillableHeight / WaterSortEngine.TUBE_CAPACITY.toFloat()

            // Determine animated units if currently pouring
            val isSourcePouring = pourState?.fromIndex == index
            val isTargetPouring = pourState?.toIndex == index

            clipPath(liquidClipPath) {
                if (isSourcePouring && pourState != null) {
                    val baseUnits = tube.units
                    val staticCount = (baseUnits.size - pourState.amount).coerceAtLeast(0)
                    for (u in 0 until staticCount) {
                        drawLiquidLayer(
                            color = baseUnits[u],
                            index = u,
                            totalFilled = baseUnits.size - (pourState.amount * pourState.progress),
                            innerBottom = innerBottom,
                            unitHeight = unitHeight,
                            left = bodyLeft + wallInset,
                            right = bodyRight - wallInset,
                            wavePhase = wavePhase,
                            isTopLayer = (u == staticCount - 1 && pourState.progress >= 0.99f),
                            colorblindMode = colorblindMode,
                            textMeasurer = textMeasurer
                        )
                    }
                    val remainingPourUnits = pourState.amount * (1f - pourState.progress)
                    if (remainingPourUnits > 0.02f) {
                        val layerBottom = innerBottom - staticCount * unitHeight
                        val layerTop = layerBottom - remainingPourUnits * unitHeight
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    pourState.color.shadowColor,
                                    pourState.color.primaryColor,
                                    pourState.color.highlightColor.copy(alpha = 0.9f),
                                    pourState.color.primaryColor
                                ),
                                startX = bodyLeft,
                                endX = bodyRight
                            ),
                            topLeft = Offset(bodyLeft + wallInset, layerTop),
                            size = Size(bodyWidth - wallInset * 2, layerBottom - layerTop + 2f)
                        )
                        // Top meniscus highlight
                        drawRect(
                            color = pourState.color.highlightColor.copy(alpha = 0.7f),
                            topLeft = Offset(bodyLeft + wallInset, layerTop),
                            size = Size(bodyWidth - wallInset * 2, 4f)
                        )
                    }
                } else {
                    // Normal or Target tube receiving liquid
                    val units = tube.units
                    for (u in units.indices) {
                        val layerBottom = innerBottom - u * unitHeight
                        val layerTop = layerBottom - unitHeight
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    units[u].shadowColor,
                                    units[u].primaryColor,
                                    units[u].highlightColor.copy(alpha = 0.88f),
                                    units[u].primaryColor
                                ),
                                startX = bodyLeft,
                                endX = bodyRight
                            ),
                            topLeft = Offset(bodyLeft + wallInset, layerTop - 1f),
                            size = Size(bodyWidth - wallInset * 2, unitHeight + 2f)
                        )

                        if (u == units.lastIndex && !(isTargetPouring && (pourState?.progress ?: 0f) > 0f)) {
                            val waveY = layerTop + sin(wavePhase) * 1.5f
                            drawOval(
                                color = units[u].highlightColor.copy(alpha = 0.65f),
                                topLeft = Offset(bodyLeft + wallInset + 2f, waveY - 3f),
                                size = Size(bodyWidth - wallInset * 2 - 4f, 6f)
                            )
                        }

                        if (colorblindMode) {
                            val layout = textMeasurer.measure(
                                text = units[u].symbol,
                                style = TextStyle(
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            drawText(
                                textLayoutResult = layout,
                                topLeft = Offset(
                                    x = (bodyLeft + bodyRight) / 2f - layout.size.width / 2f,
                                    y = (layerTop + layerBottom) / 2f - layout.size.height / 2f
                                )
                            )
                        }
                    }

                    if (isTargetPouring && pourState != null && pourState.progress > 0f) {
                        val incomingHeight = pourState.amount * pourState.progress * unitHeight
                        val baseBottom = innerBottom - units.size * unitHeight
                        val incomingTop = baseBottom - incomingHeight
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    pourState.color.shadowColor,
                                    pourState.color.primaryColor,
                                    pourState.color.highlightColor.copy(alpha = 0.9f),
                                    pourState.color.primaryColor
                                ),
                                startX = bodyLeft,
                                endX = bodyRight
                            ),
                            topLeft = Offset(bodyLeft + wallInset, incomingTop),
                            size = Size(bodyWidth - wallInset * 2, incomingHeight + 2f)
                        )
                        drawOval(
                            color = pourState.color.highlightColor.copy(alpha = 0.8f),
                            topLeft = Offset(bodyLeft + wallInset + 2f, incomingTop - 3f),
                            size = Size(bodyWidth - wallInset * 2 - 4f, 6f)
                        )
                    }
                }
            }

            // Glossy vertical glass reflection streak on left side (signature screenshot look)
            val streakWidth = (bodyWidth * 0.14f).coerceAtLeast(5f)
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.48f),
                        Color.White.copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.34f)
                    )
                ),
                topLeft = Offset(bodyLeft + bodyWidth * 0.14f, bodyTop + rimHeight * 0.7f),
                size = Size(streakWidth, bodyBottom - bodyTop - bottomRadius * 0.65f),
                cornerRadius = CornerRadius(streakWidth / 2f, streakWidth / 2f)
            )

            // Secondary thin specular edge on right
            drawLine(
                color = Color.White.copy(alpha = 0.22f),
                start = Offset(bodyRight - bodyWidth * 0.12f, bodyTop + rimHeight),
                end = Offset(bodyRight - bodyWidth * 0.12f, bodyBottom - bottomRadius * 0.8f),
                strokeWidth = 2f,
                cap = StrokeCap.Round
            )

            // Crisp glass tube border
            drawPath(
                path = tubeBodyPath,
                color = when {
                    isHintSource -> GoldStar
                    isHintTarget -> Color(0xFF42D6F5)
                    isSelected -> Color.White
                    else -> tubeStyle.glassStroke
                },
                style = Stroke(width = if (isSelected || isHintSource || isHintTarget) 3.4f else 2.5f)
            )

            // Top flared glass rim lip (matches screenshot's bright cyan/icy tube mouth)
            val rimRect = RoundRect(
                rect = Rect(0f, 0f, w, rimHeight),
                cornerRadius = CornerRadius(rimHeight / 2f, rimHeight / 2f)
            )
            val rimPath = Path().apply { addRoundRect(rimRect) }
            drawPath(
                path = rimPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        tubeStyle.rimHighlight,
                        tubeStyle.rimColor,
                        tubeStyle.rimColor.copy(alpha = 0.75f)
                    )
                )
            )
            drawPath(
                path = rimPath,
                color = Color.White.copy(alpha = 0.75f),
                style = Stroke(width = 1.6f)
            )

            // Completion crown/star sparkle badge at top of solved tube
            if (tube.isCompleted) {
                val badgeCenter = Offset(w / 2f, bodyTop + rimHeight * 1.15f)
                drawCircle(
                    color = GoldStar,
                    radius = 7f,
                    center = badgeCenter
                )
                drawCircle(
                    color = Color.White,
                    radius = 3f,
                    center = badgeCenter
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLiquidLayer(
    color: WaterColor,
    index: Int,
    totalFilled: Float,
    innerBottom: Float,
    unitHeight: Float,
    left: Float,
    right: Float,
    wavePhase: Float,
    isTopLayer: Boolean,
    colorblindMode: Boolean,
    textMeasurer: androidx.compose.ui.text.TextMeasurer
) {
    val layerBottom = innerBottom - index * unitHeight
    val layerTop = layerBottom - unitHeight
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                color.shadowColor,
                color.primaryColor,
                color.highlightColor.copy(alpha = 0.88f),
                color.primaryColor
            ),
            startX = left,
            endX = right
        ),
        topLeft = Offset(left, layerTop - 1f),
        size = Size(right - left, unitHeight + 2f)
    )
    if (isTopLayer && totalFilled > 0f) {
        val waveY = layerTop + sin(wavePhase) * 1.5f
        drawOval(
            color = color.highlightColor.copy(alpha = 0.65f),
            topLeft = Offset(left + 2f, waveY - 3f),
            size = Size((right - left - 4f).coerceAtLeast(1f), 6f)
        )
    }
    if (colorblindMode) {
        val layout = textMeasurer.measure(
            text = color.symbol,
            style = TextStyle(
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        )
        drawText(
            textLayoutResult = layout,
            topLeft = Offset(
                x = (left + right) / 2f - layout.size.width / 2f,
                y = (layerTop + layerBottom) / 2f - layout.size.height / 2f
            )
        )
    }
}
