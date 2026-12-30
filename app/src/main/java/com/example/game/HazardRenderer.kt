package com.example.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object HazardRenderer {

    private val ink = Color(0xFF090D12)
    private val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }

    fun drawHazard(scope: DrawScope, h: Hazard, time: Float) {
        val snap = HazardSimulation.evaluate(h, time)
        when (h.type) {
            HazardType.SPIKES -> scope.drawClassicSpikes(h, time)
            HazardType.RETRACTABLE_SPIKES -> scope.drawRetractableSpikes(h, snap, time)
            HazardType.LASER -> scope.drawCensorLaser(h, snap, time)
            HazardType.BAN_HAMMER -> scope.drawBanHammer(h, snap, time)
            HazardType.SAW -> scope.drawAlgorithmSaw(h, snap)
        }
    }

    private fun DrawScope.drawClassicSpikes(h: Hazard, time: Float) {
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
            drawPath(spikePath, color = ink, style = Stroke(1.5f))
            sx += 16f
        }
    }

    private fun DrawScope.drawRetractableSpikes(h: Hazard, snap: HazardSnapshot, time: Float) {
        val baseTop = h.y + h.height - 6f
        val blink = sin(time * 24f) > 0f

        // Ground metallic slot with hazard stripe accents
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(h.x - 4f, baseTop),
            size = Size(h.width + 8f, 10f),
            cornerRadius = CornerRadius(3f, 3f),
        )
        drawRoundRect(
            color = if (snap.warning && blink) Color(0xFFFACC15) else Color(0xFF475569),
            topLeft = Offset(h.x - 4f, baseTop),
            size = Size(h.width + 8f, 10f),
            cornerRadius = CornerRadius(3f, 3f),
            style = Stroke(1.8f),
        )

        // Draw yellow/black caution ticks along the slot lip
        var stripeX = h.x
        while (stripeX < h.x + h.width - 6f) {
            drawRect(
                color = if (snap.warning && blink) Color(0xFFEF4444) else Color(0xFFFACC15),
                topLeft = Offset(stripeX, baseTop + 3f),
                size = Size(7f, 4f),
            )
            stripeX += 14f
        }

        // Emerging spikes proportional to progress
        if (snap.progress > 0.02f) {
            val spikeFullH = h.height + 10f
            val curH = spikeFullH * snap.progress
            val tipY = baseTop + 2f - curH
            val bodyColor = when {
                snap.warning -> if (blink) Color(0xFFFDE047) else Color(0xFFFB923C)
                snap.isActiveDamage -> Color(0xFFE11D48)
                else -> Color(0xFFCBD5E1)
            }
            var sx = h.x
            while (sx < h.x + h.width - 8f) {
                val spike = Path().apply {
                    moveTo(sx + 1f, baseTop + 2f)
                    lineTo(sx + 8f, tipY)
                    lineTo(sx + 15f, baseTop + 2f)
                    close()
                }
                drawPath(spike, color = bodyColor)
                // Metallic highlight edge
                drawLine(
                    color = Color.White.copy(alpha = 0.55f),
                    start = Offset(sx + 4.5f, baseTop - 1f),
                    end = Offset(sx + 8f, tipY + 2f),
                    strokeWidth = 1.6f,
                )
                drawPath(spike, color = ink, style = Stroke(1.6f))
                sx += 16f
            }
        }
    }

    private fun DrawScope.drawCensorLaser(h: Hazard, snap: HazardSnapshot, time: Float) {
        val isHorizontal = h.width >= h.height
        val baseCx = h.x + h.width / 2f
        val baseCy = h.y + h.height / 2f
        val curCx = snap.x + snap.width / 2f
        val curCy = snap.y + snap.height / 2f

        // Guide rail / orbit path so moving laser trajectories are always readable
        when (h.laserMotion) {
            LaserMotion.HORIZONTAL -> {
                drawLine(
                    color = Color(0xFFF43F5E).copy(alpha = 0.36f),
                    start = Offset(baseCx - h.moveRange, baseCy),
                    end = Offset(baseCx + h.moveRange, baseCy),
                    strokeWidth = 3f,
                    pathEffect = dashEffect,
                )
            }
            LaserMotion.VERTICAL -> {
                drawLine(
                    color = Color(0xFFF43F5E).copy(alpha = 0.36f),
                    start = Offset(baseCx, baseCy - h.moveRange),
                    end = Offset(baseCx, baseCy + h.moveRange),
                    strokeWidth = 3f,
                    pathEffect = dashEffect,
                )
            }
            LaserMotion.CIRCULAR -> {
                drawCircle(
                    color = Color(0xFFF43F5E).copy(alpha = 0.32f),
                    radius = h.moveRange,
                    center = Offset(baseCx, baseCy),
                    style = Stroke(width = 2.5f, pathEffect = dashEffect),
                )
                // Central pivot arm connecting hub to orbiting censor beam
                drawLine(
                    color = Color(0xFF334155),
                    start = Offset(baseCx, baseCy),
                    end = Offset(curCx, curCy),
                    strokeWidth = 4f,
                )
                drawCircle(Color(0xFF1E293B), radius = 9f, center = Offset(baseCx, baseCy))
                drawCircle(Color(0xFFF43F5E), radius = 4f, center = Offset(baseCx, baseCy))
                drawCircle(ink, radius = 9f, center = Offset(baseCx, baseCy), style = Stroke(2f))
            }
            LaserMotion.STATIC -> Unit
        }

        // Compute emitter endpoints (using snap visual area slightly expanded)
        val x = snap.x - 1f
        val y = snap.y - 1f
        val w = snap.width + 2f
        val bh = snap.height + 2f

        val pulse = sin(time * 22f) * 0.5f + 0.5f

        // Beam rendering
        if (snap.isActiveDamage) {
            // Outer neon halo
            if (isHorizontal) {
                drawRoundRect(
                    color = Color(0xFFFF1744).copy(alpha = 0.36f + pulse * 0.2f),
                    topLeft = Offset(x, y - 5f),
                    size = Size(w, bh + 10f),
                    cornerRadius = CornerRadius(6f, 6f),
                )
                drawRect(Color(0xFFF43F5E), Offset(x, y), Size(w, bh))
                drawRect(
                    color = Color(0xFFFFE4E6),
                    topLeft = Offset(x + 2f, y + bh * 0.28f),
                    size = Size((w - 4f).coerceAtLeast(1f), bh * 0.44f),
                )
                // Subtle comic "CENSURA" stamp on wide beams
                if (w >= 68f) {
                    labelPaint.textSize = 9.5f
                    labelPaint.color = 0xFF881337.toInt()
                    drawContext.canvas.nativeCanvas.drawText("CENSURA", curCx, curCy + 3.2f, labelPaint)
                }
            } else {
                drawRoundRect(
                    color = Color(0xFFFF1744).copy(alpha = 0.36f + pulse * 0.2f),
                    topLeft = Offset(x - 5f, y),
                    size = Size(w + 10f, bh),
                    cornerRadius = CornerRadius(6f, 6f),
                )
                drawRect(Color(0xFFF43F5E), Offset(x, y), Size(w, bh))
                drawRect(
                    color = Color(0xFFFFE4E6),
                    topLeft = Offset(x + w * 0.28f, y + 2f),
                    size = Size(w * 0.44f, (bh - 4f).coerceAtLeast(1f)),
                )
            }
        } else if (snap.warning) {
            val warnColor = if (pulse > 0.5f) Color(0xFFFACC15) else Color(0xFFFB7185)
            drawLine(
                color = warnColor,
                start = if (isHorizontal) Offset(x, curCy) else Offset(curCx, y),
                end = if (isHorizontal) Offset(x + w, curCy) else Offset(curCx, y + bh),
                strokeWidth = 3f,
                pathEffect = dashEffect,
            )
        }

        // Sleek emitter caps at both ends of the laser
        val capColor = if (snap.isActiveDamage) Color(0xFF1E293B) else Color(0xFF334155)
        val lensColor = when {
            snap.isActiveDamage -> Color(0xFFFF1744)
            snap.warning -> Color(0xFFFACC15)
            else -> Color(0xFF475569)
        }
        if (isHorizontal) {
            val capW = 10f
            val capH = (bh + 8f).coerceAtLeast(18f)
            drawRoundRect(capColor, Offset(x - capW * 0.6f, curCy - capH / 2f), Size(capW, capH), CornerRadius(3f, 3f))
            drawRoundRect(ink, Offset(x - capW * 0.6f, curCy - capH / 2f), Size(capW, capH), CornerRadius(3f, 3f), style = Stroke(1.8f))
            drawCircle(lensColor, radius = 3.2f, center = Offset(x + capW * 0.2f, curCy))

            drawRoundRect(capColor, Offset(x + w - capW * 0.4f, curCy - capH / 2f), Size(capW, capH), CornerRadius(3f, 3f))
            drawRoundRect(ink, Offset(x + w - capW * 0.4f, curCy - capH / 2f), Size(capW, capH), CornerRadius(3f, 3f), style = Stroke(1.8f))
            drawCircle(lensColor, radius = 3.2f, center = Offset(x + w - capW * 0.2f, curCy))
        } else {
            val capW = (w + 8f).coerceAtLeast(18f)
            val capH = 10f
            drawRoundRect(capColor, Offset(curCx - capW / 2f, y - capH * 0.6f), Size(capW, capH), CornerRadius(3f, 3f))
            drawRoundRect(ink, Offset(curCx - capW / 2f, y - capH * 0.6f), Size(capW, capH), CornerRadius(3f, 3f), style = Stroke(1.8f))
            drawCircle(lensColor, radius = 3.2f, center = Offset(curCx, y + capH * 0.2f))

            drawRoundRect(capColor, Offset(curCx - capW / 2f, y + bh - capH * 0.4f), Size(capW, capH), CornerRadius(3f, 3f))
            drawRoundRect(ink, Offset(curCx - capW / 2f, y + bh - capH * 0.4f), Size(capW, capH), CornerRadius(3f, 3f), style = Stroke(1.8f))
            drawCircle(lensColor, radius = 3.2f, center = Offset(curCx, y + bh - capH * 0.2f))
        }
    }

    private fun DrawScope.drawBanHammer(h: Hazard, snap: HazardSnapshot, time: Float) {
        val floorY = h.y + h.height
        val cx = h.x + h.width / 2f
        val shakeX = if (snap.warning) sin(time * 58f) * 3.5f else 0f
        val headX = h.x + shakeX
        val headY = snap.y
        val headW = h.width
        val headH = HazardSimulation.BAN_HAMMER_HEAD_HEIGHT

        // Floor danger shadow / telegraph zone
        val shadowAlpha = when {
            snap.isGroundedSlam -> 0.55f
            snap.warning -> 0.35f + (sin(time * 24f) * 0.5f + 0.5f) * 0.35f
            else -> 0.14f + snap.progress * 0.28f
        }
        drawRect(
            color = (if (snap.warning) Color(0xFFEF4444) else ink).copy(alpha = shadowAlpha),
            topLeft = Offset(h.x + 2f, floorY - 7f),
            size = Size(h.width - 4f, 8f),
        )
        if (snap.warning) {
            drawLine(
                color = Color(0xFFFACC15).copy(alpha = 0.72f),
                start = Offset(h.x + 4f, h.y + headH),
                end = Offset(h.x + 4f, floorY),
                strokeWidth = 2f,
                pathEffect = dashEffect,
            )
            drawLine(
                color = Color(0xFFFACC15).copy(alpha = 0.72f),
                start = Offset(h.x + h.width - 4f, h.y + headH),
                end = Offset(h.x + h.width - 4f, floorY),
                strokeWidth = 2f,
                pathEffect = dashEffect,
            )
        }

        // Top anchor mount & steel piston shaft
        drawRect(Color(0xFF334155), Offset(cx - 16f, h.y - 10f), Size(32f, 12f))
        drawRect(ink, Offset(cx - 16f, h.y - 10f), Size(32f, 12f), style = Stroke(2f))
        drawRect(Color(0xFF64748B), Offset(cx + shakeX - 6f, h.y), Size(12f, (headY - h.y + 4f).coerceAtLeast(2f)))
        drawRect(ink, Offset(cx + shakeX - 6f, h.y), Size(12f, (headY - h.y + 4f).coerceAtLeast(2f)), style = Stroke(1.8f))

        // Impact shockwave when slammed onto floor
        if (snap.isGroundedSlam) {
            drawLine(Color(0xFFFACC15), Offset(headX - 18f, floorY - 10f), Offset(headX - 4f, floorY - 3f), strokeWidth = 3f)
            drawLine(Color(0xFFFACC15), Offset(headX + headW + 4f, floorY - 3f), Offset(headX + headW + 18f, floorY - 10f), strokeWidth = 3f)
        }

        // Giant comic gavel head
        drawRoundRect(
            color = if (snap.warning) Color(0xFFB91C1C) else Color(0xFF991B1B),
            topLeft = Offset(headX, headY),
            size = Size(headW, headH),
            cornerRadius = CornerRadius(8f, 8f),
        )
        // Metallic crimson top highlight & amber rim band
        drawRoundRect(
            color = Color(0xFFDC2626),
            topLeft = Offset(headX + 5f, headY + 4f),
            size = Size((headW - 10f).coerceAtLeast(8f), 11f),
            cornerRadius = CornerRadius(4f, 4f),
        )
        drawRect(
            color = Color(0xFFFACC15),
            topLeft = Offset(headX, headY + headH - 11f),
            size = Size(headW, 6f),
        )
        // Left & right mallet bumper caps
        drawRoundRect(Color(0xFF1E293B), Offset(headX - 3f, headY + 3f), Size(9f, headH - 6f), CornerRadius(3f, 3f))
        drawRoundRect(Color(0xFF1E293B), Offset(headX + headW - 6f, headY + 3f), Size(9f, headH - 6f), CornerRadius(3f, 3f))
        drawRoundRect(ink, Offset(headX, headY), Size(headW, headH), CornerRadius(8f, 8f), style = Stroke(2.6f))

        labelPaint.textSize = 15f
        labelPaint.color = 0xFFFFFFFF.toInt()
        drawContext.canvas.nativeCanvas.drawText("BAN", cx + shakeX, headY + 28f, labelPaint)
    }

    private fun DrawScope.drawAlgorithmSaw(h: Hazard, snap: HazardSnapshot) {
        val baseCx = h.x + h.width / 2f
        val baseCy = h.y + h.height / 2f
        val cx = snap.x + snap.width / 2f
        val cy = snap.y + snap.height / 2f
        val radius = h.width / 2f

        // Visible slotted rail behind patrol path
        if (h.moveRange > 2f) {
            if (!h.verticalAxis) {
                drawLine(ink, Offset(baseCx - h.moveRange, baseCy), Offset(baseCx + h.moveRange, baseCy), strokeWidth = 10f)
                drawLine(Color(0xFF475569), Offset(baseCx - h.moveRange, baseCy), Offset(baseCx + h.moveRange, baseCy), strokeWidth = 5f)
                drawCircle(Color(0xFFFACC15), radius = 4f, center = Offset(baseCx - h.moveRange, baseCy))
                drawCircle(Color(0xFFFACC15), radius = 4f, center = Offset(baseCx + h.moveRange, baseCy))
            } else {
                drawLine(ink, Offset(baseCx, baseCy - h.moveRange), Offset(baseCx, baseCy + h.moveRange), strokeWidth = 10f)
                drawLine(Color(0xFF475569), Offset(baseCx, baseCy - h.moveRange), Offset(baseCx, baseCy + h.moveRange), strokeWidth = 5f)
                drawCircle(Color(0xFFFACC15), radius = 4f, center = Offset(baseCx, baseCy - h.moveRange))
                drawCircle(Color(0xFFFACC15), radius = 4f, center = Offset(baseCx, baseCy + h.moveRange))
            }
        }

        // Spinning beveled sawblade
        val deg = snap.angleRad * (180f / PI.toFloat())
        rotate(degrees = deg, pivot = Offset(cx, cy)) {
            val teeth = 10
            val outerR = radius + 4f
            val innerR = radius * 0.72f
            val path = Path()
            for (i in 0 until teeth) {
                val a0 = (i.toFloat() / teeth) * 2f * PI.toFloat()
                val a1 = ((i + 0.35f) / teeth) * 2f * PI.toFloat()
                val a2 = ((i + 0.65f) / teeth) * 2f * PI.toFloat()
                val x0 = cx + cos(a0) * innerR
                val y0 = cy + sin(a0) * innerR
                val x1 = cx + cos(a1) * outerR
                val y1 = cy + sin(a1) * outerR
                val x2 = cx + cos(a2) * innerR
                val y2 = cy + sin(a2) * innerR
                if (i == 0) path.moveTo(x0, y0) else path.lineTo(x0, y0)
                path.lineTo(x1, y1)
                path.lineTo(x2, y2)
            }
            path.close()
            drawPath(path, color = Color(0xFFCBD5E1))
            drawPath(path, color = ink, style = Stroke(2.2f))

            // Crimson warning ring & core bolt
            drawCircle(Color(0xFFE11D48), radius = radius * 0.56f, center = Offset(cx, cy))
            drawCircle(ink, radius = radius * 0.56f, center = Offset(cx, cy), style = Stroke(1.8f))
            drawCircle(Color(0xFF1E293B), radius = radius * 0.28f, center = Offset(cx, cy))
            drawCircle(Color(0xFFFACC15), radius = radius * 0.14f, center = Offset(cx, cy))
        }
    }
}
