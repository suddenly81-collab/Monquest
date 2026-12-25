package com.example.game.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.game.data.SpriteArchetype
import com.example.ui.theme.SlateInk

/**
 * 12 distinct, bold, animated Canvas silhouettes so all 216 expanded continent monsters
 * (#25–#240) look expressive, varied, and unmistakably tied to their species archetype.
 */
internal fun DrawScope.drawArchetypeSprite(
    archetype: SpriteArchetype,
    cx: Float,
    cy: Float,
    u: Float,
    primary: Color,
    accent: Color,
    outline: Color,
    stroke: Stroke,
    bob: Float,
    flicker: Float,
    silhouette: Boolean,
    hitFlash: Boolean
) {
    when (archetype) {
        SpriteArchetype.DRAGON -> drawArchDragon(cx, cy, u, primary, accent, outline, stroke, bob, flicker, silhouette, hitFlash)
        SpriteArchetype.PHOENIX -> drawArchPhoenix(cx, cy, u, primary, accent, outline, stroke, bob, silhouette, hitFlash)
        SpriteArchetype.BEAST -> drawArchBeast(cx, cy, u, primary, accent, outline, stroke, silhouette, hitFlash)
        SpriteArchetype.SERPENT -> drawArchSerpent(cx, cy, u, primary, accent, outline, stroke, bob, silhouette, hitFlash)
        SpriteArchetype.GOLEM -> drawArchGolem(cx, cy, u, primary, accent, outline, stroke, silhouette, hitFlash)
        SpriteArchetype.GHOST -> drawArchGhost(cx, cy, u, primary, accent, outline, stroke, bob, flicker, silhouette, hitFlash)
        SpriteArchetype.AQUA -> drawArchAqua(cx, cy, u, primary, accent, outline, stroke, bob, silhouette, hitFlash)
        SpriteArchetype.BEETLE -> drawArchBeetle(cx, cy, u, primary, accent, outline, stroke, bob, silhouette, hitFlash)
        SpriteArchetype.SHELL -> drawArchShell(cx, cy, u, primary, accent, outline, stroke, silhouette, hitFlash)
        SpriteArchetype.BEAR -> drawArchBear(cx, cy, u, primary, accent, outline, stroke, silhouette, hitFlash)
        SpriteArchetype.PIXIE -> drawArchPixie(cx, cy, u, primary, accent, outline, stroke, bob, flicker, silhouette, hitFlash)
        SpriteArchetype.FOX -> drawArchFox(cx, cy, u, primary, accent, outline, stroke, flicker, silhouette, hitFlash)
    }
}

private fun DrawScope.drawArchEyes(
    left: Offset,
    right: Offset,
    r: Float,
    silhouette: Boolean,
    hitFlash: Boolean,
    color: Color = SlateInk
) {
    if (silhouette || hitFlash) return
    val er = r * 1.18f
    // Subtle glowing iris ring for fierce presence
    drawCircle(Color.White, er * 1.16f, left)
    drawCircle(Color.White, er * 1.16f, right)
    drawCircle(color, er, left)
    drawCircle(color, er, right)
    drawCircle(Color(0xFF111827), er * 0.48f, left + Offset(0f, er * 0.08f))
    drawCircle(Color(0xFF111827), er * 0.48f, right + Offset(0f, er * 0.08f))
    drawCircle(Color.White, er * 0.34f, left + Offset(-er * 0.28f, -er * 0.28f))
    drawCircle(Color.White, er * 0.34f, right + Offset(-er * 0.28f, -er * 0.28f))
    // Fierce angled battle brow ridges
    val browStroke = (er * 0.38f).coerceAtLeast(1.8f)
    drawLine(
        color = SlateInk,
        start = left + Offset(-er * 1.05f, -er * 0.92f),
        end = left + Offset(er * 0.95f, -er * 0.56f),
        strokeWidth = browStroke,
        cap = androidx.compose.ui.graphics.StrokeCap.Round
    )
    drawLine(
        color = SlateInk,
        start = right + Offset(er * 1.05f, -er * 0.92f),
        end = right + Offset(-er * 0.95f, -er * 0.56f),
        strokeWidth = browStroke,
        cap = androidx.compose.ui.graphics.StrokeCap.Round
    )
}

