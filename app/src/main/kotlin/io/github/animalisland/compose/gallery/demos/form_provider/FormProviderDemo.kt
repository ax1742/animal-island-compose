package io.github.animalisland.compose.gallery.demos.form_provider

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.animalisland.compose.gallery.DemoPage
import io.github.animalisland.compose.gallery.GalleryChip
import io.github.animalisland.compose.gallery.GalleryText
import io.github.animalisland.compose.uikit.form.LocalIslandForm
import io.github.animalisland.compose.uikit.form.NamePath
import io.github.animalisland.compose.uikit.form.rememberFormState
import io.github.animalisland.compose.uikit.form_provider.FormProvider
import io.github.animalisland.compose.uikit.input.Input

@Composable
fun FormProviderDemo() = DemoPage("Form.Provider") {
    val outer = rememberFormState(mapOf("name" to "Outer 外层"))
    val inner = rememberFormState(mapOf("name" to "Inner 内层"))
    var nested by rememberSaveable { mutableStateOf(true) }
    GalleryChip("Nest second provider 嵌套表单上下文", nested) { nested = !nested }
    FormProvider(outer) {
        ScopeReader("Outside scope 外层作用域")
        if (nested) FormProvider(inner) { ScopeReader("Inside nested scope 嵌套作用域内") }
        ScopeReader("Outer scope restored 已恢复外层作用域")
    }
}

@Composable
private fun ScopeReader(label: String) {
    val context = checkNotNull(LocalIslandForm.current)
    val name = NamePath("name")
    GalleryText("${context.layout.name} · $label")
    Input(value = context.state.getFieldValue(name)?.toString().orEmpty(), label = label,
        onChange = { context.state.setFieldValue(name, it) })
}
