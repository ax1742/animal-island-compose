package io.github.animalisland.compose.gallery.demos.checkbox

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.uikit.checkbox.Checkbox
import io.github.animalisland.compose.uikit.internal.ChoiceDirection
import io.github.animalisland.compose.uikit.internal.ChoiceOption

@Composable
fun CheckboxDemo() = DemoPage("Checkbox") {
    var selected by rememberSaveable { mutableStateOf(arrayListOf("Tea")) }
    var direction by rememberSaveable { mutableStateOf(ChoiceDirection.Horizontal) }
    var size by rememberSaveable { mutableStateOf(IslandSize.Middle) }
    var disabled by rememberSaveable { mutableStateOf(false) }
    val entries = listOf(ChoiceOption("Tea", "Tea 茶"), ChoiceOption("Coffee", "Coffee 咖啡"), ChoiceOption("Water", "Water 水", true))
    ChoiceRow("Direction 方向", ChoiceDirection.entries, direction) { direction = it }
    ChoiceRow("Size 尺寸", IslandSize.entries, size) { size = it }
    GalleryChip("Disabled 禁用", disabled) { disabled = !disabled }
    GalleryText("Controlled 受控")
    Checkbox(entries, value = selected, direction = direction, size = size, disabled = disabled,
        onChange = { selected = ArrayList(it) })
    GalleryText("Selected 已选 ${selected.joinToString()}")
    GalleryText("Uncontrolled 非受控")
    Checkbox(entries, defaultValue = listOf("Coffee"), direction = direction, disabled = disabled, size = size)
}