private fun DrawScope.drawArchDragon(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, bob: Float, flicker: Float, silhouette: Boolean, hitFlash: Boolean
) {
    val flap = (bob - 0.5f) * u * 0.10f
    // Swept wings
    val wingL = Path().apply {
        moveTo(cx - u * 0.08f, cy - u * 0.04f)
        lineTo(cx - u * 0.42f, cy - u * 0.28f + flap)
        lineTo(cx - u * 0.34f, cy + u * 0.10f + flap * 0.5f)
        close()
    }
    val wingR = Path().apply {
        moveTo(cx + u * 0.08f, cy - u * 0.04f)
        lineTo(cx + u * 0.42f, cy - u * 0.28f + flap)
        lineTo(cx + u * 0.34f, cy + u * 0.10f + flap * 0.5f)
        close()
    }
    drawPath(wingL, accent); drawPath(wingL, outline, style = stroke)
    drawPath(wingR, accent); drawPath(wingR, outline, style = stroke)
    // Tail orb
    drawCircle(accent, u * 0.07f * flicker, Offset(cx + u * 0.32f, cy + u * 0.20f))
    // Torso
    drawOval(primary, Offset(cx - u * 0.21f, cy - u * 0.06f), Size(u * 0.42f, u * 0.38f))
    drawOval(primary, Offset(cx - u * 0.21f, cy - u * 0.06f), Size(u * 0.42f, u * 0.38f), style = stroke)
    drawOval(accent, Offset(cx - u * 0.12f, cy + u * 0.02f), Size(u * 0.24f, u * 0.24f))
    // Head + horns
    val hornL = Path().apply { moveTo(cx - u * 0.14f, cy - u * 0.22f); lineTo(cx - u * 0.24f, cy - u * 0.40f); lineTo(cx - u * 0.06f, cy - u * 0.28f); close() }
    val hornR = Path().apply { moveTo(cx + u * 0.14f, cy - u * 0.22f); lineTo(cx + u * 0.24f, cy - u * 0.40f); lineTo(cx + u * 0.06f, cy - u * 0.28f); close() }
    drawPath(hornL, accent); drawPath(hornL, outline, style = stroke)
    drawPath(hornR, accent); drawPath(hornR, outline, style = stroke)
    drawCircle(primary, u * 0.18f, Offset(cx, cy - u * 0.16f))
    drawCircle(outline, u * 0.18f, Offset(cx, cy - u * 0.16f), style = stroke)
    drawArchEyes(Offset(cx - u * 0.07f, cy - u * 0.18f), Offset(cx + u * 0.07f, cy - u * 0.18f), u * 0.036f, silhouette, hitFlash)
}

private fun DrawScope.drawArchPhoenix(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, bob: Float, silhouette: Boolean, hitFlash: Boolean
) {
    val lift = (bob - 0.5f) * u * 0.12f
    val leftWing = Path().apply {
        moveTo(cx - u * 0.08f, cy)
        cubicTo(cx - u * 0.46f, cy - u * 0.24f + lift, cx - u * 0.48f, cy + u * 0.04f + lift, cx - u * 0.14f, cy + u * 0.14f)
        close()
    }
    val rightWing = Path().apply {
        moveTo(cx + u * 0.08f, cy)
        cubicTo(cx + u * 0.46f, cy - u * 0.24f + lift, cx + u * 0.48f, cy + u * 0.04f + lift, cx + u * 0.14f, cy + u * 0.14f)
        close()
    }
    drawPath(leftWing, primary); drawPath(leftWing, outline, style = stroke)
    drawPath(rightWing, primary); drawPath(rightWing, outline, style = stroke)
    // Tail plumes
    val tail = Path().apply {
        moveTo(cx - u * 0.10f, cy + u * 0.16f)
        lineTo(cx, cy + u * 0.40f)
        lineTo(cx + u * 0.10f, cy + u * 0.16f)
        close()
    }
    drawPath(tail, accent); drawPath(tail, outline, style = stroke)
    // Body & head crest
    drawOval(primary, Offset(cx - u * 0.17f, cy - u * 0.12f), Size(u * 0.34f, u * 0.34f))
    drawOval(outline, Offset(cx - u * 0.17f, cy - u * 0.12f), Size(u * 0.34f, u * 0.34f), style = stroke)
    drawCircle(primary, u * 0.15f, Offset(cx, cy - u * 0.19f))
    drawCircle(outline, u * 0.15f, Offset(cx, cy - u * 0.19f), style = stroke)
    val crest = Path().apply {
        moveTo(cx - u * 0.06f, cy - u * 0.31f); lineTo(cx, cy - u * 0.44f); lineTo(cx + u * 0.07f, cy - u * 0.31f); close()
    }
    drawPath(crest, accent); drawPath(crest, outline, style = stroke)
    val beak = Path().apply {
        moveTo(cx - u * 0.05f, cy - u * 0.15f); lineTo(cx, cy - u * 0.08f); lineTo(cx + u * 0.05f, cy - u * 0.15f); close()
    }
    drawPath(beak, accent); drawPath(beak, outline, style = stroke)
    drawArchEyes(Offset(cx - u * 0.065f, cy - u * 0.21f), Offset(cx + u * 0.065f, cy - u * 0.21f), u * 0.03f, silhouette, hitFlash)
}

