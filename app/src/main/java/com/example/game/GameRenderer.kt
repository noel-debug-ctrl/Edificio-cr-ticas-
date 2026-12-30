package com.example.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Renders the pixel-art urban world, pure Edificio Criticas sprite (no added pupil dots!),
 * social-media circular enemy avatars (MELEE sticker throwers vs RANGED comment shooters),
 * water tanks, comic text bubbles, bouncy stickers, and particle bursts.
 */
object GameRenderer {

    private val bubblePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.MONOSPACE
        isFakeBoldText = true
    }

    private val stickerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
        isFakeBoldText = true
    }

    private val floatPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.MONOSPACE
        isFakeBoldText = true
    }

    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.MONOSPACE
        isFakeBoldText = true
        style = Paint.Style.STROKE
        strokeWidth = 5f
        color = android.graphics.Color.BLACK
    }

    fun render(
        scope: DrawScope,
        engine: GameEngine,
        heroBitmap: ImageBitmap,
        avatarBitmaps: List<ImageBitmap>,
    ) = with(scope) {
        val worldH = engine.level.worldHeight
        val scale = size.height / worldH
        val shakeX = if (engine.shakeTimer > 0f) (Random.nextFloat() - 0.5f) * 2f * engine.shakeStrength else 0f
        val shakeY = if (engine.shakeTimer > 0f) (Random.nextFloat() - 0.5f) * 2f * engine.shakeStrength else 0f
        val theme = engine.level.theme

        val isDemo = engine.screenState == GameScreenState.TITLE || engine.screenState == GameScreenState.SETTINGS
        val bgVariant = when {
            isDemo -> 0
            engine.gameMode == GameMode.INFINITE -> (engine.infiniteWave - 1).mod(3)
            else -> (engine.level.levelInChapter - 1).mod(3)
        }

        // 1. Sky gradient (3 distinct moods per social chapter)
        WorldBackdropRenderer.drawSkyGradient(this, theme, bgVariant)

        withTransform({
            scale(scale, scale, pivot = Offset.Zero)
            translate(left = shakeX, top = shakeY)
        }) {
            val viewW = size.width / scale
            val camX = if (isDemo) engine.levelTime * 28f else engine.cameraX

            // 2. Parallax Internet & Social-Media cyberspace backdrop (3 scenes per chapter)
            WorldBackdropRenderer.drawInternetBackdrop(this, camX, viewW, worldH, theme, engine.levelTime, bgVariant)

            withTransform({
                translate(left = -camX, top = 0f)
            }) {
                if (isDemo) {
                    WorldBackdropRenderer.drawPlatform(
                        scope = this,
                        plat = Platform(camX - 20f, 470f, viewW + 40f, 80f),
                        theme = theme,
                        time = engine.levelTime,
                    )
                    drawPlayer(
                        player = engine.player.copy(
                            x = camX + 95f,
                            y = 392f + sin(engine.levelTime * 3.5f) * 6f,
                            facingRight = true,
                            aimAngleRad = -0.06f,
                        ),
                        heroBitmap = heroBitmap,
                        time = engine.levelTime,
                    )
                    engine.projectiles.forEach { proj ->
                        drawProjectile(proj.copy(x = proj.x + camX))
                    }
                    engine.particles.forEach { pt ->
                        drawParticle(pt.copy(x = pt.x + camX))
                    }
                } else {
                    WorldBackdropRenderer.drawPlatformTracks(this, engine.platforms, theme, engine.levelTime)
                    engine.platforms.forEach { WorldBackdropRenderer.drawPlatform(this, it, theme, engine.levelTime) }
                    engine.level.hazards.forEach { HazardRenderer.drawHazard(this, it, engine.levelTime) }

                    val nearbyIdx = engine.findNearbyTankIndex()
                    engine.tanks.forEachIndexed { idx, tank ->
                        drawWaterTank(tank, idx == nearbyIdx, engine.levelTime)
                    }

                    engine.props.forEach { prop ->
                        WorldPropsRenderer.drawProp(this, prop, engine.levelTime)
                    }

                    engine.heartPickups.forEach { heart ->
                        WorldPropsRenderer.drawHeartPickup(this, heart, engine.levelTime)
                    }

                    engine.enemies.forEach { enemy ->
                        val bmp = if (avatarBitmaps.isNotEmpty()) {
                            avatarBitmaps[enemy.avatarIndex.mod(avatarBitmaps.size)]
                        } else {
                            null
                        }
                        drawEnemy(enemy, bmp, engine.levelTime)
                    }

                    engine.ragdollPieces.forEach { piece ->
                        val bmp = if (avatarBitmaps.isNotEmpty()) {
                            avatarBitmaps[piece.avatarIndex.mod(avatarBitmaps.size)]
                        } else {
                            null
                        }
                        drawRagdollPiece(piece, bmp)
                    }

                    engine.droppedItems.forEach { dropped ->
                        withTransform({
                            translate(left = dropped.x, top = dropped.y)
                            rotate(degrees = dropped.rotationDeg, pivot = Offset.Zero)
                        }) {
                            ItemRenderer.drawItem3D(
                                scope = this,
                                type = dropped.itemType,
                                cx = 0f,
                                cy = 0f,
                                size = dropped.size,
                                damageStage = 2, // Always retains the 33% heavily damaged look when detached!
                                time = engine.levelTime,
                                facingRight = dropped.facingRight,
                                inWorldOnEnemy = false,
                            )
                        }
                    }

                    drawPlayer(engine.player, heroBitmap, engine.levelTime)
                    engine.thrownItems.forEach { ti ->
                        drawCircle(
                            color = Color(ti.itemType.accentHex).copy(alpha = 0.25f),
                            radius = 28f,
                            center = Offset(ti.x, ti.y),
                        )
                        withTransform({
                            translate(left = ti.x, top = ti.y)
                            rotate(degrees = ti.rotationDeg, pivot = Offset.Zero)
                        }) {
                            ItemRenderer.drawItem3D(
                                scope = this,
                                type = ti.itemType,
                                cx = 0f,
                                cy = 0f,
                                size = 40f,
                                damageStage = 0,
                                time = engine.levelTime,
                                facingRight = true,
                            )
                        }
                    }
                    engine.projectiles.forEach { drawProjectile(it) }
                    engine.particles.forEach { drawParticle(it) }
                    engine.floatingTexts.forEach { drawFloatingText(it) }
                }
            }

            if (engine.screenState == GameScreenState.PLAYING && engine.player.dryFlashTimer > 0f) {
                drawRect(
                    color = Color(0xFFEF4444).copy(alpha = (engine.player.dryFlashTimer * 0.28f).coerceIn(0f, 0.25f)),
                    size = Size(viewW, worldH),
                )
            }
        }
    }

    private fun DrawScope.drawWaterTank(tank: WaterTank, isNearby: Boolean, time: Float) {
        val x = tank.x
        val y = tank.y
        val w = tank.width
        val h = tank.height
        val ratio = (tank.remaining.toFloat() / tank.amount.coerceAtLeast(1)).coerceIn(0f, 1f)

        if (tank.remaining > 0) {
            val pulse = sin(time * 5f + tank.id) * 0.5f + 0.5f
            drawCircle(
                color = Color(0xFF38BDF8).copy(alpha = if (isNearby) 0.28f else 0.10f + pulse * 0.08f),
                radius = 36f + pulse * 6f,
                center = Offset(x + w / 2f, y + h / 2f),
            )
            drawContext.canvas.nativeCanvas.apply {
                outlinePaint.textSize = 11f
                floatPaint.textSize = 11f
                floatPaint.color = android.graphics.Color.parseColor("#7DD3FC")
                drawText("+${tank.remaining}L", x + w / 2f, y - 8f - pulse * 3f, outlinePaint)
                drawText("+${tank.remaining}L", x + w / 2f, y - 8f - pulse * 3f, floatPaint)
            }
        }

        drawRect(Color(0xFF475569), Offset(x + 4f, y + h - 10f), Size(8f, 10f))
        drawRect(Color(0xFF475569), Offset(x + w - 12f, y + h - 10f), Size(8f, 10f))
        drawRoundRect(
            color = if (tank.remaining > 0) Color(0xFF0F172A) else Color(0xFF334155),
            topLeft = Offset(x, y + 6f),
            size = Size(w, h - 14f),
            cornerRadius = CornerRadius(6f, 6f),
        )

        if (ratio > 0f) {
            val fillH = (h - 20f) * ratio
            val wave = sin(time * 6f + tank.id) * 2f
            drawRoundRect(
                color = Color(0xFF0284C7),
                topLeft = Offset(x + 4f, y + h - 11f - fillH),
                size = Size(w - 8f, fillH),
                cornerRadius = CornerRadius(3f, 3f),
            )
            drawRect(
                color = Color(0xFF7DD3FC),
                topLeft = Offset(x + 4f, y + h - 11f - fillH + wave),
                size = Size(w - 8f, 4f),
            )
        } else {
            drawContext.canvas.nativeCanvas.apply {
                floatPaint.textSize = 10f
                floatPaint.color = android.graphics.Color.parseColor("#94A3B8")
                val label = if (tank.respawnable) "${tank.respawnTimer.roundToInt()}s" else "0L"
                drawText(label, x + w / 2f, y + h / 2f + 4f, floatPaint)
            }
        }

        drawRect(Color(0xFF94A3B8), Offset(x + 12f, y), Size(w - 24f, 8f))
        drawRoundRect(
            color = Color(0xFF090D12),
            topLeft = Offset(x, y + 6f),
            size = Size(w, h - 14f),
            cornerRadius = CornerRadius(6f, 6f),
            style = Stroke(2.5f),
        )

        if (ratio > 0f) {
            val drop = Path().apply {
                val cx = x + w / 2f
                val cy = y + h * 0.44f
                moveTo(cx, cy - 8f)
                quadraticTo(cx + 8f, cy + 2f, cx, cy + 8f)
                quadraticTo(cx - 8f, cy + 2f, cx, cy - 8f)
                close()
            }
            drawPath(drop, Color.White.copy(alpha = 0.85f))
        }
    }

    private fun DrawScope.drawPlayer(player: PlayerState, heroBitmap: ImageBitmap, time: Float) {
        if (player.invulnTimer > 0f && ((time * 16f).toInt() % 2 == 0)) return

        val cx = player.x + player.width / 2f
        val bottomY = player.y + player.height
        val walkBob = if (player.onGround && abs(player.vx) > 25f) sin(player.walkAnimTime * 10f) * 3.5f else 0f
        val tilt = (player.vx / 280f) * 4.5f

        drawOval(
            color = Color.Black.copy(alpha = 0.32f),
            topLeft = Offset(player.x + 2f, bottomY - 5f),
            size = Size(player.width - 4f, 10f),
        )

        val footSwing = if (player.onGround && abs(player.vx) > 25f) sin(player.walkAnimTime * 10f) * 7f else 0f
        drawRect(Color(0xFF090D12), Offset(cx - 14f + footSwing, bottomY - 6f), Size(12f, 6f))
        drawRect(Color(0xFF090D12), Offset(cx + 2f - footSwing, bottomY - 6f), Size(12f, 6f))

        withTransform({
            translate(left = cx, top = bottomY + walkBob - 4f)
            rotate(degrees = tilt, pivot = Offset.Zero)
            scale(scaleX = player.squashX, scaleY = player.squashY, pivot = Offset.Zero)
        }) {
            val drawW = player.width + 4f
            val drawH = player.height + 2f
            val left = -drawW / 2f
            val top = -drawH

            // Backpack water tank
            val packX = if (player.facingRight) left - 10f else left + drawW - 2f
            val waterRatio = (player.water.toFloat() / player.maxWater.coerceAtLeast(1)).coerceIn(0f, 1f)
            drawRoundRect(Color(0xFF0F172A), Offset(packX, top + 20f), Size(12f, 30f), CornerRadius(3f, 3f))
            if (waterRatio > 0f) {
                val wh = 26f * waterRatio
                drawRect(
                    color = if (waterRatio < 0.25f) Color(0xFFF59E0B) else Color(0xFF38BDF8),
                    topLeft = Offset(packX + 2f, top + 48f - wh),
                    size = Size(8f, wh),
                )
            }
            drawRoundRect(Color(0xFF090D12), Offset(packX, top + 20f), Size(12f, 30f), CornerRadius(3f, 3f), style = Stroke(2f))

            // Draw the user's exact Edificio Criticas artwork with ZERO added eye pupils or lines!
            drawImage(
                image = heroBitmap,
                dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                dstSize = IntSize(drawW.roundToInt(), drawH.roundToInt()),
            )

            if (player.reloadFlashTimer > 0f) {
                drawRect(
                    color = Color(0xFF7DD3FC).copy(alpha = player.reloadFlashTimer * 0.45f),
                    topLeft = Offset(left - 2f, top - 2f),
                    size = Size(drawW + 4f, drawH + 4f),
                    style = Stroke(3.5f),
                )
            } else if (player.slowTimer > 0f) {
                drawRect(
                    color = Color(0xFF8B5CF6).copy(alpha = 0.75f),
                    topLeft = Offset(left - 3f, top - 3f),
                    size = Size(drawW + 6f, drawH + 6f),
                    style = Stroke(3.5f),
                )
                drawContext.canvas.nativeCanvas.apply {
                    outlinePaint.textSize = 10.5f
                    floatPaint.textSize = 10.5f
                    floatPaint.color = android.graphics.Color.parseColor("#C4B5FD")
                    drawText("LENTO", 0f, top - 8f, outlinePaint)
                    drawText("LENTO", 0f, top - 8f, floatPaint)
                }
            }

            // Hydro-Critique Launcher rotated to aim angle
            val gunPivot = Offset(0f, top + drawH * 0.56f)
            val aimDeg = player.aimAngleRad * (180f / PI.toFloat())
            val recoilOffset = player.recoil * 6f
            withTransform({
                translate(left = gunPivot.x, top = gunPivot.y)
                rotate(degrees = aimDeg, pivot = Offset.Zero)
            }) {
                drawRoundRect(Color(0xFF334155), Offset(2f - recoilOffset, -6f), Size(28f, 12f), CornerRadius(3f, 3f))
                drawRect(
                    color = if (player.water >= player.selectedAmmo.waterCost) Color(player.selectedAmmo.bubbleColorHex) else Color(0xFF64748B),
                    topLeft = Offset(8f - recoilOffset, -3f),
                    size = Size(16f, 6f),
                )
                drawRect(Color(0xFF0284C7), Offset(28f - recoilOffset, -7f), Size(6f, 14f))
                drawRoundRect(Color(0xFF090D12), Offset(2f - recoilOffset, -6f), Size(28f, 12f), CornerRadius(3f, 3f), style = Stroke(2f))
            }
        }
    }

    private fun DrawScope.drawEnemy(e: EnemyState, avatarBitmap: ImageBitmap?, time: Float) {
        val cx = e.x + e.width / 2f
        val cy = e.y + e.height / 2f
        val radius = minOf(e.width, e.height) / 2f
        val bob = sin(time * (if (e.attackStyle == EnemyAttackStyle.MELEE) 8f else 5f) + e.id) * 3f

        // Ground shadow (softens/shrinks while flying high!)
        val altitude = (470f - (e.y + e.height)).coerceAtLeast(0f)
        val shadowScale = (1f - altitude / 420f).coerceIn(0.35f, 1f)
        val shadowY = if (e.flightItem != null) 466f else e.y + e.height - 4f
        drawOval(
            Color.Black.copy(alpha = 0.28f * shadowScale),
            Offset(cx - (e.width - 8f) * 0.5f * shadowScale, shadowY),
            Size((e.width - 8f) * shadowScale, 8f * shadowScale),
        )

        // Attack telegraph ring
        if (e.telegraphTimer > 0f) {
            drawCircle(
                color = (if (e.attackStyle == EnemyAttackStyle.MELEE) Color(0xFFEF4444) else Color(0xFFFACC15)).copy(alpha = 0.48f),
                radius = radius + 12f,
                center = Offset(cx, cy + bob),
            )
        }

        // Back-mounted flight gear (Jetpack behind avatar!)
        val fallTilt = if (e.lostFlightFall) sin(time * 22f) * 24f else 0f
        withTransform({
            translate(left = cx, top = cy + bob)
            rotate(degrees = fallTilt, pivot = Offset.Zero)
        }) {
            e.flightItem?.let { fl ->
                val att = ItemRenderer.enemyAttachmentFor(fl.type, radius, e.width, e.facingRight)
                if (att.behindEnemy) {
                    ItemRenderer.drawItem3D(
                        scope = this,
                        type = fl.type,
                        cx = att.offsetX,
                        cy = att.offsetY,
                        size = att.size,
                        damageStage = fl.damageStage,
                        time = time,
                        facingRight = e.facingRight,
                        inWorldOnEnemy = true,
                    )
                }
            }

            // Sniper red laser aiming sightline telegraph!
            if (e.kind == EnemyKind.SNIPER && e.telegraphTimer > 0f) {
                val pulse = 0.55f + 0.45f * sin(time * 28f)
                val targetLocalX = e.sniperAimX - cx
                val targetLocalY = e.sniperAimY - (cy + bob)
                drawLine(
                    color = Color(0xFFEF4444).copy(alpha = pulse),
                    start = Offset.Zero,
                    end = Offset(targetLocalX, targetLocalY),
                    strokeWidth = if (e.telegraphTimer < 0.25f) 3.4f else 1.8f,
                )
                drawCircle(Color(0xFFEF4444).copy(alpha = pulse), 9f, Offset(targetLocalX, targetLocalY), style = Stroke(2f))
            }

            val ringColor = when {
                e.hitFlashTimer > 0f -> Color.White
                e.stunTimer > 0f -> Color(0xFF2DD4BF)
                e.carriesSupplyBox -> Color(0xFFF59E0B)
                e.kind == EnemyKind.BOSS_REY -> Color(0xFFFACC15)
                e.kind == EnemyKind.MINI_BOSS -> Color(0xFF22D3EE)
                e.kind == EnemyKind.SNIPER -> Color(0xFFDC2626)
                e.kind == EnemyKind.REBOTADOR -> Color(0xFF10B981)
                e.kind == EnemyKind.LAGER -> Color(0xFF8B5CF6)
                e.kind == EnemyKind.TANQUE -> Color(0xFF94A3B8)
                e.attackStyle == EnemyAttackStyle.MELEE -> Color(0xFFFB923C)
                else -> Color(0xFF60A5FA)
            }

            // Social media outer ring (extra thick steel armor ring for TANQUE!)
            val ringPad = if (e.kind == EnemyKind.TANQUE) 8f else 5f
            drawCircle(Color(0xFF090D12), radius = radius + ringPad, center = Offset.Zero)
            drawCircle(ringColor, radius = radius + ringPad - 2f, center = Offset.Zero)

            // Pre-masked circular social profile photo!
            if (avatarBitmap != null) {
                val sizePx = (radius * 2f).roundToInt()
                drawImage(
                    image = avatarBitmap,
                    dstOffset = IntOffset((-radius).roundToInt(), (-radius).roundToInt()),
                    dstSize = IntSize(sizePx, sizePx),
                )
            } else {
                drawCircle(Color(e.kind.accentColorHex), radius = radius, center = Offset.Zero)
            }

            if (e.hitFlashTimer > 0f) {
                drawCircle(Color.White.copy(alpha = 0.55f), radius = radius, center = Offset.Zero)
            } else if (e.stunTimer > 0f) {
                drawCircle(Color(0xFF2DD4BF).copy(alpha = 0.35f), radius = radius, center = Offset.Zero)
            }

            if (e.shieldActive) {
                drawCircle(Color(0xFFE879F9).copy(alpha = 0.65f), radius = radius + 8f, center = Offset.Zero, style = Stroke(4f))
            }

            // Equipped 3D Protection rendered in exact calibrated position covering the head!
            e.protection?.let { pr ->
                val att = ItemRenderer.enemyAttachmentFor(pr.type, radius, e.width, e.facingRight)
                ItemRenderer.drawItem3D(
                    scope = this,
                    type = pr.type,
                    cx = att.offsetX,
                    cy = att.offsetY,
                    size = att.size,
                    damageStage = pr.damageStage,
                    time = time,
                    facingRight = e.facingRight,
                    inWorldOnEnemy = true,
                )
            }

            // Foreground-mounted flight gear (e.g., Hélice beanie overlapping the enemy's head)
            e.flightItem?.let { fl ->
                val att = ItemRenderer.enemyAttachmentFor(fl.type, radius, e.width, e.facingRight)
                if (!att.behindEnemy) {
                    ItemRenderer.drawItem3D(
                        scope = this,
                        type = fl.type,
                        cx = att.offsetX,
                        cy = att.offsetY,
                        size = att.size,
                        damageStage = fl.damageStage,
                        time = time,
                        facingRight = e.facingRight,
                        inWorldOnEnemy = true,
                    )
                }
            }

            // Animated Caja de protecciones carried by the dispenser enemy!
            if (e.carriesSupplyBox) {
                val att = ItemRenderer.enemyAttachmentFor(EnemyItemType.CAJA_PROTECCIONES, radius, e.width, e.facingRight)
                ItemRenderer.drawItem3D(
                    scope = this,
                    type = EnemyItemType.CAJA_PROTECCIONES,
                    cx = att.offsetX,
                    cy = att.offsetY,
                    size = att.size,
                    damageStage = 0,
                    time = time,
                    facingRight = e.facingRight,
                    openProgress = e.boxOpenAnim,
                    inWorldOnEnemy = true,
                )
            }

            // Giant pixel crown for Boss / sleek cyan mini-crown for Mini-Boss!
            if (e.kind == EnemyKind.BOSS_REY) {
                val crown = Path().apply {
                    val topY = -radius + 4f
                    moveTo(-34f, topY)
                    lineTo(-28f, topY - 28f)
                    lineTo(-10f, topY - 12f)
                    lineTo(0f, topY - 36f)
                    lineTo(10f, topY - 12f)
                    lineTo(28f, topY - 28f)
                    lineTo(34f, topY)
                    close()
                }
                drawPath(crown, Color(0xFFFACC15))
                drawPath(crown, Color.Black, style = Stroke(3f))
            } else if (e.kind == EnemyKind.MINI_BOSS) {
                val crown = Path().apply {
                    val topY = -radius + 4f
                    moveTo(-22f, topY)
                    lineTo(-18f, topY - 18f)
                    lineTo(-7f, topY - 7f)
                    lineTo(0f, topY - 24f)
                    lineTo(7f, topY - 7f)
                    lineTo(18f, topY - 18f)
                    lineTo(22f, topY)
                    close()
                }
                drawPath(crown, Color(0xFF22D3EE))
                drawPath(crown, Color.Black, style = Stroke(2.4f))
            } else {
                val badgeCenter = Offset(radius * 0.72f, radius * 0.66f)
                drawCircle(Color(0xFF090D12), radius = 11f, center = badgeCenter)
                val badgeColor = when {
                    e.carriesSupplyBox -> Color(0xFFF59E0B)
                    e.kind == EnemyKind.SNIPER -> Color(0xFFDC2626)
                    e.kind == EnemyKind.REBOTADOR -> Color(0xFF10B981)
                    e.kind == EnemyKind.LAGER -> Color(0xFF8B5CF6)
                    e.kind == EnemyKind.TANQUE -> Color(0xFF475569)
                    e.attackStyle == EnemyAttackStyle.MELEE -> Color(0xFFEF4444)
                    else -> Color(0xFF38BDF8)
                }
                drawCircle(
                    color = badgeColor,
                    radius = 9f,
                    center = badgeCenter,
                )
                drawContext.canvas.nativeCanvas.apply {
                    stickerPaint.textSize = 10f
                    stickerPaint.color = android.graphics.Color.WHITE
                    val icon = when {
                        e.carriesSupplyBox -> "📦"
                        e.kind == EnemyKind.SNIPER -> "◎"
                        e.kind == EnemyKind.REBOTADOR -> "↺"
                        e.kind == EnemyKind.LAGER -> "⌛"
                        e.kind == EnemyKind.TANQUE -> "▲"
                        e.attackStyle == EnemyAttackStyle.MELEE -> "⚔"
                        else -> "💬"
                    }
                    drawText(icon, badgeCenter.x, badgeCenter.y + 3.5f, stickerPaint)
                }
            }
        }

        // Stacked independent HP bars positioned above headgear / flight gear!
        val topGearOffset = when {
            e.flightItem != null && e.flightItem!!.type != EnemyItemType.JETPACK -> 54f
            e.protection?.type == EnemyItemType.CONO -> (radius * 1.65f).coerceAtLeast(48f)
            e.protection != null && e.protection!!.type != EnemyItemType.ESCUDO_ANTIDISTURBIOS -> 36f
            else -> 11f
        }
        var barsY = e.y - topGearOffset
        if (e.kind != EnemyKind.BOSS_REY && e.kind != EnemyKind.MINI_BOSS && e.hp < e.maxHp) {
            val bw = e.width
            val bh = 6f
            drawRect(Color(0xFF090D12), Offset(e.x, barsY), Size(bw, bh))
            drawRect(
                color = Color(0xFFEF4444),
                topLeft = Offset(e.x + 1f, barsY + 1f),
                size = Size((bw - 2f) * (e.hp.toFloat() / e.maxHp).coerceIn(0f, 1f), bh - 2f),
            )
            barsY -= 8f
        }
        if (e.protection != null || e.flightItem != null) {
            ItemRenderer.drawItemHealthBars(this, e, cx, barsY)
            barsY -= 12f
        }

        if (e.stunTimer > 0f) {
            drawContext.canvas.nativeCanvas.apply {
                outlinePaint.textSize = 11f
                floatPaint.textSize = 11f
                floatPaint.color = android.graphics.Color.parseColor("#2DD4BF")
                drawText("MUTE", cx, barsY - 6f, outlinePaint)
                drawText("MUTE", cx, barsY - 6f, floatPaint)
            }
        }
    }

    private fun DrawScope.drawProjectile(p: ProjectileState) {
        if (p.isSticker) {
            // Bouncy white-bordered melee sticker projectile!
            val cx = p.x + p.width / 2f
            val cy = p.y + p.height / 2f
            withTransform({
                translate(left = cx, top = cy)
                rotate(degrees = p.rotationDeg, pivot = Offset.Zero)
            }) {
                drawRoundRect(Color.Black.copy(alpha = 0.35f), Offset(-p.width / 2f + 2f, -p.height / 2f + 3f), Size(p.width, p.height), CornerRadius(8f, 8f))
                drawRoundRect(Color.White, Offset(-p.width / 2f, -p.height / 2f), Size(p.width, p.height), CornerRadius(8f, 8f))
                drawRoundRect(Color(0xFFEF4444), Offset(-p.width / 2f + 3f, -p.height / 2f + 3f), Size(p.width - 6f, p.height - 6f), CornerRadius(6f, 6f), style = Stroke(2f))
                drawRoundRect(Color(0xFF090D12), Offset(-p.width / 2f, -p.height / 2f), Size(p.width, p.height), CornerRadius(8f, 8f), style = Stroke(2.2f))
                drawContext.canvas.nativeCanvas.apply {
                    stickerPaint.textSize = if (p.text.length <= 2) 21f else 11.5f
                    stickerPaint.color = android.graphics.Color.BLACK
                    drawText(p.text, 0f, if (p.text.length <= 2) 7.5f else 4.5f, stickerPaint)
                }
            }
            return
        }

        val bg = Color(p.colorHex)
        val radius = CornerRadius(if (p.isHeavyShot) 10f else if (p.splashRadius > 0f) 9f else 6f, if (p.isHeavyShot) 10f else if (p.splashRadius > 0f) 9f else 6f)
        val cx = p.x + p.width / 2f
        val cy = p.y + p.height / 2f
        val angle = if (p.isBoomerang) p.life * 920f else p.rotationDeg
        withTransform({
            translate(left = cx, top = cy)
            rotate(degrees = angle, pivot = Offset.Zero)
        }) {
            val left = -p.width / 2f
            val top = -p.height / 2f
            if (p.isHeavyShot || p.splashRadius > 0f || p.piercesArmor || p.isHoming) {
                drawRoundRect(bg.copy(alpha = if (p.piercesArmor) 0.45f else 0.35f), Offset(left - 4f, top - 4f), Size(p.width + 8f, p.height + 8f), radius)
            }
            drawRoundRect(Color.Black.copy(alpha = 0.35f), Offset(left + 2f, top + 3f), Size(p.width, p.height), radius)
            drawRoundRect(bg, Offset(left, top), Size(p.width, p.height), radius)
            drawRoundRect(
                color = when {
                    p.isHeavyShot -> Color(0xFFFEF08A)
                    p.piercesArmor -> Color(0xFFFCA5A5)
                    p.isGrenade -> Color(0xFFE9D5FF)
                    else -> Color(0xFF090D12)
                },
                topLeft = Offset(left, top),
                size = Size(p.width, p.height),
                cornerRadius = radius,
                style = Stroke(if (p.isHeavyShot || p.piercesArmor) 3.2f else 2.2f),
            )
            drawContext.canvas.nativeCanvas.apply {
                val baseTextSize = if (p.isSniperShot) 10.5f else if (p.fromPlayer) 12.5f else 11.5f
                bubblePaint.textSize = baseTextSize
                val maxTextW = (p.width - 14f).coerceAtLeast(24f)
                val measured = bubblePaint.measureText(p.text)
                if (measured > maxTextW) {
                    bubblePaint.textSize = (baseTextSize * (maxTextW / measured)).coerceAtLeast(7.5f)
                }
                bubblePaint.color = p.textColorHex.toInt()
                drawText(p.text, 0f, 4.2f, bubblePaint)
            }
        }
    }

    private fun DrawScope.drawParticle(pt: ParticleState) {
        val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
        drawRect(Color(pt.colorHex).copy(alpha = alpha), Offset(pt.x, pt.y), Size(pt.size, pt.size))
    }

    private fun DrawScope.drawRagdollPiece(rp: RagdollPiece, avatarBitmap: ImageBitmap?) {
        val alpha = (rp.life / 0.55f).coerceIn(0f, 1f)
        withTransform({
            translate(left = rp.x, top = rp.y)
            rotate(degrees = rp.rotationDeg, pivot = Offset.Zero)
        }) {
            val half = rp.size / 2f
            when {
                rp.isCrown -> {
                    val crown = Path().apply {
                        moveTo(-half, half * 0.4f)
                        lineTo(-half * 0.85f, -half * 0.45f)
                        lineTo(-half * 0.3f, 0f)
                        lineTo(0f, -half * 0.65f)
                        lineTo(half * 0.3f, 0f)
                        lineTo(half * 0.85f, -half * 0.45f)
                        lineTo(half, half * 0.4f)
                        close()
                    }
                    drawPath(crown, Color(rp.colorHex).copy(alpha = alpha))
                    drawPath(crown, Color.Black.copy(alpha = alpha), style = Stroke(2.2f))
                }
                rp.isShard -> {
                    drawRoundRect(
                        color = Color(rp.colorHex).copy(alpha = alpha),
                        topLeft = Offset(-half, -half * 0.6f),
                        size = Size(rp.size, rp.size * 1.2f),
                        cornerRadius = CornerRadius(2f, 2f),
                    )
                    drawRoundRect(
                        color = Color(0xFF090D12).copy(alpha = alpha),
                        topLeft = Offset(-half, -half * 0.6f),
                        size = Size(rp.size, rp.size * 1.2f),
                        cornerRadius = CornerRadius(2f, 2f),
                        style = Stroke(1.6f),
                    )
                }
                avatarBitmap != null -> {
                    val srcHalfW = avatarBitmap.width / 2
                    val srcHalfH = avatarBitmap.height / 2
                    val srcX = if (rp.quadrant % 2 == 0) 0 else srcHalfW
                    val srcY = if (rp.quadrant < 2) 0 else srcHalfH
                    drawImage(
                        image = avatarBitmap,
                        srcOffset = IntOffset(srcX, srcY),
                        srcSize = IntSize(srcHalfW, srcHalfH),
                        dstOffset = IntOffset(-half.roundToInt(), -half.roundToInt()),
                        dstSize = IntSize(rp.size.roundToInt(), rp.size.roundToInt()),
                        alpha = alpha,
                    )
                    drawRect(
                        color = Color(rp.colorHex).copy(alpha = alpha * 0.85f),
                        topLeft = Offset(-half, -half),
                        size = Size(rp.size, rp.size),
                        style = Stroke(1.8f),
                    )
                }
                else -> {
                    drawRect(
                        color = Color(rp.colorHex).copy(alpha = alpha),
                        topLeft = Offset(-half, -half),
                        size = Size(rp.size, rp.size),
                    )
                }
            }
        }
    }

    private fun DrawScope.drawFloatingText(ft: FloatingTextState) {
        val alpha = ((ft.life / ft.maxLife) * 255).toInt().coerceIn(0, 255)
        val sizePx = if (ft.isLarge) 16f else 12.5f
        drawContext.canvas.nativeCanvas.apply {
            outlinePaint.textSize = sizePx
            outlinePaint.alpha = alpha
            floatPaint.textSize = sizePx
            floatPaint.color = ft.colorHex.toInt()
            floatPaint.alpha = alpha
            drawText(ft.text, ft.x + 18f, ft.y, outlinePaint)
            drawText(ft.text, ft.x + 18f, ft.y, floatPaint)
            outlinePaint.alpha = 255
            floatPaint.alpha = 255
        }
    }
}
