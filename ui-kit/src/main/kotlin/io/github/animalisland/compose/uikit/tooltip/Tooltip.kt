package io.github.animalisland.compose.uikit.tooltip

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAction
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.IslandIconSize
import io.github.animalisland.compose.tokens.animation.IslandBehaviorTiming
import io.github.animalisland.compose.tokens.islandTokens
import kotlinx.coroutines.delay

internal val IslandBubbleShape = GenericShape { size, _ ->
    val source = PathParser().parsePathString("M0.501,0.005 L0.501,0.005 L0.523,0.005 L0.549,0.006 C0.704,0.01,0.796,0.017,0.825,0.027 L0.827,0.028 C0.872,0.045,0.939,0.044,0.978,0.17 C1,0.254,1,0.365,0.99,0.505 L0.988,0.513 C0.979,0.558,0.971,0.598,0.965,0.633 C0.956,0.689,0.979,0.77,0.964,0.865 C0.953,0.928,0.921,0.966,0.869,0.979 C0.821,0.986,0.773,0.992,0.726,0.995 L0.712,0.996 L0.694,0.997 C0.648,1,0.586,1,0.507,1 L0.501,1 L0.464,1 C0.385,1,0.325,0.998,0.283,0.995 C0.234,0.992,0.184,0.987,0.133,0.979 C0.081,0.966,0.05,0.928,0.039,0.865 C0.023,0.77,0.047,0.689,0.037,0.633 C0.031,0.595,0.023,0.552,0.013,0.505 C-0.006,0.365,-0.002,0.254,0.024,0.17 C0.064,0.045,0.13,0.045,0.174,0.028 L0.175,0.028 C0.204,0.017,0.303,0.009,0.474,0.005 L0.501,0.005").toPath()
    source.transform(Matrix().apply { scale(size.width, size.height) })
    addPath(source)
    close()
}

internal enum class TooltipSide(val x: Int, val y: Int) {
    Top(0, 1), Bottom(0, -1), Left(1, 0), Right(-1, 0),
}

enum class TooltipPlacement(internal val side: TooltipSide, internal val alignment: Int = 0) {
    Top(TooltipSide.Top), TopStart(TooltipSide.Top, -1), TopEnd(TooltipSide.Top, 1),
    Bottom(TooltipSide.Bottom), BottomStart(TooltipSide.Bottom, -1), BottomEnd(TooltipSide.Bottom, 1),
    Left(TooltipSide.Left), LeftStart(TooltipSide.Left, -1), LeftEnd(TooltipSide.Left, 1),
    Right(TooltipSide.Right), RightStart(TooltipSide.Right, -1), RightEnd(TooltipSide.Right, 1),
}

enum class TooltipTrigger { Hover, Focus, Click }
enum class TooltipVariant { Default, Island }

private class TooltipPosition(private val placement: TooltipPlacement, private val gap: Int) :
    PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val width = popupContentSize.width
        val height = popupContentSize.height
        fun align(start: Int, end: Int, size: Int) = when (placement.alignment) {
            -1 -> start
            1 -> end - size
            else -> start + (end - start - size) / 2
        }
        val x = when (placement.side) {
            TooltipSide.Left -> anchorBounds.left - width - gap
            TooltipSide.Right -> anchorBounds.right + gap
            else -> align(anchorBounds.left, anchorBounds.right, width)
        }
        val y = when (placement.side) {
            TooltipSide.Top -> anchorBounds.top - height - gap
            TooltipSide.Bottom -> anchorBounds.bottom + gap
            else -> align(anchorBounds.top, anchorBounds.bottom, height)
        }
        return IntOffset(x.coerceIn(0, (windowSize.width - width).coerceAtLeast(0)),
            y.coerceIn(0, (windowSize.height - height).coerceAtLeast(0)))
    }
}

/** Apply the anchor modifier before the anchor's focus or click modifier. Merge the supplied click into its handler. */
@Composable
fun Tooltip(
    title: String,
    modifier: Modifier = Modifier,
    placement: TooltipPlacement = TooltipPlacement.Top,
    trigger: TooltipTrigger = TooltipTrigger.Hover,
    variant: TooltipVariant = TooltipVariant.Default,
    bordered: Boolean = true,
    anchor: @Composable (Modifier, () -> Unit) -> Unit,
) {
    val tokens = islandTokens
    Tooltip(modifier, placement, trigger, variant, bordered, title, {
        BasicText(title, style = tokens.typography.style(size = tokens.typography.smallSize).copy(
            color = Color(0xFF725D42),
            fontWeight = if (variant == TooltipVariant.Island) FontWeight.SemiBold else FontWeight.Medium,
            textAlign = if (variant == TooltipVariant.Island) TextAlign.Center else TextAlign.Start,
            lineHeight = tokens.typography.smallSize * if (variant == TooltipVariant.Island) 1.55f else 1.5f,
        ))
    }, anchor)
}

