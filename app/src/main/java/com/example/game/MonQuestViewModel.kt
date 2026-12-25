package com.example.game

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.audio.RetroSoundPlayer
import com.example.game.battle.BattleEngine
import com.example.game.billing.BillingManager
import com.example.game.data.GameCatalog
import com.example.game.data.local.GameRepository
import com.example.game.data.local.MonQuestDatabase
import com.example.game.model.AppScreen
import com.example.game.model.BattleAnimEvent
import com.example.game.model.BattleMenu
import com.example.game.model.BattleState
import com.example.game.model.BattleWeather
import com.example.game.model.Direction
import com.example.game.model.GameUiState
import com.example.game.model.ItemCategory
import com.example.game.model.MAX_TEAM_SIZE
import com.example.game.model.MonsterInstance
import com.example.game.model.MoveCategory
import com.example.game.model.MoveDef
import com.example.game.model.PlayerSaveState
import com.example.game.model.SpeciesDef
import com.example.game.model.StatBuff
import com.example.game.model.StatusCondition
import com.example.game.model.StoreProductDef
import com.example.game.model.StoreProductKind
import com.example.game.model.TileType
import com.example.game.model.TrainerDef
import com.example.game.model.UiOverlay
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlin.math.abs
import kotlin.random.Random

class MonQuestViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(MonQuestDatabase.getInstance(application).gameDao())
    private val sound = RetroSoundPlayer()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var stepsSinceEncounter = 0
    private var walkJob: Job? = null
    private var toastJob: Job? = null
    private var hasHydratedSave = false
    private val saveMutex = Mutex()

    private val billingManager = BillingManager(
        context = application,
        onPurchaseGranted = { productId, token -> grantVerifiedPurchase(productId, token) },
        onStatusMessage = { msg -> showToast(msg) }
    )

    init {
        billingManager.startConnection()
        viewModelScope.launch {
            combine(
                billingManager.isConnected,
                billingManager.statusText,
                billingManager.livePrices
            ) { connected, status, prices ->
                Triple(connected, status, prices)
            }.collect { (connected, status, prices) ->
                _uiState.update {
                    it.copy(
                        billingConnected = connected,
                        billingStatusText = status,
                        storePrices = prices
                    )
                }
            }
        }
        viewModelScope.launch {
            combine(
                repository.playerState,
                repository.monsters,
                repository.bag
            ) { save, monsters, bag ->
                Triple(save, monsters, bag)
            }.collect { (save, monsters, bag) ->
                val resolvedSave = save ?: PlayerSaveState()
                if (!hasHydratedSave) {
                    hasHydratedSave = true
                    sound.enabled = resolvedSave.soundEnabled
                    _uiState.update { current ->
                        current.copy(
                            isLoaded = true,
                            save = resolvedSave,
                            monsters = monsters,
                            bag = bag,
                            areaName = GameCatalog.getAreaName(resolvedSave.mapX, resolvedSave.mapY),
                            followerX = resolvedSave.mapX - resolvedSave.facing.dx,
                            followerY = resolvedSave.mapY - resolvedSave.facing.dy
                        )
                    }
                } else {
                    _uiState.update { current ->
                        current.copy(
                            isLoaded = true,
                            monsters = if (current.screen == AppScreen.BATTLE) current.monsters else monsters,
                            bag = if (current.screen == AppScreen.BATTLE) current.bag else bag
                        )
                    }
                }
            }
        }
    }

    private fun persistPlayerSaveAsync(state: PlayerSaveState) {
        viewModelScope.launch {
            saveMutex.lock()
            try {
                repository.savePlayerState(state)
            } finally {
                saveMutex.unlock()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        billingManager.endConnection()
        sound.release()
    }

    fun continueGame() {
        sound.playSelect()
        if (_uiState.value.save.started && _uiState.value.monsters.isNotEmpty()) {
            _uiState.update { it.copy(screen = AppScreen.WORLD, overlay = null) }
        } else {
            _uiState.update { it.copy(screen = AppScreen.STARTER, overlay = null) }
        }
    }

    fun openStarterSelection() {
        sound.playSelect()
        _uiState.update { it.copy(screen = AppScreen.STARTER, overlay = null) }
    }

    fun selectStarterCandidate(speciesId: String) {
        sound.playStep()
        _uiState.update { it.copy(selectedStarterId = speciesId) }
    }

    fun confirmStarter() {
        val starterId = _uiState.value.selectedStarterId
        sound.playCaught()
        viewModelScope.launch {
            val prev = _uiState.value.save
            repository.startNewGame(starterId)
            stepsSinceEncounter = 0
            val starterName = GameCatalog.species[starterId]?.name ?: starterId
            // Preserve permanent real-money unlocks across new adventures!
            val freshSave = PlayerSaveState(
                started = true,
                mapX = 8,
                mapY = 19,
                facing = Direction.UP,
                coins = 500,
                soundEnabled = prev.soundEnabled,
                seenSpecies = setOf(starterId),
                caughtSpecies = setOf(starterId),
                vipPassOwned = prev.vipPassOwned,
                shinyCharmOwned = prev.shinyCharmOwned,
                expBoosterOwned = prev.expBoosterOwned,
                processedPurchaseTokens = prev.processedPurchaseTokens
            )
            repository.savePlayerState(freshSave)
            _uiState.update {
                it.copy(
                    screen = AppScreen.WORLD,
                    save = freshSave,
                    areaName = GameCatalog.getAreaName(freshSave.mapX, freshSave.mapY),
                    followerX = freshSave.mapX,
                    followerY = freshSave.mapY + 1,
                    battle = null,
                    overlay = UiOverlay.Dialog(
                        title = "Willkommen in Grünwald!",
                        message = "Du und $starterName startet euer großes Abenteuer! Vor euch liegt ein riesiger 80×80-Kontinent (6.400 Felder) mit 240 Monstern, 12 Arenen und legendären Schreinen!"
                    )
                )
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        if (_uiState.value.screen == AppScreen.BATTLE) return
        sound.playSelect()
        walkJob?.cancel()
        _uiState.update { it.copy(screen = screen, overlay = null) }
    }

    fun dismissOverlay() {
        sound.playSelect()
        _uiState.update { it.copy(overlay = null) }
    }

    fun openTownMap() {
        sound.playSelect()
        walkJob?.cancel()
        _uiState.update { it.copy(overlay = UiOverlay.TownMap) }
    }

    fun openMonsterDetail(uid: Long) {
        sound.playSelect()
        _uiState.update { it.copy(overlay = UiOverlay.MonsterDetail(uid)) }
    }

    fun travelTo(destId: String) {
        val dest = GameCatalog.travelDestinations.firstOrNull { it.id == destId } ?: return
        val state = _uiState.value
        if (state.save.badgeCount < dest.minBadges) {
            sound.playBump()
            showToast("Benötigt ${dest.minBadges} Orden zum Fliegen!")
            return
        }
        sound.playCaught()
        val movedSave = state.save.copy(
            mapX = dest.mapX,
            mapY = dest.mapY,
            facing = Direction.DOWN
        )
        _uiState.update {
            it.copy(
                screen = AppScreen.WORLD,
                save = movedSave,
                followerX = dest.mapX,
                followerY = (dest.mapY + 1).coerceAtMost(GameCatalog.MAP_HEIGHT - 1),
                areaName = GameCatalog.getAreaName(dest.mapX, dest.mapY),
                overlay = null
            )
        }
        persistPlayerSaveAsync(movedSave)
        showToast("Geflogen nach ${dest.name}!")
    }

    fun requestResetGame() {
        sound.playSelect()
        _uiState.update { it.copy(overlay = UiOverlay.ResetConfirm) }
    }

    fun confirmResetGame() {
        sound.playSelect()
        walkJob?.cancel()
        _uiState.update {
            it.copy(
                screen = AppScreen.STARTER,
                battle = null,
                overlay = null,
                selectedStarterId = "flammfuchs"
            )
        }
    }

    fun toggleSound() {
        val updated = _uiState.value.save.copy(soundEnabled = !_uiState.value.save.soundEnabled)
        sound.enabled = updated.soundEnabled
        if (updated.soundEnabled) sound.playSelect()
        _uiState.update { it.copy(save = updated) }
        persistPlayerSaveAsync(updated)
    }

    private fun isTrainerDefeated(trainerId: String, save: PlayerSaveState): Boolean =
        save.defeatedTrainers.contains(trainerId) || when (trainerId) {
            "timo" -> save.trainerTimoDefeated
            "rival" -> save.rivalDefeated
            "mira" -> save.arenaMiraDefeated
            "flora" -> save.arenaWaldDefeated
            "kai" -> save.arenaKaiDefeated
            "viktor" -> save.arenaGeistDefeated
            "leon" -> save.trainerLeonDefeated
            "sora" -> save.arenaSoraDefeated
            "champion" -> save.championDefeated
            else -> false
        }

    fun movePlayer(direction: Direction, fromTapWalk: Boolean = false): Boolean {
        if (!fromTapWalk) walkJob?.cancel()
        val state = _uiState.value
        if (state.screen != AppScreen.WORLD || state.overlay != null) return false

        val currentSave = state.save
        val nextX = currentSave.mapX + direction.dx
        val nextY = currentSave.mapY + direction.dy

        // Check trainer collision
        val trainerAtNext = GameCatalog.trainers.firstOrNull { it.mapX == nextX && it.mapY == nextY }
        if (trainerAtNext != null) {
            val facedSave = currentSave.copy(facing = direction)
            _uiState.update { it.copy(save = facedSave) }
            persistPlayerSaveAsync(facedSave)
            tryStartTrainerBattle(trainerAtNext)
            return false
        }

        // Check legendary shrine / Glurak encounter spot
        val spotAtNext = GameCatalog.legendarySpots.firstOrNull { it.mapX == nextX && it.mapY == nextY }
        if (spotAtNext != null) {
            val facedSave = currentSave.copy(facing = direction)
            _uiState.update { it.copy(save = facedSave) }
            persistPlayerSaveAsync(facedSave)
            startLegendaryBattle(spotAtNext.speciesId, spotAtNext.level)
            return false
        }

        val tile = GameCatalog.tileAt(nextX, nextY)
        if (!tile.walkable) {
            if (!fromTapWalk) sound.playBump()
            val facedSave = currentSave.copy(facing = direction)
            _uiState.update { it.copy(save = facedSave) }
            if (tile == TileType.SIGN) {
                _uiState.update {
                    it.copy(
                        overlay = UiOverlay.Dialog(
                            title = "Wegweiser",
                            message = GameCatalog.signMessageAt(nextX, nextY)
                        )
                    )
                }
            }
            return false
        }

        sound.playStep()
        val newRepel = (currentSave.repelSteps - 1).coerceAtLeast(0)
        val newSteps = currentSave.stepsCount + 1
        val movedSave = currentSave.copy(
            mapX = nextX,
            mapY = nextY,
            facing = direction,
            stepsCount = newSteps,
            repelSteps = newRepel
        )
        _uiState.update {
            it.copy(
                save = movedSave,
                followerX = currentSave.mapX,
                followerY = currentSave.mapY,
                areaName = GameCatalog.getAreaName(nextX, nextY)
            )
        }
        persistPlayerSaveAsync(movedSave)

        if (currentSave.repelSteps == 1 && newRepel == 0) {
            showToast("Der Schutz ist aufgebraucht.")
        }

        // Periodic friendship growth while walking with your lead monster
        if (newSteps % 40 == 0) {
            val lead = _uiState.value.leadMonster
            if (lead != null && lead.friendship < 255) {
                val bonded = lead.copy(friendship = (lead.friendship + 2).coerceAtMost(255))
                _uiState.update { cur ->
                    cur.copy(monsters = cur.monsters.map { if (it.uid == bonded.uid) bonded else it })
                }
                viewModelScope.launch { repository.saveMonster(bonded) }
            }
        }

        when (tile) {
            TileType.HEAL_DOOR -> {
                healAllTeam()
                return true
            }
            TileType.SHOP_DOOR -> {
                sound.playSelect()
                _uiState.update { it.copy(overlay = UiOverlay.Shop) }
                return true
            }
            TileType.ARENA_DOOR -> {
                val arenaTrainer = if (nextY >= 26) {
                    GameCatalog.trainers.first { it.id == "flora" }
                } else {
                    GameCatalog.trainers.first { it.id == "mira" }
                }
                tryStartTrainerBattle(arenaTrainer)
                return true
            }
            TileType.TALL_GRASS -> {
                if (newRepel <= 0) {
                    stepsSinceEncounter++
                    val lead = _uiState.value.leadMonster
                    if (lead != null && !lead.isFainted && stepsSinceEncounter >= 2 && Random.nextFloat() < 0.24f) {
                        stepsSinceEncounter = 0
                        walkJob?.cancel()
                        startWildBattle(nextX, nextY)
                        return true
                    }
                }
            }
            else -> {
                stepsSinceEncounter = (stepsSinceEncounter + 1).coerceAtMost(5)
            }
        }

        // Classic subtle trainer alert when walking straight next to an undefeated trainer (1 tile)
        val alertTrainer = GameCatalog.trainers.firstOrNull { tr ->
            !isTrainerDefeated(tr.id, movedSave) &&
                !tr.isArena &&
                (abs(tr.mapX - nextX) + abs(tr.mapY - nextY) == 1)
        }
        if (alertTrainer != null) {
            walkJob?.cancel()
            showToast("! ${alertTrainer.name} fordert dich heraus!")
            tryStartTrainerBattle(alertTrainer)
        }
        return true
    }

    fun stopWalk() {
        walkJob?.cancel()
        walkJob = null
        if (_uiState.value.tapTargetTile != null) {
            _uiState.update { it.copy(tapTargetTile = null) }
        }
    }

    fun walkTowardTile(targetX: Int, targetY: Int) {
        val state = _uiState.value
        if (state.screen != AppScreen.WORLD || state.overlay != null) return
        if (targetX == state.save.mapX && targetY == state.save.mapY) return
        walkJob?.cancel()
        _uiState.update { it.copy(tapTargetTile = targetX to targetY) }
        walkJob = viewModelScope.launch {
            try {
                repeat(8) {
                    val cur = _uiState.value
                    if (cur.screen != AppScreen.WORLD || cur.overlay != null) return@launch
                    val dx = targetX - cur.save.mapX
                    val dy = targetY - cur.save.mapY
                    if (dx == 0 && dy == 0) return@launch

                    val primaryDir = if (abs(dx) >= abs(dy)) {
                        if (dx > 0) Direction.RIGHT else Direction.LEFT
                    } else {
                        if (dy > 0) Direction.DOWN else Direction.UP
                    }
                    val secondaryDir = if (abs(dx) >= abs(dy)) {
                        when {
                            dy > 0 -> Direction.DOWN
                            dy < 0 -> Direction.UP
                            else -> null
                        }
                    } else {
                        when {
                            dx > 0 -> Direction.RIGHT
                            dx < 0 -> Direction.LEFT
                            else -> null
                        }
                    }

                    val moved = movePlayer(primaryDir, fromTapWalk = true)
                    if (!moved) {
                        if (secondaryDir != null && _uiState.value.screen == AppScreen.WORLD && _uiState.value.overlay == null) {
                            val movedAlt = movePlayer(secondaryDir, fromTapWalk = true)
                            if (!movedAlt) return@launch
                        } else {
                            return@launch
                        }
                    }
                    delay(145)
                }
            } finally {
                _uiState.update { it.copy(tapTargetTile = null) }
            }
        }
    }

    fun interact() {
        val state = _uiState.value
        if (state.screen != AppScreen.WORLD || state.overlay != null) return

        val save = state.save
        val fx = save.mapX + save.facing.dx
        val fy = save.mapY + save.facing.dy

        val trainer = GameCatalog.trainers.firstOrNull {
            (it.mapX == fx && it.mapY == fy) ||
                (abs(it.mapX - save.mapX) + abs(it.mapY - save.mapY) == 1)
        }
        if (trainer != null) {
            tryStartTrainerBattle(trainer)
            return
        }

        val spot = GameCatalog.legendarySpots.firstOrNull {
            (it.mapX == fx && it.mapY == fy) ||
                (abs(it.mapX - save.mapX) + abs(it.mapY - save.mapY) == 1)
        }
        if (spot != null) {
            startLegendaryBattle(spot.speciesId, spot.level)
            return
        }

        val tileFront = GameCatalog.tileAt(fx, fy)
        val tileUnder = GameCatalog.tileAt(save.mapX, save.mapY)
        when {
            tileFront == TileType.HEAL_DOOR || tileUnder == TileType.HEAL_DOOR || tileFront == TileType.HEAL_ROOF -> healAllTeam()
            tileFront == TileType.SHOP_DOOR || tileUnder == TileType.SHOP_DOOR || tileFront == TileType.SHOP_ROOF -> {
                sound.playSelect()
                _uiState.update { it.copy(overlay = UiOverlay.Shop) }
            }
            tileFront == TileType.ARENA_DOOR || tileFront == TileType.ARENA_ROOF -> {
                val arena = if (save.mapY >= 25) "flora" else "mira"
                tryStartTrainerBattle(GameCatalog.trainers.first { it.id == arena })
            }
            tileFront == TileType.SIGN -> {
                sound.playSelect()
                _uiState.update {
                    it.copy(
                        overlay = UiOverlay.Dialog(
                            title = "Wegweiser",
                            message = GameCatalog.signMessageAt(fx, fy)
                        )
                    )
                }
            }
            tileUnder == TileType.TALL_GRASS -> startWildBattle(save.mapX, save.mapY)
            else -> {
                sound.playStep()
                showToast("Nichts hier – schau in Nord, Süd, Vulkan, Eisgipfel oder tipp auf die Karte!")
            }
        }
    }

    fun healAllTeam() {
        val state = _uiState.value
        if (state.monsters.isEmpty()) return
        sound.playHeal()
        val healed = state.monsters.map { m ->
            m.copy(
                currentHp = m.maxHp,
                status = StatusCondition.NONE,
                movePp = BattleEngine.fullPpMapFor(m.speciesId)
            )
        }
        _uiState.update {
            it.copy(
                monsters = healed,
                healPulseCounter = it.healPulseCounter + 1,
                overlay = UiOverlay.Dialog(
                    title = "Heil-Zentrum",
                    message = "Alle Monster wurden vollständig geheilt! KP, Status & AP sind wieder bei 100 %!"
                )
            )
        }
        viewModelScope.launch { repository.saveAllMonsters(healed) }
    }

    fun buyItem(itemId: String) {
        val item = GameCatalog.itemsById[itemId] ?: return
        val state = _uiState.value
        if (state.save.coins < item.price) {
            sound.playBump()
            showToast("Nicht genug Münzen!")
            return
        }
        sound.playSelect()
        val updatedSave = state.save.copy(coins = state.save.coins - item.price)
        val newQty = (state.bag[itemId] ?: 0) + 1
        _uiState.update {
            it.copy(
                save = updatedSave,
                bag = it.bag + (itemId to newQty)
            )
        }
        showToast("1× ${item.name} gekauft!")
        viewModelScope.launch {
            repository.savePlayerState(updatedSave)
            repository.setBagQuantity(itemId, newQty)
        }
    }

    fun setLeadMonster(uid: Long) {
        val state = _uiState.value
        val target = state.monsters.firstOrNull { it.uid == uid } ?: return
        val currentLead = state.team.firstOrNull() ?: state.monsters.firstOrNull() ?: return
        if (target.uid == currentLead.uid) return
        sound.playSelect()
        val wasInBox = target.slotIndex >= MAX_TEAM_SIZE
        val updated = state.monsters.map { m ->
            when (m.uid) {
                target.uid -> m.copy(slotIndex = 0)
                currentLead.uid -> m.copy(slotIndex = target.slotIndex)
                else -> m
            }
        }
        _uiState.update { it.copy(monsters = updated) }
        val message = if (wasInBox) {
            "${target.displayName} ist jetzt im Team und führt an!"
        } else {
            "${target.displayName} führt jetzt dein Team an!"
        }
        showToast(message)
        viewModelScope.launch { repository.saveAllMonsters(updated) }
    }

    fun toggleTeamMembership(uid: Long) {
        val state = _uiState.value
        val target = state.monsters.firstOrNull { it.uid == uid } ?: return
        val isInBox = target.slotIndex >= MAX_TEAM_SIZE

        if (isInBox) {
            val freeSlot = (0 until MAX_TEAM_SIZE).firstOrNull { slot ->
                state.monsters.none { it.slotIndex == slot }
            }
            if (freeSlot == null) {
                sound.playBump()
                showToast("Dein Team ist voll ($MAX_TEAM_SIZE/$MAX_TEAM_SIZE)! Schick zuerst ein Monster in die Box.")
                return
            }
            sound.playSelect()
            val updated = state.monsters.map { m ->
                if (m.uid == target.uid) m.copy(slotIndex = freeSlot) else m
            }
            val newTeamCount = updated.count { it.slotIndex in 0 until MAX_TEAM_SIZE }
            _uiState.update { it.copy(monsters = updated) }
            showToast("${target.displayName} ist jetzt im Team ($newTeamCount/$MAX_TEAM_SIZE)!")
            viewModelScope.launch { repository.saveAllMonsters(updated) }
        } else {
            if (state.team.size <= 1) {
                sound.playBump()
                showToast("Mindestens 1 Monster muss im Team bleiben!")
                return
            }
            val maxExistingSlot = state.monsters.maxOfOrNull { it.slotIndex } ?: (MAX_TEAM_SIZE - 1)
            val newBoxSlot = maxOf(MAX_TEAM_SIZE, maxExistingSlot + 1)
            val promoteLead = if (target.slotIndex == 0) {
                state.team.firstOrNull { it.uid != target.uid && !it.isFainted }
                    ?: state.team.firstOrNull { it.uid != target.uid }
            } else null
            sound.playSelect()
            val updated = state.monsters.map { m ->
                when (m.uid) {
                    target.uid -> m.copy(slotIndex = newBoxSlot)
                    promoteLead?.uid -> m.copy(slotIndex = 0)
                    else -> m
                }
            }
            _uiState.update { it.copy(monsters = updated) }
            val message = if (promoteLead != null) {
                "${target.displayName} ist in der Box. ${promoteLead.displayName} führt an!"
            } else {
                "${target.displayName} wurde in die Box gelegt."
            }
            showToast(message)
            viewModelScope.launch { repository.saveAllMonsters(updated) }
        }
    }

    fun renameMonster(uid: Long, nickname: String) {
        val trimmed = nickname.trim().take(16)
        val state = _uiState.value
        val target = state.monsters.firstOrNull { it.uid == uid } ?: return
        val updated = target.copy(nickname = trimmed)
        sound.playSelect()
        _uiState.update {
            it.copy(monsters = it.monsters.map { m -> if (m.uid == uid) updated else m })
        }
        showToast(if (trimmed.isBlank()) "Spitzname zurückgesetzt!" else "${target.name} heißt jetzt $trimmed!")
        viewModelScope.launch { repository.saveMonster(updated) }
    }

    fun releaseMonster(uid: Long) {
        val state = _uiState.value
        val target = state.monsters.firstOrNull { it.uid == uid } ?: return
        if (state.monsters.size <= 1 || (target.slotIndex < MAX_TEAM_SIZE && state.team.size <= 1)) {
            sound.playBump()
            showToast("Mindestens 1 Monster muss in deinem Team bleiben!")
            return
        }
        sound.playStep()
        val promoteLead = if (target.slotIndex == 0) {
            state.team.firstOrNull { it.uid != uid }
        } else null
        val remaining = state.monsters
            .filter { it.uid != uid }
            .map { if (promoteLead != null && it.uid == promoteLead.uid) it.copy(slotIndex = 0) else it }
        _uiState.update {
            it.copy(
                monsters = remaining,
                overlay = null
            )
        }
        showToast("Lebwohl, ${target.displayName}!")
        viewModelScope.launch {
            repository.deleteMonster(uid)
            if (promoteLead != null) {
                repository.saveMonster(promoteLead.copy(slotIndex = 0))
            }
        }
    }

    fun useWorldItem(itemId: String) {
        val item = GameCatalog.itemsById[itemId] ?: return
        val state = _uiState.value
        val qty = state.bag[itemId] ?: 0
        if (qty <= 0) {
            showToast("Keine ${item.name} übrig!")
            return
        }
        val newQty = qty - 1
        when (item.category) {
            ItemCategory.REPEL -> {
                sound.playSelect()
                val updatedSave = state.save.copy(repelSteps = state.save.repelSteps + item.value)
                _uiState.update {
                    it.copy(
                        save = updatedSave,
                        bag = it.bag + (itemId to newQty)
                    )
                }
                showToast("Schutz aktiv für ${updatedSave.repelSteps} Schritte!")
                viewModelScope.launch {
                    repository.savePlayerState(updatedSave)
                    repository.setBagQuantity(itemId, newQty)
                }
            }
            ItemCategory.ESCAPE -> {
                sound.playCaught()
                val updatedSave = state.save.copy(mapX = 3, mapY = 19, facing = Direction.UP)
                _uiState.update {
                    it.copy(
                        screen = AppScreen.WORLD,
                        save = updatedSave,
                        followerX = 3,
                        followerY = 20,
                        areaName = "Grünwald",
                        bag = it.bag + (itemId to newQty)
                    )
                }
                showToast("Fluchtseil! Zurück beim Heil-Zentrum in Grünwald.")
                viewModelScope.launch {
                    repository.savePlayerState(updatedSave)
                    repository.setBagQuantity(itemId, newQty)
                }
            }
            else -> Unit
        }
    }

    fun useItemOutOfBattle(itemId: String, targetUid: Long) {
        val item = GameCatalog.itemsById[itemId] ?: return
        val state = _uiState.value
        val qty = state.bag[itemId] ?: 0
        if (qty <= 0) {
            showToast("Keine ${item.name} übrig!")
            return
        }
        val target = state.monsters.firstOrNull { it.uid == targetUid } ?: return
        val updatedMon: MonsterInstance
        val toastText: String
        when (item.category) {
            ItemCategory.HEAL -> {
                if (target.isFainted) {
                    showToast("${target.displayName} ist besiegt – nutze einen Beleber!")
                    return
                }
                if (target.currentHp >= target.maxHp) {
                    showToast("${target.displayName} hat bereits volle KP!")
                    return
                }
                val hp = (target.currentHp + item.value).coerceAtMost(target.maxHp)
                updatedMon = target.copy(currentHp = hp)
                toastText = "${target.displayName} hat jetzt $hp/${target.maxHp} KP!"
                sound.playHeal()
            }
            ItemCategory.REVIVE -> {
                if (!target.isFainted) {
                    showToast("${target.displayName} ist gar nicht besiegt!")
                    return
                }
                val hp = (target.maxHp / 2).coerceAtLeast(1)
                updatedMon = target.copy(currentHp = hp, status = StatusCondition.NONE)
                toastText = "${target.displayName} wurde belebt ($hp/${target.maxHp} KP)!"
                sound.playHeal()
            }
            ItemCategory.STATUS_HEAL -> {
                if (target.status == StatusCondition.NONE) {
                    showToast("${target.displayName} hat keinen Status-Effekt!")
                    return
                }
                updatedMon = target.copy(status = StatusCondition.NONE)
                toastText = "${target.displayName} ist wieder komplett fit!"
                sound.playHeal()
            }
            ItemCategory.PP_RESTORE -> {
                updatedMon = target.copy(movePp = BattleEngine.fullPpMapFor(target.speciesId))
                toastText = "Alle AP von ${target.displayName} wurden aufgefüllt!"
                sound.playHeal()
            }
            ItemCategory.LEVEL_UP -> {
                if (target.level >= GameCatalog.MAX_LEVEL) {
                    showToast("${target.displayName} ist bereits auf Level ${GameCatalog.MAX_LEVEL}!")
                    return
                }
                var cur = target
                var evoMsg: String? = null
                repeat(item.value.coerceAtLeast(1)) {
                    if (cur.level < GameCatalog.MAX_LEVEL) {
                        val evo = BattleEngine.applyOneLevelUp(cur)
                        cur = evo.updated
                        if (evo.evolutionMessage != null) evoMsg = evo.evolutionMessage
                    }
                }
                updatedMon = cur
                toastText = evoMsg ?: "${updatedMon.displayName} erreicht Level ${updatedMon.level}!"
                sound.playVictory()
            }
            ItemCategory.REPEL, ItemCategory.ESCAPE -> {
                useWorldItem(itemId)
                return
            }
            ItemCategory.BALL -> {
                showToast("Fangbälle kannst du im Kampf werfen!")
                return
            }
        }
        val newQty = qty - 1
        _uiState.update {
            it.copy(
                monsters = it.monsters.map { m -> if (m.uid == updatedMon.uid) updatedMon else m },
                bag = it.bag + (itemId to newQty)
            )
        }
        showToast(toastText)
        viewModelScope.launch {
            repository.saveMonster(updatedMon)
            repository.setBagQuantity(itemId, newQty)
        }
    }

    private fun startWildBattle(mapX: Int, mapY: Int) {
        val state = _uiState.value
        val lead = state.leadMonster ?: return
        if (lead.isFainted) {
            healAllTeam()
            return
        }
        val (species, level) = GameCatalog.pickWildEncounter(mapX, mapY)
        val shinyOdds = if (state.save.shinyCharmOwned) 12 else 35 // 3× mit Shiny-Amulett!
        val shiny = Random.nextInt(shinyOdds) == 0
        val enemy = buildWildMonster(species, level, isShiny = shiny)
        val seenSave = state.save.copy(seenSpecies = state.save.seenSpecies + species.id)
        val weather = GameCatalog.weatherAt(mapX, mapY)

        if (shiny) sound.playVictory() else sound.playAttack()
        val msg = when {
            shiny -> "★ SHINY! Ein schillerndes ${enemy.name} (Lv. ${enemy.level}) erscheint!"
            species.isLegendary -> "LEGENDÄR! ${enemy.name} (Lv. ${enemy.level}) erscheint!"
            else -> "Ein wildes ${enemy.name} (Lv. ${enemy.level}) erscheint!"
        }
        _uiState.update {
            it.copy(
                screen = AppScreen.BATTLE,
                overlay = null,
                save = seenSave,
                battle = BattleState(
                    isWild = true,
                    isArena = (mapX < 20 && (mapY <= 5 || mapY >= 26)) || (mapY >= 55 && mapX >= 55) || (mapY in 34..46 && mapX in 34..46),
                    enemy = enemy,
                    playerUid = lead.uid,
                    menu = BattleMenu.ROOT,
                    weather = weather,
                    message = msg
                )
            )
        }
        viewModelScope.launch { repository.savePlayerState(seenSave) }
    }

    fun startLegendaryBattle(speciesId: String, level: Int) {
        val state = _uiState.value
        val lead = state.leadMonster
        if (lead == null || lead.isFainted) {
            showToast("Heile zuerst dein Team im Heil-Zentrum!")
            return
        }
        val species = GameCatalog.species[speciesId] ?: return
        val shinyOdds = if (state.save.shinyCharmOwned) 10 else 28
        val shiny = Random.nextInt(shinyOdds) == 0
        val enemy = buildWildMonster(species, level, isShiny = shiny)
        val seenSave = state.save.copy(seenSpecies = state.save.seenSpecies + species.id)
        val weather = GameCatalog.weatherAt(state.save.mapX, state.save.mapY)

        sound.playVictory()
        _uiState.update {
            it.copy(
                screen = AppScreen.BATTLE,
                overlay = null,
                save = seenSave,
                battle = BattleState(
                    isWild = true,
                    isArena = true,
                    enemy = enemy,
                    playerUid = lead.uid,
                    menu = BattleMenu.ROOT,
                    weather = weather,
                    message = (if (shiny) "★ SHINY! " else "") + if (species.isLegendary) {
                        "Das legendäre ${enemy.name} (Lv. $level) fordert dich heraus!"
                    } else {
                        "Ein mächtiges ${enemy.name} (Lv. $level) landet vor dir!"
                    }
                )
            )
        }
        viewModelScope.launch { repository.savePlayerState(seenSave) }
    }

    fun startTowerBattle() {
        stopWalk()
        val state = _uiState.value
        if (state.screen != AppScreen.WORLD || state.overlay != null) return
        val lead = state.leadMonster
        if (lead == null || lead.isFainted) {
            showToast("Heile zuerst dein Team im Heil-Zentrum!")
            return
        }
        val floor = state.towerFloor.coerceAtLeast(1)
        val bossPool = listOf(
            "glurak", "donnerdrake", "frostphoenix", "lavaphoenix",
            "sturmtitan", "psychomyst", "galaxion", "seeungeheuer", "nachtfuchs", "schattengeist"
        )
        val chosenId = bossPool[(floor - 1 + Random.nextInt(bossPool.size)) % bossPool.size]
        val species = GameCatalog.species[chosenId] ?: GameCatalog.species.getValue("glurak")
        val targetLevel = (lead.level + (floor / 2) + 1).coerceIn(8, 100)
        val shinyOdds = if (state.save.shinyCharmOwned) 10 else 28
        val shiny = Random.nextInt(shinyOdds) == 0
        val enemy = buildWildMonster(species, targetLevel, isShiny = shiny)
        val seenSave = state.save.copy(seenSpecies = state.save.seenSpecies + species.id)

        sound.playVictory()
        _uiState.update {
            it.copy(
                screen = AppScreen.BATTLE,
                overlay = null,
                save = seenSave,
                battle = BattleState(
                    isWild = false,
                    isArena = true,
                    enemy = enemy,
                    playerUid = lead.uid,
                    menu = BattleMenu.ROOT,
                    weather = BattleWeather.STORM,
                    isTowerBattle = true,
                    towerFloor = floor,
                    message = "⚡ KAMPF-TURM • Etage $floor!\nEin majestätisches ${enemy.name} (Lv. $targetLevel) erwartet dich!"
                )
            )
        }
        viewModelScope.launch { repository.savePlayerState(seenSave) }
    }

    private fun tryStartTrainerBattle(trainer: TrainerDef) {
        val state = _uiState.value
        val lead = state.leadMonster
        if (lead == null || lead.isFainted) {
            showToast("Heile zuerst dein Team im Heil-Zentrum!")
            return
        }
        val alreadyWon = isTrainerDefeated(trainer.id, state.save)
        if (alreadyWon && !trainer.isArena) {
            sound.playSelect()
            _uiState.update {
                it.copy(
                    overlay = UiOverlay.Dialog(
                        title = trainer.name,
                        message = "Du hast mich schon besiegt! Viel Erfolg bei den Arenen und in der Liga!"
                    )
                )
            }
            return
        }

        val enemyTeam = trainer.team.map { (spId, lv) ->
            buildWildMonster(GameCatalog.species.getValue(spId), lv, isShiny = false)
        }
        val firstEnemy = enemyTeam.first()
        val seenIds = state.save.seenSpecies + enemyTeam.map { it.speciesId }.toSet()
        val seenSave = state.save.copy(seenSpecies = seenIds)
        val weather = GameCatalog.weatherAt(trainer.mapX, trainer.mapY)

        sound.playVictory()
        _uiState.update {
            it.copy(
                screen = AppScreen.BATTLE,
                overlay = null,
                save = seenSave,
                battle = BattleState(
                    isWild = false,
                    isArena = trainer.isArena,
                    trainer = trainer,
                    trainerTeamRemaining = enemyTeam.drop(1),
                    enemy = firstEnemy,
                    playerUid = lead.uid,
                    menu = BattleMenu.ROOT,
                    weather = weather,
                    message = "${trainer.name}: „${trainer.introLine}“\n${trainer.name} schickt ${firstEnemy.name}!"
                )
            )
        }
        viewModelScope.launch { repository.savePlayerState(seenSave) }
    }

    private fun buildWildMonster(species: SpeciesDef, level: Int, isShiny: Boolean): MonsterInstance {
        val evolved = species.evolveToSpeciesId == null && level >= species.evolveLevel && species.evolvedName != null
        val stats = GameCatalog.calculateStats(species, level, evolved)
        val shinyBonus = if (isShiny) 1.08f else 1.0f
        return MonsterInstance(
            uid = -Random.nextLong(1, 999999),
            speciesId = species.id,
            name = if (evolved) species.evolvedName ?: species.name else species.name,
            evolved = evolved,
            type = species.type,
            level = level,
            xp = 0,
            currentHp = (stats.maxHp * shinyBonus).toInt(),
            maxHp = (stats.maxHp * shinyBonus).toInt(),
            attack = (stats.atk * shinyBonus).toInt(),
            defense = (stats.def * shinyBonus).toInt(),
            speed = (stats.spd * shinyBonus).toInt(),
            slotIndex = 0,
            movePp = BattleEngine.fullPpMapFor(species.id),
            isShiny = isShiny
        )
    }

    fun setBattleMenu(menu: BattleMenu) {
        val b = _uiState.value.battle ?: return
        if (b.isBusy || b.finished) return
        sound.playSelect()
        _uiState.update { it.copy(battle = b.copy(menu = menu)) }
    }

    fun useMove(moveId: String) {
        val state = _uiState.value
        val battle = state.battle ?: return
        if (battle.isBusy || battle.finished) return
        val player = state.monsters.firstOrNull { it.uid == battle.playerUid } ?: return
        if (player.isFainted) return

        val chosenMove = if (moveId == GameCatalog.struggleMove.id) {
            GameCatalog.struggleMove
        } else {
            val def = GameCatalog.moves[moveId] ?: return
            val ppLeft = player.movePp[moveId] ?: def.maxPp
            if (ppLeft <= 0) {
                val allEmpty = player.movePp.values.all { it <= 0 }
                if (allEmpty) GameCatalog.struggleMove else {
                    showToast("Keine AP mehr für ${def.name}!")
                    return
                }
            } else def
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    battle = it.battle?.copy(
                        isBusy = true,
                        menu = BattleMenu.ROOT,
                        evolvedBanner = null
                    )
                )
            }

            val enemy = battle.enemy
            val playerEffSpd = if (player.status == StatusCondition.PARALYZE) player.speed * 0.5f else player.speed.toFloat()
            val enemyEffSpd = if (enemy.status == StatusCondition.PARALYZE) enemy.speed * 0.5f else enemy.speed.toFloat()
            val playerFirst = playerEffSpd >= enemyEffSpd

            if (playerFirst) {
                val ended = performPlayerMove(chosenMove)
                if (!ended) {
                    delay(420)
                    val enemyEnded = performEnemyTurn()
                    if (!enemyEnded) applyEndOfTurnStatus()
                }
            } else {
                val playerEnded = performEnemyTurn()
                if (!playerEnded) {
                    delay(420)
                    val enemyEnded = performPlayerMove(chosenMove)
                    if (!enemyEnded) applyEndOfTurnStatus()
                }
            }
        }
    }

    private suspend fun performPlayerMove(move: MoveDef): Boolean {
        val state = _uiState.value
        val battle = state.battle ?: return false
        val player = state.monsters.firstOrNull { it.uid == battle.playerUid } ?: return false
        val enemy = battle.enemy

        // Check Sleep
        if (player.status == StatusCondition.SLEEP) {
            if (battle.playerSleepTurns > 0) {
                _uiState.update {
                    it.copy(
                        battle = it.battle?.copy(
                            playerSleepTurns = it.battle.playerSleepTurns - 1,
                            message = "${player.displayName} schläft tief und fest…"
                        )
                    )
                }
                delay(700)
                return false
            } else {
                val awake = player.copy(status = StatusCondition.NONE)
                _uiState.update {
                    it.copy(
                        monsters = it.monsters.map { m -> if (m.uid == awake.uid) awake else m },
                        battle = it.battle?.copy(message = "${player.displayName} wacht auf!")
                    )
                }
                repository.saveMonster(awake)
                delay(520)
            }
        }

        // Check Paralysis skip
        if (player.status == StatusCondition.PARALYZE && Random.nextFloat() < 0.25f) {
            _uiState.update {
                it.copy(battle = it.battle?.copy(message = "${player.displayName} ist paralysiert und kann sich nicht bewegen!"))
            }
            delay(700)
            return false
        }

        // Decrement AP (PP)
        val curPlayer = _uiState.value.monsters.firstOrNull { it.uid == battle.playerUid } ?: return false
        val updatedPlayer = if (move.id != GameCatalog.struggleMove.id) {
            val newPp = ((curPlayer.movePp[move.id] ?: move.maxPp) - 1).coerceAtLeast(0)
            curPlayer.copy(movePp = curPlayer.movePp + (move.id to newPp))
        } else curPlayer
        repository.saveMonster(updatedPlayer)

        // Status / Buff move handling
        if (move.category == MoveCategory.STATUS) {
            sound.playHeal()
            val curBattle = _uiState.value.battle ?: return false
            var newBattle = curBattle
            var newMon = updatedPlayer
            var msg = "${updatedPlayer.displayName} setzt ${move.name} ein!"

            when {
                move.statusEffect != null -> {
                    if (enemy.status != StatusCondition.NONE) {
                        msg += " Doch es hat keine Wirkung…"
                    } else if (Random.nextInt(100) < move.accuracy) {
                        val sleepTurns = if (move.statusEffect == StatusCondition.SLEEP) Random.nextInt(1, 3) else 0
                        newBattle = newBattle.copy(
                            enemy = enemy.copy(status = move.statusEffect),
                            enemySleepTurns = sleepTurns
                        )
                        msg += " ${enemy.name} ist jetzt ${move.statusEffect.label.lowercase()}!"
                    } else {
                        msg += " Daneben!"
                    }
                }
                move.statBuff == StatBuff.ATK_UP -> {
                    newBattle = newBattle.copy(playerAtkStage = (curBattle.playerAtkStage + 1).coerceAtMost(3))
                    msg += " Angriff steigt!"
                }
                move.statBuff == StatBuff.ATK_UP_2 -> {
                    newBattle = newBattle.copy(playerAtkStage = (curBattle.playerAtkStage + 2).coerceAtMost(3))
                    msg += " Angriff steigt stark!"
                }
                move.statBuff == StatBuff.DEF_UP -> {
                    newBattle = newBattle.copy(playerDefStage = (curBattle.playerDefStage + 1).coerceAtMost(3))
                    msg += " Verteidigung steigt!"
                }
                move.statBuff == StatBuff.DEF_UP_2 -> {
                    newBattle = newBattle.copy(playerDefStage = (curBattle.playerDefStage + 2).coerceAtMost(3))
                    msg += " Verteidigung steigt stark!"
                }
                move.statBuff == StatBuff.ENEMY_ATK_DOWN -> {
                    newBattle = newBattle.copy(enemyAtkStage = (curBattle.enemyAtkStage - 1).coerceAtLeast(-3))
                    msg += " Angriff von ${enemy.name} sinkt!"
                }
                move.statBuff == StatBuff.ENEMY_DEF_DOWN -> {
                    newBattle = newBattle.copy(enemyDefStage = (curBattle.enemyDefStage - 1).coerceAtLeast(-3))
                    msg += " Verteidigung von ${enemy.name} sinkt!"
                }
                move.statBuff == StatBuff.HEAL_SELF -> {
                    val heal = (updatedPlayer.maxHp / 2).coerceAtLeast(10)
                    newMon = updatedPlayer.copy(currentHp = (updatedPlayer.currentHp + heal).coerceAtMost(updatedPlayer.maxHp))
                    msg += " +$heal KP geheilt!"
                    repository.saveMonster(newMon)
                }
                else -> Unit
            }

            _uiState.update {
                it.copy(
                    monsters = it.monsters.map { m -> if (m.uid == newMon.uid) newMon else m },
                    battle = newBattle.copy(
                        animEvent = BattleAnimEvent.HEAL_SPARKLE,
                        animCounter = newBattle.animCounter + 1,
                        message = msg
                    )
                )
            }
            delay(760)
            _uiState.update { it.copy(battle = it.battle?.copy(isBusy = false, animEvent = BattleAnimEvent.NONE)) }
            return false
        }

        // Damaging attack
        val curBattle = _uiState.value.battle ?: return false
        val result = BattleEngine.calculateDamage(
            updatedPlayer,
            enemy,
            move,
            curBattle.weather,
            curBattle.playerAtkStage,
            curBattle.enemyDefStage
        )
        if (result.missed) {
            sound.playBump()
            _uiState.update {
                it.copy(
                    monsters = it.monsters.map { m -> if (m.uid == updatedPlayer.uid) updatedPlayer else m },
                    battle = it.battle?.copy(message = "${updatedPlayer.displayName} setzt ${move.name} ein!${result.feedbackText}")
                )
            }
            delay(720)
            _uiState.update { it.copy(battle = it.battle?.copy(isBusy = false, animEvent = BattleAnimEvent.NONE)) }
            return false
        }

        val newEnemyHp = (enemy.currentHp - result.damage).coerceAtLeast(0)
        val effValue = move.type.effectivenessAgainst(enemy.type)
        if (effValue > 1f || result.isCrit) sound.playSuperEffective() else sound.playAttack()

        val nextEnemyStatus = result.appliedStatus ?: enemy.status
        val nextEnemySleep = if (result.appliedStatus == StatusCondition.SLEEP) Random.nextInt(1, 3) else curBattle.enemySleepTurns

        _uiState.update {
            it.copy(
                monsters = it.monsters.map { m -> if (m.uid == updatedPlayer.uid) updatedPlayer else m },
                battle = it.battle?.copy(
                    enemy = enemy.copy(currentHp = newEnemyHp, status = nextEnemyStatus),
                    enemySleepTurns = nextEnemySleep,
                    animEvent = BattleAnimEvent.PLAYER_ATTACK,
                    animEffectType = move.type,
                    animCounter = it.battle.animCounter + 1,
                    enemyHitFlash = true,
                    message = "${updatedPlayer.displayName} setzt ${move.name} ein! (-${result.damage} KP)${result.feedbackText}"
                )
            )
        }
        delay(240)
        _uiState.update { it.copy(battle = it.battle?.copy(enemyHitFlash = false)) }
        delay(540)

        if (newEnemyHp <= 0) {
            handleEnemyDefeated()
            return true
        }
        _uiState.update { it.copy(battle = it.battle?.copy(isBusy = false, animEvent = BattleAnimEvent.NONE)) }
        return false
    }

    private suspend fun performEnemyTurn(): Boolean {
        val state = _uiState.value
        val battle = state.battle ?: return false
        val player = state.monsters.firstOrNull { it.uid == battle.playerUid } ?: return false
        val enemy = battle.enemy

        if (enemy.status == StatusCondition.SLEEP) {
            if (battle.enemySleepTurns > 0) {
                _uiState.update {
                    it.copy(
                        battle = it.battle?.copy(
                            enemySleepTurns = it.battle.enemySleepTurns - 1,
                            message = "${enemy.name} schläft…"
                        )
                    )
                }
                delay(650)
                return false
            } else {
                _uiState.update {
                    it.copy(
                        battle = it.battle?.copy(
                            enemy = enemy.copy(status = StatusCondition.NONE),
                            message = "${enemy.name} wacht auf!"
                        )
                    )
                }
                delay(500)
            }
        }

        if (enemy.status == StatusCondition.PARALYZE && Random.nextFloat() < 0.25f) {
            _uiState.update {
                it.copy(battle = it.battle?.copy(message = "${enemy.name} ist paralysiert!"))
            }
            delay(650)
            return false
        }

        val sp = GameCatalog.species[enemy.speciesId] ?: return false
        val moveId = sp.moves.randomOrNull() ?: "tackle"
        val move = GameCatalog.moves[moveId] ?: GameCatalog.moves.getValue("tackle")

        if (move.category == MoveCategory.STATUS) {
            _uiState.update {
                it.copy(
                    battle = it.battle?.copy(
                        enemy = enemy,
                        enemyAtkStage = if (move.statBuff == StatBuff.ATK_UP_2) (it.battle.enemyAtkStage + 2).coerceAtMost(3) else it.battle.enemyAtkStage,
                        playerAtkStage = if (move.statBuff == StatBuff.ENEMY_ATK_DOWN) (it.battle.playerAtkStage - 1).coerceAtLeast(-3) else it.battle.playerAtkStage,
                        message = "${enemy.name} nutzt ${move.name}!"
                    )
                )
            }
            delay(650)
            return false
        }

        val curBattle = _uiState.value.battle ?: return false
        val result = BattleEngine.calculateDamage(
            enemy,
            player,
            move,
            curBattle.weather,
            curBattle.enemyAtkStage,
            curBattle.playerDefStage
        )
        if (result.missed) {
            sound.playStep()
            _uiState.update {
                it.copy(battle = it.battle?.copy(message = "${enemy.name} greift mit ${move.name} an – Daneben!"))
            }
            delay(650)
            return false
        }

        val newPlayerHp = (player.currentHp - result.damage).coerceAtLeast(0)
        val nextPlayerStatus = result.appliedStatus ?: player.status
        val updatedPlayer = player.copy(currentHp = newPlayerHp, status = nextPlayerStatus)
        if (result.isCrit) sound.playSuperEffective() else sound.playAttack()

        _uiState.update {
            it.copy(
                monsters = it.monsters.map { m -> if (m.uid == updatedPlayer.uid) updatedPlayer else m },
                battle = it.battle?.copy(
                    animEvent = BattleAnimEvent.ENEMY_ATTACK,
                    animEffectType = move.type,
                    animCounter = it.battle.animCounter + 1,
                    playerHitFlash = true,
                    playerSleepTurns = if (result.appliedStatus == StatusCondition.SLEEP) Random.nextInt(1, 3) else it.battle.playerSleepTurns,
                    message = "${enemy.name} greift mit ${move.name} an! (-${result.damage} KP)${result.feedbackText}"
                )
            )
        }
        repository.saveMonster(updatedPlayer)
        delay(240)
        _uiState.update { it.copy(battle = it.battle?.copy(playerHitFlash = false)) }
        delay(540)

        if (newPlayerHp <= 0) {
            return handlePlayerFainted(player)
        }
        return false
    }

    private suspend fun applyEndOfTurnStatus() {
        val state = _uiState.value
        val battle = state.battle ?: return
        if (battle.finished) return

        var player = state.monsters.firstOrNull { it.uid == battle.playerUid } ?: return
        var enemy = battle.enemy
        val notes = mutableListOf<String>()

        if (player.status == StatusCondition.BURN || player.status == StatusCondition.POISON) {
            val dot = (player.maxHp / 8).coerceAtLeast(3)
            player = player.copy(currentHp = (player.currentHp - dot).coerceAtLeast(0))
            notes += "${player.displayName} erleidet $dot KP (${player.status.shortTag})!"
            repository.saveMonster(player)
        }
        if (enemy.status == StatusCondition.BURN || enemy.status == StatusCondition.POISON) {
            val dot = (enemy.maxHp / 8).coerceAtLeast(3)
            enemy = enemy.copy(currentHp = (enemy.currentHp - dot).coerceAtLeast(0))
            notes += "${enemy.name} erleidet $dot KP (${enemy.status.shortTag})!"
        }

        if (notes.isEmpty()) {
            _uiState.update { it.copy(battle = it.battle?.copy(isBusy = false, animEvent = BattleAnimEvent.NONE)) }
            return
        }

        _uiState.update {
            it.copy(
                monsters = it.monsters.map { m -> if (m.uid == player.uid) player else m },
                battle = it.battle?.copy(enemy = enemy, message = notes.joinToString(" "))
            )
        }
        delay(650)

        if (enemy.currentHp <= 0) {
            handleEnemyDefeated()
            return
        }
        if (player.currentHp <= 0) {
            handlePlayerFainted(player)
            return
        }
        _uiState.update { it.copy(battle = it.battle?.copy(isBusy = false, animEvent = BattleAnimEvent.NONE)) }
    }

    private fun handlePlayerFainted(player: MonsterInstance): Boolean {
        val nextAlive = _uiState.value.team.firstOrNull { !it.isFainted && it.uid != player.uid }
        if (nextAlive != null) {
            _uiState.update {
                it.copy(
                    battle = it.battle?.copy(
                        playerUid = nextAlive.uid,
                        isBusy = false,
                        animEvent = BattleAnimEvent.NONE,
                        menu = BattleMenu.ROOT,
                        playerAtkStage = 0,
                        playerDefStage = 0,
                        message = "${player.displayName} wurde besiegt! Los, ${nextAlive.displayName}!"
                    )
                )
            }
        } else {
            val lostCoins = (_uiState.value.save.coins * 0.1f).toInt().coerceAtLeast(0)
            val recoveredSave = _uiState.value.save.copy(
                mapX = 3,
                mapY = 19,
                facing = Direction.UP,
                coins = (_uiState.value.save.coins - lostCoins).coerceAtLeast(0)
            )
            _uiState.update {
                it.copy(
                    save = recoveredSave,
                    followerX = 3,
                    followerY = 20,
                    battle = it.battle?.copy(
                        isBusy = false,
                        finished = true,
                        playerWon = false,
                        animEvent = BattleAnimEvent.NONE,
                        message = "Dein Team ist erschöpft! Zurück im Heil-Zentrum…"
                    )
                )
            }
            persistPlayerSaveAsync(recoveredSave)
        }
        return true
    }

    private suspend fun handleEnemyDefeated() {
        val state = _uiState.value
        val battle = state.battle ?: return
        val enemy = battle.enemy
        val activeMon = state.monsters.firstOrNull { it.uid == battle.playerUid } ?: return

        val streakBonusXp = (1.0f + (state.winStreak.coerceAtMost(5) * 0.10f))
        val xpMultiplier = (if (state.save.vipPassOwned) 1.5f else 1.0f) *
            (if (state.save.expBoosterOwned) 1.5f else 1.0f) *
            streakBonusXp
        val baseXp = enemy.level * when {
            battle.isTowerBattle -> 48
            battle.isWild -> 30
            else -> 44
        }
        val xpGain = (baseXp * xpMultiplier).toInt()
        val shareXp = (xpGain * (if (state.save.expBoosterOwned) 0.50f else 0.35f)).toInt().coerceAtLeast(8)
        // Gold reduced sharply (~80% lower) so coins are scarce & valuable!
        val coinMultiplier = if (state.save.vipPassOwned) 2.0f else 1.0f
        val coinGain = ((enemy.level * 5).coerceAtLeast(8) * coinMultiplier).toInt()

        val mainEvo = BattleEngine.applyXpAndEvolution(activeMon, xpGain)
        var evolvedBanner = mainEvo.evolutionMessage

        // Authentic XP-Share (EP-Teiler) for all other living monsters in the active team!
        val updatedMonsters = state.monsters.map { mon ->
            when {
                mon.uid == activeMon.uid -> mainEvo.updated
                mon.slotIndex in 0 until MAX_TEAM_SIZE && !mon.isFainted -> {
                    val res = BattleEngine.applyXpAndEvolution(mon, shareXp)
                    if (evolvedBanner == null && res.evolutionMessage != null) evolvedBanner = res.evolutionMessage
                    res.updated
                }
                else -> mon
            }
        }
        repository.saveAllMonsters(updatedMonsters)

        val msgSb = StringBuilder("${enemy.name} besiegt! +$xpGain EP (+$shareXp EP-Teiler)")
        if (mainEvo.leveledUp) {
            msgSb.append(" • Level ${mainEvo.updated.level}!")
            sound.playVictory()
        } else {
            sound.playCaught()
        }
        if (evolvedBanner != null) msgSb.append("\n$evolvedBanner")

        _uiState.update {
            it.copy(
                monsters = updatedMonsters,
                battle = it.battle?.copy(
                    animEvent = if (mainEvo.leveledUp) BattleAnimEvent.LEVEL_UP else BattleAnimEvent.NONE,
                    evolvedBanner = evolvedBanner,
                    message = msgSb.toString()
                )
            )
        }
        delay(if (evolvedBanner != null) 1400 else 850)

        val nextTrainerEnemy = battle.trainerTeamRemaining.firstOrNull()
        if (!battle.isWild && nextTrainerEnemy != null) {
            _uiState.update {
                it.copy(
                    battle = it.battle?.copy(
                        enemy = nextTrainerEnemy,
                        trainerTeamRemaining = battle.trainerTeamRemaining.drop(1),
                        enemyAtkStage = 0,
                        enemyDefStage = 0,
                        enemySleepTurns = 0,
                        isBusy = false,
                        animEvent = BattleAnimEvent.NONE,
                        menu = BattleMenu.ROOT,
                        message = "${battle.trainer?.name} ruft ${nextTrainerEnemy.name} (Lv. ${nextTrainerEnemy.level})!"
                    )
                )
            }
            return
        }

        var updatedSave = _uiState.value.save
        val newStreak = _uiState.value.winStreak + 1
        val nextTowerFloor = if (battle.isTowerBattle) _uiState.value.towerFloor + 1 else _uiState.value.towerFloor
        val baseCoins = when {
            battle.isTowerBattle -> (battle.towerFloor * 14).coerceIn(15, 140)
            battle.isWild -> coinGain
            else -> (battle.trainer?.rewardCoins ?: coinGain)
        }
        val totalCoins = if (!battle.isWild && updatedSave.vipPassOwned) baseCoins * 2 else baseCoins
        updatedSave = updatedSave.copy(coins = updatedSave.coins + totalCoins)

        val endMessage = when {
            battle.isTowerBattle -> {
                sound.playVictory()
                "⚡ Turm-Etage ${battle.towerFloor} bezwungen! +$totalCoins M • Serie ×$newStreak • Weiter zu Etage $nextTowerFloor!"
            }
            battle.isWild -> {
                "Sieg! +$totalCoins Münzen • Serie ×$newStreak"
            }
            else -> {
                val tr = battle.trainer
                if (tr != null) {
                    updatedSave = updatedSave.copy(defeatedTrainers = updatedSave.defeatedTrainers + tr.id)
                }
                when (tr?.id) {
                    "timo" -> updatedSave = updatedSave.copy(trainerTimoDefeated = true)
                    "rival" -> updatedSave = updatedSave.copy(rivalDefeated = true)
                    "mira" -> updatedSave = updatedSave.copy(arenaMiraDefeated = true)
                    "flora" -> updatedSave = updatedSave.copy(arenaWaldDefeated = true)
                    "kai" -> updatedSave = updatedSave.copy(arenaKaiDefeated = true)
                    "viktor" -> updatedSave = updatedSave.copy(arenaGeistDefeated = true)
                    "leon" -> updatedSave = updatedSave.copy(trainerLeonDefeated = true)
                    "sora" -> updatedSave = updatedSave.copy(arenaSoraDefeated = true)
                    "champion" -> updatedSave = updatedSave.copy(
                        championDefeated = true,
                        hallOfFameCount = updatedSave.hallOfFameCount + 1
                    )
                    "welten_champ" -> updatedSave = updatedSave.copy(
                        hallOfFameCount = updatedSave.hallOfFameCount + 1
                    )
                }
                sound.playVictory()
                "${tr?.name}: „${tr?.defeatLine}“"
            }
        }

        repository.savePlayerState(updatedSave)
        _uiState.update {
            it.copy(
                save = updatedSave,
                winStreak = newStreak,
                towerFloor = nextTowerFloor,
                battle = it.battle?.copy(
                    isBusy = false,
                    finished = true,
                    playerWon = true,
                    animEvent = BattleAnimEvent.NONE,
                    message = endMessage
                )
            )
        }
    }

    fun useBattleItem(itemId: String) {
        val state = _uiState.value
        val battle = state.battle ?: return
        if (battle.isBusy || battle.finished) return
        val item = GameCatalog.itemsById[itemId] ?: return
        val qty = state.bag[itemId] ?: 0
        if (qty <= 0) {
            showToast("Keine ${item.name} im Beutel!")
            return
        }

        viewModelScope.launch {
            when (item.category) {
                ItemCategory.BALL -> {
                    if (!battle.isWild) {
                        sound.playBump()
                        _uiState.update {
                            it.copy(
                                battle = it.battle?.copy(
                                    menu = BattleMenu.ROOT,
                                    message = "Du kannst kein Monster eines Trainers fangen!"
                                )
                            )
                        }
                        return@launch
                    }
                    throwBall(itemId, item.name, item.catchMultiplier)
                }
                ItemCategory.HEAL -> {
                    val active = state.monsters.firstOrNull { it.uid == battle.playerUid } ?: return@launch
                    if (active.currentHp >= active.maxHp) {
                        showToast("${active.displayName} hat bereits volle KP!")
                        return@launch
                    }
                    sound.playHeal()
                    val newQty = qty - 1
                    val healed = active.copy(currentHp = (active.currentHp + item.value).coerceAtMost(active.maxHp))
                    _uiState.update {
                        it.copy(
                            monsters = it.monsters.map { m -> if (m.uid == healed.uid) healed else m },
                            bag = it.bag + (itemId to newQty),
                            battle = it.battle?.copy(
                                isBusy = true,
                                menu = BattleMenu.ROOT,
                                animEvent = BattleAnimEvent.HEAL_SPARKLE,
                                animCounter = it.battle.animCounter + 1,
                                message = "${item.name} eingesetzt! ${active.displayName} erholt sich."
                            )
                        )
                    }
                    repository.saveMonster(healed)
                    repository.setBagQuantity(itemId, newQty)
                    delay(750)
                    val ended = performEnemyTurn()
                    if (!ended) applyEndOfTurnStatus()
                }
                ItemCategory.STATUS_HEAL -> {
                    val active = state.monsters.firstOrNull { it.uid == battle.playerUid } ?: return@launch
                    if (active.status == StatusCondition.NONE) {
                        showToast("${active.displayName} ist gar nicht beeinträchtigt!")
                        return@launch
                    }
                    sound.playHeal()
                    val newQty = qty - 1
                    val cured = active.copy(status = StatusCondition.NONE)
                    _uiState.update {
                        it.copy(
                            monsters = it.monsters.map { m -> if (m.uid == cured.uid) cured else m },
                            bag = it.bag + (itemId to newQty),
                            battle = it.battle?.copy(
                                isBusy = true,
                                menu = BattleMenu.ROOT,
                                message = "${item.name}! ${active.displayName} ist wieder fit!"
                            )
                        )
                    }
                    repository.saveMonster(cured)
                    repository.setBagQuantity(itemId, newQty)
                    delay(700)
                    val ended = performEnemyTurn()
                    if (!ended) applyEndOfTurnStatus()
                }
                ItemCategory.PP_RESTORE -> {
                    val active = state.monsters.firstOrNull { it.uid == battle.playerUid } ?: return@launch
                    sound.playHeal()
                    val newQty = qty - 1
                    val restored = active.copy(movePp = BattleEngine.fullPpMapFor(active.speciesId))
                    _uiState.update {
                        it.copy(
                            monsters = it.monsters.map { m -> if (m.uid == restored.uid) restored else m },
                            bag = it.bag + (itemId to newQty),
                            battle = it.battle?.copy(
                                isBusy = true,
                                menu = BattleMenu.ROOT,
                                message = "Alle AP von ${active.displayName} wurden wiederhergestellt!"
                            )
                        )
                    }
                    repository.saveMonster(restored)
                    repository.setBagQuantity(itemId, newQty)
                    delay(700)
                    val ended = performEnemyTurn()
                    if (!ended) applyEndOfTurnStatus()
                }
                ItemCategory.REVIVE -> {
                    val fainted = state.team.firstOrNull { it.isFainted }
                    if (fainted == null) {
                        showToast("Kein besiegtes Monster im Team!")
                        return@launch
                    }
                    sound.playHeal()
                    val newQty = qty - 1
                    val revived = fainted.copy(currentHp = (fainted.maxHp / 2).coerceAtLeast(1), status = StatusCondition.NONE)
                    _uiState.update {
                        it.copy(
                            monsters = it.monsters.map { m -> if (m.uid == revived.uid) revived else m },
                            bag = it.bag + (itemId to newQty),
                            battle = it.battle?.copy(
                                isBusy = true,
                                menu = BattleMenu.ROOT,
                                message = "${revived.displayName} wurde mit ${item.name} wiederbelebt!"
                            )
                        )
                    }
                    repository.saveMonster(revived)
                    repository.setBagQuantity(itemId, newQty)
                    delay(750)
                    val ended = performEnemyTurn()
                    if (!ended) applyEndOfTurnStatus()
                }
                ItemCategory.LEVEL_UP -> {
                    val active = state.monsters.firstOrNull { it.uid == battle.playerUid } ?: return@launch
                    if (active.level >= GameCatalog.MAX_LEVEL) {
                        showToast("${active.displayName} ist bereits auf Level ${GameCatalog.MAX_LEVEL}!")
                        return@launch
                    }
                    var cur = active
                    var evoMsg: String? = null
                    repeat(item.value.coerceAtLeast(1)) {
                        if (cur.level < GameCatalog.MAX_LEVEL) {
                            val step = BattleEngine.applyOneLevelUp(cur)
                            cur = step.updated
                            if (step.evolutionMessage != null) evoMsg = step.evolutionMessage
                        }
                    }
                    val newQty = qty - 1
                    sound.playVictory()
                    _uiState.update {
                        it.copy(
                            monsters = it.monsters.map { m -> if (m.uid == cur.uid) cur else m },
                            bag = it.bag + (itemId to newQty),
                            battle = it.battle?.copy(
                                isBusy = true,
                                menu = BattleMenu.ROOT,
                                animEvent = BattleAnimEvent.LEVEL_UP,
                                evolvedBanner = evoMsg,
                                message = evoMsg ?: "${cur.displayName} erreicht Level ${cur.level}!"
                            )
                        )
                    }
                    repository.saveMonster(cur)
                    repository.setBagQuantity(itemId, newQty)
                    delay(850)
                    _uiState.update { it.copy(battle = it.battle?.copy(isBusy = false, animEvent = BattleAnimEvent.NONE)) }
                }
                ItemCategory.REPEL, ItemCategory.ESCAPE -> {
                    showToast("Dieses Item kannst du auf der Karte einsetzen!")
                }
            }
        }
    }

    private suspend fun throwBall(itemId: String, ballName: String, multiplier: Float) {
        val state = _uiState.value
        val battle = state.battle ?: return
        val enemy = battle.enemy
        val species = GameCatalog.species.getValue(enemy.speciesId)
        val newQty = (state.bag[itemId] ?: 1) - 1

        sound.playBallThrow()
        _uiState.update {
            it.copy(
                bag = it.bag + (itemId to newQty),
                battle = it.battle?.copy(
                    isBusy = true,
                    menu = BattleMenu.ROOT,
                    animEvent = BattleAnimEvent.BALL_THROW,
                    animCounter = it.battle.animCounter + 1,
                    enemyHiddenInBall = false,
                    message = "Du wirfst einen $ballName!"
                )
            )
        }
        repository.setBagQuantity(itemId, newQty)
        delay(620)

        _uiState.update {
            it.copy(
                battle = it.battle?.copy(
                    animEvent = BattleAnimEvent.BALL_SHAKE,
                    enemyHiddenInBall = true,
                    message = "Der Ball wackelt…"
                )
            )
        }
        delay(850)

        // Authentic status bonus for catching! Sleeping/Paralyzed/Burned/Poisoned monsters are easier to catch.
        val statusBonus = when (enemy.status) {
            StatusCondition.SLEEP -> 1.6f
            StatusCondition.PARALYZE, StatusCondition.BURN, StatusCondition.POISON -> 1.3f
            StatusCondition.NONE -> 1.0f
        }
        val caught = if (itemId == "meisterball") {
            true
        } else {
            val hpFactor = (1.15f - enemy.hpFraction * 0.72f).coerceIn(0.35f, 1.15f)
            val chance = (species.catchRate * multiplier * hpFactor * statusBonus).coerceIn(0.14f, 0.96f)
            Random.nextFloat() < chance
        }

        if (caught) {
            sound.playCaught()
            val currentMaxSlot = _uiState.value.monsters.maxOfOrNull { it.slotIndex } ?: -1
            val freeTeamSlot = (0 until MAX_TEAM_SIZE).firstOrNull { slot -> _uiState.value.monsters.none { it.slotIndex == slot } }
            val slot = freeTeamSlot ?: maxOf(MAX_TEAM_SIZE, currentMaxSlot + 1)

            val savedMon = enemy.copy(uid = 0L, slotIndex = slot)
            val newUid = repository.saveMonster(savedMon)
            val finalizedMon = savedMon.copy(uid = newUid)

            val updatedSave = _uiState.value.save.copy(
                caughtSpecies = _uiState.value.save.caughtSpecies + species.id,
                seenSpecies = _uiState.value.save.seenSpecies + species.id
            )
            repository.savePlayerState(updatedSave)

            val destText = if (slot < MAX_TEAM_SIZE) "in dein Team" else "in deine Box"
            _uiState.update {
                it.copy(
                    save = updatedSave,
                    monsters = it.monsters + finalizedMon,
                    battle = it.battle?.copy(
                        isBusy = false,
                        finished = true,
                        playerWon = true,
                        caught = true,
                        animEvent = BattleAnimEvent.BALL_CAUGHT,
                        enemyHiddenInBall = true,
                        message = "Hurra! ${if (enemy.isShiny) "★ Shiny " else ""}${enemy.name} wurde gefangen und $destText gelegt!"
                    )
                )
            }
        } else {
            sound.playBump()
            _uiState.update {
                it.copy(
                    battle = it.battle?.copy(
                        animEvent = BattleAnimEvent.BALL_ESCAPED,
                        enemyHiddenInBall = false,
                        message = "Oh nein! ${enemy.name} hat sich befreit!"
                    )
                )
            }
            delay(620)
            val ended = performEnemyTurn()
            if (!ended) applyEndOfTurnStatus()
        }
    }

    fun switchBattleMonster(targetUid: Long) {
        val state = _uiState.value
        val battle = state.battle ?: return
        if (battle.isBusy || battle.finished) return
        val target = state.team.firstOrNull { it.uid == targetUid } ?: return
        if (target.isFainted) {
            showToast("${target.displayName} ist besiegt!")
            return
        }
        if (target.uid == battle.playerUid) {
            setBattleMenu(BattleMenu.ROOT)
            return
        }
        sound.playSelect()
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    battle = it.battle?.copy(
                        playerUid = target.uid,
                        playerAtkStage = 0,
                        playerDefStage = 0,
                        isBusy = true,
                        menu = BattleMenu.ROOT,
                        message = "Los, ${target.displayName}!"
                    )
                )
            }
            delay(620)
            val ended = performEnemyTurn()
            if (!ended) applyEndOfTurnStatus()
        }
    }

    fun attemptRun() {
        val battle = _uiState.value.battle ?: return
        if (battle.isBusy || battle.finished) return
        if (!battle.isWild) {
            sound.playBump()
            _uiState.update {
                it.copy(
                    battle = it.battle?.copy(
                        menu = BattleMenu.ROOT,
                        message = "Vor einem Trainerkampf kannst du nicht fliehen!"
                    )
                )
            }
            return
        }
        sound.playStep()
        _uiState.update {
            it.copy(
                battle = it.battle?.copy(
                    finished = true,
                    playerWon = false,
                    message = "Du bist erfolgreich entkommen!"
                )
            )
        }
    }

    fun finishBattle() {
        val battle = _uiState.value.battle ?: return
        sound.playSelect()
        val defeatedChampion = !battle.isWild && battle.playerWon &&
            (battle.trainer?.id == "champion" || battle.trainer?.id == "welten_champ")
        val shouldHealAfterDefeat = !battle.playerWon && !battle.caught &&
            _uiState.value.team.all { it.isFainted }

        if (shouldHealAfterDefeat) {
            val healed = _uiState.value.monsters.map { m ->
                m.copy(
                    currentHp = m.maxHp,
                    status = StatusCondition.NONE,
                    movePp = BattleEngine.fullPpMapFor(m.speciesId)
                )
            }
            _uiState.update {
                it.copy(
                    monsters = healed,
                    screen = AppScreen.WORLD,
                    battle = null,
                    winStreak = 0,
                    overlay = UiOverlay.Dialog(
                        title = "Heil-Zentrum",
                        message = "Schwester Hanna hat dein Team komplett geheilt! Versuche es noch einmal."
                    )
                )
            }
            viewModelScope.launch { repository.saveAllMonsters(healed) }
        } else {
            _uiState.update {
                it.copy(
                    screen = AppScreen.WORLD,
                    battle = null,
                    winStreak = if (battle.playerWon || battle.caught) it.winStreak else 0,
                    overlay = if (defeatedChampion) UiOverlay.HallOfFame else null
                )
            }
        }
    }

    fun claimDailyBonus() {
        val state = _uiState.value
        val today = System.currentTimeMillis() / 86_400_000L
        if (state.save.lastDailyBonusDay == today) {
            showToast("Du hast deinen Tagesbonus heute schon abgeholt!")
            return
        }
        val isConsecutive = state.save.lastDailyBonusDay == today - 1L
        val newStreak = if (isConsecutive) state.save.dailyStreak + 1 else 1
        val rewardCoins = when {
            newStreak >= 7 -> 500
            newStreak >= 5 -> 380
            newStreak >= 3 -> 260
            newStreak == 2 -> 180
            else -> 120
        }
        val bonusCandy = if (newStreak % 5 == 0) 1 else 0
        val newBag = if (bonusCandy > 0) {
            state.bag + ("sonderbonbon" to ((state.bag["sonderbonbon"] ?: 0) + bonusCandy))
        } else state.bag
        val updatedSave = state.save.copy(
            coins = state.save.coins + rewardCoins,
            lastDailyBonusDay = today,
            dailyStreak = newStreak
        )
        sound.playVictory()
        _uiState.update {
            it.copy(
                save = updatedSave,
                bag = newBag,
                overlay = UiOverlay.Dialog(
                    title = "Tagesbonus (Tag $newStreak)!",
                    message = buildString {
                        append("+$rewardCoins Münzen gutgeschrieben!")
                        if (bonusCandy > 0) append("\nStreak-Bonus: +$bonusCandy× Sonderbonbon!")
                        append("\nTipp: Bei 10.000 Münzen wartet der legendäre Meisterball im Markt.")
                    }
                )
            )
        }
        viewModelScope.launch {
            repository.savePlayerState(updatedSave)
            if (bonusCandy > 0) {
                repository.setBagQuantity("sonderbonbon", newBag["sonderbonbon"] ?: 1)
            }
        }
    }

    fun buyStoreProduct(activity: Activity?, product: StoreProductDef) {
        val state = _uiState.value
        if (product.kind == StoreProductKind.VIP_PASS && state.save.vipPassOwned) {
            showToast("VIP-Trainer-Pass ist bereits aktiv!")
            return
        }
        if (product.kind == StoreProductKind.SHINY_CHARM && state.save.shinyCharmOwned) {
            showToast("Shiny-Amulett ist bereits aktiv!")
            return
        }
        if (product.kind == StoreProductKind.EXP_BOOSTER && state.save.expBoosterOwned) {
            showToast("EP-Teiler Pro ist bereits aktiv!")
            return
        }
        if (product.kind == StoreProductKind.STARTER_BUNDLE && state.save.starterBundleClaimed) {
            showToast("Drachen-Starterpaket wurde bereits abgeholt!")
            return
        }

        val launched = if (activity != null) billingManager.launchPurchase(activity, product.productId) else false
        if (!launched) {
            sound.playSelect()
            _uiState.update {
                it.copy(
                    overlay = UiOverlay.Dialog(
                        title = "Google Play Einrichtung",
                        message = "„${product.title}“ (${product.fallbackPriceEur}) wurde noch nicht über Google Play abgebucht.\n\n" +
                            "Damit du hier echtes Geld verdienst:\n" +
                            "1. Lade das App-Bundle (.aab) in deine Google Play Console hoch.\n" +
                            "2. Lege das In-App-Produkt mit der ID „${product.productId}“ an.\n" +
                            "3. Danach startet hier automatisch die echte Google-Play-Bezahlung!"
                    )
                )
            }
        }
    }

    fun restoreStorePurchases() {
        billingManager.restorePurchases()
        showToast("Google-Play-Käufe werden geprüft…")
    }

    private fun grantVerifiedPurchase(productId: String, purchaseToken: String) {
        val def = GameCatalog.storeProductsById[productId] ?: return
        val state = _uiState.value
        if (def.isConsumable && state.save.processedPurchaseTokens.contains(purchaseToken)) {
            return
        }

        sound.playVictory()
        var updatedSave = state.save.copy(
            processedPurchaseTokens = state.save.processedPurchaseTokens + purchaseToken
        )
        var updatedBag = state.bag
        val bagChanges = mutableListOf<Pair<String, Int>>()
        var newMonsterToSave: MonsterInstance? = null

        when (def.kind) {
            StoreProductKind.COINS -> {
                updatedSave = updatedSave.copy(coins = updatedSave.coins + def.coinAmount)
            }
            StoreProductKind.MASTER_BALL_PACK -> {
                val mb = (updatedBag["meisterball"] ?: 0) + 3
                val hp = (updatedBag["hypertrank"] ?: 0) + 5
                val sb = (updatedBag["sonderbonbon"] ?: 0) + 3
                bagChanges += listOf("meisterball" to mb, "hypertrank" to hp, "sonderbonbon" to sb)
                updatedBag = updatedBag + bagChanges.toMap()
            }
            StoreProductKind.VIP_PASS -> {
                updatedSave = updatedSave.copy(vipPassOwned = true)
            }
            StoreProductKind.SHINY_CHARM -> {
                updatedSave = updatedSave.copy(shinyCharmOwned = true)
            }
            StoreProductKind.EXP_BOOSTER -> {
                updatedSave = updatedSave.copy(expBoosterOwned = true)
            }
            StoreProductKind.STARTER_BUNDLE -> {
                if (!updatedSave.starterBundleClaimed) {
                    updatedSave = updatedSave.copy(
                        starterBundleClaimed = true,
                        caughtSpecies = updatedSave.caughtSpecies + "glumanda",
                        seenSpecies = updatedSave.seenSpecies + "glumanda"
                    )
                    val sup = (updatedBag["superball"] ?: 0) + 8
                    val gb = (updatedBag["goldbonbon"] ?: 0) + 2
                    bagChanges += listOf("superball" to sup, "goldbonbon" to gb)
                    updatedBag = updatedBag + bagChanges.toMap()
                    val sp = GameCatalog.species["glumanda"]
                    if (sp != null) {
                        val freeSlot = (0 until MAX_TEAM_SIZE).firstOrNull { slot -> state.monsters.none { it.slotIndex == slot } }
                            ?: maxOf(MAX_TEAM_SIZE, (state.monsters.maxOfOrNull { it.slotIndex } ?: 0) + 1)
                        val stats = GameCatalog.calculateStats(sp, 15, evolved = false)
                        newMonsterToSave = MonsterInstance(
                            uid = 0L,
                            speciesId = sp.id,
                            name = sp.name,
                            evolved = false,
                            type = sp.type,
                            level = 15,
                            xp = 0,
                            currentHp = stats.maxHp,
                            maxHp = stats.maxHp,
                            attack = stats.atk,
                            defense = stats.def,
                            speed = stats.spd,
                            slotIndex = freeSlot,
                            movePp = BattleEngine.fullPpMapFor(sp.id),
                            friendship = 90
                        )
                    }
                }
            }
        }

        _uiState.update {
            it.copy(
                save = updatedSave,
                bag = updatedBag,
                overlay = UiOverlay.Dialog(
                    title = "Vielen Dank!",
                    message = "„${def.title}“ wurde freigeschaltet!"
                )
            )
        }
        viewModelScope.launch {
            repository.savePlayerState(updatedSave)
            bagChanges.forEach { (id, qty) -> repository.setBagQuantity(id, qty) }
            newMonsterToSave?.let { m ->
                val uid = repository.saveMonster(m)
                _uiState.update { cur -> cur.copy(monsters = cur.monsters + m.copy(uid = uid)) }
            }
        }
    }

    private fun showToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastMessage = message) }
        toastJob = viewModelScope.launch {
            delay(2200)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }
}
