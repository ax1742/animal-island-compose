package io.github.animalisland.compose.gallery.demos.select

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.uikit.select.Select
import io.github.animalisland.compose.uikit.select.SelectOption
import io.github.animalisland.compose.uikit.select.SelectVariant

@Composable
fun SelectDemo() = DemoPage("Select") {
    var value by rememberSaveable { mutableStateOf("") }
    var variant by rememberSaveable { mutableStateOf(SelectVariant.Default) }
    var search by rememberSaveable { mutableStateOf(false) }
    var disabled by rememberSaveable { mutableStateOf(false) }
    var side by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val options = (1..16).map { SelectOption("island-$it", "Island $it 岛屿 $it") }
    ChoiceRow("Variant 样式", SelectVariant.entries, variant) { variant = it }
    GalleryChip("Search 搜索", search) { search = !search }
    GalleryChip("Disabled 禁用", disabled) { disabled = !disabled }
    GalleryChip("Right edge 贴右边缘", side) { side = !side }
    Box(Modifier.fillMaxWidth(), contentAlignment = if (side) Alignment.CenterEnd else Alignment.CenterStart) {
        Select(options, value = value, placeholder = "Select 请选择", clearLabel = "Clear 清除", variant = variant, showSearch = search, allowClear = true, disabled = disabled,
            onSearch = { query = it }, onChange = { value = it }, accessibilityLabel = "Choose an island 选择岛屿")
    }
    GalleryText("Value 当前值 $value")
    if (search) GalleryText("Query 搜索词 $query")
}
