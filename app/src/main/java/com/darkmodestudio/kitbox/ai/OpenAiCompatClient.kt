package com.darkmodestudio.kitbox.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AiConfig(
    val baseUrl: String,
    val apiKey: String,
    val model: String
)

class OpenAiCompatClient(private val config: AiConfig) {
    suspend fun chat(messages: JSONArray, tools: JSONArray): Result<JSONObject> =
        withContext(Dispatchers.IO) {
            runCatching {
                val endpoint = "${config.baseUrl.trimEnd('/')}/chat/completions"
                val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15_000
                    readTimeout = 45_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Authorization", "Bearer ${config.apiKey}")
                }

                val body = JSONObject()
                    .put("model", config.model)
                    .put("messages", messages)
                    .put("tools", tools)
                    .put("tool_choice", "auto")
                    .put("temperature", 0.1)

                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

                val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
                val raw = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (conn.responseCode !in 200..299) {
                    error("HTTP ${conn.responseCode}: $raw")
                }
                JSONObject(raw)
            }
        }
}
