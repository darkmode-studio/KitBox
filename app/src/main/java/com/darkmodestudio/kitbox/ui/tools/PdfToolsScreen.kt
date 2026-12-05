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
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.darkmodestudio.kitbox.engine.ExportManager
import com.darkmodestudio.kitbox.engine.PdfEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PdfToolsScreen(
    sharedUris: List<Uri>,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedPdfs by remember { mutableStateOf(sharedUris) }
    var selectedImages by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var splitStart by remember { mutableStateOf("1") }
    var splitEnd by remember { mutableStateOf("2") }
    var busy by remember { mutableStateOf(false) }

    val pickPdfs = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) {
        if (it.isNotEmpty()) selectedPdfs = it
    }
    val pickImages = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) {
        if (it.isNotEmpty()) selectedImages = it
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("PDF Studio", fontWeight = FontWeight.Bold)
        Text("Selected PDFs: ${selectedPdfs.size}")

        Button(onClick = { pickPdfs.launch(arrayOf("application/pdf")) }) {
            Text("Select PDF(s)")
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Merge / Compress", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = !busy && selectedPdfs.size >= 2,
                        onClick = {
                            busy = true
                            scope.launch {
                                val res = withContext(Dispatchers.IO) {
                                    PdfEngine.mergePdfs(context, selectedPdfs, "KitBox_Merged_${System.currentTimeMillis()}.pdf")
                                }
                                busy = false
                                res.onSuccess {
                                    onShowMessage("Merged PDF saved to Downloads/KitBox")
                                    ExportManager.shareUri(context, it, "application/pdf")
                                }.onFailure { onShowMessage(it.message ?: "Merge failed") }
                            }
                        }
                    ) { Text("Merge PDFs") }

                    Button(
                        enabled = !busy && selectedPdfs.isNotEmpty(),
                        onClick = {
                            busy = true
                            scope.launch {
                                val res = withContext(Dispatchers.IO) {
                                    PdfEngine.compressPdf(context, selectedPdfs.first(), 0.7f, "KitBox_Compressed_${System.currentTimeMillis()}.pdf")
                                }
                                busy = false
                                res.onSuccess {
                                    onShowMessage("Compressed PDF saved to Downloads/KitBox")
                                    ExportManager.shareUri(context, it, "application/pdf")
                                }.onFailure { onShowMessage(it.message ?: "Compress failed") }
                            }
                        }
                    ) { Text("Compress") }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Split Page Range", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = splitStart,
                        onValueChange = { splitStart = it },
                        label = { Text("Start") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = splitEnd,
                        onValueChange = { splitEnd = it },
                        label = { Text("End") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(
                    enabled = !busy && selectedPdfs.isNotEmpty(),
                    onClick = {
                        busy = true
                        val s = splitStart.toIntOrNull() ?: 1
                        val e = splitEnd.toIntOrNull() ?: s
                        scope.launch {
                            val res = withContext(Dispatchers.IO) {
                                PdfEngine.splitPdf(context, selectedPdfs.first(), s, e, "KitBox_Split_${System.currentTimeMillis()}.pdf")
                            }
                            busy = false
                            res.onSuccess {
                                onShowMessage("Split PDF saved to Downloads/KitBox")
                                ExportManager.shareUri(context, it, "application/pdf")
                            }.onFailure { onShowMessage(it.message ?: "Split failed") }
                        }
                    }
                ) { Text("Extract Pages") }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Images to PDF (${selectedImages.size} selected)", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { pickImages.launch(arrayOf("image/*")) }) {
                        Text("Pick Images")
                    }
                    Button(
                        enabled = !busy && selectedImages.isNotEmpty(),
                        onClick = {
                            busy = true
                            scope.launch {
                                val res = withContext(Dispatchers.IO) {
                                    PdfEngine.imagesToPdf(context, selectedImages, "KitBox_Images_${System.currentTimeMillis()}.pdf")
                                }
                                busy = false
                                res.onSuccess {
                                    onShowMessage("PDF created in Downloads/KitBox")
                                    ExportManager.shareUri(context, it, "application/pdf")
                                }.onFailure { onShowMessage(it.message ?: "Conversion failed") }
                            }
                        }
                    ) { Text("Convert to PDF") }
                }
            }
        }
    }
}
