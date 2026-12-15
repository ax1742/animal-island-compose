package io.github.animalisland.compose.gallery.demos.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.uikit.calendar.Calendar
import io.github.animalisland.compose.uikit.calendar.CalendarColor
import io.github.animalisland.compose.uikit.calendar.CalendarEvent
import io.github.animalisland.compose.uikit.date_picker.IslandDate

@Composable
fun CalendarDemo() = DemoPage("Calendar") {
    var controlled by rememberSaveable { mutableStateOf(true) }
    var drag by rememberSaveable { mutableStateOf(true) }
    var showTime by rememberSaveable { mutableStateOf(true) }
    var panel by rememberSaveable { mutableStateOf("2026-12") }
    var selected by rememberSaveable { mutableStateOf("2026-12-12") }
    var created by rememberSaveable { mutableStateOf("") }
    GalleryChip("Controlled 受控", controlled) { controlled = !controlled }
    GalleryChip("Drag to create 拖动创建", drag) { drag = !drag }
    GalleryChip("Show event time 显示事项时间", showTime) { showTime = !showTime }
    val events = listOf(
        CalendarEvent("Workshop 工作坊", IslandDate(2026, 12, 11), IslandDate(2026, 12, 16), showTime = true, startTime = "08:00"),
        CalendarEvent("Lanterns 灯会", IslandDate(2026, 12, 12), IslandDate(2026, 12, 14), CalendarColor.Amber),
        CalendarEvent("Overflow 溢出事项", IslandDate(2026, 12, 12), color = CalendarColor.Purple),
        CalendarEvent("Visit 参观", IslandDate(2026, 12, 24), color = CalendarColor.Coral),
    )
    Calendar(value = selected.takeIf { controlled }, defaultValue = "2026-12-12",
        panelValue = panel.takeIf { controlled }, defaultPanelValue = "2026-12",
        events = events, showEventTime = showTime, draggableEvents = drag,
        onChange = { selected = it }, onPanelChange = { panel = it },
        onEventCreate = { first, last -> created = "$first → $last" })
    GalleryText("Selected $selected · Month $panel · 选中 $selected · 月份 $panel")
    if (created.isNotEmpty()) GalleryText("Created 已创建 $created")
}
