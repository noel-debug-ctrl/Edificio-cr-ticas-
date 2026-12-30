package com.example

import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.AmmoType
import com.example.game.GameRenderer
import com.example.game.GameScreenState
import com.example.ui.AlmanaqueScreen
import com.example.ui.ArcadeControlsOverlay
import com.example.ui.GameHud
import com.example.ui.GameViewModel
import com.example.ui.LevelSelectOverlay
import com.example.ui.PauseOverlay
import com.example.ui.ResultOverlay
import com.example.ui.SettingsOverlay
import com.example.ui.TiendaScreen
import com.example.ui.TitleOverlay
import com.example.ui.theme.EdificioCriticasTheme
import com.example.ui.theme.UrbanNight

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EdificioCriticasTheme {
                EdificioCriticasApp()
            }
        }
    }
}

@Composable
fun EdificioCriticasApp(viewModel: GameViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val heroBitmap = remember(context) {
        BitmapFactory.decodeResource(context.resources, R.drawable.edificio_criticas).asImageBitmap()
    }
    val avatarBitmaps = remember(context) {
        val ids = intArrayOf(
            R.drawable.avatar_01, R.drawable.avatar_02, R.drawable.avatar_03, R.drawable.avatar_04, R.drawable.avatar_05,
            R.drawable.avatar_06, R.drawable.avatar_07, R.drawable.avatar_08, R.drawable.avatar_09, R.drawable.avatar_10,
            R.drawable.avatar_11, R.drawable.avatar_12, R.drawable.avatar_13, R.drawable.avatar_14, R.drawable.avatar_15,
            R.drawable.avatar_16, R.drawable.avatar_17, R.drawable.avatar_18, R.drawable.avatar_19, R.drawable.avatar_20,
            R.drawable.avatar_21, R.drawable.avatar_22, R.drawable.avatar_23, R.drawable.avatar_24, R.drawable.avatar_25,
            R.drawable.avatar_26, R.drawable.avatar_27, R.drawable.avatar_28, R.drawable.avatar_29, R.drawable.avatar_30,
            R.drawable.avatar_31, R.drawable.avatar_32, R.drawable.avatar_33, R.drawable.avatar_34, R.drawable.avatar_35,
            R.drawable.avatar_36, R.drawable.avatar_37, R.drawable.avatar_38, R.drawable.avatar_39, R.drawable.avatar_40,
            R.drawable.avatar_41, R.drawable.avatar_42, R.drawable.avatar_43, R.drawable.avatar_44, R.drawable.avatar_45,
            R.drawable.avatar_46, R.drawable.avatar_47, R.drawable.avatar_48, R.drawable.avatar_49, R.drawable.avatar_50,
            R.drawable.avatar_51, R.drawable.avatar_52, R.drawable.avatar_53, R.drawable.avatar_54, R.drawable.avatar_55,
            R.drawable.avatar_56, R.drawable.avatar_57, R.drawable.avatar_58, R.drawable.avatar_59, R.drawable.avatar_60,
            R.drawable.avatar_61, R.drawable.avatar_62, R.drawable.avatar_63, R.drawable.avatar_64, R.drawable.avatar_65,
            R.drawable.avatar_66, R.drawable.avatar_67, R.drawable.avatar_68, R.drawable.avatar_69, R.drawable.avatar_70,
            R.drawable.avatar_71, R.drawable.avatar_72, R.drawable.avatar_73, R.drawable.avatar_74, R.drawable.avatar_75,
            R.drawable.avatar_76, R.drawable.avatar_77, R.drawable.avatar_78, R.drawable.avatar_79, R.drawable.avatar_80,
            R.drawable.avatar_81, R.drawable.avatar_82, R.drawable.avatar_83, R.drawable.avatar_84, R.drawable.avatar_85,
            R.drawable.avatar_86, R.drawable.avatar_87, R.drawable.avatar_88, R.drawable.avatar_89, R.drawable.avatar_90,
            R.drawable.avatar_91, R.drawable.avatar_92, R.drawable.avatar_93, R.drawable.avatar_94, R.drawable.avatar_95,
            R.drawable.avatar_96, R.drawable.avatar_97, R.drawable.avatar_98, R.drawable.avatar_99, R.drawable.avatar_100,
            R.drawable.avatar_101, R.drawable.avatar_102, R.drawable.avatar_103, R.drawable.avatar_104, R.drawable.avatar_105,
            R.drawable.avatar_106, R.drawable.avatar_107, R.drawable.avatar_108, R.drawable.avatar_109, R.drawable.avatar_110,
            R.drawable.avatar_111, R.drawable.avatar_112, R.drawable.avatar_113,
        )
        ids.map { resId -> BitmapFactory.decodeResource(context.resources, resId).asImageBitmap() }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> viewModel.pauseMusic()
                Lifecycle.Event.ON_RESUME -> viewModel.resumeMusic()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    var viewportWidthWorld by remember { mutableFloatStateOf(960f) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    viewModel.onFrame(dt, viewportWidthWorld, frameNanos / 1_000_000L)
                }
                lastNanos = frameNanos
            }
        }
    }

    LaunchedEffect(state.screen) {
        runCatching { focusRequester.requestFocus() }
    }

    BackHandler(enabled = state.screen != GameScreenState.TITLE) {
        when (state.screen) {
            GameScreenState.PLAYING -> viewModel.togglePause()
            GameScreenState.PAUSED -> viewModel.togglePause()
            GameScreenState.LEVEL_SELECT, GameScreenState.SHOP, GameScreenState.ALMANAC, GameScreenState.SETTINGS -> viewModel.returnToTitle()
            GameScreenState.LEVEL_CLEAR, GameScreenState.VICTORY, GameScreenState.GAME_OVER -> viewModel.returnToTitle()
            else -> Unit
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UrbanNight)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { ev ->
                val isDown = ev.type == KeyEventType.KeyDown
                val isUp = ev.type == KeyEventType.KeyUp
                if (!isDown && !isUp) return@onPreviewKeyEvent false
                when (ev.key) {
                    Key.DirectionLeft, Key.A -> {
                        viewModel.updateInput { it.copy(moveLeft = isDown) }
                        true
                    }
                    Key.DirectionRight, Key.D -> {
                        viewModel.updateInput { it.copy(moveRight = isDown) }
                        true
                    }
                    Key.Spacebar, Key.W, Key.DirectionUp -> {
                        viewModel.updateInput { it.copy(jumpPressed = isDown) }
                        true
                    }
                    Key.J, Key.Enter -> {
                        viewModel.updateInput { it.copy(fireHeld = isDown) }
                        true
                    }
                    Key.E, Key.R -> {
                        viewModel.updateInput { it.copy(reloadPressed = isDown) }
                        true
                    }
                    Key.One -> {
                        if (isDown) state.equippedWeapons.getOrNull(0)?.let(viewModel::selectAmmo)
                        true
                    }
                    Key.Two -> {
                        if (isDown) state.equippedWeapons.getOrNull(1)?.let(viewModel::selectAmmo)
                        true
                    }
                    Key.Three -> {
                        if (isDown) state.equippedWeapons.getOrNull(2)?.let(viewModel::selectAmmo)
                        true
                    }
                    Key.Escape, Key.P -> {
                        if (isDown && (state.screen == GameScreenState.PLAYING || state.screen == GameScreenState.PAUSED)) {
                            viewModel.togglePause()
                            true
                        } else false
                    }
                    else -> false
                }
            },
    ) {
        val tick = viewModel.frameTick

        // Full-bleed landscape Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            tick
            viewportWidthWorld = (size.width / size.height) * viewModel.engine.level.worldHeight
            GameRenderer.render(this, viewModel.engine, heroBitmap, avatarBitmaps)
        }

        // Gameplay HUD & Landscape Touch Controls
        if (state.screen == GameScreenState.PLAYING) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                GameHud(
                    state = state,
                    onSelectAmmo = viewModel::selectAmmo,
                    onPause = viewModel::togglePause,
                    onToggleMute = viewModel::toggleMute,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
                ArcadeControlsOverlay(
                    state = state,
                    onMoveChange = { l, r -> viewModel.updateInput { it.copy(moveLeft = l, moveRight = r) } },
                    onJumpChange = { j -> viewModel.updateInput { it.copy(jumpPressed = j) } },
                    onAimAndFireChange = { x, y, act ->
                        viewModel.updateInput {
                            it.copy(aimDirX = x, aimDirY = y, isCustomAiming = act, fireHeld = act)
                        }
                    },
                    onAutoAimTap = viewModel::triggerAutoAimShot,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }

        // Screen overlays respecting safe insets
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            when (state.screen) {
                GameScreenState.TITLE -> TitleOverlay(
                    state = state,
                    onStoryMode = viewModel::openLevelSelect,
                    onInfiniteMode = viewModel::startInfiniteMode,
                    onOpenShop = viewModel::openShop,
                    onOpenAlmanac = viewModel::openAlmanac,
                    onOpenSettings = viewModel::openSettings,
                )
                GameScreenState.SHOP -> TiendaScreen(
                    state = state,
                    onBuyWeapon = viewModel::buyWeapon,
                    onEquipWeapon = viewModel::equipWeapon,
                    onUnequipWeapon = viewModel::unequipWeapon,
                    onReplaceSlot = viewModel::replaceSlotWeapon,
                    onBack = viewModel::returnToTitle,
                )
                GameScreenState.ALMANAC -> AlmanaqueScreen(
                    avatarBitmaps = avatarBitmaps,
                    onBack = viewModel::returnToTitle,
                )
                GameScreenState.SETTINGS -> SettingsOverlay(
                    state = state,
                    onVolumeChange = viewModel::setVolumePercent,
                    onToggleMute = viewModel::toggleMute,
                    onToggleMusic = viewModel::toggleMusic,
                    onToggleRagdoll = viewModel::toggleRagdoll,
                    onTestSound = viewModel::testSound,
                    onOpacityChange = viewModel::setControlsOpacity,
                    onResetRecords = viewModel::resetRecords,
                    onBack = viewModel::returnToTitle,
                )
                GameScreenState.LEVEL_SELECT -> LevelSelectOverlay(
                    state = state,
                    onSelectChapter = viewModel::selectChapter,
                    onSelectLevel = viewModel::startLevel,
                    onBack = viewModel::returnToTitle,
                )
                GameScreenState.PAUSED -> PauseOverlay(
                    onResume = viewModel::togglePause,
                    onRetry = viewModel::retryCurrent,
                    onHome = viewModel::returnToTitle,
                )
                GameScreenState.LEVEL_CLEAR -> ResultOverlay(
                    isVictory = true,
                    isFinalVictory = false,
                    state = state,
                    onPrimary = viewModel::nextLevel,
                    onRevive = viewModel::revivePlayer,
                    onBackToMenu = viewModel::returnToTitle,
                )
                GameScreenState.VICTORY -> ResultOverlay(
                    isVictory = true,
                    isFinalVictory = true,
                    state = state,
                    onPrimary = viewModel::startStoryMode,
                    onRevive = viewModel::revivePlayer,
                    onBackToMenu = viewModel::returnToTitle,
                )
                GameScreenState.GAME_OVER -> ResultOverlay(
                    isVictory = false,
                    isFinalVictory = false,
                    state = state,
                    onPrimary = viewModel::retryCurrent,
                    onRevive = viewModel::revivePlayer,
                    onBackToMenu = viewModel::returnToTitle,
                )
                GameScreenState.PLAYING -> Unit
            }
        }
    }
}
