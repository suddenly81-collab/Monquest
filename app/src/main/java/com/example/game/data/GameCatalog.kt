package com.example.game.data

import androidx.compose.ui.graphics.Color
import com.example.game.model.BattleWeather
import com.example.game.model.ItemCategory
import com.example.game.model.ItemDef
import com.example.game.model.MonType
import com.example.game.model.MoveCategory
import com.example.game.model.MoveDef
import com.example.game.model.SpeciesDef
import com.example.game.model.StatBuff
import com.example.game.model.StatusCondition
import com.example.game.model.StoreProductDef
import com.example.game.model.StoreProductKind
import com.example.game.model.TileType
import com.example.game.model.TrainerDef
import com.example.game.model.TravelDestination
import com.example.game.model.WorldLegendarySpot
import kotlin.random.Random

object GameCatalog {

    const val MAX_LEVEL = 100

    val struggleMove = MoveDef(
        id = "verzweifler",
        name = "Verzweifler",
        type = MonType.NORMAL,
        power = 38,
        accuracy = 100,
        maxPp = 99,
        description = "Letzte Reserve, wenn keine AP mehr übrig sind."
    )

    val moves: Map<String, MoveDef> = listOf(
        // Classic Offensive Moves
        MoveDef("tackle", "Tackle", MonType.NORMAL, 35, 95, 25, "Stürmischer Rempler."),
        MoveDef("kratzer", "Kratzer", MonType.NORMAL, 40, 100, 25, "Flinke Krallenattacke."),
        MoveDef("bodyslam", "Bodyslam", MonType.NORMAL, 82, 95, 12, "Schwerer Aufprall. Kann paralysieren.", statusEffect = StatusCondition.PARALYZE, statusChance = 0.25f),
        MoveDef("glut", "Glut", MonType.FIRE, 45, 100, 20, "Kleine Flammen. Kann verbrennen.", statusEffect = StatusCondition.BURN, statusChance = 0.15f),
        MoveDef("flammensturm", "Flammensturm", MonType.FIRE, 76, 95, 12, "Gewaltige Feuerwoge. Kann verbrennen.", statusEffect = StatusCondition.BURN, statusChance = 0.25f),
        MoveDef("feuerodem", "Feuerodem", MonType.FIRE, 95, 95, 10, "Glühender Drachenatem. Kann verbrennen.", statusEffect = StatusCondition.BURN, statusChance = 0.20f),
        MoveDef("drachenklaue", "Drachenklaue", MonType.DRAGON, 88, 95, 10, "Scharfer Drachenhieb."),
        MoveDef("drachenpuls", "Drachenpuls", MonType.DRAGON, 98, 95, 8, "Mächtige Energiewelle des Drachen."),
        MoveDef("aquaknarre", "Aquaknarre", MonType.WATER, 45, 100, 20, "Scharfer Wasserstrahl."),
        MoveDef("wellenbrecher", "Wellenbrecher", MonType.WATER, 74, 95, 12, "Kraftvolle Brandung."),
        MoveDef("hydropumpe", "Hydropumpe", MonType.WATER, 106, 85, 6, "Riesige Wasserfontäne."),
        MoveDef("eisstrahl", "Eisstrahl", MonType.ICE, 90, 95, 10, "Gefrierender Strahl. Kann einschläfern.", statusEffect = StatusCondition.SLEEP, statusChance = 0.18f),
        MoveDef("blizzard", "Blizzard", MonType.ICE, 108, 82, 6, "Tobender Schneesturm."),
        MoveDef("blattwurf", "Blattwurf", MonType.GRASS, 45, 100, 20, "Wirbelt scharfe Blätter."),
        MoveDef("rankenhieb", "Rankenhieb", MonType.GRASS, 70, 95, 12, "Peitscht starke Ranken."),
        MoveDef("donnerschock", "Donnerschock", MonType.ELECTRIC, 45, 100, 20, "Stromstoß. Kann paralysieren.", statusEffect = StatusCondition.PARALYZE, statusChance = 0.15f),
        MoveDef("blitzschlag", "Blitzschlag", MonType.ELECTRIC, 78, 90, 10, "Himmelsblitz. Kann paralysieren.", statusEffect = StatusCondition.PARALYZE, statusChance = 0.28f),
        MoveDef("donnerkeil", "Donnerkeil", MonType.ELECTRIC, 102, 88, 8, "Legendärer Gewitterschlag.", statusEffect = StatusCondition.PARALYZE, statusChance = 0.30f),
        MoveDef("steinwurf", "Steinwurf", MonType.ROCK, 48, 95, 18, "Schleudert harte Kiesel."),
        MoveDef("kristallkante", "Kristallkante", MonType.ROCK, 74, 90, 10, "Scharfe Edelsteinsplitter."),
        MoveDef("windstoss", "Windstoß", MonType.FLYING, 42, 100, 22, "Fegt mit starker Böe."),
        MoveDef("sturmflug", "Sturmflug", MonType.FLYING, 72, 95, 12, "Rasanter Sturzflug."),
        MoveDef("schattenhauch", "Schattenhauch", MonType.GHOST, 48, 100, 18, "Kühler Geisterstoß. Kann vergiften.", statusEffect = StatusCondition.POISON, statusChance = 0.20f),
        MoveDef("irrlichtstoss", "Irrlichtstoß", MonType.GHOST, 72, 95, 12, "Mystische Geisterflamme.", statusEffect = StatusCondition.POISON, statusChance = 0.25f),
        MoveDef("spukball", "Spukball", MonType.GHOST, 88, 95, 10, "Dunkler Schattenball."),
        MoveDef("psychostrahl", "Psychostrahl", MonType.PSYCHIC, 92, 95, 10, "Gebündelte Gedankenwelle."),
        MoveDef("finsteraura", "Finsteraura", MonType.DARK, 86, 95, 10, "Bedrohliche Welle aus Dunkelheit."),
        MoveDef("sternenfall", "Sternenfall", MonType.DRAGON, 114, 95, 6, "Kosmischer Meteorregen."),
        // Classic Status & Buff Moves
        MoveDef("heuler", "Heuler", MonType.NORMAL, 0, 100, 25, "Senkt den Angriff des Gegners.", category = MoveCategory.STATUS, statBuff = StatBuff.ENEMY_ATK_DOWN),
        MoveDef("haertner", "Härtner", MonType.NORMAL, 0, 100, 20, "Erhöht die eigene Verteidigung.", category = MoveCategory.STATUS, statBuff = StatBuff.DEF_UP),
        MoveDef("schwerttanz", "Schwerttanz", MonType.NORMAL, 0, 100, 15, "Erhöht deinen Angriff stark (+2)!", category = MoveCategory.STATUS, statBuff = StatBuff.ATK_UP_2),
        MoveDef("donnerwelle", "Donnerwelle", MonType.ELECTRIC, 0, 92, 16, "Paralysiert das Ziel zuverlässig.", category = MoveCategory.STATUS, statusEffect = StatusCondition.PARALYZE, statusChance = 1.0f),
        MoveDef("schlafpuder", "Schlafpuder", MonType.GRASS, 0, 82, 14, "Versetzt das Ziel in Schlaf.", category = MoveCategory.STATUS, statusEffect = StatusCondition.SLEEP, statusChance = 1.0f),
        MoveDef("genesung", "Genesung", MonType.NORMAL, 0, 100, 8, "Heilt bis zu 50 % deiner KP.", category = MoveCategory.STATUS, statBuff = StatBuff.HEAL_SELF)
    ).associateBy { it.id }

