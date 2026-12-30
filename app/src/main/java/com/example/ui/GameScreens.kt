package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.ChapterCatalog
import com.example.game.ChapterId
import com.example.game.GameMode
import com.example.game.GameUiSnapshot
import com.example.game.LevelCatalog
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
import com.example.ui.theme.UrbanElevated
import com.example.ui.theme.UrbanNight
import com.example.ui.theme.UrbanSurface
import com.example.ui.theme.VictoryLime

@Composable
fun TitleOverlay(
    state: GameUiSnapshot,
    onStoryMode: () -> Unit,
    onInfiniteMode: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenAlmanac: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(UrbanNight.copy(alpha = 0.36f))
            .padding(horizontal = 24.dp, vertical = 14.dp),
    ) {
        // Landscape two-column title card
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 690.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(UrbanSurface.copy(alpha = 0.90f))
                .border(3.dp, InkBlack, RoundedCornerShape(16.dp))
                .padding(horizontal = 22.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Left column: pure Edificio Criticas artwork + title
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.edificio_criticas),
                    contentDescription = "Edificio Críticas",
                    modifier = Modifier.size(width = 76.dp, height = 102.dp),
                )
                Text(
                    text = "EDIFICIO CRÍTICAS",
                    fontFamily = PressStartFontFamily,
                    fontSize = 14.sp,
                    color = PaperWhite,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "LA BATALLA DEL AGUA",
                    fontFamily = PressStartFontFamily,
                    fontSize = 8.sp,
                    color = HydroCyan,
                    textAlign = TextAlign.Center,
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(InkBlack.copy(alpha = 0.55f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = SatireYellow, modifier = Modifier.size(14.dp))
                        Text("${state.highScore}", fontFamily = SpaceMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SatireYellow)
                    }
                    if (state.infiniteModeUnlocked) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Default.AllInclusive, contentDescription = null, tint = HydroBright, modifier = Modifier.size(14.dp))
                            Text("OL.${state.bestInfiniteWave}", fontFamily = SpaceMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HydroBright)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Default.MonetizationOn, contentDescription = "Monedas", tint = SatireAmber, modifier = Modifier.size(14.dp))
                        Text("${state.coins}", fontFamily = SpaceMonoFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SatireAmber)
                    }
                }
            }

            // Right column: Modo Historia, Modo Infinito, Almanaque + Configuración
            Column(
                modifier = Modifier.weight(1.1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onStoryMode,
                    colors = ButtonDefaults.buttonColors(containerColor = HydroCyan, contentColor = InkBlack),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .border(2.5.dp, InkBlack, RoundedCornerShape(10.dp))
                        .testTag("story_mode_button"),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(6.dp))
                    Column(horizontalAlignment = Alignment.Start) {
                        Text("MODO HISTORIA", fontFamily = PressStartFontFamily, fontSize = 9.sp, maxLines = 1)
                        Text("11 capítulos · 105 niveles", fontFamily = SpaceMonoFontFamily, fontSize = 10.sp, maxLines = 1)
                    }
                }

                val infUnlocked = state.infiniteModeUnlocked
                Button(
                    onClick = onInfiniteMode,
                    enabled = infUnlocked,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SatireAmber,
                        contentColor = InkBlack,
                        disabledContainerColor = UrbanElevated.copy(alpha = 0.88f),
                        disabledContentColor = MutedSlate,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .border(2.5.dp, if (infUnlocked) InkBlack else MutedSlate.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .testTag("infinite_mode_button"),
                ) {
                    Icon(
                        imageVector = if (infUnlocked) Icons.Default.AllInclusive else Icons.Default.Lock,
                        contentDescription = if (infUnlocked) null else "Modo Infinito bloqueado",
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Column(horizontalAlignment = Alignment.Start) {
                        Text("MODO INFINITO", fontFamily = PressStartFontFamily, fontSize = 9.sp, maxLines = 1)
                        Text(
                            text = if (infUnlocked) "Oleadas cada vez más duras" else "Vence a YouTube para abrir",
                            fontFamily = SpaceMonoFontFamily,
                            fontSize = 10.sp,
                            maxLines = 1,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Button(
                        onClick = onOpenShop,
                        colors = ButtonDefaults.buttonColors(containerColor = SatireYellow, contentColor = InkBlack),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.05f)
                            .height(50.dp)
                            .border(2.5.dp, InkBlack, RoundedCornerShape(10.dp))
                            .testTag("shop_button"),
                    ) {
                        Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("TIENDA", fontFamily = PressStartFontFamily, fontSize = 6.5.sp, maxLines = 1)
                    }

                    Button(
                        onClick = onOpenAlmanac,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED), contentColor = PaperWhite),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1.05f)
                            .height(50.dp)
                            .border(2.5.dp, InkBlack, RoundedCornerShape(10.dp))
                            .testTag("almanac_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("ALMANAQUE", fontFamily = PressStartFontFamily, fontSize = 6.sp, maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(0.9f)
                            .height(50.dp)
                            .testTag("settings_button"),
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = PaperWhite, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("AJUSTES", fontFamily = PressStartFontFamily, fontSize = 6.sp, color = PaperWhite, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsOverlay(
    state: GameUiSnapshot,
    onVolumeChange: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleRagdoll: () -> Unit,
    onTestSound: () -> Unit,
    onOpacityChange: (Float) -> Unit,
    onResetRecords: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(UrbanNight.copy(alpha = 0.88f))
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(UrbanSurface)
                .border(3.dp, HydroCyan, RoundedCornerShape(16.dp))
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = PaperWhite)
                }
                Text("CONFIGURACIÓN", fontFamily = PressStartFontFamily, fontSize = 12.sp, color = HydroCyan)
            }

            // Mute toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(UrbanElevated)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = if (state.muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = if (state.muted) AlertRed else HydroCyan,
                    )
                    Text("Sonido SFX", fontFamily = SpaceMonoFontFamily, fontSize = 13.sp, color = PaperWhite, fontWeight = FontWeight.Bold)
                }
                Switch(
                    checked = !state.muted,
                    onCheckedChange = { onToggleMute() },
                    colors = SwitchDefaults.colors(checkedTrackColor = HydroCyan),
                    modifier = Modifier.testTag("settings_mute_switch"),
                )
            }

            // Music soundtrack toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(UrbanElevated)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = if (state.musicEnabled && !state.muted) VictoryLime else MutedSlate,
                    )
                    Column {
                        Text("Música de fondo", fontFamily = SpaceMonoFontFamily, fontSize = 13.sp, color = PaperWhite, fontWeight = FontWeight.Bold)
                        Text("Soundtracks chiptune por capítulo y jefes", fontFamily = SpaceMonoFontFamily, fontSize = 10.sp, color = MutedSlate)
                    }
                }
                Switch(
                    checked = state.musicEnabled,
                    onCheckedChange = { onToggleMusic() },
                    colors = SwitchDefaults.colors(checkedTrackColor = VictoryLime),
                    modifier = Modifier.testTag("settings_music_switch"),
                )
            }

            // Ragdoll debris toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(UrbanElevated)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text("Ragdoll al eliminar", fontFamily = SpaceMonoFontFamily, fontSize = 13.sp, color = PaperWhite, fontWeight = FontWeight.Bold)
                    Text("Pedazos que rebotan y caen del mapa", fontFamily = SpaceMonoFontFamily, fontSize = 10.sp, color = MutedSlate)
                }
                Switch(
                    checked = state.ragdollEnabled,
                    onCheckedChange = { onToggleRagdoll() },
                    colors = SwitchDefaults.colors(checkedTrackColor = SatireAmber),
                    modifier = Modifier.testTag("settings_ragdoll_switch"),
                )
            }

            // Volume slider
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(UrbanElevated)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Volumen: ${state.volumePercent}%", fontFamily = SpaceMonoFontFamily, fontSize = 12.sp, color = PaperWhite, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = onTestSound, modifier = Modifier.height(48.dp).testTag("settings_test_sound")) {
                        Text("PROBAR", fontFamily = PressStartFontFamily, fontSize = 7.sp, color = HydroBright)
                    }
                }
                Slider(
                    value = state.volumePercent.toFloat(),
                    onValueChange = { onVolumeChange(it.toInt()) },
                    valueRange = 0f..100f,
                    colors = SliderDefaults.colors(thumbColor = HydroCyan, activeTrackColor = HydroCyan),
                    modifier = Modifier.testTag("settings_volume_slider"),
                )
            }

            // Controls opacity slider
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(UrbanElevated)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "Opacidad de controles: ${(state.controlsOpacity * 100).toInt()}%",
                    fontFamily = SpaceMonoFontFamily,
                    fontSize = 12.sp,
                    color = PaperWhite,
                    fontWeight = FontWeight.Bold,
                )
                Slider(
                    value = state.controlsOpacity,
                    onValueChange = onOpacityChange,
                    valueRange = 0.40f..1.0f,
                    colors = SliderDefaults.colors(thumbColor = SatireAmber, activeTrackColor = SatireAmber),
                    modifier = Modifier.testTag("settings_opacity_slider"),
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onResetRecords,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("settings_reset_records"),
                ) {
                    Text("BORRAR RÉCORDS", fontFamily = PressStartFontFamily, fontSize = 7.sp, color = AlertRed, maxLines = 1)
                }
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = HydroCyan, contentColor = InkBlack),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("settings_done"),
                ) {
                    Text("LISTO", fontFamily = PressStartFontFamily, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
fun LevelSelectOverlay(
    state: GameUiSnapshot,
    onSelectChapter: (ChapterId) -> Unit,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeChapter = ChapterCatalog.infoFor(state.selectedChapter)
    val chapterLevels = LevelCatalog.levels.filter { it.chapterId == activeChapter.id }
    val chapterAccent = Color(activeChapter.id.accentHex)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(UrbanNight.copy(alpha = 0.94f))
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 860.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("level_select_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = PaperWhite)
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${activeChapter.displayName.uppercase()} · ${chapterLevels.size} NIVELES",
                        fontFamily = PressStartFontFamily,
                        fontSize = 11.sp,
                        color = chapterAccent,
                        maxLines = 1,
                    )
                }
                Text(
                    text = activeChapter.subtitle,
                    fontFamily = SpaceMonoFontFamily,
                    fontSize = 10.sp,
                    color = MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Horizontal Chapter Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ChapterCatalog.chapters.forEach { ch ->
                    val isSelected = ch.id == state.selectedChapter
                    val chUnlocked = ch.startIndex <= state.unlockedLevel
                    val chStars = (ch.startIndex until (ch.startIndex + ch.count)).sumOf { state.levelStars.getOrElse(it) { 0 } }
                    val maxStars = ch.count * 3
                    val accent = Color(ch.id.accentHex)
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) accent else if (chUnlocked) UrbanElevated else UrbanSurface.copy(alpha = 0.6f))
                            .border(2.dp, if (isSelected) InkBlack else accent.copy(alpha = if (chUnlocked) 0.7f else 0.25f), RoundedCornerShape(10.dp))
                            .clickable { onSelectChapter(ch.id) }
                            .padding(horizontal = 12.dp)
                            .testTag("chapter_tab_${ch.id.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                if (!chUnlocked) {
                                    Icon(Icons.Default.Lock, contentDescription = "Capítulo bloqueado", tint = MutedSlate, modifier = Modifier.size(11.dp))
                                }
                                Text(
                                    text = ch.id.shortName,
                                    fontFamily = PressStartFontFamily,
                                    fontSize = 7.sp,
                                    color = if (isSelected) InkBlack else if (chUnlocked) PaperWhite else MutedSlate,
                                    maxLines = 1,
                                )
                            }
                            Text(
                                text = "★ $chStars/$maxStars",
                                fontFamily = SpaceMonoFontFamily,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) InkBlack.copy(alpha = 0.8f) else SatireYellow,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // Clean 5-column level grid (5x1 for Tutorial, 5x2 for each 10-level chapter)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                chapterLevels.chunked(5).forEach { rowLevels ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowLevels.forEach { lvl ->
                            val unlocked = lvl.index <= state.unlockedLevel
                            val stars = state.levelStars.getOrElse(lvl.index) { 0 }
                            val cardBg = when {
                                lvl.isBossLevel && unlocked -> Color(0xFF3B1D5E)
                                lvl.isMiniBossLevel && unlocked -> Color(0xFF0E3A4A)
                                unlocked -> UrbanElevated
                                else -> UrbanSurface.copy(alpha = 0.55f)
                            }
                            val cardBorder = when {
                                lvl.isBossLevel && unlocked -> SatireYellow
                                lvl.isMiniBossLevel && unlocked -> HydroCyan
                                unlocked -> chapterAccent.copy(alpha = 0.85f)
                                else -> InkBlack
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(106.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(cardBg)
                                    .border(2.5.dp, cardBorder, RoundedCornerShape(12.dp))
                                    .clickable(enabled = unlocked) { onSelectLevel(lvl.index) }
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                                    .testTag("level_card_${lvl.index + 1}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = when {
                                        lvl.isBossLevel -> "👑 JEFE"
                                        lvl.isMiniBossLevel -> "⚔ SUB-JEFE"
                                        else -> "NIVEL ${lvl.levelInChapter}"
                                    },
                                    fontFamily = PressStartFontFamily,
                                    fontSize = 6.5.sp,
                                    color = when {
                                        !unlocked -> MutedSlate
                                        lvl.isBossLevel -> SatireYellow
                                        lvl.isMiniBossLevel -> HydroCyan
                                        else -> chapterAccent
                                    },
                                    maxLines = 1,
                                )
                                Text(
                                    text = lvl.title.substringAfter("· ").substringAfter(". "),
                                    fontFamily = SpaceMonoFontFamily,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (unlocked) PaperWhite else MutedSlate.copy(alpha = 0.6f),
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (!unlocked) {
                                    Icon(Icons.Default.Lock, contentDescription = "Bloqueado", tint = MutedSlate, modifier = Modifier.size(18.dp))
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        repeat(3) { s ->
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = if (s < stars) SatireYellow else MutedSlate.copy(alpha = 0.35f),
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        // Keep row aligned if fewer than 5 items
                        repeat(5 - rowLevels.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PauseOverlay(
    onResume: () -> Unit,
    onRetry: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalCardOverlay(title = "PAUSA", titleColor = HydroCyan, modifier = modifier) {
        Button(
            onClick = onResume,
            colors = ButtonDefaults.buttonColors(containerColor = HydroCyan, contentColor = InkBlack),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pause_resume"),
        ) {
            Text("CONTINUAR", fontFamily = PressStartFontFamily, fontSize = 10.sp)
        }
        OutlinedButton(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pause_retry"),
        ) {
            Text("REINICIAR", fontFamily = PressStartFontFamily, fontSize = 9.sp, color = PaperWhite)
        }
        OutlinedButton(
            onClick = onHome,
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pause_home"),
        ) {
            Text("VOLVER AL MENÚ", fontFamily = PressStartFontFamily, fontSize = 9.sp, color = MutedSlate)
        }
    }
}

@Composable
fun ResultOverlay(
    isVictory: Boolean,
    isFinalVictory: Boolean,
    state: GameUiSnapshot,
    onPrimary: () -> Unit,
    onRevive: () -> Unit,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val headline = when {
        isFinalVictory -> "¡VICTORIA TOTAL!"
        isVictory -> "¡NIVEL SUPERADO!"
        else -> "DERROTA"
    }
    val headlineColor = when {
        isFinalVictory -> SatireYellow
        isVictory -> VictoryLime
        else -> AlertRed
    }

    ModalCardOverlay(title = headline, titleColor = headlineColor, modifier = modifier) {
        if (isVictory) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { s ->
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = if (s < state.starsEarned) SatireYellow else MutedSlate.copy(alpha = 0.35f),
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Text(
                text = if (isFinalVictory) "¡Dominaste los 11 capítulos de internet!" else "Hilo cerrado con éxito.",
                fontFamily = SpaceMonoFontFamily,
                fontSize = 12.sp,
                color = PaperWhite,
                textAlign = TextAlign.Center,
            )
        } else {
            Text(
                text = state.failureReason.ifEmpty { "Los comentarios y stickers fueron demasiado." },
                fontFamily = SpaceMonoFontFamily,
                fontSize = 11.5.sp,
                color = PaperWhite,
                textAlign = TextAlign.Center,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(InkBlack.copy(alpha = 0.6f))
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            StatChip("PUNTOS", "${state.score}", SatireYellow)
            StatChip("MONEDAS", "+${state.coinsEarnedInRun}", SatireAmber)
            if (state.gameMode == GameMode.INFINITE) {
                StatChip("OLEADA", "${state.infiniteWave}", HydroCyan)
            } else {
                StatChip("AGUA", "${state.water}L", HydroCyan)
            }
            val acc = if (state.shotsFired > 0) (state.shotsHit * 100 / state.shotsFired).coerceIn(0, 100) else 0
            StatChip("TINO", "$acc%", VictoryLime)
        }

        if (!isVictory) {
            // Exact 3 options on Game Over: Volver a jugar | Revivir | Volver al menú
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onPrimary,
                    colors = ButtonDefaults.buttonColors(containerColor = AlertRed, contentColor = PaperWhite),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("result_replay"),
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("JUGAR", fontFamily = PressStartFontFamily, fontSize = 8.sp, maxLines = 1)
                }

                Button(
                    onClick = onRevive,
                    enabled = state.canRevive,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VictoryLime,
                        contentColor = InkBlack,
                        disabledContainerColor = Color(0xFF334155),
                        disabledContentColor = MutedSlate,
                    ),
                    modifier = Modifier.weight(1.15f).height(50.dp).testTag("result_revive"),
                ) {
                    Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("REVIVIR", fontFamily = PressStartFontFamily, fontSize = 8.sp, maxLines = 1)
                        Text(
                            text = if (state.canRevive) "1x Gratis" else "Usado",
                            fontFamily = SpaceMonoFontFamily,
                            fontSize = 9.sp,
                            maxLines = 1,
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onBackToMenu,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("result_menu"),
            ) {
                Icon(Icons.Default.Home, contentDescription = null, tint = PaperWhite, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("VOLVER AL MENÚ", fontFamily = PressStartFontFamily, fontSize = 8.5.sp, color = PaperWhite, maxLines = 1)
            }
        } else {
            Button(
                onClick = onPrimary,
                colors = ButtonDefaults.buttonColors(containerColor = VictoryLime, contentColor = InkBlack),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("result_primary"),
            ) {
                Icon(
                    imageVector = if (isFinalVictory) Icons.Default.Refresh else Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isFinalVictory) "VOLVER A JUGAR" else "SIGUIENTE NIVEL",
                    fontFamily = PressStartFontFamily,
                    fontSize = 9.5.sp,
                )
            }
            OutlinedButton(
                onClick = onBackToMenu,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("result_menu"),
            ) {
                Text("VOLVER AL MENÚ", fontFamily = PressStartFontFamily, fontSize = 8.5.sp, color = MutedSlate)
            }
        }
    }
}

@Composable
private fun ModalCardOverlay(
    title: String,
    titleColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(InkBlack.copy(alpha = 0.72f))
            .padding(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(UrbanSurface)
                .border(3.dp, titleColor, RoundedCornerShape(16.dp))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, fontFamily = PressStartFontFamily, fontSize = 14.sp, color = titleColor, textAlign = TextAlign.Center)
            content()
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontFamily = PressStartFontFamily, fontSize = 6.5.sp, color = MutedSlate)
        Spacer(Modifier.height(2.dp))
        Text(value, fontFamily = SpaceMonoFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
    }
}
