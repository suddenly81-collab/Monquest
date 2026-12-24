package com.example.game.data

import androidx.compose.ui.graphics.Color
import com.example.game.model.MonType
import com.example.game.model.SpeciesDef
import com.example.game.model.TrainerDef
import com.example.game.model.TravelDestination
import com.example.game.model.WorldLegendarySpot

enum class SpriteArchetype {
    DRAGON, PHOENIX, BEAST, SERPENT, GOLEM, GHOST, AQUA, BEETLE, SHELL, BEAR, PIXIE, FOX
}

/**
 * Generates 216 additional unique German-named species (#25–#240) across all 12 elemental types
 * (bringing the MonDex to 240 total — 10x the previous 24!), plus 15 extra Trainers,
 * 17 extra Legendary shrines, and 8 new Fly/Fast-Travel destinations across the 80x80 continent.
 */
object ExpandedSpeciesCatalog {

    private data class TypePalette(
        val type: MonType,
        val habitat: String,
        val baseMoves: List<String>,
        val eliteMoves: List<String>,
        val primaries: List<Color>,
        val accents: List<Color>,
        val prefixes: List<String>,
        val suffixes: List<String>,
        val archetypes: List<SpriteArchetype>
    )

    private val typeSpecs: List<TypePalette> = listOf(
        TypePalette(
            type = MonType.FIRE,
            habitat = "Magma-Kaldera & Vulkan-Pfad",
            baseMoves = listOf("kratzer", "glut", "heuler", "flammensturm"),
            eliteMoves = listOf("flammensturm", "feuerodem", "schwerttanz", "drachenklaue"),
            primaries = listOf(Color(0xFFE65100), Color(0xFFD84315), Color(0xFFEF5350), Color(0xFFC62828), Color(0xFFFF6F00), Color(0xFFBF360C)),
            accents = listOf(Color(0xFFFFD54F), Color(0xFFFFEE58), Color(0xFFFFAB40), Color(0xFFFF8A65), Color(0xFFFFF59D), Color(0xFF00897B)),
            prefixes = listOf("Glut", "Brand", "Asche", "Lava", "Funken", "Sonnen", "Kohl", "Fackel", "Magma", "Inferno", "Pyro", "Flamm", "Zunder", "Feuer", "Schwel", "Vulkan", "Phönix", "Drachen"),
            suffixes = listOf("welp", "krall", "falke", "kater", "wiesel", "echse", "bison", "greif", "molch", "cobra", "käfer", "skorp", "golem", "wolf", "drake", "lord", "könig", "titan"),
            archetypes = listOf(SpriteArchetype.FOX, SpriteArchetype.BEAST, SpriteArchetype.PHOENIX, SpriteArchetype.DRAGON, SpriteArchetype.SERPENT, SpriteArchetype.GOLEM)
        ),
        TypePalette(
            type = MonType.WATER,
            habitat = "Korallen-Küste & Schatz-Archipel",
            baseMoves = listOf("tackle", "aquaknarre", "haertner", "wellenbrecher"),
            eliteMoves = listOf("wellenbrecher", "hydropumpe", "eisstrahl", "genesung"),
            primaries = listOf(Color(0xFF0277BD), Color(0xFF039BE5), Color(0xFF00838F), Color(0xFF1565C0), Color(0xFF0097A7), Color(0xFF0D47A1)),
            accents = listOf(Color(0xFF81D4FA), Color(0xFF80DEEA), Color(0xFFE0F7FA), Color(0xFF4FC3F7), Color(0xFFFFD54F), Color(0xFFFFAB91)),
            prefixes = listOf("Tropf", "Wellen", "Korall", "Perl", "Flut", "Strudel", "Gischt", "Lagun", "Riff", "Tiefsee", "Ozean", "Delfin", "Gezeit", "Schaum", "Anker", "Mahl", "Aqua", "Levi"),
            suffixes = listOf("fisch", "rochen", "krabbe", "otter", "pingu", "schild", "hai", "aal", "wal", "nautilus", "qualle", "schneck", "drake", "manta", "seepferd", "lord", "wache", "titan"),
            archetypes = listOf(SpriteArchetype.AQUA, SpriteArchetype.SHELL, SpriteArchetype.SERPENT, SpriteArchetype.DRAGON, SpriteArchetype.PIXIE, SpriteArchetype.BEAR)
        ),
        TypePalette(
            type = MonType.GRASS,
            habitat = "Smaragd-Urwald & Wald-Arena",
            baseMoves = listOf("tackle", "blattwurf", "schlafpuder", "rankenhieb"),
            eliteMoves = listOf("rankenhieb", "schlafpuder", "genesung", "bodyslam"),
            primaries = listOf(Color(0xFF2E7D32), Color(0xFF43A047), Color(0xFF558B2F), Color(0xFF33691E), Color(0xFF00695C), Color(0xFF689F38)),
            accents = listOf(Color(0xFFA5D6A7), Color(0xFFFFF59D), Color(0xFFF48FB1), Color(0xFFC5E1A5), Color(0xFFFFCC80), Color(0xFF80CBC4)),
            prefixes = listOf("Spross", "Blatt", "Moos", "Farn", "Dorn", "Ranken", "Lianen", "Klee", "Efeu", "Wurzel", "Bambus", "Orchi", "Waldes", "Urwald", "Smaragd", "Garten", "Flora", "Gaia"),
            suffixes = listOf("käfer", "frosch", "hirsch", "eule", "blüte", "raupe", "schneck", "mantis", "panzer", "baer", "wolf", "geist", "drake", "luchs", "wächter", "krone", "fürst", "titan"),
            archetypes = listOf(SpriteArchetype.BEETLE, SpriteArchetype.PIXIE, SpriteArchetype.SHELL, SpriteArchetype.BEAST, SpriteArchetype.DRAGON, SpriteArchetype.BEAR)
        ),
        TypePalette(
            type = MonType.ELECTRIC,
            habitat = "Donner-Wüste & Sturmschrein",
            baseMoves = listOf("donnerschock", "donnerwelle", "tackle", "blitzschlag"),
            eliteMoves = listOf("blitzschlag", "donnerkeil", "donnerwelle", "sturmflug"),
            primaries = listOf(Color(0xFFF9A825), Color(0xFFFBC02D), Color(0xFFFFB300), Color(0xFFFF8F00), Color(0xFF00838F), Color(0xFF37474F)),
            accents = listOf(Color(0xFF263238), Color(0xFFE53935), Color(0xFF4FC3F7), Color(0xFFFFFFFF), Color(0xFFFFF176), Color(0xFF76FF03)),
            prefixes = listOf("Funk", "Volt", "Blitz", "Strom", "Spann", "Donner", "Knistern", "Ampere", "Plasm", "Sturm", "Magnet", "Tesla", "Watt", "Impuls", "Lades", "Gewitt", "Elektro", "Raiju"),
            suffixes = listOf("hase", "kater", "marder", "vogel", "käfer", "gecko", "panther", "aal", "widder", "spinne", "falk", "pferd", "drake", "löwe", "golem", "wolf", "könig", "titan"),
            archetypes = listOf(SpriteArchetype.FOX, SpriteArchetype.BEAST, SpriteArchetype.PHOENIX, SpriteArchetype.BEETLE, SpriteArchetype.SERPENT, SpriteArchetype.DRAGON)
        ),
        TypePalette(
            type = MonType.ICE,
            habitat = "Gletscher-Tundra & Eisgipfel",
            baseMoves = listOf("tackle", "eisstrahl", "haertner", "windstoss"),
            eliteMoves = listOf("eisstrahl", "blizzard", "genesung", "sturmflug"),
            primaries = listOf(Color(0xFF0288D1), Color(0xFF00ACC1), Color(0xFF4DD0E1), Color(0xFF26C6DA), Color(0xFF5C6BC0), Color(0xFF78909C)),
            accents = listOf(Color(0xFFE0F7FA), Color(0xFFFFFFFF), Color(0xFFB3E5FC), Color(0xFF80DEEA), Color(0xFF90CAF9), Color(0xFFFFD54F)),
            prefixes = listOf("Frost", "Eis", "Schnee", "Gletsch", "Hagel", "Reif", "Krist", "Nord", "Arktis", "Polar", "Winter", "Zapfen", "Flock", "Kälte", "Glaz", "Schneid", "Tundra", "Boreas"),
            suffixes = listOf("fuchs", "bär", "pingu", "hase", "eule", "wolf", "hirsch", "robb", "schwan", "spinne", "drake", "golem", "geist", "mammut", "phönix", "lord", "kaiser", "titan"),
            archetypes = listOf(SpriteArchetype.FOX, SpriteArchetype.BEAR, SpriteArchetype.PHOENIX, SpriteArchetype.GOLEM, SpriteArchetype.GHOST, SpriteArchetype.DRAGON)
        ),
        TypePalette(
            type = MonType.ROCK,
            habitat = "Kristall-Canyon & Donner-Wüste",
            baseMoves = listOf("tackle", "haertner", "steinwurf", "kristallkante"),
            eliteMoves = listOf("kristallkante", "bodyslam", "haertner", "schwerttanz"),
            primaries = listOf(Color(0xFF6D4C41), Color(0xFF795548), Color(0xFF8D6E63), Color(0xFF5D4037), Color(0xFF4E342E), Color(0xFF546E7A)),
            accents = listOf(Color(0xFF4DD0E1), Color(0xFFFFD54F), Color(0xFFE040FB), Color(0xFFFFAB40), Color(0xFFA1887F), Color(0xFF80CBC4)),
            prefixes = listOf("Kiesel", "Fels", "Granit", "Quarz", "Opal", "Rubin", "Saphir", "Basalt", "Schiefer", "Canyon", "Sand", "Marmor", "Diamant", "Bernstein", "Gneis", "Titan", "Relikt", "Monolith"),
            suffixes = listOf("krab", "käfer", "block", "schild", "raptor", "schlange", "widder", "wurm", "bison", "gargoyl", "drake", "golem", "titan", "riese", "wächter", "könig", "fürst", "koloss"),
            archetypes = listOf(SpriteArchetype.SHELL, SpriteArchetype.GOLEM, SpriteArchetype.BEETLE, SpriteArchetype.SERPENT, SpriteArchetype.BEAR, SpriteArchetype.DRAGON)
        ),
        TypePalette(
            type = MonType.FLYING,
            habitat = "Himmels-Plateau & Smaragd-Urwald",
            baseMoves = listOf("tackle", "windstoss", "heuler", "sturmflug"),
            eliteMoves = listOf("sturmflug", "drachenklaue", "genesung", "donnerwelle"),
            primaries = listOf(Color(0xFF5C6BC0), Color(0xFF3F51B5), Color(0xFF7986CB), Color(0xFF283593), Color(0xFF0277BD), Color(0xFF607D8B)),
            accents = listOf(Color(0xFFE8EAF6), Color(0xFFFFD54F), Color(0xFF81D4FA), Color(0xFFFF8A65), Color(0xFFFFFFFF), Color(0xFF80CBC4)),
            prefixes = listOf("Wind", "Brisen", "Feder", "Wolken", "Sturm", "Segel", "Adler", "Falke", "Schwalb", "Horizont", "Äther", "Himmel", "Böen", "Nebel", "Orkan", "Zephyr", "Aeros", "Sky"),
            suffixes = listOf("pieps", "spatz", "taub", "schwalb", "falk", "adler", "kranich", "kolibri", "kondor", "greif", "pelikan", "manta", "drake", "albatros", "harpye", "lord", "wächter", "titan"),
            archetypes = listOf(SpriteArchetype.PHOENIX, SpriteArchetype.PIXIE, SpriteArchetype.DRAGON, SpriteArchetype.BEAST, SpriteArchetype.SERPENT, SpriteArchetype.FOX)
        ),
        TypePalette(
            type = MonType.PSYCHIC,
            habitat = "Himmels-Plateau & Schatten-Moor",
            baseMoves = listOf("heuler", "schattenhauch", "genesung", "psychostrahl"),
            eliteMoves = listOf("psychostrahl", "spukball", "genesung", "sternenfall"),
            primaries = listOf(Color(0xFFEC407A), Color(0xFFD81B60), Color(0xFFAB47BC), Color(0xFF8E24AA), Color(0xFFAD1457), Color(0xFFBA68C8)),
            accents = listOf(Color(0xFFF8BBD0), Color(0xFFFFF59D), Color(0xFF80DEEA), Color(0xFFE1BEE7), Color(0xFFFFFFFF), Color(0xFFFFD54F)),
            prefixes = listOf("Gedank", "Traum", "Tele", "Aura", "Prism", "Stern", "Mond", "Mirag", "Orakel", "Mind", "Vision", "Sphinx", "Karma", "Nebul", "Kosm", "Astral", "Psycho", "Chrono"),
            suffixes = listOf("fuchs", "katz", "eule", "libell", "qualle", "fee", "spiegel", "luchs", "wächter", "schlange", "drake", "golem", "sphinx", "moth", "weiser", "fürst", "orakel", "titan"),
            archetypes = listOf(SpriteArchetype.PIXIE, SpriteArchetype.FOX, SpriteArchetype.GHOST, SpriteArchetype.AQUA, SpriteArchetype.PHOENIX, SpriteArchetype.DRAGON)
        ),
        TypePalette(
            type = MonType.GHOST,
            habitat = "Schatten-Moor & Geister-Turm",
            baseMoves = listOf("schattenhauch", "heuler", "irrlichtstoss", "spukball"),
            eliteMoves = listOf("spukball", "irrlichtstoss", "finsteraura", "psychostrahl"),
            primaries = listOf(Color(0xFF6A1B9A), Color(0xFF4A148C), Color(0xFF5E35B1), Color(0xFF4527A0), Color(0xFF7B1FA2), Color(0xFF311B92)),
            accents = listOf(Color(0xFFEA80FC), Color(0xFF80DEEA), Color(0xFFFF1744), Color(0xFFB388FF), Color(0xFFFFD54F), Color(0xFF69F0AE)),
            prefixes = listOf("Irr", "Spuk", "Nebel", "Gruft", "Sarg", "Klag", "Phantom", "Seelen", "Geist", "Moor", "Flüster", "Dämmer", "Krypt", "Nacht", "Bann", "Wisp", "Reven", "Nekro"),
            suffixes = listOf("licht", "maske", "puppe", "kerze", "glocke", "lampe", "schleier", "rabe", "fuchs", "ritter", "sense", "drake", "wolf", "geist", "lord", "fürst", "graf", "titan"),
            archetypes = listOf(SpriteArchetype.GHOST, SpriteArchetype.FOX, SpriteArchetype.PHOENIX, SpriteArchetype.DRAGON, SpriteArchetype.BEETLE, SpriteArchetype.GOLEM)
        ),
        TypePalette(
            type = MonType.DRAGON,
            habitat = "Kristall-Canyon & Magma-Kaldera",
            baseMoves = listOf("kratzer", "drachenklaue", "heuler", "drachenpuls"),
            eliteMoves = listOf("drachenpuls", "drachenklaue", "schwerttanz", "sternenfall"),
            primaries = listOf(Color(0xFF3949AB), Color(0xFF303F9F), Color(0xFF1A237E), Color(0xFF00695C), Color(0xFF4527A0), Color(0xFFB71C1C)),
            accents = listOf(Color(0xFFFFD54F), Color(0xFF80DEEA), Color(0xFFFF8A65), Color(0xFFC5CAE9), Color(0xFF69F0AE), Color(0xFFFFAB40)),
            prefixes = listOf("Klein", "Jung", "Schupp", "Klauen", "Wyrm", "Drako", "Komet", "Azur", "Rubin", "Smaragd", "Obsid", "Kaiser", "Stern", "Urzeit", "Gipfel", "Himmel", "Myth", "Apex"),
            suffixes = listOf("drake", "wyrm", "lind", "echse", "greif", "basil", "raptor", "schlange", "hydra", "flügel", "wache", "lord", "kaiser", "fürst", "titan", "stern", "legende", "gott"),
            archetypes = listOf(SpriteArchetype.DRAGON, SpriteArchetype.SERPENT, SpriteArchetype.PHOENIX, SpriteArchetype.BEAST, SpriteArchetype.GOLEM, SpriteArchetype.AQUA)
        ),
        TypePalette(
            type = MonType.DARK,
            habitat = "Schatten-Moor & Donner-Wüste",
            baseMoves = listOf("kratzer", "heuler", "finsteraura", "bodyslam"),
            eliteMoves = listOf("finsteraura", "spukball", "schwerttanz", "genesung"),
            primaries = listOf(Color(0xFF263238), Color(0xFF37474F), Color(0xFF212121), Color(0xFF455A64), Color(0xFF3E2723), Color(0xFF1C262B)),
            accents = listOf(Color(0xFFFFD54F), Color(0xFFFF5252), Color(0xFFCE93D8), Color(0xFF4FC3F7), Color(0xFFFF8A65), Color(0xFF76FF03)),
            prefixes = listOf("Dunkel", "Mond", "Schatt", "Finster", "Nacht", "Raben", "Kralle", "Zwiel", "Onyx", "Grimm", "Sneak", "Wolf", "Panth", "Stahl", "Eclips", "Dread", "Noct", "Abyss"),
            suffixes = listOf("fuchs", "katz", "hund", "hyäne", "rabe", "skorp", "marder", "wolf", "panther", "tiger", "schlange", "bär", "drake", "ritter", "jäger", "fürst", "könig", "titan"),
            archetypes = listOf(SpriteArchetype.FOX, SpriteArchetype.BEAST, SpriteArchetype.BEAR, SpriteArchetype.SERPENT, SpriteArchetype.PHOENIX, SpriteArchetype.DRAGON)
        ),
        TypePalette(
            type = MonType.NORMAL,
            habitat = "Süd-Wiese, Route 1 & Smaragd-Urwald",
            baseMoves = listOf("tackle", "heuler", "haertner", "bodyslam"),
            eliteMoves = listOf("bodyslam", "schwerttanz", "genesung", "drachenklaue"),
            primaries = listOf(Color(0xFFBCAAA4), Color(0xFFA1887F), Color(0xFF8D6E63), Color(0xFF90A4AE), Color(0xFFD7CCC8), Color(0xFFB0BEC5)),
            accents = listOf(Color(0xFFFFF3E0), Color(0xFFFFCCBC), Color(0xFFFFFFFF), Color(0xFFFFE082), Color(0xFFCFD8DC), Color(0xFFEF9A9A)),
            prefixes = listOf("Fluff", "Pummel", "Wiesen", "Feld", "Wald", "Tal", "Berg", "Taps", "Schnuff", "Knuff", "Stolz", "Edel", "Stark", "Ries", "Silber", "Gold", "König", "Uralt"),
            suffixes = listOf("maus", "hase", "dach", "bär", "hirsch", "lama", "panda", "igel", "hamst", "pony", "stier", "löwe", "greif", "wächter", "hüter", "fürst", "kaiser", "titan"),
            archetypes = listOf(SpriteArchetype.BEAST, SpriteArchetype.BEAR, SpriteArchetype.FOX, SpriteArchetype.PIXIE, SpriteArchetype.SHELL, SpriteArchetype.GOLEM)
        )
    )

