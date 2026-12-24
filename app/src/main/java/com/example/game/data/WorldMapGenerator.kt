package com.example.game.data

import com.example.game.model.BattleWeather
import com.example.game.model.TileType
import kotlin.math.abs

/**
 * Deterministic 80x80 (6,400 tiles — >10x larger than the original 20x31 map!) continent.
 * Rows 0..30, Cols 0..19 keep the original handcrafted heart intact so existing saves remain valid.
 */
object WorldMapGenerator {

    const val WIDTH = 80
    const val HEIGHT = 80

    private val CORE_ROWS: List<String> = listOf(
        "TTTTTTLLTTTT***TTTTT", // 0
        "TLVVVVLVV..IIII***TT", // 1
        "TVVVVVVVV..IIIIIIII*", // 2
        "TVVVVVVVVPPI..IIIII*", // 3
        "TVVVggggPPPIggggIII*", // 4
        "TLLVVVggPPPIgggII**T", // 5
        "TTAAATTTPPP..PPTTTTT", // 6
        "TTAAAATT..PP..PTTTTT", // 7
        "TTAAaATT..PP..PPgTTT", // 8
        "TTGGGGGGPPPP...TTTTT", // 9
        "TgggGGGPPTgP..TTTTTT", // 10
        "TgggGGGPTTggPPTTTTTT", // 11
        "TggWWGGPggGGPTTTTTTT", // 12
        "TTWWWWWPggggPWWTTTTT", // 13
        "TTWWWWWPGGggBWWTTTTT", // 14
        "TTTGGFFPFFGGPWWTTTTT", // 15
        "TTTGGGGPGSGGPGGTTTTT", // 16
        "TTHHHGGPGGMMMGGTTTTT", // 17
        "TTHhHGGPGGMmMGGTTTTT", // 18
        "TTGGPPPPPPPPPPGGTTTT", // 19
        "TTGGPGGGPGGGGPFFTTTT", // 20
        "TTFFPGGGSGGGGPGGTTTT", // 21
        "TgggPPgggggPPPggTTTT", // 22
        "TgggggggggggggggTTTT", // 23
        "TggggRgggggRggggTTTT", // 24
        "TTTTTTPPPPPGGTTTTTTT", // 25
        "TTPPPPPPPPPPPPPPPGTT", // 26
        "TTgAAAgPPggPP...gGTT", // 27
        "TTgAaAgPPggPP.P.gGTT", // 28
        "TTggPPPPPggPPPPPgGTT", // 29
        "TTTTTTTTTTTTPPTTTTTT"  // 30 (open south gate into Korallen-Küste!)
    )

    private val grid: Array<Array<TileType>> by lazy { buildGrid() }

    private fun hash(x: Int, y: Int): Int {
        var n = x * 374761393 + y * 668265263
        n = (n xor (n ushr 13)) * 1274126177
        return abs(n xor (n ushr 16)) % 100
    }

    private fun charToTile(c: Char): TileType = when (c) {
        'T' -> TileType.TREE
        'g' -> TileType.TALL_GRASS
        'P' -> TileType.PATH
        'W' -> TileType.WATER
        'B' -> TileType.BRIDGE
        'F' -> TileType.FLOWER
        'R' -> TileType.ROCK
        'H' -> TileType.HEAL_ROOF
        'h' -> TileType.HEAL_DOOR
        'M' -> TileType.SHOP_ROOF
        'm' -> TileType.SHOP_DOOR
        'A' -> TileType.ARENA_ROOF
        'a' -> TileType.ARENA_DOOR
        'S' -> TileType.SIGN
        '.' -> TileType.SHRINE_FLOOR
        'L' -> TileType.LAVA
        'V' -> TileType.VOLCANO_FLOOR
        'I' -> TileType.ICE_FLOOR
        '*' -> TileType.SNOW_TREE
        else -> TileType.GRASS
    }

