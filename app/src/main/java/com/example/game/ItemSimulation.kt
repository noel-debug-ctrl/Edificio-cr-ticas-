package com.example.game

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Modular runtime helpers for the Objetos system:
 * - Independent flight AI per special object (Globos, Dron, Hélice, Jetpack)
 * - Supply box opening & item throwing arc delivery
 * - Dropped detached 33%-damaged debris physics (bounce -> rest -> fall off map)
 * - Independent damage routing between Protection, Flight Object, and Base Enemy HP
 */
object ItemSimulation {

    private const val MAX_DROPPED_ITEMS = 14

    fun equipItem(enemy: EnemyState, type: EnemyItemType) {
        if (type == EnemyItemType.CAJA_PROTECCIONES) {
            enemy.carriesSupplyBox = true
            enemy.boxThrowTimer = 3.2f + Random.nextFloat() * 1.4f
            return
        }
        when (type.slot) {
            ItemSlot.PROTECTION -> {
                if (enemy.protection == null) {
                    enemy.protection = EquippedItem.createFor(enemy.maxHp, type)
                }
            }
            ItemSlot.FLIGHT -> {
                if (enemy.flightItem == null) {
                    enemy.flightItem = EquippedItem.createFor(enemy.maxHp, type)
                    enemy.lostFlightFall = false
                    enemy.flyTargetY = (enemy.y - 120f).coerceIn(135f, 290f)
                    enemy.baseY = enemy.flyTargetY
                    enemy.onGround = false
                }
            }
            ItemSlot.SUPPORT -> Unit
        }
    }

    /**
     * Moves any grounded enemy carrying a flight object (Globos, Dron, Hélice, Jetpack).
     * Each flight object has its own distinct speed, altitude, and bob rhythm.
     */
    fun updateFlightMotion(
        e: EnemyState,
        dt: Float,
        playerCx: Float,
        playerCy: Float,
        worldWidth: Float,
        isInfinite: Boolean,
        spawnSmoke: (Float, Float, Long, Int) -> Unit,
    ) {
        val flight = e.flightItem ?: return
        val ecx = e.x + e.width / 2f
        val distX = playerCx - ecx
        val absDistX = abs(distX)
        val canAggro = absDistX < 920f || isInfinite
        val dir = if (distX >= 0f) 1f else -1f

        when (flight.type) {
            EnemyItemType.GLOBOS -> {
                // Buoyant gentle floating & horizontal drift
                val spd = if (e.attackStyle == EnemyAttackStyle.MELEE) 92f else 62f
                e.vx = if (canAggro && absDistX > 65f) dir * spd else sin(e.animTime * 0.9f) * 38f
                e.x = (e.x + e.vx * dt).coerceIn(28f, worldWidth - e.width - 28f)
                val targetY = (playerCy - 140f).coerceIn(120f, 265f)
                e.flyTargetY += (targetY - e.flyTargetY) * (dt * 1.1f).coerceAtMost(1f)
                e.y = e.flyTargetY + sin(e.animTime * 2.1f + e.id) * 24f
            }
            EnemyItemType.DRON -> {
                // Steady motorized glide maintaining tactical height
                val desiredDist = if (e.attackStyle == EnemyAttackStyle.MELEE) 75f else 235f
                val spd = if (e.attackStyle == EnemyAttackStyle.MELEE) 142f else 112f
                e.vx = if (canAggro) {
                    when {
                        absDistX > desiredDist + 18f -> dir * spd
                        e.attackStyle == EnemyAttackStyle.RANGED && absDistX < desiredDist - 40f -> -dir * spd * 0.65f
                        else -> 0f
                    }
                } else {
                    if (e.x <= e.patrolMinX + 4f) 80f else if (e.x >= e.patrolMaxX - 4f) -80f else if (abs(e.vx) < 10f) 80f else e.vx
                }
                e.x = (e.x + e.vx * dt).coerceIn(24f, worldWidth - e.width - 24f)
                val targetY = (playerCy - 110f).coerceIn(135f, 305f)
                e.flyTargetY += (targetY - e.flyTargetY) * (dt * 2.5f).coerceAtMost(1f)
                e.y = e.flyTargetY + sin(e.animTime * 5.2f + e.id) * 9f
            }
            EnemyItemType.HELICE -> {
                // Rhythmic vertical suspension hover
                val spd = if (e.attackStyle == EnemyAttackStyle.MELEE) 118f else 78f
                e.vx = if (canAggro && absDistX > 70f) dir * spd else sin(e.animTime * 1.4f) * 52f
                e.x = (e.x + e.vx * dt).coerceIn(24f, worldWidth - e.width - 24f)
                val targetY = (playerCy - 95f).coerceIn(145f, 325f)
                e.flyTargetY += (targetY - e.flyTargetY) * (dt * 1.8f).coerceAtMost(1f)
                e.y = e.flyTargetY + sin(e.animTime * 3.6f + e.id) * 28f
            }
            EnemyItemType.JETPACK -> {
                // Fast aggressive thruster swoops with exhaust smoke trail!
                val spd = if (e.attackStyle == EnemyAttackStyle.MELEE) 205f else 155f
                e.vx = if (canAggro) {
                    if (absDistX > 65f) dir * spd else dir * 48f
                } else {
                    sin(e.animTime * 2.0f) * 120f
                }
                e.x = (e.x + e.vx * dt).coerceIn(24f, worldWidth - e.width - 24f)
                val targetY = (playerCy - (if (e.attackStyle == EnemyAttackStyle.MELEE) 58f else 108f)).coerceIn(125f, 360f)
                e.flyTargetY += (targetY - e.flyTargetY) * (dt * 3.2f).coerceAtMost(1f)
                e.y = e.flyTargetY + sin(e.animTime * 6.2f + e.id) * 16f
                if (Random.nextFloat() < 0.35f) {
                    val backX = if (e.facingRight) e.x + 4f else e.x + e.width - 4f
                    spawnSmoke(backX, e.y + e.height * 0.78f, if (Random.nextBoolean()) 0xFFFB923C else 0xFFCBD5E1, 1)
                }
            }
            else -> Unit
        }
        e.onGround = false
    }