    private val archetypeMap = mutableMapOf<String, SpriteArchetype>()

    val extraSpeciesList: List<SpeciesDef> by lazy { buildExtraSpecies() }

    private fun buildExtraSpecies(): List<SpeciesDef> {
        val out = mutableListOf<SpeciesDef>()
        var dex = 25

        typeSpecs.forEach { spec ->
            // 18 species per type = 6 distinct 3-stage evolution chains (base -> mid -> final)!
            for (chain in 0 until 6) {
                val baseIndex = chain * 3
                val midIndex = chain * 3 + 1
                val finalIndex = chain * 3 + 2

                val baseId = "m_${spec.type.name.lowercase()}_${chain}_a"
                val midId = "m_${spec.type.name.lowercase()}_${chain}_b"
                val finalId = "m_${spec.type.name.lowercase()}_${chain}_c"

                val primary = spec.primaries[chain % spec.primaries.size]
                val accent = spec.accents[chain % spec.accents.size]
                val arch = spec.archetypes[chain % spec.archetypes.size]

                val isLegendaryChain = chain == 5
                val baseName = "${spec.prefixes[baseIndex]}${spec.suffixes[baseIndex]}"
                val midName = "${spec.prefixes[midIndex]}${spec.suffixes[midIndex]}"
                val finalName = "${spec.prefixes[finalIndex]}${spec.suffixes[finalIndex]}"

                archetypeMap[baseId] = arch
                archetypeMap[midId] = arch
                archetypeMap[finalId] = arch

                val statBoost = chain * 4 + (if (isLegendaryChain) 16 else 0)

                out += SpeciesDef(
                    id = baseId,
                    dexNumber = dex++,
                    name = baseName,
                    evolveLevel = 14 + chain * 2,
                    evolveToSpeciesId = midId,
                    type = spec.type,
                    baseHp = 40 + statBoost,
                    baseAtk = 42 + statBoost,
                    baseDef = 38 + statBoost,
                    baseSpeed = 44 + (chain * 3),
                    catchRate = (0.68f - chain * 0.08f).coerceAtLeast(0.18f),
                    habitat = spec.habitat,
                    description = "Ein wildes ${spec.type.label}-Monster aus ${spec.habitat}. Entwickelt sich auf Lv. ${14 + chain * 2} zu $midName!",
                    moves = spec.baseMoves,
                    primaryColor = primary,
                    accentColor = accent,
                    isLegendary = isLegendaryChain
                )

                out += SpeciesDef(
                    id = midId,
                    dexNumber = dex++,
                    name = midName,
                    evolveLevel = 28 + chain * 3,
                    evolveToSpeciesId = finalId,
                    type = spec.type,
                    baseHp = 58 + statBoost,
                    baseAtk = 62 + statBoost,
                    baseDef = 54 + statBoost,
                    baseSpeed = 60 + (chain * 3),
                    catchRate = (0.44f - chain * 0.05f).coerceAtLeast(0.14f),
                    habitat = spec.habitat,
                    description = "Starke Mittelstufe von $baseName. Entwickelt sich auf Lv. ${28 + chain * 3} zu $finalName!",
                    moves = listOf(spec.baseMoves[1], spec.baseMoves[3], spec.eliteMoves[1], spec.eliteMoves[2]),
                    primaryColor = primary,
                    accentColor = accent,
                    isLegendary = isLegendaryChain
                )

                out += SpeciesDef(
                    id = finalId,
                    dexNumber = dex++,
                    name = finalName,
                    evolvedName = "Mega-$finalName",
                    evolveLevel = 48 + chain * 4,
                    type = spec.type,
                    baseHp = 78 + statBoost,
                    baseAtk = 84 + statBoost,
                    baseDef = 72 + statBoost,
                    baseSpeed = 76 + (chain * 3),
                    catchRate = if (isLegendaryChain) 0.12f else (0.28f - chain * 0.03f).coerceAtLeast(0.14f),
                    habitat = if (isLegendaryChain) "${spec.habitat} (Legendär)" else spec.habitat,
                    description = if (isLegendaryChain) {
                        "Ein legendäres ${spec.type.label}-Wesen voller uralter Kraft aus ${spec.habitat}!"
                    } else {
                        "Mächtige Endstufe von $baseName und $midName! Beherrscht verheerende ${spec.type.label}-Attacken."
                    },
                    moves = spec.eliteMoves,
                    primaryColor = primary,
                    accentColor = accent,
                    isLegendary = isLegendaryChain
                )
            }
        }
        return out
    }

