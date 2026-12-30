package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.EnemyKind
import com.example.ui.theme.HydroBright
import com.example.ui.theme.InkBlack
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.PressStartFontFamily
import com.example.ui.theme.SatireAmber
import com.example.ui.theme.SatireYellow
import com.example.ui.theme.SpaceMonoFontFamily
import com.example.ui.theme.UrbanElevated
import com.example.ui.theme.UrbanSurface
import com.example.ui.theme.VictoryLime

data class SpecialEnemyInfo(
    val kind: EnemyKind,
    val badgeSymbol: String,
    val roleLabel: String,
    val sampleAvatarIdx: Int,
    val sampleQuote: String,
    val description: String,
    val tip: String,
)

object SpecialEnemyCatalog {
    val entries: List<SpecialEnemyInfo> = listOf(
        SpecialEnemyInfo(
            kind = EnemyKind.SNIPER,
            badgeSymbol = "◎",
            roleLabel = "LARGA DISTANCIA",
            sampleAvatarIdx = 12,
            sampleQuote = "TE LO EXPLICO SIN RESUMIR",
            description = "Apunta desde el otro lado del mapa con una mira láser roja de aviso y dispara frases larguísimas a gran velocidad.",
            tip = "Cuando veas la línea roja brillar, salta o muévete justo antes del disparo.",
        ),
        SpecialEnemyInfo(
            kind = EnemyKind.REBOTADOR,
            badgeSymbol = "↺",
            roleLabel = "3 REBOTES",
            sampleAvatarIdx = 18,
            sampleQuote = "¡BOING! OTRA VEZ",
            description = "Lanza burbujas verdes que rebotan hasta 3 veces contra las paredes, el techo y las plataformas antes de desaparecer.",
            tip = "No te fíes si el tiro pasa de largo: vigila el ángulo de rebote o atúrdelo con Mute.",
        ),
        SpecialEnemyInfo(
            kind = EnemyKind.LAGER,
            badgeSymbol = "⌛",
            roleLabel = "RALENTIZA · 0 DAÑO",
            sampleAvatarIdx = 26,
            sampleQuote = "PING 999ms",
            description = "Dispara burbujas moradas de lag que NO te quitan corazones, pero te vuelven lento durante unos segundos.",
            tip = "Derrótalo rápido si hay muchos enemigos juntos para no quedar atrapado en cámara lenta.",
        ),
        SpecialEnemyInfo(
            kind = EnemyKind.TANQUE,
            badgeSymbol = "▲",
            roleLabel = "MÁS VIDA",
            sampleAvatarIdx = 31,
            sampleQuote = "¡AGUANTA!",
            description = "Un enemigo enorme, lento y con aro metálico grueso. No tiene trucos raros: simplemente tiene muchísima vida base (12 HP).",
            tip = "Ideal para usar Dato, Rayo Verdad, Cañón Solar o Escopeta de Agua.",
        ),
    )
}

