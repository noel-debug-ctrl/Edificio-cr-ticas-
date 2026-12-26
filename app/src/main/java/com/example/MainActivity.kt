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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.AmmoType
import com.example.game.GameRenderer
import com.example.game.GameScreenState
import com.example.ui.ArcadeControlsOverlay
import com.example.ui.GameHud
import com.example.ui.GameViewModel
import com.example.ui.LevelSelectOverlay
import com.example.ui.PauseOverlay
import com.example.ui.ResultOverlay
import com.example.ui.SettingsOverlay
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
            R.drawable.avatar_01,
            R.drawable.avatar_02,
            R.drawable.avatar_03,
            R.drawable.avatar_04,
            R.drawable.avatar_05,
            R.drawable.avatar_06,
            R.drawable.avatar_07,
            R.drawable.avatar_08,
            R.drawable.avatar_09,
            R.drawable.avatar_10,
            R.drawable.avatar_11,
            R.drawable.avatar_12,
            R.drawable.avatar_13,
            R.drawable.avatar_14,
            R.drawable.avatar_15,
        )
        ids.map { resId -> BitmapFactory.decodeResource(context.resources, resId).asImageBitmap() }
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
            GameScreenState.LEVEL_SELECT, GameScreenState.SETTINGS -> viewModel.returnToTitle()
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
                        if (isDown) viewModel.selectAmmo(AmmoType.OBVIO)
                        true
                    }
                    Key.Two -> {
                        if (isDown) viewModel.selectAmmo(AmmoType.DATO)
                        true
                    }
                    Key.Three -> {
                        if (isDown) viewModel.selectAmmo(AmmoType.SILENCIO)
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
                    onOpenSettings = viewModel::openSettings,
                )
                GameScreenState.SETTINGS -> SettingsOverlay(
                    state = state,
                    onVolumeChange = viewModel::setVolumePercent,
                    onToggleMute = viewModel::toggleMute,
                    onTestSound = viewModel::testSound,
                    onOpacityChange = viewModel::setControlsOpacity,
                    onResetRecords = viewModel::resetRecords,
                    onBack = viewModel::returnToTitle,
                )
                GameScreenState.LEVEL_SELECT -> LevelSelectOverlay(
                    state = state,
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
