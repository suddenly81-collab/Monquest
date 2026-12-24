package com.example.game.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.data.GameCatalog
import com.example.game.data.WorldMapGenerator
import com.example.game.model.MonsterInstance
import com.example.game.model.PlayerSaveState
import com.example.game.model.UiOverlay
import com.example.game.ui.components.CreatureSprite
import com.example.game.ui.components.HpBar
import com.example.game.ui.components.StatMiniChip
import com.example.game.ui.components.StatusBadge
import com.example.game.ui.components.TypeBadge
import com.example.ui.theme.MonCrimson
import com.example.ui.theme.MonEmerald
import com.example.ui.theme.MonGoldBright
import com.example.ui.theme.MonSapphire

@Composable
fun MonQuestOverlayHost(
    overlay: UiOverlay?,
    save: PlayerSaveState,
    monsters: List<MonsterInstance>,
    bag: Map<String, Int>,
    onBuyItem: (String) -> Unit,
    onOpenPremiumShop: () -> Unit,
    onTravelTo: (String) -> Unit,
    onRenameMonster: (Long, String) -> Unit,
    onReleaseMonster: (Long) -> Unit,
    onDismiss: () -> Unit,
    onConfirmReset: () -> Unit
) {
    when (overlay) {
        is UiOverlay.Dialog -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text(overlay.title, style = MaterialTheme.typography.headlineMedium) },
                text = { Text(overlay.message, style = MaterialTheme.typography.bodyLarge) },
                confirmButton = {
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("dialog_ok_button")
                    ) {
                        Text(stringResource(R.string.action_ok))
                    }
                }
            )
        }

        is UiOverlay.Shop -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Markt", style = MaterialTheme.typography.headlineMedium)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = Color(0xFFB26A00), modifier = Modifier.size(18.dp))
                            Text("${save.coins}", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .heightIn(max = 380.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Button(
                            onClick = {
                                onDismiss()
                                onOpenPremiumShop()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MonGoldBright,
                                contentColor = Color(0xFF2B1B00)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("shop_open_premium_button")
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Münzen, VIP & Premium-Shop", fontWeight = FontWeight.Bold)
                        }
                        GameCatalog.items.forEach { item ->
                            val owned = bag[item.id] ?: 0
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${item.name} (×$owned)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                        Text(item.description, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Button(
                                        onClick = { onBuyItem(item.id) },
                                        enabled = save.coins >= item.price,
                                        colors = ButtonDefaults.buttonColors(containerColor = MonSapphire),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("shop_buy_${item.id}")
                                    ) {
                                        Text("${item.price}")
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("shop_close_button")
                    ) {
                        Text(stringResource(R.string.action_close))
                    }
                }
            )
        }

        is UiOverlay.TownMap -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Flight, contentDescription = null, tint = MonSapphire)
                        Text("Regionen-Karte", style = MaterialTheme.typography.headlineMedium)
                    }
                },
                text = {
                    val minimapBitmap = remember {
                        val w = WorldMapGenerator.WIDTH
                        val h = WorldMapGenerator.HEIGHT
                        val pixels = IntArray(w * h)
                        for (y in 0 until h) {
                            for (x in 0 until w) {
                                pixels[y * w + x] = WorldMapGenerator.biomeMinimapColor(x, y).toInt()
                            }
                        }
                        Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888).asImageBitmap()
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .heightIn(max = 460.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1.15f)
                                .clip(RoundedCornerShape(14.dp))
                                .border(2.dp, MonGoldBright.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                        ) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                drawImage(
                                    image = minimapBitmap,
                                    dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                                    filterQuality = FilterQuality.None
                                )
                                val sx = size.width / WorldMapGenerator.WIDTH.toFloat()
                                val sy = size.height / WorldMapGenerator.HEIGHT.toFloat()
                                // Arena markers (orange)
                                GameCatalog.trainers.filter { it.isArena }.forEach { tr ->
                                    drawCircle(
                                        color = Color(0xFFFF8F00),
                                        radius = 4.5f,
                                        center = Offset((tr.mapX + 0.5f) * sx, (tr.mapY + 0.5f) * sy)
                                    )
                                }
                                // Legendary shrine markers (gold)
                                GameCatalog.legendarySpots.forEach { sp ->
                                    drawCircle(
                                        color = MonGoldBright,
                                        radius = 3.2f,
                                        center = Offset((sp.mapX + 0.5f) * sx, (sp.mapY + 0.5f) * sy)
                                    )
                                }
                                // Player position marker (crimson + white ring)
                                val px = (save.mapX + 0.5f) * sx
                                val py = (save.mapY + 0.5f) * sy
                                drawCircle(Color.White, radius = 8f, center = Offset(px, py))
                                drawCircle(MonCrimson, radius = 5.5f, center = Offset(px, py))
                                drawCircle(Color.Black, radius = 8f, center = Offset(px, py), style = Stroke(width = 1.5f))
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            MiniMapLegendDot(MonCrimson, "Du")
                            MiniMapLegendDot(Color(0xFFFF8F00), "Arena")
                            MiniMapLegendDot(MonGoldBright, "Legende")
                        }
                        Text(
                            text = "80×80 Kontinent (6.400 Felder) • Orden: ${save.badgeCount}/12",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        GameCatalog.travelDestinations.forEach { dest ->
                            val unlocked = save.badgeCount >= dest.minBadges
                            Surface(
                                color = if (unlocked) dest.accentColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.5.dp, if (unlocked) dest.accentColor else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(dest.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                        Text(
                                            text = if (unlocked) dest.subtitle else "Benötigt ${dest.minBadges} Orden",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Button(
                                        onClick = { onTravelTo(dest.id) },
                                        enabled = unlocked,
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = dest.accentColor),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("fly_to_${dest.id}")
                                    ) {
                                        Icon(
                                            if (unlocked) Icons.Rounded.Flight else Icons.Rounded.Lock,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) {
                        Text(stringResource(R.string.action_close))
                    }
                }
            )
        }

        is UiOverlay.MonsterDetail -> {
            val mon = monsters.firstOrNull { it.uid == overlay.uid }
            if (mon == null) {
                onDismiss()
                return
            }
            val sp = GameCatalog.species[mon.speciesId]
            var nicknameInput by remember(mon.uid) { mutableStateOf(mon.nickname) }
            var confirmRelease by remember(mon.uid) { mutableStateOf(false) }

            AlertDialog(
                onDismissRequest = onDismiss,
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = (if (mon.isShiny) "★ " else "") + mon.displayName,
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.weight(1f)
                        )
                        StatusBadge(mon.status)
                    }
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CreatureSprite(
                                speciesId = mon.speciesId,
                                evolved = mon.evolved,
                                isShiny = mon.isShiny,
                                animated = true,
                                modifier = Modifier.size(84.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    TypeBadge(mon.type)
                                    Text("Lv. ${mon.level}", style = MaterialTheme.typography.titleMedium)
                                }
                                HpBar(mon.hpFraction, modifier = Modifier.fillMaxWidth())
                                Text("${mon.currentHp}/${mon.maxHp} KP", style = MaterialTheme.typography.labelMedium)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFE91E63), modifier = Modifier.size(14.dp))
                                    LinearProgressIndicator(
                                        progress = { mon.friendship / 255f },
                                        color = Color(0xFFE91E63),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                    Text("${mon.friendship}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            StatMiniChip("ANG", "${mon.attack}", MonCrimson)
                            StatMiniChip("VER", "${mon.defense}", MonSapphire)
                            StatMiniChip("INIT", "${mon.speed}", MonEmerald)
                            StatMiniChip(
                                "EVO",
                                when {
                                    sp?.evolveToSpeciesId != null -> "Lv.${sp.evolveLevel}"
                                    mon.evolved -> "MAX"
                                    else -> "Lv.${sp?.evolveLevel ?: 12}"
                                },
                                mon.type.color
                            )
                        }

                        // Nickname editor
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = nicknameInput,
                                onValueChange = { nicknameInput = it.take(16) },
                                label = { Text("Spitzname") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onRenameMonster(mon.uid, nicknameInput) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("OK")
                            }
                        }

                        // Move list with AP/PP
                        Text("Attacken & AP", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        sp?.moves?.mapNotNull { GameCatalog.moves[it] }?.forEach { move ->
                            val left = mon.movePp[move.id] ?: move.maxPp
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(move.name, style = MaterialTheme.typography.labelLarge)
                                        Text(move.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text("AP $left/${move.maxPp}", style = MaterialTheme.typography.labelMedium, color = MonSapphire)
                                }
                            }
                        }

                        // Release option
                        if (confirmRelease) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { onReleaseMonster(mon.uid) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MonCrimson),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                                ) {
                                    Text("Wirklich freilassen?")
                                }
                                OutlinedButton(
                                    onClick = { confirmRelease = false },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("Nein")
                                }
                            }
                        } else if (monsters.size > 1) {
                            OutlinedButton(
                                onClick = { confirmRelease = true },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Monster freilassen")
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) {
                        Text(stringResource(R.string.action_close))
                    }
                }
            )
        }

        is UiOverlay.HallOfFame -> {
            val team = monsters.filter { it.slotIndex in 0 until 12 }.sortedBy { it.slotIndex }
            AlertDialog(
                onDismissRequest = onDismiss,
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MonGoldBright)
                        Text("Ruhmeshalle!", style = MaterialTheme.typography.headlineMedium)
                    }
                },
                text = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "Herzlichen Glückwunsch, neuer Champion!\nSieg #${save.hallOfFameCount} • Orden: ${save.badgeCount}/12",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        team.forEach { mon ->
                            Surface(
                                color = mon.type.color.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    CreatureSprite(
                                        speciesId = mon.speciesId,
                                        evolved = mon.evolved,
                                        isShiny = mon.isShiny,
                                        animated = false,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Text(
                                        text = "${mon.displayName} (Lv. ${mon.level})",
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = MonGoldBright, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = MonGoldBright, contentColor = Color.Black),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Weiter spielen!")
                    }
                }
            )
        }

        is UiOverlay.ResetConfirm -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Neues Abenteuer?", style = MaterialTheme.typography.headlineMedium) },
                text = {
                    Text(
                        "Dein aktueller Speicherstand wird durch einen neuen Start ersetzt. Möchtest du einen neuen Starter wählen?",
                        style = MaterialTheme.typography.bodyLarge
                    )
                },
                confirmButton = {
                    Button(
                        onClick = onConfirmReset,
                        colors = ButtonDefaults.buttonColors(containerColor = MonCrimson),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("confirm_reset_button")
                    ) {
                        Text(stringResource(R.string.action_restart))
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(12.dp)) {
                        Text(stringResource(R.string.action_back))
                    }
                }
            )
        }

        null -> Unit
    }
}

@Composable
private fun MiniMapLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