    val speciesList: List<SpeciesDef> = listOf(
        SpeciesDef(
            id = "flammfuchs",
            dexNumber = 1,
            name = "Flammfuchs",
            evolvedName = "Flammenwolf",
            evolveLevel = 12,
            type = MonType.FIRE,
            baseHp = 44,
            baseAtk = 54,
            baseDef = 40,
            baseSpeed = 58,
            catchRate = 0.45f,
            habitat = "Starter (Grünwald)",
            description = "Ein mutiger kleiner Fuchs, dessen Schweif bei Aufregung wie eine Fackel auflodert.",
            moves = listOf("kratzer", "glut", "flammensturm", "feuerodem"),
            primaryColor = Color(0xFFEF6C00),
            accentColor = Color(0xFFFFCA28),
            isStarter = true
        ),
        SpeciesDef(
            id = "aquakroet",
            dexNumber = 2,
            name = "Aquakroet",
            evolvedName = "Panzerflut",
            evolveLevel = 12,
            type = MonType.WATER,
            baseHp = 48,
            baseAtk = 46,
            baseDef = 56,
            baseSpeed = 44,
            catchRate = 0.45f,
            habitat = "Starter (Grünwald)",
            description = "Eine freundliche Wasserschildkröte mit schimmerndem Panzer und perlendem Blasenkragen.",
            moves = listOf("haertner", "aquaknarre", "wellenbrecher", "eisstrahl"),
            primaryColor = Color(0xFF039BE5),
            accentColor = Color(0xFF81D4FA),
            isStarter = true
        ),
        SpeciesDef(
            id = "blattgecko",
            dexNumber = 3,
            name = "Blattgecko",
            evolvedName = "Dschungeldrago",
            evolveLevel = 12,
            type = MonType.GRASS,
            baseHp = 46,
            baseAtk = 50,
            baseDef = 48,
            baseSpeed = 54,
            catchRate = 0.45f,
            habitat = "Starter (Grünwald)",
            description = "Ein flinker Gecko, dessen Blattkamm Sonnenlicht sammelt und frische Energie spendet.",
            moves = listOf("kratzer", "schlafpuder", "blattwurf", "rankenhieb"),
            primaryColor = Color(0xFF43A047),
            accentColor = Color(0xFFA5D6A7),
            isStarter = true
        ),
        SpeciesDef(
            id = "wiesenhopp",
            dexNumber = 4,
            name = "Wiesenhopp",
            evolvedName = "Feldstürmer",
            evolveLevel = 10,
            type = MonType.NORMAL,
            baseHp = 42,
            baseAtk = 42,
            baseDef = 38,
            baseSpeed = 56,
            catchRate = 0.85f,
            habitat = "Süd-Wiese",
            description = "Hüpft gut gelaunt durch das hohe Gras und warnt Freunde mit kräftigem Stampfen.",
            moves = listOf("tackle", "heuler", "bodyslam"),
            primaryColor = Color(0xFFBCAAA4),
            accentColor = Color(0xFFFFF3E0)
        ),
        SpeciesDef(
            id = "nebelfeder",
            dexNumber = 5,
            name = "Nebelfeder",
            evolvedName = "Sturmalke",
            evolveLevel = 10,
            type = MonType.FLYING,
            baseHp = 40,
            baseAtk = 46,
            baseDef = 36,
            baseSpeed = 62,
            catchRate = 0.78f,
            habitat = "Süd-Wiese & Route 1",
            description = "Gleitend auf Morgenbrisen späht dieser kleine Vogel wachsam über das ganze Tal.",
            moves = listOf("tackle", "windstoss", "sturmflug", "heuler"),
            primaryColor = Color(0xFF5C6BC0),
            accentColor = Color(0xFFE8EAF6)
        ),
        SpeciesDef(
            id = "funkmaus",
            dexNumber = 6,
            name = "Funkmaus",
            evolvedName = "Voltflitzer",
            evolveLevel = 11,
            type = MonType.ELECTRIC,
            baseHp = 42,
            baseAtk = 52,
            baseDef = 38,
            baseSpeed = 64,
            catchRate = 0.65f,
            habitat = "Süd-Wiese & Nord-Hain",
            description = "Speichert Knisterstrom in den roten Backen und saust blitzschnell durch die Büsche.",
            moves = listOf("donnerschock", "donnerwelle", "blitzschlag", "donnerkeil"),
            primaryColor = Color(0xFFFBC02D),
            accentColor = Color(0xFFE53935)
        ),
        SpeciesDef(
            id = "moospilz",
            dexNumber = 7,
            name = "Moospilz",
            evolvedName = "Waldkappe",
            evolveLevel = 11,
            type = MonType.GRASS,
            baseHp = 50,
            baseAtk = 40,
            baseDef = 50,
            baseSpeed = 34,
            catchRate = 0.72f,
            habitat = "Süd-Wiese & Wald-Arena",
            description = "Ein ruhiger Waldpilz, dessen leuchtende Punkte im Schatten warm schimmern.",
            moves = listOf("schlafpuder", "blattwurf", "rankenhieb", "genesung"),
            primaryColor = Color(0xFFD32F2F),
            accentColor = Color(0xFFFFECB3)
        ),
        SpeciesDef(
            id = "kieselkrab",
            dexNumber = 8,
            name = "Kieselkrab",
            evolvedName = "Quarzpanzer",
            evolveLevel = 12,
            type = MonType.ROCK,
            baseHp = 52,
            baseAtk = 50,
            baseDef = 62,
            baseSpeed = 32,
            catchRate = 0.60f,
            habitat = "Nord-Hain & Vulkan-Pfad",
            description = "Trägt einen funkelnden Bergkristall auf dem Rücken, der selbst harte Schläge abwehrt.",
            moves = listOf("haertner", "steinwurf", "kristallkante", "bodyslam"),
            primaryColor = Color(0xFF795548),
            accentColor = Color(0xFF4DD0E1)
        ),
        SpeciesDef(
            id = "glutsalam",
            dexNumber = 9,
            name = "Glutsalam",
            evolvedName = "Magmalurch",
            evolveLevel = 12,
            type = MonType.FIRE,
            baseHp = 48,
            baseAtk = 56,
            baseDef = 44,
            baseSpeed = 52,
            catchRate = 0.55f,
            habitat = "Nord-Hain & Vulkan-Pfad",
            description = "Wärmt sich auf sonnigen Felsen und versprüht glühende Funken zur Verteidigung.",
            moves = listOf("kratzer", "glut", "flammensturm", "feuerodem"),
            primaryColor = Color(0xFFD84315),
            accentColor = Color(0xFFFFEE58)
        ),
        SpeciesDef(
            id = "tiefqualle",
            dexNumber = 10,
            name = "Tiefqualle",
            evolvedName = "Abyssalux",
            evolveLevel = 12,
            type = MonType.WATER,
            baseHp = 50,
            baseAtk = 46,
            baseDef = 48,
            baseSpeed = 48,
            catchRate = 0.58f,
            habitat = "Nord-Hain & Eisgipfel",
            description = "Schwebt lautlos durch Nebelbänke und leuchtet wie ein kühler blauer Mondstein.",
            moves = listOf("aquaknarre", "wellenbrecher", "eisstrahl", "genesung"),
            primaryColor = Color(0xFF3949AB),
            accentColor = Color(0xFF4FC3F7)
        ),
        SpeciesDef(
            id = "schattenwisp",
            dexNumber = 11,
            name = "Schattenwisp",
            evolvedName = "Nachtspuk",
            evolveLevel = 14,
            type = MonType.GHOST,
            baseHp = 44,
            baseAtk = 58,
            baseDef = 40,
            baseSpeed = 60,
            catchRate = 0.45f,
            habitat = "Nord-Hain & Geister-Turm",
            description = "Ein schelmischer Irrlicht-Geist, der gern Wanderer mit kicherndem Flüstern neckt.",
            moves = listOf("schattenhauch", "irrlichtstoss", "spukball", "psychostrahl"),
            primaryColor = Color(0xFF7B1FA2),
            accentColor = Color(0xFFEA80FC)
        ),
        SpeciesDef(
            id = "donnerdrake",
            dexNumber = 12,
            name = "Donnerdrake",
            evolvedName = "Himmelsdrake",
            evolveLevel = 22,
            type = MonType.ELECTRIC,
            baseHp = 60,
            baseAtk = 68,
            baseDef = 54,
            baseSpeed = 68,
            catchRate = 0.30f,
            habitat = "Nord-Hain (Selten)",
            description = "Ein stolzer Sturm-Drache, dessen Flügelschlag leises Donnergrollen über dem Hain auslöst.",
            moves = listOf("donnerwelle", "sturmflug", "blitzschlag", "donnerkeil"),
            primaryColor = Color(0xFF00838F),
            accentColor = Color(0xFFFFD54F),
            isLegendary = true
        ),
        SpeciesDef(
            id = "glurak",
            dexNumber = 13,
            name = "Glurak",
            evolvedName = "Mega-Glurak",
            evolveLevel = 45,
            type = MonType.FIRE,
            baseHp = 78,
            baseAtk = 84,
            baseDef = 68,
            baseSpeed = 82,
            catchRate = 0.24f,
            habitat = "Vulkan-Pfad & Drachenfels",
            description = "Ein gewaltiger Feuerdrache mit türkisen Schwingen und loderndem Schweif. Sein Feuerodem schmilzt selbst Felsen!",
            moves = listOf("flammensturm", "drachenklaue", "feuerodem", "schwerttanz"),
            primaryColor = Color(0xFFEF6C00),
            accentColor = Color(0xFF00897B)
        ),
        SpeciesDef(
            id = "frostphoenix",
            dexNumber = 14,
            name = "Frostphönix",
            evolvedName = "Arktis-Legende",
            evolveLevel = 48,
            type = MonType.ICE,
            baseHp = 84,
            baseAtk = 78,
            baseDef = 82,
            baseSpeed = 80,
            catchRate = 0.16f,
            habitat = "Eisgipfel (Legendär)",
            description = "Ein legendärer Eisvogel, dessen schimmernde Flügel dichte Schneeschleier über den Gipfel ziehen.",
            moves = listOf("eisstrahl", "blizzard", "sturmflug", "genesung"),
            primaryColor = Color(0xFF0288D1),
            accentColor = Color(0xFFE1F5FE),
            isLegendary = true
        ),
        SpeciesDef(
            id = "lavaphoenix",
            dexNumber = 15,
            name = "Lavafönix",
            evolvedName = "Sonnen-Legende",
            evolveLevel = 48,
            type = MonType.FIRE,
            baseHp = 86,
            baseAtk = 88,
            baseDef = 72,
            baseSpeed = 86,
            catchRate = 0.16f,
            habitat = "Vulkan-Pfad (Legendär)",
            description = "Ein sagenumwobener Sonnenvogel, dessen Federn hell wie ein Vulkankrater bei Sonnenaufgang brennen.",
            moves = listOf("feuerodem", "flammensturm", "sturmflug", "schwerttanz"),
            primaryColor = Color(0xFFC62828),
            accentColor = Color(0xFFFFD54F),
            isLegendary = true
        ),
        SpeciesDef(
            id = "sturmtitan",
            dexNumber = 16,
            name = "Sturmtitan",
            evolvedName = "Orkan-Legende",
            evolveLevel = 50,
            type = MonType.ELECTRIC,
            baseHp = 88,
            baseAtk = 92,
            baseDef = 76,
            baseSpeed = 90,
            catchRate = 0.15f,
            habitat = "Sturmschrein (Legendär)",
            description = "Herrscher der Gewitterwolken! Jeder Ruf lässt goldene Blitze über die Berge zucken.",
            moves = listOf("donnerkeil", "blitzschlag", "donnerwelle", "sturmflug"),
            primaryColor = Color(0xFFF9A825),
            accentColor = Color(0xFF263238),
            isLegendary = true
        ),
        SpeciesDef(
            id = "psychomyst",
            dexNumber = 17,
            name = "Psychomyst",
            evolvedName = "Omega-Myst",
            evolveLevel = 54,
            type = MonType.PSYCHIC,
            baseHp = 94,
            baseAtk = 100,
            baseDef = 80,
            baseSpeed = 98,
            catchRate = 0.12f,
            habitat = "Eisgipfel-Ruine (Legendär)",
            description = "Ein mächtiges Telekinese-Wesen von unermesslicher Stärke, das mit bloßer Gedankenkraft kämpft.",
            moves = listOf("psychostrahl", "genesung", "sternenfall", "spukball"),
            primaryColor = Color(0xFFCE93D8),
            accentColor = Color(0xFF6A1B9A),
            isLegendary = true
        ),
        SpeciesDef(
            id = "galaxion",
            dexNumber = 18,
            name = "Galaxion",
            evolvedName = "Ur-Galaxion",
            evolveLevel = 62,
            type = MonType.DRAGON,
            baseHp = 105,
            baseAtk = 108,
            baseDef = 92,
            baseSpeed = 102,
            catchRate = 0.10f,
            habitat = "Liga-Tempel (Mythisch)",
            description = "Der mythische Sternendrache der Legenden! Ein schimmernder Ring umgibt seinen Körper aus reinem Sternenlicht.",
            moves = listOf("sternenfall", "drachenpuls", "feuerodem", "blizzard"),
            primaryColor = Color(0xFF283593),
            accentColor = Color(0xFFFFD54F),
            isLegendary = true
        ),
        // NEW: 6 Classic-inspired Species incl. 3-stage Glumanda -> Glutexo -> Glurak!
        SpeciesDef(
            id = "glumanda",
            dexNumber = 19,
            name = "Glumanda",
            evolveLevel = 16,
            evolveToSpeciesId = "glutexo",
            type = MonType.FIRE,
            baseHp = 42,
            baseAtk = 52,
            baseDef = 42,
            baseSpeed = 62,
            catchRate = 0.42f,
            habitat = "Route 1 & Vulkan-Pfad",
            description = "Die Flamme auf seiner Schwanzspitze verrät seine Lebenskraft. Entwickelt sich zu Glutexo!",
            moves = listOf("kratzer", "glut", "heuler", "flammensturm"),
            primaryColor = Color(0xFFFF7043),
            accentColor = Color(0xFFFFEE58)
        ),
        SpeciesDef(
            id = "glutexo",
            dexNumber = 20,
            name = "Glutexo",
            evolveLevel = 32,
            evolveToSpeciesId = "glurak",
            type = MonType.FIRE,
            baseHp = 58,
            baseAtk = 66,
            baseDef = 54,
            baseSpeed = 76,
            catchRate = 0.30f,
            habitat = "Vulkan-Pfad",
            description = "Ein hitzköpfiger Feuerechsen-Kämpfer mit scharfen Klauen. Entwickelt sich zu Glurak!",
            moves = listOf("kratzer", "glut", "flammensturm", "drachenklaue"),
            primaryColor = Color(0xFFD84315),
            accentColor = Color(0xFFFFCA28)
        ),
        SpeciesDef(
            id = "schlafbaer",
            dexNumber = 21,
            name = "Schlafbär",
            evolvedName = "Königsbär",
            evolveLevel = 35,
            type = MonType.NORMAL,
            baseHp = 112,
            baseAtk = 76,
            baseDef = 68,
            baseSpeed = 30,
            catchRate = 0.32f,
            habitat = "Wald-Arena & Süd-Wiese",
            description = "Ein gemütlicher Riese, der am liebsten ein Nickerchen macht, aber im Kampf unaufhaltsam ist!",
            moves = listOf("bodyslam", "genesung", "haertner", "schwerttanz"),
            primaryColor = Color(0xFF37474F),
            accentColor = Color(0xFFF5ECE0)
        ),
        SpeciesDef(
            id = "schattengeist",
            dexNumber = 22,
            name = "Schattengeist",
            evolvedName = "Phantomkönig",
            evolveLevel = 34,
            type = MonType.GHOST,
            baseHp = 62,
            baseAtk = 86,
            baseDef = 52,
            baseSpeed = 92,
            catchRate = 0.28f,
            habitat = "Geister-Turm (Südost)",
            description = "Versteckt sich im Schatten und grinst schelmisch. Seine Spukbälle sind blitzschnell!",
            moves = listOf("spukball", "irrlichtstoss", "finsteraura", "psychostrahl"),
            primaryColor = Color(0xFF5E35B1),
            accentColor = Color(0xFFE040FB)
        ),
        SpeciesDef(
            id = "seeungeheuer",
            dexNumber = 23,
            name = "Seeungeheuer",
            evolvedName = "Ozeandrachen",
            evolveLevel = 38,
            type = MonType.WATER,
            baseHp = 90,
            baseAtk = 94,
            baseDef = 68,
            baseSpeed = 76,
            catchRate = 0.22f,
            habitat = "Süd-Küste (Selten)",
            description = "Eine furchtlose Seeschlange, die gewaltige Flutwellen über die ganze Küste schicken kann!",
            moves = listOf("hydropumpe", "drachenpuls", "wellenbrecher", "eisstrahl"),
            primaryColor = Color(0xFF1565C0),
            accentColor = Color(0xFF80DEEA)
        ),
        SpeciesDef(
            id = "nachtfuchs",
            dexNumber = 24,
            name = "Nachtfuchs",
            evolvedName = "Mondfuchs",
            evolveLevel = 28,
            type = MonType.DARK,
            baseHp = 76,
            baseAtk = 68,
            baseDef = 84,
            baseSpeed = 72,
            catchRate = 0.34f,
            habitat = "Geister-Turm & Eisgipfel",
            description = "Bei Vollmond leuchten die goldenen Ringe auf seinem tiefschwarzen Fell geheimnisvoll auf.",
            moves = listOf("finsteraura", "spukball", "genesung", "haertner"),
            primaryColor = Color(0xFF263238),
            accentColor = Color(0xFFFFD54F)
        )
    ) + ExpandedSpeciesCatalog.extraSpeciesList

