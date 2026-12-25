package com.example.game.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.StatusBurn
import com.example.ui.theme.StatusParalyze
import com.example.ui.theme.StatusPoison
import com.example.ui.theme.StatusSleep
import com.example.ui.theme.TypeDark
import com.example.ui.theme.TypeDragon
import com.example.ui.theme.TypeElectric
import com.example.ui.theme.TypeFire
import com.example.ui.theme.TypeFlying
import com.example.ui.theme.TypeGhost
import com.example.ui.theme.TypeGrass
import com.example.ui.theme.TypeIce
import com.example.ui.theme.TypeNormal
import com.example.ui.theme.TypePsychic
import com.example.ui.theme.TypeRock
import com.example.ui.theme.TypeWater

enum class MonType(val label: String, val color: Color) {
    FIRE("Feuer", TypeFire),
    WATER("Wasser", TypeWater),
    GRASS("Pflanze", TypeGrass),
    ELECTRIC("Elektro", TypeElectric),
    ICE("Eis", TypeIce),
    ROCK("Stein", TypeRock),
    FLYING("Flug", TypeFlying),
    PSYCHIC("Psycho", TypePsychic),
    GHOST("Geist", TypeGhost),
    DRAGON("Drache", TypeDragon),
    DARK("Unlicht", TypeDark),
    NORMAL("Normal", TypeNormal);

    fun effectivenessAgainst(defender: MonType): Float = when (this) {
        FIRE -> when (defender) {
            GRASS, ICE -> 2.0f
            WATER, ROCK, DRAGON, FIRE -> 0.5f
            else -> 1.0f
        }
        WATER -> when (defender) {
            FIRE, ROCK -> 2.0f
            GRASS, WATER, DRAGON -> 0.5f
            else -> 1.0f
        }
        GRASS -> when (defender) {
            WATER, ROCK -> 2.0f
            FIRE, FLYING, GRASS, DRAGON -> 0.5f
            else -> 1.0f
        }
        ELECTRIC -> when (defender) {
            WATER, FLYING -> 2.0f
            GRASS, ELECTRIC, DRAGON -> 0.5f
            else -> 1.0f
        }
        ICE -> when (defender) {
            GRASS, FLYING, DRAGON -> 2.0f
            FIRE, WATER, ICE -> 0.5f
            else -> 1.0f
        }
        ROCK -> when (defender) {
            FIRE, FLYING, ICE -> 2.0f
            WATER, GRASS -> 0.5f
            else -> 1.0f
        }
        FLYING -> when (defender) {
            GRASS -> 2.0f
            ELECTRIC, ROCK -> 0.5f
            else -> 1.0f
        }
        PSYCHIC -> when (defender) {
            GHOST, DARK -> 0.5f
            PSYCHIC -> 0.5f
            else -> 1.0f
        }
        GHOST -> when (defender) {
            GHOST, PSYCHIC -> 2.0f
            NORMAL, DARK -> 0.5f
            else -> 1.0f
        }
        DRAGON -> when (defender) {
            DRAGON -> 2.0f
            else -> 1.0f
        }
        DARK -> when (defender) {
            PSYCHIC, GHOST -> 2.0f
            DARK -> 0.5f
            else -> 1.0f
        }
        NORMAL -> when (defender) {
            ROCK, GHOST -> 0.5f
            else -> 1.0f
        }
    }
}

enum class StatusCondition(
    val label: String,
    val shortTag: String,
    val color: Color
) {
    NONE("Fit", "", Color.Transparent),
    BURN("Verbrannt", "VRB", StatusBurn),
    PARALYZE("Paralysiert", "PAR", StatusParalyze),
    POISON("Vergiftet", "GIF", StatusPoison),
    SLEEP("Schläft", "SCH", StatusSleep)
}

enum class MoveCategory {
    ATTACK, STATUS
}

enum class StatBuff {
    ATK_UP, ATK_UP_2, DEF_UP, DEF_UP_2, ENEMY_ATK_DOWN, ENEMY_DEF_DOWN, HEAL_SELF
}

enum class BattleWeather(val label: String) {
    CLEAR("Klar"),
    SUN("Sonnenschein"),
    SNOW("Schneesturm"),
    STORM("Gewitter")
}

data class MoveDef(
    val id: String,
    val name: String,
    val type: MonType,
    val power: Int,
    val accuracy: Int = 95,
    val maxPp: Int = 15,
    val description: String = "",
    val category: MoveCategory = MoveCategory.ATTACK,
    val statusEffect: StatusCondition? = null,
    val statusChance: Float = 0f,
    val statBuff: StatBuff? = null
)

