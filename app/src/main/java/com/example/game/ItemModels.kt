package com.example.game

import kotlin.math.ceil
import kotlin.math.max
import kotlin.random.Random

enum class ItemCategory(val title: String, val accentHex: Long, val badgeBgHex: Long) {
    BASIC_PROTECTION(
        title = "1. PROTECCIONES BÁSICAS Y OBJETOS",
        accentHex = 0xFFFB923C,
        badgeBgHex = 0xFF431407,
    ),
    SPECIALIZED_PROTECTION(
        title = "2. PROTECCIONES ESPECIALIZADAS",
        accentHex = 0xFF60A5FA,
        badgeBgHex = 0xFF172554,
    ),
    SPECIAL_OBJECTS(
        title = "3. OBJETOS ESPECIALES",
        accentHex = 0xFF2DD4BF,
        badgeBgHex = 0xFF042F2E,
    ),
}

enum class ItemSlot {
    PROTECTION,
    FLIGHT,
    SUPPORT,
}

enum class EnemyItemType(
    val displayName: String,
    val shortName: String,
    val category: ItemCategory,
    val slot: ItemSlot,
    val hpMultiplier: Float,
    val durabilityLabel: String,
    val isSpecial: Boolean,
    val specialAbility: String,
    val howItWorks: String,
    val description: String,
    val accentHex: Long,
    val waterDropOnBreak: Int,
) {
    // 1. PROTECCIONES BÁSICAS Y OBJETOS (ordenados de menor a mayor durabilidad)
    CAJA_CARTON(
        displayName = "Caja de cartón",
        shortName = "CARTÓN",
        category = ItemCategory.BASIC_PROTECTION,
        slot = ItemSlot.PROTECTION,
        hpMultiplier = 0.25f,
        durabilityLabel = "Muy baja (0.25x)",
        isSpecial = false,
        specialAbility = "Ninguna",
        howItWorks = "Absorbe daño equivalente a un cuarto de la vida base del enemigo antes de deshacerse.",
        description = "Envío exprés con la etiqueta de 'FRÁGIL' al revés. Protege más del sol que de un buen chorro de agua, pero el usuario jura que es blindaje militar.",
        accentHex = 0xFFD97706,
        waterDropOnBreak = 6,
    ),
    PECERA(
        displayName = "Pecera",
        shortName = "PECERA",
        category = ItemCategory.BASIC_PROTECTION,
        slot = ItemSlot.PROTECTION,
        hpMultiplier = 0.5f,
        durabilityLabel = "Baja (0.5x)",
        isSpecial = false,
        specialAbility = "Ninguna",
        howItWorks = "Se coloca en la cabeza como casco de vidrio y frena daño igual a la mitad de la vida base.",
        description = "Incluye un pez dorado que ya está harto de escuchar opiniones sin fuente. Si se rompe, al menos el comentario entra con olor a alga.",
        accentHex = 0xFF38BDF8,
        waterDropOnBreak = 8,
    ),
    OLLA(
        displayName = "Olla",
        shortName = "OLLA",
        category = ItemCategory.BASIC_PROTECTION,
        slot = ItemSlot.PROTECTION,
        hpMultiplier = 1.0f,
        durabilityLabel = "Media (1x)",
        isSpecial = false,
        specialAbility = "Ninguna",
        howItWorks = "Duplica la resistencia efectiva al añadir una barra extra igual a la vida original del enemigo.",
        description = "Robada directamente de la cocina antes del caldo dominical. Cada golpe suena a cacerolazo en plena discusión de grupo familiar.",
        accentHex = 0xFF94A3B8,
        waterDropOnBreak = 12,
    ),
    CONO(
        displayName = "Cono",
        shortName = "CONO",
        category = ItemCategory.BASIC_PROTECTION,
        slot = ItemSlot.PROTECTION,
        hpMultiplier = 2.0f,
        durabilityLabel = "Alta (2x)",
        isSpecial = false,
        specialAbility = "Ninguna",
        howItWorks = "Otorga una barra independiente con el doble de la vida base del enemigo.",
        description = "Clásico universal del ingenio de internet. Nadie sabe cómo un cono naranja aguanta más que una olla de acero, pero la física de los comentarios no se discute.",
        accentHex = 0xFFF97316,
        waterDropOnBreak = 16,
    ),
    CUBO(
        displayName = "Cubo",
        shortName = "CUBO",
        category = ItemCategory.BASIC_PROTECTION,
        slot = ItemSlot.PROTECTION,
        hpMultiplier = 3.0f,
        durabilityLabel = "Muy alta (3x)",
        isSpecial = false,
        specialAbility = "Ninguna",
        howItWorks = "Suma una coraza metálica independiente igual al triple de la vida base del enemigo.",
        description = "Recién salido de la azotea con eco de concierto incluido. El portador no ve nada, pero tampoco escucha ningún argumento.",
        accentHex = 0xFFCBD5E1,
        waterDropOnBreak = 22,
    ),

    // 2. PROTECCIONES ESPECIALIZADAS (ordenadas de menor a mayor durabilidad)
    CASCO_MOTO(
        displayName = "Casco de motocicleta",
        shortName = "MOTO",
        category = ItemCategory.SPECIALIZED_PROTECTION,
        slot = ItemSlot.PROTECTION,
        hpMultiplier = 1.0f,
        durabilityLabel = "Media (1x)",
        isSpecial = false,
        specialAbility = "Ninguna",
        howItWorks = "Casco aerodinámico que absorbe una cantidad de daño igual a la vida original del enemigo.",
        description = "Listo para entrar derrapando a un hilo de 80 respuestas con visera abajo y cero ganas de leer el contexto.",
        accentHex = 0xFFEF4444,
        waterDropOnBreak = 12,
    ),
    CASCO_FUTBOL(
        displayName = "Casco de fútbol americano",
        shortName = "FÚTBOL",
        category = ItemCategory.SPECIALIZED_PROTECTION,
        slot = ItemSlot.PROTECTION,
        hpMultiplier = 1.5f,
        durabilityLabel = "Media-alta (1.5x)",
        isSpecial = false,
        specialAbility = "Ninguna",
        howItWorks = "Añade 1.5 veces la vida original del enemigo en una barra de protección independiente.",
        description = "Trae rejilla metálica y ego de mariscal de campo. Se pone agresivo cada vez que alguien corrige su ortografía.",
        accentHex = 0xFFDC2626,
        waterDropOnBreak = 14,
    ),
    CASCO_ANTIDISTURBIOS(
        displayName = "Casco antidisturbios",
        shortName = "ANTIDIST.",
        category = ItemCategory.SPECIALIZED_PROTECTION,
        slot = ItemSlot.PROTECTION,
        hpMultiplier = 2.0f,
        durabilityLabel = "Alta (2x)",
        isSpecial = false,
        specialAbility = "Visera transparente completa",
        howItWorks = "Cubre toda la cara con una visera transparente y aporta el doble de la vida original en escudo.",
        description = "Perfecto para entrar a comentarios con filtro en 'Más polémicos'. La visera deja ver claramente la cara de enojo del portador.",
        accentHex = 0xFF3B82F6,
        waterDropOnBreak = 16,
    ),
    ESCUDO_ANTIDISTURBIOS(
        displayName = "Escudo antidisturbios",
        shortName = "ESCUDO",
        category = ItemCategory.SPECIALIZED_PROTECTION,
        slot = ItemSlot.PROTECTION,
        hpMultiplier = 2.0f,
        durabilityLabel = "Alta (2x)",
        isSpecial = false,
        specialAbility = "Cobertura frontal reforzada",
        howItWorks = "Plancha gruesa portada al frente que resiste el doble de la vida base antes de quebrarse.",
        description = "Certificado para bloquear capturas de pantalla, audios de 9 minutos y datos incómodos… al menos hasta que se agriete.",
        accentHex = 0xFF60A5FA,
        waterDropOnBreak = 18,
    ),
    CASCO_CONSTRUCCION(
        displayName = "Casco de construcción",
        shortName = "OBRA",
        category = ItemCategory.SPECIALIZED_PROTECTION,
        slot = ItemSlot.PROTECTION,
        hpMultiplier = 3.5f,
        durabilityLabel = "Extrema (3.5x)",
        isSpecial = false,
        specialAbility = "Blindaje de obra pesado",
        howItWorks = "La protección más resistente del juego: añade 3.5 veces la vida original del enemigo.",
        description = "Con lámpara encendida y experiencia en 'opinar sin saber'. Resiste más que el edificio donde lo encontraron.",
        accentHex = 0xFFFACC15,
        waterDropOnBreak = 26,
    ),

    // 3. OBJETOS ESPECIALES (vuelo + caja de protecciones)
    GLOBOS(
        displayName = "Globos",
        shortName = "GLOBOS",
        category = ItemCategory.SPECIAL_OBJECTS,
        slot = ItemSlot.FLIGHT,
        hpMultiplier = 0.5f,
        durabilityLabel = "Baja (0.5x)",
        isSpecial = true,
        specialAbility = "Vuelo por flotación",
        howItWorks = "Eleva al enemigo suavemente en el aire. Al romperse (0.5x vida base), el enemigo cae al suelo sin dañar sus otras protecciones.",
        description = "Tres globos llenos de helio y soberbia barata. Al primer pinchazo directo al cielo… bueno, más bien directo al piso.",
        accentHex = 0xFFF43F5E,
        waterDropOnBreak = 10,
    ),
    DRON(
        displayName = "Dron",
        shortName = "DRON",
        category = ItemCategory.SPECIAL_OBJECTS,
        slot = ItemSlot.FLIGHT,
        hpMultiplier = 2.0f,
        durabilityLabel = "Alta (2x)",
        isSpecial = true,
        specialAbility = "Vuelo por propulsión estable",
        howItWorks = "Sostiene y transporta al enemigo con 4 hélices motorizadas. Tiene barra independiente de 2x la vida original.",
        description = "Comprado en oferta con envío dudoso y un zumbido que interrumpe toda la llamada de voz. Si cae, se despide en modo avión.",
        accentHex = 0xFF22D3EE,
        waterDropOnBreak = 18,
    ),
    HELICE(
        displayName = "Hélice",
        shortName = "HÉLICE",
        category = ItemCategory.SPECIAL_OBJECTS,
        slot = ItemSlot.FLIGHT,
        hpMultiplier = 2.0f,
        durabilityLabel = "Alta (2x)",
        isSpecial = true,
        specialAbility = "Suspensión aérea continua",
        howItWorks = "Mantiene al enemigo suspendido en el aire subiendo y bajando. Su barra independiente vale 2x la vida original.",
        description = "Un gorro con ventilador tomado demasiado en serio. Hace suficiente viento como para despeinar cualquier argumento.",
        accentHex = 0xFFA3E635,
        waterDropOnBreak = 18,
    ),
    JETPACK(
        displayName = "Jetpack",
        shortName = "JETPACK",
        category = ItemCategory.SPECIAL_OBJECTS,
        slot = ItemSlot.FLIGHT,
        hpMultiplier = 3.0f,
        durabilityLabel = "Muy alta (3x)",
        isSpecial = true,
        specialAbility = "Vuelo rápido con propulsores",
        howItWorks = "Permite al enemigo volar velozmente en arcos aéreos usando propulsores. Resiste 3x la vida original.",
        description = "Doble tanque de chisme inflamable a presión. Deja estela de humo, olor a drama y cero arrepentimientos.",
        accentHex = 0xFFFB7185,
        waterDropOnBreak = 24,
    ),
    CAJA_PROTECCIONES(
        displayName = "Caja de protecciones",
        shortName = "CAJA REP.",
        category = ItemCategory.SPECIAL_OBJECTS,
        slot = ItemSlot.SUPPORT,
        hpMultiplier = 0.0f,
        durabilityLabel = "Sin vida extra (0x)",
        isSpecial = true,
        specialAbility = "Reparte objetos a aliados",
        howItWorks = "El portador no recibe vida adicional. Abre la caja periódicamente y lanza protecciones u objetos de vuelo compatibles a aliados cercanos.",
        description = "El proveedor clandestino del edificio: reparte conos, cascos y jetpacks como si fueran volantes de oferta. ¡Bájalo primero antes de que arme un ejército!",
        accentHex = 0xFFF59E0B,
        waterDropOnBreak = 0,
    ),
}

