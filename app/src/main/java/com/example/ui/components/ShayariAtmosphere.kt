package com.example.ui.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CelebrationStyle
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.GoldenGlow
import com.example.ui.theme.LavenderGlow
import com.example.ui.theme.LightBackground
import com.example.ui.theme.LightPastelPink
import com.example.ui.theme.LightSkyBlue
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.NeonPink
import com.example.ui.theme.PinkSoft
import com.example.ui.theme.RoseGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class AmbientParticle(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val phaseOffset: Float,
    val speedMultiplier: Float,
    val colorIndex: Int,
    val isStar: Boolean
)

private data class BurstParticle(
    val startXFraction: Float,
    val velocityX: Float,
    val velocityY: Float,
    val sizeDp: Float,
    val spinDeg: Float,
    val color: Color
)

@Composable
fun DreamyAuroraBackground(
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val transition = rememberInfiniteTransition(label = "dreamyAurora")
    val driftPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "driftPhase"
    )
    val twinklePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "twinklePhase"
    )
    val topShiftColor by transition.animateColor(
        initialValue = if (isDarkTheme) MidnightBlue else LightSkyBlue.copy(alpha = 0.72f),
        targetValue = if (isDarkTheme) Color(0xFF200E46) else LightPastelPink.copy(alpha = 0.85f),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8_500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "topShiftColor"
    )

    val particles = remember {
        val rng = Random(1964)
        List(22) { idx ->
            AmbientParticle(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat(),
                radiusDp = 1.6f + rng.nextFloat() * 2.8f,
                phaseOffset = rng.nextFloat() * (2.0 * PI).toFloat(),
                speedMultiplier = 0.6f + rng.nextFloat() * 0.8f,
                colorIndex = idx % 4,
                isStar = idx % 3 == 0
            )
        }
    }

    val darkColors = remember { listOf(LavenderGlow, PinkSoft, SoftCyan, GoldenGlow) }
    val lightColors = remember { listOf(RoyalPurple, NeonPink, SkyBlue, RoseGold) }

    val baseBrush = if (isDarkTheme) {
        Brush.verticalGradient(
            colors = listOf(topShiftColor, DarkBackground, MidnightBlue.copy(alpha = 0.85f), DeepBlack)
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(topShiftColor, LightBackground, LightPastelPink.copy(alpha = 0.45f), LightSkyBlue.copy(alpha = 0.5f))
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBrush)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // 1. Soft Blurred Gradient Orbs (Purple, Pink, Cyan/Blue)
            val orb1Center = Offset(
                x = w * (0.18f + 0.08f * cos(driftPhase)),
                y = h * (0.14f + 0.06f * sin(driftPhase))
            )
            val orb1Radius = w * 0.68f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isDarkTheme) ElectricViolet else RoyalPurple).copy(alpha = if (isDarkTheme) 0.34f else 0.18f),
                        Color.Transparent
                    ),
                    center = orb1Center,
                    radius = orb1Radius
                ),
                radius = orb1Radius,
                center = orb1Center
            )

            val orb2Center = Offset(
                x = w * (0.85f - 0.09f * sin(driftPhase)),
                y = h * (0.34f + 0.07f * cos(driftPhase))
            )
            val orb2Radius = w * 0.62f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isDarkTheme) NeonPink else PinkSoft).copy(alpha = if (isDarkTheme) 0.28f else 0.24f),
                        Color.Transparent
                    ),
                    center = orb2Center,
                    radius = orb2Radius
                ),
                radius = orb2Radius,
                center = orb2Center
            )

            val orb3Center = Offset(
                x = w * (0.30f + 0.12f * sin(driftPhase + 1.2f)),
                y = h * (0.78f - 0.05f * cos(driftPhase))
            )
            val orb3Radius = w * 0.72f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (isDarkTheme) SoftCyan else SkyBlue).copy(alpha = if (isDarkTheme) 0.20f else 0.22f),
                        Color.Transparent
                    ),
                    center = orb3Center,
                    radius = orb3Radius
                ),
                radius = orb3Radius,
                center = orb3Center
            )

            // 2. Lightweight Twinkling Stars & Floating Particles
            val palette = if (isDarkTheme) darkColors else lightColors
            val maxAlpha = if (isDarkTheme) 0.72f else 0.42f

            particles.forEach { p ->
                val pulse = 0.4f + 0.6f * ((sin(twinklePhase * p.speedMultiplier + p.phaseOffset) + 1f) * 0.5f)
                val cx = (p.xFraction * w + 14.dp.toPx() * sin(driftPhase + p.phaseOffset))
                val cy = ((p.yFraction * h - 18.dp.toPx() * (twinklePhase / (2f * PI.toFloat())) * p.speedMultiplier) % h + h) % h
                val color = palette[p.colorIndex].copy(alpha = maxAlpha * pulse)
                val radiusPx = p.radiusDp.dp.toPx()

                if (p.isStar) {
                    val arm = radiusPx * 2.1f
                    drawLine(
                        color = color,
                        start = Offset(cx - arm, cy),
                        end = Offset(cx + arm, cy),
                        strokeWidth = 1.3.dp.toPx()
                    )
                    drawLine(
                        color = color,
                        start = Offset(cx, cy - arm),
                        end = Offset(cx, cy + arm),
                        strokeWidth = 1.3.dp.toPx()
                    )
                } else {
                    drawCircle(
                        color = color,
                        radius = radiusPx,
                        center = Offset(cx, cy)
                    )
                }
            }
        }

        content()
    }
}

