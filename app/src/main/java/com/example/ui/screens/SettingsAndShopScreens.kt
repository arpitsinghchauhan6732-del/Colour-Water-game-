package com.example.ui.screens

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ads.AdLoadState
import com.example.data.PlayerProgress
import com.example.game.Tube
import com.example.game.TubeStyle
import com.example.game.WaterColor
import com.example.ui.GameViewModel
import com.example.ui.components.CoinPill
import com.example.ui.components.DarkTexturedBackground
import com.example.ui.components.GlassTubeView
import com.example.ui.theme.CharcoalBorder
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoinAmber
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.DeepCharcoal
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    progress: PlayerProgress,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleColorblind: () -> Unit,
    onResetProgress: () -> Unit
) {
    var showResetConfirm by remember { mutableStateOf(false) }

    DarkTexturedBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = CharcoalElevated,
                    border = BorderStroke(1.dp, CharcoalBorder)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                }
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            }

            SettingsToggleRow(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                title = "Sound Effects",
                subtitle = "Water pour, chimes, and win fanfare",
                checked = progress.soundEnabled,
                testTag = "settings_sound_switch",
                onCheckedChange = { onToggleSound() }
            )

            SettingsToggleRow(
                icon = Icons.Filled.Vibration,
                title = "Haptic Feedback",
                subtitle = "Gentle vibration when selecting or pouring",
                checked = progress.hapticsEnabled,
                testTag = "settings_haptics_switch",
                onCheckedChange = { onToggleHaptics() }
            )

            SettingsToggleRow(
                icon = Icons.Filled.Visibility,
                title = "Colorblind Symbols",
                subtitle = "Display distinct geometric markers on liquids",
                checked = progress.colorblindMode,
                testTag = "settings_colorblind_switch",
                onCheckedChange = { onToggleColorblind() }
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, CharcoalBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "AdMob & Local Storage",
                        style = MaterialTheme.typography.titleMedium,
                        color = NeonCyan
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Progress, coins, stars, and mid-level states are stored locally on your device. Rewarded ads use Google AdMob's official test ad unit.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, CoralAlert.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteForever,
                            contentDescription = null,
                            tint = CoralAlert
                        )
                        Column {
                            Text("Reset Progress", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Clear unlocked levels, stars, and coins", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                    TextButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.testTag("reset_progress_button")
                    ) {
                        Text("Reset", color = CoralAlert, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = CharcoalSurface,
            title = { Text("Reset All Progress?", color = TextPrimary) },
            text = {
                Text(
                    "This will reset your unlocked levels back to Classic 1 and clear earned stars and coins.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralAlert, contentColor = Color.White)
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CharcoalSurface,
        border = BorderStroke(1.dp, CharcoalBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = NeonCyan)
                Column {
                    Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = DeepCharcoal,
                    checkedTrackColor = NeonCyan
                )
            )
        }
    }
}

@Composable
fun ShopScreen(
    progress: PlayerProgress,
    adState: AdLoadState,
    currentEpochDay: Long,
    onBack: () -> Unit,
    onWatchRewardedAd: (Activity?) -> Unit,
    onClaimDailyReward: () -> Unit,
    onSelectOrBuyStyle: (TubeStyle) -> Unit
) {
    val activity = LocalContext.current as? Activity
    val dailyAvailable = progress.isDailyRewardClaimable(currentEpochDay)

    DarkTexturedBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CharcoalElevated,
                        border = BorderStroke(1.dp, CharcoalBorder)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("shop_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }
                    }
                    Text(
                        text = "Coins & Shop",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                }
                CoinPill(coins = progress.coins)
            }

            // Google AdMob Test Rewarded Ad Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.5.dp, CoinAmber.copy(alpha = 0.65f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VideoLibrary,
                            contentDescription = null,
                            tint = CoinAmber,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Free +${GameViewModel.AD_REWARD_COINS} Coins",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "Watch a Google AdMob test rewarded video",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onWatchRewardedAd(activity) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("shop_watch_ad_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoinAmber,
                            contentColor = Color.Black
                        )
                    ) {
                        Text(
                            text = when (adState) {
                                AdLoadState.READY -> "Watch Test Ad (+${GameViewModel.AD_REWARD_COINS} Coins)"
                                AdLoadState.LOADING -> "Loading Test Ad..."
                                else -> "Load & Watch Test Ad"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Daily Reward Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = CharcoalSurface,
                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CardGiftcard,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(26.dp)
                        )
                        Column {
                            Text("Daily Bonus", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                if (dailyAvailable) "Ready to claim today!" else "Claimed for today",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                    Button(
                        onClick = onClaimDailyReward,
                        enabled = dailyAvailable,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldSuccess,
                            contentColor = DeepCharcoal
                        )
                    ) {
                        Text(if (dailyAvailable) "Claim" else "Claimed", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Glass Tube Styles Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Icon(Icons.Filled.Palette, contentDescription = null, tint = NeonCyan)
                Text(
                    text = "Glass Tube Themes",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
            }

            TubeStyle.entries.forEach { style ->
                val owned = style.id in progress.unlockedTubeStyles
                val equipped = progress.selectedTubeStyle == style

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = CharcoalSurface,
                    border = BorderStroke(
                        width = if (equipped) 2.dp else 1.dp,
                        color = if (equipped) style.rimColor else CharcoalBorder
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        GlassTubeView(
                            index = 0,
                            tube = Tube(listOf(WaterColor.CYAN, WaterColor.PINK, WaterColor.YELLOW, WaterColor.GREEN)),
                            tubeWidth = 38.dp,
                            tubeHeight = 90.dp,
                            tubeStyle = style,
                            isSelected = false,
                            isHintSource = false,
                            isHintTarget = false,
                            invalidShakeTrigger = 0,
                            colorblindMode = false,
                            pourState = null,
                            onClick = {}
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(style.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(style.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                        when {
                            equipped -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                                    Text("Active", style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
                                }
                            }
                            owned -> {
                                Button(
                                    onClick = { onSelectOrBuyStyle(style) },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = DeepCharcoal)
                                ) {
                                    Text("Equip", fontWeight = FontWeight.Bold)
                                }
                            }
                            else -> {
                                Button(
                                    onClick = { onSelectOrBuyStyle(style) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CoinAmber, contentColor = Color.Black)
                                ) {
                                    Icon(Icons.Filled.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${style.costCoins}", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
