package io.github.animalisland.compose.uikit.carousel

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAction
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.animation.IslandBehaviorTiming
import io.github.animalisland.compose.tokens.animation.IslandTimings
import io.github.animalisland.compose.tokens.islandTokens
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun Carousel(
    children: List<@Composable () -> Unit>, modifier: Modifier = Modifier,
    activeIndex: Int? = null, defaultActiveIndex: Int = 0, onChange: ((Int) -> Unit)? = null,
    autoplay: Boolean = false, intervalMillis: Int = IslandBehaviorTiming.CarouselIntervalMs, loop: Boolean = true,
    showArrows: Boolean = true, showDots: Boolean = true, pauseOnHover: Boolean = true,
    accessibilityLabel: String = "轮播图",
) {
    val tokens = islandTokens
    val count = children.size
    var stored by rememberSaveable { mutableIntStateOf(defaultActiveIndex) }
    val index = (activeIndex ?: stored).coerceIn(0, (count - 1).coerceAtLeast(0))
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    var focused by remember { mutableStateOf(false) }
    var paused by rememberSaveable { mutableStateOf(false) }
    var explicitPlay by remember { mutableStateOf(false) }
    val stopped = paused || !explicitPlay && (focused || hovered && pauseOnHover)
    val windowFocused = LocalWindowInfo.current.isWindowFocused
    fun go(target: Int) {
        if (count == 0) return
        val next = if (loop) ((target % count) + count) % count else target.coerceIn(0, count - 1)
        if (next != index) {
            if (activeIndex == null) stored = next
            onChange?.invoke(next)
        }
    }
    val switch by rememberUpdatedState<(Int) -> Unit>(::go)
    LaunchedEffect(autoplay, index, stopped, intervalMillis, count, windowFocused, loop) {
        while (isActive && autoplay && !stopped && windowFocused && count > 1 && (loop || index < count - 1)) {
            delay(intervalMillis.coerceAtLeast(IslandBehaviorTiming.CarouselMinimumIntervalMs).toLong())
            switch(index + 1)
        }
    }
    LaunchedEffect(focused, hovered) { if (!focused && !hovered) explicitPlay = false }
    if (count == 0) return
    val shape = RoundedCornerShape(20.dp)
    val travel = with(LocalDensity.current) { IslandTimings.CarouselOffsetDp.dp.roundToPx() }
    val threshold = with(LocalDensity.current) { 36.dp.toPx() }
    val alpha = islandAnimationSpec<Float>(IslandTransition.Page)
    val slide = islandAnimationSpec<IntOffset>(IslandTransition.Page)
    Box(modifier.fillMaxWidth().clip(shape).background(tokens.colors.backgroundSecondary, shape)
        .onFocusChanged { focused = it.hasFocus }.onPreviewKeyEvent { event ->
            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            when (event.key) {
                Key.DirectionLeft -> go(index - 1)
                Key.DirectionRight -> go(index + 1)
                Key.MoveHome -> go(0)
                Key.MoveEnd -> go(count - 1)
                else -> return@onPreviewKeyEvent false
            }
            true
        }
        .focusable().hoverable(source)
        .then(if (focused) Modifier.border(2.dp, tokens.colors.primary.normal, shape) else Modifier)
        .pointerInput(count, index) {
            var movement = 0f
            detectHorizontalDragGestures(onDragStart = { movement = 0f }, onDragEnd = {
                if (abs(movement) >= threshold) switch(index + if (movement < 0) 1 else -1)
            }) { change, distance -> movement += distance; change.consume() }
        }.semantics { contentDescription = accessibilityLabel }) {
        AnimatedContent(index, Modifier.fillMaxWidth().heightIn(min = 180.dp), transitionSpec = {
            (fadeIn(alpha) + slideInHorizontally(slide) { travel }) togetherWith
                (fadeOut(alpha) + slideOutHorizontally(slide) { travel })
        }, label = "Carousel slide") { visible ->
            Box(Modifier.fillMaxWidth().heightIn(min = 180.dp).semantics {
                if (visible == index) contentDescription = "第 ${visible + 1} 张，共 $count 张"
                else hideFromAccessibility()
            }) { children.getOrNull(visible)?.invoke() }
        }
        if (count > 1 && autoplay) {
            CarouselControl(if (stopped) "播放" else "暂停", if (stopped) "继续自动播放" else "暂停自动播放",
                Modifier.align(Alignment.TopEnd).padding(14.dp)) {
                explicitPlay = stopped
                paused = !stopped
            }
        }
        if (count > 1 && showArrows) {
            Arrow("‹", "上一张", Alignment.CenterStart, loop || index > 0) { go(index - 1) }
            Arrow("›", "下一张", Alignment.CenterEnd, loop || index < count - 1) { go(index + 1) }
        }
        if (count > 1 && showDots) {
            Row(Modifier.align(Alignment.BottomCenter).padding(14.dp)
                .background(Color(0xEFFFFFFF), CircleShape).horizontalScroll(rememberScrollState()).padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                repeat(count) { dot ->
                    val active = dot == index
                    val indicator by animateDpAsState(if (active) 24.dp else 10.dp,
                        islandAnimationSpec(IslandTransition.Toggle), label = "Carousel page dot")
                    Box(Modifier.size(30.dp).islandAction { go(dot) }.semantics {
                        selected = active
                        contentDescription = "转到第 ${dot + 1} 张"
                    }, contentAlignment = Alignment.Center) {
                        Box(Modifier.size(indicator, 10.dp).background(
                            if (active) tokens.colors.primary.normal else Color(0xFFC4B89E), CircleShape))
                    }
                }
            }
        }
    }
}

@Composable
private fun BoxScope.Arrow(text: String, label: String, alignment: Alignment, enabled: Boolean, onClick: () -> Unit) {
    CarouselControl(text, label, Modifier.align(alignment).padding(horizontal = 14.dp).size(42.dp), enabled, true, onClick)
}

@Composable
private fun CarouselControl(
    text: String, label: String, modifier: Modifier, enabled: Boolean = true, large: Boolean = false, onClick: () -> Unit,
) {
    Box(modifier.widthIn(min = 42.dp).heightIn(min = 32.dp).background(Color(0xEEFFF9EA), CircleShape)
        .border(1.5.dp, Color(0x29794F27), CircleShape).islandAction(enabled = enabled, onClick = onClick)
        .semantics { contentDescription = label }.padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
        BasicText(text, style = islandTokens.typography.style(size = (if (large) 26 else 12).sp)
            .copy(color = Color(0xFF794F27).copy(alpha = if (enabled) 1f else 0.4f)))
    }
}

@Preview
@Composable
private fun CarouselPreview() {
    val slides: List<@Composable () -> Unit> = listOf({ BasicText("Island") }, { BasicText("Harbor") })
    Carousel(slides)
}
