package com.example.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.game.AmmoType
import com.example.game.EnemyKind
import com.example.game.GameEngine
import com.example.game.GameInputState
import com.example.game.GameMode
import com.example.game.GameScreenState
import com.example.game.GameUiSnapshot
import com.example.game.LevelCatalog
import com.example.game.SoundFx
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("edificio_criticas_prefs", Context.MODE_PRIVATE)
    val soundFx = SoundFx()
    val engine = GameEngine(soundFx)

    private var highScore = prefs.getInt("high_score", 0)
    private var bestInfiniteWave = prefs.getInt("best_infinite_wave", 0)
    private var unlockedLevel = prefs.getInt("unlocked_level", 0).coerceIn(0, LevelCatalog.levels.lastIndex)
    private var volumePercent = prefs.getInt("volume_percent", 85).coerceIn(0, 100)
    private var controlsOpacity = prefs.getFloat("controls_opacity", 0.80f).coerceIn(0.40f, 1.0f)
    private val levelStars = IntArray(LevelCatalog.levels.size) { idx ->
        prefs.getInt("stars_level_$idx", 0)
    }

    init {
        soundFx.muted = prefs.getBoolean("muted", false)
        soundFx.volumeScale = volumePercent / 100f
    }

    private val _uiState = MutableStateFlow(buildSnapshot())
    val uiState: StateFlow<GameUiSnapshot> = _uiState.asStateFlow()

    var frameTick by mutableLongStateOf(0L)
        private set

    var inputState by mutableStateOf(GameInputState())

    private var lastSnapshotPushMs = 0L

    fun onFrame(dt: Float, viewportWidthWorld: Float, nowMs: Long) {
        val prevScreen = engine.screenState
        val prevWave = engine.infiniteWave
        engine.step(dt, inputState, viewportWidthWorld)
        frameTick++

        if (engine.gameMode == GameMode.INFINITE && engine.infiniteWave != prevWave && engine.infiniteWave > bestInfiniteWave) {
            bestInfiniteWave = engine.infiniteWave
            prefs.edit().putInt("best_infinite_wave", bestInfiniteWave).apply()
        }

        val screenChanged = engine.screenState != prevScreen
        if (screenChanged) onScreenTransition(engine.screenState)

        if (screenChanged || nowMs - lastSnapshotPushMs >= 65L) {
            lastSnapshotPushMs = nowMs
            _uiState.value = buildSnapshot()
        }
    }

    private fun onScreenTransition(newState: GameScreenState) {
        if (engine.score > highScore) {
            highScore = engine.score
            prefs.edit().putInt("high_score", highScore).apply()
        }
        if (engine.gameMode == GameMode.INFINITE && engine.infiniteWave > bestInfiniteWave) {
            bestInfiniteWave = engine.infiniteWave
            prefs.edit().putInt("best_infinite_wave", bestInfiniteWave).apply()
        }
        if (newState == GameScreenState.LEVEL_CLEAR || newState == GameScreenState.VICTORY) {
            val idx = engine.currentLevelIndex
            if (engine.starsEarned > levelStars[idx]) {
                levelStars[idx] = engine.starsEarned
                prefs.edit().putInt("stars_level_$idx", engine.starsEarned).apply()
            }
            val nextIdx = (idx + 1).coerceAtMost(LevelCatalog.levels.lastIndex)
            if (nextIdx > unlockedLevel) {
                unlockedLevel = nextIdx
                prefs.edit().putInt("unlocked_level", unlockedLevel).apply()
            }
        }
    }

    fun startStoryMode() {
        engine.loadLevel(0, resetScore = true)
        clearInput()
        pushSnapshot()
    }

    fun startInfiniteMode() {
        engine.startInfiniteMode()
        if (bestInfiniteWave < 1) {
            bestInfiniteWave = 1
            prefs.edit().putInt("best_infinite_wave", 1).apply()
        }
        clearInput()
        pushSnapshot()
    }

    fun startLevel(index: Int) {
        engine.loadLevel(index, resetScore = false)
        clearInput()
        pushSnapshot()
    }

    fun retryCurrent() {
        if (engine.gameMode == GameMode.INFINITE) {
            engine.startInfiniteMode()
        } else {
            engine.loadLevel(engine.currentLevelIndex, resetScore = false)
        }
        clearInput()
        pushSnapshot()
    }

    fun revivePlayer() {
        engine.revivePlayer()
        clearInput()
        pushSnapshot()
    }

    fun nextLevel() {
        val next = (engine.currentLevelIndex + 1).coerceAtMost(LevelCatalog.levels.lastIndex)
        engine.loadLevel(next, resetScore = false)
        clearInput()
        pushSnapshot()
    }

    fun openLevelSelect() {
        engine.screenState = GameScreenState.LEVEL_SELECT
        clearInput()
        pushSnapshot()
    }

    fun openSettings() {
        engine.screenState = GameScreenState.SETTINGS
        clearInput()
        pushSnapshot()
    }

    fun returnToTitle() {
        engine.screenState = GameScreenState.TITLE
        engine.projectiles.clear()
        engine.particles.clear()
        engine.floatingTexts.clear()
        clearInput()
        pushSnapshot()
    }

    fun togglePause() {
        engine.screenState = when (engine.screenState) {
            GameScreenState.PLAYING -> GameScreenState.PAUSED
            GameScreenState.PAUSED -> GameScreenState.PLAYING
            else -> engine.screenState
        }
        clearInput()
        pushSnapshot()
    }

    fun selectAmmo(ammo: AmmoType) {
        engine.selectAmmo(ammo)
        pushSnapshot()
    }

    fun toggleMute() {
        soundFx.muted = !soundFx.muted
        prefs.edit().putBoolean("muted", soundFx.muted).apply()
        pushSnapshot()
    }

    fun setVolumePercent(percent: Int) {
        volumePercent = percent.coerceIn(0, 100)
        soundFx.volumeScale = volumePercent / 100f
        if (volumePercent > 0 && soundFx.muted) {
            soundFx.muted = false
            prefs.edit().putBoolean("muted", false).apply()
        }
        prefs.edit().putInt("volume_percent", volumePercent).apply()
        pushSnapshot()
    }

    fun testSound() {
        soundFx.playReload()
    }

    fun setControlsOpacity(opacity: Float) {
        controlsOpacity = opacity.coerceIn(0.40f, 1.0f)
        prefs.edit().putFloat("controls_opacity", controlsOpacity).apply()
        pushSnapshot()
    }

    fun resetRecords() {
        highScore = 0
        bestInfiniteWave = 0
        unlockedLevel = 0
        for (i in levelStars.indices) {
            levelStars[i] = 0
            prefs.edit().putInt("stars_level_$i", 0).apply()
        }
        prefs.edit()
            .putInt("high_score", 0)
            .putInt("best_infinite_wave", 0)
            .putInt("unlocked_level", 0)
            .apply()
        pushSnapshot()
    }

    fun updateInput(transform: (GameInputState) -> GameInputState) {
        inputState = transform(inputState)
    }

    private fun clearInput() {
        inputState = GameInputState()
    }

    private fun pushSnapshot() {
        _uiState.value = buildSnapshot()
    }

    private fun buildSnapshot(): GameUiSnapshot {
        val nearbyIdx = engine.findNearbyTankIndex()
        val nearbyAmount = if (nearbyIdx >= 0) engine.tanks[nearbyIdx].remaining else 0
        val boss = engine.enemies.firstOrNull { it.kind == EnemyKind.BOSS_REY }
        return GameUiSnapshot(
            screen = engine.screenState,
            gameMode = engine.gameMode,
            currentLevelIndex = engine.currentLevelIndex,
            levelTitle = engine.level.title,
            levelSubtitle = engine.level.subtitle,
            infiniteWave = engine.infiniteWave,
            bestInfiniteWave = bestInfiniteWave,
            hp = engine.player.hp,
            maxHp = engine.player.maxHp,
            water = engine.player.water,
            maxWater = engine.player.maxWater,
            waterEmptyWarning = engine.player.water < AmmoType.entries.minOf { it.waterCost },
            selectedAmmo = engine.player.selectedAmmo,
            enemiesRemaining = engine.enemies.size,
            totalEnemies = engine.totalEnemiesInLevel,
            score = engine.score,
            highScore = highScore,
            canReloadNow = nearbyIdx >= 0,
            nearbyTankAmount = nearbyAmount,
            isBossLevel = engine.level.isBossLevel && boss != null,
            bossName = boss?.kind?.displayName ?: "",
            bossHp = boss?.hp ?: 0,
            bossMaxHp = boss?.maxHp ?: 1,
            starsEarned = engine.starsEarned,
            unlockedLevel = unlockedLevel,
            levelStars = levelStars.toList(),
            shotsFired = engine.shotsFired,
            shotsHit = engine.shotsHit,
            waterUsed = engine.waterUsed,
            muted = soundFx.muted,
            volumePercent = volumePercent,
            controlsOpacity = controlsOpacity,
            canRevive = !engine.reviveUsedInRun,
            failureReason = engine.failureReason,
        )
    }
}