    /**
     * Updates a dropped detached item (always rendered in its 33% heavily damaged state):
     * falls, bounces onto platforms, rests briefly on the ground, then tumbles off the map.
     */
    fun updateDroppedItems(
        droppedItems: MutableList<DroppedItemPiece>,
        platforms: List<Platform>,
        worldHeight: Float,
        dt: Float,
    ) {
        val it = droppedItems.iterator()
        val grav = 1060f
        while (it.hasNext()) {
            val d = it.next()
            d.life -= dt
            val prevBottom = d.y + d.size * 0.4f

            if (!d.onGround || d.fallingOff) {
                d.vy = (d.vy + grav * dt).coerceAtMost(860f)
                d.x += d.vx * dt
                d.y += d.vy * dt
                d.rotationDeg += d.angularVel * dt
            } else {
                d.groundRestTimer -= dt
                if (d.groundRestTimer <= 0f) {
                    d.fallingOff = true
                    d.onGround = false
                    d.vy = -120f
                    d.angularVel = (if (Random.nextBoolean()) 1f else -1f) * 180f
                }
            }

            if (!d.fallingOff && !d.onGround && d.vy > 0f) {
                for (plat in platforms) {
                    val overlapX = d.x + d.size * 0.25f > plat.x && d.x - d.size * 0.25f < plat.x + plat.width
                    if (overlapX && prevBottom <= plat.y + 18f && d.y + d.size * 0.4f >= plat.y) {
                        d.y = plat.y - d.size * 0.4f
                        if (d.bouncesLeft > 0 && abs(d.vy) > 150f) {
                            d.vy = -d.vy * 0.36f
                            d.vx *= 0.62f
                            d.angularVel *= -0.68f
                            d.bouncesLeft--
                        } else {
                            d.vy = 0f
                            d.vx = 0f
                            d.angularVel = 0f
                            d.onGround = true
                        }
                        break
                    }
                }
            }

            if (d.life <= 0f || d.y > worldHeight + 140f) {
                it.remove()
            }
        }
    }

