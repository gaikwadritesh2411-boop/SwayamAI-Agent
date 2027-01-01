package com.swayamai.agent.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** OpenAI Chat Completions-compatible adapter (OpenAI, Gemini OpenAI endpoint, and custom gateways). */
class CompatibleChatAgent {
    suspend fun createPlan(prompt: String, language: String, profile: AiProviderProfile): String =
        withContext(Dispatchers.IO) {
            profile.validate()
            val system = "You are SwayamAI, an expert graphic design agent. Return a practical banner/design plan in $language. Include canvas/aspect ratio, hierarchy, photo treatment, typography, exact text placement, colors and quality checks. Do not claim an image was rendered."
            val body = JSONObject()
                .put("model", profile.model)
                .put("messages", JSONArray()
                    .put(JSONObject().put("role", "system").put("content", system))
                    .put(JSONObject().put("role", "user").put("content", prompt)))
                .put("temperature", 0.35)
            val endpoint = profile.endpoint.trimEnd('/') + if (profile.endpoint.trimEnd('/').endsWith("/chat/completions")) "" else "/chat/completions"
            val connection = (URL(endpoint).openConnection() as HttpURLConnection)
            try {
                connection.requestMethod = "POST"
                connection.connectTimeout = 20000
                connection.readTimeout = 60000
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Authorization", "Bearer ${profile.apiKey}")
                connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code == 429) throw IllegalStateException("429 quota/rate limit: provider quota संपली.")
                if (code == 401 || code == 403) throw IllegalStateException("API key अमान्य किंवा access नाकारला ($code). Settings मध्ये provider साठी योग्य API key आणि endpoint तपासा.")
                if (code == 400 && response.contains("valid API key", ignoreCase = true)) {
                    throw IllegalStateException("या endpoint ने API key अमान्य सांगितली. OpenAI साठी https://api.openai.com/v1 आणि OpenAI Platform key वापरा. Gemini साठी Gemini endpoint आणि AI Studio key वापरा. Provider नाव बदलल्याने endpoint बदलत नाही.")
                }
                if (code !in 200..299) throw IllegalStateException("Provider HTTP $code: ${response.take(250)}")
                val text = JSONObject(response).optJSONArray("choices")?.optJSONObject(0)
                    ?.optJSONObject("message")?.optString("content").orEmpty()
                require(text.isNotBlank()) { "Provider कडून रिकामे उत्तर मिळाले." }
                text
            } finally { connection.disconnect() }
        }
}
