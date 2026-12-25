package com.example.game.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.game.data.GameCatalog
import com.example.game.model.BattleWeather
import com.example.game.model.Direction
import com.example.game.model.MonsterInstance
import com.example.game.model.PlayerSaveState
import com.example.game.model.TileType
import com.example.game.model.TrainerDef
import com.example.game.ui.components.BadgePip
import com.example.game.ui.components.CaptureBallIcon
import com.example.game.ui.components.CreatureSprite
import com.example.game.ui.components.HudStatPill
import com.example.ui.theme.MonCrimson
import com.example.ui.theme.MonEmerald
import com.example.ui.theme.MonGoldBright
import com.example.ui.theme.MonSky
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SlateInk
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun WorldScreen(
    save: PlayerSaveState,
    areaName: String,
    ballCount: Int,
    leadMonster: MonsterInstance?,
    followerX: Int,
    followerY: Int,
    onMove: (Direction) -> Unit,
    onInteract: () -> Unit,
    onTapTile: (Int, Int) -> Unit,
    onStopWalk: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenShop: () -> Unit,
    onStartTower: () -> Unit,
    onToggleSound: () -> Unit,
    onResetGame: () -> Unit,
    hasOverlay: Boolean = false,
    winStreak: Int = 0,
    towerFloor: Int = 1,
    tapTargetTile: Pair<Int, Int>? = null,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val camX by animateFloatAsState(
        targetValue = save.mapX.toFloat(),
        animationSpec = spring(stiffness = 280f, dampingRatio = 0.85f),
        label = "cam_x"
    )
    val camY by animateFloatAsState(
        targetValue = save.mapY.toFloat(),
        animationSpec = spring(stiffness = 280f, dampingRatio = 0.85f),
        label = "cam_y"
    )
    val folX by animateFloatAsState(
        targetValue = followerX.toFloat(),
        animationSpec = spring(stiffness = 240f, dampingRatio = 0.85f),
        label = "fol_x"
    )
    val folY by animateFloatAsState(
        targetValue = followerY.toFloat(),
        animationSpec = spring(stiffness = 240f, dampingRatio = 0.85f),
        label = "fol_y"
    )
    val hourOfDay = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val dayNightTint = remember(hourOfDay) {
        when (hourOfDay) {
            in 18..20 -> Color(0x28FF8F00) // Warm sunset
            in 21..23, in 0..5 -> Color(0x36101B38) // Soft moonlight
            else -> Color.Transparent
        }
    }
    val localWeather = remember(save.mapX, save.mapY) { GameCatalog.weatherAt(save.mapX, save.mapY) }

    val infinite = rememberInfiniteTransition(label = "world_ambient")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "wave"
    )
    val sway by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sway"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed interactive tile map
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val tilePxRef = remember { mutableStateOf(64f) }
            val originRef = remember { mutableStateOf(Offset.Zero) }
            val currentOnTapTile by rememberUpdatedState(onTapTile)
            val currentHasOverlay by rememberUpdatedState(hasOverlay)
            val density = LocalDensity.current
            val topGuardPx = with(density) { 126.dp.toPx() }
            val bottomGuardPx = with(density) { 210.dp.toPx() }

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures { pos ->
                            if (currentHasOverlay) return@detectTapGestures
                            // Strictly ignore taps near the top HUD or bottom D-Pad / A-button strip
                            // so a slightly missed button tap NEVER pulls the player downward!
                            if (pos.y < topGuardPx || pos.y > size.height - bottomGuardPx) {
                                return@detectTapGestures
                            }
                            val ts = tilePxRef.value
                            val origin = originRef.value
                            if (ts > 0f) {
                                val tx = kotlin.math.floor((pos.x - origin.x) / ts).toInt()
                                val ty = kotlin.math.floor((pos.y - origin.y) / ts).toInt()
                                if (tx in 0 until GameCatalog.MAP_WIDTH && ty in 0 until GameCatalog.MAP_HEIGHT) {
                                    currentOnTapTile(tx, ty)
                                }
                            }
                        }
                    }
            ) {
                val tileSize = (minOf(size.width, size.height) / 9.2f).coerceIn(58f, 128f)
                val originX = size.width / 2f - (camX + 0.5f) * tileSize
                val originY = size.height * 0.46f - (camY + 0.5f) * tileSize
                tilePxRef.value = tileSize
                originRef.value = Offset(originX, originY)

                // Dark forest backdrop outside map bounds
                drawRect(color = Color(0xFF1E3F24))

                val startCol = ((-originX) / tileSize).toInt().coerceAtLeast(0) - 1
                val endCol = ((size.width - originX) / tileSize).toInt().coerceAtMost(GameCatalog.MAP_WIDTH - 1) + 1
                val startRow = ((-originY) / tileSize).toInt().coerceAtLeast(0) - 1
                val endRow = ((size.height - originY) / tileSize).toInt().coerceAtMost(GameCatalog.MAP_HEIGHT - 1) + 1

                for (y in startRow..endRow) {
                    for (x in startCol..endCol) {
                        val tile = GameCatalog.tileAt(x, y)
                        val px = originX + x * tileSize
                        val py = originY + y * tileSize
                        drawWorldTile(tile, x, y, px, py, tileSize, wavePhase, sway)
                    }
                }

                // Draw Trainers / NPCs
                GameCatalog.trainers.forEach { trainer ->
                    val defeated = save.defeatedTrainers.contains(trainer.id) || when (trainer.id) {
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
                    drawTrainerSprite(
                        trainer = trainer,
                        px = originX + trainer.mapX * tileSize,
                        py = originY + trainer.mapY * tileSize,
                        s = tileSize,
                        defeated = defeated,
                        sway = sway
                    )
                }

                // Draw glowing Glurak & Legendary encounter shrines
                GameCatalog.legendarySpots.forEach { spot ->
                    val sp = GameCatalog.species[spot.speciesId] ?: return@forEach
                    val caught = save.caughtSpecies.contains(spot.speciesId)
                    val cx = originX + (spot.mapX + 0.5f) * tileSize
                    val cy = originY + (spot.mapY + 0.5f) * tileSize
                    val pulse = (sin(wavePhase * 2f) * 0.5f + 0.5f)
                    drawCircle(
                        color = sp.type.color.copy(alpha = if (caught) 0.22f else 0.42f + pulse * 0.22f),
                        radius = tileSize * (0.44f + pulse * 0.10f),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = MonGoldBright,
                        radius = tileSize * 0.30f,
                        center = Offset(cx, cy),
                        style = Stroke(width = tileSize * 0.05f)
                    )
                    drawCircle(
                        color = if (caught) Color.White else sp.primaryColor,
                        radius = tileSize * 0.18f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = MonGoldBright,
                        radius = tileSize * 0.07f,
                        center = Offset(cx, cy)
                    )
                }

                // Draw pulsing destination ring when tap-walking
                if (tapTargetTile != null) {
                    val (tx, ty) = tapTargetTile
                    val pulse = sin(wavePhase * 3f) * 0.5f + 0.5f
                    drawCircle(
                        color = MonGoldBright.copy(alpha = 0.35f + pulse * 0.4f),
                        radius = tileSize * (0.28f + pulse * 0.14f),
                        center = Offset(originX + (tx + 0.5f) * tileSize, originY + (ty + 0.5f) * tileSize),
                        style = Stroke(width = tileSize * 0.06f)
                    )
                }

                // Draw Player Sprite
                drawPlayerSprite(
                    px = originX + camX * tileSize,
                    py = originY + camY * tileSize,
                    s = tileSize,
                    facing = save.facing,
                    bob = sin(wavePhase * 1.5f)
                )

                // Ambient Weather Particles (Snow / Embers / Rain / Leaves)
                val pColor = when (localWeather) {
                    BattleWeather.SNOW -> Color.White.copy(alpha = 0.85f)
                    BattleWeather.SUN -> Color(0xFFFF8F00).copy(alpha = 0.72f)
                    BattleWeather.STORM -> Color(0xFF81D4FA).copy(alpha = 0.65f)
                    BattleWeather.CLEAR -> Color(0xFFA5D6A7).copy(alpha = 0.42f)
                }
                val particleCount = if (localWeather == BattleWeather.CLEAR) 8 else 18
                for (i in 0 until particleCount) {
                    val phase = (wavePhase / (2f * PI.toFloat()) + i * 0.17f) % 1f
                    val px = ((i * 97f + phase * 180f) % size.width)
                    val py = if (localWeather == BattleWeather.SUN) {
                        size.height - ((i * 73f + phase * size.height) % size.height)
                    } else {
                        ((i * 89f + phase * size.height) % size.height)
                    }
                    when (localWeather) {
                        BattleWeather.STORM -> drawLine(pColor, Offset(px, py), Offset(px - 6f, py + 16f), strokeWidth = 2.5f)
                        else -> drawCircle(pColor, radius = if (localWeather == BattleWeather.SNOW) 4.2f else 3.5f, center = Offset(px, py))
                    }
                }

                // Subtle Day/Night atmosphere tint
                if (dayNightTint != Color.Transparent) {
                    drawRect(color = dayNightTint)
                }
            }

            // Follower Lead Monster Sprite trotting right behind the player (bigger & majestic!)
            if (leadMonster != null && !leadMonster.isFainted) {
                val ts = tilePxRef.value
                val orig = originRef.value
                val followSizePx = ts * 1.22f
                val fx = orig.x + (folX + 0.5f) * ts - followSizePx / 2f
                val fy = orig.y + (folY + 0.5f) * ts - followSizePx / 2f
                val sizeDp = with(density) { followSizePx.toDp() }
                val offX = with(density) { fx.toDp() }
                val offY = with(density) { fy.toDp() }
                Box(
                    modifier = Modifier
                        .padding(start = offX.coerceAtLeast(0.dp), top = offY.coerceAtLeast(0.dp))
                        .size(sizeDp.coerceIn(44.dp, 94.dp))
                ) {
                    CreatureSprite(
                        speciesId = leadMonster.speciesId,
                        evolved = leadMonster.evolved,
                        isShiny = leadMonster.isShiny,
                        majestic = leadMonster.level >= 25,
                        facingRight = save.facing == Direction.RIGHT,
                        animated = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Top HUD bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = SlateInk.copy(alpha = 0.86f),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, MonGoldBright.copy(alpha = 0.7f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = areaName.uppercase(),
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                            color = MonGoldBright
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .background(MonGoldBright.copy(alpha = 0.2f), RoundedCornerShape(50))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Orden",
                                tint = MonGoldBright,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${save.badgeCount}/12",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MonGoldBright
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onStartTower,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFD84315).copy(alpha = 0.88f))
                            .testTag("open_tower_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Kampf-Turm Etage $towerFloor",
                            tint = MonGoldBright,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(5.dp))
                    IconButton(
                        onClick = onOpenMap,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SlateInk.copy(alpha = 0.78f))
                            .testTag("open_town_map_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = "Karte & Fliegen",
                            tint = MonGoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(5.dp))
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SlateInk.copy(alpha = 0.72f))
                            .testTag("toggle_sound_button")
                    ) {
                        Icon(
                            imageVector = if (save.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = stringResource(R.string.cd_toggle_sound),
                            tint = ParchmentLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(5.dp))
                    IconButton(
                        onClick = onResetGame,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SlateInk.copy(alpha = 0.72f))
                            .testTag("reset_game_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.cd_reset_game),
                            tint = ParchmentLight,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { onOpenShop() }
                        .testTag("world_coin_shop_pill")
                ) {
                    HudStatPill(
                        label = "${save.coins} +",
                        icon = {
                            Icon(
                                Icons.Rounded.MonetizationOn,
                                contentDescription = "Premium-Shop öffnen",
                                tint = MonGoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }
                HudStatPill(
                    label = "$ballCount",
                    icon = { CaptureBallIcon(modifier = Modifier.size(15.dp)) }
                )
                if (save.vipPassOwned) {
                    HudStatPill(
                        label = "VIP",
                        icon = {
                            Icon(
                                Icons.Rounded.Star,
                                contentDescription = "VIP-Pass aktiv",
                                tint = MonGoldBright,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    )
                }
                if (winStreak >= 1) {
                    HudStatPill(
                        label = "×$winStreak",
                        icon = {
                            Icon(
                                Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Sieges-Serie",
                                tint = Color(0xFFFF7043),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    )
                }
                if (save.repelSteps > 0) {
                    HudStatPill(
                        label = "SCHUTZ ${save.repelSteps}",
                        icon = {
                            Icon(
                                Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MonSky,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    )
                }
            }
        }

        // Game Boy style tactile controls docked cleanly above bottom nav
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            // Rock-solid single-pointer D-Pad (never gets stuck downward!)
            VirtualDPad(
                enabled = !hasOverlay,
                onStep = { dir ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onMove(dir)
                },
                onRelease = onStopWalk
            )

            // Action Button A
            val interactDesc = stringResource(R.string.cd_action_interact)
            Surface(
                color = MonCrimson,
                shape = CircleShape,
                shadowElevation = 6.dp,
                border = androidx.compose.foundation.BorderStroke(3.dp, ParchmentLight.copy(alpha = 0.9f)),
                modifier = Modifier
                    .size(74.dp)
                    .semantics { contentDescription = interactDesc }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onInteract()
                    }
                    .testTag("action_button_a")
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.action_interact),
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 24.sp),
                        color = Color.White
                    )
                    Text(
                        text = "OK",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
private fun VirtualDPad(
    enabled: Boolean,
    onStep: (Direction) -> Unit,
    onRelease: () -> Unit
) {
    val currentOnStep by rememberUpdatedState(onStep)
    val currentOnRelease by rememberUpdatedState(onRelease)
    val currentEnabled by rememberUpdatedState(enabled)
    var activeDir by remember { mutableStateOf<Direction?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Always clear stuck direction when disabled (overlay opens) or screen pauses/disposes
    LaunchedEffect(enabled) {
        if (!enabled) {
            activeDir = null
        }
    }
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                activeDir = null
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(obs)
            activeDir = null
        }
    }

    LaunchedEffect(activeDir, enabled) {
        if (!enabled) return@LaunchedEffect
        val dir = activeDir ?: return@LaunchedEffect
        currentOnStep(dir)
        delay(220)
        while (activeDir == dir && currentEnabled) {
            currentOnStep(dir)
            delay(155)
        }
    }

    fun directionFromOffset(pos: Offset, width: Float, height: Float): Direction? {
        val cx = width / 2f
        val cy = height / 2f
        val dx = pos.x - cx
        val dy = pos.y - cy
        val maxR = minOf(width, height) * 0.52f
        val dist = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat()
        // Reject dead-center taps and out-of-ring accidental touches
        if (dist < maxR * 0.30f || dist > maxR * 1.15f) return null
        return if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
            if (dx > 0f) Direction.RIGHT else Direction.LEFT
        } else {
            if (dy > 0f) Direction.DOWN else Direction.UP
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(168.dp)
            .clip(CircleShape)
            .background(SlateInk.copy(alpha = 0.28f))
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    var trackedId: PointerId? = null
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Main)
                        if (!currentEnabled) {
                            trackedId = null
                            activeDir = null
                            continue
                        }
                        if (event.type == PointerEventType.Exit) {
                            trackedId = null
                            activeDir = null
                            currentOnRelease()
                            continue
                        }
                        val trackedChange = if (trackedId != null) {
                            event.changes.firstOrNull { it.id == trackedId }
                        } else {
                            val firstDown = event.changes.firstOrNull { it.pressed && !it.previousPressed }
                            if (firstDown != null) {
                                trackedId = firstDown.id
                            }
                            firstDown
                        }
                        if (trackedChange == null || !trackedChange.pressed || trackedChange.isConsumed || event.type == PointerEventType.Release) {
                            if (trackedId != null || activeDir != null) {
                                trackedId = null
                                activeDir = null
                                currentOnRelease()
                            }
                        } else {
                            val nextDir = directionFromOffset(
                                trackedChange.position,
                                size.width.toFloat(),
                                size.height.toFloat()
                            )
                            activeDir = nextDir
                            trackedChange.consume()
                        }
                    }
                }
            }
            .testTag("virtual_dpad")
    ) {
        DPadVisualCap(
            icon = Icons.Rounded.KeyboardArrowUp,
            contentDescription = stringResource(R.string.cd_dpad_up),
            highlighted = activeDir == Direction.UP,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .testTag("dpad_up")
        )
        DPadVisualCap(
            icon = Icons.Rounded.KeyboardArrowDown,
            contentDescription = stringResource(R.string.cd_dpad_down),
            highlighted = activeDir == Direction.DOWN,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .testTag("dpad_down")
        )
        DPadVisualCap(
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.cd_dpad_left),
            highlighted = activeDir == Direction.LEFT,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .testTag("dpad_left")
        )
        DPadVisualCap(
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = stringResource(R.string.cd_dpad_right),
            highlighted = activeDir == Direction.RIGHT,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .testTag("dpad_right")
        )
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(SlateInk.copy(alpha = 0.85f))
                .border(1.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
        )
    }
}

@Composable
private fun DPadVisualCap(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(54.dp)
            .shadow(if (highlighted) 1.dp else 4.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(if (highlighted) MonCrimson.copy(alpha = 0.92f) else SlateInk.copy(alpha = 0.88f))
            .border(
                1.5.dp,
                if (highlighted) MonGoldBright else Color.White.copy(alpha = 0.25f),
                RoundedCornerShape(14.dp)
            )
            .semantics { this.contentDescription = contentDescription }
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (highlighted) Color.White else ParchmentLight,
            modifier = Modifier.size(30.dp)
        )
    }
}

private fun DrawScope.drawWorldTile(
    tile: TileType,
    tx: Int,
    ty: Int,
    px: Float,
    py: Float,
    s: Float,
    wavePhase: Float,
    sway: Float
) {
    val checker = (tx + ty) % 2 == 0
    val baseGrass = if (checker) Color(0xFF66BB59) else Color(0xFF5DB250)

    when (tile) {
        TileType.GRASS -> {
            drawRect(baseGrass, Offset(px, py), Size(s + 1f, s + 1f))
            if ((tx * 7 + ty * 13) % 5 == 0) {
                drawLine(
                    color = Color(0xFF438E39),
                    start = Offset(px + s * 0.35f, py + s * 0.7f),
                    end = Offset(px + s * 0.30f, py + s * 0.52f),
                    strokeWidth = s * 0.045f
                )
                drawLine(
                    color = Color(0xFF438E39),
                    start = Offset(px + s * 0.42f, py + s * 0.7f),
                    end = Offset(px + s * 0.49f, py + s * 0.54f),
                    strokeWidth = s * 0.045f
                )
            }
        }
        TileType.TALL_GRASS -> {
            drawRect(Color(0xFF4DA242), Offset(px, py), Size(s + 1f, s + 1f))
            val bladeSway = sway * s * 0.04f
            for (i in 0..2) {
                val bx = px + s * (0.20f + i * 0.28f)
                val blade = Path().apply {
                    moveTo(bx - s * 0.09f, py + s * 0.88f)
                    lineTo(bx + bladeSway, py + s * 0.22f)
                    lineTo(bx + s * 0.11f, py + s * 0.88f)
                    close()
                }
                drawPath(blade, if (i == 1) Color(0xFF2E7D32) else Color(0xFF388E3C))
                drawPath(blade, Color(0xFF1B5E20), style = Stroke(width = s * 0.025f))
            }
        }
        TileType.PATH -> {
            drawRect(Color(0xFFE7CE9B), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(
                color = Color(0xFFD8BC84),
                topLeft = Offset(px + s * 0.14f, py + s * 0.18f),
                size = Size(s * 0.22f, s * 0.14f)
            )
            if (checker) {
                drawCircle(Color(0xFFCBB07A), s * 0.055f, Offset(px + s * 0.72f, py + s * 0.68f))
            }
        }
        TileType.BRIDGE -> {
            drawRect(Color(0xFF2980B9), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFFA97142), Offset(px, py + s * 0.08f), Size(s + 1f, s * 0.84f))
            for (i in 0..3) {
                drawLine(
                    Color(0xFF6D4C2B),
                    Offset(px, py + s * (0.22f + i * 0.20f)),
                    Offset(px + s, py + s * (0.22f + i * 0.20f)),
                    strokeWidth = s * 0.03f
                )
            }
        }
        TileType.WATER -> {
            drawRect(Color(0xFF2998D6), Offset(px, py), Size(s + 1f, s + 1f))
            val shimmer = sin(wavePhase + tx * 0.8f + ty * 0.6f) * s * 0.06f
            drawLine(
                color = Color(0xFF81D4FA),
                start = Offset(px + s * 0.16f + shimmer, py + s * 0.36f),
                end = Offset(px + s * 0.56f + shimmer, py + s * 0.36f),
                strokeWidth = s * 0.055f
            )
            drawLine(
                color = Color(0xFF81D4FA).copy(alpha = 0.75f),
                start = Offset(px + s * 0.42f - shimmer, py + s * 0.70f),
                end = Offset(px + s * 0.78f - shimmer, py + s * 0.70f),
                strokeWidth = s * 0.05f
            )
        }
        TileType.FLOWER -> {
            drawRect(baseGrass, Offset(px, py), Size(s + 1f, s + 1f))
            drawCircle(Color(0xFFFFF59D), s * 0.12f, Offset(px + s * 0.30f, py + s * 0.38f))
            drawCircle(Color(0xFFE53935), s * 0.06f, Offset(px + s * 0.30f, py + s * 0.38f))
            drawCircle(Color(0xFFFFFFFF), s * 0.11f, Offset(px + s * 0.70f, py + s * 0.68f))
            drawCircle(Color(0xFFFBC02D), s * 0.055f, Offset(px + s * 0.70f, py + s * 0.68f))
        }
        TileType.TREE -> {
            drawRect(Color(0xFF3E8436), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF6D4C41), Offset(px + s * 0.38f, py + s * 0.58f), Size(s * 0.24f, s * 0.32f))
            drawCircle(Color(0xFF1B5E20), s * 0.40f, Offset(px + s * 0.50f, py + s * 0.44f))
            drawCircle(Color(0xFF2E7D32), s * 0.34f, Offset(px + s * 0.46f, py + s * 0.36f))
            drawCircle(Color(0xFF43A047), s * 0.18f, Offset(px + s * 0.38f, py + s * 0.28f))
        }
        TileType.ROCK -> {
            drawRect(baseGrass, Offset(px, py), Size(s + 1f, s + 1f))
            drawOval(Color(0xFF5D6D7E), Offset(px + s * 0.12f, py + s * 0.22f), Size(s * 0.76f, s * 0.62f))
            drawOval(Color(0xFF85929E), Offset(px + s * 0.20f, py + s * 0.26f), Size(s * 0.46f, s * 0.32f))
            drawOval(SlateInk, Offset(px + s * 0.12f, py + s * 0.22f), Size(s * 0.76f, s * 0.62f), style = Stroke(width = s * 0.04f))
        }
        TileType.HEAL_ROOF -> {
            drawRect(Color(0xFFD8435E), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFFF06277), Offset(px, py + s * 0.08f), Size(s + 1f, s * 0.36f))
            if (tx == 3) {
                // White heal cross emblem
                drawRect(Color.White, Offset(px + s * 0.40f, py + s * 0.20f), Size(s * 0.20f, s * 0.60f))
                drawRect(Color.White, Offset(px + s * 0.20f, py + s * 0.40f), Size(s * 0.60f, s * 0.20f))
            }
        }
        TileType.HEAL_DOOR -> {
            drawRect(Color(0xFFFFF8E1), Offset(px, py), Size(s + 1f, s + 1f))
            drawRoundRect(Color(0xFFD8435E), Offset(px + s * 0.20f, py + s * 0.12f), Size(s * 0.60f, s * 0.80f), CornerRadius(s * 0.12f))
            drawCircle(MonGoldBright, s * 0.08f, Offset(px + s * 0.50f, py + s * 0.55f))
        }
        TileType.SHOP_ROOF -> {
            drawRect(Color(0xFF1565C0), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF42A5F5), Offset(px, py + s * 0.08f), Size(s + 1f, s * 0.36f))
            if (tx == 11) {
                drawCircle(MonGoldBright, s * 0.22f, Offset(px + s * 0.50f, py + s * 0.52f))
                drawCircle(Color(0xFFE65100), s * 0.11f, Offset(px + s * 0.50f, py + s * 0.52f))
            }
        }
        TileType.SHOP_DOOR -> {
            drawRect(Color(0xFFE3F2FD), Offset(px, py), Size(s + 1f, s + 1f))
            drawRoundRect(Color(0xFF1565C0), Offset(px + s * 0.20f, py + s * 0.12f), Size(s * 0.60f, s * 0.80f), CornerRadius(s * 0.12f))
            drawCircle(MonGoldBright, s * 0.08f, Offset(px + s * 0.64f, py + s * 0.55f))
        }
        TileType.ARENA_ROOF -> {
            drawRect(Color(0xFFEF6C00), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFFFFB74D), Offset(px, py + s * 0.08f), Size(s + 1f, s * 0.28f))
            if (tx == 4 && ty == 2) {
                drawCircle(MonGoldBright, s * 0.26f, Offset(px + s * 0.50f, py + s * 0.50f))
                drawCircle(Color(0xFFBF360C), s * 0.14f, Offset(px + s * 0.50f, py + s * 0.50f))
            }
        }
        TileType.ARENA_DOOR -> {
            drawRect(Color(0xFFFFECB3), Offset(px, py), Size(s + 1f, s + 1f))
            drawRoundRect(Color(0xFFBF360C), Offset(px + s * 0.16f, py + s * 0.10f), Size(s * 0.68f, s * 0.84f), CornerRadius(s * 0.14f))
            drawCircle(MonGoldBright, s * 0.10f, Offset(px + s * 0.50f, py + s * 0.54f))
        }
        TileType.SHRINE_FLOOR -> {
            drawRect(if (checker) Color(0xFFCFD8DC) else Color(0xFFB0BEC5), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF78909C), Offset(px, py), Size(s, s), style = Stroke(width = s * 0.025f))
        }
        TileType.SIGN -> {
            drawRect(baseGrass, Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF5D4037), Offset(px + s * 0.44f, py + s * 0.48f), Size(s * 0.12f, s * 0.38f))
            drawRoundRect(Color(0xFFA1887F), Offset(px + s * 0.18f, py + s * 0.18f), Size(s * 0.64f, s * 0.38f), CornerRadius(s * 0.08f))
            drawRoundRect(SlateInk, Offset(px + s * 0.18f, py + s * 0.18f), Size(s * 0.64f, s * 0.38f), CornerRadius(s * 0.08f), style = Stroke(width = s * 0.035f))
        }
        TileType.FENCE, TileType.WALL -> {
            drawRect(Color(0xFF6D4C41), Offset(px, py + s * 0.25f), Size(s, s * 0.5f))
        }
        TileType.VOLCANO_FLOOR -> {
            drawRect(if (checker) Color(0xFF5D4037) else Color(0xFF4E342E), Offset(px, py), Size(s + 1f, s + 1f))
            if ((tx + ty * 3) % 4 == 0) {
                drawCircle(Color(0xFF3E2723), s * 0.09f, Offset(px + s * 0.65f, py + s * 0.35f))
            }
        }
        TileType.LAVA -> {
            drawRect(Color(0xFFD84315), Offset(px, py), Size(s + 1f, s + 1f))
            val glow = sin(wavePhase + tx + ty) * s * 0.05f
            drawOval(Color(0xFFFFAB00).copy(alpha = 0.78f), Offset(px + s * 0.14f + glow, py + s * 0.26f), Size(s * 0.52f, s * 0.24f))
        }
        TileType.ICE_FLOOR -> {
            drawRect(if (checker) Color(0xFFB3E5FC) else Color(0xFF81D4FA), Offset(px, py), Size(s + 1f, s + 1f))
            drawLine(Color.White.copy(alpha = 0.55f), Offset(px + s * 0.15f, py + s * 0.25f), Offset(px + s * 0.48f, py + s * 0.12f), strokeWidth = s * 0.045f)
        }
        TileType.SNOW_TREE -> {
            drawRect(Color(0xFFCFD8DC), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF5D4037), Offset(px + s * 0.38f, py + s * 0.62f), Size(s * 0.24f, s * 0.28f))
            drawCircle(Color(0xFF455A64), s * 0.36f, Offset(px + s * 0.50f, py + s * 0.46f))
            drawCircle(Color(0xFFECEFF1), s * 0.26f, Offset(px + s * 0.48f, py + s * 0.32f))
        }
    }
}

