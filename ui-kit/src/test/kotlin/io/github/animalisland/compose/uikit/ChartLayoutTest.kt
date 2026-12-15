package io.github.animalisland.compose.uikit

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import io.github.animalisland.compose.uikit.chart.ChartPoint
import io.github.animalisland.compose.uikit.chart.ChartSeries
import io.github.animalisland.compose.uikit.chart.ChartType
import io.github.animalisland.compose.uikit.chart.PlotOptions
import io.github.animalisland.compose.uikit.chart.chartPlotBounds
import io.github.animalisland.compose.uikit.chart.chartScene
import io.github.animalisland.compose.uikit.chart.chartTicks
import io.github.animalisland.compose.uikit.chart.formatChartNumber
import io.github.animalisland.compose.uikit.chart.layoutChartWords
import io.github.animalisland.compose.uikit.chart.normalizeChart
import io.github.animalisland.compose.uikit.chart.shortChartLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChartLayoutTest {
    private val names = listOf("North 北区", "South 南区", "East 东区", "West 西区")
    private val rows = listOf(
        ChartSeries("Island 岛屿", listOf(65.0, 40.0, 26.0, 19.0).map { ChartPoint(it) }),
        ChartSeries("Harbor 港口", listOf(28.0, -18.0, 61.0, 43.0).map { ChartPoint(it) }),
    )

    @Test
    fun readableTicksCoverTheDataAndKeepAnExplicitBoundary() {
        assertEquals(listOf(-25.0, 0.0, 25.0, 50.0, 75.0), chartTicks(listOf(-18.0, 65.0), null, null))
        assertEquals(listOf(5.0, 10.0, 20.0, 30.0, 40.0), chartTicks(listOf(15.0, 37.0), 5.0, null))
        assertEquals(listOf(0.0, 10.0, 20.0, 30.0, 37.0), chartTicks(listOf(15.0, 80.0), null, 37.0))
        assertEquals(listOf(5.0, 12.5, 20.0, 27.5, 35.0), chartTicks(listOf(8.0), 5.0, 35.0))
        assertEquals(listOf(0.0, 0.25, 0.5, 0.75, 1.0), chartTicks(listOf(0.0), null, null))
        val extreme = chartTicks(listOf(-Double.MAX_VALUE, Double.MAX_VALUE), null, null)
        assertTrue(extreme.all(Double::isFinite) && extreme.zipWithNext().all { (a, b) -> a < b })
        assertEquals(-Double.MAX_VALUE, extreme.first(), 0.0)
        assertEquals(Double.MAX_VALUE, extreme.last(), 0.0)
    }

    @Test
    fun narrowPlotsScaleSideMarginsAndKeepWidthForData() {
        assertEquals(Rect(62f, 28f, 288f, 256f), chartPlotBounds(312f, 300f, horizontal = false))
        val narrow = chartPlotBounds(70f, 180f, horizontal = true)
        assertEquals(22.5f, narrow.left, 0.001f)
        assertEquals(64f, narrow.right, 0.001f)
        assertTrue(narrow.width > 0 && narrow.height > 0)
    }

    @Test
    fun categoryAxisKeepsEmptySlotsAndUsesSourceLabelPositions() {
        val series = listOf(ChartSeries("Island", listOf(ChartPoint(65.0), null, ChartPoint(-18.0))))
        val points = normalizeChart(ChartType.Column, series, names, emptyList())
        val scene = chartScene(points, series, options(ChartType.Column))
        assertEquals(listOf("-25", "0", "25", "50", "75", "North 北区", "East 东区"), scene.captions.map { it.label })
        assertEquals(Offset(52f, 260f), scene.captions.first().at)
        assertEquals(Offset(90.25f, 280f), scene.captions[5].at)
        assertEquals(listOf(90.25f, 203.25f), scene.marks.map { it.center.x })
        assertTrue(scene.captions.first().alignRight && scene.captions.all { it.atBaseline })
    }

    @Test
    fun stackedBarsUseSeparateNegativeAndPositiveSumsForTheScale() {
        val items = listOf(47.0, 52.0, -18.0, -26.0).mapIndexed { index, value ->
            ChartSeries("Series $index", listOf(ChartPoint(value)))
        }
        val options = options(ChartType.Bar).copy(stacked = true)
        val scene = chartScene(normalizeChart(ChartType.Bar, items, names, emptyList()), items, options)
        assertEquals(listOf("-50", "0", "50", "100"), scene.captions.take(4).map { it.label })
        assertTrue(scene.marks[1].center.x > scene.marks[0].center.x)
        assertTrue(scene.marks[3].center.x < scene.marks[2].center.x)
    }

    @Test
    fun wordLayoutIsDeterministicAndUsesTheReferenceSpiral() {
        val points = normalizeChart(ChartType.Word, rows, names, emptyList())
        val words = layoutChartWords(points, width = 312f, height = 300f)
        assertEquals(names, words.map { it.label })
        assertEquals(Offset(156f, 150f), words.first().bounds.center)
        assertEquals(44f, words.first().fontSize, 0.001f)
        assertEquals(words, layoutChartWords(points, 312f, 300f))
        val reference = layoutChartWords(points, 328f, 300f)
        assertEquals(157.9369f, reference[1].bounds.center.x, 0.01f)
        assertEquals(212.2223f, reference[1].bounds.center.y, 0.01f)
        assertEquals(37.5339f, reference[1].fontSize, 0.01f)
        assertEquals(90.6147f, reference[2].bounds.center.y, 0.01f)
        assertEquals(41.6174f, reference[3].bounds.center.y, 0.01f)
        for ((index, word) in words.withIndex()) {
            assertFalse(words.take(index).any { word.bounds.overlaps(it.bounds) })
            assertTrue(word.bounds.left >= 10f && word.bounds.right <= 302f)
            assertTrue(word.bounds.top >= 10f && word.bounds.bottom <= 290f)
        }
        assertTrue(layoutChartWords(points, 188f, 180f, fontScale = 1.5f).all { it.bounds.right <= 178f })
    }

    @Test
    fun labelsKeepUnicodeCharactersAndUseCompactChineseValues() {
        assertEquals("北🐚…", shortChartLabel("北🐚岛", 2))
        assertEquals("9,999.98", formatChartNumber(9999.98))
        assertEquals("1.23万", formatChartNumber(12_345.0))
        assertEquals("-1.23亿", formatChartNumber(-123_456_789.0))
    }

    private fun options(type: ChartType) = PlotOptions(type, 312f, 300f, 1f, stacked = false,
        smooth = true, axes = true, labels = false, min = null, max = null, regions = emptyList(),
        format = ::formatChartNumber, formatX = ::formatChartNumber, categories = names)
}
