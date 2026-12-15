package io.github.animalisland.compose.uikit.table

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.motion.IslandCycles
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.motion.rememberIslandCyclePhase
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.pagination.Pagination
import io.github.animalisland.compose.uikit.pagination.PaginationVariant

enum class TableAlignment { Left, Center, Right }
enum class TableFixed { Left, Right }

data class TableColumn<T>(
    val title: String,
    val dataIndex: ((T) -> Any?)? = null,
    val width: Dp? = null,
    val align: TableAlignment = TableAlignment.Left,
    val fixed: TableFixed? = null,
    val modifier: Modifier = Modifier,
    val header: (@Composable () -> Unit)? = null,
    val render: (@Composable (Any?, T, Int) -> Unit)? = null,
)

data class TableScroll(val x: Dp? = null, val y: Dp? = null)
data class TablePagination(
    val current: Int? = null, val pageSize: Int? = null, val defaultCurrent: Int = 1, val defaultPageSize: Int = 10,
    val showSizeChanger: Boolean = false, val pageSizeOptions: List<Int> = listOf(10, 20, 50, 100),
    val showQuickJumper: Boolean = false, val showTotal: Boolean = false, val disabled: Boolean = false,
    val variant: PaginationVariant = PaginationVariant.Orange,
    val onChange: ((Int, Int) -> Unit)? = null, val onShowSizeChange: ((Int, Int) -> Unit)? = null,
)

