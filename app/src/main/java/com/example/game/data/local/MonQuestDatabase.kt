package com.example.game.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.game.data.GameCatalog
import com.example.game.model.Direction
import com.example.game.model.MonsterInstance
import com.example.game.model.PlayerSaveState
import com.example.game.model.StatusCondition
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "player_state")
data class GameStateEntity(
    @PrimaryKey val id: Int = 1,
    val started: Boolean = false,
    val mapX: Int = 8,
    val mapY: Int = 19,
    val facing: String = Direction.UP.name,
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
    val seenSpeciesCsv: String = "",
    val caughtSpeciesCsv: String = "",
    val defeatedTrainersCsv: String = "",
    val vipPassOwned: Boolean = false,
    val shinyCharmOwned: Boolean = false,
    val expBoosterOwned: Boolean = false,
    val starterBundleClaimed: Boolean = false,
    val lastDailyBonusDay: Long = 0L,
    val dailyStreak: Int = 0,
    val processedPurchaseTokensCsv: String = ""
)

@Entity(tableName = "owned_monsters")
data class OwnedMonsterEntity(
    @PrimaryKey(autoGenerate = true) val uid: Long = 0,
    val speciesId: String,
    val nickname: String = "",
    val evolved: Boolean = false,
    val level: Int,
    val xp: Int,
    val currentHp: Int,
    val maxHp: Int,
    val attack: Int,
    val defense: Int,
    val speed: Int,
    val slotIndex: Int,
    val status: String = StatusCondition.NONE.name,
    val isShiny: Boolean = false,
    val movePpCsv: String = "",
    val friendship: Int = 50
)

@Entity(tableName = "bag_items")
data class BagItemEntity(
    @PrimaryKey val itemId: String,
    val quantity: Int
)

@Dao
interface GameDao {
    @Query("SELECT * FROM player_state WHERE id = 1")
    fun observePlayerState(): Flow<GameStateEntity?>

    @Query("SELECT * FROM owned_monsters ORDER BY slotIndex ASC, uid ASC")
    fun observeMonsters(): Flow<List<OwnedMonsterEntity>>

