package com.darkmodestudio.kitbox.ai

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns

data class StagedFile(
    val id: String,
    val uri: Uri,
    val name: String,
    val mime: String
)

class UriSessionStore(private val context: Context) {
    private val files = linkedMapOf<String, StagedFile>()

    fun register(uris: List<Uri>): List<StagedFile> {
        files.clear()
        return uris.mapIndexed { idx, uri ->
            val id = "file_$idx"
            val name = queryName(uri) ?: "file_$idx"
            val mime = context.contentResolver.getType(uri) ?: "application/octet-stream"
            StagedFile(id, uri, name, mime).also { files[id] = it }
        }
    }

    fun resolve(id: String): Uri = files[id]?.uri ?: error("Unknown file_id: $id")

    fun contextSummary(): String =
        files.values.joinToString("\n") { "- ${it.id}: ${it.name} (${it.mime})" }
            .ifBlank { "No files currently staged." }

    private fun queryName(uri: Uri): String? =
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
}
