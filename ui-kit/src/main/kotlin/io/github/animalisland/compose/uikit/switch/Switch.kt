package io.github.animalisland.compose.uikit.switch

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import io.github.animalisland.compose.motion.IslandCycles
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.motion.rememberIslandCyclePhase
import io.github.animalisland.compose.tokens.IslandAndroidLayout
import io.github.animalisland.compose.tokens.IslandSwitchStyles
import io.github.animalisland.compose.tokens.SwitchSize
import io.github.animalisland.compose.tokens.islandTokens

private val LocalSwitchTextStyle = staticCompositionLocalOf { TextStyle.Default }

@Composable
fun Switch(
    modifier: Modifier = Modifier,
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    switchSize: SwitchSize = SwitchSize.Default,
    disabled: Boolean = false,
    loading: Boolean = false,
    checkedChildren: (@Composable () -> Unit)? = null,
    unCheckedChildren: (@Composable () -> Unit)? = null,
    accessibilityLabel: String? = null,
    loadingDescription: String = "Loading",
    onChange: (Boolean) -> Unit = {},
) {
    var inner by rememberSaveable { mutableStateOf(defaultChecked) }
    val on = checked ?: inner
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val focused by interaction.collectIsFocusedAsState()
    val styles = IslandSwitchStyles
    val dim = styles.size(switchSize)
    val hover = hovered && !disabled && !loading
    val track by animateColorAsState(
        if (!on) styles.off else if (hover) styles.onHover else styles.on,
        islandAnimationSpec(IslandTransition.Toggle), label = "Switch track",
    )
    val edge by animateColorAsState(
        if (on) (if (hover) styles.onHoverBorder else styles.onBorder) else (if (hover) styles.offHoverBorder else styles.offBorder),
        islandAnimationSpec(IslandTransition.Toggle), label = "Switch stroke",
    )
    val knob by animateColorAsState(if (on) styles.onBorder else styles.offBorder,
        islandAnimationSpec(IslandTransition.Toggle), label = "Switch handle border")
    val position by animateFloatAsState(if (on) 1f else 0f, islandAnimationSpec(IslandTransition.Toggle), label = "Switch slider")
    val opacity by animateFloatAsState(if (loading) 0.7f else if (disabled) 0.5f else 1f,
        islandAnimationSpec(IslandTransition.Toggle), label = "Switch opacity")
    val phase by rememberIslandCyclePhase(IslandCycles.SwitchSpin, loading, label = "Switch loading indicator")
    val semantics = if (loading && !disabled) {
        Modifier.focusable(interactionSource = interaction).semantics(mergeDescendants = true) {
            role = Role.Switch
            toggleableState = ToggleableState(on)
        }
    } else {
        Modifier.toggleable(value = on, interactionSource = interaction, indication = null, enabled = !disabled,
            role = Role.Switch, onValueChange = {
                if (!loading) {
                    if (checked == null) inner = it
                    onChange(it)
                }
            })
    }
    Box(modifier.sizeIn(minWidth = IslandAndroidLayout.minimumInteractiveTarget, minHeight = IslandAndroidLayout.minimumInteractiveTarget)
        .semantics {
            if (accessibilityLabel != null) contentDescription = accessibilityLabel
            if (loading) stateDescription = loadingDescription
        }
        .then(semantics), contentAlignment = Alignment.Center) {
        Box(Modifier.widthIn(min = dim.width).heightIn(min = dim.height).graphicsLayer { this.alpha = opacity }
            .drawWithContent {
                val stroke = styles.border.toPx()
                val curve = size.height / 2
                if (focused && !disabled) {
                    val pad = styles.focusOffset.toPx() + styles.focusStroke.toPx() / 2
                    drawRoundRect(styles.focus, Offset(-pad, -pad), Size(size.width + 2 * pad, size.height + 2 * pad),
                        CornerRadius(curve + pad), style = Stroke(styles.focusStroke.toPx()))
                }
                drawRoundRect(track, cornerRadius = CornerRadius(curve))
                if (size.minDimension > stroke) {
                    drawRoundRect(edge, Offset(stroke / 2, stroke / 2), Size(size.width - stroke, size.height - stroke),
                        CornerRadius(curve - stroke / 2), style = Stroke(stroke))
                }
                drawContent()
                val radius = dim.knob.toPx() / 2
                val start = dim.leading.toPx() + radius
                val end = size.width - dim.trailing.toPx() - radius
                val x = start + (end - start) * position
                val y = size.height / 2
                val center = Offset(if (layoutDirection == LayoutDirection.Rtl) size.width - x else x, y)
                drawCircle(styles.handle, radius, center)
                if (radius > stroke / 2) drawCircle(knob, radius - stroke / 2, center, style = Stroke(stroke))
                if (loading) {
                    val spinner = styles.spinnerSize.toPx()
                    drawArc(if (on) styles.onBorder else styles.offHoverBorder, phase * 360f + 32f, styles.spinnerSweep,
                        useCenter = false, topLeft = center - Offset(spinner / 2, spinner / 2), size = Size(spinner, spinner),
                        style = Stroke(styles.spinnerStroke.toPx()))
                }
            }, contentAlignment = Alignment.Center) {
            val textStyle = islandTokens.typography.style(dim.text, FontWeight.Bold)
                .copy(color = Color.White, lineHeight = dim.text, letterSpacing = dim.text * 0.02f)
            CompositionLocalProvider(LocalSwitchTextStyle provides textStyle) {
                Box(Modifier.padding(start = if (on) dim.near else dim.far, end = if (on) dim.far else dim.near)) {
                    if (on) checkedChildren?.invoke() else unCheckedChildren?.invoke()
                }
            }
        }
    }
}

@Composable
fun SwitchText(text: String) = BasicText(text, style = LocalSwitchTextStyle.current, maxLines = 1)

@Preview(showBackground = true)
@Composable
fun SwitchPreview() {
    Switch(defaultChecked = true, checkedChildren = { SwitchText("On") })
}
