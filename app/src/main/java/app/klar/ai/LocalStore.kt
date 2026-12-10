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

data class StoredMessage(val role: String, val text: String, val time: Long = System.currentTimeMillis())
data class ChatSession(val id: String, val title: String, val messages: List<StoredMessage>, val updated: Long)

data class KlarSettings(
    val onboarded: Boolean = false,
    val name: String = "",
    val provider: Provider = Provider.GEMINI,
    val model: String = "gemini-2.0-flash",
    val notifications: Boolean = true,
    val tone: String = "Friendly, patient, encouraging",
    val level: String = "A1",
    val wordsLearned: Int = 0,
    val memoryCount: Int = 0
)

enum class Provider(val title: String, val defaultModel: String, val hint: String) {
    GEMINI("Gemini", "gemini-2.0-flash", "Google AI Studio key"),
    GROQ("Groq", "llama-3.3-70b-versatile", "Groq API key"),
    OPENAI("OpenAI", "gpt-4o-mini", "OpenAI API key"),
    GROK("Grok", "grok-3-mini", "xAI API key"),
    NVIDIA("NVIDIA", "meta/llama-3.1-70b-instruct", "NVIDIA API key"),
    CUSTOM("Custom", "your-model", "OpenAI-compatible endpoint")
}

class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private val key: SecretKey by lazy { getOrCreateKey() }

    fun settings(): KlarSettings = KlarSettings(
        onboarded = prefs.getBoolean("onboarded", false), name = prefs.getString("name", "") ?: "",
        provider = runCatching { Provider.valueOf(prefs.getString("provider", Provider.GEMINI.name)!!) }.getOrDefault(Provider.GEMINI),
        model = prefs.getString("model", Provider.GEMINI.defaultModel) ?: Provider.GEMINI.defaultModel,
        notifications = prefs.getBoolean("notifications", true), tone = prefs.getString("tone", "Friendly, patient, encouraging") ?: "Friendly, patient, encouraging",
        level = prefs.getString("level", "A1") ?: "A1", wordsLearned = prefs.getInt("words_learned", 0), memoryCount = memory().size
    )

    fun completeOnboarding(name: String, provider: Provider, model: String, secret: String) {
        prefs.edit().putBoolean("onboarded", true).putString("name", name.trim().ifBlank { "Freund" }).putString("provider", provider.name).putString("model", model).apply()
        saveSecret(secret); if (sessions().isEmpty()) createNewSession("Erste Unterhaltung")
    }
    fun updateProvider(provider: Provider, model: String, secret: String?) { prefs.edit().putString("provider", provider.name).putString("model", model).apply(); if (!secret.isNullOrBlank()) saveSecret(secret) }
    fun updateNotifications(enabled: Boolean) { prefs.edit().putBoolean("notifications", enabled).apply() }
    fun updateTone(tone: String) { prefs.edit().putString("tone", tone).apply() }
    fun apiKey(): String = decrypt(prefs.getString("api_key", "") ?: "")

    fun sessions(): List<ChatSession> = runCatching {
        val root = JSONArray(prefs.getString("sessions", "[]")); (0 until root.length()).map { parseSession(root.getJSONObject(it)) }.sortedByDescending { it.updated }
    }.getOrDefault(emptyList())
    fun currentId(): String = prefs.getString("current_session", sessions().firstOrNull()?.id ?: "") ?: ""
    fun currentSession(): ChatSession = sessions().firstOrNull { it.id == currentId() } ?: sessions().firstOrNull() ?: ChatSession("empty", "Neue Unterhaltung", emptyList(), 0)
    fun messages(): List<StoredMessage> = currentSession().messages
    fun selectSession(id: String) { if (sessions().any { it.id == id }) prefs.edit().putString("current_session", id).apply() }
    fun createNewSession(title: String = "Neue Unterhaltung"): ChatSession {
        val session = ChatSession(System.currentTimeMillis().toString(), title, emptyList(), System.currentTimeMillis()); writeSessions((sessions() + session).takeLast(30)); selectSession(session.id); return session
    }
    fun addMessages(vararg new: StoredMessage) {
        val current = currentSession(); val updated = current.copy(messages = (current.messages + new).takeLast(120), title = if (current.messages.isEmpty() && new.isNotEmpty()) new.first().text.take(34) else current.title, updated = System.currentTimeMillis())
        writeSessions(sessions().filterNot { it.id == current.id } + updated); selectSession(updated.id)
    }
    fun memory(): List<String> = prefs.getStringSet("memory", emptySet())?.toList()?.sorted() ?: emptyList()
    fun addMemory(text: String) { val items = memory().toMutableSet(); items.add(text.trim().take(280)); prefs.edit().putStringSet("memory", items.toList().takeLast(100).toSet()).putInt("words_learned", items.size).apply() }
    fun clearAll() { prefs.edit().clear().apply() }

    private fun parseSession(o: JSONObject): ChatSession { val a = o.optJSONArray("messages") ?: JSONArray(); val messages = (0 until a.length()).map { val m = a.getJSONObject(it); StoredMessage(m.getString("role"), m.getString("text"), m.optLong("time")) }; return ChatSession(o.getString("id"), o.optString("title", "Neue Unterhaltung"), messages, o.optLong("updated")) }
    private fun writeSessions(list: List<ChatSession>) { val a = JSONArray(); list.forEach { s -> val m = JSONArray(); s.messages.forEach { m.put(JSONObject().put("role", it.role).put("text", it.text).put("time", it.time)) }; a.put(JSONObject().put("id", s.id).put("title", s.title).put("updated", s.updated).put("messages", m)) }; prefs.edit().putString("sessions", a.toString()).apply() }
    private fun saveSecret(value: String) { prefs.edit().putString("api_key", encrypt(value)).apply() }
    private fun getOrCreateKey(): SecretKey { val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }; (ks.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }; val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore"); generator.init(KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build()); return generator.generateKey() }
    private fun encrypt(value: String): String { if (value.isBlank()) return ""; val cipher = Cipher.getInstance("AES/GCM/NoPadding"); cipher.init(Cipher.ENCRYPT_MODE, key); return Base64.encodeToString(cipher.iv + cipher.doFinal(value.toByteArray(StandardCharsets.UTF_8)), Base64.NO_WRAP) }
    private fun decrypt(value: String): String = runCatching { if (value.isBlank()) return ""; val bytes = Base64.decode(value, Base64.NO_WRAP); val cipher = Cipher.getInstance("AES/GCM/NoPadding"); cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, bytes.copyOfRange(0, 12))); String(cipher.doFinal(bytes.copyOfRange(12, bytes.size)), StandardCharsets.UTF_8) }.getOrDefault("")
}
