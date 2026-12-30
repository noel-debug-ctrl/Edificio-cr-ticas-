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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.game.AlmanaqueCatalog
import com.example.game.AlmanaqueEntry
import com.example.game.ChapterId
import com.example.game.EnemyAttackStyle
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

private enum class AlmanaqueTab { MELEE, RANGED, SPECIALS, OBJECTS }

@Composable
fun AlmanaqueScreen(
    avatarBitmaps: List<ImageBitmap>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableStateOf(AlmanaqueTab.MELEE) }
    var selectedEntry by remember { mutableStateOf<AlmanaqueEntry?>(null) }
    var selectedSpecial by remember { mutableStateOf<SpecialEnemyInfo?>(null) }
    var selectedItem by remember { mutableStateOf<com.example.game.EnemyItemType?>(null) }

    val meleeGroups = remember { AlmanaqueCatalog.groupedByChapter(EnemyAttackStyle.MELEE) }
    val rangedGroups = remember { AlmanaqueCatalog.groupedByChapter(EnemyAttackStyle.RANGED) }
    val meleeCount = remember { meleeGroups.sumOf { it.second.size } }
    val rangedCount = remember { rangedGroups.sumOf { it.second.size } }
    val specialCount = SpecialEnemyCatalog.entries.size
    val itemCount = remember { com.example.game.ItemCatalog.allEntries.size }
    val shownGroups = if (selectedTab == AlmanaqueTab.MELEE) meleeGroups else rangedGroups

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(UrbanNight.copy(alpha = 0.94f))
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
                .align(Alignment.Center),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Top bar with Back + Title + 2 Category Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("almanaque_back"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = PaperWhite)
                }

                Text(
                    text = "ALMANAQUE",
                    fontFamily = PressStartFontFamily,
                    fontSize = 12.sp,
                    color = SatireYellow,
                    maxLines = 1,
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AlmanaqueTabButton(
                        label = "⚔ MELEE ($meleeCount)",
                        selected = selectedTab == AlmanaqueTab.MELEE,
                        activeColor = Color(0xFFFB923C),
                        testTag = "almanaque_tab_melee",
                        onClick = { selectedTab = AlmanaqueTab.MELEE },
                    )
                    AlmanaqueTabButton(
                        label = "💬 RANGO ($rangedCount)",
                        selected = selectedTab == AlmanaqueTab.RANGED,
                        activeColor = HydroCyan,
                        testTag = "almanaque_tab_ranged",
                        onClick = { selectedTab = AlmanaqueTab.RANGED },
                    )
                    AlmanaqueTabButton(
                        label = "⚡ ESPECIAL ($specialCount)",
                        selected = selectedTab == AlmanaqueTab.SPECIALS,
                        activeColor = Color(0xFF10B981),
                        testTag = "almanaque_tab_specials",
                        onClick = { selectedTab = AlmanaqueTab.SPECIALS },
                    )
                    AlmanaqueTabButton(
                        label = "🛡 OBJETOS ($itemCount)",
                        selected = selectedTab == AlmanaqueTab.OBJECTS,
                        activeColor = SatireAmber,
                        testTag = "almanaque_tab_objects",
                        onClick = { selectedTab = AlmanaqueTab.OBJECTS },
                    )
                }
            }

            when (selectedTab) {
                AlmanaqueTab.OBJECTS -> AlmanaqueObjetosGrid(
                    onSelectItem = { selectedItem = it },
                    modifier = Modifier.weight(1f),
                )
                AlmanaqueTab.SPECIALS -> AlmanaqueEspecialesGrid(
                    avatarBitmaps = avatarBitmaps,
                    onSelectSpecial = { selectedSpecial = it },
                    modifier = Modifier.weight(1f),
                )
                else -> {
                // Grid of circular enemy profile cards grouped in map progression order
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 108.dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                shownGroups.forEach { (chapter, groupEntries) ->
                    item(
                        key = "header_${selectedTab.name}_${chapter.name}",
                        span = { GridItemSpan(maxLineSpan) },
                    ) {
                        ChapterSectionHeader(chapter = chapter, count = groupEntries.size)
                    }
                    items(groupEntries, key = { it.avatarIndex }) { entry ->
                        val bmp = avatarBitmaps.getOrNull(entry.avatarIndex)
                        val ringColor = if (entry.style == EnemyAttackStyle.MELEE) Color(0xFFFB923C) else HydroCyan
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(UrbanElevated)
                                .border(2.dp, Color(entry.chapterId.accentHex).copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                                .clickable { selectedEntry = entry }
                                .padding(horizontal = 6.dp, vertical = 8.dp)
                                .testTag("almanaque_card_${entry.avatarIndex}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .background(InkBlack)
                                    .border(2.5.dp, ringColor, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = entry.name,
                                        modifier = Modifier.size(54.dp),
                                    )
                                }
                            }
                            Text(
                                text = entry.name,
                                fontFamily = SpaceMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = PaperWhite,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = entry.chapterId.shortName,
                                fontFamily = PressStartFontFamily,
                                fontSize = 5.5.sp,
                                color = Color(entry.chapterId.accentHex),
                                maxLines = 1,
                            )
                        }
                    }
                }
                }
                }
            }
        }

        selectedSpecial?.let { sp ->
            AlmanaqueEspecialDetailModal(
                info = sp,
                avatarBitmaps = avatarBitmaps,
                onDismiss = { selectedSpecial = null },
            )
        }

        selectedItem?.let { item ->
            AlmanaqueItemDetailModal(
                item = item,
                sampleAvatarBitmap = avatarBitmaps.getOrNull(0),
                onDismiss = { selectedItem = null },
            )
        }

        // Detail modal showing funny description when an enemy card is tapped
        selectedEntry?.let { entry ->
            val bmp = avatarBitmaps.getOrNull(entry.avatarIndex)
            val styleColor = if (entry.style == EnemyAttackStyle.MELEE) Color(0xFFFB923C) else HydroCyan
            val styleLabel = if (entry.style == EnemyAttackStyle.MELEE) "⚔ CUERPO A CUERPO · STICKERS" else "💬 A DISTANCIA · COMENTARIOS"
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(InkBlack.copy(alpha = 0.72f))
                    .clickable { selectedEntry = null }
                    .padding(20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(UrbanSurface)
                        .border(3.dp, styleColor, RoundedCornerShape(16.dp))
                        .clickable(enabled = false) {}
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    // Left: big avatar + quote bubble
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .clip(CircleShape)
                                .background(InkBlack)
                                .border(4.dp, styleColor, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = entry.name,
                                    modifier = Modifier.size(108.dp),
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (entry.style == EnemyAttackStyle.MELEE) Color.White else styleColor)
                                .border(2.dp, InkBlack, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                text = entry.quote,
                                fontFamily = SpaceMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack,
                                maxLines = 1,
                            )
                        }
                    }

                    // Right: title, badges, funny lore description, close button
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
                                text = entry.name,
                                fontFamily = PressStartFontFamily,
                                fontSize = 11.sp,
                                color = SatireYellow,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = { selectedEntry = null },
                                modifier = Modifier.testTag("almanaque_detail_close"),
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = PaperWhite)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(styleColor.copy(alpha = 0.2f))
                                    .border(1.5.dp, styleColor, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                            ) {
                                Text(styleLabel, fontFamily = SpaceMonoFontFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = styleColor)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(entry.chapterId.badgeBgHex))
                                    .padding(horizontal = 7.dp, vertical = 3.dp),
                            ) {
                                Text(entry.chapterId.displayName, fontFamily = SpaceMonoFontFamily, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(entry.chapterId.accentHex))
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(UrbanElevated)
                                .padding(12.dp),
                        ) {
                            Text(
                                text = entry.description,
                                fontFamily = SpaceMonoFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = PaperWhite,
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Button(
                                onClick = { selectedEntry = null },
                                colors = ButtonDefaults.buttonColors(containerColor = HydroCyan, contentColor = InkBlack),
                                modifier = Modifier.height(48.dp).testTag("almanaque_detail_ok"),
                            ) {
                                Text("CERRAR", fontFamily = PressStartFontFamily, fontSize = 8.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChapterSectionHeader(
    chapter: ChapterId,
    count: Int,
) {
    val accent = Color(chapter.accentHex)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(chapter.badgeBgHex).copy(alpha = 0.85f))
            .border(1.5.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "${chapter.ordinal + 1}. ${chapter.displayName.uppercase()}",
            fontFamily = PressStartFontFamily,
            fontSize = 8.sp,
            color = accent,
            maxLines = 1,
        )
        Text(
            text = "$count perfiles",
            fontFamily = SpaceMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = PaperWhite.copy(alpha = 0.88f),
            maxLines = 1,
        )
    }
}

@Composable
private fun AlmanaqueTabButton(
    label: String,
    selected: Boolean,
    activeColor: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) activeColor else UrbanElevated)
            .border(2.dp, if (selected) InkBlack else MutedSlate.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontFamily = PressStartFontFamily,
            fontSize = 6.5.sp,
            color = if (selected) InkBlack else PaperWhite,
            maxLines = 1,
        )
    }
}
