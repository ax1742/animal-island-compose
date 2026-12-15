package io.github.animalisland.compose.uikit.pagination

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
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
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.IslandAndroidLayout
import io.github.animalisland.compose.tokens.islandTokens

enum class PaginationVariant { Orange, Teal }

internal fun paginationPages(current: Int, count: Int): List<Int?> = if (count <= 7) {
    (1..count).toList()
} else buildList {
    add(1)
    if (current > 3) add(null)
    addAll(maxOf(2, current - 1)..minOf(count - 1, current + 1))
    if (current < count - 2) add(null)
    add(count)
}

private fun pageCount(total: Int, size: Int): Int =
    ((total.coerceAtLeast(0).toLong() + size - 1) / size).toInt().coerceAtLeast(1)

@Composable
fun Pagination(
    total: Int,
    modifier: Modifier = Modifier,
    current: Int? = null,
    defaultCurrent: Int = 1,
    pageSize: Int? = null,
    defaultPageSize: Int = 10,
    onChange: ((page: Int, pageSize: Int) -> Unit)? = null,
    onShowSizeChange: ((page: Int, pageSize: Int) -> Unit)? = null,
    showSizeChanger: Boolean = false,
    pageSizeOptions: List<Int> = listOf(10, 20, 50, 100),
    showQuickJumper: Boolean = false,
    showTotal: Boolean = false,
    disabled: Boolean = false,
    variant: PaginationVariant = PaginationVariant.Orange,
) {
    var internalPage by rememberSaveable { mutableIntStateOf(defaultCurrent) }
    var internalSize by rememberSaveable { mutableIntStateOf(defaultPageSize) }
    val size = (pageSize ?: internalSize).coerceAtLeast(1)
    val count = pageCount(total, size)
    val page = (current ?: internalPage).coerceIn(1, count)
    val accent = if (variant == PaginationVariant.Orange) Color(0xFFDD8B39) else islandTokens.colors.primary.normal
    fun move(target: Int) {
        if (disabled) return
        val next = target.coerceIn(1, count)
        if (next == page) return
        if (current == null) internalPage = next
        onChange?.invoke(next, size)
    }
    FlowRow(modifier.semantics { contentDescription = "分页" }, horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp), itemVerticalAlignment = Alignment.CenterVertically) {
        if (showTotal) PageText("共 $total 条", Modifier.padding(horizontal = 8.dp))
        PageChip("‹", accent, disabled || page == 1, label = "上一页") { move(page - 1) }
        for (item in paginationPages(page, count)) {
            if (item == null) PageText("···", Modifier.padding(4.dp))
            else PageChip(item.toString(), accent, disabled, item == page) { move(item) }
        }
        PageChip("›", accent, disabled || page >= count, label = "下一页") { move(page + 1) }
        if (showSizeChanger) {
            SizeChooser(size, pageSizeOptions.filter { it > 0 }.distinct(), accent, disabled) { nextSize ->
                val nextPage = page.coerceAtMost(pageCount(total, nextSize))
                if (pageSize == null) internalSize = nextSize
                if (current == null) internalPage = nextPage
                onShowSizeChange?.invoke(nextPage, nextSize)
                if (nextPage != page || nextSize != size) onChange?.invoke(nextPage, nextSize)
            }
        }
        if (showQuickJumper) QuickJumper(disabled, ::move)
    }
}

@Composable
private fun PageText(text: String, modifier: Modifier = Modifier, color: Color = islandTokens.colors.text) {
    BasicText(text, modifier, style = islandTokens.typography.style(size = islandTokens.typography.smallSize).copy(color = color))
}

