package com.example.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.abs
import kotlin.math.sin

/**
 * Orchestrates Internet & Social-Media sky gradients, cyberspace parallax backdrops
 * (3 variants per chapter across all 10 social worlds + 5 tutorial zones),
 * themed ground floors, and chapter-themed platforms.
 */
object WorldBackdropRenderer {

    private val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.MONOSPACE
        isFakeBoldText = true
    }

    fun drawSkyGradient(scope: DrawScope, theme: LevelTheme, variant: Int = 0) = with(scope) {
        val override = SocialBackdrops.skyColors(theme, variant)
            ?: NewSocialBackdrops.skyColors(theme, variant)
        val top = override?.first ?: Color(theme.skyTop)
        val bottom = override?.second ?: Color(theme.skyBottom)
        drawRect(brush = Brush.verticalGradient(colors = listOf(top, bottom)), size = size)
    }

    fun drawInternetBackdrop(
        scope: DrawScope,
        camX: Float,
        viewW: Float,
        worldH: Float,
        theme: LevelTheme,
        time: Float,
        variant: Int = 0,
    ) = with(scope) {
        drawCyberGrid(camX, viewW, worldH, theme)

        when (theme) {
            LevelTheme.FACEBOOK,
            LevelTheme.YOUTUBE,
            LevelTheme.INSTAGRAM,
            LevelTheme.TIKTOK,
            LevelTheme.TWITTER,
            -> SocialBackdrops.draw(this, theme, camX, viewW, worldH, time, variant)

            LevelTheme.REDDIT,
            LevelTheme.THREADS,
            LevelTheme.DISCORD,
            LevelTheme.WHATSAPP,
            LevelTheme.SNAPCHAT,
            -> NewSocialBackdrops.draw(this, theme, camX, viewW, worldH, time, variant)

            LevelTheme.COMMENTS -> drawCommentsBackdrop(camX, viewW, worldH, time)
            LevelTheme.TROLL_ALLEY -> drawTrollSwampBackdrop(camX, viewW, worldH, time)
            LevelTheme.BOT_SERVER -> drawBotServerBackdrop(camX, viewW, worldH, time)
            LevelTheme.POLEMIC_FACTORY -> drawPolemicCoreBackdrop(camX, viewW, worldH, time)
            LevelTheme.BOSS_THRONE -> drawBossCoreBackdrop(camX, viewW, worldH, time)
        }
    }

    private fun DrawScope.drawCyberGrid(camX: Float, viewW: Float, worldH: Float, theme: LevelTheme) {
        val trim = Color(theme.trimColor)
        val step = 96f
        var gx = -((camX * 0.12f) % step) - step
        while (gx < viewW + step) {
            drawLine(trim.copy(alpha = 0.055f), Offset(gx, 0f), Offset(gx, worldH), strokeWidth = 1.5f)
            gx += step
        }
        var gy = 68f
        while (gy < worldH) {
            drawLine(trim.copy(alpha = 0.055f), Offset(0f, gy), Offset(viewW, gy), strokeWidth = 1.5f)
            gy += 84f
        }
    }

    // ---------- TUTORIAL (5 Zonas) ----------
    private fun DrawScope.drawCommentsBackdrop(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 225f
        var x = -(camX * 0.24f) % step - step
        var idx = ((camX * 0.24f) / step).toInt()
        while (x < viewW + step) {
            val y = 96f + (idx * 57).mod(175)
            drawRoundRect(Color(0xFF1E293B).copy(alpha = 0.62f), Offset(x, y), Size(178f, 64f), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFF7DD3FC).copy(alpha = 0.25f), Offset(x, y), Size(178f, 64f), CornerRadius(10f, 10f), style = Stroke(2f))
            drawCircle(Color(0xFF54B2BC).copy(alpha = 0.42f), 11f, Offset(x + 22f, y + 24f))
            drawRoundRect(Color.White.copy(alpha = 0.18f), Offset(x + 42f, y + 16f), Size(114f, 8f), CornerRadius(3f, 3f))
            if (idx % 2 == 0) {
                val ay = 62f + sin(time * 3f + idx) * 4f
                drawArc(Color(0xFF7DD3FC).copy(alpha = 0.24f), 210f, 120f, false, Offset(x + 150f, ay), Size(32f, 32f), style = Stroke(3f))
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawTrollSwampBackdrop(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 235f
        var x = -(camX * 0.26f) % step - step
        var idx = ((camX * 0.26f) / step).toInt()
        while (x < viewW + step) {
            val y = 92f + (idx * 61).mod(170)
            drawRoundRect(Color(0xFF142E28).copy(alpha = 0.7f), Offset(x, y), Size(165f, 74f), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFFA3E635).copy(alpha = 0.28f), Offset(x, y), Size(165f, 74f), CornerRadius(8f, 8f), style = Stroke(2f))
            drawRect(Color(0xFF65A30D).copy(alpha = 0.3f), Offset(x, y), Size(165f, 14f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 14f
                tagPaint.color = android.graphics.Color.argb(120, 163, 230, 53)
                drawText(if (idx % 2 == 0) "[BAIT]" else "<TROLL>", x + 82f, y + 48f + sin(time * 5f + idx) * 2f, tagPaint)
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawBotServerBackdrop(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 165f
        var x = -(camX * 0.22f) % step - step
        var idx = ((camX * 0.22f) / step).toInt()
        while (x < viewW + step) {
            val h = 210f + (idx * 43).mod(130)
            val top = worldH - 70f - h
            drawRect(Color(0xFF0A2540).copy(alpha = 0.85f), Offset(x, top), Size(118f, h))
            drawRect(Color(0xFF22D3EE).copy(alpha = 0.25f), Offset(x, top), Size(118f, h), style = Stroke(2f))
            var ry = top + 16f; var row = 0
            while (ry < worldH - 85f) {
                drawRect(Color(0xFF071B30), Offset(x + 10f, ry), Size(98f, 16f))
                val blink = sin(time * 6f + idx + row) > 0f
                drawCircle(if (blink) Color(0xFF22D3EE).copy(alpha = 0.7f) else Color(0xFF38BDF8).copy(alpha = 0.22f), 3.5f, Offset(x + 22f, ry + 8f))
                drawCircle(Color(0xFF22C55E).copy(alpha = 0.45f), 3f, Offset(x + 34f, ry + 8f))
                ry += 26f; row++
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawPolemicCoreBackdrop(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 215f
        var x = -(camX * 0.26f) % step - step
        var idx = ((camX * 0.26f) / step).toInt()
        while (x < viewW + step) {
            val y = 95f + (idx * 53).mod(165)
            drawRoundRect(Color(0xFF261015).copy(alpha = 0.72f), Offset(x, y), Size(156f, 84f), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFFF59E0B).copy(alpha = 0.30f), Offset(x, y), Size(156f, 84f), CornerRadius(8f, 8f), style = Stroke(2f))
            drawRect(Color(0xFFEA580C).copy(alpha = 0.36f), Offset(x, y), Size(156f, 16f))
            for (b in 0..4) {
                val bh = 12f + ((idx + b) * 11).mod(34) + abs(sin(time * 4f + b)) * 8f
                drawRect(Color(0xFFFDE047).copy(alpha = 0.35f), Offset(x + 18f + b * 26f, y + 74f - bh), Size(16f, bh))
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawBossCoreBackdrop(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 195f
        var x = -(camX * 0.20f) % step - step
        var idx = ((camX * 0.20f) / step).toInt()
        while (x < viewW + step) {
            val pulse = abs(sin(time * 2.8f + idx))
            drawRect(Color(0xFF261240).copy(alpha = 0.75f), Offset(x, 60f), Size(72f, worldH - 130f))
            drawRect(Color(0xFFFACC15).copy(alpha = 0.12f + pulse * 0.12f), Offset(x + 32f, 60f), Size(8f, worldH - 130f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 16f
                tagPaint.color = android.graphics.Color.argb(95, 254, 240, 138)
                drawText(if (idx % 2 == 0) "MOD" else "BAN", x + 36f, 125f + (idx * 45).mod(140), tagPaint)
            }
            x += step; idx++
        }
    }

    // ---------- GROUND & PLATFORMS ----------
    fun drawPlatformTracks(
        scope: DrawScope,
        platforms: List<Platform>,
        theme: LevelTheme,
        time: Float,
    ) = with(scope) {
        val accent = Color(theme.trimColor)
        val drawnWheels = mutableSetOf<Pair<Int, Int>>()

        for (p in platforms) {
            when (p.motion) {
                PlatformMotion.VERTICAL -> {
                    val cx = p.baseX + p.width / 2f
                    val topY = p.baseY - p.motionRange + p.height / 2f
                    val botY = p.baseY + p.motionRange + p.height / 2f
                    drawLine(accent.copy(alpha = 0.25f), Offset(cx, topY), Offset(cx, botY), strokeWidth = 4f)
                    drawCircle(accent.copy(alpha = 0.45f), 5.5f, Offset(cx, topY))
                    drawCircle(accent.copy(alpha = 0.45f), 5.5f, Offset(cx, botY))
                }
                PlatformMotion.HORIZONTAL -> {
                    val cy = p.baseY + p.height / 2f
                    val leftX = p.baseX - p.motionRange + p.width / 2f
                    val rightX = p.baseX + p.motionRange + p.width / 2f
                    drawLine(accent.copy(alpha = 0.25f), Offset(leftX, cy), Offset(rightX, cy), strokeWidth = 4f)
                    drawCircle(accent.copy(alpha = 0.45f), 5.5f, Offset(leftX, cy))
                    drawCircle(accent.copy(alpha = 0.45f), 5.5f, Offset(rightX, cy))
                }
                PlatformMotion.ORBIT -> {
                    val hubX = p.baseX + p.width / 2f
                    val hubY = p.baseY + p.height / 2f
                    val key = hubX.toInt() to hubY.toInt()
                    if (drawnWheels.add(key)) {
                        // Ground support A-frame legs holding up the Ferris wheel
                        drawLine(Color(0xFF090D12).copy(alpha = 0.55f), Offset(hubX, hubY), Offset(hubX - 78f, 470f), strokeWidth = 10f)
                        drawLine(Color(0xFF090D12).copy(alpha = 0.55f), Offset(hubX, hubY), Offset(hubX + 78f, 470f), strokeWidth = 10f)
                        drawLine(accent.copy(alpha = 0.32f), Offset(hubX, hubY), Offset(hubX - 78f, 470f), strokeWidth = 4f)
                        drawLine(accent.copy(alpha = 0.32f), Offset(hubX, hubY), Offset(hubX + 78f, 470f), strokeWidth = 4f)
                        // Outer Ferris-wheel rim
                        drawCircle(accent.copy(alpha = 0.28f), radius = p.motionRange, center = Offset(hubX, hubY), style = Stroke(5f))
                        drawCircle(accent.copy(alpha = 0.14f), radius = p.motionRange * 0.62f, center = Offset(hubX, hubY), style = Stroke(2.5f))
                        // Glowing center axle hub
                        val pulse = 13f + abs(sin(time * 3f)) * 3f
                        drawCircle(Color(0xFF090D12), radius = pulse + 4f, center = Offset(hubX, hubY))
                        drawCircle(Color(theme.platformTop), radius = pulse, center = Offset(hubX, hubY))
                        drawCircle(Color(0xFF090D12), radius = 5f, center = Offset(hubX, hubY))
                    }
                    // Spoke connecting the hub to this upright gondola
                    val gx = p.x + p.width / 2f
                    val gy = p.y + p.height / 2f
                    drawLine(accent.copy(alpha = 0.42f), Offset(hubX, hubY), Offset(gx, gy), strokeWidth = 3.5f)
                    drawCircle(Color(theme.platformTop), radius = 4.5f, center = Offset(gx, gy))
                }
                PlatformMotion.STATIC -> Unit
            }
        }
    }

    fun drawPlatform(scope: DrawScope, plat: Platform, theme: LevelTheme, time: Float) = with(scope) {
        val isGround = !plat.isOneWay && plat.y >= 465f
        if (isGround) drawChapterGround(plat, theme, time) else drawChapterPlatform(plat, theme)
    }

    private fun DrawScope.drawChapterGround(plat: Platform, theme: LevelTheme, time: Float) {
        drawRect(Color(theme.groundBody), Offset(plat.x, plat.y), Size(plat.width, plat.height))

        when (theme) {
            LevelTheme.FACEBOOK -> {
                drawRect(Color(0xFF3B82F6), Offset(plat.x, plat.y), Size(plat.width, 10f))
                drawRect(Color(0xFFDBEAFE).copy(alpha = 0.7f), Offset(plat.x, plat.y), Size(plat.width, 3f))
                var bx = plat.x + 24f
                while (bx < plat.x + plat.width - 80f) {
                    drawRoundRect(Color(0xFF1E3A8A), Offset(bx, plat.y + 18f), Size(90f, 14f), CornerRadius(7f, 7f))
                    drawCircle(Color(0xFF60A5FA), 4f, Offset(bx + 10f, plat.y + 25f))
                    bx += 140f
                }
            }
            LevelTheme.YOUTUBE -> {
                drawRect(Color(0xFF27272A), Offset(plat.x, plat.y), Size(plat.width, 10f))
                drawRect(Color(0xFFEF4444), Offset(plat.x, plat.y), Size(plat.width, 7f))
                var bx = plat.x + 110f
                while (bx < plat.x + plat.width - 40f) {
                    drawRect(Color.White.copy(alpha = 0.65f), Offset(bx, plat.y + 1f), Size(4f, 9f))
                    drawCircle(Color(0xFFEF4444), 6f, Offset(bx + 52f, plat.y + 4f))
                    drawRect(Color(0xFF3F3F46), Offset(bx - 16f, plat.y + 20f), Size(68f, 12f))
                    bx += 210f
                }
            }
            LevelTheme.INSTAGRAM -> {
                val grad = Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFFA855F7), Color(0xFFF59E0B)))
                drawRect(brush = grad, topLeft = Offset(plat.x, plat.y), size = Size(plat.width, 9f))
                var bx = plat.x + 36f
                while (bx < plat.x + plat.width - 40f) {
                    drawCircle(Color(0xFF4A1D54), 10f, Offset(bx, plat.y + 28f))
                    drawCircle(Color(0xFFE879F9).copy(alpha = 0.7f), 10f, Offset(bx, plat.y + 28f), style = Stroke(2f))
                    bx += 130f
                }
            }
            LevelTheme.TIKTOK -> {
                drawRect(Color(0xFFF43F5E), Offset(plat.x, plat.y + 3f), Size(plat.width, 7f))
                drawRect(Color(0xFF2DD4BF), Offset(plat.x, plat.y), Size(plat.width, 6f))
                var bx = plat.x + 18f; var i = 0
                while (bx < plat.x + plat.width - 20f) {
                    val col = if (i % 2 == 0) Color(0xFF2DD4BF) else Color(0xFFF43F5E)
                    val pulseH = 10f + abs(sin(time * 6f + i)) * 12f
                    drawRect(col.copy(alpha = 0.65f), Offset(bx, plat.y + 16f), Size(14f, pulseH))
                    bx += 42f; i++
                }
            }
            LevelTheme.TWITTER -> {
                drawRect(Color(0xFF38BDF8), Offset(plat.x, plat.y), Size(plat.width, 8f))
                drawRect(Color(0xFFBAE6FD), Offset(plat.x, plat.y), Size(plat.width, 2.5f))
                var bx = plat.x + 30f
                while (bx < plat.x + plat.width - 50f) {
                    drawRect(Color(0xFF1E293B), Offset(bx, plat.y + 16f), Size(76f, 10f))
                    drawCircle(Color(0xFF38BDF8).copy(alpha = 0.7f), 4f, Offset(bx - 10f, plat.y + 21f))
                    bx += 155f
                }
            }
            LevelTheme.REDDIT -> {
                drawRect(Color(0xFFFF5722), Offset(plat.x, plat.y), Size(plat.width, 9f))
                drawRect(Color(0xFFFDBA74), Offset(plat.x, plat.y), Size(plat.width, 2.5f))
                var bx = plat.x + 36f; var i = 0
                while (bx < plat.x + plat.width - 36f) {
                    val up = i % 2 == 0
                    val arrow = Path().apply {
                        val ay = plat.y + 24f
                        if (up) {
                            moveTo(bx, ay - 7f); lineTo(bx + 7f, ay + 5f); lineTo(bx - 7f, ay + 5f)
                        } else {
                            moveTo(bx, ay + 7f); lineTo(bx + 7f, ay - 5f); lineTo(bx - 7f, ay - 5f)
                        }
                        close()
                    }
                    drawPath(arrow, if (up) Color(0xFFFF5722).copy(alpha = 0.78f) else Color(0xFF60A5FA).copy(alpha = 0.65f))
                    bx += 96f; i++
                }
            }
            LevelTheme.THREADS -> {
                drawRect(Color(0xFFE2E8F0), Offset(plat.x, plat.y), Size(plat.width, 7f))
                drawRect(Color(0xFF475569), Offset(plat.x, plat.y + 7f), Size(plat.width, 4f))
                var bx = plat.x + 28f
                while (bx < plat.x + plat.width - 80f) {
                    drawRoundRect(Color(0xFF334155), Offset(bx, plat.y + 19f), Size(74f, 12f), CornerRadius(6f, 6f))
                    drawRoundRect(Color(0xFFE2E8F0).copy(alpha = 0.45f), Offset(bx, plat.y + 19f), Size(74f, 12f), CornerRadius(6f, 6f), style = Stroke(1.6f))
                    bx += 126f
                }
            }
            LevelTheme.DISCORD -> {
                drawRect(Color(0xFF5865F2), Offset(plat.x, plat.y), Size(plat.width, 9f))
                drawRect(Color(0xFF818CF8), Offset(plat.x, plat.y), Size(plat.width, 3f))
                var bx = plat.x + 30f; var i = 0
                while (bx < plat.x + plat.width - 60f) {
                    drawRoundRect(Color(0xFF1E1F3A), Offset(bx, plat.y + 17f), Size(86f, 14f), CornerRadius(7f, 7f))
                    val dotCol = if (i % 3 == 0) Color(0xFF22C55E) else if (i % 3 == 1) Color(0xFFFACC15) else Color(0xFF818CF8)
                    drawCircle(dotCol, 4.5f, Offset(bx + 12f, plat.y + 24f))
                    bx += 132f; i++
                }
            }
            LevelTheme.WHATSAPP -> {
                drawRect(Color(0xFF22C55E), Offset(plat.x, plat.y), Size(plat.width, 9f))
                drawRect(Color(0xFFBBF7D0).copy(alpha = 0.8f), Offset(plat.x, plat.y), Size(plat.width, 2.5f))
                var bx = plat.x + 34f
                while (bx < plat.x + plat.width - 60f) {
                    drawRoundRect(Color(0xFF064E3B), Offset(bx, plat.y + 17f), Size(78f, 14f), CornerRadius(7f, 7f))
                    drawContext.canvas.nativeCanvas.apply {
                        tagPaint.textSize = 11f
                        tagPaint.color = android.graphics.Color.argb(190, 56, 189, 248)
                        drawText("✓✓", bx + 60f, plat.y + 28f, tagPaint)
                    }
                    bx += 130f
                }
            }
            LevelTheme.SNAPCHAT -> {
                drawRect(Color(0xFFFACC15), Offset(plat.x, plat.y), Size(plat.width, 10f))
                drawRect(Color(0xFFFEF9C3), Offset(plat.x, plat.y), Size(plat.width, 3f))
                var bx = plat.x + 36f
                while (bx < plat.x + plat.width - 40f) {
                    drawCircle(Color(0xFF1F2937), 8f, Offset(bx, plat.y + 26f))
                    drawCircle(Color.White.copy(alpha = 0.80f), 6f, Offset(bx, plat.y + 26f), style = Stroke(2f))
                    bx += 96f
                }
            }
            LevelTheme.POLEMIC_FACTORY -> {
                drawRect(Color(0xFFEA580C), Offset(plat.x, plat.y), Size(plat.width, 10f))
                var sx = plat.x
                while (sx < plat.x + plat.width) {
                    drawRect(Color(0xFFFDE047), Offset(sx, plat.y + 2f), Size(18f, 6f))
                    sx += 36f
                }
            }
            else -> {
                drawRect(Color(theme.groundTop), Offset(plat.x, plat.y), Size(plat.width, 9f))
                drawRect(Color(theme.trimColor).copy(alpha = 0.85f), Offset(plat.x, plat.y), Size(plat.width, 3f))
                var cx = plat.x + 28f
                while (cx < plat.x + plat.width - 30f) {
                    drawRect(Color(theme.trimColor).copy(alpha = 0.25f), Offset(cx, plat.y + 16f), Size(44f, 4f))
                    drawCircle(Color(theme.trimColor).copy(alpha = 0.5f), 3.5f, Offset(cx + 46f, plat.y + 18f))
                    cx += 110f
                }
            }
        }
        drawLine(Color(0xFF090D12), Offset(plat.x, plat.y), Offset(plat.x + plat.width, plat.y), strokeWidth = 2.5f)
    }

    private fun DrawScope.drawChapterPlatform(plat: Platform, theme: LevelTheme) {
        val r = CornerRadius(6f, 6f)
        drawRoundRect(Color.Black.copy(alpha = 0.30f), Offset(plat.x + 4f, plat.y + 6f), Size(plat.width, plat.height), r)
        drawRoundRect(Color(theme.platformBody), Offset(plat.x, plat.y), Size(plat.width, plat.height), r)

        when (theme) {
            LevelTheme.FACEBOOK -> {
                drawRoundRect(Color(0xFF3B82F6), Offset(plat.x, plat.y), Size(plat.width, 8f), r)
                drawCircle(Color(0xFFDBEAFE), 4.5f, Offset(plat.x + 14f, plat.y + plat.height * 0.62f))
                drawRoundRect(Color(0xFF60A5FA).copy(alpha = 0.5f), Offset(plat.x + 26f, plat.y + plat.height * 0.55f), Size((plat.width - 42f).coerceAtLeast(16f), 4f), CornerRadius(2f, 2f))
            }
            LevelTheme.YOUTUBE -> {
                drawRect(Color(0xFFEF4444), Offset(plat.x + 2f, plat.y + 1f), Size(plat.width - 4f, 6f))
                drawCircle(Color.White, 3.5f, Offset(plat.x + plat.width * 0.65f, plat.y + 4f))
                val tri = Path().apply {
                    val tx = plat.x + 14f; val ty = plat.y + plat.height * 0.62f
                    moveTo(tx - 4f, ty - 5f); lineTo(tx + 5f, ty); lineTo(tx - 4f, ty + 5f); close()
                }
                drawPath(tri, Color(0xFFFCA5A5))
            }
            LevelTheme.INSTAGRAM -> {
                val grad = Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFE879F9), Color(0xFFA855F7)))
                drawRect(brush = grad, topLeft = Offset(plat.x + 2f, plat.y + 1f), size = Size(plat.width - 4f, 6f))
                drawCircle(Color(0xFFFDE68A), 3.5f, Offset(plat.x + 14f, plat.y + plat.height * 0.62f))
                drawCircle(Color(0xFFE879F9), 3.5f, Offset(plat.x + 26f, plat.y + plat.height * 0.62f))
            }
            LevelTheme.TIKTOK -> {
                drawRect(Color(0xFFF43F5E), Offset(plat.x + 4f, plat.y + 2f), Size(plat.width - 6f, 6f))
                drawRect(Color(0xFF2DD4BF), Offset(plat.x + 1f, plat.y + 1f), Size(plat.width - 6f, 5f))
                var tx = plat.x + 16f
                while (tx < plat.x + plat.width - 14f) {
                    drawRect(Color(0xFF5EEAD4).copy(alpha = 0.55f), Offset(tx, plat.y + plat.height - 7f), Size(8f, 4f))
                    tx += 22f
                }
            }
            LevelTheme.TWITTER -> {
                drawRect(Color(0xFF38BDF8), Offset(plat.x + 2f, plat.y + 1f), Size(plat.width - 4f, 6f))
                drawCircle(Color(0xFF38BDF8), 4.5f, Offset(plat.x + 14f, plat.y + plat.height * 0.62f))
                drawRect(Color(0xFFBAE6FD).copy(alpha = 0.45f), Offset(plat.x + 26f, plat.y + plat.height * 0.56f), Size((plat.width - 42f).coerceAtLeast(16f), 4f))
            }
            LevelTheme.REDDIT -> {
                drawRect(Color(0xFFFF5722), Offset(plat.x + 2f, plat.y + 1f), Size(plat.width - 4f, 6f))
                val tx = plat.x + 15f; val ty = plat.y + plat.height * 0.62f
                val up = Path().apply { moveTo(tx, ty - 5f); lineTo(tx + 5f, ty + 4f); lineTo(tx - 5f, ty + 4f); close() }
                drawPath(up, Color(0xFFFF8A65))
                drawRect(Color(0xFFFDBA74).copy(alpha = 0.42f), Offset(plat.x + 28f, plat.y + plat.height * 0.56f), Size((plat.width - 42f).coerceAtLeast(16f), 4f))
            }
            LevelTheme.THREADS -> {
                drawRect(Color(0xFFE2E8F0), Offset(plat.x + 2f, plat.y + 1f), Size(plat.width - 4f, 5f))
                drawCircle(Color(0xFFE2E8F0).copy(alpha = 0.8f), 4.5f, Offset(plat.x + 14f, plat.y + plat.height * 0.62f), style = Stroke(2f))
                drawRoundRect(Color(0xFFCBD5E1).copy(alpha = 0.45f), Offset(plat.x + 26f, plat.y + plat.height * 0.56f), Size((plat.width - 42f).coerceAtLeast(16f), 4f), CornerRadius(2f, 2f))
            }
            LevelTheme.DISCORD -> {
                drawRect(Color(0xFF5865F2), Offset(plat.x + 2f, plat.y + 1f), Size(plat.width - 4f, 6f))
                drawCircle(Color(0xFF22C55E), 4.5f, Offset(plat.x + 14f, plat.y + plat.height * 0.62f))
                drawRect(Color(0xFFA5B4FC).copy(alpha = 0.5f), Offset(plat.x + 26f, plat.y + plat.height * 0.56f), Size((plat.width - 42f).coerceAtLeast(16f), 4f))
            }
            LevelTheme.WHATSAPP -> {
                drawRect(Color(0xFF22C55E), Offset(plat.x + 2f, plat.y + 1f), Size(plat.width - 4f, 6f))
                drawRect(Color(0xFF86EFAC).copy(alpha = 0.45f), Offset(plat.x + 12f, plat.y + plat.height * 0.56f), Size((plat.width - 44f).coerceAtLeast(12f), 4f))
                drawContext.canvas.nativeCanvas.apply {
                    tagPaint.textSize = 9.5f
                    tagPaint.color = android.graphics.Color.argb(220, 56, 189, 248)
                    drawText("✓✓", plat.x + plat.width - 16f, plat.y + plat.height * 0.72f, tagPaint)
                }
            }
            LevelTheme.SNAPCHAT -> {
                drawRect(Color(0xFFFACC15), Offset(plat.x + 2f, plat.y + 1f), Size(plat.width - 4f, 7f))
                drawCircle(Color.White, 4.5f, Offset(plat.x + 14f, plat.y + plat.height * 0.66f))
                drawRect(Color(0xFFFEF08A).copy(alpha = 0.55f), Offset(plat.x + 26f, plat.y + plat.height * 0.58f), Size((plat.width - 42f).coerceAtLeast(16f), 4f))
            }
            LevelTheme.BOT_SERVER -> {
                drawRect(Color(0xFF38BDF8), Offset(plat.x + 2f, plat.y + 1f), Size(plat.width - 4f, 6f))
                var lx = plat.x + 14f; var lIdx = 0
                while (lx < plat.x + plat.width - 14f) {
                    drawCircle(if (lIdx % 2 == 0) Color(0xFF22D3EE) else Color(0xFF22C55E), 3f, Offset(lx, plat.y + plat.height * 0.62f))
                    lx += 20f; lIdx++
                }
            }
            else -> {
                drawRect(Color(theme.platformTop), Offset(plat.x + 2f, plat.y + 1f), Size(plat.width - 4f, 6f))
                drawRect(Color(theme.trimColor).copy(alpha = 0.7f), Offset(plat.x + 2f, plat.y + 1f), Size(plat.width - 4f, 2.5f))
                drawCircle(Color(theme.trimColor).copy(alpha = 0.65f), 3.5f, Offset(plat.x + 14f, plat.y + plat.height * 0.62f))
            }
        }
        if (plat.motion != PlatformMotion.STATIC) {
            val midX = plat.x + plat.width / 2f
            val midY = plat.y + plat.height / 2f
            // Subtle glowing center pivot rivet so players immediately spot moving platforms
            drawCircle(Color(0xFF090D12), 5.5f, Offset(midX, midY))
            drawCircle(Color(theme.platformTop), 3.2f, Offset(midX, midY))
            val glyph = when (plat.motion) {
                PlatformMotion.VERTICAL -> "⇅"
                PlatformMotion.HORIZONTAL -> "⇄"
                PlatformMotion.ORBIT -> "◎"
                else -> ""
            }
            if (glyph.isNotEmpty()) {
                drawContext.canvas.nativeCanvas.apply {
                    tagPaint.textSize = 10f
                    tagPaint.color = android.graphics.Color.argb(210, 255, 255, 255)
                    drawText(glyph, plat.x + plat.width - 12f, plat.y + plat.height * 0.72f, tagPaint)
                }
            }
        }
        drawRoundRect(Color(0xFF090D12), Offset(plat.x, plat.y), Size(plat.width, plat.height), r, style = Stroke(2.4f))
    }
}