    fun addDroppedItem(
        droppedItems: MutableList<DroppedItemPiece>,
        type: EnemyItemType,
        cx: Float,
        cy: Float,
        size: Float,
        facingRight: Boolean,
        impactVx: Float,
    ) {
        if (droppedItems.size >= MAX_DROPPED_ITEMS) {
            droppedItems.firstOrNull { !it.fallingOff }?.let {
                it.fallingOff = true
                it.onGround = false
                it.life = it.life.coerceAtMost(0.8f)
            }
        }
        val dir = if (impactVx >= 0f) 1f else -1f
        droppedItems += DroppedItemPiece(
            itemType = type,
            x = cx,
            y = cy,
            vx = dir * (70f + Random.nextFloat() * 65f),
            vy = -210f - Random.nextFloat() * 110f,
            size = size.coerceIn(38f, 62f),
            rotationDeg = (Random.nextFloat() - 0.5f) * 26f,
            angularVel = dir * (190f + Random.nextFloat() * 210f),
            facingRight = facingRight,
        )
    }

    /**
     * Picks the best eligible ally and compatible item for a Caja de protecciones carrier (or boss).
     */
    fun pickDelivery(
        source: EnemyState,
        allEnemies: List<EnemyState>,
        chapterOrdinal: Int,
        infiniteWave: Int,
        isInfinite: Boolean,
    ): Pair<EnemyState, EnemyItemType>? {
        val candidates = allEnemies.filter { ally ->
            ally.id != source.id &&
                !ally.carriesSupplyBox &&
                ally.kind != EnemyKind.BOSS_REY &&
                ally.kind != EnemyKind.MINI_BOSS &&
                (ally.protection == null || ally.flightItem == null)
        }
        if (candidates.isEmpty()) return null
        // Prefer nearest eligible ally
        val target = candidates.minByOrNull { abs(it.x - source.x) } ?: return null
        val wantFlight = when {
            target.flightItem != null -> false
            target.protection != null -> true
            else -> Random.nextFloat() < 0.36f
        }
        val chosen = if (wantFlight) {
            if (isInfinite) ItemCatalog.pickItemForInfiniteWave(infiniteWave, ItemSlot.FLIGHT)
            else ItemCatalog.pickFlightForChapter(chapterOrdinal)
        } else {
            if (isInfinite) ItemCatalog.pickItemForInfiniteWave(infiniteWave, ItemSlot.PROTECTION)
            else ItemCatalog.pickProtectionForChapter(chapterOrdinal)
        }
        return if (ItemCatalog.canReceiveItem(target, chosen)) target to chosen else null
    }

    fun updateThrownItems(
        thrownItems: MutableList<ThrownItemProjectile>,
        enemies: List<EnemyState>,
        dt: Float,
        onEquip: (EnemyState, EnemyItemType) -> Unit,
        onSplash: (Float, Float, Long, Int) -> Unit,
    ) {
        val it = thrownItems.iterator()
        while (it.hasNext()) {
            val ti = it.next()
            ti.elapsed += dt
            val t = (ti.elapsed / ti.duration).coerceIn(0f, 1f)
            val target = enemies.firstOrNull { it.id == ti.targetEnemyId }
            val endX = if (target != null) target.x + target.width / 2f else ti.targetFallbackX
            val endY = if (target != null) target.y + target.height * 0.35f else ti.targetFallbackY
            val arcLift = sin(t * PI.toFloat()) * 115f
            ti.x = ti.startX + (endX - ti.startX) * t
            ti.y = ti.startY + (endY - ti.startY) * t - arcLift
            ti.rotationDeg += dt * 340f

            if (t >= 1f) {
                if (target != null && ItemCatalog.canReceiveItem(target, ti.itemType)) {
                    onEquip(target, ti.itemType)
                } else {
                    onSplash(endX, endY, ti.itemType.accentHex, 8)
                }
                it.remove()
            }
        }
    }
}
