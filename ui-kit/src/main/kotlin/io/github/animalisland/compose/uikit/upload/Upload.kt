package io.github.animalisland.compose.uikit.upload

import android.app.Activity
import android.content.ContextWrapper
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image as ComposeImage
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.IslandCycles
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAction
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.motion.rememberIslandCyclePhase
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.IslandUploadStyles
import io.github.animalisland.compose.tokens.animation.IslandBehaviorTiming
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.R
import io.github.animalisland.compose.uikit.image.Image
import io.github.animalisland.compose.uikit.internal.WaveLayer
import io.github.animalisland.compose.uikit.progress.Progress
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Composable
fun Upload(
    modifier: Modifier = Modifier, accept: String = "", multiple: Boolean = false, maxCount: Int = 0,
    disabled: Boolean = false, directory: Boolean = false, fileList: List<UploadFile>? = null,
    defaultFileList: List<UploadFile> = emptyList(), listType: UploadListType = UploadListType.Text,
    showUploadList: Boolean = true, listOptions: UploadListOptions = UploadListOptions(),
    progress: UploadProgressConfig? = null, onPreview: ((UploadFile) -> Unit)? = null, drag: Boolean = false,
    tip: (@Composable () -> Unit)? = null, children: (@Composable () -> Unit)? = null,
    beforeUpload: (suspend (UploadSelection, List<UploadSelection>) -> UploadBeforeResult)? = null,
    customRequest: (suspend (UploadCustomRequestOptions) -> Unit)? = null,
    action: String? = null, actionFor: (suspend (UploadSelection) -> String)? = null,
    method: UploadMethod = UploadMethod.Post, headers: Map<String, String> = emptyMap(),
    data: Map<String, Any?> = emptyMap(), dataFor: (suspend (UploadSelection) -> Map<String, Any?>)? = null,
    name: String = "file", withCredentials: Boolean = false,
    credentialHeaders: (suspend (UploadSelection) -> Map<String, String>)? = null,
    onChange: ((UploadChange) -> Unit)? = null, onExceed: ((List<UploadSelection>, List<UploadFile>) -> Unit)? = null,
    onRemove: (suspend (UploadFile) -> Boolean)? = null, accessibilityLabel: String = "上传文件",
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val tokens = islandTokens
    var local by remember { mutableStateOf(defaultFileList) }
    var working by remember { mutableStateOf(fileList ?: defaultFileList) }
    val jobs = remember { mutableMapOf<String, Job>() }
    val removing = remember { mutableSetOf<String>() }
    val addLock = remember { Mutex() }
    val grants = remember { mutableMapOf<Set<String>, () -> Unit>() }
    val disabledNow by rememberUpdatedState(disabled)
    val requests by rememberUpdatedState(customRequest)
    val preflight by rememberUpdatedState(beforeUpload)
    val callback by rememberUpdatedState(onChange)
    val controlled by rememberUpdatedState(fileList != null)
    fun releaseUnusedGrants(files: List<UploadFile>) {
        val visible = files.mapTo(mutableSetOf()) { it.uid }
        val expired = grants.keys.filter { ids -> ids.none(visible::contains) }
        expired.forEach { ids -> grants.remove(ids)?.invoke() }
    }
    DisposableEffect(Unit) { onDispose { grants.values.forEach { it() }; grants.clear() } }
    LaunchedEffect(fileList) {
        if (fileList != null) {
            working = fileList
            val allowed = fileList.mapTo(mutableSetOf()) { it.uid }
            jobs.keys.filterNot { it in allowed }.forEach { jobs.remove(it)?.cancel() }
            releaseUnusedGrants(fileList)
            local = fileList
        }
    }
    val visible = fileList ?: local
    var activeDrop by remember { mutableStateOf(false) }
    fun emit(file: UploadFile, next: List<UploadFile>) {
        working = next
        if (!controlled) {
            local = next
            releaseUnusedGrants(next)
        }
        callback?.invoke(UploadChange(file, next))
    }
    fun update(uid: String, transform: (UploadFile) -> UploadFile) {
        val old = working.firstOrNull { it.uid == uid && it.status == UploadStatus.Uploading } ?: return
        val fresh = transform(old)
        if (fresh != old) emit(fresh, working.map { if (it.uid == uid) fresh else it })
    }
    fun start(file: UploadSelection, uid: String) {
        val job = scope.launch(start = CoroutineStart.LAZY) {
            fun progress(value: Float) {
                if (value.isFinite()) {
                    scope.launch { update(uid) { it.copy(percent = value.coerceIn(0f, 100f)) } }
                }
            }
            try {
                val handler = requests
                val response = when {
                    handler != null -> awaitCustomUpload(file, handler, ::progress)
                    actionFor != null || action != null -> {
                        val endpoint = actionFor?.invoke(file) ?: action.orEmpty()
                        if (endpoint.isBlank()) throw IOException("Upload action is empty")
                        val credentials = if (withCredentials) credentialHeaders?.invoke(file).orEmpty() else emptyMap()
                        streamUpload(context, file, endpoint, method, headers + credentials,
                            dataFor?.invoke(file) ?: data, name, ::progress)
                    }
                    else -> {
                        var percent = 6
                        update(uid) { it.copy(percent = percent.toFloat()) }
                        while (percent < 100) {
                            delay(IslandBehaviorTiming.UploadSimulationIntervalMs.toLong())
                            percent += kotlin.random.Random.nextInt(12, 21)
                            if (percent < 100) update(uid) { it.copy(percent = percent.toFloat()) }
                        }
                        null
                    }
                }
                update(uid) { it.copy(status = UploadStatus.Done, percent = 100f, response = response) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (exception: Exception) {
                update(uid) { it.copy(status = UploadStatus.Error, percent = 100f, error = exception) }
            } finally {
                jobs.remove(uid)
            }
        }
        jobs[uid] = job
        job.start()
    }

    suspend fun add(uris: List<Uri>): Set<String> = addLock.withLock {
        if (disabledNow) return@withLock emptySet()
        val candidates = inspectFiles(context, uris)
        val prepared = prepareUploadBatch(candidates, multiple || directory, maxCount, { acceptSelection(it, accept) }) { file, batch ->
            when (val decision = preflight?.invoke(file, batch) ?: UploadBeforeResult.Allow) {
                UploadBeforeResult.Allow -> file
                UploadBeforeResult.SkipRequest -> null
                is UploadBeforeResult.Replace -> decision.file
            }
        }
        if (disabledNow) return@withLock emptySet()
        val batch = if (maxCount > 1) prepared.limitTo((maxCount - working.size).coerceAtLeast(0)) else prepared
        val created = batch.accepted.map { item ->
            val file = item.file
            UploadFile(
                UUID.randomUUID().toString(), file.name, file.size, file.mimeType, UploadStatus.Uploading,
                thumbUrl = file.uri.toString().takeIf { file.mimeType?.startsWith("image/") == true },
                originFile = item.original,
            )
        }
        val next = when {
            created.isEmpty() -> working
            maxCount == 1 -> {
                working.forEach { jobs.remove(it.uid)?.cancel() }
                created
            }
            else -> working + created
        }
        if (batch.exceed.isNotEmpty()) onExceed?.invoke(batch.exceed, next)
        if (created.isNotEmpty()) {
            emit(created.last(), next)
            created.zip(batch.accepted).forEach { (entry, item) -> start(item.file, entry.uid) }
        }
        created.mapTo(mutableSetOf()) { it.uid }
    }
    fun remove(file: UploadFile) {
        if (disabled || !removing.add(file.uid)) return
        scope.launch {
            try {
                if (onRemove?.invoke(file) != false && working.any { it.uid == file.uid }) {
                    jobs.remove(file.uid)?.cancel()
                    emit(file.copy(status = UploadStatus.Removed), working.filterNot { it.uid == file.uid })
                }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { }
            finally { removing.remove(file.uid) }
        }
    }

    val singlePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { scope.launch { add(listOf(uri)) } } }
    val multiplePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { scope.launch { add(it) } }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree -> tree?.let {
        scope.launch {
            val files = try { inspectTree(context, tree) } catch (error: SecurityException) { emptyList() }
            add(files)
        }
    } }
    val choose = {
        if (!disabled) {
            val mime = accept.split(',').map(String::trim).filter { '/' in it }.distinct()
            val extensions = accept.split(',').any { it.trim().startsWith(".") }
            val types = if (extensions || mime.isEmpty()) arrayOf("*/*") else mime.toTypedArray()
            when {
                directory -> folderPicker.launch(null)
                multiple -> multiplePicker.launch(types)
                else -> singlePicker.launch(types)
            }
        }
    }
    val onDropped by rememberUpdatedState<(List<Uri>, () -> Unit) -> Unit>({ uris, release ->
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            var retained = false
            try {
                val ids = add(uris)
                if (ids.isNotEmpty()) {
                    grants[ids] = release
                    retained = true
                    releaseUnusedGrants(working)
                }
            } finally {
                if (!retained) release()
            }
        }
    })
    val target = remember {
        object : DragAndDropTarget {
            override fun onEntered(event: DragAndDropEvent) { activeDrop = true }
            override fun onExited(event: DragAndDropEvent) { activeDrop = false }
            override fun onEnded(event: DragAndDropEvent) { activeDrop = false }
            override fun onDrop(event: DragAndDropEvent): Boolean {
                activeDrop = false
                val native = event.toAndroidDragEvent()
                val payload = native.clipData ?: return false
                val uris = List(payload.itemCount) { payload.getItemAt(it).uri }.filterNotNull()
                if (uris.isEmpty()) return false
                val activity = generateSequence(context) { (it as? ContextWrapper)?.baseContext }
                    .filterIsInstance<Activity>().firstOrNull()
                val permissions = if (Build.VERSION.SDK_INT >= 24) activity?.requestDragAndDropPermissions(native) else null
                val release = { if (Build.VERSION.SDK_INT >= 24) permissions?.release(); Unit }
                onDropped(uris, release)
                return true
            }
        }
    }
    val styles = IslandUploadStyles
    val cardTrigger = listType == UploadListType.PictureCard
    val customTrigger = children != null && !cardTrigger && !drag
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val focused by interaction.collectIsFocusedAsState()
    val highlighted = (activeDrop || hovered) && !disabled
    val radius = if (cardTrigger) styles.cardRadius else if (drag) styles.zoneRadius else 50.dp
    val shape = RoundedCornerShape(radius)
    val strong = if (tokens.colors.background.luminance() < 0.5f) tokens.colors.border else styles.borderStrong
    val accent = tokens.colors.primary.normal
    val tint by animateColorAsState(
        when {
            (cardTrigger || drag) && activeDrop && !disabled -> tokens.colors.primaryBackground
            cardTrigger && highlighted -> tokens.colors.primaryBackground
            cardTrigger || customTrigger -> Color.Transparent
            drag -> styles.surface(tokens.colors)
            else -> tokens.colors.background
        },
        islandAnimationSpec(IslandTransition.UploadHover), label = "Upload trigger fill",
    )
    val trigger = @Composable {
        Box(Modifier.then(when {
            cardTrigger -> Modifier.size(styles.cardSize)
            drag -> Modifier.fillMaxWidth()
            else -> Modifier.heightIn(min = 36.dp)
        }).then(if (drag && !disabled) Modifier.dragAndDropTarget(
            shouldStartDragAndDrop = { event -> event.toAndroidDragEvent().clipDescription != null }, target = target,
        ) else Modifier)
            .background(tint, shape)
            .then(when {
                focused -> Modifier.border(2.dp, styles.focus, shape)
                cardTrigger || drag -> Modifier.dashedUploadBorder(radius, if (highlighted) accent else strong)
                else -> Modifier
            })
            .hoverable(interaction, enabled = !disabled)
            .clickable(interaction, indication = null, enabled = !disabled, role = Role.Button, onClick = choose)
            .semantics { contentDescription = accessibilityLabel }
            .then(when {
                cardTrigger || customTrigger -> Modifier
                drag -> Modifier.padding(horizontal = 20.dp, vertical = 28.dp)
                else -> Modifier.padding(horizontal = 18.dp)
            }), contentAlignment = Alignment.Center) {
            if (children != null) children()
            else when {
                cardTrigger -> UploadIcon(R.drawable.island_upload_upload, 28.dp)
                drag -> Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val ink = if (highlighted) accent else tokens.colors.textSecondary
                    UploadIcon(R.drawable.island_upload_upload, 24.dp)
                    UploadText("点击或拖拽文件到这里", true, ink)
                }
                else -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UploadIcon(R.drawable.island_upload_upload, 16.dp)
                    UploadText(if (directory) "选择文件夹" else "上传文件", true)
                }
            }
        }
    }
    Column(modifier.fillMaxWidth().alpha(if (disabled) 0.55f else 1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (listType == UploadListType.PictureCard) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (showUploadList) visible.forEach { file -> key(file.uid) {
                    UploadItem(file, listType, progress, listOptions, disabled, onPreview, { remove(file) })
                } }
                trigger()
            }
        } else {
            trigger()
            if (showUploadList) visible.forEach { file -> key(file.uid) {
                UploadItem(file, listType, progress, listOptions, disabled, onPreview, { remove(file) })
            } }
        }
        tip?.invoke()
    }
}

