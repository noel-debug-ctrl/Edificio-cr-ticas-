package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Stylized 3D Canvas renderers for flight special objects (Globos, Dron, Hélice, Jetpack)
 * and the animated Caja de protecciones dispenser crate.
 * Every damage mark is clipped directly inside its chassis, tank, or blade — zero floating lines!
 */
object ItemFlightRenderer {

    private val ink = Color(0xFF090D12)

    /** GLOBOS — volume loss, fewer balloons, wrinkles & shriveled scraps hanging from the knot */
    fun drawBalloons(scope: DrawScope, s: Float, stage: Int, time: Float) = with(scope) {
        val sway = sin(time * 2.8f) * (s * 0.06f)
        val specs = when (stage) {
            0 -> listOf(
                Triple(-s * 0.28f + sway, -s * 0.16f, Color(0xFFF43F5E) to Color(0xFF9F1239)),
                Triple(s * 0.28f + sway * 0.8f, -s * 0.12f, Color(0xFF38BDF8) to Color(0xFF0369A1)),
                Triple(sway * 1.1f, -s * 0.34f, Color(0xFFFACC15) to Color(0xFFB45309)),
            )
            1 -> listOf(
                Triple(-s * 0.18f + sway, -s * 0.18f, Color(0xFFF43F5E) to Color(0xFF9F1239)),
                Triple(s * 0.20f + sway * 0.8f, -s * 0.20f, Color(0xFFFACC15) to Color(0xFFB45309)),
            )
            else -> listOf(
                Triple(sway * 1.1f, -s * 0.14f, Color(0xFFF43F5E) to Color(0xFF9F1239)),
            )
        }

        val knotAnchor = Offset(0f, s * 0.42f)
        // Strings connected cleanly to each surviving balloon
        specs.forEach { (bx, by, _) ->
            val strPath = Path().apply {
                moveTo(bx, by + s * (if (stage >= 2) 0.20f else 0.25f))
                quadraticTo(bx * 0.4f + (if (stage >= 2) s * 0.08f else 0f), (by + knotAnchor.y) * 0.55f, knotAnchor.x, knotAnchor.y)
            }
            drawPath(strPath, Color(0xFFE2E8F0), style = Stroke(1.8f))
        }
        // Shriveled popped rubber tails hanging directly from knot collar when damaged!
        if (stage >= 1) {
            drawLine(Color(0xFF0369A1), knotAnchor, Offset(s * 0.18f, s * 0.24f), s * 0.05f, StrokeCap.Round)
        }
        if (stage >= 2) {
            drawLine(Color(0xFFB45309), knotAnchor, Offset(-s * 0.18f, s * 0.26f), s * 0.055f, StrokeCap.Round)
        }
        drawCircle(Color(0xFF94A3B8), s * 0.055f, knotAnchor)

        // Draw 3D latex balloons (wrinkled & smaller pear shape as they lose pressure!)
        specs.forEachIndexed { idx, (bx, by, colors) ->
            val (light, dark) = colors
            val rx = s * (if (stage >= 2) 0.18f else if (stage == 1 && idx == 1) 0.20f else 0.23f)
            val ry = s * (if (stage >= 2) 0.22f else 0.27f)
            val balloonPath = Path().apply {
                if (stage >= 2) {
                    // Visibly sagging, creased latex shape
                    moveTo(bx, by - ry * 0.85f)
                    cubicTo(bx + rx * 1.1f, by - ry * 0.65f, bx + rx * 0.82f, by + ry * 0.45f, bx, by + ry * 0.92f)
                    cubicTo(bx - rx * 0.95f, by + ry * 0.40f, bx - rx * 1.15f, by - ry * 0.55f, bx, by - ry * 0.85f)
                } else {
                    addOval(Rect(Offset(bx - rx, by - ry), Size(rx * 2f, ry * 2f)))
                }
            }
            drawPath(
                balloonPath,
                Brush.radialGradient(listOf(Color.White.copy(alpha = if (stage >= 2) 0.55f else 0.9f), light, dark), Offset(bx - rx * 0.35f, by - ry * 0.35f), rx * 1.8f),
            )
            clipPath(balloonPath) {
                drawOval(Color.White.copy(alpha = if (stage >= 2) 0.38f else 0.72f), Offset(bx - rx * 0.58f, by - ry * 0.62f), Size(rx * 0.40f, ry * 0.60f))
                if (stage >= 1 && idx == specs.lastIndex) {
                    // Subtle latex wrinkle & scuff patch
                    drawLine(dark.copy(alpha = 0.75f), Offset(bx - rx * 0.4f, by + ry * 0.18f), Offset(bx + rx * 0.25f, by + ry * 0.08f), 1.6f, StrokeCap.Round)
                }
                if (stage >= 2) {
                    drawLine(dark, Offset(bx - rx * 0.55f, by - ry * 0.18f), Offset(bx + rx * 0.35f, by + ry * 0.05f), 2.0f, StrokeCap.Round)
                    drawLine(dark, Offset(bx - rx * 0.42f, by + ry * 0.22f), Offset(bx + rx * 0.45f, by + ry * 0.34f), 1.8f, StrokeCap.Round)
                }
            }
            val knot = Path().apply {
                moveTo(bx - s * 0.045f, by + ry + s * 0.03f)
                lineTo(bx, by + ry - s * 0.02f)
                lineTo(bx + s * 0.045f, by + ry + s * 0.03f)
                close()
            }
            drawPath(knot, dark)
            drawPath(balloonPath, ink, style = Stroke(2f))
        }
    }