@Composable
fun AlmanaqueEspecialesGrid(
    avatarBitmaps: List<ImageBitmap>,
    onSelectSpecial: (SpecialEnemyInfo) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 180.dp),
        contentPadding = PaddingValues(bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        item(
            key = "specials_profile_note",
            span = { GridItemSpan(maxLineSpan) },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(UrbanElevated.copy(alpha = 0.85f))
                    .border(1.5.dp, SatireYellow.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("almanaque_specials_note"),
            ) {
                Text(
                    text = "ⓘ Los perfiles mostrados son solo ejemplo: pueden cambiar y no son fijos para siempre.",
                    fontFamily = SpaceMonoFontFamily,
                    fontSize = 10.5.sp,
                    color = SatireYellow,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        items(SpecialEnemyCatalog.entries, key = { it.kind.name }) { info ->
            val accent = Color(info.kind.accentColorHex)
            val bmp = avatarBitmaps.getOrNull(info.sampleAvatarIdx)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(UrbanElevated)
                    .border(2.5.dp, accent, RoundedCornerShape(14.dp))
                    .clickable { onSelectSpecial(info) }
                    .padding(12.dp)
                    .testTag("almanaque_special_${info.kind.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(InkBlack)
                            .border(if (info.kind == EnemyKind.TANQUE) 4.dp else 3.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = info.kind.displayName,
                                modifier = Modifier.size(58.dp),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(accent)
                            .border(2.dp, InkBlack, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = info.badgeSymbol,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PaperWhite,
                        )
                    }
                }

                Text(
                    text = info.kind.displayName,
                    fontFamily = PressStartFontFamily,
                    fontSize = 9.sp,
                    color = PaperWhite,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(accent.copy(alpha = 0.22f))
                        .border(1.dp, accent, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = info.roleLabel,
                        fontFamily = PressStartFontFamily,
                        fontSize = 5.5.sp,
                        color = accent,
                        maxLines = 1,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    SpecialMiniStat("VIDA", "${info.kind.maxHp}", VictoryLime)
                    SpecialMiniStat("PTS", "${info.kind.scoreValue}", SatireYellow)
                    SpecialMiniStat("MONEDA", "+1", SatireAmber)
                }
            }
        }
    }
}

@Composable
fun AlmanaqueEspecialDetailModal(
    info: SpecialEnemyInfo,
    avatarBitmaps: List<ImageBitmap>,
    onDismiss: () -> Unit,
) {
    val accent = Color(info.kind.accentColorHex)
    val bmp = avatarBitmaps.getOrNull(info.sampleAvatarIdx)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkBlack.copy(alpha = 0.74f))
            .clickable { onDismiss() }
            .padding(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(UrbanSurface)
                .border(3.dp, accent, RoundedCornerShape(16.dp))
                .clickable(enabled = false) {}
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Left: circular avatar + matching corner badge + sample bubble
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(modifier = Modifier.size(116.dp), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(112.dp)
                            .clip(CircleShape)
                            .background(InkBlack)
                            .border(if (info.kind == EnemyKind.TANQUE) 6.dp else 4.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = info.kind.displayName,
                                modifier = Modifier.size(104.dp),
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(accent)
                            .border(2.5.dp, InkBlack, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(info.badgeSymbol, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PaperWhite)
                    }
                }
                Box(
                    modifier = Modifier
                        .widthIn(max = 156.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent)
                        .border(2.dp, InkBlack, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = info.sampleQuote,
                        fontFamily = SpaceMonoFontFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (info.kind == EnemyKind.SNIPER || info.kind == EnemyKind.LAGER) PaperWhite else InkBlack,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = "Perfil de ejemplo: puede cambiar.",
                    fontFamily = SpaceMonoFontFamily,
                    fontSize = 9.sp,
                    color = MutedSlate,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 156.dp),
                )
            }

            // Right: name, stats, description, tip
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = info.kind.displayName.uppercase(),
                        fontFamily = PressStartFontFamily,
                        fontSize = 11.5.sp,
                        color = accent,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("almanaque_special_close")) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = PaperWhite)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(InkBlack.copy(alpha = 0.55f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    SpecialMiniStat("VIDA BASE", "${info.kind.maxHp}", VictoryLime)
                    SpecialMiniStat("PUNTOS", "${info.kind.scoreValue}", SatireYellow)
                    SpecialMiniStat("DAÑO", if (info.kind == EnemyKind.LAGER) "0 (LENTO)" else "1", HydroBright)
                }

                Text(
                    text = info.description,
                    fontFamily = SpaceMonoFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = PaperWhite,
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(UrbanElevated)
                        .border(1.5.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(9.dp))
                        .padding(10.dp),
                ) {
                    Text(
                        text = "Tip: ${info.tip}",
                        fontFamily = SpaceMonoFontFamily,
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp,
                        color = SatireYellow,
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = InkBlack),
                        modifier = Modifier.height(48.dp).testTag("almanaque_special_ok"),
                    ) {
                        Text("CERRAR", fontFamily = PressStartFontFamily, fontSize = 8.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecialMiniStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontFamily = PressStartFontFamily, fontSize = 5.sp, color = MutedSlate)
        Text(value, fontFamily = SpaceMonoFontFamily, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
