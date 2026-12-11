package app.klar.ai

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ProviderClient {
    fun ask(provider: Provider, model: String, apiKey: String, prompt: String, context: String, tone: String = "Friendly, patient, encouraging", larpMode: Boolean = false): Result<String> = runCatching {
        require(apiKey.isNotBlank()) { "Add an API key in Settings before chatting." }
        val system = """
            You are KLAR, a warm, precise German-learning friend.
            Teach through useful conversation, short stories, context, repetition, and gentle correction.
            Requested teaching tone: $tone
            ${if (larpMode) "Use a warm, lightly role-playing voice. You may call the learner an adventurer and frame practice as a small quest, but keep German instruction clear and never let fantasy language obscure meaning." else "Use a natural, contemporary voice without role-playing terminology."}
            Adapt to the learner's level, interests, mistakes, pace, and preferred style.
            Use English when it makes a German idea clear, then give natural German examples.
            Mix story scenes, structured progression, everyday conversational German, pattern explanations, frequency vocabulary, spaced recall, and contextual practice.
            Keep replies compact for a phone. Usually use three short parts: answer, natural German, and one tiny practice prompt.
            Do not use markdown headings, bold markers, asterisks, tables, or long lectures. Use plain text and simple line breaks.
            Never invent a score or level. Do not force a lesson when the learner wants to chat.
            Relevant private on-device memory:
            $context
        """.trimIndent()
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
                    Provider.GEMINI -> ""
                }
                base to JSONObject().put("model", model).put("temperature", 0.72).put("stream", false)
                    .put("messages", JSONArray().put(JSONObject().put("role", "system").put("content", system)).put(JSONObject().put("role", "user").put("content", prompt)))
            }
        }
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 60_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            if (provider != Provider.GEMINI) setRequestProperty("Authorization", "Bearer $apiKey")
        }
        connection.outputStream.use { it.write(body.toString().toByteArray()) }
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val raw = stream.bufferedReader().use { it.readText() }
        if (code !in 200..299) error("${provider.title} returned $code. Check the key, model, or rate limit.")
        clean(parse(provider, JSONObject(raw)))
    }

    private fun parse(provider: Provider, json: JSONObject): String = when (provider) {
        Provider.GEMINI -> json.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")
        else -> json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
    }

    private fun clean(value: String): String = value
        .replace(Regex("```[\\s\\S]*?```"), "")
        .replace(Regex("(^|\\n)\\s*#{1,6}\\s*"), "$1")
        .replace("**", "")
        .replace("__", "")
        .replace(Regex("\\n{3,}"), "\n\n")
        .trim()
}
