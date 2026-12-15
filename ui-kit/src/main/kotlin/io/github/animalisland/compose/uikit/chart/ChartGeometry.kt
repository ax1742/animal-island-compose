package io.github.animalisland.compose.uikit.chart

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import io.github.animalisland.compose.tokens.IslandChartStyle
import io.github.animalisland.compose.tokens.IslandColors
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

enum class ChartType {
    Column, Bar, Line, Area, Mount, Mix, Scatter, Bubble, Pie, Ring, Rose, Radar,
    Arcbar, Gauge, Funnel, Word, Candle, Map, Time,
}

sealed interface ChartDatum
data class ChartPoint(
    val value: Double? = null, val name: String? = null, val x: Double? = null,
    val y: Double? = null, val size: Double = 1.0, val color: Color? = null,
) : ChartDatum
data class ChartCandle(val open: Double, val close: Double, val low: Double, val high: Double, val name: String? = null) : ChartDatum
data class ChartSeries(
    val name: String, val data: List<ChartDatum?>, val color: Color? = null, val type: ChartType = ChartType.Column,
)
data class ChartMapRegion(val name: String, val polygons: List<List<Pair<Double, Double>>>)
data class ChartDataEvent(
    val type: ChartType, val seriesIndex: Int, val dataIndex: Int, val seriesName: String,
    val name: String, val value: Double, val datum: ChartDatum,
)
data class ChartTooltipItem(val data: ChartDataEvent, val color: Color, val formattedValue: String,
    val percentage: Double? = null, val conversion: Double? = null)
data class ChartTooltipContext(val type: ChartType, val name: String, val items: List<ChartTooltipItem>, val locked: Boolean)
enum class ChartTooltipTrigger { Axis, Item }
data class ChartTooltipOptions(
    val trigger: ChartTooltipTrigger = ChartTooltipTrigger.Axis, val crosshair: Boolean = true,
    val showPercentage: Boolean = true, val render: (@androidx.compose.runtime.Composable (ChartTooltipContext) -> Unit)? = null,
)

internal val itemTypes = setOf(ChartType.Pie, ChartType.Ring, ChartType.Rose, ChartType.Funnel, ChartType.Word, ChartType.Map)
internal val axisTypes = setOf(ChartType.Column, ChartType.Bar, ChartType.Line, ChartType.Area, ChartType.Mount,
    ChartType.Mix, ChartType.Scatter, ChartType.Bubble, ChartType.Candle, ChartType.Time)
internal val sharedTypes = axisTypes - setOf(ChartType.Scatter, ChartType.Bubble) + ChartType.Radar
val IslandChartColors = listOf(0xFF19B7A7, 0xFFE59266, 0xFF8AC68A, 0xFFB38AD3, 0xFFE4B84F, 0xFF7E9FC4, 0xFFDC8C9E, 0xFF9A835A).map(::Color)

internal data class PlotPoint(val event: ChartDataEvent, val x: Double, val color: Color, val weight: Double) {
    val key = event.seriesIndex to event.dataIndex
    val value get() = event.value
}
internal data class ChartMark(
    val point: PlotPoint, val center: Offset, val hit: (Offset) -> Boolean,
    val draw: DrawScope.(Float) -> Unit, val axis: Float? = null,
)
internal data class ChartCaption(
    val label: String, val at: Offset, val color: Color? = null, val size: Float = 10f,
    val weight: FontWeight = FontWeight.Medium, val alignRight: Boolean = false,
    val atBaseline: Boolean = false, val maxWidth: Float? = null, val markKey: Pair<Int, Int>? = null,
)
internal data class PlotScene(
    val marks: List<ChartMark>, val captions: List<ChartCaption> = emptyList(),
    val background: DrawScope.() -> Unit = {}, val layers: List<Pair<Int, DrawScope.(Float) -> Unit>> = emptyList(),
    val plot: Rect? = null,
    val polarPlot: ChartPolarPlot? = null,
)
internal data class PlotOptions(
    val type: ChartType, val width: Float, val height: Float, val density: Float, val stacked: Boolean,
    val smooth: Boolean, val axes: Boolean, val labels: Boolean, val min: Double?, val max: Double?,
    val regions: List<ChartMapRegion>, val format: (Double) -> String, val formatX: (Double) -> String,
    val categories: List<String> = emptyList(), val colors: IslandColors = IslandColors(), val wordFontScale: Float = 1f,
) {
    val center get() = Offset(width / 2, height / 2)
    val radius get() = min(width, height) * 0.37f
    fun dp(value: Float) = value * density
}