    private fun buildGrid(): Array<Array<TileType>> {
        val g = Array(HEIGHT) { y ->
            Array(WIDTH) { x -> generateBiomeTile(x, y) }
        }

        // Copy original handcrafted heart verbatim
        for (y in CORE_ROWS.indices) {
            val row = CORE_ROWS[y]
            for (x in row.indices) {
                g[y][x] = charToTile(row[x])
            }
        }

        // Open wide East gateways from Grünwald heart (row 19, row 9, row 26)
        for (x in 14..24) {
            g[19][x] = TileType.PATH
            g[18][x] = if (x == 19) TileType.GRASS else g[18][x]
            g[26][x] = TileType.PATH
        }
        // Open South gateway from row 29..36 at cols 12..13
        for (y in 28..38) {
            g[y][12] = TileType.PATH
            g[y][13] = TileType.PATH
        }
        // Open North-East gateway from Eisgipfel (row 2..4, cols 17..26)
        for (x in 17..28) {
            g[3][x] = TileType.PATH
            g[4][x] = TileType.PATH
        }

        // Carve grand continent highways connecting ALL 10 regions cleanly
        // Major East-West Highways (rows 3, 19, 40, 66)
        carveRoadH(g, y = 3, xStart = 18, xEnd = 74)
        carveRoadH(g, y = 19, xStart = 14, xEnd = 74)
        carveRoadH(g, y = 40, xStart = 6, xEnd = 74)
        carveRoadH(g, y = 66, xStart = 6, xEnd = 74)

        // Major North-South Highways (cols 12, 34, 62)
        carveRoadV(g, x = 12, yStart = 26, yEnd = 72)
        carveRoadV(g, x = 34, yStart = 3, yEnd = 74)
        carveRoadV(g, x = 62, yStart = 3, yEnd = 74)

        // Outer border walls so players never step out of bounds visually
        for (x in 0 until WIDTH) {
            g[0][x] = borderTileFor(x, 0)
            g[HEIGHT - 1][x] = borderTileFor(x, HEIGHT - 1)
        }
        for (y in 0 until HEIGHT) {
            g[y][0] = borderTileFor(0, y)
            g[y][WIDTH - 1] = borderTileFor(WIDTH - 1, y)
        }

        // Build Regional Outposts (Heal Center + Shop + Arena Clearing!) in each major biome
        stampOutpost(g, cx = 34, cy = 15, floor = TileType.GRASS)       // Smaragd-Urwald
        stampOutpost(g, cx = 62, cy = 15, floor = TileType.SHRINE_FLOOR) // Donner-Wüste
        stampOutpost(g, cx = 12, cy = 44, floor = TileType.PATH)         // Korallen-Küste
        stampOutpost(g, cx = 40, cy = 40, floor = TileType.SHRINE_FLOOR) // Himmels-Plateau hub!
        stampOutpost(g, cx = 62, cy = 40, floor = TileType.SHRINE_FLOOR) // Kristall-Canyon
        stampOutpost(g, cx = 12, cy = 66, floor = TileType.ICE_FLOOR)    // Gletscher-Tundra
        stampOutpost(g, cx = 34, cy = 66, floor = TileType.SHRINE_FLOOR) // Schatten-Moor
        stampOutpost(g, cx = 62, cy = 66, floor = TileType.VOLCANO_FLOOR)// Magma-Kaldera

        // Ensure every single trainer and legendary spot coordinate is safely walkable!
        ExpandedSpeciesCatalog.extraTrainers.forEach { tr ->
            if (tr.mapX in 1 until WIDTH - 1 && tr.mapY in 1 until HEIGHT - 1) {
                g[tr.mapY][tr.mapX] = TileType.PATH
                if (tr.mapY + 1 < HEIGHT - 1 && !g[tr.mapY + 1][tr.mapX].walkable) {
                    g[tr.mapY + 1][tr.mapX] = TileType.PATH
                }
            }
        }
        ExpandedSpeciesCatalog.extraLegendarySpots.forEach { sp ->
            if (sp.mapX in 1 until WIDTH - 1 && sp.mapY in 1 until HEIGHT - 1) {
                g[sp.mapY][sp.mapX] = TileType.SHRINE_FLOOR
                if (sp.mapX - 1 > 0 && !g[sp.mapY][sp.mapX - 1].walkable) g[sp.mapY][sp.mapX - 1] = TileType.PATH
                if (sp.mapX + 1 < WIDTH - 1 && !g[sp.mapY][sp.mapX + 1].walkable) g[sp.mapY][sp.mapX + 1] = TileType.PATH
                if (sp.mapY + 1 < HEIGHT - 1 && !g[sp.mapY + 1][sp.mapX].walkable) g[sp.mapY + 1][sp.mapX] = TileType.PATH
                if (sp.mapY - 1 > 0 && !g[sp.mapY - 1][sp.mapX].walkable) g[sp.mapY - 1][sp.mapX] = TileType.PATH
            }
        }

        return g
    }

    private fun borderTileFor(x: Int, y: Int): TileType = when {
        y >= 55 && x < 30 -> TileType.SNOW_TREE
        y >= 55 && x >= 55 -> TileType.LAVA
        y < 26 && x >= 50 -> TileType.ROCK
        y in 26..54 && x in 20..49 -> TileType.WATER
        else -> TileType.TREE
    }

