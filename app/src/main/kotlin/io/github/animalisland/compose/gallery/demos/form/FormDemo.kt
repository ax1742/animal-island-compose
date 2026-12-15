package io.github.animalisland.compose.gallery.demos.form

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.ChoiceRow
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.uikit.button.Button
import io.github.animalisland.compose.uikit.button.ButtonAction
import io.github.animalisland.compose.uikit.button.ButtonText
import io.github.animalisland.compose.uikit.form.Form
import io.github.animalisland.compose.uikit.form.FormLayout
import io.github.animalisland.compose.uikit.form.FormRule
import io.github.animalisland.compose.uikit.form.NamePath
import io.github.animalisland.compose.uikit.form.rememberFormState
import io.github.animalisland.compose.uikit.input.Input

@Composable
fun FormDemo() = DemoPage("Form") {
    var layout by rememberSaveable { mutableStateOf(FormLayout.Vertical) }
    var disabled by rememberSaveable { mutableStateOf(false) }
    var event by rememberSaveable { mutableStateOf("") }
    val form = rememberFormState(mapOf("name" to "Island 岛屿"))
    val name = NamePath("name")
    DisposableEffect(form, name) {
        val unregister = form.register(name, "", rules = { listOf(FormRule(required = true, message = "Name is required 请输入姓名")) })
        onDispose { unregister() }
    }
    ChoiceRow("Layout 布局", FormLayout.entries, layout) { layout = it }
    GalleryChip("Disabled 禁用", disabled) { disabled = !disabled }
    Form(form = form, layout = layout, disabled = disabled,
        onFinish = { event = "Submitted 已提交 ${it["name"]}" },
        onFinishFailed = { event = it.errors.values.flatten().joinToString() },
        onReset = { event = "Reset 重置" }) {
        DemoNameField(form.getFieldValue(name)?.toString().orEmpty(), disabled) { form.setFieldValue(name, it) }
        Button(onClick = {}, action = ButtonAction.Submit, disabled = disabled) { ButtonText("Submit 提交") }
        Button(onClick = {}, action = ButtonAction.Reset, disabled = disabled) { ButtonText("Reset 重置") }
    }
    if (event.isNotEmpty()) GalleryText(event)
}

@Composable
private fun DemoNameField(value: String, disabled: Boolean, update: (String) -> Unit) {
    Input(value = value, onChange = update, allowClear = true, disabled = disabled, label = "Name 姓名")
}
