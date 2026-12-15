package io.github.animalisland.compose.gallery.demos.switch

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.tokens.SwitchSize
import io.github.animalisland.compose.uikit.switch.Switch
import io.github.animalisland.compose.uikit.switch.SwitchText

@Composable
fun SwitchDemo() = DemoPage("Switch") {
    var checked by rememberSaveable { mutableStateOf(false) }
    var size by rememberSaveable { mutableStateOf(SwitchSize.Default) }
    var disabled by rememberSaveable { mutableStateOf(false) }
    var loading by rememberSaveable { mutableStateOf(false) }
    var label by rememberSaveable { mutableStateOf(true) }
    var changes by rememberSaveable { mutableIntStateOf(0) }
    ChoiceRow("Size 尺寸", SwitchSize.entries, size) { size = it }
    GalleryChip("Disabled 禁用", disabled) { disabled = !disabled }
    GalleryChip("Loading 加载中", loading) { loading = !loading }
    GalleryChip("Show labels 显示标签", label) { label = !label }
    GalleryChip("Toggle controlled value externally 从外部切换受控值") { checked = !checked }
    val onText: (@Composable () -> Unit)? = if (label) ({ SwitchText("On 开") }) else null
    val offText: (@Composable () -> Unit)? = if (label) ({ SwitchText("Off 关") }) else null
    GalleryText("Controlled 受控")
    Switch(checked = checked, switchSize = size, disabled = disabled, loading = loading,
        checkedChildren = onText, unCheckedChildren = offText, accessibilityLabel = "Controlled switch 受控开关",
        onChange = { changes++; checked = it })
    GalleryText("Uncontrolled 非受控")
    Switch(defaultChecked = true, switchSize = size, loading = loading, disabled = disabled,
        accessibilityLabel = "Uncontrolled switch 非受控开关", onChange = { changes++ })
    GalleryText("Events 事件次数 $changes")
}