    fun archetypeFor(speciesId: String): SpriteArchetype {
        if (extraSpeciesList.isEmpty()) buildExtraSpecies()
        return archetypeMap[speciesId] ?: SpriteArchetype.BEAST
    }

    // 15 extra Trainers spread across the 80x80 continent (incl. 6 new Arena Leaders -> 12 Orden total!)
    val extraTrainers: List<TrainerDef> = listOf(
        TrainerDef("jung_pia", "Entdeckerin Pia", "Smaragd-Urwald", 28, 18, "Der Smaragd-Urwald steckt voller Geheimnisse!", "Stark! Hier sind 600 Münzen!", 600, badgeName = null, isArena = false, team = listOf("m_grass_1_b" to 18, "m_flying_0_b" to 20), coatColor = Color(0xFF43A047)),
        TrainerDef("arena_urwald", "Meister Tarzan", "Urwald-Arena", 34, 15, "Willkommen in der Urwald-Arena! Bereit für den Dschungel-Orden?", "Wahnsinn! Der Dschungel-Orden gehört dir! +1200 Münzen.", 1200, badgeName = "Dschungel-Orden", isArena = true, team = listOf("m_grass_2_b" to 24, "m_grass_4_b" to 26, "m_grass_5_c" to 30), coatColor = Color(0xFF1B5E20)),
        TrainerDef("nomad_ali", "Wüstenläufer Ali", "Donner-Wüste", 54, 19, "In der heißen Donner-Wüste bestehen nur die Schnellsten!", "Beeindruckend! +750 Münzen!", 750, badgeName = null, isArena = false, team = listOf("m_electric_1_b" to 24, "m_rock_1_b" to 26), coatColor = Color(0xFFF9A825)),
        TrainerDef("arena_wueste", "Königin Zara", "Wüsten-Arena", 62, 15, "Blitz und Sandsturm werden dich testen!", "Der Wüsten-Orden ist dein! +1400 Münzen.", 1400, badgeName = "Wüsten-Orden", isArena = true, team = listOf("m_electric_3_b" to 30, "m_rock_3_b" to 32, "m_electric_5_c" to 36), coatColor = Color(0xFFE65100)),
        TrainerDef("kaeptn_max", "Kapitän Max", "Korallen-Küste", 12, 38, "Ahoi! Hast du genug Mumm für ein Küstenduell?", "Respekt, Matrose! +700 Münzen!", 700, badgeName = null, isArena = false, team = listOf("m_water_1_b" to 20, "seeungeheuer" to 22), coatColor = Color(0xFF0277BD)),
        TrainerDef("arena_kueste", "Admiral Nils", "Küsten-Arena", 12, 44, "Die Wellen der Korallen-Küste gehören mir!", "Großartig! Der Flut-Orden gehört dir! +1300 Münzen.", 1300, badgeName = "Flut-Orden", isArena = true, team = listOf("m_water_2_b" to 26, "seeungeheuer" to 28, "m_water_5_c" to 32), coatColor = Color(0xFF0D47A1)),
        TrainerDef("surfer_lena", "Surferin Lena", "Schatz-Archipel", 30, 34, "Auf dieser Insel trainieren echte Insel-Meister!", "Cool gekämpft! +850 Münzen!", 850, badgeName = null, isArena = false, team = listOf("m_water_3_b" to 28, "m_flying_2_b" to 30), coatColor = Color(0xFF00ACC1)),
        TrainerDef("arena_canyon", "Felsmeister Kron", "Kristall-Arena", 62, 40, "Meine Kristall-Drachen sind härter als Diamant!", "Der Kristall-Orden gehört dir! +1800 Münzen.", 1800, badgeName = "Kristall-Orden", isArena = true, team = listOf("m_rock_4_c" to 36, "m_dragon_2_b" to 38, "m_rock_5_c" to 42), coatColor = Color(0xFF5D4037)),
        TrainerDef("forscher_kim", "Forscherin Kim", "Gletscher-Tundra", 12, 58, "Die Gletscher-Tundra beherbergt uralte Eis-Wesen!", "Glänzend! +950 Münzen!", 950, badgeName = null, isArena = false, team = listOf("m_ice_1_b" to 32, "m_ice_2_b" to 34), coatColor = Color(0xFF4DD0E1)),
        TrainerDef("arena_tundra", "Herzog Boreas", "Gletscher-Zitadelle", 12, 66, "Spüre den ewigen Winter der Tundra!", "Der Gletscher-Orden ist dein! +1900 Münzen.", 1900, badgeName = "Gletscher-Orden", isArena = true, team = listOf("m_ice_3_b" to 38, "frostphoenix" to 40, "m_ice_5_c" to 44), coatColor = Color(0xFF0288D1)),
        TrainerDef("hexe_nyx", "Hexerin Nyx", "Schatten-Moor", 34, 58, "Im dichten Schatten-Moor verliert jeder die Orientierung!", "Unheimlich stark! +1000 Münzen!", 1000, badgeName = null, isArena = false, team = listOf("m_dark_2_b" to 34, "m_ghost_2_b" to 36), coatColor = Color(0xFF4A148C)),
        TrainerDef("arena_moor", "Fürst Umbra", "Schatten-Zitadelle", 34, 66, "Dunkelheit und Geist vereinen sich gegen dich!", "Der Schatten-Orden gehört dir! +2000 Münzen.", 2000, badgeName = "Schatten-Orden", isArena = true, team = listOf("m_dark_4_c" to 40, "m_ghost_4_c" to 42, "m_dark_5_c" to 46), coatColor = Color(0xFF212121)),
        TrainerDef("wache_rokk", "Kaldera-Wächter Rokk", "Magma-Kaldera", 62, 58, "Die Hitze hier unten schmilzt jeden Anfänger!", "Beachtlich! +1200 Münzen!", 1200, badgeName = null, isArena = false, team = listOf("m_fire_3_b" to 38, "glurak" to 40), coatColor = Color(0xFFBF360C)),
        TrainerDef("kaiser_ignis", "Feuerkaiser Ignis", "Magma-Thron", 62, 66, "Mein Magma-Team ist unbesiegt! Zeig alles!", "Legendärer Kampf! +2500 Münzen!", 2500, badgeName = null, isArena = true, team = listOf("m_fire_4_c" to 44, "lavaphoenix" to 46, "m_fire_5_c" to 50), coatColor = Color(0xFFB71C1C)),
        TrainerDef("welten_champ", "Welten-Champion Aura", "Himmels-Plateau", 40, 40, "Du hast den gesamten 6400-Felder-Kontinent bereist! Stelle dich der Welten-Liga!", "UNFASSBAR! Du bist der wahre Welten-Champion von MonQuest! +5000 Münzen!", 5000, badgeName = "Welten-Krone", isArena = true, team = listOf("m_dragon_5_c" to 56, "m_psychic_5_c" to 58, "m_ghost_5_c" to 60, "m_ice_5_c" to 62, "galaxion" to 65), coatColor = Color(0xFFFFD54F))
    )

