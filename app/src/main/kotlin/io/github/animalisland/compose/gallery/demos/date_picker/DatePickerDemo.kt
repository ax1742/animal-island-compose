package io.github.animalisland.compose.gallery.demos.date_picker

import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.tokens.InputStatus
import io.github.animalisland.compose.uikit.date_picker.DatePicker
import io.github.animalisland.compose.uikit.date_picker.DatePickerMode
import io.github.animalisland.compose.uikit.date_picker.DatePickerValue
import io.github.animalisland.compose.uikit.date_picker.IslandDate

@Composable
fun DatePickerDemo() = DemoPage("DatePicker") {
    // Save primitive text so both dates survive activity recreation.
    var savedValue by rememberSaveable { mutableStateOf("") }
    val dates = savedValue.split('|').filter { it.isNotEmpty() }.map { text ->
        val parts = text.split('-').map { it.toInt() }
        IslandDate(parts[0], parts[1], parts[2])
    }
    val value = dates.firstOrNull()?.let { DatePickerValue(it, dates.getOrNull(1)) }
    var changes by rememberSaveable { mutableStateOf(0) }
    var mode by rememberSaveable { mutableStateOf(DatePickerMode.Date) }
    var range by rememberSaveable { mutableStateOf(false) }
    var open by rememberSaveable { mutableStateOf(false) }
    var blockDays by rememberSaveable { mutableStateOf(false) }
    var disabled by rememberSaveable { mutableStateOf(false) }
    var showToday by rememberSaveable { mutableStateOf(true) }
    var status by rememberSaveable { mutableStateOf(InputStatus.Normal) }
    DatePicker(Modifier.widthIn(max = 280.dp), placeholder = "Select date 请选择日期",
        range = range, picker = mode, value = value, controlled = true, allowClear = true,
        disabled = disabled, status = status, showToday = showToday,
        open = open, onOpenChange = { open = it }, onChange = { next ->
            savedValue = listOfNotNull(next?.start, next?.end).joinToString("|") { it.format("YYYY-MM-DD") }
            changes++
        }, disabledDate = { blockDays && it.day > 20 })
    GalleryText("Committed 已提交 ${savedValue.replace("|", " ~ ").ifEmpty { "—" }} · onChange 回调 $changes")
    if (range) GalleryText("Pick both dates, then confirm. 选完起止日期再点确定。")
    else GalleryText("Select, then confirm. 选好后点确定，直接关闭会取消待选。")
    ChoiceRow("Panel 面板", DatePickerMode.entries, mode) {
        open = false; savedValue = ""; mode = it; range = false
    }
    GalleryChip("Range 范围", range) {
        open = false; savedValue = ""; range = !range; mode = DatePickerMode.Date
    }
    ChoiceRow("Status 状态", InputStatus.entries, status) { status = it }
    GalleryChip("Disabled 禁用", disabled) { disabled = !disabled; open = false }
    GalleryChip("Show today 显示今天", showToday) { showToday = !showToday }
    GalleryChip("Disable days after the 20th 禁选 20 日之后", blockDays) { blockDays = !blockDays }
    GalleryChip("Toggle popup remotely 从外部切换弹层", open) { if (!disabled) open = !open }
    GalleryText("Presets update the controlled value without onChange. 预设直接更新受控值，不增加回调。")
    GalleryChip("Leap day 闰日 2024-02-29", false) {
        open = false; mode = DatePickerMode.Date; range = false; blockDays = false
        savedValue = "2024-02-29"
    }
    GalleryChip("Cross-month range 跨月 2024-02-28 ~ 03-02", false) {
        open = false; mode = DatePickerMode.Date; range = true; blockDays = false
        savedValue = "2024-02-28|2024-03-02"
    }
}
