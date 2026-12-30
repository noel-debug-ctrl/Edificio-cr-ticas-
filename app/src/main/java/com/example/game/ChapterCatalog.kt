package com.example.game

import kotlin.math.PI
import kotlin.random.Random

data class ChapterInfo(
    val id: ChapterId,
    val displayName: String,
    val subtitle: String,
    val theme: LevelTheme,
    val bossTitle: String,
    val bossAvatarIndex: Int,
    val bossBonusHp: Int,
    val miniBossTitle: String? = null,
    val miniBossAvatarIndex: Int = 0,
    val miniBossBonusHp: Int = 0,
    val startIndex: Int,
    val count: Int,
    val hazardLabels: List<String>,
)

/**
 * Defines Tutorial (5 existing levels) + 10 social chapters × 10 levels each = 105 total levels.
 * All 10 social chapters include a Mini-Boss at Level 5 and a Final Boss at Level 10.
 * Standard levels cycle through 4 distinct multi-tier urban platform architectures (all reachable, step <= 94f).
 */
object ChapterCatalog {

    val chapters: List<ChapterInfo> = listOf(
        ChapterInfo(
            id = ChapterId.TUTORIAL,
            displayName = "Tutorial",
            subtitle = "Aprende a disparar y cuidar el agua",
            theme = LevelTheme.COMMENTS,
            bossTitle = "EL REY DE LOS COMENTARIOS",
            bossAvatarIndex = 6,
            bossBonusHp = 0,
            startIndex = 0,
            count = 5,
            hazardLabels = listOf("HILO", "FLAME", "BAIT"),
        ),
        ChapterInfo(
            id = ChapterId.FACEBOOK,
            displayName = "Facebook",
            subtitle = "Cadenas, tíos y piolines en grupo",
            theme = LevelTheme.FACEBOOK,
            bossTitle = "EL TÍO DEL PIOLÍN SUPREMO",
            bossAvatarIndex = 22,
            bossBonusHp = 10,
            miniBossTitle = "EL DE LA PAPELERÍA",
            miniBossAvatarIndex = 70,
            miniBossBonusHp = 0,
            startIndex = 5,
            count = 10,
            hazardLabels = listOf("CADENA", "PIOLÍN", "AMÉN", "FAKE"),
        ),
        ChapterInfo(
            id = ChapterId.YOUTUBE,
            displayName = "YouTube",
            subtitle = "Clickbait, intros eternas y spoilers",
            theme = LevelTheme.YOUTUBE,
            bossTitle = "EL REY DEL CLICKBAIT",
            bossAvatarIndex = 47,
            bossBonusHp = 20,
            miniBossTitle = "OPPEN DEL HILO",
            miniBossAvatarIndex = 68,
            miniBossBonusHp = 4,
            startIndex = 15,
            count = 10,
            hazardLabels = listOf("CLICK", "SPOILER", "INTRO", "ANUNCIO"),
        ),
        ChapterInfo(
            id = ChapterId.INSTAGRAM,
            displayName = "Instagram",
            subtitle = "Filtros imposibles y poses de lujo",
            theme = LevelTheme.INSTAGRAM,
            bossTitle = "EL FILTRO DE ORO",
            bossAvatarIndex = 24,
            bossBonusHp = 28,
            miniBossTitle = "¿QUIÉN ES ÉL?",
            miniBossAvatarIndex = 69,
            miniBossBonusHp = 8,
            startIndex = 25,
            count = 10,
            hazardLabels = listOf("FILTRO", "REEL", "DRAMA", "VISTO"),
        ),
        ChapterInfo(
            id = ChapterId.TIKTOK,
            displayName = "TikTok",
            subtitle = "Audios acelerados y puro algoritmo",
            theme = LevelTheme.TIKTOK,
            bossTitle = "EL ALGORITMO BAILARÍN",
            bossAvatarIndex = 63,
            bossBonusHp = 36,
            miniBossTitle = "ESCRITOR DE FUEGO",
            miniBossAvatarIndex = 73,
            miniBossBonusHp = 12,
            startIndex = 35,
            count = 10,
            hazardLabels = listOf("POV", "BAILE", "LIVE", "TREND"),
        ),
        ChapterInfo(
            id = ChapterId.TWITTER,
            displayName = "Twitter",
            subtitle = "Hilos infinitos, ratios y debates",
            theme = LevelTheme.TWITTER,
            bossTitle = "EL HILO INFINITO",
            bossAvatarIndex = 59,
            bossBonusHp = 46,
            miniBossTitle = "MENTE GIGACHAD",
            miniBossAvatarIndex = 48,
            miniBossBonusHp = 16,
            startIndex = 45,
            count = 10,
            hazardLabels = listOf("HILO", "RATIO", "FUNA", "CITA"),
        ),
        ChapterInfo(
            id = ChapterId.REDDIT,
            displayName = "Reddit",
            subtitle = "Subreddits, karma y flechas arriba",
            theme = LevelTheme.REDDIT,
            bossTitle = "EL RICKROLL SUPREMO",
            bossAvatarIndex = 44,
            bossBonusHp = 52,
            miniBossTitle = "LOS DE INFORMÁTICA",
            miniBossAvatarIndex = 54,
            miniBossBonusHp = 20,
            startIndex = 55,
            count = 10,
            hazardLabels = listOf("KARMA", "MOD", "REPOST", "BAJA"),
        ),
        ChapterInfo(
            id = ChapterId.THREADS,
            displayName = "Threads",
            subtitle = "Hilos minimalistas y opiniones calientes",
            theme = LevelTheme.THREADS,
            bossTitle = "VILLANO DRAMÁTICO",
            bossAvatarIndex = 67,
            bossBonusHp = 58,
            miniBossTitle = "RAYOS DEL 14",
            miniBossAvatarIndex = 58,
            miniBossBonusHp = 22,
            startIndex = 65,
            count = 10,
            hazardLabels = listOf("CITA", "HILO", "DRAMA", "ECO"),
        ),
        ChapterInfo(
            id = ChapterId.DISCORD,
            displayName = "Discord",
            subtitle = "Llamadas de voz, bots y pings @everyone",
            theme = LevelTheme.DISCORD,
            bossTitle = "ROBLOX FACHERO",
            bossAvatarIndex = 46,
            bossBonusHp = 64,
            miniBossTitle = "CUBO DE SALTOS",
            miniBossAvatarIndex = 57,
            miniBossBonusHp = 24,
            startIndex = 75,
            count = 10,
            hazardLabels = listOf("PING", "MUTE", "BAN", "LAG"),
        ),
        ChapterInfo(
            id = ChapterId.WHATSAPP,
            displayName = "WhatsApp",
            subtitle = "Grupos familiares, audios largos y stickers",
            theme = LevelTheme.WHATSAPP,
            bossTitle = "TURNO NOCTURNO",
            bossAvatarIndex = 81,
            bossBonusHp = 70,
            miniBossTitle = "ESPONJA SIN CAFÉ",
            miniBossAvatarIndex = 77,
            miniBossBonusHp = 26,
            startIndex = 85,
            count = 10,
            hazardLabels = listOf("AUDIO", "VISTO", "REENVÍO", "STIKR"),
        ),
        ChapterInfo(
            id = ChapterId.SNAPCHAT,
            displayName = "Snapchat",
            subtitle = "Rachas de fuego, filtros y snaps fugaces",
            theme = LevelTheme.SNAPCHAT,
            bossTitle = "FURIA DEL 14",
            bossAvatarIndex = 62,
            bossBonusHp = 78,
            miniBossTitle = "FILTRO ANCHO",
            miniBossAvatarIndex = 49,
            miniBossBonusHp = 28,
            startIndex = 95,
            count = 10,
            hazardLabels = listOf("RACHA", "FLASH", "SNAP", "CAPTURA"),
        ),
    )

