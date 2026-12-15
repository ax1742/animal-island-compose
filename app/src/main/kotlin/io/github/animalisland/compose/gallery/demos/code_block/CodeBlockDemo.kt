package io.github.animalisland.compose.gallery.demos.code_block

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
import io.github.animalisland.compose.uikit.code_block.CodeBlock

@Composable
fun CodeBlockDemo() = DemoPage("CodeBlock") {
    var language by rememberSaveable { mutableStateOf("JSX") }
    var copyable by rememberSaveable { mutableStateOf(true) }
    var rejected by rememberSaveable { mutableStateOf(false) }
    var copied by rememberSaveable { mutableIntStateOf(0) }
    ChoiceRow("Sample 示例", listOf("JSX", "Shell"), language) { language = it }
    GalleryChip("Copy button 复制按钮", copyable) { copyable = !copyable }
    GalleryChip("Simulate copy failure 模拟复制失败", rejected) { rejected = !rejected }
    val code = if (language == "Shell") "npm install animal-island-ui --save\ngit status"
    else "export const Demo = () => (\n    <Island title=\"A long highlighted label for horizontal scrolling\" />\n)"
    CodeBlock(code, copyable = copyable, onCopy = { copied++ }, copyText = if (rejected) ({ false }) else null)
    GalleryText("Successful copies 成功复制次数 $copied")
}
