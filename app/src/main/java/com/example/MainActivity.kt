package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.GameViewModel
import com.example.ui.screens.GameplayScreen
import com.example.ui.screens.LevelSelectScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.ColorWaterSortTheme

object Routes {
    const val SPLASH = "splash"
    const val MAIN_MENU = "main_menu"
    const val LEVEL_SELECT = "level_select"
    const val GAMEPLAY = "gameplay/{level}"
    const val SETTINGS = "settings"
    const val SHOP = "shop"

    fun gameplay(level: Int): String = "gameplay/$level"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            ColorWaterSortTheme {
                ColorWaterSortApp()
            }
        }
    }
}

@Composable
fun ColorWaterSortApp(viewModel: GameViewModel = viewModel()) {
    val navController = rememberNavController()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val gameplayState by viewModel.gameplayState.collectAsStateWithLifecycle()
    val adState by viewModel.adState.collectAsStateWithLifecycle()
    val globalMessage by viewModel.globalMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(globalMessage) {
        val msg = globalMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearGlobalMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(Routes.MAIN_MENU) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.MAIN_MENU) {
                MainMenuScreen(
                    progress = progress,
                    currentEpochDay = viewModel.currentEpochDay(),
                    onPlayLevel = { level ->
                        viewModel.loadLevel(level)
                        navController.navigate(Routes.gameplay(level))
                    },
                    onOpenLevels = { navController.navigate(Routes.LEVEL_SELECT) },
                    onOpenShop = { navController.navigate(Routes.SHOP) },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onToggleSound = { viewModel.toggleSound() },
                    onClaimDailyReward = { viewModel.claimDailyReward {} }
                )
            }

            composable(Routes.LEVEL_SELECT) {
                LevelSelectScreen(
                    progress = progress,
                    onBack = { navController.popBackStack() },
                    onSelectLevel = { level ->
                        viewModel.loadLevel(level, forceRestart = false)
                        navController.navigate(Routes.gameplay(level))
                    },
                    onUnlockLevelWithCoins = { level, onDone ->
                        viewModel.unlockLevelWithCoins(level, onDone)
                    },
                    onOpenShop = { navController.navigate(Routes.SHOP) }
                )
            }

            composable(
                route = Routes.GAMEPLAY,
                arguments = listOf(navArgument("level") { type = NavType.IntType })
            ) { backStackEntry ->
                val levelArg = backStackEntry.arguments?.getInt("level") ?: 1
                GameplayScreen(
                    levelNumber = levelArg,
                    state = gameplayState,
                    progress = progress,
                    onLoadLevel = { lvl -> viewModel.loadLevel(lvl) },
                    onTubeTap = { idx -> viewModel.onTubeTapped(idx) },
                    onUndo = { viewModel.onUndo() },
                    onRestart = { viewModel.onRestart() },
                    onHint = {
                        viewModel.onHintRequested(
                            onNeedCoins = { navController.navigate(Routes.SHOP) }
                        )
                    },
                    onPauseChange = { paused -> viewModel.setPaused(paused) },
                    onToggleSound = { viewModel.toggleSound() },
                    onNextLevel = { nextLevel ->
                        viewModel.loadLevel(nextLevel, forceRestart = true)
                        navController.navigate(Routes.gameplay(nextLevel)) {
                            popUpTo(Routes.MAIN_MENU)
                        }
                    },
                    onDoubleCoinsAd = { activity -> viewModel.doubleWinRewardWithAd(activity) },
                    onOpenLevels = {
                        navController.navigate(Routes.LEVEL_SELECT)
                    },
                    onOpenShop = {
                        navController.navigate(Routes.SHOP)
                    },
                    onHome = {
                        navController.popBackStack(Routes.MAIN_MENU, inclusive = false)
                    }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    progress = progress,
                    onBack = { navController.popBackStack() },
                    onToggleSound = { viewModel.toggleSound() },
                    onToggleHaptics = { viewModel.toggleHaptics() },
                    onToggleColorblind = { viewModel.toggleColorblindMode() },
                    onResetProgress = { viewModel.resetProgress() }
                )
            }

            composable(Routes.SHOP) {
                ShopScreen(
                    progress = progress,
                    adState = adState,
                    currentEpochDay = viewModel.currentEpochDay(),
                    onBack = { navController.popBackStack() },
                    onWatchRewardedAd = { activity -> viewModel.watchRewardedAdForCoins(activity) },
                    onClaimDailyReward = { viewModel.claimDailyReward {} },
                    onSelectOrBuyStyle = { style -> viewModel.selectOrBuyTubeStyle(style) }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        )
    }
}
