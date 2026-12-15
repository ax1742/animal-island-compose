package io.github.animalisland.compose.uikit.form

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.CancellationException

data class NamePath(val parts: List<String>) {
    constructor(path: String) : this(path.split('.'))
    constructor(vararg path: Any) : this(path.map(Any::toString))

    init { require(parts.isNotEmpty() && parts.none(String::isEmpty)) }

    override fun toString(): String = parts.joinToString(".")
}

enum class FieldType { String, Number, Boolean, Integer, Float, Array, Object, Email, Url, Date }

data class FormRule(
    val required: Boolean = false,
    val message: String? = null,
    val min: Double? = null,
    val max: Double? = null,
    val length: Double? = null,
    val pattern: Regex? = null,
    val whitespace: Boolean = false,
    val type: FieldType? = null,
    val validator: (suspend (Any?, FormState) -> String?)? = null,
)

data class FieldState(
    val value: Any? = null,
    val errors: List<String> = emptyList(),
    val touched: Boolean = false,
    val validating: Boolean = false,
)

data class FormValidation(
    val values: Map<String, Any?>,
    val errors: Map<NamePath, List<String>>,
    val outOfDate: Boolean,
)

class FormState(initialValues: Map<String, Any?> = emptyMap()) {
    private val fields = mutableStateMapOf<NamePath, FieldState>()
    private var initial = flatten(initialValues)
    private var previousInitial = initialValues
    private val active = linkedMapOf<NamePath, FieldRegistration>()
    private val versions = mutableMapOf<NamePath, Long>()
    private var nextVersion = 0L
    internal var changeListener: ((Map<String, Any?>, Map<String, Any?>) -> Unit)? = null

    init { initial.forEach { (name, value) -> fields[name] = FieldState(value) } }

    internal fun syncInitial(new: Map<String, Any?>) {
        if (new == previousInitial) return
        previousInitial = new
        initial = flatten(new)
        initial.forEach { (key, value) ->
            invalidate(key)
            fields[key] = field(key).copy(value = value, validating = false, errors = emptyList())
        }
    }

    fun field(name: NamePath): FieldState = fields[name] ?: FieldState()

    fun getFieldValue(name: NamePath): Any? = field(name).value

    fun getFieldsValue(names: List<NamePath>? = null): Map<String, Any?> {
        val result = linkedMapOf<String, Any?>()
        for (name in names ?: fields.keys.toList()) {
            var cursor: MutableMap<String, Any?> = result
            for (part in name.parts.dropLast(1)) {
                @Suppress("UNCHECKED_CAST")
                val child = cursor[part] as? MutableMap<String, Any?>
                    ?: linkedMapOf<String, Any?>().also { cursor[part] = it }
                cursor = child
            }
            cursor[name.parts.last()] = field(name).value
        }
        return result
    }

    fun setFieldValue(name: NamePath, value: Any?) {
        invalidate(name)
        fields[name] = field(name).copy(value = value, touched = true, validating = false, errors = emptyList())
        for ((key, registration) in active) {
            if (name in registration.dependencies && key != name) {
                invalidate(key)
                fields[key] = field(key).copy(errors = emptyList(), validating = false)
            }
        }
        changeListener?.invoke(getFieldsValue(listOf(name)), getFieldsValue())
    }

    fun setFieldsValue(values: Map<String, Any?>) {
        flatten(values).forEach { (key, value) -> setFieldValue(key, value) }
    }

    fun setField(name: NamePath, field: FieldState) {
        invalidate(name)
        fields[name] = field
    }

    fun resetFields(names: List<NamePath>? = null) {
        for (key in names ?: fields.keys.toList()) {
            invalidate(key)
            fields[key] = FieldState(initial[key])
        }
    }

    fun getFieldError(name: NamePath) = field(name).errors
    fun isFieldTouched(name: NamePath) = field(name).touched
    fun isFieldValidating(name: NamePath) = field(name).validating

    fun scrollToField(name: NamePath) { active[name]?.reveal?.invoke() }

    fun register(
        name: NamePath, start: Any?, dependencies: List<NamePath> = emptyList(),
        rules: (FormState) -> List<FormRule>, reveal: () -> Unit = {},
    ): () -> Unit {
        if (name !in fields) {
            initial = initial + (name to start)
            fields[name] = FieldState(start)
        }
        val registration = FieldRegistration(dependencies, rules, reveal)
        active[name] = registration
        return {
            if (active[name] === registration) {
                active.remove(name)
                invalidate(name)
                fields[name] = field(name).copy(validating = false)
            }
        }
    }

