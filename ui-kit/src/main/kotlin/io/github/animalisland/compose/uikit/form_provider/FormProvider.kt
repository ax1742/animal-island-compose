package io.github.animalisland.compose.uikit.form_provider

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.tooling.preview.Preview
import io.github.animalisland.compose.uikit.form.FormContext
import io.github.animalisland.compose.uikit.form.FormState
import io.github.animalisland.compose.uikit.form.LocalIslandForm
import io.github.animalisland.compose.uikit.form.rememberFormState

@Composable
fun FormProvider(form: FormState, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalIslandForm provides FormContext(form), content = content)
}

@Preview
@Composable
fun FormProviderPreview() {
    FormProvider(rememberFormState()) { BasicText("Form context") }
}
