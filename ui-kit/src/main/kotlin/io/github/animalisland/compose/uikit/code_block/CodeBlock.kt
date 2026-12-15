package io.github.animalisland.compose.uikit.code_block

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.animalisland.compose.motion.IslandTransition
import io.github.animalisland.compose.motion.islandAnimationSpec
import io.github.animalisland.compose.tokens.animation.IslandBehaviorTiming
import io.github.animalisland.compose.tokens.islandTokens
import kotlinx.coroutines.delay

private data class Rule(val pattern: Regex, val color: Long, val italic: Boolean = false)
private fun rule(pattern: String, color: Long, italic: Boolean = false) = Rule(pattern.toRegex(), color, italic)

private val shell = Regex("""(?m)^\s*(npm|yarn|pnpm|npx|node|git|cd|ls|mkdir|rm|cp|mv)\b""")
private val shellRules = listOf(
    rule("""(?m)(?://|#).*$""", 0xFF6B5E50, true), Rule(shell, 0xFFF0A870),
    rule("""(?<=\s)(install|add|remove|uninstall|run|start|dev|build|test|lint|publish|init|create|exec|global|link|upgrade|update|clone|commit|push|pull|checkout|branch|merge|rebase|status|log|diff)\b""", 0xFFA8D4A0),
    rule("""(?<=\s)-{1,2}[\w-]+""", 0xFFD4B896),
)
private val jsxRules = listOf(
    rule("""(?s)/\*.*?\*/|(?m://.*$)""", 0xFF6B5E50),
    rule("""`[^`]*`|"[^"]*"|'[^']*'""", 0xFFA8D4A0),
    rule("""</?[A-Za-z][\w.\$-]*|/?>""", 0xFFF0A870),
    rule("""\b(?:React|useState|useEffect|useCallback|useMemo|useRef|useContext|useReducer|useLayoutEffect|useImperativeHandle|useDebugValue|createContext|createElement|cloneElement|Fragment|Suspense|lazy|memo|forwardRef|useId|FC|ReactNode|ReactElement|CSSProperties)\b""", 0xFFE06C75),
    rule("""(?i)\b(?:true|false|null|undefined|void|NaN|Infinity|import|from|as|export|default|const|let|var|function|return|if|else|for|while|switch|case|break|continue|try|catch|throw|finally|new|typeof|instanceof|async|await|type|interface)\b""", 0xFFD4A0E0),
    rule("""\b\d+\.?\d*\b""", 0xFFA8D4A0),
    rule("""\b[A-Z][\w\$]*\b""", 0xFF80C0E0),
    rule("""\b[a-z][\w\$]*\s*(?=\()""", 0xFF61AFEF),
    rule("""\b[a-zA-Z_\$][\w\$]*\s*(?==)""", 0xFFE8C87A),
    rule("""[+\-*/%=<>!&|^~?:{}()\[\];,]""", 0xFFD4B896),
)

private fun highlight(code: String) = buildAnnotatedString {
    append(code)
    val rules = if (shell.containsMatchIn(code)) shellRules else jsxRules
    val matches = rules.flatMap { pattern -> pattern.pattern.findAll(code).map { it.range to pattern }.toList() }
        .sortedBy { it.first.first }
    var end = 0
    for ((range, rule) in matches) {
        if (range.first < end) continue
        addStyle(SpanStyle(color = Color(rule.color), fontStyle = if (rule.italic) FontStyle.Italic else null,
            fontWeight = if (rule.italic) FontWeight.Normal else null), range.first, range.last + 1)
        end = range.last + 1
    }
}

private enum class CopyFeedback(val text: String, val label: String) {
    Idle("复制", "复制代码"), Copied("已复制", "代码已复制"), Error("复制失败", "代码复制失败"),
}

@Composable
fun CodeBlock(
    code: String, modifier: Modifier = Modifier, copyable: Boolean = true,
    onCopy: ((String) -> Unit)? = null, codeModifier: Modifier = Modifier,
    copyText: ((String) -> Boolean)? = null,
) {
    val content = remember(code) { highlight(code.replace("\t", "    ")) }
    val manager = LocalContext.current.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    var result by remember(code) { mutableStateOf(CopyFeedback.Idle) }
    var request by remember(code) { mutableIntStateOf(0) }
    LaunchedEffect(request, code) {
        if (request != 0) {
            delay(IslandBehaviorTiming.CodeBlockFeedbackHoldMs.toLong())
            result = CopyFeedback.Idle
        }
    }
    val ink = Color(0xFFE8D5BC)
    val shape = RoundedCornerShape(20.dp)
    Box(modifier.fillMaxWidth().background(Color(0xFF2B2118), shape).border(1.dp, Color(0xFF3D3028), shape)) {
        SelectionContainer {
            BasicText(content,
                Modifier.fillMaxWidth().padding(start = 24.dp, end = if (copyable) 96.dp else 24.dp,
                    top = 20.dp, bottom = 20.dp).horizontalScroll(rememberScrollState()).then(codeModifier),
                style = TextStyle(color = ink, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp, lineHeight = 23.8.sp), softWrap = false)
        }
        if (copyable) Box(Modifier.align(Alignment.TopEnd).padding(12.dp)) {
            CopyButton(result, ink) {
                val success = try {
                    copyText?.invoke(code) ?: (manager?.let { it.setPrimaryClip(ClipData.newPlainText("代码", code)); true } ?: false)
                } catch (_: RuntimeException) { false }
                result = if (success) CopyFeedback.Copied else CopyFeedback.Error
                request++
                if (success) onCopy?.invoke(code)
            }
        }
    }
}

@Composable
private fun CopyButton(result: CopyFeedback, ink: Color, action: () -> Unit) {
    val tokens = islandTokens
    val shape = RoundedCornerShape(50.dp)
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val focused by source.collectIsFocusedAsState()
    val pressed by source.collectIsPressedAsState()
    val fill by animateColorAsState(if (hovered) Color(0xFF4B3B31) else Color(0xF03D3028),
        islandAnimationSpec(IslandTransition.Toggle), label = "Copy button fill")
    val travel by animateFloatAsState(if (hovered && !pressed) 1f else 0f,
        islandAnimationSpec(IslandTransition.Toggle), label = "Copy button lift")
    BasicText(result.text, Modifier.graphicsLayer { translationY = -travel.dp.toPx() }.background(fill, shape)
        .border(if (focused) 2.dp else 1.dp, if (focused) tokens.colors.primary.normal else ink.copy(alpha = 0.3f), shape)
        .hoverable(source).clickable(source, indication = null, role = Role.Button, onClick = action)
        .semantics { contentDescription = result.label; liveRegion = LiveRegionMode.Polite }
        .widthIn(min = 62.dp).heightIn(min = 32.dp).padding(horizontal = 12.dp, vertical = 7.dp),
        style = tokens.typography.style(size = 12.sp, weight = FontWeight.Bold).copy(color = ink))
}

@Preview
@Composable
private fun CodeBlockPreview() { CodeBlock("const label = <Island title='Preview' />") }
