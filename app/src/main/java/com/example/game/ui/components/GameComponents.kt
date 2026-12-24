package com.example.game.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.BattleWeather
import com.example.game.model.MonType
import com.example.game.model.StatusCondition
import com.example.ui.theme.HpGreen
import com.example.ui.theme.HpRed
import com.example.ui.theme.HpYellow
import com.example.ui.theme.MonCrimson
import com.example.ui.theme.MonGoldBright
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SlateInk
import com.example.ui.theme.XpBlue

@Composable
fun TypeBadge(
    type: MonType,
    modifier: Modifier = Modifier
) {
    val darkText = type == MonType.ELECTRIC || type == MonType.ICE
    Surface(
        modifier = modifier,
        color = type.color,
        shape = RoundedCornerShape(50),
        shadowElevation = 0.dp
    ) {
        Text(
            text = type.label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.4.sp),
            color = if (darkText) SlateInk else Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun StatusBadge(
    status: StatusCondition,
    modifier: Modifier = Modifier
) {
    if (status == StatusCondition.NONE) return
    Surface(
        modifier = modifier,
        color = status.color,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = status.shortTag,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
            color = if (status == StatusCondition.PARALYZE) SlateInk else Color.White,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
        )
    }
}

@Composable
fun WeatherBadge(
    weather: BattleWeather,
    modifier: Modifier = Modifier
) {
    if (weather == BattleWeather.CLEAR) return
    val bg = when (weather) {
        BattleWeather.SUN -> Color(0xFFFF8F00)
        BattleWeather.SNOW -> Color(0xFF29B6F6)
        BattleWeather.STORM -> Color(0xFF455A64)
        BattleWeather.CLEAR -> Color.Transparent
    }
    Surface(
        modifier = modifier,
        color = bg.copy(alpha = 0.9f),
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = weather.label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun HpBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 360),
        label = "hp_bar"
    )
    val barColor = when {
        animatedFraction > 0.5f -> HpGreen
        animatedFraction > 0.22f -> HpYellow
        else -> HpRed
    }
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF2B3136))
            .border(1.5.dp, SlateInk, RoundedCornerShape(50))
            .padding(1.5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedFraction)
                .height(height)
                .clip(RoundedCornerShape(50))
                .background(barColor)
        )
    }
}

@Composable
fun XpBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Dp = 5.dp
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 420),
        label = "xp_bar"
    )
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF1F272B))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedFraction)
                .height(height)
                .clip(RoundedCornerShape(50))
                .background(XpBlue)
        )
    }
}

@Composable
fun CaptureBallIcon(
    modifier: Modifier = Modifier,
    topColor: Color = MonCrimson,
    centerColor: Color = MonGoldBright
) {
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        // Bottom cream half
        drawCircle(color = ParchmentLight, radius = r * 0.92f, center = c)
        // Top colored arc
        drawArc(
            color = topColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(c.x - r * 0.92f, c.y - r * 0.92f),
            size = androidx.compose.ui.geometry.Size(r * 1.84f, r * 1.84f)
        )
        // Belt line
        drawLine(
            color = SlateInk,
            start = Offset(c.x - r * 0.92f, c.y),
            end = Offset(c.x + r * 0.92f, c.y),
            strokeWidth = r * 0.24f
        )
        // Outer outline
        drawCircle(
            color = SlateInk,
            radius = r * 0.92f,
            center = c,
            style = Stroke(width = r * 0.14f)
        )
        // Center button
        drawCircle(color = SlateInk, radius = r * 0.34f, center = c)
        drawCircle(color = centerColor, radius = r * 0.20f, center = c)
    }
}

@Composable
fun RetroPanel(
    modifier: Modifier = Modifier,
    backgroundColor: Color = ParchmentLight,
    borderColor: Color = ParchmentBorder,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(2.5.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        content()
    }
}

@Composable
fun StatMiniChip(label: String, value: String, accent: Color = MaterialTheme.colorScheme.primary) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
    }
}

@Composable
fun HudStatPill(
    label: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(SlateInk.copy(alpha = 0.84f))
            .border(1.5.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        icon()
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp),
            color = ParchmentLight
        )
    }
}

@Composable
fun BadgePip(earned: Boolean, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(14.dp)
            .clip(CircleShape)
            .background(if (earned) color else Color(0xFF3E4C54))
            .border(1.5.dp, if (earned) Color.White else Color(0xFF607078), CircleShape)
    )
}
