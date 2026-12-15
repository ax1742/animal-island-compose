package io.github.animalisland.compose.uikit.date_picker

import org.junit.Assert.*
import org.junit.Test

class DateSessionTest {
    private val today = IslandDate(2026, 8, 10)
    private val mode = DatePickerMode.Date
    private val allow: (IslandDate) -> Boolean = { false }

    @Test fun draftAndCommittedValuesStaySeparateAcrossCancelAndReopen() {
        val original = DatePickerValue(today, today.shiftDays(5))
        val opened = DateSession.start(original, today, true, mode)
        assertNull(opened.draft)
        val single = opened.choose(today.shiftDays(-2), true, mode, allow)
        assertEquals("08-08 ~ …", dateLabel(single.draft, true, "MM-DD", "…"))
        assertNull(confirmDate(single.draft, true, allow))
        val changed = single.choose(today, true, mode, allow)
        assertEquals("08-08 ~ 08-10", dateLabel(confirmDate(changed.draft, true, allow), true, "MM-DD", "…"))
        assertEquals(opened, DateSession.start(original, today, true, mode))
        assertEquals("08-10 ~ 08-15", dateLabel(original, true, "MM-DD", "…"))
    }

    @Test fun drillDownNavigatesBeforeCommitting() {
        val years = DateSession(today, DatePanel.Years)
        val months = years.choose(IslandDate(2024, 8, 1), false, mode, allow)
        assertEquals(DatePanel.Months, months.panel)
        val days = months.choose(IslandDate(2024, 2, 1), false, mode, allow)
        assertEquals(DatePanel.Days, days.panel)
        assertNull(days.draft)
        assertEquals(2020, years.decade)
        assertEquals(2030, years.page(1).decade)
        assertEquals(IslandDate(2024, 2, 29), days.move(28).cursor)
        val month = months.choose(IslandDate(2024, 2, 1), false, DatePickerMode.Month, allow)
        assertEquals(IslandDate(2024, 2, 1), month.draft?.start)
    }

    @Test fun gridBoundariesAndAdjacentMonths() {
        val sunday = monthGrid(IslandDate(2024, 9, 15))
        assertEquals(42, sunday.size)
        assertEquals(IslandDate(2024, 9, 1), sunday.first())
        assertEquals(IslandDate(2024, 10, 12), sunday.last())
        val leap = monthGrid(IslandDate(2024, 2, 1))
        assertEquals(IslandDate(2024, 1, 28), leap.first())
        assertEquals(IslandDate(2024, 2, 29), leap[32])
        assertNull(monthGrid(IslandDate(1,1,1)).first())
        val max = IslandDate(9999,12,31)
        assertNull(monthGrid(max).last())
        assertEquals(listOf(11,12), visibleMonths(max,true).map { it.month })
        assertEquals(listOf(12), visibleMonths(max,false).map { it.month })
    }

    @Test fun formatsWeekdayLiteralsAndMidnight() {
        assertEquals("Mon, 2026/08/10 00:00", today.format("ddd, YYYY/MM/DD HH:mm"))
        assertEquals("Monday D 26-8-10", today.format("dddd [D] YY-M-D"))
    }

    @Test fun savedSelectionRoundTripsIncludingClearedAndExtremeYears() {
        for (value in listOf(null, DatePickerValue(today), DatePickerValue(IslandDate(1,1,1),IslandDate(9999,12,31)))) {
            assertEquals(value, decodeDates(encodeDates(value)))
        }
    }
}
