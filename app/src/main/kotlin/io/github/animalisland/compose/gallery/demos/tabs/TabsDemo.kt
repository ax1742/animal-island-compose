package io.github.animalisland.compose.gallery.demos.tabs

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.gallery.galleryChoiceLabel
import io.github.animalisland.compose.uikit.tabs.TabItem
import io.github.animalisland.compose.uikit.tabs.Tabs

@Composable
fun TabsDemo() = DemoPage("Tabs") {
    var selected by rememberSaveable { mutableStateOf("island") }
    var controlled by rememberSaveable { mutableStateOf(true) }
    var shadow by rememberSaveable { mutableStateOf(true) }
    var long by rememberSaveable { mutableStateOf(false) }
    GalleryChip("Controlled 受控", controlled) { controlled = !controlled }
    GalleryChip("Active shadow 选中阴影", shadow) { shadow = !shadow }
    GalleryChip("Overflow 溢出示例", long) { long = !long }
    val keys = if (long) listOf("island", "waves", "garden", "great mountain", "shore") else listOf("island", "waves", "garden")
    if (controlled) ChoiceRow("Active key 当前键", keys, selected) { selected = it }
    Tabs(keys.map { key -> TabItem(key, galleryChoiceLabel(key).replaceFirstChar(Char::uppercase)) { GalleryText("Panel $key · 面板 $key") } },
        defaultActiveKey = "island", activeKey = selected.takeIf { controlled }, shadow = shadow,
        accessibilityLabel = "Island places 岛屿地点", onChange = { selected = it })
    GalleryText("Last selection 最后一次选择 ${galleryChoiceLabel(selected)}")
}
