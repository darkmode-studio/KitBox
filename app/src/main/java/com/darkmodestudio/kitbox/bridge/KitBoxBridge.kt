package com.darkmodestudio.kitbox.bridge

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.webkit.JavascriptInterface
import com.darkmodestudio.kitbox.engine.ExportManager

class KitBoxBridge(
    private val context: Context,
    private val onSaved: (String) -> Unit
) {
    @JavascriptInterface
    fun savePngDataUrl(dataUrl: String) {
        val base64Part = dataUrl.substringAfter("base64,", "")
        if (base64Part.isBlank()) return
        val bytes = Base64.decode(base64Part, Base64.DEFAULT)
        val name = "KitBox_Anime_${System.currentTimeMillis()}.png"
        val result = ExportManager.saveToDownloads(context, name, "image/png") { os ->
            os.write(bytes)
        }
        Handler(Looper.getMainLooper()).post {
            result.onSuccess { onSaved("Saved $name to Downloads/KitBox") }
                .onFailure { onSaved("Export failed: ${it.message}") }
        }
    }
}