    private val chapterTitles: Map<ChapterId, List<String>> = mapOf(
        ChapterId.FACEBOOK to listOf(
            "Muro de los Tíos", "Grupo Vecinal", "Cadena de Buenas Noches", "Marketplace Raro",
            "El de la Papelería", "Reacción Me Enoja", "Estado Críptico", "Evento Sin Ir",
            "Comentario de Abuela", "Piolín Supremo",
        ),
        ChapterId.YOUTUBE to listOf(
            "Primera Parte", "Miniatura Roja", "Botón de Campana", "Directo con Lag",
            "Oppen del Hilo", "Video de 40 Min", "Patrocinador Eterno", "Spoiler en Título",
            "Caja de Comentarios", "Rey del Clickbait",
        ),
        ChapterId.INSTAGRAM to listOf(
            "Historia con Filtro", "Reel Repetido", "Foto Frente al Espejo", "Nota Misteriosa",
            "¿Quién Es Él?", "Mejores Amigos", "Directo Vacío", "Etiqueta Accidental",
            "Feed Perfecto", "El Filtro de Oro",
        ),
        ChapterId.TIKTOK to listOf(
            "Para Ti a las 3 AM", "Audio Acelerado", "POV Genérico", "Dúo Incómodo",
            "Escritor de Fuego", "Live Infinito", "Storytime Parte 8", "Transición Fallida",
            "Bucle Brainrot", "Algoritmo Bailarín",
        ),
        ChapterId.TWITTER to listOf(
            "Tuit de Madrugada", "Hilo de 42 Partes", "Cita con Burla", "Tendencia Falsa",
            "Mente Gigachad", "Debate de Café", "Community Note", "Respuesta Borrada",
            "Tormenta de Ratios", "El Hilo Infinito",
        ),
        ChapterId.REDDIT to listOf(
            "Primer Post", "Subreddit Oculto", "Lluvia de Downvotes", "AMA Caótico",
            "Los de Informática", "Regla Número 4", "Repost Eterno", "Karma Farm",
            "Mod en Descanso", "El Rickroll Supremo",
        ),
        ChapterId.THREADS to listOf(
            "Lazo Inaugural", "Opinión Polémica", "Respuesta en Cadena", "Feed Blanco y Negro",
            "Rayos del 14", "Cita Silenciosa", "Debate Minimalista", "Eco de Algoritmos",
            "Hilo Sin Fin", "Villano Dramático",
        ),
        ChapterId.DISCORD to listOf(
            "Canal #general", "Bot de Música", "Llamada con Eco", "Ping @everyone",
            "Cubo de Saltos", "Rol Sin Permisos", "Meme en #random", "Modo Lento",
            "Directo con Lag", "Roblox Fachero",
        ),
        ChapterId.WHATSAPP to listOf(
            "Grupo de la Familia", "Audio de 7 Min", "Reenviado Muchas Veces", "Doble Check Azul",
            "Esponja Sin Café", "Sticker en Cadena", "Estado con Frase", "Llamada Sin Querer",
            "Mensaje Eliminado", "Turno Nocturno",
        ),
        ChapterId.SNAPCHAT to listOf(
            "Snap Borroso", "Filtro de Perrito", "Mapa Nocturno", "Racha en Peligro",
            "Filtro Ancho", "Captura Delatada", "Historia Privada", "Flash a las 2 AM",
            "Fuego x365", "Furia del 14",
        ),
    )

