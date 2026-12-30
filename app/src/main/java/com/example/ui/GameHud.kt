package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AmmoType
import com.example.game.ChapterCatalog
import com.example.game.GameMode
import com.example.game.GameUiSnapshot
import com.example.ui.theme.AlertRed
import com.example.ui.theme.HydroBright
import com.example.ui.theme.HydroCyan
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.PressStartFontFamily
import com.example.ui.theme.SatireAmber
import com.example.ui.theme.SatireYellow
import com.example.ui.theme.SpaceMonoFontFamily
import com.example.ui.theme.UrbanSurface

@Composable
fun GameHud(
    state: GameUiSnapshot,
    onSelectAmmo: (AmmoType) -> Unit,
    onPause: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // Slim single-row landscape HUD bar so the action playfield stays huge!
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(UrbanSurface.copy(alpha = 0.88f))
                .border(2.dp, InkBlack, RoundedCornerShape(10.dp))
                .padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Hearts
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                repeat(state.maxHp) { i ->
                    Icon(
                        imageVector = if (i < state.hp) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (i < state.hp) "Vida" else "Vida perdida",
                        tint = if (i < state.hp) AlertRed else MutedSlate.copy(alpha = 0.45f),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Permanent WATER BAR
            WaterLevelBar(
                water = state.water,
                maxWater = state.maxWater,
                isEmptyWarning = state.waterEmptyWarning,
                modifier = Modifier.weight(1.25f),
            )

            // Compact inline ammo selector (equipped weapons from Casillero, up to 3)
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                state.equippedWeapons.take(3).forEach { ammo ->
                    val selected = state.selectedAmmo == ammo
                    val affordable = state.water >= ammo.waterCost
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .testTag("ammo_${ammo.name.lowercase()}")
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (selected) Color(ammo.bubbleColorHex) else InkBlack.copy(alpha = 0.55f))
                            .border(1.5.dp, if (selected) PaperWhite else Color(ammo.bubbleColorHex).copy(alpha = 0.5f), RoundedCornerShape(7.dp))
                            .clickable { onSelectAmmo(ammo) }
                            .padding(horizontal = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = ammo.shortLabel,
                                fontFamily = PressStartFontFamily,
                                fontSize = 6.5.sp,
                                color = if (selected) InkBlack else if (affordable) PaperWhite else MutedSlate,
                                maxLines = 1,
                            )
                            Text(
                                text = "${ammo.waterCost}L",
                                fontFamily = SpaceMonoFontFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) InkBlack else if (affordable) HydroBright else AlertRed,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Level/Wave + Enemy count + Score
            Column(horizontalAlignment = Alignment.End) {
                val chapter = ChapterCatalog.chapterForLevel(state.currentLevelIndex)
                val localLevel = (state.currentLevelIndex - chapter.startIndex + 1).coerceIn(1, chapter.count)
                Text(
                    text = if (state.gameMode == GameMode.INFINITE) "OLEADA ${state.infiniteWave}" else "NV $localLevel/${chapter.count}",
                    fontFamily = PressStartFontFamily,
                    fontSize = 7.sp,
                    color = if (state.gameMode == GameMode.INFINITE) SatireYellow else HydroBright,
                    maxLines = 1,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = "${state.score} · E:${state.enemiesRemaining}",
                        fontFamily = SpaceMonoFontFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = PaperWhite,
                        maxLines = 1,
                    )
                    Icon(Icons.Default.MonetizationOn, contentDescription = "Monedas", tint = SatireYellow, modifier = Modifier.size(12.dp))
                    Text(
                        text = "${state.coins}",
                        fontFamily = SpaceMonoFontFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = SatireYellow,
                        maxLines = 1,
                    )
                }
            }

            // Mute + Pause (48dp touch targets)
            IconButton(onClick = onToggleMute, modifier = Modifier.testTag("hud_mute_button")) {
                Icon(
                    imageVector = if (state.muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (state.muted) "Activar sonido" else "Silenciar",
                    tint = PaperWhite,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(onClick = onPause, modifier = Modifier.testTag("hud_pause_button")) {
                Icon(
                    imageVector = Icons.Default.Pause,
                    contentDescription = "Pausar juego",
                    tint = PaperWhite,
                    modifier = Modifier.size(22.dp),
                )
            }
        }

        // Boss health bar across top center
        if (state.isBossLevel && state.bossHp > 0) {
            Row(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .fillMaxWidth(0.55f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(InkBlack.copy(alpha = 0.85f))
                    .border(2.dp, SatireAmber, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = state.bossName,
                    fontFamily = PressStartFontFamily,
                    fontSize = 6.5.sp,
                    color = SatireYellow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF334155)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth((state.bossHp.toFloat() / state.bossMaxHp).coerceIn(0f, 1f))
                            .background(SatireAmber),
                    )
                }
                Spacer(Modifier.width(2.dp))
                Text(
                    text = "${state.bossHp}",
                    fontFamily = SpaceMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = PaperWhite,
                )
            }
        }
    }
}

@Composable
private fun WaterLevelBar(
    water: Int,
    maxWater: Int,
    isEmptyWarning: Boolean,
    modifier: Modifier = Modifier,
) {
    val ratio = (water.toFloat() / maxWater.coerceAtLeast(1)).coerceIn(0f, 1f)
    val barColor by animateColorAsState(
        targetValue = when {
            water <= 0 || isEmptyWarning -> AlertRed
            ratio < 0.30f -> SatireAmber
            else -> HydroCyan
        },
        label = "water_color",
    )

    Row(
        modifier = modifier.testTag("water_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(Icons.Default.WaterDrop, contentDescription = "Agua restante", tint = barColor, modifier = Modifier.size(16.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(InkBlack)
                .border(1.5.dp, if (isEmptyWarning) AlertRed else HydroBright.copy(alpha = 0.65f), RoundedCornerShape(4.dp)),
        ) {
            Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(ratio).background(barColor))
            if (ratio > 0f) {
                Box(modifier = Modifier.fillMaxWidth(ratio).height(3.dp).background(Color.White.copy(alpha = 0.38f)))
            }
        }
        Text(
            text = if (water <= 0) "0L!" else "${water}L",
            fontFamily = PressStartFontFamily,
            fontSize = 7.5.sp,
            color = if (isEmptyWarning) AlertRed else HydroBright,
            maxLines = 1,
        )
    }
}
