package com.darkmodestudio.kitbox.ui.tools

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.darkmodestudio.kitbox.engine.ExportManager
import com.darkmodestudio.kitbox.engine.UtilityEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun UtilitiesScreen(onShowMessage: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var qrText by remember { mutableStateOf("https://github.com/darkmode-studio/KitBox") }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }

    var bizName by remember { mutableStateOf("Darkmode Studio") }
    var clientName by remember { mutableStateOf("Client Name") }
    var itemDesc by remember { mutableStateOf("Design & App Development") }
    var amount by remember { mutableStateOf("$250.00") }

    var hexInput by remember { mutableStateOf("#73A2FA") }
    var colorResult by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Everyday Utilities", fontWeight = FontWeight.Bold)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("QR Code Generator", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(
                    value = qrText,
                    onValueChange = { qrText = it },
                    label = { Text("URL or Text") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        UtilityEngine.generateQrBitmap(qrText)
                            .onSuccess { qrBitmap = it }
                            .onFailure { onShowMessage(it.message ?: "QR error") }
                    }) { Text("Generate QR") }

                    if (qrBitmap != null) {
                        Button(onClick = {
                            val bmp = qrBitmap ?: return@Button
                            scope.launch {
                                val res = withContext(Dispatchers.IO) {
                                    ExportManager.saveToDownloads(context, "KitBox_QR_${System.currentTimeMillis()}.png", "image/png") { os ->
                                        bmp.compress(Bitmap.CompressFormat.PNG, 100, os)
                                    }
                                }
                                res.onSuccess { onShowMessage("QR saved to Downloads/KitBox") }
                            }
                        }) { Text("Save PNG") }
                    }
                }
                qrBitmap?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "QR Code",
                        modifier = Modifier.size(160.dp)
                    )
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Offline Invoice PDF", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(value = bizName, onValueChange = { bizName = it }, label = { Text("From") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = clientName, onValueChange = { clientName = it }, label = { Text("Bill To") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = itemDesc, onValueChange = { itemDesc = it }, label = { Text("Item") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount") }, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    scope.launch {
                        val res = withContext(Dispatchers.IO) {
                            UtilityEngine.createInvoicePdf(context, bizName, clientName, itemDesc, amount, "KitBox_Invoice_${System.currentTimeMillis()}.pdf")
                        }
                        res.onSuccess {
                            onShowMessage("Invoice PDF saved to Downloads/KitBox")
                            ExportManager.shareUri(context, it, "application/pdf")
                        }.onFailure { onShowMessage(it.message ?: "Invoice error") }
                    }
                }) { Text("Export Invoice PDF") }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Color Converter", fontWeight = FontWeight.SemiBold)
                OutlinedTextField(value = hexInput, onValueChange = { hexInput = it }, label = { Text("HEX Color") }, modifier = Modifier.fillMaxWidth())
                Button(onClick = {
                    colorResult = UtilityEngine.hexToRgbHsl(hexInput).getOrElse { "Invalid HEX" }
                }) { Text("Convert") }
                if (colorResult.isNotEmpty()) Text(colorResult)
            }
        }
    }
}
