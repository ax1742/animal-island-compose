package io.github.animalisland.compose.uikit.back_top

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.animation.IslandTimings
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.R
import kotlinx.coroutines.launch

/** Overlay this within the target's non-scrolling viewport. A new scroll or drag can interrupt the return. */
@Composable
fun BackTop(
    target: ScrollState,
    modifier: Modifier = Modifier,
    visibilityHeight: Dp = 400.dp,
    onClick: (() -> Unit)? = null,
    durationMillis: Int? = null,
) {
    val threshold = with(LocalDensity.current) { visibilityHeight.roundToPx() }
    val shown = target.value > threshold
    val state = remember { MutableTransitionState(false) }
    state.targetState = shown
    val transition = rememberTransition(state, label = "Back top visibility")
    val spec = islandAnimationSpec<Float>(IslandTransition.BackTopControl)
    val progress by transition.animateFloat(transitionSpec = { spec }, label = "Back top reveal") { if (it) 1f else 0f }
    val scope = rememberCoroutineScope()
    if (!state.currentState && !shown && state.isIdle) return
    val scrollSpec = islandAnimationSpec<Float>(IslandTransition.ScrollToTop,
        durationMillis?.let { IslandTimings.BackTopScroll.copy(durationMs = it.coerceAtLeast(0)) })
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    val scale by animateFloatAsState(when { pressed -> 0.96f; hovered -> 1.08f; else -> 1f }, spec, label = "Rocket scale")
    val press by animateFloatAsState(if (pressed) 1f else 0f, spec, label = "Rocket press")
    val focusBorder = if (focused) Modifier.border(2.dp, islandTokens.colors.primary.normal, RoundedCornerShape(16.dp)) else Modifier
    Box(modifier.padding(end = 24.dp, bottom = 32.dp).graphicsLayer {
        alpha = progress
        translationY = 10.dp.toPx() * (1f - progress) + 2.dp.toPx() * press
        scaleX = scale
        scaleY = scale
    }.then(focusBorder).hoverable(source, enabled = shown).clickable(source, indication = null, enabled = shown,
        role = Role.Button) {
        scope.launch { target.animateScrollTo(0, scrollSpec) }
        onClick?.invoke()
    }) {
        Image(painterResource(R.drawable.island_back_top_rocket), "返回顶部", Modifier.size(64.dp))
    }
}

@Preview
@Composable
private fun BackTopPreview() {
    BackTop(remember { ScrollState(480) })
}
