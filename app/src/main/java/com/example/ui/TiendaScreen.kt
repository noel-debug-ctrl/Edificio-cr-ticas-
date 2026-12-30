package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.AmmoType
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
import com.example.ui.theme.UrbanElevated
import com.example.ui.theme.UrbanNight
import com.example.ui.theme.UrbanSurface
import com.example.ui.theme.VictoryLime

@Composable
fun TiendaScreen(
    state: GameUiSnapshot,
    onBuyWeapon: (AmmoType) -> Unit,
    onEquipWeapon: (AmmoType) -> Unit,
    onUnequipWeapon: (AmmoType) -> Unit,
    onReplaceSlot: (Int, AmmoType) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableIntStateOf(0) } // 0 = TIENDA, 1 = CASILLERO
    var pendingReplaceWeapon by remember { mutableStateOf<AmmoType?>(null) }

    val displayedWeapons = remember(activeTab, state.ownedWeapons) {
        if (activeTab == 0) {
            AmmoType.entries.sortedBy { it.price }
        } else {
            AmmoType.entries.filter { it in state.ownedWeapons }.sortedBy { it.price }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(UrbanNight.copy(alpha = 0.94f))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 880.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Header: Back + Title + Tabs + Coin Balance
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("shop_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = PaperWhite)
                    }
                    Text(
                        text = if (activeTab == 0) "TIENDA" else "CASILLERO",
                        fontFamily = PressStartFontFamily,
                        fontSize = 11.sp,
                        color = SatireYellow,
                        maxLines = 1,
                    )
                }

                // Mode toggle tabs
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ShopTabChip(
                        label = "TIENDA",
                        icon = Icons.Default.Storefront,
                        selected = activeTab == 0,
                        accent = SatireYellow,
                        testTag = "shop_tab_store",
                        onClick = {
                            pendingReplaceWeapon = null
                            activeTab = 0
                        },
                    )
                    ShopTabChip(
                        label = "CASILLERO",
                        icon = Icons.Default.Inventory2,
                        selected = activeTab == 1,
                        accent = HydroCyan,
                        testTag = "shop_tab_locker",
                        onClick = {
                            pendingReplaceWeapon = null
                            activeTab = 1
                        },
                    )
                }

                // Coin balance pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(InkBlack)
                        .border(2.dp, SatireYellow, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("shop_coin_balance"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(Icons.Default.MonetizationOn, contentDescription = "Monedas", tint = SatireYellow, modifier = Modifier.size(18.dp))
                    Text(
                        text = "${state.coins}",
                        fontFamily = PressStartFontFamily,
                        fontSize = 10.sp,
                        color = SatireYellow,
                    )
                }
            }

            // Always-visible 3-Slot Locker strip (CASILLERO)
            LockerSlotsBar(
                equipped = state.equippedWeapons,
                pendingReplace = pendingReplaceWeapon,
                onSlotTap = { slotIdx ->
                    val pending = pendingReplaceWeapon
                    if (pending != null) {
                        onReplaceSlot(slotIdx, pending)
                        pendingReplaceWeapon = null
                    } else {
                        val weaponInSlot = state.equippedWeapons.getOrNull(slotIdx)
                        if (weaponInSlot != null && state.equippedWeapons.size > 1) {
                            onUnequipWeapon(weaponInSlot)
                        }
                    }
                },
                onCancelReplace = { pendingReplaceWeapon = null },
            )

            // Compact coin rules info bar when in TIENDA tab
            if (activeTab == 0) {
                Text(
                    text = "Gana monedas: +1 enemigo · +2 sub-jefe · +5 jefe · +10 mundo · Infinito +5 por oleada",
                    fontFamily = SpaceMonoFontFamily,
                    fontSize = 9.5.sp,
                    color = HydroBright,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(InkBlack.copy(alpha = 0.55f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }

            // Weapons grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 196.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
                items(displayedWeapons, key = { it.name }) { weapon ->
                    val owned = weapon in state.ownedWeapons
                    val slotIdx = state.equippedWeapons.indexOf(weapon)
                    val equipped = slotIdx >= 0
                    val canAfford = state.coins >= weapon.price

                    WeaponShopCard(
                        weapon = weapon,
                        owned = owned,
                        equippedSlot = if (equipped) slotIdx + 1 else null,
                        canUnequip = state.equippedWeapons.size > 1,
                        canAfford = canAfford,
                        isPendingReplace = pendingReplaceWeapon == weapon,
                        onBuy = { onBuyWeapon(weapon) },
                        onEquipOrUnequip = {
                            if (equipped) {
                                if (state.equippedWeapons.size > 1) onUnequipWeapon(weapon)
                            } else if (state.equippedWeapons.size < 3) {
                                onEquipWeapon(weapon)
                            } else {
                                pendingReplaceWeapon = if (pendingReplaceWeapon == weapon) null else weapon
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ShopTabChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(if (selected) accent else UrbanSurface, label = "shop_tab_bg")
    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(2.dp, if (selected) PaperWhite else accent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) InkBlack else accent, modifier = Modifier.size(16.dp))
        Text(
            text = label,
            fontFamily = PressStartFontFamily,
            fontSize = 7.5.sp,
            color = if (selected) InkBlack else PaperWhite,
            maxLines = 1,
        )
    }
}

@Composable
private fun LockerSlotsBar(
    equipped: List<AmmoType>,
    pendingReplace: AmmoType?,
    onSlotTap: (Int) -> Unit,
    onCancelReplace: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(UrbanSurface.copy(alpha = 0.94f))
            .border(
                2.dp,
                if (pendingReplace != null) SatireYellow else HydroCyan.copy(alpha = 0.65f),
                RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = if (pendingReplace != null) {
                    "ELIGE RANURA PARA ${pendingReplace.shortLabel}"
                } else {
                    "CASILLERO EQUIPADO (${equipped.size}/3)"
                },
                fontFamily = PressStartFontFamily,
                fontSize = 7.sp,
                color = if (pendingReplace != null) SatireYellow else HydroBright,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (pendingReplace != null) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .background(AlertRed.copy(alpha = 0.25f))
                        .border(1.dp, AlertRed, RoundedCornerShape(6.dp))
                        .clickable { onCancelReplace() }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("locker_cancel_replace"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Cancelar cambio", tint = PaperWhite, modifier = Modifier.size(12.dp))
                    Text("CANCELAR", fontFamily = PressStartFontFamily, fontSize = 5.5.sp, color = PaperWhite)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (slotIdx in 0 until 3) {
                val weapon = equipped.getOrNull(slotIdx)
                val accent = if (weapon != null) Color(weapon.bubbleColorHex) else MutedSlate.copy(alpha = 0.4f)
                val highlightReplace = pendingReplace != null
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (weapon != null) InkBlack.copy(alpha = 0.72f) else InkBlack.copy(alpha = 0.35f))
                        .border(
                            width = if (highlightReplace) 2.5.dp else 1.8.dp,
                            color = if (highlightReplace) SatireYellow else accent,
                            shape = RoundedCornerShape(9.dp),
                        )
                        .clickable(enabled = weapon != null || highlightReplace) { onSlotTap(slotIdx) }
                        .padding(horizontal = 8.dp)
                        .testTag("locker_slot_${slotIdx + 1}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (highlightReplace) SatireYellow else accent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${slotIdx + 1}",
                            fontFamily = PressStartFontFamily,
                            fontSize = 8.sp,
                            color = InkBlack,
                        )
                    }
                    if (weapon != null) {
                        WeaponIconCanvas(weapon = weapon, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = weapon.shortLabel,
                                fontFamily = PressStartFontFamily,
                                fontSize = 6.5.sp,
                                color = PaperWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (highlightReplace) "Cambiar" else "${weapon.waterCost}L · ${weapon.damage} daño",
                                fontFamily = SpaceMonoFontFamily,
                                fontSize = 8.5.sp,
                                color = if (highlightReplace) SatireYellow else MutedSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    } else {
                        Icon(Icons.Default.Add, contentDescription = "Ranura vacía", tint = MutedSlate, modifier = Modifier.size(16.dp))
                        Text("VACÍO", fontFamily = PressStartFontFamily, fontSize = 6.5.sp, color = MutedSlate)
                    }
                }
            }
        }
    }
}

@Composable
private fun WeaponShopCard(
    weapon: AmmoType,
    owned: Boolean,
    equippedSlot: Int?,
    canUnequip: Boolean,
    canAfford: Boolean,
    isPendingReplace: Boolean,
    onBuy: () -> Unit,
    onEquipOrUnequip: () -> Unit,
) {
    val accent = Color(weapon.bubbleColorHex)
    val borderColor = when {
        isPendingReplace -> SatireYellow
        equippedSlot != null -> VictoryLime
        owned -> accent.copy(alpha = 0.78f)
        canAfford -> SatireYellow.copy(alpha = 0.72f)
        else -> InkBlack
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(UrbanElevated)
            .border(2.2.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(10.dp)
            .testTag("weapon_card_${weapon.name.lowercase()}"),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.radialGradient(listOf(accent.copy(alpha = 0.35f), InkBlack)))
                    .border(1.8.dp, accent, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                WeaponIconCanvas(weapon = weapon, modifier = Modifier.size(34.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = weapon.displayName,
                    fontFamily = SpaceMonoFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = PaperWhite,
                    maxLines = 1,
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
                        text = weapon.badge,
                        fontFamily = PressStartFontFamily,
                        fontSize = 5.5.sp,
                        color = accent,
                        maxLines = 1,
                    )
                }
            }
        }

        Text(
            text = weapon.description,
            fontFamily = SpaceMonoFontFamily,
            fontSize = 9.5.sp,
            color = PaperWhite.copy(alpha = 0.85f),
            lineHeight = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        // Stats row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(7.dp))
                .background(InkBlack.copy(alpha = 0.55f))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            val dmgLabel = if (weapon.pelletCount > 1) "${weapon.damage}x${weapon.pelletCount}" else "${weapon.damage}"
            val rate = 1f / weapon.fireCooldown
            val rateLabel = String.format(java.util.Locale.US, "%.1f/s", rate)
            WeaponStatPill("DAÑO", dmgLabel, AlertRed)
            WeaponStatPill("AGUA", "${weapon.waterCost}L", HydroBright)
            WeaponStatPill("TIRO", rateLabel, VictoryLime)
        }

        // Primary action button (48dp touch target)
        when {
            !owned -> {
                Button(
                    onClick = onBuy,
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SatireAmber,
                        contentColor = InkBlack,
                        disabledContainerColor = Color(0xFF1E293B),
                        disabledContentColor = MutedSlate,
                    ),
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("buy_weapon_${weapon.name.lowercase()}"),
                ) {
                    Icon(
                        imageVector = if (canAfford) Icons.Default.MonetizationOn else Icons.Default.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (canAfford) "COMPRAR ${weapon.price}" else "${weapon.price} MONEDAS",
                        fontFamily = PressStartFontFamily,
                        fontSize = 7.sp,
                        maxLines = 1,
                    )
                }
            }
            equippedSlot != null -> {
                Button(
                    onClick = onEquipOrUnequip,
                    enabled = canUnequip,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VictoryLime,
                        contentColor = InkBlack,
                        disabledContainerColor = VictoryLime.copy(alpha = 0.55f),
                        disabledContentColor = InkBlack,
                    ),
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("equip_weapon_${weapon.name.lowercase()}"),
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (canUnequip) "EN USO #$equippedSlot · QUITAR" else "EN USO #$equippedSlot",
                        fontFamily = PressStartFontFamily,
                        fontSize = 6.5.sp,
                        maxLines = 1,
                    )
                }
            }
            else -> {
                Button(
                    onClick = onEquipOrUnequip,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPendingReplace) SatireYellow else HydroCyan,
                        contentColor = InkBlack,
                    ),
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("equip_weapon_${weapon.name.lowercase()}"),
                ) {
                    Text(
                        text = if (isPendingReplace) "ELIGE RANURA ARRIBA" else "EQUIPAR",
                        fontFamily = PressStartFontFamily,
                        fontSize = 7.sp,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun WeaponStatPill(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontFamily = PressStartFontFamily, fontSize = 5.sp, color = MutedSlate)
        Text(value, fontFamily = SpaceMonoFontFamily, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun WeaponIconCanvas(weapon: AmmoType, modifier: Modifier = Modifier) {
    val accent = Color(weapon.bubbleColorHex)
    val ink = InkBlack
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        when (weapon) {
            AmmoType.OBVIO -> {
                drawCircle(accent, w * 0.34f, Offset(cx, cy))
                drawCircle(ink, w * 0.34f, Offset(cx, cy), style = Stroke(2f))
                drawCircle(Color.White.copy(alpha = 0.7f), w * 0.11f, Offset(cx - w * 0.10f, cy - w * 0.10f))
            }
            AmmoType.DATO -> {
                val arrow = Path().apply {
                    moveTo(w * 0.14f, cy - h * 0.18f)
                    lineTo(w * 0.60f, cy - h * 0.18f)
                    lineTo(w * 0.60f, cy - h * 0.34f)
                    lineTo(w * 0.90f, cy)
                    lineTo(w * 0.60f, cy + h * 0.34f)
                    lineTo(w * 0.60f, cy + h * 0.18f)
                    lineTo(w * 0.14f, cy + h * 0.18f)
                    close()
                }
                drawPath(arrow, accent)
                drawPath(arrow, ink, style = Stroke(2f))
            }
            AmmoType.SILENCIO -> {
                drawCircle(accent, w * 0.34f, Offset(cx, cy))
                drawCircle(ink, w * 0.34f, Offset(cx, cy), style = Stroke(2f))
                drawLine(ink, Offset(cx - w * 0.18f, cy - h * 0.18f), Offset(cx + w * 0.18f, cy + h * 0.18f), 3.2f, StrokeCap.Round)
            }
            AmmoType.ESCOPETA -> {
                // 3-pellet fan burst
                listOf(Offset(w * 0.28f, cy) to w * 0.15f, Offset(w * 0.68f, cy - h * 0.24f) to w * 0.14f, Offset(w * 0.72f, cy) to w * 0.14f, Offset(w * 0.68f, cy + h * 0.24f) to w * 0.14f).forEach { (pt, r) ->
                    drawCircle(accent, r, pt)
                    drawCircle(ink, r, pt, style = Stroke(1.8f))
                }
            }
            AmmoType.HILO -> {
                // Rapid triple streak dashes
                listOf(0.28f, 0.50f, 0.72f).forEachIndexed { i, yFrac ->
                    val startX = w * (0.12f + i * 0.08f)
                    val endX = w * (0.70f + i * 0.08f)
                    drawLine(accent, Offset(startX, h * yFrac), Offset(endX, h * yFrac), 4.5f, StrokeCap.Round)
                }
            }
            AmmoType.RAYO -> {
                val bolt = Path().apply {
                    moveTo(w * 0.58f, h * 0.10f)
                    lineTo(w * 0.24f, h * 0.54f)
                    lineTo(w * 0.50f, h * 0.54f)
                    lineTo(w * 0.42f, h * 0.90f)
                    lineTo(w * 0.76f, h * 0.44f)
                    lineTo(w * 0.50f, h * 0.44f)
                    close()
                }
                drawPath(bolt, accent)
                drawPath(bolt, ink, style = Stroke(1.8f))
            }
            AmmoType.BOMBA -> {
                drawCircle(accent, w * 0.31f, Offset(cx, cy + h * 0.08f))
                drawCircle(ink, w * 0.31f, Offset(cx, cy + h * 0.08f), style = Stroke(2f))
                drawLine(Color(0xFFFEF08A), Offset(cx, cy - h * 0.22f), Offset(cx + w * 0.16f, h * 0.14f), 2.8f, StrokeCap.Round)
                drawCircle(Color(0xFFFACC15), w * 0.09f, Offset(cx + w * 0.18f, h * 0.14f))
            }
            AmmoType.BOOMERANG -> {
                val arc = Path().apply {
                    moveTo(w * 0.22f, h * 0.26f)
                    quadraticTo(w * 0.86f, h * 0.22f, w * 0.74f, h * 0.82f)
                    lineTo(w * 0.58f, h * 0.74f)
                    quadraticTo(w * 0.62f, h * 0.42f, w * 0.24f, h * 0.42f)
                    close()
                }
                drawPath(arc, accent)
                drawPath(arc, ink, style = Stroke(1.8f))
            }
            AmmoType.CANON -> {
                drawRoundRect(accent, Offset(w * 0.10f, cy - h * 0.24f), Size(w * 0.68f, h * 0.48f), CornerRadius(6f, 6f))
                drawRoundRect(ink, Offset(w * 0.10f, cy - h * 0.24f), Size(w * 0.68f, h * 0.48f), CornerRadius(6f, 6f), style = Stroke(2f))
                drawCircle(Color(0xFFFEF08A), w * 0.14f, Offset(w * 0.80f, cy))
                drawCircle(ink, w * 0.14f, Offset(w * 0.80f, cy), style = Stroke(1.6f))
            }
            AmmoType.SCREENSHOT -> {
                // Camera viewfinder brackets + tracking dot
                drawRoundRect(accent.copy(alpha = 0.25f), Offset(w * 0.18f, h * 0.22f), Size(w * 0.64f, h * 0.56f), CornerRadius(6f, 6f))
                drawRoundRect(accent, Offset(w * 0.18f, h * 0.22f), Size(w * 0.64f, h * 0.56f), CornerRadius(6f, 6f), style = Stroke(2.4f))
                drawCircle(accent, w * 0.14f, Offset(cx, cy))
                drawCircle(ink, w * 0.14f, Offset(cx, cy), style = Stroke(1.8f))
            }
            AmmoType.FAKE_NEWS -> {
                // Ricochet zigzag chain across 3 hit nodes
                val nodes = listOf(Offset(w * 0.20f, h * 0.72f), Offset(w * 0.50f, h * 0.24f), Offset(w * 0.82f, h * 0.66f))
                drawLine(accent, nodes[0], nodes[1], 3.2f, StrokeCap.Round)
                drawLine(accent, nodes[1], nodes[2], 3.2f, StrokeCap.Round)
                nodes.forEach { pt ->
                    drawCircle(accent, w * 0.11f, pt)
                    drawCircle(ink, w * 0.11f, pt, style = Stroke(1.8f))
                }
            }
            AmmoType.GRANADA_MOD -> {
                // Purple EMP grenade with shockwave ring
                drawCircle(accent.copy(alpha = 0.30f), w * 0.42f, Offset(cx, cy + h * 0.04f), style = Stroke(2.2f))
                drawCircle(accent, w * 0.26f, Offset(cx, cy + h * 0.08f))
                drawCircle(ink, w * 0.26f, Offset(cx, cy + h * 0.08f), style = Stroke(2f))
                drawRect(Color(0xFFE9D5FF), Offset(cx - w * 0.08f, cy - h * 0.24f), Size(w * 0.16f, h * 0.12f))
            }
            AmmoType.REPORTAR -> {
                // Piercing red laser beam + alert diamond
                drawLine(accent.copy(alpha = 0.38f), Offset(w * 0.10f, cy), Offset(w * 0.90f, cy), 8f, StrokeCap.Round)
                drawLine(Color.White, Offset(w * 0.12f, cy), Offset(w * 0.88f, cy), 3.2f, StrokeCap.Round)
                drawCircle(accent, w * 0.14f, Offset(w * 0.76f, cy))
                drawCircle(ink, w * 0.14f, Offset(w * 0.76f, cy), style = Stroke(1.8f))
            }
        }
    }
}
