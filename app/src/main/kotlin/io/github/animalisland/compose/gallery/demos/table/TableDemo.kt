package io.github.animalisland.compose.gallery.demos.table

import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.uikit.table.Table
import io.github.animalisland.compose.uikit.table.TableAlignment
import io.github.animalisland.compose.uikit.table.TableColumn
import io.github.animalisland.compose.uikit.table.TablePagination
import io.github.animalisland.compose.uikit.table.TableScroll

@Composable
fun TableDemo() = DemoPage("Table") {
    var empty by rememberSaveable { mutableStateOf(false) }
    var loading by rememberSaveable { mutableStateOf(false) }
    var paged by rememberSaveable { mutableStateOf(true) }
    var striped by rememberSaveable { mutableStateOf(true) }
    var header by rememberSaveable { mutableStateOf(true) }
    var selected by rememberSaveable { mutableStateOf("") }
    GalleryChip("Empty 空数据", empty) { empty = !empty }
    GalleryChip("Loading 加载中", loading) { loading = !loading }
    GalleryChip("Pagination 分页", paged) { paged = !paged }
    GalleryChip("Striped 交替底色", striped) { striped = !striped }
    GalleryChip("Header 表头", header) { header = !header }
    val columns = listOf(TableColumn("Island 岛屿", { row: Int -> "Island $row 岛屿 $row" }, width = 155.dp),
        TableColumn("Count 数量", { row: Int -> row * 17 }, width = 100.dp, align = TableAlignment.Right),
        TableColumn("Status 状态", width = 135.dp, render = { _, row: Int, _ -> GalleryText(if (row % 2 == 0) "Available 可用" else "Reserved 已预留") }))
    Table(columns, if (empty) emptyList() else (1..26).toList(), rowKey = { it },
        loading = loading, emptyText = { GalleryText("No data 暂无数据") }, striped = striped, showHeader = header, scroll = TableScroll(390.dp, 210.dp),
        onRow = { row, _ -> Modifier.clickable { selected = "Island $row 岛屿 $row" } },
        pagination = if (paged) TablePagination(defaultPageSize = 5, showSizeChanger = true, showTotal = true,
            pageSizeOptions = listOf(5, 10, 20)) else null)
    if (selected.isNotEmpty()) GalleryText(selected)
}
