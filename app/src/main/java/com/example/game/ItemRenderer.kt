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
import kotlin.math.sin

/**
 * Stylized 3D Canvas renderer with bespoke, surface-clipped, material-accurate wear states.
 * NO generic floating cracks are overlaid on top of models: every scratch, dent, tear, and
 * fracture conforms mathematically to each object's silhouette and uses clipPath.
 *
 * Stages: 0 = intact (100%-68%), 1 = light wear (67%-34%), 2 = heavy wear (33%-0% / detached).
 */
object ItemRenderer {

    private val ink = Color(0xFF090D12)

    data class EnemyAttachment(
        val offsetX: Float,
        val offsetY: Float,
        val size: Float,
        val behindEnemy: Boolean = false,
    )

    /**
     * Single source of truth for how every object fits on a circular enemy avatar.
     * Shared by both live gameplay (GameRenderer) and the Almanaque "VER EN ENEMIGO" preview!
     */
    fun enemyAttachmentFor(
        type: EnemyItemType,
        radius: Float,
        enemyWidth: Float,
        facingRight: Boolean,
    ): EnemyAttachment {
        val dir = if (facingRight) 1f else -1f
        return when (type) {
            // Headgear pulled down snugly so it genuinely covers the enemy's "head"
            EnemyItemType.CAJA_CARTON -> EnemyAttachment(0f, -radius * 0.42f, enemyWidth * 1.12f)
            EnemyItemType.PECERA -> EnemyAttachment(0f, -radius * 0.04f, enemyWidth * 1.24f)
            EnemyItemType.OLLA -> EnemyAttachment(0f, -radius * 0.56f, enemyWidth * 1.12f)
            EnemyItemType.CONO -> EnemyAttachment(0f, -radius * 1.38f, enemyWidth * 1.04f)
            EnemyItemType.CUBO -> EnemyAttachment(0f, -radius * 0.52f, enemyWidth * 1.14f)
            EnemyItemType.CASCO_MOTO -> EnemyAttachment(dir * radius * 0.05f, -radius * 0.14f, enemyWidth * 1.24f)
            EnemyItemType.CASCO_FUTBOL -> EnemyAttachment(dir * radius * 0.06f, -radius * 0.22f, enemyWidth * 1.26f)
            EnemyItemType.CASCO_ANTIDISTURBIOS -> EnemyAttachment(0f, -radius * 0.16f, enemyWidth * 1.22f)
            EnemyItemType.ESCUDO_ANTIDISTURBIOS -> EnemyAttachment(dir * radius * 0.86f, radius * 0.10f, enemyWidth * 1.02f)
            EnemyItemType.CASCO_CONSTRUCCION -> EnemyAttachment(0f, -radius * 0.50f, enemyWidth * 1.18f)
            // Special flight & supply box attachments
            EnemyItemType.JETPACK -> EnemyAttachment(-dir * radius * 0.72f, radius * 0.14f, enemyWidth * 0.96f, behindEnemy = true)
            EnemyItemType.GLOBOS -> EnemyAttachment(0f, -radius * 1.48f, enemyWidth * 1.05f, behindEnemy = true)
            EnemyItemType.DRON -> EnemyAttachment(0f, -radius * 1.38f, enemyWidth * 1.15f, behindEnemy = true)
            EnemyItemType.HELICE -> EnemyAttachment(0f, -radius * 0.96f, enemyWidth * 1.08f, behindEnemy = false)
            EnemyItemType.CAJA_PROTECCIONES -> EnemyAttachment(dir * radius * 0.62f, radius * 0.36f, enemyWidth * 0.88f)
        }
    }

    fun drawItem3D(
        scope: DrawScope,
        type: EnemyItemType,
        cx: Float,
        cy: Float,
        size: Float,
        damageStage: Int,
        time: Float = 0f,
        facingRight: Boolean = true,
        openProgress: Float = 0f,
        inWorldOnEnemy: Boolean = false,
    ) = with(scope) {
        withTransform({
            translate(left = cx, top = cy)
            if (!facingRight && (type == EnemyItemType.ESCUDO_ANTIDISTURBIOS || type == EnemyItemType.CASCO_MOTO || type == EnemyItemType.CASCO_FUTBOL || type == EnemyItemType.CASCO_ANTIDISTURBIOS || type == EnemyItemType.JETPACK)) {
                scale(scaleX = -1f, scaleY = 1f, pivot = Offset.Zero)
            }
        }) {
            val s = size
            when (type) {
                EnemyItemType.CAJA_CARTON -> drawCardboardBox(s, damageStage)
                EnemyItemType.PECERA -> drawFishbowl(s, damageStage, time, inWorldOnEnemy)
                EnemyItemType.OLLA -> drawCookingPot(s, damageStage)
                EnemyItemType.CONO -> drawTrafficCone(s, damageStage)
                EnemyItemType.CUBO -> drawMetalBucket(s, damageStage)
                EnemyItemType.CASCO_MOTO -> drawMotoHelmet(s, damageStage)
                EnemyItemType.CASCO_FUTBOL -> drawFootballHelmet(s, damageStage)
                EnemyItemType.CASCO_ANTIDISTURBIOS -> drawRiotHelmet(s, damageStage, inWorldOnEnemy)
                EnemyItemType.ESCUDO_ANTIDISTURBIOS -> drawRiotShield(s, damageStage)
                EnemyItemType.CASCO_CONSTRUCCION -> drawConstructionHelmet(s, damageStage, time)
                EnemyItemType.GLOBOS -> ItemFlightRenderer.drawBalloons(this, s, damageStage, time)
                EnemyItemType.DRON -> ItemFlightRenderer.drawDrone(this, s, damageStage, time)
                EnemyItemType.HELICE -> ItemFlightRenderer.drawPropeller(this, s, damageStage, time)
                EnemyItemType.JETPACK -> ItemFlightRenderer.drawJetpack(this, s, damageStage, time)
                EnemyItemType.CAJA_PROTECCIONES -> ItemFlightRenderer.drawSupplyBox(this, s, damageStage, openProgress, time)
            }
        }
    }

    /**
     * Compact stacked independent health bars right above an enemy:
     * Flight object bar (top/cyan) and Protection bar (bottom/blue), keeping enemy base HP separate.
     */
    fun drawItemHealthBars(
        scope: DrawScope,
        e: EnemyState,
        barCenterX: Float,
        baseTopY: Float,
    ) = with(scope) {
        val bw = e.width.coerceAtLeast(48f)
        val bh = 5.5f
        val left = barCenterX - bw / 2f
        var cursorY = baseTopY

        e.flightItem?.let { fl ->
            drawRect(ink, Offset(left - 0.5f, cursorY), Size(bw + 1f, bh))
            val color = when {
                fl.damageStage == 2 -> Color(0xFFF43F5E)
                fl.damageStage == 1 -> Color(0xFFFB923C)
                else -> Color(0xFF2DD4BF)
            }
            drawRect(color, Offset(left + 0.5f, cursorY + 1f), Size((bw - 1f) * fl.ratio, bh - 2f))
            drawCircle(Color.White, radius = 1.6f, center = Offset(left + 2.5f, cursorY + bh / 2f))
            cursorY -= (bh + 2f)
        }

        e.protection?.let { pr ->
            drawRect(ink, Offset(left - 0.5f, cursorY), Size(bw + 1f, bh))
            val color = when {
                pr.damageStage == 2 -> Color(0xFFEF4444)
                pr.damageStage == 1 -> Color(0xFFFACC15)
                else -> Color(0xFF60A5FA)
            }
            drawRect(color, Offset(left + 0.5f, cursorY + 1f), Size((bw - 1f) * pr.ratio, bh - 2f))
            drawRect(Color.White, Offset(left + 1.5f, cursorY + 1.5f), Size(2.5f, bh - 3f))
        }
    }

