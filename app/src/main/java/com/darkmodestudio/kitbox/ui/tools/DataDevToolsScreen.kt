package com.darkmodestudio.kitbox.ui.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.darkmodestudio.kitbox.engine.DataEngine

@Composable
fun DataDevToolsScreen() {
    var input by remember { mutableStateOf("{\"name\":\"KitBox\",\"offline\":true}") }
    var regexPattern by remember { mutableStateOf("\\b[A-Za-z0-9_]+\\b") }
    var output by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Data & Dev Tools", fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            label = { Text("Input (JSON / CSV / Text)") },
            minLines = 4,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                output = DataEngine.formatJson(input, minify = false).getOrElse { "Error: ${it.message}" }
            }) { Text("Format JSON") }
            Button(onClick = {
                output = DataEngine.csvToJson(input).getOrElse { "Error: ${it.message}" }
            }) { Text("CSV -> JSON") }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { output = DataEngine.base64Encode(input) }) { Text("Base64 Enc") }
            Button(onClick = {
                output = DataEngine.base64Decode(input).getOrElse { "Error: ${it.message}" }
            }) { Text("Base64 Dec") }
            Button(onClick = { output = DataEngine.hash(input, "SHA-256") }) { Text("SHA-256") }
        }

        OutlinedTextField(
            value = regexPattern,
            onValueChange = { regexPattern = it },
            label = { Text("Regex Pattern") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = {
            output = DataEngine.testRegex(regexPattern, input)
                .map { "Matches (${it.size}): ${it.joinToString(", ")}" }
                .getOrElse { "Error: ${it.message}" }
        }) { Text("Test Regex") }

        OutlinedTextField(
            value = output,
            onValueChange = {},
            readOnly = true,
            label = { Text("Output") },
            minLines = 4,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