internal fun normalizeChart(type: ChartType, series: List<ChartSeries>, categories: List<String>, palette: List<Color>): List<PlotPoint> {
    val colors = palette.ifEmpty { IslandChartColors }
    return series.flatMapIndexed { s, line ->
        if (type in itemTypes && s > 0) return@flatMapIndexed emptyList()
        line.data.mapIndexedNotNull { i, datum ->
            val coordinate = type == ChartType.Scatter || type == ChartType.Bubble || type == ChartType.Time
            val point = datum as? ChartPoint
            val candle = datum as? ChartCandle
            val value = if (type == ChartType.Candle) candle?.takeIf {
                it.low.isFinite() && it.high.isFinite() && it.open.isFinite() &&
                    it.low <= minOf(it.open, it.close) && it.high >= maxOf(it.open, it.close)
            }?.close else if (coordinate) point?.y else point?.value
            if (datum == null || value == null || !value.isFinite()) return@mapIndexedNotNull null
            val x = if (coordinate) point?.x ?: return@mapIndexedNotNull null else i.toDouble()
            if (!x.isFinite()) return@mapIndexedNotNull null
            val weight = point?.size ?: 1.0
            if (type == ChartType.Bubble && (!weight.isFinite() || weight <= 0)) return@mapIndexedNotNull null
            if (type in setOf(ChartType.Pie, ChartType.Ring, ChartType.Rose) && value <= 0) return@mapIndexedNotNull null
            if (type == ChartType.Word && value < 0) return@mapIndexedNotNull null
            val color = point?.color ?: line.color ?: if (candle != null) {
                if (candle.close >= candle.open) Color(0xFFDC7367) else Color(0xFF3B9D85)
            } else colors[(if (type in itemTypes) i else s) % colors.size]
            PlotPoint(ChartDataEvent(type, s, i, line.name, point?.name ?: candle?.name ?: categories.getOrNull(i) ?: (i + 1).toString(),
                value, datum), x, color, weight)
        }
    }
}

private fun fraction(value: Double, start: Double, end: Double): Float {
    val span = end - start
    val ratio = if (span.isFinite()) (value - start) / span else (value / 2 - start / 2) / (end / 2 - start / 2)
    return ratio.toFloat().coerceIn(0f, 1f)
}
internal fun polar(center: Offset, radius: Float, degrees: Float): Offset {
    val radians = (degrees * PI / 180).toFloat()
    return center + Offset(radius * cos(radians), radius * sin(radians))
}
private fun angular(point: Offset, center: Offset): Float = (atan2(point.y - center.y, point.x - center.x) * 180 / PI).toFloat()
private fun sweepDistance(angle: Float, start: Float): Float = (angle - start + 720f) % 360f

internal fun chartScene(points: List<PlotPoint>, series: List<ChartSeries>, options: PlotOptions): PlotScene = when (options.type) {
    in axisTypes -> cartesian(points, series, options)
    ChartType.Pie, ChartType.Ring, ChartType.Rose -> sectors(points, options)
    ChartType.Radar -> radar(points, options)
    ChartType.Arcbar, ChartType.Gauge -> gauge(points, options)
    ChartType.Funnel -> funnel(points, options)
    ChartType.Word -> words(points, options)
    ChartType.Map -> mapScene(points, options)
    else -> PlotScene(emptyList())
}