    val species: Map<String, SpeciesDef> = speciesList.associateBy { it.id }

    val items: List<ItemDef> = listOf(
        ItemDef("fangball", "Fangball", ItemCategory.BALL, 0, 80, 1.0f, "Solider Fangball für wilde Monster."),
        ItemDef("superball", "Superball", ItemCategory.BALL, 0, 180, 1.65f, "Starke Fangquote für seltene Monster."),
        ItemDef("meisterball", "Meisterball", ItemCategory.BALL, 0, 10000, 9.0f, "Legendärer Ball – fängt jedes Monster sofort! Nicht gratis erhältlich."),
        ItemDef("trank", "Trank", ItemCategory.HEAL, 35, 100, description = "Heilt 35 KP eines Monsters."),
        ItemDef("supertrank", "Supertrank", ItemCategory.HEAL, 85, 220, description = "Heilt 85 KP eines Monsters."),
        ItemDef("hypertrank", "Hypertrank", ItemCategory.HEAL, 200, 380, description = "Heilt 200 KP eines starken Monsters."),
        ItemDef("beleber", "Beleber", ItemCategory.REVIVE, 50, 300, description = "Belebt ein besiegtes Monster mit 50 % KP."),
        ItemDef("hyperheiler", "Hyperheiler", ItemCategory.STATUS_HEAL, 0, 140, description = "Heilt Verbrennung, Paralyse, Gift & Schlaf."),
        ItemDef("topaether", "Top-Äther", ItemCategory.PP_RESTORE, 0, 200, description = "Stellt alle Attacken-AP eines Monsters wieder her."),
        ItemDef("sonderbonbon", "Sonderbonbon", ItemCategory.LEVEL_UP, 1, 420, description = "Steigert das Level eines Monsters sofort um +1!"),
        ItemDef("goldbonbon", "Goldbonbon", ItemCategory.LEVEL_UP, 3, 1500, description = "Steigert das Level eines Monsters sofort um +3!"),
        ItemDef("schutz", "Schutz", ItemCategory.REPEL, 35, 120, description = "Hält wilde Monster 35 Schritte fern."),
        ItemDef("fluchtseil", "Fluchtseil", ItemCategory.ESCAPE, 0, 150, description = "Teleportiert dich sofort zurück nach Grünwald.")
    )

