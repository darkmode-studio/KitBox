package com.darkmodestudio.kitbox.ui.tools

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.darkmodestudio.kitbox.engine.ExportManager
import com.darkmodestudio.kitbox.engine.ImageEngine
import com.darkmodestudio.kitbox.engine.ImageTargetFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ImageToolsScreen(
    sharedUris: List<Uri>,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedImage by remember { mutableStateOf(sharedUris.firstOrNull()) }
    var maxWidthText by remember { mutableStateOf("1080") }
    var quality by remember { mutableFloatStateOf(85f) }
    var targetFormat by remember { mutableStateOf(ImageTargetFormat.JPEG) }
    var stripExif by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) selectedImage = uri
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Image Lab", fontWeight = FontWeight.Bold)
        Button(onClick = { pickImage.launch(arrayOf("image/*")) }) {
            Text(if (selectedImage == null) "Select Image" else "Change Image")
        }

        OutlinedTextField(
            value = maxWidthText,
            onValueChange = { maxWidthText = it },
            label = { Text("Max Width (px, blank = keep original)") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Format")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ImageTargetFormat.entries.forEach { fmt ->
                FilterChip(
                    selected = targetFormat == fmt,
                    onClick = { targetFormat = fmt },
                    label = { Text(fmt.label) }
                )
            }
        }

        Text("Quality: ${quality.toInt()}%")
        Slider(value = quality, onValueChange = { quality = it }, valueRange = 20f..100f)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = stripExif, onCheckedChange = { stripExif = it })
            Text("Strip EXIF Metadata (GPS / Camera)")
        }

        Button(
            enabled = !busy && selectedImage != null,
            onClick = {
                val uri = selectedImage ?: return@Button
                busy = true
                val maxW = maxWidthText.toIntOrNull()
                scope.launch {
                    val res = withContext(Dispatchers.IO) {
                        ImageEngine.processImage(
                            context = context,
                            uri = uri,
                            maxWidth = maxW,
                            quality = quality.toInt(),
                            format = targetFormat,
                            stripExif = stripExif,
                            outName = "KitBox_Img_${System.currentTimeMillis()}.${targetFormat.ext}"
                        )
                    }
                    busy = false
                    res.onSuccess {
                        onShowMessage("Image saved to Downloads/KitBox")
                        ExportManager.shareUri(context, it, targetFormat.mime)
                    }.onFailure { onShowMessage(it.message ?: "Image processing failed") }
                }
            }
        ) {
            Text(if (busy) "Processing..." else "Process & Export")
        }
    }
}
