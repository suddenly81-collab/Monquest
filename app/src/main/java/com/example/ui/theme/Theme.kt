package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MonQuestLightColors = lightColorScheme(
    primary = MonCrimson,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD6),
    onPrimaryContainer = MonCrimsonDark,
    secondary = MonEmerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFC8E6C9),
    onSecondaryContainer = MonMeadowDark,
    tertiary = MonGold,
    onTertiary = SlateInk,
    tertiaryContainer = Color(0xFFFFECB3),
    onTertiaryContainer = Color(0xFF4E3400),
    background = ParchmentWarm,
    onBackground = SlateInk,
    surface = ParchmentLight,
    onSurface = SlateInk,
    surfaceVariant = Color(0xFFEDE3CA),
    onSurfaceVariant = Color(0xFF53493B),
    outline = ParchmentBorder
)

private val MonQuestDarkColors = darkColorScheme(
    primary = Color(0xFFFF5252),
    onPrimary = Color(0xFF3E0000),
    primaryContainer = MonCrimsonDark,
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = MonEmeraldBright,
    onSecondary = Color(0xFF00390B),
    secondaryContainer = MonMeadowDark,
    onSecondaryContainer = Color(0xFFC8E6C9),
    tertiary = MonGoldBright,
    onTertiary = Color(0xFF3D2A00),
    tertiaryContainer = Color(0xFF6B4E00),
    onTertiaryContainer = Color(0xFFFFECB3),
    background = SlateNight,
    onBackground = ParchmentLight,
    surface = SlateCardDark,
    onSurface = ParchmentLight,
    surfaceVariant = Color(0xFF28363E),
    onSurfaceVariant = Color(0xFFC3D0D6),
    outline = SlateCardBorder
)

val MonQuestShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MonQuestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MonQuestDarkColors else MonQuestLightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MonQuestTypography,
        shapes = MonQuestShapes,
        content = content
    )
}
