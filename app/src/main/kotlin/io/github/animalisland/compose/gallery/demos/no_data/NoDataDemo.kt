package io.github.animalisland.compose.gallery.demos.no_data

import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.uikit.button.Button
import io.github.animalisland.compose.uikit.button.ButtonText
import io.github.animalisland.compose.uikit.no_data.NoData
import io.github.animalisland.compose.uikit.no_data.NoDataVariant

@Composable
fun NoDataDemo() = DemoPage("NoData") {
    var size by rememberSaveable { mutableStateOf(IslandSize.Middle) }
    var variant by rememberSaveable { mutableStateOf(NoDataVariant.Default) }
    var border by rememberSaveable { mutableStateOf(false) }
    var icon by rememberSaveable { mutableStateOf(true) }
    var narrow by rememberSaveable { mutableStateOf(false) }
    var retries by rememberSaveable { mutableIntStateOf(0) }
    ChoiceRow("Size 尺寸", IslandSize.entries, size) { size = it }
    ChoiceRow("Variant 样式", NoDataVariant.entries, variant) { variant = it }
    GalleryChip("Border 边框", border) { border = !border }
    GalleryChip("Artwork 插图", icon) { icon = !icon }
    GalleryChip("Narrow container 窄容器", narrow) { narrow = !narrow }
    NoData(if (narrow) Modifier.widthIn(max = 195.dp) else Modifier, variant = variant, size = size,
        description = "No matching islands for this filter. Try a different search term. 当前筛选没有匹配的岛屿。请试试其他搜索词。", bordered = border, showIcon = icon,
        extra = { Button(onClick = { retries++ }) { ButtonText("Try again 重试") } })
    GalleryText("Retries 重试次数 $retries")
}