private fun DrawScope.drawArchBeast(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, silhouette: Boolean, hitFlash: Boolean
) {
    // Fierce mane / spikes
    for (i in 0..4) {
        val sx = cx - u * 0.24f + i * u * 0.12f
        val spike = Path().apply {
            moveTo(sx - u * 0.05f, cy - u * 0.18f)
            lineTo(sx, cy - u * 0.36f + kotlin.math.abs(i - 2) * u * 0.04f)
            lineTo(sx + u * 0.05f, cy - u * 0.18f)
            close()
        }
        drawPath(spike, accent); drawPath(spike, outline, style = stroke)
    }
    // Muscular body
    drawRoundRect(primary, Offset(cx - u * 0.26f, cy - u * 0.02f), Size(u * 0.52f, u * 0.32f), CornerRadius(u * 0.12f))
    drawRoundRect(outline, Offset(cx - u * 0.26f, cy - u * 0.02f), Size(u * 0.52f, u * 0.32f), CornerRadius(u * 0.12f), style = stroke)
    // Head
    drawCircle(primary, u * 0.20f, Offset(cx, cy - u * 0.10f))
    drawCircle(outline, u * 0.20f, Offset(cx, cy - u * 0.10f), style = stroke)
    drawOval(accent, Offset(cx - u * 0.11f, cy - u * 0.06f), Size(u * 0.22f, u * 0.12f))
    drawArchEyes(Offset(cx - u * 0.08f, cy - u * 0.14f), Offset(cx + u * 0.08f, cy - u * 0.14f), u * 0.036f, silhouette, hitFlash)
}

