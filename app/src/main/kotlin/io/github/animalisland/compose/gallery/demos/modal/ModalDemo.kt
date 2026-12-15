package io.github.animalisland.compose.gallery.demos.modal

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.AnnotatedString
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.uikit.modal.Modal
import io.github.animalisland.compose.uikit.modal.ModalVariant

@Composable
fun ModalDemo() = DemoPage("Modal") {
    var open by rememberSaveable { mutableStateOf(false) }
    var nested by rememberSaveable { mutableStateOf(false) }
    val opener = remember { FocusRequester() }
    val nestedOpener = remember { FocusRequester() }
    var variant by rememberSaveable { mutableStateOf(ModalVariant.Game) }
    var typewriter by rememberSaveable { mutableStateOf(true) }
    var mask by rememberSaveable { mutableStateOf(true) }
    var footer by rememberSaveable { mutableStateOf("Default") }
    var count by rememberSaveable { mutableIntStateOf(0) }
    ChoiceRow("Variant 样式", ModalVariant.entries, variant) { variant = it }
    ChoiceRow("Footer 页脚", listOf("Default", "Custom", "None"), footer) { footer = it }
    GalleryChip("Typewriter 打字机效果", typewriter) { typewriter = !typewriter }
    GalleryChip("Mask closes 点击遮罩关闭", mask) { mask = !mask }
    GalleryChip("Open modal 打开弹窗", modifier = Modifier.focusRequester(opener)) { open = true }
    GalleryText("Confirmed 确认次数 $count")
    Modal(open, variant = variant, returnFocus = opener, title = { GalleryText("Welcome to the island 欢迎来到动物岛", true) },
        bodyText = AnnotatedString("岛上的灯亮起来了。欢迎回来，听一听海风。 The island lights are on. Welcome back. Listen to the sea breeze."),
        typewriter = typewriter, maskClosable = mask, showFooter = footer != "None",
        footer = if (footer == "Custom") ({ GalleryChip("Return 返回") { open = false } }) else null,
        onClose = { open = false }, onOk = { count++; open = false }) {
        GalleryChip("Open nested modal 打开嵌套弹窗", modifier = Modifier.focusRequester(nestedOpener)) { nested = true }
        Modal(nested, variant = ModalVariant.Default, title = { GalleryText("Nested modal 嵌套弹窗", true) },
            bodyText = AnnotatedString("Close this layer to return. 关闭这层可返回上一层。"),
            typewriter = false, returnFocus = nestedOpener, onClose = { nested = false }, onOk = { nested = false })
    }
}
