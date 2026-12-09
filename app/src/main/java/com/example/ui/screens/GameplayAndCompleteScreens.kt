package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProgress
import com.example.game.WaterSortEngine
import com.example.ui.GameViewModel
import com.example.ui.GameplayUiState
import com.example.ui.components.CoinPill
import com.example.ui.components.ConfettiCelebrationOverlay
import com.example.ui.components.DarkTexturedBackground
import com.example.ui.components.GlassTubeView
import com.example.ui.components.MovesStarMeter
import com.example.ui.components.PouringStreamOverlay
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoinAmber
import com.example.ui.theme.DeepCharcoal
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldStar
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GameplayScreen(
    levelNumber: Int,
    state: GameplayUiState,
    progress: PlayerProgress,
    onLoadLevel: (Int) -> Unit,
    onTubeTap: (Int) -> Unit,
    onUndo: () -> Unit,
    onRestart: () -> Unit,
    onHint: () -> Unit,
    onPauseChange: (Boolean) -> Unit,
    onToggleSound: () -> Unit,
    onNextLevel: (Int) -> Unit,
    onDoubleCoinsAd: (Activity?) -> Unit,
    onOpenLevels: () -> Unit,
    onOpenShop: () -> Unit,
    onHome: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val tubeCenters = remember { mutableStateMapOf<Int, Offset>() }

    LaunchedEffect(levelNumber) {
        if (state.levelNumber != levelNumber || state.tubes.isEmpty()) {
            onLoadLevel(levelNumber)
        }
    }

    DarkTexturedBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Bar (Classic Level label + Pause / Home / Sound / Coins)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SmallRoundAction(
                            icon = Icons.Filled.Home,
                            contentDescription = "Home",
                            testTag = "gameplay_home_button",
                            onClick = onHome
                        )
                        Column {
                            Text(
                                text = "CLASSIC ${state.levelNumber}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 15.sp,
                                    letterSpacing = 0.6.sp
                                ),
                                color = Color(0xFFB7C0CE),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = state.difficulty.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = state.difficulty.accentColor
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CoinPill(
                            coins = progress.coins,
                            showAddIcon = true,
                            onClick = onOpenShop
                        )
                        SmallRoundAction(
                            icon = if (progress.soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = "Toggle Sound",
                            tint = if (progress.soundEnabled) NeonCyan else TextSecondary,
                            testTag = "gameplay_sound_button",
                            onClick = onToggleSound
                        )
                        SmallRoundAction(
                            icon = Icons.Filled.Pause,
                            contentDescription = "Pause",
                            testTag = "gameplay_pause_button",
                            onClick = { onPauseChange(true) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Centered Moves + Progress Bar + 3 Stars (matches screenshot layout!)
                val predictedStars = WaterSortEngine.calculateStars(state.moves, state.parMoves)
                val progressFrac = if (state.tubes.isNotEmpty()) {
                    WaterSortEngine.starProgressFraction(state.tubes, state.moves, state.parMoves)
                } else 0.25f

                MovesStarMeter(
                    moves = state.moves,
                    predictedStars = predictedStars,
                    progressFraction = progressFrac
                )

                // Optional Hint / Deadlock banner
                if (state.statusBanner != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CharcoalElevated.copy(alpha = 0.95f),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = state.statusBanner,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Tubes Stage
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(color = NeonCyan)
                    } else {
                        val count = state.tubes.size
                        val rowsList: List<List<Int>> = when {
                            count <= 5 -> listOf((0 until count).toList())
                            count <= 10 -> {
                                val firstRowCount = (count + 1) / 2
                                listOf(
                                    (0 until firstRowCount).toList(),
                                    (firstRowCount until count).toList()
                                )
                            }
                            else -> {
                                val r1 = (count + 2) / 3
                                val r2 = (count - r1 + 1) / 2
                                listOf(
                                    (0 until r1).toList(),
                                    (r1 until (r1 + r2)).toList(),
                                    ((r1 + r2) until count).toList()
                                )
                            }
                        }

                        val maxPerRow = rowsList.maxOfOrNull { it.size } ?: 4
                        val rowCount = rowsList.size
                        val availW = maxWidth
                        val availH = maxHeight

                        val hGap = if (maxPerRow >= 5) 10.dp else 16.dp
                        val vGap = if (rowCount >= 3) 14.dp else 24.dp
                        val maxTubeWidthFromW = (availW - hGap * (maxPerRow + 1)) / maxPerRow
                        val maxTubeHeightFromH = (availH - vGap * (rowCount + 1)) / rowCount
                        val tubeHeight = minOf(maxTubeHeightFromH, 190.dp).coerceAtLeast(108.dp)
                        val tubeWidth = minOf(maxTubeWidthFromW, tubeHeight * 0.36f, 66.dp).coerceAtLeast(42.dp)

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(vGap, Alignment.CenterVertically),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            rowsList.forEach { rowIndices ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(hGap),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    rowIndices.forEach { idx ->
                                        val tube = state.tubes[idx]
                                        GlassTubeView(
                                            index = idx,
                                            tube = tube,
                                            tubeWidth = tubeWidth,
                                            tubeHeight = tubeHeight,
                                            tubeStyle = progress.selectedTubeStyle,
                                            isSelected = state.selectedTubeIndex == idx,
                                            isHintSource = state.hintMove?.fromIndex == idx,
                                            isHintTarget = state.hintMove?.toIndex == idx,
                                            invalidShakeTrigger = if (state.shakeTubeIndex == idx) state.shakeTrigger else 0,
                                            colorblindMode = progress.colorblindMode,
                                            pourState = state.pourAnimation,
                                            onClick = { onTubeTap(idx) },
                                            modifier = Modifier.onGloballyPositioned { coords ->
                                                val pos = coords.positionInRoot()
                                                tubeCenters[idx] = Offset(
                                                    x = pos.x + coords.size.width / 2f,
                                                    y = pos.y + coords.size.height / 2f
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Action Bar: Undo, Hint, Restart
                Row(
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GameActionDockButton(
                        icon = Icons.AutoMirrored.Filled.Undo,
                        label = "Undo",
                        badge = if (state.undoStack.isNotEmpty()) "${state.undoStack.size}" else null,
                        enabled = state.undoStack.isNotEmpty() && state.pourAnimation == null,
                        accent = NeonCyan,
                        testTag = "undo_button",
                        onClick = onUndo
                    )

                    GameActionDockButton(
                        icon = Icons.Filled.Lightbulb,
                        label = "Hint",
                        badge = "${GameViewModel.HINT_COST_COINS}",
                        enabled = !state.isSolved && state.pourAnimation == null,
                        accent = CoinAmber,
                        testTag = "hint_button",
                        onClick = onHint
                    )

                    GameActionDockButton(
                        icon = Icons.Filled.Refresh,
                        label = "Restart",
                        badge = null,
                        enabled = state.pourAnimation == null,
                        accent = Color(0xFFF472B6),
                        testTag = "restart_button",
                        onClick = onRestart
                    )
                }
            }

            // Live Liquid Pouring Stream Overlay
            PouringStreamOverlay(
                pourState = state.pourAnimation,
                tubeCenters = tubeCenters
            )

            // Pause Modal Overlay
            AnimatedVisibility(
                visible = state.isPaused && !state.isSolved,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                PauseOverlay(
                    levelNumber = state.levelNumber,
                    soundEnabled = progress.soundEnabled,
                    onResume = { onPauseChange(false) },
                    onRestart = {
                        onPauseChange(false)
                        onRestart()
                    },
                    onToggleSound = onToggleSound,
                    onOpenLevels = {
                        onPauseChange(false)
                        onOpenLevels()
                    },
                    onHome = {
                        onPauseChange(false)
                        onHome()
                    }
                )
            }

            // Level Complete Screen Overlay
            AnimatedVisibility(
                visible = state.isSolved,
                enter = fadeIn() + scaleIn(initialScale = 0.92f),
                exit = fadeOut()
            ) {
                LevelCompleteScreen(
                    levelNumber = state.levelNumber,
                    moves = state.moves,
                    stars = state.winStars,
                    coinsEarned = state.winCoinsEarned,
                    rewardDoubled = state.winRewardDoubled,
                    onWatchAdDouble = { onDoubleCoinsAd(activity) },
                    onNextLevel = {
                        val next = (state.levelNumber + 1).coerceAtMost(WaterSortEngine.TOTAL_LEVELS)
                        onNextLevel(next)
                    },
                    onReplay = onRestart,
                    onHome = onHome
                )
            }
        }
    }
}

@Composable
private fun SmallRoundAction(
    icon: ImageVector,
    contentDescription: String,
    tint: Color = TextPrimary,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = CharcoalElevated,
        border = BorderStroke(1.dp, CharcoalBorder)
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(40.dp)
                .testTag(testTag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun GameActionDockButton(
    icon: ImageVector,
    label: String,
    badge: String?,
    enabled: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val alpha = if (enabled) 1f else 0.42f
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(testTag)
    ) {
        Box {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = CircleShape,
                color = CharcoalElevated,
                border = BorderStroke(1.4.dp, accent.copy(alpha = 0.55f * alpha))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accent.copy(alpha = alpha),
                        modifier = Modifier.size(25.dp)
                    )
                }
            }
            if (badge != null) {
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd),
                    shape = RoundedCornerShape(50),
                    color = accent
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = DeepCharcoal,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
            color = TextPrimary.copy(alpha = alpha)
        )
    }
}

@Composable
private fun PauseOverlay(
    levelNumber: Int,
    soundEnabled: Boolean,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenLevels: () -> Unit,
    onHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f))
            .clickable(enabled = false, onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 340.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = CharcoalSurface,
            border = BorderStroke(1.5.dp, CharcoalBorder)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "PAUSED",
                    style = MaterialTheme.typography.displayMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Classic $levelNumber",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onResume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("pause_resume_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepCharcoal)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Resume", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CharcoalBorder)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, tint = TextPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("Restart Level", color = TextPrimary)
                }

                OutlinedButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CharcoalBorder)
                ) {
                    Icon(
                        if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                        contentDescription = null,
                        tint = NeonCyan
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (soundEnabled) "Sound: ON" else "Sound: OFF",
                        color = TextPrimary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onOpenLevels) {
                        Text("Levels", color = TextSecondary)
                    }
                    TextButton(onClick = onHome) {
                        Text("Main Menu", color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
fun LevelCompleteScreen(
    levelNumber: Int,
    moves: Int,
    stars: Int,
    coinsEarned: Int,
    rewardDoubled: Boolean,
    onWatchAdDouble: () -> Unit,
    onNextLevel: () -> Unit,
    onReplay: () -> Unit,
    onHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.84f))
            .clickable(enabled = false, onClick = {})
            .testTag("level_complete_screen"),
        contentAlignment = Alignment.Center
    ) {
        ConfettiCelebrationOverlay()

        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = CharcoalSurface,
            border = BorderStroke(1.8.dp, GoldStar.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "LEVEL COMPLETE!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = GoldStar,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Classic $levelNumber",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(18.dp))

                // 3-Star Showcase
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 1..3) {
                        val lit = i <= stars
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Star $i",
                            tint = if (lit) GoldStar else Color(0xFF3E4554),
                            modifier = Modifier.size(if (i == 2) 52.dp else 42.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Stats & Coins Summary
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = CharcoalElevated
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("MOVES", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                "$moves",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("REWARD", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.MonetizationOn,
                                    contentDescription = null,
                                    tint = CoinAmber,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    "+$coinsEarned",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CoinAmber
                                )
                            }
                        }
                    }
                }

                if (!rewardDoubled) {
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = onWatchAdDouble,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("double_coins_ad_button"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.2.dp, CoinAmber)
                    ) {
                        Icon(
                            Icons.Filled.VideoLibrary,
                            contentDescription = null,
                            tint = CoinAmber,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Watch Ad for 2x Coins",
                            color = CoinAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onNextLevel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("next_level_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldSuccess,
                        contentColor = DeepCharcoal
                    )
                ) {
                    Text(
                        text = "NEXT LEVEL",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Filled.SkipNext, contentDescription = null)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    TextButton(
                        onClick = onReplay,
                        modifier = Modifier.testTag("complete_replay_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Replay", color = TextSecondary)
                    }
                    TextButton(
                        onClick = onHome,
                        modifier = Modifier.testTag("complete_home_button")
                    ) {
                        Icon(Icons.Filled.Home, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Home", color = TextSecondary)
                    }
                }
            }
        }
    }
}