@Composable
fun <T> Table(
    columns: List<TableColumn<T>>, dataSource: List<T>, modifier: Modifier = Modifier,
    rowKey: ((T) -> Any)? = null, striped: Boolean = true, showHeader: Boolean = true,
    rowModifier: ((T, Int) -> Modifier)? = null, onRow: ((T, Int) -> Modifier)? = null,
    loading: Boolean = false, emptyText: @Composable () -> Unit = { TableText("暂无数据") },
    scroll: TableScroll? = null, pagination: TablePagination? = null,
) {
    val tokens = islandTokens
    val shape = RoundedCornerShape(20.dp)
    val panel = Color(0xFFF7F3DF)
    var current by rememberSaveable { mutableIntStateOf(pagination?.defaultCurrent ?: 1) }
    var storedSize by rememberSaveable { mutableIntStateOf(pagination?.defaultPageSize ?: 10) }
    val pageSize = (pagination?.pageSize ?: storedSize).coerceAtLeast(1)
    val maximum = ((dataSource.size.toLong() + pageSize - 1) / pageSize).toInt().coerceAtLeast(1)
    val page = (pagination?.current ?: current).coerceIn(1, maximum)
    val first = (page - 1) * pageSize
    val rows = if (pagination == null) dataSource else dataSource.subList(first, (first.toLong() + pageSize)
        .coerceAtMost(dataSource.size.toLong()).toInt())
    BoxWithConstraints(modifier.fillMaxWidth().clip(shape).background(panel).border(1.dp, Color(0xFFD4C4A8), shape)) {
        val viewport = maxWidth
        val explicit = columns.fold(0.dp) { sum, column -> sum + (column.width ?: 0.dp) }
        val target = maxOf(viewport, scroll?.x ?: viewport, explicit)
        val elastic = columns.count { it.width == null }
        val fallback = if (elastic == 0) 0.dp else ((target - explicit) / elastic).coerceAtLeast(if (scroll != null) 90.dp else 1.dp)
        val widths = columns.map { (it.width ?: fallback).coerceAtLeast(1.dp) }
        val bodyWidth = maxOf(viewport, widths.fold(0.dp, Dp::plus))
        Column {
            Column(Modifier.horizontalScroll(rememberScrollState()).width(bodyWidth)
                .semantics { collectionInfo = CollectionInfo(rows.size + if (showHeader) 1 else 0, columns.size) }) {
                if (showHeader) Row(Modifier.dashedTableLine().semantics { heading() }) {
                    columns.forEachIndexed { index, column ->
                        TableCell(widths[index], column.align, column.modifier) {
                            column.header?.invoke() ?: TableText(column.title, true)
                        }
                    }
                }
                val vertical = scroll?.y?.let { Modifier.heightIn(max = it.coerceAtLeast(1.dp)).verticalScroll(rememberScrollState()) } ?: Modifier
                Column(Modifier.fillMaxWidth().then(vertical)) {
                    if (rows.isEmpty()) Box(Modifier.fillMaxWidth().heightIn(min = 110.dp).padding(20.dp),
                        contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            TableText("▤", true)
                            emptyText()
                        }
                    }
                    rows.forEachIndexed { index, row -> key(rowKey?.invoke(row) ?: index, index) {
                        val source = remember { MutableInteractionSource() }
                        val hovered by source.collectIsHoveredAsState()
                        val fill by animateColorAsState(when {
                            hovered && !loading -> Color(0xFFECE3C9)
                            striped && index % 2 == 1 -> Color(0xFFF8F8F0)
                            else -> panel
                        }, islandAnimationSpec(IslandTransition.PassThroughHover), label = "Table row")
                        Row(Modifier.fillMaxWidth().background(fill).dashedTableLine().hoverable(source, !loading)
                            .then(rowModifier?.invoke(row, index) ?: Modifier)
                            .then(onRow?.invoke(row, index) ?: Modifier)) {
                            columns.forEachIndexed { col, column ->
                                TableCell(widths[col], column.align, column.modifier.semantics {
                                    collectionItemInfo = CollectionItemInfo(index + if (showHeader) 1 else 0, 1, col, 1)
                                }) {
                                    val value = column.dataIndex?.invoke(row)
                                    column.render?.invoke(value, row, index) ?: TableText(value?.toString().orEmpty())
                                }
                            }
                        }
                    } }
                }
            }
            if (pagination != null) Pagination(dataSource.size, Modifier.padding(12.dp), current = page, pageSize = pageSize,
                showSizeChanger = pagination.showSizeChanger, pageSizeOptions = pagination.pageSizeOptions,
                showQuickJumper = pagination.showQuickJumper, showTotal = pagination.showTotal,
                disabled = pagination.disabled || loading, variant = pagination.variant, onShowSizeChange = pagination.onShowSizeChange,
                onChange = { targetPage, size ->
                    if (pagination.current == null) current = targetPage
                    if (pagination.pageSize == null) storedSize = size
                    pagination.onChange?.invoke(targetPage, size)
                })
        }
        if (loading) Box(Modifier.matchParentSize().background(panel.copy(alpha = 0.8f))
            .semantics { stateDescription = "加载中" }.pointerInput(Unit) {
                awaitEachGesture {
                    do { val event = awaitPointerEvent(PointerEventPass.Initial); event.changes.forEach { it.consume() } }
                    while (event.changes.any { it.pressed })
                }
            }, contentAlignment = Alignment.Center) {
            val running = LocalWindowInfo.current.isWindowFocused
            val spin by rememberIslandCyclePhase(IslandCycles.TableSpin, running, label = "Table loading spin")
            val dash by rememberIslandCyclePhase(IslandCycles.TableDash, running, label = "Table loading dash")
            Canvas(Modifier.size(40.dp)) {
                val stroke = 4.dp.toPx()
                drawArc(tokens.colors.primary.normal, spin * 360f - 90f, 70 + dash * 170,
                    useCenter = false, topLeft = Offset(stroke, stroke),
                    size = Size(size.width - 2 * stroke, size.height - 2 * stroke), style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
    }
}

private fun Modifier.dashedTableLine() = drawBehind {
    val line = 1.dp.toPx()
    drawLine(Color(0xFFD4C4A8), Offset(0f, size.height - line / 2), Offset(size.width, size.height - line / 2),
        line, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx())))
}

@Composable
private fun TableCell(width: Dp, align: TableAlignment, modifier: Modifier, content: @Composable () -> Unit) {
    Box(Modifier.width(width).heightIn(min = 48.dp).then(modifier).padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = when (align) {
            TableAlignment.Left -> Alignment.CenterStart
            TableAlignment.Center -> Alignment.Center
            TableAlignment.Right -> Alignment.CenterEnd
        }) { content() }
}

@Composable
private fun TableText(text: String, heading: Boolean = false) {
    BasicText(text, style = islandTokens.typography.style(weight = if (heading) FontWeight.ExtraBold else FontWeight.Normal)
        .copy(color = Color(0xFF725D42)))
}

@Preview(showBackground = true)
@Composable
private fun TablePreview() {
    Table(listOf(TableColumn("Item", { item: String -> item })), listOf("Island", "Garden"))
}