    // 17 extra glowing Legendary Boss Shrines across the 80x80 continent!
    val extraLegendarySpots: List<WorldLegendarySpot> = listOf(
        WorldLegendarySpot("spot_fire_leg", "m_fire_5_c", 48, 70, 70, "Feuer-Legende"),
        WorldLegendarySpot("spot_water_leg", "m_water_5_c", 40, 26, 46, "Ozean-Legende"),
        WorldLegendarySpot("spot_grass_leg", "m_grass_5_c", 32, 42, 10, "Urwald-Legende"),
        WorldLegendarySpot("spot_elec_leg", "m_electric_5_c", 42, 70, 10, "Donner-Legende"),
        WorldLegendarySpot("spot_ice_leg", "m_ice_5_c", 46, 8, 72, "Gletscher-Legende"),
        WorldLegendarySpot("spot_rock_leg", "m_rock_5_c", 44, 70, 34, "Kristall-Legende"),
        WorldLegendarySpot("spot_fly_leg", "m_flying_5_c", 38, 44, 20, "Himmels-Legende"),
        WorldLegendarySpot("spot_psy_leg", "m_psychic_5_c", 50, 42, 38, "Astral-Legende"),
        WorldLegendarySpot("spot_ghost_leg", "m_ghost_5_c", 48, 46, 72, "Geister-Legende"),
        WorldLegendarySpot("spot_drag_leg", "m_dragon_5_c", 55, 72, 48, "Drachen-Legende"),
        WorldLegendarySpot("spot_dark_leg", "m_dark_5_c", 48, 38, 72, "Schatten-Legende"),
        WorldLegendarySpot("spot_norm_leg", "m_normal_5_c", 42, 24, 22, "Ur-Wächter"),
        WorldLegendarySpot("spot_glurak_east", "glurak", 35, 58, 62, "Glurak (Kaldera)"),
        WorldLegendarySpot("spot_glumanda_west", "glumanda", 15, 28, 12, "Glumanda-Nest"),
        WorldLegendarySpot("spot_see_arch", "seeungeheuer", 36, 42, 48, "Archipel-Schlange"),
        WorldLegendarySpot("spot_schlaf", "schlafbaer", 30, 30, 20, "Schlafbär-Lichtung"),
        WorldLegendarySpot("spot_nacht", "nachtfuchs", 34, 48, 60, "Vollmond-Nachtfuchs")
    )

