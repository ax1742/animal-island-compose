package io.github.animalisland.compose.gallery.demos.rate

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.uikit.rate.Rate

@Composable
fun RateDemo() = DemoPage("Rate") {
    var count by rememberSaveable { mutableIntStateOf(5) }
    var size by rememberSaveable { mutableStateOf(IslandSize.Middle) }
    var current by rememberSaveable { mutableIntStateOf(1) }
    var readOnly by rememberSaveable { mutableStateOf(false) }
    var allowClear by rememberSaveable { mutableStateOf(true) }
    ChoiceRow("Stars 星星数量", listOf(3, 5, 7), count) { count = it }
    ChoiceRow("Size 尺寸", IslandSize.entries, size) { size = it }
    GalleryChip("Readonly 只读", readOnly) { readOnly = !readOnly }
    GalleryChip("Clear on repeat 再次点击清除", allowClear) { allowClear = !allowClear }
    GalleryText("Controlled value 受控值 $current")
    Rate(value = current.toDouble(), count = count, size = size, readOnly = readOnly, allowClear = allowClear, onChange = { current = it })
    GalleryText("Uncontrolled 非受控")
    Rate(defaultValue = 2, count = count, size = size, readOnly = readOnly, allowClear = allowClear)
}
