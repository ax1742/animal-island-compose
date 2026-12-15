package io.github.animalisland.compose.uikit.loading

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import io.github.animalisland.compose.motion.IslandCycles
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.LocalIslandMotionSettings
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.motion.rememberIslandCyclePhase
import io.github.animalisland.compose.tokens.IslandOverlayOrder
import io.github.animalisland.compose.tokens.animation.IslandTimings
import io.github.animalisland.compose.tokens.islandTokens
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.random.Random

enum class LoadingType { Snow, Circle }

@Composable
fun Loading(
    modifier: Modifier = Modifier,
    type: LoadingType = LoadingType.Snow,
    showBoat: Boolean = true,
    active: Boolean = true,
    tip: (@Composable () -> Unit)? = null,
    delayMillis: Long = 0,
    fadeDurationMillis: Int = IslandTimings.LoadingReveal.durationMs,
    zIndex: Float = IslandOverlayOrder.Loading,
    accessibilityLabel: String = "加载中",
) {
    val delayMs = delayMillis.coerceAtLeast(0)
    val duration = fadeDurationMillis.coerceAtLeast(0)
    var mounted by remember { mutableStateOf(active && delayMs == 0L) }
    val hidden = remember { Animatable(if (active && delayMs == 0L) 0f else 1f) }
    val enter = islandAnimationSpec<Float>(IslandTransition.LoadingEnter)
    val leave = islandAnimationSpec<Float>(IslandTransition.LoadingExit,
        if (type == LoadingType.Circle) IslandTimings.LoadingReveal.copy(durationMs = duration)
        else IslandTimings.ProgressFill.copy(durationMs = duration))
    LaunchedEffect(active, delayMs, enter, leave, type) {
        if (active) {
            if (!mounted && delayMs > 0) delay(delayMs)
            mounted = true
            if (type == LoadingType.Circle) hidden.snapTo(0f) else hidden.animateTo(0f, enter)
        } else if (mounted) {
            hidden.animateTo(1f, leave)
            mounted = false
        }
    }
    if (!mounted) return
    val intercept = if (active) Modifier.pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                awaitPointerEvent().changes.forEach { it.consume() }
            }
        }
    } else Modifier
    Box(modifier.fillMaxSize().zIndex(zIndex).then(intercept)
        .semantics {
            liveRegion = LiveRegionMode.Polite
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            if (tip == null) contentDescription = accessibilityLabel
        }
        .graphicsLayer { alpha = if (type == LoadingType.Snow) 1f - hidden.value else 1f }
        .drawWithContent {
            val progress = hidden.value
            if (type == LoadingType.Circle && progress > 0f) {
                val radius = (hypot(size.width, size.height) / 2 + 50.dp.toPx()) * progress
                val hole = Path().apply { addOval(Rect(center = center, radius = radius)) }
                clipPath(hole, ClipOp.Difference) { this@drawWithContent.drawContent() }
            } else drawContent()
        }.background(Color(0xFF0B101A)), contentAlignment = Alignment.Center) {
        when (type) {
            LoadingType.Snow -> Snow(Modifier.fillMaxSize())
            LoadingType.Circle -> if (showBoat) Boat(Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 30.dp).size(120.dp))
        }
        Box(Modifier.padding(horizontal = 24.dp)) { tip?.invoke() }
    }
}

@Composable
fun LoadingTip(text: String) {
    BasicText(text, style = islandTokens.typography.style(18.sp, FontWeight.ExtraBold)
        .copy(color = Color(0xFFF8F8F0), textAlign = TextAlign.Center, lineHeight = 27.sp, letterSpacing = 0.72.sp))
}

private data class Flake(val x: Float, val offset: Double, val diameter: Float, val period: Int)

@Composable
private fun Snow(modifier: Modifier) {
    val particles = remember {
        val random = Random(7249)
        List(50) {
            Flake(random.nextFloat(), random.nextDouble(), 1f + random.nextFloat() * 5f,
                random.nextInt(IslandTimings.SnowFallMinMs, IslandTimings.SnowFallMaxMs + 1))
        }
    }
    val settings = LocalIslandMotionSettings.current
    val scale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    val running = settings.enabled && scale > 0f && LocalWindowInfo.current.isWindowFocused
    var duration by remember { mutableDoubleStateOf(0.0) }
    LaunchedEffect(running, settings.previewDurationMultiplier, scale) {
        if (!running) return@LaunchedEffect
        var previous: Long? = null
        while (true) {
            withFrameNanos { now ->
                previous?.let { duration += (now - it) / (1_000_000.0 * scale * settings.previewDurationMultiplier) }
                previous = now
            }
        }
    }
    Canvas(modifier) {
        val travel = size.height + 60.dp.toPx()
        particles.forEach {
            val phase = (it.offset + duration / it.period) % 1.0
            drawCircle(Color.White, it.diameter.dp.toPx() / 2, Offset(it.x * size.width, phase.toFloat() * travel - 30.dp.toPx()))
        }
        if (size.minDimension > 0) drawRect(Brush.radialGradient(
            0.55f to Color.Transparent, 1f to Color(0x99050A14), center = center, radius = size.maxDimension / 1.6f))
    }
}

private val boatParts = listOf(
    "M22.08 9.64 L22.08 27.83 L9.64 27.83 Z" to Color(0xFFE76F51),
    "M25.92 6.76 L25.92 27.83 L39.32 27.83 Z" to Color(0xFFFAEDCD),
    "M7.72 31.66 L40.28 31.66 L35.49 39.32 L12.51 39.32 Z" to Color(0xFF8B5E3C),
)

@Composable
private fun Boat(modifier: Modifier) {
    val lift by rememberIslandCyclePhase(IslandCycles.SailboatBob, true, label = "Boat lift")
    val drift by rememberIslandCyclePhase(IslandCycles.SailboatWave, true, label = "Boat wake")
    val paths = remember { boatParts.map { (path, color) -> PathParser().parsePathString(path).toPath() to color } }
    Canvas(modifier) {
        val u = size.minDimension / 48f
        val ink = Color(0xFF2A2A2A)
        scale(u, u, pivot = Offset.Zero) {
            translate(0f, -lift * 2f) {
                rotate(lift, pivot = Offset(24f, 39.32f)) {
                    scale(0.8f, pivot = Offset(24f, 39.32f)) {
                        for ((path, color) in paths) {
                            drawPath(path, color)
                            drawPath(path, ink, style = Stroke(3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }
                        drawLine(ink, Offset(24f, 4.85f), Offset(24f, 29.75f), 3f, StrokeCap.Round)
                        drawCircle(Color(0xFFE76F51), 1.53f, Offset(29.75f, 17.3f))
                    }
                }
            }
            clipRect(left = 9.63f, top = 0f, right = 38.37f, bottom = 48f) {
                val water = Path().apply {
                    var x = -33f + drift * 28.74f
                    moveTo(x, 43.15f)
                    repeat(10) {
                        cubicTo(x + 2.4f, 41.24f, x + 4.8f, 45.07f, x + 9.58f, 43.15f)
                        x += 9.58f
                    }
                }
                drawPath(water, Color(0xFF2A9D8F), style = Stroke(1.9f, cap = StrokeCap.Round))
            }
        }
    }
}

@Preview
@Composable
fun LoadingPreview() {
    Box(Modifier.size(200.dp)) {
        Loading(type = LoadingType.Circle, tip = { LoadingTip("Loading") })
    }
}
