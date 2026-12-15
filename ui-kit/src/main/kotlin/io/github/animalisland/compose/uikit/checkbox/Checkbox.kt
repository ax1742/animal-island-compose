package io.github.animalisland.compose.uikit.checkbox

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.uikit.internal.ChoiceDirection
import io.github.animalisland.compose.uikit.internal.ChoiceGroup
import io.github.animalisland.compose.uikit.internal.ChoiceItem
import io.github.animalisland.compose.uikit.internal.ChoiceOption

@Composable
fun <T : Any> Checkbox(
    options: List<ChoiceOption<T>>,
    modifier: Modifier = Modifier,
    value: List<T>? = null,
    defaultValue: List<T> = emptyList(),
    size: IslandSize = IslandSize.Middle,
    disabled: Boolean = false,
    direction: ChoiceDirection = ChoiceDirection.Horizontal,
    onChange: (List<T>) -> Unit = {},
) {
    var internalValue by remember { mutableStateOf(defaultValue) }
    val selected = value ?: internalValue
    ChoiceGroup(modifier, direction) {
        options.forEach { option ->
            key(option.value) {
                val checked = option.value in selected
                val blocked = disabled || option.disabled
                val source = remember { MutableInteractionSource() }
                val focus by source.collectIsFocusedAsState()
                ChoiceItem(
                    Modifier.toggleable(value = checked, enabled = !blocked, role = Role.Checkbox,
                        interactionSource = source, indication = null, onValueChange = { add ->
                            val next = if (add) selected + option.value else selected.filterNot { it == option.value }
                            if (value == null) internalValue = next
                            onChange(next)
                        }),
                    size, checked, blocked, focus, option.label, option.labelContent,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CheckboxPreview() {
    Checkbox(listOf(ChoiceOption("tea", "Tea"), ChoiceOption("coffee", "Coffee")), defaultValue = listOf("tea"))
}