    private fun generateBiomeTile(x: Int, y: Int): TileType {
        val h = hash(x, y)
        return when {
            // Smaragd-Urwald (North-Center)
            y < 26 && x in 20..49 -> when {
                h < 14 -> TileType.TREE
                h < 46 -> TileType.TALL_GRASS
                h < 56 -> TileType.FLOWER
                h < 60 && (x % 7 == 0 || y % 6 == 0) -> TileType.WATER
                else -> TileType.GRASS
            }
            // Donner-Wüste (North-East)
            y < 26 && x >= 50 -> when {
                h < 12 -> TileType.ROCK
                h < 38 -> TileType.TALL_GRASS
                h < 43 -> TileType.SHRINE_FLOOR
                else -> TileType.PATH
            }
            // Korallen-Küste (Mid-West)
            y in 31..54 && x < 20 -> when {
                h < 10 -> TileType.TREE
                h < 22 -> TileType.WATER
                h < 46 -> TileType.TALL_GRASS
                h < 54 -> TileType.FLOWER
                else -> TileType.GRASS
            }
            // Schatz-Archipel (Center Sea & Islands!)
            y in 26..54 && x in 20..49 -> {
                val distHub = abs(x - 39) + abs(y - 40)
                when {
                    distHub <= 6 -> TileType.SHRINE_FLOOR
                    ((x - 28) * (x - 28) + (y - 34) * (y - 34)) <= 22 -> if (h < 45) TileType.TALL_GRASS else TileType.GRASS
                    ((x - 42) * (x - 42) + (y - 48) * (y - 48)) <= 24 -> if (h < 45) TileType.TALL_GRASS else TileType.GRASS
                    ((x - 25) * (x - 25) + (y - 47) * (y - 47)) <= 16 -> if (h < 40) TileType.TALL_GRASS else TileType.FLOWER
                    else -> TileType.WATER
                }
            }
            // Kristall-Canyon (Mid-East)
            y in 26..54 && x >= 50 -> when {
                h < 14 -> TileType.ROCK
                h < 42 -> TileType.TALL_GRASS
                h < 54 -> TileType.SHRINE_FLOOR
                else -> TileType.VOLCANO_FLOOR
            }
            // Gletscher-Tundra (South-West)
            y >= 55 && x < 30 -> when {
                h < 14 -> TileType.SNOW_TREE
                h < 42 -> TileType.TALL_GRASS
                h < 48 -> TileType.WATER
                else -> TileType.ICE_FLOOR
            }
            // Schatten-Moor (South-Center)
            y >= 55 && x in 30..54 -> when {
                h < 12 -> TileType.TREE
                h < 20 -> TileType.WATER
                h < 52 -> TileType.TALL_GRASS
                h < 60 -> TileType.SHRINE_FLOOR
                else -> TileType.GRASS
            }
            // Magma-Kaldera (South-East)
            else -> when {
                h < 14 -> TileType.LAVA
                h < 22 -> TileType.ROCK
                h < 48 -> TileType.TALL_GRASS
                else -> TileType.VOLCANO_FLOOR
            }
        }
    }

    private fun carveRoadH(g: Array<Array<TileType>>, y: Int, xStart: Int, xEnd: Int) {
        if (y !in 1 until HEIGHT - 1) return
        for (x in xStart..xEnd) {
            if (x !in 1 until WIDTH - 1) continue
            val t = g[y][x]
            g[y][x] = if (t == TileType.WATER || t == TileType.LAVA) TileType.BRIDGE else TileType.PATH
            if (y + 1 < HEIGHT - 1 && !g[y + 1][x].walkable) {
                g[y + 1][x] = if (g[y + 1][x] == TileType.WATER || g[y + 1][x] == TileType.LAVA) TileType.BRIDGE else TileType.PATH
            }
        }
    }

    private fun carveRoadV(g: Array<Array<TileType>>, x: Int, yStart: Int, yEnd: Int) {
        if (x !in 1 until WIDTH - 1) return
        for (y in yStart..yEnd) {
            if (y !in 1 until HEIGHT - 1) continue
            val t = g[y][x]
            g[y][x] = if (t == TileType.WATER || t == TileType.LAVA) TileType.BRIDGE else TileType.PATH
            if (x + 1 < WIDTH - 1 && !g[y][x + 1].walkable) {
                g[y][x + 1] = if (g[y][x + 1] == TileType.WATER || g[y][x + 1] == TileType.LAVA) TileType.BRIDGE else TileType.PATH
            }
        }
    }