    fun infoFor(id: ChapterId): ChapterInfo = chapters.first { it.id == id }

    fun chapterForLevel(levelIndex: Int): ChapterInfo =
        chapters.firstOrNull { levelIndex in it.startIndex until (it.startIndex + it.count) } ?: chapters.first()

    fun buildAllLevels(tutorialLevels: List<LevelDefinition>): List<LevelDefinition> {
        val result = mutableListOf<LevelDefinition>()
        tutorialLevels.forEachIndexed { idx, lvl ->
            result += lvl.copy(
                index = idx,
                chapterId = ChapterId.TUTORIAL,
                levelInChapter = idx + 1,
                bossTitle = "EL REY DE LOS COMENTARIOS",
                bossAvatarIndex = 6,
                bossBonusHp = 0,
            )
        }
        chapters.drop(1).forEach { chapter ->
            for (local in 1..chapter.count) {
                val globalIndex = chapter.startIndex + (local - 1)
                result += when {
                    local == chapter.count -> buildBossLevel(chapter, globalIndex, local)
                    local == 5 && chapter.miniBossTitle != null -> buildMiniBossLevel(chapter, globalIndex, local)
                    else -> buildStandardLevel(chapter, globalIndex, local)
                }
            }
        }
        return result
    }

    private fun buildStandardLevel(chapter: ChapterInfo, globalIndex: Int, local: Int): LevelDefinition {
        val rng = Random(globalIndex * 997 + 131)
        val titleSuffix = chapterTitles[chapter.id]?.getOrNull(local - 1) ?: "Zona $local"
        val worldWidth = 1900f + local * 95f + (chapter.id.ordinal.coerceAtMost(7) * 45f)

        val platforms = mutableListOf(
            Platform(0f, 470f, worldWidth, 70f),
        )
        val hazards = mutableListOf<Hazard>()
        val tanks = mutableListOf<WaterTank>()
        val spawns = mutableListOf<EnemySpawn>()

        // Rotate between 4 varied platform architectures so every level feels distinct!
        val layoutStyle = (local + chapter.id.ordinal) % 4
        var cursorX = 165f
        var seg = 0
        while (cursorX < worldWidth - 260f) {
            when (layoutStyle) {
                0 -> {
                    // Double-decker urban balcony towers (low deck + high sniper deck)
                    val w = 210f + rng.nextInt(3) * 20f
                    platforms += Platform(cursorX, 382f, w, 22f, isOneWay = true)
                    if (seg % 2 == 0) {
                        platforms += Platform(cursorX + 26f, 290f, w - 52f, 20f, isOneWay = true)
                    } else {
                        platforms += Platform(cursorX + 18f, 205f, 110f, 18f, isOneWay = true)
                    }
                    if (seg % 2 == 1) {
                        hazards += createChapterHazard(cursorX + 35f, 115f, chapter.hazardLabels[rng.nextInt(chapter.hazardLabels.size)], seg, chapter.id.ordinal, local)
                    }
                    cursorX += w + 88f
                }
                1 -> {
                    // Ascending / descending staircase terraces
                    val stepY = when (seg % 4) {
                        0 -> 386f
                        1 -> 304f
                        2 -> 222f
                        else -> 312f
                    }
                    val w = if (seg % 2 == 0) 145f else 195f
                    platforms += Platform(cursorX, stepY, w, 22f, isOneWay = true)
                    if (stepY <= 304f) {
                        // Safety step on ground hazard
                        hazards += createChapterHazard(cursorX + 20f, 96f, chapter.hazardLabels[rng.nextInt(chapter.hazardLabels.size)], seg, chapter.id.ordinal, local)
                    }
                    cursorX += w + 76f
                }
                2 -> {
                    // Long elevated bridges connected by small stepping pads
                    if (seg % 2 == 0) {
                        val bridgeW = 280f
                        platforms += Platform(cursorX, 345f, bridgeW, 22f, isOneWay = true)
                        platforms += Platform(cursorX + 75f, 255f, 130f, 18f, isOneWay = true)
                        hazards += createChapterHazard(cursorX + 80f, 120f, chapter.hazardLabels[rng.nextInt(chapter.hazardLabels.size)], seg, chapter.id.ordinal, local)
                        cursorX += bridgeW + 68f
                    } else {
                        val padW = 108f
                        platforms += Platform(cursorX, 392f, padW, 20f, isOneWay = true)
                        cursorX += padW + 70f
                    }
                }
                else -> {
                    // Split asymmetric heights + floating mid-air walkways
                    val w = 135f + (seg % 3) * 45f
                    val y = when (seg % 3) {
                        0 -> 385f
                        1 -> 295f
                        else -> 340f
                    }
                    platforms += Platform(cursorX, y, w, 22f, isOneWay = true)
                    if (seg % 3 == 1) {
                        platforms += Platform(cursorX + 12f, 210f, 118f, 18f, isOneWay = true)
                        hazards += createChapterHazard(cursorX - 20f, 110f, chapter.hazardLabels[rng.nextInt(chapter.hazardLabels.size)], seg, chapter.id.ordinal, local)
                    }
                    cursorX += w + 72f
                }
            }
            seg++
        }

        // After Twitter (Reddit, Threads, Discord, WhatsApp, Snapchat): add varied moving platforms!
        val hasMoving = chapter.id.ordinal >= ChapterId.REDDIT.ordinal
        if (hasMoving) {
            when (local) {
                2, 4, 7, 9 -> {
                    // Convert select elevated platforms into smooth vertical elevators or horizontal sliders
                    var movingCount = 0
                    for (idx in 1 until platforms.size) {
                        val p = platforms[idx]
                        if (idx % 3 == 2 && p.width <= 200f && movingCount < 4) {
                            val vertical = (movingCount + local) % 2 == 0
                            platforms[idx] = if (vertical) {
                                val safeBaseY = p.y.coerceIn(245f, 345f)
                                p.copy(
                                    y = safeBaseY,
                                    baseY = safeBaseY,
                                    motion = PlatformMotion.VERTICAL,
                                    motionRange = 56f,
                                    motionSpeed = 1.45f + (chapter.id.ordinal - 6) * 0.08f,
                                    motionPhase = idx * 1.1f,
                                )
                            } else {
                                val range = 62f
                                val safeBaseX = p.x.coerceIn(range + 24f, worldWidth - p.width - range - 24f)
                                p.copy(
                                    x = safeBaseX,
                                    baseX = safeBaseX,
                                    motion = PlatformMotion.HORIZONTAL,
                                    motionRange = range,
                                    motionSpeed = 1.25f + (chapter.id.ordinal - 6) * 0.08f,
                                    motionPhase = idx * 1.4f,
                                )
                            }
                            movingCount++
                        }
                    }
                }
                3, 6, 8 -> {
                    // Build a cyberspace Ferris wheel (upright orbiting gondolas) in mid-level!
                    val wheelCenterX = worldWidth * 0.50f
                    val wheelCenterY = 285f
                    val wheelRadius = 92f
                    val gondolaW = 104f
                    val gondolaH = 20f
                    val gondolaCount = if (local == 8) 4 else 3
                    // Clear overlapping static decks inside the wheel area so gondolas have open air
                    platforms.removeAll { p ->
                        p.isOneWay && p.x + p.width > wheelCenterX - wheelRadius - 72f && p.x < wheelCenterX + wheelRadius + 72f
                    }
                    hazards.removeAll { h ->
                        h.x + h.width > wheelCenterX - wheelRadius - 60f && h.x < wheelCenterX + wheelRadius + 60f
                    }
                    val speed = (if (chapter.id.ordinal % 2 == 0) 0.92f else -0.92f) * (1f + (local - 3) * 0.05f)
                    val baseX = wheelCenterX - gondolaW / 2f
                    val baseY = wheelCenterY - gondolaH / 2f
                    repeat(gondolaCount) { g ->
                        val phase = g * (2f * PI.toFloat() / gondolaCount)
                        platforms += Platform(
                            x = baseX,
                            y = baseY,
                            width = gondolaW,
                            height = gondolaH,
                            isOneWay = true,
                            motion = PlatformMotion.ORBIT,
                            baseX = baseX,
                            baseY = baseY,
                            motionRange = wheelRadius,
                            motionSpeed = speed,
                            motionPhase = phase,
                        )
                    }
                    // Also add one gentle vertical elevator on the second half for extra rhythm
                    val elevatorIdx = platforms.indexOfLast { it.isOneWay && it.motion == PlatformMotion.STATIC && it.x > wheelCenterX + 180f }
                    if (elevatorIdx > 0) {
                        val ep = platforms[elevatorIdx]
                        val safeY = ep.y.coerceIn(255f, 345f)
                        platforms[elevatorIdx] = ep.copy(
                            y = safeY,
                            baseY = safeY,
                            motion = PlatformMotion.VERTICAL,
                            motionRange = 54f,
                            motionSpeed = 1.4f,
                            motionPhase = 0.6f,
                        )
                    }
                }
            }
        }

        // Place generous auto-pickup water tanks strictly on static ledges so they never float detached
        val elevated = platforms.drop(1)
        val staticElevated = elevated.filter { it.motion == PlatformMotion.STATIC }
        staticElevated.filterIndexed { idx, _ -> idx % 3 == 1 }.forEach { p ->
            tanks += WaterTank(
                id = tanks.size + 1,
                x = p.x + p.width * 0.42f,
                y = p.y - 54f,
                amount = (60 + chapter.id.ordinal * 3).coerceAtMost(85),
            )
        }
        tanks += WaterTank(
            id = tanks.size + 1,
            x = worldWidth - 150f,
            y = 416f,
            amount = 65,
        )

        // Progressive enemy pool scaling by chapter & level number
        // Note: null slot = common enemy (TROLL/PROVOCADOR) carrying a Flight class object (replacing removed BOT)
        val enemyKinds: List<EnemyKind?> = when {
            chapter.id == ChapterId.FACEBOOK && local <= 3 -> listOf(EnemyKind.TROLL, EnemyKind.PROVOCADOR, null, EnemyKind.LAGER)
            chapter.id == ChapterId.FACEBOOK -> listOf(EnemyKind.TROLL, EnemyKind.PROVOCADOR, null, EnemyKind.HATER_GEOPOLITICO, EnemyKind.REBOTADOR, EnemyKind.TANQUE)
            chapter.id == ChapterId.YOUTUBE -> listOf(EnemyKind.PROVOCADOR, null, EnemyKind.HATER_GEOPOLITICO, EnemyKind.EXTREMISTA, EnemyKind.SNIPER, EnemyKind.LAGER, EnemyKind.REBOTADOR)
            else -> listOf(EnemyKind.TROLL, EnemyKind.PROVOCADOR, null, EnemyKind.HATER_GEOPOLITICO, EnemyKind.EXTREMISTA, EnemyKind.SNIPER, EnemyKind.REBOTADOR, EnemyKind.LAGER, EnemyKind.TANQUE)
        }

        val totalEnemies = (6 + local / 2 + chapter.id.ordinal / 2).coerceIn(6, 14)
        val usableSpan = (worldWidth - 480f).coerceAtLeast(600f)
        repeat(totalEnemies) { i ->
            val pickedKind = enemyKinds[(i + local + chapter.id.ordinal) % enemyKinds.size]
            val isFlyingCommonSlot = pickedKind == null
            val kind = pickedKind ?: if (i % 2 == 0) EnemyKind.TROLL else EnemyKind.PROVOCADOR
            val frac = (i + 0.5f) / totalEnemies
            val sx = (320f + frac * usableSpan).coerceIn(280f, worldWidth - 140f)

            val elevatedPlat = staticElevated.firstOrNull { sx in it.x..(it.x + it.width - 30f) }
            val onPlat = !isFlyingCommonSlot && elevatedPlat != null && (i % 2 == 1)
            val sy = when {
                isFlyingCommonSlot -> 195f + rng.nextInt(4) * 34f
                onPlat -> elevatedPlat!!.y - kind.height
                else -> 470f - kind.height
            }
            val pMin = if (onPlat) elevatedPlat!!.x + 4f else (sx - 180f).coerceAtLeast(60f)
            val pMax = if (onPlat) (elevatedPlat!!.x + elevatedPlat.width - kind.width - 4f).coerceAtLeast(pMin + 10f) else (sx + 180f).coerceAtMost(worldWidth - kind.width - 20f)

            // Initial Objetos loadout (protections, flight objects, combos, and Caja de protecciones!)
            val isCarrier = !isFlyingCommonSlot && local >= 4 && chapter.id.ordinal >= ChapterId.FACEBOOK.ordinal && i == totalEnemies / 2
            var initProt: EnemyItemType? = null
            var initFlight: EnemyItemType? = if (isFlyingCommonSlot) ItemCatalog.pickFlightForChapter(chapter.id.ordinal, rng) else null
            if (!isCarrier) {
                val protRoll = rng.nextFloat()
                val protThreshold = (0.28f + chapter.id.ordinal * 0.045f + local * 0.02f).coerceAtMost(0.70f)
                if (protRoll < protThreshold) {
                    initProt = ItemCatalog.pickProtectionForChapter(chapter.id.ordinal, rng)
                }
                if (initFlight == null) {
                    val flightRoll = rng.nextFloat()
                    val flightThreshold = if (chapter.id.ordinal >= ChapterId.YOUTUBE.ordinal || local >= 5) {
                        (0.14f + chapter.id.ordinal * 0.025f).coerceAtMost(0.36f)
                    } else 0f
                    if (flightRoll < flightThreshold) {
                        initFlight = ItemCatalog.pickFlightForChapter(chapter.id.ordinal, rng)
                    }
                }
            }

            spawns += EnemySpawn(
                kind = kind,
                x = sx,
                y = sy,
                patrolMinX = pMin,
                patrolMaxX = pMax,
                initialProtection = initProt,
                initialFlight = initFlight,
                isBoxCarrier = isCarrier,
            )
        }

        val subtitle = when (local) {
            1 -> "Inicio de ${chapter.displayName}. ¡Al ataque!"
            9 -> "Antesala del jefe de ${chapter.displayName}."
            else -> "Nivel $local/10 · ${chapter.subtitle}"
        }

        val props = buildList {
            var pid = globalIndex * 100 + 1
            val segCount = 4 + (local % 2)
            val span = (worldWidth - 520f).coerceAtLeast(600f)
            for (k in 0 until segCount) {
                val px = (340f + (k + 0.35f) * (span / segCount)).coerceIn(280f, worldWidth - 160f)
                val isBarrel = (k + local + chapter.id.ordinal) % 2 == 1
                add(
                    LevelProp(
                        id = pid++,
                        type = if (isBarrel) PropType.EXPLOSIVE_BARREL else PropType.CRATE,
                        x = px,
                        y = if (isBarrel) 420f else 424f,
                    ),
                )
            }
        }

        return LevelDefinition(
            index = globalIndex,
            title = "${chapter.displayName} $local · $titleSuffix",
            subtitle = subtitle,
            worldWidth = worldWidth,
            theme = chapter.theme,
            playerStartX = 72f,
            playerStartY = 390f,
            startingWater = 100,
            platforms = platforms,
            hazards = hazards,
            tanks = tanks,
            spawns = spawns,
            props = props,
            isBossLevel = false,
            isMiniBossLevel = false,
            chapterId = chapter.id,
            levelInChapter = local,
            bossTitle = chapter.bossTitle,
            bossAvatarIndex = chapter.bossAvatarIndex,
            bossBonusHp = chapter.bossBonusHp,
        )
    }

