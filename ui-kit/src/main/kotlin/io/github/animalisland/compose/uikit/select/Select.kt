package io.github.animalisland.compose.uikit.select

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAction
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.internal.AnchorPosition

data class SelectOption(val key: String, val label: String)
enum class SelectVariant { Default, Game }
enum class SelectFilterField { Label, Key }

@Composable
fun Select(
    options: List<SelectOption>,
    modifier: Modifier = Modifier,
    value: String? = null,
    defaultValue: String = "",
    placeholder: String = "请选择",
    disabled: Boolean = false,
    variant: SelectVariant = SelectVariant.Default,
    allowClear: Boolean = false,
    onClear: () -> Unit = {},
    clearLabel: String = "清除",
    showSearch: Boolean = false,
    filterOption: Boolean = true,
    optionFilterProp: SelectFilterField = SelectFilterField.Label,
    filter: ((String, SelectOption) -> Boolean)? = null,
    onSearch: (String) -> Unit = {},
    notFoundContent: (@Composable () -> Unit)? = null,
    accessibilityLabel: String? = null,
    onChange: (String) -> Unit = {},
) {
    var inner by rememberSaveable { mutableStateOf(defaultValue) }
    var open by rememberSaveable { mutableStateOf(false) }
    var search by rememberSaveable { mutableStateOf<String?>(null) }
    var currentActive by rememberSaveable { mutableStateOf<String?>(null) }
    val current = value ?: inner
    val label = options.firstOrNull { it.key == current }?.label.orEmpty()
    val query = search.orEmpty()
    val shown = if (!showSearch || query.isEmpty() || !filterOption) options else options.filter {
        filter?.invoke(query, it) ?: (if (optionFilterProp == SelectFilterField.Key) it.key else it.label).contains(query, ignoreCase = true)
    }
    val trigger = remember { FocusRequester() }
    val panel = remember { FocusRequester() }
    val close = {
        open = false
        currentActive = null
        if (search.orEmpty().isNotEmpty()) onSearch("")
        search = null
    }
    val pick = { key: String ->
        if (value == null) inner = key
        onChange(key)
        close()
        trigger.requestFocus()
        Unit
    }
    LaunchedEffect(disabled) { if (disabled && open) close() }
    LaunchedEffect(open, shown, current) {
        if (open && shown.none { it.key == currentActive }) {
            currentActive = shown.firstOrNull { it.key == current }?.key ?: shown.firstOrNull()?.key
        }
    }
    val onKey: (KeyEvent) -> Boolean = onKey@{ event ->
        if (disabled || event.type != KeyEventType.KeyDown) return@onKey false
        if (!open) {
            return@onKey when (event.key) {
                Key.Enter, Key.DirectionDown, Key.DirectionUp -> { open = true; true }
                Key.Spacebar -> if (!showSearch) { open = true; true } else false
                else -> false
            }
        }
        val activeIndex = shown.indexOfFirst { it.key == currentActive }
        when (event.key) {
            Key.Escape -> {
                if (query.isNotEmpty()) { search = null; onSearch("") }
                else { close(); trigger.requestFocus() }
            }
            Key.DirectionDown, Key.DirectionUp -> if (shown.isNotEmpty()) {
                val delta = if (event.key == Key.DirectionDown) 1 else -1
                val next = if (activeIndex < 0) (if (delta == 1) 0 else shown.lastIndex) else (activeIndex + delta).mod(shown.size)
                currentActive = shown[next].key
            }
            Key.MoveHome, Key.MoveEnd -> currentActive = if (event.key == Key.MoveHome) shown.firstOrNull()?.key else shown.lastOrNull()?.key
            Key.Enter, Key.Spacebar -> {
                if (event.key == Key.Spacebar && showSearch) return@onKey false
                currentActive?.let(pick)
            }
            else -> return@onKey false
        }
        true
    }
    val interaction = remember { MutableInteractionSource() }
    val hover by interaction.collectIsHoveredAsState()
    val focus by interaction.collectIsFocusedAsState()
    val border by animateColorAsState(if (hover || focus) Color(0xFFD4C4A8) else Color(0xFFE8DCC8),
        islandAnimationSpec(IslandTransition.Dropdown), label = "Select border")
    val arrow by animateFloatAsState(if (open) 180f else 0f,
        islandAnimationSpec(IslandTransition.Dropdown), label = "Select arrow")
    val style = islandTokens.typography.style(weight = FontWeight.SemiBold).copy(color = Color(0xFF725D42))
    Box(modifier.widthIn(min = 140.dp)) {
        Row(Modifier.heightIn(min = 48.dp).background(Color.White, RoundedCornerShape(12.dp))
            .border(2.dp, border, RoundedCornerShape(12.dp))
            .hoverable(interaction, enabled = !disabled)
            .semantics { stateDescription = if (open) "Expanded" else "Collapsed" }
            .padding(horizontal = 13.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (showSearch) {
                val text = search ?: label
                BasicTextField(text, { next -> search = next; onSearch(next); open = true },
                    modifier = Modifier.weight(1f).focusRequester(trigger).onPreviewKeyEvent(onKey).semantics {
                        if (accessibilityLabel != null) contentDescription = accessibilityLabel
                    },
                    enabled = !disabled, singleLine = true, textStyle = style, interactionSource = interaction,
                    decorationBox = { field ->
                        Box {
                            if (text.isEmpty()) BasicText(placeholder, style = style.copy(color = Color(0xFFA09080)))
                            field()
                        }
                    })
            } else {
                BasicText(label.ifEmpty { placeholder }, Modifier.weight(1f)
                    .focusRequester(trigger).onPreviewKeyEvent(onKey).clickable(interactionSource = interaction, indication = null,
                        enabled = !disabled, role = Role.Button, onClick = { if (open) close() else open = true })
                    .semantics { if (accessibilityLabel != null) contentDescription = accessibilityLabel },
                    style = if (label.isEmpty()) style.copy(color = Color(0xFFA09080)) else style)
            }
            if (allowClear && current.isNotEmpty() && !disabled) {
                BasicText("×", Modifier.islandAction { onClear(); pick("") }
                    .semantics { contentDescription = clearLabel }.padding(4.dp), style = style)
            }
            BasicText("⌄", Modifier.graphicsLayer { rotationZ = arrow }.islandAction(enabled = !disabled) {
                if (open) close() else { open = true; if (showSearch) trigger.requestFocus() }
            }.padding(4.dp), style = style)
        }
        if (open && !disabled) {
            val gap = with(LocalDensity.current) { 6.dp.roundToPx() }
            Popup(remember(gap, variant) { AnchorPosition(gap, variant == SelectVariant.Game) },
                onDismissRequest = { close() }, properties = PopupProperties(focusable = !showSearch)) {
                val alpha = remember { Animatable(0f) }
                val preset = islandAnimationSpec<Float>(IslandTransition.Dropdown)
                val list = rememberLazyListState()
                LaunchedEffect(preset) { alpha.animateTo(1f, preset) }
                LaunchedEffect(Unit) { if (!showSearch) panel.requestFocus() }
                LaunchedEffect(currentActive, shown) {
                    val index = shown.indexOfFirst { it.key == currentActive }
                    if (index >= 0 && list.layoutInfo.visibleItemsInfo.none { it.index == index }) list.scrollToItem(index)
                }
                LazyColumn(Modifier.widthIn(min = 140.dp, max = 275.dp).heightIn(max = 280.dp)
                    .graphicsLayer { this.alpha = alpha.value }
                    .background(Color(0xFFFFEEA0), RoundedCornerShape(28.dp))
                    .focusRequester(panel).onPreviewKeyEvent(onKey).focusable(!showSearch).selectableGroup()
                    .padding(vertical = 12.dp), state = list) {
                    if (shown.isEmpty()) {
                        item {
                            Box(Modifier.fillMaxWidth().padding(14.dp), contentAlignment = Alignment.Center) {
                                if (notFoundContent == null) BasicText("暂无数据", style = style) else notFoundContent()
                            }
                        }
                    }
                    items(shown, key = { it.key }) { option ->
                        val pointer = remember { MutableInteractionSource() }
                        val hovered by pointer.collectIsHoveredAsState()
                        LaunchedEffect(hovered) { if (hovered) currentActive = option.key }
                        val active = currentActive == option.key
                        val selected = current == option.key
                        Box(Modifier.fillMaxWidth().heightIn(min = 44.dp).selectable(selected, interactionSource = pointer,
                            indication = null, role = Role.RadioButton, onClick = { pick(option.key) })
                            .padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                            if (active) SelectMarker(Modifier.align(Alignment.CenterStart))
                            if (selected) Box(Modifier.width(98.dp).size(width = 98.dp, height = 14.dp)
                                .background(Color(0xFFFFCC00).copy(alpha = 0.3f), RoundedCornerShape(7.dp)))
                            BasicText(option.label, Modifier.padding(horizontal = 14.dp),
                                style = style.copy(fontWeight = if (active || selected) FontWeight.Bold else FontWeight.Medium))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectMarker(modifier: Modifier) {
    val progress = remember { Animatable(0f) }
    val preset = islandAnimationSpec<Float>(IslandTransition.Cursor)
    LaunchedEffect(preset) { progress.animateTo(1f, preset) }
    Canvas(modifier.size(10.dp, 14.dp).graphicsLayer {
        alpha = progress.value
        translationX = (-16).dp.toPx() * (1f - progress.value)
    }) {
        val triangle = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, size.height / 2)
            lineTo(0f, size.height)
            close()
        }
        drawPath(triangle, Color(0xFFF5A623))
    }
}

@Preview(showBackground = true)
@Composable
fun SelectPreview() {
    Select(listOf(SelectOption("tea", "Tea")), defaultValue = "tea")
}
