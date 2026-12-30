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
 * Three distinct sky gradients and cyberspace backgrounds each for
 * Facebook, YouTube, Instagram, TikTok, and Twitter (15 scenes total).
 */
internal object SocialBackdrops {

    private val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.MONOSPACE
        isFakeBoldText = true
    }

    fun skyColors(theme: LevelTheme, variant: Int): Pair<Color, Color>? = when (theme) {
        LevelTheme.FACEBOOK -> when (variant.mod(3)) {
            0 -> Color(0xFF0A1D42) to Color(0xFF173D7A)
            1 -> Color(0xFF0B253A) to Color(0xFF0E4B68)
            else -> Color(0xFF131A44) to Color(0xFF283A7E)
        }
        LevelTheme.YOUTUBE -> when (variant.mod(3)) {
            0 -> Color(0xFF1E0B0E) to Color(0xFF471219)
            1 -> Color(0xFF1E0A26) to Color(0xFF53142C)
            else -> Color(0xFF18181B) to Color(0xFF3F2316)
        }
        LevelTheme.INSTAGRAM -> when (variant.mod(3)) {
            0 -> Color(0xFF220E36) to Color(0xFF6B1E5C)
            1 -> Color(0xFF3B152A) to Color(0xFF8C3B2B)
            else -> Color(0xFF19123B) to Color(0xFF831843)
        }
        LevelTheme.TIKTOK -> when (variant.mod(3)) {
            0 -> Color(0xFF070C14) to Color(0xFF12262E)
            1 -> Color(0xFF090D16) to Color(0xFF2C1324)
            else -> Color(0xFF0D0A1A) to Color(0xFF16323C)
        }
        LevelTheme.TWITTER -> when (variant.mod(3)) {
            0 -> Color(0xFF081424) to Color(0xFF102E4F)
            1 -> Color(0xFF0A1320) to Color(0xFF182A46)
            else -> Color(0xFF091B2C) to Color(0xFF0E4766)
        }
        else -> null
    }

    fun draw(
        scope: DrawScope,
        theme: LevelTheme,
        camX: Float,
        viewW: Float,
        worldH: Float,
        time: Float,
        variant: Int,
    ) = with(scope) {
        val v = variant.mod(3)
        when (theme) {
            LevelTheme.FACEBOOK -> when (v) {
                0 -> drawFacebookFeed(camX, viewW, worldH, time)
                1 -> drawFacebookMarketplace(camX, viewW, worldH, time)
                else -> drawFacebookGroups(camX, viewW, worldH, time)
            }
            LevelTheme.YOUTUBE -> when (v) {
                0 -> drawYouTubeVideos(camX, viewW, worldH, time)
                1 -> drawYouTubeLive(camX, viewW, worldH, time)
                else -> drawYouTubeAwards(camX, viewW, worldH, time)
            }
            LevelTheme.INSTAGRAM -> when (v) {
                0 -> drawInstagramStories(camX, viewW, worldH, time)
                1 -> drawInstagramExplore(camX, viewW, worldH, time)
                else -> drawInstagramLive(camX, viewW, worldH, time)
            }
            LevelTheme.TIKTOK -> when (v) {
                0 -> drawTikTokGlitch(camX, viewW, worldH, time)
                1 -> drawTikTokForYou(camX, viewW, worldH, time)
                else -> drawTikTokLive(camX, viewW, worldH, time)
            }
            LevelTheme.TWITTER -> when (v) {
                0 -> drawTwitterThreads(camX, viewW, worldH, time)
                1 -> drawTwitterTrends(camX, viewW, worldH, time)
                else -> drawTwitterSpaces(camX, viewW, worldH, time)
            }
            else -> Unit
        }
    }

    // ---------- FACEBOOK (3 variantes) ----------
    private fun DrawScope.drawFacebookFeed(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 230f
        var x = -(camX * 0.22f) % step - step
        var idx = ((camX * 0.22f) / step).toInt()
        while (x < viewW + step) {
            val h = 145f + (idx * 37).mod(70)
            val top = worldH - h - 115f - (idx * 29).mod(85)
            drawRoundRect(Color(0xFF1E3A8A).copy(alpha = 0.44f), Offset(x, top), Size(185f, h), CornerRadius(12f, 12f))
            drawRoundRect(Color(0xFF60A5FA).copy(alpha = 0.20f), Offset(x, top), Size(185f, h), CornerRadius(12f, 12f), style = Stroke(2f))
            drawCircle(Color(0xFF93C5FD).copy(alpha = 0.35f), 14f, Offset(x + 24f, top + 24f))
            drawRoundRect(Color.White.copy(alpha = 0.16f), Offset(x + 48f, top + 16f), Size(92f, 8f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFF3B82F6).copy(alpha = 0.22f), Offset(x + 14f, top + 48f), Size(157f, h - 76f), CornerRadius(6f, 6f))
            drawCircle(Color(0xFF3B82F6).copy(alpha = 0.44f), 6f, Offset(x + 24f, top + h - 15f))
            drawCircle(Color(0xFFEF4444).copy(alpha = 0.38f), 6f, Offset(x + 38f, top + h - 15f))
            drawCircle(Color(0xFFF59E0B).copy(alpha = 0.38f), 6f, Offset(x + 52f, top + h - 15f))
            x += step; idx++
        }
        drawFloatingGlyphs(camX, viewW, 280f, 0.40f, time, 24f, Color(0xFF3B82F6).copy(alpha = 0.25f), android.graphics.Color.argb(105, 219, 234, 254)) {
            if (it % 2 == 0) "f" else "👍"
        }
    }

    private fun DrawScope.drawFacebookMarketplace(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 215f
        var x = -(camX * 0.24f) % step - step
        var idx = ((camX * 0.24f) / step).toInt()
        while (x < viewW + step) {
            val y = 98f + (idx * 53).mod(145)
            // Listing card
            drawRoundRect(Color(0xFF0C4A6E).copy(alpha = 0.50f), Offset(x, y), Size(146f, 152f), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFF38BDF8).copy(alpha = 0.26f), Offset(x, y), Size(146f, 152f), CornerRadius(10f, 10f), style = Stroke(2f))
            drawRoundRect(Color(0xFF0284C7).copy(alpha = 0.28f), Offset(x + 10f, y + 10f), Size(126f, 88f), CornerRadius(7f, 7f))
            // Price pill
            drawRoundRect(Color(0xFF22D3EE).copy(alpha = 0.32f), Offset(x + 12f, y + 108f), Size(68f, 20f), CornerRadius(6f, 6f))
            // Notification red dot blinking on corner
            val pulse = 0.5f + sin(time * 5f + idx) * 0.3f
            drawCircle(Color(0xFFEF4444).copy(alpha = pulse), 12f, Offset(x + 136f, y + 10f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 11f
                tagPaint.color = android.graphics.Color.argb(145, 224, 242, 254)
                drawText("$${(idx.mod(5) + 1) * 50}", x + 46f, y + 122f, tagPaint)
                tagPaint.textSize = 10f
                drawText("9+", x + 136f, y + 14f, tagPaint)
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawFacebookGroups(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 250f
        var x = -(camX * 0.20f) % step - step
        var idx = ((camX * 0.20f) / step).toInt()
        while (x < viewW + step) {
            val y = 84f + (idx * 47).mod(110)
            // Community banner + overlapping member bubbles
            drawRoundRect(Color(0xFF1E3A8A).copy(alpha = 0.40f), Offset(x, y), Size(198f, 92f), CornerRadius(14f, 14f))
            drawRoundRect(Color(0xFF93C5FD).copy(alpha = 0.25f), Offset(x, y), Size(198f, 92f), CornerRadius(14f, 14f), style = Stroke(2f))
            for (m in 0..3) {
                drawCircle(Color(0xFF60A5FA).copy(alpha = 0.35f), 16f, Offset(x + 36f + m * 22f, y + 48f))
                drawCircle(Color(0xFF1E3A8A), 14f, Offset(x + 36f + m * 22f, y + 48f))
            }
            // Piolín / blessing star badge
            val sy = y + 20f + sin(time * 2.5f + idx) * 6f
            drawCircle(Color(0xFFFDE047).copy(alpha = 0.28f), 20f, Offset(x + 162f, sy + 28f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 18f
                tagPaint.color = android.graphics.Color.argb(140, 254, 240, 138)
                drawText(if (idx % 2 == 0) "★" else "☀", x + 162f, sy + 35f, tagPaint)
            }
            x += step; idx++
        }
        drawFloatingGlyphs(camX, viewW, 290f, 0.35f, time, 18f, Color(0xFF60A5FA).copy(alpha = 0.16f), android.graphics.Color.argb(100, 191, 219, 254)) {
            if (it % 2 == 0) "♥" else "AMÉN"
        }
    }

    // ---------- YOUTUBE (3 variantes) ----------
    private fun DrawScope.drawYouTubeVideos(camX: Float, viewW: Float, worldH: Float, time: Float) {
        drawEqBars(camX, viewW, worldH, time, Color(0xFFEF4444), Color(0xFFFCA5A5), 0.16f)
        val step = 270f
        var x = -(camX * 0.28f) % step - step
        var idx = ((camX * 0.28f) / step).toInt()
        while (x < viewW + step) {
            val y = 92f + (idx * 61).mod(145)
            drawRoundRect(Color(0xFF18181B).copy(alpha = 0.65f), Offset(x, y), Size(205f, 122f), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFFEF4444).copy(alpha = 0.30f), Offset(x, y), Size(205f, 122f), CornerRadius(10f, 10f), style = Stroke(2f))
            drawPlayBadge(x + 102f, y + 55f, Color(0xFFDC2626).copy(alpha = 0.50f), 44f, 28f)
            drawRect(Color.White.copy(alpha = 0.14f), Offset(x + 10f, y + 106f), Size(185f, 4f))
            drawRect(Color(0xFFEF4444).copy(alpha = 0.60f), Offset(x + 10f, y + 106f), Size(115f, 4f))
            x += step; idx++
        }
    }

    private fun DrawScope.drawYouTubeLive(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 240f
        var x = -(camX * 0.24f) % step - step
        var idx = ((camX * 0.24f) / step).toInt()
        while (x < viewW + step) {
            val y = 86f + (idx * 59).mod(125)
            // Live chat panel + superchat bars
            drawRoundRect(Color(0xFF2E1038).copy(alpha = 0.58f), Offset(x, y), Size(176f, 168f), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFFF43F5E).copy(alpha = 0.30f), Offset(x, y), Size(176f, 168f), CornerRadius(10f, 10f), style = Stroke(2f))
            // Blinking LIVE pill
            val blink = if (sin(time * 6f + idx) > 0f) 0.72f else 0.36f
            drawRoundRect(Color(0xFFEF4444).copy(alpha = blink), Offset(x + 12f, y + 12f), Size(54f, 20f), CornerRadius(5f, 5f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 11f
                tagPaint.color = android.graphics.Color.argb(215, 255, 255, 255)
                drawText("LIVE", x + 39f, y + 26f, tagPaint)
            }
            // Superchat colored bars
            val barColors = listOf(Color(0xFF22D3EE), Color(0xFFFACC15), Color(0xFFFB7185), Color(0xFF34D399))
            for (b in 0..3) {
                val shift = sin(time * 2.5f + b + idx) * 6f
                drawRoundRect(barColors[(b + idx).mod(4)].copy(alpha = 0.30f), Offset(x + 14f, y + 46f + b * 28f + shift * 0.25f), Size(148f, 20f), CornerRadius(6f, 6f))
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawYouTubeAwards(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 255f
        var x = -(camX * 0.22f) % step - step
        var idx = ((camX * 0.22f) / step).toInt()
        while (x < viewW + step) {
            val isGold = idx % 2 == 0
            val y = 100f + (idx * 41).mod(130) + sin(time * 2f + idx) * 6f
            val plaqueColor = if (isGold) Color(0xFFFACC15) else Color(0xFFE2E8F0)
            drawRoundRect(plaqueColor.copy(alpha = 0.16f), Offset(x, y), Size(138f, 168f), CornerRadius(12f, 12f))
            drawRoundRect(plaqueColor.copy(alpha = 0.42f), Offset(x, y), Size(138f, 168f), CornerRadius(12f, 12f), style = Stroke(3f))
            drawPlayBadge(x + 69f, y + 74f, plaqueColor.copy(alpha = 0.45f), 56f, 36f)
            drawRoundRect(plaqueColor.copy(alpha = 0.25f), Offset(x + 28f, y + 128f), Size(82f, 10f), CornerRadius(4f, 4f))
            x += step; idx++
        }
    }

    // ---------- INSTAGRAM (3 variantes) ----------
    private fun DrawScope.drawInstagramStories(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 220f
        var x = -(camX * 0.24f) % step - step
        var idx = ((camX * 0.24f) / step).toInt()
        val ringBrush = Brush.linearGradient(colors = listOf(Color(0xFFF59E0B), Color(0xFFEC4899), Color(0xFF8B5CF6)))
        while (x < viewW + step) {
            val y = 90f + (idx * 53).mod(165)
            val pulse = sin(time * 2.4f + idx) * 4f
            drawCircle(Color(0xFF24112E).copy(alpha = 0.55f), 42f + pulse, Offset(x + 56f, y + 56f))
            drawCircle(brush = ringBrush, radius = 44f + pulse, center = Offset(x + 56f, y + 56f), alpha = 0.42f, style = Stroke(5f))
            drawRoundRect(Color(0xFF4A1D54).copy(alpha = 0.36f), Offset(x + 118f, y + 38f), Size(74f, 118f), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFFE879F9).copy(alpha = 0.26f), Offset(x + 118f, y + 38f), Size(74f, 118f), CornerRadius(10f, 10f), style = Stroke(2f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 20f
                tagPaint.color = android.graphics.Color.argb(125, 253, 230, 138)
                drawText(if (idx % 2 == 0) "♥" else "✦", x + 56f, y + 63f, tagPaint)
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawInstagramExplore(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 200f
        var x = -(camX * 0.26f) % step - step
        var idx = ((camX * 0.26f) / step).toInt()
        while (x < viewW + step) {
            val y = 86f + (idx * 67).mod(135)
            // Polaroid gallery frame
            drawRoundRect(Color(0xFFFDE68A).copy(alpha = 0.14f), Offset(x, y), Size(134f, 158f), CornerRadius(8f, 8f))
            drawRoundRect(Color(0xFFF59E0B).copy(alpha = 0.30f), Offset(x, y), Size(134f, 158f), CornerRadius(8f, 8f), style = Stroke(2f))
            val fill = if (idx % 2 == 0) Color(0xFFEC4899) else Color(0xFFF97316)
            drawRoundRect(fill.copy(alpha = 0.22f), Offset(x + 10f, y + 10f), Size(114f, 112f), CornerRadius(5f, 5f))
            // Sun / lens circle
            val glow = sin(time * 2.2f + idx) * 4f
            drawCircle(Color(0xFFFDE047).copy(alpha = 0.24f), 26f + glow, Offset(x + 67f, y + 66f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 14f
                tagPaint.color = android.graphics.Color.argb(125, 254, 243, 199)
                drawText("#AESTHETIC", x + 67f, y + 142f, tagPaint)
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawInstagramLive(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 175f
        var x = -(camX * 0.28f) % step - step
        var idx = ((camX * 0.28f) / step).toInt()
        while (x < viewW + step) {
            val cy = 120f + (idx * 53).mod(170)
            val rad = 34f + abs(sin(time * 3f + idx)) * 24f
            drawCircle(Color(0xFFF43F5E).copy(alpha = 0.14f), rad * 1.4f, Offset(x, cy))
            drawCircle(Color(0xFFE879F9).copy(alpha = 0.28f), rad, Offset(x, cy), style = Stroke(2.5f))
            val riseY = worldH - 95f - ((time * 48f + idx * 71f) % (worldH - 130f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 24f
                tagPaint.color = android.graphics.Color.argb(145, 244, 114, 182)
                drawText("♥", x + 28f + sin(time * 4f + idx) * 10f, riseY, tagPaint)
            }
            x += step; idx++
        }
    }

    // ---------- TIKTOK (3 variantes) ----------
    private fun DrawScope.drawTikTokGlitch(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val pillarStep = 145f
        var px = -(camX * 0.20f) % pillarStep - pillarStep
        var pIdx = ((camX * 0.20f) / pillarStep).toInt()
        while (px < viewW + pillarStep) {
            val h = 160f + (pIdx * 47).mod(170)
            val top = worldH - 70f - h
            val shift = sin(time * 7f + pIdx) * 4f
            drawRect(Color(0xFF2DD4BF).copy(alpha = 0.16f), Offset(px - 3f + shift, top), Size(18f, h))
            drawRect(Color(0xFFF43F5E).copy(alpha = 0.16f), Offset(px + 3f - shift, top), Size(18f, h))
            drawRect(Color(0xFF1F2937).copy(alpha = 0.55f), Offset(px, top), Size(18f, h))
            px += pillarStep; pIdx++
        }
        val step = 250f
        var x = -(camX * 0.36f) % step - step
        var idx = ((camX * 0.36f) / step).toInt()
        while (x < viewW + step) {
            val cy = 115f + (idx * 67).mod(140) + sin(time * 3f + idx) * 10f
            drawRoundRect(Color(0xFF0F172A).copy(alpha = 0.6f), Offset(x, cy), Size(86f, 128f), CornerRadius(12f, 12f))
            drawRoundRect(Color(0xFF2DD4BF).copy(alpha = 0.34f), Offset(x - 3f, cy), Size(86f, 128f), CornerRadius(12f, 12f), style = Stroke(2f))
            drawRoundRect(Color(0xFFF43F5E).copy(alpha = 0.34f), Offset(x + 3f, cy), Size(86f, 128f), CornerRadius(12f, 12f), style = Stroke(2f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 28f
                tagPaint.color = android.graphics.Color.argb(145, 94, 234, 212)
                drawText("♪", x + 41f, cy + 72f, tagPaint)
                tagPaint.color = android.graphics.Color.argb(125, 244, 63, 94)
                drawText("♪", x + 45f, cy + 74f, tagPaint)
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawTikTokForYou(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 210f
        var x = -(camX * 0.25f) % step - step
        var idx = ((camX * 0.25f) / step).toInt()
        while (x < viewW + step) {
            val y = 78f + (idx * 43).mod(95) + sin(time * 2.5f + idx) * 6f
            drawRoundRect(Color(0xFF1E1B2E).copy(alpha = 0.62f), Offset(x, y), Size(112f, 194f), CornerRadius(14f, 14f))
            drawRoundRect(Color(0xFFF43F5E).copy(alpha = 0.28f), Offset(x, y), Size(112f, 194f), CornerRadius(14f, 14f), style = Stroke(2.2f))
            // Side action circles (like/comment/share)
            for (c in 0..2) {
                drawCircle(if (c == 0) Color(0xFFF43F5E).copy(alpha = 0.45f) else Color(0xFF2DD4BF).copy(alpha = 0.36f), 9f, Offset(x + 92f, y + 92f + c * 28f))
            }
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 11f
                tagPaint.color = android.graphics.Color.argb(145, 248, 250, 252)
                drawText("FYP", x + 46f, y + 28f, tagPaint)
                tagPaint.textSize = 16f
                tagPaint.color = android.graphics.Color.argb(145, 94, 234, 212)
                drawText("▲", x + 56f, y + 178f - sin(time * 4f + idx) * 4f, tagPaint)
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawTikTokLive(camX: Float, viewW: Float, worldH: Float, time: Float) {
        drawEqBars(camX, viewW, worldH, time, Color(0xFF2DD4BF), Color(0xFFF43F5E), 0.18f)
        val step = 230f
        var x = -(camX * 0.28f) % step - step
        var idx = ((camX * 0.28f) / step).toInt()
        while (x < viewW + step) {
            val cy = 155f + (idx * 59).mod(135)
            val pulse = abs(sin(time * 4f + idx)) * 26f
            drawCircle(Color(0xFF2DD4BF).copy(alpha = 0.20f), 42f + pulse, Offset(x, cy), style = Stroke(3f))
            drawCircle(Color(0xFFF43F5E).copy(alpha = 0.18f), 28f + pulse * 0.7f, Offset(x, cy), style = Stroke(2.5f))
            // Gift diamond icon
            val diamond = Path().apply {
                moveTo(x, cy - 16f); lineTo(x + 16f, cy); lineTo(x, cy + 16f); lineTo(x - 16f, cy); close()
            }
            drawPath(diamond, Color(0xFFFDE047).copy(alpha = 0.42f))
            x += step; idx++
        }
    }

    // ---------- TWITTER (3 variantes) ----------
    private fun DrawScope.drawTwitterThreads(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 240f
        var x = -(camX * 0.25f) % step - step
        var idx = ((camX * 0.25f) / step).toInt()
        while (x < viewW + step) {
            val y1 = 82f + (idx * 31).mod(65)
            val y2 = y1 + 105f
            drawLine(Color(0xFF38BDF8).copy(alpha = 0.30f), Offset(x + 26f, y1 + 24f), Offset(x + 26f, y2 + 24f), strokeWidth = 3f)
            drawRoundRect(Color(0xFF0F172A).copy(alpha = 0.65f), Offset(x, y1), Size(188f, 76f), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFF0EA5E9).copy(alpha = 0.28f), Offset(x, y1), Size(188f, 76f), CornerRadius(10f, 10f), style = Stroke(2f))
            drawCircle(Color(0xFF38BDF8).copy(alpha = 0.45f), 11f, Offset(x + 26f, y1 + 24f))
            drawRoundRect(Color(0xFFBAE6FD).copy(alpha = 0.22f), Offset(x + 48f, y1 + 16f), Size(110f, 8f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFF0F172A).copy(alpha = 0.58f), Offset(x + 10f, y2), Size(176f, 68f), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFF38BDF8).copy(alpha = 0.22f), Offset(x + 10f, y2), Size(176f, 68f), CornerRadius(10f, 10f), style = Stroke(1.8f))
            drawCircle(Color(0xFF60A5FA).copy(alpha = 0.45f), 10f, Offset(x + 26f, y2 + 24f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 18f
                tagPaint.color = android.graphics.Color.argb(115, 186, 230, 253)
                drawText(if (idx % 2 == 0) "#" else "@", x + 195f, y1 + 20f + sin(time * 2f + idx) * 5f, tagPaint)
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawTwitterTrends(camX: Float, viewW: Float, worldH: Float, time: Float) {
        // Giant spike graph line across skyline
        val linePath = Path()
        val step = 64f
        var x = -(camX * 0.20f) % step - step
        var idx = ((camX * 0.20f) / step).toInt()
        var first = true
        while (x < viewW + step * 2) {
            val py = 260f - ((idx * 53).mod(130)) - sin(time * 3f + idx) * 14f
            if (first) { linePath.moveTo(x, py); first = false } else linePath.lineTo(x, py)
            drawCircle(Color(0xFF38BDF8).copy(alpha = 0.42f), 4f, Offset(x, py))
            x += step; idx++
        }
        drawPath(linePath, Color(0xFF38BDF8).copy(alpha = 0.32f), style = Stroke(3.5f))

        // Breaking banner cards
        val cStep = 285f
        var cx = -(camX * 0.32f) % cStep - cStep
        var cIdx = ((camX * 0.32f) / cStep).toInt()
        while (cx < viewW + cStep) {
            val cy = 96f + (cIdx * 47).mod(105)
            drawRoundRect(Color(0xFF0F172A).copy(alpha = 0.68f), Offset(cx, cy), Size(184f, 44f), CornerRadius(8f, 8f))
            drawRect(Color(0xFFEF4444).copy(alpha = 0.55f), Offset(cx, cy), Size(10f, 44f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 13f
                tagPaint.color = android.graphics.Color.argb(145, 224, 242, 254)
                drawText(if (cIdx % 2 == 0) "#TRENDING" else "HILO 1/99", cx + 98f, cy + 27f, tagPaint)
            }
            cx += cStep; cIdx++
        }
    }

    private fun DrawScope.drawTwitterSpaces(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 225f
        var x = -(camX * 0.22f) % step - step
        var idx = ((camX * 0.22f) / step).toInt()
        while (x < viewW + step) {
            val cy = 155f + (idx * 61).mod(140)
            val pulse = abs(sin(time * 3.5f + idx)) * 22f
            drawCircle(Color(0xFF38BDF8).copy(alpha = 0.14f), 46f + pulse, Offset(x, cy))
            drawCircle(Color(0xFF0EA5E9).copy(alpha = 0.32f), 38f + pulse * 0.5f, Offset(x, cy), style = Stroke(2.5f))
            drawCircle(Color(0xFF0284C7).copy(alpha = 0.45f), 26f, Offset(x, cy))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 18f
                tagPaint.color = android.graphics.Color.argb(180, 224, 242, 254)
                drawText(if (idx % 2 == 0) "✓" else "◉", x, cy + 6f, tagPaint)
            }
            x += step; idx++
        }
    }

    // ---------- Shared Helpers ----------
    internal fun DrawScope.drawPlayBadge(cx: Float, cy: Float, bg: Color, w: Float, h: Float) {
        drawRoundRect(bg, Offset(cx - w / 2f, cy - h / 2f), Size(w, h), CornerRadius(8f, 8f))
        val tri = Path().apply {
            moveTo(cx - w * 0.14f, cy - h * 0.28f)
            lineTo(cx + w * 0.22f, cy)
            lineTo(cx - w * 0.14f, cy + h * 0.28f)
            close()
        }
        drawPath(tri, Color.White.copy(alpha = 0.65f))
    }

    internal fun DrawScope.drawEqBars(
        camX: Float,
        viewW: Float,
        worldH: Float,
        time: Float,
        barColor: Color,
        capColor: Color,
        parallax: Float,
    ) {
        val eqStep = 34f
        var ex = -(camX * parallax) % eqStep - eqStep
        var eIdx = ((camX * parallax) / eqStep).toInt()
        while (ex < viewW + eqStep) {
            val amp = 45f + abs(sin(time * 4.2f + eIdx * 0.7f)) * 95f + (eIdx * 19).mod(50)
            drawRect(barColor.copy(alpha = 0.14f), Offset(ex, worldH - 70f - amp), Size(20f, amp))
            drawRect(capColor.copy(alpha = 0.24f), Offset(ex, worldH - 70f - amp), Size(20f, 5f))
            ex += eqStep; eIdx++
        }
    }

    internal fun DrawScope.drawFloatingGlyphs(
        camX: Float,
        viewW: Float,
        step: Float,
        parallax: Float,
        time: Float,
        textSize: Float,
        bgCircle: Color,
        textColor: Int,
        glyphFor: (Int) -> String,
    ) {
        var tx = -(camX * parallax) % step - step
        var tIdx = ((camX * parallax) / step).toInt()
        while (tx < viewW + step) {
            val fy = 78f + (tIdx * 43).mod(90) + sin(time * 2f + tIdx) * 8f
            drawCircle(bgCircle, 22f, Offset(tx, fy))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = textSize
                tagPaint.color = textColor
                drawText(glyphFor(tIdx), tx, fy + textSize * 0.33f, tagPaint)
            }
            tx += step; tIdx++
        }
    }
}
