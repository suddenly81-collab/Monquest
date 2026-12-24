package com.example.game.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.game.data.GameCatalog
import com.example.game.ui.components.CreatureSprite
import com.example.game.ui.components.StatMiniChip
import com.example.game.ui.components.TypeBadge
import com.example.ui.theme.MonCrimson
import com.example.ui.theme.MonEmerald
import com.example.ui.theme.MonMeadowDark
import com.example.ui.theme.ParchmentLight

@Composable
fun StarterScreen(
    selectedStarterId: String,
    onSelectStarter: (String) -> Unit,
    onConfirm: () -> Unit
) {
    val starters = GameCatalog.speciesList.filter { it.isStarter }
    val selected = GameCatalog.species[selectedStarterId] ?: starters.first()
    val previewStats = GameCatalog.calculateStats(selected, level = 5, evolved = false)

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_starter_trio)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1E3C2B), Color(0xFF2E593F), MaterialTheme.colorScheme.background)
                )
            )
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
        ) {
            Text(
                text = stringResource(R.string.starter_heading),
                style = MaterialTheme.typography.headlineLarge,
                color = ParchmentLight,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.starter_subheading),
                style = MaterialTheme.typography.bodyLarge,
                color = ParchmentLight.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))

            AsyncImage(
                model = R.drawable.img_starter_trio,
                contentDescription = stringResource(R.string.cd_starter_trio),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(20.dp))
                    .border(2.5.dp, Color(0xFFFFD54F), RoundedCornerShape(20.dp))
            )

            Spacer(Modifier.height(16.dp))

            // 3 selectable starter cards
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                starters.forEach { sp ->
                    val isSelected = sp.id == selected.id
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.04f else 0.96f,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "starter_scale"
                    )
                    val borderColor by animateColorAsState(
                        targetValue = if (isSelected) sp.type.color else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                        label = "starter_border"
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(if (isSelected) 3.dp else 1.5.dp, borderColor),
                        tonalElevation = if (isSelected) 6.dp else 1.dp,
                        modifier = Modifier
                            .weight(1f)
                            .scale(scale)
                            .clickable { onSelectStarter(sp.id) }
                            .testTag("starter_card_${sp.id}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                        ) {
                            CreatureSprite(
                                speciesId = sp.id,
                                animated = isSelected,
                                modifier = Modifier.size(68.dp)
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = sp.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(4.dp))
                            TypeBadge(sp.type)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Selected starter detail panel
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(2.dp, selected.type.color),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${selected.name} → ${selected.evolvedName}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Entwickelt sich auf Level ${selected.evolveLevel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MonEmerald
                            )
                        }
                        TypeBadge(selected.type)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = selected.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatMiniChip("KP", "${previewStats.maxHp}", MonMeadowDark)
                        StatMiniChip("ANG", "${previewStats.atk}", MonCrimson)
                        StatMiniChip("VER", "${previewStats.def}", MaterialTheme.colorScheme.primary)
                        StatMiniChip("INIT", "${previewStats.spd}", selected.type.color)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = selected.type.color,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("confirm_starter_button")
            ) {
                Text(
                    text = stringResource(R.string.starter_confirm, selected.name),
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