    val itemsById: Map<String, ItemDef> = items.associateBy { it.id }

    // Real-money Google Play Billing product catalog (configure these exact Product IDs in Google Play Console).
    val storeProducts: List<StoreProductDef> = listOf(
        StoreProductDef(
            productId = "monquest_coins_2500",
            title = "Münz-Beutel",
            subtitle = "+2.500 Münzen sofort für Markt & Heilung.",
            fallbackPriceEur = "0,99 €",
            kind = StoreProductKind.COINS,
            isConsumable = true,
            coinAmount = 2500,
            accentColor = Color(0xFFF9A825)
        ),
        StoreProductDef(
            productId = "monquest_coins_10000",
            title = "Meister-Tresor",
            subtitle = "+10.000 Münzen – reicht direkt für 1× Meisterball!",
            fallbackPriceEur = "2,99 €",
            kind = StoreProductKind.COINS,
            isConsumable = true,
            coinAmount = 10000,
            badgeLabel = "BELIEBT",
            accentColor = Color(0xFFFF8F00)
        ),
        StoreProductDef(
            productId = "monquest_coins_35000",
            title = "Königs-Schatz",
            subtitle = "+35.000 Münzen – für 3 Meisterbälle + Luxus-Vorrat!",
            fallbackPriceEur = "7,99 €",
            kind = StoreProductKind.COINS,
            isConsumable = true,
            coinAmount = 35000,
            badgeLabel = "+40% BONUS",
            accentColor = Color(0xFFD84315)
        ),
        StoreProductDef(
            productId = "monquest_master_bundle",
            title = "Meisterball-Bundle",
            subtitle = "3× Meisterball, 5× Hypertrank & 3× Sonderbonbon.",
            fallbackPriceEur = "4,99 €",
            kind = StoreProductKind.MASTER_BALL_PACK,
            isConsumable = true,
            badgeLabel = "SPAR-PAKET",
            accentColor = Color(0xFF8E24AA)
        ),
        StoreProductDef(
            productId = "monquest_vip_pass",
            title = "VIP-Trainer-Pass",
            subtitle = "Dauerhaft +100 % Münzen, +50 % EP & überall heilen!",
            fallbackPriceEur = "6,99 €",
            kind = StoreProductKind.VIP_PASS,
            isConsumable = false,
            badgeLabel = "EINMALIG",
            accentColor = Color(0xFF6A1B9A)
        ),
        StoreProductDef(
            productId = "monquest_shiny_charm",
            title = "Shiny-Amulett",
            subtitle = "Dauerhaft 3× höhere Shiny-Chance auf dem ganzen Kontinent!",
            fallbackPriceEur = "3,99 €",
            kind = StoreProductKind.SHINY_CHARM,
            isConsumable = false,
            badgeLabel = "SELTEN",
            accentColor = Color(0xFF00ACC1)
        ),
        StoreProductDef(
            productId = "monquest_exp_booster",
            title = "EP-Teiler Pro",
            subtitle = "Dauerhaft +50 % extra EP für dein ganzes 12er-Team!",
            fallbackPriceEur = "2,49 €",
            kind = StoreProductKind.EXP_BOOSTER,
            isConsumable = false,
            accentColor = Color(0xFF2E7D32)
        ),
        StoreProductDef(
            productId = "monquest_starter_pack",
            title = "Drachen-Starterpaket",
            subtitle = "Glumanda (Lv. 15) + 8× Superball + 2× Goldbonbon!",
            fallbackPriceEur = "1,99 €",
            kind = StoreProductKind.STARTER_BUNDLE,
            isConsumable = false,
            badgeLabel = "NUR 1×",
            accentColor = Color(0xFFC62828)
        )
    )

