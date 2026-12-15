package io.github.animalisland.compose.gallery.demos.cursor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.cursor.Cursor
import io.github.animalisland.compose.uikit.cursor.CursorType

@Composable
fun CursorDemo() = DemoPage("Cursor") {
    var type by rememberSaveable { mutableStateOf(CursorType.Default) }
    var force by rememberSaveable { mutableStateOf(true) }
    var text by rememberSaveable { mutableStateOf("Select this text 选择这段文字") }
    ChoiceRow("Pointer 指针", CursorType.entries, type) { type = it }
    GalleryChip("Override descendants 覆盖子项光标", force) { force = !force }
    Cursor(Modifier.fillMaxWidth().background(islandTokens.colors.backgroundSecondary).padding(16.dp), type, force) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            GalleryText("Move a mouse over this area 将鼠标移到此区域")
            GalleryChip("Keyboard and touch still work 支持键盘与触屏") {}
            BasicTextField(text, { text = it }, Modifier.pointerHoverIcon(PointerIcon.Text), textStyle = islandTokens.typography.style())
        }
    }
}