data class EquippedItem(
    val type: EnemyItemType,
    var hp: Int,
    val maxHp: Int,
) {
    val ratio: Float
        get() = if (maxHp <= 0) 0f else (hp.toFloat() / maxHp).coerceIn(0f, 1f)

    /**
     * Visual wear stages:
     * 0 = 100% - 68% (intact)
     * 1 = 67% - 34%  (minor dents/cracks)
     * 2 = 33% - 0%   (heavily damaged; kept when detached)
     */
    val damageStage: Int
        get() = when {
            ratio > 0.67f -> 0
            ratio > 0.33f -> 1
            else -> 2
        }

    companion object {
        fun createFor(enemyBaseMaxHp: Int, type: EnemyItemType): EquippedItem {
            if (type.hpMultiplier <= 0f) return EquippedItem(type, 0, 0)
            val computed = max(1, ceil(enemyBaseMaxHp * type.hpMultiplier.toDouble()).toInt())
            return EquippedItem(type = type, hp = computed, maxHp = computed)
        }
    }
}

data class ThrownItemProjectile(
    val id: Int,
    val itemType: EnemyItemType,
    val targetEnemyId: Int,
    val startX: Float,
    val startY: Float,
    var x: Float,
    var y: Float,
    val targetFallbackX: Float,
    val targetFallbackY: Float,
    var elapsed: Float = 0f,
    val duration: Float = 0.68f,
    var rotationDeg: Float = 0f,
)