    val storeProductsById: Map<String, StoreProductDef> = storeProducts.associateBy { it.productId }

    val trainers: List<TrainerDef> = listOf(
        TrainerDef(
            id = "timo",
            name = "Wanderer Timo",
            title = "Pfadfinder",
            mapX = 8,
            mapY = 13,
            introLine = "Hey! Auf Route 1 lass ich niemanden ohne ein faires Duell vorbei!",
            defeatLine = "Stark gekämpft! Hier hast du 250 Münzen für den Markt.",
            rewardCoins = 250,
            isArena = false,
            team = listOf("wiesenhopp" to 5, "nebelfeder" to 6),
            coatColor = Color(0xFF2E7D32)
        ),
        TrainerDef(
            id = "rival",
            name = "Rivale Ben",
            title = "Rivale",
            mapX = 9,
            mapY = 26,
            introLine = "Na, schon stärker geworden? Mal sehen, ob du meinem Glumanda gewachsen bist!",
            defeatLine = "Mist! Du bist echt gut geworden! Nimm 450 Münzen!",
            rewardCoins = 450,
            isArena = false,
            team = listOf("glumanda" to 10, "funkmaus" to 11, "schlafbaer" to 12),
            coatColor = Color(0xFF3949AB)
        ),
        TrainerDef(
            id = "mira",
            name = "Arenaleiterin Mira",
            title = "Sonnen-Arena",
            mapX = 4,
            mapY = 8,
            introLine = "Willkommen in der Sonnen-Arena! Zeig mir, wie gut dein Team zusammenspielt.",
            defeatLine = "Glänzend! Der Sonnen-Orden gehört dir! Nimm diese 550 Münzen.",
            rewardCoins = 550,
            badgeName = "Sonnen-Orden",
            isArena = true,
            team = listOf("kieselkrab" to 8, "funkmaus" to 9, "glutsalam" to 11),
            coatColor = Color(0xFFD84315)
        ),
        TrainerDef(
            id = "flora",
            name = "Arenaleiterin Flora",
            title = "Wald-Arena",
            mapX = 4,
            mapY = 28,
            introLine = "Im tiefen Süden erwacht die Kraft der Natur! Bereit für den Wald-Orden?",
            defeatLine = "Wundervoll! Der Wald-Orden ist dein! +700 Münzen.",
            rewardCoins = 700,
            badgeName = "Wald-Orden",
            isArena = true,
            team = listOf("moospilz" to 14, "blattgecko" to 15, "schlafbaer" to 17),
            coatColor = Color(0xFF1B5E20)
        ),
        TrainerDef(
            id = "kai",
            name = "Meister Kai",
            title = "Sturmschrein",
            mapX = 14,
            mapY = 7,
            introLine = "Nur wahre Trainer finden den Weg zum Sturmschrein. Bereit?",
            defeatLine = "Unglaublich! Du hast den Sturm-Orden gemeistert! +850 Münzen.",
            rewardCoins = 850,
            badgeName = "Sturm-Orden",
            isArena = true,
            team = listOf("tiefqualle" to 14, "schattenwisp" to 16, "donnerdrake" to 18),
            coatColor = Color(0xFF1565C0)
        ),
        TrainerDef(
            id = "viktor",
            name = "Meister Viktor",
            title = "Geister-Turm",
            mapX = 14,
            mapY = 28,
            introLine = "Willkommen im Geister-Turm… Fürchte die Schatten von Nachtfuchs und Schattengeist!",
            defeatLine = "Beeindruckend mutig! Der Geist-Orden gehört dir! +950 Münzen.",
            rewardCoins = 950,
            badgeName = "Geist-Orden",
            isArena = true,
            team = listOf("schattenwisp" to 20, "nachtfuchs" to 22, "schattengeist" to 24),
            coatColor = Color(0xFF6A1B9A)
        ),
        TrainerDef(
            id = "leon",
            name = "Drachenjäger Leon",
            title = "Drachenfels",
            mapX = 3,
            mapY = 3,
            introLine = "Mein Glurak brennt lichterloh! Kann dein Team dieser Hitze standhalten?",
            defeatLine = "Respekt! Du bist ein echter Drachentrainer! +1100 Münzen.",
            rewardCoins = 1100,
            isArena = true,
            team = listOf("glutexo" to 22, "glurak" to 26, "seeungeheuer" to 28),
            coatColor = Color(0xFFC62828)
        ),
        TrainerDef(
            id = "sora",
            name = "Eismeisterin Sora",
            title = "Eisgipfel",
            mapX = 15,
            mapY = 3,
            introLine = "Die eisige Höhe prüft selbst Champions. Spüre die Macht von Frostphönix!",
            defeatLine = "Atemberaubend! Der Eis-Orden gehört dir! +1500 Münzen.",
            rewardCoins = 1500,
            badgeName = "Eis-Orden",
            isArena = true,
            team = listOf("tiefqualle" to 28, "nachtfuchs" to 30, "frostphoenix" to 34),
            coatColor = Color(0xFF0288D1)
        ),
        TrainerDef(
            id = "champion",
            name = "Champion Victor",
            title = "Liga-Tempel",
            mapX = 9,
            mapY = 2,
            introLine = "Du hast alle Berge erklommen! Zeig mir, ob du den Champion-Orden verdienst!",
            defeatLine = "LEGENDÄR! Du bist der neue Champion von MonQuest! +2800 Münzen!",
            rewardCoins = 2800,
            badgeName = "Champion-Orden",
            isArena = true,
            team = listOf("glurak" to 38, "seeungeheuer" to 42, "sturmtitan" to 45, "psychomyst" to 48, "galaxion" to 52),
            coatColor = Color(0xFF4A148C)
        )
    ) + ExpandedSpeciesCatalog.extraTrainers

