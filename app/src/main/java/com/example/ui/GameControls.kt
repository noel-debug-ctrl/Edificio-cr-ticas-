package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiSnapshot
import com.example.ui.theme.AlertRed
import com.example.ui.theme.HydroCyan
import com.example.ui.theme.HydroDeep
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.PressStartFontFamily
import com.example.ui.theme.SatireAmber
import com.example.ui.theme.SpaceMonoFontFamily
import com.example.ui.theme.UrbanElevated
import com.example.ui.theme.UrbanSurface
import kotlin.math.hypot

@Composable
fun ArcadeControlsOverlay(
    state: GameUiSnapshot,
    onMoveChange: (left: Boolean, right: Boolean) -> Unit,
    onJumpChange: (Boolean) -> Unit,
    onAimAndFireChange: (x: Float, y: Float, active: Boolean) -> Unit,
    onAutoAimTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val padAlpha = state.controlsOpacity.coerceIn(0.40f, 1f)
    val hasEnoughWater = state.water >= state.selectedAmmo.waterCost

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        // Left landscape thumb zone: wide L/R directional pad (water tanks auto-pickup on contact!)
        DirectionalMovePad(
            alpha = padAlpha,
            buttonSize = 68.dp,
            onMoveChange = onMoveChange,
        )

        // Right landscape thumb zone: Aim-and-Shoot joystick elevated above Jump button
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AimAndFireJoystick(
                size = 86.dp,
                alpha = padAlpha,
                ammoColor = Color(state.selectedAmmo.bubbleColorHex),
                ammoLabel = if (hasEnoughWater) "${state.selectedAmmo.shortLabel} -${state.selectedAmmo.waterCost}L" else "SIN AGUA",
                hasEnoughWater = hasEnoughWater,
                onAimAndFireChange = onAimAndFireChange,
                onAutoAimTap = onAutoAimTap,
            )
            HoldActionButton(
                label = "SALTAR",
                icon = Icons.Default.ArrowUpward,
                bgColor = SatireAmber.copy(alpha = padAlpha),
                contentColor = InkBlack,
                width = 112.dp,
                height = 56.dp,
                testTag = "btn_jump",
                onPressChange = onJumpChange,
            )
        }
    }
}

@Composable
private fun DirectionalMovePad(
    alpha: Float,
    buttonSize: Dp,
    onMoveChange: (left: Boolean, right: Boolean) -> Unit,
) {
    var leftActive by remember { mutableStateOf(false) }
    var rightActive by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .testTag("move_pad")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val half = size.width / 2f
                    fun update(posX: Float) {
                        val l = posX < half
                        val r = posX >= half
                        leftActive = l
                        rightActive = r
                        onMoveChange(l, r)
                    }
                    update(down.position.x)
                    do {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change != null && change.pressed) {
                            update(change.position.x)
                            change.consume()
                        } else {
                            break
                        }
                    } while (true)
                    leftActive = false
                    rightActive = false
                    onMoveChange(false, false)
                }
            },
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        DirectionKey(Icons.AutoMirrored.Filled.ArrowBack, "Mover izquierda", leftActive, alpha, buttonSize, "btn_left")
        DirectionKey(Icons.AutoMirrored.Filled.ArrowForward, "Mover derecha", rightActive, alpha, buttonSize, "btn_right")
    }
}

@Composable
private fun DirectionKey(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    alpha: Float,
    size: Dp,
    testTag: String,
) {
    Box(
        modifier = Modifier
            .size(size)
            .testTag(testTag)
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) HydroCyan.copy(alpha = 0.94f) else UrbanElevated.copy(alpha = alpha))
            .border(2.5.dp, if (active) PaperWhite else InkBlack, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) InkBlack else PaperWhite,
            modifier = Modifier.size(32.dp),
        )
    }
}

@Composable
private fun HoldActionButton(
    label: String,
    icon: ImageVector?,
    bgColor: Color,
    contentColor: Color,
    width: Dp,
    height: Dp,
    testTag: String,
    onPressChange: (Boolean) -> Unit,
) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .testTag(testTag)
            .clip(RoundedCornerShape(12.dp))
            .background(if (pressed) PaperWhite else bgColor)
            .border(2.5.dp, InkBlack, RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPressChange(true)
                    waitForUpOrCancellation()
                    pressed = false
                    onPressChange(false)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (icon != null) {
                Icon(icon, contentDescription = label, tint = if (pressed) InkBlack else contentColor, modifier = Modifier.size(20.dp))
            }
            Text(label, fontFamily = PressStartFontFamily, fontSize = 9.sp, color = if (pressed) InkBlack else contentColor, maxLines = 1)
        }
    }
}

