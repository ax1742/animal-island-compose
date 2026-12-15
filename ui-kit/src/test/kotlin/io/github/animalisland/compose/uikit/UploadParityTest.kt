package io.github.animalisland.compose.uikit

import io.github.animalisland.compose.uikit.upload.UploadHttpException
import io.github.animalisland.compose.uikit.upload.UploadMethod
import io.github.animalisland.compose.uikit.upload.prepareUploadBatch
import io.github.animalisland.compose.uikit.upload.uploadMultipart
import io.github.animalisland.compose.uikit.upload.withCustomCallbacks
import java.io.ByteArrayInputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UploadParityTest {
    @Test
    fun singleSelectionTruncatesBeforeAcceptFiltering() = runBlocking {
        val files = listOf("first.txt", "second.png")
        val batch = prepareUploadBatch(files, false, 0, { it.endsWith(".png") }) { file, _ -> file }
        assertTrue(batch.accepted.isEmpty())
        assertTrue(batch.exceed.isEmpty())
    }

    @Test
    fun rejectsSkippedFilesAndPreservesRawIdentityAfterTransformation() = runBlocking {
        val files = listOf("bad.png", "raw.png", "extra.png")
        val checked = mutableListOf<String>()
        val batch = prepareUploadBatch(files, true, 1, { true }) { file, filtered ->
            assertEquals(files, filtered)
            checked += file
            if (file == "raw.png") "converted.jpg" else null
        }
        assertEquals(listOf("bad.png", "raw.png"), checked)
        assertEquals("raw.png", batch.accepted.single().original)
        assertEquals("converted.jpg", batch.accepted.single().file)
        assertEquals(listOf("extra.png"), batch.exceed)
    }

    @Test
    fun exceedingAvailableSlotsReportsOriginalFilesInSelectionOrder() = runBlocking {
        val batch = prepareUploadBatch(listOf("a", "b", "c", "d"), true, 3, { true }) { file, _ -> "$file.png" }
            .limitTo(1)
        assertEquals("a.png", batch.accepted.single().file)
        assertEquals(listOf("b", "c", "d"), batch.exceed)
    }

    @Test
    fun callbackMayFinishAfterCustomRequestReturnsAndFirstResultWins() = runBlocking {
        val ready = CompletableDeferred<(String) -> Unit>()
        val order = mutableListOf<Float>()
        val actual = CompletableDeferred<String>()
        val job = launch {
            actual.complete(withCustomCallbacks<String>(order::add) { tick, success, error ->
                tick(20f)
                ready.complete { text ->
                    success(text)
                    error(IOException("late error"))
                    tick(50f)
                }
            })
        }
        ready.await().invoke("ok")
        job.join()
        assertEquals("ok", actual.await())
        assertEquals(listOf(20f), order)
    }

    @Test
    fun removedCustomRequestIgnoresLateProgress() = runBlocking {
        val report = CompletableDeferred<(Float) -> Unit>()
        val progress = mutableListOf<Float>()
        val job = launch {
            withCustomCallbacks<String>(progress::add) { tick, _, _ -> report.complete(tick) }
        }
        val late = report.await()
        job.cancelAndJoin()
        late(75f)
        assertTrue(progress.isEmpty())
    }

    @Test
    fun allThreeMethodsActuallyPostMultipartWithHeadersAndFileBytes() {
        MockWebServer().use { server ->
            for (method in UploadMethod.entries) runBlocking {
                server.enqueue(MockResponse().setResponseCode(201).setBody("received"))
                val progress = mutableListOf<Float>()
                assertEquals("received", upload(server.url("/upload").toString(), method, progress::add))
                val request = checkNotNull(server.takeRequest(1, TimeUnit.SECONDS))
                val type = checkNotNull(request.getHeader("Content-Type"))
                val boundary = type.substringAfter("boundary=")
                val text = request.body.readUtf8()
                assertEquals(method.name.uppercase(), request.method)
                assertEquals("fixture", request.getHeader("X-Upload-Check"))
                assertTrue(type.startsWith("multipart/form-data;"))
                assertTrue(text.startsWith("--$boundary\r\nContent-Disposition: form-data; name=\"attachment\"; filename=\"sample.txt\""))
                assertTrue(text.contains("name=\"title\""))
                assertTrue(text.contains("\r\n\r\n海岛\r\n--$boundary"))
                assertTrue(text.contains("\r\nhello bytes\r\n--$boundary"))
                assertTrue(text.contains("name=\"empty\""))
                assertTrue(text.contains("\r\n\r\nnull\r\n--$boundary"))
                assertTrue(text.contains("name=\"thumbnail\"; filename=\"blob\""))
                assertTrue(text.contains("\r\n\r\n\u0000\u0001\u0002\r\n--$boundary--"))
                assertTrue(progress.isNotEmpty() && progress.all { it in 0f..99f })
            }
        }
    }

    @Test
    fun serverRejectionPreservesStatusAndBody() {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setResponseCode(422).setBody("invalid image"))
            val error = runCatching { runBlocking { upload(server.url("/upload").toString(), UploadMethod.Post) } }
                .exceptionOrNull() as UploadHttpException
            assertEquals(422, error.statusCode)
            assertEquals("invalid image", error.responseBody)
        }
    }

    @Test
    fun redirectDoesNotReplayTheSelectedFileOrHeaders() {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setResponseCode(307).addHeader("Location", "/unexpected").setBody("redirect"))
            val error = runCatching { runBlocking { upload(server.url("/upload").toString(), UploadMethod.Post) } }
                .exceptionOrNull() as UploadHttpException
            assertEquals(307, error.statusCode)
            assertEquals(1, server.requestCount)
        }
    }

    @Test
    fun cancellationReturnsWhileServerStillHasNotFinished() {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE))
            runBlocking {
                val finished = CompletableDeferred<Boolean>()
                val job = launch {
                    upload(server.url("/upload").toString(), UploadMethod.Post)
                    finished.complete(true)
                }
                try {
                    withTimeout(4_000) {
                        withContext(Dispatchers.IO) { checkNotNull(server.takeRequest(3, TimeUnit.SECONDS)) }
                        job.cancelAndJoin()
                    }
                    assertFalse(finished.isCompleted)
                } finally {
                    job.cancelAndJoin()
                }
            }
        }
    }

    private suspend fun upload(url: String, method: UploadMethod, progress: (Float) -> Unit = {}): String {
        val data = "hello bytes".toByteArray()
        return uploadMultipart(url, method, mapOf("X-Upload-Check" to "fixture"), mapOf("title" to "海岛", "empty" to null, "thumbnail" to byteArrayOf(0, 1, 2)),
            "attachment", "sample.txt", "text/plain", data.size.toLong(), progress) {
            ByteArrayInputStream(data)
        }
    }
}
