package io.github.animalisland.compose.uikit.scrollbar

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.islandTokens
import kotlin.math.roundToInt

enum class ScrollbarDirection { Vertical, Horizontal, Both }

@Composable
fun Scrollbar(
    modifier: Modifier = Modifier,
    height: Dp? = null,
    maxHeight: Dp? = null,
    width: Dp? = null,
    maxWidth: Dp? = null,
    direction: ScrollbarDirection = ScrollbarDirection.Vertical,
    thumbColor: Color? = null,
    thumbSize: Dp = 8.dp,
    showTrack: Boolean = false,
    verticalState: ScrollState = rememberScrollState(),
    horizontalState: ScrollState = rememberScrollState(),
    content: @Composable () -> Unit,
) {
    val config = LocalConfiguration.current
    val vertical = direction != ScrollbarDirection.Horizontal
    val horizontal = direction != ScrollbarDirection.Vertical
    val size = if (thumbSize.value.isFinite()) thumbSize.coerceAtLeast(0.dp) else 8.dp
    val keyDelta = with(LocalDensity.current) { 48.dp.toPx() }
    val constrained = modifier.sizeIn(
        maxWidth = maxWidth ?: if (horizontal) config.screenWidthDp.dp else Dp.Unspecified,
        maxHeight = maxHeight ?: if (vertical) config.screenHeightDp.dp else Dp.Unspecified,
    )
    val dimensioned = constrained
        .then(if (width != null) Modifier.width(width) else Modifier)
        .then(if (height != null) Modifier.height(height) else Modifier)
    Box(dimensioned.clipToBounds().onKeyEvent {
        if (it.type != KeyEventType.KeyDown) return@onKeyEvent false
        when (it.key) {
            Key.DirectionUp -> vertical && verticalState.dispatchRawDelta(-keyDelta) != 0f
            Key.DirectionDown -> vertical && verticalState.dispatchRawDelta(keyDelta) != 0f
            Key.DirectionLeft -> horizontal && horizontalState.dispatchRawDelta(-keyDelta) != 0f
            Key.DirectionRight -> horizontal && horizontalState.dispatchRawDelta(keyDelta) != 0f
            else -> false
        }
    }.focusable()) {
        Box(
            Modifier.then(if (vertical) Modifier.verticalScroll(verticalState) else Modifier)
                .then(if (horizontal) Modifier.horizontalScroll(horizontalState) else Modifier),
        ) { content() }
        if (size > 0.dp) {
            if (vertical) ScrollTrack(Modifier.align(Alignment.TopEnd), verticalState, true, size, thumbColor, showTrack)
            if (horizontal) ScrollTrack(Modifier.align(Alignment.BottomStart), horizontalState, false, size, thumbColor, showTrack)
        }
    }
}

@Composable
private fun ScrollTrack(
    modifier: Modifier,
    state: ScrollState,
    vertical: Boolean,
    thickness: Dp,
    color: Color?,
    showTrack: Boolean,
) {
    val range = state.maxValue
    val viewport = state.viewportSize
    if (range <= 0 || range == Int.MAX_VALUE || viewport <= 0) return
    val minLength = with(LocalDensity.current) { thickness.roundToPx() }.coerceIn(1, viewport)
    val thumbLength = (viewport * (viewport.toDouble() / (viewport.toDouble() + range))).roundToInt().coerceIn(minLength, viewport)
    val travel = viewport - thumbLength
    val interaction = remember { MutableInteractionSource() }
    val hovering by interaction.collectIsHoveredAsState()
    val tokens = islandTokens
    val thumb by animateColorAsState(
        if (hovering) tokens.colors.text else color ?: tokens.colors.textSecondary,
        islandAnimationSpec(IslandTransition.Scrollbar), label = "Scroll thumb",
    )
    val draggable = rememberDraggableState { delta ->
        if (travel > 0) state.dispatchRawDelta(delta * range / travel)
    }
    val orientation = if (vertical) Orientation.Vertical else Orientation.Horizontal
    val length = with(LocalDensity.current) { viewport.toDp() }
    val thumbDp = with(LocalDensity.current) { thumbLength.toDp() }
    val trackSize = if (vertical) Modifier.size(thickness, length) else Modifier.size(length, thickness)
    val thumbSize = if (vertical) Modifier.size(thickness, thumbDp) else Modifier.size(thumbDp, thickness)
    Box(
        modifier.then(trackSize).background(
            if (showTrack) tokens.colors.backgroundSecondary else Color.Transparent, CircleShape,
        ),
    ) {
        Box(Modifier.offset {
            val position = ((state.value.toDouble() / range) * travel).roundToInt()
            if (vertical) IntOffset(0, position) else IntOffset(position, 0)
        }.then(thumbSize).hoverable(interaction).draggable(draggable, orientation).background(thumb, CircleShape))
    }
}

@Preview(showBackground = true)
@Composable
fun ScrollbarPreview() {
    Scrollbar(height = 120.dp, width = 200.dp, showTrack = true) {
        Column { repeat(12) { BasicText("Row ${it + 1}") } }
    }
}
