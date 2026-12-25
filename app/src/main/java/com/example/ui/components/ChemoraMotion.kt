package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AccentSky
import com.example.ui.theme.GoodEmerald
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.WarnAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class AmbientParticle(
    val xFraction: Float,
    val startY: Float,
    val speed: Float,
    val radiusDp: Float,
    val driftAmp: Float,
    val phase: Float,
    val color: Color
)

/**
 * Lightweight optional floating particles. Disabled automatically when
 * ambientEffectsEnabled is off or reduceMotion is on for maximum frame rate.
 */
@Composable
fun LabAmbientParticles(
    modifier: Modifier = Modifier,
    particleCount: Int = 10
) {
    val settings = LocalAppSettings.current
    if (!settings.ambientEffectsEnabled || settings.reduceMotion) return

    val accent = MaterialTheme.colorScheme.primary
    val palette = remember(accent) {
        listOf(accent, AccentSky, Color(0xFFA78BFA), GoodEmerald)
    }
    val particles = remember(particleCount, palette) {
        val rng = Random(42)
        List(particleCount) { idx ->
            AmbientParticle(
                xFraction = rng.nextFloat(),
                startY = rng.nextFloat(),
                speed = 0.25f + rng.nextFloat() * 0.45f,
                radiusDp = 2.0f + rng.nextFloat() * 3.2f,
                driftAmp = 0.015f + rng.nextFloat() * 0.025f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                color = palette[idx % palette.size]
            )
        }
    }

    val clockState = rememberInfiniteTransition(label = "ambient_particles").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_clock"
    )

    // Read clockState strictly inside Canvas draw lambda to avoid recompositions
    Canvas(modifier = modifier) {
        val clock = clockState.value
        val t = clock * 2f * PI.toFloat()
        particles.forEach { p ->
            val rawProgress = (p.startY - clock * p.speed * 1.2f) % 1f
            val yFraction = if (rawProgress < 0f) rawProgress + 1f else rawProgress
            val x = (p.xFraction + sin(t + p.phase) * p.driftAmp) * size.width
            val y = yFraction * size.height
            val fade = when {
                yFraction < 0.14f -> yFraction / 0.14f
                yFraction > 0.88f -> (1f - yFraction) / 0.12f
                else -> 1f
            }.coerceIn(0f, 1f)
            val radius = p.radiusDp.dp.toPx()
            drawCircle(
                color = p.color.copy(alpha = 0.55f * fade),
                radius = radius,
                center = Offset(x, y)
            )
        }
    }
}

/**
 * Tactile spring scale-down on press; becomes a no-op when Reduce Motion is enabled.
 */
fun Modifier.bouncyPress(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.965f
): Modifier = composed {
    val reduceMotion = LocalAppSettings.current.reduceMotion
    if (reduceMotion) return@composed this
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "press_scale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Fast, scroll-friendly entrance without delayed layout jumps or lag.
 */
@Composable
fun StaggeredEntrance(
    index: Int,
    content: @Composable () -> Unit
) {
    val reduceMotion = LocalAppSettings.current.reduceMotion
    if (reduceMotion) {
        content()
        return
    }
    var visible by remember { mutableStateOf(index == 0) }
    LaunchedEffect(Unit) {
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 180 + (index.coerceAtMost(3) * 35)))
    ) {
        content()
    }
}

/**
 * Gradient progress bar with optional draw-phase beacon glow (zero recompositions).
 */
@Composable
fun ProgressGlowBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 9.dp,
    startColor: Color = MaterialTheme.colorScheme.primary,
    endColor: Color = GoodEmerald
) {
    val settings = LocalAppSettings.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = if (settings.reduceMotion) tween(0) else tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "glow_progress"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val showBeacon = settings.ambientEffectsEnabled && !settings.reduceMotion

    val pulseState = if (showBeacon) {
        rememberInfiniteTransition(label = "glow_dot_pulse").animateFloat(
            initialValue = 0.5f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dot_alpha"
        )
    } else null

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(999.dp))
    ) {
        val corner = CornerRadius(size.height / 2f, size.height / 2f)
        drawRoundRect(color = trackColor, cornerRadius = corner)
        val fillWidth = (size.width * animatedProgress).coerceAtLeast(if (animatedProgress > 0f) size.height else 0f)
        if (fillWidth > 0f) {
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(startColor, endColor),
                    startX = 0f,
                    endX = fillWidth
                ),
                size = Size(fillWidth, size.height),
                cornerRadius = corner
            )
            if (pulseState != null) {
                val cx = (fillWidth - size.height / 2f).coerceAtLeast(size.height / 2f)
                drawCircle(
                    color = endColor.copy(alpha = 0.42f * pulseState.value),
                    radius = size.height * 0.9f,
                    center = Offset(cx, size.height / 2f)
                )
            }
        }
    }
}

/**
 * Animated radial gauge arc respecting Reduce Motion.
 */
