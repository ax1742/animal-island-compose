package io.github.animalisland.compose.uikit.date_picker

import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.motion.islandAction
import io.github.animalisland.compose.tokens.InputStatus
import io.github.animalisland.compose.tokens.IslandPickerStyles
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.internal.IslandInitialFocus
import io.github.animalisland.compose.uikit.internal.PickerSurface
import java.util.Calendar

data class IslandDate(val year: Int, val month: Int, val day: Int) : Comparable<IslandDate> {
    init {
        require(year in 1..9999 && month in 1..12 && day in 1..daysInMonth(year, month))
    }

    override fun compareTo(other: IslandDate): Int =
        compareValuesBy(this, other, IslandDate::year, IslandDate::month, IslandDate::day)

    fun format(pattern: String): String = DATE_MARKERS.replace(pattern) {
        when (it.value) {
            "d", "dd", "ddd", "dddd" -> {
                val weekday = (firstWeekday() + day - 1) % 7
                if (it.value.length == 1) weekday.toString()
                else WEEKDAYS[weekday].let { name -> if (it.value.length == 4) name else name.take(it.value.length) }
            }
            "HH", "mm", "ss" -> "00"
            "H", "m", "s" -> "0"
            "YYYY" -> year.toString().padStart(4, '0')
            "YY" -> (year % 100).toString().padStart(2, '0')
            "MM" -> month.toString().padStart(2, '0')
            "DD" -> day.toString().padStart(2, '0')
            "M" -> month.toString()
            "D" -> day.toString()
            else -> it.value.drop(1).dropLast(1)
        }
    }

    companion object {
        private val WEEKDAYS = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
        private val DATE_MARKERS = Regex("""\[[^\]]*]|YYYY|YY|MM|DD|M|D|dddd|ddd|dd|d|HH|mm|ss|H|m|s""")

        fun today(): IslandDate {
            val calendar = Calendar.getInstance()
            return IslandDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH))
        }
    }
}

data class DatePickerValue(val start: IslandDate, val end: IslandDate? = null)
enum class DatePickerMode { Date, Month }

@Composable
fun DatePicker(
    modifier: Modifier = Modifier,
    range: Boolean = false,
    picker: DatePickerMode = DatePickerMode.Date,
    value: DatePickerValue? = null,
    defaultValue: DatePickerValue? = null,
    controlled: Boolean = value != null,
    onChange: (DatePickerValue?) -> Unit = {},
    placeholder: String = "请选择日期",
    disabled: Boolean = false,
    allowClear: Boolean = false,
    size: IslandSize = IslandSize.Middle,
    status: InputStatus = InputStatus.Normal,
    format: String = if (picker == DatePickerMode.Month) "YYYY-MM" else "YYYY-MM-DD",
    disabledDate: (IslandDate) -> Boolean = { false },
    open: Boolean? = null,
    onOpenChange: (Boolean) -> Unit = {},
    showToday: Boolean = true,
) {
    val today = IslandDate.today()
    var stored by rememberSaveable { mutableStateOf(encodeDates(defaultValue)) }
    var internalOpen by rememberSaveable { mutableStateOf(false) }
    val current = if (controlled) value else remember(stored) { decodeDates(stored) }
    val active = (open ?: internalOpen) && !disabled
    // Capture the value on entry. A controlled parent can update it without wiping a live draft.
    var session by remember(active, range, picker) {
        mutableStateOf(DateSession.start(current, today, range, picker))
    }
    fun changeOpen(next: Boolean) {
        if (disabled || next == active) return
        if (open == null) internalOpen = next
        onOpenChange(next)
    }
    fun submit(next: DatePickerValue?) {
        if (!controlled) stored = encodeDates(next)
        onChange(next)
    }
    val shown = dateLabel(if (active) session.draft ?: current else current, range, format, placeholder)
    PickerSurface(modifier, shown, placeholder, active, disabled, size, status, allowClear && current != null,
        ::changeOpen, onClear = {
            session = session.copy(draft = null)
            submit(null)
        }) {
        DatePanelContent(active, session, current, picker, range, showToday, today, disabledDate,
            update = { if (active) session = it },
            dismiss = { changeOpen(false) },
            confirm = {
                if (active) {
                    confirmDate(session.draft, range, disabledDate)?.let(::submit)
                    changeOpen(false)
                }
            })
    }
}

internal fun encodeDates(value: DatePickerValue?): IntArray {
    fun encode(date: IslandDate?) = date?.let { it.year * 10000 + it.month * 100 + it.day } ?: 0
    return intArrayOf(encode(value?.start), encode(value?.end))
}