private fun DrawScope.drawArchSerpent(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, bob: Float, silhouette: Boolean, hitFlash: Boolean
) {
    val sway = (bob - 0.5f) * u * 0.08f
    val coil = Path().apply {
        moveTo(cx - u * 0.30f, cy + u * 0.26f)
        cubicTo(cx - u * 0.36f, cy + u * 0.06f, cx + u * 0.34f + sway, cy + u * 0.28f, cx + u * 0.28f + sway, cy + u * 0.04f)
        cubicTo(cx + u * 0.22f, cy - u * 0.12f, cx - u * 0.18f, cy - u * 0.06f, cx - u * 0.04f, cy - u * 0.22f)
    }
    drawPath(coil, primary, style = Stroke(width = u * 0.18f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
    drawPath(coil, outline, style = Stroke(width = u * 0.035f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
    // Head hood
    drawOval(accent, Offset(cx - u * 0.18f, cy - u * 0.34f), Size(u * 0.36f, u * 0.28f))
    drawOval(outline, Offset(cx - u * 0.18f, cy - u * 0.34f), Size(u * 0.36f, u * 0.28f), style = stroke)
    drawCircle(primary, u * 0.14f, Offset(cx, cy - u * 0.20f))
    drawCircle(outline, u * 0.14f, Offset(cx, cy - u * 0.20f), style = stroke)
    drawArchEyes(Offset(cx - u * 0.06f, cy - u * 0.22f), Offset(cx + u * 0.06f, cy - u * 0.22f), u * 0.032f, silhouette, hitFlash)
}

private fun DrawScope.drawArchGolem(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, silhouette: Boolean, hitFlash: Boolean
) {
    // Broad stone shoulders
    drawRoundRect(primary, Offset(cx - u * 0.36f, cy - u * 0.12f), Size(u * 0.20f, u * 0.36f), CornerRadius(u * 0.06f))
    drawRoundRect(outline, Offset(cx - u * 0.36f, cy - u * 0.12f), Size(u * 0.20f, u * 0.36f), CornerRadius(u * 0.06f), style = stroke)
    drawRoundRect(primary, Offset(cx + u * 0.16f, cy - u * 0.12f), Size(u * 0.20f, u * 0.36f), CornerRadius(u * 0.06f))
    drawRoundRect(outline, Offset(cx + u * 0.16f, cy - u * 0.12f), Size(u * 0.20f, u * 0.36f), CornerRadius(u * 0.06f), style = stroke)
    // Main torso block
    drawRoundRect(primary, Offset(cx - u * 0.24f, cy - u * 0.20f), Size(u * 0.48f, u * 0.48f), CornerRadius(u * 0.09f))
    drawRoundRect(outline, Offset(cx - u * 0.24f, cy - u * 0.20f), Size(u * 0.48f, u * 0.48f), CornerRadius(u * 0.09f), style = stroke)
    // Glowing rune core
    drawCircle(accent, u * 0.11f, Offset(cx, cy + u * 0.06f))
    drawCircle(outline, u * 0.11f, Offset(cx, cy + u * 0.06f), style = stroke)
    // Visor head
    drawRoundRect(outline, Offset(cx - u * 0.15f, cy - u * 0.16f), Size(u * 0.30f, u * 0.10f), CornerRadius(u * 0.04f))
    if (!silhouette && !hitFlash) {
        drawCircle(accent, u * 0.032f, Offset(cx - u * 0.07f, cy - u * 0.11f))
        drawCircle(accent, u * 0.032f, Offset(cx + u * 0.07f, cy - u * 0.11f))
    }
}

private fun DrawScope.drawArchGhost(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, bob: Float, flicker: Float, silhouette: Boolean, hitFlash: Boolean
) {
    val sway = (bob - 0.5f) * u * 0.06f
    val body = Path().apply {
        moveTo(cx - u * 0.26f, cy + u * 0.26f)
        cubicTo(cx - u * 0.34f, cy - u * 0.06f, cx - u * 0.26f, cy - u * 0.34f, cx, cy - u * 0.32f)
        cubicTo(cx + u * 0.26f, cy - u * 0.34f, cx + u * 0.34f, cy - u * 0.06f, cx + u * 0.26f, cy + u * 0.26f)
        lineTo(cx + u * 0.12f, cy + u * 0.16f + sway)
        lineTo(cx, cy + u * 0.28f)
        lineTo(cx - u * 0.12f, cy + u * 0.16f - sway)
        close()
    }
    drawPath(body, primary); drawPath(body, outline, style = stroke)
    // Floating wisps
    drawCircle(accent, u * 0.065f * flicker, Offset(cx - u * 0.34f, cy - u * 0.10f + sway))
    drawCircle(accent, u * 0.055f * (2f - flicker), Offset(cx + u * 0.34f, cy - u * 0.14f - sway))
    drawArchEyes(Offset(cx - u * 0.09f, cy - u * 0.08f), Offset(cx + u * 0.09f, cy - u * 0.08f), u * 0.048f, silhouette, hitFlash, accent)
}

private fun DrawScope.drawArchAqua(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, bob: Float, silhouette: Boolean, hitFlash: Boolean
) {
    val finMove = (bob - 0.5f) * u * 0.08f
    // Tail fin
    val tail = Path().apply {
        moveTo(cx + u * 0.16f, cy)
        lineTo(cx + u * 0.42f, cy - u * 0.20f + finMove)
        lineTo(cx + u * 0.42f, cy + u * 0.20f + finMove)
        close()
    }
    drawPath(tail, accent); drawPath(tail, outline, style = stroke)
    // Dorsal fin
    val dorsal = Path().apply {
        moveTo(cx - u * 0.10f, cy - u * 0.18f)
        lineTo(cx + u * 0.08f, cy - u * 0.36f)
        lineTo(cx + u * 0.16f, cy - u * 0.14f)
        close()
    }
    drawPath(dorsal, accent); drawPath(dorsal, outline, style = stroke)
    // Streamlined body
    drawOval(primary, Offset(cx - u * 0.30f, cy - u * 0.18f), Size(u * 0.54f, u * 0.38f))
    drawOval(outline, Offset(cx - u * 0.30f, cy - u * 0.18f), Size(u * 0.54f, u * 0.38f), style = stroke)
    drawOval(accent, Offset(cx - u * 0.24f, cy + u * 0.02f), Size(u * 0.32f, u * 0.15f))
    drawArchEyes(Offset(cx - u * 0.16f, cy - u * 0.04f), Offset(cx - u * 0.04f, cy - u * 0.04f), u * 0.036f, silhouette, hitFlash)
}

private fun DrawScope.drawArchBeetle(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, bob: Float, silhouette: Boolean, hitFlash: Boolean
) {
    // Antennae / horn
    val horn = Path().apply {
        moveTo(cx - u * 0.05f, cy - u * 0.22f)
        lineTo(cx, cy - u * 0.42f)
        lineTo(cx + u * 0.05f, cy - u * 0.22f)
        close()
    }
    drawPath(horn, accent); drawPath(horn, outline, style = stroke)
    // Leafy / armored wings
    val flap = (bob - 0.5f) * u * 0.06f
    drawOval(accent, Offset(cx - u * 0.36f, cy - u * 0.10f + flap), Size(u * 0.26f, u * 0.30f))
    drawOval(outline, Offset(cx - u * 0.36f, cy - u * 0.10f + flap), Size(u * 0.26f, u * 0.30f), style = stroke)
    drawOval(accent, Offset(cx + u * 0.10f, cy - u * 0.10f + flap), Size(u * 0.26f, u * 0.30f))
    drawOval(outline, Offset(cx + u * 0.10f, cy - u * 0.10f + flap), Size(u * 0.26f, u * 0.30f), style = stroke)
    // Carapace body
    drawOval(primary, Offset(cx - u * 0.22f, cy - u * 0.22f), Size(u * 0.44f, u * 0.48f))
    drawOval(outline, Offset(cx - u * 0.22f, cy - u * 0.22f), Size(u * 0.44f, u * 0.48f), style = stroke)
    drawLine(outline, Offset(cx, cy - u * 0.08f), Offset(cx, cy + u * 0.26f), strokeWidth = u * 0.03f)
    drawArchEyes(Offset(cx - u * 0.08f, cy - u * 0.14f), Offset(cx + u * 0.08f, cy - u * 0.14f), u * 0.036f, silhouette, hitFlash)
}

private fun DrawScope.drawArchShell(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, silhouette: Boolean, hitFlash: Boolean
) {
    // Hard domed shell
    drawArc(primary, 180f, 180f, true, Offset(cx - u * 0.32f, cy - u * 0.30f), Size(u * 0.64f, u * 0.66f))
    drawArc(outline, 180f, 180f, true, Offset(cx - u * 0.32f, cy - u * 0.30f), Size(u * 0.64f, u * 0.66f), style = stroke)
    // Rim & crest
    drawRoundRect(accent, Offset(cx - u * 0.34f, cy - u * 0.02f), Size(u * 0.68f, u * 0.12f), CornerRadius(u * 0.05f))
    drawRoundRect(outline, Offset(cx - u * 0.34f, cy - u * 0.02f), Size(u * 0.68f, u * 0.12f), CornerRadius(u * 0.05f), style = stroke)
    // Face peeking out below shell
    drawOval(accent, Offset(cx - u * 0.22f, cy + u * 0.06f), Size(u * 0.44f, u * 0.22f))
    drawOval(outline, Offset(cx - u * 0.22f, cy + u * 0.06f), Size(u * 0.44f, u * 0.22f), style = stroke)
    drawArchEyes(Offset(cx - u * 0.09f, cy + u * 0.15f), Offset(cx + u * 0.09f, cy + u * 0.15f), u * 0.036f, silhouette, hitFlash)
}

private fun DrawScope.drawArchBear(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, silhouette: Boolean, hitFlash: Boolean
) {
    // Round ears
    drawCircle(primary, u * 0.10f, Offset(cx - u * 0.20f, cy - u * 0.24f))
    drawCircle(outline, u * 0.10f, Offset(cx - u * 0.20f, cy - u * 0.24f), style = stroke)
    drawCircle(primary, u * 0.10f, Offset(cx + u * 0.20f, cy - u * 0.24f))
    drawCircle(outline, u * 0.10f, Offset(cx + u * 0.20f, cy - u * 0.24f), style = stroke)
    // Big round belly body
    drawOval(primary, Offset(cx - u * 0.32f, cy - u * 0.12f), Size(u * 0.64f, u * 0.46f))
    drawOval(outline, Offset(cx - u * 0.32f, cy - u * 0.12f), Size(u * 0.64f, u * 0.46f), style = stroke)
    drawOval(accent, Offset(cx - u * 0.20f, cy + u * 0.02f), Size(u * 0.40f, u * 0.28f))
    // Head
    drawCircle(primary, u * 0.22f, Offset(cx, cy - u * 0.14f))
    drawCircle(outline, u * 0.22f, Offset(cx, cy - u * 0.14f), style = stroke)
    drawOval(accent, Offset(cx - u * 0.10f, cy - u * 0.11f), Size(u * 0.20f, u * 0.13f))
    drawArchEyes(Offset(cx - u * 0.08f, cy - u * 0.18f), Offset(cx + u * 0.08f, cy - u * 0.18f), u * 0.032f, silhouette, hitFlash)
}

private fun DrawScope.drawArchPixie(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, bob: Float, flicker: Float, silhouette: Boolean, hitFlash: Boolean
) {
    val lift = (bob - 0.5f) * u * 0.12f
    // Glowing fairy wings
    drawOval(accent.copy(alpha = 0.85f), Offset(cx - u * 0.38f, cy - u * 0.16f + lift), Size(u * 0.28f, u * 0.22f))
    drawOval(outline, Offset(cx - u * 0.38f, cy - u * 0.16f + lift), Size(u * 0.28f, u * 0.22f), style = stroke)
    drawOval(accent.copy(alpha = 0.85f), Offset(cx + u * 0.10f, cy - u * 0.16f + lift), Size(u * 0.28f, u * 0.22f))
    drawOval(outline, Offset(cx + u * 0.10f, cy - u * 0.16f + lift), Size(u * 0.28f, u * 0.22f), style = stroke)
    // Round sparkling body
    drawCircle(primary, u * 0.23f, Offset(cx, cy - u * 0.02f))
    drawCircle(outline, u * 0.23f, Offset(cx, cy - u * 0.02f), style = stroke)
    drawCircle(accent, u * 0.09f * flicker, Offset(cx, cy - u * 0.30f))
    drawArchEyes(Offset(cx - u * 0.08f, cy - u * 0.04f), Offset(cx + u * 0.08f, cy - u * 0.04f), u * 0.04f, silhouette, hitFlash)
}

private fun DrawScope.drawArchFox(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, flicker: Float, silhouette: Boolean, hitFlash: Boolean
) {
    // Fluffy swept tail
    val tail = Path().apply {
        moveTo(cx + u * 0.14f, cy + u * 0.16f)
        cubicTo(cx + u * 0.44f, cy + u * 0.14f, cx + u * 0.46f, cy - u * 0.14f, cx + u * 0.30f, cy - u * 0.20f)
        cubicTo(cx + u * 0.22f, cy - u * 0.02f, cx + u * 0.22f, cy + u * 0.06f, cx + u * 0.10f, cy + u * 0.08f)
        close()
    }
    drawPath(tail, primary); drawPath(tail, outline, style = stroke)
    drawCircle(accent, u * 0.075f * flicker, Offset(cx + u * 0.32f, cy - u * 0.15f))
    // Tall pointed ears
    val earL = Path().apply { moveTo(cx - u * 0.20f, cy - u * 0.14f); lineTo(cx - u * 0.30f, cy - u * 0.38f); lineTo(cx - u * 0.06f, cy - u * 0.24f); close() }
    val earR = Path().apply { moveTo(cx + u * 0.04f, cy - u * 0.24f); lineTo(cx + u * 0.20f, cy - u * 0.38f); lineTo(cx + u * 0.18f, cy - u * 0.12f); close() }
    drawPath(earL, primary); drawPath(earL, outline, style = stroke)
    drawPath(earR, primary); drawPath(earR, outline, style = stroke)
    // Body + chest fluff
    drawOval(primary, Offset(cx - u * 0.20f, cy + u * 0.02f), Size(u * 0.40f, u * 0.28f))
    drawOval(outline, Offset(cx - u * 0.20f, cy + u * 0.02f), Size(u * 0.40f, u * 0.28f), style = stroke)
    drawOval(accent, Offset(cx - u * 0.12f, cy + u * 0.06f), Size(u * 0.24f, u * 0.16f))
    // Head
    drawCircle(primary, u * 0.19f, Offset(cx - u * 0.02f, cy - u * 0.12f))
    drawCircle(outline, u * 0.19f, Offset(cx - u * 0.02f, cy - u * 0.12f), style = stroke)
    drawArchEyes(Offset(cx - u * 0.10f, cy - u * 0.14f), Offset(cx + u * 0.05f, cy - u * 0.14f), u * 0.034f, silhouette, hitFlash)
}
