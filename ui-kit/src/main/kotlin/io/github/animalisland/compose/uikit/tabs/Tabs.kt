package io.github.animalisland.compose.uikit.tabs

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.IslandAndroidLayout
import io.github.animalisland.compose.tokens.islandTokens

data class TabItem(
    val key: String,
    val label: String,
    val labelContent: (@Composable (Color) -> Unit)? = null,
    val content: @Composable () -> Unit,
)

@Composable
fun Tabs(
    items: List<TabItem>,
    modifier: Modifier = Modifier,
    defaultActiveKey: String? = null,
    activeKey: String? = null,
    onChange: ((String) -> Unit)? = null,
    shadow: Boolean = true,
    accessibilityLabel: String? = null,
) {
    var internalKey by rememberSaveable { mutableStateOf(defaultActiveKey ?: items.firstOrNull()?.key) }
    val selectedKey = activeKey ?: internalKey
    val keys = items.map { it.key }
    val focus = remember(keys) { keys.associateWith { FocusRequester() } }
    val tokens = islandTokens
    val shape = RoundedCornerShape(tokens.borders.radiusLarge)
    val select: (String) -> Unit = { next ->
        if (activeKey == null) internalKey = next
        onChange?.invoke(next)
    }
    Column(modifier.clip(shape).background(tokens.colors.background).border(1.dp, tokens.colors.borderLight, shape)) {
        Row(Modifier.fillMaxWidth().background(tokens.colors.backgroundSecondary.copy(alpha = 0.6f))
            .selectableGroup()
            .semantics { if (accessibilityLabel != null) contentDescription = accessibilityLabel }
            .onPreviewKeyEvent { event ->
                val current = keys.indexOf(selectedKey)
                if (event.type != KeyEventType.KeyDown || current < 0) return@onPreviewKeyEvent false
                val next = when (event.key) {
                    Key.DirectionRight -> (current + 1) % keys.size
                    Key.DirectionLeft -> (current + keys.size - 1) % keys.size
                    Key.MoveHome -> 0
                    Key.MoveEnd -> keys.lastIndex
                    else -> return@onPreviewKeyEvent false
                }
                val id = keys[next]
                select(id)
                focus[id]?.requestFocus()
                true
            }
            .horizontalScroll(rememberScrollState()).padding(tokens.spacing.lg),
            horizontalArrangement = Arrangement.spacedBy(tokens.spacing.xs)) {
            for (item in items) key(item.key) {
                TabHeader(item, selectedKey == item.key, shadow, focus.getValue(item.key)) { select(item.key) }
            }
        }
        Box(Modifier.fillMaxWidth().heightIn(min = 2.dp).background(tokens.colors.borderLight))
        val active = items.firstOrNull { it.key == selectedKey }
        key(active?.key) {
            val state = remember { MutableTransitionState(false).apply { targetState = true } }
            val transition = rememberTransition(state, label = "Tab panel")
            val spec = islandAnimationSpec<Float>(IslandTransition.Page)
            val opacity by transition.animateFloat(transitionSpec = { spec }, label = "Tab panel reveal") { if (it) 1f else 0f }
            Box(Modifier.fillMaxWidth().heightIn(min = 60.dp).focusable()
                .semantics { if (active != null) paneTitle = active.label }
                .padding(tokens.spacing.xl).graphicsLayer {
                    alpha = opacity
                    translationY = 4.dp.toPx() * (1 - opacity)
                }) { active?.content?.invoke() }
        }
    }
}

@Composable
private fun TabHeader(item: TabItem, selected: Boolean, shadow: Boolean, focus: FocusRequester, onClick: () -> Unit) {
    val tokens = islandTokens
    val shape = RoundedCornerShape(tokens.borders.radiusLarge)
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val fill by animateColorAsState(when {
        selected -> Color(0xFF0CC0B5)
        hovered -> Color(0x1A19C8B9)
        else -> tokens.colors.background.copy(alpha = 0f)
    }, islandAnimationSpec(IslandTransition.Toggle), label = "Tab fill")
    val ink by animateColorAsState(if (selected) Color(0xFFFFF9E3) else tokens.colors.text,
        islandAnimationSpec(IslandTransition.Toggle), label = "Tab text")
    val scale by androidx.compose.animation.core.animateFloatAsState(if (selected) 1.2f else 1f,
        islandAnimationSpec(IslandTransition.Toggle), label = "Tab dot")
    Row(Modifier.focusRequester(focus)
        .then(if (selected && shadow) Modifier.shadow(3.dp, shape) else Modifier)
        .clip(shape).background(fill, shape)
        .then(if (focused) Modifier.border(2.dp, tokens.colors.primary.normal, shape) else Modifier)
        .selectable(selected, interactionSource = source, indication = null, role = Role.Tab, onClick = onClick)
        .heightIn(min = IslandAndroidLayout.minimumInteractiveTarget)
        .padding(horizontal = tokens.spacing.lg, vertical = tokens.spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(tokens.spacing.sm), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(7.dp).graphicsLayer { scaleX = scale; scaleY = scale }
            .then(if (selected) Modifier.background(ink, CircleShape) else Modifier.border(1.dp, ink, CircleShape)))
        item.labelContent?.invoke(ink) ?: BasicText(item.label, style = tokens.typography.style(
            weight = if (selected) FontWeight.SemiBold else FontWeight.Medium).copy(color = ink))
    }
}

@Preview(showBackground = true)
@Composable
private fun TabsPreview() {
    Tabs(listOf(TabItem("one", "One") { BasicText("First panel") }, TabItem("two", "Two") { BasicText("Second panel") }))
}
