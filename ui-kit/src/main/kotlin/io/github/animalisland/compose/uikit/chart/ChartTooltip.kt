package io.github.animalisland.compose.uikit.chart

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.islandTokens

internal data class ChartTip(val anchor: Offset, val context: ChartTooltipContext)

@Composable
internal fun ChartTooltip(
    modifier: Modifier,
    active: ChartTip?,
    custom: (@Composable (ChartTooltipContext) -> Unit)?,
    format: (Double) -> String,
) {
    var previous by remember { mutableStateOf<ChartTip?>(null) }
    if (active != null) SideEffect { previous = active }
    val shown = active ?: previous ?: return
    val tokens = islandTokens
    val shape = RoundedCornerShape(tokens.borders.radiusLarge)
    val spec = islandAnimationSpec<Float>(IslandTransition.Tooltip)
    Layout(modifier = modifier, content = {
        AnimatedVisibility(active != null, enter = fadeIn(spec), exit = fadeOut(spec)) {
            val context = shown.context
            val scroll = rememberScrollState()
            Column(Modifier
                .background(tokens.colors.backgroundSecondary, shape)
                .border(1.dp, tokens.colors.borderLight, shape)
                .then(if (context.locked && active != null) Modifier.verticalScroll(scroll)
                    .semantics { liveRegion = LiveRegionMode.Polite } else Modifier)
                .padding(8.dp)) {
                if (custom != null) custom(context)
                else {
                    ChartLabel(context.name, true)
                    context.items.forEach { item ->
                        val extra = item.percentage?.let { " · ${format(it)}%" }.orEmpty()
                        val conversion = item.conversion?.let { " · 转化 ${format(it)}%" }.orEmpty()
                        ChartLabel("${item.data.seriesName}  ${item.formattedValue}$extra$conversion")
                    }
                }
            }
        }
    }) { children, constraints ->
        val margin = 8.dp.roundToPx()
        val viewport = IntSize(constraints.maxWidth, constraints.maxHeight)
        val width = minOf(260.dp.roundToPx(), (viewport.width - margin * 2).coerceAtLeast(1))
        val height = (viewport.height - margin * 2).coerceAtLeast(1)
        val tip = children.singleOrNull()?.measure(Constraints(minWidth = width, maxWidth = width, maxHeight = height))
        layout(viewport.width, viewport.height) {
            if (tip != null) {
                val position = chartTooltipOffset(shown.anchor, viewport, IntSize(tip.width, tip.height), margin, 16.dp.roundToPx())
                tip.place(position.x, position.y)
            }
        }
    }
}
