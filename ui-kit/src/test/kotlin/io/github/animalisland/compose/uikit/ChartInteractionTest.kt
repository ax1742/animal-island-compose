package io.github.animalisland.compose.uikit

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import io.github.animalisland.compose.uikit.chart.ChartDataEvent
import io.github.animalisland.compose.uikit.chart.ChartMark
import io.github.animalisland.compose.uikit.chart.ChartPoint
import io.github.animalisland.compose.uikit.chart.ChartPolarPlot
import io.github.animalisland.compose.uikit.chart.ChartType
import io.github.animalisland.compose.uikit.chart.PlotPoint
import io.github.animalisland.compose.uikit.chart.PlotScene
import io.github.animalisland.compose.uikit.chart.chartTooltipOffset
import io.github.animalisland.compose.uikit.chart.directMark
import io.github.animalisland.compose.uikit.chart.hoverMark
import io.github.animalisland.compose.uikit.chart.identity
import io.github.animalisland.compose.uikit.chart.relatedMarks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class ChartInteractionTest {
    @Test
    fun emptyPlotClickDoesNotActivateTheNearestCategory() {
        val first = mark(ChartType.Column, 0, 0, Offset(25f, 20f), axis = 30f)
        val second = mark(ChartType.Column, 1, 0, Offset(35f, 70f), axis = 30f)
        val scene = PlotScene(listOf(first, second), plot = Rect(0f, 0f, 100f, 100f))
        val empty = Offset(29f, 58f)
        assertNull(scene.directMark(empty))
        assertSame(second, scene.hoverMark(empty, shared = true, proximityPx = 8f))
        assertSame(first, scene.directMark(first.center))
        assertNull(scene.hoverMark(empty, shared = false, proximityPx = 8f))
        assertNull(scene.hoverMark(Offset(-1f, 30f), shared = true, proximityPx = 8f))
    }

    @Test
    fun horizontalBarsChooseTheNearestRow() {
        val top = mark(ChartType.Bar, 0, 0, Offset(18f, 21f), axis = 20f)
        val bottom = mark(ChartType.Bar, 0, 1, Offset(94f, 62f), axis = 60f)
        val scene = PlotScene(listOf(top, bottom), plot = Rect(0f, 0f, 100f, 100f))
        assertSame(top, scene.hoverMark(Offset(95f, 24f), shared = true, proximityPx = 8f))
    }

    @Test
    fun radarHoverFollowsTheAxisEvenWhenItsValueIsNearZero() {
        val north = mark(ChartType.Radar, 0, 0, Offset(50f, 48f))
        val west = mark(ChartType.Radar, 0, 3, Offset(13f, 50f))
        val scene = PlotScene(listOf(north, west), polarPlot = ChartPolarPlot(Offset(50f, 50f), 44f, 4))
        assertSame(north, scene.hoverMark(Offset(47f, 8f), shared = true, proximityPx = 12f))
        assertNull(scene.hoverMark(Offset(50f, 3f), shared = true, proximityPx = 12f))
    }

    @Test
    fun timeComparisonUsesTimestampsAcrossDifferentOriginalIndices() {
        val active = mark(ChartType.Time, 0, 1, Offset(18f, 21f), x = 20.0)
        val sameIndexOtherTime = mark(ChartType.Time, 1, 1, Offset(94f, 62f), x = 17.0)
        val sameTimeOtherIndex = mark(ChartType.Time, 1, 3, Offset(18f, 65f), x = 20.0)
        val plot = PlotScene(listOf(active, sameIndexOtherTime, sameTimeOtherIndex))
        assertEquals(listOf(active, sameTimeOtherIndex), plot.relatedMarks(active, shared = true))
        assertEquals(listOf(active), plot.relatedMarks(active, shared = false))
    }

    @Test
    fun selectionSurvivesAValueChangeAndDistinguishesReplacementNames() {
        val original = mark(ChartType.Line, 0, 1, Offset.Zero).point
        val refreshed = original.copy(event = original.event.copy(value = 2.0))
        val replacement = original.copy(event = original.event.copy(name = "Different"))
        assertEquals(original.identity, refreshed.identity)
        assertNotEquals(original.identity, replacement.identity)
    }

    @Test
    fun measuredTooltipAvoidsTheBottomRightEdge() {
        val position = chartTooltipOffset(Offset(310f, 170f), IntSize(320, 180), IntSize(150, 100), 8, 16)
        assertEquals(IntOffset(144, 54), position)
    }

    @Test
    fun viewportClampRemainsValidWhenThePanelFillsTheWidth() {
        val position = chartTooltipOffset(Offset(2f, 2f), IntSize(100, 60), IntSize(100, 50), 8, 16)
        assertEquals(IntOffset(0, 5), position)
    }

    private fun mark(type: ChartType, series: Int, index: Int, center: Offset, axis: Float? = null, x: Double = index.toDouble()): ChartMark {
        val event = ChartDataEvent(type, series, index, "Series $series", "Data $index", 1.0, ChartPoint(1.0))
        return ChartMark(PlotPoint(event, x, Color.Green, 1.0), center,
            hit = { (it - center).getDistanceSquared() <= 16f }, draw = {}, axis = axis)
    }
}