@Composable
private fun UploadItem(file: UploadFile, type: UploadListType, progress: UploadProgressConfig?,
    options: UploadListOptions, disabled: Boolean, onPreview: ((UploadFile) -> Unit)?, onRemove: () -> Unit) {
    val colors = islandTokens.colors
    val styles = IslandUploadStyles
    val thumb = file.thumbUrl ?: file.url ?: file.originFile?.uri?.toString()
    val image = file.type?.startsWith("image/") == true || file.thumbUrl != null
    val preview = !disabled && options.showPreviewIcon && image
    val removable = !disabled && options.showRemoveIcon
    val active = file.status == UploadStatus.Uploading
    val dots = file.percent.takeIf(Float::isFinite)?.coerceIn(0f, 100f) ?: 0f
    val percent by animateFloatAsState(dots, islandAnimationSpec(IslandTransition.Progress), label = "Upload progress")
    val fill = progress?.color ?: colors.primary.normal
    val border = if (colors.background.luminance() < 0.5f) colors.border else styles.border
    val surface = styles.surface(colors)
    val failed = file.status == UploadStatus.Error
    if (type == UploadListType.PictureCard) {
        val shape = RoundedCornerShape(styles.cardRadius)
        Box(Modifier.size(styles.cardSize).clip(shape).background(surface).border(1.5.dp,
            when (file.status) {
                UploadStatus.Error -> colors.error.normal
                UploadStatus.Done -> if (colors.background.luminance() < 0.5f) colors.border else styles.borderStrong
                else -> border
            }, shape)) {
            if (image && thumb != null) Image(thumb, alt = file.name, width = styles.cardSize, height = styles.cardSize,
                lazy = true, preview = preview && onPreview == null)
            else UploadIcon(R.drawable.island_upload_file, 26.dp, Modifier.align(Alignment.Center))
            if (active || failed) {
                Box(Modifier.matchParentSize().background(styles.cardMask), contentAlignment = Alignment.Center) {
                    if (active && progress?.type == UploadProgressType.Background) {
                        UploadBackground(Modifier.matchParentSize(), percent, fill, progress.wave)
                    }
                    if (failed) UploadIcon(R.drawable.island_upload_close, 20.dp, label = "上传失败")
                    else UploadProgress(percent, progress, fill, Color.White)
                }
            }
            if (preview && onPreview != null) {
                SmallAction(R.drawable.island_upload_eye, "预览 ${file.name}", Modifier.align(Alignment.TopStart), Color.White) { onPreview(file) }
            }
            if (removable) SmallAction(R.drawable.island_upload_close, "删除 ${file.name}", Modifier.align(Alignment.TopEnd), Color.White, onRemove)
        }
    } else {
        val shape = RoundedCornerShape(styles.rowRadius)
        Box(Modifier.fillMaxWidth().clip(shape).background(if (failed) styles.failure(colors) else surface)
            .border(1.5.dp, if (failed) colors.error.normal else border, shape)) {
            if (active && progress?.type == UploadProgressType.Background) {
                UploadBackground(Modifier.matchParentSize(), percent, fill, progress.wave)
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (type == UploadListType.Picture && image && thumb != null) {
                    Image(thumb, alt = file.name, width = 30.dp, height = 30.dp, lazy = true, preview = preview && onPreview == null)
                } else UploadIcon(R.drawable.island_upload_file, if (type == UploadListType.Picture) 18.dp else 15.dp)
                Column(Modifier.weight(1f)) {
                    UploadText(file.name, bold = true, fontSize = 13)
                    if (active && progress?.type == UploadProgressType.Bar) UploadProgress(percent, progress, fill, fill)
                }
                file.size?.let { UploadText(formatUploadSize(it), color = colors.textSecondary, fontSize = 11) }
                when {
                    active && progress?.type != UploadProgressType.Bar -> UploadProgress(percent, progress, fill, fill)
                    file.status == UploadStatus.Done -> UploadIcon(R.drawable.island_upload_check, 16.dp, label = "上传完成")
                    failed -> UploadIcon(R.drawable.island_upload_close, 16.dp, label = "上传失败")
                }
                if (preview && onPreview != null) SmallAction(R.drawable.island_upload_eye, "预览 ${file.name}") { onPreview(file) }
                if (preview && onPreview == null && type == UploadListType.Text && thumb != null) {
                    Image(thumb, alt = "预览 ${file.name}", width = 26.dp, height = 26.dp, lazy = true)
                }
                if (removable) SmallAction(R.drawable.island_upload_close, "删除 ${file.name}", click = onRemove)
            }
        }
    }
}

