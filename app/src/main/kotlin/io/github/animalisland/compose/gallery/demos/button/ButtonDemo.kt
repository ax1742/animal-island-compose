package io.github.animalisland.compose.gallery.demos.button

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.tokens.ButtonType
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.uikit.button.Button
import io.github.animalisland.compose.uikit.button.ButtonAction
import io.github.animalisland.compose.uikit.button.ButtonFormActions
import io.github.animalisland.compose.uikit.button.ButtonText
import io.github.animalisland.compose.uikit.button.LocalButtonFormActions

@Composable
fun ButtonDemo() = DemoPage("Button") {
    var type by rememberSaveable { mutableStateOf(ButtonType.Default) }
    var size by rememberSaveable { mutableStateOf(IslandSize.Middle) }
    var danger by rememberSaveable { mutableStateOf(false) }
    var ghost by rememberSaveable { mutableStateOf(false) }
    var block by rememberSaveable { mutableStateOf(false) }
    var loading by rememberSaveable { mutableStateOf(false) }
    var disabled by rememberSaveable { mutableStateOf(false) }
    var icon by rememberSaveable { mutableStateOf(false) }
    var action by rememberSaveable { mutableStateOf(ButtonAction.Button) }
    var clicks by rememberSaveable { mutableIntStateOf(0) }
    var formEvent by rememberSaveable { mutableStateOf("") }
    val leading: (@Composable () -> Unit)? = if (icon) ({ ButtonText("✿") }) else null
    CompositionLocalProvider(
        LocalButtonFormActions provides ButtonFormActions(
            submit = { formEvent = "Submit requested 已请求提交" },
            reset = { formEvent = "Reset requested 已请求重置"; clicks = 0 },
        ),
    ) {
        Button(
            onClick = { clicks++ }, type = type, buttonSize = size,
            danger = danger, ghost = ghost, block = block, loading = loading, disabled = disabled,
            icon = leading, action = action,
        ) { ButtonText("Try Button 试试按钮") }
    }
    GalleryText("Activations 触发次数 $clicks")
    if (formEvent.isNotEmpty()) GalleryText(formEvent)
    ChoiceRow("Variant 样式", ButtonType.entries, type) { type = it }
    ChoiceRow("Size 尺寸", IslandSize.entries, size) { size = it }
    ChoiceRow("Action 操作", ButtonAction.entries, action) { action = it }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GalleryChip("Danger 危险", danger) { danger = !danger }
        GalleryChip("Ghost 透明底", ghost) { ghost = !ghost }
        GalleryChip("Full width 铺满宽度", block) { block = !block }
        GalleryChip("Loading 加载中", loading) { loading = !loading }
        GalleryChip("Disabled 禁用", disabled) { disabled = !disabled }
        GalleryChip("Leading icon 前置图标", icon) { icon = !icon }
    }
}
