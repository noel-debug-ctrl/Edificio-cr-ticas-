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
import kotlin.math.sin

object WorldPropsRenderer {

    private val ink = Color(0xFF090D12)

    private val barrelLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF090D12.toInt()
        textAlign = Paint.Align.CENTER
        textSize = 10.5f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }

    fun drawProp(scope: DrawScope, prop: LevelProp, time: Float) {
        when (prop.type) {
            PropType.EXPLOSIVE_BARREL -> scope.drawExplosiveBarrel(prop, time)
            PropType.CRATE -> scope.drawCrate(prop)
        }
    }

    private fun DrawScope.drawExplosiveBarrel(prop: LevelProp, time: Float) {
        val x = prop.x
        val y = prop.y
        val w = prop.width
        val h = prop.height
        val lowHpBlink = prop.damageStage >= 2 && sin(time * 24f) > 0f
        val bodyColor = when {
            prop.hitFlashTimer > 0f -> Color(0xFFFFFFFF)
            lowHpBlink -> Color(0xFFF97316)
            else -> Color(0xFFDC2626)
        }

        // Ground shadow
        drawOval(
            color = ink.copy(alpha = 0.28f),
            topLeft = Offset(x + 2f, y + h - 4f),
            size = Size(w - 4f, 8f),
        )

        // Barrel drum body
        drawRoundRect(
            color = bodyColor,
            topLeft = Offset(x, y),
            size = Size(w, h),
            cornerRadius = CornerRadius(7f, 7f),
        )
        // Left cylindrical highlight
        if (prop.hitFlashTimer <= 0f) {
            drawRoundRect(
                color = Color(0xFFEF4444),
                topLeft = Offset(x + 4f, y + 4f),
                size = Size(w * 0.28f, h - 8f),
                cornerRadius = CornerRadius(4f, 4f),
            )
        }
        // Top, middle, and bottom metal hoops
        drawRect(Color(0xFF1E293B), Offset(x, y + 5f), Size(w, 5f))
        drawRect(Color(0xFFFACC15), Offset(x, y + h * 0.34f), Size(w, h * 0.32f))
        drawRect(Color(0xFF1E293B), Offset(x, y + h - 10f), Size(w, 5f))

        // Label stamp
        barrelLabelPaint.color = if (lowHpBlink) 0xFFDC2626.toInt() else 0xFF090D12.toInt()
        drawContext.canvas.nativeCanvas.drawText("BOOM", x + w / 2f, y + h * 0.56f, barrelLabelPaint)

        // Top lid rim
        drawOval(Color(0xFF475569), Offset(x + 2f, y - 3f), Size(w - 4f, 7f))
        drawOval(ink, Offset(x + 2f, y - 3f), Size(w - 4f, 7f), style = Stroke(1.8f))

        // Damage cracks
        if (prop.damageStage >= 1) {
            drawLine(ink, Offset(x + w * 0.22f, y + 10f), Offset(x + w * 0.42f, y + 22f), strokeWidth = 2f)
            drawLine(ink, Offset(x + w * 0.42f, y + 22f), Offset(x + w * 0.30f, y + 32f), strokeWidth = 1.8f)
        }
        if (prop.damageStage >= 2) {
            drawLine(Color(0xFFFDE047), Offset(x + w * 0.72f, y + 12f), Offset(x + w * 0.55f, y + 26f), strokeWidth = 2.4f)
            drawLine(ink, Offset(x + w * 0.76f, y + 14f), Offset(x + w * 0.62f, y + 36f), strokeWidth = 2.2f)
        }

        drawRoundRect(ink, Offset(x, y), Size(w, h), CornerRadius(7f, 7f), style = Stroke(2.4f))
    }

    private fun DrawScope.drawCrate(prop: LevelProp) {
        val x = prop.x
        val y = prop.y
        val w = prop.width
        val h = prop.height
        val baseColor = when {
            prop.hitFlashTimer > 0f -> Color(0xFFFFFFFF)
            prop.damageStage >= 2 -> Color(0xFF92400E)
            else -> Color(0xFFB45309)
        }

        // Ground shadow
        drawOval(
            color = ink.copy(alpha = 0.26f),
            topLeft = Offset(x + 2f, y + h - 4f),
            size = Size(w - 4f, 8f),
        )

        // Outer wooden box
        drawRoundRect(baseColor, Offset(x, y), Size(w, h), CornerRadius(4f, 4f))

        // Inner recessed plank panel
        val inset = 6f
        val innerColor = if (prop.hitFlashTimer > 0f) Color(0xFFFFFFFF) else Color(0xFFD97706)
        drawRect(innerColor, Offset(x + inset, y + inset), Size(w - inset * 2f, h - inset * 2f))

        // Horizontal plank seams
        drawLine(Color(0xFF78350F), Offset(x + inset, y + h * 0.36f), Offset(x + w - inset, y + h * 0.36f), strokeWidth = 1.6f)
        drawLine(Color(0xFF78350F), Offset(x + inset, y + h * 0.64f), Offset(x + w - inset, y + h * 0.64f), strokeWidth = 1.6f)

        // Diagonal wooden brace
        drawLine(
            color = Color(0xFF92400E),
            start = Offset(x + inset + 1f, y + inset + 1f),
            end = Offset(x + w - inset - 1f, y + h - inset - 1f),
            strokeWidth = 5f,
        )
        drawLine(
            color = ink,
            start = Offset(x + inset + 1f, y + inset + 1f),
            end = Offset(x + w - inset - 1f, y + h - inset - 1f),
            strokeWidth = 1.5f,
        )

        // Corner nail dots
        val nailColor = Color(0xFFCBD5E1)
        drawCircle(nailColor, 1.8f, Offset(x + 4f, y + 4f))
        drawCircle(nailColor, 1.8f, Offset(x + w - 4f, y + 4f))
        drawCircle(nailColor, 1.8f, Offset(x + 4f, y + h - 4f))
        drawCircle(nailColor, 1.8f, Offset(x + w - 4f, y + h - 4f))

        // Damage cracks
        if (prop.damageStage >= 1) {
            drawLine(ink, Offset(x + w * 0.68f, y + 5f), Offset(x + w * 0.52f, y + h * 0.44f), strokeWidth = 2.2f)
        }
        if (prop.damageStage >= 2) {
            drawLine(ink, Offset(x + w * 0.52f, y + h * 0.44f), Offset(x + w * 0.78f, y + h * 0.76f), strokeWidth = 2.4f)
            drawLine(ink, Offset(x + 8f, y + h * 0.72f), Offset(x + w * 0.42f, y + h * 0.56f), strokeWidth = 2.2f)
        }

        // Outer frame border
        drawRect(ink, Offset(x + inset, y + inset), Size(w - inset * 2f, h - inset * 2f), style = Stroke(1.6f))
        drawRoundRect(ink, Offset(x, y), Size(w, h), CornerRadius(4f, 4f), style = Stroke(2.4f))
    }

    fun drawHeartPickup(scope: DrawScope, heart: HeartPickup, time: Float) {
        // Blink warning during final 1.3s before falling off the map
        if (heart.onGround && !heart.fallingOff && heart.restTimer < 1.3f && sin(time * 26f) < -0.15f) {
            return
        }

        val cx = heart.x
        val cy = heart.y + (if (heart.onGround) sin(time * 6f + heart.id) * 3.5f else 0f)
        val scale = if (heart.onGround) 1f + sin(time * 7f + heart.id) * 0.08f else 1f
        val s = (heart.size * 0.5f) * scale

        scope.apply {
            // Soft rosy glow halo
            drawCircle(
                color = Color(0xFFFB7185).copy(alpha = 0.28f),
                radius = s * 1.45f,
                center = Offset(cx, cy),
            )

            // Crisp comic heart silhouette
            val path = Path().apply {
                moveTo(cx, cy + s * 0.92f)
                cubicTo(cx - s * 1.35f, cy + s * 0.12f, cx - s * 1.25f, cy - s * 0.95f, cx, cy - s * 0.30f)
                cubicTo(cx + s * 1.25f, cy - s * 0.95f, cx + s * 1.35f, cy + s * 0.12f, cx, cy + s * 0.92f)
                close()
            }
            drawPath(path, color = Color(0xFFF43F5E))
            drawPath(path, color = ink, style = Stroke(2.2f))

            // Specular highlight bubble
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = s * 0.22f,
                center = Offset(cx - s * 0.38f, cy - s * 0.24f),
            )
        }
    }
}
