package com.example.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.data.GameCatalog
import com.example.game.model.ItemCategory
import com.example.game.model.MAX_TEAM_SIZE
import com.example.game.model.MonType
import com.example.game.model.MonsterInstance
import com.example.game.model.PlayerSaveState
import com.example.game.model.StoreProductDef
import com.example.game.ui.components.CaptureBallIcon
import com.example.game.ui.components.CreatureSprite
import com.example.game.ui.components.HpBar
import com.example.game.ui.components.StatMiniChip
import com.example.game.ui.components.TypeBadge
import com.example.game.ui.components.XpBar
import com.example.ui.theme.MonCrimson
import com.example.ui.theme.MonEmerald
import com.example.ui.theme.MonGoldBright
import com.example.ui.theme.MonSapphire

private enum class TeamFilter { ALL, TEAM, BOX }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TeamScreen(
    team: List<MonsterInstance>,
    box: List<MonsterInstance>,
    bag: Map<String, Int>,
    onSetLead: (Long) -> Unit,
    onToggleTeamMembership: (Long) -> Unit,
    onOpenDetail: (Long) -> Unit,
    onQuickHeal: (String, Long) -> Unit,
    onHealCenterShortcut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val all = team + box
    var selectedFilter by remember { mutableStateOf(TeamFilter.ALL) }
    val filtered = when (selectedFilter) {
        TeamFilter.ALL -> all
        TeamFilter.TEAM -> team
        TeamFilter.BOX -> box
    }
    val potionCount = bag["trank"] ?: 0
    val reviveCount = bag["beleber"] ?: 0
    val candyCount = bag["sonderbonbon"] ?: 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .widthIn(max = 600.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Dein Team",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${team.size}/$MAX_TEAM_SIZE im Team • ${box.size} in der Box",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(
                onClick = onHealCenterShortcut,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("team_heal_all_button")
            ) {
                Icon(Icons.Rounded.LocalHospital, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Heilen")
            }
        }
        Spacer(Modifier.height(8.dp))

        // Filter-Chips: Alle / Team / Box
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            FilterChip(
                selected = selectedFilter == TeamFilter.ALL,
                onClick = { selectedFilter = TeamFilter.ALL },
                label = { Text("Alle (${all.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("filter_all")
            )
            FilterChip(
                selected = selectedFilter == TeamFilter.TEAM,
                onClick = { selectedFilter = TeamFilter.TEAM },
                leadingIcon = {
                    Icon(
                        Icons.Rounded.Groups,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = { Text("Team (${team.size}/$MAX_TEAM_SIZE)") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MonEmerald.copy(alpha = 0.22f),
                    selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                    selectedLeadingIconColor = MonEmerald
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("filter_team")
            )
            FilterChip(
                selected = selectedFilter == TeamFilter.BOX,
                onClick = { selectedFilter = TeamFilter.BOX },
                leadingIcon = {
                    Icon(
                        Icons.Rounded.Inventory2,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = { Text("Box (${box.size})") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MonSapphire.copy(alpha = 0.2f),
                    selectedLabelColor = MaterialTheme.colorScheme.onSurface,
                    selectedLeadingIconColor = MonSapphire
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("filter_box")
            )
        }
        Spacer(Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = when (selectedFilter) {
                        TeamFilter.ALL -> "Du hast noch keine Monster gefangen."
                        TeamFilter.TEAM -> "Dein Team ist leer."
                        TeamFilter.BOX -> "Keine Monster in der Box.\nDu kannst bis zu $MAX_TEAM_SIZE Monster direkt im Team mitnehmen."
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.uid }) { mon ->
                    val isInBox = mon.slotIndex >= MAX_TEAM_SIZE
                    val isLead = !isInBox && mon.slotIndex == 0
                    val sp = GameCatalog.species[mon.speciesId]
                    val borderColor = when {
                        isLead -> MonGoldBright
                        isInBox -> MaterialTheme.colorScheme.outlineVariant
                        else -> mon.type.color.copy(alpha = 0.65f)
                    }
                    Surface(
                        color = if (isInBox) {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(if (isLead) 2.5.dp else 1.5.dp, borderColor),
                        tonalElevation = if (isLead) 4.dp else 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenDetail(mon.uid) }
                            .testTag("monster_card_${mon.uid}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CreatureSprite(
                                    speciesId = mon.speciesId,
                                    evolved = mon.evolved,
                                    isShiny = mon.isShiny,
                                    majestic = mon.level >= 25,
                                    animated = !mon.isFainted,
                                    modifier = Modifier.size(84.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = (if (mon.isShiny) "★ " else "") + mon.displayName,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        if (isLead) {
                                            Icon(
                                                Icons.Rounded.Star,
                                                contentDescription = "Anführer",
                                                tint = MonGoldBright,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        if (mon.evolved) {
                                            Icon(
                                                Icons.Rounded.AutoAwesome,
                                                contentDescription = "Entwickelt",
                                                tint = MonGoldBright,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        TypeBadge(mon.type)
                                        com.example.game.ui.components.StatusBadge(mon.status)
                                        Text(
                                            text = "Lv. ${mon.level}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Surface(
                                            color = if (isInBox) {
                                                MonSapphire.copy(alpha = 0.18f)
                                            } else {
                                                MonEmerald.copy(alpha = 0.2f)
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = if (isInBox) "BOX" else "TEAM",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (isInBox) MonSapphire else MonEmerald,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        HpBar(mon.hpFraction, modifier = Modifier.weight(1f))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "${mon.currentHp}/${mon.maxHp} KP",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    XpBar(mon.xpFraction, modifier = Modifier.fillMaxWidth())
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                StatMiniChip("ANG", "${mon.attack}", MonCrimson)
                                StatMiniChip("VER", "${mon.defense}", MonSapphire)
                                StatMiniChip("INIT", "${mon.speed}", MonEmerald)
                                StatMiniChip("EVO", if (mon.evolved) "MAX" else "Lv.${sp?.evolveLevel ?: 8}", mon.type.color)
                            }

                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (isInBox) {
                                    Button(
                                        onClick = { onToggleTeamMembership(mon.uid) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MonEmerald),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("to_team_${mon.uid}")
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Ins Team", color = Color.White, maxLines = 1)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onToggleTeamMembership(mon.uid) },
                                        enabled = team.size > 1,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("to_box_${mon.uid}")
                                    ) {
                                        Icon(Icons.Rounded.Inventory2, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("In Box", maxLines = 1)
                                    }
                                }
                                if (!isLead) {
                                    Button(
                                        onClick = { onSetLead(mon.uid) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = mon.type.color),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("set_lead_${mon.uid}")
                                    ) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(stringResource(R.string.action_set_lead), color = Color.White, maxLines = 1)
                                    }
                                }
                                if (mon.isFainted && reviveCount > 0) {
                                    Button(
                                        onClick = { onQuickHeal("beleber", mon.uid) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MonGoldBright, contentColor = Color.Black),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Beleber (×$reviveCount)", maxLines = 1)
                                    }
                                } else if (!mon.isFainted && mon.currentHp < mon.maxHp && potionCount > 0) {
                                    Button(
                                        onClick = { onQuickHeal("trank", mon.uid) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MonEmerald),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Trank (×$potionCount)", maxLines = 1)
                                    }
                                }
                                if (candyCount > 0 && mon.level < GameCatalog.MAX_LEVEL) {
                                    Button(
                                        onClick = { onQuickHeal("sonderbonbon", mon.uid) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD81B60)),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("use_candy_${mon.uid}")
                                    ) {
                                        Text("+1 Lv (×$candyCount)", color = Color.White, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BagScreen(
    coins: Int,
    bag: Map<String, Int>,
    team: List<MonsterInstance>,
    save: PlayerSaveState,
    billingConnected: Boolean,
    billingStatusText: String,
    storePrices: Map<String, String>,
    initialTab: String = "ALL",
    onBuyItem: (String) -> Unit,
    onUseItemOnMonster: (String, Long) -> Unit,
    onUseWorldItem: (String) -> Unit,
    onBuyStoreProduct: (StoreProductDef) -> Unit,
    onClaimDailyBonus: () -> Unit,
    onRestorePurchases: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedItemForUse by remember { mutableStateOf<String?>(null) }
    var bagTab by remember(initialTab) { mutableStateOf(initialTab) }
    val filteredItems = remember(bagTab) {
        when (bagTab) {
            "BALL" -> GameCatalog.items.filter { it.category == ItemCategory.BALL }
            "HEAL" -> GameCatalog.items.filter {
                it.category == ItemCategory.HEAL || it.category == ItemCategory.REVIVE ||
                    it.category == ItemCategory.STATUS_HEAL || it.category == ItemCategory.PP_RESTORE
            }
            "SPECIAL" -> GameCatalog.items.filter {
                it.category == ItemCategory.LEVEL_UP || it.category == ItemCategory.REPEL || it.category == ItemCategory.ESCAPE
            }
            else -> GameCatalog.items
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .widthIn(max = 600.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Beutel & Markt",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable { bagTab = "PREMIUM" }
                    .testTag("bag_coin_pill")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = Color(0xFFB26A00), modifier = Modifier.size(18.dp))
                    Text(
                        text = "$coins",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Icon(Icons.Rounded.Add, contentDescription = "Münzen holen", tint = Color(0xFFB26A00), modifier = Modifier.size(16.dp))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf(
                "ALL" to "Alle",
                "BALL" to "Bälle",
                "HEAL" to "Heilung",
                "SPECIAL" to "Spezial",
                "PREMIUM" to "Premium ★"
            ).forEach { (id, label) ->
                val isPremium = id == "PREMIUM"
                FilterChip(
                    selected = bagTab == id,
                    onClick = { bagTab = id },
                    label = {
                        Text(
                            text = label,
                            fontWeight = if (isPremium) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = if (isPremium) {
                        FilterChipDefaults.filterChipColors(
                            containerColor = MonGoldBright.copy(alpha = 0.22f),
                            labelColor = Color(0xFF7C4A00),
                            selectedContainerColor = MonGoldBright,
                            selectedLabelColor = Color(0xFF2B1B00)
                        )
                    } else {
                        FilterChipDefaults.filterChipColors()
                    },
                    border = if (isPremium) BorderStroke(1.2.dp, Color(0xFFD49000)) else FilterChipDefaults.filterChipBorder(enabled = true, selected = bagTab == id),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("bag_tab_$id")
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        if (bagTab == "PREMIUM") {
            PremiumShopSection(
                save = save,
                billingConnected = billingConnected,
                billingStatusText = billingStatusText,
                storePrices = storePrices,
                onBuyProduct = onBuyStoreProduct,
                onClaimDailyBonus = onClaimDailyBonus,
                onRestorePurchases = onRestorePurchases
            )
            return@Column
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredItems, key = { it.id }) { item ->
                val count = bag[item.id] ?: 0
                val isExpanded = selectedItemForUse == item.id
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                if (item.category == ItemCategory.BALL) {
                                    CaptureBallIcon(
                                        topColor = when (item.id) {
                                            "meisterball" -> Color(0xFF8E24AA)
                                            "superball" -> MonSapphire
                                            else -> MonCrimson
                                        },
                                        modifier = Modifier.size(30.dp)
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
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.name}  (×$count)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onBuyItem(item.id) },
                                enabled = coins >= item.price,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MonSapphire),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("bag_buy_${item.id}")
                            ) {
                                Icon(Icons.Rounded.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${item.price} M")
                            }
                            if (item.category != ItemCategory.BALL && count > 0) {
                                val isWorldOnly = item.category == ItemCategory.REPEL || item.category == ItemCategory.ESCAPE
                                OutlinedButton(
                                    onClick = {
                                        if (isWorldOnly) onUseWorldItem(item.id)
                                        else selectedItemForUse = if (isExpanded) null else item.id
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Text(if (!isWorldOnly && isExpanded) "Abbrechen" else stringResource(R.string.action_use))
                                }
                            }
                        }

                        if (isExpanded && team.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                team.forEach { mon ->
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onUseItemOnMonster(item.id, mon.uid)
                                                selectedItemForUse = null
                                            }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        ) {
                                            Text(mon.name, style = MaterialTheme.typography.titleMedium)
                                            Text("${mon.currentHp}/${mon.maxHp} KP", style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DexScreen(
    seenSpecies: Set<String>,
    caughtSpecies: Set<String>,
    onChallengeLegendary: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDexId by remember { mutableStateOf<String?>("glurak") }
    var dexFilter by remember { mutableStateOf("ALL") }
    var selectedType by remember { mutableStateOf<MonType?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    val selectedSp = selectedDexId?.let { GameCatalog.species[it] }
    val filteredSpecies = remember(dexFilter, selectedType, searchQuery, caughtSpecies) {
        val query = searchQuery.trim().lowercase()
        GameCatalog.speciesList.filter { sp ->
            val matchStatus = when (dexFilter) {
                "CAUGHT" -> caughtSpecies.contains(sp.id)
                "LEGEND" -> sp.isLegendary || sp.id == "glurak"
                "MISSING" -> !caughtSpecies.contains(sp.id)
                else -> true
            }
            val matchType = selectedType == null || sp.type == selectedType
            val matchSearch = query.isEmpty() ||
                sp.name.lowercase().contains(query) ||
                sp.dexNumber.toString().padStart(3, '0').contains(query) ||
                sp.type.label.lowercase().contains(query)
            matchStatus && matchType && matchSearch
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .widthIn(max = 600.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "MonDex",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "${caughtSpecies.size}/${GameCatalog.speciesList.size} GEFANGEN",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Monster, Typ oder #Nr. suchen…") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Suche löschen")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dex_search_input")
        )
        Spacer(Modifier.height(4.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                FilterChip(
                    selected = selectedType == null,
                    onClick = { selectedType = null },
                    label = { Text("Alle Typen") },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
            items(MonType.entries) { monType ->
                FilterChip(
                    selected = selectedType == monType,
                    onClick = { selectedType = if (selectedType == monType) null else monType },
                    label = { Text(monType.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = monType.color.copy(alpha = 0.28f),
                        selectedLabelColor = MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("dex_type_${monType.name.lowercase()}")
                )
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            listOf("ALL" to "Alle", "CAUGHT" to "Gefangen", "MISSING" to "Fehlt", "LEGEND" to "Legendär").forEach { (id, label) ->
                FilterChip(
                    selected = dexFilter == id,
                    onClick = { dexFilter = id },
                    label = { Text(label) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))

        if (selectedSp != null) {
            val isSeen = seenSpecies.contains(selectedSp.id) || caughtSpecies.contains(selectedSp.id)
            val isCaught = caughtSpecies.contains(selectedSp.id)
            val spot = GameCatalog.legendarySpots.firstOrNull { it.speciesId == selectedSp.id }
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(
                    2.dp,
                    if (selectedSp.isLegendary || selectedSp.id == "glurak") MonGoldBright
                    else if (isCaught) selectedSp.type.color
                    else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CreatureSprite(
                            speciesId = selectedSp.id,
                            silhouette = !isSeen && spot == null,
                            majestic = selectedSp.isLegendary || selectedSp.id == "glurak",
                            animated = isCaught || spot != null,
                            modifier = Modifier.size(96.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "#%03d %s".format(
                                        selectedSp.dexNumber,
                                        if (isSeen || spot != null) selectedSp.name else "???"
                                    ),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (isCaught) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Gefangen", tint = MonEmerald, modifier = Modifier.size(18.dp))
                                } else if (selectedSp.isLegendary) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = "Legendär", tint = MonGoldBright, modifier = Modifier.size(18.dp))
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            if (isSeen || spot != null) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    TypeBadge(selectedSp.type)
                                    Text(
                                        text = selectedSp.habitat,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = selectedSp.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Text(
                                    text = "Noch nicht entdeckt! Durchstreife hohes Gras, Vulkan oder Eisgipfel.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (spot != null) {
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onChallengeLegendary(spot.speciesId, spot.level) },
                            colors = ButtonDefaults.buttonColors(containerColor = selectedSp.type.color),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("challenge_legendary_${spot.speciesId}")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MonGoldBright, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${selectedSp.name} (Lv. ${spot.level}) herausfordern",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }

        if (filteredSpecies.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Keine Monster gefunden. Ändere Suche oder Typ-Filter.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredSpecies, key = { it.id }) { sp ->
                    val isCaught = caughtSpecies.contains(sp.id)
                    val isSpot = GameCatalog.legendarySpots.any { it.speciesId == sp.id }
                    val isSeen = seenSpecies.contains(sp.id) || isCaught || isSpot
                    val isSelected = selectedDexId == sp.id
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            if (isSelected) 2.5.dp else 1.5.dp,
                            when {
                                isCaught -> sp.type.color
                                sp.isLegendary || sp.id == "glurak" -> MonGoldBright.copy(alpha = 0.78f)
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            }
                        ),
                        modifier = Modifier
                            .clickable { selectedDexId = sp.id }
                            .testTag("dex_card_${sp.id}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "#%03d".format(sp.dexNumber),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (isCaught) {
                                    CaptureBallIcon(modifier = Modifier.size(13.dp))
                                } else if (sp.isLegendary || sp.id == "glurak") {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = "Legendär",
                                        tint = MonGoldBright,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            CreatureSprite(
                                speciesId = sp.id,
                                silhouette = !isSeen,
                                majestic = sp.isLegendary || sp.id == "glurak",
                                animated = false,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isSeen) sp.name else "???",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
