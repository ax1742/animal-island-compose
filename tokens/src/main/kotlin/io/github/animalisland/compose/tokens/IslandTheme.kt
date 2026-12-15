package io.github.animalisland.compose.tokens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.tokens.animation.IslandAnimationTokens

@Immutable
data class IslandColorState(
    val normal: Color,
    val hover: Color,
    val active: Color,
)

@Immutable
data class IslandColors(
    val primary: IslandColorState = IslandColorState(Color(0xFF19C8B9), Color(0xFF3DD4C6), Color(0xFF50B9AB)),
    val primaryBackground: Color = Color(0xFFE6F9F6),
    val success: IslandColorState = IslandColorState(Color(0xFF6FBA2C), Color(0xFF85CC45), Color(0xFF5A9E1E)),
    val warning: IslandColorState = IslandColorState(Color(0xFFF5C31C), Color(0xFFF7D04A), Color(0xFFDBA90E)),
    val error: IslandColorState = IslandColorState(Color(0xFFE05A5A), Color(0xFFE87878), Color(0xFFC94444)),
    val text: Color = Color(0xFF794F27),
    val textSecondary: Color = Color(0xFF9F927D),
    val textMuted: Color = Color(0xFF794F27),
    val textDisabled: Color = Color(0xFFC4B89E),
    val border: Color = Color(0xFFDCD8D1),
    val borderHover: Color = Color(0xFF827157),
    val borderLight: Color = Color(0xFFE8E2D6),
    val background: Color = Color(0xFFF8F8F0),
    val backgroundSecondary: Color = Color(0xFFF0E8D8),
    val backgroundDisabled: Color = Color(0xFFF0ECE2),
    val mask: Color = Color.Black.copy(alpha = 0.35f),
    val actionPressed: Color = Color.Black.copy(alpha = 0.30f),
    val actionHighlight: Color = Color.Black.copy(alpha = 0.10f),
)

@Immutable
data class IslandSpacing(
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
)

@Immutable
data class IslandBorders(
    val radiusSmall: Dp = 16.dp,
    val radiusBase: Dp = 18.dp,
    val radiusLarge: Dp = 24.dp,
    val width: Dp = 2.dp,
)

@Immutable
data class IslandShadow(
    val offsetX: Dp,
    val offsetY: Dp,
    val blur: Dp,
    val spread: Dp,
    val color: Color,
)

@Immutable
data class IslandShadows(
    val small: IslandShadow = IslandShadow(0.dp, 2.dp, 4.dp, 0.dp, Color(0xFF3D3428).copy(alpha = 0.06f)),
    val base: IslandShadow = IslandShadow(0.dp, 3.dp, 10.dp, 0.dp, Color(0xFF3D3428).copy(alpha = 0.10f)),
    val large: IslandShadow = IslandShadow(0.dp, 8.dp, 24.dp, 0.dp, Color(0xFF3D3428).copy(alpha = 0.14f)),
)

@Immutable
data class IslandControlHeights(
    val small: Dp = 32.dp,
    val base: Dp = 40.dp,
    val large: Dp = 48.dp,
)

@Immutable
data class IslandTokens(
    val colors: IslandColors = IslandColors(),
    val typography: IslandTypography = IslandTypography(),
    val spacing: IslandSpacing = IslandSpacing(),
    val borders: IslandBorders = IslandBorders(),
    val shadows: IslandShadows = IslandShadows(),
    val controlHeights: IslandControlHeights = IslandControlHeights(),
    val animation: IslandAnimationTokens = IslandAnimationTokens(),
    val picker: PickerColors = PickerColors(),
)

object IslandThemes {
    val Default = IslandTokens()

    // Android extension. Only runtime theme values change in this palette.
    val Dark = Default.copy(
        picker = PickerColors(
            trigger = Color(0xFF342B20), disabled = Color(0xFF3D3428), value = Color(0xFFF1DFC3),
            hint = Color(0xFFCCB99A), icon = Color(0xFFCCB99A), panel = Color(0xFF342B20),
            border = Color(0xFF6C5B47), divider = Color(0xFF514637), heading = Color(0xFFCCB99A),
            item = Color(0xFFF1DFC3), selectedInk = Color(0xFF342B20), confirm = Color(0xFF514637),
        ),
        colors = IslandColors(
            primary = IslandColorState(Color(0xFF54DACB), Color(0xFF78E8DA), Color(0xFF4DBBAD)),
            primaryBackground = Color(0xFF233E38),
            success = IslandColorState(Color(0xFF9ED867), Color(0xFFB2E883), Color(0xFF79B446)),
            warning = IslandColorState(Color(0xFFFFD465), Color(0xFFFFE293), Color(0xFFE2B64F)),
            error = IslandColorState(Color(0xFFFF9090), Color(0xFFFFAAAA), Color(0xFFF17676)),
            text = Color(0xFFF1DFC3),
            textSecondary = Color(0xFFCCB99A),
            textMuted = Color(0xFFC4AF90),
            textDisabled = Color(0xFF967F62),
            border = Color(0xFF6C5B47),
            borderHover = Color(0xFFAA9475),
            borderLight = Color(0xFF514637),
            background = Color(0xFF282219),
            backgroundSecondary = Color(0xFF342B20),
            backgroundDisabled = Color(0xFF3D3428),
            mask = Color.Black.copy(alpha = 0.60f),
            actionPressed = Color.White.copy(alpha = 0.16f),
            actionHighlight = Color.White.copy(alpha = 0.09f),
        ),
    )
}

val LocalIslandTokens = staticCompositionLocalOf { IslandThemes.Default }

val islandTokens: IslandTokens
    @Composable get() = LocalIslandTokens.current

// Less-only aliases are fixed at the baseline, including under a runtime theme override.
object IslandSourceDefaults {
    val checkboxFocusYellow = IslandThemes.Default.colors.warning.normal
    val shadowColorLight = Color(0xFF3D3428).copy(alpha = 0.08f)
}
