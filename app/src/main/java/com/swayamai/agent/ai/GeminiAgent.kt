package com.swayamai.agent.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

/** First live provider adapter: turns the brief into a design execution plan. */
class GeminiAgent(private val model: String = "gemini-3.8-flash") {
    suspend fun createPlan(userPrompt: String, language: String, apiKey: String): String =
        withContext(Dispatchers.IO) {
            require(userPrompt.isNotBlank()) { "कामाची सूचना रिकामी आहे." }
            require(apiKey.isNotBlank()) { "Settings मध्ये Gemini API key सेव्ह करा." }
            val system = """
                You are SwayamAI, a mobile autonomous graphic-design agent.
                Understand the user's request and return a practical execution plan.
                Reply in the requested language: $language.
                For graphic tasks specify canvas size/aspect ratio, visual hierarchy,
                background, subject/photo treatment, typography, exact text placement,
                color palette, and final quality checks.
                Be honest: do not claim an image was rendered or edited. This step only
                plans the work. Use concise sections: समजलेले काम, डिझाइन योजना,
                लागणारे साहित्य, तपासणी.
            """.trimIndent()
            val body = JSONObject()
                .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", system))))
                .put("contents", JSONArray().put(JSONObject().put("role", "user").put(
                    "parts", JSONArray().put(JSONObject().put("text", userPrompt))
                )))
                .put("generationConfig", JSONObject().put("temperature", 0.35).put("maxOutputTokens", 1800))
            val endpoint = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
            var lastError: Exception? = null
            for (attempt in 0..1) {
                var connection: HttpURLConnection? = null
                try {
                    connection = (endpoint.openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        connectTimeout = 20000
                        readTimeout = 45000
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json; charset=utf-8")
                        setRequestProperty("x-goog-api-key", apiKey)
                    }
                    connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                    val code = connection.responseCode
                    val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                    val responseText = stream?.use { BufferedReader(InputStreamReader(it)).readText() }.orEmpty()
                    if (code == 429) throw IllegalStateException("Gemini API quota/rate limit संपला आहे. Quota reset होईपर्यंत थांबा; दुसरा अधिकृत provider वापरू शकता.")
                    if (code == 401 || code == 403) throw IllegalStateException("Gemini API key अमान्य आहे किंवा API access परवानगी नाही.")
                    if (code !in 200..299) throw IllegalStateException("Gemini सेवा त्रुटी ($code): ${responseText.take(350)}")
                    val candidates = JSONObject(responseText).optJSONArray("candidates")
                        ?: throw IllegalStateException("AI कडून उत्तर मिळाले नाही.")
                    val parts = candidates.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")
                        ?: throw IllegalStateException("AI उत्तर रिकामे आहे.")
                    val result = buildString {
                        for (i in 0 until parts.length()) {
                            val partText = parts.optJSONObject(i)?.optString("text").orEmpty()
                            if (partText.isNotBlank()) append(partText).append("\n")
                        }
                    }.trim()
                    if (result.isBlank()) throw IllegalStateException("AI कडून वाचता येणारे उत्तर मिळाले नाही.")
                    return@withContext result
                } catch (e: Exception) {
                    lastError = e
                    if (e.message?.contains("quota/rate limit") == true ||
                        e.message?.contains("अमान्य") == true ||
                        e.message?.contains("परवानगी") == true || attempt == 1
                    ) throw e
                    // One bounded retry for transient errors only; never bypass quota limits.
                    kotlinx.coroutines.delay(700)
                } finally {
                    connection?.disconnect()
                }
            }
            throw lastError ?: IllegalStateException("AI request अयशस्वी.")
        }
}