    val extraTravelDestinations: List<TravelDestination> = listOf(
        TravelDestination("urwald", "Smaragd-Urwald", "Dschungel-Arena & Glumanda", 34, 15, Color(0xFF2E7D32), 0),
        TravelDestination("wueste", "Donner-Wüste", "Wüsten-Arena & Blitz-Monster", 62, 15, Color(0xFFF9A825), 1),
        TravelDestination("kueste", "Korallen-Küste", "Flut-Arena & Ozean-Wesen", 12, 44, Color(0xFF0288D1), 0),
        TravelDestination("archipel", "Himmels-Plateau", "Welten-Champion & Zentrum", 40, 40, Color(0xFFFFD54F), 2),
        TravelDestination("canyon", "Kristall-Canyon", "Kristall-Arena & Drachen", 62, 40, Color(0xFF795548), 2),
        TravelDestination("tundra", "Gletscher-Tundra", "Gletscher-Orden & Eis-Legende", 12, 66, Color(0xFF4DD0E1), 2),
        TravelDestination("moor", "Schatten-Moor", "Schatten-Orden & Geister", 34, 66, Color(0xFF6A1B9A), 3),
        TravelDestination("kaldera", "Magma-Kaldera", "Feuerkaiser & Glurak-Nest", 62, 66, Color(0xFFBF360C), 3)
    )

