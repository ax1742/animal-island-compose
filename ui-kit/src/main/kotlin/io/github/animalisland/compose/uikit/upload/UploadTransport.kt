package io.github.animalisland.compose.uikit.upload

import android.content.Context
import java.io.IOException
import java.io.InputStream
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okio.BufferedSink

private val binaryMediaType = "application/octet-stream".toMediaTypeOrNull()

private data class UploadFieldFile(val filename: String, val body: RequestBody)

/** A server rejection retains its HTTP status and a bounded copy of the response body. */
class UploadHttpException internal constructor(val statusCode: Int, val responseBody: String) :
    IOException("Upload returned HTTP $statusCode")

private val uploadClient = OkHttpClient.Builder()
    .followRedirects(false)
    .followSslRedirects(false)
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .writeTimeout(30, TimeUnit.SECONDS)
    .retryOnConnectionFailure(false)
    .build()

internal suspend fun streamUpload(
    context: Context, file: UploadSelection, action: String, method: UploadMethod,
    headers: Map<String, String>, fields: Map<String, Any?>, name: String, progress: (Float) -> Unit,
): String {
    fun openSelection(selection: UploadSelection): InputStream =
        context.contentResolver.openInputStream(selection.uri) ?: throw IOException("Cannot open selected file")

    val formFields = fields.mapValues { (_, value) ->
        if (value is UploadSelection) {
            UploadFieldFile(value.name, streamingBody(value.mimeType, value.size) { openSelection(value) })
        } else {
            value
        }
    }
    return uploadMultipart(action, method, headers, formFields, name, file.name, file.mimeType, file.size, progress) {
        openSelection(file)
    }
}

internal suspend fun uploadMultipart(
    action: String, method: UploadMethod, headers: Map<String, String>, fields: Map<String, Any?>,
    name: String, filename: String, mimeType: String?, size: Long?, progress: (Float) -> Unit,
    openFile: () -> InputStream,
): String = suspendCancellableCoroutine { continuation ->
    val file = streamingBody(mimeType, size, { continuation.isActive }, progress, openFile)
    val body = MultipartBody.Builder().setType(MultipartBody.FORM).apply {
        addFormDataPart(name, filename, file)
        fields.forEach { (key, value) ->
            when (value) {
                is UploadFieldFile -> addFormDataPart(key, value.filename, value.body)
                is ByteArray -> addFormDataPart(key, "blob", value.toRequestBody(binaryMediaType))
                else -> addFormDataPart(key, value.toString())
            }
        }
    }.build()
    val request = Request.Builder().url(action)
        .method(method.name.uppercase(Locale.US), body).apply {
            headers.forEach { (key, value) -> header(key, value) }
        }.build()
    val call = uploadClient.newCall(request)
    continuation.invokeOnCancellation { call.cancel() }
    call.enqueue(object : Callback {
        override fun onFailure(call: Call, e: IOException) {
            if (continuation.isActive) continuation.resumeWithException(e)
        }

        override fun onResponse(call: Call, response: Response) {
            response.use {
                try {
                    if (!response.isSuccessful) {
                        throw UploadHttpException(response.code, response.peekBody(256L * 1024).string())
                    }
                    continuation.resume(response.body?.string().orEmpty())
                } catch (error: IOException) {
                    if (continuation.isActive) continuation.resumeWithException(error)
                }
            }
        }
    })
}

private fun streamingBody(
    mimeType: String?, size: Long?, active: () -> Boolean = { true },
    progress: (Float) -> Unit = {}, openFile: () -> InputStream,
): RequestBody = object : RequestBody() {
    private val length = size?.takeIf { it >= 0 } ?: -1L

    override fun contentType() = mimeType?.toMediaTypeOrNull() ?: binaryMediaType
    override fun contentLength() = length
    override fun isOneShot() = true

    override fun writeTo(sink: BufferedSink) {
        openFile().use { input ->
            val buffer = ByteArray(16 * 1024)
            var sent = 0L
            var reported = -1
            while (true) {
                if (!active()) throw IOException("Upload cancelled")
                val read = input.read(buffer)
                if (read < 0) break
                sink.write(buffer, 0, read)
                sent += read
                if (length > 0) {
                    val percent = (100.0 * sent / length).toInt().coerceIn(0, 99)
                    if (percent > reported) {
                        reported = percent
                        progress(percent.toFloat())
                    }
                }
            }
        }
    }
}
