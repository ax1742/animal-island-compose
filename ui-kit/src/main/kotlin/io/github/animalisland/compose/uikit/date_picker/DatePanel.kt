package io.github.animalisland.compose.uikit.date_picker

internal enum class DatePanel { Days, Months, Years }

internal data class DateSession(
    val cursor: IslandDate,
    val panel: DatePanel,
    val draft: DatePickerValue? = null,
) {
    val decade: Int get() = cursor.year / 10 * 10

    fun page(delta: Int) = copy(cursor = cursor.shiftMonths(delta * when (panel) {
        DatePanel.Days -> 1
        DatePanel.Months -> 12
        DatePanel.Years -> 120
    }))

    fun move(delta: Int) = copy(cursor = when (panel) {
        DatePanel.Days -> cursor.shiftDays(delta)
        DatePanel.Months -> cursor.shiftMonths(delta)
        DatePanel.Years -> cursor.shiftMonths(delta * 12)
    })

    fun choose(date: IslandDate, range: Boolean, picker: DatePickerMode, disabled: (IslandDate) -> Boolean): DateSession {
        if (panel == DatePanel.Years) return copy(cursor = date.copy(day = 1), panel = DatePanel.Months)
        if (panel == DatePanel.Months && (range || picker == DatePickerMode.Date)) {
            return copy(cursor = date.copy(day = 1), panel = DatePanel.Days)
        }
        val next = pickDate(draft, date, range, picker, disabled)
        return if (next === draft) this else copy(cursor = date, draft = next)
    }

    companion object {
        fun start(current: DatePickerValue?, today: IslandDate, range: Boolean, picker: DatePickerMode) =
            DateSession(current?.start ?: today,
                if (!range && picker == DatePickerMode.Month) DatePanel.Months else DatePanel.Days)
    }
}

// Pad only beyond the supported civil year range. Other spillover days remain selectable.
internal fun monthGrid(month: IslandDate): List<IslandDate?> {
    val first = month.copy(day = 1)
    val offset = first.firstWeekday()
    val count = daysInMonth(first.year, first.month)
    return List(42) { index ->
        val day = index + 1 - offset
        when {
            day in 1..count -> first.copy(day = day)
            day < 1 && first.year == 1 && first.month == 1 -> null
            day > count && first.year == 9999 && first.month == 12 -> null
            else -> first.shiftDays(day - 1)
        }
    }
}

internal fun visibleMonths(cursor: IslandDate, dual: Boolean): List<IslandDate> {
    val month = cursor.copy(day = 1)
    if (!dual) return listOf(month)
    val next = month.shiftMonths(1)
    return if (next == month) listOf(month.shiftMonths(-1), month) else listOf(month, next)
}

internal fun dateLabel(value: DatePickerValue?, range: Boolean, format: String, placeholder: String): String {
    if (value == null) return ""
    val start = value.start.format(format)
    return if (!range) start else "$start ~ ${value.end?.format(format) ?: placeholder}"
}
