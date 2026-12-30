package com.example.game

object LevelCatalog {

    private val tutorialLevels: List<LevelDefinition> = listOf(
        // LEVEL 1: La sección de comentarios
        LevelDefinition(
            index = 0,
            title = "1. Sección de Comentarios",
            subtitle = "Calienta el lanzador y cuida el agua.",
            worldWidth = 1900f,
            theme = LevelTheme.COMMENTS,
            playerStartX = 72f,
            playerStartY = 390f,
            startingWater = 100,
            platforms = listOf(
                // Ground floor
                Platform(0f, 470f, 1900f, 70f),
                // Multi-tier starter balconies + central bridge (step <= 94f)
                Platform(210f, 382f, 165f, 22f, isOneWay = true),
                Platform(420f, 308f, 155f, 22f, isOneWay = true),
                Platform(615f, 382f, 195f, 22f, isOneWay = true),
                Platform(880f, 298f, 240f, 22f, isOneWay = true),
                Platform(1185f, 378f, 155f, 22f, isOneWay = true),
                Platform(1380f, 296f, 220f, 22f, isOneWay = true),
                Platform(1440f, 388f, 145f, 22f, isOneWay = true),
                Platform(1660f, 308f, 175f, 22f, isOneWay = true),
            ),
            hazards = listOf(
                Hazard(660f, 456f, 100f, 14f, "HILO", type = HazardType.SPIKES),
                Hazard(1280f, 456f, 96f, 14f, "FLAME", type = HazardType.RETRACTABLE_SPIKES, cycleDuration = 3.2f),
            ),
            tanks = listOf(
                WaterTank(id = 1, x = 472f, y = 254f, amount = 50),
                WaterTank(id = 2, x = 975f, y = 244f, amount = 60),
                WaterTank(id = 3, x = 1720f, y = 254f, amount = 50),
            ),
            spawns = listOf(
                EnemySpawn(EnemyKind.TROLL, 420f, 420f, 300f, 620f),
                EnemySpawn(EnemyKind.TROLL, 455f, 252f, 425f, 520f),
                EnemySpawn(EnemyKind.PROVOCADOR, 690f, 324f, 620f, 755f),
                EnemySpawn(EnemyKind.TROLL, 950f, 242f, 885f, 1065f),
                EnemySpawn(EnemyKind.PROVOCADOR, 1450f, 412f, 1360f, 1680f),
                EnemySpawn(EnemyKind.TROLL, 1445f, 240f, 1385f, 1545f),
            ),
            props = listOf(
                LevelProp(id = 101, type = PropType.CRATE, x = 290f, y = 424f),
                LevelProp(id = 102, type = PropType.EXPLOSIVE_BARREL, x = 520f, y = 420f),
                LevelProp(id = 103, type = PropType.EXPLOSIVE_BARREL, x = 1410f, y = 420f),
                LevelProp(id = 104, type = PropType.CRATE, x = 1040f, y = 252f),
            ),
        ),

        // LEVEL 2: El barrio de los trolls
        LevelDefinition(
            index = 1,
            title = "2. Barrio de los Trolls",
            subtitle = "Salta entre balcones y evita el bait.",
            worldWidth = 2060f,
            theme = LevelTheme.TROLL_ALLEY,
            playerStartX = 72f,
            playerStartY = 390f,
            startingWater = 100,
            platforms = listOf(
                Platform(0f, 470f, 2060f, 70f),
                // Twin alley double-deckers + stepping pads
                Platform(175f, 384f, 140f, 22f, isOneWay = true),
                Platform(360f, 298f, 220f, 22f, isOneWay = true),
                Platform(390f, 388f, 160f, 22f, isOneWay = true),
                Platform(660f, 355f, 145f, 22f, isOneWay = true),
                Platform(865f, 272f, 235f, 22f, isOneWay = true),
                Platform(1170f, 382f, 150f, 22f, isOneWay = true),
                Platform(1380f, 300f, 180f, 22f, isOneWay = true),
                Platform(1615f, 226f, 175f, 22f, isOneWay = true),
                Platform(1755f, 368f, 210f, 22f, isOneWay = true),
            ),
            hazards = listOf(
                Hazard(480f, 456f, 112f, 14f, "BAIT", type = HazardType.SPIKES),
                Hazard(1030f, 424f, 118f, 14f, "CENSURA", type = HazardType.LASER, laserMotion = LaserMotion.STATIC, cycleDuration = 3.6f),
                Hazard(1550f, 434f, 48f, 48f, "ALGORITMO", type = HazardType.SAW, moveRange = 75f, moveSpeed = 1.9f),
            ),
            tanks = listOf(
                WaterTank(id = 1, x = 445f, y = 244f, amount = 55),
                WaterTank(id = 2, x = 960f, y = 218f, amount = 60),
                WaterTank(id = 3, x = 1675f, y = 172f, amount = 65),
                WaterTank(id = 4, x = 1950f, y = 416f, amount = 50),
            ),
            spawns = listOf(
                EnemySpawn(EnemyKind.TROLL, 370f, 414f, 260f, 460f),
                EnemySpawn(EnemyKind.PROVOCADOR, 445f, 240f, 365f, 520f),
                EnemySpawn(EnemyKind.TROLL, 700f, 299f, 665f, 750f),
                EnemySpawn(EnemyKind.HATER_GEOPOLITICO, 940f, 212f, 870f, 1040f),
                EnemySpawn(EnemyKind.PROVOCADOR, 1280f, 412f, 1180f, 1470f),
                EnemySpawn(EnemyKind.HATER_GEOPOLITICO, 1440f, 240f, 1385f, 1500f),
                EnemySpawn(EnemyKind.TROLL, 1810f, 312f, 1760f, 1910f),
                EnemySpawn(EnemyKind.PROVOCADOR, 1860f, 412f, 1710f, 1990f),
            ),
            props = listOf(
                LevelProp(id = 201, type = PropType.CRATE, x = 250f, y = 424f),
                LevelProp(id = 202, type = PropType.EXPLOSIVE_BARREL, x = 635f, y = 420f),
                LevelProp(id = 203, type = PropType.EXPLOSIVE_BARREL, x = 1230f, y = 420f),
                LevelProp(id = 204, type = PropType.CRATE, x = 1790f, y = 424f),
            ),
        ),

        // LEVEL 3: El servidor de los bots
        LevelDefinition(
            index = 2,
            title = "3. Servidor de los Bots",
            subtitle = "Usa DATO MATA contra el copy-paste.",
            worldWidth = 2160f,
            theme = LevelTheme.BOT_SERVER,
            playerStartX = 72f,
            playerStartY = 390f,
            startingWater = 100,
            platforms = listOf(
                Platform(0f, 470f, 2160f, 70f),
                // Ascending server racks + sky bridge + split drop-down ledges
                Platform(190f, 384f, 165f, 22f, isOneWay = true),
                Platform(400f, 304f, 175f, 22f, isOneWay = true),
                Platform(620f, 224f, 220f, 22f, isOneWay = true),
                Platform(770f, 382f, 225f, 22f, isOneWay = true),
                Platform(1060f, 294f, 210f, 22f, isOneWay = true),
                Platform(1335f, 218f, 190f, 22f, isOneWay = true),
                Platform(1365f, 378f, 220f, 22f, isOneWay = true),
                Platform(1655f, 292f, 210f, 22f, isOneWay = true),
                Platform(1920f, 370f, 165f, 22f, isOneWay = true),
            ),
            hazards = listOf(
                Hazard(540f, 324f, 14f, 90f, "CENSURA", type = HazardType.LASER, laserMotion = LaserMotion.VERTICAL, moveRange = 54f, moveSpeed = 1.8f),
                Hazard(1165f, 200f, 78f, 270f, "BAN", type = HazardType.BAN_HAMMER, cycleDuration = 3.8f, phaseOffset = 0.6f),
                Hazard(1735f, 336f, 68f, 12f, "CENSURA", type = HazardType.LASER, laserMotion = LaserMotion.CIRCULAR, moveRange = 52f, moveSpeed = 1.8f),
            ),
            tanks = listOf(
                WaterTank(id = 1, x = 705f, y = 170f, amount = 60),
                WaterTank(id = 2, x = 1140f, y = 240f, amount = 65),
                WaterTank(id = 3, x = 1445f, y = 324f, amount = 60),
                WaterTank(id = 4, x = 1735f, y = 238f, amount = 65),
            ),
            spawns = listOf(
                EnemySpawn(EnemyKind.TROLL, 380f, 340f, 260f, 510f, initialFlight = EnemyItemType.DRON),
                EnemySpawn(EnemyKind.PROVOCADOR, 680f, 162f, 625f, 785f, initialFlight = EnemyItemType.HELICE),
                EnemySpawn(EnemyKind.HATER_GEOPOLITICO, 850f, 410f, 700f, 1080f),
                EnemySpawn(EnemyKind.TROLL, 1120f, 232f, 1065f, 1215f, initialFlight = EnemyItemType.GLOBOS),
                EnemySpawn(EnemyKind.EXTREMISTA, 1420f, 406f, 1310f, 1640f),
                EnemySpawn(EnemyKind.PROVOCADOR, 1410f, 158f, 1340f, 1470f, initialFlight = EnemyItemType.DRON),
                EnemySpawn(EnemyKind.HATER_GEOPOLITICO, 1950f, 410f, 1860f, 2090f),
                EnemySpawn(EnemyKind.EXTREMISTA, 1955f, 306f, 1925f, 2025f),
            ),
            props = listOf(
                LevelProp(id = 301, type = PropType.CRATE, x = 700f, y = 424f),
                LevelProp(id = 302, type = PropType.EXPLOSIVE_BARREL, x = 895f, y = 420f),
                LevelProp(id = 303, type = PropType.CRATE, x = 1320f, y = 424f),
                LevelProp(id = 304, type = PropType.EXPLOSIVE_BARREL, x = 1880f, y = 420f),
            ),
        ),

        // LEVEL 4: La fábrica de polémicas
        LevelDefinition(
            index = 3,
            title = "4. Fábrica de Polémicas",
            subtitle = "Todos los bandos en el mismo hilo.",
            worldWidth = 2300f,
            theme = LevelTheme.POLEMIC_FACTORY,
            playerStartX = 72f,
            playerStartY = 390f,
            startingWater = 100,
            platforms = listOf(
                Platform(0f, 470f, 2300f, 70f),
                // Asymmetric industrial catwalks & double-decker foundry stacks
                Platform(185f, 384f, 150f, 22f, isOneWay = true),
                Platform(390f, 294f, 215f, 22f, isOneWay = true),
                Platform(665f, 218f, 170f, 22f, isOneWay = true),
                Platform(685f, 376f, 240f, 22f, isOneWay = true),
                Platform(995f, 286f, 260f, 22f, isOneWay = true),
                Platform(1315f, 372f, 215f, 22f, isOneWay = true),
                Platform(1360f, 214f, 165f, 22f, isOneWay = true),
                Platform(1595f, 290f, 250f, 22f, isOneWay = true),
                Platform(1910f, 370f, 245f, 22f, isOneWay = true),
                Platform(1960f, 278f, 150f, 22f, isOneWay = true),
            ),
            hazards = listOf(
                Hazard(490f, 456f, 128f, 14f, "HUMO", type = HazardType.RETRACTABLE_SPIKES, cycleDuration = 3.0f),
                Hazard(910f, 405f, 96f, 14f, "CENSURA", type = HazardType.LASER, laserMotion = LaserMotion.HORIZONTAL, moveRange = 78f, moveSpeed = 1.7f),
                Hazard(1220f, 195f, 78f, 275f, "BAN", type = HazardType.BAN_HAMMER, cycleDuration = 3.5f, phaseOffset = 0.9f),
                Hazard(1640f, 434f, 48f, 48f, "ALGORITMO", type = HazardType.SAW, moveRange = 88f, moveSpeed = 2.2f),
                Hazard(2020f, 326f, 68f, 12f, "CENSURA", type = HazardType.LASER, laserMotion = LaserMotion.CIRCULAR, moveRange = 50f, moveSpeed = 2.0f, phaseOffset = 1.2f),
            ),
            tanks = listOf(
                WaterTank(id = 1, x = 232f, y = 330f, amount = 55),
                WaterTank(id = 2, x = 725f, y = 164f, amount = 65),
                WaterTank(id = 3, x = 1105f, y = 232f, amount = 70),
                WaterTank(id = 4, x = 1415f, y = 160f, amount = 65),
                WaterTank(id = 5, x = 1700f, y = 236f, amount = 70),
                WaterTank(id = 6, x = 2170f, y = 416f, amount = 60),
            ),
            spawns = listOf(
                EnemySpawn(EnemyKind.TROLL, 370f, 414f, 250f, 460f),
                EnemySpawn(EnemyKind.PROVOCADOR, 470f, 236f, 395f, 550f),
                EnemySpawn(EnemyKind.TROLL, 780f, 316f, 690f, 870f, initialFlight = EnemyItemType.HELICE),
                EnemySpawn(EnemyKind.EXTREMISTA, 790f, 406f, 660f, 1020f),
                EnemySpawn(EnemyKind.HATER_GEOPOLITICO, 1090f, 226f, 1000f, 1195f),
                EnemySpawn(EnemyKind.PROVOCADOR, 1380f, 412f, 1260f, 1600f),
                EnemySpawn(EnemyKind.PROVOCADOR, 1685f, 230f, 1600f, 1790f, initialFlight = EnemyItemType.DRON),
                EnemySpawn(EnemyKind.EXTREMISTA, 1980f, 406f, 1820f, 2210f),
                EnemySpawn(EnemyKind.HATER_GEOPOLITICO, 2005f, 218f, 1965f, 2055f),
            ),
            props = listOf(
                LevelProp(id = 401, type = PropType.CRATE, x = 290f, y = 424f),
                LevelProp(id = 402, type = PropType.EXPLOSIVE_BARREL, x = 720f, y = 420f),
                LevelProp(id = 403, type = PropType.CRATE, x = 1350f, y = 424f),
                LevelProp(id = 404, type = PropType.EXPLOSIVE_BARREL, x = 1860f, y = 420f),
                LevelProp(id = 405, type = PropType.CRATE, x = 1920f, y = 424f),
            ),
        ),

        // LEVEL 5: El Rey de los Comentarios (Boss Arena)
        LevelDefinition(
            index = 4,
            title = "5. Rey de los Comentarios",
            subtitle = "Jefe final. Administra cada gota.",
            worldWidth = 1120f,
            theme = LevelTheme.BOSS_THRONE,
            playerStartX = 110f,
            playerStartY = 390f,
            startingWater = 100,
            platforms = listOf(
                Platform(0f, 470f, 1120f, 70f),
                Platform(60f, 355f, 185f, 22f, isOneWay = true),
                Platform(875f, 355f, 185f, 22f, isOneWay = true),
                Platform(440f, 285f, 240f, 22f, isOneWay = true),
            ),
            hazards = emptyList(),
            tanks = listOf(
                WaterTank(id = 1, x = 128f, y = 301f, amount = 65, respawnable = true),
                WaterTank(id = 2, x = 948f, y = 301f, amount = 65, respawnable = true),
                WaterTank(id = 3, x = 538f, y = 231f, amount = 50, respawnable = true),
            ),
            spawns = listOf(
                EnemySpawn(EnemyKind.BOSS_REY, 810f, 342f, 260f, 940f),
            ),
            props = listOf(
                LevelProp(id = 501, type = PropType.CRATE, x = 320f, y = 424f),
                LevelProp(id = 502, type = PropType.EXPLOSIVE_BARREL, x = 620f, y = 420f),
                LevelProp(id = 503, type = PropType.CRATE, x = 760f, y = 424f),
            ),
            isBossLevel = true,
        ),
    )

    val levels: List<LevelDefinition> = ChapterCatalog.buildAllLevels(tutorialLevels)
}
