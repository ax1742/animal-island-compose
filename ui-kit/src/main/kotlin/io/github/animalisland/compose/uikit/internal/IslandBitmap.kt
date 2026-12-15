package io.github.animalisland.compose.uikit.internal

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal sealed interface IslandBitmap {
    data object Pending : IslandBitmap
    data object Error : IslandBitmap
    data class Ready(val bitmap: ImageBitmap) : IslandBitmap
}

@Composable
internal fun rememberIslandBitmap(src: String?, maxSide: Int): State<IslandBitmap> {
    val context = LocalContext.current.applicationContext
    return key(src, maxSide) { produceState<IslandBitmap>(IslandBitmap.Pending, context) {
        value = IslandBitmap.Pending
        if (src != null) {
            value = withContext(Dispatchers.IO) {
                try {
                    decode(context, src, maxSide)
                } catch (_: IOException) {
                    IslandBitmap.Error
                } catch (_: SecurityException) {
                    IslandBitmap.Error
                } catch (_: IllegalArgumentException) {
                    IslandBitmap.Error
                }
            }
        }
    } }
}

private fun decode(context: Context, source: String, maxSide: Int): IslandBitmap {
    val uri = Uri.parse(source)
    val stream = when (uri.scheme) {
        "https", "http" -> URL(source).openConnection().apply {
            connectTimeout = 8_000
            readTimeout = 8_000
        }.getInputStream()
        "content", "file", "android.resource" -> context.contentResolver.openInputStream(uri)
        else -> null
    } ?: return IslandBitmap.Error
    val data = stream.use(InputStream::readImageBytes)
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(data, 0, data.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return IslandBitmap.Error
    var sample = 1
    val side = maxOf(bounds.outWidth, bounds.outHeight)
    while (side / sample / 2 >= maxSide.coerceAtLeast(1)) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    val bitmap = BitmapFactory.decodeByteArray(data, 0, data.size, options) ?: return IslandBitmap.Error
    return IslandBitmap.Ready(bitmap.asImageBitmap())
}

private fun InputStream.readImageBytes(): ByteArray {
    val maxBytes = 16 * 1024 * 1024
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8 * 1024)
    while (true) {
        val length = read(buffer)
        if (length < 0) break
        if (output.size() > maxBytes - length) throw IOException("Image response exceeds $maxBytes bytes.")
        output.write(buffer, 0, length)
    }
    return output.toByteArray()
}