    /** 1. CAJA DE CARTÓN — material: cardboard (creases, crushed corners, ripped flaps & damp stains) */
    private fun DrawScope.drawCardboardBox(s: Float, stage: Int) {
        val w = s * 0.88f
        val h = s * 0.56f
        val d = s * 0.18f
        val l = -w / 2f
        val t = -h * 0.42f
        val crushR = if (stage >= 2) s * 0.10f else if (stage == 1) s * 0.045f else 0f
        val caveTop = if (stage >= 2) s * 0.09f else 0f

        drawOval(Color.Black.copy(alpha = 0.25f), Offset(-w * 0.44f, t + h - 3f), Size(w * 0.88f, s * 0.16f))

        // Top 3D lid (caves in at 33%)
        val topFace = Path().apply {
            moveTo(l, t)
            lineTo(l + d, t - d * 0.9f)
            lineTo(l + w + d - crushR * 0.5f, t - d * 0.9f + crushR)
            lineTo(l + w - crushR * 0.4f, t + crushR)
            if (stage >= 2) lineTo(l + w * 0.46f, t + caveTop)
            close()
        }
        drawPath(topFace, Brush.linearGradient(listOf(Color(0xFFE5A96A), Color(0xFFCD8E4F)), Offset(l, t - d), Offset(l + w, t)))
        drawPath(topFace, ink, style = Stroke(2f))

        // Right 3D side panel
        val rightFace = Path().apply {
            moveTo(l + w - crushR * 0.4f, t + crushR)
            lineTo(l + w + d - crushR * 0.5f, t - d * 0.9f + crushR)
            lineTo(l + w + d, t + h - d * 0.9f)
            lineTo(l + w, t + h)
            close()
        }
        drawPath(rightFace, Brush.linearGradient(listOf(Color(0xFFA26430), Color(0xFF7B481F)), Offset(l + w, t), Offset(l + w + d, t + h)))
        clipPath(rightFace) {
            if (stage >= 1) {
                // Fold crease along crushed right wall
                drawLine(Color(0xFF5C3315), Offset(l + w, t + h * 0.34f), Offset(l + w + d, t + h * 0.28f), s * 0.032f, StrokeCap.Round)
            }
            if (stage >= 2) {
                // Damp cardboard stain
                drawOval(Color(0xFF5C3315).copy(alpha = 0.55f), Offset(l + w + d * 0.1f, t + h * 0.55f), Size(d * 0.95f, h * 0.4f))
            }
        }
        drawPath(rightFace, ink, style = Stroke(2f))

        // Front panel silhouette (crushed top-right corner & slight sag at 33%)
        val frontFace = Path().apply {
            moveTo(l, t)
            if (stage >= 2) {
                lineTo(l + w * 0.34f, t + caveTop * 0.4f)
                lineTo(l + w * 0.48f, t + caveTop * 1.1f)
            }
            lineTo(l + w - crushR * 0.4f, t + crushR)
            lineTo(l + w, t + h)
            lineTo(l, t + h)
            close()
        }
        drawPath(frontFace, Brush.verticalGradient(listOf(Color(0xFFD69454), Color(0xFFB57237)), startY = t, endY = t + h))
        clipPath(frontFace) {
            // Packing tape
            drawRect(Color(0xFFFDE68A).copy(alpha = 0.85f), Offset(-s * 0.08f, t), Size(s * 0.16f, h * (if (stage >= 2) 0.30f else 0.42f)))
            if (stage == 1) {
                // Minor tape peel & crease line on right corner
                drawLine(Color(0xFF78350F).copy(alpha = 0.65f), Offset(l + w * 0.58f, t), Offset(l + w, t + h * 0.36f), s * 0.025f)
                drawLine(Color(0xFF78350F).copy(alpha = 0.45f), Offset(l + s * 0.06f, t + h * 0.72f), Offset(l + w * 0.48f, t + h * 0.68f), 1.6f)
            }
            if (stage >= 2) {
                // Torn V-rip revealing dark interior corrugation!
                val rip = Path().apply {
                    moveTo(l + w * 0.12f, t + h * 0.02f)
                    lineTo(l + w * 0.24f, t + h * 0.42f)
                    lineTo(l + w * 0.36f, t + h * 0.18f)
                    lineTo(l + w * 0.46f, t + h * 0.46f)
                    lineTo(l + w * 0.54f, t + h * 0.04f)
                    close()
                }
                drawPath(rip, Color(0xFF451A03))
                // Corrugated diagonal crease folds
                drawLine(Color(0xFF78350F), Offset(l, t + h * 0.56f), Offset(l + w * 0.46f, t + h * 0.66f), s * 0.03f, StrokeCap.Round)
                drawLine(Color(0xFF78350F), Offset(l + w * 0.52f, t + h * 0.42f), Offset(l + w, t + h * 0.72f), s * 0.032f, StrokeCap.Round)
                // Dark soaked bottom stain
                drawOval(Color(0xFF5C3315).copy(alpha = 0.48f), Offset(l - s * 0.04f, t + h * 0.74f), Size(w * 0.58f, h * 0.36f))
            }
        }
        drawPath(frontFace, ink, style = Stroke(2.2f))
        // Loose peeling tape tab at 33%
        if (stage >= 2) {
            val peel = Path().apply {
                moveTo(-s * 0.08f, t + h * 0.28f)
                lineTo(-s * 0.14f, t + h * 0.44f)
                lineTo(s * 0.02f, t + h * 0.38f)
                close()
            }
            drawPath(peel, Color(0xFFFEF08A).copy(alpha = 0.88f))
            drawPath(peel, ink.copy(alpha = 0.55f), style = Stroke(1.2f))
        }
        // Tape strip over top lid
        val tapeTop = Path().apply {
            moveTo(-s * 0.08f, t + (if (stage >= 2) caveTop * 0.45f else 0f))
            lineTo(-s * 0.08f + d, t - d * 0.9f)
            lineTo(s * 0.08f + d, t - d * 0.9f)
            lineTo(s * 0.08f, t + (if (stage >= 2) caveTop * 0.45f else 0f))
            close()
        }
        drawPath(tapeTop, Color(0xFFFEF08A).copy(alpha = 0.88f))
    }

