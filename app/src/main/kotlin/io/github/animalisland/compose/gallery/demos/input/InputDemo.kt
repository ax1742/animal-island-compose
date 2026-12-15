package io.github.animalisland.compose.gallery.demos.input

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
import io.github.animalisland.compose.tokens.InputStatus
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.uikit.input.Input

@Composable
fun InputDemo() = DemoPage("Input") {
    var text by rememberSaveable { mutableStateOf("填一点文字 Enter some text") }
    var size by rememberSaveable { mutableStateOf(IslandSize.Middle) }
    var status by rememberSaveable { mutableStateOf(InputStatus.Normal) }
    var shadow by rememberSaveable { mutableStateOf(true) }
    var disabled by rememberSaveable { mutableStateOf(false) }
    var clears by rememberSaveable { mutableIntStateOf(0) }
    ChoiceRow("Size 尺寸", IslandSize.entries, size) { size = it }
    ChoiceRow("Status 状态", InputStatus.entries, status) { status = it }
    GalleryChip("Shadow 阴影", shadow) { shadow = !shadow }
    GalleryChip("Disabled 禁用", disabled) { disabled = !disabled }
    GalleryText("Controlled 受控")
    Input(value = text, onChange = { text = it }, size = size, status = status, shadow = shadow,
        disabled = disabled, allowClear = true, onClear = { clears++ }, prefix = { GalleryText("✿") },
        suffix = { GalleryText("@") }, label = "Controlled input 受控输入框", placeholder = "Enter text 请输入文字")
    GalleryText("Uncontrolled 非受控")
    Input(defaultValue = "Island 岛屿", size = size, shadow = shadow, allowClear = true, label = "Uncontrolled input 非受控输入框")
    GalleryText("Clears 清除次数 $clears")
}