@Composable
fun AnimatedCrownLogo(
    size: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "crownLogo")
    val ringRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7_500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ringRotation"
    )
    val pulseScale by transition.animateFloat(
        initialValue = 0.97f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(
        modifier = modifier
            .size(size)
            .scale(pulseScale),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .rotate(ringRotation)
                .clip(CircleShape)
                .border(
                    width = 2.4.dp,
                    brush = Brush.sweepGradient(
                        listOf(RoyalPurple, NeonPink, GoldenGlow, SoftCyan, RoyalPurple)
                    ),
                    shape = CircleShape
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(Color(0xFF1F1240), Color(0xFF391454)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_shayari_king_logo),
                contentDescription = "Shayari King AI Crown Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
fun ShayariCelebrationOverlay(
    triggerKey: Long,
    style: CelebrationStyle,
    modifier: Modifier = Modifier
) {
    if (triggerKey <= 0L) return

    val progress = remember(triggerKey) { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2_100, easing = FastOutSlowInEasing)
        )
    }

    val particles = remember(triggerKey, style) {
        val rng = Random(triggerKey)
        val palette = when (style) {
            CelebrationStyle.BIRTHDAY_CONFETTI -> listOf(GoldenGlow, NeonPink, SoftCyan, ElectricViolet, RoseGold)
            CelebrationStyle.HEARTS_ROMANTIC_SISTER -> listOf(NeonPink, RoseGold, LavenderGlow, PinkSoft)
            CelebrationStyle.STARLIGHT_SPARKLE -> listOf(GoldenGlow, LavenderGlow, SoftCyan, PinkSoft)
        }
        List(26) { idx ->
            BurstParticle(
                startXFraction = 0.12f + rng.nextFloat() * 0.76f,
                velocityX = -0.35f + rng.nextFloat() * 0.7f,
                velocityY = 0.45f + rng.nextFloat() * 0.65f,
                sizeDp = 7f + rng.nextFloat() * 8f,
                spinDeg = rng.nextFloat() * 360f,
                color = palette[idx % palette.size]
            )
        }
    }

    val p = progress.value
    if (p >= 0.99f) return

    val alphaFade = (1f - p).coerceIn(0f, 1f)
    val heartPath = remember { Path() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        particles.forEach { item ->
            val x = w * (item.startXFraction + item.velocityX * p * 0.45f)
            val y = when (style) {
                CelebrationStyle.HEARTS_ROMANTIC_SISTER -> h * (0.85f - item.velocityY * p * 0.72f)
                else -> h * (0.12f + item.velocityY * p * 0.68f)
            }
            val sizePx = item.sizeDp.dp.toPx()
            val color = item.color.copy(alpha = alphaFade * 0.9f)

            when (style) {
                CelebrationStyle.HEARTS_ROMANTIC_SISTER -> {
                    heartPath.reset()
                    val r = sizePx * 0.55f
                    heartPath.moveTo(x, y + r * 0.9f)
                    heartPath.cubicTo(x - r * 1.4f, y, x - r * 0.8f, y - r * 1.1f, x, y - r * 0.35f)
                    heartPath.cubicTo(x + r * 0.8f, y - r * 1.1f, x + r * 1.4f, y, x, y + r * 0.9f)
                    drawPath(heartPath, color = color)
                }
                CelebrationStyle.BIRTHDAY_CONFETTI -> {
                    rotate(degrees = item.spinDeg + p * 260f, pivot = Offset(x, y)) {
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(x - sizePx * 0.6f, y - sizePx * 0.3f),
                            size = androidx.compose.ui.geometry.Size(sizePx * 1.2f, sizePx * 0.6f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f)
                        )
                    }
                }
                CelebrationStyle.STARLIGHT_SPARKLE -> {
                    val arm = sizePx * 0.7f
                    drawLine(color, Offset(x - arm, y), Offset(x + arm, y), strokeWidth = 2.dp.toPx())
                    drawLine(color, Offset(x, y - arm), Offset(x, y + arm), strokeWidth = 2.dp.toPx())
                    drawCircle(color, radius = sizePx * 0.25f, center = Offset(x, y))
                }
            }
        }
    }
}