internal fun decodeDates(codes: IntArray): DatePickerValue? {
    fun decode(code: Int) = if (code == 0) null else IslandDate(code / 10000, code / 100 % 100, code % 100)
    return decode(codes[0])?.let { DatePickerValue(it, decode(codes[1])) }
}

@Composable
private fun DatePanelContent(
    active: Boolean, session: DateSession, current: DatePickerValue?, picker: DatePickerMode,
    range: Boolean, showToday: Boolean, today: IslandDate, disabled: (IslandDate) -> Boolean,
    update: (DateSession) -> Unit, dismiss: () -> Unit, confirm: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    IslandInitialFocus(active, focus)
    var hover by remember(session.panel, session.cursor, active) { mutableStateOf<IslandDate?>(null) }
    var keyboard by remember(active) { mutableStateOf(false) }
    fun choose(date: IslandDate) {
        hover = null
        update(session.choose(date, range, picker, disabled))
    }
    val cursor = session.cursor
    val selection = if (range) previewRange(session.draft, hover) ?: current else session.draft ?: current
    val styles = IslandPickerStyles
    val mode = session.panel
    val monthOnly = !range && picker == DatePickerMode.Month
    val gap = styles.columnGap
    BoxWithConstraints(Modifier.widthIn(max = if (range) styles.rangePanelWidth else styles.datePanelWidth)) {
        val dual = range && maxWidth >= styles.rangePanelWidth
        Column(Modifier.width(if (dual) styles.rangePanelWidth else styles.datePanelWidth)
            .verticalScroll(rememberScrollState()).focusRequester(focus)
            .onKeyEvent { event ->
                if (!active || event.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (event.key) {
                    Key.Escape -> dismiss()
                    Key.Enter, Key.NumPadEnter, Key.Spacebar, Key.DirectionCenter -> choose(cursor)
                    Key.DirectionLeft -> update(session.move(-1))
                    Key.DirectionRight -> update(session.move(1))
                    Key.DirectionUp -> update(session.move(if (mode == DatePanel.Days) -7 else -3))
                    Key.DirectionDown -> update(session.move(if (mode == DatePanel.Days) 7 else 3))
                    Key.PageUp -> update(session.page(-1))
                    Key.PageDown -> update(session.page(1))
                    else -> return@onKeyEvent false
                }
                keyboard = true
                true
            }.focusable(active), verticalArrangement = Arrangement.spacedBy(gap)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap)) {
                visibleMonths(cursor, dual).forEach { month ->
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        DateHeader(session, month, range, update)
                        if (mode == DatePanel.Days) {
                            DayGrid(month, selection, range, if (range) null else today,
                                if (keyboard) cursor else null, disabled, ::choose,
                                hover = { date, entered ->
                                    if (entered) hover = date else if (hover == date) hover = null
                                })
                        } else {
                            YearMonthGrid(session, selection?.start, monthOnly, keyboard, disabled, ::choose)
                        }
                    }
                }
            }
            if (mode == DatePanel.Days || (monthOnly && mode == DatePanel.Months)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap, Alignment.End)) {
                    if (showToday && !range) {
                        val target = if (monthOnly) today.copy(day = 1) else today
                        DateCell("今天", enabled = !disabled(target)) { choose(target) }
                    }
                    DateCell("确定", fill = islandTokens.picker.confirm, onClick = confirm)
                }
            }
        }
    }
}

@Composable
private fun DateHeader(session: DateSession, month: IslandDate, range: Boolean, update: (DateSession) -> Unit) {
    val mode = session.panel
    val title = when (mode) {
        DatePanel.Days -> month.format("YYYY年M月")
        DatePanel.Months -> "${month.year}年"
        DatePanel.Years -> "${session.decade.coerceAtLeast(1)} – ${session.decade + 9}年"
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        fun shift(delta: Int) = update(session.page(delta))
        val years = mode != DatePanel.Days
        if (!years) DateCell("«", label = "上一年") { shift(-12) }
        DateCell("‹", label = if (years) "前一页" else "上个月") { shift(-1) }
        if (range || mode == DatePanel.Years) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { DateCaption(title) }
        } else {
            DateCell(title, Modifier.weight(1f), label = "$title，选择年份") {
                update(session.copy(panel = DatePanel.Years))
            }
        }
        DateCell("›", label = if (years) "后一页" else "下个月") { shift(1) }
        if (!years) DateCell("»", label = "下一年") { shift(12) }
    }
}

