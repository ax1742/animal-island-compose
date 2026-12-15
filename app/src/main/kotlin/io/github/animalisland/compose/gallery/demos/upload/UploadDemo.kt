package io.github.animalisland.compose.gallery.demos.upload

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.uikit.R
import io.github.animalisland.compose.uikit.upload.*
import java.io.IOException
import kotlinx.coroutines.delay

@Composable
fun UploadDemo() = DemoPage("Upload") {
    val name = LocalContext.current.packageName
    var type by rememberSaveable { mutableStateOf(UploadListType.Text) }
    var mode by rememberSaveable { mutableStateOf<UploadProgressType?>(UploadProgressType.Bar) }
    var disabled by rememberSaveable { mutableStateOf(false) }
    var failing by rememberSaveable { mutableStateOf(false) }
    var directory by rememberSaveable { mutableStateOf(false) }
    var transport by rememberSaveable { mutableStateOf("Simulated") }
    var method by rememberSaveable { mutableStateOf(UploadMethod.Post) }
    var server by remember { mutableStateOf<GalleryUploadServer?>(null) }
    var serverError by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("") }
    val live = transport != "Simulated"
    DisposableEffect(live) {
        val opened = if (live) runCatching { GalleryUploadServer() }.getOrNull() else null
        server = opened
        serverError = live && opened == null
        onDispose { opened?.close() }
    }
    var controlled by rememberSaveable { mutableStateOf(true) }
    var exceed by rememberSaveable { mutableStateOf("") }
    var files by remember {
        mutableStateOf(listOf(UploadFile("forest", "forest.png", 13_580, "image/png", UploadStatus.Done, 100f,
            "android.resource://$name/${R.drawable.island_forest_grove}")))
    }
    ChoiceRow("List 列表样式", UploadListType.entries, type) { type = it }
    ChoiceRow("Progress 进度显示", listOf(null) + UploadProgressType.entries, mode) { mode = it }
    GalleryChip("Controlled 受控", controlled) { controlled = !controlled }
    GalleryChip("Disabled 禁用", disabled) { disabled = !disabled }
    ChoiceRow("Transport 传输方式", listOf("Simulated", "Local HTTP", "HTTP 422"), transport) {
        result = ""
        transport = it
    }
    if (live) ChoiceRow("HTTP method 请求方法", UploadMethod.entries, method) { method = it }
    else GalleryChip("Fail next upload 模拟下次上传失败", failing) { failing = !failing }
    GalleryChip("Choose folder 选择文件夹", directory) { directory = !directory }
    if (controlled && !live) GalleryChip("Replay sample progress 重播示例进度") {
        files = files.filterNot { it.uid == "demonstration" } +
            UploadFile("demonstration", "sample.png", type = "image/png", status = UploadStatus.Uploading, percent = 0f)
    }
    if (files.any { it.uid == "demonstration" && it.status == UploadStatus.Uploading }) {
        androidx.compose.runtime.LaunchedEffect(failing) {
            repeat(5) { step ->
                delay(230)
                files = files.map { if (it.uid == "demonstration") it.copy(percent = (step + 1) * 18f) else it }
            }
            files = files.map { if (it.uid == "demonstration") it.copy(status = if (failing) UploadStatus.Error else UploadStatus.Done,
                percent = if (failing) it.percent else 100f) else it }
        }
    }
    if (serverError) GalleryText("Local receiver failed to start 本机接收器启动失败")
    Upload(disabled = disabled || (live && server == null), accept = ".png,.jpeg,.jpg,image/*", multiple = true, maxCount = 3, directory = directory,
        listType = type, fileList = files.takeIf { controlled }, defaultFileList = files, drag = true,
        progress = mode?.let { UploadProgressConfig(it) },
        action = server?.baseUrl?.let { if (transport == "HTTP 422") "$it/reject" else "$it/upload" },
        method = method,
        data = mapOf("source" to "animal-island-demo"),
        customRequest = if (!live && failing) ({ request ->
            repeat(3) { step -> delay(220); request.onProgress((step + 1) * 18f) }
            request.onError(IOException("Simulated failure"))
        }) else null,
        onChange = { event ->
            files = event.fileList
            if (event.file.status == UploadStatus.Done && event.file.response != null) {
                result = "Server response 服务端响应 · ${event.file.response}"
            }
            if (event.file.status == UploadStatus.Error) {
                result = "Upload failed 上传失败 · ${event.file.error?.message.orEmpty()}"
            }
        }, onExceed = { dropped, _ -> exceed = "Limit reached · ${dropped.size} skipped · 达到上限 · 已跳过 ${dropped.size} 个" },
        tip = {
            GalleryText(if (live) "Choose an image to send to this device. 选择图片并上传到本机。"
                else "Choose images to see simulated progress. 选择图片查看模拟进度。")
        })
    if (result.isNotBlank()) GalleryText(result)
    if (exceed.isNotBlank()) GalleryText(exceed)
}
