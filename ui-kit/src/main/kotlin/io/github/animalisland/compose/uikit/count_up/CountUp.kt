package io.github.animalisland.compose.uikit.count_up

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.IslandFrames
import io.github.animalisland.compose.motion.IslandMotionFrame
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.LocalIslandMotionSettings
import io.github.animalisland.compose.motion.frameSpec
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.motion.spec
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.animation.IslandBehaviorTiming
import io.github.animalisland.compose.tokens.animation.IslandEasing
import io.github.animalisland.compose.tokens.animation.IslandTimings
import io.github.animalisland.compose.tokens.islandTokens
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

enum class CountUpVariant { Default, Island }
enum class CountUpEasing(val easing: Easing) {
    Linear(IslandEasing.Linear),
    EaseInCubic(Easing { it * it * it }),
    EaseOutCubic(IslandEasing.CountUpDefault),
    EaseInOutCubic(Easing { if (it < 0.5f) 4f * it * it * it else 1f - (2f - 2f * it).pow(3) / 2f }),
    EaseOutExpo(Easing { if (it == 1f) 1f else 1f - 2f.pow(-10f * it) }),
}

data class CountUpCompleteResult(val shouldRepeat: Boolean = false, val delaySeconds: Double = 0.0, val newStartAt: Double? = null)
data class CountUpRenderState(val value: Double, val reset: (Double?) -> Unit)
data class CountUpCelebrateOptions(val text: (@Composable () -> Unit)? = null)

internal fun formatCount(value: Double, places: Int, decimal: String, group: String): String {
    if (!value.isFinite()) return value.toString()
    val parts = BigDecimal.valueOf(value).setScale(places.coerceIn(0, 100), RoundingMode.HALF_UP).toPlainString().split('.')
    val integer = if (group.isEmpty()) parts[0] else {
        val raw = parts[0]
        val digits = raw.removePrefix("-").reversed().chunked(3).joinToString(group.reversed()).reversed()
        if (raw.startsWith("-")) "-$digits" else digits
    }
    return if (parts.size == 1) integer else integer + decimal + parts[1]
}