data class DroppedItemPiece(
    val itemType: EnemyItemType,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val size: Float,
    var rotationDeg: Float,
    var angularVel: Float,
    val facingRight: Boolean,
    var bouncesLeft: Int = 2,
    var groundRestTimer: Float = 2.0f,
    var onGround: Boolean = false,
    var fallingOff: Boolean = false,
    var life: Float = 5.2f,
)

object ItemCatalog {
    val allEntries: List<EnemyItemType> = EnemyItemType.entries
    val basicProtections: List<EnemyItemType> = allEntries.filter { it.category == ItemCategory.BASIC_PROTECTION }
    val specializedProtections: List<EnemyItemType> = allEntries.filter { it.category == ItemCategory.SPECIALIZED_PROTECTION }
    val specialObjects: List<EnemyItemType> = allEntries.filter { it.category == ItemCategory.SPECIAL_OBJECTS }
    val allProtections: List<EnemyItemType> = allEntries.filter { it.slot == ItemSlot.PROTECTION }
    val allFlightObjects: List<EnemyItemType> = allEntries.filter { it.slot == ItemSlot.FLIGHT }

    fun groupedByCategory(): List<Pair<ItemCategory, List<EnemyItemType>>> = listOf(
        ItemCategory.BASIC_PROTECTION to basicProtections,
        ItemCategory.SPECIALIZED_PROTECTION to specializedProtections,
        ItemCategory.SPECIAL_OBJECTS to specialObjects,
    )

