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
    val ragdollPieces = mutableListOf<RagdollPiece>()
    val droppedItems = mutableListOf<DroppedItemPiece>()
    val thrownItems = mutableListOf<ThrownItemProjectile>()
    val heartPickups = mutableListOf<HeartPickup>()
    val floatingTexts = mutableListOf<FloatingTextState>()
    var props = mutableListOf<LevelProp>()
    var tanks = mutableListOf<WaterTank>()
    var platforms = mutableListOf<Platform>()
    var ragdollEnabled: Boolean = true
    private var groundedPlatformIndex: Int = -1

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
    var coinsEarnedInRun: Int = 0
    var equippedWeapons: List<AmmoType> = AmmoType.defaultEquipped
    var onCoinsEarned: ((Int) -> Unit)? = null

    private var nextId = 1
    private var prevJumpPressed = false
    private var prevReloadPressed = false
    private var autoAimBufferTimer = 0f
    private var autoAimVisualTimer = 0f
    private var autoAimAngleRad = 0f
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

    private fun nextAvatarIndex(pool: List<Int>? = null): Int {
        val activePool = if (!pool.isNullOrEmpty()) pool else (0 until AlmanaqueCatalog.entries.size).toList()
        val idx = activePool[avatarCursor % activePool.size]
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

        val chapterPool = AlmanaqueCatalog.chapterPools[level.chapterId]
            ?.filter { it != level.bossAvatarIndex }
            ?.ifEmpty { AlmanaqueCatalog.chapterPools[level.chapterId] }
            ?: (0 until AlmanaqueCatalog.entries.size).toList()
        avatarCursor = Random.nextInt(chapterPool.size)

        resetPlayerForLevel()
        platforms = level.platforms.map { it.copy(deltaX = 0f, deltaY = 0f) }.toMutableList()
        groundedPlatformIndex = -1
        tanks = level.tanks.map { it.copy(remaining = it.amount, respawnTimer = 0f) }.toMutableList()
        props = level.props.map { it.copy(hitFlashTimer = 0f, exploded = false) }.toMutableList()
        enemies.clear()
        projectiles.clear()
        particles.clear()
        ragdollPieces.clear()
        droppedItems.clear()
        thrownItems.clear()
        heartPickups.clear()
        floatingTexts.clear()

        level.spawns.forEach { sp ->
            if (sp.kind == EnemyKind.BOSS_REY || sp.kind == EnemyKind.MINI_BOSS) {
                enemies += createEnemy(
                    kind = sp.kind,
                    style = EnemyAttackStyle.RANGED,
                    x = sp.x,
                    y = sp.y,
                    patrolMinX = sp.patrolMinX,
                    patrolMaxX = sp.patrolMaxX,
                    forcedAvatarIndex = level.bossAvatarIndex,
                    bonusHp = level.bossBonusHp,
                    bossNameOverride = level.bossTitle,
                )
            } else {
                val avIdx = nextAvatarIndex(chapterPool)
                val isSpecializedRanged = sp.kind == EnemyKind.SNIPER || sp.kind == EnemyKind.REBOTADOR || sp.kind == EnemyKind.LAGER || sp.kind == EnemyKind.TANQUE
                val style = if (isSpecializedRanged) EnemyAttackStyle.RANGED else AlmanaqueCatalog.entryForAvatar(avIdx).style
                val created = createEnemy(
                    kind = sp.kind,
                    style = style,
                    x = sp.x,
                    y = sp.y,
                    patrolMinX = sp.patrolMinX,
                    patrolMaxX = sp.patrolMaxX,
                    forcedAvatarIndex = avIdx,
                )
                if (sp.isBoxCarrier) {
                    ItemSimulation.equipItem(created, EnemyItemType.CAJA_PROTECCIONES)
                } else {
                    sp.initialProtection?.let { ItemSimulation.equipItem(created, it) }
                    sp.initialFlight?.let { ItemSimulation.equipItem(created, it) }
                }
                enemies += created
            }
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
        avatarCursor = Random.nextInt(AlmanaqueCatalog.entries.size)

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
        platforms = level.platforms.map { it.copy(deltaX = 0f, deltaY = 0f) }.toMutableList()
        groundedPlatformIndex = -1
        tanks = level.tanks.map { it.copy(remaining = it.amount, respawnTimer = 0f) }.toMutableList()
        props.clear()
        enemies.clear()
        projectiles.clear()
        particles.clear()
        ragdollPieces.clear()
        droppedItems.clear()
        thrownItems.clear()
        heartPickups.clear()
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

        val allKinds: List<EnemyKind?> = listOf(
            EnemyKind.TROLL,
            null, // Flying slot: common enemy with Flight class object (replacing removed BOT)
            EnemyKind.PROVOCADOR,
            EnemyKind.HATER_GEOPOLITICO,
            EnemyKind.EXTREMISTA,
            EnemyKind.SNIPER,
            EnemyKind.REBOTADOR,
            EnemyKind.LAGER,
            EnemyKind.TANQUE,
        )

        repeat(enemyCount) { i ->
            val pickedKind = allKinds[(wave + i) % allKinds.size]
            val isFlyingCommonSlot = pickedKind == null
            val kind = pickedKind ?: if (i % 2 == 0) EnemyKind.TROLL else EnemyKind.PROVOCADOR
            val avIdx = nextAvatarIndex()
            val isSpecializedRanged = kind == EnemyKind.SNIPER || kind == EnemyKind.REBOTADOR || kind == EnemyKind.LAGER || kind == EnemyKind.TANQUE
            val style = if (isSpecializedRanged) EnemyAttackStyle.RANGED else AlmanaqueCatalog.entryForAvatar(avIdx).style
            val spawnLeft = (i % 2 == 0)
            val sx = if (spawnLeft) 60f + Random.nextFloat() * 320f else 880f + Random.nextFloat() * 330f
            val isElevated = i % 3 == 2
            val sy = when {
                isFlyingCommonSlot -> 220f + Random.nextFloat() * 140f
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
                forcedAvatarIndex = avIdx,
                bonusHp = (wave - 1) / 3,
            )
            // Natural progressive Objetos spawning in Infinite Mode with varied combos!
            val isCarrierSlot = !isFlyingCommonSlot && wave >= 2 && i == enemyCount / 2
            if (isCarrierSlot) {
                ItemSimulation.equipItem(e, EnemyItemType.CAJA_PROTECCIONES)
            } else {
                val protChance = (0.28f + wave * 0.06f).coerceAtMost(0.72f)
                if (Random.nextFloat() < protChance) {
                    ItemSimulation.equipItem(e, ItemCatalog.pickItemForInfiniteWave(wave, ItemSlot.PROTECTION))
                }
                if (isFlyingCommonSlot) {
                    ItemSimulation.equipItem(e, ItemCatalog.pickItemForInfiniteWave(wave, ItemSlot.FLIGHT))
                } else {
                    val flightChance = if (wave >= 2) (0.14f + wave * 0.04f).coerceAtMost(0.42f) else 0f
                    if (Random.nextFloat() < flightChance) {
                        ItemSimulation.equipItem(e, ItemCatalog.pickItemForInfiniteWave(wave, ItemSlot.FLIGHT))
                    }
                }
            }
            enemies += e
        }

        // Every 5th wave includes a rotating Chapter Boss!
        if (wave % 5 == 0) {
            val chapter = ChapterCatalog.chapters[(wave / 5) % ChapterCatalog.chapters.size]
            enemies += createEnemy(
                kind = EnemyKind.BOSS_REY,
                style = EnemyAttackStyle.RANGED,
                x = 920f,
                y = 470f - EnemyKind.BOSS_REY.height,
                patrolMinX = 120f,
                patrolMaxX = 1040f,
                forcedAvatarIndex = chapter.bossAvatarIndex,
                bonusHp = wave * 2,
                bossNameOverride = chapter.bossTitle,
            )
        }

        totalEnemiesInLevel = enemies.size
        // Respawn tactical cover crates and explosive barrels each wave
        props = mutableListOf(
            LevelProp(id = nextId++, type = PropType.CRATE, x = 350f, y = 424f),
            LevelProp(id = nextId++, type = PropType.EXPLOSIVE_BARREL, x = 440f, y = 420f),
            LevelProp(id = nextId++, type = PropType.EXPLOSIVE_BARREL, x = 805f, y = 420f),
            LevelProp(id = nextId++, type = PropType.CRATE, x = 885f, y = 424f),
        )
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
        forcedAvatarIndex: Int? = null,
        bonusHp: Int = 0,
        bossNameOverride: String? = null,
    ): EnemyState {
        val avIdx = forcedAvatarIndex ?: nextAvatarIndex()
        val resolvedMaxHp = (kind.maxHp + bonusHp).coerceAtLeast(1)
        return EnemyState(
            id = nextId++,
            kind = kind,
            attackStyle = style,
            avatarIndex = avIdx,
            x = x,
            y = y,
            width = kind.width,
            height = kind.height,
            patrolMinX = patrolMinX,
            patrolMaxX = patrolMaxX,
            hp = resolvedMaxHp,
            maxHp = resolvedMaxHp,
            fireTimer = if (style == EnemyAttackStyle.MELEE) 0.9f + Random.nextFloat() * 0.6f else 1.1f + Random.nextFloat() * 1.2f,
            baseY = y,
            bossDisplayName = bossNameOverride ?: kind.displayName,
        )
    }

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
            selectedAmmo = equippedWeapons.firstOrNull() ?: AmmoType.OBVIO
            fireCooldown = 0f
            invulnTimer = 0.6f
            coyoteTimer = 0f
            jumpBufferTimer = 0f
            squashX = 1f
            squashY = 1f
            recoil = 0f
            dryFlashTimer = 0f
            reloadFlashTimer = 0f
            slowTimer = 0f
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
        coinsEarnedInRun = 0
        failureReason = ""
        prevJumpPressed = false
        prevReloadPressed = false
        autoAimBufferTimer = 0f
        autoAimVisualTimer = 0f
        autoAimAngleRad = 0f
    }

    private fun awardCoins(amount: Int, worldX: Float, worldY: Float, label: String? = null) {
        if (amount <= 0) return
        coinsEarnedInRun += amount
        onCoinsEarned?.invoke(amount)
        spawnFloatingText(worldX, worldY, label ?: "+$amount 🪙", 0xFFFACC15, isLarge = amount >= 5)
    }

    fun revivePlayer() {
        if (reviveUsedInRun) return
        reviveUsedInRun = true
        player.hp = player.maxHp
        player.water = maxOf(player.water, 70)
        player.invulnTimer = 2.6f
        player.reloadFlashTimer = 1.0f
        player.slowTimer = 0f
        dryLockTimer = 0f
        failureReason = ""
        // Push nearby enemy projectiles away cleanly
        projectiles.removeAll { !it.fromPlayer }
        // Push nearby enemies back gently
        val pcx = player.x + player.width / 2f
        for (e in enemies) {
            if (e.kind == EnemyKind.BOSS_REY || e.kind == EnemyKind.MINI_BOSS) continue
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

    fun triggerAutoAimShot() {
        autoAimBufferTimer = 0.25f
    }

    fun cancelAutoAim() {
        autoAimBufferTimer = 0f
    }

    fun step(rawDt: Float, input: GameInputState, viewportWidthWorld: Float) {
        val dt = rawDt.coerceIn(0f, 0.05f)
        levelTime += dt

        if (screenState == GameScreenState.TITLE ||
            screenState == GameScreenState.SETTINGS ||
            screenState == GameScreenState.ALMANAC ||
            screenState == GameScreenState.SHOP
        ) {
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
            updatePlatforms()
            updatePlayer(dt, input)
            updateTanks(dt, input)
            updateHeartPickups(dt)
            updatePropTimers(dt)
            updateParticlesAndTexts(dt)
            updateCamera(viewportWidthWorld, dt)
            if (waveTransitionTimer <= 0f) {
                spawnInfiniteWave(infiniteWave + 1)
            }
            return
        }

        updatePlatforms()
        updatePlayer(dt, input)
        updateTanks(dt, input)
        updateHeartPickups(dt)
        updatePropTimers(dt)
        updateEnemies(dt)
        updateProjectiles(dt)
        updateParticlesAndTexts(dt)
        updateCamera(viewportWidthWorld, dt)
        checkWinOrDryLoss(dt)
    }

    private fun updatePlatforms() {
        for (i in platforms.indices) {
            val p = platforms[i]
            if (p.motion == PlatformMotion.STATIC) continue
            val angle = levelTime * p.motionSpeed + p.motionPhase
            val newX = when (p.motion) {
                PlatformMotion.HORIZONTAL -> p.baseX + sin(angle) * p.motionRange
                PlatformMotion.ORBIT -> p.baseX + cos(angle) * p.motionRange
                else -> p.x
            }
            val newY = when (p.motion) {
                PlatformMotion.VERTICAL -> p.baseY + sin(angle) * p.motionRange
                PlatformMotion.ORBIT -> p.baseY + sin(angle) * p.motionRange
                else -> p.y
            }
            platforms[i] = p.copy(
                x = newX,
                y = newY,
                deltaX = newX - p.x,
                deltaY = newY - p.y,
            )
        }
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
        if (player.slowTimer > 0f) player.slowTimer = (player.slowTimer - dt).coerceAtLeast(0f)
        if (player.recoil > 0f) player.recoil = (player.recoil - dt * 5f).coerceAtLeast(0f)
        player.squashX += (1f - player.squashX) * (dt * 12f).coerceAtMost(1f)
        player.squashY += (1f - player.squashY) * (dt * 12f).coerceAtMost(1f)

        val moveDir = (if (input.moveRight) 1f else 0f) - (if (input.moveLeft) 1f else 0f)
        val effMoveSpeed = if (player.slowTimer > 0f) moveSpeed * 0.45f else moveSpeed
        val targetVx = moveDir * effMoveSpeed
        val accel = if (player.onGround) groundAccel else airAccel
        if (player.vx < targetVx) player.vx = (player.vx + accel * dt).coerceAtMost(targetVx)
        else if (player.vx > targetVx) player.vx = (player.vx - accel * dt).coerceAtLeast(targetVx)

        if (moveDir > 0f) player.facingRight = true
        else if (moveDir < 0f) player.facingRight = false

        if (abs(player.vx) > 20f && player.onGround) {
            player.walkAnimTime += dt * (abs(player.vx) / 140f)
        }

        if (autoAimVisualTimer > 0f) autoAimVisualTimer = (autoAimVisualTimer - dt).coerceAtLeast(0f)

        if (input.isCustomAiming && hypot(input.aimDirX, input.aimDirY) > 0.2f) {
            autoAimBufferTimer = 0f
            autoAimVisualTimer = 0f
            player.aimAngleRad = atan2(input.aimDirY, input.aimDirX)
            if (input.aimDirX > 0.15f) player.facingRight = true
            else if (input.aimDirX < -0.15f) player.facingRight = false
        } else if (autoAimVisualTimer > 0f) {
            player.aimAngleRad = autoAimAngleRad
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

        // Carry player smoothly with moving platform before applying this frame's physics
        val carriedPlat = if (player.onGround && groundedPlatformIndex in platforms.indices) platforms[groundedPlatformIndex] else null
        if (carriedPlat != null && carriedPlat.motion != PlatformMotion.STATIC) {
            player.x = (player.x + carriedPlat.deltaX).coerceIn(8f, level.worldWidth - player.width - 8f)
            player.y += carriedPlat.deltaY
        }

        player.vy = (player.vy + gravity * dt).coerceAtMost(maxFallSpeed)
        player.x = (player.x + player.vx * dt).coerceIn(8f, level.worldWidth - player.width - 8f)

        val prevBottom = player.y + player.height
        val wasOnGround = player.onGround
        val prevGroundedIdx = groundedPlatformIndex
        player.y += player.vy * dt
        player.onGround = false
        groundedPlatformIndex = -1

        for (i in platforms.indices) {
            val plat = platforms[i]
            val overlapX = player.x + player.width - 6f > plat.x && player.x + 6f < plat.x + plat.width
            if (!overlapX) continue
            val snapTol = if (plat.motion != PlatformMotion.STATIC && i == prevGroundedIdx) 20f else 12f
            if (player.vy >= 0f && prevBottom <= plat.y + snapTol && player.y + player.height >= plat.y - (if (i == prevGroundedIdx && plat.deltaY > 0f) 4f else 0f)) {
                player.y = plat.y - player.height
                if (!wasOnGround && player.vy > 280f) {
                    player.squashX = 1.16f
                    player.squashY = 0.86f
                }
                player.vy = 0f
                player.onGround = true
                groundedPlatformIndex = i
            } else if (!plat.isOneWay && player.vy < 0f && player.y <= plat.y + plat.height && prevBottom > plat.y + plat.height) {
                player.y = plat.y + plat.height
                player.vy = 0f
            }
        }

        val prevHazardTime = (levelTime - dt).coerceAtLeast(0f)
        for (h in level.hazards) {
            if (HazardSimulation.didBanHammerJustSlam(h, prevHazardTime, levelTime)) {
                val hcx = h.x + h.width / 2f
                val floorY = h.y + h.height
                if (abs((player.x + player.width / 2f) - hcx) < 520f) {
                    addShake(0.11f, 5.5f)
                    spawnSplash(hcx, floorY - 6f, 0xFFFACC15, 8)
                }
            }
            val snap = HazardSimulation.evaluate(h, levelTime)
            if (!snap.isActiveDamage) continue
            if (aabbOverlap(player.x + 6f, player.y + 12f, player.width - 12f, player.height - 12f, snap.x, snap.y, snap.width, snap.height)) {
                damagePlayer(1, bounceUp = true, knockFromX = snap.x + snap.width / 2f)
                spawnFloatingText(
                    x = player.x + 12f,
                    y = player.y - 10f,
                    text = snap.hitMessage,
                    colorHex = if (h.type == HazardType.LASER) 0xFFFB7185 else 0xFFFB923C,
                )
            }
        }

        if (autoAimBufferTimer > 0f && player.fireCooldown <= 0f) {
            autoAimBufferTimer = 0f
            val nearest = findNearestEnemyAngle()
            if (nearest != null) {
                val (angle, dx) = nearest
                player.aimAngleRad = angle
                autoAimAngleRad = angle
                autoAimVisualTimer = 0.28f
                if (dx > 6f) player.facingRight = true
                else if (dx < -6f) player.facingRight = false
            }
            tryFireCritique()
        } else if (input.fireHeld && player.fireCooldown <= 0f) {
            tryFireCritique()
        }
        if (autoAimBufferTimer > 0f) {
            autoAimBufferTimer = (autoAimBufferTimer - dt).coerceAtLeast(0f)
        }
    }

    private fun findNearestEnemyAngle(): Pair<Float, Float>? {
        val pcx = player.x + player.width / 2f
        val pcy = player.y + player.height - 4f - (player.height + 2f) * 0.44f
        var bestDist = Float.MAX_VALUE
        var bestDx = 0f
        var bestDy = 0f
        for (e in enemies) {
            if (e.hp <= 0) continue
            val ecx = e.x + e.width / 2f
            val ecy = e.y + e.height / 2f
            val dx = ecx - pcx
            val dy = ecy - pcy
            val d = hypot(dx, dy)
            if (d < bestDist) {
                bestDist = d
                bestDx = dx
                bestDy = dy
            }
        }
        if (bestDist == Float.MAX_VALUE || bestDist < 1f) return null
        return atan2(bestDy, bestDx) to bestDx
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

        val pellets = ammo.pelletCount.coerceAtLeast(1)
        player.water = (player.water - ammo.waterCost).coerceAtLeast(0)
        waterUsed += ammo.waterCost
        shotsFired += pellets
        player.fireCooldown = ammo.fireCooldown
        player.recoil = 1f

        val cx = player.x + player.width / 2f
        val cy = player.y + player.height - 4f - (player.height + 2f) * 0.44f
        val baseAngle = player.aimAngleRad
        val halfSpread = (pellets - 1) * 0.5f

        for (i in 0 until pellets) {
            val angle = baseAngle + (i - halfSpread) * ammo.spreadRad
            val dx = cos(angle)
            val dy = sin(angle)
            val muzzleX = cx + dx * 34f
            val muzzleY = cy + dy * 34f
            val text = ammo.phrases.random()
            val isHeavy = ammo == AmmoType.CANON
            val bubbleW = if (isHeavy) {
                (text.length * 10f + 30f).coerceIn(82f, 168f)
            } else {
                (text.length * 8.5f + 22f).coerceIn(58f, 152f)
            }
            val bubbleH = when {
                isHeavy -> 34f
                ammo == AmmoType.BOMBA || ammo.isGrenade -> 30f
                ammo.piercesArmor -> 22f
                else -> 26f
            }
            val visualAngleDeg = computeReadableAngleDeg(dx, dy)
            val initVx = dx * ammo.speed
            val initVy = if (ammo.isGrenade) dy * ammo.speed - 95f else dy * ammo.speed

            projectiles += ProjectileState(
                id = nextId++,
                fromPlayer = true,
                x = muzzleX - bubbleW / 2f,
                y = muzzleY - bubbleH / 2f,
                vx = initVx,
                vy = initVy,
                text = text,
                damage = ammo.damage,
                colorHex = ammo.bubbleColorHex,
                textColorHex = ammo.textColorHex,
                ammoType = ammo,
                rotationDeg = visualAngleDeg,
                pierceLeft = ammo.pierceCount,
                life = when {
                    ammo.isBoomerang -> 2.6f
                    ammo == AmmoType.ESCOPETA -> 0.95f
                    ammo.chainBounces > 0 -> 2.4f
                    ammo.isHoming -> 2.3f
                    else -> 1.9f
                },
                width = bubbleW,
                height = bubbleH,
                isBoomerang = ammo.isBoomerang,
                originX = muzzleX,
                originY = muzzleY,
                maxRange = 320f,
                splashRadius = ammo.splashRadius,
                isHeavyShot = isHeavy,
                isHoming = ammo.isHoming,
                isGrenade = ammo.isGrenade,
                piercesProps = ammo.piercesProps,
                piercesArmor = ammo.piercesArmor,
                armorDamageMultiplier = ammo.armorDamageMultiplier,
                chainBouncesLeft = ammo.chainBounces,
            )
        }

        val mx = cx + cos(baseAngle) * 34f
        val my = cy + sin(baseAngle) * 34f
        spawnSplash(mx, my, ammo.bubbleColorHex, if (ammo == AmmoType.CANON) 14 else 7)
        soundFx.playShoot(ammo)
        addShake(if (ammo == AmmoType.CANON) 0.12f else 0.06f, ammo.shakeStrength)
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
                e.telegraphTimer = 0f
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

            if (e.boxOpenAnim > 0f) e.boxOpenAnim = (e.boxOpenAnim - dt * 1.4f).coerceAtLeast(0f)

            // Supply-box carrier periodically opens its crate and tosses compatible items to allies!
            if (e.carriesSupplyBox) {
                e.boxThrowTimer -= dt
                if (e.boxThrowTimer <= 0.65f && e.boxThrowTimer > 0f) {
                    e.boxOpenAnim = ((0.65f - e.boxThrowTimer) / 0.65f).coerceIn(0f, 1f)
                }
                if (e.boxThrowTimer <= 0f) {
                    val delivery = ItemSimulation.pickDelivery(
                        source = e,
                        allEnemies = enemies,
                        chapterOrdinal = level.chapterId.ordinal,
                        infiniteWave = infiniteWave,
                        isInfinite = gameMode == GameMode.INFINITE,
                    )
                    if (delivery != null) {
                        val (target, itemType) = delivery
                        e.boxOpenAnim = 1f
                        launchThrownItem(e, target, itemType)
                        e.boxThrowTimer = 5.4f + Random.nextFloat() * 1.6f
                    } else {
                        e.boxThrowTimer = 2.0f
                    }
                }
            }

            if (e.kind == EnemyKind.BOSS_REY) {
                updateBoss(e, dt, distX, newSpawns)
            } else if (e.kind == EnemyKind.MINI_BOSS) {
                updateMiniBoss(e, dt, distX, distY)
            } else if (e.flightItem != null) {
                ItemSimulation.updateFlightMotion(
                    e = e,
                    dt = dt,
                    playerCx = playerCx,
                    playerCy = playerCy,
                    worldWidth = level.worldWidth,
                    isInfinite = gameMode == GameMode.INFINITE,
                    spawnSmoke = { sx, sy, c, cnt -> spawnSplash(sx, sy, c, cnt) },
                )
            } else {
                // Ground enemy: MELEE actively chases/sprints/climbs platforms to attack; RANGED holds distance
                val isMelee = e.attackStyle == EnemyAttackStyle.MELEE
                val engageRange = if (gameMode == GameMode.INFINITE) 1280f else if (isMelee) 960f else 480f
                val dir = if (distX > 0f) 1f else -1f
                if (absDistX < engageRange) {
                    if (isMelee) {
                        val chaseSpeed = e.kind.speed * 1.48f
                        e.vx = if (absDistX > 36f) dir * chaseSpeed else 0f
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

                // Active jump logic for chasing player onto ledges & hopping over ground hazards
                if (e.onGround && (isMelee || e.kind == EnemyKind.TROLL)) {
                    e.jumpTimer -= dt
                    val hazardAhead = level.hazards.any { h ->
                        val snap = HazardSimulation.evaluate(h, levelTime)
                        if (!snap.isActiveDamage) return@any false
                        val probeX = ecx + dir * 34f
                        probeX >= snap.x - 10f && probeX <= snap.x + snap.width + 10f && abs((e.y + e.height) - snap.y) < 36f
                    }
                    val playerAbove = playerCy < ecy - 45f && absDistX < (if (isMelee) 420f else 220f)
                    val hitPatrolWall = isMelee && absDistX > 90f &&
                        ((dir > 0f && e.x >= e.patrolMaxX - 4f) || (dir < 0f && e.x <= e.patrolMinX + 4f))

                    if (hazardAhead && absDistX < engageRange) {
                        e.vy = -560f
                        e.onGround = false
                        e.jumpTimer = 0.55f
                    } else if (e.jumpTimer <= 0f) {
                        if (playerAbove || hitPatrolWall || (e.kind == EnemyKind.TROLL && absDistX < 280f)) {
                            e.vy = if (playerAbove) -575f else -500f
                            e.onGround = false
                            e.jumpTimer = if (playerAbove) 0.95f else 1.55f + Random.nextFloat() * 0.9f
                        } else {
                            e.jumpTimer = 0.45f
                        }
                    }
                }

                // Carry enemy cleanly if standing on a moving platform
                if (e.onGround) {
                    val ridePlat = platforms.firstOrNull { p ->
                        p.motion != PlatformMotion.STATIC &&
                            abs((e.y + e.height) - (p.y - p.deltaY)) <= 10f &&
                            e.x + e.width - 4f > (p.x - p.deltaX) &&
                            e.x + 4f < (p.x - p.deltaX) + p.width
                    }
                    if (ridePlat != null) {
                        e.x = (e.x + ridePlat.deltaX).coerceIn(14f, level.worldWidth - e.width - 14f)
                        e.y += ridePlat.deltaY
                    }
                }

                e.vy = (e.vy + gravity * dt).coerceAtMost(maxFallSpeed)
                // Allow chasing MELEE enemies to step beyond narrow starting ledges to pursue the player!
                val minBound = if (isMelee && absDistX < engageRange) 14f else e.patrolMinX
                val maxBound = if (isMelee && absDistX < engageRange) (level.worldWidth - e.width - 14f) else e.patrolMaxX
                e.x = (e.x + e.vx * dt).coerceIn(minBound, maxBound)
                val prevBottom = e.y + e.height
                e.y += e.vy * dt
                e.onGround = false
                for (plat in platforms) {
                    val overlapX = e.x + e.width - 4f > plat.x && e.x + 4f < plat.x + plat.width
                    if (overlapX && e.vy >= 0f && prevBottom <= plat.y + 18f && e.y + e.height >= plat.y) {
                        // Drop through one-way ledges when melee is chasing a player well below them
                        val shouldDrop = isMelee && plat.isOneWay && playerCy > ecy + 75f && absDistX < 360f
                        if (!shouldDrop) {
                            if (e.lostFlightFall && e.vy > 180f) {
                                e.lostFlightFall = false
                                spawnSplash(e.x + e.width / 2f, plat.y, 0xFF94A3B8, 10)
                            }
                            e.y = plat.y - e.height
                            e.vy = 0f
                            e.onGround = true
                        }
                    }
                }

                if (e.kind == EnemyKind.EXTREMISTA) {
                    e.shieldActive = (e.animTime % 4.6f) in 2.8f..4.0f
                }
            }

            // Attack firing logic: MELEE throws close-range stickers; RANGED launches hate comments (with Sniper long range & laser telegraph!)
            if (e.kind != EnemyKind.BOSS_REY && e.kind != EnemyKind.MINI_BOSS) {
                val maxAttackRange = when {
                    e.kind == EnemyKind.SNIPER -> 1150f
                    e.attackStyle == EnemyAttackStyle.MELEE -> 165f
                    else -> 560f
                }
                val telegraphWindow = if (e.kind == EnemyKind.SNIPER) 0.95f else 0.35f
                if (totalDist <= maxAttackRange) {
                    e.fireTimer -= dt
                    if (e.fireTimer <= telegraphWindow && e.fireTimer > 0f) {
                        e.telegraphTimer = e.fireTimer
                        if (e.kind == EnemyKind.SNIPER && e.fireTimer > 0.28f) {
                            e.sniperAimX = playerCx
                            e.sniperAimY = playerCy
                        }
                    }
                    if (e.fireTimer <= 0f) {
                        e.telegraphTimer = 0f
                        if (e.attackStyle == EnemyAttackStyle.MELEE) {
                            fireMeleeSticker(e, playerCx, playerCy)
                            e.fireTimer = 1.05f + Random.nextFloat() * 0.40f
                        } else {
                            fireEnemyComment(e, playerCx, playerCy)
                            e.fireTimer = e.kind.fireInterval + Random.nextFloat() * 0.65f
                        }
                    }
                } else {
                    e.telegraphTimer = 0f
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
            val spawnFlyingHelper = Random.nextBoolean()
            val helperKind = if (spawnFlyingHelper) EnemyKind.PROVOCADOR else EnemyKind.TROLL
            val spawnStyle = if (Random.nextBoolean()) EnemyAttackStyle.MELEE else EnemyAttackStyle.RANGED
            val spawnX = if (distX < 0f) boss.x + 120f else boss.x - 60f
            val helper = createEnemy(
                kind = helperKind,
                style = spawnStyle,
                x = spawnX.coerceIn(140f, level.worldWidth - 160f),
                y = if (spawnFlyingHelper) 290f else 470f - helperKind.height,
                patrolMinX = 80f,
                patrolMaxX = level.worldWidth - 100f,
            )
            // Bosses can equip summoned helpers with protections and/or flight objects!
            val chapOrd = if (gameMode == GameMode.INFINITE) (infiniteWave / 2 + 2) else level.chapterId.ordinal
            if (Random.nextFloat() < 0.72f) {
                ItemSimulation.equipItem(helper, ItemCatalog.pickProtectionForChapter(chapOrd))
            }
            if (spawnFlyingHelper || Random.nextFloat() < (0.35f + (boss.bossPhase - 2) * 0.2f)) {
                ItemSimulation.equipItem(helper, ItemCatalog.pickFlightForChapter(chapOrd))
            }
            newSpawns += helper
            spawnFloatingText(boss.x, boss.y - 20f, "¡NUEVO ${helperKind.displayName.uppercase()}!", 0xFFFACC15)

            // Boss also occasionally tosses a spare protection/flight item to an unequipped ally!
            val bonusDelivery = ItemSimulation.pickDelivery(
                source = boss,
                allEnemies = enemies,
                chapterOrdinal = chapOrd,
                infiniteWave = infiniteWave,
                isInfinite = gameMode == GameMode.INFINITE,
            )
            if (bonusDelivery != null) {
                launchThrownItem(boss, bonusDelivery.first, bonusDelivery.second)
            }
        }
    }

    private fun updateMiniBoss(mb: EnemyState, dt: Float, distX: Float, distY: Float) {
        val ratio = mb.hp.toFloat() / mb.maxHp
        mb.bossPhase = if (ratio <= 0.5f) 2 else 1
        val speedMult = if (mb.bossPhase == 2) 1.38f else 1f
        val dir = if (distX >= 0f) 1f else -1f

        // Smooth patrol that subtly pressures the player horizontally
        if (abs(distX) > 260f) {
            mb.vx = dir * mb.kind.speed * speedMult
        } else if (mb.x <= mb.patrolMinX) {
            mb.vx = mb.kind.speed * speedMult
        } else if (mb.x >= mb.patrolMaxX) {
            mb.vx = -mb.kind.speed * speedMult
        } else if (abs(mb.vx) < 10f) {
            mb.vx = -dir * mb.kind.speed * speedMult
        }

        mb.x = (mb.x + mb.vx * dt).coerceIn(mb.patrolMinX, mb.patrolMaxX)
        mb.y = 470f - mb.height - abs(sin(mb.animTime * (2.2f + mb.bossPhase * 0.55f))) * (if (mb.bossPhase == 2) 52f else 26f)

        mb.fireTimer -= dt
        if (mb.fireTimer <= 0.38f && mb.fireTimer > 0f) mb.telegraphTimer = 0.38f
        if (mb.fireTimer <= 0f) {
            mb.telegraphTimer = 0f
            val pcx = player.x + player.width / 2f
            val pcy = player.y + player.height / 2f
            if (hypot(distX, distY) < 190f) {
                // Close-quarters sticker burst!
                fireMeleeSticker(mb, pcx, pcy)
                if (mb.bossPhase == 2) {
                    fireEnemyComment(mb, pcx, pcy, angleOffset = -0.2f, speed = 285f)
                    fireEnemyComment(mb, pcx, pcy, angleOffset = 0.2f, speed = 285f)
                }
            } else {
                val spread = if (mb.bossPhase == 2) listOf(-0.14f, 0.14f) else listOf(0f)
                for (angleOff in spread) {
                    fireEnemyComment(mb, pcx, pcy, angleOff, speed = if (mb.bossPhase == 2) 305f else 270f)
                }
            }
            mb.fireTimer = if (mb.bossPhase == 2) 1.32f else 1.75f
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
        val aimX = if (e.kind == EnemyKind.SNIPER) e.sniperAimX else targetX
        val aimY = if (e.kind == EnemyKind.SNIPER) e.sniperAimY else targetY
        val ang = atan2(aimY - sy, aimX - sx) + angleOffset
        val dx = cos(ang)
        val dy = sin(ang)
        val isSniper = e.kind == EnemyKind.SNIPER
        val isLag = e.kind == EnemyKind.LAGER
        val isBouncer = e.kind == EnemyKind.REBOTADOR
        val effSpeed = when {
            isSniper -> 590f
            isBouncer -> 320f
            isLag -> 285f
            else -> speed
        }
        val line = when (e.kind) {
            EnemyKind.BOSS_REY, EnemyKind.MINI_BOSS, EnemyKind.SNIPER, EnemyKind.LAGER, EnemyKind.REBOTADOR, EnemyKind.TANQUE -> e.kind.lines.random()
            else -> EnemyLines.rangedHateComments.random()
        }
        val maxBubbleW = if (isSniper) 390f else 152f
        val bubbleW = (line.length * (if (isSniper) 7.4f else 8.5f) + 28f).coerceIn(58f, maxBubbleW)
        projectiles += ProjectileState(
            id = nextId++,
            fromPlayer = false,
            x = sx - bubbleW / 2f,
            y = sy - 13f,
            vx = dx * effSpeed,
            vy = dy * effSpeed,
            text = line,
            damage = if (isLag) 0 else 1,
            colorHex = e.kind.accentColorHex,
            textColorHex = if (isSniper || isLag) 0xFFFFFFFF else 0xFF090D12,
            rotationDeg = computeReadableAngleDeg(dx, dy),
            life = if (isBouncer) 5.5f else if (isSniper) 3.4f else 2.8f,
            width = bubbleW,
            bouncesLeft = if (isBouncer) 3 else 0,
            slowSeconds = if (isLag) 3.2f else 0f,
            isSniperShot = isSniper,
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
            if (p.isBoomerang) {
                val pcx = p.x + p.width / 2f
                val pcy = p.y + p.height / 2f
                if (!p.returning) {
                    val dist = hypot(pcx - p.originX, pcy - p.originY)
                    if (dist >= p.maxRange || pcx <= 18f || pcx >= level.worldWidth - 18f || pcy <= 18f || pcy >= level.worldHeight - 18f) {
                        p.returning = true
                        p.hitEnemyIds.clear() // Hit enemies again on the return sweep!
                        p.pierceLeft = 3
                    }
                } else {
                    val targetX = player.x + player.width / 2f
                    val targetY = player.y + player.height * 0.45f
                    val ang = atan2(targetY - pcy, targetX - pcx)
                    val retSpeed = 620f
                    p.vx = cos(ang) * retSpeed
                    p.vy = sin(ang) * retSpeed
                    if (p.life < 2.38f && hypot(targetX - pcx, targetY - pcy) < 34f) {
                        deadProj += p.id
                        continue
                    }
                }
            }

            if (p.isHoming && p.fromPlayer) {
                val pcx = p.x + p.width / 2f
                val pcy = p.y + p.height / 2f
                val target = enemies
                    .filter { it.id !in deadEnemies && it.id !in p.hitEnemyIds && it.hp > 0 }
                    .minByOrNull { e ->
                        hypot((e.x + e.width / 2f) - pcx, (e.y + e.height / 2f) - pcy)
                    }
                if (target != null) {
                    val tx = target.x + target.width / 2f
                    val ty = target.y + target.height / 2f
                    if (hypot(tx - pcx, ty - pcy) <= 580f) {
                        val speed = hypot(p.vx, p.vy).coerceAtLeast(180f)
                        val curAng = atan2(p.vy, p.vx)
                        val wantAng = atan2(ty - pcy, tx - pcx)
                        var diff = wantAng - curAng
                        while (diff > PI.toFloat()) diff -= 2f * PI.toFloat()
                        while (diff < -PI.toFloat()) diff += 2f * PI.toFloat()
                        val maxStep = 5.4f * dt
                        val nextAng = curAng + diff.coerceIn(-maxStep, maxStep)
                        p.vx = cos(nextAng) * speed
                        p.vy = sin(nextAng) * speed
                        p.rotationDeg = computeReadableAngleDeg(p.vx, p.vy)
                    }
                }
            }

            if (p.isGrenade) {
                p.vy += 520f * dt
                p.rotationDeg = computeReadableAngleDeg(p.vx, p.vy)
            }

            p.x += p.vx * dt
            p.y += p.vy * dt
            p.life -= dt

            // Grenade detonates if it impacts a solid floor or platform top while descending
            if (p.isGrenade && p.vy > 0f) {
                val prevBottom = p.y + p.height - p.vy * dt
                var hitSurface = false
                for (plat in platforms) {
                    val ox = p.x + p.width > plat.x && p.x < plat.x + plat.width
                    if (ox && p.y + p.height >= plat.y && prevBottom <= plat.y + 22f) {
                        p.y = plat.y - p.height
                        hitSurface = true
                        break
                    }
                }
                if (hitSurface) {
                    triggerProjectileSplash(p, p.x + p.width / 2f, p.y + p.height, null, deadEnemies)
                    deadProj += p.id
                    continue
                }
            }

            // Rebotador projectiles bounce up to 3 times off walls, ceiling, and platforms!
            if (p.bouncesLeft > 0) {
                var bounced = false
                if (p.x < 6f && p.vx < 0f) {
                    p.x = 6f
                    p.vx = -p.vx
                    bounced = true
                } else if (p.x + p.width > level.worldWidth - 6f && p.vx > 0f) {
                    p.x = level.worldWidth - 6f - p.width
                    p.vx = -p.vx
                    bounced = true
                }
                if (p.y < 12f && p.vy < 0f) {
                    p.y = 12f
                    p.vy = -p.vy
                    bounced = true
                }
                for (plat in platforms) {
                    val ox = p.x + p.width > plat.x && p.x < plat.x + plat.width
                    val prevBottom = p.y + p.height - p.vy * dt
                    if (ox && p.vy > 0f && p.y + p.height >= plat.y && prevBottom <= plat.y + 24f) {
                        p.y = plat.y - p.height
                        p.vy = -p.vy
                        bounced = true
                        break
                    } else if (ox && !plat.isOneWay && p.vy < 0f && p.y <= plat.y + plat.height && p.y - p.vy * dt >= plat.y + plat.height - 20f) {
                        p.y = plat.y + plat.height
                        p.vy = -p.vy
                        bounced = true
                        break
                    }
                }
                if (bounced) {
                    p.bouncesLeft--
                    p.rotationDeg = computeReadableAngleDeg(p.vx, p.vy)
                    spawnSplash(p.x + p.width / 2f, p.y + p.height / 2f, p.colorHex, 6)
                }
            }

            if (p.life <= 0f || p.x < -220f || p.x > level.worldWidth + 220f || p.y < -120f || p.y > level.worldHeight + 100f) {
                deadProj += p.id
                continue
            }

            // Crates & explosive barrels absorb BOTH player and enemy projectiles (unless piercesProps!)
            var consumedByProp = false
            for (prop in props) {
                if (prop.hp <= 0 || prop.exploded) continue
                val propKey = -(prop.id + 1000)
                if (propKey in p.hitEnemyIds) continue
                if (aabbOverlap(p.x, p.y, p.width, p.height, prop.x, prop.y, prop.width, prop.height)) {
                    p.hitEnemyIds += propKey
                    val hx = p.x + p.width / 2f
                    val hy = p.y + p.height / 2f
                    val propDmg = p.damage.coerceAtLeast(1)
                    damageProp(prop, propDmg, hx, hy, p.vx, deadEnemies)
                    if (p.fromPlayer && p.splashRadius > 0f) {
                        triggerProjectileSplash(p, hx, hy, null, deadEnemies, skipPropId = prop.id)
                    }
                    if (!p.piercesProps) {
                        deadProj += p.id
                        consumedByProp = true
                        break
                    }
                }
            }
            if (consumedByProp) continue

            if (p.fromPlayer) {
                var triggeredSplash = false
                for (e in enemies) {
                    if (e.id in deadEnemies || e.id in p.hitEnemyIds) continue
                    val flightExtraH = if (e.flightItem != null && e.flightItem!!.type != EnemyItemType.JETPACK) e.height * 0.62f else 0f
                    if (aabbOverlap(p.x, p.y, p.width, p.height, e.x, e.y - flightExtraH, e.width, e.height + flightExtraH)) {
                        p.hitEnemyIds += e.id
                        shotsHit++

                        val hitX = p.x + p.width / 2f
                        val hitY = p.y + p.height / 2f

                        if (p.splashRadius > 0f && !triggeredSplash) {
                            triggeredSplash = true
                            triggerProjectileSplash(p, hitX, hitY, e.id, deadEnemies)
                            deadProj += p.id
                            break
                        }

                        applyDamageToEnemy(e, p, hitX, hitY, deadEnemies, isSplashHit = false)

                        if (p.chainBouncesLeft > 0) {
                            val nextTarget = findChainBounceTarget(e.id, hitX, hitY, p.hitEnemyIds, deadEnemies)
                            if (nextTarget != null) {
                                p.chainBouncesLeft--
                                val ntx = nextTarget.x + nextTarget.width / 2f
                                val nty = nextTarget.y + nextTarget.height / 2f
                                val spd = hypot(p.vx, p.vy).coerceAtLeast(520f)
                                val ang = atan2(nty - hitY, ntx - hitX)
                                p.vx = cos(ang) * spd
                                p.vy = sin(ang) * spd
                                p.rotationDeg = computeReadableAngleDeg(p.vx, p.vy)
                                p.life = p.life.coerceAtLeast(1.1f)
                                // Allow revisiting nextTarget only if we already hit all nearby foes
                                p.hitEnemyIds.remove(nextTarget.id)
                                spawnSplash(hitX, hitY, p.colorHex, 8)
                                break
                            } else {
                                deadProj += p.id
                                break
                            }
                        } else if (p.pierceLeft > 0) {
                            p.pierceLeft--
                        } else if (!p.isBoomerang) {
                            deadProj += p.id
                            break
                        }
                    }
                }
            } else {
                if (aabbOverlap(p.x + 6f, p.y + 4f, p.width - 12f, p.height - 8f, player.x + 6f, player.y + 6f, player.width - 12f, player.height - 10f)) {
                    if (p.slowSeconds > 0f && p.damage == 0) {
                        // Lager slows the player without removing hearts!
                        player.slowTimer = maxOf(player.slowTimer, p.slowSeconds)
                        spawnSplash(p.x + p.width / 2f, p.y + p.height / 2f, p.colorHex, 10)
                        spawnFloatingText(player.x - 10f, player.y - 20f, "¡LAG! LENTO", p.colorHex, isLarge = true)
                        soundFx.playEmpty()
                    } else {
                        damagePlayer(p.damage, bounceUp = p.isSticker, knockFromX = p.x)
                        spawnSplash(p.x + p.width / 2f, p.y + p.height / 2f, p.colorHex, 8)
                    }
                    deadProj += p.id
                }
            }
        }

        if (deadProj.isNotEmpty()) projectiles.removeAll { it.id in deadProj }
        if (deadEnemies.isNotEmpty()) enemies.removeAll { it.id in deadEnemies }
        props.removeAll { it.hp <= 0 || it.exploded }
    }

    private fun triggerProjectileSplash(
        p: ProjectileState,
        cx: Float,
        cy: Float,
        directEnemyId: Int?,
        deadEnemies: MutableSet<Int>,
        skipPropId: Int? = null,
    ) {
        spawnSplash(cx, cy, p.colorHex, if (p.isGrenade) 26 else 24)
        addShake(0.14f, if (p.isGrenade) 6.5f else 6.0f)
        val propDmg = p.damage.coerceAtLeast(1)
        for (other in props) {
            if (other.id == skipPropId || other.hp <= 0 || other.exploded) continue
            val ox = other.x + other.width / 2f
            val oy = other.y + other.height / 2f
            if (hypot(ox - cx, oy - cy) <= p.splashRadius + other.width * 0.45f) {
                damageProp(other, propDmg, ox, oy, p.vx, deadEnemies)
            }
        }
        for (aoeTarget in enemies) {
            if (aoeTarget.id in deadEnemies) continue
            val tx = aoeTarget.x + aoeTarget.width / 2f
            val ty = aoeTarget.y + aoeTarget.height / 2f
            if (hypot(tx - cx, ty - cy) <= p.splashRadius + aoeTarget.width * 0.45f) {
                applyDamageToEnemy(aoeTarget, p, tx, ty, deadEnemies, isSplashHit = (aoeTarget.id != directEnemyId))
            }
        }
    }

    private fun findChainBounceTarget(
        currentEnemyId: Int,
        hx: Float,
        hy: Float,
        alreadyHit: Set<Int>,
        deadEnemies: Set<Int>,
    ): EnemyState? {
        val aliveOthers = enemies.filter { it.id != currentEnemyId && it.id !in deadEnemies && it.hp > 0 }
        if (aliveOthers.isEmpty()) return null
        val fresh = aliveOthers
            .filter { it.id !in alreadyHit }
            .minByOrNull { hypot((it.x + it.width / 2f) - hx, (it.y + it.height / 2f) - hy) }
        val chosen = fresh ?: aliveOthers.minByOrNull { hypot((it.x + it.width / 2f) - hx, (it.y + it.height / 2f) - hy) }
            ?: return null
        val dist = hypot((chosen.x + chosen.width / 2f) - hx, (chosen.y + chosen.height / 2f) - hy)
        return if (dist <= 440f) chosen else null
    }

    private fun applyDamageToEnemy(
        e: EnemyState,
        p: ProjectileState,
        hitX: Float,
        hitY: Float,
        deadEnemies: MutableSet<Int>,
        isSplashHit: Boolean,
    ) {
        val ammo = p.ammoType
        val blocked = e.shieldActive && ammo?.breaksShield != true && !isSplashHit
        if (blocked) {
            spawnFloatingText(e.x, e.y - 14f, "¡ESCUDO! USA DATO/RAYO", 0xFFFACC15)
            spawnSplash(hitX, hitY, 0xFFA855F7, 6)
            soundFx.playEmpty()
            return
        }

        val effectiveDamage = if (isSplashHit && !p.isGrenade) (p.damage - 1).coerceAtLeast(1) else p.damage
        // Independent hitbox routing: upper flight gear vs body protection vs base enemy HP!
        // REPORTAR pierces armor directly into base HP!
        val hitFlightZone = !isSplashHit && e.flightItem != null && hitY < e.y + e.height * 0.34f
        val targetItem = if (p.piercesArmor) {
            null
        } else {
            when {
                hitFlightZone -> e.flightItem
                e.protection != null -> e.protection
                e.flightItem != null -> e.flightItem
                else -> null
            }
        }

        if (targetItem != null) {
            val itemDamage = effectiveDamage * p.armorDamageMultiplier.coerceAtLeast(1)
            targetItem.hp = (targetItem.hp - itemDamage).coerceAtLeast(0)
            e.hitFlashTimer = 0.12f
            if (p.isGrenade && ammo != null && ammo.stunSeconds > 0f) {
                val stunScale = when (e.kind) {
                    EnemyKind.BOSS_REY -> 0.4f
                    EnemyKind.MINI_BOSS -> 0.6f
                    else -> 1f
                }
                e.stunTimer = maxOf(e.stunTimer, ammo.stunSeconds * stunScale)
            }
            spawnSplash(hitX, hitY, targetItem.type.accentHex, 8)
            soundFx.playHit()

            if (targetItem.hp <= 0) {
                val wasFlight = targetItem.type.slot == ItemSlot.FLIGHT
                val dropCy = if (wasFlight) e.y - 6f else e.y + e.height * 0.25f
                ItemSimulation.addDroppedItem(
                    droppedItems = droppedItems,
                    type = targetItem.type,
                    cx = e.x + e.width / 2f,
                    cy = dropCy,
                    size = if (wasFlight) e.width * 0.88f else e.width * 0.82f,
                    facingRight = e.facingRight,
                    impactVx = p.vx,
                )
                if (wasFlight) {
                    e.flightItem = null
                    e.lostFlightFall = true
                    e.vy = -120f
                    spawnFloatingText(e.x, e.y - 22f, "¡SIN ${targetItem.type.shortName}!", 0xFF2DD4BF, isLarge = true)
                } else {
                    e.protection = null
                    spawnFloatingText(e.x, e.y - 22f, "¡${targetItem.type.shortName} ROTO!", 0xFFFACC15, isLarge = true)
                }
                val waterReward = targetItem.type.waterDropOnBreak
                if (waterReward > 0) {
                    player.water = (player.water + waterReward).coerceAtMost(player.maxWater)
                    spawnFloatingText(player.x, player.y - 26f, "+${waterReward}L", 0xFF38BDF8)
                }
                addShake(0.10f, 4.2f)
                soundFx.playEnemyKo()
            } else {
                val pct = (targetItem.ratio * 100f).toInt()
                spawnFloatingText(e.x + e.width * 0.2f, e.y - 12f, "-$itemDamage ($pct%)", targetItem.type.accentHex)
            }
        } else {
            e.hp -= effectiveDamage
            e.hitFlashTimer = 0.14f
            if (ammo != null && ammo.stunSeconds > 0f) {
                val stunScale = when (e.kind) {
                    EnemyKind.BOSS_REY -> 0.4f
                    EnemyKind.MINI_BOSS -> 0.6f
                    else -> 1f
                }
                e.stunTimer = maxOf(e.stunTimer, ammo.stunSeconds * stunScale)
            }
            if (e.kind != EnemyKind.BOSS_REY && e.kind != EnemyKind.MINI_BOSS) {
                val dir = if (p.vx >= 0f) 1f else -1f
                e.x = (e.x + dir * (ammo?.knockback ?: 100f) * 0.08f).coerceIn(e.patrolMinX, e.patrolMaxX)
            }

            spawnSplash(hitX, hitY, p.colorHex, 9)
            val hitTag = if (ammo?.hitTag != null && !isSplashHit) {
                if (ammo == AmmoType.SILENCIO) ammo.hitTag else "-$effectiveDamage ${ammo.hitTag}"
            } else {
                "-$effectiveDamage"
            }
            spawnFloatingText(e.x + e.width * 0.25f, e.y - 10f, hitTag, p.colorHex)
            soundFx.playHit()
            checkBossHalfHpHeart(e)
        }

        if (e.hp <= 0 && e.id !in deadEnemies) {
            handleEnemyDefeated(e, p.vx, p.vy, deadEnemies)
        }
    }

    private fun checkBossHalfHpHeart(e: EnemyState) {
        if (e.bossHalfHpHeartDropped) return
        if (e.kind != EnemyKind.BOSS_REY && e.kind != EnemyKind.MINI_BOSS) return
        if (e.hp > 0 && e.hp <= e.maxHp / 2) {
            e.bossHalfHpHeartDropped = true
            spawnHeartPickup(e.x + e.width / 2f, e.y + 8f, if (player.x > e.x) 95f else -95f)
            spawnFloatingText(e.x, e.y - 28f, "¡SUELTA UN CORAZÓN!", 0xFFFB7185, isLarge = true)
        }
    }

    private fun handleEnemyDefeated(
        e: EnemyState,
        impactVx: Float,
        impactVy: Float,
        deadEnemies: MutableSet<Int>,
    ) {
        deadEnemies += e.id
        e.protection?.let { ItemSimulation.addDroppedItem(droppedItems, it.type, e.x + e.width / 2f, e.y + 8f, e.width * 0.8f, e.facingRight, impactVx) }
        e.flightItem?.let { ItemSimulation.addDroppedItem(droppedItems, it.type, e.x + e.width / 2f, e.y - 8f, e.width * 0.85f, e.facingRight, impactVx) }
        if (e.carriesSupplyBox) {
            ItemSimulation.addDroppedItem(droppedItems, EnemyItemType.CAJA_PROTECCIONES, e.x + e.width / 2f, e.y + e.height * 0.4f, 44f, e.facingRight, impactVx)
        }

        // Chance to drop a collectible heart that falls off the map if ignored
        val heartDropChance = when {
            e.kind == EnemyKind.BOSS_REY -> 1.0f
            e.kind == EnemyKind.MINI_BOSS -> 0.85f
            e.carriesSupplyBox -> 0.36f
            e.kind == EnemyKind.TANQUE || e.kind == EnemyKind.SNIPER -> 0.30f
            else -> 0.22f
        }
        if (Random.nextFloat() < heartDropChance) {
            spawnHeartPickup(e.x + e.width / 2f, e.y + e.height * 0.35f, impactVx * 0.25f)
        }

        score += e.kind.scoreValue
        val coinDrop = when (e.kind) {
            EnemyKind.BOSS_REY -> 5
            EnemyKind.MINI_BOSS -> 2
            else -> 1
        }
        awardCoins(coinDrop, e.x + e.width * 0.35f, e.y - 38f, "+$coinDrop MONEDA${if (coinDrop > 1) "S" else ""}")
        val isHeavy = e.kind == EnemyKind.BOSS_REY || e.kind == EnemyKind.MINI_BOSS
        hitStopTimer = when (e.kind) {
            EnemyKind.BOSS_REY -> 0.18f
            EnemyKind.MINI_BOSS -> 0.12f
            else -> 0.04f
        }
        addShake(
            if (e.kind == EnemyKind.BOSS_REY) 0.4f else if (e.kind == EnemyKind.MINI_BOSS) 0.28f else 0.14f,
            if (e.kind == EnemyKind.BOSS_REY) 10f else if (e.kind == EnemyKind.MINI_BOSS) 8f else 5f,
        )
        spawnSplash(e.x + e.width / 2f, e.y + e.height / 2f, e.kind.accentColorHex, if (isHeavy) 30 else 18)
        if (ragdollEnabled) {
            spawnRagdoll(e, impactVx, impactVy)
        }
        val koText = when (e.kind) {
            EnemyKind.BOSS_REY -> "¡DERROTADO!"
            EnemyKind.MINI_BOSS -> "¡SUB-JEFE VENCIDO!"
            else -> "+${e.kind.scoreValue}"
        }
        spawnFloatingText(
            e.x,
            e.y - 22f,
            koText,
            0xFF22C55E,
            isLarge = true,
        )
        soundFx.playEnemyKo()
    }

    private fun spawnHeartPickup(cx: Float, cy: Float, baseVx: Float = 0f) {
        val scatter = baseVx.coerceIn(-90f, 90f) + (Random.nextFloat() - 0.5f) * 90f
        heartPickups += HeartPickup(
            id = nextId++,
            x = cx,
            y = cy,
            vx = scatter,
            vy = -285f - Random.nextFloat() * 75f,
        )
    }

    private fun updateHeartPickups(dt: Float) {
        val it = heartPickups.iterator()
        val grav = 1020f
        while (it.hasNext()) {
            val h = it.next()
            h.animTime += dt
            val prevBottom = h.y + h.size * 0.45f

            if (!h.onGround || h.fallingOff) {
                h.vy = (h.vy + grav * dt).coerceAtMost(840f)
                h.x += h.vx * dt
                h.y += h.vy * dt
            } else {
                h.restTimer -= dt
                if (h.restTimer <= 0f) {
                    h.fallingOff = true
                    h.onGround = false
                    h.vy = -140f
                    h.vx = (if (Random.nextBoolean()) 1f else -1f) * 65f
                }
            }

            if (!h.fallingOff && !h.onGround && h.vy > 0f) {
                for (plat in platforms) {
                    val ox = h.x + h.size * 0.35f > plat.x && h.x - h.size * 0.35f < plat.x + plat.width
                    if (ox && prevBottom <= plat.y + 18f && h.y + h.size * 0.45f >= plat.y) {
                        h.y = plat.y - h.size * 0.45f
                        if (h.bouncesLeft > 0 && abs(h.vy) > 140f) {
                            h.vy = -h.vy * 0.38f
                            h.vx *= 0.6f
                            h.bouncesLeft--
                        } else {
                            h.vy = 0f
                            h.vx = 0f
                            h.onGround = true
                        }
                        break
                    }
                }
            }

            // Player must pass over the heart to collect it
            val pad = 8f
            val picked = aabbOverlap(
                player.x - pad, player.y - pad, player.width + pad * 2f, player.height + pad * 2f,
                h.x - h.size * 0.5f, h.y - h.size * 0.5f, h.size, h.size,
            )
            if (picked) {
                if (player.hp < player.maxHp) {
                    player.hp = (player.hp + 1).coerceAtMost(player.maxHp)
                    spawnFloatingText(h.x - 10f, h.y - 16f, "+1 ❤", 0xFFF43F5E, isLarge = true)
                } else {
                    score += 25
                    spawnFloatingText(h.x - 14f, h.y - 16f, "+25 PTS", 0xFFFACC15)
                }
                spawnSplash(h.x, h.y, 0xFFFB7185, 10)
                soundFx.playReload()
                it.remove()
                continue
            }

            if (h.y > level.worldHeight + 130f) {
                it.remove()
            }
        }
    }

    private fun updatePropTimers(dt: Float) {
        for (prop in props) {
            if (prop.hitFlashTimer > 0f) {
                prop.hitFlashTimer = (prop.hitFlashTimer - dt).coerceAtLeast(0f)
            }
        }
    }

    private fun damageProp(
        prop: LevelProp,
        amount: Int,
        hitX: Float,
        hitY: Float,
        impactVx: Float,
        deadEnemies: MutableSet<Int>,
    ) {
        if (prop.hp <= 0 || prop.exploded) return
        prop.hp = (prop.hp - amount).coerceAtLeast(0)
        prop.hitFlashTimer = 0.12f
        if (prop.type == PropType.CRATE) {
            spawnSplash(hitX, hitY, 0xFFD97706, 6)
            soundFx.playHit()
            if (prop.hp <= 0) {
                spawnSplash(prop.x + prop.width / 2f, prop.y + prop.height / 2f, 0xFF92400E, 14)
                spawnFloatingText(prop.x, prop.y - 10f, "¡CRACK!", 0xFFFACC15)
                addShake(0.08f, 3.0f)
                soundFx.playEnemyKo()
            }
        } else {
            spawnSplash(hitX, hitY, 0xFFF97316, 7)
            soundFx.playHit()
            if (prop.hp <= 0) {
                explodeBarrel(prop, impactVx, deadEnemies)
            }
        }
    }

    private fun explodeBarrel(
        barrel: LevelProp,
        impactVx: Float,
        deadEnemies: MutableSet<Int>,
    ) {
        if (barrel.exploded) return
        barrel.exploded = true
        barrel.hp = 0

        val bcx = barrel.x + barrel.width / 2f
        val bcy = barrel.y + barrel.height / 2f
        val blastRadius = 155f

        spawnSplash(bcx, bcy, 0xFFFF5722, 26)
        spawnSplash(bcx, bcy, 0xFFFACC15, 16)
        spawnFloatingText(bcx - 24f, bcy - 34f, "¡BOOM!", 0xFFFACC15, isLarge = true)
        addShake(0.32f, 9.5f)
        soundFx.playPlayerHurt()
        soundFx.playEnemyKo()

        // Damage enemies within blast radius
        for (e in enemies) {
            if (e.id in deadEnemies || e.hp <= 0) continue
            val ecx = e.x + e.width / 2f
            val ecy = e.y + e.height / 2f
            val dist = hypot(ecx - bcx, ecy - bcy)
            if (dist <= blastRadius + e.width * 0.4f) {
                val pushDir = if (ecx >= bcx) 1f else -1f
                e.hp -= 6
                e.hitFlashTimer = 0.22f
                e.stunTimer = maxOf(e.stunTimer, 0.45f)
                spawnSplash(ecx, ecy, 0xFFF97316, 10)
                spawnFloatingText(e.x + e.width * 0.2f, e.y - 12f, "-6 BOOM", 0xFFFB923C)
                checkBossHalfHpHeart(e)
                if (e.hp <= 0) {
                    handleEnemyDefeated(e, pushDir * 240f + impactVx * 0.2f, -190f, deadEnemies)
                }
            }
        }

        // Damage player within blast radius
        val pcx = player.x + player.width / 2f
        val pcy = player.y + player.height / 2f
        if (hypot(pcx - bcx, pcy - bcy) <= blastRadius * 0.92f) {
            damagePlayer(1, bounceUp = true, knockFromX = bcx)
            spawnFloatingText(player.x + 4f, player.y - 18f, "¡EXPLOSIÓN!", 0xFFEF4444, isLarge = true)
        }

        // Chain-react nearby barrels & shatter nearby crates
        val chainTargets = props.filter { other ->
            other.id != barrel.id && !other.exploded && other.hp > 0 &&
                hypot((other.x + other.width / 2f) - bcx, (other.y + other.height / 2f) - bcy) <= blastRadius
        }
        for (other in chainTargets) {
            if (other.type == PropType.EXPLOSIVE_BARREL) {
                explodeBarrel(other, if (other.x >= barrel.x) 140f else -140f, deadEnemies)
            } else {
                damageProp(other, 6, other.x + other.width / 2f, other.y + other.height / 2f, 0f, deadEnemies)
            }
        }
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
                val waveCoins = infiniteWave * 5
                awardCoins(waveCoins, player.x - 10f, player.y - 44f, "+$waveCoins MONEDAS")
                player.hp = (player.hp + 2).coerceAtMost(player.maxHp)
                waveTransitionTimer = 1.6f
                spawnSplash(player.x + player.width / 2f, player.y + 20f, 0xFFFACC15, 18)
                spawnFloatingText(player.x - 28f, player.y - 24f, "OLEADA $infiniteWave LISTA! +2 ❤", 0xFF22C55E, isLarge = true)
                soundFx.playVictory()
            } else if (levelClearDelay <= 0f) {
                levelClearDelay = 0.85f
                pendingVictory = currentLevelIndex == LevelCatalog.levels.lastIndex
                spawnSplash(player.x + player.width / 2f, player.y + 20f, 0xFFFACC15, 22)
                soundFx.playVictory()
            }
            return
        }

        val minCost = (equippedWeapons.ifEmpty { AmmoType.defaultEquipped }).minOf { it.waterCost }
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
        val chapter = ChapterCatalog.chapterForLevel(currentLevelIndex)
        val isWorldCompleted = currentLevelIndex == chapter.startIndex + chapter.count - 1
        if (isWorldCompleted) {
            awardCoins(10, player.x, player.y - 48f, "+10 MONEDAS · MUNDO!")
        }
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

        updateRagdollPieces(dt)
        ItemSimulation.updateDroppedItems(droppedItems, platforms, level.worldHeight, dt)
        ItemSimulation.updateThrownItems(
            thrownItems = thrownItems,
            enemies = enemies,
            dt = dt,
            onEquip = { target, itemType ->
                ItemSimulation.equipItem(target, itemType)
                spawnSplash(target.x + target.width / 2f, target.y + target.height * 0.3f, itemType.accentHex, 12)
                spawnFloatingText(target.x, target.y - 22f, "+${itemType.shortName}!", itemType.accentHex, isLarge = true)
                soundFx.playReload()
            },
            onSplash = { sx, sy, c, cnt -> spawnSplash(sx, sy, c, cnt) },
        )
    }

    private fun launchThrownItem(source: EnemyState, target: EnemyState, itemType: EnemyItemType) {
        val sx = source.x + source.width / 2f
        val sy = source.y + source.height * 0.2f
        thrownItems += ThrownItemProjectile(
            id = nextId++,
            itemType = itemType,
            targetEnemyId = target.id,
            startX = sx,
            startY = sy,
            x = sx,
            y = sy,
            targetFallbackX = target.x + target.width / 2f,
            targetFallbackY = target.y + target.height * 0.35f,
        )
        spawnSplash(sx, sy, 0xFFFACC15, 8)
        spawnFloatingText(sx - 18f, sy - 18f, "¡${itemType.shortName}!", 0xFFFACC15)
    }

    private fun spawnRagdoll(e: EnemyState, impactVx: Float, impactVy: Float) {
        val cx = e.x + e.width / 2f
        val cy = e.y + e.height / 2f
        val isBoss = e.kind == EnemyKind.BOSS_REY
        val isMiniBoss = e.kind == EnemyKind.MINI_BOSS
        val pieceSize = if (isBoss || isMiniBoss) e.width * 0.46f else e.width * 0.48f
        val knockDir = if (impactVx >= 0f) 1f else -1f
        val ringColor = when {
            isBoss -> 0xFFFACC15
            isMiniBoss -> 0xFF22D3EE
            e.kind == EnemyKind.SNIPER || e.kind == EnemyKind.REBOTADOR || e.kind == EnemyKind.LAGER || e.kind == EnemyKind.TANQUE -> e.kind.accentColorHex
            e.attackStyle == EnemyAttackStyle.MELEE -> 0xFFFB923C
            else -> 0xFF60A5FA
        }

        // 4 sliced avatar quadrants bouncing like a broken crate
        val offsets = arrayOf(
            -pieceSize * 0.45f to -pieceSize * 0.45f, // TL
            pieceSize * 0.45f to -pieceSize * 0.45f,  // TR
            -pieceSize * 0.45f to pieceSize * 0.45f,  // BL
            pieceSize * 0.45f to pieceSize * 0.45f,   // BR
        )
        for (q in 0..3) {
            val (ox, oy) = offsets[q]
            val spreadX = (if (q % 2 == 0) -1f else 1f) * (80f + Random.nextFloat() * 110f)
            ragdollPieces += RagdollPiece(
                x = cx + ox,
                y = cy + oy,
                vx = spreadX + knockDir * (75f + Random.nextFloat() * 90f),
                vy = -210f - Random.nextFloat() * 165f + (impactVy * 0.12f).coerceIn(-80f, 40f),
                size = pieceSize,
                rotationDeg = (Random.nextFloat() - 0.5f) * 30f,
                angularVel = (if (q % 2 == 0) -1f else 1f) * (240f + Random.nextFloat() * 260f),
                colorHex = ringColor,
                avatarIndex = e.avatarIndex,
                quadrant = q,
                isShard = false,
                bouncesLeft = if (isBoss) 2 else 1 + Random.nextInt(2),
                life = 3.2f,
                maxLife = 3.2f,
            )
        }

        // Outer ring shards
        val shardCount = if (isBoss) 7 else if (isMiniBoss) 6 else 4
        repeat(shardCount) { i ->
            val ang = (i.toFloat() / shardCount) * 2f * PI.toFloat() + Random.nextFloat() * 0.5f
            val spd = 110f + Random.nextFloat() * 150f
            ragdollPieces += RagdollPiece(
                x = cx,
                y = cy,
                vx = cos(ang) * spd + knockDir * 60f,
                vy = sin(ang) * spd - 170f,
                size = if (isBoss) 16f else if (isMiniBoss) 14f else 11f,
                rotationDeg = Random.nextFloat() * 360f,
                angularVel = (if (Random.nextBoolean()) 1f else -1f) * (320f + Random.nextFloat() * 360f),
                colorHex = if (i % 2 == 0) ringColor else 0xFFFFFFFF,
                avatarIndex = e.avatarIndex,
                quadrant = 0,
                isShard = true,
                bouncesLeft = 1,
                life = 2.6f,
                maxLife = 2.6f,
            )
        }

        // Boss tumbling golden crown / Mini-Boss cyan mini-crown
        if (isBoss || isMiniBoss) {
            ragdollPieces += RagdollPiece(
                x = cx,
                y = e.y + 4f,
                vx = knockDir * 95f,
                vy = -340f,
                size = if (isBoss) 52f else 38f,
                rotationDeg = 0f,
                angularVel = -260f * knockDir,
                colorHex = if (isBoss) 0xFFFACC15 else 0xFF22D3EE,
                avatarIndex = e.avatarIndex,
                quadrant = 0,
                isCrown = true,
                bouncesLeft = 2,
                life = 3.8f,
                maxLife = 3.8f,
            )
        }
    }

    private fun updateRagdollPieces(dt: Float) {
        val it = ragdollPieces.iterator()
        val ragGravity = 1080f
        while (it.hasNext()) {
            val rp = it.next()
            val prevBottom = rp.y + rp.size * 0.5f
            rp.vy = (rp.vy + ragGravity * dt).coerceAtMost(860f)
            rp.x += rp.vx * dt
            rp.y += rp.vy * dt
            rp.rotationDeg += rp.angularVel * dt
            rp.life -= dt

            // Once bounces are spent or lifetime crosses the settle window, fall right through the map!
            if (rp.life < rp.maxLife - 1.55f) {
                rp.fallingOff = true
            }

            if (!rp.fallingOff && rp.vy > 0f) {
                for (plat in platforms) {
                    val overlapX = rp.x + rp.size * 0.3f > plat.x && rp.x - rp.size * 0.3f < plat.x + plat.width
                    if (overlapX && prevBottom <= plat.y + 18f && rp.y + rp.size * 0.5f >= plat.y) {
                        if (rp.bouncesLeft > 0) {
                            rp.y = plat.y - rp.size * 0.5f
                            rp.vy = -rp.vy * (0.42f + Random.nextFloat() * 0.16f)
                            rp.vx *= 0.72f
                            rp.angularVel *= -0.78f
                            rp.bouncesLeft--
                            if (rp.bouncesLeft <= 0) {
                                // Final tiny hop then tumble off the bottom of the map
                                rp.vy = -140f
                                rp.fallingOff = true
                            }
                        } else {
                            rp.fallingOff = true
                        }
                        break
                    }
                }
            }

            if (rp.life <= 0f || rp.y > level.worldHeight + 160f) {
                it.remove()
            }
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
