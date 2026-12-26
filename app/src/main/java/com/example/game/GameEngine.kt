package com.example.game

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class GameEngine(private val soundFx: SoundFx) {

    var screenState: GameScreenState = GameScreenState.TITLE
    var gameMode: GameMode = GameMode.STORY
    var currentLevelIndex: Int = 0
    var infiniteWave: Int = 1
    var level: LevelDefinition = LevelCatalog.levels[0]

    val player = PlayerState()
    val enemies = mutableListOf<EnemyState>()
    val projectiles = mutableListOf<ProjectileState>()
    val particles = mutableListOf<ParticleState>()
    val floatingTexts = mutableListOf<FloatingTextState>()
    var tanks = mutableListOf<WaterTank>()

    var cameraX: Float = 0f
    var shakeTimer: Float = 0f
    var shakeStrength: Float = 0f
    var hitStopTimer: Float = 0f
    var levelTime: Float = 0f
    var titleDemoTimer: Float = 0.8f
    var dryLockTimer: Float = 0f
    var levelClearDelay: Float = 0f
    var pendingVictory: Boolean = false
    var waveTransitionTimer: Float = 0f

    var score: Int = 0
    var totalEnemiesInLevel: Int = 0
    var shotsFired: Int = 0
    var shotsHit: Int = 0
    var waterUsed: Int = 0
    var starsEarned: Int = 0
    var reviveUsedInRun: Boolean = false
    var failureReason: String = ""

    private var nextId = 1
    private var prevJumpPressed = false
    private var prevReloadPressed = false
    private var avatarCursor = 0

    // Constants calibrated for snappy landscape platforming
    private val moveSpeed = 285f
    private val groundAccel = 2000f
    private val airAccel = 1400f
    private val gravity = 1480f
    private val jumpVelocity = -645f
    private val coyoteMax = 0.12f
    private val jumpBufferMax = 0.12f
    private val maxFallSpeed = 820f

    private fun nextAvatarIndex(): Int {
        val idx = avatarCursor % 15
        avatarCursor++
        return idx
    }

    fun loadLevel(index: Int, resetScore: Boolean = false) {
        gameMode = GameMode.STORY
        currentLevelIndex = index.coerceIn(0, LevelCatalog.levels.lastIndex)
        level = LevelCatalog.levels[currentLevelIndex]
        if (resetScore) score = 0
        reviveUsedInRun = false
        infiniteWave = 1
        avatarCursor = Random.nextInt(15)

        resetPlayerForLevel()
        tanks = level.tanks.map { it.copy(remaining = it.amount, respawnTimer = 0f) }.toMutableList()
        enemies.clear()
        projectiles.clear()
        particles.clear()
        floatingTexts.clear()

        level.spawns.forEachIndexed { idx, sp ->
            val style = when {
                sp.kind == EnemyKind.BOSS_REY -> EnemyAttackStyle.RANGED
                idx % 2 == 0 -> EnemyAttackStyle.MELEE
                else -> EnemyAttackStyle.RANGED
            }
            enemies += createEnemy(sp.kind, style, sp.x, sp.y, sp.patrolMinX, sp.patrolMaxX)
        }

        totalEnemiesInLevel = enemies.size
        cameraX = 0f
        resetTimers()
        screenState = GameScreenState.PLAYING
    }

    fun startInfiniteMode() {
        gameMode = GameMode.INFINITE
        infiniteWave = 1
        score = 0
        reviveUsedInRun = false
        avatarCursor = Random.nextInt(15)

        level = LevelDefinition(
            index = 0,
            title = "Modo Infinito",
            subtitle = "Oleadas interminables de comentarios y stickers",
            worldWidth = 1280f,
            theme = LevelTheme.COMMENTS,
            playerStartX = 590f,
            playerStartY = 390f,
            startingWater = 100,
            platforms = listOf(
                Platform(0f, 470f, 1280f, 70f),
                Platform(110f, 365f, 210f, 22f, isOneWay = true),
                Platform(960f, 365f, 210f, 22f, isOneWay = true),
                Platform(500f, 290f, 280f, 22f, isOneWay = true),
            ),
            hazards = emptyList(),
            tanks = listOf(
                WaterTank(id = 1, x = 190f, y = 311f, amount = 65, respawnable = true),
                WaterTank(id = 2, x = 1045f, y = 311f, amount = 65, respawnable = true),
                WaterTank(id = 3, x = 618f, y = 236f, amount = 60, respawnable = true),
            ),
            spawns = emptyList(),
            isBossLevel = false,
        )

        resetPlayerForLevel()
        tanks = level.tanks.map { it.copy(remaining = it.amount, respawnTimer = 0f) }.toMutableList()
        enemies.clear()
        projectiles.clear()
        particles.clear()
        floatingTexts.clear()
        cameraX = 0f
        resetTimers()
        spawnInfiniteWave(1)
        screenState = GameScreenState.PLAYING
    }

    private fun spawnInfiniteWave(wave: Int) {
        infiniteWave = wave
        // Rotate visual theme every 2 waves for fresh atmosphere!
        val themes = LevelTheme.entries
        level = level.copy(
            theme = themes[(wave - 1) % themes.size],
            isBossLevel = wave % 5 == 0,
        )

        val enemyCount = (3 + wave * 2).coerceAtMost(16)
        enemies.clear()

        val allKinds = listOf(
            EnemyKind.TROLL,
            EnemyKind.BOT,
            EnemyKind.PROVOCADOR,
            EnemyKind.HATER_GEOPOLITICO,
            EnemyKind.EXTREMISTA,
        )

        repeat(enemyCount) { i ->
            val kind = allKinds[(wave + i) % allKinds.size]
            val style = if (i % 2 == 0) EnemyAttackStyle.MELEE else EnemyAttackStyle.RANGED
            val spawnLeft = (i % 2 == 0)
            val sx = if (spawnLeft) 60f + Random.nextFloat() * 320f else 880f + Random.nextFloat() * 330f
            val isElevated = i % 3 == 2
            val sy = when {
                kind == EnemyKind.BOT -> 220f + Random.nextFloat() * 140f
                isElevated -> 230f
                else -> 470f - kind.height
            }
            val e = createEnemy(
                kind = kind,
                style = style,
                x = sx,
                y = sy,
                patrolMinX = 20f,
                patrolMaxX = level.worldWidth - kind.width - 20f,
            )
            // Gentle HP scaling on later waves
            val bonusHp = (wave - 1) / 3
            e.hp += bonusHp
            enemies += e
        }

        // Every 5th wave includes a Boss!
        if (wave % 5 == 0) {
            enemies += createEnemy(
                kind = EnemyKind.BOSS_REY,
                style = EnemyAttackStyle.RANGED,
                x = 920f,
                y = 470f - EnemyKind.BOSS_REY.height,
                patrolMinX = 120f,
                patrolMaxX = 1040f,
            )
        }

        totalEnemiesInLevel = enemies.size
        // Refill tanks subtly when a new wave starts
        for (i in tanks.indices) {
            tanks[i] = tanks[i].copy(remaining = tanks[i].amount, respawnTimer = 0f)
        }
        spawnFloatingText(player.x, player.y - 46f, "OLEADA $wave!", 0xFFFACC15, isLarge = true)
    }

    private fun createEnemy(
        kind: EnemyKind,
        style: EnemyAttackStyle,
        x: Float,
        y: Float,
        patrolMinX: Float,
        patrolMaxX: Float,
    ): EnemyState = EnemyState(
        id = nextId++,
        kind = kind,
        attackStyle = style,
        avatarIndex = nextAvatarIndex(),
        x = x,
        y = y,
        width = kind.width,
        height = kind.height,
        patrolMinX = patrolMinX,
        patrolMaxX = patrolMaxX,
        hp = kind.maxHp,
        maxHp = kind.maxHp,
        fireTimer = if (style == EnemyAttackStyle.MELEE) 0.9f + Random.nextFloat() * 0.6f else 1.1f + Random.nextFloat() * 1.2f,
        baseY = y,
    )

    private fun resetPlayerForLevel() {
        player.apply {
            x = level.playerStartX
            y = level.playerStartY
            vx = 0f
            vy = 0f
            onGround = false
            facingRight = true
            aimAngleRad = 0f
            hp = maxHp
            water = level.startingWater
            maxWater = level.maxWater
            selectedAmmo = AmmoType.OBVIO
            fireCooldown = 0f
            invulnTimer = 0.6f
            coyoteTimer = 0f
            jumpBufferTimer = 0f
            squashX = 1f
            squashY = 1f
            recoil = 0f
            dryFlashTimer = 0f
            reloadFlashTimer = 0f
        }
    }

    private fun resetTimers() {
        shakeTimer = 0f
        hitStopTimer = 0f
        levelTime = 0f
        dryLockTimer = 0f
        levelClearDelay = 0f
        pendingVictory = false
        waveTransitionTimer = 0f
        shotsFired = 0
        shotsHit = 0
        waterUsed = 0
        starsEarned = 0
        failureReason = ""
        prevJumpPressed = false
        prevReloadPressed = false
    }

    fun revivePlayer() {
        if (reviveUsedInRun) return
        reviveUsedInRun = true
        player.hp = player.maxHp
        player.water = maxOf(player.water, 70)
        player.invulnTimer = 2.6f
        player.reloadFlashTimer = 1.0f
        dryLockTimer = 0f
        failureReason = ""
        // Push nearby enemy projectiles away cleanly
        projectiles.removeAll { !it.fromPlayer }
        // Push nearby enemies back gently
        val pcx = player.x + player.width / 2f
        for (e in enemies) {
            if (e.kind == EnemyKind.BOSS_REY) continue
            val ecx = e.x + e.width / 2f
            if (abs(ecx - pcx) < 160f) {
                val pushDir = if (ecx >= pcx) 1f else -1f
                e.x = (e.x + pushDir * 120f).coerceIn(e.patrolMinX, e.patrolMaxX)
                e.stunTimer = 1.1f
            }
        }
        spawnSplash(player.x + player.width / 2f, player.y + player.height / 2f, 0xFF38BDF8, 22)
        spawnFloatingText(player.x, player.y - 24f, "¡REVIVIDO!", 0xFF22C55E, isLarge = true)
        soundFx.playRevive()
        screenState = GameScreenState.PLAYING
    }

    fun selectAmmo(ammo: AmmoType) {
        player.selectedAmmo = ammo
    }

    fun step(rawDt: Float, input: GameInputState, viewportWidthWorld: Float) {
        val dt = rawDt.coerceIn(0f, 0.05f)
        levelTime += dt

        if (screenState == GameScreenState.TITLE || screenState == GameScreenState.SETTINGS) {
            stepTitleDemo(dt)
            return
        }

        if (screenState != GameScreenState.PLAYING) {
            updateParticlesAndTexts(dt)
            return
        }

        if (shakeTimer > 0f) shakeTimer = (shakeTimer - dt).coerceAtLeast(0f)

        if (hitStopTimer > 0f) {
            hitStopTimer -= dt
            updateParticlesAndTexts(dt * 0.35f)
            return
        }

        if (levelClearDelay > 0f) {
            levelClearDelay -= dt
            updateParticlesAndTexts(dt)
            if (levelClearDelay <= 0f) finalizeLevelWin()
            return
        }

        if (waveTransitionTimer > 0f) {
            waveTransitionTimer -= dt
            updatePlayer(dt, input)
            updateTanks(dt, input)
            updateParticlesAndTexts(dt)
            updateCamera(viewportWidthWorld, dt)
            if (waveTransitionTimer <= 0f) {
                spawnInfiniteWave(infiniteWave + 1)
            }
            return
        }

        updatePlayer(dt, input)
        updateTanks(dt, input)
        updateEnemies(dt)
        updateProjectiles(dt)
        updateParticlesAndTexts(dt)
        updateCamera(viewportWidthWorld, dt)
        checkWinOrDryLoss(dt)
    }

    private fun stepTitleDemo(dt: Float) {
        player.walkAnimTime += dt
        titleDemoTimer -= dt
        if (titleDemoTimer <= 0f) {
            titleDemoTimer = 1.6f
            val demoAmmo = AmmoType.entries[Random.nextInt(AmmoType.entries.size)]
            val phrase = demoAmmo.phrases.random()
            projectiles += ProjectileState(
                id = nextId++,
                fromPlayer = true,
                x = 180f,
                y = 260f + Random.nextFloat() * 110f,
                vx = 280f + Random.nextFloat() * 100f,
                vy = (Random.nextFloat() - 0.5f) * 35f,
                text = phrase,
                damage = 1,
                colorHex = demoAmmo.bubbleColorHex,
                textColorHex = demoAmmo.textColorHex,
                life = 3.2f,
            )
            spawnSplash(180f, 300f, demoAmmo.bubbleColorHex, 5)
        }
        val it = projectiles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.life -= dt
            if (p.life <= 0f) it.remove()
        }
        updateParticlesAndTexts(dt)
    }

    private fun updatePlayer(dt: Float, input: GameInputState) {
        val jumpJustPressed = input.jumpPressed && !prevJumpPressed
        prevJumpPressed = input.jumpPressed

        if (player.fireCooldown > 0f) player.fireCooldown -= dt
        if (player.invulnTimer > 0f) player.invulnTimer -= dt
        if (player.dryFlashTimer > 0f) player.dryFlashTimer -= dt
        if (player.reloadFlashTimer > 0f) player.reloadFlashTimer -= dt
        if (player.recoil > 0f) player.recoil = (player.recoil - dt * 5f).coerceAtLeast(0f)
        player.squashX += (1f - player.squashX) * (dt * 12f).coerceAtMost(1f)
        player.squashY += (1f - player.squashY) * (dt * 12f).coerceAtMost(1f)

        val moveDir = (if (input.moveRight) 1f else 0f) - (if (input.moveLeft) 1f else 0f)
        val targetVx = moveDir * moveSpeed
        val accel = if (player.onGround) groundAccel else airAccel
        if (player.vx < targetVx) player.vx = (player.vx + accel * dt).coerceAtMost(targetVx)
        else if (player.vx > targetVx) player.vx = (player.vx - accel * dt).coerceAtLeast(targetVx)

        if (moveDir > 0f) player.facingRight = true
        else if (moveDir < 0f) player.facingRight = false

        if (abs(player.vx) > 20f && player.onGround) {
            player.walkAnimTime += dt * (abs(player.vx) / 140f)
        }

        if (input.isCustomAiming && hypot(input.aimDirX, input.aimDirY) > 0.2f) {
            player.aimAngleRad = atan2(input.aimDirY, input.aimDirX)
            if (input.aimDirX > 0.15f) player.facingRight = true
            else if (input.aimDirX < -0.15f) player.facingRight = false
        } else {
            player.aimAngleRad = if (player.facingRight) 0f else PI.toFloat()
        }

        if (player.onGround) player.coyoteTimer = coyoteMax else player.coyoteTimer = (player.coyoteTimer - dt).coerceAtLeast(0f)
        if (jumpJustPressed) player.jumpBufferTimer = jumpBufferMax else player.jumpBufferTimer = (player.jumpBufferTimer - dt).coerceAtLeast(0f)

        if (player.jumpBufferTimer > 0f && player.coyoteTimer > 0f) {
            player.vy = jumpVelocity
            player.onGround = false
            player.coyoteTimer = 0f
            player.jumpBufferTimer = 0f
            player.squashX = 0.84f
            player.squashY = 1.18f
            soundFx.playJump()
            spawnSplash(player.x + player.width / 2f, player.y + player.height, 0xFF94A3B8, 6)
        }

        player.vy = (player.vy + gravity * dt).coerceAtMost(maxFallSpeed)
        player.x = (player.x + player.vx * dt).coerceIn(8f, level.worldWidth - player.width - 8f)

        val prevBottom = player.y + player.height
        val wasOnGround = player.onGround
        player.y += player.vy * dt
        player.onGround = false

        for (plat in level.platforms) {
            val overlapX = player.x + player.width - 6f > plat.x && player.x + 6f < plat.x + plat.width
            if (!overlapX) continue
            if (player.vy >= 0f && prevBottom <= plat.y + 12f && player.y + player.height >= plat.y) {
                player.y = plat.y - player.height
                if (!wasOnGround && player.vy > 280f) {
                    player.squashX = 1.16f
                    player.squashY = 0.86f
                }
                player.vy = 0f
                player.onGround = true
            } else if (!plat.isOneWay && player.vy < 0f && player.y <= plat.y + plat.height && prevBottom > plat.y + plat.height) {
                player.y = plat.y + plat.height
                player.vy = 0f
            }
        }

        for (h in level.hazards) {
            if (aabbOverlap(player.x + 6f, player.y + 12f, player.width - 12f, player.height - 12f, h.x, h.y, h.width, h.height)) {
                damagePlayer(1, bounceUp = true, knockFromX = h.x + h.width / 2f)
                spawnFloatingText(player.x + 12f, player.y - 10f, "¡QUEMA EL HILO!", 0xFFFB923C)
            }
        }

        if (input.fireHeld && player.fireCooldown <= 0f) {
            tryFireCritique()
        }
    }

    private fun tryFireCritique() {
        val ammo = player.selectedAmmo
        if (player.water < ammo.waterCost) {
            player.fireCooldown = 0.28f
            player.dryFlashTimer = 0.55f
            soundFx.playEmpty()
            val msg = if (player.water <= 0) "¡SIN AGUA!" else "¡FALTAN ${ammo.waterCost - player.water}L!"
            spawnFloatingText(player.x, player.y - 14f, msg, 0xFFEF4444, isLarge = true)
            return
        }

        player.water = (player.water - ammo.waterCost).coerceAtLeast(0)
        waterUsed += ammo.waterCost
        shotsFired++
        player.fireCooldown = when (ammo) {
            AmmoType.OBVIO -> 0.24f
            AmmoType.DATO -> 0.38f
            AmmoType.SILENCIO -> 0.32f
        }
        player.recoil = 1f

        val cx = player.x + player.width / 2f
        val cy = player.y + player.height - 4f - (player.height + 2f) * 0.44f
        val dx = cos(player.aimAngleRad)
        val dy = sin(player.aimAngleRad)
        val muzzleX = cx + dx * 34f
        val muzzleY = cy + dy * 34f
        val text = ammo.phrases.random()
        val bubbleW = (text.length * 8.5f + 22f).coerceIn(58f, 152f)
        val bubbleH = 26f
        val visualAngleDeg = computeReadableAngleDeg(dx, dy)

        projectiles += ProjectileState(
            id = nextId++,
            fromPlayer = true,
            x = muzzleX - bubbleW / 2f,
            y = muzzleY - bubbleH / 2f,
            vx = dx * ammo.speed,
            vy = dy * ammo.speed,
            text = text,
            damage = ammo.damage,
            colorHex = ammo.bubbleColorHex,
            textColorHex = ammo.textColorHex,
            ammoType = ammo,
            rotationDeg = visualAngleDeg,
            pierceLeft = ammo.pierceCount,
            life = 1.9f,
        )

        spawnSplash(muzzleX, muzzleY, ammo.bubbleColorHex, 7)
        soundFx.playShoot(ammo)
        addShake(0.06f, if (ammo == AmmoType.DATO) 4.5f else 2.2f)
    }

    private fun updateTanks(dt: Float, @Suppress("UNUSED_PARAMETER") input: GameInputState) {
        val needed = player.maxWater - player.water

        for (i in tanks.indices) {
            val t = tanks[i]
            if (t.remaining <= 0) {
                if (t.respawnable) {
                    val nextTimer = t.respawnTimer - dt
                    if (nextTimer <= 0f) {
                        tanks[i] = t.copy(remaining = t.amount, respawnTimer = 0f)
                        spawnSplash(t.x + t.width / 2f, t.y + 12f, 0xFF38BDF8, 10)
                        spawnFloatingText(t.x - 10f, t.y - 12f, "¡DEPÓSITO!", 0xFF7DD3FC)
                    } else {
                        tanks[i] = t.copy(respawnTimer = nextTimer)
                    }
                }
                continue
            }

            // Auto-pickup when the player walks or jumps over the water tank!
            val touching = aabbOverlap(
                player.x - 10f, player.y - 6f, player.width + 20f, player.height + 12f,
                t.x - 6f, t.y - 6f, t.width + 12f, t.height + 12f,
            )
            if (touching && needed > 0) {
                val curNeeded = player.maxWater - player.water
                if (curNeeded > 0) {
                    val taken = minOf(curNeeded, t.remaining)
                    player.water += taken
                    player.reloadFlashTimer = 0.6f
                    dryLockTimer = 0f
                    val left = t.remaining - taken
                    tanks[i] = t.copy(
                        remaining = left,
                        respawnTimer = if (left <= 0 && t.respawnable) 11f else 0f,
                    )
                    soundFx.playReload()
                    spawnSplash(t.x + t.width / 2f, t.y + 20f, 0xFF38BDF8, 16)
                    spawnFloatingText(player.x + 4f, player.y - 18f, "+${taken}L AGUA", 0xFF38BDF8, isLarge = true)
                }
            }
        }
    }

    fun findNearbyTankIndex(): Int {
        val pcx = player.x + player.width / 2f
        val pcy = player.y + player.height / 2f
        return tanks.indexOfFirst { t ->
            t.remaining > 0 && hypot(pcx - (t.x + t.width / 2f), pcy - (t.y + t.height / 2f)) < 92f
        }
    }

    private fun updateEnemies(dt: Float) {
        val playerCx = player.x + player.width / 2f
        val playerCy = player.y + player.height / 2f
        val newSpawns = mutableListOf<EnemyState>()

        for (e in enemies) {
            e.animTime += dt
            if (e.hitFlashTimer > 0f) e.hitFlashTimer -= dt
            if (e.stunTimer > 0f) {
                e.stunTimer -= dt
                e.vx *= 0.85f
                continue
            }

            val ecx = e.x + e.width / 2f
            val ecy = e.y + e.height / 2f
            val distX = playerCx - ecx
            val absDistX = abs(distX)
            val distY = abs(playerCy - ecy)
            val totalDist = hypot(distX, playerCy - ecy)
            e.facingRight = distX >= 0f

            if (e.kind == EnemyKind.BOSS_REY) {
                updateBoss(e, dt, distX, newSpawns)
            } else if (e.kind == EnemyKind.BOT) {
                // Flying drone: melee rushes closer to toss stickers, ranged keeps distance
                val desiredDist = if (e.attackStyle == EnemyAttackStyle.MELEE) 85f else 220f
                val moveSpd = if (e.attackStyle == EnemyAttackStyle.MELEE) e.kind.speed * 1.45f else e.kind.speed
                e.vx = if (absDistX < 520f || gameMode == GameMode.INFINITE) {
                    if (absDistX > desiredDist + 18f) (if (distX > 0f) moveSpd else -moveSpd)
                    else if (e.attackStyle == EnemyAttackStyle.RANGED && absDistX < desiredDist - 40f) (if (distX > 0f) -moveSpd * 0.7f else moveSpd * 0.7f)
                    else 0f
                } else {
                    if (e.x <= e.patrolMinX) e.kind.speed else if (e.x >= e.patrolMaxX) -e.kind.speed else if (e.vx == 0f) e.kind.speed else e.vx
                }
                e.x = (e.x + e.vx * dt).coerceIn(e.patrolMinX, e.patrolMaxX)
                e.y = e.baseY + sin(e.animTime * 3.1f) * 20f
            } else {
                // Ground enemy: distinct MELEE (chase & sticker slap) vs RANGED (hold distance & comment shot)
                val engageRange = if (gameMode == GameMode.INFINITE) 1280f else 430f
                if (absDistX < engageRange) {
                    val dir = if (distX > 0f) 1f else -1f
                    if (e.attackStyle == EnemyAttackStyle.MELEE) {
                        val chaseSpeed = e.kind.speed * 1.25f
                        e.vx = if (absDistX > 66f) dir * chaseSpeed else 0f
                    } else {
                        e.vx = when {
                            absDistX > 280f -> dir * e.kind.speed
                            absDistX < 155f -> -dir * e.kind.speed * 0.6f
                            else -> 0f
                        }
                    }
                } else {
                    if (e.x <= e.patrolMinX + 2f) e.vx = e.kind.speed * 0.6f
                    else if (e.x >= e.patrolMaxX - 2f) e.vx = -e.kind.speed * 0.6f
                    else if (abs(e.vx) < 10f) e.vx = -e.kind.speed * 0.6f
                }

                // Jump occasionally when chasing player up on platforms
                if (e.onGround && (e.attackStyle == EnemyAttackStyle.MELEE || e.kind == EnemyKind.TROLL)) {
                    e.jumpTimer -= dt
                    if (e.jumpTimer <= 0f) {
                        val shouldJump = (playerCy < ecy - 60f) || e.kind == EnemyKind.TROLL
                        if (shouldJump) {
                            e.vy = -490f
                            e.onGround = false
                        }
                        e.jumpTimer = 1.7f + Random.nextFloat() * 1.3f
                    }
                }

                e.vy = (e.vy + gravity * dt).coerceAtMost(maxFallSpeed)
                e.x = (e.x + e.vx * dt).coerceIn(e.patrolMinX, e.patrolMaxX)
                val prevBottom = e.y + e.height
                e.y += e.vy * dt
                e.onGround = false
                for (plat in level.platforms) {
                    val overlapX = e.x + e.width - 4f > plat.x && e.x + 4f < plat.x + plat.width
                    if (overlapX && e.vy >= 0f && prevBottom <= plat.y + 16f && e.y + e.height >= plat.y) {
                        e.y = plat.y - e.height
                        e.vy = 0f
                        e.onGround = true
                    }
                }

                if (e.kind == EnemyKind.EXTREMISTA) {
                    e.shieldActive = (e.animTime % 4.6f) in 2.8f..4.0f
                }
            }

            // Attack firing logic: MELEE throws close-range stickers; RANGED launches hate comments from afar
            if (e.kind != EnemyKind.BOSS_REY) {
                val maxAttackRange = if (e.attackStyle == EnemyAttackStyle.MELEE) 155f else 560f
                if (totalDist <= maxAttackRange) {
                    e.fireTimer -= dt
                    if (e.fireTimer <= 0.35f && e.fireTimer > 0f) e.telegraphTimer = 0.35f
                    if (e.fireTimer <= 0f) {
                        e.telegraphTimer = 0f
                        if (e.attackStyle == EnemyAttackStyle.MELEE) {
                            fireMeleeSticker(e, playerCx, playerCy)
                            e.fireTimer = 1.15f + Random.nextFloat() * 0.45f
                        } else {
                            fireEnemyComment(e, playerCx, playerCy)
                            e.fireTimer = e.kind.fireInterval + Random.nextFloat() * 0.65f
                        }
                    }
                }
            }

            // Contact damage
            if (aabbOverlap(player.x + 6f, player.y + 6f, player.width - 12f, player.height - 10f, e.x + 6f, e.y + 6f, e.width - 12f, e.height - 12f)) {
                damagePlayer(1, bounceUp = true, knockFromX = ecx)
            }
        }

        if (newSpawns.isNotEmpty() && enemies.size < 8) {
            enemies.addAll(newSpawns)
        }
    }

    private fun fireMeleeSticker(e: EnemyState, targetX: Float, targetY: Float) {
        val sx = e.x + e.width / 2f
        val sy = e.y + e.height * 0.45f
        val ang = atan2(targetY - sy, targetX - sx)
        val stickerSpeed = 235f
        val sticker = EnemyLines.meleeStickers.random()
        projectiles += ProjectileState(
            id = nextId++,
            fromPlayer = false,
            x = sx - 22f,
            y = sy - 21f,
            vx = cos(ang) * stickerSpeed,
            vy = sin(ang) * stickerSpeed,
            text = sticker,
            damage = 1,
            colorHex = 0xFFFFFFFF,
            textColorHex = 0xFF090D12,
            isSticker = true,
            rotationDeg = (Random.nextFloat() - 0.5f) * 28f,
            life = 0.72f, // short range close-quarters sticker throw!
        )
    }

    private fun updateBoss(boss: EnemyState, dt: Float, distX: Float, newSpawns: MutableList<EnemyState>) {
        val ratio = boss.hp.toFloat() / boss.maxHp
        boss.bossPhase = when {
            ratio <= 0.35f -> 3
            ratio <= 0.70f -> 2
            else -> 1
        }
        val speedMult = when (boss.bossPhase) {
            3 -> 1.5f
            2 -> 1.25f
            else -> 1f
        }
        if (boss.x <= boss.patrolMinX) boss.vx = boss.kind.speed * speedMult
        else if (boss.x >= boss.patrolMaxX) boss.vx = -boss.kind.speed * speedMult
        else if (abs(boss.vx) < 10f) boss.vx = -boss.kind.speed * speedMult

        boss.x = (boss.x + boss.vx * dt).coerceIn(boss.patrolMinX, boss.patrolMaxX)
        boss.y = 470f - boss.height - abs(sin(boss.animTime * (1.8f + boss.bossPhase * 0.45f))) * (if (boss.bossPhase == 3) 44f else 20f)

        boss.fireTimer -= dt
        if (boss.fireTimer <= 0.4f && boss.fireTimer > 0f) boss.telegraphTimer = 0.4f
        if (boss.fireTimer <= 0f) {
            boss.telegraphTimer = 0f
            val pcx = player.x + player.width / 2f
            val pcy = player.y + player.height / 2f
            val spread = when (boss.bossPhase) {
                3 -> listOf(-0.24f, 0f, 0.24f)
                2 -> listOf(-0.15f, 0.15f)
                else -> listOf(0f)
            }
            for (angleOff in spread) {
                fireEnemyComment(boss, pcx, pcy, angleOff, speed = 295f + boss.bossPhase * 35f)
            }
            boss.fireTimer = when (boss.bossPhase) {
                3 -> 1.25f
                2 -> 1.55f
                else -> 1.85f
            }
        }

        boss.bossSpawnTimer -= dt
        if (boss.bossPhase >= 2 && boss.bossSpawnTimer <= 0f) {
            boss.bossSpawnTimer = if (boss.bossPhase == 3) 10.5f else 13f
            val helperKind = if (Random.nextBoolean()) EnemyKind.TROLL else EnemyKind.BOT
            val spawnStyle = if (Random.nextBoolean()) EnemyAttackStyle.MELEE else EnemyAttackStyle.RANGED
            val spawnX = if (distX < 0f) boss.x + 120f else boss.x - 60f
            newSpawns += createEnemy(
                kind = helperKind,
                style = spawnStyle,
                x = spawnX.coerceIn(140f, level.worldWidth - 160f),
                y = if (helperKind == EnemyKind.BOT) 290f else 470f - helperKind.height,
                patrolMinX = 80f,
                patrolMaxX = level.worldWidth - 100f,
            )
            spawnFloatingText(boss.x, boss.y - 20f, "¡NUEVO ${helperKind.displayName.uppercase()}!", 0xFFFACC15)
        }
    }

    private fun fireEnemyComment(
        e: EnemyState,
        targetX: Float,
        targetY: Float,
        angleOffset: Float = 0f,
        speed: Float = 265f,
    ) {
        val sx = e.x + e.width / 2f
        val sy = e.y + e.height * 0.42f
        val ang = atan2(targetY - sy, targetX - sx) + angleOffset
        val dx = cos(ang)
        val dy = sin(ang)
        val line = if (e.kind == EnemyKind.BOSS_REY) e.kind.lines.random() else EnemyLines.rangedHateComments.random()
        val bubbleW = (line.length * 8.5f + 22f).coerceIn(58f, 152f)
        projectiles += ProjectileState(
            id = nextId++,
            fromPlayer = false,
            x = sx - bubbleW / 2f,
            y = sy - 13f,
            vx = dx * speed,
            vy = dy * speed,
            text = line,
            damage = 1,
            colorHex = e.kind.accentColorHex,
            textColorHex = 0xFF090D12,
            rotationDeg = computeReadableAngleDeg(dx, dy),
            life = 2.8f,
        )
    }

    /**
     * Maps a firing direction to a text-bubble rotation angle so both 180° hemispheres
     * tilt cleanly along the cannon barrel without flipping Spanish text upside down.
     */
    private fun computeReadableAngleDeg(dx: Float, dy: Float): Float {
        val rawDeg = atan2(dy, dx) * (180f / PI.toFloat())
        return when {
            rawDeg > 90f -> rawDeg - 180f
            rawDeg < -90f -> rawDeg + 180f
            else -> rawDeg
        }
    }

    private fun updateProjectiles(dt: Float) {
        val deadProj = mutableSetOf<Int>()
        val deadEnemies = mutableSetOf<Int>()

        for (p in projectiles) {
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.life -= dt

            if (p.life <= 0f || p.x < -120f || p.x > level.worldWidth + 120f || p.y < -120f || p.y > level.worldHeight + 100f) {
                deadProj += p.id
                continue
            }

            if (p.fromPlayer) {
                for (e in enemies) {
                    if (e.id in deadEnemies || e.id in p.hitEnemyIds) continue
                    if (aabbOverlap(p.x, p.y, p.width, p.height, e.x, e.y, e.width, e.height)) {
                        p.hitEnemyIds += e.id
                        shotsHit++

                        val blocked = e.shieldActive && p.ammoType != AmmoType.DATO
                        if (blocked) {
                            spawnFloatingText(e.x, e.y - 14f, "¡ESCUDO! USA DATO", 0xFFFACC15)
                            spawnSplash(p.x + p.width / 2f, p.y + p.height / 2f, 0xFFA855F7, 6)
                            deadProj += p.id
                            soundFx.playEmpty()
                            break
                        }

                        e.hp -= p.damage
                        e.hitFlashTimer = 0.14f
                        val ammo = p.ammoType
                        if (ammo != null && ammo.stunSeconds > 0f) {
                            e.stunTimer = maxOf(e.stunTimer, ammo.stunSeconds * if (e.kind == EnemyKind.BOSS_REY) 0.4f else 1f)
                        }
                        if (e.kind != EnemyKind.BOSS_REY) {
                            val dir = if (p.vx >= 0f) 1f else -1f
                            e.x = (e.x + dir * (ammo?.knockback ?: 100f) * 0.08f).coerceIn(e.patrolMinX, e.patrolMaxX)
                        }

                        spawnSplash(p.x + p.width / 2f, p.y + p.height / 2f, p.colorHex, 9)
                        val hitTag = when {
                            ammo == AmmoType.DATO -> "-${p.damage} ¡ZAS!"
                            ammo == AmmoType.SILENCIO -> "MUTEADO!"
                            else -> "-${p.damage}"
                        }
                        spawnFloatingText(e.x + e.width * 0.25f, e.y - 10f, hitTag, p.colorHex)
                        soundFx.playHit()

                        if (e.hp <= 0) {
                            deadEnemies += e.id
                            score += e.kind.scoreValue
                            hitStopTimer = if (e.kind == EnemyKind.BOSS_REY) 0.18f else 0.04f
                            addShake(if (e.kind == EnemyKind.BOSS_REY) 0.4f else 0.14f, if (e.kind == EnemyKind.BOSS_REY) 10f else 5f)
                            spawnSplash(e.x + e.width / 2f, e.y + e.height / 2f, e.kind.accentColorHex, if (e.kind == EnemyKind.BOSS_REY) 34 else 18)
                            spawnFloatingText(
                                e.x,
                                e.y - 22f,
                                if (e.kind == EnemyKind.BOSS_REY) "¡DERROTADO!" else "+${e.kind.scoreValue}",
                                0xFF22C55E,
                                isLarge = true,
                            )
                            soundFx.playEnemyKo()
                        }

                        if (p.pierceLeft > 0) p.pierceLeft--
                        else {
                            deadProj += p.id
                            break
                        }
                    }
                }
            } else {
                if (aabbOverlap(p.x + 6f, p.y + 4f, p.width - 12f, p.height - 8f, player.x + 6f, player.y + 6f, player.width - 12f, player.height - 10f)) {
                    damagePlayer(p.damage, bounceUp = p.isSticker, knockFromX = p.x)
                    spawnSplash(p.x + p.width / 2f, p.y + p.height / 2f, p.colorHex, 8)
                    deadProj += p.id
                }
            }
        }

        if (deadProj.isNotEmpty()) projectiles.removeAll { it.id in deadProj }
        if (deadEnemies.isNotEmpty()) enemies.removeAll { it.id in deadEnemies }
    }

    private fun damagePlayer(amount: Int, bounceUp: Boolean, knockFromX: Float) {
        if (player.invulnTimer > 0f) return
        player.hp = (player.hp - amount).coerceAtLeast(0)
        player.invulnTimer = 1.15f
        val dir = if (player.x + player.width / 2f >= knockFromX) 1f else -1f
        player.vx = dir * 210f
        if (bounceUp) player.vy = -340f
        addShake(0.20f, 7f)
        spawnSplash(player.x + player.width / 2f, player.y + player.height / 2f, 0xFFEF4444, 12)
        soundFx.playPlayerHurt()

        if (player.hp <= 0) {
            failureReason = "Te saturaron de comentarios y stickers."
            screenState = GameScreenState.GAME_OVER
            soundFx.playGameOver()
        }
    }

    private fun checkWinOrDryLoss(dt: Float) {
        if (enemies.isEmpty()) {
            if (gameMode == GameMode.INFINITE) {
                score += 250 * infiniteWave
                player.hp = (player.hp + 1).coerceAtMost(player.maxHp)
                waveTransitionTimer = 1.6f
                spawnSplash(player.x + player.width / 2f, player.y + 20f, 0xFFFACC15, 18)
                spawnFloatingText(player.x - 16f, player.y - 24f, "OLEADA $infiniteWave LISTA!", 0xFF22C55E, isLarge = true)
                soundFx.playVictory()
            } else if (levelClearDelay <= 0f) {
                levelClearDelay = 0.85f
                pendingVictory = currentLevelIndex == LevelCatalog.levels.lastIndex
                spawnSplash(player.x + player.width / 2f, player.y + 20f, 0xFFFACC15, 22)
                soundFx.playVictory()
            }
            return
        }

        val minCost = AmmoType.entries.minOf { it.waterCost }
        val anyTankHasWater = tanks.any { it.remaining > 0 || it.respawnable }
        val friendlyShotInAir = projectiles.any { it.fromPlayer }
        if (player.water < minCost && !anyTankHasWater && !friendlyShotInAir) {
            dryLockTimer += dt
            if (dryLockTimer >= 1.7f) {
                failureReason = "¡Te quedaste sin agua en el depósito!"
                screenState = GameScreenState.GAME_OVER
                soundFx.playGameOver()
            }
        } else {
            dryLockTimer = 0f
        }
    }

    private fun finalizeLevelWin() {
        val efficiencyBonus = player.water * 5 + player.hp * 100
        score += efficiencyBonus
        starsEarned = when {
            player.water >= 40 && player.hp >= 4 -> 3
            player.water >= 15 || player.hp >= 3 -> 2
            else -> 1
        }
        screenState = if (pendingVictory) GameScreenState.VICTORY else GameScreenState.LEVEL_CLEAR
    }

    private fun updateCamera(viewportWidthWorld: Float, dt: Float) {
        val target = (player.x + player.width / 2f - viewportWidthWorld * 0.42f)
            .coerceIn(0f, (level.worldWidth - viewportWidthWorld).coerceAtLeast(0f))
        cameraX += (target - cameraX) * (dt * 7.5f).coerceAtMost(1f)
    }

    private fun updateParticlesAndTexts(dt: Float) {
        val pit = particles.iterator()
        while (pit.hasNext()) {
            val pt = pit.next()
            pt.vy += pt.gravity * dt
            pt.x += pt.vx * dt
            pt.y += pt.vy * dt
            pt.life -= dt
            if (pt.life <= 0f) pit.remove()
        }

        val tit = floatingTexts.iterator()
        while (tit.hasNext()) {
            val ft = tit.next()
            ft.y += ft.vy * dt
            ft.life -= dt
            if (ft.life <= 0f) tit.remove()
        }
    }

    private fun spawnSplash(x: Float, y: Float, colorHex: Long, count: Int) {
        repeat(count) {
            val ang = Random.nextFloat() * 2f * PI.toFloat()
            val spd = 65f + Random.nextFloat() * 190f
            particles += ParticleState(
                x = x,
                y = y,
                vx = cos(ang) * spd,
                vy = sin(ang) * spd - 90f,
                size = 4f + Random.nextFloat() * 5f,
                colorHex = colorHex,
                life = 0.35f + Random.nextFloat() * 0.32f,
                maxLife = 0.65f,
            )
        }
    }

    private fun spawnFloatingText(x: Float, y: Float, text: String, colorHex: Long, isLarge: Boolean = false) {
        floatingTexts += FloatingTextState(
            x = x,
            y = y,
            vy = -58f,
            text = text,
            colorHex = colorHex,
            life = 0.95f,
            maxLife = 0.95f,
            isLarge = isLarge,
        )
    }

    private fun addShake(duration: Float, strength: Float) {
        if (duration > shakeTimer) shakeTimer = duration
        if (strength > shakeStrength) shakeStrength = strength
    }

    private fun aabbOverlap(
        ax: Float, ay: Float, aw: Float, ah: Float,
        bx: Float, by: Float, bw: Float, bh: Float,
    ): Boolean = ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by
}
