package com.darkmodestudio.kitbox.engine

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.darkmodestudio.kitbox.model.DetectedFileType
import com.darkmodestudio.kitbox.model.ToolCatalog
import com.darkmodestudio.kitbox.model.ToolItem

data class RoutedFile(
    val uri: Uri,
    val displayName: String,
    val mimeType: String,
    val fileType: DetectedFileType,
    val matchingTools: List<ToolItem>
)

object FileRouter {
    fun inspect(context: Context, uri: Uri): RoutedFile {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri).orEmpty().lowercase()
        val name = queryDisplayName(context, uri)
        val ext = name.substringAfterLast('.', "").lowercase()

        val detected = when {
            mime == "application/pdf" || ext == "pdf" -> DetectedFileType.PDF
            mime.startsWith("image/") || ext in setOf("jpg", "jpeg", "png", "webp") -> DetectedFileType.IMAGE
            mime == "text/csv" || ext == "csv" -> DetectedFileType.CSV
            mime == "application/json" || ext == "json" -> DetectedFileType.JSON
            mime.startsWith("text/") || ext in setOf("txt", "md", "xml", "log") -> DetectedFileType.TEXT
            else -> DetectedFileType.UNKNOWN
        }

        val matches = if (detected == DetectedFileType.UNKNOWN) {
            ToolCatalog.allTools
        } else {
            ToolCatalog.allTools.filter { detected in it.supportedTypes }
        }

        return RoutedFile(
            uri = uri,
            displayName = name,
            mimeType = mime,
            fileType = detected,
            matchingTools = matches
        )
    }

    private fun queryDisplayName(context: Context, uri: Uri): String {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) {
                return cursor.getString(idx) ?: "selected_file"
            }
        }
        return uri.lastPathSegment ?: "selected_file"
    }
}
