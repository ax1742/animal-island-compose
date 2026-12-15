package io.github.animalisland.compose.uikit.internal

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.LocalIslandMotionSettings
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.IslandAndroidLayout
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.IslandSourceDefaults
import io.github.animalisland.compose.tokens.islandTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class ChoiceDirection { Horizontal, Vertical }

data class ChoiceOption<T : Any>(
    val value: T,
    val label: String,
    val disabled: Boolean = false,
    val labelContent: (@Composable () -> Unit)? = null,
)

@Composable
internal fun ChoiceGroup(modifier: Modifier, direction: ChoiceDirection, entries: @Composable () -> Unit) {
    val spacing = islandTokens.spacing
    if (direction == ChoiceDirection.Vertical) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(spacing.md)) { entries() }
    } else {
        FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(spacing.lg)) { entries() }
    }
}

@Composable
internal fun ChoiceItem(
    modifier: Modifier,
    choiceSize: IslandSize,
    checked: Boolean,
    disabled: Boolean,
    focused: Boolean,
    label: String,
    labelContent: (@Composable () -> Unit)?,
) {
    val diameter = when (choiceSize) {
        IslandSize.Small -> 18.dp
        IslandSize.Middle -> 22.dp
        IslandSize.Large -> 28.dp
    }
    val tokens = islandTokens
    val font = when (choiceSize) {
        IslandSize.Small -> tokens.typography.smallSize
        IslandSize.Middle -> tokens.typography.baseSize
        IslandSize.Large -> tokens.typography.largeSize
    }
    val fill by animateColorAsState(
        if (disabled) Color(0xFFF0ECE2) else if (checked) Color(0xFF19C8B9) else Color(0xFFF7F3DF),
        islandAnimationSpec(IslandTransition.Press), label = "Choice fill",
    )
    val border by animateColorAsState(
        if (disabled) Color(0xFFD4C9B4) else if (checked) Color(0xFF50B9AB) else Color(0xFFC4B89E),
        islandAnimationSpec(IslandTransition.Press), label = "Choice border",
    )
    val stroke by animateFloatAsState(if (checked) 1f else 0f,
        islandAnimationSpec(IslandTransition.SelectionStroke), label = "Choice check stroke")
    val burst = remember { Animatable(1f) }
    val splashSpec = islandAnimationSpec<Float>(IslandTransition.SelectionSplash)
    val motionEnabled = LocalIslandMotionSettings.current.enabled
    LaunchedEffect(checked, disabled, motionEnabled, splashSpec) {
        burst.snapTo(1f)
        if (checked && !disabled && motionEnabled) {
            burst.snapTo(0f)
            burst.animateTo(1f, splashSpec)
        }
    }
    Row(modifier.heightIn(min = IslandAndroidLayout.minimumInteractiveTarget),
        horizontalArrangement = Arrangement.spacedBy(tokens.spacing.sm), verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(diameter)) {
            val r = size.minDimension / 2
            if (focused && !disabled) drawCircle(IslandSourceDefaults.checkboxFocusYellow, r + 3.dp.toPx(), style = Stroke(2.dp.toPx()))
            drawCircle(fill, r)
            val line = 2.dp.toPx()
            if (r > line / 2) drawCircle(border, r - line / 2, style = Stroke(line))
            val progress = burst.value
            if (progress > 0f && progress < 1f) {
                val radius = r + progress * 22.dp.toPx()
                repeat(6) { index ->
                    val angle = index * PI / 3 - PI / 2
                    val dot = center + Offset((cos(angle) * radius).toFloat(), (sin(angle) * radius).toFloat())
                    drawCircle(Color(0xFF19C8B9).copy(alpha = (1f - progress) * 0.82f), 2.5.dp.toPx() * (1f - progress), dot)
                }
            }
            if (stroke > 0f) {
                val basis = Path().apply {
                    moveTo(size.width * 0.28f, size.height * 0.54f)
                    lineTo(size.width * 0.44f, size.height * 0.69f)
                    lineTo(size.width * 0.72f, size.height * 0.33f)
                }
                val path = Path()
                val measure = PathMeasure()
                measure.setPath(basis, false)
                measure.getSegment(0f, measure.length * stroke, path, true)
                drawPath(path, if (disabled) Color(0xFFC4B89E) else Color.White,
                    style = Stroke(r * 0.24f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
        if (labelContent != null) labelContent() else BasicText(label, style = tokens.typography.style(font, FontWeight.Medium)
            .copy(color = if (disabled) Color(0xFFC4B89E) else if (checked) Color(0xFF794F27) else Color(0xFF725D42)))
    }
}