    // Fixed glowing encounter spots for Glurak & Legendary Monsters directly on the map!
    val legendarySpots: List<WorldLegendarySpot> = listOf(
        WorldLegendarySpot("spot_glurak", "glurak", 20, 1, 4, "Glurak"),
        WorldLegendarySpot("spot_lava", "lavaphoenix", 30, 5, 2, "Lavafönix"),
        WorldLegendarySpot("spot_frost", "frostphoenix", 28, 17, 4, "Frostphönix"),
        WorldLegendarySpot("spot_sturm", "sturmtitan", 34, 16, 8, "Sturmtitan"),
        WorldLegendarySpot("spot_psycho", "psychomyst", 40, 12, 2, "Psychomyst"),
        WorldLegendarySpot("spot_galaxion", "galaxion", 50, 9, 1, "Galaxion"),
        WorldLegendarySpot("spot_see", "seeungeheuer", 26, 10, 29, "Seeungeheuer")
    ) + ExpandedSpeciesCatalog.extraLegendarySpots

    val travelDestinations: List<TravelDestination> = listOf(
        TravelDestination("gruenwald", "Grünwald", "Heil-Zentrum & Markt", 8, 19, Color(0xFF2E7D32), 0),
        TravelDestination("sued_kueste", "Wald-Arena & Turm", "Flora, Viktor & Seeungeheuer", 8, 26, Color(0xFF558B2F), 0),
        TravelDestination("route1", "Route 1", "Wanderer Timo & Glumanda", 8, 15, Color(0xFF7CB342), 0),
        TravelDestination("sonne", "Sonnen-Arena", "Arenaleiterin Mira", 6, 8, Color(0xFFD84315), 0),
        TravelDestination("sturm", "Sturmschrein", "Meister Kai & Sturmtitan", 13, 7, Color(0xFF1565C0), 0),
        TravelDestination("vulkan", "Vulkan-Pfad", "Glurak & Lavafönix", 5, 4, Color(0xFFC62828), 1),
        TravelDestination("eis", "Eisgipfel", "Eismeisterin Sora & Frostphönix", 14, 4, Color(0xFF0288D1), 2),
        TravelDestination("liga", "Liga-Tempel", "Champion Victor & Galaxion", 9, 4, Color(0xFF6A1B9A), 3)
    ) + ExpandedSpeciesCatalog.extraTravelDestinations