    /** 2. PECERA — material: curved glass (surface-clipped hairline & spiderweb glass fractures) */
    private fun DrawScope.drawFishbowl(s: Float, stage: Int, time: Float, inWorld: Boolean) {
        val r = s * 0.44f
        val bowlY = if (inWorld) s * 0.06f else 0f
        val spherePath = Path().apply {
            addOval(Rect(Offset(-r, bowlY - r), Size(r * 2f, r * 2f)))
        }
        drawOval(Color.Black.copy(alpha = 0.22f), Offset(-r * 0.85f, bowlY + r * 0.72f), Size(r * 1.7f, r * 0.34f))

        clipPath(spherePath) {
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFFE0F2FE).copy(alpha = if (inWorld) 0.44f else 0.70f), Color(0xFF38BDF8).copy(alpha = if (inWorld) 0.32f else 0.54f), Color(0xFF0284C7).copy(alpha = 0.58f)),
                    center = Offset(-r * 0.25f, bowlY - r * 0.25f),
                    radius = r * 1.3f,
                ),
                radius = r,
                center = Offset(0f, bowlY),
            )
            // Water drops slightly lower as glass leaks!
            val waterLevel = when (stage) {
                1 -> bowlY + r * 0.28f
                2 -> bowlY + r * 0.46f
                else -> bowlY + r * 0.14f
            } + sin(time * 4f) * (s * 0.02f)
            drawRect(Color(0xFF0EA5E9).copy(alpha = if (inWorld) 0.32f else 0.50f), Offset(-r, waterLevel), Size(r * 2f, r * 2f))
            // Swimming fish
            val fx = sin(time * 2.4f) * (r * 0.30f)
            val fy = waterLevel + r * 0.22f
            val fDir = if (sin(time * 2.4f + 0.5f) >= 0f) 1f else -1f
            drawOval(Color(0xFFFB923C), Offset(fx - s * 0.09f, fy - s * 0.05f), Size(s * 0.18f, s * 0.10f))
            val tail = Path().apply {
                moveTo(fx - fDir * s * 0.08f, fy)
                lineTo(fx - fDir * s * 0.15f, fy - s * 0.06f)
                lineTo(fx - fDir * s * 0.15f, fy + s * 0.06f)
                close()
            }
            drawPath(tail, Color(0xFFF97316))

            // Specular highlight arc
            drawArc(
                color = Color.White.copy(alpha = if (stage >= 2) 0.42f else 0.85f),
                startAngle = 200f,
                sweepAngle = 58f,
                useCenter = false,
                topLeft = Offset(-r * 0.78f, bowlY - r * 0.78f),
                size = Size(r * 1.56f, r * 1.56f),
                style = Stroke(s * 0.07f, cap = StrokeCap.Round),
            )

            // Material-accurate glass cracks strictly clipped inside the bowl!
            if (stage == 1) {
                val c = Path().apply {
                    moveTo(r * 0.36f, bowlY - r * 0.34f)
                    lineTo(r * 0.14f, bowlY - r * 0.08f)
                    lineTo(r * 0.24f, bowlY + r * 0.12f)
                    moveTo(r * 0.14f, bowlY - r * 0.08f)
                    lineTo(-r * 0.06f, bowlY - r * 0.02f)
                }
                drawPath(c, Color.White.copy(alpha = 0.92f), style = Stroke(1.8f, cap = StrokeCap.Round))
            } else if (stage >= 2) {
                val impact = Offset(r * 0.28f, bowlY - r * 0.18f)
                val rays = listOf(
                    Offset(-r * 0.48f, bowlY - r * 0.62f),
                    Offset(r * 0.82f, bowlY - r * 0.56f),
                    Offset(r * 0.90f, bowlY + r * 0.28f),
                    Offset(r * 0.12f, bowlY + r * 0.72f),
                    Offset(-r * 0.66f, bowlY + r * 0.18f),
                    Offset(-r * 0.22f, bowlY + r * 0.32f),
                )
                rays.forEach { target ->
                    drawLine(Color.White.copy(alpha = 0.94f), impact, target, 2.0f, StrokeCap.Round)
                }
                // Inner glass shatter ring
                drawCircle(Color.White.copy(alpha = 0.85f), r * 0.16f, impact, style = Stroke(1.5f))
                drawCircle(Color(0xFFBAE6FD).copy(alpha = 0.55f), r * 0.34f, impact, style = Stroke(1.2f))
                // Chipped rim bite on top-left
                val chip = Path().apply {
                    moveTo(-r * 0.46f, bowlY - r * 0.88f)
                    lineTo(-r * 0.30f, bowlY - r * 0.58f)
                    lineTo(-r * 0.12f, bowlY - r * 0.88f)
                    close()
                }
                drawPath(chip, Color(0xFF0F172A).copy(alpha = 0.55f))
            }
        }

        // Top collar rim
        drawOval(Color(0xFFBAE6FD), Offset(-r * 0.58f, bowlY - r * 1.02f), Size(r * 1.16f, r * 0.26f))
        drawOval(ink, Offset(-r * 0.58f, bowlY - r * 1.02f), Size(r * 1.16f, r * 0.26f), style = Stroke(2f))
        drawCircle(ink, radius = r, center = Offset(0f, bowlY), style = Stroke(2.2f))
    }

    /** 3. OLLA — material: brushed steel (inward concave dents, bent handles, skewed lid & soot) */
    private fun DrawScope.drawCookingPot(s: Float, stage: Int) {
        val w = s * 0.84f
        val h = s * 0.56f
        val l = -w / 2f
        val t = -h * 0.38f

        // Side handles (right handle bends downward at 33%)
        drawArc(ink, 110f, 140f, false, Offset(l - s * 0.16f, t + h * 0.18f), Size(s * 0.24f, h * 0.44f), style = Stroke(s * 0.09f, cap = StrokeCap.Round))
        drawArc(Color(0xFF64748B), 110f, 140f, false, Offset(l - s * 0.16f, t + h * 0.18f), Size(s * 0.24f, h * 0.44f), style = Stroke(s * 0.055f, cap = StrokeCap.Round))
        val handleDrop = if (stage >= 2) s * 0.08f else 0f
        drawArc(ink, -70f, 140f, false, Offset(l + w - s * 0.08f, t + h * 0.18f + handleDrop), Size(s * 0.24f, h * 0.44f), style = Stroke(s * 0.09f, cap = StrokeCap.Round))
        drawArc(Color(0xFF64748B), -70f, 140f, false, Offset(l + w - s * 0.08f, t + h * 0.18f + handleDrop), Size(s * 0.24f, h * 0.44f), style = Stroke(s * 0.055f, cap = StrokeCap.Round))

        // Pot body path with inward hammered dents at 67% and 33%
        val bodyPath = Path().apply {
            moveTo(l, t)
            lineTo(l + w, t)
            if (stage >= 2) {
                lineTo(l + w - s * 0.09f, t + h * 0.38f)
                lineTo(l + w - s * 0.01f, t + h * 0.62f)
            }
            lineTo(l + w, t + h)
            lineTo(l, t + h)
            if (stage >= 1) {
                lineTo(l + s * (if (stage >= 2) 0.10f else 0.04f), t + h * 0.56f)
            }
            close()
        }
        drawPath(
            bodyPath,
            Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFFE2E8F0), Color(0xFF94A3B8), Color(0xFF334155)), startX = l, endX = l + w),
        )
        clipPath(bodyPath) {
            if (stage >= 1) {
                // Smooth shaded metal dent oval on left side
                drawOval(
                    Brush.radialGradient(listOf(Color(0xFF1E293B).copy(alpha = 0.62f), Color.Transparent), Offset(l + w * 0.22f, t + h * 0.52f), s * 0.18f),
                    Offset(l + w * 0.05f, t + h * 0.34f),
                    Size(s * 0.26f, s * 0.22f),
                )
                drawArc(Color.White.copy(alpha = 0.5f), 115f, 110f, false, Offset(l + w * 0.08f, t + h * 0.36f), Size(s * 0.22f, s * 0.20f), style = Stroke(1.6f))
            }
            if (stage >= 2) {
                // Second deep dent on right wall + scorched bottom wear
                drawOval(
                    Brush.radialGradient(listOf(Color(0xFF0F172A).copy(alpha = 0.72f), Color.Transparent), Offset(l + w * 0.80f, t + h * 0.40f), s * 0.20f),
                    Offset(l + w * 0.62f, t + h * 0.20f),
                    Size(s * 0.28f, s * 0.26f),
                )
                drawLine(Color(0xFF334155), Offset(l + w * 0.34f, t + h * 0.26f), Offset(l + w * 0.62f, t + h * 0.64f), 2.0f, StrokeCap.Round)
                drawOval(Color(0xFF1E293B).copy(alpha = 0.48f), Offset(l, t + h * 0.72f), Size(w, h * 0.35f))
            }
        }
        drawPath(bodyPath, ink, style = Stroke(2.2f))

        // Bottom rolled lip
        drawOval(Color(0xFF334155), Offset(l - s * 0.03f, t + h - s * 0.12f), Size(w + s * 0.06f, s * 0.18f))
        drawOval(ink, Offset(l - s * 0.03f, t + h - s * 0.12f), Size(w + s * 0.06f, s * 0.18f), style = Stroke(2f))

        // Top lid + knob (skewed at 33%)
        val lidTilt = if (stage >= 2) -9f else if (stage == 1) 2.5f else 0f
        withTransform({
            translate(left = 0f, top = t - (if (stage >= 2) s * 0.04f else 0f))
            rotate(degrees = lidTilt, pivot = Offset.Zero)
        }) {
            drawOval(Brush.horizontalGradient(listOf(Color(0xFF64748B), Color(0xFFF1F5F9), Color(0xFF475569)), startX = l, endX = l + w), Offset(l, -s * 0.09f), Size(w, s * 0.2f))
            drawOval(ink, Offset(l, -s * 0.09f), Size(w, s * 0.2f), style = Stroke(2f))
            drawOval(Color(0xFF1E293B), Offset(-s * 0.10f, -s * 0.19f), Size(s * 0.20f, s * 0.12f))
            drawOval(ink, Offset(-s * 0.10f, -s * 0.19f), Size(s * 0.20f, s * 0.12f), style = Stroke(1.8f))
        }
    }

    /**
     * 4. CONO — PRIORITY FIX!
     * Exact linear slope interpolation keeps both white reflective bands flush & tilted inside the cone body.
     * Stage 1 (67%): mild lean, localized plastic scuff & small crease notch.
     * Stage 2 (33%): bent tip, deep V-bite cut on left edge, cracked square base & scuffed stripes (ALL clipped inside!).
     */
    private fun DrawScope.drawTrafficCone(s: Float, stage: Int) {
        val baseY = s * 0.34f
        val topY = -s * 0.46f
        val tipShift = when (stage) {
            1 -> s * 0.055f
            2 -> s * 0.135f
            else -> 0f
        }
        val baseHalfW = s * 0.31f
        val tipHalfW = s * 0.088f

        fun leftX(y: Float): Float {
            val frac = ((baseY - s * 0.04f) - y) / ((baseY - s * 0.04f) - topY)
            val cx = tipShift * frac
            val hw = baseHalfW + (tipHalfW - baseHalfW) * frac
            return cx - hw
        }

        fun rightX(y: Float): Float {
            val frac = ((baseY - s * 0.04f) - y) / ((baseY - s * 0.04f) - topY)
            val cx = tipShift * frac
            val hw = baseHalfW + (tipHalfW - baseHalfW) * frac
            return cx + hw
        }

        // 3D thick square base with chipped crack on corner at 33%
        val baseSide = Path().apply {
            moveTo(-s * 0.46f, baseY)
            lineTo(s * 0.46f, baseY)
            lineTo(s * 0.46f, baseY + s * 0.09f)
            if (stage >= 2) {
                lineTo(s * 0.24f, baseY + s * 0.09f)
                lineTo(s * 0.18f, baseY + s * 0.04f)
                lineTo(s * 0.12f, baseY + s * 0.09f)
            }
            lineTo(-s * 0.46f, baseY + s * 0.09f)
            close()
        }
        drawPath(baseSide, Color(0xFF9A3412))
        val baseTop = Path().apply {
            moveTo(-s * 0.46f, baseY)
            lineTo(-s * 0.32f, baseY - s * 0.14f)
            lineTo(s * 0.32f, baseY - s * 0.14f)
            lineTo(s * 0.46f, baseY)
            close()
        }
        drawPath(baseTop, Color(0xFFEA580C))
        if (stage >= 2) {
            drawLine(ink, Offset(s * 0.18f, baseY + s * 0.04f), Offset(s * 0.14f, baseY - s * 0.09f), 2.0f, StrokeCap.Round)
        }
        drawPath(baseSide, ink, style = Stroke(2.2f))
        drawPath(baseTop, ink, style = Stroke(2.0f))

        // Cone body silhouette with real edge dents/cuts at 67% and 33%
        val body = Path().apply {
            val botY = baseY - s * 0.04f
            moveTo(-baseHalfW, botY)
            if (stage >= 2) {
                // Deep jagged plastic tear bite on left edge!
                val cutY1 = s * 0.06f
                val cutY2 = -s * 0.06f
                val cutY3 = -s * 0.15f
                lineTo(leftX(cutY1), cutY1)
                lineTo(leftX(cutY2) + s * 0.11f, cutY2)
                lineTo(leftX(cutY3), cutY3)
            }
            lineTo(tipShift - tipHalfW, topY)
            quadraticTo(tipShift, topY - s * 0.06f, tipShift + tipHalfW, topY)
            if (stage >= 1) {
                // Small inward dent on right plastic wall
                val dY1 = -s * 0.24f
                val dY2 = -s * 0.17f
                val dY3 = -s * 0.09f
                lineTo(rightX(dY1), dY1)
                lineTo(rightX(dY2) - s * (if (stage >= 2) 0.075f else 0.035f), dY2)
                lineTo(rightX(dY3), dY3)
            }
            lineTo(baseHalfW, botY)
            quadraticTo(0f, botY + s * 0.09f, -baseHalfW, botY)
            close()
        }
        drawPath(
            body,
            Brush.horizontalGradient(
                listOf(Color(0xFFC2410C), Color(0xFFFF8A3D), Color(0xFFF97316), Color(0xFF9A3412)),
                startX = -baseHalfW,
                endX = baseHalfW + tipShift,
            ),
        )

        // CLIP ALL reflective stripes & plastic wear STRICTLY inside the cone silhouette!
        clipPath(body) {
            // Lower reflective band (follows exact cone tilt & perspective curvature!)
            val b1Bot = s * 0.05f
            val b1Top = -s * 0.09f
            val b1Curve = s * 0.055f
            val band1 = Path().apply {
                moveTo(leftX(b1Bot) - 4f, b1Bot)
                quadraticTo((leftX(b1Bot) + rightX(b1Bot)) * 0.5f, b1Bot + b1Curve, rightX(b1Bot) + 4f, b1Bot)
                lineTo(rightX(b1Top) + 4f, b1Top)
                quadraticTo((leftX(b1Top) + rightX(b1Top)) * 0.5f, b1Top + b1Curve * 0.85f, leftX(b1Top) - 4f, b1Top)
                close()
            }
            drawPath(band1, Color(0xFFF8FAFC).copy(alpha = 0.92f))

            // Upper reflective band
            val b2Bot = -s * 0.19f
            val b2Top = -s * 0.31f
            val b2Curve = s * 0.038f
            val band2 = Path().apply {
                moveTo(leftX(b2Bot) - 4f, b2Bot)
                quadraticTo((leftX(b2Bot) + rightX(b2Bot)) * 0.5f, b2Bot + b2Curve, rightX(b2Bot) + 4f, b2Bot)
                lineTo(rightX(b2Top) + 4f, b2Top)
                quadraticTo((leftX(b2Top) + rightX(b2Top)) * 0.5f, b2Top + b2Curve * 0.85f, leftX(b2Top) - 4f, b2Top)
                close()
            }
            drawPath(band2, Color(0xFFF1F5F9).copy(alpha = 0.90f))

            // Surface-conformed plastic scratches & dents
            if (stage == 1) {
                // Mild tire scuff across lower band + small crease below right dent
                drawLine(Color(0xFF475569).copy(alpha = 0.58f), Offset(leftX(s * 0.02f) + s * 0.04f, s * 0.01f), Offset(leftX(-s * 0.04f) + s * 0.18f, -s * 0.02f), s * 0.035f, StrokeCap.Round)
                drawLine(Color(0xFF7C2D12), Offset(rightX(-s * 0.17f) - s * 0.04f, -s * 0.17f), Offset(rightX(-s * 0.14f) - s * 0.14f, -s * 0.11f), 1.8f, StrokeCap.Round)
            } else if (stage >= 2) {
                // Deep dark plastic fold creases & scraped bands
                drawLine(Color(0xFF7C2D12), Offset(leftX(-s * 0.06f) + s * 0.10f, -s * 0.06f), Offset(rightX(-s * 0.02f) - s * 0.08f, s * 0.01f), s * 0.032f, StrokeCap.Round)
                drawLine(Color(0xFF334155).copy(alpha = 0.65f), Offset(leftX(-s * 0.22f) + s * 0.02f, -s * 0.24f), Offset(rightX(-s * 0.24f) - s * 0.04f, -s * 0.27f), s * 0.040f, StrokeCap.Round)
                drawLine(Color(0xFF451A03), Offset(0f, s * 0.12f), Offset(s * 0.12f, s * 0.28f), 2.1f, StrokeCap.Round)
                drawOval(Color(0xFF431407).copy(alpha = 0.38f), Offset(-s * 0.10f, s * 0.14f), Size(s * 0.24f, s * 0.14f))
            }
        }
        drawPath(body, ink, style = Stroke(2.2f))
    }

    /** 5. CUBO — material: galvanized metal (crushed rim, skewed bail handle, wall creases) */
    private fun DrawScope.drawMetalBucket(s: Float, stage: Int) {
        val topW = s * 0.66f
        val botW = s * 0.84f
        val topY = -s * 0.38f
        val botY = s * 0.26f
        val skew = when (stage) {
            1 -> s * 0.035f
            2 -> s * 0.095f
            else -> 0f
        }

        // Wire handle (twists sharply downward at 33%)
        val handleDrop = if (stage >= 2) s * 0.14f else 0f
        drawArc(ink, 15f, 150f, false, Offset(-s * 0.48f, -s * 0.12f + handleDrop), Size(s * 0.96f, s * 0.56f), style = Stroke(s * 0.08f, cap = StrokeCap.Round))
        drawArc(Color(0xFF94A3B8), 15f, 150f, false, Offset(-s * 0.48f, -s * 0.12f + handleDrop), Size(s * 0.96f, s * 0.56f), style = Stroke(s * 0.045f, cap = StrokeCap.Round))

        val body = Path().apply {
            moveTo(-topW / 2f + skew, topY)
            lineTo(topW / 2f + skew, topY + (if (stage >= 2) s * 0.05f else 0f))
            if (stage >= 1) {
                lineTo(s * (if (stage >= 2) 0.28f else 0.36f), -s * 0.08f)
            }
            lineTo(botW / 2f, botY)
            quadraticTo(0f, botY + s * 0.14f, -botW / 2f, botY)
            if (stage >= 2) {
                lineTo(-s * 0.30f, -s * 0.02f)
            }
            close()
        }
        drawPath(body, Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFFF1F5F9), Color(0xFF94A3B8), Color(0xFF334155)), startX = -botW / 2f, endX = botW / 2f))
        clipPath(body) {
            drawArc(ink.copy(alpha = 0.42f), 10f, 160f, false, Offset(-s * 0.36f, -s * 0.18f), Size(s * 0.72f, s * 0.14f), style = Stroke(1.8f))
            drawArc(ink.copy(alpha = 0.42f), 10f, 160f, false, Offset(-s * 0.39f, s * 0.02f), Size(s * 0.78f, s * 0.15f), style = Stroke(1.8f))
            if (stage == 1) {
                drawOval(Brush.radialGradient(listOf(Color(0xFF1E293B).copy(alpha = 0.52f), Color.Transparent), Offset(s * 0.20f, -s * 0.08f), s * 0.16f), Offset(s * 0.06f, -s * 0.22f), Size(s * 0.26f, s * 0.24f))
            } else if (stage >= 2) {
                // Deep crushed metal creases on both flanks
                drawLine(Color(0xFF0F172A).copy(alpha = 0.72f), Offset(-s * 0.30f, -s * 0.02f), Offset(-s * 0.04f, s * 0.10f), s * 0.04f, StrokeCap.Round)
                drawLine(Color(0xFF0F172A).copy(alpha = 0.72f), Offset(s * 0.28f, -s * 0.08f), Offset(s * 0.04f, -s * 0.22f), s * 0.04f, StrokeCap.Round)
                drawOval(Color(0xFF334155).copy(alpha = 0.48f), Offset(-s * 0.18f, -s * 0.26f), Size(s * 0.38f, s * 0.28f))
            }
        }
        drawPath(body, ink, style = Stroke(2.2f))
        drawArc(Color(0xFFCBD5E1), 0f, 180f, false, Offset(-botW / 2f, botY - s * 0.08f), Size(botW, s * 0.19f), style = Stroke(s * 0.07f))
        drawOval(Brush.linearGradient(listOf(Color(0xFF64748B), Color(0xFFCBD5E1)), Offset(-topW / 2f, topY), Offset(topW / 2f, topY + s * 0.18f)), Offset(-topW / 2f + skew, topY - s * 0.07f), Size(topW, s * 0.17f))
        drawOval(ink, Offset(-topW / 2f + skew, topY - s * 0.07f), Size(topW, s * 0.17f), style = Stroke(2f))
    }

    /**
     * 6. CASCO DE MOTOCICLETA — unmistakable full-face integral helmet with:
     * glossy aerodynamic shell, rear spoiler lip, forehead & chin intake vents,
     * pronounced forward chin guard, and dark glossy BLACK visor facing forward!
     */
    private fun DrawScope.drawMotoHelmet(s: Float, stage: Int) {
        val r = s * 0.45f
        // Full integral silhouette (swept rounded back + forward aerodynamic chin guard)
        val shell = Path().apply {
            moveTo(-r * 0.94f, r * 0.14f)
            cubicTo(-r * 0.98f, -r * 0.56f, -r * 0.54f, -r * 0.98f, r * 0.08f, -r * 0.94f)
            cubicTo(r * 0.62f, -r * 0.90f, r * 0.92f, -r * 0.52f, r * 0.94f, -r * 0.08f)
            // Pronounced front chin guard nose
            lineTo(r * 1.00f, r * 0.30f)
            quadraticTo(r * 0.94f, r * 0.58f, r * 0.52f, r * 0.62f)
            lineTo(-r * 0.48f, r * 0.62f)
            quadraticTo(-r * 0.88f, r * 0.54f, -r * 0.94f, r * 0.14f)
            close()
        }

        // Rear aerodynamic spoiler wing lip
        val spoiler = Path().apply {
            moveTo(-r * 0.86f, -r * 0.38f)
            lineTo(-r * 1.08f, -r * 0.48f)
            lineTo(-r * 0.96f, -r * 0.24f)
            close()
        }
        drawPath(spoiler, Color(0xFF1E293B))
        drawPath(spoiler, ink, style = Stroke(1.8f))

        drawPath(
            shell,
            Brush.radialGradient(
                listOf(Color(0xFFFF6B6B), Color(0xFFDC2626), Color(0xFF7F1D1D)),
                center = Offset(-r * 0.25f, -r * 0.48f),
                radius = r * 1.65f,
            ),
        )
        clipPath(shell) {
            // Swept racing stripes along crown
            drawArc(Color.White.copy(alpha = 0.92f), 210f, 88f, false, Offset(-r * 0.88f, -r * 0.86f), Size(r * 1.76f, r * 1.62f), style = Stroke(s * 0.085f))
            drawArc(Color(0xFF0F172A), 216f, 76f, false, Offset(-r * 0.78f, -r * 0.76f), Size(r * 1.56f, r * 1.42f), style = Stroke(s * 0.032f))
            // Lower black rubber neck gasket trim
            drawRect(Color(0xFF0F172A), Offset(-r * 1.0f, r * 0.49f), Size(r * 2.1f, r * 0.18f))

            // Forehead air intake vent pod
            drawRoundRect(Color(0xFF1E293B), Offset(r * 0.12f, -r * 0.74f), Size(s * 0.24f, s * 0.09f), CornerRadius(3f, 3f))
            drawLine(Color(0xFF64748B), Offset(r * 0.18f, -r * 0.695f), Offset(r * 0.34f, -r * 0.695f), 1.8f, StrokeCap.Round)
            // Chin guard sculpted air-vent grille slots
            drawRoundRect(Color(0xFF0F172A), Offset(r * 0.48f, r * 0.26f), Size(s * 0.36f, s * 0.14f), CornerRadius(3f, 3f))
            drawLine(Color(0xFF475569), Offset(r * 0.54f, r * 0.31f), Offset(r * 0.82f, r * 0.31f), 1.8f, StrokeCap.Round)
            drawLine(Color(0xFF475569), Offset(r * 0.56f, r * 0.38f), Offset(r * 0.80f, r * 0.38f), 1.8f, StrokeCap.Round)

            // Surface-clipped shell damage
            if (stage == 1) {
                drawLine(Color(0xFF450A0A), Offset(-r * 0.54f, -r * 0.28f), Offset(-r * 0.16f, -r * 0.44f), 2.0f, StrokeCap.Round)
                drawLine(Color.White.copy(alpha = 0.68f), Offset(-r * 0.52f, -r * 0.25f), Offset(-r * 0.18f, -r * 0.40f), 1.0f, StrokeCap.Round)
            } else if (stage >= 2) {
                val chip = Path().apply {
                    moveTo(-r * 0.60f, -r * 0.46f)
                    lineTo(-r * 0.34f, -r * 0.62f)
                    lineTo(-r * 0.20f, -r * 0.36f)
                    close()
                }
                drawPath(chip, Color(0xFF450A0A))
                drawLine(Color.Black, Offset(-r * 0.20f, -r * 0.36f), Offset(r * 0.04f, -r * 0.16f), 2.2f, StrokeCap.Round)
                drawLine(Color.Black, Offset(-r * 0.34f, -r * 0.62f), Offset(-r * 0.14f, -r * 0.80f), 1.8f, StrokeCap.Round)
                drawOval(Color(0xFF090D12).copy(alpha = 0.42f), Offset(r * 0.22f, r * 0.24f), Size(s * 0.24f, s * 0.14f))
            }
        }
        drawPath(shell, ink, style = Stroke(2.4f))

        // Glossy BLACK curved visor oriented strictly toward the front!
        val visor = Path().apply {
            moveTo(r * 0.02f, -r * 0.40f)
            quadraticTo(r * 0.58f, -r * 0.46f, r * 0.94f, -r * 0.18f)
            lineTo(r * 0.98f, r * 0.16f)
            quadraticTo(r * 0.54f, r * 0.24f, r * 0.04f, r * 0.08f)
            quadraticTo(-r * 0.08f, -r * 0.16f, r * 0.02f, -r * 0.40f)
            close()
        }
        drawPath(
            visor,
            Brush.linearGradient(
                listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF1E293B)),
                Offset(0f, -r * 0.4f),
                Offset(r, r * 0.2f),
            ),
        )
        clipPath(visor) {
            // Sharp diagonal gloss glare on the black shield
            if (stage < 2) {
                drawLine(Color.White.copy(alpha = 0.72f), Offset(r * 0.14f, -r * 0.30f), Offset(r * 0.62f, -r * 0.22f), s * 0.06f, StrokeCap.Round)
                drawLine(Color(0xFF94A3B8).copy(alpha = 0.45f), Offset(r * 0.22f, -r * 0.14f), Offset(r * 0.52f, -r * 0.08f), s * 0.03f, StrokeCap.Round)
            }
            if (stage == 1) {
                drawLine(Color.White.copy(alpha = 0.85f), Offset(r * 0.46f, -r * 0.28f), Offset(r * 0.66f, r * 0.10f), 1.5f, StrokeCap.Round)
            } else if (stage >= 2) {
                val hit = Offset(r * 0.56f, -r * 0.06f)
                listOf(
                    Offset(r * 0.10f, -r * 0.26f),
                    Offset(r * 0.90f, -r * 0.18f),
                    Offset(r * 0.84f, r * 0.20f),
                    Offset(r * 0.16f, r * 0.12f),
                ).forEach {
                    drawLine(Color.White.copy(alpha = 0.92f), hit, it, 1.8f, StrokeCap.Round)
                }
            }
        }
        drawPath(visor, ink, style = Stroke(2.2f))

        // Side visor pivot ratchet disc
        drawCircle(Color(0xFF334155), s * 0.075f, Offset(-r * 0.02f, -r * 0.14f))
        drawCircle(Color(0xFF94A3B8), s * 0.032f, Offset(-r * 0.02f, -r * 0.14f))
        drawCircle(ink, s * 0.075f, Offset(-r * 0.02f, -r * 0.14f), style = Stroke(1.6f))
    }

    /**
     * 7. CASCO DE FÚTBOL AMERICANO — sculpted oval varsity shell, center double stripe,
     * ear-hole detail, multi-bar BLACK steel facemask cage oriented forward,
     * and padded chin guard with black snap straps!
     */
    private fun DrawScope.drawFootballHelmet(s: Float, stage: Int) {
        val rx = s * 0.47f
        val ry = s * 0.42f
        // Classic swept oval varsity football shell with contoured cheek flap
        val shell = Path().apply {
            moveTo(-rx * 0.92f, ry * 0.24f)
            cubicTo(-rx * 1.04f, -ry * 0.42f, -rx * 0.62f, -ry * 0.98f, rx * 0.08f, -ry * 0.96f)
            cubicTo(rx * 0.66f, -ry * 0.94f, rx * 0.92f, -ry * 0.56f, rx * 0.86f, -ry * 0.16f)
            // Cutout notch for face opening
            lineTo(rx * 0.36f, -ry * 0.14f)
            lineTo(rx * 0.32f, ry * 0.28f)
            lineTo(rx * 0.48f, ry * 0.44f)
            quadraticTo(rx * 0.20f, ry * 0.82f, -rx * 0.36f, ry * 0.72f)
            quadraticTo(-rx * 0.82f, ry * 0.64f, -rx * 0.92f, ry * 0.24f)
            close()
        }

        drawPath(
            shell,
            Brush.radialGradient(
                listOf(Color(0xFFFB7185), Color(0xFFDC2626), Color(0xFF450A0A)),
                center = Offset(-rx * 0.32f, -ry * 0.46f),
                radius = rx * 1.65f,
            ),
        )
        clipPath(shell) {
            // Double white + gold center stripe running front to back
            drawArc(Color.White, 210f, 108f, false, Offset(-rx * 0.94f, -ry * 0.90f), Size(rx * 1.88f, ry * 1.72f), style = Stroke(s * 0.12f))
            drawArc(Color(0xFFFACC15), 214f, 100f, false, Offset(-rx * 0.94f, -ry * 0.90f), Size(rx * 1.88f, ry * 1.72f), style = Stroke(s * 0.042f))
            // Padded glossy shell highlight
            drawOval(Color.White.copy(alpha = 0.22f), Offset(-rx * 0.54f, -ry * 0.76f), Size(rx * 0.62f, ry * 0.24f))
            // Side ear hole
            drawCircle(Color(0xFF0F172A), s * 0.068f, Offset(-rx * 0.24f, ry * 0.24f))
            drawCircle(Color(0xFF475569), s * 0.068f, Offset(-rx * 0.24f, ry * 0.24f), style = Stroke(1.4f))

            if (stage >= 1) {
                // Turf scuff marks scraped over the crimson paint
                drawLine(Color.White.copy(alpha = 0.58f), Offset(-rx * 0.62f, -ry * 0.16f), Offset(-rx * 0.26f, -ry * 0.04f), s * 0.055f, StrokeCap.Round)
                drawLine(Color(0xFF1E293B).copy(alpha = 0.65f), Offset(-rx * 0.52f, -ry * 0.48f), Offset(-rx * 0.22f, -ry * 0.36f), 1.8f, StrokeCap.Round)
            }
            if (stage >= 2) {
                // Deep shell crack on upper dome
                drawLine(Color(0xFF090D12), Offset(-rx * 0.24f, -ry * 0.84f), Offset(-rx * 0.02f, -ry * 0.26f), 2.3f, StrokeCap.Round)
                drawLine(Color(0xFF090D12), Offset(-rx * 0.02f, -ry * 0.26f), Offset(rx * 0.24f, -ry * 0.14f), 1.9f, StrokeCap.Round)
                drawOval(Color(0xFF450A0A).copy(alpha = 0.55f), Offset(-rx * 0.58f, -ry * 0.58f), Size(rx * 0.44f, ry * 0.30f))
            }
        }
        drawPath(shell, ink, style = Stroke(2.4f))

        // Black strap snap rivets on shell
        drawCircle(Color(0xFFE2E8F0), s * 0.036f, Offset(rx * 0.08f, ry * 0.46f))
        drawCircle(ink, s * 0.036f, Offset(rx * 0.08f, ry * 0.46f), style = Stroke(1.3f))
        drawCircle(Color(0xFFE2E8F0), s * 0.036f, Offset(rx * 0.32f, -ry * 0.02f))
        drawCircle(ink, s * 0.036f, Offset(rx * 0.32f, -ry * 0.02f), style = Stroke(1.3f))

        // Multi-bar BLACK steel facemask cage oriented toward the front!
        val barFill = if (stage >= 2) Color(0xFF334155) else Color(0xFF111827)
        val bend = if (stage >= 2) s * 0.075f else if (stage == 1) s * 0.02f else 0f
        // Horizontal bars (3 stacked bars)
        listOf(
            Triple(Offset(rx * 0.36f, -ry * 0.08f), Offset(rx * 1.12f - bend * 0.4f, -ry * 0.02f + bend * 0.6f), s * 0.068f),
            Triple(Offset(rx * 0.34f, ry * 0.16f), Offset(rx * 1.14f - bend * 0.5f, ry * 0.22f - bend * 0.3f), s * 0.068f),
            Triple(Offset(rx * 0.36f, ry * 0.38f), Offset(rx * 1.06f - bend * 0.5f, ry * 0.44f - bend * 0.5f), s * 0.068f),
        ).forEach { (p1, p2, w) ->
            drawLine(ink, p1, p2, w + 1.8f, StrokeCap.Round)
            drawLine(barFill, p1, p2, w - 1.0f, StrokeCap.Round)
        }
        // Vertical grille crossbars (2 bars tying horizontal bars cleanly)
        listOf(0.76f, 1.02f).forEachIndexed { idx, xFrac ->
            val topX = rx * xFrac - bend * (0.35f + idx * 0.1f)
            val botX = rx * (xFrac - 0.04f) - bend * 0.45f
            val pTop = Offset(topX, -ry * 0.05f + bend * 0.3f)
            val pBot = Offset(botX, ry * 0.42f - bend * 0.3f)
            drawLine(ink, pTop, pBot, s * 0.070f, StrokeCap.Round)
            drawLine(barFill, pTop, pBot, s * 0.042f, StrokeCap.Round)
        }

        // Chin strap Y-bands connecting snap rivets to the padded chin guard
        val chinX = rx * (if (stage >= 2) 0.52f else 0.56f)
        val chinY = ry * (if (stage >= 2) 0.80f else 0.72f)
        drawLine(ink, Offset(rx * 0.08f, ry * 0.46f), Offset(chinX - s * 0.08f, chinY), s * 0.055f, StrokeCap.Round)
        drawLine(ink, Offset(rx * 0.32f, -ry * 0.02f), Offset(chinX - s * 0.02f, chinY - s * 0.04f), s * 0.048f, StrokeCap.Round)
        // Padded white chin cup
        drawRoundRect(
            Color(0xFFF8FAFC),
            Offset(chinX - s * 0.13f, chinY - s * 0.07f),
            Size(s * 0.26f, s * 0.14f),
            CornerRadius(s * 0.07f, s * 0.07f),
        )
        drawRoundRect(
            ink,
            Offset(chinX - s * 0.13f, chinY - s * 0.07f),
            Size(s * 0.26f, s * 0.14f),
            CornerRadius(s * 0.07f, s * 0.07f),
            style = Stroke(1.8f),
        )
    }

    /** 8. CASCO ANTIDISTURBIOS — matte shell + FULL-FACE TRANSPARENT visor with clipped glass fractures */
    private fun DrawScope.drawRiotHelmet(s: Float, stage: Int, inWorld: Boolean) {
        val r = s * 0.44f
        val neck = Path().apply {
            moveTo(-r * 0.88f, r * 0.10f)
            lineTo(-r * 1.02f, r * 0.72f)
            lineTo(-r * 0.45f, r * 0.72f)
            lineTo(-r * 0.38f, r * 0.18f)
            close()
        }
        drawPath(neck, Color(0xFF1E293B))
        drawPath(neck, ink, style = Stroke(2f))

        val topDome = Path().apply {
            moveTo(-r * 0.96f, if (inWorld) -r * 0.12f else r * 0.06f)
            quadraticTo(-r * 0.92f, -r * 0.98f, 0f, -r * 0.98f)
            quadraticTo(r * 0.88f, -r * 0.96f, r * 0.92f, if (inWorld) -r * 0.22f else -r * 0.05f)
            quadraticTo(0f, if (inWorld) -r * 0.36f else -r * 0.18f, -r * 0.96f, if (inWorld) -r * 0.12f else r * 0.06f)
            close()
        }
        drawPath(topDome, Brush.linearGradient(listOf(Color(0xFF475569), Color(0xFF1E293B), Color(0xFF0F172A)), Offset(-r, -r), Offset(r, 0f)))
        clipPath(topDome) {
            drawLine(Color(0xFF60A5FA), Offset(-r * 0.76f, if (inWorld) -r * 0.28f else -r * 0.12f), Offset(r * 0.76f, if (inWorld) -r * 0.32f else -r * 0.18f), s * 0.045f, StrokeCap.Round)
            if (stage >= 1) {
                drawLine(Color(0xFF94A3B8).copy(alpha = 0.65f), Offset(-r * 0.48f, -r * 0.68f), Offset(-r * 0.12f, -r * 0.56f), 1.8f, StrokeCap.Round)
            }
            if (stage >= 2) {
                drawOval(Color(0xFF090D12).copy(alpha = 0.55f), Offset(-r * 0.56f, -r * 0.82f), Size(r * 0.44f, r * 0.30f))
                drawLine(Color(0xFFCBD5E1), Offset(-r * 0.18f, -r * 0.76f), Offset(r * 0.18f, -r * 0.48f), 1.9f, StrokeCap.Round)
            }
        }
        drawPath(topDome, ink, style = Stroke(2.2f))

        // Full-face transparent visor covering entire face
        val visorTop = if (inWorld) -r * 0.32f else -r * 0.14f
        val visorBot = if (inWorld) r * 1.18f else r * 0.90f
        val visorW = r * 1.66f
        val visor = Path().apply {
            moveTo(-r * 0.72f, visorTop)
            quadraticTo(r * 0.16f, visorTop - s * 0.04f, visorW * 0.56f, visorTop + s * 0.04f)
            quadraticTo(visorW * 0.64f, (visorTop + visorBot) * 0.5f, visorW * 0.52f, visorBot)
            quadraticTo(r * 0.08f, visorBot + s * 0.10f, -r * 0.72f, visorBot - s * 0.04f)
            close()
        }
        drawPath(
            visor,
            Brush.linearGradient(
                listOf(Color(0xFFBAE6FD).copy(alpha = if (inWorld) 0.32f else 0.46f), Color(0xFF38BDF8).copy(alpha = if (inWorld) 0.15f else 0.26f), Color(0xFF0EA5E9).copy(alpha = if (inWorld) 0.26f else 0.40f)),
                Offset(-r * 0.6f, visorTop),
                Offset(r * 0.8f, visorBot),
            ),
        )
        clipPath(visor) {
            drawLine(Color.White.copy(alpha = if (stage >= 2) 0.32f else 0.68f), Offset(-r * 0.28f, visorTop + s * 0.10f), Offset(r * 0.52f, visorTop + s * 0.54f), s * 0.065f, StrokeCap.Round)
            drawLine(Color.White.copy(alpha = 0.40f), Offset(-r * 0.42f, visorTop + s * 0.28f), Offset(r * 0.18f, visorTop + s * 0.62f), s * 0.032f, StrokeCap.Round)
            if (stage == 1) {
                drawLine(Color.White.copy(alpha = 0.86f), Offset(r * 0.18f, visorBot - s * 0.36f), Offset(r * 0.42f, visorBot - s * 0.14f), 1.6f, StrokeCap.Round)
            } else if (stage >= 2) {
                val hit = Offset(r * 0.22f, (visorTop + visorBot) * 0.56f)
                listOf(Offset(-r * 0.52f, visorTop + s * 0.20f), Offset(r * 0.82f, visorTop + s * 0.16f), Offset(r * 0.72f, visorBot - s * 0.08f), Offset(-r * 0.42f, visorBot - s * 0.16f)).forEach {
                    drawLine(Color.White.copy(alpha = 0.92f), hit, it, 1.9f, StrokeCap.Round)
                }
            }
        }
        drawPath(visor, Color(0xFF93C5FD).copy(alpha = 0.9f), style = Stroke(2.2f))
        drawCircle(Color(0xFF94A3B8), s * 0.07f, Offset(-r * 0.70f, visorTop + s * 0.08f))
        drawCircle(ink, s * 0.07f, Offset(-r * 0.70f, visorTop + s * 0.08f), style = Stroke(1.6f))
    }

    /** 9. ESCUDO ANTIDISTURBIOS — thick polycarbonate shield with buckled edge & cracked viewing slit */
    private fun DrawScope.drawRiotShield(s: Float, stage: Int) {
        val w = s * 0.54f
        val h = s * 0.98f
        val depth = s * 0.14f
        val l = -w / 2f
        val t = -h / 2f

        // Side depth edge
        drawRoundRect(Color(0xFF0F172A), Offset(l - depth * 0.65f, t + s * 0.02f), Size(w, h), CornerRadius(s * 0.14f, s * 0.14f))
        drawRoundRect(ink, Offset(l - depth * 0.65f, t + s * 0.02f), Size(w, h), CornerRadius(s * 0.14f, s * 0.14f), style = Stroke(2f))

        // Main shield plate (buckled right edge at 33%)
        val plate = Path().apply {
            addRoundRect(androidx.compose.ui.geometry.RoundRect(Rect(Offset(l, t), Size(w, h)), CornerRadius(s * 0.14f, s * 0.14f)))
        }
        drawPath(plate, Brush.horizontalGradient(listOf(Color(0xFF334155), Color(0xFF64748B), Color(0xFF1E293B)), startX = l, endX = l + w))
        clipPath(plate) {
            drawRoundRect(Color(0xFF2563EB), Offset(l + s * 0.05f, t + h * 0.44f), Size(w - s * 0.10f, h * 0.16f), CornerRadius(3f, 3f))
            drawRect(Color.White.copy(alpha = 0.85f), Offset(l + s * 0.09f, t + h * 0.50f), Size(w - s * 0.18f, s * 0.045f))
            if (stage == 1) {
                // Ricochet scuff streaks along blue stripe & bottom plate
                drawLine(Color.White.copy(alpha = 0.55f), Offset(l + s * 0.08f, t + h * 0.48f), Offset(l + w * 0.72f, t + h * 0.64f), 2.0f, StrokeCap.Round)
                drawLine(Color(0xFF0F172A), Offset(l + w * 0.35f, t + h * 0.74f), Offset(l + w * 0.82f, t + h * 0.82f), 1.8f, StrokeCap.Round)
            } else if (stage >= 2) {
                // Heavy impact crater + stress cracks strictly inside shield plate!
                val impact = Offset(l + w * 0.62f, t + h * 0.56f)
                drawCircle(Color(0xFF0F172A).copy(alpha = 0.62f), s * 0.095f, impact)
                listOf(Offset(l + s * 0.06f, t + h * 0.40f), Offset(l + w, t + h * 0.42f), Offset(l + w * 0.86f, t + h * 0.86f), Offset(l + s * 0.08f, t + h * 0.76f)).forEach {
                    drawLine(Color(0xFFE2E8F0).copy(alpha = 0.78f), impact, it, 1.9f, StrokeCap.Round)
                }
            }
        }

        // Translucent viewing slit with its own clipped glass cracks
        val slitRect = Rect(Offset(l + s * 0.07f, t + h * 0.15f), Size(w - s * 0.14f, h * 0.19f))
        val slitPath = Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(slitRect, CornerRadius(s * 0.06f, s * 0.06f))) }
        drawPath(slitPath, Brush.linearGradient(listOf(Color(0xFFE0F2FE).copy(alpha = 0.82f), Color(0xFF38BDF8).copy(alpha = 0.58f)), slitRect.topLeft, slitRect.bottomRight))
        clipPath(slitPath) {
            if (stage < 2) {
                drawLine(Color.White.copy(alpha = 0.5f), Offset(slitRect.left + s * 0.03f, slitRect.top + s * 0.03f), Offset(slitRect.right - s * 0.03f, slitRect.bottom - s * 0.03f), s * 0.05f, StrokeCap.Round)
            } else {
                val c = slitRect.center
                drawLine(Color.White, c, slitRect.topLeft, 1.7f)
                drawLine(Color.White, c, slitRect.topRight, 1.7f)
                drawLine(Color.White, c, slitRect.bottomLeft, 1.7f)
            }
        }
        drawPath(slitPath, ink, style = Stroke(1.8f))

        listOf(
            Offset(l + s * 0.09f, t + s * 0.09f),
            Offset(l + w - s * 0.09f, t + s * 0.09f),
            Offset(l + s * 0.09f, t + h - s * 0.09f),
            Offset(l + w - s * 0.09f, t + h - s * 0.09f),
        ).forEach { drawCircle(Color(0xFFE2E8F0), s * 0.035f, it) }
        drawPath(plate, ink, style = Stroke(2.4f))
    }

    /** 10. CASCO DE CONSTRUCCIÓN — crushed yellow ridge, scuffs & cracked headlamp */
    private fun DrawScope.drawConstructionHelmet(s: Float, stage: Int, time: Float) {
        val r = s * 0.46f
        drawOval(Color(0xFFB45309), Offset(-r * 1.12f, s * 0.05f), Size(r * 2.24f, s * 0.24f))
        drawOval(ink, Offset(-r * 1.12f, s * 0.05f), Size(r * 2.24f, s * 0.24f), style = Stroke(2.2f))

        val dome = Path().apply {
            moveTo(-r * 0.96f, s * 0.10f)
            quadraticTo(-r * 0.94f, -r * 0.94f, if (stage >= 2) -r * 0.14f else 0f, if (stage >= 2) -r * 0.78f else -r * 0.94f)
            if (stage >= 2) {
                lineTo(r * 0.04f, -r * 0.62f) // Deep crushed cleft on top!
                lineTo(r * 0.24f, -r * 0.88f)
            }
            quadraticTo(r * 0.94f, -r * 0.94f, r * 0.96f, s * 0.10f)
            quadraticTo(0f, s * 0.24f, -r * 0.96f, s * 0.10f)
            close()
        }
        drawPath(dome, Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFCA8A04)), Offset(-r * 0.25f, -r * 0.45f), r * 1.4f))
        clipPath(dome) {
            drawRoundRect(Color(0xFFFDE047), Offset(-s * 0.09f, -r * 0.94f), Size(s * 0.18f, r * 0.88f), CornerRadius(s * 0.08f, s * 0.08f))
            drawRoundRect(ink, Offset(-s * 0.09f, -r * 0.94f), Size(s * 0.18f, r * 0.88f), CornerRadius(s * 0.08f, s * 0.08f), style = Stroke(1.8f))
            if (stage == 1) {
                drawLine(Color(0xFF78350F).copy(alpha = 0.65f), Offset(-r * 0.62f, -r * 0.22f), Offset(-r * 0.26f, -r * 0.36f), s * 0.045f, StrokeCap.Round)
            } else if (stage >= 2) {
                drawLine(Color(0xFF451A03), Offset(r * 0.04f, -r * 0.62f), Offset(r * 0.26f, -r * 0.24f), 2.3f, StrokeCap.Round)
                drawLine(Color(0xFF451A03), Offset(r * 0.04f, -r * 0.62f), Offset(-r * 0.38f, -r * 0.26f), 2.1f, StrokeCap.Round)
                drawOval(Color(0xFF78350F).copy(alpha = 0.38f), Offset(-r * 0.68f, -r * 0.42f), Size(r * 0.56f, r * 0.34f))
            }
        }
        drawPath(dome, ink, style = Stroke(2.2f))

        drawOval(Color(0xFFEAB308), Offset(-r * 1.05f, s * 0.02f), Size(r * 2.1f, s * 0.18f))
        drawOval(ink, Offset(-r * 1.05f, s * 0.02f), Size(r * 2.1f, s * 0.18f), style = Stroke(2f))

        val blink = 0.72f + abs(sin(time * 3f)) * 0.28f
        if (stage < 2) {
            drawCircle(Color(0xFFFEF9C3).copy(alpha = 0.35f * blink), s * 0.16f, Offset(0f, -r * 0.26f))
        }
        drawRoundRect(Color(0xFF334155), Offset(-s * 0.11f, -r * 0.38f), Size(s * 0.22f, s * 0.18f), CornerRadius(3f, 3f))
        drawCircle(if (stage >= 2) Color(0xFF475569) else Color(0xFFFEF9C3), s * 0.065f, Offset(0f, -r * 0.28f))
        if (stage >= 2) {
            drawLine(Color.Black, Offset(-s * 0.05f, -r * 0.33f), Offset(s * 0.05f, -r * 0.23f), 1.6f)
            drawLine(Color.Black, Offset(s * 0.05f, -r * 0.33f), Offset(-s * 0.05f, -r * 0.23f), 1.6f)
        }
        drawRoundRect(ink, Offset(-s * 0.11f, -r * 0.38f), Size(s * 0.22f, s * 0.18f), CornerRadius(3f, 3f), style = Stroke(1.6f))
    }
}
