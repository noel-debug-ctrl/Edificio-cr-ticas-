package com.example.game

import kotlin.math.cos
import kotlin.math.sin

/**
 * Pure deterministic snapshot of a hazard's active hitbox and animation state at a given levelTime.
 */
data class HazardSnapshot(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val isActiveDamage: Boolean,
    val warning: Boolean,
    val progress: Float,
    val angleRad: Float,
    val hitMessage: String,
    val isGroundedSlam: Boolean = false,
)

/**
 * Evaluates all hazard types:
 * - SPIKES: fixed classic floor spikes
 * - RETRACTABLE_SPIKES: cycle hidden -> warning peek -> extended -> retracting
 * - LASER (Censura): static (pulsing on/off with warning) or moving (up/down, left/right, circular)
 * - BAN_HAMMER: hanging gavel -> warning shake + floor shadow -> fast slam -> hold -> lift
 * - SAW (Algoritmo): spinning blade patrolling a horizontal or vertical rail
 */
object HazardSimulation {

    const val BAN_HAMMER_HEAD_HEIGHT = 46f

    private fun cyclePhase(time: Float, duration: Float, phaseOffset: Float): Float {
        if (duration <= 0.01f) return 0f
        val raw = (time + phaseOffset) % duration
        val wrapped = if (raw < 0f) raw + duration else raw
        return wrapped / duration
    }

    fun evaluate(h: Hazard, time: Float): HazardSnapshot = when (h.type) {
        HazardType.SPIKES -> HazardSnapshot(
            x = h.x,
            y = h.y,
            width = h.width,
            height = h.height,
            isActiveDamage = true,
            warning = false,
            progress = 1f,
            angleRad = 0f,
            hitMessage = "¡QUEMA EL HILO!",
        )

        HazardType.RETRACTABLE_SPIKES -> {
            val t = cyclePhase(time, h.cycleDuration, h.phaseOffset)
            val warning: Boolean
            val progress: Float
            val active: Boolean
            when {
                t < 0.38f -> {
                    warning = false
                    progress = 0f
                    active = false
                }
                t < 0.54f -> {
                    warning = true
                    progress = 0.24f
                    active = false
                }
                t < 0.84f -> {
                    warning = false
                    progress = ((t - 0.54f) / 0.07f).coerceIn(0f, 1f)
                    active = progress > 0.42f
                }
                else -> {
                    warning = false
                    progress = (1f - (t - 0.84f) / 0.16f).coerceIn(0f, 1f)
                    active = progress > 0.50f
                }
            }
            val effH = (h.height * progress).coerceAtLeast(1f)
            HazardSnapshot(
                x = h.x,
                y = h.y + h.height - effH,
                width = h.width,
                height = effH,
                isActiveDamage = active,
                warning = warning,
                progress = progress,
                angleRad = 0f,
                hitMessage = "¡PINCHOS!",
            )
        }

        HazardType.LASER -> {
            val w = time * h.moveSpeed + h.phaseOffset
            val lx: Float
            val ly: Float
            when (h.laserMotion) {
                LaserMotion.STATIC -> {
                    lx = h.x
                    ly = h.y
                }
                LaserMotion.HORIZONTAL -> {
                    lx = h.x + sin(w) * h.moveRange
                    ly = h.y
                }
                LaserMotion.VERTICAL -> {
                    lx = h.x
                    ly = h.y + sin(w) * h.moveRange
                }
                LaserMotion.CIRCULAR -> {
                    lx = h.x + cos(w) * h.moveRange
                    ly = h.y + sin(w) * h.moveRange
                }
            }

            // Static lasers cycle off -> warning -> on; moving lasers stay continuously lit for readability
            val active: Boolean
            val warning: Boolean
            val progress: Float
            if (h.laserMotion == LaserMotion.STATIC && h.cycleDuration > 0.1f) {
                val t = cyclePhase(time, h.cycleDuration, h.phaseOffset)
                when {
                    t < 0.52f -> {
                        active = true
                        warning = false
                        progress = 1f
                    }
                    t < 0.78f -> {
                        active = false
                        warning = false
                        progress = 0f
                    }
                    else -> {
                        active = false
                        warning = true
                        progress = 0.25f
                    }
                }
            } else {
                active = true
                warning = false
                progress = 1f
            }

            val pad = if (h.width > h.height) 2f else 1f
            HazardSnapshot(
                x = lx + pad,
                y = ly + pad,
                width = (h.width - pad * 2f).coerceAtLeast(4f),
                height = (h.height - pad * 2f).coerceAtLeast(4f),
                isActiveDamage = active,
                warning = warning,
                progress = progress,
                angleRad = w,
                hitMessage = "¡CENSURADO!",
            )
        }

        HazardType.BAN_HAMMER -> {
            val t = cyclePhase(time, h.cycleDuration, h.phaseOffset)
            val travel = (h.height - BAN_HAMMER_HEAD_HEIGHT).coerceAtLeast(24f)
            val dropRatio: Float
            val warning: Boolean
            val active: Boolean
            val groundedSlam: Boolean
            when {
                t < 0.36f -> {
                    dropRatio = 0f
                    warning = false
                    active = false
                    groundedSlam = false
                }
                t < 0.54f -> {
                    dropRatio = 0f
                    warning = true
                    active = false
                    groundedSlam = false
                }
                t < 0.62f -> {
                    val u = (t - 0.54f) / 0.08f
                    dropRatio = u * u
                    warning = false
                    active = dropRatio > 0.22f
                    groundedSlam = false
                }
                t < 0.77f -> {
                    dropRatio = 1f
                    warning = false
                    active = true
                    groundedSlam = true
                }
                else -> {
                    val u = (t - 0.77f) / 0.23f
                    dropRatio = (1f - u).coerceIn(0f, 1f)
                    warning = false
                    active = false
                    groundedSlam = false
                }
            }
            val headY = h.y + travel * dropRatio
            HazardSnapshot(
                x = h.x + 4f,
                y = headY,
                width = (h.width - 8f).coerceAtLeast(16f),
                height = BAN_HAMMER_HEAD_HEIGHT,
                isActiveDamage = active,
                warning = warning,
                progress = dropRatio,
                angleRad = 0f,
                hitMessage = "¡BANEADO!",
                isGroundedSlam = groundedSlam,
            )
        }

        HazardType.SAW -> {
            val w = time * h.moveSpeed + h.phaseOffset
            val offset = sin(w) * h.moveRange
            val sx = if (!h.verticalAxis) h.x + offset else h.x
            val sy = if (h.verticalAxis) h.y + offset else h.y
            // Slightly inset hitbox so grazing empty corners of the spinning disc feels fair
            val insetX = h.width * 0.14f
            val insetY = h.height * 0.14f
            HazardSnapshot(
                x = sx + insetX,
                y = sy + insetY,
                width = (h.width - insetX * 2f).coerceAtLeast(12f),
                height = (h.height - insetY * 2f).coerceAtLeast(12f),
                isActiveDamage = true,
                warning = false,
                progress = 1f,
                angleRad = time * 8.5f + h.phaseOffset,
                hitMessage = "¡CORTADO!",
            )
        }
    }

    /**
     * Returns true on the single frame when a Ban Hammer slams down onto the ground.
     */
    fun didBanHammerJustSlam(h: Hazard, prevTime: Float, curTime: Float): Boolean {
        if (h.type != HazardType.BAN_HAMMER) return false
        val prevT = cyclePhase(prevTime, h.cycleDuration, h.phaseOffset)
        val curT = cyclePhase(curTime, h.cycleDuration, h.phaseOffset)
        return prevT < 0.62f && curT >= 0.62f
    }
}
