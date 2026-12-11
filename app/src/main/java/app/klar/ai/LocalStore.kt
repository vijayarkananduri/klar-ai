package app.klar.ai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val PREFS = "klar_local"
private const val KEY_ALIAS = "klar_device_key"
private const val DEFAULT_GEMINI_MODEL = "gemini-3.6-flash"

data class StoredMessage(val role: String, val text: String, val time: Long = System.currentTimeMillis())
data class ChatSession(val id: String, val title: String, val messages: List<StoredMessage>, val updated: Long)

data class KlarSettings(
    val onboarded: Boolean = false,
    val name: String = "",
    val provider: Provider = Provider.GEMINI,
    val model: String = DEFAULT_GEMINI_MODEL,
    val notifications: Boolean = false,
    val larpMode: Boolean = false,
    val nudgeHour: Int = 20,
    val nudgeMinute: Int = 0,
    val tone: String = "Friendly, patient, encouraging",
    val level: String = "A1",
    val wordsLearned: Int = 0,
    val memoryCount: Int = 0
)

enum class Provider(val title: String, val defaultModel: String, val hint: String) {
    GEMINI("Gemini", DEFAULT_GEMINI_MODEL, "Google AI Studio key"),
    GROQ("Groq", "llama-3.3-70b-versatile", "Groq API key"),
    OPENAI("OpenAI", "gpt-4o-mini", "OpenAI API key"),
    GROK("Grok", "grok-3-mini", "xAI API key"),
    NVIDIA("NVIDIA", "meta/llama-3.1-70b-instruct", "NVIDIA API key"),
    CUSTOM("Custom", "your-model", "OpenAI-compatible provider")
}