@Composable
fun Tooltip(
    modifier: Modifier = Modifier,
    placement: TooltipPlacement = TooltipPlacement.Top,
    trigger: TooltipTrigger = TooltipTrigger.Hover,
    variant: TooltipVariant = TooltipVariant.Default,
    bordered: Boolean = true,
    accessibilityLabel: String = "Tooltip",
    title: @Composable () -> Unit,
    anchor: @Composable (Modifier, () -> Unit) -> Unit,
) {
    val anchorInteraction = remember { MutableInteractionSource() }
    val popupInteraction = remember { MutableInteractionSource() }
    val anchorHovered by anchorInteraction.collectIsHoveredAsState()
    val popupHovered by popupInteraction.collectIsHoveredAsState()
    var focused by remember { mutableStateOf(false) }
    var visible by remember(trigger) { mutableStateOf(false) }
    LaunchedEffect(trigger, anchorHovered, popupHovered, focused) {
        val show = when (trigger) {
            TooltipTrigger.Hover -> anchorHovered || popupHovered
            TooltipTrigger.Focus -> focused
            TooltipTrigger.Click -> return@LaunchedEffect
        }
        if (!show && visible) delay(IslandBehaviorTiming.TooltipHoverExitDelayMs.toLong())
        visible = show
    }
    val visibility = remember { MutableTransitionState(false) }
    visibility.targetState = visible
    val transition = rememberTransition(visibility, label = "Tooltip visibility")
    val motion = islandAnimationSpec<Float>(IslandTransition.Tooltip)
    val fraction by transition.animateFloat(transitionSpec = { motion }, label = "Tooltip opacity and travel") {
        if (it) 1f else 0f
    }
    val gap = with(LocalDensity.current) { 2.dp.roundToPx() }
    val position = remember(placement, gap) { TooltipPosition(placement, gap) }
    val anchorModifier = when (trigger) {
        TooltipTrigger.Hover -> Modifier.hoverable(anchorInteraction)
        TooltipTrigger.Focus -> Modifier.onFocusChanged { focused = it.hasFocus }
        TooltipTrigger.Click -> Modifier
    }
    Box(modifier) {
        anchor(anchorModifier) { if (trigger == TooltipTrigger.Click) visible = !visible }
        if (visibility.currentState || visibility.targetState || !visibility.isIdle) {
            Popup(position, onDismissRequest = { visible = false }, properties = PopupProperties(
                focusable = false, dismissOnBackPress = false,
                dismissOnClickOutside = false, clippingEnabled = false,
            )) {
                val island = variant == TooltipVariant.Island
                val shape = if (island) IslandBubbleShape else RoundedCornerShape(islandTokens.borders.radiusSmall)
                val fill = Color(0xFFF7F3DF)
                val stroke = Color(0xFFC4B89E)
                val side = placement.side
                Box(Modifier
                    .graphicsLayer {
                        alpha = fraction
                        val travel = 4.dp.toPx() * (1f - fraction)
                        translationX = travel * side.x
                        translationY = travel * side.y
                    }
                    .then(if (visible) Modifier.semantics { paneTitle = accessibilityLabel } else Modifier)
                    .then(if (trigger == TooltipTrigger.Hover) Modifier.hoverable(popupInteraction) else Modifier)
                    .padding(8.dp)
                    .drawBehind {
                        val dot = island && !bordered
                        val arrow = when {
                            dot -> 14.dp.toPx()
                            island -> IslandIconSize.islandTooltipArrow.toPx()
                            else -> IslandIconSize.tooltipArrow.toPx()
                        }
                        val half = arrow / 2f
                        fun align(length: Float, inset: Float) = when (placement.alignment) {
                            -1 -> (inset + half).coerceAtMost(length / 2)
                            1 -> (length - inset - half).coerceAtLeast(length / 2)
                            else -> length / 2
                        }
                        val point = Offset(
                            if (side.x == 0) align(size.width, (if (island) 20 else 16).dp.toPx())
                            else if (side.x > 0) size.width else 0f,
                            if (side.y == 0) align(size.height, (if (island) 16 else 12).dp.toPx())
                            else if (side.y > 0) size.height else 0f,
                        )
                        if (dot) drawCircle(fill, half, point)
                        else rotate(45f, point) {
                            val topLeft = point - Offset(half, half)
                            if (bordered) drawRect(stroke, topLeft, Size(arrow, arrow))
                            val line = if (bordered) 1.dp.toPx() else 0f
                            drawRect(fill, topLeft + Offset(line, line), Size(arrow - 2 * line, arrow - 2 * line))
                        }
                    }
                    .widthIn(max = if (island) 280.dp else 240.dp)
                    .shadow(if (island) 4.dp else 3.dp, shape, clip = false)
                    .background(fill, shape)
                    .then(if (bordered) Modifier.border(1.dp, stroke, shape) else Modifier)
                    .clip(shape)
                    .padding(horizontal = if (island) 20.dp else 12.dp, vertical = if (island) 12.dp else 6.dp)) {
                    title()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TooltipPreview() {
    Tooltip("Island tip", trigger = TooltipTrigger.Click) { modifier, click ->
        BasicText("Open tip", modifier.islandAction(onClick = click).padding(12.dp))
    }
}
