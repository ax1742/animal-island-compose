package io.github.animalisland.compose.uikit.notification

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAction
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.IslandAndroidLayout
import io.github.animalisland.compose.tokens.islandTokens
import kotlin.time.TimeSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

const val NOTIFICATION_DEFAULT_DURATION = 4.5
enum class NotificationType { Success, Info, Warning, Error }
enum class NotificationPosition(internal val alignment: Alignment, internal val bottom: Boolean) {
    Top(Alignment.TopCenter, false), TopLeft(Alignment.TopStart, false), TopRight(Alignment.TopEnd, false),
    Bottom(Alignment.BottomCenter, true), BottomLeft(Alignment.BottomStart, true), BottomRight(Alignment.BottomEnd, true),
}

data class NotificationConfig(
    val message: @Composable () -> Unit,
    val description: (@Composable () -> Unit)? = null,
    val duration: Double = NOTIFICATION_DEFAULT_DURATION,
    val position: NotificationPosition = NotificationPosition.Top,
    val type: NotificationType = NotificationType.Info,
    val icon: (@Composable () -> Unit)? = null,
    val btn: (@Composable () -> Unit)? = null,
    val key: String? = null,
    val onClose: (() -> Unit)? = null,
    val onClick: (() -> Unit)? = null,
    val closeIcon: (@Composable () -> Unit)? = null,
    val modifier: Modifier = Modifier,
) {
    constructor(message: String) : this(message = { NotificationText(message, true) })
}

internal data class NoticeEntry(val id: String, val generation: Long, val config: NotificationConfig, val closing: Boolean = false)

/** Scope one controller and its host to a screen, or mount the default controller once at the activity root. */
class NotificationController {
    private var serial = 0L
    private val entries = mutableStateListOf<NoticeEntry>()
    internal fun entriesAt(position: NotificationPosition) = entries.filter { it.config.position == position }

    fun open(config: NotificationConfig): String {
        val generation = ++serial
        val id = config.key ?: "island-notice-$generation"
        val entry = NoticeEntry(id, generation, config)
        val index = entries.indexOfFirst { it.id == id }
        if (index < 0) entries.add(entry) else entries[index] = entry
        return id
    }

    fun success(config: NotificationConfig) = open(config.copy(type = NotificationType.Success))
    fun info(config: NotificationConfig) = open(config.copy(type = NotificationType.Info))
    fun warning(config: NotificationConfig) = open(config.copy(type = NotificationType.Warning))
    fun error(config: NotificationConfig) = open(config.copy(type = NotificationType.Error))

    fun destroy(key: String? = null) {
        val affected = entries.filter { key == null || key == it.id }
        entries.removeAll(affected.toSet())
        affected.forEach { it.config.onClose?.invoke() }
    }

    internal fun close(entry: NoticeEntry) {
        val index = entries.indexOfFirst { it.id == entry.id && it.generation == entry.generation }
        if (index >= 0 && !entries[index].closing) entries[index] = entry.copy(closing = true)
    }

    internal fun finish(entry: NoticeEntry) {
        val index = entries.indexOfFirst { it.id == entry.id && it.generation == entry.generation && it.closing }
        if (index >= 0) entries.removeAt(index).config.onClose?.invoke()
    }
}

object Notification {
    internal val controller = NotificationController()
    operator fun invoke(config: NotificationConfig) = open(config)
    operator fun invoke(message: String) = open(NotificationConfig(message))
    fun open(config: NotificationConfig) = controller.open(config)
    fun success(config: NotificationConfig) = controller.success(config)
    fun info(config: NotificationConfig) = controller.info(config)
    fun warning(config: NotificationConfig) = controller.warning(config)
    fun error(config: NotificationConfig) = controller.error(config)
    fun success(message: String) = success(NotificationConfig(message))
    fun info(message: String) = info(NotificationConfig(message))
    fun warning(message: String) = warning(NotificationConfig(message))
    fun error(message: String) = error(NotificationConfig(message))
    fun destroy(key: String? = null) = controller.destroy(key)
}

fun notificationOpen(config: NotificationConfig) = Notification.open(config)
fun notificationDestroy(key: String? = null) = Notification.destroy(key)

@Composable
fun NotificationHost(controller: NotificationController = Notification.controller) {
    val inset = with(LocalDensity.current) { 24.dp.roundToPx() }
    for (position in NotificationPosition.entries) {
        val entries = controller.entriesAt(position)
        if (entries.isEmpty()) continue
        val screenPosition = remember(position, inset) {
            object : PopupPositionProvider {
                override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize,
                    layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
                    val remainingWidth = (windowSize.width - popupContentSize.width).coerceAtLeast(0)
                    val remainingHeight = (windowSize.height - popupContentSize.height).coerceAtLeast(0)
                    val dx = when (position) {
                        NotificationPosition.TopLeft, NotificationPosition.BottomLeft -> inset
                        NotificationPosition.TopRight, NotificationPosition.BottomRight -> remainingWidth - inset
                        else -> remainingWidth / 2
                    }
                    return IntOffset(dx.coerceIn(0, remainingWidth),
                        (if (position.bottom) remainingHeight - inset else inset).coerceIn(0, remainingHeight))
                }
            }
        }
        Popup(screenPosition,
            properties = PopupProperties(focusable = false, dismissOnBackPress = false, dismissOnClickOutside = false)) {
            Column(Modifier.padding(horizontal = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val ordered = if (position.bottom) entries.asReversed() else entries
                for (entry in ordered) key(entry.id) { NoticeView(entry, controller) }
            }
        }
    }
}