    fun weatherAt(mapX: Int, mapY: Int): BattleWeather = WorldMapGenerator.weatherAt(mapX, mapY)

    fun calculateStats(species: SpeciesDef, level: Int, evolved: Boolean): QuadStats {
        val evoBonus = if (evolved) 1.24f else 1.0f
        val maxHp = ((species.baseHp * 0.45f + level * 4.5f + 16f) * evoBonus).toInt()
        val atk = ((species.baseAtk * 0.35f + level * 2.5f + 6f) * evoBonus).toInt()
        val def = ((species.baseDef * 0.35f + level * 2.3f + 6f) * evoBonus).toInt()
        val spd = ((species.baseSpeed * 0.35f + level * 2.2f + 6f) * evoBonus).toInt()
        return QuadStats(maxHp, atk, def, spd)
    }

    data class QuadStats(val maxHp: Int, val atk: Int, val def: Int, val spd: Int)

    fun pickWildEncounter(mapX: Int, mapY: Int): Pair<SpeciesDef, Int> {
        if (mapX >= 20 || mapY >= 31) {
            val (id, lv) = ExpandedSpeciesCatalog.pickContinentEncounter(mapX, mapY)
            return (species[id] ?: species.getValue("wiesenhopp")) to lv
        }
        val roll = Random.nextFloat()
        return when {
            // Süd-Küste, Wald-Arena & Geister-Turm (Bottom expansion, Lv. 10–24)
            mapY >= 26 -> {
                val sp = if (mapX >= 11) {
                    when {
                        roll < 0.30f -> species.getValue("schattenwisp")
                        roll < 0.58f -> species.getValue("nachtfuchs")
                        roll < 0.84f -> species.getValue("schattengeist")
                        else -> species.getValue("psychomyst")
                    }
                } else {
                    when {
                        roll < 0.28f -> species.getValue("moospilz")
                        roll < 0.52f -> species.getValue("schlafbaer")
                        roll < 0.78f -> species.getValue("seeungeheuer")
                        else -> species.getValue("glumanda")
                    }
                }
                sp to Random.nextInt(10, 25)
            }
            // Vulkan-Pfad & Drachenfels (Top Left, Lv. 14–28)
            mapY <= 5 && mapX <= 6 -> {
                val sp = when {
                    roll < 0.22f -> species.getValue("glumanda")
                    roll < 0.44f -> species.getValue("glutexo")
                    roll < 0.72f -> species.getValue("glurak")
                    roll < 0.88f -> species.getValue("kieselkrab")
                    else -> species.getValue("lavaphoenix")
                }
                sp to Random.nextInt(14, 29)
            }
            // Eisgipfel & Schatten-Ruinen (Top Right, Lv. 20–38)
            mapY <= 5 && mapX >= 11 -> {
                val sp = when {
                    roll < 0.25f -> species.getValue("tiefqualle")
                    roll < 0.48f -> species.getValue("nachtfuchs")
                    roll < 0.74f -> species.getValue("frostphoenix")
                    roll < 0.90f -> species.getValue("sturmtitan")
                    else -> species.getValue("psychomyst")
                }
                sp to Random.nextInt(20, 39)
            }
            // Liga-Gipfel (Top Center, Lv. 30–46)
            mapY <= 4 -> {
                val sp = when {
                    roll < 0.26f -> species.getValue("glurak")
                    roll < 0.46f -> species.getValue("frostphoenix")
                    roll < 0.64f -> species.getValue("lavaphoenix")
                    roll < 0.82f -> species.getValue("psychomyst")
                    else -> species.getValue("galaxion")
                }
                sp to Random.nextInt(30, 47)
            }
            // Nord-Hain (Lv. 6–14)
            mapY <= 11 -> {
                val sp = when {
                    roll < 0.20f -> species.getValue("kieselkrab")
                    roll < 0.38f -> species.getValue("glumanda")
                    roll < 0.56f -> species.getValue("tiefqualle")
                    roll < 0.74f -> species.getValue("schattenwisp")
                    roll < 0.88f -> species.getValue("glurak")
                    else -> species.getValue("donnerdrake")
                }
                sp to Random.nextInt(6, 15)
            }
            // Süd-Wiese & Route 1 (Lv. 2–7)
            else -> {
                val sp = when {
                    roll < 0.28f -> species.getValue("wiesenhopp")
                    roll < 0.52f -> species.getValue("nebelfeder")
                    roll < 0.72f -> species.getValue("moospilz")
                    roll < 0.88f -> species.getValue("funkmaus")
                    else -> species.getValue("glumanda")
                }
                sp to Random.nextInt(2, 7)
            }
        }
    }