    /**
     * DRON — PRIORITY FIX!
     * ALL cracks, scratches & scorches are clipped STRICTLY inside the chassis/camera/pods.
     * Right arm visibly bends downward at 33% while keeping motor pod & rotor firmly attached!
     */
    fun drawDrone(scope: DrawScope, s: Float, stage: Int, time: Float) = with(scope) {
        val hover = sin(time * 8f) * (s * 0.03f)
        val bodyY = -s * 0.10f + hover
        val spin = (time * (if (stage >= 2) 19f else 28f)) % (2f * Math.PI.toFloat())
        val leftBladeW = s * (0.28f + 0.12f * abs(cos(spin)))
        val rightBladeW = s * (if (stage >= 2) 0.18f else 0.28f + 0.10f * abs(cos(spin + 1.1f)))

        // Tether straps attached squarely to bottom of chassis
        drawLine(Color(0xFF475569), Offset(-s * 0.20f, bodyY + s * 0.13f), Offset(-s * 0.15f, s * 0.44f), 2.4f)
        drawLine(Color(0xFF475569), Offset(s * 0.20f, bodyY + s * 0.13f), Offset(s * 0.15f, s * 0.44f), 2.4f)

        // Arms (right arm droops/bends at 33% — pod stays attached at exact endpoint!)
        val leftPod = Offset(-s * 0.44f, bodyY - s * 0.04f)
        val rightPod = Offset(s * (if (stage >= 2) 0.42f else 0.44f), bodyY + (if (stage >= 2) s * 0.09f else if (stage == 1) s * 0.02f else -s * 0.04f))
        drawLine(ink, Offset(-s * 0.20f, bodyY), leftPod, s * 0.11f, StrokeCap.Round)
        drawLine(Color(0xFF64748B), Offset(-s * 0.20f, bodyY), leftPod, s * 0.06f, StrokeCap.Round)
        drawLine(ink, Offset(s * 0.20f, bodyY), rightPod, s * 0.11f, StrokeCap.Round)
        drawLine(Color(0xFF64748B), Offset(s * 0.20f, bodyY), rightPod, s * 0.06f, StrokeCap.Round)

        // Rotor blurs attached cleanly to pod centers
        drawOval(Color(0xFF7DD3FC).copy(alpha = 0.55f), Offset(leftPod.x - leftBladeW / 2f, leftPod.y - s * 0.14f), Size(leftBladeW, s * 0.09f))
        drawLine(ink, Offset(leftPod.x - leftBladeW * 0.46f, leftPod.y - s * 0.095f), Offset(leftPod.x + leftBladeW * 0.46f, leftPod.y - s * 0.095f), 2.5f, StrokeCap.Round)

        drawOval(Color(if (stage >= 2) 0xFFFB923C else 0xFF7DD3FC).copy(alpha = if (stage >= 2) 0.36f else 0.55f), Offset(rightPod.x - rightBladeW / 2f, rightPod.y - s * 0.14f), Size(rightBladeW, s * 0.09f))
        if (stage >= 1) {
            // Slight jagged wobble / shortened chipped right blade
            drawLine(ink, Offset(rightPod.x - rightBladeW * 0.48f, rightPod.y - s * 0.09f), Offset(rightPod.x + rightBladeW * 0.40f, rightPod.y - s * 0.12f), 2.5f, StrokeCap.Round)
        } else {
            drawLine(ink, Offset(rightPod.x - rightBladeW * 0.46f, rightPod.y - s * 0.095f), Offset(rightPod.x + rightBladeW * 0.46f, rightPod.y - s * 0.095f), 2.5f, StrokeCap.Round)
        }

        // Motor hubs
        drawCircle(Color(0xFF22D3EE), s * 0.07f, leftPod)
        drawCircle(ink, s * 0.07f, leftPod, style = Stroke(1.8f))
        drawCircle(if (stage >= 2) Color(0xFFEF4444) else if (stage == 1) Color(0xFFFACC15) else Color(0xFF22D3EE), s * 0.07f, rightPod)
        drawCircle(ink, s * 0.07f, rightPod, style = Stroke(1.8f))

        // Central 3D chassis with ALL wear strictly CLIPPED inside!
        val chassisRect = Rect(Offset(-s * 0.28f, bodyY - s * 0.14f), Size(s * 0.56f, s * 0.28f))
        val chassis = Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(chassisRect, CornerRadius(s * 0.10f, s * 0.10f))) }
        drawPath(chassis, Brush.verticalGradient(listOf(Color(0xFFF1F5F9), Color(0xFF64748B), Color(0xFF1E293B)), chassisRect.top, chassisRect.bottom))
        clipPath(chassis) {
            // Subtle panel seam line
            drawLine(Color(0xFF1E293B).copy(alpha = 0.45f), Offset(chassisRect.left, bodyY - s * 0.03f), Offset(chassisRect.right, bodyY - s * 0.03f), 1.3f)
            if (stage == 1) {
                // Minor chassis scratch on top-left corner
                drawLine(Color(0xFF0F172A), Offset(chassisRect.left + s * 0.06f, chassisRect.top + s * 0.04f), Offset(chassisRect.left + s * 0.18f, chassisRect.top + s * 0.12f), 1.7f, StrokeCap.Round)
            } else if (stage >= 2) {
                // Deep dark scorch patch on right corner + surface-clipped crack
                drawOval(Color(0xFF090D12).copy(alpha = 0.55f), Offset(chassisRect.right - s * 0.20f, chassisRect.top), Size(s * 0.22f, s * 0.18f))
                val c = Path().apply {
                    moveTo(chassisRect.left + s * 0.07f, chassisRect.top + s * 0.03f)
                    lineTo(chassisRect.left + s * 0.16f, bodyY + s * 0.02f)
                    lineTo(chassisRect.left + s * 0.10f, chassisRect.bottom - s * 0.02f)
                    moveTo(chassisRect.right - s * 0.09f, chassisRect.top + s * 0.02f)
                    lineTo(chassisRect.right - s * 0.15f, bodyY + s * 0.03f)
                }
                drawPath(c, Color(0xFF090D12), style = Stroke(2.0f, cap = StrokeCap.Round))
            }
        }
        drawPath(chassis, ink, style = Stroke(2.2f))

        // Camera lens eye (cracked red warning eye at 33%)
        val lensCenter = Offset(0f, bodyY + s * 0.01f)
        val lensColor = if (stage >= 2) Color(0xFFF43F5E) else Color(0xFF22D3EE)
        drawCircle(Color(0xFF0F172A), s * 0.095f, lensCenter)
        drawCircle(lensColor, s * 0.06f, lensCenter)
        if (stage >= 2) {
            drawLine(Color.White.copy(alpha = 0.9f), Offset(lensCenter.x - s * 0.04f, lensCenter.y - s * 0.04f), Offset(lensCenter.x + s * 0.04f, lensCenter.y + s * 0.04f), 1.4f)
        } else {
            drawCircle(Color.White, s * 0.025f, Offset(-s * 0.02f, bodyY - s * 0.01f))
        }
    }

    /**
     * HÉLICE — PRIORITY FIX!
     * Crooked shaft, chipped blade, ripped beanie seam — EVERY piece stays attached & zero floating marks!
     */
    fun drawPropeller(scope: DrawScope, s: Float, stage: Int, time: Float) = with(scope) {
        val spin = sin(time * (if (stage >= 2) 15f else 24f))
        val bladeHalfW = s * (0.20f + 0.34f * abs(spin))
        val capY = s * 0.18f

        // Beanie dome cap (with clipped tear/scuff seams!)
        val cap = Path().apply {
            moveTo(-s * 0.36f, capY)
            quadraticTo(-s * 0.34f, -s * 0.12f, 0f, -s * 0.12f)
            quadraticTo(s * 0.34f, -s * 0.12f, s * 0.36f, capY)
            close()
        }
        drawPath(cap, Brush.horizontalGradient(listOf(Color(0xFF16A34A), Color(0xFFA3E635), Color(0xFF0284C7)), -s * 0.36f, s * 0.36f))
        clipPath(cap) {
            if (stage >= 1) {
                // Stitch patch scuff on beanie cap
                drawLine(Color(0xFF1E293B), Offset(-s * 0.22f, s * 0.02f), Offset(-s * 0.06f, s * 0.12f), 1.8f, StrokeCap.Round)
            }
            if (stage >= 2) {
                // Ripped fabric seam + dark wear patch
                val tear = Path().apply {
                    moveTo(s * 0.06f, -s * 0.08f)
                    lineTo(s * 0.14f, s * 0.06f)
                    lineTo(s * 0.24f, s * 0.02f)
                    lineTo(s * 0.18f, s * 0.18f)
                }
                drawPath(tear, Color(0xFF090D12), style = Stroke(2.1f, cap = StrokeCap.Round))
                drawOval(Color(0xFF0F172A).copy(alpha = 0.42f), Offset(-s * 0.26f, -s * 0.02f), Size(s * 0.20f, s * 0.14f))
            }
        }
        drawPath(cap, ink, style = Stroke(2f))
        drawOval(if (stage >= 2) Color(0xFFCA8A04) else Color(0xFFFACC15), Offset(-s * 0.38f, capY - s * 0.05f), Size(s * 0.76f, s * 0.11f))
        drawOval(ink, Offset(-s * 0.38f, capY - s * 0.05f), Size(s * 0.76f, s * 0.11f), style = Stroke(1.8f))

        // Mast + blades + spinner nut all rotate together so they NEVER disconnect!
        val mastTilt = when (stage) {
            1 -> 4f
            2 -> 11f
            else -> 0f
        }
        withTransform({
            translate(left = 0f, top = -s * 0.09f)
            rotate(degrees = mastTilt, pivot = Offset.Zero)
        }) {
            // Vertical brass mast shaft
            drawRect(Color(0xFF94A3B8), Offset(-s * 0.045f, -s * 0.27f), Size(s * 0.09f, s * 0.28f))
            drawRect(ink, Offset(-s * 0.045f, -s * 0.27f), Size(s * 0.09f, s * 0.28f), style = Stroke(1.8f))

            val bladeY = -s * 0.25f
            if (stage < 2) {
                drawArc(Color.White.copy(alpha = 0.55f), 190f, 160f, false, Offset(-s * 0.52f, bladeY - s * 0.10f), Size(s * 1.04f, s * 0.18f), style = Stroke(2f))
            }

            // Propeller blade silhouette (notched/shortened right tip at 33%!)
            val leftW = bladeHalfW
            val rightW = if (stage >= 2) bladeHalfW * 0.78f else bladeHalfW
            val bladePath = Path().apply {
                addOval(Rect(Offset(-leftW, bladeY - s * 0.065f), Size(leftW + rightW, s * 0.13f)))
            }
            drawPath(bladePath, Brush.horizontalGradient(listOf(Color(0xFFCA8A04), Color(0xFFFEF08A), Color(0xFFCA8A04)), -leftW, rightW))
            clipPath(bladePath) {
                if (stage >= 1) {
                    drawLine(Color(0xFF78350F), Offset(-leftW * 0.62f, bladeY - s * 0.04f), Offset(-leftW * 0.34f, bladeY + s * 0.05f), 1.7f, StrokeCap.Round)
                }
                if (stage >= 2) {
                    // Chipped dark gouge right on the blade edge
                    drawRect(Color(0xFF451A03), Offset(rightW * 0.55f, bladeY - s * 0.06f), Size(rightW * 0.45f, s * 0.07f))
                }
            }
            drawPath(bladePath, ink, style = Stroke(2f))

            // Center spinner nut (cracked at 33%)
            drawCircle(if (stage >= 2) Color(0xFF991B1B) else Color(0xFFEF4444), s * 0.085f, Offset(0f, bladeY))
            if (stage >= 2) {
                drawLine(Color.Black, Offset(-s * 0.05f, bladeY - s * 0.04f), Offset(s * 0.04f, bladeY + s * 0.05f), 1.8f)
            }
            drawCircle(ink, s * 0.085f, Offset(0f, bladeY), style = Stroke(1.8f))
        }
    }

    /** JETPACK — dented cylindrical tanks, cracked pressure dial & sputtery right nozzle */
    fun drawJetpack(scope: DrawScope, s: Float, stage: Int, time: Float) = with(scope) {
        val flicker = 0.85f + abs(sin(time * 26f)) * 0.42f
        val leftTankX = -s * 0.28f
        val rightTankX = s * 0.02f
        val tankW = s * 0.26f
        val tankH = s * 0.62f
        val tankY = -s * 0.36f

        // Thruster flames underneath nozzles (right thruster sputters weaker at 33%!)
        listOf(leftTankX + tankW / 2f to 1f, rightTankX + tankW / 2f to (if (stage >= 2) 0.45f else 1f)).forEach { (nx, power) ->
            val flameH = s * 0.40f * flicker * power
            val outer = Path().apply {
                moveTo(nx - s * 0.10f, tankY + tankH + s * 0.06f)
                lineTo(nx, tankY + tankH + s * 0.06f + flameH)
                lineTo(nx + s * 0.10f, tankY + tankH + s * 0.06f)
                close()
            }
            drawPath(outer, Color(0xFFF97316))
            val inner = Path().apply {
                moveTo(nx - s * 0.055f, tankY + tankH + s * 0.06f)
                lineTo(nx, tankY + tankH + s * 0.06f + flameH * 0.62f)
                lineTo(nx + s * 0.055f, tankY + tankH + s * 0.06f)
                close()
            }
            drawPath(inner, Color(0xFFFEF08A))
        }

        drawRoundRect(Color(0xFF334155), Offset(-s * 0.32f, tankY + tankH * 0.28f), Size(s * 0.64f, s * 0.16f), CornerRadius(3f, 3f))
        drawRoundRect(ink, Offset(-s * 0.32f, tankY + tankH * 0.28f), Size(s * 0.64f, s * 0.16f), CornerRadius(3f, 3f), style = Stroke(1.8f))

        listOf(leftTankX to 0, rightTankX to 1).forEach { (tx, idx) ->
            val tankRect = Rect(Offset(tx, tankY), Size(tankW, tankH))
            val tankPath = Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(tankRect, CornerRadius(tankW * 0.5f, tankW * 0.5f))) }
            drawPath(tankPath, Brush.horizontalGradient(listOf(Color(0xFF9F1239), Color(0xFFFB7185), Color(0xFFE11D48), Color(0xFF4C0519)), tx, tx + tankW))
            clipPath(tankPath) {
                drawRect(Color(0xFFFACC15), Offset(tx, tankY + tankH * 0.56f), Size(tankW, s * 0.07f))
                if (stage == 1 && idx == 0) {
                    drawOval(Color(0xFF4C0519).copy(alpha = 0.62f), Offset(tx + tankW * 0.16f, tankY + tankH * 0.28f), Size(tankW * 0.68f, s * 0.12f))
                } else if (stage >= 2) {
                    // Black soot near nozzle + sharp tank dent on right cylinder
                    drawRect(Color(0xFF090D12).copy(alpha = 0.52f), Offset(tx, tankY + tankH * 0.78f), Size(tankW, tankH * 0.25f))
                    if (idx == 1) {
                        drawOval(Color(0xFF4C0519).copy(alpha = 0.72f), Offset(tx + tankW * 0.1f, tankY + tankH * 0.22f), Size(tankW * 0.85f, s * 0.16f))
                        drawLine(ink, Offset(tx + tankW * 0.15f, tankY + tankH * 0.28f), Offset(tx + tankW * 0.82f, tankY + tankH * 0.42f), 1.8f)
                    }
                }
            }
            drawPath(tankPath, ink, style = Stroke(2f))
            // Nozzle bell
            val nozShift = if (stage >= 2 && idx == 1) s * 0.03f else 0f
            val noz = Path().apply {
                moveTo(tx + tankW * 0.18f, tankY + tankH)
                lineTo(tx + tankW * 0.82f, tankY + tankH)
                lineTo(tx + tankW * 0.96f + nozShift, tankY + tankH + s * 0.09f)
                lineTo(tx + tankW * 0.04f + nozShift, tankY + tankH + s * 0.09f)
                close()
            }
            drawPath(noz, if (stage >= 2 && idx == 1) Color(0xFF1E293B) else Color(0xFF475569))
            drawPath(noz, ink, style = Stroke(1.8f))
        }

        // Center pressure dial (cracked dark glass at 33%)
        val dialC = Offset(0f, tankY + tankH * 0.36f)
        drawCircle(Color(0xFF0F172A), s * 0.075f, dialC)
        drawCircle(if (stage >= 2) Color(0xFFEF4444) else Color(0xFF22D3EE), s * 0.042f, dialC)
        if (stage >= 2) {
            drawLine(Color.White, Offset(dialC.x - s * 0.03f, dialC.y - s * 0.03f), Offset(dialC.x + s * 0.03f, dialC.y + s * 0.03f), 1.3f)
        }
    }

    /** CAJA DE PROTECCIONES — sturdy animated dispenser crate (no extra HP) */
    fun drawSupplyBox(scope: DrawScope, s: Float, @Suppress("UNUSED_PARAMETER") stage: Int, openProgress: Float, time: Float) = with(scope) {
        val w = s * 0.86f
        val h = s * 0.62f
        val d = s * 0.18f
        val l = -w / 2f
        val t = -h * 0.30f

        if (openProgress > 0.05f) {
            drawCircle(Color(0xFFFACC15).copy(alpha = 0.38f * openProgress), radius = s * (0.48f + sin(time * 12f) * 0.05f), center = Offset(0f, t - s * 0.06f))
        }

        val side = Path().apply {
            moveTo(l + w, t)
            lineTo(l + w + d, t - d * 0.78f)
            lineTo(l + w + d, t + h - d * 0.78f)
            lineTo(l + w, t + h)
            close()
        }
        drawPath(side, Color(0xFF78350F))
        drawPath(side, ink, style = Stroke(2f))

        if (openProgress > 0.05f) {
            val cavity = Path().apply {
                moveTo(l, t)
                lineTo(l + d, t - d * 0.78f)
                lineTo(l + w + d, t - d * 0.78f)
                lineTo(l + w, t)
                close()
            }
            drawPath(cavity, Color(0xFFFDE047).copy(alpha = 0.7f * openProgress + 0.25f))
            drawPath(cavity, ink, style = Stroke(1.6f))
        }

        drawRect(Brush.verticalGradient(listOf(Color(0xFFF59E0B), Color(0xFFD97706), Color(0xFF92400E)), t, t + h), Offset(l, t), Size(w, h))
        drawRect(Color(0xFF475569), Offset(l, t), Size(w, s * 0.08f))
        drawRect(Color(0xFF475569), Offset(l, t + h - s * 0.08f), Size(w, s * 0.08f))
        drawRect(Color(0xFF64748B), Offset(l, t), Size(s * 0.08f, h))
        drawRect(Color(0xFF64748B), Offset(l + w - s * 0.08f, t), Size(s * 0.08f, h))
        drawRect(ink, Offset(l, t), Size(w, h), style = Stroke(2.2f))

        val badge = Path().apply {
            moveTo(0f, t + h * 0.22f)
            lineTo(s * 0.14f, t + h * 0.30f)
            lineTo(s * 0.12f, t + h * 0.58f)
            lineTo(0f, t + h * 0.76f)
            lineTo(-s * 0.12f, t + h * 0.58f)
            lineTo(-s * 0.14f, t + h * 0.30f)
            close()
        }
        drawPath(badge, Color(0xFF38BDF8))
        drawPath(badge, ink, style = Stroke(1.8f))

        val liftY = openProgress * s * 0.28f
        val liftBack = openProgress * s * 0.18f
        val lid = Path().apply {
            moveTo(l - s * 0.02f, t - liftY)
            lineTo(l + d - liftBack, t - d * 0.78f - liftY * 1.4f)
            lineTo(l + w + d - liftBack, t - d * 0.78f - liftY * 1.4f)
            lineTo(l + w + s * 0.02f, t - liftY)
            close()
        }
        drawPath(lid, Brush.linearGradient(listOf(Color(0xFFFCD34D), Color(0xFFD97706)), Offset(l, t - liftY - d), Offset(l + w, t - liftY)))
        drawPath(lid, ink, style = Stroke(2.2f))
    }
}
