package io.github.animalisland.compose.uikit.typewriter

import android.os.Build
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import io.github.animalisland.compose.motion.LocalIslandMotionSettings
import io.github.animalisland.compose.tokens.animation.IslandTimings
import io.github.animalisland.compose.tokens.islandTokens
import kotlinx.coroutines.delay
import kotlin.math.roundToLong

@Composable
fun Typewriter(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    speedMs: Int = IslandTimings.TypewriterStepMs,
    trigger: Any? = null,
    autoPlay: Boolean = true,
    style: TextStyle = TextStyle.Default,
    onDone: (() -> Unit)? = null,
    render: @Composable (AnnotatedString, Modifier) -> Unit = { visible, semantics ->
        BasicText(visible, semantics, style)
    },
) {
    val settings = LocalIslandMotionSettings.current
    val systemScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    val play = autoPlay && settings.enabled && speedMs > 0 && systemScale > 0f
    val step = (speedMs.toDouble() * settings.previewDurationMultiplier * systemScale).roundToLong().coerceAtLeast(1)
    val boundaries = remember(text.text) { text.boundaries() }
    var length by remember(text, trigger, autoPlay, speedMs) { mutableIntStateOf(if (play) 0 else text.length) }
    var delivered by remember(text, trigger, autoPlay, speedMs) { mutableStateOf(false) }
    val callback by rememberUpdatedState(onDone)
    LaunchedEffect(text, trigger, autoPlay, step, play, speedMs) {
        if (text.isEmpty() || delivered) return@LaunchedEffect
        if (play) {
            for (boundary in boundaries) {
                if (boundary <= length) continue
                delay(step)
                length = boundary
            }
        } else {
            length = text.length
        }
        delivered = true
        callback?.invoke()
    }
    val visible = if (!play) text else text.subSequence(0, length)
    render(visible, modifier.clearAndSetSemantics { this.text = text })
}

private fun AnnotatedString.boundaries(): List<Int> = buildList {
    if (Build.VERSION.SDK_INT >= 24) {
        val iterator = android.icu.text.BreakIterator.getCharacterInstance()
        iterator.setText(text)
        var next = iterator.next()
        while (next != android.icu.text.BreakIterator.DONE) {
            add(next)
            next = iterator.next()
        }
    } else {
        val iterator = java.text.BreakIterator.getCharacterInstance()
        iterator.setText(text)
        var next = iterator.next()
        while (next != java.text.BreakIterator.DONE) {
            add(next)
            next = iterator.next()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TypewriterPreview() {
    Typewriter(AnnotatedString("Hello, island"), autoPlay = false, style = islandTokens.typography.style())
}