    fun pickContinentEncounter(mapX: Int, mapY: Int): Pair<String, Int> {
        val typesHere: List<MonType> = when {
            mapY < 26 && mapX in 20..49 -> listOf(MonType.GRASS, MonType.FLYING, MonType.NORMAL)
            mapY < 26 && mapX >= 50 -> listOf(MonType.ELECTRIC, MonType.ROCK, MonType.DARK)
            mapY in 31..54 && mapX < 20 -> listOf(MonType.WATER, MonType.FLYING, MonType.NORMAL)
            mapY in 26..54 && mapX in 20..49 -> listOf(MonType.WATER, MonType.PSYCHIC, MonType.FLYING, MonType.DRAGON)
            mapY in 26..54 && mapX >= 50 -> listOf(MonType.ROCK, MonType.DRAGON, MonType.FIRE)
            mapY >= 55 && mapX < 30 -> listOf(MonType.ICE, MonType.WATER, MonType.NORMAL)
            mapY >= 55 && mapX in 30..54 -> listOf(MonType.GHOST, MonType.DARK, MonType.PSYCHIC)
            else -> listOf(MonType.FIRE, MonType.DRAGON, MonType.ROCK)
        }
        val chosenType = typesHere.random()
        val roll = kotlin.random.Random.nextFloat()
        val chain = when {
            roll < 0.28f -> 0
            roll < 0.52f -> 1
            roll < 0.72f -> 2
            roll < 0.87f -> 3
            roll < 0.96f -> 4
            else -> 5 // Rare Legendary in the wild!
        }
        val stage = when {
            chain == 5 -> "c"
            roll < 0.48f -> "a"
            roll < 0.82f -> "b"
            else -> "c"
        }
        val id = "m_${chosenType.name.lowercase()}_${chain}_$stage"
        val lv = when {
            mapY >= 55 && mapX >= 55 -> kotlin.random.Random.nextInt(32, 58)
            mapY >= 55 -> kotlin.random.Random.nextInt(26, 48)
            mapY in 26..54 && mapX >= 50 -> kotlin.random.Random.nextInt(24, 44)
            mapY in 26..54 -> kotlin.random.Random.nextInt(18, 38)
            mapX >= 50 -> kotlin.random.Random.nextInt(18, 34)
            else -> kotlin.random.Random.nextInt(12, 26)
        }
        return id to lv
    }
}
