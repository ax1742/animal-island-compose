package io.github.animalisland.compose.uikit.radio

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.uikit.internal.ChoiceDirection
import io.github.animalisland.compose.uikit.internal.ChoiceGroup
import io.github.animalisland.compose.uikit.internal.ChoiceItem
import io.github.animalisland.compose.uikit.internal.ChoiceOption

@Composable
fun <T : Any> Radio(
    options: List<ChoiceOption<T>>,
    modifier: Modifier = Modifier,
    value: T? = null,
    defaultValue: T? = null,
    size: IslandSize = IslandSize.Middle,
    disabled: Boolean = false,
    direction: ChoiceDirection = ChoiceDirection.Horizontal,
    onChange: (T) -> Unit = {},
) {
    var inner by remember { mutableStateOf(defaultValue) }
    var focusKey by remember { mutableStateOf<T?>(null) }
    val selected = value ?: inner
    val available = if (disabled) emptyList() else options.filterNot { it.disabled }
    val requesters = remember(options.map { it.value }) { options.associate { it.value to FocusRequester() } }
    val commit = { next: T ->
        if (value == null) inner = next
        onChange(next)
    }
    ChoiceGroup(
        modifier.selectableGroup().onPreviewKeyEvent { event ->
            if (event.type != KeyEventType.KeyDown || available.isEmpty()) return@onPreviewKeyEvent false
            val current = available.indexOfFirst { it.value == (focusKey ?: selected) }
            val next = when (event.key) {
                Key.DirectionRight, Key.DirectionDown -> (current + 1).mod(available.size)
                Key.DirectionLeft, Key.DirectionUp -> (current.coerceAtLeast(0) - 1).mod(available.size)
                Key.MoveHome -> 0
                Key.MoveEnd -> available.lastIndex
                else -> return@onPreviewKeyEvent false
            }
            val key = available[next].value
            commit(key)
            requesters.getValue(key).requestFocus()
            true
        }, direction,
    ) {
        options.forEach { item ->
            key(item.value) {
                val active = selected == item.value
                val blocked = disabled || item.disabled
                val interaction = remember { MutableInteractionSource() }
                val focused by interaction.collectIsFocusedAsState()
                ChoiceItem(
                    Modifier.focusRequester(requesters.getValue(item.value))
                        .onFocusChanged { if (it.isFocused) focusKey = item.value }
                        .selectable(selected = active, enabled = !blocked, role = Role.RadioButton,
                            interactionSource = interaction, indication = null, onClick = { if (!active) commit(item.value) }),
                    size, active, blocked, focused, item.label, item.labelContent,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RadioPreview() {
    Radio(listOf(ChoiceOption("Tea", "Tea"), ChoiceOption("Coffee", "Coffee")), defaultValue = "Tea")
}
