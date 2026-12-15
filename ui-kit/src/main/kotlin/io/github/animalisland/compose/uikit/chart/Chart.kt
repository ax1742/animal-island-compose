package io.github.animalisland.compose.uikit.chart

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAction
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.IslandBreakpoints
import io.github.animalisland.compose.tokens.IslandChartStyle
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.no_data.NoData
import io.github.animalisland.compose.uikit.no_data.NoDataVariant
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun legendKey(point: PlotPoint, type: ChartType) =
    if (type in itemTypes) "${point.event.dataIndex}:${point.event.name}" else point.event.seriesName

@Composable
fun Chart(
    series: List<ChartSeries>, modifier: Modifier = Modifier, type: ChartType = ChartType.Column,
    categories: List<String> = emptyList(), title: (@Composable () -> Unit)? = null, description: (@Composable () -> Unit)? = null,
    height: androidx.compose.ui.unit.Dp = 300.dp, colors: List<Color> = IslandChartColors,
    legend: Boolean = true, tooltip: Boolean = true, tooltipOptions: ChartTooltipOptions = ChartTooltipOptions(),
    highlight: Boolean = true, selectable: Boolean = true, stacked: Boolean = false, smooth: Boolean = false,
    showAxes: Boolean = true, showLabels: Boolean = false, min: Double? = null, max: Double? = null,
    valueFormatter: (Double) -> String = ::formatChartNumber, xFormatter: ((Double) -> String)? = null,
    regions: List<ChartMapRegion> = emptyList(), loading: Boolean = false, emptyText: (@Composable () -> Unit)? = null,
    animated: Boolean = true, onDataClick: ((ChartDataEvent) -> Unit)? = null, accessibilityLabel: String = "统计图",
) {
    val tokens = islandTokens
    val all = remember(series, categories, colors, type) { normalizeChart(type, series, categories, colors) }
    var hidden by remember(type) { mutableStateOf(emptySet<String>()) }
    var locked by remember(type) { mutableStateOf<ChartPointIdentity?>(null) }
    var hover by remember(type) { mutableStateOf<ChartPointIdentity?>(null) }
    var keyboardPoint by remember(type) { mutableStateOf<ChartPointIdentity?>(null) }
    var details by remember { mutableStateOf(false) }
    var focusedLegend by remember(type) { mutableStateOf<String?>(null) }
    val points = remember(all, hidden, type) { all.filterNot { legendKey(it, type) in hidden } }
    val xFormat = remember(type, xFormatter) {
        xFormatter ?: if (type == ChartType.Time) { value: Double ->
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(value.toLong()))
        } else ::formatChartNumber
    }
    val styles = IslandChartStyle
    val shape = RoundedCornerShape(styles.radius)
    val narrow = LocalConfiguration.current.screenWidthDp.dp <= IslandBreakpoints.narrowViewportMax
    val padding = (if (narrow) styles.narrowPadding else styles.padding) + styles.border

    Column(modifier.fillMaxWidth()
        .background(tokens.colors.background, shape).border(styles.border, tokens.colors.borderLight, shape)
        .padding(padding).semantics { contentDescription = accessibilityLabel },
        verticalArrangement = Arrangement.spacedBy(styles.legendRowGap)) {
        if (title != null || description != null) {
            Column(Modifier.padding(bottom = styles.headerGap - styles.legendRowGap),
                verticalArrangement = Arrangement.spacedBy(styles.descriptionGap)) {
                title?.let { Box(Modifier.semantics { heading() }) { it() } }
                description?.invoke()
            }
        }

        BoxWithConstraints(Modifier.fillMaxWidth().height(height.coerceAtLeast(180.dp)), contentAlignment = Alignment.Center) {
            val density = LocalDensity.current
            val widthPx = with(density) { maxWidth.toPx() }
            val heightPx = with(density) { maxHeight.toPx() }
            val options = PlotOptions(type, widthPx, heightPx, density.density, stacked, smooth, showAxes, showLabels,
                min?.takeIf(Double::isFinite), max?.takeIf(Double::isFinite), regions, valueFormatter, xFormat,
                categories = categories, colors = tokens.colors, wordFontScale = with(density) { 44.sp.toPx() / 44.dp.toPx() })
            val scene = remember(points, series, options) { chartScene(points, series, options) }
            val marks = scene.marks
            val shared = type in sharedTypes && tooltipOptions.trigger == ChartTooltipTrigger.Axis
            val selected = marks.firstOrNull { it.point.identity == (locked.takeIf { selectable } ?: hover ?: keyboardPoint) }
            fun clearSelection() {
                locked = null
                hover = null
                keyboardPoint = null
            }
            fun activate(mark: ChartMark) {
                val id = mark.point.identity
                if (selectable) {
                    val toggled = if (locked == id) null else id
                    clearSelection()
                    locked = toggled
                } else hover = id
                focusedLegend = null
                onDataClick?.invoke(mark.point.event)
            }
            val dispatchTap by rememberUpdatedState<(Offset) -> Unit>({ position ->
                val found = scene.directMark(position)
                if (found != null) activate(found) else clearSelection()
            })
            val canHover by rememberUpdatedState(locked == null || !selectable)
            val proximity = with(density) { 24.dp.toPx() }
            LaunchedEffect(scene, loading, selectable) {
                if (loading) {
                    clearSelection()
                    focusedLegend = null
                } else {
                    val present = marks.mapTo(mutableSetOf()) { it.point.identity }
                    locked = locked?.takeIf { selectable && it in present }
                    hover = hover?.takeIf { it in present }
                    keyboardPoint = keyboardPoint?.takeIf { it in present }
                }
            }

            when {
                loading -> ChartLabel("加载中")
                marks.isEmpty() && (type != ChartType.Word || points.isEmpty()) -> emptyText?.invoke() ?: NoData(variant = NoDataVariant.Simple,
                    title = if (all.isEmpty()) "暂无数据" else "没有可见数据")
                else -> {
                    val visibility = remember(type, animated) {
                        MutableTransitionState(!animated).apply { targetState = true }
                    }
                    val transition = rememberTransition(visibility, label = "Chart reveal")
                    val spec = islandAnimationSpec<Float>(IslandTransition.ChartReveal)
                    val fade by transition.animateFloat(transitionSpec = { spec }, label = "Plot opacity") { if (it) 1f else 0f }
                    val text = rememberTextMeasurer(cacheSize = 96)
                    val labelColor = tokens.colors.textSecondary
                    val shownMarks = remember(scene, selected, shared) {
                        selected?.let { scene.relatedMarks(it, shared) }.orEmpty()
                    }
                    val related = remember(shownMarks) { shownMarks.mapTo(mutableSetOf()) { it.point.key } }
                    val hoveredLegend = focusedLegend
                    val dimmedKeys = remember(marks, highlight, selected, related, hoveredLegend, type) {
                        if (!highlight) emptySet() else marks.filter { mark ->
                            if (selected != null) mark.point.key !in related
                            else hoveredLegend != null && legendKey(mark.point, type) != hoveredLegend
                        }.mapTo(mutableSetOf()) { it.point.key }
                    }
                    Canvas(Modifier.matchParentSize().clipToBounds().graphicsLayer { alpha = fade }
                        .onFocusChanged { state ->
                            if (state.isFocused) {
                                hover = null
                                if (keyboardPoint == null) keyboardPoint = marks.firstOrNull()?.point?.identity
                            } else keyboardPoint = null
                        }
                        .onPreviewKeyEvent { event ->
                            if (event.type != KeyEventType.KeyDown || marks.isEmpty()) return@onPreviewKeyEvent false
                            val index = marks.indexOfFirst { it.point.identity == (keyboardPoint ?: selected?.point?.identity) }
                            val next = when (event.key) {
                                Key.DirectionLeft, Key.DirectionUp -> if (index <= 0) marks.lastIndex else index - 1
                                Key.DirectionRight, Key.DirectionDown -> (index + 1) % marks.size
                                Key.MoveHome -> 0
                                Key.MoveEnd -> marks.lastIndex
                                Key.Enter, Key.Spacebar -> {
                                    activate(marks[index.coerceAtLeast(0)])
                                    return@onPreviewKeyEvent true
                                }
                                Key.Escape -> {
                                    clearSelection()
                                    return@onPreviewKeyEvent true
                                }
                                else -> return@onPreviewKeyEvent false
                            }
                            clearSelection()
                            focusedLegend = null
                            keyboardPoint = marks[next].point.identity
                            true
                        }.focusable()
                        .pointerInput(scene, shared, proximity) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    if (canHover) when (event.type) {
                                        PointerEventType.Exit -> hover = null
                                        PointerEventType.Move, PointerEventType.Enter -> {
                                            val first = event.changes.firstOrNull()
                                            if (first != null && first.type != PointerType.Touch && !first.pressed) {
                                                hover = scene.hoverMark(first.position, shared, proximity)?.point?.identity
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        .pointerInput(Unit) { detectTapGestures { dispatchTap(it) } }
                        .semantics { contentDescription = "绘图区，${marks.size} 个数据点。可用方向键浏览。" }) {
                        scene.background(this)
                        for ((index, draw) in scene.layers) {
                            val dim = highlight && selected != null && related.none { it.first == index }
                            draw(this, if (dim) 0.25f else 1f)
                        }
                        for (mark in marks) {
                            mark.draw(this, if (mark.point.key in dimmedKeys) 0.24f else 1f)
                        }
                        val plot = scene.plot
                        if (selected != null && plot != null && tooltip && tooltipOptions.crosshair && shared) {
                            val axis = selected.axis
                            if (axis != null) {
                                val horizontal = type == ChartType.Bar
                                val start = if (horizontal) Offset(plot.left, axis) else Offset(axis, plot.top)
                                val end = if (horizontal) Offset(plot.right, axis) else Offset(axis, plot.bottom)
                                drawLine(labelColor.copy(alpha = 0.55f), start, end, 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 5.dp.toPx())))
                            }
                        }
                        for (caption in scene.captions) {
                            val maxCaption = caption.maxWidth ?: if (type in axisTypes) widthPx else widthPx * 0.7f
                            val ink = caption.color ?: labelColor
                            val style = tokens.typography.style(size = caption.size.sp, weight = caption.weight)
                                .copy(color = ink)
                            val result = text.measure(caption.label, style, maxLines = 1, overflow = TextOverflow.Ellipsis,
                                constraints = Constraints(maxWidth = maxCaption.toInt().coerceAtLeast(1)))
                            val x = caption.at.x - if (caption.alignRight) result.size.width.toFloat() else result.size.width / 2f
                            val y = caption.at.y - if (caption.atBaseline) result.firstBaseline else result.size.height / 2f
                            drawText(result, color = if (caption.markKey in dimmedKeys) ink.copy(alpha = ink.alpha * 0.24f) else ink,
                                topLeft = Offset(x.coerceIn(0f, (size.width - result.size.width).coerceAtLeast(0f)),
                                    y.coerceIn(0f, (size.height - result.size.height).coerceAtLeast(0f))))
                        }
                    }
                    val activeTip = if (selected != null && tooltip) {
                        val total = marks.sumOf { it.point.value.coerceAtLeast(0.0) }
                        val first = marks.firstOrNull()?.point?.value
                        val context = ChartTooltipContext(
                            type,
                            if (type == ChartType.Time) xFormat(selected.point.x) else selected.point.event.name,
                            shownMarks.map { mark ->
                                val p = mark.point
                                val previous = marks.getOrNull(marks.indexOf(mark) - 1)?.point?.value
                                val denominator = when (type) {
                                    ChartType.Pie, ChartType.Ring, ChartType.Rose -> total
                                    ChartType.Funnel -> first
                                    else -> null
                                }
                                fun percent(base: Double?) = base?.takeIf { it.isFinite() && it > 0 }
                                    ?.let { (p.value / it * 100.0).takeIf(Double::isFinite) }
                                ChartTooltipItem(p.event, p.color, describeChartPoint(p, valueFormatter, xFormat),
                                    if (tooltipOptions.showPercentage) percent(denominator) else null,
                                    if (type == ChartType.Funnel && tooltipOptions.showPercentage) percent(previous) else null)
                            },
                            selectable && locked == selected.point.identity,
                        )
                        ChartTip(selected.center, context)
                    } else null
                    ChartTooltip(Modifier.matchParentSize(), activeTip, tooltipOptions.render, ::formatChartNumber)

                }
            }
        }
        if (legend && all.isNotEmpty()) FlowRow(Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(styles.legendColumnGap, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(styles.legendRowGap)) {
            for (point in all.distinctBy { legendKey(it, type) }) {
                val id = legendKey(point, type)
                ChartLegendItem(if (type in itemTypes) point.event.name else point.event.seriesName, id !in hidden, point.color) {
                    hidden = if (id in hidden) hidden - id else hidden + id
                    focusedLegend = id.takeUnless { it in hidden }
                    hover = null
                    keyboardPoint = null
                    locked = locked?.takeIf { key -> all.any { it.identity == key && legendKey(it, type) !in hidden } }
                }
            }
        }
        if (!loading && all.isNotEmpty()) {
            if (selectable && locked != null) ChartChoice("Clear selection 清除选中", false, tokens.colors.primary.normal) {
                locked = null
                hover = null
                keyboardPoint = null
            }
            ChartDataDetails(details, all, locked, valueFormatter, xFormat, { details = !details }) { point ->
                if (selectable && points.any { it.identity == point.identity }) {
                    locked = if (locked == point.identity) null else point.identity
                }
                hover = null
                keyboardPoint = null
                focusedLegend = null
                onDataClick?.invoke(point.event)
            }
        }
    }
}

private fun describeChartPoint(point: PlotPoint, format: (Double) -> String, formatX: (Double) -> String): String {
    val candle = point.event.datum as? ChartCandle
    if (candle != null) {
        return "O 开 ${format(candle.open)} · C 收 ${format(candle.close)} · L 低 ${format(candle.low)} · H 高 ${format(candle.high)}"
    }
    return when (point.event.type) {
        ChartType.Bubble -> "${formatX(point.x)} · ${format(point.value)} · Weight 权重 ${format(point.weight)}"
        ChartType.Scatter, ChartType.Time -> "${formatX(point.x)} · ${format(point.value)}"
        else -> format(point.value)
    }
}

@Composable
internal fun ChartLabel(text: String, heading: Boolean = false) {
    val tokens = islandTokens
    BasicText(text, style = tokens.typography.style(size = if (heading) tokens.typography.baseSize else tokens.typography.smallSize,
        weight = if (heading) FontWeight.Bold else FontWeight.Normal).copy(color = tokens.colors.text))
}

@Composable
private fun ChartDataDetails(
    expanded: Boolean, points: List<PlotPoint>, locked: ChartPointIdentity?, valueFormatter: (Double) -> String,
    xFormatter: (Double) -> String, onToggle: () -> Unit, onActivate: (PlotPoint) -> Unit,
) {
    val tokens = islandTokens
    val style = tokens.typography.style(size = IslandChartStyle.legendText).copy(color = tokens.colors.textSecondary)
    Column(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        val marker = if (expanded) "▾" else "▸"
        BasicText("$marker 查看数据（${points.size}）", Modifier.islandAction(RoundedCornerShape(tokens.borders.radiusSmall), onClick = onToggle)
            .semantics { selected = expanded }.padding(4.dp), style = style)
        val spec = islandAnimationSpec<androidx.compose.ui.unit.IntSize>(IslandTransition.Expand)
        AnimatedVisibility(expanded, enter = expandVertically(spec, expandFrom = Alignment.Top),
            exit = shrinkVertically(spec, shrinkTowards = Alignment.Top)) {
            Column(Modifier.fillMaxWidth().padding(top = 10.dp)) {
                ChartDataRow(listOf("系列", "项目", "数值"), heading = true)
                for (point in points) key(point.key) {
                    val modifier = Modifier
                        .background(if (point.identity == locked) tokens.colors.primaryBackground else Color.Transparent)
                        .clickable(role = Role.Button) { onActivate(point) }
                        .semantics { selected = point.identity == locked }
                    ChartDataRow(listOf(point.event.seriesName, point.event.name, describeChartPoint(point, valueFormatter, xFormatter)),
                        modifier)
                }
            }
        }
    }
}

@Composable
private fun ChartDataRow(cells: List<String>, modifier: Modifier = Modifier, heading: Boolean = false) {
    val tokens = islandTokens
    val style = tokens.typography.style(size = IslandChartStyle.legendText,
        weight = if (heading) FontWeight.Bold else FontWeight.Normal).copy(color = tokens.colors.text)
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            for (value in cells) BasicText(value, Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 8.dp), style = style)
        }
        Spacer(Modifier.fillMaxWidth().height(1.dp).background(tokens.colors.borderLight))
    }
}

