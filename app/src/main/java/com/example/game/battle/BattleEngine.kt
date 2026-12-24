package com.example.game.battle

import com.example.game.data.GameCatalog
import com.example.game.model.BattleWeather
import com.example.game.model.MonType
import com.example.game.model.MonsterInstance
import com.example.game.model.MoveDef
import com.example.game.model.StatusCondition
import kotlin.random.Random

object BattleEngine {

    data class DamageResult(
        val damage: Int,
        val feedbackText: String,
        val isCrit: Boolean,
        val missed: Boolean,
        val appliedStatus: StatusCondition?
    )

    data class EvolutionResult(
        val updated: MonsterInstance,
        val leveledUp: Boolean,
        val evolutionMessage: String?
    )

    fun stageMultiplier(stage: Int): Float {
        return when (stage.coerceIn(-3, 3)) {
            -3 -> 0.55f
            -2 -> 0.67f
            -1 -> 0.80f
            0 -> 1.00f
            1 -> 1.25f
            2 -> 1.50f
            3 -> 1.75f
            else -> 1.0f
        }
    }

    fun fullPpMapFor(speciesId: String): Map<String, Int> {
        val sp = GameCatalog.species[speciesId] ?: return emptyMap()
        return sp.moves.mapNotNull { id ->
            GameCatalog.moves[id]?.let { id to it.maxPp }
        }.toMap()
    }

    fun calculateDamage(
        attacker: MonsterInstance,
        defender: MonsterInstance,
        move: MoveDef,
        weather: BattleWeather,
        atkStage: Int,
        defStage: Int
    ): DamageResult {
        // Accuracy check
        if (move.accuracy < 100 && Random.nextInt(100) >= move.accuracy) {
            return DamageResult(0, " Daneben!", false, true, null)
        }

        val eff = move.type.effectivenessAgainst(defender.type)
        val stab = if (move.type == attacker.type) 1.20f else 1.0f
        val isCrit = Random.nextFloat() < 0.09f
        val critMult = if (isCrit) 1.50f else 1.0f
        val burnPenalty = if (attacker.status == StatusCondition.BURN) 0.72f else 1.0f
        val weatherMult = when (weather) {
            BattleWeather.SUN -> when (move.type) {
                MonType.FIRE -> 1.25f
                MonType.WATER -> 0.80f
                else -> 1.0f
            }
            BattleWeather.SNOW -> if (move.type == MonType.ICE) 1.25f else 1.0f
            BattleWeather.STORM -> if (move.type == MonType.ELECTRIC) 1.25f else 1.0f
            BattleWeather.CLEAR -> 1.0f
        }
        val atkVal = attacker.attack * stageMultiplier(atkStage) * burnPenalty
        val defVal = (defender.defense * stageMultiplier(defStage)).coerceAtLeast(1f)
        val variance = Random.nextFloat() * 0.16f + 0.92f
        val raw = ((atkVal / defVal) * move.power * 0.42f + 4f) * eff * stab * critMult * weatherMult * variance
        val dmg = raw.toInt().coerceAtLeast(2)

        val appliedStatus = if (
            move.statusEffect != null &&
            defender.status == StatusCondition.NONE &&
            Random.nextFloat() < move.statusChance
        ) {
            move.statusEffect
        } else {
            null
        }

        val text = buildString {
            if (eff >= 1.5f) append(" Sehr effektiv!")
            else if (eff <= 0.6f) append(" Nicht sehr effektiv…")
            if (isCrit) append(" Volltreffer!")
            if (weatherMult > 1.1f) append(" Wetter-Boost!")
            if (appliedStatus != null) append(" ${defender.displayName} ist ${appliedStatus.label.lowercase()}!")
        }
        return DamageResult(dmg, text, isCrit, false, appliedStatus)
    }

    fun applyXpAndEvolution(monster: MonsterInstance, xpGain: Int): EvolutionResult {
        var curSpeciesId = monster.speciesId
        var sp = GameCatalog.species.getValue(curSpeciesId)
        var newXp = monster.xp + xpGain
        var newLevel = monster.level
        var evolved = monster.evolved
        var leveledUp = false
        var evolutionMsg: String? = null
        var ppMap = monster.movePp

        while (newXp >= (newLevel * newLevel * 12 + newLevel * 10).coerceAtLeast(24) && newLevel < GameCatalog.MAX_LEVEL) {
            newXp -= (newLevel * newLevel * 12 + newLevel * 10).coerceAtLeast(24)
            newLevel++
            leveledUp = true

            // Check species-chain evolution (e.g., Glumanda -> Glutexo -> Glurak!)
            val chainTargetId = sp.evolveToSpeciesId
            if (chainTargetId != null && newLevel >= sp.evolveLevel) {
                val oldName = sp.name
                val targetSp = GameCatalog.species[chainTargetId]
                if (targetSp != null) {
                    curSpeciesId = targetSp.id
                    sp = targetSp
                    evolved = false
                    ppMap = fullPpMapFor(targetSp.id)
                    evolutionMsg = "$oldName entwickelt sich zu ${targetSp.name}!"
                }
            } else if (!evolved && sp.evolvedName != null && newLevel >= sp.evolveLevel) {
                evolved = true
                evolutionMsg = "${sp.name} hat sich zu ${sp.evolvedName} entwickelt!"
            }
        }

        val stats = GameCatalog.calculateStats(sp, newLevel, evolved)
        val newHp = if (leveledUp) {
            (monster.currentHp + (stats.maxHp - monster.maxHp)).coerceAtMost(stats.maxHp)
        } else {
            monster.currentHp
        }
        val displaySpeciesName = if (evolved && sp.evolvedName != null) sp.evolvedName else sp.name
        val updated = monster.copy(
            speciesId = curSpeciesId,
            name = displaySpeciesName ?: monster.name,
            type = sp.type,
            evolved = evolved,
            level = newLevel,
            xp = newXp,
            currentHp = newHp.coerceAtLeast(if (monster.isFainted) 0 else 1),
            maxHp = stats.maxHp,
            attack = stats.atk,
            defense = stats.def,
            speed = stats.spd,
            movePp = ppMap,
            friendship = (monster.friendship + if (leveledUp) 6 else 2).coerceAtMost(255)
        )
        return EvolutionResult(updated, leveledUp, evolutionMsg)
    }

    fun applyOneLevelUp(monster: MonsterInstance): EvolutionResult {
        val needed = (monster.level * monster.level * 12 + monster.level * 10).coerceAtLeast(24) - monster.xp
        return applyXpAndEvolution(monster, needed.coerceAtLeast(1))
    }
}
