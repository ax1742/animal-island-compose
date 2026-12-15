package io.github.animalisland.compose.uikit.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.button.ButtonFormActions
import io.github.animalisland.compose.uikit.button.LocalButtonFormActions
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

enum class FormLayout { Horizontal, Vertical, Inline }
enum class FormLabelAlign { Left, Right }
enum class RequiredMark { Hidden, Required, Optional }
data class FormColumns(val span: Int? = null, val offset: Int = 0)

data class FormContext(
    val state: FormState,
    val layout: FormLayout = FormLayout.Vertical,
    val labelAlign: FormLabelAlign = FormLabelAlign.Left,
    val labelCol: FormColumns? = null,
    val wrapperCol: FormColumns? = null,
    val size: IslandSize = IslandSize.Middle,
    val disabled: Boolean = false,
    val colon: Boolean = true,
    val requiredMark: RequiredMark = RequiredMark.Hidden,
)

val LocalIslandForm = staticCompositionLocalOf<FormContext?> { null }

@Composable
fun Form(
    modifier: Modifier = Modifier,
    form: FormState = rememberFormState(),
    initialValues: Map<String, Any?>? = null,
    layout: FormLayout = FormLayout.Horizontal,
    labelAlign: FormLabelAlign = if (layout == FormLayout.Horizontal) FormLabelAlign.Right else FormLabelAlign.Left,
    labelCol: FormColumns? = null,
    wrapperCol: FormColumns? = null,
    size: IslandSize = IslandSize.Middle,
    disabled: Boolean = false,
    colon: Boolean = true,
    requiredMark: RequiredMark = RequiredMark.Hidden,
    onFinish: (Map<String, Any?>) -> Unit = {},
    onFinishFailed: (FormValidation) -> Unit = {},
    onValuesChange: (Map<String, Any?>, Map<String, Any?>) -> Unit = { _, _ -> },
    onReset: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val activeCallback = rememberUpdatedState(onValuesChange)
    val pending = remember(form) { Submission() }
    DisposableEffect(form) {
        val previous = form.changeListener
        form.changeListener = { changed, all -> activeCallback.value(changed, all) }
        onDispose {
            pending.job?.cancel()
            form.changeListener = previous
        }
    }
    SideEffect { if (initialValues != null) form.syncInitial(initialValues) }
    val actions = ButtonFormActions(
        submit = {
            if (!disabled) {
                pending.job?.cancel()
                pending.job = scope.launch {
                    val verdict = form.validateFields()
                    if (verdict.errors.isEmpty() && !verdict.outOfDate) onFinish(verdict.values) else onFinishFailed(verdict)
                }
            }
        },
        reset = {
            if (!disabled) {
                pending.job?.cancel()
                form.resetFields()
                onReset()
            }
        },
    )
    val theme = islandTokens
    CompositionLocalProvider(
        LocalIslandForm provides FormContext(form, layout, labelAlign, labelCol, wrapperCol, size, disabled, colon, requiredMark),
        LocalButtonFormActions provides actions,
    ) {
        if (layout == FormLayout.Inline) FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(theme.spacing.md)) { content() }
        else Column(modifier, verticalArrangement = Arrangement.spacedBy(theme.spacing.md)) { content() }
    }
}

private class Submission(var job: Job? = null)

@Preview
@Composable
fun FormPreview() {
    Form { BasicText("Form") }
}