    private fun buildMiniBossLevel(chapter: ChapterInfo, globalIndex: Int, local: Int): LevelDefinition {
        val worldWidth = 1280f
        val miniName = chapter.miniBossTitle ?: "SUB-JEFE"
        return LevelDefinition(
            index = globalIndex,
            title = "${chapter.displayName} $local · $miniName",
            subtitle = "¡Sub-jefe de ${chapter.displayName}! Prepárate para su ataque.",
            worldWidth = worldWidth,
            theme = chapter.theme,
            playerStartX = 96f,
            playerStartY = 390f,
            startingWater = 100,
            platforms = if (chapter.id.ordinal >= ChapterId.REDDIT.ordinal) {
                listOf(
                    Platform(0f, 470f, worldWidth, 70f),
                    Platform(80f, 380f, 175f, 22f, isOneWay = true),
                    Platform(
                        x = 330f, y = 300f, width = 180f, height = 22f, isOneWay = true,
                        motion = PlatformMotion.VERTICAL, baseY = 300f, motionRange = 54f, motionSpeed = 1.45f, motionPhase = 0f,
                    ),
                    Platform(
                        x = 590f, y = 365f, width = 140f, height = 20f, isOneWay = true,
                        motion = PlatformMotion.HORIZONTAL, baseX = 590f, motionRange = 70f, motionSpeed = 1.25f, motionPhase = 0.5f,
                    ),
                    Platform(590f, 228f, 140f, 18f, isOneWay = true),
                    Platform(
                        x = 790f, y = 295f, width = 180f, height = 22f, isOneWay = true,
                        motion = PlatformMotion.VERTICAL, baseY = 295f, motionRange = 54f, motionSpeed = 1.45f, motionPhase = PI.toFloat(),
                    ),
                    Platform(1020f, 380f, 175f, 22f, isOneWay = true),
                )
            } else {
                listOf(
                    Platform(0f, 470f, worldWidth, 70f),
                    Platform(80f, 380f, 175f, 22f, isOneWay = true),
                    Platform(330f, 300f, 195f, 22f, isOneWay = true),
                    Platform(590f, 365f, 140f, 20f, isOneWay = true),
                    Platform(780f, 295f, 195f, 22f, isOneWay = true),
                    Platform(1020f, 380f, 175f, 22f, isOneWay = true),
                )
            },
            hazards = listOf(
                createChapterHazard(570f, 136f, chapter.hazardLabels.first(), local, chapter.id.ordinal, local),
            ),
            tanks = listOf(
                WaterTank(id = 1, x = 148f, y = 326f, amount = 65, respawnable = true),
                WaterTank(id = 2, x = 1088f, y = 326f, amount = 65, respawnable = true),
                WaterTank(
                    id = 3,
                    x = 638f,
                    y = if (chapter.id.ordinal >= ChapterId.REDDIT.ordinal) 174f else 311f,
                    amount = 55,
                    respawnable = true,
                ),
            ),
            spawns = listOf(
                EnemySpawn(EnemyKind.TROLL, 440f, 414f, 160f, 1080f),
                EnemySpawn(EnemyKind.PROVOCADOR, 900f, 237f, 780f, 950f),
                EnemySpawn(EnemyKind.MINI_BOSS, 880f, 382f, 200f, 1080f),
            ),
            props = listOf(
                LevelProp(id = globalIndex * 100 + 1, type = PropType.CRATE, x = 310f, y = 424f),
                LevelProp(id = globalIndex * 100 + 2, type = PropType.EXPLOSIVE_BARREL, x = 755f, y = 420f),
                LevelProp(id = globalIndex * 100 + 3, type = PropType.CRATE, x = 960f, y = 424f),
            ),
            isBossLevel = false,
            isMiniBossLevel = true,
            chapterId = chapter.id,
            levelInChapter = local,
            bossTitle = "SUB-JEFE: $miniName",
            bossAvatarIndex = chapter.miniBossAvatarIndex,
            bossBonusHp = chapter.miniBossBonusHp,
        )
    }