    private fun stampOutpost(g: Array<Array<TileType>>, cx: Int, cy: Int, floor: TileType) {
        for (dy in -4..4) {
            for (dx in -4..4) {
                val x = cx + dx
                val y = cy + dy
                if (x in 1 until WIDTH - 1 && y in 1 until HEIGHT - 1) {
                    g[y][x] = if (abs(dx) <= 1 || abs(dy) <= 1) TileType.PATH else floor
                }
            }
        }
        // Mini Heal Center on NW corner of outpost
        g[cy - 3][cx - 3] = TileType.HEAL_ROOF
        g[cy - 3][cx - 2] = TileType.HEAL_ROOF
        g[cy - 2][cx - 3] = TileType.HEAL_DOOR
        g[cy - 2][cx - 2] = TileType.HEAL_ROOF
        // Mini Market on NE corner of outpost
        g[cy - 3][cx + 2] = TileType.SHOP_ROOF
        g[cy - 3][cx + 3] = TileType.SHOP_ROOF
        g[cy - 2][cx + 2] = TileType.SHOP_DOOR
        g[cy - 2][cx + 3] = TileType.SHOP_ROOF
    }

    fun tileAt(x: Int, y: Int): TileType {
        if (x < 0 || y < 0 || y >= HEIGHT || x >= WIDTH) return TileType.TREE
        return grid[y][x]
    }

    fun getAreaName(x: Int, y: Int): String = when {
        // Original Core Heart (0..19, 0..30)
        x < 20 && y <= 30 -> when {
            y >= 26 && x >= 11 -> "Geister-Turm"
            y >= 26 -> "Wald-Arena"
            y <= 4 && x in 7..11 -> "Liga-Tempel"
            y <= 5 && x <= 6 -> "Vulkan-Pfad"
            y <= 5 && x >= 12 -> "Eisgipfel"
            y <= 9 && x <= 7 -> "Sonnen-Arena"
            y <= 9 && x >= 12 -> "Sturmschrein"
            y <= 11 -> "Nord-Hain"
            y in 12..15 -> "Route 1"
            y >= 21 -> "Süd-Wiese"
            else -> "Grünwald"
        }
        // 9 Vast New Continent Regions!
        y < 26 && x in 20..49 -> "Smaragd-Urwald"
        y < 26 && x >= 50 -> "Donner-Wüste"
        y in 31..54 && x < 20 -> "Korallen-Küste"
        y in 26..54 && x in 20..49 -> if (abs(x - 39) + abs(y - 40) <= 6) "Himmels-Plateau" else "Schatz-Archipel"
        y in 26..54 && x >= 50 -> "Kristall-Canyon"
        y >= 55 && x < 30 -> "Gletscher-Tundra"
        y >= 55 && x in 30..54 -> "Schatten-Moor"
        else -> "Magma-Kaldera"
    }

    fun weatherAt(x: Int, y: Int): BattleWeather = when {
        x < 20 && y <= 5 && x <= 6 -> BattleWeather.SUN
        x < 20 && y <= 5 && x >= 12 -> BattleWeather.SNOW
        x < 20 && y <= 9 && x >= 12 -> BattleWeather.STORM
        y < 26 && x >= 50 -> BattleWeather.SUN     // Donner-Wüste
        y >= 55 && x < 30 -> BattleWeather.SNOW    // Gletscher-Tundra
        y >= 55 && x >= 55 -> BattleWeather.SUN    // Magma-Kaldera
        y in 26..54 && x in 20..49 -> BattleWeather.STORM // Schatz-Archipel
        else -> BattleWeather.CLEAR
    }

    fun biomeMinimapColor(x: Int, y: Int): Long {
        val t = tileAt(x, y)
        return when (t) {
            TileType.WATER -> 0xFF1E88E5
            TileType.LAVA -> 0xFFD84315
            TileType.PATH, TileType.BRIDGE -> 0xFFE6C88A
            TileType.ICE_FLOOR -> 0xFF80DEEA
            TileType.SNOW_TREE -> 0xFFE0F7FA
            TileType.VOLCANO_FLOOR -> 0xFF5D4037
            TileType.SHRINE_FLOOR -> 0xFFFFD54F
            TileType.HEAL_DOOR, TileType.HEAL_ROOF -> 0xFFE53935
            TileType.SHOP_DOOR, TileType.SHOP_ROOF -> 0xFF1565C0
            TileType.ARENA_DOOR, TileType.ARENA_ROOF -> 0xFFFF8F00
            TileType.TREE -> 0xFF1B5E20
            TileType.ROCK -> 0xFF6D4C41
            else -> when {
                y < 26 && x >= 50 -> 0xFFD4AC5B
                y >= 55 && x in 30..54 -> 0xFF4A148C
                else -> 0xFF4CAF50
            }
        }
    }
}
