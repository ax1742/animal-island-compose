package io.github.animalisland.compose.uikit.calendar

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAction
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.date_picker.IslandDate
import java.util.Calendar as JavaCalendar
import java.util.GregorianCalendar
import java.util.TimeZone
import kotlin.math.floor

enum class CalendarColor(internal val fill: Long, internal val ink: Long) {
    Teal(0xFFCCEFE9, 0xFF226C60), Amber(0xFFFBEDBC, 0xFF8D5F20), Coral(0xFFFADDD5, 0xFF9E4E45),
    Green(0xFFDCEED0, 0xFF4A7441), Purple(0xFFEEE0FC, 0xFF725194),
}

data class CalendarEvent(
    val title: String, val start: IslandDate, val end: IslandDate = start, val color: CalendarColor = CalendarColor.Teal,
    val showTime: Boolean = false, val startTime: String? = null, val content: (@Composable () -> Unit)? = null,
)

internal data class CalendarSegment(val event: CalendarEvent, val from: Int, val to: Int, val lane: Int, val continued: Boolean)
internal data class CalendarLayout(val segments: List<CalendarSegment>, val hidden: List<Int>)

internal fun layoutCalendar(days: List<IslandDate>, events: List<CalendarEvent>): CalendarLayout {
    val lanes = Array(days.size) { BooleanArray(2) }
    val counts = IntArray(days.size)
    val segments = mutableListOf<CalendarSegment>()
    for (event in events.sortedBy { it.start }) {
        val end = maxOf(event.start, event.end)
        val from = days.indexOfFirst { it >= event.start }
        val to = days.indexOfLast { it <= end }
        if (from < 0 || to < from) continue
        for (index in from..to) counts[index]++
        for (week in from / 7..to / 7) {
            val a = maxOf(from, week * 7)
            val b = minOf(to, week * 7 + 6)
            val lane = (0..1).firstOrNull { row -> (a..b).none { lanes[it][row] } } ?: continue
            for (index in a..b) lanes[index][lane] = true
            segments += CalendarSegment(event, a, b, lane, days[a] != event.start)
        }
    }
    return CalendarLayout(segments, counts.mapIndexed { index, count -> count - lanes[index].count { it } })
}

private fun IslandDate.calendar() = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
    gregorianChange = java.util.Date(Long.MIN_VALUE)
    clear()
    set(year, month - 1, day)
}
private fun GregorianCalendar.date() = IslandDate(get(JavaCalendar.YEAR), get(JavaCalendar.MONTH) + 1, get(JavaCalendar.DAY_OF_MONTH))
private fun IslandDate.shift(days: Int): IslandDate = calendar().apply { add(JavaCalendar.DAY_OF_MONTH, days) }.date()
private fun IslandDate.shiftMonth(months: Int): IslandDate {
    val monthIndex = ((year - 1) * 12 + month - 1 + months).coerceIn(0, 9999 * 12 - 1)
    return IslandDate(monthIndex / 12 + 1, monthIndex % 12 + 1, 1)
}
private fun IslandDate.key() = format("YYYY-MM-DD")
private fun parseDateKey(value: String?): IslandDate? = runCatching {
    val parts = value.orEmpty().split('-')
    IslandDate(parts[0].toInt(), parts[1].toInt(), parts.getOrElse(2) { "1" }.toInt())
}.getOrNull()

