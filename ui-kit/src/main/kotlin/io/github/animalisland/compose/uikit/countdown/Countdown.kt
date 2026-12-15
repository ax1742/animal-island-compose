package io.github.animalisland.compose.uikit.countdown

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.IslandCycle
import io.github.animalisland.compose.motion.IslandFrames
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.countdownShake
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.motion.rememberIslandCyclePhase
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.animation.IslandBehaviorTiming
import io.github.animalisland.compose.tokens.animation.IslandEasing
import io.github.animalisland.compose.tokens.islandTokens
import java.util.Date
import kotlin.math.floor
import kotlinx.coroutines.delay

enum class CountdownVariant { Default, Island }
data class CountdownReminderRule(val seconds: Double, val color: Color)
data class CountdownShakeOptions(
    val seconds: Double = 5.0, val urgentSeconds: Double = 3.0,
    val durationMillis: Int? = null, val urgentDurationMillis: Int? = null,
    val distanceDp: Float? = null, val urgentDistanceDp: Float? = null,
    val rotationDegrees: Float? = null, val urgentRotationDegrees: Float? = null,
    val easing: Easing? = null,
)

private val timeParts = Regex("DD|HH|mm|ss|(?:(?!DD|HH|mm|ss)[\\s\\S])+")
internal fun splitCountdown(seconds: Long, days: Boolean): Map<String, String> =
    mapOf("DD" to seconds / 86_400, "HH" to if (days) seconds / 3600 % 24 else seconds / 3600,
        "mm" to seconds / 60 % 60, "ss" to seconds % 60).mapValues { it.value.toString().padStart(2, '0') }

@Composable
fun Countdown(
    value: Long, modifier: Modifier = Modifier, format: String = "HH:mm:ss", prefix: (@Composable () -> Unit)? = null,
    size: IslandSize = IslandSize.Middle, variant: CountdownVariant = CountdownVariant.Default, bordered: Boolean = false,
    reminder: Boolean = false, reminderRules: List<CountdownReminderRule>? = null, shake: CountdownShakeOptions? = null,
    onChange: ((Long) -> Unit)? = null, onFinish: (() -> Unit)? = null,
) {
    var remaining by remember(value) { mutableStateOf<Long?>(null) }
    val change by rememberUpdatedState(onChange)
    val finish by rememberUpdatedState(onFinish)
    LaunchedEffect(value) {
        do {
            val wall = System.currentTimeMillis()
            val next = if (value > wall) value - wall else 0L
            remaining = next
            change?.invoke(next)
            if (next == 0L) {
                finish?.invoke()
                break
            }
            delay(minOf(next, IslandBehaviorTiming.CountdownTickMs.toLong()))
        } while (true)
    }
    val seconds = remaining?.let { it / 1000L + if (it % 1000L == 0L) 0L else 1L }
    val values = splitCountdown(seconds ?: 0, format.contains("DD"))
    val parts = remember(format) { timeParts.findAll(format).map { it.value }.toList() }
    val tokens = islandTokens
    val rules = reminderRules ?: if (reminder) listOf(CountdownReminderRule(60.0, Color(0xFFC77C34)),
        CountdownReminderRule(10.0, tokens.colors.error.normal)) else emptyList()
    val warning = seconds?.let { time ->
        rules.filter { it.seconds.isFinite() && it.seconds >= time.toDouble() }.minByOrNull { it.seconds }?.color
    }
    val ink by animateColorAsState(warning ?: Color(0xFF8B7355), islandAnimationSpec(IslandTransition.Focus), label = "Countdown warning")
    val shaking = shake != null && seconds != null && seconds > 0 && shake.seconds.isFinite() && seconds <= shake.seconds
    val urgent = shaking && seconds <= shake.urgentSeconds
    val preset = countdownShake(urgent, tokens.animation)
    val timing = preset.timing.copy(durationMs = (if (urgent) shake.urgentDurationMillis else shake?.durationMillis)
        ?.coerceIn(16, 60_000) ?: preset.timing.durationMs, easing = IslandEasing.Linear)
    val distance = (if (urgent) shake.urgentDistanceDp else shake?.distanceDp)?.takeIf { it.isFinite() }
        ?.coerceIn(0f, 60_000f) ?: preset.distanceDp
    val rotation = (if (urgent) shake.urgentRotationDegrees else shake?.rotationDegrees)?.takeIf { it.isFinite() }
        ?.coerceIn(0f, 360f) ?: preset.rotationDegrees
    var onScreen by remember { mutableStateOf(false) }
    val phase by rememberIslandCyclePhase(IslandCycle(timing),
        shaking && onScreen && LocalWindowInfo.current.isWindowFocused, label = "Countdown reminder")
    val shape = RoundedCornerShape(20.dp)
    val island = variant == CountdownVariant.Island
    val font = when (size) { IslandSize.Small -> 18; IslandSize.Middle -> 24; IslandSize.Large -> 32 }
    val style = tokens.typography.style(size = font.sp, weight = FontWeight.Black).copy(color = ink, fontFeatureSettings = "tnum",
        lineHeight = (font * 1.2f).sp)
    val readable = parts.joinToString("") { if (it in values) if (seconds == null) "--" else values.getValue(it) else it }
    Row(modifier.then(if (island) Modifier.drawBehind {
        val width = 2.dp.toPx()
        drawRoundRect(Color(0xFFD4C4A8), Offset(width / 2, width / 2),
            Size((this.size.width - width).coerceAtLeast(0f), (this.size.height - width).coerceAtLeast(0f)), CornerRadius(20.dp.toPx()),
            style = Stroke(width, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))))
    } else Modifier.shadow(2.dp, shape))
        .background(if (island) Color(0xFFF7F3DF) else tokens.colors.background, shape)
        .padding(horizontal = if (island) 20.dp else 18.dp, vertical = 12.dp)
        .onGloballyPositioned { val bounds = it.boundsInWindow(); onScreen = bounds.width > 0 && bounds.height > 0 },
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        prefix?.invoke()
        FlowRow(Modifier.clearAndSetSemantics { contentDescription = readable }.graphicsLayer {
            val frames = IslandFrames.CountdownShake
            val index = frames.indexOfFirst { it.fraction > phase }.coerceAtLeast(1)
            val from = frames[index - 1]
            val to = frames[index]
            val segment = ((phase - from.fraction) / (to.fraction - from.fraction)).coerceIn(0f, 1f)
            val weight = (shake?.easing ?: preset.timing.easing).transform(segment)
            val offset = if (shaking) from.value + (to.value - from.value) * weight else 0f
            translationX = distance.dp.toPx() * offset
            rotationZ = rotation * offset
        }, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically) {
            for (part in parts) {
                val number = values[part]
                if (number == null) BasicText(part, style = style.copy(fontSize = if (part == ":") (font + 2).sp else (font - 4).sp))
                else {
                    val unit = RoundedCornerShape(12.dp)
                    Row(Modifier.background(Brush.verticalGradient(listOf(if (island) Color(0xFFFFFDF4) else Color.White,
                        Color(0xFFF8F8F0))), unit)
                        .then(if (bordered) Modifier.border(1.5.dp, warning ?: Color(0xFFD4C9B4), unit) else Modifier)
                        .padding(horizontal = 8.dp, vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        if (seconds == null) BasicText("--", style = style)
                        else for (digit in number) DigitRoll(digit.digitToInt(), style)
                    }
                }
            }
        }
    }
}