@Composable
private fun DayGrid(
    month: IslandDate, selection: DatePickerValue?, range: Boolean, today: IslandDate?, cursor: IslandDate?,
    disabled: (IslandDate) -> Boolean, choose: (IslandDate) -> Unit, hover: (IslandDate, Boolean) -> Unit,
) {
    val tokens = islandTokens
    val days = remember(month) { monthGrid(month) }
    Row(Modifier.fillMaxWidth()) {
        for (day in "日一二三四五六") {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { DateCaption(day.toString()) }
        }
    }
    repeat(6) { row ->
        Row(Modifier.fillMaxWidth()) {
            repeat(7) { col ->
                val date = days[7 * row + col]
                if (date == null) Box(Modifier.weight(1f)) else {
                    val endpoint = date == selection?.start || (range && date == selection?.end)
                    val inside = range && selection != null && selection.end != null &&
                        date > selection.start && date < selection.end
                    val fill = when {
                        endpoint && range -> IslandPickerStyles.rangeEndpoint
                        endpoint -> tokens.colors.primary.normal
                        inside -> tokens.colors.primaryBackground
                        else -> Color.Transparent
                    }
                    val events = if (range) Modifier.pointerInput(date, hover) {
                        awaitPointerEventScope {
                            while (true) when (awaitPointerEvent().type) {
                                PointerEventType.Enter -> hover(date, true)
                                PointerEventType.Exit -> hover(date, false)
                            }
                        }
                    } else Modifier
                    DateCell(date.day.toString(), Modifier.weight(1f).then(events), endpoint,
                        !disabled(date), date.format("YYYY年M月D日"), fill,
                        outside = date.month != month.month, ring = date == cursor || date == today,
                        day = true) { choose(date) }
                }
            }
        }
    }
}

@Composable
private fun YearMonthGrid(
    session: DateSession, selected: IslandDate?, monthOnly: Boolean, keyboard: Boolean,
    disabled: (IslandDate) -> Boolean, choose: (IslandDate) -> Unit,
) {
    val yearMode = session.panel == DatePanel.Years
    repeat(4) { row ->
        Row(Modifier.fillMaxWidth()) {
            repeat(3) { col ->
                val index = row * 3 + col
                val year = if (yearMode) session.decade - 1 + index else session.cursor.year
                if (year !in 1..9999) Box(Modifier.weight(1f)) else {
                    val date = IslandDate(year, if (yearMode) session.cursor.month else index + 1, 1)
                    val picked = selected?.year == year && (yearMode || selected.month == date.month)
                    val focused = session.cursor.year == year && (yearMode || session.cursor.month == date.month)
                    DateCell(if (yearMode) "${year}年" else "${date.month}月", Modifier.weight(1f),
                        picked, enabled = yearMode || !monthOnly || !disabled(date),
                        ring = keyboard && focused) { choose(date) }
                }
            }
        }
    }
}

@Composable
private fun DateCaption(text: String) {
    BasicText(text, style = islandTokens.typography.style().copy(color = islandTokens.picker.heading))
}

@Composable
private fun DateCell(
    text: String, modifier: Modifier = Modifier, selected: Boolean = false, enabled: Boolean = true,
    label: String = text, fill: Color = if (selected) islandTokens.colors.primaryBackground else Color.Transparent,
    outside: Boolean = false, ring: Boolean = false, day: Boolean = false, onClick: () -> Unit,
) {
    val tokens = islandTokens
    val shape = if (day) CircleShape else RoundedCornerShape(8.dp)
    val color = when {
        !enabled -> tokens.picker.hint
        selected && day -> tokens.picker.selectedInk
        outside -> tokens.picker.heading
        else -> tokens.picker.item
    }
    Box(modifier.heightIn(min = IslandPickerStyles.dateCellSize)
        .widthIn(min = IslandPickerStyles.dateCellSize)
        .then(if (ring) Modifier.border(1.dp, tokens.colors.primary.normal, shape) else Modifier)
        .islandAction(shape, fill, enabled = enabled, onClick = onClick)
        .semantics { this.selected = selected; contentDescription = label }
        .padding(horizontal = if (day) 0.dp else 4.dp),
        contentAlignment = Alignment.Center) {
        BasicText(text, style = tokens.typography.style(weight = if (selected) FontWeight.Bold else FontWeight.Normal)
            .copy(color = color))
    }
}

@Preview
@Composable
fun DatePickerPreview() {
    DatePicker(defaultValue = DatePickerValue(IslandDate(2026, 12, 11)), allowClear = true)
}