private fun DrawScope.drawTrainerSprite(
    trainer: TrainerDef,
    px: Float,
    py: Float,
    s: Float,
    defeated: Boolean,
    sway: Float
) {
    val cx = px + s * 0.5f
    val cy = py + s * 0.5f
    // Shadow
    drawOval(Color(0x44000000), Offset(cx - s * 0.28f, cy + s * 0.24f), Size(s * 0.56f, s * 0.18f))
    // Body coat
    drawRoundRect(trainer.coatColor, Offset(cx - s * 0.22f, cy - s * 0.04f), Size(s * 0.44f, s * 0.36f), CornerRadius(s * 0.14f))
    drawRoundRect(SlateInk, Offset(cx - s * 0.22f, cy - s * 0.04f), Size(s * 0.44f, s * 0.36f), CornerRadius(s * 0.14f), style = Stroke(width = s * 0.04f))
    // Head
    drawCircle(Color(0xFFFFDCB1), s * 0.19f, Offset(cx, cy - s * 0.16f))
    drawCircle(SlateInk, s * 0.19f, Offset(cx, cy - s * 0.16f), style = Stroke(width = s * 0.04f))
    // Hair / Hat
    drawArc(trainer.coatColor, 180f, 180f, true, Offset(cx - s * 0.21f, cy - s * 0.38f), Size(s * 0.42f, s * 0.34f))
    // Exclamation marker if unbeaten
    if (!defeated) {
        val bounce = sway * s * 0.05f
        drawCircle(MonGoldBright, s * 0.14f, Offset(cx, cy - s * 0.52f + bounce))
        drawCircle(SlateInk, s * 0.14f, Offset(cx, cy - s * 0.52f + bounce), style = Stroke(width = s * 0.03f))
        drawLine(SlateInk, Offset(cx, cy - s * 0.60f + bounce), Offset(cx, cy - s * 0.50f + bounce), strokeWidth = s * 0.05f)
        drawCircle(SlateInk, s * 0.025f, Offset(cx, cy - s * 0.45f + bounce))
    }
}