data class SpeciesDef(
    val id: String,
    val dexNumber: Int,
    val name: String,
    val evolvedName: String? = null,
    val evolveLevel: Int = 8,
    val evolveToSpeciesId: String? = null,
    val type: MonType,
    val baseHp: Int,
    val baseAtk: Int,
    val baseDef: Int,
    val baseSpeed: Int,
    val catchRate: Float,
    val habitat: String,
    val description: String,
    val moves: List<String>,
    val primaryColor: Color,
    val accentColor: Color,
    val isStarter: Boolean = false,
    val isLegendary: Boolean = false
)

enum class ItemCategory {
    BALL, HEAL, REVIVE, LEVEL_UP, STATUS_HEAL, PP_RESTORE, REPEL, ESCAPE
}

data class ItemDef(
    val id: String,
    val name: String,
    val category: ItemCategory,
    val value: Int,
    val price: Int,
    val catchMultiplier: Float = 1.0f,
    val description: String
)

enum class StoreProductKind {
    COINS,
    MASTER_BALL_PACK,
    VIP_PASS,
    SHINY_CHARM,
    EXP_BOOSTER,
    STARTER_BUNDLE
}

data class StoreProductDef(
    val productId: String,
    val title: String,
    val subtitle: String,
    val fallbackPriceEur: String,
    val kind: StoreProductKind,
    val isConsumable: Boolean,
    val coinAmount: Int = 0,
    val badgeLabel: String? = null,
    val accentColor: Color
)

data class MonsterInstance(
    val uid: Long,
    val speciesId: String,
    val name: String,
    val nickname: String = "",
    val evolved: Boolean,
    val type: MonType,
    val level: Int,
    val xp: Int,
    val currentHp: Int,
    val maxHp: Int,
    val attack: Int,
    val defense: Int,
    val speed: Int,
    val slotIndex: Int,
    val movePp: Map<String, Int>,
    val status: StatusCondition = StatusCondition.NONE,
    val isShiny: Boolean = false,
    val friendship: Int = 50
) {
    val displayName: String get() = nickname.ifBlank { name }
    val isFainted: Boolean get() = currentHp <= 0
    val hpFraction: Float get() = if (maxHp > 0) (currentHp.toFloat() / maxHp).coerceIn(0f, 1f) else 0f
    val xpToNextLevel: Int get() = (level * level * 12 + level * 10).coerceAtLeast(24)
    val xpFraction: Float get() = if (level >= 100) 1f else (xp.toFloat() / xpToNextLevel).coerceIn(0f, 1f)
}

data class TrainerDef(
    val id: String,
    val name: String,
    val title: String,
    val mapX: Int,
    val mapY: Int,
    val introLine: String,
    val defeatLine: String,
    val rewardCoins: Int,
    val badgeName: String? = null,
    val isArena: Boolean = false,
    val team: List<Pair<String, Int>>, // speciesId to level
    val coatColor: Color
)

data class WorldLegendarySpot(
    val id: String,
    val speciesId: String,
    val level: Int,
    val mapX: Int,
    val mapY: Int,
    val label: String
)

data class TravelDestination(
    val id: String,
    val name: String,
    val subtitle: String,
    val mapX: Int,
    val mapY: Int,
    val accentColor: Color,
    val minBadges: Int = 0
)

enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0)
}

enum class TileType(val walkable: Boolean) {
    GRASS(true),
    TALL_GRASS(true),
    PATH(true),
    WATER(false),
    TREE(false),
    FENCE(false),
    FLOWER(true),
    ROCK(false),
    WALL(false),
    HEAL_ROOF(false),
    HEAL_DOOR(true),
    SHOP_ROOF(false),
    SHOP_DOOR(true),
    ARENA_ROOF(false),
    ARENA_DOOR(true),
    SHRINE_FLOOR(true),
    SIGN(false),
    BRIDGE(true),
    LAVA(false),
    VOLCANO_FLOOR(true),
    ICE_FLOOR(true),
    SNOW_TREE(false)
}

enum class AppScreen {
    TITLE,
    STARTER,
    WORLD,
    BATTLE,
    TEAM,
    BAG,
    DEX
}

enum class BattleMenu {
    ROOT,
    MOVES,
    BAG,
    TEAM
}

enum class BattleAnimEvent {
    NONE,
    PLAYER_ATTACK,
    ENEMY_ATTACK,
    BALL_THROW,
    BALL_SHAKE,
    BALL_CAUGHT,
    BALL_ESCAPED,
    HEAL_SPARKLE,
    LEVEL_UP
}

