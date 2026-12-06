package com.darkmodestudio.kitbox.ai

import android.content.Context
import android.net.Uri
import android.webkit.WebView
import com.darkmodestudio.kitbox.engine.DataEngine
import com.darkmodestudio.kitbox.engine.ImageEngine
import com.darkmodestudio.kitbox.engine.ImageTargetFormat
import com.darkmodestudio.kitbox.engine.PdfEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class AiRunResult(
    val summary: String,
    val exportedUris: List<Uri>
)

object KitBoxToolRegistry {
    fun loadTools(context: Context, assetName: String = "kitbox_tools.json"): JSONArray {
        val raw = context.assets.open(assetName).bufferedReader().use { it.readText() }
        return JSONArray(raw)
    }
}

class AiCommandRouter(
    private val context: Context,
    private val client: OpenAiCompatClient,
    private val uriStore: UriSessionStore,
    private val toolsJson: JSONArray = KitBoxToolRegistry.loadTools(context),
    private val animeWebViewProvider: () -> WebView? = { null }
) {
    suspend fun execute(userPrompt: String, stagedUris: List<Uri> = emptyList()): Result<AiRunResult> =
        runCatching {
            uriStore.register(stagedUris)
            val exports = mutableListOf<Uri>()
            val messages = JSONArray()
                .put(
                    JSONObject()
                        .put("role", "system")
                        .put(
                            "content",
                            "You are KitBox AI Controller. Execute user tasks by calling the provided tools. " +
                                "Only use file_id values listed below:\n${uriStore.contextSummary()}"
                        )
                )
                .put(JSONObject().put("role", "user").put("content", userPrompt))

            repeat(5) {
                val response = client.chat(messages, toolsJson).getOrThrow()
                val message = response
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                messages.put(message)

                val toolCalls = message.optJSONArray("tool_calls")
                if (toolCalls == null || toolCalls.length() == 0) {
                    return@runCatching AiRunResult(message.optString("content", "Done."), exports)
                }

                for (i in 0 until toolCalls.length()) {
                    val call = toolCalls.getJSONObject(i)
                    val fn = call.getJSONObject("function")
                    val args = JSONObject(fn.getString("arguments"))
                    val toolOutput = dispatch(fn.getString("name"), args, exports)

                    messages.put(
                        JSONObject()
                            .put("role", "tool")
                            .put("tool_call_id", call.getString("id"))
                            .put("content", toolOutput)
                    )
                }
            }
            AiRunResult("Reached max tool steps.", exports)
        }

    private suspend fun dispatch(name: String, args: JSONObject, exports: MutableList<Uri>): String =
        when (name) {
            "pdf_merge" -> {
                val ids = args.getJSONArray("file_ids")
                val uris = (0 until ids.length()).map { uriStore.resolve(ids.getString(it)) }
                PdfEngine.mergePdfs(context, uris, args.getString("out_name"))
                    .onSuccess { exports += it }
                    .fold({ "Merged PDF saved: $it" }, { "Error: ${it.message}" })
            }
            "pdf_split" -> PdfEngine.splitPdf(
                context = context,
                uri = uriStore.resolve(args.getString("file_id")),
                startPage = args.getInt("start_page"),
                endPage = args.getInt("end_page"),
                outName = args.getString("out_name")
            ).onSuccess { exports += it }.fold({ "Split PDF saved: $it" }, { "Error: ${it.message}" })

            "pdf_compress" -> PdfEngine.compressPdf(
                context = context,
                uri = uriStore.resolve(args.getString("file_id")),
                scale = args.optDouble("scale", 0.75).toFloat(),
                outName = args.getString("out_name")
            ).onSuccess { exports += it }.fold({ "Compressed PDF saved: $it" }, { "Error: ${it.message}" })

            "pdf_from_images" -> {
                val ids = args.getJSONArray("file_ids")
                val uris = (0 until ids.length()).map { uriStore.resolve(ids.getString(it)) }
                PdfEngine.imagesToPdf(context, uris, args.getString("out_name"))
                    .onSuccess { exports += it }
                    .fold({ "PDF created: $it" }, { "Error: ${it.message}" })
            }
            "image_process" -> ImageEngine.processImage(
                context = context,
                uri = uriStore.resolve(args.getString("file_id")),
                maxWidth = if (args.isNull("max_width")) null else args.getInt("max_width"),
                quality = args.optInt("quality", 85),
                format = ImageTargetFormat.valueOf(args.getString("format")),
                stripExif = args.optBoolean("strip_exif", true),
                outName = args.getString("out_name")
            ).onSuccess { exports += it }.fold({ "Image saved: $it" }, { "Error: ${it.message}" })

            "data_format_json" -> DataEngine.formatJson(
                input = args.getString("input"),
                minify = args.optBoolean("minify", false)
            ).fold({ it }, { "Error: ${it.message}" })

            "data_csv_to_json" -> DataEngine.csvToJson(args.getString("csv"))
                .fold({ it }, { "Error: ${it.message}" })

            "data_transform" -> {
                val input = args.getString("input")
                when (args.getString("operation")) {
                    "base64_encode" -> DataEngine.base64Encode(input)
                    "base64_decode" -> DataEngine.base64Decode(input).fold({ it }, { "Error: ${it.message}" })
                    "url_encode" -> DataEngine.urlEncode(input)
                    "url_decode" -> DataEngine.urlDecode(input).fold({ it }, { "Error: ${it.message}" })
                    "sha256" -> DataEngine.hash(input, "SHA-256")
                    "md5" -> DataEngine.hash(input, "MD5")
                    "regex_match" -> DataEngine.testRegex(args.getString("pattern"), input)
                        .fold({ it.joinToString(", ") }, { "Error: ${it.message}" })
                    else -> "Unsupported operation"
                }
            }
            "anime_studio_render" -> withContext(Dispatchers.Main) {
                val webView = animeWebViewProvider()
                    ?: return@withContext "Anime Studio WebView not active"
                val jsPayload = JSONObject.quote(args.toString())
                webView.evaluateJavascript("window.KitBoxStudio?.runFromAi($jsPayload);", null)
                "Anime.js Studio updated (${args.getString("mode")})."
            }
            else -> "Unknown tool: $name"
        }
}
