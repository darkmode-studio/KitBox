package com.darkmodestudio.kitbox.ui.animestudio

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.darkmodestudio.kitbox.bridge.KitBoxBridge

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AnimeStudioScreen(
    onShowMessage: (String) -> Unit
) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.allowFileAccess = true
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                addJavascriptInterface(KitBoxBridge(context, onShowMessage), "KitBoxBridge")
                loadUrl("file:///android_asset/anime_studio/index.html")
            }
        }
    )
}
