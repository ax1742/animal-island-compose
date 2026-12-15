package io.github.animalisland.compose.gallery.demos.notification

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.gallery.galleryChoiceLabel
import io.github.animalisland.compose.uikit.notification.NotificationConfig
import io.github.animalisland.compose.uikit.notification.NotificationController
import io.github.animalisland.compose.uikit.notification.NotificationHost
import io.github.animalisland.compose.uikit.notification.NotificationPosition
import io.github.animalisland.compose.uikit.notification.NotificationText
import io.github.animalisland.compose.uikit.notification.NotificationType

@Composable
fun NotificationDemo() = DemoPage("Notification") {
    val controller = remember { NotificationController() }
    var position by rememberSaveable { mutableStateOf(NotificationPosition.Top) }
    var type by rememberSaveable { mutableStateOf(NotificationType.Info) }
    var sticky by rememberSaveable { mutableStateOf(false) }
    var sequence by rememberSaveable { mutableIntStateOf(0) }
    var closed by rememberSaveable { mutableIntStateOf(0) }
    var clicked by rememberSaveable { mutableIntStateOf(0) }
    ChoiceRow("Position 位置", NotificationPosition.entries, position) { position = it }
    ChoiceRow("Type 类型", NotificationType.entries, type) { type = it }
    GalleryChip("Persistent 持续显示", sticky) { sticky = !sticky }
    fun open(key: String?) {
        val id = ++sequence
        controller.open(NotificationConfig(
            message = { NotificationText("${galleryChoiceLabel(type)} #$id", true) },
            description = { NotificationText("Move the pointer over this notice to pause. 将指针移到通知上可暂停关闭计时。") },
            type = type, position = position, key = key, duration = if (sticky) 0.0 else 4.5,
            onClose = { closed++ }, onClick = { clicked++ },
            btn = { GalleryChip("Action 操作") { clicked++ } },
        ))
    }
    GalleryChip("Open 显示通知") { open(null) }
    GalleryChip("Update same key 更新同键通知") { open("shared") }
    GalleryChip("Destroy shared key 关闭同键通知") { controller.destroy("shared") }
    GalleryChip("Destroy all 关闭全部") { controller.destroy() }
    GalleryText("Closed $closed  ·  Selected $clicked · 已关闭 $closed  ·  已点击 $clicked")
    Box(Modifier.fillMaxSize()) { NotificationHost(controller) }
}