    fun pickProtectionForChapter(chapterOrdinal: Int, rng: Random = Random): EnemyItemType {
        val pool = when {
            chapterOrdinal <= 1 -> listOf(EnemyItemType.CAJA_CARTON, EnemyItemType.PECERA, EnemyItemType.OLLA)
            chapterOrdinal <= 3 -> listOf(EnemyItemType.PECERA, EnemyItemType.OLLA, EnemyItemType.CONO, EnemyItemType.CASCO_MOTO)
            chapterOrdinal <= 5 -> listOf(EnemyItemType.OLLA, EnemyItemType.CONO, EnemyItemType.CASCO_MOTO, EnemyItemType.CASCO_FUTBOL, EnemyItemType.CASCO_ANTIDISTURBIOS)
            chapterOrdinal <= 7 -> listOf(EnemyItemType.CONO, EnemyItemType.CUBO, EnemyItemType.CASCO_FUTBOL, EnemyItemType.CASCO_ANTIDISTURBIOS, EnemyItemType.ESCUDO_ANTIDISTURBIOS)
            else -> listOf(EnemyItemType.CONO, EnemyItemType.CUBO, EnemyItemType.CASCO_ANTIDISTURBIOS, EnemyItemType.ESCUDO_ANTIDISTURBIOS, EnemyItemType.CASCO_CONSTRUCCION)
        }
        return pool[rng.nextInt(pool.size)]
    }

