package com.example.game

object LevelCatalog {

    val levels: List<LevelDefinition> = listOf(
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
                // Ground floor segments
                Platform(0f, 470f, 1900f, 70f),
                // Mid urban ledges (step <= 105f)
                Platform(230f, 380f, 190f, 24f, isOneWay = true),
                Platform(500f, 320f, 210f, 24f, isOneWay = true),
                Platform(800f, 375f, 180f, 24f, isOneWay = true),
                Platform(1070f, 305f, 220f, 24f, isOneWay = true),
                Platform(1390f, 365f, 210f, 24f, isOneWay = true),
                Platform(1650f, 300f, 160f, 24f, isOneWay = true),
            ),
            hazards = listOf(
                Hazard(660f, 456f, 100f, 14f, "HILO"),
                Hazard(1280f, 456f, 95f, 14f, "FLAME"),
            ),
            tanks = listOf(
                WaterTank(id = 1, x = 560f, y = 266f, amount = 50),
                WaterTank(id = 2, x = 1150f, y = 251f, amount = 60),
                WaterTank(id = 3, x = 1690f, y = 246f, amount = 50),
            ),
            spawns = listOf(
                EnemySpawn(EnemyKind.TROLL, 420f, 420f, 320f, 610f),
                EnemySpawn(EnemyKind.TROLL, 560f, 270f, 505f, 665f),
                EnemySpawn(EnemyKind.PROVOCADOR, 870f, 416f, 780f, 1050f),
                EnemySpawn(EnemyKind.TROLL, 1140f, 255f, 1075f, 1245f),
                EnemySpawn(EnemyKind.PROVOCADOR, 1460f, 416f, 1390f, 1660f),
                EnemySpawn(EnemyKind.TROLL, 1680f, 420f, 1520f, 1830f),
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
                Platform(180f, 382f, 175f, 24f, isOneWay = true),
                Platform(420f, 295f, 200f, 24f, isOneWay = true),
                Platform(700f, 375f, 180f, 24f, isOneWay = true),
                Platform(940f, 295f, 210f, 24f, isOneWay = true),
                Platform(1230f, 360f, 195f, 24f, isOneWay = true),
                Platform(1480f, 278f, 220f, 24f, isOneWay = true),
                Platform(1760f, 360f, 190f, 24f, isOneWay = true),
            ),
            hazards = listOf(
                Hazard(480f, 456f, 120f, 14f, "BAIT"),
                Hazard(1030f, 456f, 130f, 14f, "SPAM"),
                Hazard(1550f, 456f, 120f, 14f, "DRAMA"),
            ),
            tanks = listOf(
                WaterTank(id = 1, x = 490f, y = 241f, amount = 55),
                WaterTank(id = 2, x = 1020f, y = 241f, amount = 60),
                WaterTank(id = 3, x = 1560f, y = 224f, amount = 65),
                WaterTank(id = 4, x = 1950f, y = 416f, amount = 50),
            ),
            spawns = listOf(
                EnemySpawn(EnemyKind.TROLL, 370f, 420f, 260f, 450f),
                EnemySpawn(EnemyKind.PROVOCADOR, 480f, 241f, 425f, 575f),
                EnemySpawn(EnemyKind.TROLL, 760f, 325f, 705f, 840f),
                EnemySpawn(EnemyKind.HATER_GEOPOLITICO, 980f, 239f, 945f, 1105f),
                EnemySpawn(EnemyKind.PROVOCADOR, 1280f, 416f, 1180f, 1470f),
                EnemySpawn(EnemyKind.HATER_GEOPOLITICO, 1540f, 222f, 1485f, 1650f),
                EnemySpawn(EnemyKind.TROLL, 1800f, 310f, 1765f, 1905f),
                EnemySpawn(EnemyKind.PROVOCADOR, 1860f, 416f, 1710f, 1990f),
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
                Platform(220f, 375f, 185f, 24f, isOneWay = true),
                Platform(470f, 285f, 230f, 24f, isOneWay = true),
                Platform(780f, 365f, 210f, 24f, isOneWay = true),
                Platform(1060f, 275f, 240f, 24f, isOneWay = true),
                Platform(1370f, 365f, 220f, 24f, isOneWay = true),
                Platform(1650f, 275f, 220f, 24f, isOneWay = true),
                Platform(1920f, 365f, 160f, 24f, isOneWay = true),
            ),
            hazards = listOf(
                Hazard(540f, 456f, 130f, 14f, "404"),
                Hazard(1140f, 456f, 140f, 14f, "PING"),
                Hazard(1720f, 456f, 130f, 14f, "LAG"),
            ),
            tanks = listOf(
                WaterTank(id = 1, x = 550f, y = 231f, amount = 60),
                WaterTank(id = 2, x = 1150f, y = 221f, amount = 65),
                WaterTank(id = 3, x = 1450f, y = 311f, amount = 60),
                WaterTank(id = 4, x = 1750f, y = 221f, amount = 65),
            ),
            spawns = listOf(
                EnemySpawn(EnemyKind.BOT, 380f, 405f, 260f, 510f),
                EnemySpawn(EnemyKind.BOT, 520f, 225f, 470f, 650f),
                EnemySpawn(EnemyKind.HATER_GEOPOLITICO, 850f, 414f, 700f, 1080f),
                EnemySpawn(EnemyKind.BOT, 1120f, 215f, 1065f, 1250f),
                EnemySpawn(EnemyKind.EXTREMISTA, 1420f, 408f, 1310f, 1640f),
                EnemySpawn(EnemyKind.BOT, 1700f, 215f, 1650f, 1820f),
                EnemySpawn(EnemyKind.HATER_GEOPOLITICO, 1950f, 414f, 1860f, 2090f),
                EnemySpawn(EnemyKind.EXTREMISTA, 1950f, 303f, 1920f, 2025f),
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
                Platform(200f, 378f, 185f, 24f, isOneWay = true),
                Platform(440f, 286f, 210f, 24f, isOneWay = true),
                Platform(730f, 365f, 220f, 24f, isOneWay = true),
                Platform(1020f, 272f, 240f, 24f, isOneWay = true),
                Platform(1330f, 362f, 230f, 24f, isOneWay = true),
                Platform(1620f, 275f, 235f, 24f, isOneWay = true),
                Platform(1920f, 360f, 230f, 24f, isOneWay = true),
            ),
            hazards = listOf(
                Hazard(490f, 456f, 140f, 14f, "HUMO"),
                Hazard(1070f, 456f, 150f, 14f, "VIRAL"),
                Hazard(1640f, 456f, 150f, 14f, "BARRO"),
            ),
            tanks = listOf(
                WaterTank(id = 1, x = 250f, y = 324f, amount = 55),
                WaterTank(id = 2, x = 520f, y = 232f, amount = 65),
                WaterTank(id = 3, x = 1110f, y = 218f, amount = 70),
                WaterTank(id = 4, x = 1430f, y = 308f, amount = 65),
                WaterTank(id = 5, x = 1710f, y = 221f, amount = 70),
                WaterTank(id = 6, x = 2170f, y = 416f, amount = 60),
            ),
            spawns = listOf(
                EnemySpawn(EnemyKind.TROLL, 370f, 420f, 250f, 460f),
                EnemySpawn(EnemyKind.PROVOCADOR, 510f, 232f, 445f, 605f),
                EnemySpawn(EnemyKind.BOT, 800f, 305f, 735f, 900f),
                EnemySpawn(EnemyKind.EXTREMISTA, 790f, 408f, 660f, 1020f),
                EnemySpawn(EnemyKind.HATER_GEOPOLITICO, 1100f, 216f, 1025f, 1210f),
                EnemySpawn(EnemyKind.PROVOCADOR, 1380f, 416f, 1260f, 1600f),
                EnemySpawn(EnemyKind.BOT, 1690f, 215f, 1625f, 1805f),
                EnemySpawn(EnemyKind.EXTREMISTA, 1980f, 408f, 1820f, 2210f),
                EnemySpawn(EnemyKind.HATER_GEOPOLITICO, 2000f, 304f, 1925f, 2100f),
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
            isBossLevel = true,
        ),
    )
}
