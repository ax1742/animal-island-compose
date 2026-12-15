package io.github.animalisland.compose.uikit

import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.tokens.ButtonType
import io.github.animalisland.compose.tokens.ControlInteraction
import io.github.animalisland.compose.tokens.IslandButtonStyles
import io.github.animalisland.compose.tokens.IslandThemes
import io.github.animalisland.compose.uikit.calendar.CalendarEvent
import io.github.animalisland.compose.uikit.calendar.layoutCalendar
import io.github.animalisland.compose.uikit.chart.ChartCandle
import io.github.animalisland.compose.uikit.chart.ChartPoint
import io.github.animalisland.compose.uikit.chart.ChartSeries
import io.github.animalisland.compose.uikit.chart.ChartType
import io.github.animalisland.compose.uikit.chart.normalizeChart
import io.github.animalisland.compose.uikit.count_up.formatCount
import io.github.animalisland.compose.uikit.countdown.splitCountdown
import io.github.animalisland.compose.uikit.date_picker.IslandDate
import io.github.animalisland.compose.uikit.pagination.paginationPages
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ComponentBehaviorTest {
    @Test
    fun ghostPrimaryButtonShowsHardShadowOnlyDuringInteraction() {
        val tokens = IslandThemes.Default
        for (danger in listOf(false, true)) {
            val states = ControlInteraction.entries.associateWith { interaction ->
                IslandButtonStyles.resolve(tokens, ButtonType.Primary, interaction,
                    danger = danger, ghost = true, disabled = false, loading = false)
            }
            val rest = states.getValue(ControlInteraction.Rest)
            val hover = states.getValue(ControlInteraction.Hover)
            val pressed = states.getValue(ControlInteraction.Pressed)
            assertEquals(0f, rest.shadow.color.alpha)
            assertEquals(6.dp, hover.shadow.offsetY)
            assertEquals(1.dp, pressed.shadow.offsetY)
            assertEquals(0.dp, pressed.shadow.blur)
            assertEquals(2.dp, pressed.offsetY)
            assertTrue(pressed.shadow.color.alpha > 0f)
            if (danger) assertEquals(tokens.colors.error.active, pressed.shadow.color)
        }
    }

    @Test
    fun paginationRetainsBoundaryPagesAndSeparateEllipses() {
        assertEquals(listOf(1, null, 7, 8, 9, null, 20), paginationPages(8, 20))
        assertEquals(listOf(1, 2, null, 20), paginationPages(1, 20))
        assertEquals((1..7).toList(), paginationPages(1, 7))
    }

    @Test
    fun calendarKeepsCrossWeekEventsContinuousAndCountsOverflow() {
        val days = (1..14).map { IslandDate(2026, 12, it) }
        val spans = CalendarEvent("Cross-week", days[5], days[8])
        val layout = layoutCalendar(days, listOf(spans, CalendarEvent("Second", days[6]), CalendarEvent("Third", days[6])))
        val pieces = layout.segments.filter { it.event == spans }
        assertEquals(listOf(5..6, 7..8), pieces.map { it.from..it.to })
        assertEquals(listOf(false, true), pieces.map { it.continued })
        assertEquals(1, layout.hidden[6])
        assertEquals(0, layout.hidden[7])
    }

    @Test
    fun countdownKeepsTotalHoursWithoutDayToken() {
        assertEquals("25", splitCountdown(90_061, false)["HH"])
        assertEquals(mapOf("DD" to "01", "HH" to "01", "mm" to "01", "ss" to "01"), splitCountdown(90_061, true))
    }

    @Test
    fun countFormattingPreservesTheSignAndRequestedSeparators() {
        assertEquals("-12 345,90", formatCount(-12345.9, 2, ",", " "))
        assertEquals("1__000", formatCount(1000.0, 0, ".", "__"))
    }

    @Test
    fun chartSkipsMissingAndInvalidValuesWithoutReindexingOriginalData() {
        val rows = listOf(ChartSeries("Source", listOf(ChartPoint(1.0), null, ChartPoint(Double.NaN), ChartPoint(5.0))))
        val result = normalizeChart(ChartType.Column, rows, listOf("A", "B", "C", "D"), emptyList())
        assertEquals(listOf(0, 3), result.map { it.event.dataIndex })
        assertEquals(listOf("A", "D"), result.map { it.event.name })
        assertTrue(normalizeChart(ChartType.Candle,
            listOf(ChartSeries("Invalid", listOf(ChartCandle(8.0, 9.0, 11.0, 21.0)))), emptyList(), emptyList()).isEmpty())
    }
}
