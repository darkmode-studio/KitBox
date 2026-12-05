package com.darkmodestudio.kitbox.engine

import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest

object DataEngine {
    fun formatJson(input: String, minify: Boolean = false): Result<String> = runCatching {
        val trimmed = input.trim()
        val indent = if (minify) 0 else 2
        when {
            trimmed.startsWith("{") -> JSONObject(trimmed).toString(indent)
            trimmed.startsWith("[") -> JSONArray(trimmed).toString(indent)
            else -> error("Input must start with { or [")
        }
    }

    fun csvToJson(csv: String): Result<String> = runCatching {
        val lines = csv.lines().map { it.trim() }.filter { it.isNotEmpty() }
        require(lines.size >= 2) { "CSV needs a header row and at least one data row" }
        val headers = lines.first().split(",").map { it.trim() }
        val array = JSONArray()
        for (row in lines.drop(1)) {
            val cols = row.split(",")
            val obj = JSONObject()
            headers.forEachIndexed { idx, h ->
                obj.put(h, cols.getOrNull(idx)?.trim().orEmpty())
            }
            array.put(obj)
        }
        array.toString(2)
    }

    fun base64Encode(input: String): String =
        Base64.encodeToString(input.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)

    fun base64Decode(input: String): Result<String> = runCatching {
        String(Base64.decode(input.trim(), Base64.DEFAULT), Charsets.UTF_8)
    }

    fun urlEncode(input: String): String = URLEncoder.encode(input, "UTF-8")

    fun urlDecode(input: String): Result<String> = runCatching {
        URLDecoder.decode(input, "UTF-8")
    }

    fun hash(input: String, algorithm: String): String {
        val bytes = MessageDigest.getInstance(algorithm).digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun testRegex(pattern: String, sample: String): Result<List<String>> = runCatching {
        Regex(pattern).findAll(sample).map { it.value }.toList()
    }
}