private fun DrawScope.drawPlayerSprite(
    px: Float,
    py: Float,
    s: Float,
    facing: Direction,
    bob: Float
) {
    val cx = px + s * 0.5f
    val cy = py + s * 0.5f
    val hop = bob * s * 0.025f
    // Ground shadow
    drawOval(Color(0x55000000), Offset(cx - s * 0.28f, cy + s * 0.24f), Size(s * 0.56f, s * 0.18f))
    // Jacket (classic crimson hero jacket)
    drawRoundRect(MonCrimson, Offset(cx - s * 0.23f, cy - s * 0.05f + hop), Size(s * 0.46f, s * 0.38f), CornerRadius(s * 0.14f))
    drawRoundRect(SlateInk, Offset(cx - s * 0.23f, cy - s * 0.05f + hop), Size(s * 0.46f, s * 0.38f), CornerRadius(s * 0.14f), style = Stroke(width = s * 0.04f))
    // Backpack accent when facing UP
    if (facing == Direction.UP) {
        drawRoundRect(MonGoldBright, Offset(cx - s * 0.15f, cy - s * 0.01f + hop), Size(s * 0.30f, s * 0.26f), CornerRadius(s * 0.08f))
        drawRoundRect(SlateInk, Offset(cx - s * 0.15f, cy - s * 0.01f + hop), Size(s * 0.30f, s * 0.26f), CornerRadius(s * 0.08f), style = Stroke(width = s * 0.03f))
    }
    // Head
    drawCircle(Color(0xFFFFE0BD), s * 0.20f, Offset(cx, cy - s * 0.17f + hop))
    drawCircle(SlateInk, s * 0.20f, Offset(cx, cy - s * 0.17f + hop), style = Stroke(width = s * 0.04f))
    // Cap
    drawArc(MonCrimson, 180f, 180f, true, Offset(cx - s * 0.22f, cy - s * 0.40f + hop), Size(s * 0.44f, s * 0.36f))
    drawArc(SlateInk, 180f, 180f, false, Offset(cx - s * 0.22f, cy - s * 0.40f + hop), Size(s * 0.44f, s * 0.36f), style = Stroke(width = s * 0.04f))
    drawCircle(Color.White, s * 0.065f, Offset(cx, cy - s * 0.29f + hop))
    // Eyes on front/sides
    if (facing != Direction.UP) {
        val eyeShiftX = when (facing) {
            Direction.LEFT -> -s * 0.06f
            Direction.RIGHT -> s * 0.06f
            else -> 0f
        }
        drawCircle(SlateInk, s * 0.032f, Offset(cx - s * 0.07f + eyeShiftX, cy - s * 0.14f + hop))
        drawCircle(SlateInk, s * 0.032f, Offset(cx + s * 0.07f + eyeShiftX, cy - s * 0.14f + hop))
    }
}
