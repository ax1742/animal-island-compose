package io.github.animalisland.compose.uikit.internal

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAction
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.motion.islandHardShadow
import io.github.animalisland.compose.tokens.InputStatus
import io.github.animalisland.compose.tokens.IslandPickerStyles
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.IslandStyles
import io.github.animalisland.compose.tokens.animation.IslandTimings
import io.github.animalisland.compose.tokens.islandTokens

@Composable
internal fun PickerSurface(
    modifier: Modifier,
    label: String,
    placeholder: String,
    open: Boolean,
    disabled: Boolean,
    size: IslandSize,
    status: InputStatus,
    allowClear: Boolean,
    onOpenChange: (Boolean) -> Unit,
    onClear: () -> Unit,
    clock: Boolean = false,
    panel: @Composable () -> Unit,
) {
    val state = remember { MutableTransitionState(false) }
    state.targetState = open && !disabled
    val trigger = remember { FocusRequester() }
    IslandReturnFocus(open && !disabled, state.currentState || state.targetState || !state.isIdle, trigger)
    val tokens = islandTokens
    val dimensions = IslandStyles.pickerTrigger(size)
    val capsule = RoundedCornerShape(dimensions.cornerRadius)
    val textStyle = tokens.typography.style(dimensions.fontSize, FontWeight.Medium)
    val palette = tokens.picker
    val opened = open && !disabled && status == InputStatus.Normal
    val color by animateColorAsState(when {
        disabled -> Color.Transparent
        status == InputStatus.Error -> tokens.colors.error.active
        status == InputStatus.Warning -> tokens.colors.warning.active
        open -> IslandPickerStyles.openedShadow
        else -> Color.Transparent
    }, islandAnimationSpec(IslandTransition.PickerPanel), label = "Picker shadow")
    val ring by animateColorAsState(if (opened) IslandPickerStyles.openedRing else Color.Transparent,
        islandAnimationSpec(IslandTransition.PickerPanel), label = "Picker open ring")
    Box(modifier.widthIn(min = 144.dp)) {
        Row(Modifier.heightIn(min = dimensions.height).alpha(if (disabled) 0.6f else 1f)
            .dropShadow(capsule, Shadow(0.dp, ring, spread = IslandPickerStyles.depth))
            .islandHardShadow(capsule, color, IslandPickerStyles.depth)
            .focusRequester(trigger)
            .onKeyEvent { event ->
                if (!disabled && !open && event.type == KeyEventType.KeyDown &&
                    (event.key == Key.DirectionDown || event.key == Key.DirectionUp)) {
                    onOpenChange(true)
                    true
                } else false
            }
            .islandAction(capsule, if (disabled) palette.disabled else palette.trigger, enabled = !disabled) {
                onOpenChange(!open)
            }
            .semantics {
                stateDescription = if (open) "Expanded" else "Collapsed"
                if (status == InputStatus.Error) error("Invalid value")
            }
            .padding(horizontal = dimensions.horizontalPadding),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BasicText(label.ifEmpty { placeholder }, Modifier.weight(1f).padding(vertical = 8.dp),
                style = textStyle.copy(color = if (disabled || label.isEmpty()) palette.hint else palette.value))
            if (allowClear && !disabled && label.isNotEmpty()) {
                BasicText("×", Modifier.islandAction(onClick = onClear)
                    .semantics { contentDescription = "清除" }.padding(4.dp), style = textStyle.copy(color = palette.hint))
            }
            Canvas(Modifier.size(14.dp)) {
                val d = this.size.minDimension / 14f
                val stroke = Stroke(width = 1.4f * d)
                if (clock) {
                    drawCircle(palette.icon, 5.5f * d, style = stroke)
                    drawLine(palette.icon, Offset(7f, 4.2f) * d, center, stroke.width, StrokeCap.Round)
                    drawLine(palette.icon, center, Offset(9f, 8.2f) * d, stroke.width, StrokeCap.Round)
                } else {
                    drawRoundRect(palette.icon, Offset(1.5f, 2.5f) * d, Size(11f * d, 10f * d),
                        androidx.compose.ui.geometry.CornerRadius(2f * d), style = stroke)
                    drawLine(palette.icon, Offset(2f, 6f) * d, Offset(12f, 6f) * d, stroke.width)
                    for (x in listOf(4f, 10f)) {
                        drawLine(palette.icon, Offset(x, 1f) * d, Offset(x, 4f) * d, stroke.width, StrokeCap.Round)
                    }
                }
            }
        }
        if (state.currentState || state.targetState || !state.isIdle) {
            val gap = with(LocalDensity.current) { 6.dp.roundToPx() }
            val y = with(LocalDensity.current) { IslandTimings.PickerOffsetDp.dp.roundToPx() }
            Popup(remember(gap) { AnchorPosition(gap) }, onDismissRequest = { onOpenChange(false) },
                properties = PopupProperties(focusable = open && !disabled)) {
                AnimatedVisibility(
                    visibleState = state,
                    enter = fadeIn(islandAnimationSpec(IslandTransition.PickerPanel)) +
                        slideInVertically(islandAnimationSpec(IslandTransition.PickerPanel)) { y },
                    exit = fadeOut(islandAnimationSpec(IslandTransition.PickerPanel)) +
                        slideOutVertically(islandAnimationSpec(IslandTransition.PickerPanel)) { y },
                ) {
                    val shape = RoundedCornerShape(20.dp)
                    Box(Modifier.dropShadow(shape, Shadow(18.dp, Color(0x1F3D3428), offset = DpOffset(0.dp, 6.dp)))
                        .background(palette.panel, shape).border(1.5.dp, palette.border, shape).padding(14.dp)) {
                        panel()
                    }
                }
            }
        }
    }
}