@Composable
fun Calendar(
    modifier: Modifier = Modifier, value: String? = null, defaultValue: String? = null, panelValue: String? = null,
    defaultPanelValue: String? = null, onChange: ((String) -> Unit)? = null, onPanelChange: ((String) -> Unit)? = null,
    events: List<CalendarEvent> = emptyList(), showEventTime: Boolean = true, draggableEvents: Boolean = false,
    onEventCreate: ((String, String) -> Unit)? = null, width: Dp? = null,
    accessibilityLabel: String = "日历",
) {
    val today = IslandDate.today()
    var stored by rememberSaveable { mutableStateOf(defaultValue ?: today.key()) }
    var storedMonth by rememberSaveable { mutableStateOf(defaultPanelValue ?: value ?: stored) }
    val selectedDate = parseDateKey(value ?: stored)
    val month = (parseDateKey(panelValue ?: storedMonth) ?: today).copy(day = 1)
    val days = remember(month) {
        val start = month.shift(1 - month.calendar().get(JavaCalendar.DAY_OF_WEEK))
        List(42) { start.shift(it) }
    }
    val layout = remember(days, events) { layoutCalendar(days, events) }
    val tokens = islandTokens
    val focus = remember(month) { List(42) { FocusRequester() } }
    var pendingFocus by remember { mutableStateOf<IslandDate?>(null) }
    LaunchedEffect(month, pendingFocus) {
        pendingFocus?.let { desired ->
            val index = days.indexOf(desired)
            if (index >= 0) { focus[index].requestFocus(); pendingFocus = null }
        }
    }
    fun updateMonth(next: IslandDate) {
        if (next.year == month.year && next.month == month.month) return
        if (panelValue == null) storedMonth = next.key()
        onPanelChange?.invoke(next.format("YYYY-MM"))
    }
    fun select(date: IslandDate) {
        if (value == null) stored = date.key()
        updateMonth(date)
        onChange?.invoke(date.key())
    }
    var dragStart by remember(month) { mutableIntStateOf(-1) }
    var dragEnd by remember(month) { mutableIntStateOf(-1) }
    val create by rememberUpdatedState(onEventCreate)
    val range = if (dragStart >= 0 && dragEnd >= 0) minOf(dragStart, dragEnd)..maxOf(dragStart, dragEnd) else IntRange.EMPTY
    val panelShape = RoundedCornerShape(tokens.borders.radiusLarge)
    Column(modifier.then(if (width == null) Modifier.fillMaxWidth() else Modifier.width(width))
        .background(tokens.colors.background, panelShape).border(1.dp, tokens.colors.borderLight, panelShape)
        .padding(8.dp).semantics { contentDescription = accessibilityLabel }) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            CalendarNav("«", "上一年") { updateMonth(month.shiftMonth(-12)) }
            CalendarNav("‹", "上一月") { updateMonth(month.shiftMonth(-1)) }
            BasicText(month.format("YYYY 年 M 月"), style = tokens.typography.style(weight = FontWeight.ExtraBold).copy(color = tokens.colors.text))
            CalendarNav("›", "下一月") { updateMonth(month.shiftMonth(1)) }
            CalendarNav("»", "下一年") { updateMonth(month.shiftMonth(12)) }
            CalendarNav("今天", "今天") { select(today) }
        }
        Row(Modifier.fillMaxWidth().height(28.dp)) {
            for (weekday in "日一二三四五六") Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                BasicText(weekday.toString(), style = tokens.typography.style(size = 12.sp).copy(color = tokens.colors.textSecondary))
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth().semantics { collectionInfo = CollectionInfo(6, 7) }) {
            val scale = (maxWidth.value / 750).coerceIn(0.6f, 2f)
            val dateBand = (42 * scale).dp
            val laneHeight = (22 * scale).dp
            val cellHeight = (104 * scale).dp
            val cellWidth = maxWidth / 7
            Column(Modifier.then(if (draggableEvents) Modifier.pointerInput(month) {
                fun cell(offset: Offset): Int {
                    val column = floor(offset.x / (size.width / 7f)).toInt().coerceIn(0, 6)
                    val row = floor(offset.y / (size.height / 6f)).toInt().coerceIn(0, 5)
                    return row * 7 + column
                }
                detectDragGestures(onDragStart = { dragStart = cell(it); dragEnd = dragStart },
                    onDragCancel = { dragStart = -1; dragEnd = -1 },
                    onDragEnd = {
                        if (dragStart >= 0 && dragEnd >= 0) create?.invoke(days[minOf(dragStart, dragEnd)].key(),
                            days[maxOf(dragStart, dragEnd)].key())
                        dragStart = -1
                        dragEnd = -1
                    }) { change, _ -> dragEnd = cell(change.position); change.consume() }
            } else Modifier)) {
                repeat(6) { week ->
                    Box(Modifier.fillMaxWidth().height(cellHeight)) {
                        Row {
                            repeat(7) { col ->
                                val index = week * 7 + col
                                val day = days[index]
                                val labels = events.filter { it.start <= day && maxOf(it.start, it.end) >= day }.map { it.title }
                                CalendarCell(day, dateBand, selectedDate == day, today == day, day.month == month.month,
                                    index in range, layout.hidden[index], labels, index,
                                    Modifier.weight(1f).height(cellHeight).focusRequester(focus[index]).onPreviewKeyEvent { event ->
                                        if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                        val target = when (event.key) {
                                            Key.DirectionLeft -> day.shift(-1)
                                            Key.DirectionRight -> day.shift(1)
                                            Key.DirectionUp -> day.shift(-7)
                                            Key.DirectionDown -> day.shift(7)
                                            Key.PageUp -> month.shiftMonth(-1)
                                            Key.PageDown -> month.shiftMonth(1)
                                            else -> return@onPreviewKeyEvent false
                                        }
                                        if (target.month != month.month || target.year != month.year) {
                                            pendingFocus = target
                                            updateMonth(target)
                                        } else focus[days.indexOf(target)].requestFocus()
                                        true
                                    }) { select(day) }
                            }
                        }
                        for (segment in layout.segments.filter { it.from / 7 == week }) {
                            val event = segment.event
                            val label = if (showEventTime && event.showTime && !segment.continued && event.startTime != null)
                                "${event.startTime} ${event.title}" else event.title
                            Box(Modifier.offset(cellWidth * (segment.from % 7) + 1.dp, dateBand + laneHeight * segment.lane)
                                .width(cellWidth * (segment.to - segment.from + 1) - 2.dp).height(laneHeight - 1.dp)
                                .clip(RoundedCornerShape(4.dp)).background(Color(event.color.fill)).padding(horizontal = 3.dp),
                                contentAlignment = Alignment.CenterStart) {
                                event.content?.invoke() ?: BasicText(label, style = tokens.typography.style(size = (10 * scale).coerceAtLeast(9f).sp)
                                    .copy(color = Color(event.color.ink)), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarCell(day: IslandDate, band: Dp, active: Boolean, today: Boolean, inMonth: Boolean, dragging: Boolean,
    hidden: Int, labels: List<String>, index: Int, modifier: Modifier, onClick: () -> Unit) {
    val tokens = islandTokens
    val source = remember { MutableInteractionSource() }
    val hover by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val fill by animateColorAsState(
        if (hover || dragging) tokens.colors.primaryBackground else tokens.colors.background,
        islandAnimationSpec(IslandTransition.Calendar), label = "Calendar day color")
    Box(modifier.background(fill).border(if (focused) 1.5.dp else 0.5.dp,
        if (focused) tokens.colors.primary.normal else tokens.colors.borderLight)
        .hoverable(source).clickable(source, indication = null, role = Role.Button, onClick = onClick)
        .semantics {
            selected = active
            collectionItemInfo = CollectionItemInfo(index / 7, 1, index % 7, 1)
            contentDescription = (listOf(day.key()) + labels).joinToString("，")
        }) {
        Box(Modifier.fillMaxWidth().height(band), contentAlignment = Alignment.Center) {
            Box(Modifier.size(band * 0.78f).then(if (active) Modifier.background(tokens.colors.primary.normal, CircleShape)
                else if (today) Modifier.border(1.dp, tokens.colors.primary.normal, CircleShape) else Modifier),
                contentAlignment = Alignment.Center) {
                BasicText(day.day.toString(), style = tokens.typography.style(size = 12.sp, weight = FontWeight.Bold)
                    .copy(color = when { active -> Color.White; inMonth -> tokens.colors.text; else -> tokens.colors.textSecondary.copy(alpha = 0.6f) }))
            }
        }
        if (hidden > 0) BasicText("+$hidden", Modifier.align(Alignment.BottomEnd).padding(end = 2.dp),
            style = tokens.typography.style(size = 9.sp).copy(color = tokens.colors.textSecondary))
    }
}

@Composable
private fun CalendarNav(text: String, label: String, onClick: () -> Unit) {
    val tokens = islandTokens
    Box(Modifier.size(if (label == "今天") 44.dp else 36.dp).islandAction(onClick = onClick)
        .semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
        BasicText(text, style = tokens.typography.style(size = if (label == "今天") 12.sp else 20.sp).copy(color = tokens.colors.text))
    }
}

@Preview(showBackground = true)
@Composable
private fun CalendarPreview() { Calendar(defaultValue = "2026-12-12") }
