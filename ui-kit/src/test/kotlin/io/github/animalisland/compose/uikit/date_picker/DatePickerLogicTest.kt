package io.github.animalisland.compose.uikit.date_picker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class DatePickerLogicTest {
    private val enabled: (IslandDate) -> Boolean = { false }

    @Test fun gregorianLeapYearsAndMonthEnds() {
        assertEquals(28, daysInMonth(1900, 2))
        assertEquals(29, daysInMonth(2000, 2))
        assertEquals(29, daysInMonth(2024, 2))
        assertEquals(IslandDate(2024, 2, 29), IslandDate(2024, 1, 31).shiftMonths(1))
        assertEquals(IslandDate(2023, 2, 28), IslandDate(2024, 2, 29).shiftMonths(-12))
        assertEquals(IslandDate(2025, 1, 31), IslandDate(2024, 12, 31).shiftMonths(1))
    }

    @Test fun navigationClampsAtSupportedYearsWithoutIntegerOverflow() {
        assertEquals(IslandDate(1, 1, 31), IslandDate(2024, 5, 31).shiftMonths(Int.MIN_VALUE))
        assertEquals(IslandDate(9999, 12, 31), IslandDate(2024, 5, 31).shiftMonths(Int.MAX_VALUE))
        assertEquals(IslandDate(1, 1, 1), IslandDate(2024, 5, 31).shiftDays(Int.MIN_VALUE))
        assertEquals(IslandDate(9999, 12, 31), IslandDate(2024, 5, 31).shiftDays(Int.MAX_VALUE))
        assertEquals(IslandDate(1, 1, 1), IslandDate(1, 1, 1).shiftDays(-1))
        assertEquals(IslandDate(9999, 12, 31), IslandDate(9999, 12, 31).shiftDays(1))
    }

    @Test fun dayNavigationUsesProlepticGregorianCalendar() {
        assertEquals(IslandDate(2024, 2, 29), IslandDate(2024, 3, 1).shiftDays(-1))
        assertEquals(IslandDate(1900, 3, 1), IslandDate(1900, 2, 28).shiftDays(1))
        assertEquals(IslandDate(1582, 10, 5), IslandDate(1582, 10, 4).shiftDays(1))
        assertEquals(IslandDate(2025, 1, 1), IslandDate(2024, 12, 31).shiftDays(1))
        assertEquals(1, IslandDate(1, 1, 20).firstWeekday())
        assertEquals(0, IslandDate(2024, 9, 25).firstWeekday())
        assertEquals(4, IslandDate(2024, 2, 29).firstWeekday())
    }

    @Test fun selectionIsDraftAndMonthSelectionNormalizesToFirstDay() {
        val date = IslandDate(2024, 5, 20)
        assertEquals(DatePickerValue(date), pickDate(null, date, false, DatePickerMode.Date, enabled))
        assertEquals(DatePickerValue(date.copy(day = 1)), pickDate(null, date, false, DatePickerMode.Month, enabled))
        assertNull(pickDate(null, date, false, DatePickerMode.Month) { it.day == 1 })
        assertEquals(DatePickerValue(date), pickDate(null, date, true, DatePickerMode.Month, enabled))
    }

    @Test fun rangeSelectionResetsEarlierStartAndReplacesEnd() {
        val start = IslandDate(2024, 5, 20)
        val draft = DatePickerValue(start)
        assertEquals(DatePickerValue(start, start), pickDate(draft, start, true, DatePickerMode.Date, enabled))
        val complete = DatePickerValue(start, start.shiftDays(5))
        assertEquals(DatePickerValue(start, start.shiftDays(3)), pickDate(complete, start.shiftDays(3), true, DatePickerMode.Date, enabled))
        assertEquals(DatePickerValue(start.shiftDays(-1)), pickDate(complete, start.shiftDays(-1), true, DatePickerMode.Date, enabled))
        assertSame(complete, pickDate(complete, start.shiftDays(8), true, DatePickerMode.Date) { true })
    }

    @Test fun confirmationRejectsMissingReversedOrNewlyDisabledEndpoints() {
        val start = IslandDate(2024, 5, 20)
        val draft = DatePickerValue(start)
        val complete = DatePickerValue(start, start.shiftDays(3))
        assertNull(confirmDate(null, false, enabled))
        assertNull(confirmDate(draft, true, enabled))
        assertNull(confirmDate(DatePickerValue(start, start.shiftDays(-1)), true, enabled))
        assertNull(confirmDate(complete, true) { it == start })
        assertNull(confirmDate(complete, true) { it == complete.end })
        assertSame(draft, confirmDate(draft, false, enabled))
        assertSame(complete, confirmDate(complete, true, enabled))
        assertEquals(DatePickerValue(start, start), confirmDate(DatePickerValue(start, start), true, enabled))
    }

    @Test fun hoverPreviewSortsEitherDirectionWithoutChangingDraft() {
        val start = IslandDate(2024, 5, 20)
        val draft = DatePickerValue(start)
        assertEquals(DatePickerValue(start.shiftDays(-2), start), previewRange(draft, start.shiftDays(-2)))
        assertEquals(DatePickerValue(start, start.shiftDays(2)), previewRange(draft, start.shiftDays(2)))
        assertEquals(DatePickerValue(start, start), previewRange(draft, start))
        assertNull(draft.end)
        assertSame(draft, previewRange(draft, null))
        assertNull(previewRange(null, start))
        val complete = DatePickerValue(start, start.shiftDays(3))
        assertSame(complete, previewRange(complete, start.shiftDays(9)))
    }
}
