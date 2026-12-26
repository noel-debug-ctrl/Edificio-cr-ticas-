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

        // 1. Sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(theme.skyTop), Color(theme.skyBottom))
            ),
            size = size,
        )

        withTransform({
            scale(scale, scale, pivot = Offset.Zero)
            translate(left = shakeX, top = shakeY)
        }) {
            val viewW = size.width / scale
            val isDemo = engine.screenState == GameScreenState.TITLE || engine.screenState == GameScreenState.SETTINGS
            val camX = if (isDemo) engine.levelTime * 28f else engine.cameraX

            // 2. Parallax urban skyline
            drawSkyline(camX, viewW, worldH, theme, engine.levelTime)

            withTransform({
                translate(left = -camX, top = 0f)
            }) {
                if (isDemo) {
                    drawRect(color = Color(theme.groundBody), topLeft = Offset(camX - 20f, 470f), size = Size(viewW + 40f, 80f))
                    drawRect(color = Color(theme.groundTop), topLeft = Offset(camX - 20f, 470f), size = Size(viewW + 40f, 12f))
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
                    engine.level.platforms.forEach { drawPlatform(it, theme) }
                    engine.level.hazards.forEach { drawHazard(it, engine.levelTime) }

                    val nearbyIdx = engine.findNearbyTankIndex()
                    engine.tanks.forEachIndexed { idx, tank ->
                        drawWaterTank(tank, idx == nearbyIdx, engine.levelTime)
                    }

                    engine.enemies.forEach { enemy ->
                        val bmp = if (avatarBitmaps.isNotEmpty()) {
                            avatarBitmaps[enemy.avatarIndex.mod(avatarBitmaps.size)]
                        } else {
                            null
                        }
                        drawEnemy(enemy, bmp, engine.levelTime)
                    }

                    drawPlayer(engine.player, heroBitmap, engine.levelTime)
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

    private fun DrawScope.drawSkyline(
        camX: Float,
        viewW: Float,
        worldH: Float,
        theme: LevelTheme,
        time: Float,
    ) {
        val cloudParallax = camX * 0.14f
        for (i in 0..5) {
            val cx = ((i * 290f - cloudParallax) % (viewW + 320f) + (viewW + 320f)) % (viewW + 320f) - 160f
            val cy = 58f + (i % 3) * 38f
            drawRect(Color.White.copy(alpha = 0.08f), Offset(cx, cy), Size(88f, 22f))
            drawRect(Color.White.copy(alpha = 0.08f), Offset(cx + 16f, cy - 12f), Size(52f, 14f))
        }

        val farStep = 140f
        val farOffset = -(camX * 0.22f) % farStep
        var x = farOffset - farStep
        var idx = ((camX * 0.22f) / farStep).toInt()
        while (x < viewW + farStep) {
            val bHeight = 170f + ((idx * 53 + 17).mod(140))
            val bTop = worldH - bHeight - 60f
            drawRect(Color(theme.skylineFar), Offset(x, bTop), Size(116f, bHeight + 60f))
            if (idx % 2 == 0) {
                drawRect(Color(theme.skylineFar), Offset(x + 54f, bTop - 28f), Size(6f, 28f))
                if (sin(time * 3f + idx) > 0.2f) {
                    drawRect(Color(theme.trimColor).copy(alpha = 0.7f), Offset(x + 53f, bTop - 32f), Size(8f, 8f))
                }
            }
            for (wy in 0..3) {
                for (wx in 0..2) {
                    if (((idx * 7 + wx * 3 + wy * 5).mod(4)) != 0) {
                        drawRect(
                            color = Color(theme.trimColor).copy(alpha = 0.16f),
                            topLeft = Offset(x + 16f + wx * 32f, bTop + 20f + wy * 30f),
                            size = Size(16f, 16f),
                        )
                    }
                }
            }
            x += farStep
            idx++
        }

        val nearStep = 185f
        val nearOffset = -(camX * 0.45f) % nearStep
        var nx = nearOffset - nearStep
        var nIdx = ((camX * 0.45f) / nearStep).toInt()
        while (nx < viewW + nearStep) {
            val bHeight = 100f + ((nIdx * 71 + 29).mod(120))
            val bTop = worldH - bHeight - 55f
            drawRect(Color(theme.skylineNear), Offset(nx, bTop), Size(154f, bHeight + 55f))
            drawRect(Color(theme.trimColor).copy(alpha = 0.14f), Offset(nx, bTop), Size(154f, 4f))
            nx += nearStep
            nIdx++
        }
    }

    private fun DrawScope.drawPlatform(plat: Platform, theme: LevelTheme) {
        drawRect(Color.Black.copy(alpha = 0.28f), Offset(plat.x + 4f, plat.y + 6f), Size(plat.width, plat.height))
        drawRect(Color(theme.platformBody), Offset(plat.x, plat.y), Size(plat.width, plat.height))
        var bx = plat.x
        while (bx < plat.x + plat.width) {
            drawRect(Color.Black.copy(alpha = 0.22f), Offset(bx, plat.y + 8f), Size(2f, plat.height - 8f))
            bx += 36f
        }
        drawRect(Color(theme.platformTop), Offset(plat.x, plat.y), Size(plat.width, 8f))
        drawRect(Color(theme.trimColor).copy(alpha = 0.55f), Offset(plat.x, plat.y), Size(plat.width, 3f))
        drawRect(Color(0xFF090D12), Offset(plat.x, plat.y), Size(plat.width, plat.height), style = Stroke(2.5f))
    }

    private fun DrawScope.drawHazard(h: Hazard, time: Float) {
        val pulse = sin(time * 7f) * 0.5f + 0.5f
        drawRect(Color(0xFF991B1B), Offset(h.x, h.y + 2f), Size(h.width, h.height))
        var sx = h.x
        while (sx < h.x + h.width - 8f) {
            val spikePath = Path().apply {
                moveTo(sx, h.y + h.height)
                lineTo(sx + 8f, h.y - 6f - pulse * 3f)
                lineTo(sx + 16f, h.y + h.height)
                close()
            }
            drawPath(spikePath, color = Color(0xFFFB923C))
            drawPath(spikePath, color = Color(0xFF090D12), style = Stroke(1.5f))
            sx += 16f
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

        // Ground shadow
        drawOval(Color.Black.copy(alpha = 0.28f), Offset(e.x + 4f, e.y + e.height - 4f), Size(e.width - 8f, 8f))

        // Attack telegraph ring
        if (e.telegraphTimer > 0f) {
            drawCircle(
                color = (if (e.attackStyle == EnemyAttackStyle.MELEE) Color(0xFFEF4444) else Color(0xFFFACC15)).copy(alpha = 0.48f),
                radius = radius + 12f,
                center = Offset(cx, cy + bob),
            )
        }

        val ringColor = when {
            e.hitFlashTimer > 0f -> Color.White
            e.stunTimer > 0f -> Color(0xFF2DD4BF)
            e.kind == EnemyKind.BOSS_REY -> Color(0xFFFACC15)
            e.attackStyle == EnemyAttackStyle.MELEE -> Color(0xFFFB923C) // Orange ring = cuerpo a cuerpo (stickers)
            else -> Color(0xFF60A5FA) // Blue ring = a distancia (comentarios)
        }

        // Social media white outer glow ring
        drawCircle(Color(0xFF090D12), radius = radius + 5f, center = Offset(cx, cy + bob))
        drawCircle(ringColor, radius = radius + 3f, center = Offset(cx, cy + bob))

        // Pre-masked circular social profile photo!
        if (avatarBitmap != null) {
            val sizePx = (radius * 2f).roundToInt()
            drawImage(
                image = avatarBitmap,
                dstOffset = IntOffset((cx - radius).roundToInt(), (cy - radius + bob).roundToInt()),
                dstSize = IntSize(sizePx, sizePx),
            )
        } else {
            drawCircle(Color(e.kind.accentColorHex), radius = radius, center = Offset(cx, cy + bob))
        }

        // Hit flash / Mute overlay tint
        if (e.hitFlashTimer > 0f) {
            drawCircle(Color.White.copy(alpha = 0.55f), radius = radius, center = Offset(cx, cy + bob))
        } else if (e.stunTimer > 0f) {
            drawCircle(Color(0xFF2DD4BF).copy(alpha = 0.35f), radius = radius, center = Offset(cx, cy + bob))
        }

        // Shield aura for Extremista
        if (e.shieldActive) {
            drawCircle(Color(0xFFE879F9).copy(alpha = 0.65f), radius = radius + 8f, center = Offset(cx, cy + bob), style = Stroke(4f))
        }

        // Giant pixel crown for the Boss!
        if (e.kind == EnemyKind.BOSS_REY) {
            val crown = Path().apply {
                val topY = cy - radius + bob + 4f
                moveTo(cx - 34f, topY)
                lineTo(cx - 28f, topY - 28f)
                lineTo(cx - 10f, topY - 12f)
                lineTo(cx, topY - 36f)
                lineTo(cx + 10f, topY - 12f)
                lineTo(cx + 28f, topY - 28f)
                lineTo(cx + 34f, topY)
                close()
            }
            drawPath(crown, Color(0xFFFACC15))
            drawPath(crown, Color.Black, style = Stroke(3f))
        } else {
            // Social-style corner badge indicating MELEE (sticker) vs RANGED (hate comment)
            val badgeCenter = Offset(cx + radius * 0.72f, cy + radius * 0.66f + bob)
            drawCircle(Color(0xFF090D12), radius = 11f, center = badgeCenter)
            drawCircle(
                color = if (e.attackStyle == EnemyAttackStyle.MELEE) Color(0xFFEF4444) else Color(0xFF38BDF8),
                radius = 9f,
                center = badgeCenter,
            )
            drawContext.canvas.nativeCanvas.apply {
                stickerPaint.textSize = 10f
                stickerPaint.color = android.graphics.Color.WHITE
                drawText(if (e.attackStyle == EnemyAttackStyle.MELEE) "⚔" else "💬", badgeCenter.x, badgeCenter.y + 3.5f, stickerPaint)
            }
        }

        if (e.stunTimer > 0f) {
            drawContext.canvas.nativeCanvas.apply {
                outlinePaint.textSize = 11f
                floatPaint.textSize = 11f
                floatPaint.color = android.graphics.Color.parseColor("#2DD4BF")
                drawText("MUTE", cx, e.y - 14f, outlinePaint)
                drawText("MUTE", cx, e.y - 14f, floatPaint)
            }
        }

        if (e.kind != EnemyKind.BOSS_REY && e.hp < e.maxHp) {
            val bw = e.width
            val bh = 6f
            val bx = e.x
            val by = e.y - 11f
            drawRect(Color(0xFF090D12), Offset(bx, by), Size(bw, bh))
            drawRect(
                color = Color(0xFFEF4444),
                topLeft = Offset(bx + 1f, by + 1f),
                size = Size((bw - 2f) * (e.hp.toFloat() / e.maxHp).coerceIn(0f, 1f), bh - 2f),
            )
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
        val radius = CornerRadius(6f, 6f)
        val cx = p.x + p.width / 2f
        val cy = p.y + p.height / 2f
        withTransform({
            translate(left = cx, top = cy)
            rotate(degrees = p.rotationDeg, pivot = Offset.Zero)
        }) {
            val left = -p.width / 2f
            val top = -p.height / 2f
            drawRoundRect(Color.Black.copy(alpha = 0.35f), Offset(left + 2f, top + 3f), Size(p.width, p.height), radius)
            drawRoundRect(bg, Offset(left, top), Size(p.width, p.height), radius)
            drawRoundRect(Color(0xFF090D12), Offset(left, top), Size(p.width, p.height), radius, style = Stroke(2.2f))
            drawContext.canvas.nativeCanvas.apply {
                bubblePaint.textSize = if (p.fromPlayer) 12.5f else 11.5f
                bubblePaint.color = p.textColorHex.toInt()
                drawText(p.text, 0f, 4.5f, bubblePaint)
            }
        }
    }

    private fun DrawScope.drawParticle(pt: ParticleState) {
        val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
        drawRect(Color(pt.colorHex).copy(alpha = alpha), Offset(pt.x, pt.y), Size(pt.size, pt.size))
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
