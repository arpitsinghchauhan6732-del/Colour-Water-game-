package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameProgressRepository
import com.example.data.PlayerProgress
import com.example.game.Tube
import com.example.game.TubeStyle
import com.example.game.WaterColor
import com.example.ui.components.CoinPill
import com.example.ui.components.DarkTexturedBackground
import com.example.ui.components.GlassTubeView
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoinAmber
import com.example.ui.theme.DeepCharcoal
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldStar
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val alphaAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(0.86f) }

    LaunchedEffect(Unit) {
        alphaAnim.animateTo(1f, tween(500))
        scaleAnim.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
        delay(1000L)
        onFinished()
    }

    DarkTexturedBackground(
        modifier = Modifier
            .clickable { onFinished() }
            .testTag("splash_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .alpha(alphaAnim.value)
                .scale(scaleAnim.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                GlassTubeView(
                    index = 0,
                    tube = Tube(listOf(WaterColor.GREEN, WaterColor.YELLOW, WaterColor.PINK, WaterColor.CYAN)),
                    tubeWidth = 54.dp,
                    tubeHeight = 148.dp,
                    tubeStyle = TubeStyle.CRYSTAL_CLASSIC,
                    isSelected = false,
                    isHintSource = false,
                    isHintTarget = false,
                    invalidShakeTrigger = 0,
                    colorblindMode = false,
                    pourState = null,
                    onClick = {}
                )
                GlassTubeView(
                    index = 1,
                    tube = Tube(listOf(WaterColor.BLUE, WaterColor.BLUE, WaterColor.CYAN, WaterColor.CYAN)),
                    tubeWidth = 58.dp,
                    tubeHeight = 164.dp,
                    tubeStyle = TubeStyle.CRYSTAL_CLASSIC,
                    isSelected = true,
                    isHintSource = false,
                    isHintTarget = false,
                    invalidShakeTrigger = 0,
                    colorblindMode = false,
                    pourState = null,
                    onClick = {}
                )
                GlassTubeView(
                    index = 2,
                    tube = Tube(listOf(WaterColor.ORANGE, WaterColor.RED, WaterColor.PURPLE, WaterColor.YELLOW)),
                    tubeWidth = 54.dp,
                    tubeHeight = 148.dp,
                    tubeStyle = TubeStyle.CRYSTAL_CLASSIC,
                    isSelected = false,
                    isHintSource = false,
                    isHintTarget = false,
                    invalidShakeTrigger = 0,
                    colorblindMode = false,
                    pourState = null,
                    onClick = {}
                )
            }

            Spacer(modifier = Modifier.height(34.dp))

            Text(
                text = "COLOR WATER SORT",
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 31.sp),
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "1,050+ SOLVABLE PUZZLES",
                style = MaterialTheme.typography.labelLarge,
                color = NeonCyan
            )
        }
    }
}