    private fun buildBossLevel(chapter: ChapterInfo, globalIndex: Int, local: Int): LevelDefinition {
        val worldWidth = 1160f
        return LevelDefinition(
            index = globalIndex,
            title = "${chapter.displayName} $local · ${chapter.bossTitle}",
            subtitle = "Jefe final de ${chapter.displayName}. ¡Usa tus depósitos!",
            worldWidth = worldWidth,
            theme = chapter.theme,
            playerStartX = 110f,
            playerStartY = 390f,
            startingWater = 100,
            platforms = if (chapter.id.ordinal >= ChapterId.REDDIT.ordinal) {
                listOf(
                    Platform(0f, 470f, worldWidth, 70f),
                    Platform(60f, 375f, 185f, 22f, isOneWay = true),
                    Platform(
                        x = 290f, y = 295f, width = 128f, height = 20f, isOneWay = true,
                        motion = PlatformMotion.VERTICAL, baseY = 295f, motionRange = 52f, motionSpeed = 1.35f, motionPhase = 0f,
                    ),
                    Platform(460f, 225f, 240f, 22f, isOneWay = true),
                    Platform(
                        x = 740f, y = 295f, width = 128f, height = 20f, isOneWay = true,
                        motion = PlatformMotion.VERTICAL, baseY = 295f, motionRange = 52f, motionSpeed = 1.35f, motionPhase = PI.toFloat(),
                    ),
                    Platform(915f, 375f, 185f, 22f, isOneWay = true),
                )
            } else {
                listOf(
                    Platform(0f, 470f, worldWidth, 70f),
                    Platform(60f, 375f, 185f, 22f, isOneWay = true),
                    Platform(290f, 295f, 130f, 20f, isOneWay = true),
                    Platform(460f, 225f, 240f, 22f, isOneWay = true),
                    Platform(740f, 295f, 130f, 20f, isOneWay = true),
                    Platform(915f, 375f, 185f, 22f, isOneWay = true),
                )
            },
            hazards = if (chapter.id.ordinal >= 3) {
                listOf(createChapterHazard(515f, 130f, chapter.hazardLabels.first(), chapter.id.ordinal, chapter.id.ordinal, local))
            } else {
                emptyList()
            },
            tanks = listOf(
                WaterTank(id = 1, x = 132f, y = 321f, amount = 70, respawnable = true),
                WaterTank(id = 2, x = 986f, y = 321f, amount = 70, respawnable = true),
                WaterTank(id = 3, x = 558f, y = 171f, amount = 60, respawnable = true),
            ),
            spawns = listOf(
                EnemySpawn(EnemyKind.BOSS_REY, 830f, 342f, 220f, 980f),
            ),
            props = listOf(
                LevelProp(id = globalIndex * 100 + 1, type = PropType.CRATE, x = 315f, y = 424f),
                LevelProp(id = globalIndex * 100 + 2, type = PropType.EXPLOSIVE_BARREL, x = 675f, y = 420f),
                LevelProp(id = globalIndex * 100 + 3, type = PropType.CRATE, x = 805f, y = 424f),
            ),
            isBossLevel = true,
            isMiniBossLevel = false,
            chapterId = chapter.id,
            levelInChapter = local,
            bossTitle = chapter.bossTitle,
            bossAvatarIndex = chapter.bossAvatarIndex,
            bossBonusHp = chapter.bossBonusHp,
        )
    }

