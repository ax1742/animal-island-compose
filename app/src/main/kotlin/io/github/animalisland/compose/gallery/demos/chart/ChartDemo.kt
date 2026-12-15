package io.github.animalisland.compose.gallery.demos.chart

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.tokens.IslandChartStyle
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.chart.*

private fun polygon(x: Double, y: Double, w: Double, h: Double) =
    listOf(x to y, x + w to y, x + w to y + h, x to y + h)

@Composable
fun ChartDemo() = DemoPage("Chart") {
    var type by rememberSaveable { mutableStateOf(ChartType.Line) }
    var state by rememberSaveable { mutableStateOf("Data") }
    var stacked by rememberSaveable { mutableStateOf(false) }
    var smooth by rememberSaveable { mutableStateOf(true) }
    var labels by rememberSaveable { mutableStateOf(true) }
    var trigger by rememberSaveable { mutableStateOf(ChartTooltipTrigger.Axis) }
    var crowded by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf("") }
    val examples = listOf(ChartType.Line, ChartType.Word)
    ChoiceRow("Type 类型", examples + ChartType.entries.filterNot(examples::contains), type) { type = it }
    val names = listOf("North 北区", "South 南区", "East 东区", "West 西区")
    val rows = when (type) {
        ChartType.Candle -> listOf(ChartSeries("Candle K 线", listOf(ChartCandle(11.0, 14.0, 7.0, 17.0), ChartCandle(14.0, 9.0, 4.0, 16.0))))
        ChartType.Scatter, ChartType.Bubble, ChartType.Time -> List(2) { group ->
            ChartSeries("Group ${group + 1} 分组", List(7) { i -> ChartPoint(name = "Point ${i + 1} 数据点",
                x = if (type == ChartType.Time) 1_800_000_000_000.0 + i * 90_000.0 else i.toDouble(),
                y = ((i * (group + 3) + 7) % 14).toDouble(), size = (i + group + 1).toDouble()) })
        }
        else -> listOf(
            ChartSeries("Island 岛屿", listOf(65.0, 40.0, 26.0, 19.0).mapIndexed { i, value -> ChartPoint(value, names[i]) }),
            ChartSeries("Harbor 港口", listOf(28.0, -18.0, 61.0, 43.0).mapIndexed { i, value -> ChartPoint(value, names[i]) }, type = ChartType.Line),
        )
    }
    val regions = listOf(
        ChartMapRegion("North 北区", listOf(polygon(1.0, 3.0, 2.8, 1.8), polygon(2.0, 3.5, 0.6, 0.5))),
        ChartMapRegion("South 南区", listOf(polygon(1.2, 0.0, 2.7, 1.8))),
        ChartMapRegion("East 东区", listOf(polygon(4.1, 1.1, 1.8, 2.1))),
        ChartMapRegion("West 西区", listOf(polygon(-0.7, 1.4, 1.3, 1.6))),
    )
    val samples = if (type == ChartType.Column && crowded) {
        rows + List(9) { index ->
            ChartSeries("Island survey ${index + 1} · 海岛调查", names.mapIndexed { i, name ->
                ChartPoint(12.0 + 4 * index + 6 * i, name)
            })
        }
    } else rows
    Chart(if (state == "Empty") emptyList() else samples, type = type, categories = names, regions = regions,
        tooltipOptions = ChartTooltipOptions(trigger = trigger),
        emptyText = { GalleryText("No data 暂无数据") }, stacked = stacked, smooth = smooth, showLabels = labels, loading = state == "Loading",
        title = {
            val tokens = islandTokens
            BasicText("Island statistics 海岛统计", style = tokens.typography.style(
                size = IslandChartStyle.title, weight = FontWeight.ExtraBold).copy(color = tokens.colors.text))
        }, onDataClick = { selected = "${it.name} · ${it.value}" })
    if (selected.isNotBlank()) GalleryText(selected)
    ChoiceRow("State 状态", listOf("Data", "Empty", "Loading"), state) { state = it }
    GalleryChip("Stack 堆叠", stacked) { stacked = !stacked }
    GalleryChip("Smooth 平滑曲线", smooth) { smooth = !smooth }
    GalleryChip("Labels 数据标签", labels) { labels = !labels }
    ChoiceRow("Tooltip trigger 提示范围", ChartTooltipTrigger.entries, trigger) { trigger = it }
    if (type == ChartType.Column) GalleryChip("Many series 多组数据", crowded) { crowded = !crowded }
}
