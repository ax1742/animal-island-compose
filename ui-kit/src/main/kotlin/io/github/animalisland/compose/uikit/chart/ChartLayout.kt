package io.github.animalisland.compose.uikit.chart

import androidx.compose.ui.geometry.Rect
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

internal fun chartExtent(values: List<Double>, min: Double? = null, max: Double? = null, zero: Boolean = true): ClosedFloatingPointRange<Double> {
    val first = if (zero) 0.0 else values.firstOrNull() ?: 0.0
    val low = min ?: minOf(first, values.minOrNull() ?: first)
    val high = max ?: maxOf(first, values.maxOrNull() ?: first)
    if (low < high) return low..high
    val padding = maxOf(1.0, abs(low) * 0.1)
    val expanded = low + padding
    return if (expanded.isFinite()) low..expanded else (low - padding)..low
}

internal fun chartTicks(values: List<Double>, min: Double?, max: Double?): List<Double> {
    val bounds = chartExtent(values.filter(Double::isFinite), min, max)
    val low = bounds.start
    val high = bounds.endInclusive
    fun equalTicks() = List(5) { i -> low * (1 - i / 4.0) + high * (i / 4.0) }.distinct()
    if (min != null && max != null) return equalTicks()

    val target = high / 4 - low / 4
    val magnitude = 10.0.pow(floor(log10(target)))
    if (magnitude <= 0 || !magnitude.isFinite()) return equalTicks()
    val step = (listOf(1.0, 2.0, 2.5, 5.0, 10.0).firstOrNull { it * magnitude >= target } ?: 10.0) * magnitude
    if (!step.isFinite() || step <= 0) return equalTicks()
    val start = if (min != null) ceil(low / step - 1e-9) else floor(low / step)
    val end = if (max != null) floor(high / step + 1e-9) else ceil(high / step)
    val tickPrecision = MathContext(12, RoundingMode.HALF_UP)
    val ticks = buildList {
        for (index in 0 until (end - start + 1).toInt().coerceIn(0, 8)) {
            val value = (start + index) * step
            if (value.isFinite()) add(BigDecimal.valueOf(value).round(tickPrecision).toDouble())
        }
        if (min != null && (firstOrNull() ?: Double.POSITIVE_INFINITY) > low + 1e-9) add(0, low)
        if (max != null && (lastOrNull() ?: Double.NEGATIVE_INFINITY) < high - 1e-9) add(high)
    }.distinct()
    val coversData = ticks.isNotEmpty() &&
        (min != null || ticks.first() <= low + 1e-9) &&
        (max != null || ticks.last() >= high - 1e-9)
    return if (coversData && ticks.size >= 2) ticks else equalTicks()
}

internal fun shortChartLabel(label: String, limit: Int = 9): String =
    if (label.codePointCount(0, label.length) > limit) label.substring(0, label.offsetByCodePoints(0, limit)) + "…" else label

internal fun formatChartNumber(value: Double): String {
    val units = listOf("", "万", "亿", "万亿")
    var group = 0
    var shown = value
    while (abs(value) >= 10_000 && abs(shown) >= 9_999.995 && group < units.lastIndex) {
        shown /= 10_000
        group++
    }
    return NumberFormat.getNumberInstance(Locale.CHINA).apply {
        maximumFractionDigits = 2
        roundingMode = RoundingMode.HALF_UP
    }.format(shown) + units[group]
}

/** Positions in CSS-sized coordinates. Convert to pixels at the canvas boundary. */
internal fun chartPlotBounds(width: Float, height: Float, horizontal: Boolean): Rect {
    val scale = minOf(1f, width / 280f)
    val left = (if (horizontal) 90f else 62f) * scale
    val right = width - 24f * scale
    return Rect(left, 28f, right, height - 44f)
}

internal data class ChartWord(val point: PlotPoint, val label: String, val fontSize: Float, val bounds: Rect)

internal fun layoutChartWords(points: List<PlotPoint>, width: Float, height: Float, fontScale: Float = 1f): List<ChartWord> {
    val placed = mutableListOf<ChartWord>()
    val maxValue = maxOf(1.0, points.maxOfOrNull { it.value } ?: 0.0)
    for (point in points.filter { it.value > 0 }.sortedByDescending { it.value }) {
        val label = shortChartLabel(point.event.name, 16)
        var units = 0.0
        var index = 0
        while (index < label.length) {
            val codePoint = label.codePointAt(index)
            units += if (codePoint > 127) 1.0 else 0.7
            index += Character.charCount(codePoint)
        }
        var font = minOf(44.0, 14 + sqrt(point.value / maxValue) * 30, (width - 30) / (maxOf(1.0, units) * fontScale))
        while (font >= 12) {
            val wordWidth = units * font * fontScale + 12
            val wordHeight = font * fontScale * 1.5
            val bounds = findWordBounds(width, height, wordWidth, wordHeight, placed)
            if (bounds != null) {
                placed += ChartWord(point, label, font.toFloat(), bounds)
                break
            }
            font -= 3
        }
    }
    return placed
}

private fun findWordBounds(width: Float, height: Float, w: Double, h: Double, placed: List<ChartWord>): Rect? {
    for (i in 0 until 1200) {
        val angle = i * 0.55
        val radius = 4.2 * sqrt(i.toDouble())
        val x = width / 2 + cos(angle) * radius * 2 - w / 2
        val y = height / 2 + sin(angle) * radius - h / 2
        if (x < 10 || x + w > width - 10 || y < 10 || y + h > height - 10) continue
        val bounds = Rect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat())
        if (placed.none { bounds.overlaps(it.bounds) }) return bounds
    }
    return null
}

internal fun Rect.scaleChartRect(scale: Float) = Rect(topLeft * scale, bottomRight * scale)
