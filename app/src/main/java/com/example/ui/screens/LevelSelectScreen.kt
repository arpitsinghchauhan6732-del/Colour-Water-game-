package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProgress
import com.example.game.DifficultyTier
import com.example.ui.GameViewModel
import com.example.ui.components.CoinPill
import com.example.ui.components.DarkTexturedBackground
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoinAmber
import com.example.ui.theme.DeepCharcoal
import com.example.ui.theme.GoldStar
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun LevelSelectScreen(
    progress: PlayerProgress,
    onBack: () -> Unit,
    onSelectLevel: (Int) -> Unit,
    onUnlockLevelWithCoins: (Int, () -> Unit) -> Unit,
    onOpenShop: () -> Unit
) {
    var selectedTier by remember { mutableStateOf(DifficultyTier.forLevel(progress.unlockedLevel)) }
    val levelsInTier = remember(selectedTier) {
        (selectedTier.startLevel..selectedTier.endLevel).toList()
    }
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    var pendingUnlockLevel by remember { mutableStateOf<Int?>(null) }

    DarkTexturedBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CharcoalElevated,
                        border = BorderStroke(1.dp, CharcoalBorder)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("level_select_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Classic Levels",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "1,050 Puzzles • ${progress.totalStars} Stars",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                CoinPill(coins = progress.coins, showAddIcon = true, onClick = onOpenShop)
            }

            // Difficulty Tier Filter Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DifficultyTier.entries.forEach { tier ->
                    val selected = tier == selectedTier
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedTier = tier
                            scope.launch { gridState.scrollToItem(0) }
                        },
                        label = {
                            Text(
                                text = "${tier.label} (${tier.startLevel}–${tier.endLevel})",
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = tier.accentColor.copy(alpha = 0.22f),
                            selectedLabelColor = tier.accentColor,
                            containerColor = CharcoalSurface,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = CharcoalBorder,
                            selectedBorderColor = tier.accentColor
                        )
                    )
                }
            }

            // Quick-Jump Milestone Chips (includes Classic 53 and Classic 242!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Jump:",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                val milestones = listOf(1, 53, 151, 242, 401, 751, 1000)
                milestones.forEach { milestone ->
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                val targetTier = DifficultyTier.forLevel(milestone)
                                selectedTier = targetTier
                                scope.launch {
                                    val idx = (milestone - targetTier.startLevel).coerceAtLeast(0)
                                    gridState.scrollToItem(idx)
                                }
                            }
                            .testTag("milestone_$milestone"),
                        shape = RoundedCornerShape(50),
                        color = CharcoalElevated,
                        border = BorderStroke(1.dp, CharcoalBorder)
                    ) {
                        Text(
                            text = "Classic $milestone",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Level Grid
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Adaptive(minSize = 78.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(levelsInTier, key = { it }) { level ->
                    val unlocked = progress.isLevelUnlocked(level)
                    val stars = progress.levelStars[level] ?: 0
                    val isCurrent = level == progress.unlockedLevel

                    LevelGridCard(
                        level = level,
                        unlocked = unlocked,
                        stars = stars,
                        isCurrent = isCurrent,
                        accent = selectedTier.accentColor,
                        onClick = {
                            if (unlocked) {
                                onSelectLevel(level)
                            } else {
                                pendingUnlockLevel = level
                            }
                        }
                    )
                }
            }
        }
    }

    pendingUnlockLevel?.let { levelToUnlock ->
        AlertDialog(
            onDismissRequest = { pendingUnlockLevel = null },
            containerColor = CharcoalSurface,
            title = {
                Text(
                    text = "Classic $levelToUnlock Locked",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "Complete earlier levels to unlock Classic $levelToUnlock for free, or unlock it right now for ${GameViewModel.UNLOCK_LEVEL_COST_COINS} coins!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUnlockLevelWithCoins(levelToUnlock) {
                            pendingUnlockLevel = null
                            onSelectLevel(levelToUnlock)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CoinAmber,
                        contentColor = Color.Black
                    )
                ) {
                    Text("Unlock (${GameViewModel.UNLOCK_LEVEL_COST_COINS} Coins)")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingUnlockLevel = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun LevelGridCard(
    level: Int,
    unlocked: Boolean,
    stars: Int,
    isCurrent: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .aspectRatio(0.95f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("level_card_$level"),
        shape = RoundedCornerShape(16.dp),
        color = when {
            isCurrent -> accent.copy(alpha = 0.22f)
            unlocked -> CharcoalSurface
            else -> CharcoalSurface.copy(alpha = 0.55f)
        },
        border = BorderStroke(
            width = if (isCurrent) 2.dp else 1.dp,
            color = when {
                isCurrent -> accent
                unlocked && stars > 0 -> GoldStar.copy(alpha = 0.45f)
                unlocked -> CharcoalBorder
                else -> CharcoalBorder.copy(alpha = 0.5f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!unlocked) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Locked",
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$level",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextMuted
                )
            } else {
                Text(
                    text = "CLASSIC",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    color = if (isCurrent) accent else TextSecondary
                )
                Text(
                    text = "$level",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (s in 1..3) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (s <= stars) GoldStar else Color(0xFF3E4554),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}
