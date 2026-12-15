package io.github.animalisland.compose.uikit.date_picker

internal fun daysInMonth(year: Int, month: Int): Int {
    require(year in 1..9999 && month in 1..12)
    return when (month) {
        2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
}

internal fun IslandDate.shiftMonths(delta: Int): IslandDate {
    val index = ((year - 1).toLong() * 12 + month - 1 + delta).coerceIn(0L, 9999L * 12 - 1)
    val nextYear = (index / 12 + 1).toInt()
    val nextMonth = (index % 12 + 1).toInt()
    return IslandDate(nextYear, nextMonth, minOf(day, daysInMonth(nextYear, nextMonth)))
}

// Proleptic Gregorian days before January 1; independent of device zone and locale.
private fun daysBeforeYear(year: Int): Int {
    val prior = year - 1
    return prior * 365 + prior / 4 - prior / 100 + prior / 400
}

private fun IslandDate.ordinal(): Int = daysBeforeYear(year) +
    (1 until month).sumOf { daysInMonth(year, it) } + day - 1

internal fun IslandDate.shiftDays(delta: Int): IslandDate {
    val target = (ordinal().toLong() + delta).coerceIn(0L, daysBeforeYear(10000).toLong() - 1).toInt()
    var low = 1
    var high = 9999
    while (low < high) {
        val middle = (low + high + 1) / 2
        if (daysBeforeYear(middle) <= target) low = middle else high = middle - 1
    }
    var remainder = target - daysBeforeYear(low)
    var month = 1
    while (remainder >= daysInMonth(low, month)) {
        remainder -= daysInMonth(low, month)
        month++
    }
    return IslandDate(low, month, remainder + 1)
}

internal fun IslandDate.firstWeekday(): Int = (IslandDate(year, month, 1).ordinal() + 1) % 7

internal fun pickDate(
    draft: DatePickerValue?,
    date: IslandDate,
    range: Boolean,
    picker: DatePickerMode,
    disabledDate: (IslandDate) -> Boolean,
): DatePickerValue? {
    val picked = if (!range && picker == DatePickerMode.Month) date.copy(day = 1) else date
    if (disabledDate(picked)) return draft
    if (!range) return DatePickerValue(picked)
    return if (draft == null || picked < draft.start) DatePickerValue(picked)
    else DatePickerValue(draft.start, picked)
}

internal fun confirmDate(
    draft: DatePickerValue?,
    range: Boolean,
    disabledDate: (IslandDate) -> Boolean,
): DatePickerValue? {
    if (draft == null || disabledDate(draft.start)) return null
    val end = draft.end
    if (range && (end == null || end < draft.start)) return null
    if (end != null && disabledDate(end)) return null
    return draft
}

internal fun previewRange(draft: DatePickerValue?, hovered: IslandDate?): DatePickerValue? {
    if (draft == null || draft.end != null || hovered == null) return draft
    return DatePickerValue(minOf(draft.start, hovered), maxOf(draft.start, hovered))
}
