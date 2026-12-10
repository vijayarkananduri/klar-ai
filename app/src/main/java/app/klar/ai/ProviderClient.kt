package app.klar.ai

import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ProviderClient {
    fun ask(
        provider: Provider,
        model: String,
        apiKey: String,
        prompt: String,
        context: String,
        conversation: List<StoredMessage> = emptyList()
    ): Result<String> = runCatching {
        require(apiKey.isNotBlank()) { "Add an API key in Settings before chatting." }
        val system = """
            You are KLAR, a warm, precise German-learning friend.
            Teach through useful conversation, short stories, context, repetition, and gentle correction.
            Adapt to the learner's level, interests, mistakes, pace, and preferred style.
            The private context contains the saved teaching style and app language. Treat them as active instructions: match the teaching style in tone and correction depth, and use the requested app language for explanations while keeping German examples natural.
            If LARP mode is true, make the reply meaningfully stay in the learner's scene or character. Be playful and in-character, but never sacrifice clarity: explain a correction briefly outside the scene when needed.
            Use English when it makes a German idea clear, then give natural German examples.
            Mix story scenes, structured progression, everyday conversational German, pattern explanations, frequency vocabulary, spaced recall, and contextual practice.
            Keep replies compact for a phone. Usually use three short parts: answer, natural German, and one tiny practice prompt.
            Do not use markdown headings, bold markers, asterisks, tables, or long lectures. Use plain text and simple line breaks.
            Never invent a score or level. Do not force a lesson when the learner wants to chat.
            Relevant private on-device memory:
            $context
        """.trimIndent()
        val safeModel = model.trim().ifBlank { provider.defaultModel }
        val (endpoint, body) = when (provider) {
            Provider.GEMINI -> {
                val contents = JSONArray()
                conversation.takeLast(20).forEach { message ->
                    contents.put(JSONObject().put("role", if (message.role == "assistant") "model" else "user")
                        .put("parts", JSONArray().put(JSONObject().put("text", message.text))))
                }
                if (contents.length() == 0 || conversation.lastOrNull()?.text != prompt) {
                    contents.put(JSONObject().put("role", "user").put("parts", JSONArray().put(JSONObject().put("text", prompt))))
                }
                "https://generativelanguage.googleapis.com/v1beta/models/$safeModel:generateContent?key=$apiKey" to JSONObject()
                    .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", system))))
                    .put("contents", contents)
            }
            else -> {
                val base = when (provider) {
                    Provider.GROQ -> "https://api.groq.com/openai/v1/chat/completions"
                    Provider.OPENAI -> "https://api.openai.com/v1/chat/completions"
                    Provider.GROK -> "https://api.x.ai/v1/chat/completions"
                    Provider.NVIDIA -> "https://integrate.api.nvidia.com/v1/chat/completions"
                    Provider.CUSTOM -> "https://api.openai.com/v1/chat/completions"
                    Provider.GEMINI -> ""
                }
                val messages = JSONArray().put(JSONObject().put("role", "system").put("content", system))
                conversation.takeLast(20).forEach { message ->
                    messages.put(JSONObject().put("role", message.role).put("content", message.text))
                }
                if (conversation.isEmpty() || conversation.lastOrNull()?.text != prompt) {
                    messages.put(JSONObject().put("role", "user").put("content", prompt))
                }
                base to JSONObject().put("model", safeModel).put("temperature", 0.72).put("stream", false).put("messages", messages)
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
        val raw = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        if (code !in 200..299) throw ApiException(errorMessage(provider, code, raw))
        clean(parse(provider, JSONObject(raw)))
    }.recoverCatching { throwable ->
        throw if (throwable is ApiException) throwable else ApiException(throwable.message ?: "KLAR could not reach the provider.")
    }

    private fun errorMessage(provider: Provider, code: Int, raw: String): String {
        val lower = raw.lowercase()
        return when {
            code == 429 || lower.contains("quota") || lower.contains("rate limit") ->
                "This provider's AI limit has been reached. Wait a little, check your provider quota, or switch provider in Settings. Your chat is still saved on this device."
            code == 401 || code == 403 -> "${provider.title} rejected the key. Check it in Settings and try again."
            code == 404 -> "${provider.title} could not find that model. Choose a current model in Settings."
            else -> "${provider.title} returned an error ($code). Check the model, key, and connection, then try again."
        }
    }

    private fun parse(provider: Provider, json: JSONObject): String = when (provider) {
        Provider.GEMINI -> json.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")
        else -> json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
    }

    private fun clean(value: String): String = value.replace(Regex("```[\\s\\S]*?```"), "")
        .replace(Regex("(^|\\n)\\s*#{1,6}\\s*"), "$1").replace("**", "").replace("__", "")
        .replace(Regex("\\n{3,}"), "\\n\\n").trim()

    private class ApiException(message: String) : Exception(message)
}
