package io.github.animalisland.compose.uikit.rate

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.motion.IslandFrames
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.LocalIslandMotionSettings
import io.github.animalisland.compose.motion.frameSpec
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.animation.IslandTiming
import io.github.animalisland.compose.tokens.animation.IslandTimings
import io.github.animalisland.compose.tokens.islandTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class RateBurst(val previous: Int, val selected: Int, val sequence: Int)

@Composable
fun Rate(
    modifier: Modifier = Modifier,
    value: Double? = null,
    defaultValue: Int = 0,
    count: Int = 5,
    size: IslandSize = IslandSize.Middle,
    readOnly: Boolean = false,
    allowClear: Boolean = true,
    accessibilityLabel: String = "Rating",
    optionLabel: (Int) -> String = { "$it stars" },
    onChange: (Int) -> Unit = {},
) {
    var inner by rememberSaveable { mutableIntStateOf(defaultValue) }
    var hovering by remember { mutableIntStateOf(0) }
    var burst by remember { mutableStateOf(RateBurst(0, 0, 0)) }
    val total = count.coerceAtLeast(0)
    val real = value ?: inner.toDouble()
    val chosen = (if (real.isNaN()) 0 else real.roundToInt()).coerceIn(0, total)
    val displayed = if (readOnly || hovering == 0) chosen else hovering.coerceIn(0, total)
    val requesters = remember(total) { List(total) { FocusRequester() } }
    val commit = { next: Int ->
        if (!readOnly && next.toDouble() != real) {
            if (value == null) inner = next
            hovering = 0
            burst = RateBurst(chosen, next, burst.sequence + 1)
            onChange(next)
        }
    }
    val tokens = islandTokens
    val spacing = when (size) {
        IslandSize.Small -> tokens.spacing.xs
        IslandSize.Middle -> 6.dp
        IslandSize.Large -> tokens.spacing.sm
    }
    Row(modifier.selectableGroup().semantics { contentDescription = accessibilityLabel }.onPreviewKeyEvent { event ->
        if (event.type != KeyEventType.KeyDown || total == 0 || readOnly) return@onPreviewKeyEvent false
        val next = when (event.key) {
            Key.DirectionRight, Key.DirectionUp -> (chosen + 1).coerceAtMost(total)
            Key.DirectionLeft, Key.DirectionDown -> (chosen - 1).coerceAtLeast(1)
            Key.MoveHome -> 1
            Key.MoveEnd -> total
            else -> return@onPreviewKeyEvent false
        }
        hovering = 0
        requesters[next - 1].requestFocus()
        commit(next)
        true
    }, horizontalArrangement = Arrangement.spacedBy(spacing), verticalAlignment = Alignment.CenterVertically) {
        for (index in 1..total) {
            RateStar(
                Modifier.focusRequester(requesters[index - 1]), index,
                displayed >= index, chosen == index, readOnly, size, burst, optionLabel(index),
                onHover = { enters -> if (enters) hovering = index else if (hovering == index) hovering = 0 },
                onClick = { commit(if (allowClear && chosen == index) 0 else index) },
            )
        }
    }
}

@Composable
private fun RateStar(
    modifier: Modifier, index: Int, filled: Boolean, selected: Boolean, readOnly: Boolean,
    starSize: IslandSize, burst: RateBurst, label: String, onHover: (Boolean) -> Unit, onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    LaunchedEffect(hovered, readOnly) { onHover(hovered && !readOnly) }
    val tokens = islandTokens
    val settings = LocalIslandMotionSettings.current
    val pop = remember { Animatable(1f) }
    val particles = remember { Animatable(1f) }
    val splash = islandAnimationSpec<Float>(IslandTransition.SelectionSplash)
    val canPop = burst.previous < index && burst.selected >= index && burst.sequence > 0
    LaunchedEffect(burst, settings, tokens.animation, readOnly) {
        if (canPop && settings.enabled && !readOnly) {
            pop.snapTo(IslandFrames.RatePop.first().value)
            pop.animateTo(1f, IslandTiming(tokens.animation.slowMs, tokens.animation.easing,
                (index - burst.previous - 1) * IslandTimings.RateBurstStepMs)
                .frameSpec(IslandFrames.RatePop, settings))
        } else pop.snapTo(1f)
    }
    LaunchedEffect(burst, splash, settings.enabled, readOnly) {
        particles.snapTo(1f)
        if (canPop && burst.selected == index && settings.enabled && !readOnly) {
            particles.snapTo(0f)
            particles.animateTo(1f, splash)
        }
    }
    val alpha by animateFloatAsState(if (filled) 1f else 0f, islandAnimationSpec(IslandTransition.Toggle), label = "Star fill")
    val outline by animateColorAsState(if (filled) tokens.colors.warning.active else tokens.colors.textDisabled,
        islandAnimationSpec(IslandTransition.Toggle), label = "Star outline")
    val y by animateDpAsState(if (hovered && !readOnly) (-1).dp else 0.dp, islandAnimationSpec(IslandTransition.Press), label = "Star hover")
    val diameter = when (starSize) { IslandSize.Small -> 20.dp
        IslandSize.Middle -> 26.dp
        IslandSize.Large -> 34.dp }
    Box(modifier.sizeIn(minWidth = diameter, minHeight = 48.dp).semantics { contentDescription = label }
        .selectable(selected, interactionSource = source, indication = null, enabled = !readOnly, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(diameter).graphicsLayer {
            translationY = y.toPx()
            scaleX = pop.value
            scaleY = pop.value
        }) {
            val unit = this.size.width / 48f
            val points = intArrayOf(24, 6, 29, 18, 42, 19, 32, 28, 35, 41, 24, 34, 13, 41, 16, 28, 6, 19, 19, 18)
            val path = Path().apply {
                moveTo(points[0] * unit, points[1] * unit)
                for (i in 2 until points.size step 2) lineTo(points[i] * unit, points[i + 1] * unit)
                close()
            }
            if (focused) drawCircle(tokens.colors.warning.normal, this.size.width * 0.57f, style = Stroke(2.dp.toPx()))
            drawPath(path, tokens.colors.warning.normal.copy(alpha = alpha))
            drawPath(path, outline, style = Stroke(3.5f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawCircle(tokens.colors.text.copy(alpha = alpha), 1.3f * unit, Offset(20 * unit, 22 * unit))
            drawCircle(tokens.colors.text.copy(alpha = alpha), 1.3f * unit, Offset(28 * unit, 22 * unit))
            val progress = particles.value
            if (progress > 0f && progress < 1f) {
                val radius = this.size.width * (0.6f + progress)
                repeat(6) { step ->
                    val angle = step * PI / 3 - PI / 2
                    drawCircle(tokens.colors.warning.normal.copy(alpha = 1f - progress), 1.9.dp.toPx() * (1f - progress),
                        center + Offset((cos(angle) * radius).toFloat(), (sin(angle) * radius).toFloat()))
                }
            }
        }
    }
}

@Preview
@Composable
fun RatePreview() {
    Rate(defaultValue = 3)
}
