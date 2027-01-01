package com.swayamai.agent.ai

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Generates a PNG using Gemini's native image-generation model and saves it to Pictures/SwayamAI. */
class GeminiImageRenderer(private val model: String = "gemini-3.1-flash-image") {
    suspend fun render(context: Context, prompt: String, apiKey: String): Uri =
        withContext(Dispatchers.IO) {
            require(prompt.isNotBlank()) { "बॅनरची सूचना रिकामी आहे." }
            require(apiKey.isNotBlank()) { "Gemini API key सेट करा." }
            val body = JSONObject()
                .put("contents", JSONArray().put(JSONObject().put("role", "user")
                    .put("parts", JSONArray().put(JSONObject().put("text",
                        "Create a polished, publication-ready graphic design. Follow this brief precisely. Preserve all supplied wording exactly. $prompt")))))
                .put("generationConfig", JSONObject().put("responseModalities", JSONArray().put("TEXT").put("IMAGE")))
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
            val connection = url.openConnection() as HttpURLConnection
            val bytes: ByteArray
            try {
                connection.requestMethod = "POST"
                connection.connectTimeout = 25000
                connection.readTimeout = 120000
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("x-goog-api-key", apiKey)
                connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = connection.responseCode
                val response = (if (code in 200..299) connection.inputStream else connection.errorStream)
                    ?.bufferedReader()?.use { it.readText() }.orEmpty()
                if (code == 429) throw IllegalStateException("Gemini image quota/rate limit संपली.")
                if (code !in 200..299) throw IllegalStateException("Gemini image API HTTP $code: ${response.take(300)}")
                val parts = JSONObject(response).optJSONArray("candidates")?.optJSONObject(0)
                    ?.optJSONObject("content")?.optJSONArray("parts") ?: JSONArray()
                var imageData: String? = null
                for (i in 0 until parts.length()) {
                    val inline = parts.optJSONObject(i)?.optJSONObject("inlineData")
                    if (inline != null && inline.optString("mimeType").startsWith("image/")) {
                        imageData = inline.optString("data")
                        if (!imageData.isNullOrBlank()) break
                    }
                }
                bytes = android.util.Base64.decode(imageData
                    ?: throw IllegalStateException("या model ने image परत दिली नाही. Model/API access तपासा."), android.util.Base64.DEFAULT)
            } finally { connection.disconnect() }

            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "SwayamAI-${System.currentTimeMillis()}.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/SwayamAI")
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("फोनच्या Gallery मध्ये image सेव्ह करता आली नाही.")
            try {
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                    ?: throw IllegalStateException("Image file उघडता आली नाही.")
                uri
            } catch (e: Exception) {
                context.contentResolver.delete(uri, null, null)
                throw e
            }
        }
}