    suspend fun validateFields(names: List<NamePath>? = null): FormValidation {
        val failures = linkedMapOf<NamePath, List<String>>()
        val targets = names ?: active.keys.toList()
        val startingValues = targets.associateWith(::getFieldValue)
        val tickets = targets.associateWith { key ->
            val ticket = invalidate(key)
            fields[key] = field(key).copy(validating = true, touched = true)
            ticket
        }
        var outdated = false
        try {
            for (key in targets) {
                val ticket = tickets.getValue(key)
                val rules = active[key]?.rules?.invoke(this).orEmpty()
                val findings = rules.mapNotNull { rule ->
                    try {
                        ruleMessage(rule, startingValues[key], this)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (failure: Exception) {
                        rule.message ?: failure.message ?: "校验失败"
                    }
                }
                if (versions[key] != ticket) outdated = true else {
                    fields[key] = field(key).copy(errors = findings, validating = false)
                    if (findings.isNotEmpty()) failures[key] = findings
                }
            }
        } finally {
            for ((key, ticket) in tickets) {
                if (versions[key] != ticket) outdated = true
                else fields[key] = field(key).copy(validating = false)
            }
        }
        return FormValidation(getFieldsValue(names), failures, outdated)
    }

    private fun invalidate(key: NamePath): Long {
        val generation = ++nextVersion
        versions[key] = generation
        return generation
    }
}

private data class FieldRegistration(
    val dependencies: List<NamePath>,
    val rules: (FormState) -> List<FormRule>,
    val reveal: () -> Unit,
)

@Composable
fun rememberFormState(initialValues: Map<String, Any?> = emptyMap()): FormState = remember {
    FormState(initialValues)
}

private fun flatten(values: Map<String, Any?>): Map<NamePath, Any?> {
    val flat = linkedMapOf<NamePath, Any?>()
    fun add(path: List<String>, value: Any?) {
        if (value is Map<*, *> && value.isNotEmpty() && value.keys.all { it is String }) {
            value.forEach { (key, child) -> add(path + key.toString(), child) }
        } else {
            flat[NamePath(path)] = value
        }
    }
    values.forEach { (key, value) -> add(key.split('.'), value) }
    return flat
}

private suspend fun ruleMessage(rule: FormRule, value: Any?, form: FormState): String? {
    val empty = value == null || value is String && (value.isEmpty() || rule.whitespace && value.isBlank()) ||
        value is Collection<*> && value.isEmpty()
    if (empty) return if (rule.required) rule.message ?: "此项为必填" else null
    val numeric = (value as? Number)?.toDouble() ?: (value as? String)?.trim()?.toDoubleOrNull()
    val correct = when (rule.type) {
        null -> true
        FieldType.String -> value is String
        FieldType.Number -> numeric != null && !numeric.isNaN()
        FieldType.Integer -> numeric != null && numeric.isFinite() && numeric % 1 == 0.0
        FieldType.Float -> numeric != null && numeric.isFinite() && numeric % 1 != 0.0
        FieldType.Boolean -> value is Boolean
        FieldType.Array -> value is List<*> || value is Array<*>
        FieldType.Object -> value is Map<*, *>
        FieldType.Email -> value is String && EMAIL.matches(value)
        FieldType.Url -> value is String && URL.matches(value)
        FieldType.Date -> value is java.util.Date
    }
    if (!correct) return rule.message ?: "类型应为 ${rule.type?.name?.lowercase()}"
    val measure = when {
        rule.type in setOf(FieldType.Number, FieldType.Integer, FieldType.Float) -> numeric
        value is Number -> value.toDouble()
        value is String -> value.length.toDouble()
        value is Collection<*> -> value.size.toDouble()
        value is Array<*> -> value.size.toDouble()
        else -> null
    }
    if (measure != null) {
        if (rule.min != null && measure < rule.min) return rule.message ?: "不能少于 ${rule.min}"
        if (rule.max != null && measure > rule.max) return rule.message ?: "不能多于 ${rule.max}"
        if (rule.length != null && measure != rule.length) return rule.message ?: "长度必须为 ${rule.length}"
    }
    if (rule.pattern != null && (value !is String || !rule.pattern.containsMatchIn(value))) return rule.message ?: "格式不正确"
    return rule.validator?.invoke(value, form)?.takeIf(String::isNotEmpty)
}

private val EMAIL = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")
private val URL = Regex("https?://[^\\s/$.?#][^\\s]+", RegexOption.IGNORE_CASE)
