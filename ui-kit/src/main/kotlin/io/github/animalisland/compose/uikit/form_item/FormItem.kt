package io.github.animalisland.compose.uikit.form_item

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.animalisland.compose.tokens.InputStatus
import io.github.animalisland.compose.tokens.IslandSize
import io.github.animalisland.compose.tokens.islandTokens
import io.github.animalisland.compose.uikit.form.Form
import io.github.animalisland.compose.uikit.form.FormColumns
import io.github.animalisland.compose.uikit.form.FormLabelAlign
import io.github.animalisland.compose.uikit.form.FormLayout
import io.github.animalisland.compose.uikit.form.FormRule
import io.github.animalisland.compose.uikit.form.FormState
import io.github.animalisland.compose.uikit.form.LocalIslandForm
import io.github.animalisland.compose.uikit.form.NamePath
import io.github.animalisland.compose.uikit.form.RequiredMark
import kotlinx.coroutines.launch

enum class ValidateStatus { None, Success, Warning, Error, Validating }

data class FormFieldBinding(
    val value: Any?,
    val size: IslandSize,
    val disabled: Boolean,
    val status: ValidateStatus,
    val label: String?,
    val update: (Any?) -> Unit,
) {
    val inputStatus: InputStatus
        get() = when (status) {
            ValidateStatus.Error -> InputStatus.Error
            ValidateStatus.Warning -> InputStatus.Warning
            else -> InputStatus.Normal
        }
}

@Composable
fun FormItem(
    modifier: Modifier = Modifier,
    name: NamePath? = null,
    label: String? = null,
    labelContent: (@Composable () -> Unit)? = null,
    rules: List<FormRule> = emptyList(),
    dynamicRules: (FormState) -> List<FormRule> = { emptyList() },
    required: Boolean = false,
    dependencies: List<NamePath> = emptyList(),
    getValueFromEvent: (Any?) -> Any? = { it },
    normalize: (Any?, Any?, Map<String, Any?>) -> Any? = { next, _, _ -> next },
    hidden: Boolean = false,
    hasFeedback: Boolean = false,
    validateStatus: ValidateStatus? = null,
    help: (@Composable () -> Unit)? = null,
    noStyle: Boolean = false,
    labelCol: FormColumns? = null,
    wrapperCol: FormColumns? = null,
    colon: Boolean? = null,
    requiredMark: RequiredMark? = null,
    layout: FormLayout? = null,
    initialValue: Any? = null,
    content: @Composable (FormFieldBinding) -> Unit,
) {
    val host = checkNotNull(LocalIslandForm.current) { "FormItem requires Form or FormProvider." }
    val form = host.state
    val scope = rememberCoroutineScope()
    val bring = remember { BringIntoViewRequester() }
    val currentRules = rememberUpdatedState(rules)
    val currentDynamic = rememberUpdatedState(dynamicRules)
    DisposableEffect(form, name, dependencies) {
        val unregister = name?.let {
            form.register(name, initialValue, dependencies,
                rules = { supplied -> currentRules.value + currentDynamic.value(supplied) },
                reveal = { if (!hidden) scope.launch { bring.bringIntoView() } },
            )
        }
        onDispose { unregister?.invoke() }
    }
    if (hidden) return
    val field = name?.let(form::field)
    val errorText = field?.errors?.firstOrNull()?.takeIf { field.touched }
    val status = validateStatus ?: when {
        field?.validating == true -> ValidateStatus.Validating
        errorText != null -> ValidateStatus.Error
        else -> ValidateStatus.None
    }
    val binding = FormFieldBinding(field?.value, host.size, host.disabled, status, label) { event ->
        if (name != null && !host.disabled) {
            val next = normalize(getValueFromEvent(event), form.getFieldValue(name), form.getFieldsValue())
            form.setFieldValue(name, next)
            val rulesPresent = currentRules.value.isNotEmpty() || currentDynamic.value(form).isNotEmpty()
            if (rulesPresent) scope.launch { form.validateFields(listOf(name)) }
        }
    }
    if (noStyle) {
        content(binding)
        return
    }
    val tokens = islandTokens
    val wrapping = modifier.bringIntoViewRequester(bring).semantics { if (errorText != null) error(errorText) }
    val requiredValue = required || rules.any { it.required }
    val marker = requiredMark ?: host.requiredMark
    val effectiveColon = colon ?: host.colon
    val buildLabel: @Composable () -> Unit = {
        if (labelContent != null) labelContent() else if (label != null) {
            val lead = if (requiredValue && marker != RequiredMark.Hidden) "* " else ""
            val tail = if (!requiredValue && marker == RequiredMark.Optional) " (optional)" else if (effectiveColon) ":" else ""
            BasicText("$lead$label$tail", style = tokens.typography.style().copy(color = tokens.colors.text))
        }
    }
    val buildField: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { content(binding) }
                if (hasFeedback && status != ValidateStatus.None) {
                    val mark = when (status) {
                        ValidateStatus.Success -> "✓"
                        ValidateStatus.Warning -> "!"
                        ValidateStatus.Error -> "×"
                        ValidateStatus.Validating -> "…"
                        ValidateStatus.None -> ""
                    }
                    BasicText(mark, style = tokens.typography.style().copy(color = tokens.colors.textSecondary))
                }
            }
            if (errorText != null) {
                BasicText(errorText, style = tokens.typography.style(tokens.typography.smallSize).copy(color = tokens.colors.error.active))
            } else help?.invoke()
        }
    }
    if ((layout ?: host.layout) == FormLayout.Horizontal && (label != null || labelContent != null)) {
        val labelColumns = labelCol ?: host.labelCol
        val fields = wrapperCol ?: host.wrapperCol
        val labelWeight = (labelColumns?.span ?: 8).coerceIn(1, 23).toFloat()
        val fieldWeight = (fields?.span ?: (24 - labelWeight.toInt())).coerceIn(1, 24).toFloat()
        Row(wrapping.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(tokens.spacing.sm)) {
            if ((labelColumns?.offset ?: 0) > 0) Spacer(Modifier.weight(labelColumns!!.offset.toFloat()))
            Box(Modifier.weight(labelWeight), contentAlignment = if (host.labelAlign == FormLabelAlign.Right) Alignment.TopEnd else Alignment.TopStart) {
                buildLabel()
            }
            if ((fields?.offset ?: 0) > 0) Spacer(Modifier.weight(fields!!.offset.toFloat()))
            Box(Modifier.weight(fieldWeight)) { buildField() }
        }
    } else {
        Column(wrapping.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(tokens.spacing.xs)) {
            buildLabel()
            buildField()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FormItemPreview() {
    Form {
        FormItem(name = NamePath("island"), label = "Island", initialValue = "Animal") {
            BasicText(it.value?.toString().orEmpty())
        }
    }
}