private data class NoticePalette(val background: Long, val border: Long, val icon: Long, val symbol: String)
private fun NotificationType.palette() = when (this) {
    NotificationType.Success -> NoticePalette(0xFFF5FAE9, 0xFF6FBA2C, 0xFFD8EFC1, "✓")
    NotificationType.Info -> NoticePalette(0xFFECF9F6, 0xFF19C8B9, 0xFFC2ECE6, "i")
    NotificationType.Warning -> NoticePalette(0xFFFDF6D9, 0xFFF5C31C, 0xFFFBEAA1, "⚠")
    NotificationType.Error -> NoticePalette(0xFFFDE9E5, 0xFFF26B5E, 0xFFFAD0C9, "×")
}

@Composable
private fun NoticeView(entry: NoticeEntry, controller: NotificationController) {
    val config = entry.config
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val focused by interaction.collectIsFocusedAsState()
    val visibility = remember { MutableTransitionState(false) }
    visibility.targetState = !entry.closing
    val transition = rememberTransition(visibility, label = "Notification")
    val spec = islandAnimationSpec<Float>(IslandTransition.Notification)
    val fraction by transition.animateFloat(transitionSpec = { spec }, label = "Notice") { if (it) 1f else 0f }
    val hoverShift by animateFloatAsState(if (hovered && config.onClick != null) 1f else 0f,
        islandAnimationSpec(IslandTransition.CardHover), label = "Notice hover")
    LaunchedEffect(entry.generation, entry.closing) {
        if (entry.closing) {
            snapshotFlow { visibility.isIdle && !visibility.currentState }.first { it }
            controller.finish(entry)
            return@LaunchedEffect
        }
        if (!config.duration.isFinite() || config.duration <= 0) return@LaunchedEffect
        var remaining = (config.duration * 1000).toLong()
        while (remaining > 0) {
            snapshotFlow { hovered || focused }.first { !it }
            val started = TimeSource.Monotonic.markNow()
            val paused = withTimeoutOrNull(remaining) { snapshotFlow { hovered || focused }.first { it } }
            if (paused == null) break
            remaining -= started.elapsedNow().inWholeMilliseconds
        }
        controller.close(entry)
    }

    val palette = config.type.palette()
    val shape = RoundedCornerShape(18.dp)
    val border = if (focused) islandTokens.colors.primary.normal else Color(palette.border)
    Row(Modifier.widthIn(max = 384.dp).graphicsLayer {
        alpha = fraction
        val travel = 16.dp.toPx() * (1f - fraction)
        translationY = (if (config.position.bottom) travel else -travel) - hoverShift.dp.toPx()
    }.shadow(6.dp, shape).background(Color(palette.background), shape).border(2.dp, border, shape)
        .hoverable(interaction)
        .then(config.onClick?.let { click ->
            Modifier.clickable(interaction, indication = null, enabled = !entry.closing, role = Role.Button, onClick = click)
        } ?: Modifier)
        .semantics { liveRegion = if (config.type == NotificationType.Error) LiveRegionMode.Assertive else LiveRegionMode.Polite }
        .then(config.modifier).padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(34.dp).background(Color(palette.icon), CircleShape), contentAlignment = Alignment.Center) {
            config.icon?.invoke() ?: NotificationText(palette.symbol, true)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            config.message()
            config.description?.invoke()
        }
        config.btn?.invoke()
        Box(Modifier.size(IslandAndroidLayout.minimumInteractiveTarget)
            .islandAction(enabled = !entry.closing) { controller.close(entry) }
            .semantics { contentDescription = "Close notification" }, contentAlignment = Alignment.Center) {
            config.closeIcon?.invoke() ?: NotificationText("×", true)
        }
    }
}

@Composable
fun NotificationText(text: String, title: Boolean = false) {
    val type = islandTokens.typography
    BasicText(text, style = type.style(size = if (title) type.baseSize else type.smallSize,
        weight = if (title) FontWeight.Bold else FontWeight.Normal).copy(color = Color(0xFF725D42)))
}

@Preview
@Composable
private fun NotificationPreview() {
    val controller = remember { NotificationController() }
    LaunchedEffect(Unit) { controller.success(NotificationConfig("Success").copy(duration = 0.0)) }
    NotificationHost(controller)
}