class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val key: SecretKey by lazy { getOrCreateKey() }

    fun settings(): KlarSettings {
        val provider = runCatching {
            Provider.valueOf(prefs.getString("provider", Provider.GEMINI.name)!!)
        }.getOrDefault(Provider.GEMINI)
        val storedModel = prefs.getString("model", provider.defaultModel) ?: provider.defaultModel
        val model = if (provider == Provider.GEMINI && storedModel == "gemini-2.0-flash") {
            prefs.edit().putString("model", DEFAULT_GEMINI_MODEL).apply()
            DEFAULT_GEMINI_MODEL
        } else storedModel
        return KlarSettings(
            onboarded = prefs.getBoolean("onboarded", false),
            name = prefs.getString("name", "") ?: "",
            provider = provider,
            model = model,
            notifications = prefs.getBoolean("notifications", false),
            larpMode = prefs.getBoolean("larp_mode", false),
            nudgeHour = prefs.getInt("nudge_hour", 20).coerceIn(0, 23),
            nudgeMinute = prefs.getInt("nudge_minute", 0).coerceIn(0, 59),
            tone = prefs.getString("tone", "Friendly, patient, encouraging") ?: "Friendly, patient, encouraging",
            level = prefs.getString("level", "A1") ?: "A1",
            wordsLearned = prefs.getInt("words_learned", 0),
            memoryCount = memory().size
        )
    }

    fun completeOnboarding(name: String, provider: Provider, model: String, secret: String) {
        prefs.edit().putBoolean("onboarded", true).putString("name", name.trim().ifBlank { "Friend" })
            .putString("provider", provider.name).putString("model", model.trim().ifBlank { provider.defaultModel })
            .apply()
        saveSecret(secret)
        if (sessions().isEmpty()) createNewSession("First conversation")
    }

    fun updateProvider(provider: Provider, model: String, secret: String?) {
        prefs.edit().putString("provider", provider.name).putString("model", model.trim().ifBlank { provider.defaultModel }).apply()
        if (!secret.isNullOrBlank()) saveSecret(secret)
    }

    fun updateTone(tone: String) { prefs.edit().putString("tone", tone.trim()).apply() }
    fun updateNotifications(enabled: Boolean) { prefs.edit().putBoolean("notifications", enabled).apply() }
    fun updateLarpMode(enabled: Boolean) { prefs.edit().putBoolean("larp_mode", enabled).apply() }
    fun updateNudgeTime(hour: Int, minute: Int) {
        prefs.edit().putInt("nudge_hour", hour.coerceIn(0, 23)).putInt("nudge_minute", minute.coerceIn(0, 59)).apply()
    }
    fun apiKey(): String = decrypt(prefs.getString("api_key", "") ?: "")

    fun sessions(): List<ChatSession> = runCatching {
        val root = JSONArray(prefs.getString("sessions", "[]"))
        (0 until root.length()).map { parseSession(root.getJSONObject(it)) }.sortedByDescending { it.updated }
    }.getOrDefault(emptyList())

    fun currentId(): String = prefs.getString("current_session", sessions().firstOrNull()?.id ?: "") ?: ""
    fun currentSession(): ChatSession = sessions().firstOrNull { it.id == currentId() } ?: sessions().firstOrNull() ?: ChatSession("empty", "New conversation", emptyList(), 0)
    fun messages(): List<StoredMessage> = currentSession().messages
    fun selectSession(id: String) { if (sessions().any { it.id == id }) prefs.edit().putString("current_session", id).apply() }

    fun renameSession(id: String, title: String): Boolean {
        val cleanTitle = title.trim().take(80)
        if (cleanTitle.isBlank()) return false
        val current = sessions()
        if (current.none { it.id == id }) return false
        writeSessions(current.map { session ->
            if (session.id == id) session.copy(title = cleanTitle, updated = System.currentTimeMillis()) else session
        })
        return true
    }

    fun deleteSession(id: String): ChatSession {
        val wasCurrent = currentId() == id
        val remaining = sessions().filterNot { it.id == id }
        writeSessions(remaining)
        if (remaining.isEmpty()) return createNewSession()
        if (wasCurrent) selectSession(remaining.first().id)
        return currentSession()
    }

    fun createNewSession(title: String = "New conversation"): ChatSession {
        val session = ChatSession(System.currentTimeMillis().toString(), title, emptyList(), System.currentTimeMillis())
        writeSessions((sessions() + session).sortedByDescending { it.updated }.take(30))
        selectSession(session.id)
        return session
    }

    fun addMessages(vararg new: StoredMessage) {
        val current = currentSession()
        val updated = current.copy(
            messages = (current.messages + new).takeLast(120),
            title = if (current.messages.isEmpty() && new.isNotEmpty()) new.first().text.replace("\n", " ").take(34) else current.title,
            updated = System.currentTimeMillis()
        )
        writeSessions(sessions().filterNot { it.id == current.id } + updated)
        selectSession(updated.id)
    }

    fun memory(): List<String> = prefs.getStringSet("memory", emptySet())?.toList()?.sorted() ?: emptyList()
    fun addMemory(text: String) {
        val items = memory().toMutableSet()
        if (text.isNotBlank()) items.add(text.trim().take(280))
        prefs.edit().putStringSet("memory", items.toList().takeLast(100).toSet()).putInt("words_learned", items.size).apply()
    }

    fun exportJson(): String {
        val root = JSONObject()
            .put("format", "klar-chat-export")
            .put("version", 1)
            .put("name", settings().name)
            .put("level", settings().level)
            .put("tone", settings().tone)
            .put("memory", JSONArray(memory()))
        val chats = JSONArray()
        sessions().forEach { session ->
            val messages = JSONArray()
            session.messages.forEach { message -> messages.put(JSONObject().put("role", message.role).put("text", message.text).put("time", message.time)) }
            chats.put(JSONObject().put("id", session.id).put("title", session.title).put("updated", session.updated).put("messages", messages))
        }
        return root.put("sessions", chats).toString(2)
    }

    fun importJson(raw: String): Result<Int> = runCatching {
        val root = JSONObject(raw)
        require(root.optString("format") == "klar-chat-export") { "This is not a KLAR chat export." }
        val imported = root.optJSONArray("sessions") ?: JSONArray()
        val importedSessions = (0 until imported.length()).map { parseSession(imported.getJSONObject(it)) }
        val merged = (sessions() + importedSessions).associateBy { it.id }.values.sortedByDescending { it.updated }.take(30)
        writeSessions(merged)
        val importedMemory = root.optJSONArray("memory") ?: JSONArray()
        val memorySet = memory().toMutableSet()
        for (index in 0 until importedMemory.length()) memorySet.add(importedMemory.optString(index))
        prefs.edit().putStringSet("memory", memorySet.toList().takeLast(100).toSet()).putInt("words_learned", memorySet.size).apply()
        merged.size
    }

    fun clearAll() { prefs.edit().clear().apply() }

    private fun parseSession(o: JSONObject): ChatSession {
        val array = o.optJSONArray("messages") ?: JSONArray()
        val messages = (0 until array.length()).map { index ->
            val message = array.getJSONObject(index)
            StoredMessage(message.optString("role", "assistant"), message.optString("text"), message.optLong("time", System.currentTimeMillis()))
        }
        return ChatSession(o.optString("id", System.currentTimeMillis().toString()), o.optString("title", "New conversation"), messages, o.optLong("updated", 0))
    }

    private fun writeSessions(list: List<ChatSession>) {
        val array = JSONArray()
        list.forEach { session ->
            val messages = JSONArray()
            session.messages.forEach { messages.put(JSONObject().put("role", it.role).put("text", it.text).put("time", it.time)) }
            array.put(JSONObject().put("id", session.id).put("title", session.title).put("updated", session.updated).put("messages", messages))
        }
        prefs.edit().putString("sessions", array.toString()).apply()
    }

    private fun saveSecret(value: String) { prefs.edit().putString("api_key", encrypt(value)).apply() }
    private fun getOrCreateKey(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
        return generator.generateKey()
    }

    private fun encrypt(value: String): String {
        if (value.isBlank()) return ""
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        return Base64.encodeToString(cipher.iv + cipher.doFinal(value.toByteArray(StandardCharsets.UTF_8)), Base64.NO_WRAP)
    }

    private fun decrypt(value: String): String = runCatching {
        if (value.isBlank()) return ""
        val bytes = Base64.decode(value, Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
        String(cipher.doFinal(bytes.copyOfRange(12, bytes.size)), StandardCharsets.UTF_8)
    }.getOrDefault("")
}