private fun cartesian(points: List<PlotPoint>, series: List<ChartSeries>, o: PlotOptions): PlotScene {
    val horizontal = o.type == ChartType.Bar
    val numericX = o.type in setOf(ChartType.Scatter, ChartType.Bubble, ChartType.Time)
    val plot = chartPlotBounds(o.width / o.density, o.height / o.density, horizontal).scaleChartRect(o.density)
    if (plot.width <= 0 || plot.height <= 0) return PlotScene(emptyList())
    val lines = points.groupBy { it.event.seriesIndex }
    val groups = points.groupBy { it.event.dataIndex }
    val count = maxOf(1, o.categories.size, series.maxOfOrNull { it.data.size } ?: 1)
    val stacked = o.stacked && o.type in setOf(ChartType.Bar, ChartType.Column)
    val values = if (stacked) groups.values.flatMap { row ->
        val (negative, positive) = row.partition { it.value < 0 }
        listOf(negative.sumOf { it.value }, positive.sumOf { it.value })
    } else points.flatMap { p ->
        (p.event.datum as? ChartCandle)?.let { listOf(it.low, it.high) } ?: listOf(p.value)
    }
    val ticks = chartTicks(values, o.min, o.max)
    val low = ticks.first()
    val high = ticks.last()
    val xExtent = chartExtent(points.map { it.x }, zero = false)
    val minX = xExtent.start
    val maxX = xExtent.endInclusive
    val step = (if (horizontal) plot.height else plot.width) / count
    fun x(p: PlotPoint) = if (numericX) plot.left + fraction(p.x, minX, maxX) * plot.width
        else plot.left + (p.event.dataIndex + 0.5f) * step
    fun y(value: Double) = plot.bottom - fraction(value, low, high) * plot.height
    fun barX(value: Double) = plot.left + fraction(value, low, high) * plot.width
    fun location(p: PlotPoint) = Offset(x(p), y(p.value))
    fun mode(index: Int) = if (o.type == ChartType.Mix) {
        series[index].type.takeIf { it == ChartType.Line || it == ChartType.Area } ?: ChartType.Column
    } else o.type
    val layers = mutableListOf<Pair<Int, DrawScope.(Float) -> Unit>>()
    val marks = mutableListOf<ChartMark>()
    val visibleSeries = lines.keys.toList()
    val columnSeries = visibleSeries.filter { mode(it) == ChartType.Column }
    val maxBubble = points.maxOfOrNull { it.weight } ?: 1.0

    for ((seriesIndex, pointsInSeries) in lines) {
        val kind = mode(seriesIndex)
        val line = if (numericX) pointsInSeries.sortedBy { it.x } else pointsInSeries.sortedBy { it.event.dataIndex }
        if (kind in setOf(ChartType.Line, ChartType.Area, ChartType.Time)) {
            val parts = mutableListOf<MutableList<PlotPoint>>()
            for (point in line) {
                val part = parts.lastOrNull()
                if (part == null || (!numericX && point.event.dataIndex != part.last().event.dataIndex + 1)) {
                    parts += mutableListOf(point)
                } else part += point
            }
            val seriesColor = line.first().color
            for (part in parts) {
                val coords = part.map(::location)
                val path = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for ((from, to) in coords.zipWithNext()) {
                        val middle = (from.x + to.x) / 2
                        if (o.smooth) cubicTo(middle, from.y, middle, to.y, to.x, to.y) else lineTo(to.x, to.y)
                    }
                }
                val fill = if (kind == ChartType.Area) Path().apply {
                    addPath(path)
                    lineTo(coords.last().x, y(0.0))
                    lineTo(coords.first().x, y(0.0))
                    close()
                } else null
                layers += seriesIndex to { alpha ->
                    fill?.let { drawPath(it, seriesColor.copy(alpha = seriesColor.alpha * 0.18f * alpha)) }
                    drawPath(path, seriesColor.copy(alpha = seriesColor.alpha * alpha),
                        style = Stroke(o.dp(3f), cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }

        for (point in line) {
            val center = location(point)
            val axis = if (horizontal) plot.top + (point.event.dataIndex + 0.5f) * step else center.x
            when (kind) {
                ChartType.Column, ChartType.Bar -> {
                    val peers = if (o.type == ChartType.Mix) columnSeries else visibleSeries
                    val peerCount = if (stacked) 1 else peers.size.coerceAtLeast(1)
                    val breadth = (step * 0.7f / peerCount).coerceIn(o.dp(1f), o.dp(42f))
                    val displacement = if (stacked) 0f else (peers.indexOf(seriesIndex) - (peerCount - 1) / 2f) * breadth
                    val base = if (stacked) groups.getValue(point.event.dataIndex)
                        .filter { (it.value < 0) == (point.value < 0) && it.event.seriesIndex < seriesIndex }
                        .sumOf { it.value } else 0.0
                    val end = base + point.value
                    val halfBar = breadth * 0.43f
                    val tip = if (horizontal) Offset(barX(end), axis + displacement) else Offset(center.x + displacement, y(end))
                    val cell = if (horizontal) {
                        val start = barX(base)
                        Rect(minOf(start, tip.x), tip.y - halfBar, maxOf(start, tip.x), tip.y + halfBar)
                    } else {
                        val start = y(base)
                        Rect(tip.x - halfBar, minOf(start, tip.y), tip.x + halfBar, maxOf(start, tip.y))
                    }
                    val radius = if (stacked) o.dp(2f) else minOf(o.dp(9f), breadth / 2)
                    marks += ChartMark(point, tip, { !cell.isEmpty && cell.inflate(o.dp(3f)).contains(it) }, { alpha ->
                        drawRoundRect(point.color.copy(alpha = point.color.alpha * alpha), cell.topLeft, cell.size, CornerRadius(radius))
                    }, axis)
                }
                ChartType.Mount -> {
                    val half = step * 0.43f
                    val base = y(0.0)
                    val x = center.x
                    val peak = center.y
                    val path = Path().apply {
                        moveTo(x - half, base)
                        if (o.smooth) {
                            cubicTo(x - half * 0.5f, base, x - half * 0.5f, peak, x, peak)
                            cubicTo(x + half * 0.5f, peak, x + half * 0.5f, base, x + half, base)
                        } else {
                            quadraticTo(x - half * 0.4f, base, x, peak)
                            quadraticTo(x + half * 0.4f, base, x + half, base)
                        }
                        close()
                    }
                    val bounds = Rect(x - half, minOf(base, peak), x + half, maxOf(base, peak))
                    marks += ChartMark(point, center, { bounds.contains(it) }, { alpha ->
                        val ink = point.color.copy(alpha = point.color.alpha * alpha)
                        drawPath(path, ink.copy(alpha = ink.alpha * 0.75f))
                        drawPath(path, ink, style = Stroke(o.dp(2f)))
                    }, axis)
                }
                ChartType.Candle -> {
                    val candle = point.event.datum as ChartCandle
                    val breadth = (step / visibleSeries.size * 0.6f).coerceIn(o.dp(2f), o.dp(24f))
                    val x = center.x + (visibleSeries.indexOf(seriesIndex) - (visibleSeries.size - 1) / 2f) * breadth
                    val upper = minOf(y(candle.open), y(candle.close))
                    val bodyHeight = kotlin.math.abs(y(candle.open) - y(candle.close)).coerceAtLeast(o.dp(2f))
                    val bounds = Rect(x - breadth / 2, y(candle.high), x + breadth / 2, y(candle.low))
                    marks += ChartMark(point, Offset(x, center.y), { bounds.inflate(o.dp(3f)).contains(it) }, { alpha ->
                        val ink = point.color.copy(alpha = point.color.alpha * alpha)
                        drawLine(ink, Offset(x, bounds.top), Offset(x, bounds.bottom), o.dp(2f))
                        drawRoundRect(ink, Offset(bounds.left, upper), Size(breadth, bodyHeight), CornerRadius(o.dp(2f)))
                    }, axis)
                }
                else -> {
                    val bubble = kind == ChartType.Bubble
                    val radius = if (bubble) o.dp(22f) * sqrt(point.weight / maxBubble).toFloat()
                        else o.dp(if (kind == ChartType.Scatter) 6f else 4f)
                    marks += ChartMark(point, center, { (it - center).getDistance() <= maxOf(radius, o.dp(12f)) }, { alpha ->
                        val ink = point.color.copy(alpha = point.color.alpha * alpha)
                        drawCircle(ink.copy(alpha = ink.alpha * if (bubble) 0.55f else 1f), radius, center)
                        drawCircle(if (bubble) ink else Color(0xFFFFFDF7).copy(alpha = alpha), radius, center, style = Stroke(o.dp(2f)))
                    }, axis)
                }
            }
        }
    }

    val captions = if (o.axes) axisCaptions(o, plot, points, ticks, xExtent, count, horizontal, numericX).toMutableList()
        else mutableListOf()
    if (o.labels) marks.forEach { mark ->
        captions += ChartCaption(shortChartLabel(o.format(mark.point.value)), mark.center - Offset(0f, o.dp(12f)),
            o.colors.text, IslandChartStyle.valueText.value, FontWeight.Bold, atBaseline = true, markKey = mark.point.key)
    }
    return PlotScene(marks, captions, background = {
        if (o.axes) {
            val dash = PathEffect.dashPathEffect(floatArrayOf(o.dp(3f), o.dp(6f)))
            for (value in ticks) {
                val x = barX(value)
                val y = y(value)
                val start = if (horizontal) Offset(x, plot.top) else Offset(plot.left, y)
                val end = if (horizontal) Offset(x, plot.bottom) else Offset(plot.right, y)
                drawLine(o.colors.borderLight, start, end, o.dp(1f), pathEffect = dash)
            }
            if (low < 0 && high > 0) {
                val start = if (horizontal) Offset(barX(0.0), plot.top) else Offset(plot.left, y(0.0))
                val end = if (horizontal) Offset(barX(0.0), plot.bottom) else Offset(plot.right, y(0.0))
                drawLine(o.colors.textDisabled, start, end, o.dp(1.5f))
            }
        }
    }, layers = layers, plot = plot)
}

private fun axisCaptions(
    o: PlotOptions, plot: Rect, points: List<PlotPoint>, ticks: List<Double>, xExtent: ClosedFloatingPointRange<Double>,
    count: Int, horizontal: Boolean, numericX: Boolean,
): List<ChartCaption> = buildList {
    fun axis(label: String, x: Float, y: Float, alignRight: Boolean = false) {
        if (label.isNotEmpty()) add(ChartCaption(label, Offset(x, y), size = IslandChartStyle.axisText.value,
            weight = FontWeight.SemiBold, alignRight = alignRight, atBaseline = true, maxWidth = x.takeIf { alignRight }))
    }
    val tickMax = if (horizontal) 10 else ((plot.left - o.dp(10f)) / o.dp(11f)).toInt()
    for (tick in ticks) {
        val ratio = fraction(tick, ticks.first(), ticks.last())
        val raw = o.format(tick)
        if (horizontal) {
            axis(shortChartLabel(raw, 10), plot.left + plot.width * ratio, plot.bottom + o.dp(23f))
        } else if (raw.codePointCount(0, raw.length) <= tickMax || tickMax > 1) {
            val label = if (raw.codePointCount(0, raw.length) <= tickMax) raw else shortChartLabel(raw, tickMax - 1)
            axis(label, plot.left - o.dp(10f), plot.bottom - plot.height * ratio + o.dp(4f), alignRight = true)
        }
    }
    if (numericX) {
        for (index in 0..4) {
            val t = index / 4.0
            val value = xExtent.start * (1 - t) + xExtent.endInclusive * t
            axis(shortChartLabel(o.formatX(value), 10), plot.left + plot.width * t.toFloat(), plot.bottom + o.dp(24f))
        }
    } else {
        val labelLimit = if (horizontal) ((plot.left - o.dp(12f)) / o.dp(11f)).toInt() - 1 else 8
        if (labelLimit <= 0) return@buildList
        val spacing = if (horizontal) plot.height / o.dp(30f) else plot.width / o.dp(70f)
        val step = kotlin.math.ceil(count.toDouble() / spacing.toInt().coerceAtLeast(2)).toInt().coerceAtLeast(1)
        val firstNames = points.groupBy { it.event.dataIndex }
        for (index in 0 until count step step) {
            val label = shortChartLabel(o.categories.getOrNull(index) ?: firstNames[index]?.firstOrNull()?.event?.name
                ?: (index + 1).toString(), labelLimit)
            val t = (index + 0.5f) / count
            if (horizontal) axis(label, plot.left - o.dp(12f), plot.top + plot.height * t + o.dp(4f), alignRight = true)
            else axis(label, plot.left + plot.width * t, plot.bottom + o.dp(24f))
        }
    }
}

private fun sectors(points: List<PlotPoint>, o: PlotOptions): PlotScene {
    val center = o.center
    val radius = o.radius
    val total = points.sumOf { it.value }
    val max = points.maxOfOrNull { it.value } ?: 1.0
    if (total <= 0 || !total.isFinite()) return PlotScene(emptyList())
    var start = -90f
    val marks = points.map { p ->
        val angle = if (o.type == ChartType.Rose) 360f / points.size else (p.value / total * 360).toFloat()
        val outside = if (o.type == ChartType.Rose) radius * (0.24f + 0.76f * (p.value / max).toFloat()) else radius
        val inner = if (o.type == ChartType.Ring) radius * 0.61f else 0f
        val a = start
        start += angle
        val tip = polar(center, (outside + inner) / 2, a + angle / 2)
        ChartMark(p, tip, { pos ->
            val distance = (pos - center).getDistance()
            distance in inner..outside && sweepDistance(angular(pos, center), a) <= angle
        }, { alpha ->
            if (inner > 0f) {
                val mid = (outside + inner) / 2
                drawArc(p.color.copy(alpha = alpha), a, angle, false, center - Offset(mid, mid), Size(mid * 2, mid * 2),
                    style = Stroke(outside - inner))
            } else drawArc(p.color.copy(alpha = alpha), a, angle, true, center - Offset(outside, outside), Size(outside * 2, outside * 2))
        })
    }
    val captions = if (o.labels) marks.map { ChartCaption(it.point.event.name, it.center, Color.White) } else emptyList()
    return PlotScene(marks, captions + if (o.type == ChartType.Ring) listOf(ChartCaption(o.format(total), center, size = 16f)) else emptyList())
}

private fun radar(points: List<PlotPoint>, o: PlotOptions): PlotScene {
    val count = ((points.maxOfOrNull { it.event.dataIndex } ?: 0) + 1).coerceAtLeast(3)
    val center = o.center
    val radius = o.radius
    val a = o.min ?: 0.0
    val b = (o.max ?: maxOf(1.0, points.maxOfOrNull { it.value } ?: 1.0)).coerceAtLeast(a + 0.001)
    fun ray(index: Int, r: Float) = polar(center, r, 360f * index / count - 90)
    fun outline(coords: List<Offset>) = Path().apply {
        if (coords.isNotEmpty()) { moveTo(coords.first().x, coords.first().y); coords.drop(1).forEach { lineTo(it.x, it.y) }; close() }
    }
    val groups = points.groupBy { it.event.seriesIndex }
    val layers = groups.map { (index, group) ->
        val coords = (0 until count).map { i -> ray(i, radius * fraction(group.firstOrNull { it.event.dataIndex == i }?.value ?: a, a, b)) }
        val path = outline(coords)
        val draw: DrawScope.(Float) -> Unit = { alpha ->
            drawPath(path, group.first().color.copy(alpha = 0.25f * alpha))
            drawPath(path, group.first().color.copy(alpha = alpha), style = Stroke(o.dp(2f)))
        }
        index to draw
    }
    val marks = points.map { p ->
        val tip = ray(p.event.dataIndex, radius * fraction(p.value, a, b))
        ChartMark(p, tip, { (it - tip).getDistance() < o.dp(15f) }, { alpha -> drawCircle(p.color.copy(alpha = alpha), o.dp(4f), tip) })
    }
    val labels = points.distinctBy { it.event.dataIndex }.map { ChartCaption(it.event.name, ray(it.event.dataIndex, radius + o.dp(10f))) }
    return PlotScene(marks, labels, background = {
        if (o.axes) {
            for (tier in 1..4) drawPath(outline((0 until count).map { ray(it, radius * tier / 4) }), Color(0xFFDED5C7), style = Stroke(1f))
            for (i in 0 until count) drawLine(Color(0xFFDED5C7), center, ray(i, radius))
        }
    }, layers = layers, polarPlot = ChartPolarPlot(center, radius, count))
}

private fun gauge(points: List<PlotPoint>, o: PlotOptions): PlotScene {
    val dial = o.type == ChartType.Gauge
    val center = o.center
    val a = o.min ?: 0.0
    val b = (o.max ?: 100.0).coerceAtLeast(a + 0.001)
    val start = if (dial) 135f else -90f
    val available = if (dial) 270f else 360f
    val width = min(o.dp(14f), o.radius / (points.size + 1).coerceAtLeast(2))
    val selected = if (dial) points.take(1) else points.take(8)
    val marks = selected.mapIndexed { index, p ->
        val radius = (o.radius - index * width * 1.4f).coerceAtLeast(width)
        val sweep = available * fraction(p.value, a, b)
        val tip = polar(center, radius, start + sweep)
        ChartMark(p, tip, { position ->
            val gap = (position - center).getDistance()
            gap in (radius - width)..(radius + width) && sweepDistance(angular(position, center), start) <= available
        }, { alpha ->
            val topLeft = center - Offset(radius, radius)
            val size = Size(2 * radius, 2 * radius)
            drawArc(Color(0xFFE6E0D4), start, available, false, topLeft, size, style = Stroke(width, cap = StrokeCap.Round))
            drawArc(p.color.copy(alpha = alpha), start, sweep, false, topLeft, size, style = Stroke(width, cap = StrokeCap.Round))
            if (dial) {
                drawLine(p.color.copy(alpha = alpha), center, polar(center, radius - width, start + sweep), o.dp(3f), StrokeCap.Round)
                drawCircle(p.color.copy(alpha = alpha), o.dp(4f), center)
            }
        })
    }
    val caption = selected.firstOrNull()?.let { listOf(ChartCaption(o.format(it.value), center + Offset(0f, if (dial) o.dp(22f) else 0f), size = 18f)) }.orEmpty()
    return PlotScene(marks, caption)
}

private fun funnel(points: List<PlotPoint>, o: PlotOptions): PlotScene {
    val valid = points.filter { it.value >= 0 }
    val max = (valid.maxOfOrNull { it.value } ?: 1.0).coerceAtLeast(1e-9)
    val step = o.height * 0.8f / valid.size.coerceAtLeast(1)
    val marks = valid.mapIndexed { index, p ->
        val top = o.height * 0.10f + step * index
        val upper = o.width * (0.12f + 0.32f * (p.value / max).toFloat())
        val lower = o.width * (0.07f + 0.31f * ((valid.getOrNull(index + 1)?.value ?: p.value * 0.75) / max).toFloat())
        val middle = o.width / 2
        val path = Path().apply {
            moveTo(middle - upper, top); lineTo(middle + upper, top)
            lineTo(middle + lower, top + step - o.dp(2f)); lineTo(middle - lower, top + step - o.dp(2f)); close()
        }
        ChartMark(p, Offset(middle, top + step / 2), { pos ->
            val f = (pos.y - top) / step
            f in 0f..1f && kotlin.math.abs(pos.x - middle) <= upper + (lower - upper) * f
        }, { alpha -> drawPath(path, p.color.copy(alpha = alpha)) })
    }
    return PlotScene(marks, if (o.labels) marks.map { ChartCaption(it.point.event.name, it.center, Color.White) } else emptyList())
}

private fun words(points: List<PlotPoint>, o: PlotOptions): PlotScene {
    val words = layoutChartWords(points, o.width / o.density, o.height / o.density, o.wordFontScale)
    val marks = words.map { word ->
        val bounds = word.bounds.scaleChartRect(o.density)
        ChartMark(word.point, bounds.center, bounds::contains, {})
    }
    val captions = words.zip(marks).map { (word, mark) ->
        ChartCaption(word.label, mark.center, word.point.color, word.fontSize, FontWeight.ExtraBold,
            maxWidth = o.dp(word.bounds.width), markKey = word.point.key)
    }
    return PlotScene(marks, captions)
}

private fun mapScene(points: List<PlotPoint>, o: PlotOptions): PlotScene {
    val regions = o.regions.map { it.copy(polygons = it.polygons.filter { polygon ->
        polygon.size >= 3 && polygon.all { (x, y) -> x.isFinite() && y.isFinite() }
    }) }.filter { it.polygons.isNotEmpty() }
    val coords = regions.flatMap { it.polygons.flatten() }
    if (coords.isEmpty()) return PlotScene(emptyList())
    val minX = coords.minOf { it.first }
    val maxX = coords.maxOf { it.first }
    val minY = coords.minOf { it.second }
    val maxY = coords.maxOf { it.second }
    val scale = min(o.width * 0.88 / (maxX - minX).coerceAtLeast(1e-9), o.height * 0.88 / (maxY - minY).coerceAtLeast(1e-9))
    val maps = regions.map { region ->
        val polygons = region.polygons.map { points -> points.map { (x, y) ->
            o.center + Offset(((x - (minX + maxX) / 2) * scale).toFloat(), (((maxY + minY) / 2 - y) * scale).toFloat())
        } }
        val path = Path().apply {
            fillType = PathFillType.EvenOdd
            polygons.forEach { vertices ->
                moveTo(vertices.first().x, vertices.first().y); vertices.drop(1).forEach { lineTo(it.x, it.y) }; close()
            }
        }
        Triple(region, polygons, path)
    }
    val marks = maps.mapNotNull { (region, polygons, path) ->
        val p = points.firstOrNull { it.event.name == region.name } ?: return@mapNotNull null
        val vertices = polygons.first()
        val tip = Offset(vertices.map { it.x }.average().toFloat(), vertices.map { it.y }.average().toFloat())
        ChartMark(p, tip, { position ->
            polygons.count { ring ->
                ring.indices.count { i ->
                    val a = ring[i]
                    val b = ring[(i + 1) % ring.size]
                    (a.y > position.y) != (b.y > position.y) &&
                        position.x < (b.x - a.x) * (position.y - a.y) / (b.y - a.y) + a.x
                } % 2 == 1
            } % 2 == 1
        }, { alpha -> drawPath(path, p.color.copy(alpha = alpha)); drawPath(path, Color.White, style = Stroke(o.dp(1f))) })
    }
    return PlotScene(marks, if (o.labels) marks.map { ChartCaption(it.point.event.name, it.center, Color.White) } else emptyList(),
        background = { maps.forEach { drawPath(it.third, Color(0xFFE6DFD2)); drawPath(it.third, Color.White, style = Stroke(o.dp(1f))) } })
}
