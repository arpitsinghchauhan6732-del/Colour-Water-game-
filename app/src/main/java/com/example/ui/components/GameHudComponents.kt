package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.WaterColor
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CoinAmber
import com.example.ui.theme.GoldStar
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun CoinPill(
    coins: Int,
    onClick: (() -> Unit)? = null,
    showAddIcon: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(50))
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
            .testTag("coin_pill"),
        shape = RoundedCornerShape(50),
        color = CharcoalElevated.copy(alpha = 0.92f),
        border = BorderStroke(1.2.dp, CoinAmber.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MonetizationOn,
                contentDescription = "Coins",
                tint = CoinAmber,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = coins.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            if (showAddIcon) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(CoinAmber),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "Get more coins",
                        tint = Color.Black,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MovesStarMeter(
    moves: Int,
    predictedStars: Int,
    progressFraction: Float,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction.coerceIn(0.08f, 1f),
        animationSpec = tween(350),
        label = "star_meter_progress"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "MOVES: $moves",
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 15.sp),
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(5.dp))
        // Sleek rounded progress bar matching the reference screenshot
        Box(
            modifier = Modifier
                .width(134.dp)
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.85f))
                .padding(1.5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFF59E0B), GoldStar)
                        )
                    )
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (starIndex in 1..3) {
                val lit = starIndex <= predictedStars
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Star $starIndex",
                    tint = if (lit) GoldStar else Color(0xFFD6DCE5),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun PouringStreamOverlay(
    pourState: PourAnimationState?,
    tubeCenters: Map<Int, Offset>,
    modifier: Modifier = Modifier
) {
    if (pourState == null) return
    val fromCenter = tubeCenters[pourState.fromIndex] ?: return
    val toCenter = tubeCenters[pourState.toIndex] ?: return

    Canvas(modifier = modifier.fillMaxSize()) {
        val dir = if (toCenter.x >= fromCenter.x) 1f else -1f
        val start = Offset(fromCenter.x + dir * 24f, fromCenter.y - 78f)
        val end = Offset(toCenter.x, toCenter.y - 30f)
        val control = Offset((start.x + end.x) / 2f, minOf(start.y, end.y) - 45f)

        val streamPath = Path().apply {
            moveTo(start.x, start.y)
            quadraticTo(control.x, control.y, end.x, end.y)
        }

        drawPath(
            path = streamPath,
            color = pourState.color.primaryColor.copy(alpha = 0.92f),
            style = Stroke(width = 13f, cap = StrokeCap.Round)
        )
        drawPath(
            path = streamPath,
            color = pourState.color.highlightColor.copy(alpha = 0.75f),
            style = Stroke(width = 4.5f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun ConfettiCelebrationOverlay(modifier: Modifier = Modifier) {
    val particles = remember {
        val rng = Random(42)
        val colors = WaterColor.entries.take(8).map { it.primaryColor }
        List(44) {
            ConfettiParticle(
                xFraction = rng.nextFloat(),
                startY = -rng.nextFloat() * 0.4f,
                speed = 0.55f + rng.nextFloat() * 0.75f,
                size = 8f + rng.nextFloat() * 9f,
                sway = 14f + rng.nextFloat() * 24f,
                phase = rng.nextFloat() * 6.28f,
                color = colors[it % colors.size]
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing)
        ),
        label = "confetti_fall"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        for (p in particles) {
            val yFrac = (p.startY + progress * p.speed * 1.6f) % 1.2f
            val x = p.xFraction * size.width + sin(progress * 8f + p.phase) * p.sway
            val y = yFrac * size.height
            val w = p.size * (0.6f + 0.4f * cos(progress * 10f + p.phase))
            drawRect(
                color = p.color.copy(alpha = 0.9f),
                topLeft = Offset(x, y),
                size = Size(w.coerceAtLeast(4f), p.size * 0.65f)
            )
        }
    }
}

private data class ConfettiParticle(
    val xFraction: Float,
    val startY: Float,
    val speed: Float,
    val size: Float,
    val sway: Float,
    val phase: Float,
    val color: Color
)
