package com.example.game.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import com.example.game.data.GameCatalog
import com.example.ui.theme.MonGoldBright
import com.example.ui.theme.SlateInk
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CreatureSprite(
    speciesId: String,
    modifier: Modifier = Modifier,
    evolved: Boolean = false,
    facingRight: Boolean = false,
    animated: Boolean = true,
    silhouette: Boolean = false,
    hitFlash: Boolean = false,
    isShiny: Boolean = false,
    majestic: Boolean = false
) {
    val sp = GameCatalog.species[speciesId] ?: GameCatalog.species.getValue("wiesenhopp")
    val isHeroic = majestic || evolved || isShiny || sp.isLegendary || speciesId in setOf(
        "glurak", "frostphoenix", "lavaphoenix", "sturmtitan", "psychomyst", "galaxion", "seeungeheuer", "donnerdrake"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "sprite_anim_$speciesId")
    val bob by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (animated) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isHeroic) 1080 else 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val flicker by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 460, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flicker"
    )
    val auraSpin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000)
        ),
        label = "aura_spin"
    )

    val outlineColor = if (silhouette) Color(0xFF263238) else SlateInk
    val fillPrimary = when {
        hitFlash -> Color.White
        silhouette -> Color(0xFF37474F)
        isShiny -> shiftShinyColor(sp.primaryColor)
        else -> sp.primaryColor
    }
    val fillAccent = when {
        hitFlash -> Color.White
        silhouette -> Color(0xFF37474F)
        isShiny -> shiftShinyColor(sp.accentColor)
        else -> sp.accentColor
    }

    Canvas(
        modifier = modifier.graphicsLayer {
            scaleX = if (facingRight) -1f else 1f
        }
    ) {
        val w = size.width
        val h = size.height
        // Larger heroic proportions inside the canvas box!
        val unit = minOf(w, h) * (if (isHeroic) 1.10f else 1.04f)
        val cx = w / 2f
        val cy = h / 2f + minOf(w, h) * 0.02f
        val bobPx = if (animated) (bob - 0.5f) * unit * 0.055f else 0f
        val stroke = Stroke(width = (unit * 0.038f).coerceAtLeast(2f))
        val auraColor = when {
            isShiny -> Color(0xFF80DEEA)
            sp.isLegendary -> MonGoldBright
            else -> sp.type.color
        }

        // Dramatic grounded shadow
        if (!silhouette) {
            drawOval(
                color = Color(0x5A000000),
                topLeft = Offset(cx - unit * 0.36f, h * 0.80f),
                size = Size(unit * 0.72f, unit * 0.16f)
            )
        }

        // Majestic elemental energy radial glow behind creature
        if (!silhouette && !hitFlash) {
            val glowRadius = unit * (if (isHeroic) 0.48f else 0.38f) * (0.95f + bob * 0.08f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        auraColor.copy(alpha = if (isHeroic) 0.40f else 0.22f),
                        sp.accentColor.copy(alpha = if (isHeroic) 0.18f else 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy - unit * 0.02f + bobPx),
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = Offset(cx, cy - unit * 0.02f + bobPx)
            )
        }

        // Rotating arcane rune ring for Legendaries / Evolved / Shiny / Majestic Alpha creatures
        if ((evolved || isShiny || sp.isLegendary || majestic) && !silhouette && !hitFlash) {
            val ringCenter = Offset(cx, cy - unit * 0.02f + bobPx)
            val ringRadius = unit * 0.40f
            drawCircle(
                color = (if (sp.isLegendary) MonGoldBright else auraColor).copy(alpha = 0.65f),
                radius = ringRadius,
                center = ringCenter,
                style = Stroke(width = unit * 0.024f)
            )
            // Orbiting radiant energy shards
            rotate(degrees = if (animated) auraSpin else 0f, pivot = ringCenter) {
                val shardCount = if (sp.isLegendary) 6 else 4
                for (i in 0 until shardCount) {
                    val angle = i * (2.0 * PI / shardCount)
                    val sx = ringCenter.x + (cos(angle) * ringRadius).toFloat()
                    val sy = ringCenter.y + (sin(angle) * ringRadius).toFloat()
                    drawSparkle(Offset(sx, sy), unit * (if (sp.isLegendary) 0.052f else 0.038f), MonGoldBright)
                }
            }
        }

        // Ground rune ellipse for extra imposing presence on legendaries/majestic forms
        if ((sp.isLegendary || majestic) && !silhouette && !hitFlash) {
            drawOval(
                color = auraColor.copy(alpha = 0.34f),
                topLeft = Offset(cx - unit * 0.39f, h * 0.78f),
                size = Size(unit * 0.78f, unit * 0.17f),
                style = Stroke(width = unit * 0.024f)
            )
        }

        translate(top = bobPx) {
            when (speciesId) {
                "flammfuchs" -> drawFlammfuchs(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, flicker, silhouette, hitFlash)
                "aquakroet" -> drawAquakroet(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, silhouette, hitFlash)
                "blattgecko" -> drawBlattgecko(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, flicker, silhouette, hitFlash)
                "wiesenhopp" -> drawWiesenhopp(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, silhouette, hitFlash)
                "nebelfeder" -> drawNebelfeder(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, bob, silhouette, hitFlash)
                "funkmaus" -> drawFunkmaus(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, flicker, silhouette, hitFlash)
                "moospilz" -> drawMoospilz(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, silhouette, hitFlash)
                "kieselkrab" -> drawKieselkrab(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, silhouette, hitFlash)
                "glutsalam" -> drawGlutsalam(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, flicker, silhouette, hitFlash)
                "tiefqualle" -> drawTiefqualle(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, bob, silhouette, hitFlash)
                "schattenwisp" -> drawSchattenwisp(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, bob, silhouette, hitFlash)
                "donnerdrake" -> drawDonnerdrake(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, flicker, silhouette, hitFlash)
                "glurak" -> drawGlurak(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, flicker, bob, silhouette, hitFlash)
                "frostphoenix" -> drawPhoenix(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, bob, silhouette, hitFlash, Color(0xFFB3E5FC))
                "lavaphoenix" -> drawPhoenix(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, bob, silhouette, hitFlash, Color(0xFFFFF176))
                "sturmtitan" -> drawSturmtitan(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, flicker, bob, silhouette, hitFlash)
                "psychomyst" -> drawPsychomyst(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, bob, silhouette, hitFlash)
                "galaxion" -> drawGalaxion(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, flicker, bob, silhouette, hitFlash)
                "glumanda" -> drawGlumanda(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, flicker, silhouette, hitFlash)
                "glutexo" -> drawGlutexo(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, flicker, silhouette, hitFlash)
                "schlafbaer" -> drawSchlafbaer(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, silhouette, hitFlash)
                "schattengeist" -> drawSchattengeist(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, bob, silhouette, hitFlash)
                "seeungeheuer" -> drawSeeungeheuer(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, bob, silhouette, hitFlash)
                "nachtfuchs" -> drawNachtfuchs(cx, cy, unit, fillPrimary, fillAccent, outlineColor, stroke, flicker, silhouette, hitFlash)
                else -> drawArchetypeSprite(
                    archetype = com.example.game.data.ExpandedSpeciesCatalog.archetypeFor(speciesId),
                    cx = cx,
                    cy = cy,
                    u = unit,
                    primary = fillPrimary,
                    accent = fillAccent,
                    outline = outlineColor,
                    stroke = stroke,
                    bob = bob,
                    flicker = flicker,
                    silhouette = silhouette,
                    hitFlash = hitFlash
                )
            }

            // Majestic Royal Crown / Horn Crest for evolved & legendary monsters
            if ((evolved || sp.isLegendary || majestic) && !silhouette && !hitFlash) {
                val crown = Path().apply {
                    moveTo(cx - unit * 0.16f, cy - unit * 0.30f)
                    lineTo(cx - unit * 0.13f, cy - unit * 0.45f)
                    lineTo(cx - unit * 0.04f, cy - unit * 0.36f)
                    lineTo(cx, cy - unit * 0.48f)
                    lineTo(cx + unit * 0.04f, cy - unit * 0.36f)
                    lineTo(cx + unit * 0.13f, cy - unit * 0.45f)
                    lineTo(cx + unit * 0.16f, cy - unit * 0.30f)
                    close()
                }
                drawPath(crown, MonGoldBright)
                drawPath(crown, outlineColor, style = Stroke(width = unit * 0.024f))
                // Jewel gem in crown center
                drawCircle(
                    color = if (sp.isLegendary) Color(0xFFFF1744) else sp.type.color,
                    radius = unit * 0.028f,
                    center = Offset(cx, cy - unit * 0.355f)
                )
            }

            // Shiny sparkles & rising elemental embers for majestic monsters
            if ((isShiny || isHeroic) && !silhouette && !hitFlash) {
                val spColor = if (isShiny) Color(0xFF80DEEA) else Color(0xFFFFF59D)
                val r1 = unit * 0.050f * flicker
                val r2 = unit * 0.040f * (2f - flicker)
                drawSparkle(Offset(cx - unit * 0.34f, cy - unit * 0.24f), r1, spColor)
                drawSparkle(Offset(cx + unit * 0.36f, cy - unit * 0.18f), r2, if (isShiny) Color(0xFFFFF59D) else auraColor)
                if (isShiny || sp.isLegendary) {
                    drawSparkle(Offset(cx + unit * 0.28f, cy + unit * 0.24f), r1 * 0.85f, MonGoldBright)
                    drawSparkle(Offset(cx - unit * 0.30f, cy + unit * 0.18f), r2 * 0.78f, Color.White)
                }
            }
        }
    }
}

