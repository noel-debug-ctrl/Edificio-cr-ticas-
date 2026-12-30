package com.example.ui

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.game.AmmoType
import com.example.game.ChapterCatalog
import com.example.game.ChapterId
import com.example.game.EnemyKind
import com.example.game.GameEngine
import com.example.game.GameInputState
import com.example.game.GameMode
import com.example.game.GameScreenState
import com.example.game.GameUiSnapshot
import com.example.game.LevelCatalog
import com.example.game.MusicEngine
import com.example.game.MusicTrack
import com.example.game.SoundFx
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("edificio_criticas_prefs", Context.MODE_PRIVATE)
    val soundFx = SoundFx()
    val musicEngine = MusicEngine()
    val engine = GameEngine(soundFx)

    private var highScore = prefs.getInt("high_score", 0)
    private var bestInfiniteWave = prefs.getInt("best_infinite_wave", 0)
    private var unlockedLevel = prefs.getInt("unlocked_level", 0).coerceIn(0, LevelCatalog.levels.lastIndex)
    private var volumePercent = prefs.getInt("volume_percent", 85).coerceIn(0, 100)
    private var controlsOpacity = prefs.getFloat("controls_opacity", 0.80f).coerceIn(0.40f, 1.0f)
    private var ragdollEnabled = prefs.getBoolean("ragdoll_enabled", true)
    private var musicEnabled = prefs.getBoolean("music_enabled", true)
    private var selectedChapter = ChapterCatalog.chapterForLevel(unlockedLevel).id
    private val levelStars = IntArray(LevelCatalog.levels.size) { idx ->
        prefs.getInt("stars_level_$idx", 0)
    }
    private var coins = prefs.getInt("coins", 0).coerceAtLeast(0)
    private var ownedWeapons: Set<AmmoType> = loadOwnedWeapons()
    private var equippedWeapons: List<AmmoType> = loadEquippedWeapons()

    init {
        soundFx.muted = prefs.getBoolean("muted", false)
        soundFx.volumeScale = volumePercent / 100f
        engine.ragdollEnabled = ragdollEnabled
        engine.equippedWeapons = equippedWeapons
        engine.player.selectedAmmo = equippedWeapons.firstOrNull() ?: AmmoType.OBVIO
        engine.onCoinsEarned = { amount ->
            coins += amount
            prefs.edit().putInt("coins", coins).apply()
            soundFx.playCoin()
        }
        syncMusicAudio()
        syncMusicTrack()
        musicEngine.start()
    }

    private fun loadOwnedWeapons(): Set<AmmoType> {
        val raw = prefs.getString("owned_weapons", null) ?: return AmmoType.defaultOwned
        val parsed = raw.split(",").mapNotNull { name ->
            runCatching { AmmoType.valueOf(name) }.getOrNull()
        }.toSet()
        return AmmoType.defaultOwned + parsed
    }

    private fun saveOwnedWeapons() {
        prefs.edit().putString("owned_weapons", ownedWeapons.joinToString(",") { it.name }).apply()
    }

    private fun loadEquippedWeapons(): List<AmmoType> {
        val raw = prefs.getString("equipped_weapons", null) ?: return AmmoType.defaultEquipped
        val parsed = raw.split(",")
            .mapNotNull { name -> runCatching { AmmoType.valueOf(name) }.getOrNull() }
            .filter { it in ownedWeapons }
            .distinct()
            .take(3)
        return parsed.ifEmpty { AmmoType.defaultEquipped }
    }

    private fun saveEquippedWeapons() {
        engine.equippedWeapons = equippedWeapons
        if (engine.player.selectedAmmo !in equippedWeapons) {
            engine.player.selectedAmmo = equippedWeapons.firstOrNull() ?: AmmoType.OBVIO
        }
        prefs.edit().putString("equipped_weapons", equippedWeapons.joinToString(",") { it.name }).apply()
    }

    override fun onCleared() {
        super.onCleared()
        musicEngine.stop()
    }

    fun pauseMusic() {
        musicEngine.pause()
    }

    fun resumeMusic() {
        syncMusicAudio()
        syncMusicTrack()
        musicEngine.resume()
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
        if (screenChanged || engine.infiniteWave != prevWave) {
            syncMusicAudio()
            syncMusicTrack()
        }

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

    private val infiniteModeUnlockIndex: Int = ChapterCatalog.chapters
        .first { it.id == ChapterId.YOUTUBE }
        .let { it.startIndex + it.count }

    private fun isInfiniteModeUnlocked(): Boolean = unlockedLevel >= infiniteModeUnlockIndex

    fun startInfiniteMode() {
        if (!isInfiniteModeUnlocked()) return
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
        selectedChapter = ChapterCatalog.chapterForLevel(unlockedLevel).id
        engine.screenState = GameScreenState.LEVEL_SELECT
        clearInput()
        pushSnapshot()
    }

    fun selectChapter(chapterId: ChapterId) {
        selectedChapter = chapterId
        pushSnapshot()
    }

    fun openAlmanac() {
        engine.screenState = GameScreenState.ALMANAC
        clearInput()
        pushSnapshot()
    }

    fun openShop() {
        engine.screenState = GameScreenState.SHOP
        clearInput()
        pushSnapshot()
    }

    fun buyWeapon(weapon: AmmoType) {
        if (weapon in ownedWeapons || coins < weapon.price) return
        coins -= weapon.price
        ownedWeapons = ownedWeapons + weapon
        prefs.edit().putInt("coins", coins).apply()
        saveOwnedWeapons()
        // Auto-equip into a free locker slot for instant gratification!
        if (equippedWeapons.size < 3 && weapon !in equippedWeapons) {
            equippedWeapons = equippedWeapons + weapon
            saveEquippedWeapons()
        }
        soundFx.playPurchase()
        pushSnapshot()
    }

    fun equipWeapon(weapon: AmmoType) {
        if (weapon !in ownedWeapons || weapon in equippedWeapons || equippedWeapons.size >= 3) return
        equippedWeapons = equippedWeapons + weapon
        saveEquippedWeapons()
        soundFx.playReload()
        pushSnapshot()
    }

    fun unequipWeapon(weapon: AmmoType) {
        if (weapon !in equippedWeapons || equippedWeapons.size <= 1) return
        equippedWeapons = equippedWeapons - weapon
        saveEquippedWeapons()
        soundFx.playEmpty()
        pushSnapshot()
    }

    fun replaceSlotWeapon(slotIndex: Int, newWeapon: AmmoType) {
        if (newWeapon !in ownedWeapons || newWeapon in equippedWeapons) return
        if (slotIndex !in 0 until 3) return
        val mutable = equippedWeapons.toMutableList()
        if (slotIndex < mutable.size) {
            mutable[slotIndex] = newWeapon
        } else {
            mutable.add(newWeapon)
        }
        equippedWeapons = mutable.take(3)
        saveEquippedWeapons()
        soundFx.playReload()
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
        engine.ragdollPieces.clear()
        engine.droppedItems.clear()
        engine.thrownItems.clear()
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
        syncMusicAudio()
        pushSnapshot()
    }

    fun toggleMusic() {
        musicEnabled = !musicEnabled
        prefs.edit().putBoolean("music_enabled", musicEnabled).apply()
        syncMusicAudio()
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
        syncMusicAudio()
        pushSnapshot()
    }

    private fun syncMusicAudio() {
        musicEngine.muted = !musicEnabled || soundFx.muted
        val pauseDuck = if (engine.screenState == GameScreenState.PAUSED) 0.35f else 1f
        musicEngine.volumeScale = (volumePercent / 100f) * pauseDuck
    }

    private fun syncMusicTrack() {
        val target = when (engine.screenState) {
            GameScreenState.TITLE,
            GameScreenState.LEVEL_SELECT,
            GameScreenState.SHOP,
            GameScreenState.ALMANAC,
            GameScreenState.SETTINGS -> MusicTrack.TITLE
            GameScreenState.PAUSED,
            GameScreenState.LEVEL_CLEAR,
            GameScreenState.VICTORY,
            GameScreenState.GAME_OVER -> return // keep current track gently underneath
            GameScreenState.PLAYING -> {
                if (engine.gameMode == GameMode.INFINITE) {
                    val bossAlive = engine.enemies.any { it.kind == EnemyKind.BOSS_REY }
                    if (bossAlive) MusicTrack.BOSS else MusicTrack.INFINITE
                } else {
                    when {
                        engine.level.isBossLevel -> MusicTrack.BOSS
                        engine.level.isMiniBossLevel -> MusicTrack.MINI_BOSS
                        else -> MusicEngine.forChapterAndLevel(engine.level.chapterId, engine.level.levelInChapter)
                    }
                }
            }
        }
        musicEngine.setTrack(target)
    }

    fun testSound() {
        soundFx.playReload()
    }

    fun setControlsOpacity(opacity: Float) {
        controlsOpacity = opacity.coerceIn(0.40f, 1.0f)
        prefs.edit().putFloat("controls_opacity", controlsOpacity).apply()
        pushSnapshot()
    }

    fun toggleRagdoll() {
        ragdollEnabled = !ragdollEnabled
        engine.ragdollEnabled = ragdollEnabled
        prefs.edit().putBoolean("ragdoll_enabled", ragdollEnabled).apply()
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

    fun triggerAutoAimShot() {
        engine.triggerAutoAimShot()
    }

    private fun clearInput() {
        inputState = GameInputState()
        engine.cancelAutoAim()
    }

    private fun pushSnapshot() {
        syncMusicAudio()
        syncMusicTrack()
        _uiState.value = buildSnapshot()
    }

    private fun buildSnapshot(): GameUiSnapshot {
        val nearbyIdx = engine.findNearbyTankIndex()
        val nearbyAmount = if (nearbyIdx >= 0) engine.tanks[nearbyIdx].remaining else 0
        val boss = engine.enemies.firstOrNull { it.kind == EnemyKind.BOSS_REY || it.kind == EnemyKind.MINI_BOSS }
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
            waterEmptyWarning = engine.player.water < (equippedWeapons.ifEmpty { AmmoType.defaultEquipped }).minOf { it.waterCost },
            selectedAmmo = engine.player.selectedAmmo,
            enemiesRemaining = engine.enemies.size,
            totalEnemies = engine.totalEnemiesInLevel,
            score = engine.score,
            highScore = highScore,
            canReloadNow = nearbyIdx >= 0,
            nearbyTankAmount = nearbyAmount,
            isBossLevel = (engine.level.isBossLevel || engine.level.isMiniBossLevel || engine.gameMode == GameMode.INFINITE) && boss != null,
            bossName = boss?.bossDisplayName ?: "",
            bossHp = boss?.hp ?: 0,
            bossMaxHp = boss?.maxHp ?: 1,
            starsEarned = engine.starsEarned,
            unlockedLevel = unlockedLevel,
            infiniteModeUnlocked = isInfiniteModeUnlocked(),
            levelStars = levelStars.toList(),
            currentChapterId = engine.level.chapterId,
            selectedChapter = selectedChapter,
            shotsFired = engine.shotsFired,
            shotsHit = engine.shotsHit,
            waterUsed = engine.waterUsed,
            muted = soundFx.muted,
            volumePercent = volumePercent,
            controlsOpacity = controlsOpacity,
            ragdollEnabled = ragdollEnabled,
            musicEnabled = musicEnabled,
            canRevive = !engine.reviveUsedInRun,
            failureReason = engine.failureReason,
            coins = coins,
            coinsEarnedInRun = engine.coinsEarnedInRun,
            ownedWeapons = ownedWeapons,
            equippedWeapons = equippedWeapons,
        )
    }
}
