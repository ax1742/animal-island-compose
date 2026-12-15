package io.github.animalisland.compose.uikit.internal

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import kotlinx.coroutines.flow.first

@Composable
internal fun IslandOverlay(
    onDismissRequest: () -> Unit,
    dismissOnBackPress: Boolean = true,
    content: @Composable () -> Unit,
) {
    Dialog(onDismissRequest, DialogProperties(dismissOnBackPress = dismissOnBackPress,
        dismissOnClickOutside = false, usePlatformDefaultWidth = false)) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect { window?.setDimAmount(0f) }
        content()
    }
}

@Composable
internal fun IslandDialogLayer(
    open: Boolean,
    onDismiss: () -> Unit,
    maskClosable: Boolean,
    maskColor: Color,
    maskModifier: Modifier,
    maskMotion: IslandTransition,
    panelMotion: IslandTransition,
    accessibilityLabel: String,
    returnFocus: FocusRequester? = null,
    content: @Composable BoxWithConstraintsScope.(Float) -> Unit,
) {
    val state = remember { MutableTransitionState(false) }
    state.targetState = open
    val motion = rememberTransition(state, label = accessibilityLabel)
    val maskSpec = islandAnimationSpec<Float>(maskMotion)
    val panelSpec = islandAnimationSpec<Float>(panelMotion)
    val shade by motion.animateFloat(transitionSpec = { maskSpec }, label = "Scrim") { if (it) 1f else 0f }
    val progress by motion.animateFloat(transitionSpec = { panelSpec }, label = "Panel") { if (it) 1f else 0f }
    val close by rememberUpdatedState(onDismiss)
    val canClose by rememberUpdatedState(maskClosable && open)
    val mounted = state.currentState || state.targetState || !state.isIdle
    IslandReturnFocus(open, mounted, returnFocus)
    if (mounted) {
        IslandOverlay({ if (open) close() }) {
            BoxWithConstraints(Modifier.fillMaxSize().onPreviewKeyEvent {
                when {
                    !open -> true
                    it.type == KeyEventType.KeyDown && it.key == Key.Escape -> {
                        close()
                        true
                    }
                    else -> false
                }
            }.then(if (open) Modifier.semantics { paneTitle = accessibilityLabel } else Modifier.semantics { hideFromAccessibility() })) {
                Box(Modifier.fillMaxSize().then(maskModifier).graphicsLayer { alpha = shade }.background(maskColor)
                    .pointerInput(Unit) { detectTapGestures { if (canClose) close() } })
                content(progress)
                if (!open) Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { } })
            }
        }
    }
}

@Composable
internal fun IslandInitialFocus(open: Boolean, requester: FocusRequester) {
    val window = LocalWindowInfo.current
    LaunchedEffect(open, requester, window) {
        if (!open) return@LaunchedEffect
        snapshotFlow { window.isWindowFocused }.first { it }
        withFrameNanos { }
        requester.requestFocus()
    }
}

@Composable
internal fun IslandReturnFocus(open: Boolean, mounted: Boolean, requester: FocusRequester?) {
    val window = LocalWindowInfo.current
    var wasOpen by remember { mutableStateOf(false) }
    LaunchedEffect(open, mounted, requester, window) {
        if (open) {
            wasOpen = true
        } else if (!mounted && wasOpen) {
            if (requester != null) {
                snapshotFlow { window.isWindowFocused }.first { it }
                withFrameNanos { }
                try {
                    requester.requestFocus()
                } catch (_: IllegalStateException) {
                    // The caller can remove the opener while the overlay closes.
                }
            }
            wasOpen = false
        }
    }
}
