package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.EnemyItemType
import com.example.game.ItemCatalog
import com.example.game.ItemCategory
import com.example.game.ItemRenderer
import com.example.ui.theme.HydroCyan
import com.example.ui.theme.InkBlack
import com.example.ui.theme.PaperWhite
import com.example.ui.theme.PressStartFontFamily
import com.example.ui.theme.SatireYellow
import com.example.ui.theme.SpaceMonoFontFamily
import com.example.ui.theme.UrbanElevated
import com.example.ui.theme.UrbanSurface

@Composable
fun AlmanaqueObjetosGrid(
    onSelectItem: (EnemyItemType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val grouped = remember { ItemCatalog.groupedByCategory() }
    val anim = rememberInfiniteTransition(label = "item_grid_anim")
    val animTime by anim.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "item_grid_time",
    )

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 124.dp),
        contentPadding = PaddingValues(bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier,
    ) {
        grouped.forEach { (category, itemsList) ->
            item(
                key = "item_header_${category.name}",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                ItemCategoryHeader(category = category, count = itemsList.size)
            }
            items(itemsList, key = { it.name }) { item ->
                val accent = Color(item.accentHex)
                val multText = if (item.hpMultiplier > 0f) {
                    val formatted = if (item.hpMultiplier % 1f == 0f) "${item.hpMultiplier.toInt()}x" else "${item.hpMultiplier}x"
                    "VIDA $formatted"
                } else {
                    "APOYO"
                }
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.verticalGradient(listOf(UrbanElevated, Color(item.category.badgeBgHex).copy(alpha = 0.5f))),
                        )
                        .border(2.dp, accent.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                        .clickable { onSelectItem(item) }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("almanaque_item_card_${item.name}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(InkBlack.copy(alpha = 0.65f))
                            .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.size(56.dp)) {
                            ItemRenderer.drawItem3D(
                                scope = this,
                                type = item,
                                cx = size.width / 2f,
                                cy = size.height / 2f,
                                size = size.minDimension * 0.78f,
                                damageStage = 0,
                                time = animTime,
                                facingRight = true,
                                openProgress = if (item == EnemyItemType.CAJA_PROTECCIONES) (kotlin.math.sin(animTime * 2f) * 0.5f + 0.5f) else 0f,
                            )
                        }
                    }
                    Text(
                        text = item.displayName,
                        fontFamily = SpaceMonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PaperWhite,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        lineHeight = 12.sp,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(accent.copy(alpha = 0.22f))
                            .border(1.dp, accent, RoundedCornerShape(5.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = multText,
                            fontFamily = PressStartFontFamily,
                            fontSize = 5.5.sp,
                            color = accent,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AlmanaqueItemDetailModal(
    item: EnemyItemType,
    sampleAvatarBitmap: androidx.compose.ui.graphics.ImageBitmap? = null,
    onDismiss: () -> Unit,
) {
    var previewStage by remember(item) { mutableIntStateOf(0) }
    var showOnEnemy by remember(item) { androidx.compose.runtime.mutableStateOf(false) }
    val accent = Color(item.accentHex)
    val anim = rememberInfiniteTransition(label = "item_detail_anim")
    val animTime by anim.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "item_detail_time",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(InkBlack.copy(alpha = 0.76f))
            .clickable { onDismiss() }
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 690.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(UrbanSurface)
                .border(3.dp, accent, RoundedCornerShape(16.dp))
                .clickable(enabled = false) {}
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Left: big live 3D model preview + "VER EN ENEMIGO" toggle + damage state toggles (100% / 67% / 33%)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.radialGradient(listOf(accent.copy(alpha = 0.25f), InkBlack)),
                        )
                        .border(2.5.dp, accent, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(134.dp)) {
                        val openProg = if (item == EnemyItemType.CAJA_PROTECCIONES) (kotlin.math.sin(animTime * 2f) * 0.5f + 0.5f) else 0f
                        if (showOnEnemy) {
                            val isTallHeadgear = item == EnemyItemType.CONO
                            val enemyW = size.minDimension * (if (isTallHeadgear) 0.44f else 0.48f)
                            val radius = enemyW / 2f
                            val isFlightAbove = item == EnemyItemType.GLOBOS || item == EnemyItemType.DRON || item == EnemyItemType.HELICE
                            val enemyCx = size.width * (if (item == EnemyItemType.ESCUDO_ANTIDISTURBIOS) 0.42f else if (item == EnemyItemType.JETPACK) 0.56f else 0.50f)
                            val enemyCy = size.height * (if (isFlightAbove) 0.68f else if (isTallHeadgear) 0.70f else 0.60f)
                            val att = ItemRenderer.enemyAttachmentFor(item, radius, enemyW, facingRight = true)

                            if (att.behindEnemy) {
                                ItemRenderer.drawItem3D(
                                    scope = this,
                                    type = item,
                                    cx = enemyCx + att.offsetX,
                                    cy = enemyCy + att.offsetY,
                                    size = att.size,
                                    damageStage = previewStage,
                                    time = animTime,
                                    facingRight = true,
                                    openProgress = openProg,
                                    inWorldOnEnemy = true,
                                )
                            }

                            // Sample circular enemy avatar
                            drawCircle(InkBlack, radius = radius + 4f, center = androidx.compose.ui.geometry.Offset(enemyCx, enemyCy))
                            drawCircle(Color(0xFFFB923C), radius = radius + 2f, center = androidx.compose.ui.geometry.Offset(enemyCx, enemyCy))
                            if (sampleAvatarBitmap != null) {
                                val px = (radius * 2f).toInt()
                                drawImage(
                                    image = sampleAvatarBitmap,
                                    dstOffset = androidx.compose.ui.unit.IntOffset((enemyCx - radius).toInt(), (enemyCy - radius).toInt()),
                                    dstSize = androidx.compose.ui.unit.IntSize(px, px),
                                )
                            } else {
                                drawCircle(Color(0xFF4ADE80), radius = radius, center = androidx.compose.ui.geometry.Offset(enemyCx, enemyCy))
                            }

                            if (!att.behindEnemy) {
                                ItemRenderer.drawItem3D(
                                    scope = this,
                                    type = item,
                                    cx = enemyCx + att.offsetX,
                                    cy = enemyCy + att.offsetY,
                                    size = att.size,
                                    damageStage = previewStage,
                                    time = animTime,
                                    facingRight = true,
                                    openProgress = openProg,
                                    inWorldOnEnemy = true,
                                )
                            }
                        } else {
                            ItemRenderer.drawItem3D(
                                scope = this,
                                type = item,
                                cx = size.width / 2f,
                                cy = size.height / 2f,
                                size = size.minDimension * 0.72f,
                                damageStage = previewStage,
                                time = animTime,
                                facingRight = true,
                                openProgress = openProg,
                            )
                        }
                    }
                }

                // Toggle to inspect how the object fits on an enemy!
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (showOnEnemy) HydroCyan else UrbanElevated)
                        .border(1.5.dp, if (showOnEnemy) InkBlack else HydroCyan.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                        .clickable { showOnEnemy = !showOnEnemy }
                        .padding(horizontal = 10.dp)
                        .testTag("item_preview_toggle_enemy"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (showOnEnemy) "SOLO OBJETO" else "VER EN ENEMIGO",
                        fontFamily = PressStartFontFamily,
                        fontSize = 5.5.sp,
                        color = if (showOnEnemy) InkBlack else HydroCyan,
                    )
                }

                if (item != EnemyItemType.CAJA_PROTECCIONES) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(0 to "100%", 1 to "67%", 2 to "33%").forEach { (stage, lbl) ->
                            val active = previewStage == stage
                            Box(
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) accent else UrbanElevated)
                                    .border(1.5.dp, if (active) InkBlack else accent.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .clickable { previewStage = stage }
                                    .padding(horizontal = 8.dp)
                                    .testTag("item_stage_$stage"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = lbl,
                                    fontFamily = PressStartFontFamily,
                                    fontSize = 6.sp,
                                    color = if (active) InkBlack else PaperWhite,
                                )
                            }
                        }
                    }
                }
            }

            // Right: name, badges, stats, mechanics, humorous lore
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.displayName,
                        fontFamily = PressStartFontFamily,
                        fontSize = 10.sp,
                        color = SatireYellow,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("item_detail_close")) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = PaperWhite)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatChip(
                        text = if (item.isSpecial) "★ ESPECIAL" else "PROTECCIÓN",
                        color = if (item.isSpecial) Color(0xFF2DD4BF) else accent,
                    )
                    StatChip(
                        text = if (item.hpMultiplier > 0f) "MULT: ${item.hpMultiplier}x" else "SIN VIDA EXTRA",
                        color = SatireYellow,
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(UrbanElevated)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Durabilidad: ${item.durabilityLabel}",
                        fontFamily = SpaceMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                    )
                    Text(
                        text = "Habilidad: ${item.specialAbility}",
                        fontFamily = SpaceMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (item.isSpecial) Color(0xFF2DD4BF) else PaperWhite.copy(alpha = 0.85f),
                    )
                    Text(
                        text = item.howItWorks,
                        fontFamily = SpaceMonoFontFamily,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        color = PaperWhite.copy(alpha = 0.9f),
                    )
                    Text(
                        text = item.description,
                        fontFamily = SpaceMonoFontFamily,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = SatireYellow.copy(alpha = 0.95f),
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = HydroCyan, contentColor = InkBlack),
                        modifier = Modifier.height(48.dp).testTag("item_detail_ok"),
                    ) {
                        Text("CERRAR", fontFamily = PressStartFontFamily, fontSize = 8.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemCategoryHeader(
    category: ItemCategory,
    count: Int,
) {
    val accent = Color(category.accentHex)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(category.badgeBgHex).copy(alpha = 0.9f))
            .border(1.5.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = category.title,
            fontFamily = PressStartFontFamily,
            fontSize = 7.5.sp,
            color = accent,
            maxLines = 1,
        )
        Text(
            text = "$count objetos",
            fontFamily = SpaceMonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = PaperWhite.copy(alpha = 0.88f),
            maxLines = 1,
        )
    }
}

@Composable
private fun StatChip(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.18f))
            .border(1.5.dp, color, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            fontFamily = SpaceMonoFontFamily,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = color,
        )
    }
}