    fun getAreaName(x: Int, y: Int): String = WorldMapGenerator.getAreaName(x, y)

    // Expanded 20 columns x 31 rows world map.
    // Rows 0..24 preserve all original coordinates so existing saves stay 100% valid.
    // Rows 25..30 open the new South Expansion: Wald-Arena (SW) & Geister-Turm (SE).
    val MAP_ROWS: List<String> = listOf(
        "TTTTTTLLTTTT***TTTTT", // 0
        "TLVVVVLVV..IIII***TT", // 1  Galaxion spot (9,1)
        "TVVVVVVVV..IIIIIIII*", // 2  Champion (9,2), Lavafönix (5,2), Psychomyst (12,2)
        "TVVVVVVVVPPI..IIIII*", // 3  Leon (3,3), Sora (15,3)
        "TVVVggggPPPIggggIII*", // 4  Glurak spot (1,4), Frostphönix (17,4)
        "TLLVVVggPPPIgggII**T", // 5
        "TTAAATTTPPP..PPTTTTT", // 6  Open corridor to League, Volcano, Ice & Kai
        "TTAAAATT..PP..PTTTTT", // 7  Kai (14,7)
        "TTAAaATT..PP..PPgTTT", // 8  Mira (4,8), Sturmtitan (16,8)
        "TTGGGGGGPPPP...TTTTT", // 9
        "TgggGGGPPTgP..TTTTTT", // 10
        "TgggGGGPTTggPPTTTTTT", // 11
        "TggWWGGPggGGPTTTTTTT", // 12
        "TTWWWWWPggggPWWTTTTT", // 13 Timo (8,13)
        "TTWWWWWPGGggBWWTTTTT", // 14
        "TTTGGFFPFFGGPWWTTTTT", // 15
        "TTTGGGGPGSGGPGGTTTTT", // 16 Sign (9,16)
        "TTHHHGGPGGMMMGGTTTTT", // 17 Heal roof, Shop roof
        "TTHhHGGPGGMmMGGTTTTT", // 18 Heal door (3,18), Shop door (11,18)
        "TTGGPPPPPPPPPPGGTTTT", // 19 Player spawn (8,19)
        "TTGGPGGGPGGGGPFFTTTT", // 20
        "TTFFPGGGSGGGGPGGTTTT", // 21 Sign (8,21)
        "TgggPPgggggPPPggTTTT", // 22
        "TgggggggggggggggTTTT", // 23
        "TggggRgggggRggggTTTT", // 24
        "TTTTTTPPPPPGGTTTTTTT", // 25 South gateway open!
        "TTPPPPPPPPPPPPPPPGTT", // 26 Rivale Ben (9,26)
        "TTgAAAgPPggPP...gGTT", // 27 Wald-Arena (SW) & Geister-Turm (SE)
        "TTgAaAgPPggPP.P.gGTT", // 28 Flora (4,28) & Viktor (14,28)
        "TTggPPPPPggPPPPPgGTT", // 29 Seeungeheuer spot (10,29)
        "TTTTTTTTTTTTTTTTTTTT"  // 30
    )

    val MAP_WIDTH: Int get() = WorldMapGenerator.WIDTH
    val MAP_HEIGHT: Int get() = WorldMapGenerator.HEIGHT

    fun tileAt(x: Int, y: Int): TileType = WorldMapGenerator.tileAt(x, y)

    fun signMessageAt(x: Int, y: Int): String = when {
        x == 9 && y == 16 -> "Norden: Route 1, Sonnen-Arena, Vulkan-Pfad (Glurak!), Eisgipfel & Liga-Tempel! Osten: Smaragd-Urwald & Donner-Wüste (80×80 Kontinent!)"
        x == 8 && y == 21 -> "Süden: Wald-Arena, Geister-Turm, Korallen-Küste, Gletscher-Tundra & Magma-Kaldera! Nutze die Karte zum Fliegen."
        else -> "Willkommen auf dem riesigen MonQuest-Kontinent (80×80)!"
    }
}
