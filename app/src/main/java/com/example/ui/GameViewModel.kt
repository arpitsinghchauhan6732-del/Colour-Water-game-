package com.example.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ads.AdLoadState
import com.example.ads.AdMobManager
import com.example.audio.SoundEffectPlayer
import com.example.data.GameProgressRepository
import com.example.data.PlayerProgress
import com.example.data.SavedBoardState
import com.example.game.DifficultyTier
import com.example.game.MoveRecord
import com.example.game.Tube
import com.example.game.TubeStyle
import com.example.game.WaterSortEngine
import com.example.ui.components.PourAnimationState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class GameplayUiState(
    val levelNumber: Int = 1,
    val difficulty: DifficultyTier = DifficultyTier.EASY,
    val tubes: List<Tube> = emptyList(),
    val moves: Int = 0,
    val parMoves: Int = 12,
    val selectedTubeIndex: Int? = null,
    val hintMove: MoveRecord? = null,
    val pourAnimation: PourAnimationState? = null,
    val shakeTubeIndex: Int? = null,
    val shakeTrigger: Int = 0,
    val undoStack: List<MoveRecord> = emptyList(),
    val isLoading: Boolean = true,
    val isPaused: Boolean = false,
    val isSolved: Boolean = false,
    val winStars: Int = 3,
    val winCoinsEarned: Int = 0,
    val winRewardDoubled: Boolean = false,
    val noMovesRemaining: Boolean = false,
    val statusBanner: String? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameProgressRepository(application)
    private val soundPlayer = SoundEffectPlayer()
    val adMobManager = AdMobManager(application)

    val progress: StateFlow<PlayerProgress> = repository.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PlayerProgress()
    )

    val adState: StateFlow<AdLoadState> = adMobManager.adState

    private val _gameplayState = MutableStateFlow(GameplayUiState())
    val gameplayState: StateFlow<GameplayUiState> = _gameplayState.asStateFlow()

    private val _globalMessage = MutableStateFlow<String?>(null)
    val globalMessage: StateFlow<String?> = _globalMessage.asStateFlow()

    init {
        adMobManager.initialize()
    }

    fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L

    fun loadLevel(levelNumber: Int, forceRestart: Boolean = false) {
        viewModelScope.launch {
            _gameplayState.update { it.copy(isLoading = true, isPaused = false, isSolved = false, statusBanner = null) }
            val currentProgress = repository.progressFlow.first()
            val saved = currentProgress.savedBoard
            val generated = withContext(Dispatchers.Default) {
                WaterSortEngine.generateLevel(levelNumber)
            }

            if (!forceRestart && saved != null && saved.levelNumber == generated.levelNumber && saved.tubes.isNotEmpty()) {
                _gameplayState.value = GameplayUiState(
                    levelNumber = generated.levelNumber,
                    difficulty = generated.difficulty,
                    tubes = saved.tubes,
                    moves = saved.moves,
                    parMoves = generated.parMoves,
                    undoStack = saved.undoStack,
                    isLoading = false,
                    noMovesRemaining = !WaterSortEngine.hasAnyValidMove(saved.tubes)
                )
            } else {
                repository.setCurrentLevel(generated.levelNumber)
                _gameplayState.value = GameplayUiState(
                    levelNumber = generated.levelNumber,
                    difficulty = generated.difficulty,
                    tubes = generated.tubes,
                    moves = 0,
                    parMoves = generated.parMoves,
                    isLoading = false,
                    noMovesRemaining = false
                )
                repository.saveBoardState(
                    SavedBoardState(
                        levelNumber = generated.levelNumber,
                        moves = 0,
                        tubes = generated.tubes,
                        undoStack = emptyList()
                    )
                )
            }
        }
    }

    fun onTubeTapped(index: Int) {
        val state = _gameplayState.value
        if (state.isLoading || state.isPaused || state.isSolved || state.pourAnimation != null) return
        if (index !in state.tubes.indices) return

        val prefs = progress.value
        val selected = state.selectedTubeIndex

        if (selected == null) {
            if (state.tubes[index].isEmpty) {
                triggerShake(index)
                soundPlayer.playInvalid(prefs.soundEnabled)
                return
            }
            soundPlayer.playSelect(prefs.soundEnabled)
            vibrateLight(prefs.hapticsEnabled)
            _gameplayState.update { it.copy(selectedTubeIndex = index, statusBanner = null) }
            return
        }

        if (selected == index) {
            _gameplayState.update { it.copy(selectedTubeIndex = null) }
            return
        }

        val fromTube = state.tubes[selected]
        val toTube = state.tubes[index]
        val amount = WaterSortEngine.pourAmount(fromTube, toTube)

        if (amount <= 0) {
            soundPlayer.playInvalid(prefs.soundEnabled)
            vibrateLight(prefs.hapticsEnabled)
            triggerShake(index)
            _gameplayState.update { it.copy(selectedTubeIndex = null) }
            return
        }

        val pourColor = fromTube.topColor ?: return
        viewModelScope.launch {
            soundPlayer.playPour(prefs.soundEnabled)
            vibrateLight(prefs.hapticsEnabled)

            // Animate pouring smoothly across frames (~270ms)
            val steps = 14
            for (s in 1..steps) {
                val p = s.toFloat() / steps.toFloat()
                _gameplayState.update {
                    it.copy(
                        selectedTubeIndex = null,
                        hintMove = null,
                        pourAnimation = PourAnimationState(
                            fromIndex = selected,
                            toIndex = index,
                            color = pourColor,
                            amount = amount,
                            progress = p
                        )
                    )
                }
                delay(18L)
            }

            val result = WaterSortEngine.applyMove(state.tubes, selected, index)
            if (result != null) {
                val (updatedTubes, moveRecord) = result
                val nextMoves = state.moves + 1
                val nextUndo = state.undoStack + moveRecord
                val completedTarget = updatedTubes[index].isCompleted
                val solved = WaterSortEngine.isSolved(updatedTubes)
                val deadlocked = !solved && !WaterSortEngine.hasAnyValidMove(updatedTubes)

                if (completedTarget && !solved) {
                    soundPlayer.playTubeComplete(prefs.soundEnabled)
                }

                if (solved) {
                    val stars = WaterSortEngine.calculateStars(nextMoves, state.parMoves)
                    val baseCoins = 20 + stars * 10 + (state.difficulty.ordinal * 5)
                    soundPlayer.playWinFanfare(prefs.soundEnabled)
                    repository.recordLevelWin(
                        level = state.levelNumber,
                        stars = stars,
                        moves = nextMoves,
                        coinReward = baseCoins
                    )
                    _gameplayState.update {
                        it.copy(
                            tubes = updatedTubes,
                            moves = nextMoves,
                            undoStack = nextUndo,
                            pourAnimation = null,
                            isSolved = true,
                            winStars = stars,
                            winCoinsEarned = baseCoins,
                            winRewardDoubled = false,
                            noMovesRemaining = false
                        )
                    }
                } else {
                    _gameplayState.update {
                        it.copy(
                            tubes = updatedTubes,
                            moves = nextMoves,
                            undoStack = nextUndo,
                            pourAnimation = null,
                            noMovesRemaining = deadlocked,
                            statusBanner = if (deadlocked) "No moves left! Tap Undo or Restart." else null
                        )
                    }
                    repository.saveBoardState(
                        SavedBoardState(
                            levelNumber = state.levelNumber,
                            moves = nextMoves,
                            tubes = updatedTubes,
                            undoStack = nextUndo
                        )
                    )
                }
            } else {
                _gameplayState.update { it.copy(pourAnimation = null) }
            }
        }
    }

    fun onUndo() {
        val state = _gameplayState.value
        if (state.pourAnimation != null || state.isSolved || state.undoStack.isEmpty()) return
        val last = state.undoStack.last()
        val updated = state.tubes.toMutableList()
        val toTube = updated[last.toIndex]
        val fromTube = updated[last.fromIndex]
        if (toTube.units.size < last.amount) return

        updated[last.toIndex] = Tube(toTube.units.dropLast(last.amount))
        updated[last.fromIndex] = Tube(fromTube.units + List(last.amount) { last.color })

        val nextMoves = (state.moves - 1).coerceAtLeast(0)
        val nextUndo = state.undoStack.dropLast(1)
        soundPlayer.playSelect(progress.value.soundEnabled)

        _gameplayState.update {
            it.copy(
                tubes = updated,
                moves = nextMoves,
                undoStack = nextUndo,
                selectedTubeIndex = null,
                hintMove = null,
                noMovesRemaining = !WaterSortEngine.hasAnyValidMove(updated),
                statusBanner = null
            )
        }
        viewModelScope.launch {
            repository.saveBoardState(
                SavedBoardState(
                    levelNumber = state.levelNumber,
                    moves = nextMoves,
                    tubes = updated,
                    undoStack = nextUndo
                )
            )
        }
    }

    fun onRestart() {
        val level = _gameplayState.value.levelNumber
        soundPlayer.playSelect(progress.value.soundEnabled)
        loadLevel(level, forceRestart = true)
    }

    fun onHintRequested(onNeedCoins: () -> Unit) {
        val state = _gameplayState.value
        if (state.isLoading || state.isSolved || state.pourAnimation != null) return

        viewModelScope.launch {
            val hint = withContext(Dispatchers.Default) {
                WaterSortEngine.findBestHintMove(state.tubes)
            }
            if (hint == null) {
                _gameplayState.update {
                    it.copy(
                        noMovesRemaining = true,
                        statusBanner = "No valid moves left — tap Undo or Restart!"
                    )
                }
                return@launch
            }
            val paid = repository.spendCoins(HINT_COST_COINS)
            if (paid) {
                soundPlayer.playCoin(progress.value.soundEnabled)
                _gameplayState.update {
                    it.copy(
                        hintMove = hint,
                        selectedTubeIndex = hint.fromIndex,
                        statusBanner = "Hint: Pour Tube ${hint.fromIndex + 1} into Tube ${hint.toIndex + 1}"
                    )
                }
            } else {
                _gameplayState.update {
                    it.copy(statusBanner = "Need $HINT_COST_COINS coins for a Hint!")
                }
                onNeedCoins()
            }
        }
    }

    fun setPaused(paused: Boolean) {
        _gameplayState.update { it.copy(isPaused = paused) }
    }

    fun clearBanner() {
        _gameplayState.update { it.copy(statusBanner = null) }
    }

    fun toggleSound() {
        viewModelScope.launch {
            val next = !progress.value.soundEnabled
            repository.setSoundEnabled(next)
            if (next) soundPlayer.playSelect(true)
        }
    }

    fun toggleHaptics() {
        viewModelScope.launch {
            repository.setHapticsEnabled(!progress.value.hapticsEnabled)
        }
    }

    fun toggleColorblindMode() {
        viewModelScope.launch {
            repository.setColorblindMode(!progress.value.colorblindMode)
        }
    }

    fun claimDailyReward(onClaimed: (Int) -> Unit) {
        viewModelScope.launch {
            val reward = repository.claimDailyReward(currentEpochDay())
            if (reward > 0) {
                soundPlayer.playCoin(progress.value.soundEnabled)
                _globalMessage.value = "Daily Reward claimed: +$reward Coins!"
                onClaimed(reward)
            } else {
                _globalMessage.value = "Today's reward already claimed. Come back tomorrow!"
            }
        }
    }

    fun watchRewardedAdForCoins(activity: Activity?, rewardAmount: Int = AD_REWARD_COINS) {
        adMobManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                viewModelScope.launch {
                    repository.addCoins(rewardAmount)
                    soundPlayer.playCoin(progress.value.soundEnabled)
                    _globalMessage.value = "Earned +$rewardAmount Coins from AdMob Test Ad!"
                }
            },
            onError = { msg ->
                _globalMessage.value = msg
            }
        )
    }

    fun doubleWinRewardWithAd(activity: Activity?) {
        val currentState = _gameplayState.value
        if (!currentState.isSolved || currentState.winRewardDoubled) return
        val bonus = currentState.winCoinsEarned
        adMobManager.showRewardedAd(
            activity = activity,
            onRewardEarned = {
                viewModelScope.launch {
                    repository.addCoins(bonus)
                    soundPlayer.playCoin(progress.value.soundEnabled)
                    _gameplayState.update {
                        it.copy(
                            winCoinsEarned = it.winCoinsEarned * 2,
                            winRewardDoubled = true
                        )
                    }
                    _globalMessage.value = "Bonus +$bonus Coins added!"
                }
            },
            onError = { msg ->
                _globalMessage.value = msg
            }
        )
    }

    fun unlockLevelWithCoins(level: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val ok = repository.unlockLevelWithCoins(level, UNLOCK_LEVEL_COST_COINS)
            if (ok) {
                soundPlayer.playCoin(progress.value.soundEnabled)
                onSuccess()
            } else {
                _globalMessage.value = "Need $UNLOCK_LEVEL_COST_COINS coins to unlock Classic $level early."
            }
        }
    }

    fun selectOrBuyTubeStyle(style: TubeStyle) {
        viewModelScope.launch {
            val ok = repository.purchaseOrSelectTubeStyle(style)
            if (ok) {
                soundPlayer.playCoin(progress.value.soundEnabled)
                _globalMessage.value = "${style.title} equipped!"
            } else {
                _globalMessage.value = "Need ${style.costCoins} coins to unlock ${style.title}."
            }
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            _globalMessage.value = "All game progress reset."
        }
    }

    fun clearGlobalMessage() {
        _globalMessage.value = null
    }

    private fun triggerShake(index: Int) {
        _gameplayState.update {
            it.copy(shakeTubeIndex = index, shakeTrigger = it.shakeTrigger + 1)
        }
    }

    private fun vibrateLight(enabled: Boolean) {
        if (!enabled) return
        try {
            val ctx = getApplication<Application>()
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(18L, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } catch (_: Throwable) {
        }
    }

    companion object {
        const val HINT_COST_COINS = 25
        const val UNLOCK_LEVEL_COST_COINS = 40
        const val AD_REWARD_COINS = 100
    }
}