private fun shiftShinyColor(color: Color): Color {
    // Shift hue noticeably for iconic Shiny variants (e.g., orange -> sapphire/gold, blue -> violet)
    return Color(
        red = (color.green * 0.72f + color.blue * 0.28f).coerceIn(0.08f, 0.96f),
        green = (color.blue * 0.65f + color.red * 0.35f).coerceIn(0.08f, 0.96f),
        blue = (color.red * 0.70f + color.green * 0.30f).coerceIn(0.12f, 0.98f),
        alpha = color.alpha
    )
}

private fun DrawScope.drawSparkle(center: Offset, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - r)
        lineTo(center.x + r * 0.32f, center.y - r * 0.32f)
        lineTo(center.x + r, center.y)
        lineTo(center.x + r * 0.32f, center.y + r * 0.32f)
        lineTo(center.x, center.y + r)
        lineTo(center.x - r * 0.32f, center.y + r * 0.32f)
        lineTo(center.x - r, center.y)
        lineTo(center.x - r * 0.32f, center.y - r * 0.32f)
        close()
    }
    drawPath(path, color)
}

private fun DrawScope.drawCuteEyes(
    leftCenter: Offset,
    rightCenter: Offset,
    radius: Float,
    silhouette: Boolean,
    hitFlash: Boolean,
    eyeColor: Color = SlateInk
) {
    if (silhouette || hitFlash) return
    val er = radius * 1.15f
    drawCircle(Color.White, er * 1.14f, leftCenter)
    drawCircle(Color.White, er * 1.14f, rightCenter)
    drawCircle(eyeColor, er, leftCenter)
    drawCircle(eyeColor, er, rightCenter)
    drawCircle(Color(0xFF0F172A), er * 0.45f, leftCenter + Offset(0f, er * 0.06f))
    drawCircle(Color(0xFF0F172A), er * 0.45f, rightCenter + Offset(0f, er * 0.06f))
    drawCircle(Color.White, er * 0.34f, leftCenter + Offset(-er * 0.28f, -er * 0.28f))
    drawCircle(Color.White, er * 0.34f, rightCenter + Offset(-er * 0.28f, -er * 0.28f))
    val brow = (er * 0.34f).coerceAtLeast(1.6f)
    drawLine(
        color = SlateInk,
        start = leftCenter + Offset(-er * 1.02f, -er * 0.90f),
        end = leftCenter + Offset(er * 0.92f, -er * 0.56f),
        strokeWidth = brow,
        cap = androidx.compose.ui.graphics.StrokeCap.Round
    )
    drawLine(
        color = SlateInk,
        start = rightCenter + Offset(er * 1.02f, -er * 0.90f),
        end = rightCenter + Offset(-er * 0.92f, -er * 0.56f),
        strokeWidth = brow,
        cap = androidx.compose.ui.graphics.StrokeCap.Round
    )
}