@Composable
private fun UploadBackground(modifier: Modifier, percent: Float, fill: Color, wave: Boolean) {
    Box(modifier) {
        Box(Modifier.fillMaxWidth(percent / 100).fillMaxHeight().clip(RoundedCornerShape(2.dp))
            .background(fill.copy(alpha = 0.28f))) {
            if (wave && percent > 0f) WaveLayer(Modifier.matchParentSize(), Color.White, true)
        }
    }
}

@Composable
private fun UploadProgress(percent: Float, progress: UploadProgressConfig?, fill: Color, ink: Color) {
    if (progress?.type == UploadProgressType.Bar) {
        Progress(percent, size = IslandSize.Small, color = progress.color, showInfo = progress.showInfo, wave = progress.wave)
    } else {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (progress == null) {
                val phase by rememberIslandCyclePhase(IslandCycles.UploadSpin, true, label = "Upload spinner")
                Canvas(Modifier.size(12.dp)) {
                    drawCircle(fill.copy(alpha = 0.25f), style = Stroke(2.dp.toPx()))
                    drawArc(fill, phase * 360, 100f, false, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                }
            }
            if (progress?.showInfo != false) UploadText("${percent.toInt()}%", true, ink, fontSize = 11)
        }
    }
}

private fun Modifier.dashedUploadBorder(radius: Dp, color: Color): Modifier = drawBehind {
    val width = 2.dp.toPx()
    drawRoundRect(
        color, Offset(width / 2, width / 2), Size((size.width - width).coerceAtLeast(0f), (size.height - width).coerceAtLeast(0f)),
        CornerRadius(radius.toPx()),
        style = Stroke(width, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
    )
}

@Composable
private fun SmallAction(icon: Int, label: String, modifier: Modifier = Modifier, color: Color = islandTokens.colors.text,
    click: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Box(modifier.size(32.dp)
        .islandAction(shape, if (color == Color.White) Color.Black.copy(alpha = 0.55f) else Color.Unspecified,
            onClick = click).semantics { contentDescription = label },
        contentAlignment = Alignment.Center) { UploadIcon(icon, 16.dp) }
}

@Composable
private fun UploadIcon(asset: Int, size: Dp, modifier: Modifier = Modifier, label: String? = null) {
    ComposeImage(painterResource(asset), label, modifier.size(size))
}

private fun formatUploadSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> String.format(java.util.Locale.ROOT, "%.1f KB", bytes / 1024.0)
    else -> String.format(java.util.Locale.ROOT, "%.1f MB", bytes / (1024.0 * 1024))
}

@Composable
private fun UploadText(text: String, bold: Boolean = false, color: Color = islandTokens.colors.text,
    fontSize: Int = if (bold) 14 else 12, modifier: Modifier = Modifier) {
    val tokens = islandTokens
    BasicText(text, modifier, style = tokens.typography.style(size = fontSize.sp,
        weight = if (bold) FontWeight.Bold else FontWeight.Normal).copy(color = color),
        maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Preview
@Composable
private fun UploadPreview() { Upload(drag = true, defaultFileList = listOf(UploadFile("sample", "notes.txt", status = UploadStatus.Done))) }
