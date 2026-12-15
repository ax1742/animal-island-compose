package io.github.animalisland.compose.gallery.demos.time_picker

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
import io.github.animalisland.compose.uikit.time_picker.TimePicker

@Composable
fun TimePickerDemo() = DemoPage("TimePicker") {
    var value by rememberSaveable { mutableStateOf<String?>(null) }
    var format by rememberSaveable { mutableStateOf("HH:mm:ss") }
    var step by rememberSaveable { mutableStateOf(1) }
    var status by rememberSaveable { mutableStateOf(InputStatus.Normal) }
    var open by rememberSaveable { mutableStateOf(false) }
    ChoiceRow("Format 格式", listOf("HH:mm", "HH:mm:ss", "hh:mm A"), format) { format = it }
    ChoiceRow("Minute interval 分钟间隔", listOf(1, 5, 15), step) { step = it }
    ChoiceRow("Status 状态", InputStatus.entries, status) { status = it }
    GalleryChip("Toggle popup remotely 从外部切换弹层", open) { open = !open }
    TimePicker(Modifier.widthIn(max = 280.dp), placeholder = "Select time 请选择时间", value = value, controlled = true, format = format, minuteStep = step,
        open = open, onOpenChange = { open = it }, onChange = { value = it }, allowClear = true, status = status)
    GalleryText("Selected 已选 ${value ?: "—"}")
}
