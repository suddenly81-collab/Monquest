package com.example.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.data.GameCatalog
import com.example.game.model.BattleAnimEvent
import com.example.game.model.BattleMenu
import com.example.game.model.BattleState
import com.example.game.model.ItemCategory
import com.example.game.model.MonsterInstance
import com.example.game.ui.components.CaptureBallIcon
import com.example.game.ui.components.CreatureSprite
import com.example.game.ui.components.HpBar
import com.example.game.ui.components.RetroPanel
import com.example.game.ui.components.TypeBadge
import com.example.game.ui.components.XpBar
import com.example.ui.theme.MonAmberDeep
import com.example.ui.theme.MonCrimson
import com.example.ui.theme.MonEmerald
import com.example.ui.theme.MonGoldBright
import com.example.ui.theme.MonSapphire
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SlateInk
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun BattleScreen(
    battle: BattleState,
    team: List<MonsterInstance>,
    bag: Map<String, Int>,
    caughtSpecies: Set<String>,
    onSetMenu: (BattleMenu) -> Unit,
    onUseMove: (String) -> Unit,
    onUseItem: (String) -> Unit,
    onSwitchMonster: (Long) -> Unit,
    onRun: () -> Unit,
    onFinish: () -> Unit,
    winStreak: Int = 0
) {
    val haptics = LocalHapticFeedback.current
    val playerMon = team.firstOrNull { it.uid == battle.playerUid } ?: team.firstOrNull()
    val enemyMon = battle.enemy

    // Consume back press inside battle cleanly
    BackHandler {
        if (battle.finished) onFinish()
        else if (battle.menu != BattleMenu.ROOT) onSetMenu(BattleMenu.ROOT)
    }

    val playerLunge = remember { Animatable(0f) }
    val enemyLunge = remember { Animatable(0f) }
    val particleProgress = remember { Animatable(0f) }
    val ballRotation = remember { Animatable(0f) }

    LaunchedEffect(battle.animCounter, battle.animEvent) {
        when (battle.animEvent) {
            BattleAnimEvent.PLAYER_ATTACK -> {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                playerLunge.snapTo(0f)
                particleProgress.snapTo(0f)
                playerLunge.animateTo(44f, tween(130, easing = FastOutSlowInEasing))
                particleProgress.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
                playerLunge.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
            }
            BattleAnimEvent.ENEMY_ATTACK -> {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                enemyLunge.snapTo(0f)
                particleProgress.snapTo(0f)
                enemyLunge.animateTo(-44f, tween(130, easing = FastOutSlowInEasing))
                particleProgress.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
                enemyLunge.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
            }
            BattleAnimEvent.BALL_SHAKE -> {
                ballRotation.snapTo(0f)
                repeat(3) {
                    ballRotation.animateTo(22f, tween(110))
                    ballRotation.animateTo(-22f, tween(110))
                }
                ballRotation.animateTo(0f, tween(80))
            }
            BattleAnimEvent.BALL_CAUGHT -> {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                particleProgress.snapTo(0f)
                particleProgress.animateTo(1f, tween(520))
            }
            else -> {
                particleProgress.snapTo(0f)
            }
        }
    }

    val bgRes = if (battle.isArena) R.drawable.img_battle_arena else R.drawable.img_battle_meadow
    val previewPainter = if (LocalInspectionMode.current) painterResource(bgRes) else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateInk)
    ) {
        // Upper Battle Arena Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.59f)
        ) {
            AsyncImage(
                model = bgRes,
                contentDescription = stringResource(if (battle.isArena) R.string.cd_battle_arena else R.string.cd_battle_meadow),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to SlateInk.copy(alpha = 0.25f),
                            0.5f to Color.Transparent,
                            1f to SlateInk.copy(alpha = 0.45f)
                        )
                    )
            )

            // Enemy HUD card (Top Left)
            RetroPanel(
                backgroundColor = ParchmentLight.copy(alpha = 0.95f),
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(start = 14.dp, top = 10.dp)
                    .width(214.dp)
                    .align(Alignment.TopStart)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (caughtSpecies.contains(enemyMon.speciesId) && battle.isWild) {
                                CaptureBallIcon(modifier = Modifier.size(14.dp))
                            }
                            Text(
                                text = enemyMon.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = SlateInk,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "Lv.${enemyMon.level}",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp),
                            color = MonCrimson
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TypeBadge(enemyMon.type)
                        com.example.game.ui.components.StatusBadge(enemyMon.status)
                        if (enemyMon.isShiny) {
                            Text("★", color = MonGoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        HpBar(fraction = enemyMon.hpFraction, modifier = Modifier.weight(1f))
                    }
                    val enemySp = GameCatalog.species[enemyMon.speciesId]
                    val isEnemyLegendary = enemySp?.isLegendary == true
                    if (!battle.isWild && battle.trainer != null || battle.isTowerBattle || isEnemyLegendary || enemyMon.level >= 25 || winStreak >= 2 || battle.weather != com.example.game.model.BattleWeather.CLEAR) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (battle.isTowerBattle) {
                                Text(
                                    text = "TURM E${battle.towerFloor}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                                    color = MonCrimson
                                )
                            } else if (!battle.isWild && battle.trainer != null) {
                                Text(
                                    text = battle.trainer.name,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                    color = Color(0xFF5D4037)
                                )
                                repeat(battle.trainerTeamRemaining.size + 1) {
                                    CaptureBallIcon(modifier = Modifier.size(10.dp))
                                }
                            }
                            if (isEnemyLegendary) {
                                Text(
                                    text = "♛ LEG",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                                    color = MonAmberDeep
                                )
                            } else if (enemyMon.level >= 25) {
                                Text(
                                    text = "★ ALPHA",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                                    color = MonSapphire
                                )
                            }
                            com.example.game.ui.components.WeatherBadge(battle.weather)
                        }
                    }
                }
            }

            // Enemy Creature Sprite (Top-Right raised area — BIG & MAJESTIC!)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp, bottom = 26.dp)
                    .size(186.dp)
                    .offset { IntOffset(enemyLunge.value.roundToInt(), 0) }
            ) {
                if (!battle.enemyHiddenInBall) {
                    CreatureSprite(
                        speciesId = enemyMon.speciesId,
                        evolved = enemyMon.evolved,
                        isShiny = enemyMon.isShiny,
                        majestic = enemyMon.level >= 25 || battle.isTowerBattle || battle.isArena,
                        hitFlash = battle.enemyHitFlash,
                        animated = !battle.finished || battle.caught,
                        modifier = Modifier
                            .size(176.dp)
                            .alpha(if (enemyMon.isFainted && !battle.caught) 0.15f else 1f)
                    )
                } else {
                    CaptureBallIcon(
                        modifier = Modifier
                            .size(58.dp)
                            .rotate(ballRotation.value)
                            .scale(if (battle.caught) 1.12f else 1.0f)
                    )
                }
            }

            // Player Creature Sprite (Bottom-Left — BIG & MAJESTIC!)
            if (playerMon != null) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 6.dp, bottom = 6.dp)
                        .size(194.dp)
                        .offset { IntOffset(playerLunge.value.roundToInt(), 0) }
                ) {
                    CreatureSprite(
                        speciesId = playerMon.speciesId,
                        evolved = playerMon.evolved,
                        isShiny = playerMon.isShiny,
                        majestic = playerMon.level >= 25,
                        facingRight = true,
                        hitFlash = battle.playerHitFlash,
                        modifier = Modifier.size(184.dp)
                    )
                }

                // Player HUD Card (Bottom-Right)
                RetroPanel(
                    backgroundColor = ParchmentLight.copy(alpha = 0.95f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 14.dp, bottom = 16.dp)
                        .width(222.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = (if (playerMon.isShiny) "★ " else "") + playerMon.displayName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = SlateInk,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Lv.${playerMon.level}",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 10.sp),
                                color = MonSapphire
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            TypeBadge(playerMon.type)
                            com.example.game.ui.components.StatusBadge(playerMon.status)
                            HpBar(fraction = playerMon.hpFraction, modifier = Modifier.weight(1f))
                        }
                        if (battle.playerAtkStage != 0 || battle.playerDefStage != 0) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (battle.playerAtkStage != 0) {
                                    Text(
                                        text = "ANG ${if (battle.playerAtkStage > 0) "+" else ""}${battle.playerAtkStage}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                                        color = if (battle.playerAtkStage > 0) MonEmerald else MonCrimson
                                    )
                                }
                                if (battle.playerDefStage != 0) {
                                    Text(
                                        text = "VER ${if (battle.playerDefStage > 0) "+" else ""}${battle.playerDefStage}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                                        color = if (battle.playerDefStage > 0) MonSapphire else MonCrimson
                                    )
                                }
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "EP",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                color = MonSapphire
                            )
                            XpBar(
                                fraction = playerMon.xpFraction,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 6.dp)
                            )
                            Text(
                                text = "${playerMon.currentHp}/${playerMon.maxHp}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = SlateInk
                            )
                        }
                    }
                }
            }

            // Elemental Particle Burst Layer
            if (particleProgress.value > 0f && particleProgress.value < 1f) {
                val p = particleProgress.value
                val burstColor = if (battle.animEvent == BattleAnimEvent.BALL_CAUGHT) MonGoldBright else battle.animEffectType.color
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val target = if (battle.animEvent == BattleAnimEvent.ENEMY_ATTACK) {
                        Offset(size.width * 0.24f, size.height * 0.72f)
                    } else {
                        Offset(size.width * 0.76f, size.height * 0.42f)
                    }
                    val count = 12
                    for (i in 0 until count) {
                        val angle = (i * (360f / count)) * PI / 180.0
                        val dist = p * size.minDimension * 0.22f
                        val cx = target.x + (cos(angle) * dist).toFloat()
                        val cy = target.y + (sin(angle) * dist).toFloat()
                        drawCircle(
                            color = burstColor.copy(alpha = (1f - p).coerceIn(0f, 1f)),
                            radius = (1f - p * 0.5f) * 18f,
                            center = Offset(cx, cy)
                        )
                    }
                }
            }

            // Evolution Celebration Banner
            androidx.compose.animation.AnimatedVisibility(
                visible = battle.evolvedBanner != null,
                enter = fadeIn() + scaleIn(),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(20.dp)
            ) {
                Surface(
                    color = MonAmberDeep,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(3.dp, MonGoldBright),
                    shadowElevation = 12.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MonGoldBright)
                        Text(
                            text = battle.evolvedBanner.orEmpty(),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Lower Battle Command Deck
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.43f)
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF192227), Color(0xFF101619)))
                )
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // Classic battle narration box
            Surface(
                color = ParchmentLight,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.5.dp, MonGoldBright),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.38f)
            ) {
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = battle.message,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        color = SlateInk,
                        maxLines = 3
                    )
                }
            }

            // Action area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.62f)
            ) {
                if (battle.finished) {
                    Button(
                        onClick = onFinish,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (battle.playerWon) MonEmerald else MonCrimson,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .align(Alignment.Center)
                            .testTag("battle_continue_button")
                    ) {
                        Text(
                            text = if (battle.caught) "Zurück zur Karte (Gefangen!)" else "Weiter",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                } else {
                    when (battle.menu) {
                        BattleMenu.ROOT -> {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                ) {
                                    BattleCommandTile(
                                        label = stringResource(R.string.action_fight),
                                        icon = Icons.Rounded.FlashOn,
                                        color = MonCrimson,
                                        enabled = !battle.isBusy,
                                        testTag = "battle_menu_fight",
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        onClick = { onSetMenu(BattleMenu.MOVES) }
                                    )
                                    BattleCommandTile(
                                        label = stringResource(R.string.action_bag),
                                        icon = Icons.Rounded.Backpack,
                                        color = MonSapphire,
                                        enabled = !battle.isBusy,
                                        testTag = "battle_menu_bag",
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        onClick = { onSetMenu(BattleMenu.BAG) }
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                ) {
                                    BattleCommandTile(
                                        label = stringResource(R.string.action_team),
                                        icon = Icons.Rounded.Groups,
                                        color = MonEmerald,
                                        enabled = !battle.isBusy,
                                        testTag = "battle_menu_team",
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        onClick = { onSetMenu(BattleMenu.TEAM) }
                                    )
                                    BattleCommandTile(
                                        label = stringResource(R.string.action_run),
                                        icon = Icons.AutoMirrored.Rounded.DirectionsRun,
                                        color = Color(0xFF546E7A),
                                        enabled = !battle.isBusy,
                                        testTag = "battle_menu_run",
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        onClick = onRun
                                    )
                                }
                            }
                        }

                        BattleMenu.MOVES -> {
                            val sp = playerMon?.let { GameCatalog.species[it.speciesId] }
                            val rawMoves = sp?.moves?.mapNotNull { GameCatalog.moves[it] }.orEmpty()
                            val allEmpty = playerMon != null && rawMoves.all { (playerMon.movePp[it.id] ?: it.maxPp) <= 0 }
                            val moveDefs = if (allEmpty) listOf(GameCatalog.struggleMove) else rawMoves
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                moveDefs.chunked(2).forEach { pair ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                    ) {
                                        pair.forEach { move ->
                                            val ppLeft = if (move.id == GameCatalog.struggleMove.id) 99 else (playerMon?.movePp?.get(move.id) ?: move.maxPp)
                                            val isStatusMove = move.category == com.example.game.model.MoveCategory.STATUS
                                            val eff = if (isStatusMove) 1.0f else move.type.effectivenessAgainst(enemyMon.type)
                                            val hint = when {
                                                isStatusMove -> "STATUS"
                                                eff >= 1.5f -> "SEHR EFFEKTIV"
                                                eff <= 0.6f -> "SCHWACH"
                                                else -> "STÄRKE ${move.power}"
                                            }
                                            val darkText = move.type == com.example.game.model.MonType.ELECTRIC || move.type == com.example.game.model.MonType.ICE
                                            Surface(
                                                color = if (ppLeft > 0) move.type.color else Color(0xFF455A64),
                                                shape = RoundedCornerShape(14.dp),
                                                border = BorderStroke(2.dp, Color.White.copy(alpha = 0.45f)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .clickable(enabled = !battle.isBusy && ppLeft > 0) { onUseMove(move.id) }
                                                    .testTag("move_button_${move.id}")
                                            ) {
                                                Column(
                                                    verticalArrangement = Arrangement.Center,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                ) {
                                                    Row(
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Text(
                                                            text = move.name,
                                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                            color = if (darkText && ppLeft > 0) SlateInk else Color.White,
                                                            maxLines = 1,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        Text(
                                                            text = if (move.id == GameCatalog.struggleMove.id) "∞" else "$ppLeft/${move.maxPp}",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                                            color = if (darkText && ppLeft > 0) SlateInk.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.9f)
                                                        )
                                                    }
                                                    Text(
                                                        text = "${move.type.label} • $hint",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                                        color = if (darkText && ppLeft > 0) SlateInk.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.9f),
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                                    }
                                }
                                BackStripButton(onClick = { onSetMenu(BattleMenu.ROOT) })
                            }
                        }

                        BattleMenu.BAG -> {
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    items(GameCatalog.items.filter { it.category != ItemCategory.REPEL && it.category != ItemCategory.ESCAPE }) { item ->
                                        val count = bag[item.id] ?: 0
                                        val canUse = count > 0 && (item.category != ItemCategory.BALL || battle.isWild)
                                        Surface(
                                            color = if (canUse) Color(0xFF283740) else Color(0xFF1B2429),
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(1.5.dp, if (canUse) MonGoldBright else Color(0xFF3E4C54)),
                                            modifier = Modifier
                                                .width(128.dp)
                                                .fillMaxHeight(0.88f)
                                                .clickable(enabled = canUse && !battle.isBusy) {
                                                    onUseItem(item.id)
                                                }
                                                .testTag("battle_item_${item.id}")
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center,
                                                modifier = Modifier.padding(8.dp)
                                            ) {
                                                if (item.category == ItemCategory.BALL) {
                                                    CaptureBallIcon(
                                                        topColor = when (item.id) {
                                                            "meisterball" -> Color(0xFF8E24AA)
                                                            "superball" -> MonSapphire
                                                            else -> MonCrimson
                                                        },
                                                        modifier = Modifier.size(26.dp)
                                                    )
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(26.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                when (item.category) {
                                                                    ItemCategory.REVIVE -> MonGoldBright
                                                                    ItemCategory.LEVEL_UP -> Color(0xFFEC407A)
                                                                    else -> MonEmerald
                                                                }
                                                            )
                                                    )
                                                }
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = item.name,
                                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                                                    color = ParchmentLight,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = "×$count",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = if (canUse) MonGoldBright else Color.Gray
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                BackStripButton(onClick = { onSetMenu(BattleMenu.ROOT) })
                            }
                        }

                        BattleMenu.TEAM -> {
                            Column(
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    items(team, key = { it.uid }) { mon ->
                                        val isCurrent = mon.uid == battle.playerUid
                                        Surface(
                                            color = if (isCurrent) Color(0xFF264234) else Color(0xFF25323A),
                                            shape = RoundedCornerShape(14.dp),
                                            border = BorderStroke(2.dp, if (isCurrent) MonGoldBright else mon.type.color),
                                            modifier = Modifier
                                                .width(124.dp)
                                                .fillMaxHeight(0.88f)
                                                .clickable(enabled = !mon.isFainted && !isCurrent && !battle.isBusy) {
                                                    onSwitchMonster(mon.uid)
                                                }
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center,
                                                modifier = Modifier.padding(8.dp)
                                            ) {
                                                CreatureSprite(
                                                    speciesId = mon.speciesId,
                                                    evolved = mon.evolved,
                                                    animated = !mon.isFainted,
                                                    modifier = Modifier.size(44.dp)
                                                )
                                                Text(
                                                    text = mon.name,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = ParchmentLight,
                                                    maxLines = 1
                                                )
                                                HpBar(mon.hpFraction, height = 6.dp, modifier = Modifier.fillMaxWidth())
                                                Text(
                                                    text = if (isCurrent) "Aktiv" else "Lv.${mon.level}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                                    color = MonGoldBright
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                BackStripButton(onClick = { onSetMenu(BattleMenu.ROOT) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BattleCommandTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    enabled: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (enabled) color else color.copy(alpha = 0.45f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, Color.White.copy(alpha = 0.32f)),
        modifier = modifier
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 14.sp),
                color = Color.White
            )
        }
    }
}

@Composable
private fun BackStripButton(onClick: () -> Unit) {
    Surface(
        color = Color(0xFF33424B),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag("battle_back_button")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = ParchmentLight, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.action_back),
                style = MaterialTheme.typography.titleMedium,
                color = ParchmentLight
            )
        }
    }
}