@Composable
fun CountUp(
    end: Double, modifier: Modifier = Modifier, start: Double = 0.0, durationSeconds: Double = 2.0,
    isCounting: Boolean = false, decimalPlaces: Int? = null, decimalSeparator: String = ".", thousandsSeparator: String = "",
    easing: Easing = CountUpEasing.EaseOutCubic.easing, formatter: (@Composable (Double) -> Unit)? = null,
    updateIntervalSeconds: Double = 0.0, prefix: (@Composable () -> Unit)? = null, suffix: (@Composable () -> Unit)? = null,
    size: IslandSize = IslandSize.Middle, variant: CountUpVariant = CountUpVariant.Default, bordered: Boolean = false,
    celebrate: Boolean = false, celebrateOptions: CountUpCelebrateOptions? = null,
    onUpdate: ((Double) -> Unit)? = null, onComplete: ((Double) -> CountUpCompleteResult?)? = null,
    children: (@Composable (CountUpRenderState) -> Unit)? = null,
) {
    val settings = LocalIslandMotionSettings.current
    val totalMillis = (durationSeconds.takeIf { it.isFinite() && it >= 0 } ?: 0.0).times(1000).coerceAtMost(Int.MAX_VALUE.toDouble())
    var initial by remember(start, end, totalMillis) { mutableDoubleStateOf(start) }
    var run by remember(start, end, totalMillis) { mutableIntStateOf(0) }
    var display by remember(start, end, totalMillis, run) { mutableDoubleStateOf(initial) }
    var completed by remember(start, end, totalMillis, run) { mutableStateOf(false) }
    var celebration by remember(start, end, totalMillis, run) { mutableStateOf(false) }
    val progress = remember(start, end, totalMillis, run) { Animatable(0f) }
    val update by rememberUpdatedState(onUpdate)
    val complete by rememberUpdatedState(onComplete)
    val curve by rememberUpdatedState(easing)
    val intervals by rememberUpdatedState(updateIntervalSeconds.takeIf { it.isFinite() && it > 0 }?.times(1000))
    val celebrateNow by rememberUpdatedState(celebrate || celebrateOptions != null)
    fun reset(value: Double?) { initial = value?.takeIf(Double::isFinite) ?: start; run++ }

    LaunchedEffect(start, end, totalMillis, run, isCounting, settings) {
        if (!isCounting || completed) return@LaunchedEffect
        if (totalMillis > 0) {
            val time = IslandTimings.CountUp.copy(durationMs = (totalMillis * (1 - progress.value)).roundToInt(), easing = IslandEasing.Linear)
            progress.animateTo(1f, time.spec(settings)) {
                val elapsed = totalMillis * value
                val step = intervals
                val fraction = if (value >= 1f || step == null) value else (floor(elapsed / step) * step / totalMillis).toFloat()
                val next = if (value >= 1f) end else initial + (end - initial) * curve.transform(fraction)
                display = next
                update?.invoke(next)
            }
        }
        display = end
        completed = true
        celebration = celebrateNow && settings.enabled
        val replay = complete?.invoke(if (settings.enabled) totalMillis / 1000 else 0.0)
        if (replay?.shouldRepeat == true) {
            val hold = (replay.delaySeconds.takeIf { it.isFinite() && it >= 0 } ?: 0.0).times(1000).toLong()
            if (hold > 0) delay(hold) else androidx.compose.runtime.withFrameNanos { }
            reset(replay.newStartAt)
        }
    }
    LaunchedEffect(celebration) {
        if (celebration) {
            delay((IslandBehaviorTiming.CountUpCelebrateHoldMs * settings.previewDurationMultiplier).toLong().coerceAtLeast(0))
            celebration = false
        }
    }
    val places = decimalPlaces ?: maxOf(
        start.takeIf(Double::isFinite)?.let { BigDecimal.valueOf(it).stripTrailingZeros().scale() } ?: 0,
        end.takeIf(Double::isFinite)?.let { BigDecimal.valueOf(it).stripTrailingZeros().scale() } ?: 0,
    )
    val label = formatCount(display, places, decimalSeparator, thousandsSeparator)
    val tokens = islandTokens
    val island = variant == CountUpVariant.Island
    val font = when (size) { IslandSize.Small -> 20; IslandSize.Middle -> 26; IslandSize.Large -> 34 }
    val outer = RoundedCornerShape(20.dp)
    val inner = RoundedCornerShape(12.dp)
    val bounce = remember { Animatable(1f) }
    val bounceSpec = IslandTimings.CountUpPop.frameSpec(IslandFrames.CountUpScale, settings)
    LaunchedEffect(celebration, run) {
        bounce.snapTo(1f)
        if (celebration) bounce.animateTo(1f, bounceSpec)
    }
    Box(modifier.then(if (island) Modifier.border(2.dp, Color(0xFFD4C4A8), outer) else Modifier.shadow(2.dp, outer))
        .background(if (island) Color(0xFFF7F3DF) else tokens.colors.background, outer)
        .padding(horizontal = if (island) 20.dp else 18.dp, vertical = 12.dp)
        .clearAndSetSemantics {
            if (!isCounting || completed) { contentDescription = label; liveRegion = LiveRegionMode.Polite }
        }) {
        if (celebration) key(run) { Celebration(Modifier.matchParentSize(), celebrateOptions?.text) }
        Row(Modifier.graphicsLayer { scaleX = bounce.value; scaleY = bounce.value }
            .background(Brush.verticalGradient(listOf(if (island) Color(0xFFFFFDF4) else Color.White, Color(0xFFF8F8F0))), inner)
            .then(if (bordered) Modifier.border(1.5.dp, Color(0xFFD4C9B4), inner) else Modifier)
            .padding(horizontal = 8.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
            prefix?.invoke()
            when {
                children != null -> children(CountUpRenderState(display, ::reset))
                formatter != null -> formatter(display)
                else -> BasicText(label, style = tokens.typography.style(size = font.sp, weight = FontWeight.Black)
                    .copy(color = Color(0xFF8B7355), fontFeatureSettings = "tnum"))
            }
            suffix?.invoke()
        }
    }
}

@Composable
private fun Celebration(modifier: Modifier, badge: (@Composable () -> Unit)?) {
    val settings = LocalIslandMotionSettings.current
    val first = remember { Animatable(0f) }
    val second = remember { Animatable(0f) }
    val ring = IslandTimings.CountUpRing
    LaunchedEffect(Unit) { first.animateTo(1f, ring.copy(delayMs = 0).spec(settings)) }
    LaunchedEffect(Unit) { second.animateTo(1f, ring.spec(settings)) }
    val sparks = remember { List(4) { Animatable(0f) } }
    for ((index, spark) in sparks.withIndex()) {
        val timing = IslandTimings.CountUpSparkle.copy(delayMs = index * IslandBehaviorTiming.CountUpSparkleStaggerMs)
        LaunchedEffect(index) { spark.animateTo(1f, timing.spec(settings)) }
    }
    Canvas(modifier) {
        listOf(first.value, second.value).forEachIndexed { index, phase ->
            val extra = size * (0.5f * phase)
            val color = if (index == 0) Color(0xFFF7CD67) else Color(0xFFFFCC00)
            drawRoundRect(color.copy(alpha = (0.9f - 0.15f * index) * (1 - phase)),
                Offset(-extra.width / 2, -extra.height / 2), Size(size.width + extra.width, size.height + extra.height), CornerRadius(14.dp.toPx()), style = Stroke(2.dp.toPx()))
        }
        for ((index, motion) in sparks.withIndex()) {
            val phase = motion.value
            val dx = if (index % 2 == 0) -1 else 1
            val dy = if (index < 2) -1 else 1
            val center = Offset(
                (if (dx < 0) 0f else size.width) + dx * 16.dp.toPx() * phase,
                (if (dy < 0) 0f else size.height) + dy * 14.dp.toPx() * phase,
            )
            val radius = 5.dp.toPx() * (0.4f + 0.6f * phase)
            val star = Path().apply {
                moveTo(center.x, center.y - radius)
                lineTo(center.x + radius * 0.22f, center.y - radius * 0.22f)
                lineTo(center.x + radius, center.y)
                lineTo(center.x + radius * 0.22f, center.y + radius * 0.22f)
                lineTo(center.x, center.y + radius)
                lineTo(center.x - radius * 0.22f, center.y + radius * 0.22f)
                lineTo(center.x - radius, center.y)
                lineTo(center.x - radius * 0.22f, center.y - radius * 0.22f)
                close()
            }
            rotate(90f * phase, center) {
                drawPath(star, Color(0xFFF7CD67), alpha = if (phase < 0.35f) phase / 0.35f else (1 - phase) / 0.65f)
            }
        }
    }
    if (badge != null) {
        val scale = remember { Animatable(0.4f) }
        val alpha = remember { Animatable(0f) }
        val timing = IslandTimings.CountUpBadge
        val badgeFrames = remember { listOf(IslandMotionFrame(0f, 0.4f), IslandMotionFrame(0.55f, 1.12f),
            IslandMotionFrame(0.76f, 0.96f), IslandMotionFrame(1f, 1f)) }
        val opacitySpec = islandAnimationSpec<Float>(IslandTransition.CountBadge)
        LaunchedEffect(Unit) { scale.animateTo(1f, timing.frameSpec(badgeFrames, settings)) }
        LaunchedEffect(Unit) { alpha.animateTo(1f, opacitySpec) }
        Box(modifier, contentAlignment = Alignment.TopCenter) {
            val silhouette = RoundedCornerShape(50.dp)
            Box(Modifier.offset(y = (-33).dp).graphicsLayer { this.alpha = alpha.value; scaleX = scale.value; scaleY = scale.value }
                .background(Brush.verticalGradient(listOf(Color(0xFFFFE08A), Color(0xFFF7CD67))), silhouette)
                .border(1.5.dp, Color(0xFFE0B800), silhouette).padding(horizontal = 10.dp, vertical = 2.dp)) { badge() }
        }
    }
}

@Preview
@Composable
private fun CountUpPreview() { CountUp(420.5, start = 50.0, bordered = true) }
