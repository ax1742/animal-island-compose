package io.github.animalisland.compose.uikit.input

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.motion.islandHardShadow
import io.github.animalisland.compose.tokens.InputStatus
import io.github.animalisland.compose.tokens.IslandInputStyles
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.IslandStyles
import io.github.animalisland.compose.tokens.islandTokens

@Composable
fun Input(
    modifier: Modifier = Modifier,
    value: String? = null,
    defaultValue: String = "",
    onChange: (String) -> Unit = {},
    size: IslandSize = IslandSize.Middle,
    prefix: (@Composable () -> Unit)? = null,
    suffix: (@Composable () -> Unit)? = null,
    placeholder: String? = null,
    allowClear: Boolean = false,
    status: InputStatus = InputStatus.Normal,
    shadow: Boolean = false,
    disabled: Boolean = false,
    readOnly: Boolean = false,
    onClear: () -> Unit = {},
    clearLabel: String = "清除",
    errorDescription: String = "Invalid input",
    label: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    var inner by rememberSaveable { mutableStateOf(defaultValue) }
    val current = value ?: inner
    val update = { next: String ->
        if (value == null) inner = next
        onChange(next)
    }
    val tokens = islandTokens
    val dimensions = IslandStyles.input(size, tokens)
    val style = IslandInputStyles
    val rounded = RoundedCornerShape(dimensions.cornerRadius)
    val source = remember { MutableInteractionSource() }
    val focus by source.collectIsFocusedAsState()
    val hover by source.collectIsHoveredAsState()
    val ink by animateColorAsState(if (disabled) style.hint else style.text, islandAnimationSpec(IslandTransition.Press), label = "Input text")
    val fill by animateColorAsState(if (disabled) style.disabledFill else style.fill, islandAnimationSpec(IslandTransition.Press), label = "Input fill")
    val underline = when {
        disabled -> Color.Transparent
        status == InputStatus.Error -> tokens.colors.error.active
        status == InputStatus.Warning -> tokens.colors.warning.active
        !shadow -> Color.Transparent
        hover -> style.shadeHover
        else -> style.shade
    }
    val shadowColor by animateColorAsState(underline, islandAnimationSpec(IslandTransition.Press), label = "Input shadow")
    val ring by animateColorAsState(
        if (focus && !disabled && status == InputStatus.Normal) tokens.colors.primary.normal else Color.Transparent,
        islandAnimationSpec(IslandTransition.Focus), label = "Input focus indicator",
    )
    val textStyle = tokens.typography.style(dimensions.fontSize, FontWeight.Medium)
        .copy(letterSpacing = dimensions.fontSize * 0.01f, color = ink)
    BasicTextField(
        value = current, onValueChange = update,
        modifier = modifier.fillMaxWidth().semantics {
            if (label != null) contentDescription = label
            if (status == InputStatus.Error) error(errorDescription)
        },
        enabled = !disabled, readOnly = readOnly, singleLine = true, textStyle = textStyle,
        interactionSource = source, keyboardOptions = keyboardOptions, keyboardActions = keyboardActions,
        visualTransformation = visualTransformation, cursorBrush = SolidColor(tokens.colors.primary.normal),
        decorationBox = { field ->
            Row(
                Modifier.heightIn(min = dimensions.height).fillMaxWidth()
                    .graphicsLayer { alpha = if (disabled) 0.6f else 1f }
                    .hoverable(source, enabled = !disabled)
                    .islandHardShadow(rounded, shadowColor, style.shadowDepth(size))
                    .background(fill, rounded).border(1.dp, ring, rounded).padding(horizontal = dimensions.horizontalPadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (prefix != null) {
                    prefix()
                    Spacer(Modifier.width(style.accessoryGap))
                }
                Box(Modifier.weight(1f)) {
                    if (current.isEmpty() && placeholder != null) {
                        BasicText(placeholder, style = textStyle.copy(color = style.hint, fontWeight = FontWeight.Normal), maxLines = 1)
                    }
                    field()
                }
                if (allowClear && !disabled && !readOnly && current.isNotEmpty()) {
                    Spacer(Modifier.width(style.clearGap))
                    InputClear(clearLabel) {
                        onClear()
                        update("")
                    }
                }
                if (suffix != null) {
                    Spacer(Modifier.width(style.accessoryGap))
                    suffix()
                }
            }
        },
    )
}

@Composable
private fun InputClear(label: String, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val hover by source.collectIsHoveredAsState()
    val focus by source.collectIsFocusedAsState()
    val colors = IslandInputStyles
    val foreground by animateColorAsState(if (hover || focus) colors.actionHighlight else colors.hint,
        islandAnimationSpec(IslandTransition.PassThroughHover), label = "Clear ink")
    Box(Modifier.sizeIn(minWidth = 24.dp, minHeight = 24.dp)
        .background(if (hover) colors.actionHighlight.copy(alpha = 0.1f) else Color.Transparent, CircleShape)
        .border(1.dp, if (focus) colors.actionHighlight else Color.Transparent, CircleShape)
        .semantics { contentDescription = label }
        .clickable(interactionSource = source, indication = null, onClick = onClick, role = Role.Button),
        contentAlignment = Alignment.Center) {
        BasicText("×", style = islandTokens.typography.style(13.sp, FontWeight.Bold).copy(color = foreground))
    }
}

@Preview(showBackground = true)
@Composable
fun InputPreview() {
    Input(defaultValue = "Island", allowClear = true, shadow = true)
}