@Composable
private fun PageChip(text: String, accent: Color, disabled: Boolean, active: Boolean = false, label: String? = null,
    onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val focused by interaction.collectIsFocusedAsState()
    val tokens = islandTokens
    val fill by animateColorAsState(when {
        active -> accent
        hovered && !disabled -> accent.copy(alpha = 0.15f)
        else -> tokens.colors.backgroundSecondary
    }, islandAnimationSpec(IslandTransition.Toggle), label = "Page color")
    val shape = RoundedCornerShape(30.dp)
    Box(Modifier.widthIn(min = IslandAndroidLayout.minimumInteractiveTarget)
        .heightIn(min = IslandAndroidLayout.minimumInteractiveTarget)
        .background(fill, shape)
        .border(if (focused) 2.dp else 1.dp, if (focused || active) accent else tokens.colors.borderLight, shape)
        .hoverable(interaction, enabled = !disabled)
        .clickable(interaction, indication = null, enabled = !disabled, role = Role.Button, onClick = onClick)
        .semantics {
            if (label != null) contentDescription = label
            if (active) {
                selected = true
                stateDescription = "当前页"
            }
        }.padding(horizontal = 10.dp, vertical = 6.dp), contentAlignment = Alignment.Center) {
        PageText(text, color = when { disabled -> tokens.colors.textSecondary; active -> Color(0xFFFFF9E3); else -> tokens.colors.text })
    }
}

@Composable
private fun SizeChooser(size: Int, options: List<Int>, accent: Color, disabled: Boolean, onChange: (Int) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(disabled) { if (disabled) open = false }
    val visibility = remember { MutableTransitionState(false) }
    visibility.targetState = open && !disabled
    val transition = rememberTransition(visibility, label = "Page size menu")
    val spec = islandAnimationSpec<Float>(IslandTransition.Dropdown)
    val opacity by transition.animateFloat(transitionSpec = { spec }, label = "Page size reveal") { if (it) 1f else 0f }
    val gap = with(LocalDensity.current) { 6.dp.roundToPx() }
    val position = remember(gap) {
        object : PopupPositionProvider {
            override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize,
                layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
                val above = anchorBounds.top - popupContentSize.height - gap
                val y = if (above >= 0) above else anchorBounds.bottom + gap
                return IntOffset(anchorBounds.left.coerceIn(0, (windowSize.width - popupContentSize.width).coerceAtLeast(0)),
                    y.coerceIn(0, (windowSize.height - popupContentSize.height).coerceAtLeast(0)))
            }
        }
    }
    Box {
        PageChip("$size 条/页  ⌄", accent, disabled, open) { open = !open }
        if (visibility.currentState || visibility.targetState || !visibility.isIdle) {
            val tokens = islandTokens
            val shape = RoundedCornerShape(tokens.borders.radiusLarge)
            Popup(position, onDismissRequest = { open = false }, properties = PopupProperties(focusable = true)) {
                Column(Modifier.graphicsLayer { alpha = opacity }.heightIn(max = 250.dp)
                    .background(tokens.colors.background, shape).border(1.dp, tokens.colors.border, shape)
                    .verticalScroll(rememberScrollState()).padding(6.dp)
                    .semantics { contentDescription = "选择每页条数" }, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (option in options) PageChip("$option 条/页", accent, !open, option == size) {
                        open = false
                        if (option != size) onChange(option)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickJumper(disabled: Boolean, onJump: (Int) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val tokens = islandTokens
    fun jump() {
        text.toLongOrNull()?.coerceAtMost(Int.MAX_VALUE.toLong())?.toInt()?.let(onJump)
        text = ""
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        PageText("跳至")
        BasicTextField(text, { text = it.filter { character -> character in '0'..'9' }.take(10) },
            Modifier.width(52.dp).border(1.dp, tokens.colors.border, RoundedCornerShape(12.dp))
                .onFocusChanged { if (!it.isFocused && text.isNotEmpty()) jump() }
                .semantics { contentDescription = "跳转到指定页" }.padding(10.dp),
            singleLine = true, enabled = !disabled,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { jump() }),
            textStyle = tokens.typography.style().copy(color = tokens.colors.text))
        PageText("页")
    }
}

@Preview(showBackground = true)
@Composable
private fun PaginationPreview() {
    Pagination(85, showSizeChanger = true, showQuickJumper = true, showTotal = true)
}
