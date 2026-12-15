package io.github.animalisland.compose.uikit.upload

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

internal data class PreparedUpload<T>(val original: T, val file: T)

internal data class UploadBatch<T>(val accepted: List<PreparedUpload<T>>, val exceed: List<T>) {
    fun limitTo(count: Int) = UploadBatch(accepted.take(count), accepted.drop(count).map { it.original } + exceed)
}

internal suspend fun <T> prepareUploadBatch(
    input: List<T>,
    acceptMultiple: Boolean,
    limit: Int,
    accepts: (T) -> Boolean,
    before: suspend (T, List<T>) -> T?,
): UploadBatch<T> {
    val candidates = (if (acceptMultiple) input else input.take(1)).filter(accepts)
    val accepted = mutableListOf<PreparedUpload<T>>()
    for ((index, original) in candidates.withIndex()) {
        if (limit > 0 && accepted.size >= limit) return UploadBatch(accepted, candidates.drop(index))
        val file = try {
            before(original, candidates)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
        if (file != null) accepted += PreparedUpload(original, file)
    }
    return UploadBatch(accepted, emptyList())
}

internal suspend fun awaitCustomUpload(
    file: UploadSelection,
    request: suspend (UploadCustomRequestOptions) -> Unit,
    progress: (Float) -> Unit,
): Any? = withCustomCallbacks(progress) { update, success, error ->
    request(UploadCustomRequestOptions(file, update, success, error))
}

internal suspend fun <T> withCustomCallbacks(
    progress: (Float) -> Unit,
    request: suspend ((Float) -> Unit, (T) -> Unit, (Throwable) -> Unit) -> Unit,
): T = coroutineScope {
    val result = CompletableDeferred<T>()
    val job = launch(start = CoroutineStart.UNDISPATCHED) {
        try {
            request({ if (!result.isCompleted) progress(it) }, { result.complete(it) }, { result.completeExceptionally(it) })
        } catch (cancelled: CancellationException) {
            result.cancel(cancelled)
            throw cancelled
        } catch (error: Exception) {
            result.completeExceptionally(error)
        }
    }
    try {
        result.await()
    } finally {
        result.cancel()
        job.cancel()
    }
}