@Composable
private fun ReloadWaterButton(
    canReload: Boolean,
    tankAmount: Int,
    alpha: Float,
    onReloadChange: (Boolean) -> Unit,
) {
    var pressed by remember { mutableStateOf(false) }
    val bg by animateColorAsState(
        targetValue = when {
            pressed -> PaperWhite
            canReload -> HydroCyan
            else -> UrbanSurface.copy(alpha = alpha)
        },
        label = "reload_bg",
    )

    Box(
        modifier = Modifier
            .height(48.dp)
            .width(134.dp)
            .testTag("btn_reload")
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(2.5.dp, if (canReload) PaperWhite else HydroDeep, RoundedCornerShape(10.dp))
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onReloadChange(true)
                    waitForUpOrCancellation()
                    pressed = false
                    onReloadChange(false)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Icon(
                imageVector = Icons.Default.WaterDrop,
                contentDescription = "Recargar agua",
                tint = if (canReload || pressed) InkBlack else HydroCyan,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = if (canReload) "+${tankAmount}L" else "RECARGAR",
                fontFamily = PressStartFontFamily,
                fontSize = 8.sp,
                color = if (canReload || pressed) InkBlack else PaperWhite,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun AimAndFireJoystick(
    size: Dp,
    alpha: Float,
    ammoColor: Color,
    ammoLabel: String,
    hasEnoughWater: Boolean,
    onAimAndFireChange: (x: Float, y: Float, active: Boolean) -> Unit,
    onAutoAimTap: () -> Unit,
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var isPressed by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    val currentOnAimAndFireChange by rememberUpdatedState(onAimAndFireChange)
    val currentOnAutoAimTap by rememberUpdatedState(onAutoAimTap)
    val activeAccent = if (hasEnoughWater) ammoColor else AlertRed

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(
            text = ammoLabel,
            fontFamily = SpaceMonoFontFamily,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (hasEnoughWater) ammoColor else AlertRed,
            maxLines = 1,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(InkBlack.copy(alpha = 0.72f))
                .padding(horizontal = 6.dp, vertical = 1.dp),
        )
        Box(
            modifier = Modifier
                .size(size)
                .testTag("aim_fire_joystick")
                .clip(CircleShape)
                .background(UrbanSurface.copy(alpha = alpha))
                .border(
                    width = 3.dp,
                    color = if (isDragging || isPressed) activeAccent else if (!hasEnoughWater) AlertRed else InkBlack,
                    shape = CircleShape,
                )
                .pointerInput(Unit) {
                    val dragThresholdPx = 9.dp.toPx()
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val downPos = down.position
                        val center = Offset(this.size.width / 2f, this.size.height / 2f)
                        val maxR = this.size.width * 0.36f
                        isPressed = true
                        var hasDragged = false
                        var wasCancelled = false

                        fun updateManual(pos: Offset) {
                            val d = pos - center
                            val dist = hypot(d.x, d.y)
                            val clamped = if (dist > maxR) d * (maxR / dist) else d
                            knobOffset = clamped
                            if (dist > 1f) {
                                val norm = d / dist
                                currentOnAimAndFireChange(norm.x, norm.y, true)
                            }
                        }

                        do {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id }
                            if (change == null) {
                                wasCancelled = true
                                break
                            }
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            if (!hasDragged) {
                                val moved = hypot(change.position.x - downPos.x, change.position.y - downPos.y)
                                if (moved >= dragThresholdPx) {
                                    hasDragged = true
                                    isDragging = true
                                    updateManual(change.position)
                                }
                            } else {
                                updateManual(change.position)
                            }
                            change.consume()
                        } while (true)

                        val shouldAutoAim = !hasDragged && !wasCancelled
                        knobOffset = Offset.Zero
                        isPressed = false
                        isDragging = false
                        currentOnAimAndFireChange(0f, 0f, false)
                        if (shouldAutoAim) {
                            currentOnAutoAimTap()
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val c = Offset(this.size.width / 2f, this.size.height / 2f)
                // Crosshair ticks showing twin-stick aim & fire (tap = auto-aim, drag = manual aim)
                val rOuter = this.size.width * 0.38f
                val rInner = this.size.width * 0.25f
                drawCircle(
                    color = activeAccent.copy(alpha = if (isPressed && !isDragging) 0.75f else 0.28f),
                    radius = rInner,
                    center = c,
                    style = Stroke(if (isPressed && !isDragging) 3.5f else 2f),
                )
                drawLine(MutedSlate.copy(alpha = 0.5f), Offset(c.x - rOuter, c.y), Offset(c.x - rInner, c.y), strokeWidth = 2f)
                drawLine(MutedSlate.copy(alpha = 0.5f), Offset(c.x + rInner, c.y), Offset(c.x + rOuter, c.y), strokeWidth = 2f)
                drawLine(MutedSlate.copy(alpha = 0.5f), Offset(c.x, c.y - rOuter), Offset(c.x, c.y - rInner), strokeWidth = 2f)
                drawLine(MutedSlate.copy(alpha = 0.5f), Offset(c.x, c.y + rInner), Offset(c.x, c.y + rOuter), strokeWidth = 2f)
                // Active directional beam line while firing
                if (isDragging) {
                    drawLine(activeAccent.copy(alpha = 0.85f), c, c + knobOffset, strokeWidth = 4f)
                }
                // Thumb knob
                drawCircle(
                    color = when {
                        isDragging -> activeAccent
                        isPressed -> activeAccent.copy(alpha = 0.78f)
                        else -> PaperWhite.copy(alpha = 0.88f)
                    },
                    radius = this.size.width * 0.20f,
                    center = c + knobOffset,
                )
                drawCircle(
                    color = InkBlack,
                    radius = this.size.width * 0.20f,
                    center = c + knobOffset,
                    style = Stroke(2.5f),
                )
            }
        }
    }
}
