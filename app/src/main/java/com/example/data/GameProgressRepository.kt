package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.game.MoveRecord
import com.example.game.Tube
import com.example.game.TubeStyle
import com.example.game.WaterColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.gameDataStore: DataStore<Preferences> by preferencesDataStore(name = "color_water_sort_prefs")

data class PlayerProgress(
    val unlockedLevel: Int = 1,
    val currentLevel: Int = 1,
    val coins: Int = 120,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val colorblindMode: Boolean = false,
    val selectedTubeStyle: TubeStyle = TubeStyle.CRYSTAL_CLASSIC,
    val unlockedTubeStyles: Set<String> = setOf(TubeStyle.CRYSTAL_CLASSIC.id),
    val unlockedCustomLevels: Set<Int> = emptySet(),
    val levelStars: Map<Int, Int> = emptyMap(),
    val levelBestMoves: Map<Int, Int> = emptyMap(),
    val dailyStreak: Int = 0,
    val lastDailyClaimEpochDay: Long = -1L,
    val savedBoard: SavedBoardState? = null
) {
    fun isLevelUnlocked(level: Int): Boolean {
        return level <= unlockedLevel || level in unlockedCustomLevels
    }

    fun isDailyRewardClaimable(currentEpochDay: Long): Boolean {
        return lastDailyClaimEpochDay < currentEpochDay
    }

    val totalStars: Int get() = levelStars.values.sum()
}

data class SavedBoardState(
    val levelNumber: Int,
    val moves: Int,
    val tubes: List<Tube>,
    val undoStack: List<MoveRecord>
)

class GameProgressRepository(private val context: Context) {

    private object Keys {
        val UNLOCKED_LEVEL = intPreferencesKey("unlocked_level")
        val CURRENT_LEVEL = intPreferencesKey("current_level")
        val COINS = intPreferencesKey("coins")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val COLORBLIND_MODE = booleanPreferencesKey("colorblind_mode")
        val SELECTED_TUBE_STYLE = stringPreferencesKey("selected_tube_style")
        val UNLOCKED_TUBE_STYLES = stringSetPreferencesKey("unlocked_tube_styles")
        val UNLOCKED_CUSTOM_LEVELS = stringSetPreferencesKey("unlocked_custom_levels")
        val LEVEL_STARS = stringPreferencesKey("level_stars")
        val LEVEL_BEST_MOVES = stringPreferencesKey("level_best_moves")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val LAST_DAILY_CLAIM_EPOCH_DAY = longPreferencesKey("last_daily_claim_epoch_day")
        val SAVED_BOARD_JSON = stringPreferencesKey("saved_board_json")
    }

    val progressFlow: Flow<PlayerProgress> = context.gameDataStore.data.map { prefs ->
        PlayerProgress(
            unlockedLevel = prefs[Keys.UNLOCKED_LEVEL] ?: 1,
            currentLevel = prefs[Keys.CURRENT_LEVEL] ?: 1,
            coins = prefs[Keys.COINS] ?: 120,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            colorblindMode = prefs[Keys.COLORBLIND_MODE] ?: false,
            selectedTubeStyle = TubeStyle.fromId(prefs[Keys.SELECTED_TUBE_STYLE]),
            unlockedTubeStyles = prefs[Keys.UNLOCKED_TUBE_STYLES]
                ?: setOf(TubeStyle.CRYSTAL_CLASSIC.id),
            unlockedCustomLevels = (prefs[Keys.UNLOCKED_CUSTOM_LEVELS] ?: emptySet())
                .mapNotNull { it.toIntOrNull() }
                .toSet(),
            levelStars = parseIntMap(prefs[Keys.LEVEL_STARS]),
            levelBestMoves = parseIntMap(prefs[Keys.LEVEL_BEST_MOVES]),
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
            lastDailyClaimEpochDay = prefs[Keys.LAST_DAILY_CLAIM_EPOCH_DAY] ?: -1L,
            savedBoard = parseSavedBoard(prefs[Keys.SAVED_BOARD_JSON])
        )
    }

    suspend fun saveBoardState(state: SavedBoardState?) {
        context.gameDataStore.edit { prefs ->
            if (state == null) {
                prefs.remove(Keys.SAVED_BOARD_JSON)
            } else {
                prefs[Keys.SAVED_BOARD_JSON] = serializeSavedBoard(state)
                prefs[Keys.CURRENT_LEVEL] = state.levelNumber
            }
        }
    }

    suspend fun setCurrentLevel(level: Int) {
        context.gameDataStore.edit { prefs ->
            prefs[Keys.CURRENT_LEVEL] = level
        }
    }

    suspend fun recordLevelWin(level: Int, stars: Int, moves: Int, coinReward: Int) {
        context.gameDataStore.edit { prefs ->
            val prevUnlocked = prefs[Keys.UNLOCKED_LEVEL] ?: 1
            if (level >= prevUnlocked) {
                prefs[Keys.UNLOCKED_LEVEL] = (level + 1).coerceAtMost(1050)
            }
            prefs[Keys.CURRENT_LEVEL] = (level + 1).coerceAtMost(1050)

            val currentCoins = prefs[Keys.COINS] ?: 120
            prefs[Keys.COINS] = currentCoins + coinReward

            val starMap = parseIntMap(prefs[Keys.LEVEL_STARS]).toMutableMap()
            starMap[level] = maxOf(starMap[level] ?: 0, stars)
            prefs[Keys.LEVEL_STARS] = serializeIntMap(starMap)

            val moveMap = parseIntMap(prefs[Keys.LEVEL_BEST_MOVES]).toMutableMap()
            val prevBest = moveMap[level]
            if (prevBest == null || moves < prevBest) {
                moveMap[level] = moves
            }
            prefs[Keys.LEVEL_BEST_MOVES] = serializeIntMap(moveMap)

            prefs.remove(Keys.SAVED_BOARD_JSON)
        }
    }

