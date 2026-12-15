package io.github.animalisland.compose.uikit

import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.tokens.ButtonType
import io.github.animalisland.compose.tokens.ControlInteraction
import io.github.animalisland.compose.tokens.IslandButtonStyles
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.IslandStyles
import io.github.animalisland.compose.tokens.IslandThemes
import org.junit.Assert.assertEquals
import org.junit.Test

class ButtonSurfaceTest {
    private val themes = listOf(IslandThemes.Default, IslandThemes.Dark)

    @Test
    fun buttonGeometryMatchesUpstream() {
        for (theme in themes) {
            assertEquals(16.dp, IslandStyles.button(IslandSize.Small, theme).cornerRadius)
            assertEquals(50.dp, IslandStyles.button(IslandSize.Middle, theme).cornerRadius)
            assertEquals(24.dp, IslandStyles.button(IslandSize.Large, theme).cornerRadius)
            for (danger in listOf(false, true)) {
                val states = ControlInteraction.entries.associateWith {
                    IslandButtonStyles.resolve(theme, ButtonType.Primary, it, danger, false, false, false)
                }
                val rest = states.getValue(ControlInteraction.Rest)
                val hover = states.getValue(ControlInteraction.Hover)
                val press = states.getValue(ControlInteraction.Pressed)
                assertEquals(5.dp, rest.shadow.offsetY)
                assertEquals(6.dp, hover.shadow.offsetY)
                assertEquals(1.dp, press.shadow.offsetY)
                assertEquals(2.dp, press.offsetY)
                for (visual in states.values) {
                    assertEquals(0.dp, visual.shadow.blur)
                    assertEquals(rest.shadow.color, visual.shadow.color)
                }
            }
        }
    }

    @Test
    fun disabledOrLoadingDuringPressReturnsToFixedSurface() {
        for (theme in themes) for (type in ButtonType.entries) for (ghost in listOf(false, true)) {
            for ((disabled, loading) in listOf(true to false, false to true, true to true)) {
                fun visual(state: ControlInteraction) =
                    IslandButtonStyles.resolve(theme, type, state, true, ghost, disabled, loading)
                val pressed = visual(ControlInteraction.Pressed)
                assertEquals(visual(ControlInteraction.Rest), pressed)
                assertEquals(0.dp, pressed.offsetY)
                assertEquals(0f, pressed.shadow.color.alpha)
                assertEquals(if (disabled) 0.5f else 1f, pressed.opacity)
            }
        }
    }
}
