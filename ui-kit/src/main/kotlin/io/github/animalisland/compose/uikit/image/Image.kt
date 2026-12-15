package io.github.animalisland.compose.uikit.image

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.Image as ComposeImage
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAction
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.R
import io.github.animalisland.compose.uikit.internal.IslandBitmap
import io.github.animalisland.compose.uikit.internal.IslandInitialFocus
import io.github.animalisland.compose.uikit.internal.IslandOverlay
import io.github.animalisland.compose.uikit.internal.IslandReturnFocus
import io.github.animalisland.compose.uikit.internal.rememberIslandBitmap

enum class ImageVariant { Default, Bordered, Stamp }
enum class ImageColor(internal val fill: Long, internal val ink: Long = 0xFF725D42) {
    White(0xFFFFFFFF), Default(0xFFF7F3DF), AppPink(0xFFFDE4E8, 0xFFA85565), Purple(0xFFF0E8FF, 0xFF6A3A9A),
    AppBlue(0xFFE8EDFF, 0xFF4A5A8A), AppYellow(0xFFFFF8E0, 0xFF7A6528), AppOrange(0xFFFFF0E8, 0xFF8A4A2A),
    AppTeal(0xFFE8FAF5, 0xFF2A6B5A), AppGreen(0xFFE8F5E8, 0xFF3A6B3A), AppRed(0xFFFFE8E8, 0xFF9A3A3A),
    LimeGreen(0xFFF5F8E0, 0xFF5A6B28), YellowGreen(0xFFFFFDE8, 0xFF6A5A28), Brown(0xFFF5F0E0, 0xFF5A4A2A),
    WarmPeachPink(0xFFFFF0E8, 0xFF8A4A2A),
}

@Composable
fun Image(
    src: String, modifier: Modifier = Modifier, alt: String? = null, width: Dp? = null, height: Dp? = null,
    color: ImageColor = ImageColor.White, variant: ImageVariant = ImageVariant.Default, stampYear: String? = null,
    lazy: Boolean = false, preview: Boolean = true, onLoad: (() -> Unit)? = null, onError: (() -> Unit)? = null,
) {
    var started by remember(src, lazy) { mutableStateOf(!lazy) }
    val state by rememberIslandBitmap(src.takeIf { started }, 2048)
    val loaded by rememberUpdatedState(onLoad)
    val failed by rememberUpdatedState(onError)
    LaunchedEffect(src, state) {
        when (state) {
            is IslandBitmap.Ready -> loaded?.invoke()
            IslandBitmap.Error -> failed?.invoke()
            IslandBitmap.Pending -> Unit
        }
    }
    val bitmap = (state as? IslandBitmap.Ready)?.bitmap
    val painter = remember(bitmap) { bitmap?.let { BitmapPainter(it) } }
    val observed = modifier.onGloballyPositioned {
        val bounds = it.boundsInWindow()
        if (bounds.width > 0 && bounds.height > 0) started = true
    }
    ImageFrame(painter, state == IslandBitmap.Error, observed, alt, width, height, color, variant, stampYear, preview)
}

@Composable
fun Image(
    painter: Painter, modifier: Modifier = Modifier, alt: String? = null, width: Dp? = null, height: Dp? = null,
    color: ImageColor = ImageColor.White, variant: ImageVariant = ImageVariant.Default, stampYear: String? = null,
    preview: Boolean = true,
) = ImageFrame(painter, false, modifier, alt, width, height, color, variant, stampYear, preview)