@Composable
private fun ChartLegendItem(text: String, visible: Boolean, ink: Color, action: () -> Unit) {
    val tokens = islandTokens
    val styles = IslandChartStyle
    Row(Modifier.alpha(if (visible) 1f else 0.5f)
        .islandAction(CircleShape, tokens.colors.backgroundSecondary, onClick = action).semantics { selected = visible }
        .heightIn(min = styles.legendHeight)
        .padding(horizontal = styles.legendHorizontalPadding, vertical = styles.legendVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(styles.legendSwatchGap)) {
        Box(Modifier.size(styles.legendSwatch).background(ink, CircleShape))
        BasicText(text, style = tokens.typography.style(size = styles.legendText).copy(color = tokens.colors.text,
            textDecoration = if (visible) TextDecoration.None else TextDecoration.LineThrough))
    }
}

@Composable
private fun ChartChoice(text: String, active: Boolean, ink: Color, action: () -> Unit) {
    val tokens = islandTokens
    Row(Modifier.islandAction(RoundedCornerShape(25.dp),
        if (active) tokens.colors.primaryBackground else tokens.colors.backgroundSecondary, onClick = action).semantics { selected = active }
        .padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(Modifier.size(8.dp).background(ink.copy(alpha = if (active) 1f else 0.5f), CircleShape))
        ChartLabel(text)
    }
}

@Preview
@Composable
private fun ChartPreview() {
    Chart(listOf(ChartSeries("Island", listOf(ChartPoint(2.0), ChartPoint(8.0), ChartPoint(3.0)))))
}
