package io.github.animalisland.compose.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class ButtonType { Default, Primary, Dashed, Text, Link }
enum class ControlInteraction { Rest, Hover, Pressed }

@Immutable
data class ButtonVisual(
    val foreground: Color,
    val background: Color,
    val border: Color = Color.Transparent,
    val borderWidth: Dp = 2.dp,
    val offsetY: Dp = 0.dp,
    val shadow: IslandShadow = IslandShadow(0.dp, 0.dp, 0.dp, 0.dp, Color.Transparent),
    val opacity: Float = 1f,
    val dashed: Boolean = false,
)

object IslandButtonStyles {
    val focusWidth = 2.dp
    val focusGap = 2.dp
    val dashLength = 5.dp
    val dashGap = 3.dp

    fun resolve(
        tokens: IslandTokens,
        type: ButtonType,
        state: ControlInteraction,
        danger: Boolean,
        ghost: Boolean,
        disabled: Boolean,
        loading: Boolean,
    ): ButtonVisual {
        val colors = tokens.colors
        val interaction = if (disabled || loading) ControlInteraction.Rest else state
        val hovered = interaction == ControlInteraction.Hover
        val pressed = interaction == ControlInteraction.Pressed
        val primary = colorFor(colors.primary, interaction)
        val error = colorFor(colors.error, interaction)
        val empty = ButtonVisual(Color.Transparent, Color.Transparent)
        val shadow = if (hovered && type == ButtonType.Default) tokens.shadows.base else tokens.shadows.small
        var visual = when (type) {
            ButtonType.Default, ButtonType.Dashed -> ButtonVisual(
                foreground = when {
                    danger -> Color(0xFFE05A5A)
                    hovered || pressed -> primary
                    else -> colors.text
                },
                background = colors.background,
                border = when {
                    danger -> error
                    hovered || pressed -> primary
                    else -> colors.border
                },
                borderWidth = tokens.borders.width,
                offsetY = if (hovered) (-1).dp else 0.dp,
                shadow = shadow,
                dashed = type == ButtonType.Dashed,
            )
            ButtonType.Primary -> {
                val background = if (danger) error else Color(0xFFF8F8F0)
                val hard = with(IslandStyles.primaryButtonShadows) {
                    when (interaction) {
                        ControlInteraction.Rest -> rest
                        ControlInteraction.Hover -> hover
                        ControlInteraction.Pressed -> this.pressed
                    }
                }
                ButtonVisual(
                    foreground = if (danger) Color.White else Color(0xFF794F27),
                    background = background,
                    border = background,
                    borderWidth = tokens.borders.width,
                    offsetY = when (interaction) {
                        ControlInteraction.Rest -> 0.dp
                        ControlInteraction.Hover -> (-1).dp
                        ControlInteraction.Pressed -> 2.dp
                    },
                    shadow = if (danger) hard.copy(color = colors.error.active) else hard,
                )
            }
            ButtonType.Text -> empty.copy(
                foreground = if (danger) Color.White else colors.text,
                background = when {
                    pressed -> Color(0xFFEBDECA)
                    hovered -> colors.backgroundSecondary
                    else -> Color.Transparent
                },
            )
            ButtonType.Link -> empty.copy(
                foreground = if (danger) Color.White else primary,
                opacity = if (hovered) 0.85f else 1f,
            )
        }
        if (ghost) {
            val interactionShadow = when (type) {
                ButtonType.Default, ButtonType.Primary -> if (hovered || pressed) visual.shadow else empty.shadow
                else -> empty.shadow
            }
            visual = visual.copy(background = Color.Transparent, shadow = interactionShadow)
            if (type == ButtonType.Primary) {
                visual = visual.copy(
                    foreground = if (hovered) colors.primary.hover else colors.primary.normal,
                    border = if (hovered) colors.primary.hover else visual.border,
                    background = when {
                        hovered -> Color(0xFF19C8B9).copy(alpha = 0.08f)
                        pressed -> if (danger) error else Color(0xFFF8F8F0)
                        else -> Color.Transparent
                    },
                )
            }
        }
        if (loading) {
            visual = visual.copy(
                foreground = Color.White,
                background = Color(0xFF0EC4B6),
                border = Color(0xFF4DE2DA),
                borderWidth = 4.dp,
                shadow = empty.shadow,
                dashed = false,
            )
        }
        return if (disabled) visual.copy(opacity = 0.5f, shadow = empty.shadow) else visual
    }

    private fun colorFor(state: IslandColorState, interaction: ControlInteraction): Color = when (interaction) {
        ControlInteraction.Rest -> state.normal
        ControlInteraction.Hover -> state.hover
        ControlInteraction.Pressed -> state.active
    }
}