    private fun createChapterHazard(
        baseX: Float,
        width: Float,
        label: String,
        seg: Int,
        chapterOrdinal: Int,
        local: Int,
    ): Hazard {
        val phase = ((seg * 0.85f) + (local * 0.3f)) % 6.28f
        val speedBoost = (chapterOrdinal * 0.08f).coerceAtMost(0.55f)
        return when ((seg + local + chapterOrdinal) % 8) {
            0 -> Hazard(baseX, 456f, width, 14f, label, type = HazardType.SPIKES)
            1 -> Hazard(baseX, 456f, width, 14f, label, type = HazardType.RETRACTABLE_SPIKES, cycleDuration = 3.2f, phaseOffset = phase)
            2 -> Hazard(baseX, 422f, width.coerceAtLeast(92f), 14f, "CENSURA", type = HazardType.LASER, laserMotion = LaserMotion.STATIC, cycleDuration = 3.5f, phaseOffset = phase)
            3 -> Hazard(baseX + width * 0.25f, 326f, 14f, 88f, "CENSURA", type = HazardType.LASER, laserMotion = LaserMotion.VERTICAL, moveRange = 52f, moveSpeed = 1.65f + speedBoost, phaseOffset = phase)
            4 -> Hazard(baseX, 404f, 92f, 14f, "CENSURA", type = HazardType.LASER, laserMotion = LaserMotion.HORIZONTAL, moveRange = 64f, moveSpeed = 1.65f + speedBoost, phaseOffset = phase)
            5 -> Hazard(baseX + width * 0.25f, 334f, 68f, 12f, "CENSURA", type = HazardType.LASER, laserMotion = LaserMotion.CIRCULAR, moveRange = 48f, moveSpeed = 1.7f + speedBoost, phaseOffset = phase)
            6 -> Hazard(baseX + (width - 78f).coerceAtLeast(0f) / 2f, 198f, 78f, 272f, "BAN", type = HazardType.BAN_HAMMER, cycleDuration = (3.8f - chapterOrdinal * 0.08f).coerceAtLeast(2.7f), phaseOffset = phase)
            else -> {
                val verticalSaw = seg % 4 == 3 && local >= 5
                val sawY = if (verticalSaw) 338f else 434f
                val sawRange = if (verticalSaw) 62f else (60f + (chapterOrdinal * 4f)).coerceAtMost(96f)
                Hazard(baseX + (width - 48f).coerceAtLeast(0f) / 2f, sawY, 48f, 48f, "ALGORITMO", type = HazardType.SAW, moveRange = sawRange, moveSpeed = 1.85f + speedBoost, phaseOffset = phase, verticalAxis = verticalSaw)
            }
        }
    }
}
