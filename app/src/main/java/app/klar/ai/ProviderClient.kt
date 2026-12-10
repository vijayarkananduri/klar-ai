package app.klar.ai

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ProviderClient {
    fun ask(provider: Provider, model: String, apiKey: String, prompt: String, context: String): Result<String> = runCatching {
        require(apiKey.isNotBlank()) { "Add an API key in Settings before chatting." }
        val system = "You are KLAR, a private personal AI companion. Be warm, observant, concise, and adapt to the user's style. Do not claim to be human. Use this local memory only when relevant:\n$context"
        val (endpoint, body) = when (provider) {
            Provider.GEMINI -> "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey" to JSONObject()
                .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", system))))
                .put("contents", JSONArray().put(JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text", prompt)))))
            else -> {
                val base = when (provider) {
                    Provider.GROQ -> "https://api.groq.com/openai/v1/chat/completions"
                    Provider.OPENAI -> "https://api.openai.com/v1/chat/completions"
                    Provider.GROK -> "https://api.x.ai/v1/chat/completions"
                    Provider.NVIDIA -> "https://integrate.api.nvidia.com/v1/chat/completions"
                    Provider.CUSTOM -> "https://api.openai.com/v1/chat/completions"
                    else -> ""
                }
                base to JSONObject().put("model", model).put("temperature", 0.78).put("stream", false)
                    .put("messages", JSONArray().put(JSONObject().put("role", "system").put("content", system)).put(JSONObject().put("role", "user").put("content", prompt)))
            }
        }
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"; connectTimeout = 20_000; readTimeout = 60_000; doOutput = true
            setRequestProperty("Content-Type", "application/json")
            if (provider != Provider.GEMINI) setRequestProperty("Authorization", "Bearer $apiKey")
        }
        connection.outputStream.use { it.write(body.toString().toByteArray()) }
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val raw = stream.bufferedReader().use { it.readText() }
        if (code !in 200..299) error("${provider.title} returned $code. Check the key, model, or rate limit.")
        parse(provider, JSONObject(raw))
    }

    private fun parse(provider: Provider, json: JSONObject): String = when (provider) {
        Provider.GEMINI -> json.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")
        else -> json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
    }
}