@Composable
fun RadialScoreGauge(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
    strokeWidth: Dp = 9.dp,
    startColor: Color = MaterialTheme.colorScheme.primary,
    endColor: Color = GoodEmerald,
    content: @Composable () -> Unit
) {
    val reduceMotion = LocalAppSettings.current.reduceMotion
    val animatedSweep by animateFloatAsState(
        targetValue = (progress.coerceIn(0f, 1f)) * 360f,
        animationSpec = if (reduceMotion) tween(0) else tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "gauge_sweep"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f + 2.dp.toPx()
            val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor.copy(alpha = 0.9f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedSweep > 1f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0.0f to startColor,
                        0.5f to endColor,
                        1.0f to startColor
                    ),
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        content()
    }
}

/**
 * Draw-phase Bohr electron shell model driven by element.shells; static when Reduce Motion is enabled.
 */
@Composable
fun ElectronShellOrbital(
    symbol: String,
    shells: List<Int>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalAppSettings.current.reduceMotion
    val angleState = if (!reduceMotion) {
        rememberInfiniteTransition(label = "electron_orbit").animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orbit_angle"
        )
    } else null

    Box(
        modifier = modifier.size(160.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val angle = angleState?.value ?: 30f
            val center = Offset(size.width / 2f, size.height / 2f)
            val count = shells.size.coerceAtLeast(1)
            val isDense = count >= 7
            val maxRadius = (size.minDimension / 2f) - (if (isDense) 6.dp else 8.dp).toPx()
            val nucleusRadius = (if (isDense) 17.dp else 20.dp).toPx()
            val glowRadius = (if (isDense) 3.8.dp else 4.6.dp).toPx()
            val coreRadius = (if (isDense) 2.0.dp else 2.4.dp).toPx()
            val step = (maxRadius - nucleusRadius - 3.dp.toPx()) / count

            shells.forEachIndexed { ringIndex, electronCount ->
                val radius = nucleusRadius + step * (ringIndex + 1)
                drawCircle(
                    color = accentColor.copy(alpha = 0.25f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
                val speedMultiplier = if (ringIndex % 2 == 0) 1f else -0.75f
                val baseAngleDeg = angle * speedMultiplier + ringIndex * 37f
                for (e in 0 until electronCount) {
                    val deg = baseAngleDeg + (360f / electronCount.coerceAtLeast(1)) * e
                    val rad = deg * (PI / 180.0)
                    val ex = center.x + (radius * cos(rad)).toFloat()
                    val ey = center.y + (radius * sin(rad)).toFloat()
                    drawCircle(
                        color = accentColor.copy(alpha = 0.36f),
                        radius = glowRadius,
                        center = Offset(ex, ey)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = coreRadius,
                        center = Offset(ex, ey)
                    )
                }
            }

            drawCircle(
                color = accentColor.copy(alpha = 0.26f),
                radius = nucleusRadius,
                center = center
            )
            drawCircle(
                color = accentColor,
                radius = nucleusRadius,
                center = center,
                style = Stroke(width = 1.8.dp.toPx())
            )
        }
        Text(
            text = symbol,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White
        )
    }
}

private data class ConfettiSpark(
    val angleRad: Float,
    val distance: Float,
    val sizeDp: Float,
    val color: Color,
    val isHex: Boolean
)

/**
 * Celebratory one-shot spark burst when passing a quiz level; skipped when Reduce Motion is enabled.
 */
@Composable
fun CompletionConfettiCanvas(
    triggerKey: Any,
    modifier: Modifier = Modifier
) {
    if (LocalAppSettings.current.reduceMotion) return
    val accent = MaterialTheme.colorScheme.primary
    val progress = remember { Animatable(0f) }
    val sparks = remember(triggerKey, accent) {
        val rng = Random(triggerKey.hashCode())
        val colors = listOf(accent, AccentSky, GoodEmerald, WarnAmber, Color(0xFFA78BFA))
        List(28) { i ->
            ConfettiSpark(
                angleRad = (rng.nextFloat() * 2f * PI.toFloat()),
                distance = 0.28f + rng.nextFloat() * 0.62f,
                sizeDp = 3.2f + rng.nextFloat() * 4.0f,
                color = colors[i % colors.size],
                isHex = i % 3 == 0
            )
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
        )
    }

    Canvas(modifier = modifier) {
        val p = progress.value
        if (p <= 0f || p >= 1f) return@Canvas
        val origin = Offset(size.width / 2f, size.height * 0.30f)
        val maxSpan = size.minDimension * 0.6f
        val alpha = (1f - p * p).coerceIn(0f, 1f)
        val gravity = p * p * 42.dp.toPx()

        sparks.forEach { s ->
            val dist = maxSpan * s.distance * p
            val x = origin.x + cos(s.angleRad) * dist
            val y = origin.y + sin(s.angleRad) * dist + gravity
            val r = s.sizeDp.dp.toPx() * (1f - p * 0.35f)
            if (s.isHex) {
                drawHexagon(Offset(x, y), r, s.color.copy(alpha = alpha))
            } else {
                drawCircle(color = s.color.copy(alpha = alpha), radius = r, center = Offset(x, y))
            }
        }
    }
}

private fun DrawScope.drawHexagon(center: Offset, radius: Float, color: Color) {
    val path = Path()
    for (i in 0 until 6) {
        val angle = (PI / 3.0 * i) - (PI / 6.0)
        val px = center.x + (radius * cos(angle)).toFloat()
        val py = center.y + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path, color = color)
}