    suspend fun addCoins(amount: Int) {
        if (amount <= 0) return
        context.gameDataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 120
            prefs[Keys.COINS] = current + amount
        }
    }

    suspend fun spendCoins(amount: Int): Boolean {
        var success = false
        context.gameDataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 120
            if (current >= amount) {
                prefs[Keys.COINS] = current - amount
                success = true
            }
        }
        return success
    }

    suspend fun unlockLevelWithCoins(level: Int, cost: Int): Boolean {
        var unlocked = false
        context.gameDataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: 120
            if (current >= cost) {
                prefs[Keys.COINS] = current - cost
                val existing = (prefs[Keys.UNLOCKED_CUSTOM_LEVELS] ?: emptySet()).toMutableSet()
                existing.add(level.toString())
                prefs[Keys.UNLOCKED_CUSTOM_LEVELS] = existing
                unlocked = true
            }
        }
        return unlocked
    }

    suspend fun claimDailyReward(currentEpochDay: Long): Int {
        var reward = 0
        context.gameDataStore.edit { prefs ->
            val lastClaim = prefs[Keys.LAST_DAILY_CLAIM_EPOCH_DAY] ?: -1L
            if (lastClaim < currentEpochDay) {
                val prevStreak = prefs[Keys.DAILY_STREAK] ?: 0
                val nextStreak = if (lastClaim == currentEpochDay - 1L) {
                    (prevStreak + 1) % 7
                } else {
                    0
                }
                reward = DAILY_REWARDS[nextStreak]
                val currentCoins = prefs[Keys.COINS] ?: 120
                prefs[Keys.COINS] = currentCoins + reward
                prefs[Keys.DAILY_STREAK] = nextStreak
                prefs[Keys.LAST_DAILY_CLAIM_EPOCH_DAY] = currentEpochDay
            }
        }
        return reward
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.gameDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.gameDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setColorblindMode(enabled: Boolean) {
        context.gameDataStore.edit { it[Keys.COLORBLIND_MODE] = enabled }
    }

    suspend fun purchaseOrSelectTubeStyle(style: TubeStyle): Boolean {
        var succeeded = false
        context.gameDataStore.edit { prefs ->
            val owned = (prefs[Keys.UNLOCKED_TUBE_STYLES]
                ?: setOf(TubeStyle.CRYSTAL_CLASSIC.id)).toMutableSet()
            if (style.id in owned) {
                prefs[Keys.SELECTED_TUBE_STYLE] = style.id
                succeeded = true
            } else {
                val currentCoins = prefs[Keys.COINS] ?: 120
                if (currentCoins >= style.costCoins) {
                    prefs[Keys.COINS] = currentCoins - style.costCoins
                    owned.add(style.id)
                    prefs[Keys.UNLOCKED_TUBE_STYLES] = owned
                    prefs[Keys.SELECTED_TUBE_STYLE] = style.id
                    succeeded = true
                }
            }
        }
        return succeeded
    }

    suspend fun resetAllProgress() {
        context.gameDataStore.edit { prefs ->
            prefs.clear()
        }
    }

    private fun parseIntMap(raw: String?): Map<Int, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(",").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val k = parts[0].toIntOrNull()
                val v = parts[1].toIntOrNull()
                if (k != null && v != null) k to v else null
            } else null
        }.toMap()
    }

    private fun serializeIntMap(map: Map<Int, Int>): String {
        return map.entries.joinToString(",") { "${it.key}:${it.value}" }
    }

    private fun serializeSavedBoard(state: SavedBoardState): String {
        val root = JSONObject()
        root.put("levelNumber", state.levelNumber)
        root.put("moves", state.moves)
        val tubesArray = JSONArray()
        state.tubes.forEach { tube ->
            val arr = JSONArray()
            tube.units.forEach { arr.put(it.id) }
            tubesArray.put(arr)
        }
        root.put("tubes", tubesArray)

        val undoArray = JSONArray()
        state.undoStack.takeLast(80).forEach { move ->
            val obj = JSONObject()
            obj.put("f", move.fromIndex)
            obj.put("t", move.toIndex)
            obj.put("c", move.color.id)
            obj.put("a", move.amount)
            undoArray.put(obj)
        }
        root.put("undo", undoArray)
        return root.toString()
    }

    private fun parseSavedBoard(raw: String?): SavedBoardState? {
        if (raw.isNullOrBlank()) return null
        return try {
            val root = JSONObject(raw)
            val levelNumber = root.getInt("levelNumber")
            val moves = root.getInt("moves")
            val tubesArray = root.getJSONArray("tubes")
            val tubes = mutableListOf<Tube>()
            for (i in 0 until tubesArray.length()) {
                val arr = tubesArray.getJSONArray(i)
                val units = mutableListOf<WaterColor>()
                for (j in 0 until arr.length()) {
                    units.add(WaterColor.fromId(arr.getInt(j)))
                }
                tubes.add(Tube(units))
            }
            val undoArray = root.optJSONArray("undo") ?: JSONArray()
            val undo = mutableListOf<MoveRecord>()
            for (i in 0 until undoArray.length()) {
                val obj = undoArray.getJSONObject(i)
                undo.add(
                    MoveRecord(
                        fromIndex = obj.getInt("f"),
                        toIndex = obj.getInt("t"),
                        color = WaterColor.fromId(obj.getInt("c")),
                        amount = obj.getInt("a")
                    )
                )
            }
            SavedBoardState(levelNumber, moves, tubes, undo)
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        val DAILY_REWARDS = listOf(50, 75, 100, 150, 200, 250, 500)
    }
}