data class BattleState(
    val isWild: Boolean,
    val isArena: Boolean,
    val trainer: TrainerDef? = null,
    val trainerTeamRemaining: List<MonsterInstance> = emptyList(),
    val enemy: MonsterInstance,
    val playerUid: Long,
    val menu: BattleMenu = BattleMenu.ROOT,
    val message: String = "",
    val isBusy: Boolean = false,
    val finished: Boolean = false,
    val playerWon: Boolean = false,
    val caught: Boolean = false,
    val animEvent: BattleAnimEvent = BattleAnimEvent.NONE,
    val animEffectType: MonType = MonType.NORMAL,
    val animCounter: Int = 0,
    val playerHitFlash: Boolean = false,
    val enemyHitFlash: Boolean = false,
    val enemyHiddenInBall: Boolean = false,
    val evolvedBanner: String? = null,
    val weather: BattleWeather = BattleWeather.CLEAR,
    val playerAtkStage: Int = 0,
    val playerDefStage: Int = 0,
    val enemyAtkStage: Int = 0,
    val enemyDefStage: Int = 0,
    val playerSleepTurns: Int = 0,
    val enemySleepTurns: Int = 0,
    val isTowerBattle: Boolean = false,
    val towerFloor: Int = 0
)

data class PlayerSaveState(
    val started: Boolean = false,
    val mapX: Int = 8,
    val mapY: Int = 19,
    val facing: Direction = Direction.UP,
    val coins: Int = 350,
    val trainerTimoDefeated: Boolean = false,
    val rivalDefeated: Boolean = false,
    val arenaMiraDefeated: Boolean = false,
    val arenaKaiDefeated: Boolean = false,
    val arenaWaldDefeated: Boolean = false,
    val arenaGeistDefeated: Boolean = false,
    val trainerLeonDefeated: Boolean = false,
    val arenaSoraDefeated: Boolean = false,
    val championDefeated: Boolean = false,
    val stepsCount: Int = 0,
    val repelSteps: Int = 0,
    val hallOfFameCount: Int = 0,
    val soundEnabled: Boolean = true,
    val seenSpecies: Set<String> = emptySet(),
    val caughtSpecies: Set<String> = emptySet(),
    val defeatedTrainers: Set<String> = emptySet(),
    val vipPassOwned: Boolean = false,
    val shinyCharmOwned: Boolean = false,
    val expBoosterOwned: Boolean = false,
    val starterBundleClaimed: Boolean = false,
    val lastDailyBonusDay: Long = 0L,
    val dailyStreak: Int = 0,
    val processedPurchaseTokens: Set<String> = emptySet()
) {
    val badgeCount: Int
        get() {
            val legacyBadges = listOf(
                arenaMiraDefeated,
                arenaKaiDefeated,
                arenaWaldDefeated,
                arenaGeistDefeated,
                arenaSoraDefeated,
                championDefeated
            ).count { it }
            val extraBadgeIds = listOf(
                "arena_urwald",
                "arena_wueste",
                "arena_kueste",
                "arena_canyon",
                "arena_tundra",
                "arena_moor"
            )
            return legacyBadges + extraBadgeIds.count { defeatedTrainers.contains(it) }
        }
}

sealed interface UiOverlay {
    data class Dialog(val title: String, val message: String) : UiOverlay
    data object Shop : UiOverlay
    data object ResetConfirm : UiOverlay
    data object TownMap : UiOverlay
    data class MonsterDetail(val uid: Long) : UiOverlay
    data object HallOfFame : UiOverlay
}

const val MAX_TEAM_SIZE = 12

data class GameUiState(
    val isLoaded: Boolean = false,
    val screen: AppScreen = AppScreen.TITLE,
    val save: PlayerSaveState = PlayerSaveState(),
    val monsters: List<MonsterInstance> = emptyList(),
    val bag: Map<String, Int> = emptyMap(),
    val battle: BattleState? = null,
    val overlay: UiOverlay? = null,
    val selectedStarterId: String = "flammfuchs",
    val areaName: String = "Grünwald",
    val toastMessage: String? = null,
    val healPulseCounter: Int = 0,
    val followerX: Int = 8,
    val followerY: Int = 20,
    val billingConnected: Boolean = false,
    val billingStatusText: String = "Google Play wird geprüft…",
    val storePrices: Map<String, String> = emptyMap(),
    val pendingStoreInfo: StoreProductDef? = null,
    val winStreak: Int = 0,
    val towerFloor: Int = 1,
    val tapTargetTile: Pair<Int, Int>? = null
) {
    val team: List<MonsterInstance>
        get() = monsters.filter { it.slotIndex in 0 until MAX_TEAM_SIZE }.sortedBy { it.slotIndex }

    val box: List<MonsterInstance>
        get() = monsters.filter { it.slotIndex >= MAX_TEAM_SIZE }.sortedBy { it.slotIndex }

    val leadMonster: MonsterInstance?
        get() = team.firstOrNull { !it.isFainted } ?: team.firstOrNull()
}
