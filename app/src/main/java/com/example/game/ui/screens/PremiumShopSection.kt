package com.example.game.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.GameCatalog
import com.example.game.model.PlayerSaveState
import com.example.game.model.StoreProductDef
import com.example.game.model.StoreProductKind
import com.example.ui.theme.MonEmerald
import com.example.ui.theme.MonGoldBright
import com.example.ui.theme.MonSapphire

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PremiumShopSection(
    save: PlayerSaveState,
    billingConnected: Boolean,
    billingStatusText: String,
    storePrices: Map<String, String>,
    onBuyProduct: (StoreProductDef) -> Unit,
    onClaimDailyBonus: () -> Unit,
    onRestorePurchases: () -> Unit,
    modifier: Modifier = Modifier
) {
    val today = System.currentTimeMillis() / 86_400_000L
    val bonusAvailable = save.lastDailyBonusDay != today

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Daily Login Bonus Card (drives daily return engagement!)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(2.dp, MonGoldBright),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF4A148C), Color(0xFF880E4F))
                            )
                        )
                        .padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MonGoldBright.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = MonGoldBright,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Tagesbonus • Serie Tag ${save.dailyStreak}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = if (bonusAvailable) "Gratis Münzen abholen!" else "Morgen gibt es den nächsten Bonus!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onClaimDailyBonus,
                        enabled = bonusAvailable,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MonGoldBright,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("claim_daily_bonus_button")
                    ) {
                        Text(if (bonusAvailable) "Abholen" else "✓", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Honest Google Play status banner
        item {
            Surface(
                color = if (billingConnected) MonEmerald.copy(alpha = 0.14f) else Color(0xFFFFF8E1),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (billingConnected) MonEmerald else Color(0xFFFFB300)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = if (billingConnected) MonEmerald else Color(0xFFE65100),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = billingStatusText,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF1F2428)
                        )
                        Text(
                            text = "Echte Zahlungen laufen sicher über Google Play (keine Kreditkarten-Eingabe in der App).",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF455A64)
                        )
                    }
                }
            }
        }

        // Active Perks Row
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PerkPill("VIP 2× Münzen", save.vipPassOwned, Color(0xFF6A1B9A))
                PerkPill("Shiny 3×", save.shinyCharmOwned, Color(0xFF00ACC1))
                PerkPill("EP +50%", save.expBoosterOwned, MonEmerald)
            }
        }

        // Real-money Store Products
        items(GameCatalog.storeProducts, key = { it.productId }) { product ->
            val owned = when (product.kind) {
                StoreProductKind.VIP_PASS -> save.vipPassOwned
                StoreProductKind.SHINY_CHARM -> save.shinyCharmOwned
                StoreProductKind.EXP_BOOSTER -> save.expBoosterOwned
                StoreProductKind.STARTER_BUNDLE -> save.starterBundleClaimed
                else -> false
            }
            val displayPrice = storePrices[product.productId] ?: product.fallbackPriceEur

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    width = if (product.badgeLabel != null) 2.dp else 1.5.dp,
                    color = if (owned) MonEmerald else product.accentColor.copy(alpha = 0.72f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("store_product_${product.productId}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(product.accentColor.copy(alpha = 0.16f))
                        ) {
                            Icon(
                                imageVector = when (product.kind) {
                                    StoreProductKind.COINS -> Icons.Rounded.MonetizationOn
                                    StoreProductKind.MASTER_BALL_PACK -> Icons.Rounded.Diamond
                                    StoreProductKind.VIP_PASS -> Icons.Rounded.WorkspacePremium
                                    StoreProductKind.SHINY_CHARM -> Icons.Rounded.AutoAwesome
                                    StoreProductKind.EXP_BOOSTER -> Icons.Rounded.TrendingUp
                                    StoreProductKind.STARTER_BUNDLE -> Icons.Rounded.CardGiftcard
                                },
                                contentDescription = null,
                                tint = product.accentColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = product.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (product.badgeLabel != null && !owned) {
                                    Surface(
                                        color = product.accentColor,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = product.badgeLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = product.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "ID: ${product.productId}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onBuyProduct(product) },
                        enabled = !owned,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (owned) MonEmerald else product.accentColor
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("buy_store_${product.productId}")
                    ) {
                        if (owned) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Bereits aktiviert", color = Color.White, fontWeight = FontWeight.Bold)
                        } else {
                            Text(
                                text = "Kaufen – $displayPrice",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Restore Purchases Button (mandatory best practice for Google Play non-consumables!)
        item {
            OutlinedButton(
                onClick = onRestorePurchases,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("restore_purchases_button")
            ) {
                Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Käufe wiederherstellen")
            }
        }
    }
}

@Composable
private fun PerkPill(label: String, active: Boolean, color: Color) {
    Surface(
        color = if (active) color.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, if (active) color else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Text(
            text = if (active) "✓ $label" else label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (active) color else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
