package io.github.animalisland.compose.gallery.demos.pagination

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
import io.github.animalisland.compose.uikit.pagination.Pagination
import io.github.animalisland.compose.uikit.pagination.PaginationVariant

@Composable
fun PaginationDemo() = DemoPage("Pagination") {
    var total by rememberSaveable { mutableIntStateOf(258) }
    var page by rememberSaveable { mutableIntStateOf(1) }
    var size by rememberSaveable { mutableIntStateOf(10) }
    var controlled by rememberSaveable { mutableStateOf(false) }
    var enabled by rememberSaveable { mutableStateOf(true) }
    var variant by rememberSaveable { mutableStateOf(PaginationVariant.Orange) }
    ChoiceRow("Total 总数", listOf(0, 45, 258, 1000), total) { total = it }
    ChoiceRow("Variant 样式", PaginationVariant.entries, variant) { variant = it }
    GalleryChip("Controlled 受控", controlled) { controlled = !controlled }
    GalleryChip("Enabled 启用", enabled) { enabled = !enabled }
    Pagination(total, current = page.takeIf { controlled }, pageSize = size.takeIf { controlled },
        showSizeChanger = true, showQuickJumper = true, showTotal = true, disabled = !enabled, variant = variant,
        onChange = { next, newSize -> page = next; size = newSize })
    GalleryText("Last change · page $page · size $size · 最近变更 · 第 $page 页 · 每页 $size 条")
}
