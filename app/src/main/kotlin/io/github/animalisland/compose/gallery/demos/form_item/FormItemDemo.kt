package io.github.animalisland.compose.gallery.demos.form_item

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.uikit.button.Button
import io.github.animalisland.compose.uikit.button.ButtonAction
import io.github.animalisland.compose.uikit.button.ButtonText
import io.github.animalisland.compose.uikit.form.FieldType
import io.github.animalisland.compose.uikit.form.Form
import io.github.animalisland.compose.uikit.form.FormLayout
import io.github.animalisland.compose.uikit.form.FormRule
import io.github.animalisland.compose.uikit.form.NamePath
import io.github.animalisland.compose.uikit.form.rememberFormState
import io.github.animalisland.compose.uikit.form_item.FormItem
import io.github.animalisland.compose.uikit.form_provider.FormProvider
import io.github.animalisland.compose.uikit.input.Input
import io.github.animalisland.compose.uikit.switch.Switch

@Composable
fun FormItemDemo() = DemoPage("FormItem") {
    var hidden by rememberSaveable { mutableStateOf(false) }
    var plain by rememberSaveable { mutableStateOf(false) }
    var provide by rememberSaveable { mutableStateOf(false) }
    var result by rememberSaveable { mutableStateOf("") }
    val state = rememberFormState(mapOf("profile" to mapOf("email" to "hello@example.org"), "accepted" to true))
    GalleryChip("Hide email 隐藏邮箱", hidden) { hidden = !hidden }
    GalleryChip("Field only 仅表单字段", plain) { plain = !plain }
    GalleryChip("Use FormProvider 使用表单上下文", provide) { provide = !provide }
    val fields: @Composable () -> Unit = {
        FormItem(name = NamePath("profile.email"), label = "Email 邮箱", hasFeedback = true, hidden = hidden, noStyle = plain,
            rules = listOf(FormRule(required = true, type = FieldType.Email, message = "Enter a valid email 请输入有效邮箱")),
            normalize = { next, _, _ -> next?.toString()?.trimStart() },
        ) { binding ->
            Input(value = binding.value?.toString().orEmpty(), onChange = binding.update, size = binding.size,
                status = binding.inputStatus, disabled = binding.disabled, label = binding.label, allowClear = true)
        }
        FormItem(name = NamePath("accepted"), label = "Accepted 同意", noStyle = plain) { binding ->
            Switch(checked = binding.value as? Boolean ?: false, disabled = binding.disabled,
                accessibilityLabel = binding.label, onChange = binding.update)
        }
        if (!provide) {
            Button(onClick = {}, action = ButtonAction.Submit) { ButtonText("Submit 提交") }
            Button(onClick = {}, action = ButtonAction.Reset) { ButtonText("Reset 重置") }
        }
    }
    if (provide) FormProvider(state, content = fields)
    else Form(form = state, layout = FormLayout.Vertical,
        onFinish = { result = it.toString() }, onFinishFailed = { result = it.errors.toString() }, content = fields)
    if (result.isNotEmpty()) GalleryText(result)
}
