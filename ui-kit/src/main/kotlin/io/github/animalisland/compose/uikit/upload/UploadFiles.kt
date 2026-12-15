package io.github.animalisland.compose.uikit.upload

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

enum class UploadStatus { Uploading, Done, Error, Removed }
enum class UploadListType { Text, Picture, PictureCard }
enum class UploadProgressType { Bar, Background }
enum class UploadMethod { Post, Put, Patch }

data class UploadSelection(val uri: Uri, val name: String, val size: Long? = null, val mimeType: String? = null)
data class UploadFile(
    val uid: String, val name: String, val size: Long? = null, val type: String? = null,
    val status: UploadStatus? = null, val percent: Float = 0f, val url: String? = null,
    val thumbUrl: String? = null, val originFile: UploadSelection? = null, val response: Any? = null,
    val error: Throwable? = null,
)
data class UploadProgressConfig(val type: UploadProgressType = UploadProgressType.Bar,
    val color: androidx.compose.ui.graphics.Color? = null, val showInfo: Boolean = true, val wave: Boolean = false)
data class UploadListOptions(val showPreviewIcon: Boolean = true, val showRemoveIcon: Boolean = true)
data class UploadChange(val file: UploadFile, val fileList: List<UploadFile>)
data class UploadCustomRequestOptions(
    val file: UploadSelection, val onProgress: (Float) -> Unit, val onSuccess: (Any?) -> Unit, val onError: (Throwable) -> Unit,
)
sealed interface UploadBeforeResult {
    data object Allow : UploadBeforeResult
    /** Rejects this selection before creating its list item, like returning false on the web. */
    data object SkipRequest : UploadBeforeResult
    data class Replace(val file: UploadSelection) : UploadBeforeResult
}

internal fun acceptSelection(file: UploadSelection, accept: String): Boolean {
    val matches = accept.split(',').map(String::trim).filter(String::isNotEmpty)
    return matches.isEmpty() || matches.any { pattern ->
        when {
            pattern == "*/*" -> true
            pattern.startsWith('.') -> file.name.endsWith(pattern, ignoreCase = true)
            pattern.endsWith("/*") -> file.mimeType?.startsWith(pattern.dropLast(1), ignoreCase = true) == true
            else -> file.mimeType.equals(pattern, ignoreCase = true)
        }
    }
}

internal suspend fun inspectFiles(context: Context, uris: List<Uri>): List<UploadSelection> = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    uris.distinct().map { uri ->
        val fallback = uri.lastPathSegment?.substringAfterLast('/')?.takeUnless(String::isBlank) ?: "file"
        val mime = runCatching { resolver.getType(uri) }.getOrNull()
        val metadata = runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) UploadSelection(uri, cursor.getString(0) ?: fallback,
                    if (cursor.isNull(1)) null else cursor.getLong(1).takeIf { it >= 0 }, mime) else null
            }
        }.getOrNull()
        metadata ?: UploadSelection(uri, fallback, mimeType = mime)
    }
}

internal suspend fun inspectTree(context: Context, tree: Uri): List<Uri> = withContext(Dispatchers.IO) {
    val result = mutableListOf<Uri>()
    val directories = ArrayDeque<String>()
    val visited = mutableSetOf<String>()
    directories.add(DocumentsContract.getTreeDocumentId(tree))
    while (directories.isNotEmpty()) {
        coroutineContext.ensureActive()
        val next = directories.removeFirst()
        if (!visited.add(next)) continue
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, next)
        context.contentResolver.query(children, arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_MIME_TYPE), null, null, null)?.use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getString(0)
                if (cursor.getString(1) == DocumentsContract.Document.MIME_TYPE_DIR) directories.add(id)
                else result += DocumentsContract.buildDocumentUriUsingTree(tree, id)
            }
        }
    }
    result
}
