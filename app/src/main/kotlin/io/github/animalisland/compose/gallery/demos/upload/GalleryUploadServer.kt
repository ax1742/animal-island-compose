package io.github.animalisland.compose.gallery.demos.upload

import java.io.BufferedInputStream
import java.io.Closeable
import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** Receives the demo's multipart requests on the device loopback interface. */
internal class GalleryUploadServer : Closeable {
    private val listener = ServerSocket(0, 8, InetAddress.getByName("127.0.0.1"))
    private val clients = ConcurrentHashMap.newKeySet<Socket>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val baseUrl = "http://127.0.0.1:${listener.localPort}"

    init {
        scope.launch {
            while (!listener.isClosed) {
                val socket = try { listener.accept() } catch (_: IOException) { break }
                clients.add(socket)
                if (listener.isClosed) {
                    socket.close()
                    clients.remove(socket)
                    break
                }
                launch {
                    try { socket.use(::reply) } catch (_: IOException) { }
                    finally { clients.remove(socket) }
                }
            }
        }
    }

    private fun reply(client: Socket) {
        client.soTimeout = 8_000
        val input = client.getInputStream().buffered()
        val line = input.readHttpLine().split(' ', limit = 3)
        if (line.size != 3) return
        val (method, target) = line
        if (method !in setOf("POST", "PUT", "PATCH") || target !in setOf("/upload", "/reject")) return
        val headers = mutableMapOf<String, String>()
        repeat(40) {
            val header = input.readHttpLine()
            if (header.isEmpty()) {
                val type = headers["content-type"].orEmpty()
                val bytes = if (headers["transfer-encoding"].equals("chunked", true)) input.countChunks()
                    else input.consume(headers["content-length"]?.toLongOrNull() ?: throw IOException("Missing body length"))
                val accepted = type.startsWith("multipart/form-data;") && "boundary=" in type && bytes > 0
                val status = if (!accepted || target == "/reject") "422 Unprocessable Content" else "200 OK"
                val body = if (accepted) """{"method":"$method","multipartBytes":$bytes}"""
                    else """{"error":"Expected a multipart upload"}"""
                val bodyBytes = body.toByteArray(Charsets.UTF_8)
                client.getOutputStream().apply {
                    write("HTTP/1.1 $status\r\nContent-Type: application/json\r\nContent-Length: ${bodyBytes.size}\r\nConnection: close\r\n\r\n".toByteArray())
                    write(bodyBytes)
                    flush()
                }
                return
            }
            val key = header.substringBefore(':').trim().lowercase(Locale.US)
            headers[key] = header.substringAfter(':', "").trim()
        }
    }

    override fun close() {
        listener.close()
        clients.forEach { runCatching { it.close() } }
        scope.cancel()
    }
}

private const val MaxDemoBytes = 32L * 1024 * 1024

private fun BufferedInputStream.readHttpLine(): String {
    val text = StringBuilder()
    while (text.length < 8_192) {
        val byte = read()
        if (byte == -1) throw IOException("Incomplete HTTP line")
        if (byte == '\n'.code) return text.toString().trimEnd('\r')
        text.append(byte.toChar())
    }
    throw IOException("HTTP line too long")
}

private fun BufferedInputStream.consume(bytes: Long): Long {
    if (bytes !in 0..MaxDemoBytes) throw IOException("Demo accepts up to 32 MiB")
    val buffer = ByteArray(8 * 1024)
    var remaining = bytes
    while (remaining > 0) {
        val count = read(buffer, 0, minOf(buffer.size.toLong(), remaining).toInt())
        if (count < 0) throw IOException("Incomplete HTTP body")
        remaining -= count
    }
    return bytes
}

private fun BufferedInputStream.countChunks(): Long {
    var total = 0L
    while (true) {
        val count = readHttpLine().substringBefore(';').toLongOrNull(16) ?: throw IOException("Invalid chunk")
        if (count == 0L) return total
        if (count !in 1..(MaxDemoBytes - total)) throw IOException("Demo accepts up to 32 MiB")
        total += consume(count)
        if (readHttpLine().isNotEmpty()) throw IOException("Invalid chunk terminator")
    }
}
