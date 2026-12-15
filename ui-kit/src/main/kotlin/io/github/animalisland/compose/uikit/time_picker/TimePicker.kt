package io.github.animalisland.compose.uikit.time_picker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.islandAction
import io.github.animalisland.compose.tokens.InputStatus
import io.github.animalisland.compose.tokens.IslandPickerStyles
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.internal.PickerSurface
import java.util.Calendar

private val TIME_TOKENS = Regex("""\[[^\]]*]|HH|hh|mm|ss|H|h|m|s|A|a""")
private val CLOCK = Regex("""([0-9]{1,2}):([0-9]{1,2})(?::([0-9]{1,2}))?""")

internal fun hasSeconds(format: String) = TIME_TOKENS.findAll(format).any { it.value == "ss" }

internal data class PickerTime(val hour: Int, val minute: Int, val second: Int) {
    fun serialized() = format("HH:mm:ss")

    fun format(pattern: String): String = TIME_TOKENS.replace(pattern) {
        val token = it.value
        if (token.startsWith("[")) return@replace token.drop(1).dropLast(1)
        val digit = when (token.first()) {
            'a' -> return@replace if (hour < 12) "am" else "pm"
            'A' -> return@replace if (hour < 12) "AM" else "PM"
            'h' -> if (hour % 12 == 0) 12 else hour % 12
            'H' -> hour
            'm' -> minute
            else -> second
        }
        digit.toString().padStart(token.length, '0')
    }

    companion object {
        fun parse(raw: String?): PickerTime? {
            val (h, m, s) = CLOCK.matchEntire(raw.orEmpty())?.destructured ?: return null
            return PickerTime(h.toInt(), m.toInt(), s.toIntOrNull() ?: 0)
                .takeIf { it.hour < 24 && it.minute < 60 && it.second < 60 }
        }
    }
}

@Composable
fun TimePicker(
    modifier: Modifier = Modifier,
    value: String? = null,
    defaultValue: String? = null,
    controlled: Boolean = value != null,
    onChange: (String?) -> Unit = {},
    placeholder: String = "请选择时间",
    disabled: Boolean = false,
    allowClear: Boolean = false,
    size: IslandSize = IslandSize.Middle,
    status: InputStatus = InputStatus.Normal,
    format: String = "HH:mm:ss",
    hourStep: Int = 1,
    minuteStep: Int = 1,
    secondStep: Int = 1,
    open: Boolean? = null,
    onOpenChange: (Boolean) -> Unit = {},
) {
    var inner by rememberSaveable { mutableStateOf(defaultValue) }
    var internalOpen by rememberSaveable { mutableStateOf(false) }
    val current = if (controlled) value else inner
    val visible = (open ?: internalOpen) && !disabled
    val chosen = PickerTime.parse(current)
    var hour by rememberSaveable { mutableIntStateOf(chosen?.hour ?: 0) }
    var minute by rememberSaveable { mutableIntStateOf(chosen?.minute ?: 0) }
    var second by rememberSaveable { mutableIntStateOf(chosen?.second ?: 0) }
    LaunchedEffect(visible, format, hourStep, minuteStep, secondStep) {
        if (visible) {
            hour = chosen?.hour ?: 0
            minute = chosen?.minute ?: 0
            second = chosen?.second ?: 0
        }
    }
    val changeOpen = { next: Boolean ->
        if (open == null) internalOpen = next
        onOpenChange(next)
    }
    val change = { result: String? ->
        if (current != result) {
            if (!controlled) inner = result
            onChange(result)
        }
    }
    val showSecond = hasSeconds(format)
    val pending = PickerTime(hour, minute, second)
    val display = if (visible) pending else chosen
    PickerSurface(modifier, display?.format(format).orEmpty(), placeholder, visible, disabled, size, status,
        allowClear && !current.isNullOrEmpty(), changeOpen, onClear = { change(null) }, clock = true) {
        val tokens = islandTokens
        val palette = tokens.picker
        val styles = IslandPickerStyles
        Column(Modifier.width(styles.contentWidth(showSecond)), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth().weight(1f, fill = false), horizontalArrangement = Arrangement.spacedBy(styles.columnGap)) {
                TimeUnitList(Modifier.weight(1f), "时", 23, hourStep, hour) { hour = it }
                TimeUnitList(Modifier.weight(1f), "分", 59, minuteStep, minute) { minute = it }
                if (showSecond) TimeUnitList(Modifier.weight(1f), "秒", 59, secondStep, second) { second = it }
            }
            Spacer(Modifier.fillMaxWidth().height(1.dp).background(palette.divider))
            val footer = tokens.typography.style(12.sp, FontWeight.Bold).copy(color = palette.value)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End)) {
                BasicText("此刻", Modifier.islandAction(RoundedCornerShape(10.dp)) {
                    val now = Calendar.getInstance()
                    hour = now.get(Calendar.HOUR_OF_DAY)
                    minute = now.get(Calendar.MINUTE)
                    second = now.get(Calendar.SECOND)
                }.padding(horizontal = 14.dp, vertical = 6.dp), style = footer)
                BasicText("确定", Modifier.islandAction(RoundedCornerShape(12.dp), palette.confirm) {
                    change(pending.serialized())
                    changeOpen(false)
                }.padding(horizontal = 16.dp, vertical = 6.dp), style = footer)
            }
        }
    }
}

@Composable
private fun TimeUnitList(modifier: Modifier, unit: String, maximum: Int, step: Int, current: Int, onChange: (Int) -> Unit) {
    val interval = step.coerceIn(1, maximum + 1)
    val options = (0..maximum step interval).toList()
    val list = rememberLazyListState()
    val tokens = islandTokens
    val styles = IslandPickerStyles
    LaunchedEffect(interval, current) {
        val index = current / interval
        if (list.layoutInfo.visibleItemsInfo.none { it.index == index }) list.scrollToItem((index - 3).coerceAtLeast(0))
    }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BasicText(unit, style = tokens.typography.style(11.sp, FontWeight.Bold).copy(color = tokens.picker.heading))
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = styles.timeListHeight).semantics { contentDescription = unit },
            state = list, contentPadding = PaddingValues(2.dp), verticalArrangement = Arrangement.spacedBy(styles.timeItemGap)) {
            items(options, key = { it }) { item ->
                val active = item == current
                Box(Modifier.fillMaxWidth().heightIn(min = styles.timeItemHeight)
                    .islandAction(RoundedCornerShape(styles.timeItemRadius),
                        if (active) tokens.picker.timeSelected else Color.Transparent) { onChange(item) }
                    .semantics { selected = active; contentDescription = "$item $unit" },
                    contentAlignment = Alignment.Center) {
                    BasicText(item.toString().padStart(2, '0'),
                        style = tokens.typography.style(13.sp, if (active) FontWeight.Bold else FontWeight.Medium)
                            .copy(color = if (active) tokens.picker.selectedInk else tokens.picker.item))
                }
            }
        }
    }
}

@Preview
@Composable
fun TimePickerPreview() {
    TimePicker(defaultValue = "08:30:00", allowClear = true)
}
