package ua.kpi.pw06.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.util.UUID

class MediaRepository(private val context: Context) {
    private val mediaDir = File(context.filesDir, "object_media").also { it.mkdirs() }
    private val indexFile = File(mediaDir, "index.json")
    private val gson = com.google.gson.Gson()

    fun list(): List<MediaItem> {
        if (!indexFile.exists()) return emptyList()
        val type = object : com.google.gson.reflect.TypeToken<List<MediaItem>>() {}.type
        return gson.fromJson(indexFile.readText(), type) ?: emptyList()
    }

    fun importUri(uri: Uri, displayName: String?, mimeType: String?): MediaItem {
        val resolvedName = displayName ?: queryDisplayName(uri) ?: "file_${System.currentTimeMillis()}"
        val safeName = resolvedName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val target = File(mediaDir, "${UUID.randomUUID()}_$safeName")
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        } ?: error("Unable to read selected file")
        val resolvedMime = mimeType ?: context.contentResolver.getType(uri) ?: guessMime(safeName)
        val item = MediaItem(
            id = UUID.randomUUID().toString(),
            name = safeName,
            path = target.absolutePath,
            mimeType = resolvedMime,
            addedAt = System.currentTimeMillis()
        )
        val next = list() + item
        indexFile.writeText(gson.toJson(next))
        return item
    }

    fun delete(id: String): List<MediaItem> {
        val current = list()
        val target = current.find { it.id == id }
        if (target != null) File(target.path).delete()
        val next = current.filterNot { it.id == id }
        indexFile.writeText(gson.toJson(next))
        return next
    }

    fun isImage(mime: String) = mime.startsWith("image/")
    fun isPdf(mime: String) = mime.contains("pdf", ignoreCase = true)

    private fun queryDisplayName(uri: Uri): String? {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (!cursor.moveToFirst()) return null
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index < 0) return null
                return cursor.getString(index)
            }
        return null
    }

    private fun guessMime(name: String): String = when {
        name.endsWith(".png", true) || name.endsWith(".jpg", true) ||
            name.endsWith(".jpeg", true) || name.endsWith(".webp", true) -> "image/*"
        name.endsWith(".pdf", true) -> "application/pdf"
        else -> "application/octet-stream"
    }
}