@Composable
fun Countdown(value: Date, modifier: Modifier = Modifier, format: String = "HH:mm:ss",
    onChange: ((Long) -> Unit)? = null, onFinish: (() -> Unit)? = null) =
    Countdown(value.time, modifier, format, onChange = onChange, onFinish = onFinish)

@Composable
private fun DigitRoll(digit: Int, style: TextStyle) {
    val travel = remember { Animatable(digit.toFloat()) }
    var previous by remember { mutableStateOf(digit) }
    var target by remember { mutableStateOf(digit.toFloat()) }
    val spec = islandAnimationSpec<Float>(IslandTransition.DigitRoll)
    LaunchedEffect(digit, spec) {
        val amount = (previous - digit + 10) % 10
        previous = digit
        target -= amount
        if (target < -1_000f) {
            target += 1_000f
            travel.snapTo(travel.value + 1_000f)
        }
        travel.animateTo(target, spec)
    }
    val height = with(LocalDensity.current) { style.lineHeight.toDp() }
    val current = travel.value
    val lower = floor(current).toInt()
    val portion = current - lower
    Box(Modifier.height(height).clipToBounds()) {
        BasicText(((lower % 10 + 10) % 10).toString(), Modifier.graphicsLayer {
            translationY = -portion * height.toPx()
        }, style = style, maxLines = 1)
        if (portion != 0f) BasicText((((lower + 1) % 10 + 10) % 10).toString(), Modifier.graphicsLayer {
            translationY = (1f - portion) * height.toPx()
        }, style = style, maxLines = 1)
    }
}

@Preview
@Composable
private fun CountdownPreview() {
    Countdown(System.currentTimeMillis() + 120_000L, format = "mm:ss", bordered = true)
}