    fun pickFlightForChapter(chapterOrdinal: Int, rng: Random = Random): EnemyItemType {
        val pool = when {
            chapterOrdinal <= 2 -> listOf(EnemyItemType.GLOBOS)
            chapterOrdinal <= 4 -> listOf(EnemyItemType.GLOBOS, EnemyItemType.HELICE)
            chapterOrdinal <= 7 -> listOf(EnemyItemType.GLOBOS, EnemyItemType.DRON, EnemyItemType.HELICE)
            else -> listOf(EnemyItemType.GLOBOS, EnemyItemType.DRON, EnemyItemType.HELICE, EnemyItemType.JETPACK)
        }
        return pool[rng.nextInt(pool.size)]
    }

    fun pickItemForInfiniteWave(wave: Int, slot: ItemSlot, rng: Random = Random): EnemyItemType {
        return if (slot == ItemSlot.FLIGHT) {
            val pool = when {
                wave <= 2 -> listOf(EnemyItemType.GLOBOS)
                wave <= 4 -> listOf(EnemyItemType.GLOBOS, EnemyItemType.HELICE)
                wave <= 6 -> listOf(EnemyItemType.GLOBOS, EnemyItemType.DRON, EnemyItemType.HELICE)
                else -> allFlightObjects
            }
            pool[rng.nextInt(pool.size)]
        } else {
            val pool = when {
                wave <= 2 -> listOf(EnemyItemType.CAJA_CARTON, EnemyItemType.PECERA, EnemyItemType.OLLA)
                wave <= 4 -> listOf(EnemyItemType.PECERA, EnemyItemType.OLLA, EnemyItemType.CONO, EnemyItemType.CASCO_MOTO)
                wave <= 6 -> listOf(EnemyItemType.OLLA, EnemyItemType.CONO, EnemyItemType.CASCO_MOTO, EnemyItemType.CASCO_FUTBOL, EnemyItemType.CASCO_ANTIDISTURBIOS, EnemyItemType.ESCUDO_ANTIDISTURBIOS)
                else -> allProtections
            }
            pool[rng.nextInt(pool.size)]
        }
    }

    fun canReceiveItem(enemy: EnemyState, item: EnemyItemType): Boolean {
        if (enemy.kind == EnemyKind.BOSS_REY || enemy.kind == EnemyKind.MINI_BOSS) return false
        if (enemy.carriesSupplyBox) return false
        return when (item.slot) {
            ItemSlot.PROTECTION -> enemy.protection == null
            ItemSlot.FLIGHT -> enemy.flightItem == null
            ItemSlot.SUPPORT -> false
        }
    }
}