    @Query("SELECT * FROM bag_items")
    fun observeBag(): Flow<List<BagItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayerState(state: GameStateEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMonster(monster: OwnedMonsterEntity): Long

    @Update
    suspend fun updateMonster(monster: OwnedMonsterEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMonsters(monsters: List<OwnedMonsterEntity>)

    @Query("DELETE FROM owned_monsters WHERE uid = :uid")
    suspend fun deleteMonster(uid: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBagItem(item: BagItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBagItems(items: List<BagItemEntity>)

    @Query("DELETE FROM player_state")
    suspend fun clearPlayerState()

    @Query("DELETE FROM owned_monsters")
    suspend fun clearMonsters()

    @Query("DELETE FROM bag_items")
    suspend fun clearBag()
}

@Database(
    entities = [GameStateEntity::class, OwnedMonsterEntity::class, BagItemEntity::class],
    version = 5,
    exportSchema = false
)
abstract class MonQuestDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var INSTANCE: MonQuestDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_state ADD COLUMN trainerLeonDefeated INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_state ADD COLUMN arenaSoraDefeated INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_state ADD COLUMN championDefeated INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE player_state SET mapX = 8, mapY = 19")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_state ADD COLUMN rivalDefeated INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_state ADD COLUMN arenaWaldDefeated INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_state ADD COLUMN arenaGeistDefeated INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_state ADD COLUMN repelSteps INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_state ADD COLUMN hallOfFameCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE owned_monsters ADD COLUMN nickname TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE owned_monsters ADD COLUMN status TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE owned_monsters ADD COLUMN isShiny INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE owned_monsters ADD COLUMN movePpCsv TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE owned_monsters ADD COLUMN friendship INTEGER NOT NULL DEFAULT 50")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_state ADD COLUMN defeatedTrainersCsv TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player_state ADD COLUMN vipPassOwned INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_state ADD COLUMN shinyCharmOwned INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_state ADD COLUMN expBoosterOwned INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_state ADD COLUMN starterBundleClaimed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_state ADD COLUMN lastDailyBonusDay INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_state ADD COLUMN dailyStreak INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player_state ADD COLUMN processedPurchaseTokensCsv TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): MonQuestDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MonQuestDatabase::class.java,
                    "monquest_local.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class GameRepository(private val dao: GameDao) {

    val playerState: Flow<PlayerSaveState?> = dao.observePlayerState().map { entity ->
        entity?.toDomain()
    }

    val monsters: Flow<List<MonsterInstance>> = dao.observeMonsters().map { list ->
        list.mapNotNull { it.toDomain() }
    }

    val bag: Flow<Map<String, Int>> = dao.observeBag().map { list ->
        list.associate { it.itemId to it.quantity }
    }

    suspend fun savePlayerState(state: PlayerSaveState) {
        dao.upsertPlayerState(state.toEntity())
    }

    suspend fun saveMonster(monster: MonsterInstance): Long {
        val entity = monster.toEntity()
        return if (monster.uid == 0L) {
            dao.insertMonster(entity)
        } else {
            dao.updateMonster(entity)
            monster.uid
        }
    }

    suspend fun saveAllMonsters(list: List<MonsterInstance>) {
        dao.upsertMonsters(list.map { it.toEntity() })
    }

    suspend fun deleteMonster(uid: Long) {
        dao.deleteMonster(uid)
    }

    suspend fun setBagQuantity(itemId: String, quantity: Int) {
        dao.upsertBagItem(BagItemEntity(itemId, quantity.coerceAtLeast(0)))
    }

    suspend fun startNewGame(starterId: String) {
        dao.clearMonsters()
        dao.clearBag()
        dao.clearPlayerState()

        val species = GameCatalog.species.getValue(starterId)
        val stats = GameCatalog.calculateStats(species, level = 5, evolved = false)
        val defaultPpCsv = species.moves.mapNotNull { id -> GameCatalog.moves[id]?.let { "$id:${it.maxPp}" } }.joinToString(",")
        dao.insertMonster(
            OwnedMonsterEntity(
                speciesId = species.id,
                nickname = "",
                evolved = false,
                level = 5,
                xp = 0,
                currentHp = stats.maxHp,
                maxHp = stats.maxHp,
                attack = stats.atk,
                defense = stats.def,
                speed = stats.spd,
                slotIndex = 0,
                status = StatusCondition.NONE.name,
                isShiny = false,
                movePpCsv = defaultPpCsv,
                friendship = 70
            )
        )
        dao.upsertBagItems(
            listOf(
                BagItemEntity("fangball", 12),
                BagItemEntity("superball", 5),
                BagItemEntity("meisterball", 0), // Kein Gratis-Meisterball: kostet 10.000 Münzen!
                BagItemEntity("trank", 6),
                BagItemEntity("supertrank", 3),
                BagItemEntity("hypertrank", 1),
                BagItemEntity("beleber", 3),
                BagItemEntity("hyperheiler", 3),
                BagItemEntity("topaether", 2),
                BagItemEntity("sonderbonbon", 2),
                BagItemEntity("schutz", 2),
                BagItemEntity("fluchtseil", 2)
            )
        )
        dao.upsertPlayerState(
            GameStateEntity(
                id = 1,
                started = true,
                mapX = 8,
                mapY = 19,
                facing = Direction.UP.name,
                coins = 500,
                seenSpeciesCsv = species.id,
                caughtSpeciesCsv = species.id
            )
        )
    }

    private fun MonsterInstance.toEntity(): OwnedMonsterEntity = OwnedMonsterEntity(
        uid = uid,
        speciesId = speciesId,
        nickname = nickname,
        evolved = evolved,
        level = level,
        xp = xp,
        currentHp = currentHp,
        maxHp = maxHp,
        attack = attack,
        defense = defense,
        speed = speed,
        slotIndex = slotIndex,
        status = status.name,
        isShiny = isShiny,
        movePpCsv = movePp.entries.joinToString(",") { "${it.key}:${it.value}" },
        friendship = friendship.coerceIn(0, 255)
    )

    private fun GameStateEntity.toDomain(): PlayerSaveState = PlayerSaveState(
        started = started,
        mapX = mapX,
        mapY = mapY,
        facing = Direction.entries.firstOrNull { it.name == facing } ?: Direction.UP,
        coins = coins,
        trainerTimoDefeated = trainerTimoDefeated,
        rivalDefeated = rivalDefeated,
        arenaMiraDefeated = arenaMiraDefeated,
        arenaKaiDefeated = arenaKaiDefeated,
        arenaWaldDefeated = arenaWaldDefeated,
        arenaGeistDefeated = arenaGeistDefeated,
        trainerLeonDefeated = trainerLeonDefeated,
        arenaSoraDefeated = arenaSoraDefeated,
        championDefeated = championDefeated,
        stepsCount = stepsCount,
        repelSteps = repelSteps,
        hallOfFameCount = hallOfFameCount,
        soundEnabled = soundEnabled,
        seenSpecies = seenSpeciesCsv.split(",").filter { it.isNotBlank() }.toSet(),
        caughtSpecies = caughtSpeciesCsv.split(",").filter { it.isNotBlank() }.toSet(),
        defeatedTrainers = defeatedTrainersCsv.split(",").filter { it.isNotBlank() }.toSet(),
        vipPassOwned = vipPassOwned,
        shinyCharmOwned = shinyCharmOwned,
        expBoosterOwned = expBoosterOwned,
        starterBundleClaimed = starterBundleClaimed,
        lastDailyBonusDay = lastDailyBonusDay,
        dailyStreak = dailyStreak,
        processedPurchaseTokens = processedPurchaseTokensCsv.split(",").filter { it.isNotBlank() }.toSet()
    )

    private fun PlayerSaveState.toEntity(): GameStateEntity = GameStateEntity(
        id = 1,
        started = started,
        mapX = mapX,
        mapY = mapY,
        facing = facing.name,
        coins = coins,
        trainerTimoDefeated = trainerTimoDefeated,
        rivalDefeated = rivalDefeated,
        arenaMiraDefeated = arenaMiraDefeated,
        arenaKaiDefeated = arenaKaiDefeated,
        arenaWaldDefeated = arenaWaldDefeated,
        arenaGeistDefeated = arenaGeistDefeated,
        trainerLeonDefeated = trainerLeonDefeated,
        arenaSoraDefeated = arenaSoraDefeated,
        championDefeated = championDefeated,
        stepsCount = stepsCount,
        repelSteps = repelSteps,
        hallOfFameCount = hallOfFameCount,
        soundEnabled = soundEnabled,
        seenSpeciesCsv = seenSpecies.joinToString(","),
        caughtSpeciesCsv = caughtSpecies.joinToString(","),
        defeatedTrainersCsv = defeatedTrainers.joinToString(","),
        vipPassOwned = vipPassOwned,
        shinyCharmOwned = shinyCharmOwned,
        expBoosterOwned = expBoosterOwned,
        starterBundleClaimed = starterBundleClaimed,
        lastDailyBonusDay = lastDailyBonusDay,
        dailyStreak = dailyStreak,
        processedPurchaseTokensCsv = processedPurchaseTokens.joinToString(",")
    )

    private fun OwnedMonsterEntity.toDomain(): MonsterInstance? {
        val sp = GameCatalog.species[speciesId] ?: return null
        val displayName = if (evolved && sp.evolvedName != null) sp.evolvedName else sp.name
        val savedPp = movePpCsv.split(",")
            .mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: return@mapNotNull null) else null
            }
            .toMap()
        val ppMap = sp.moves.mapNotNull { id ->
            val def = GameCatalog.moves[id] ?: return@mapNotNull null
            id to (savedPp[id]?.coerceIn(0, def.maxPp) ?: def.maxPp)
        }.toMap()
        val statusEnum = StatusCondition.entries.firstOrNull { it.name == status } ?: StatusCondition.NONE
        return MonsterInstance(
            uid = uid,
            speciesId = speciesId,
            name = displayName,
            nickname = nickname,
            evolved = evolved,
            type = sp.type,
            level = level,
            xp = xp,
            currentHp = currentHp.coerceIn(0, maxHp),
            maxHp = maxHp,
            attack = attack,
            defense = defense,
            speed = speed,
            slotIndex = slotIndex,
            movePp = ppMap,
            status = statusEnum,
            isShiny = isShiny,
            friendship = friendship.coerceIn(0, 255)
        )
    }
}
