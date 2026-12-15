package io.github.animalisland.compose.uikit.collapse

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.IslandIconSize
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.R
import kotlin.math.roundToInt

@Composable
fun Collapse(
    question: @Composable () -> Unit,
    answer: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    defaultExpanded: Boolean = false,
    disabled: Boolean = false,
) {
    var expanded by rememberSaveable { mutableStateOf(defaultExpanded) }
    val header = remember { FocusRequester() }
    var answerFocused by remember { mutableStateOf(false) }
    LaunchedEffect(expanded, disabled) {
        if (!expanded && answerFocused && !disabled) header.requestFocus()
    }
    val appearance = islandTokens
    val shape = RoundedCornerShape(appearance.borders.radiusBase)
    val current = if (expanded) 1f else 0f
    val visible by animateFloatAsState(current, islandAnimationSpec(IslandTransition.Expand), label = "Collapse height")
    val decoration by animateFloatAsState(current, islandAnimationSpec(IslandTransition.Press), label = "Collapse decoration")
    val inset by animateDpAsState(if (expanded) appearance.spacing.xl else 0.dp,
        islandAnimationSpec(IslandTransition.Press), label = "Collapse padding")
    val iconColor by animateColorAsState(if (expanded) appearance.colors.primary.active else appearance.colors.primary.normal,
        islandAnimationSpec(IslandTransition.Press), label = "Collapse indicator color")
    Column(modifier.fillMaxWidth().graphicsLayer { alpha = if (disabled) 0.6f else 1f }
        .clip(shape).background(appearance.colors.background).border(appearance.borders.width, appearance.colors.border, shape)) {
        Row(
            Modifier.fillMaxWidth().focusRequester(header)
                .clickable(enabled = !disabled, role = Role.Button) { expanded = !expanded }
                .semantics { stateDescription = if (expanded) "Expanded" else "Collapsed" }
                .padding(horizontal = appearance.spacing.xl, vertical = appearance.spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(appearance.spacing.md),
        ) {
            Box(Modifier.size(28.dp).graphicsLayer { rotationZ = decoration * 180f }.background(iconColor, CircleShape)
                .clearAndSetSemantics { hideFromAccessibility() },
                contentAlignment = Alignment.Center) {
                BasicText(if (expanded) "−" else "+",
                    style = appearance.typography.style(18.sp, FontWeight.Bold).copy(color = Color.White, lineHeight = 18.sp))
            }
            Box(Modifier.weight(1f)) { question() }
            Image(painterResource(R.drawable.island_fish), null,
                Modifier.size(IslandIconSize.collapseFish).graphicsLayer { rotationZ = decoration * 45f })
        }
        val hidden = if (!expanded) Modifier.clearAndSetSemantics { hideFromAccessibility() } else Modifier
        Layout(
            content = {
                Box(Modifier.fillMaxWidth().onFocusChanged { answerFocused = it.hasFocus }
                    .then(hidden).padding(start = appearance.spacing.xl, end = appearance.spacing.xl, bottom = inset)) {
                    answer()
                }
            },
            modifier = Modifier.fillMaxWidth().clipToBounds(),
        ) { measurables, constraints ->
            val child = measurables.single().measure(constraints.copy(minHeight = 0))
            val height = (child.height * visible).roundToInt().coerceIn(constraints.minHeight, constraints.maxHeight)
            layout(child.width, height) { child.placeRelative(0, 0) }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CollapsePreview() {
    Collapse(question = { BasicText("Which island?") }, answer = { BasicText("This island.") }, defaultExpanded = true)
}
