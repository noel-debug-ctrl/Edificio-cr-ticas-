package com.example.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.abs
import kotlin.math.sin

/**
 * Three distinct sky gradients and cyberspace backgrounds each for the 5 new chapters:
 * Reddit, Threads, Discord, WhatsApp, and Snapchat (15 scenes total).
 */
internal object NewSocialBackdrops {

    private val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Typeface.MONOSPACE
        isFakeBoldText = true
    }

    fun skyColors(theme: LevelTheme, variant: Int): Pair<Color, Color>? = when (theme) {
        LevelTheme.REDDIT -> when (variant.mod(3)) {
            0 -> Color(0xFF1F0C08) to Color(0xFF5C1E10)
            1 -> Color(0xFF271108) to Color(0xFF6B340E)
            else -> Color(0xFF141115) to Color(0xFF3E1812)
        }
        LevelTheme.THREADS -> when (variant.mod(3)) {
            0 -> Color(0xFF0E0F14) to Color(0xFF272A34)
            1 -> Color(0xFF12141A) to Color(0xFF383C4A)
            else -> Color(0xFF0B0D12) to Color(0xFF1F2633)
        }
        LevelTheme.DISCORD -> when (variant.mod(3)) {
            0 -> Color(0xFF111329) to Color(0xFF2F3478)
            1 -> Color(0xFF1B1035) to Color(0xFF4A2570)
            else -> Color(0xFF0E182E) to Color(0xFF25356B)
        }
        LevelTheme.WHATSAPP -> when (variant.mod(3)) {
            0 -> Color(0xFF06211B) to Color(0xFF0E4A3A)
            1 -> Color(0xFF082624) to Color(0xFF0B524B)
            else -> Color(0xFF0A2416) to Color(0xFF165B33)
        }
        LevelTheme.SNAPCHAT -> when (variant.mod(3)) {
            0 -> Color(0xFF2D2505) to Color(0xFF705D0A)
            1 -> Color(0xFF141928) to Color(0xFF3B3612)
            else -> Color(0xFF331B06) to Color(0xFF7C4D0B)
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
            LevelTheme.REDDIT -> when (v) {
                0 -> drawRedditFeed(camX, viewW, worldH, time)
                1 -> drawRedditAwards(camX, viewW, worldH, time)
                else -> drawRedditAma(camX, viewW, worldH, time)
            }
            LevelTheme.THREADS -> when (v) {
                0 -> drawThreadsLoops(camX, viewW, worldH, time)
                1 -> drawThreadsQuotes(camX, viewW, worldH, time)
                else -> drawThreadsEcho(camX, viewW, worldH, time)
            }
            LevelTheme.DISCORD -> when (v) {
                0 -> drawDiscordVoice(camX, viewW, worldH, time)
                1 -> drawDiscordNitro(camX, viewW, worldH, time)
                else -> drawDiscordServer(camX, viewW, worldH, time)
            }
            LevelTheme.WHATSAPP -> when (v) {
                0 -> drawWhatsAppChats(camX, viewW, worldH, time)
                1 -> drawWhatsAppAudio(camX, viewW, worldH, time)
                else -> drawWhatsAppStickers(camX, viewW, worldH, time)
            }
            LevelTheme.SNAPCHAT -> when (v) {
                0 -> drawSnapchatGhosts(camX, viewW, worldH, time)
                1 -> drawSnapchatMap(camX, viewW, worldH, time)
                else -> drawSnapchatStreaks(camX, viewW, worldH, time)
            }
            else -> Unit
        }
    }

    // ---------- REDDIT (3 variantes) ----------
    private fun DrawScope.drawRedditFeed(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 240f
        var x = -(camX * 0.24f) % step - step
        var idx = ((camX * 0.24f) / step).toInt()
        while (x < viewW + step) {
            val y = 88f + (idx * 53).mod(145)
            drawRoundRect(Color(0xFF2B120C).copy(alpha = 0.60f), Offset(x, y), Size(188f, 114f), CornerRadius(10f, 10f))
            drawRoundRect(Color(0xFFFF5722).copy(alpha = 0.32f), Offset(x, y), Size(188f, 114f), CornerRadius(10f, 10f), style = Stroke(2f))
            // Upvote / Downvote arrows column
            val ax = x + 22f
            val bob = sin(time * 3f + idx) * 3f
            drawUpArrow(ax, y + 36f + bob, Color(0xFFFF5722).copy(alpha = 0.72f), 11f)
            drawUpArrow(ax, y + 82f - bob, Color(0xFF60A5FA).copy(alpha = 0.55f), -11f)
            drawRoundRect(Color.White.copy(alpha = 0.16f), Offset(x + 44f, y + 22f), Size(118f, 9f), CornerRadius(3f, 3f))
            drawRoundRect(Color(0xFFFF8A65).copy(alpha = 0.20f), Offset(x + 44f, y + 44f), Size(128f, 48f), CornerRadius(6f, 6f))
            x += step; idx++
        }
    }

    private fun DrawScope.drawRedditAwards(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 215f
        var x = -(camX * 0.22f) % step - step
        var idx = ((camX * 0.22f) / step).toInt()
        while (x < viewW + step) {
            val cy = 128f + (idx * 61).mod(150) + sin(time * 2.2f + idx) * 8f
            val col = when (idx.mod(3)) {
                0 -> Color(0xFFFACC15)
                1 -> Color(0xFFFF5722)
                else -> Color(0xFF67E8F9)
            }
            drawCircle(col.copy(alpha = 0.16f), 42f, Offset(x, cy))
            drawCircle(col.copy(alpha = 0.44f), 34f, Offset(x, cy), style = Stroke(3.5f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 22f
                tagPaint.color = android.graphics.Color.argb(170, 255, 237, 213)
                drawText(if (idx % 2 == 0) "▲" else "★", x, cy + 8f, tagPaint)
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawRedditAma(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 250f
        var x = -(camX * 0.26f) % step - step
        var idx = ((camX * 0.26f) / step).toInt()
        while (x < viewW + step) {
            val y = 92f + (idx * 47).mod(125)
            drawRoundRect(Color(0xFF1A1416).copy(alpha = 0.72f), Offset(x, y), Size(184f, 118f), CornerRadius(8f, 8f))
            drawRect(Color(0xFFFF5722).copy(alpha = 0.38f), Offset(x, y), Size(184f, 22f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 11f
                tagPaint.color = android.graphics.Color.argb(190, 255, 247, 237)
                drawText("r/AMATROLL", x + 64f, y + 15f, tagPaint)
            }
            for (r in 0..3) {
                val w = 75f + ((idx + r) * 29).mod(82)
                drawRoundRect(Color(0xFFFDBA74).copy(alpha = 0.20f), Offset(x + 14f, y + 36f + r * 18f), Size(w, 8f), CornerRadius(3f, 3f))
            }
            x += step; idx++
        }
    }

    // ---------- THREADS (3 variantes) ----------
    private fun DrawScope.drawThreadsLoops(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 215f
        var x = -(camX * 0.22f) % step - step
        var idx = ((camX * 0.22f) / step).toInt()
        while (x < viewW + step) {
            val cy = 148f + (idx * 59).mod(145) + sin(time * 2f + idx) * 7f
            drawCircle(Color(0xFFE2E8F0).copy(alpha = 0.14f), 58f, Offset(x, cy), style = Stroke(3.5f))
            drawCircle(Color(0xFF94A3B8).copy(alpha = 0.22f), 36f, Offset(x + 10f, cy), style = Stroke(2.5f))
            drawLine(Color(0xFFE2E8F0).copy(alpha = 0.18f), Offset(x, cy + 58f), Offset(x, worldH - 70f), strokeWidth = 2.5f)
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 26f
                tagPaint.color = android.graphics.Color.argb(120, 241, 245, 249)
                drawText("@", x + 2f, cy + 9f, tagPaint)
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawThreadsQuotes(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 245f
        var x = -(camX * 0.24f) % step - step
        var idx = ((camX * 0.24f) / step).toInt()
        while (x < viewW + step) {
            val y = 92f + (idx * 53).mod(135)
            drawRoundRect(Color(0xFF1F2430).copy(alpha = 0.65f), Offset(x, y), Size(182f, 112f), CornerRadius(18f, 18f))
            drawRoundRect(Color(0xFFE2E8F0).copy(alpha = 0.26f), Offset(x, y), Size(182f, 112f), CornerRadius(18f, 18f), style = Stroke(2f))
            drawRoundRect(Color.White.copy(alpha = 0.14f), Offset(x + 42f, y + 36f), Size(116f, 8f), CornerRadius(3f, 3f))
            drawRoundRect(Color.White.copy(alpha = 0.10f), Offset(x + 42f, y + 54f), Size(92f, 8f), CornerRadius(3f, 3f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 36f
                tagPaint.color = android.graphics.Color.argb(125, 226, 232, 240)
                drawText("“", x + 26f, y + 48f, tagPaint)
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawThreadsEcho(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 200f
        var x = -(camX * 0.26f) % step - step
        var idx = ((camX * 0.26f) / step).toInt()
        while (x < viewW + step) {
            val cy = 140f + (idx * 67).mod(160)
            val expand = ((time * 28f + idx * 35f) % 72f)
            drawCircle(Color(0xFFE2E8F0).copy(alpha = (1f - expand / 72f) * 0.28f), 16f + expand, Offset(x, cy), style = Stroke(2.2f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 18f
                tagPaint.color = android.graphics.Color.argb(130, 226, 232, 240)
                drawText(if (idx % 2 == 0) "@" else "↳", x, cy + 6f, tagPaint)
            }
            x += step; idx++
        }
    }

    // ---------- DISCORD (3 variantes) ----------
    private fun DrawScope.drawDiscordVoice(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 235f
        var x = -(camX * 0.24f) % step - step
        var idx = ((camX * 0.24f) / step).toInt()
        while (x < viewW + step) {
            val y = 94f + (idx * 53).mod(125)
            drawRoundRect(Color(0xFF1E1F3A).copy(alpha = 0.65f), Offset(x, y), Size(184f, 128f), CornerRadius(12f, 12f))
            drawRoundRect(Color(0xFF818CF8).copy(alpha = 0.28f), Offset(x, y), Size(184f, 128f), CornerRadius(12f, 12f), style = Stroke(2f))
            for (u in 0..1) {
                val ux = x + 54f + u * 76f
                val uy = y + 66f
                val speaking = sin(time * 5f + idx + u * 2f) > 0.1f
                if (speaking) {
                    drawCircle(Color(0xFF22C55E).copy(alpha = 0.62f), 27f, Offset(ux, uy), style = Stroke(4f))
                }
                drawCircle(Color(0xFF5865F2).copy(alpha = 0.55f), 21f, Offset(ux, uy))
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawDiscordNitro(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 225f
        var x = -(camX * 0.22f) % step - step
        var idx = ((camX * 0.22f) / step).toInt()
        while (x < viewW + step) {
            val cy = 128f + (idx * 61).mod(155) + sin(time * 3f + idx) * 8f
            val gem = Path().apply {
                moveTo(x, cy - 30f); lineTo(x + 26f, cy); lineTo(x, cy + 30f); lineTo(x - 26f, cy); close()
            }
            drawPath(gem, Color(0xFFF472B6).copy(alpha = 0.22f))
            drawPath(gem, Color(0xFFC084FC).copy(alpha = 0.45f), style = Stroke(2.5f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 11f
                tagPaint.color = android.graphics.Color.argb(145, 245, 208, 254)
                drawText("#nitro", x, cy + 50f, tagPaint)
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawDiscordServer(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 205f
        var x = -(camX * 0.26f) % step - step
        var idx = ((camX * 0.26f) / step).toInt()
        while (x < viewW + step) {
            val y = 92f + (idx * 47).mod(155)
            drawRoundRect(Color(0xFF312E81).copy(alpha = 0.42f), Offset(x, y), Size(148f, 52f), CornerRadius(24f, 24f))
            drawRoundRect(Color(0xFF818CF8).copy(alpha = 0.30f), Offset(x, y), Size(148f, 52f), CornerRadius(24f, 24f), style = Stroke(2f))
            val pulse = 0.5f + sin(time * 6f + idx) * 0.3f
            drawCircle(Color(0xFFEF4444).copy(alpha = pulse), 13f, Offset(x + 132f, y + 6f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 13f
                tagPaint.color = android.graphics.Color.argb(160, 224, 231, 255)
                drawText(if (idx % 2 == 0) "#general" else "@everyone", x + 68f, y + 31f, tagPaint)
                tagPaint.textSize = 10f
                drawText("1", x + 132f, y + 10f, tagPaint)
            }
            x += step; idx++
        }
    }

    // ---------- WHATSAPP (3 variantes) ----------
    private fun DrawScope.drawWhatsAppChats(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 225f
        var x = -(camX * 0.24f) % step - step
        var idx = ((camX * 0.24f) / step).toInt()
        while (x < viewW + step) {
            val y = 88f + (idx * 57).mod(155)
            val isRight = idx % 2 == 0
            val bubbleCol = if (isRight) Color(0xFF14532D) else Color(0xFF1F2937)
            drawRoundRect(bubbleCol.copy(alpha = 0.65f), Offset(x, y), Size(176f, 68f), CornerRadius(14f, 14f))
            drawRoundRect(Color(0xFF22C55E).copy(alpha = 0.30f), Offset(x, y), Size(176f, 68f), CornerRadius(14f, 14f), style = Stroke(2f))
            drawRoundRect(Color.White.copy(alpha = 0.16f), Offset(x + 18f, y + 20f), Size(110f, 8f), CornerRadius(3f, 3f))
            drawRoundRect(Color.White.copy(alpha = 0.10f), Offset(x + 18f, y + 38f), Size(74f, 7f), CornerRadius(3f, 3f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 14f
                tagPaint.color = android.graphics.Color.argb(175, 56, 189, 248)
                drawText("✓✓", x + 150f, y + 54f + sin(time * 2f + idx) * 1.5f, tagPaint)
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawWhatsAppAudio(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 240f
        var x = -(camX * 0.26f) % step - step
        var idx = ((camX * 0.26f) / step).toInt()
        while (x < viewW + step) {
            val y = 104f + (idx * 53).mod(155)
            // Status ring behind voice note pill
            drawCircle(Color(0xFF22C55E).copy(alpha = 0.28f), 32f, Offset(x + 28f, y + 24f), style = Stroke(3.5f))
            drawRoundRect(Color(0xFF064E3B).copy(alpha = 0.68f), Offset(x + 56f, y), Size(150f, 48f), CornerRadius(22f, 22f))
            drawRoundRect(Color(0xFF4ADE80).copy(alpha = 0.30f), Offset(x + 56f, y), Size(150f, 48f), CornerRadius(22f, 22f), style = Stroke(2f))
            // Animated voice waveform bars
            for (b in 0..8) {
                val bh = 8f + abs(sin(time * 5.2f + b * 0.8f + idx)) * 24f
                drawRoundRect(Color(0xFF86EFAC).copy(alpha = 0.55f), Offset(x + 76f + b * 13f, y + 24f - bh / 2f), Size(6f, bh), CornerRadius(2f, 2f))
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawWhatsAppStickers(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 210f
        var x = -(camX * 0.22f) % step - step
        var idx = ((camX * 0.22f) / step).toInt()
        while (x < viewW + step) {
            val y = 96f + (idx * 61).mod(155) + sin(time * 2.5f + idx) * 6f
            drawRoundRect(Color(0xFF14532D).copy(alpha = 0.55f), Offset(x, y), Size(92f, 92f), CornerRadius(18f, 18f))
            drawRoundRect(Color(0xFF86EFAC).copy(alpha = 0.32f), Offset(x, y), Size(92f, 92f), CornerRadius(18f, 18f), style = Stroke(2.5f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 26f
                tagPaint.color = android.graphics.Color.argb(170, 220, 252, 231)
                drawText(if (idx % 3 == 0) "☕" else if (idx % 3 == 1) "🔇" else "✓✓", x + 46f, y + 56f, tagPaint)
            }
            x += step; idx++
        }
    }

    // ---------- SNAPCHAT (3 variantes) ----------
    private fun DrawScope.drawSnapchatGhosts(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 225f
        var x = -(camX * 0.24f) % step - step
        var idx = ((camX * 0.24f) / step).toInt()
        while (x < viewW + step) {
            val y = 90f + (idx * 53).mod(135) + sin(time * 2.4f + idx) * 7f
            // Yellow snap frame
            drawRoundRect(Color(0xFFFACC15).copy(alpha = 0.16f), Offset(x, y), Size(118f, 166f), CornerRadius(16f, 16f))
            drawRoundRect(Color(0xFFFDE047).copy(alpha = 0.42f), Offset(x, y), Size(118f, 166f), CornerRadius(16f, 16f), style = Stroke(2.5f))
            // Minimal rounded ghost silhouette
            val gx = x + 59f
            val gy = y + 84f
            drawCircle(Color.White.copy(alpha = 0.36f), 26f, Offset(gx, gy - 12f))
            drawRoundRect(Color.White.copy(alpha = 0.36f), Offset(gx - 26f, gy - 12f), Size(52f, 38f), CornerRadius(10f, 10f))
            x += step; idx++
        }
    }

    private fun DrawScope.drawSnapchatMap(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 250f
        var x = -(camX * 0.20f) % step - step
        var idx = ((camX * 0.20f) / step).toInt()
        while (x < viewW + step) {
            val cy = 175f + (idx * 53).mod(125)
            val radar = ((time * 36f + idx * 45f) % 92f)
            drawCircle(Color(0xFFFACC15).copy(alpha = (1f - radar / 92f) * 0.30f), 14f + radar, Offset(x, cy), style = Stroke(2.5f))
            // Map pin
            drawCircle(Color(0xFFFACC15).copy(alpha = 0.65f), 13f, Offset(x, cy - 12f))
            drawCircle(Color(0xFF0F172A), 5f, Offset(x, cy - 12f))
            x += step; idx++
        }
    }

    private fun DrawScope.drawSnapchatStreaks(camX: Float, viewW: Float, worldH: Float, time: Float) {
        val step = 205f
        var x = -(camX * 0.28f) % step - step
        var idx = ((camX * 0.28f) / step).toInt()
        while (x < viewW + step) {
            val cy = 128f + (idx * 59).mod(155) + sin(time * 4f + idx) * 9f
            // Shutter flash ring
            drawCircle(Color(0xFFFDE047).copy(alpha = 0.20f), 38f, Offset(x, cy), style = Stroke(3f))
            drawContext.canvas.nativeCanvas.apply {
                tagPaint.textSize = 26f
                tagPaint.color = android.graphics.Color.argb(180, 254, 240, 138)
                drawText(if (idx % 2 == 0) "🔥" else "⚡", x, cy + 9f, tagPaint)
                tagPaint.textSize = 11f
                drawText("${(idx.mod(9) + 1) * 30}d", x, cy + 30f, tagPaint)
            }
            x += step; idx++
        }
    }

    private fun DrawScope.drawUpArrow(cx: Float, cy: Float, color: Color, h: Float) {
        val p = Path().apply {
            moveTo(cx, cy - h)
            lineTo(cx + abs(h), cy + h * 0.6f)
            lineTo(cx - abs(h), cy + h * 0.6f)
            close()
        }
        drawPath(p, color)
    }
}
