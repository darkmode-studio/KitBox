package com.darkmodestudio.kitbox.ai

import android.content.Context

enum class AiPreset(val label: String, val baseUrl: String, val defaultModel: String) {
    GROQ("Groq", "https://api.groq.com/openai/v1", "llama-3.3-70b-versatile"),
    OPENROUTER("OpenRouter", "https://openrouter.ai/api/v1", "openai/gpt-4o-mini"),
    GEMINI("Gemini", "https://generativelanguage.googleapis.com/v1beta/openai/", "gemini-2.5-flash"),
    CUSTOM("Custom", "", "")
}

class AiSettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("kitbox_ai_prefs", Context.MODE_PRIVATE)

    fun load(): AiConfig = AiConfig(
        baseUrl = prefs.getString("base_url", AiPreset.GROQ.baseUrl).orEmpty(),
        apiKey = prefs.getString("api_key", "").orEmpty(),
        model = prefs.getString("model", AiPreset.GROQ.defaultModel).orEmpty()
    )

    fun save(config: AiConfig) {
        prefs.edit()
            .putString("base_url", config.baseUrl.trim())
            .putString("api_key", config.apiKey.trim())
            .putString("model", config.model.trim())
            .apply()
    }
}