@Composable
fun MainMenuScreen(
    progress: PlayerProgress,
    currentEpochDay: Long,
    onPlayLevel: (Int) -> Unit,
    onOpenLevels: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleSound: () -> Unit,
    onClaimDailyReward: () -> Unit
) {
    var showDailyDialog by remember { mutableStateOf(false) }
    val dailyAvailable = progress.isDailyRewardClaimable(currentEpochDay)

    val pulseTransition = rememberInfiniteTransition(label = "menu_pulse")
    val ctaScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(950), RepeatMode.Reverse),
        label = "play_pulse"
    )

    DarkTexturedBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Utility Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CoinPill(
                    coins = progress.coins,
                    showAddIcon = true,
                    onClick = onOpenShop
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CharcoalElevated,
                        border = BorderStroke(1.dp, CharcoalBorder)
                    ) {
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("menu_sound_button")
                        ) {
                            Icon(
                                imageVector = if (progress.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = if (progress.soundEnabled) "Sound On" else "Sound Off",
                                tint = if (progress.soundEnabled) NeonCyan else TextSecondary
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = CharcoalElevated,
                        border = BorderStroke(1.dp, CharcoalBorder)
                    ) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier.testTag("menu_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Settings",
                                tint = TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.55f))

            // Game Logo + Showcase Tubes
            Text(
                text = "COLOR\nWATER SORT",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 38.sp,
                    lineHeight = 40.sp
                ),
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = GoldStar,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${progress.totalStars} Stars  •  Unlocked Classic ${progress.unlockedLevel}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassTubeView(
                    index = 0,
                    tube = Tube(listOf(WaterColor.PINK, WaterColor.PINK, WaterColor.PINK, WaterColor.PINK)),
                    tubeWidth = 56.dp,
                    tubeHeight = 148.dp,
                    tubeStyle = progress.selectedTubeStyle,
                    isSelected = false,
                    isHintSource = false,
                    isHintTarget = false,
                    invalidShakeTrigger = 0,
                    colorblindMode = progress.colorblindMode,
                    pourState = null,
                    onClick = {}
                )
                GlassTubeView(
                    index = 1,
                    tube = Tube(listOf(WaterColor.CYAN, WaterColor.YELLOW, WaterColor.GREEN, WaterColor.CYAN)),
                    tubeWidth = 62.dp,
                    tubeHeight = 166.dp,
                    tubeStyle = progress.selectedTubeStyle,
                    isSelected = true,
                    isHintSource = false,
                    isHintTarget = false,
                    invalidShakeTrigger = 0,
                    colorblindMode = progress.colorblindMode,
                    pourState = null,
                    onClick = {}
                )
                GlassTubeView(
                    index = 2,
                    tube = Tube(listOf(WaterColor.BLUE, WaterColor.ORANGE, WaterColor.BLUE, WaterColor.ORANGE)),
                    tubeWidth = 56.dp,
                    tubeHeight = 148.dp,
                    tubeStyle = progress.selectedTubeStyle,
                    isSelected = false,
                    isHintSource = false,
                    isHintTarget = false,
                    invalidShakeTrigger = 0,
                    colorblindMode = progress.colorblindMode,
                    pourState = null,
                    onClick = {}
                )
            }

            Spacer(modifier = Modifier.weight(0.75f))

            // Primary Play CTA
            val targetLevel = progress.savedBoard?.levelNumber ?: progress.currentLevel.coerceAtLeast(1)
            Button(
                onClick = { onPlayLevel(targetLevel) },
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .height(62.dp)
                    .scale(ctaScale)
                    .testTag("play_button"),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan,
                    contentColor = DeepCharcoal
                )
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (progress.savedBoard != null) {
                        "RESUME CLASSIC $targetLevel"
                    } else {
                        "PLAY CLASSIC $targetLevel"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Secondary Row: Levels, Daily Reward, Shop
            Row(
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuTileButton(
                    icon = Icons.Filled.GridView,
                    label = "Levels",
                    badgeText = null,
                    accent = NeonCyan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("levels_button"),
                    onClick = onOpenLevels
                )
                MenuTileButton(
                    icon = Icons.Filled.CardGiftcard,
                    label = "Daily",
                    badgeText = if (dailyAvailable) "NEW" else null,
                    accent = EmeraldSuccess,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("daily_reward_button"),
                    onClick = { showDailyDialog = true }
                )
                MenuTileButton(
                    icon = Icons.Filled.ShoppingBag,
                    label = "Shop",
                    badgeText = null,
                    accent = CoinAmber,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("shop_button"),
                    onClick = onOpenShop
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (showDailyDialog) {
        DailyRewardDialog(
            progress = progress,
            dailyAvailable = dailyAvailable,
            onClaim = {
                onClaimDailyReward()
            },
            onDismiss = { showDailyDialog = false }
        )
    }
}

@Composable
private fun MenuTileButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    badgeText: String?,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(74.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.45f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
            }
            if (badgeText != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp),
                    shape = RoundedCornerShape(50),
                    color = NeonMagenta
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun DailyRewardDialog(
    progress: PlayerProgress,
    dailyAvailable: Boolean,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    val activeDay = if (dailyAvailable) {
        if (progress.lastDailyClaimEpochDay == -1L) 0 else (progress.dailyStreak + 1) % 7
    } else {
        progress.dailyStreak
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CharcoalSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = null,
                    tint = CoinAmber
                )
                Text(
                    text = "Daily Rewards",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (dailyAvailable) {
                        "Claim today's bonus coins! Keep your streak going for Day 7's 500-coin jackpot."
                    } else {
                        "Today's reward has been claimed! Return tomorrow for Day ${((activeDay + 1) % 7) + 1}."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GameProgressRepository.DAILY_REWARDS.forEachIndexed { idx, amount ->
                        val isToday = idx == activeDay
                        val claimed = !dailyAvailable && idx <= activeDay
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isToday && dailyAvailable -> CoinAmber.copy(alpha = 0.25f)
                                claimed -> EmeraldSuccess.copy(alpha = 0.18f)
                                else -> CharcoalElevated
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isToday && dailyAvailable -> CoinAmber
                                    claimed -> EmeraldSuccess
                                    else -> CharcoalBorder
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "D${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "$amount",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                    color = CoinAmber
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (dailyAvailable) {
                Button(
                    onClick = {
                        onClaim()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoinAmber,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier.testTag("claim_daily_confirm")
                ) {
                    Text("Claim +${GameProgressRepository.DAILY_REWARDS[activeDay]}")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = TextSecondary)
            }
        }
    )
}
