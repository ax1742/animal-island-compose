package io.github.animalisland.compose.gallery.demos.radio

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
import io.github.animalisland.compose.uikit.internal.ChoiceDirection
import io.github.animalisland.compose.uikit.internal.ChoiceOption
import io.github.animalisland.compose.uikit.radio.Radio

@Composable
fun RadioDemo() = DemoPage("Radio") {
    var picked by rememberSaveable { mutableStateOf("Tea") }
    var direction by rememberSaveable { mutableStateOf(ChoiceDirection.Horizontal) }
    var size by rememberSaveable { mutableStateOf(IslandSize.Middle) }
    var disabled by rememberSaveable { mutableStateOf(false) }
    val entries = listOf(ChoiceOption("Tea", "Tea 茶"), ChoiceOption("Juice", "Juice 果汁", true), ChoiceOption("Coffee", "Coffee 咖啡"))
    ChoiceRow("Direction 方向", ChoiceDirection.entries, direction) { direction = it }
    ChoiceRow("Size 尺寸", IslandSize.entries, size) { size = it }
    GalleryChip("Disabled 禁用", disabled) { disabled = !disabled }
    GalleryText("Controlled 受控值 $picked")
    Radio(entries, value = picked, direction = direction, size = size, disabled = disabled, onChange = { picked = it })
    GalleryText("Uncontrolled 非受控")
    Radio(entries, defaultValue = "Coffee", direction = direction, disabled = disabled, size = size)
}