private fun DrawScope.drawFlammfuchs(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, flicker: Float, silhouette: Boolean, hitFlash: Boolean
) {
    // Flame tail
    val tail = Path().apply {
        moveTo(cx + u * 0.16f, cy + u * 0.16f)
        cubicTo(cx + u * 0.44f, cy + u * 0.12f, cx + u * 0.46f, cy - u * 0.16f, cx + u * 0.32f, cy - u * 0.22f)
        cubicTo(cx + u * 0.22f, cy - u * 0.06f, cx + u * 0.24f, cy + u * 0.04f, cx + u * 0.12f, cy + u * 0.08f)
        close()
    }
    drawPath(tail, primary)
    drawPath(tail, outline, style = stroke)
    drawCircle(accent, u * 0.09f * flicker, Offset(cx + u * 0.34f, cy - u * 0.16f))
    if (!silhouette && !hitFlash) {
        drawCircle(Color(0xFFFFF59D), u * 0.05f * flicker, Offset(cx + u * 0.34f, cy - u * 0.18f))
    }

    // Ears
    val leftEar = Path().apply {
        moveTo(cx - u * 0.22f, cy - u * 0.14f)
        lineTo(cx - u * 0.30f, cy - u * 0.36f)
        lineTo(cx - u * 0.08f, cy - u * 0.24f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(cx + u * 0.02f, cy - u * 0.24f)
        lineTo(cx + u * 0.18f, cy - u * 0.36f)
        lineTo(cx + u * 0.16f, cy - u * 0.12f)
        close()
    }
    drawPath(leftEar, primary); drawPath(leftEar, outline, style = stroke)
    drawPath(rightEar, primary); drawPath(rightEar, outline, style = stroke)

    // Body
    drawOval(primary, Offset(cx - u * 0.20f, cy + u * 0.02f), Size(u * 0.40f, u * 0.28f))
    drawOval(primary, Offset(cx - u * 0.20f, cy + u * 0.02f), Size(u * 0.40f, u * 0.28f), style = stroke)
    // Cream chest fluff
    drawOval(if (silhouette || hitFlash) primary else Color(0xFFFFF3E0), Offset(cx - u * 0.13f, cy + u * 0.06f), Size(u * 0.22f, u * 0.18f))

    // Head
    drawOval(primary, Offset(cx - u * 0.26f, cy - u * 0.26f), Size(u * 0.46f, u * 0.34f))
    drawOval(primary, Offset(cx - u * 0.26f, cy - u * 0.26f), Size(u * 0.46f, u * 0.34f), style = stroke)
    drawCuteEyes(Offset(cx - u * 0.13f, cy - u * 0.09f), Offset(cx + u * 0.05f, cy - u * 0.09f), u * 0.042f, silhouette, hitFlash)
    if (!silhouette && !hitFlash) {
        drawCircle(SlateInk, u * 0.022f, Offset(cx - u * 0.04f, cy - u * 0.02f))
    }
}

private fun DrawScope.drawAquakroet(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, silhouette: Boolean, hitFlash: Boolean
) {
    // Shell
    val shellColor = if (silhouette || hitFlash) primary else Color(0xFF00695C)
    drawOval(shellColor, Offset(cx - u * 0.08f, cy - u * 0.14f), Size(u * 0.42f, u * 0.40f))
    drawOval(shellColor, Offset(cx - u * 0.08f, cy - u * 0.14f), Size(u * 0.42f, u * 0.40f), style = stroke)
    if (!silhouette && !hitFlash) {
        drawOval(accent, Offset(cx + u * 0.02f, cy - u * 0.05f), Size(u * 0.22f, u * 0.22f))
    }
    // Feet
    drawRoundRect(primary, Offset(cx - u * 0.18f, cy + u * 0.20f), Size(u * 0.14f, u * 0.12f), CornerRadius(u * 0.06f))
    drawRoundRect(primary, Offset(cx + u * 0.04f, cy + u * 0.20f), Size(u * 0.14f, u * 0.12f), CornerRadius(u * 0.06f))
    // Bubble collar
    for (i in 0..3) {
        val bx = cx - u * 0.16f + i * u * 0.09f
        val by = cy + u * 0.06f
        drawCircle(accent, u * 0.055f, Offset(bx, by))
        drawCircle(outline, u * 0.055f, Offset(bx, by), style = Stroke(width = u * 0.02f))
    }
    // Head
    drawCircle(primary, u * 0.20f, Offset(cx - u * 0.10f, cy - u * 0.12f))
    drawCircle(outline, u * 0.20f, Offset(cx - u * 0.10f, cy - u * 0.12f), style = stroke)
    drawCuteEyes(Offset(cx - u * 0.18f, cy - u * 0.14f), Offset(cx - u * 0.03f, cy - u * 0.14f), u * 0.04f, silhouette, hitFlash)
}

private fun DrawScope.drawBlattgecko(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, flicker: Float, silhouette: Boolean, hitFlash: Boolean
) {
    // Leaf crest on head
    val leafLeft = Path().apply {
        moveTo(cx - u * 0.02f, cy - u * 0.26f)
        cubicTo(cx - u * 0.20f, cy - u * 0.42f * flicker, cx - u * 0.26f, cy - u * 0.28f, cx - u * 0.04f, cy - u * 0.22f)
        close()
    }
    val leafRight = Path().apply {
        moveTo(cx + u * 0.02f, cy - u * 0.26f)
        cubicTo(cx + u * 0.18f, cy - u * 0.45f * flicker, cx + u * 0.28f, cy - u * 0.30f, cx + u * 0.04f, cy - u * 0.22f)
        close()
    }
    drawPath(leafLeft, accent); drawPath(leafLeft, outline, style = stroke)
    drawPath(leafRight, accent); drawPath(leafRight, outline, style = stroke)

    // Curled tail
    val tail = Path().apply {
        moveTo(cx + u * 0.14f, cy + u * 0.18f)
        cubicTo(cx + u * 0.38f, cy + u * 0.18f, cx + u * 0.42f, cy - u * 0.08f, cx + u * 0.26f, cy - u * 0.04f)
    }
    drawPath(tail, outline, style = Stroke(width = u * 0.095f))
    drawPath(tail, primary, style = Stroke(width = u * 0.055f))

    // Body
    drawOval(primary, Offset(cx - u * 0.17f, cy + u * 0.02f), Size(u * 0.34f, u * 0.28f))
    drawOval(outline, Offset(cx - u * 0.17f, cy + u * 0.02f), Size(u * 0.34f, u * 0.28f), style = stroke)
    if (!silhouette && !hitFlash) {
        drawOval(Color(0xFFDCEDC8), Offset(cx - u * 0.10f, cy + u * 0.06f), Size(u * 0.18f, u * 0.20f))
    }

    // Head
    drawOval(primary, Offset(cx - u * 0.24f, cy - u * 0.26f), Size(u * 0.46f, u * 0.32f))
    drawOval(outline, Offset(cx - u * 0.24f, cy - u * 0.26f), Size(u * 0.46f, u * 0.32f), style = stroke)
    drawCuteEyes(Offset(cx - u * 0.12f, cy - u * 0.10f), Offset(cx + u * 0.07f, cy - u * 0.10f), u * 0.048f, silhouette, hitFlash)
}

private fun DrawScope.drawWiesenhopp(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, silhouette: Boolean, hitFlash: Boolean
) {
    // Long rabbit ears
    drawOval(primary, Offset(cx - u * 0.18f, cy - u * 0.42f), Size(u * 0.12f, u * 0.32f))
    drawOval(outline, Offset(cx - u * 0.18f, cy - u * 0.42f), Size(u * 0.12f, u * 0.32f), style = stroke)
    drawOval(primary, Offset(cx + u * 0.04f, cy - u * 0.40f), Size(u * 0.12f, u * 0.30f))
    drawOval(outline, Offset(cx + u * 0.04f, cy - u * 0.40f), Size(u * 0.12f, u * 0.30f), style = stroke)
    // Fluffy tail
    drawCircle(accent, u * 0.09f, Offset(cx + u * 0.24f, cy + u * 0.16f))
    drawCircle(outline, u * 0.09f, Offset(cx + u * 0.24f, cy + u * 0.16f), style = stroke)
    // Round body
    drawCircle(primary, u * 0.22f, Offset(cx, cy + u * 0.08f))
    drawCircle(outline, u * 0.22f, Offset(cx, cy + u * 0.08f), style = stroke)
    drawOval(accent, Offset(cx - u * 0.12f, cy + u * 0.04f), Size(u * 0.22f, u * 0.22f))
    // Head
    drawCircle(primary, u * 0.19f, Offset(cx - u * 0.02f, cy - u * 0.08f))
    drawCircle(outline, u * 0.19f, Offset(cx - u * 0.02f, cy - u * 0.08f), style = stroke)
    drawCuteEyes(Offset(cx - u * 0.10f, cy - u * 0.09f), Offset(cx + u * 0.05f, cy - u * 0.09f), u * 0.036f, silhouette, hitFlash)
}

private fun DrawScope.drawNebelfeder(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, bob: Float, silhouette: Boolean, hitFlash: Boolean
) {
    val flap = (bob - 0.5f) * u * 0.12f
    val leftWing = Path().apply {
        moveTo(cx - u * 0.10f, cy)
        lineTo(cx - u * 0.42f, cy - u * 0.18f + flap)
        lineTo(cx - u * 0.30f, cy + u * 0.10f)
        close()
    }
    val rightWing = Path().apply {
        moveTo(cx + u * 0.10f, cy)
        lineTo(cx + u * 0.42f, cy - u * 0.18f + flap)
        lineTo(cx + u * 0.30f, cy + u * 0.10f)
        close()
    }
    drawPath(leftWing, accent); drawPath(leftWing, outline, style = stroke)
    drawPath(rightWing, accent); drawPath(rightWing, outline, style = stroke)
    drawOval(primary, Offset(cx - u * 0.22f, cy - u * 0.22f), Size(u * 0.44f, u * 0.44f))
    drawOval(outline, Offset(cx - u * 0.22f, cy - u * 0.22f), Size(u * 0.44f, u * 0.44f), style = stroke)
    // Beak
    val beak = Path().apply {
        moveTo(cx - u * 0.06f, cy - u * 0.02f)
        lineTo(cx - u * 0.18f, cy + u * 0.04f)
        lineTo(cx - u * 0.04f, cy + u * 0.08f)
        close()
    }
    drawPath(beak, if (silhouette || hitFlash) primary else Color(0xFFFFB300))
    drawPath(beak, outline, style = stroke)
    drawCuteEyes(Offset(cx - u * 0.08f, cy - u * 0.08f), Offset(cx + u * 0.08f, cy - u * 0.08f), u * 0.036f, silhouette, hitFlash)
}

private fun DrawScope.drawFunkmaus(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, flicker: Float, silhouette: Boolean, hitFlash: Boolean
) {
    // Zigzag lightning tail
    val tail = Path().apply {
        moveTo(cx + u * 0.18f, cy + u * 0.16f)
        lineTo(cx + u * 0.32f, cy + u * 0.04f)
        lineTo(cx + u * 0.26f, cy - u * 0.06f)
        lineTo(cx + u * 0.40f, cy - u * 0.22f)
    }
    drawPath(tail, outline, style = Stroke(width = u * 0.08f))
    drawPath(tail, primary, style = Stroke(width = u * 0.045f))
    // Tall ears
    val lEar = Path().apply {
        moveTo(cx - u * 0.20f, cy - u * 0.16f); lineTo(cx - u * 0.30f, cy - u * 0.40f); lineTo(cx - u * 0.06f, cy - u * 0.24f); close()
    }
    val rEar = Path().apply {
        moveTo(cx + u * 0.04f, cy - u * 0.24f); lineTo(cx + u * 0.24f, cy - u * 0.40f); lineTo(cx + u * 0.18f, cy - u * 0.14f); close()
    }
    drawPath(lEar, primary); drawPath(lEar, outline, style = stroke)
    drawPath(rEar, primary); drawPath(rEar, outline, style = stroke)
    // Body + Head
    drawOval(primary, Offset(cx - u * 0.22f, cy - u * 0.02f), Size(u * 0.44f, u * 0.34f))
    drawOval(outline, Offset(cx - u * 0.22f, cy - u * 0.02f), Size(u * 0.44f, u * 0.34f), style = stroke)
    drawCircle(primary, u * 0.21f, Offset(cx - u * 0.02f, cy - u * 0.10f))
    drawCircle(outline, u * 0.21f, Offset(cx - u * 0.02f, cy - u * 0.10f), style = stroke)
    // Red electric cheeks
    if (!silhouette && !hitFlash) {
        drawCircle(accent, u * 0.052f * flicker, Offset(cx - u * 0.15f, cy - u * 0.04f))
        drawCircle(accent, u * 0.052f * flicker, Offset(cx + u * 0.11f, cy - u * 0.04f))
    }
    drawCuteEyes(Offset(cx - u * 0.10f, cy - u * 0.13f), Offset(cx + u * 0.06f, cy - u * 0.13f), u * 0.036f, silhouette, hitFlash)
}

private fun DrawScope.drawMoospilz(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, silhouette: Boolean, hitFlash: Boolean
) {
    // Stem body
    drawRoundRect(accent, Offset(cx - u * 0.16f, cy - u * 0.02f), Size(u * 0.32f, u * 0.32f), CornerRadius(u * 0.12f))
    drawRoundRect(outline, Offset(cx - u * 0.16f, cy - u * 0.02f), Size(u * 0.32f, u * 0.32f), CornerRadius(u * 0.12f), style = stroke)
    // Mushroom cap
    drawOval(primary, Offset(cx - u * 0.34f, cy - u * 0.30f), Size(u * 0.68f, u * 0.36f))
    drawOval(outline, Offset(cx - u * 0.34f, cy - u * 0.30f), Size(u * 0.68f, u * 0.36f), style = stroke)
    if (!silhouette && !hitFlash) {
        drawCircle(accent, u * 0.06f, Offset(cx - u * 0.14f, cy - u * 0.15f))
        drawCircle(accent, u * 0.07f, Offset(cx + u * 0.08f, cy - u * 0.18f))
        drawCircle(accent, u * 0.045f, Offset(cx + u * 0.22f, cy - u * 0.10f))
    }
    drawCuteEyes(Offset(cx - u * 0.07f, cy + u * 0.12f), Offset(cx + u * 0.07f, cy + u * 0.12f), u * 0.035f, silhouette, hitFlash)
}

private fun DrawScope.drawKieselkrab(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, silhouette: Boolean, hitFlash: Boolean
) {
    // Claws
    drawCircle(primary, u * 0.11f, Offset(cx - u * 0.32f, cy - u * 0.02f))
    drawCircle(outline, u * 0.11f, Offset(cx - u * 0.32f, cy - u * 0.02f), style = stroke)
    drawCircle(primary, u * 0.11f, Offset(cx + u * 0.32f, cy - u * 0.02f))
    drawCircle(outline, u * 0.11f, Offset(cx + u * 0.32f, cy - u * 0.02f), style = stroke)
    // Glowing crystal on back
    val crystal = Path().apply {
        moveTo(cx, cy - u * 0.38f)
        lineTo(cx + u * 0.14f, cy - u * 0.10f)
        lineTo(cx, cy + u * 0.02f)
        lineTo(cx - u * 0.14f, cy - u * 0.10f)
        close()
    }
    drawPath(crystal, accent); drawPath(crystal, outline, style = stroke)
    // Rock body
    drawOval(primary, Offset(cx - u * 0.26f, cy - u * 0.08f), Size(u * 0.52f, u * 0.36f))
    drawOval(outline, Offset(cx - u * 0.26f, cy - u * 0.08f), Size(u * 0.52f, u * 0.36f), style = stroke)
    drawCuteEyes(Offset(cx - u * 0.10f, cy + u * 0.08f), Offset(cx + u * 0.10f, cy + u * 0.08f), u * 0.036f, silhouette, hitFlash)
}

private fun DrawScope.drawGlutsalam(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, flicker: Float, silhouette: Boolean, hitFlash: Boolean
) {
    // Flame back spikes
    for (i in 0..2) {
        val sx = cx + u * (0.04f + i * 0.11f)
        val spike = Path().apply {
            moveTo(sx - u * 0.06f, cy - u * 0.06f)
            lineTo(sx, cy - u * (0.28f * flicker - i * 0.04f))
            lineTo(sx + u * 0.06f, cy - u * 0.04f)
            close()
        }
        drawPath(spike, accent); drawPath(spike, outline, style = Stroke(width = u * 0.02f))
    }
    // Body
    drawOval(primary, Offset(cx - u * 0.16f, cy - u * 0.02f), Size(u * 0.44f, u * 0.28f))
    drawOval(outline, Offset(cx - u * 0.16f, cy - u * 0.02f), Size(u * 0.44f, u * 0.28f), style = stroke)
    // Head
    drawCircle(primary, u * 0.20f, Offset(cx - u * 0.14f, cy - u * 0.08f))
    drawCircle(outline, u * 0.20f, Offset(cx - u * 0.14f, cy - u * 0.08f), style = stroke)
    if (!silhouette && !hitFlash) {
        drawCircle(accent, u * 0.045f, Offset(cx + u * 0.14f, cy + u * 0.10f))
    }
    drawCuteEyes(Offset(cx - u * 0.22f, cy - u * 0.10f), Offset(cx - u * 0.07f, cy - u * 0.10f), u * 0.04f, silhouette, hitFlash)
}

private fun DrawScope.drawTiefqualle(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, bob: Float, silhouette: Boolean, hitFlash: Boolean
) {
    // Tentacles
    for (i in -2..2) {
        val tx = cx + i * u * 0.10f
        val sway = sin((bob * 2 * PI + i).toDouble()).toFloat() * u * 0.04f
        val path = Path().apply {
            moveTo(tx, cy + u * 0.02f)
            quadraticTo(tx + sway, cy + u * 0.20f, tx - sway, cy + u * 0.34f)
        }
        drawPath(path, outline, style = Stroke(width = u * 0.06f))
        drawPath(path, accent, style = Stroke(width = u * 0.032f))
    }
    // Bell dome
    drawOval(primary, Offset(cx - u * 0.28f, cy - u * 0.28f), Size(u * 0.56f, u * 0.38f))
    drawOval(outline, Offset(cx - u * 0.28f, cy - u * 0.28f), Size(u * 0.56f, u * 0.38f), style = stroke)
    if (!silhouette && !hitFlash) {
        drawCircle(accent.copy(alpha = 0.7f), u * 0.07f, Offset(cx - u * 0.12f, cy - u * 0.14f))
    }
    drawCuteEyes(Offset(cx - u * 0.10f, cy - u * 0.05f), Offset(cx + u * 0.10f, cy - u * 0.05f), u * 0.038f, silhouette, hitFlash, Color(0xFFE0F7FA))
}

private fun DrawScope.drawSchattenwisp(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, bob: Float, silhouette: Boolean, hitFlash: Boolean
) {
    val sway = (bob - 0.5f) * u * 0.08f
    val ghost = Path().apply {
        moveTo(cx, cy - u * 0.38f)
        cubicTo(cx + u * 0.36f, cy - u * 0.26f, cx + u * 0.34f, cy + u * 0.22f, cx + u * 0.22f + sway, cy + u * 0.30f)
        lineTo(cx + u * 0.08f, cy + u * 0.20f)
        lineTo(cx, cy + u * 0.32f)
        lineTo(cx - u * 0.10f, cy + u * 0.20f)
        lineTo(cx - u * 0.24f + sway, cy + u * 0.30f)
        cubicTo(cx - u * 0.36f, cy + u * 0.18f, cx - u * 0.34f, cy - u * 0.24f, cx, cy - u * 0.38f)
        close()
    }
    drawPath(ghost, primary); drawPath(ghost, outline, style = stroke)
    if (!silhouette && !hitFlash) {
        drawCircle(accent, u * 0.06f, Offset(cx - u * 0.10f, cy - u * 0.06f))
        drawCircle(accent, u * 0.06f, Offset(cx + u * 0.10f, cy - u * 0.06f))
        // Mischievous grin
        drawArc(
            color = Color.White,
            startAngle = 10f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(cx - u * 0.10f, cy + u * 0.02f),
            size = Size(u * 0.20f, u * 0.12f),
            style = Stroke(width = u * 0.03f)
        )
    }
}

private fun DrawScope.drawDonnerdrake(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, flicker: Float, silhouette: Boolean, hitFlash: Boolean
) {
    // Wings
    val lWing = Path().apply {
        moveTo(cx - u * 0.08f, cy - u * 0.06f)
        lineTo(cx - u * 0.44f, cy - u * 0.34f)
        lineTo(cx - u * 0.34f, cy + u * 0.08f)
        close()
    }
    val rWing = Path().apply {
        moveTo(cx + u * 0.08f, cy - u * 0.06f)
        lineTo(cx + u * 0.44f, cy - u * 0.34f)
        lineTo(cx + u * 0.34f, cy + u * 0.08f)
        close()
    }
    drawPath(lWing, accent); drawPath(lWing, outline, style = stroke)
    drawPath(rWing, accent); drawPath(rWing, outline, style = stroke)
    // Horns
    val lHorn = Path().apply {
        moveTo(cx - u * 0.12f, cy - u * 0.22f); lineTo(cx - u * 0.20f, cy - u * 0.42f); lineTo(cx - u * 0.02f, cy - u * 0.26f); close()
    }
    val rHorn = Path().apply {
        moveTo(cx + u * 0.02f, cy - u * 0.26f); lineTo(cx + u * 0.20f, cy - u * 0.42f); lineTo(cx + u * 0.12f, cy - u * 0.22f); close()
    }
    drawPath(lHorn, accent); drawPath(lHorn, outline, style = stroke)
    drawPath(rHorn, accent); drawPath(rHorn, outline, style = stroke)
    // Body & Head
    drawOval(primary, Offset(cx - u * 0.22f, cy - u * 0.04f), Size(u * 0.44f, u * 0.34f))
    drawOval(outline, Offset(cx - u * 0.22f, cy - u * 0.04f), Size(u * 0.44f, u * 0.34f), style = stroke)
    drawCircle(primary, u * 0.20f, Offset(cx, cy - u * 0.12f))
    drawCircle(outline, u * 0.20f, Offset(cx, cy - u * 0.12f), style = stroke)
    if (!silhouette && !hitFlash) {
        drawCircle(accent.copy(alpha = 0.75f), u * 0.048f * flicker, Offset(cx, cy + u * 0.10f))
    }
    drawCuteEyes(Offset(cx - u * 0.08f, cy - u * 0.14f), Offset(cx + u * 0.08f, cy - u * 0.14f), u * 0.04f, silhouette, hitFlash, accent)
}

private fun DrawScope.drawGlurak(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, flicker: Float, bob: Float, silhouette: Boolean, hitFlash: Boolean
) {
    val wingFlap = (bob - 0.5f) * u * 0.09f
    // Big fiery dragon wings with teal inner membrane
    val lWing = Path().apply {
        moveTo(cx - u * 0.06f, cy - u * 0.06f)
        lineTo(cx - u * 0.48f, cy - u * 0.42f + wingFlap)
        lineTo(cx - u * 0.44f, cy - u * 0.02f + wingFlap * 0.5f)
        lineTo(cx - u * 0.24f, cy + u * 0.08f)
        close()
    }
    val rWing = Path().apply {
        moveTo(cx + u * 0.06f, cy - u * 0.06f)
        lineTo(cx + u * 0.48f, cy - u * 0.42f + wingFlap)
        lineTo(cx + u * 0.44f, cy - u * 0.02f + wingFlap * 0.5f)
        lineTo(cx + u * 0.24f, cy + u * 0.08f)
        close()
    }
    drawPath(lWing, accent); drawPath(lWing, outline, style = stroke)
    drawPath(rWing, accent); drawPath(rWing, outline, style = stroke)

    // Long curved flame tail
    val tail = Path().apply {
        moveTo(cx + u * 0.14f, cy + u * 0.22f)
        cubicTo(cx + u * 0.44f, cy + u * 0.26f, cx + u * 0.48f, cy - u * 0.04f, cx + u * 0.36f, cy - u * 0.10f)
    }
    drawPath(tail, outline, style = Stroke(width = u * 0.11f))
    drawPath(tail, primary, style = Stroke(width = u * 0.065f))
    if (!silhouette && !hitFlash) {
        drawCircle(Color(0xFFFF7043), u * 0.095f * flicker, Offset(cx + u * 0.36f, cy - u * 0.13f))
        drawCircle(Color(0xFFFFEE58), u * 0.055f * flicker, Offset(cx + u * 0.36f, cy - u * 0.15f))
    }

    // Thick dragon body + cream belly
    drawOval(primary, Offset(cx - u * 0.21f, cy - u * 0.06f), Size(u * 0.42f, u * 0.40f))
    drawOval(outline, Offset(cx - u * 0.21f, cy - u * 0.06f), Size(u * 0.42f, u * 0.40f), style = stroke)
    if (!silhouette && !hitFlash) {
        drawOval(Color(0xFFFFF3E0), Offset(cx - u * 0.13f, cy + u * 0.02f), Size(u * 0.24f, u * 0.28f))
    }

    // Twin dragon horns
    val lHorn = Path().apply {
        moveTo(cx - u * 0.10f, cy - u * 0.26f); lineTo(cx - u * 0.20f, cy - u * 0.44f); lineTo(cx - u * 0.02f, cy - u * 0.28f); close()
    }
    val rHorn = Path().apply {
        moveTo(cx + u * 0.02f, cy - u * 0.28f); lineTo(cx + u * 0.18f, cy - u * 0.44f); lineTo(cx + u * 0.10f, cy - u * 0.26f); close()
    }
    drawPath(lHorn, primary); drawPath(lHorn, outline, style = stroke)
    drawPath(rHorn, primary); drawPath(rHorn, outline, style = stroke)

    // Proud dragon head & snout
    drawOval(primary, Offset(cx - u * 0.18f, cy - u * 0.30f), Size(u * 0.34f, u * 0.28f))
    drawOval(outline, Offset(cx - u * 0.18f, cy - u * 0.30f), Size(u * 0.34f, u * 0.28f), style = stroke)
    drawCuteEyes(Offset(cx - u * 0.09f, cy - u * 0.18f), Offset(cx + u * 0.05f, cy - u * 0.18f), u * 0.036f, silhouette, hitFlash, Color(0xFF004D40))
}

private fun DrawScope.drawPhoenix(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, bob: Float, silhouette: Boolean, hitFlash: Boolean, glowColor: Color
) {
    val flap = (bob - 0.5f) * u * 0.14f
    // Sweeping radiant wings
    val lWing = Path().apply {
        moveTo(cx - u * 0.06f, cy - u * 0.06f)
        lineTo(cx - u * 0.48f, cy - u * 0.34f + flap)
        lineTo(cx - u * 0.38f, cy + u * 0.14f + flap * 0.5f)
        lineTo(cx - u * 0.10f, cy + u * 0.08f)
        close()
    }
    val rWing = Path().apply {
        moveTo(cx + u * 0.06f, cy - u * 0.06f)
        lineTo(cx + u * 0.48f, cy - u * 0.34f + flap)
        lineTo(cx + u * 0.38f, cy + u * 0.14f + flap * 0.5f)
        lineTo(cx + u * 0.10f, cy + u * 0.08f)
        close()
    }
    if (!silhouette && !hitFlash) {
        drawCircle(glowColor.copy(alpha = 0.22f), u * 0.44f, Offset(cx, cy - u * 0.04f))
    }
    drawPath(lWing, accent); drawPath(lWing, outline, style = stroke)
    drawPath(rWing, accent); drawPath(rWing, outline, style = stroke)

    // Flowing tail plumes
    val tail = Path().apply {
        moveTo(cx, cy + u * 0.14f)
        quadraticTo(cx - u * 0.12f, cy + u * 0.34f, cx + u * 0.04f, cy + u * 0.42f)
    }
    drawPath(tail, outline, style = Stroke(width = u * 0.09f))
    drawPath(tail, accent, style = Stroke(width = u * 0.055f))

    // Crest feathers
    val crest = Path().apply {
        moveTo(cx - u * 0.04f, cy - u * 0.24f)
        lineTo(cx - u * 0.10f, cy - u * 0.44f)
        lineTo(cx + u * 0.04f, cy - u * 0.28f)
        lineTo(cx + u * 0.10f, cy - u * 0.42f)
        lineTo(cx + u * 0.08f, cy - u * 0.22f)
        close()
    }
    drawPath(crest, accent); drawPath(crest, outline, style = Stroke(width = u * 0.022f))

    // Sleek bird body
    drawOval(primary, Offset(cx - u * 0.18f, cy - u * 0.22f), Size(u * 0.36f, u * 0.42f))
    drawOval(outline, Offset(cx - u * 0.18f, cy - u * 0.22f), Size(u * 0.36f, u * 0.42f), style = stroke)
    // Beak
    val beak = Path().apply {
        moveTo(cx - u * 0.04f, cy - u * 0.08f)
        lineTo(cx - u * 0.16f, cy - u * 0.02f)
        lineTo(cx - u * 0.02f, cy + u * 0.02f)
        close()
    }
    drawPath(beak, if (silhouette || hitFlash) primary else Color(0xFFFFB300))
    drawCuteEyes(Offset(cx - u * 0.07f, cy - u * 0.12f), Offset(cx + u * 0.07f, cy - u * 0.12f), u * 0.036f, silhouette, hitFlash)
}

private fun DrawScope.drawSturmtitan(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, flicker: Float, bob: Float, silhouette: Boolean, hitFlash: Boolean
) {
    val flap = (bob - 0.5f) * u * 0.10f
    // Spiky jagged lightning wings
    val lWing = Path().apply {
        moveTo(cx - u * 0.08f, cy - u * 0.06f)
        lineTo(cx - u * 0.46f, cy - u * 0.30f + flap)
        lineTo(cx - u * 0.34f, cy - u * 0.04f + flap)
        lineTo(cx - u * 0.48f, cy + u * 0.12f)
        lineTo(cx - u * 0.14f, cy + u * 0.10f)
        close()
    }
    val rWing = Path().apply {
        moveTo(cx + u * 0.08f, cy - u * 0.06f)
        lineTo(cx + u * 0.46f, cy - u * 0.30f + flap)
        lineTo(cx + u * 0.34f, cy - u * 0.04f + flap)
        lineTo(cx + u * 0.48f, cy + u * 0.12f)
        lineTo(cx + u * 0.14f, cy + u * 0.10f)
        close()
    }
    drawPath(lWing, primary); drawPath(lWing, accent, style = Stroke(width = u * 0.04f))
    drawPath(rWing, primary); drawPath(rWing, accent, style = Stroke(width = u * 0.04f))
    // Spiky thunder crown
    val bolt = Path().apply {
        moveTo(cx - u * 0.10f, cy - u * 0.22f)
        lineTo(cx - u * 0.02f, cy - u * 0.44f * flicker)
        lineTo(cx + u * 0.08f, cy - u * 0.22f)
        close()
    }
    drawPath(bolt, primary); drawPath(bolt, outline, style = stroke)
    // Armored body
    drawOval(accent, Offset(cx - u * 0.20f, cy - u * 0.20f), Size(u * 0.40f, u * 0.44f))
    drawOval(primary, Offset(cx - u * 0.15f, cy - u * 0.14f), Size(u * 0.30f, u * 0.32f))
    drawOval(outline, Offset(cx - u * 0.20f, cy - u * 0.20f), Size(u * 0.40f, u * 0.44f), style = stroke)
    drawCuteEyes(Offset(cx - u * 0.08f, cy - u * 0.08f), Offset(cx + u * 0.08f, cy - u * 0.08f), u * 0.038f, silhouette, hitFlash, Color.White)
}

private fun DrawScope.drawPsychomyst(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, bob: Float, silhouette: Boolean, hitFlash: Boolean
) {
    // Psychic aura rings
    if (!silhouette && !hitFlash) {
        drawCircle(accent.copy(alpha = 0.22f), u * 0.38f + bob * u * 0.05f, Offset(cx, cy - u * 0.05f))
    }
    // Long floating psychic tail
    val tail = Path().apply {
        moveTo(cx + u * 0.08f, cy + u * 0.18f)
        cubicTo(cx + u * 0.40f, cy + u * 0.28f, cx + u * 0.44f, cy - u * 0.12f, cx + u * 0.26f, cy - u * 0.18f)
    }
    drawPath(tail, outline, style = Stroke(width = u * 0.11f))
    drawPath(tail, accent, style = Stroke(width = u * 0.065f))
    // Sleek humanoid-feline torso
    drawOval(primary, Offset(cx - u * 0.16f, cy - u * 0.06f), Size(u * 0.32f, u * 0.36f))
    drawOval(outline, Offset(cx - u * 0.16f, cy - u * 0.06f), Size(u * 0.32f, u * 0.36f), style = stroke)
    // Ears
    drawOval(primary, Offset(cx - u * 0.16f, cy - u * 0.40f), Size(u * 0.10f, u * 0.18f))
    drawOval(outline, Offset(cx - u * 0.16f, cy - u * 0.40f), Size(u * 0.10f, u * 0.18f), style = stroke)
    drawOval(primary, Offset(cx + u * 0.06f, cy - u * 0.40f), Size(u * 0.10f, u * 0.18f))
    drawOval(outline, Offset(cx + u * 0.06f, cy - u * 0.40f), Size(u * 0.10f, u * 0.18f), style = stroke)
    // Head
    drawCircle(primary, u * 0.17f, Offset(cx, cy - u * 0.18f))
    drawCircle(outline, u * 0.17f, Offset(cx, cy - u * 0.18f), style = stroke)
    drawCuteEyes(Offset(cx - u * 0.07f, cy - u * 0.19f), Offset(cx + u * 0.07f, cy - u * 0.19f), u * 0.036f, silhouette, hitFlash, accent)
}

private fun DrawScope.drawGalaxion(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color,
    outline: Color, stroke: Stroke, flicker: Float, bob: Float, silhouette: Boolean, hitFlash: Boolean
) {
    // Cosmic Saturn-like golden ring behind dragon
    if (!silhouette && !hitFlash) {
        drawOval(
            color = accent.copy(alpha = 0.72f),
            topLeft = Offset(cx - u * 0.46f, cy - u * 0.12f),
            size = Size(u * 0.92f, u * 0.24f),
            style = Stroke(width = u * 0.04f)
        )
    }
    // Star wings
    val flap = (bob - 0.5f) * u * 0.08f
    val lWing = Path().apply {
        moveTo(cx - u * 0.08f, cy - u * 0.08f)
        lineTo(cx - u * 0.44f, cy - u * 0.36f + flap)
        lineTo(cx - u * 0.36f, cy + u * 0.10f)
        close()
    }
    val rWing = Path().apply {
        moveTo(cx + u * 0.08f, cy - u * 0.08f)
        lineTo(cx + u * 0.44f, cy - u * 0.36f + flap)
        lineTo(cx + u * 0.36f, cy + u * 0.10f)
        close()
    }
    drawPath(lWing, primary); drawPath(lWing, accent, style = Stroke(width = u * 0.032f))
    drawPath(rWing, primary); drawPath(rWing, accent, style = Stroke(width = u * 0.032f))
    // Crown horns
    drawOval(accent, Offset(cx - u * 0.16f, cy - u * 0.44f), Size(u * 0.09f, u * 0.24f))
    drawOval(accent, Offset(cx + u * 0.07f, cy - u * 0.44f), Size(u * 0.09f, u * 0.24f))
    // Star dragon body
    drawOval(primary, Offset(cx - u * 0.22f, cy - u * 0.10f), Size(u * 0.44f, u * 0.42f))
    drawOval(outline, Offset(cx - u * 0.22f, cy - u * 0.10f), Size(u * 0.44f, u * 0.42f), style = stroke)
    drawCircle(primary, u * 0.19f, Offset(cx, cy - u * 0.16f))
    drawCircle(outline, u * 0.19f, Offset(cx, cy - u * 0.16f), style = stroke)
    if (!silhouette && !hitFlash) {
        drawCircle(accent, u * 0.06f * flicker, Offset(cx, cy + u * 0.08f))
    }
    drawCuteEyes(Offset(cx - u * 0.07f, cy - u * 0.18f), Offset(cx + u * 0.07f, cy - u * 0.18f), u * 0.042f, silhouette, hitFlash, accent)
}

private fun DrawScope.drawGlumanda(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color, outline: Color, stroke: Stroke,
    flicker: Float, silhouette: Boolean, hitFlash: Boolean
) {
    // Flame tail
    val tail = Path().apply {
        moveTo(cx + u * 0.16f, cy + u * 0.18f)
        quadraticTo(cx + u * 0.38f, cy + u * 0.22f, cx + u * 0.34f, cy - u * 0.02f)
    }
    drawPath(tail, primary, style = Stroke(width = u * 0.10f))
    if (!silhouette && !hitFlash) {
        drawCircle(Color(0xFFFF6D00), u * 0.09f * flicker, Offset(cx + u * 0.35f, cy - u * 0.05f))
        drawCircle(accent, u * 0.05f * flicker, Offset(cx + u * 0.35f, cy - u * 0.05f))
    }
    // Body & belly
    drawOval(primary, Offset(cx - u * 0.21f, cy - u * 0.06f), Size(u * 0.42f, u * 0.38f))
    drawOval(outline, Offset(cx - u * 0.21f, cy - u * 0.06f), Size(u * 0.42f, u * 0.38f), style = stroke)
    if (!silhouette && !hitFlash) {
        drawOval(Color(0xFFFFF3E0), Offset(cx - u * 0.12f, cy + u * 0.04f), Size(u * 0.24f, u * 0.24f))
    }
    // Head
    drawCircle(primary, u * 0.20f, Offset(cx - u * 0.02f, cy - u * 0.16f))
    drawCircle(outline, u * 0.20f, Offset(cx - u * 0.02f, cy - u * 0.16f), style = stroke)
    drawCuteEyes(Offset(cx - u * 0.10f, cy - u * 0.17f), Offset(cx + u * 0.06f, cy - u * 0.17f), u * 0.044f, silhouette, hitFlash)
}

private fun DrawScope.drawGlutexo(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color, outline: Color, stroke: Stroke,
    flicker: Float, silhouette: Boolean, hitFlash: Boolean
) {
    // Fiercer curved tail flame
    val tail = Path().apply {
        moveTo(cx + u * 0.18f, cy + u * 0.20f)
        quadraticTo(cx + u * 0.42f, cy + u * 0.20f, cx + u * 0.38f, cy - u * 0.08f)
    }
    drawPath(tail, primary, style = Stroke(width = u * 0.11f))
    if (!silhouette && !hitFlash) {
        drawCircle(Color(0xFFFF5722), u * 0.11f * flicker, Offset(cx + u * 0.38f, cy - u * 0.12f))
        drawCircle(accent, u * 0.06f * flicker, Offset(cx + u * 0.38f, cy - u * 0.12f))
    }
    // Horn on back of head
    val horn = Path().apply {
        moveTo(cx + u * 0.02f, cy - u * 0.30f)
        lineTo(cx + u * 0.18f, cy - u * 0.44f)
        lineTo(cx + u * 0.14f, cy - u * 0.22f)
        close()
    }
    drawPath(horn, primary); drawPath(horn, outline, style = stroke)
    // Body & belly
    drawOval(primary, Offset(cx - u * 0.22f, cy - u * 0.08f), Size(u * 0.44f, u * 0.42f))
    drawOval(outline, Offset(cx - u * 0.22f, cy - u * 0.08f), Size(u * 0.44f, u * 0.42f), style = stroke)
    if (!silhouette && !hitFlash) {
        drawOval(Color(0xFFFFECB3), Offset(cx - u * 0.13f, cy + u * 0.02f), Size(u * 0.26f, u * 0.26f))
    }
    drawCircle(primary, u * 0.20f, Offset(cx - u * 0.02f, cy - u * 0.18f))
    drawCircle(outline, u * 0.20f, Offset(cx - u * 0.02f, cy - u * 0.18f), style = stroke)
    drawCuteEyes(Offset(cx - u * 0.10f, cy - u * 0.19f), Offset(cx + u * 0.06f, cy - u * 0.19f), u * 0.042f, silhouette, hitFlash)
}

private fun DrawScope.drawSchlafbaer(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color, outline: Color, stroke: Stroke,
    silhouette: Boolean, hitFlash: Boolean
) {
    // Big round ears
    drawCircle(primary, u * 0.10f, Offset(cx - u * 0.20f, cy - u * 0.30f))
    drawCircle(outline, u * 0.10f, Offset(cx - u * 0.20f, cy - u * 0.30f), style = stroke)
    drawCircle(primary, u * 0.10f, Offset(cx + u * 0.20f, cy - u * 0.30f))
    drawCircle(outline, u * 0.10f, Offset(cx + u * 0.20f, cy - u * 0.30f), style = stroke)
    // Huge cozy belly body
    drawOval(primary, Offset(cx - u * 0.34f, cy - u * 0.22f), Size(u * 0.68f, u * 0.58f))
    drawOval(outline, Offset(cx - u * 0.34f, cy - u * 0.22f), Size(u * 0.68f, u * 0.58f), style = stroke)
    if (!silhouette && !hitFlash) {
        drawOval(accent, Offset(cx - u * 0.24f, cy - u * 0.04f), Size(u * 0.48f, u * 0.36f))
        drawOval(accent, Offset(cx - u * 0.16f, cy - u * 0.24f), Size(u * 0.32f, u * 0.20f))
        // Sleepy closed line eyes
        drawLine(outline, Offset(cx - u * 0.11f, cy - u * 0.16f), Offset(cx - u * 0.03f, cy - u * 0.16f), strokeWidth = u * 0.035f)
        drawLine(outline, Offset(cx + u * 0.03f, cy - u * 0.16f), Offset(cx + u * 0.11f, cy - u * 0.16f), strokeWidth = u * 0.035f)
    }
}

private fun DrawScope.drawSchattengeist(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color, outline: Color, stroke: Stroke,
    bob: Float, silhouette: Boolean, hitFlash: Boolean
) {
    // Spiky ears
    val lEar = Path().apply { moveTo(cx - u * 0.26f, cy - u * 0.14f); lineTo(cx - u * 0.34f, cy - u * 0.42f); lineTo(cx - u * 0.08f, cy - u * 0.26f); close() }
    val rEar = Path().apply { moveTo(cx + u * 0.26f, cy - u * 0.14f); lineTo(cx + u * 0.34f, cy - u * 0.42f); lineTo(cx + u * 0.08f, cy - u * 0.26f); close() }
    drawPath(lEar, primary); drawPath(lEar, outline, style = stroke)
    drawPath(rEar, primary); drawPath(rEar, outline, style = stroke)
    // Round ghostly body
    drawCircle(primary, u * 0.30f, Offset(cx, cy + (bob - 0.5f) * u * 0.04f))
    drawCircle(outline, u * 0.30f, Offset(cx, cy + (bob - 0.5f) * u * 0.04f), style = stroke)
    if (!silhouette && !hitFlash) {
        // Wide cheeky grin
        val grin = Path().apply {
            moveTo(cx - u * 0.18f, cy + u * 0.04f)
            quadraticTo(cx, cy + u * 0.20f, cx + u * 0.18f, cy + u * 0.04f)
            quadraticTo(cx, cy + u * 0.10f, cx - u * 0.18f, cy + u * 0.04f)
            close()
        }
        drawPath(grin, Color.White)
        drawPath(grin, outline, style = Stroke(width = u * 0.025f))
    }
    drawCuteEyes(Offset(cx - u * 0.11f, cy - u * 0.08f), Offset(cx + u * 0.11f, cy - u * 0.08f), u * 0.055f, silhouette, hitFlash, Color(0xFFFF1744))
}

private fun DrawScope.drawSeeungeheuer(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color, outline: Color, stroke: Stroke,
    bob: Float, silhouette: Boolean, hitFlash: Boolean
) {
    // Coiled sea serpent body
    val body = Path().apply {
        moveTo(cx - u * 0.34f, cy + u * 0.28f)
        quadraticTo(cx - u * 0.10f, cy + u * 0.02f, cx + u * 0.12f, cy + u * 0.24f)
        quadraticTo(cx + u * 0.36f, cy + u * 0.36f, cx + u * 0.30f, cy + u * 0.02f)
        quadraticTo(cx + u * 0.16f, cy - u * 0.26f, cx - u * 0.10f, cy - u * 0.18f + (bob - 0.5f) * u * 0.04f)
    }
    drawPath(body, primary, style = Stroke(width = u * 0.22f))
    drawPath(body, outline, style = Stroke(width = u * 0.03f))
    // Head crest
    val crest = Path().apply {
        moveTo(cx - u * 0.16f, cy - u * 0.32f)
        lineTo(cx - u * 0.28f, cy - u * 0.44f)
        lineTo(cx - u * 0.04f, cy - u * 0.40f)
        close()
    }
    drawPath(crest, accent); drawPath(crest, outline, style = stroke)
    // Head
    drawCircle(primary, u * 0.17f, Offset(cx - u * 0.12f, cy - u * 0.18f))
    drawCircle(outline, u * 0.17f, Offset(cx - u * 0.12f, cy - u * 0.18f), style = stroke)
    drawCuteEyes(Offset(cx - u * 0.19f, cy - u * 0.20f), Offset(cx - u * 0.06f, cy - u * 0.20f), u * 0.038f, silhouette, hitFlash, Color(0xFFFFD54F))
}

private fun DrawScope.drawNachtfuchs(
    cx: Float, cy: Float, u: Float, primary: Color, accent: Color, outline: Color, stroke: Stroke,
    flicker: Float, silhouette: Boolean, hitFlash: Boolean
) {
    // Tall sleek ears with gold rings
    val lEar = Path().apply { moveTo(cx - u * 0.12f, cy - u * 0.22f); lineTo(cx - u * 0.24f, cy - u * 0.44f); lineTo(cx - u * 0.02f, cy - u * 0.30f); close() }
    val rEar = Path().apply { moveTo(cx + u * 0.12f, cy - u * 0.22f); lineTo(cx + u * 0.24f, cy - u * 0.44f); lineTo(cx + u * 0.02f, cy - u * 0.30f); close() }
    drawPath(lEar, primary); drawPath(lEar, outline, style = stroke)
    drawPath(rEar, primary); drawPath(rEar, outline, style = stroke)
    // Tail
    drawOval(primary, Offset(cx + u * 0.12f, cy - u * 0.08f), Size(u * 0.28f, u * 0.18f))
    drawOval(outline, Offset(cx + u * 0.12f, cy - u * 0.08f), Size(u * 0.28f, u * 0.18f), style = stroke)
    // Body & head
    drawOval(primary, Offset(cx - u * 0.22f, cy - u * 0.04f), Size(u * 0.40f, u * 0.36f))
    drawOval(outline, Offset(cx - u * 0.22f, cy - u * 0.04f), Size(u * 0.40f, u * 0.36f), style = stroke)
    drawCircle(primary, u * 0.18f, Offset(cx - u * 0.02f, cy - u * 0.16f))
    drawCircle(outline, u * 0.18f, Offset(cx - u * 0.02f, cy - u * 0.16f), style = stroke)
    // Glowing moon rings
    if (!silhouette && !hitFlash) {
        drawCircle(accent, u * 0.055f * flicker, Offset(cx - u * 0.02f, cy - u * 0.25f), style = Stroke(width = u * 0.025f))
        drawCircle(accent, u * 0.05f, Offset(cx - u * 0.08f, cy + u * 0.12f), style = Stroke(width = u * 0.025f))
    }
    drawCuteEyes(Offset(cx - u * 0.09f, cy - u * 0.16f), Offset(cx + u * 0.05f, cy - u * 0.16f), u * 0.040f, silhouette, hitFlash, Color(0xFFFF5252))
}