@Composable
private fun ImageFrame(
    painter: Painter?, failed: Boolean, modifier: Modifier, alt: String?, width: Dp?, height: Dp?,
    color: ImageColor, variant: ImageVariant, stampYear: String?, preview: Boolean,
) {
    val tokens = islandTokens
    val stamp = variant == ImageVariant.Stamp && !failed
    val frame = variant == ImageVariant.Bordered || failed
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val activator = remember { FocusRequester() }
    var open by remember(painter) { mutableStateOf(false) }
    val scale by animateFloatAsState(if (hovered && preview && !failed) 1.025f else 1f,
        islandAnimationSpec(IslandTransition.PreviewPanel), label = "Image frame hover")
    val hole = with(LocalDensity.current) { 5.dp.toPx() }
    val pitch = with(LocalDensity.current) { 16.dp.toPx() }
    val shape = remember(stamp, frame, hole, pitch) {
        if (!stamp) RoundedCornerShape(if (frame) 8.dp else 12.dp)
        else GenericShape { size, _ ->
            val outside = Path().apply { addRect(Rect(Offset.Zero, size)) }
            val perforations = Path()
            fun perforate(side: Float, position: (Float) -> Offset) {
                var current = ((side % pitch) / 2f) + pitch / 2
                while (current < side) {
                    perforations.addOval(Rect(position(current), hole))
                    current += pitch
                }
            }
            perforate(size.width) { Offset(it, 0f) }
            perforate(size.width) { Offset(it, size.height) }
            perforate(size.height) { Offset(0f, it) }
            perforate(size.height) { Offset(size.width, it) }
            addPath(Path.combine(PathOperation.Difference, outside, perforations))
        }
    }
    val ratio = painter?.intrinsicSize?.let { it.width / it.height }?.takeIf { it.isFinite() && it > 0 } ?: (4f / 3f)
    val dimensions = (width?.let { Modifier.width(it) } ?: if (height == null) Modifier.fillMaxWidth() else Modifier)
        .then(height?.let { Modifier.height(it) } ?: Modifier)
        .then(if (width == null || height == null) Modifier.aspectRatio(ratio, matchHeightConstraintsFirst = height != null) else Modifier)
    val clickable = preview && painter != null && !failed
    Box(modifier.then(dimensions).graphicsLayer { scaleX = scale; scaleY = scale }
        .shadow(if (frame) 6.dp else 9.dp, shape, clip = false)
        .clip(shape)
        .background(when { stamp -> Color(0xFFFFFCED); frame -> Color(color.fill); else -> tokens.colors.background })
        .then(if (focused) Modifier.border(2.dp, Color(0xFFFFCC00), shape) else Modifier)
        .then(if (clickable) Modifier.focusRequester(activator).hoverable(source).clickable(source, indication = null, role = Role.Button) { open = true }
            else Modifier)
        .padding(if (stamp) 14.dp else if (frame) 12.dp else 0.dp),
        contentAlignment = Alignment.Center) {
        when {
            painter != null -> ComposeImage(painter, alt, Modifier.fillMaxSize().then(if (stamp) Modifier.drawWithCache {
                val pitchPx = 4.dp.toPx()
                val drawSize = size
                val points = buildList {
                    var x = pitchPx / 2
                    while (x < drawSize.width) {
                        var y = pitchPx / 2
                        while (y < drawSize.height) { add(Offset(x, y)); y += pitchPx }
                        x += pitchPx
                    }
                }
                onDrawWithContent {
                    drawContent()
                    points.forEach { drawCircle(Color(0x3512121C), 0.6.dp.toPx(), it) }
                }
            } else Modifier), contentScale = ContentScale.Crop)
            failed -> Column(horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.semantics { role = Role.Image; contentDescription = alt ?: "图片加载失败" }) {
                BasicText("▧", style = tokens.typography.style(size = 28.sp).copy(color = Color(color.ink)))
                BasicText("图片加载失败", style = tokens.typography.style(size = 13.sp).copy(color = Color(color.ink)))
            }
        }
        if (stamp && !stampYear.isNullOrEmpty()) BasicText(stampYear,
            Modifier.align(Alignment.TopEnd).padding(4.dp),
            style = tokens.typography.style(size = 8.sp, weight = FontWeight.Bold).copy(color = Color.White))
    }
    if (painter != null) {
        val visibility = remember(painter) { MutableTransitionState(false) }
        visibility.targetState = open
        val animation = rememberTransition(visibility, label = "Image preview")
        val mask = islandAnimationSpec<Float>(IslandTransition.PreviewMask)
        val panel = islandAnimationSpec<Float>(IslandTransition.PreviewPanel)
        val shade by animation.animateFloat(transitionSpec = { mask }, label = "Image preview mask") { if (it) 0.55f else 0f }
        val growth by animation.animateFloat(transitionSpec = { panel }, label = "Image preview scale") { if (it) 1f else 0.92f }
        val mounted = !visibility.isIdle || visibility.currentState || visibility.targetState
        IslandReturnFocus(open, mounted, activator.takeIf { clickable })
        if (mounted) {
            IslandOverlay({ open = false }) {
                val closer = remember { FocusRequester() }
                IslandInitialFocus(open, closer)
                Box(Modifier.fillMaxSize().semantics { paneTitle = alt?.let { "查看图片：$it" } ?: "图片预览" },
                    contentAlignment = Alignment.Center) {
                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = shade)).pointerInput(Unit) {
                        detectTapGestures { open = false }
                    })
                    Box(Modifier.fillMaxWidth(0.88f).heightIn(max = 640.dp).aspectRatio(ratio)
                        .graphicsLayer { scaleX = growth; scaleY = growth; alpha = shade / 0.55f }
                        .shadow(12.dp, RoundedCornerShape(20.dp), clip = true).pointerInput(Unit) { detectTapGestures { } }) {
                        ComposeImage(painter, alt, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                        Box(Modifier.align(Alignment.TopEnd).padding(12.dp).size(48.dp).background(Color(0x80000000), CircleShape)
                            .border(1.5.dp, Color.White.copy(alpha = 0.75f), CircleShape).focusRequester(closer)
                            .islandAction(enabled = open) { open = false }.semantics { contentDescription = "关闭预览" },
                            contentAlignment = Alignment.Center) {
                            BasicText("×", style = tokens.typography.style(size = 23.sp).copy(color = Color.White))
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ImagePreview() {
    Image(painterResource(R.drawable.island_back_top_rocket), width = 192.dp, height = 128.dp,
        variant = ImageVariant.Stamp, stampYear = "2026")
}
