package app.klar.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Void = Color(0xFF0A0503)
private val Panel = Color(0xCC140A05)
private val Orange = Color(0xFFFF7518)
private val Red = Color(0xFFB31B1B)
private val Gold = Color(0xFFFFDB58)
private val Ink = Color(0xFFF9F5F0)
private val Muted = Color(0xFFA09590)
private val Mono = FontFamily(Font(app.klar.ai.R.font.space_grotesk))
private val Body = FontFamily(Font(app.klar.ai.R.font.inter))

class KlarActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KlarTheme { KlarApp() } }
    }
}

@Composable private fun KlarTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(primary = Orange, secondary = Gold, background = Void, surface = Panel, onBackground = Ink, onSurface = Ink), typography = Typography(bodyLarge = LocalTextStyle.current.copy(fontFamily = Body))) { content() }
}

@Composable private fun KlarApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val store = remember { LocalStore(context) }
    var settings by remember { mutableStateOf(store.settings()) }
    var screen by remember { mutableIntStateOf(0) }
    if (!settings.onboarded) {
        Welcome(onComplete = { name, provider, model, key -> store.completeOnboarding(name, provider, model, key); settings = store.settings() })
        return
    }
    Scaffold(containerColor = Void, bottomBar = { FloatingNav(screen) { screen = it } }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (screen) {
                0 -> Home(settings, store)
                1 -> Chat(settings, store)
                2 -> Memory(settings, store)
                3 -> Settings(settings, store) { settings = store.settings() }
            }
        }
    }
}

@Composable private fun Welcome(onComplete: (String, Provider, String, String) -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf(Provider.GEMINI) }
    var model by remember { mutableStateOf(Provider.GEMINI.defaultModel) }
    var key by remember { mutableStateOf("") }
    val scroll = rememberScrollState()
    Column(Modifier.fillMaxSize().background(Void).verticalScroll(scroll).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = if (step == 0) Arrangement.Center else Arrangement.Top) {
        Text("KLAR", color = Orange, fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 42.sp, letterSpacing = 4.sp)
        Text(if (step == 0) "A PRIVATE AI COMPANION" else "MAKE IT YOURS", color = Gold, fontFamily = Mono, fontSize = 11.sp, letterSpacing = 2.sp, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(28.dp))
        if (step == 0) {
            Text("Your conversations become a mirror that learns your rhythm.", color = Ink, fontFamily = Body, fontSize = 18.sp, lineHeight = 27.sp, textAlign = TextAlign.Center)
            Text("KLAR keeps your key, history, and personal context on this device. You choose the AI provider.", color = Muted, fontFamily = Body, fontSize = 13.sp, lineHeight = 20.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 14.dp))
            Spacer(Modifier.height(30.dp)); ActionButton("BEGIN SETUP") { step = 1 }
        } else {
            Field(name, { name = it }, "Your name", "What should KLAR call you?")
            Spacer(Modifier.height(18.dp)); Text("CHOOSE YOUR PROVIDER", color = Gold, fontFamily = Mono, fontSize = 10.sp, letterSpacing = 1.5.sp, modifier = Modifier.align(Alignment.Start))
            ProviderPicker(provider) { provider = it; model = it.defaultModel }
            Field(model, { model = it }, "Model", provider.defaultModel)
            Field(key, { key = it }, "API key", provider.hint, secret = true)
            Text("Your key is encrypted with Android Keystore and stored only on this device. KLAR sends it directly to the provider you selected. It is never sent to our servers.", color = Muted, fontFamily = Body, fontSize = 11.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 10.dp))
            Spacer(Modifier.height(22.dp)); ActionButton("OPEN MY KLAR", enabled = name.isNotBlank() && key.isNotBlank()) { onComplete(name, provider, model, key) }
        }
        Text("NO ACCOUNT · LOCAL MEMORY · YOUR PROVIDER", color = Muted, fontFamily = Mono, fontSize = 9.sp, letterSpacing = 1.1.sp, modifier = Modifier.padding(top = 28.dp))
    }
}

@Composable private fun Home(settings: KlarSettings, store: LocalStore) {
    val messages = store.messages(); val memory = store.memory()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 22.dp)) {
        Text("HOME", color = Muted, fontFamily = Mono, fontSize = 10.sp, letterSpacing = 2.sp)
        Text(greeting(settings.name), color = Ink, fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 29.sp, modifier = Modifier.padding(top = 6.dp))
        Text("Your private space is ready.", color = Muted, fontFamily = Body, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard("LEVEL", if (messages.isEmpty()) "FRESH" else "AWAKE", Orange, Modifier.weight(1f))
            StatCard("CHATS", messages.count { it.role == "user" }.toString(), Gold, Modifier.weight(1f))
            StatCard("MEMORY", memory.size.toString(), Red, Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp)); GlassCard {
            Text("YOUR CURRENT THREAD", color = Orange, fontFamily = Mono, fontSize = 10.sp, letterSpacing = 1.4.sp)
            Text(if (messages.isEmpty()) "Start a conversation and KLAR will begin learning your rhythm." else messages.last().text.take(150), color = Ink, fontFamily = Body, fontSize = 16.sp, lineHeight = 23.sp, modifier = Modifier.padding(top = 10.dp))
            Text("${settings.provider.title} · ${settings.model}", color = Muted, fontFamily = Mono, fontSize = 9.sp, modifier = Modifier.padding(top = 14.dp))
        }
        Spacer(Modifier.height(16.dp)); GlassCard {
            Text("ALIVE SIGNAL", color = Gold, fontFamily = Mono, fontSize = 10.sp, letterSpacing = 1.4.sp)
            Text("KLAR notices patterns locally: the words you return to, the tone you use, and the context you keep bringing back.", color = Muted, fontFamily = Body, fontSize = 13.sp, lineHeight = 20.sp, modifier = Modifier.padding(top = 10.dp))
            Text("${memory.size} personal signals stored on this device", color = Gold, fontFamily = Mono, fontSize = 10.sp, modifier = Modifier.padding(top = 14.dp))
        }
    }
}

@Composable private fun Chat(settings: KlarSettings, store: LocalStore) {
    val scope = rememberCoroutineScope(); var input by remember { mutableStateOf("") }; var messages by remember { mutableStateOf(store.messages()) }; var busy by remember { mutableStateOf(false) }; var error by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp)) { Text("KLAR", color = Orange, fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 20.sp, letterSpacing = 2.sp); Text("YOUR ALTER EGO, IN YOUR LANGUAGE", color = Muted, fontFamily = Mono, fontSize = 9.sp, letterSpacing = 1.3.sp, modifier = Modifier.padding(top = 3.dp)) }
        HorizontalDivider(color = Orange.copy(alpha = .12f))
        LazyColumn(Modifier.weight(1f).padding(horizontal = 14.dp), contentPadding = PaddingValues(vertical = 16.dp)) {
            if (messages.isEmpty()) item { EmptyChat(settings.name) }
            items(messages) { MessageBubble(it) }
            if (busy) item { Text("KLAR is thinking…", color = Gold, fontFamily = Mono, fontSize = 11.sp, modifier = Modifier.padding(14.dp)) }
        }
        error?.let { Text(it, color = Color(0xFFFF8F7A), fontFamily = Body, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)) }
        Row(Modifier.padding(12.dp).clip(RoundedCornerShape(25.dp)).background(Panel).border(1.dp, Orange.copy(alpha = .32f), RoundedCornerShape(25.dp)).padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(value = input, onValueChange = { input = it }, placeholder = { Text("Tell KLAR what is on your mind…", color = Muted, fontSize = 13.sp) }, modifier = Modifier.weight(1f), colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent), singleLine = false)
            TextButton(enabled = input.isNotBlank() && !busy, onClick = { val prompt = input.trim(); input = ""; busy = true; error = null; val user = StoredMessage("user", prompt); messages = messages + user; store.addMessages(user); store.addMemory("User wrote: ${prompt.take(220)}"); scope.launch { val result = withContext(Dispatchers.IO) { ProviderClient().ask(settings.provider, settings.model, store.apiKey(), prompt, store.memory().joinToString("\n")) }; result.onSuccess { answer -> val bot = StoredMessage("assistant", answer); store.addMessages(bot); messages = messages + bot }.onFailure { error = it.message ?: "Something went wrong." }; busy = false } }) { Text("SEND", color = Orange, fontFamily = Mono, fontSize = 10.sp) }
        }
    }
}

@Composable private fun Memory(settings: KlarSettings, store: LocalStore) {
    val memory = store.memory()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("MEMORY", color = Ink, fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 26.sp); Text("Local signals that help KLAR feel made for you.", color = Muted, fontFamily = Body, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp, bottom = 20.dp))
        if (memory.isEmpty()) GlassCard { Text("Nothing saved yet.", color = Ink, fontFamily = Body); Text("Your recurring words, context, and style cues will appear here after you chat.", color = Muted, fontFamily = Body, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp)) }
        else memory.asReversed().forEach { GlassCard(Modifier.padding(bottom = 9.dp)) { Text(it, color = Ink, fontFamily = Body, fontSize = 13.sp, lineHeight = 19.sp) } }
    }
}

@Composable private fun Settings(settings: KlarSettings, store: LocalStore, refresh: () -> Unit) {
    var provider by remember(settings.provider) { mutableStateOf(settings.provider) }; var model by remember(settings.model) { mutableStateOf(settings.model) }; var key by remember { mutableStateOf("") }; var showKey by remember { mutableStateOf(false) }; var tone by remember(settings.tone) { mutableStateOf(settings.tone) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("SETTINGS", color = Ink, fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 26.sp); Text("Quiet controls for a private companion.", color = Muted, fontFamily = Body, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp, bottom = 18.dp))
        GlassCard { Text("AI PROVIDER", color = Orange, fontFamily = Mono, fontSize = 10.sp, letterSpacing = 1.4.sp); ProviderPicker(provider) { provider = it; model = it.defaultModel }; Field(model, { model = it }, "Model", provider.defaultModel); Field(key, { key = it }, "Replace API key", provider.hint, secret = !showKey); Row(verticalAlignment = Alignment.CenterVertically) { Text("Show key while editing", color = Muted, fontFamily = Body, fontSize = 11.sp, modifier = Modifier.weight(1f)); Switch(showKey, { showKey = it }) }; ActionButton("SAVE PROVIDER", enabled = key.isNotBlank()) { store.updateProvider(provider, model, key); key = ""; refresh() } }
        Spacer(Modifier.height(12.dp)); GlassCard { Text("PERSONAL STYLE", color = Gold, fontFamily = Mono, fontSize = 10.sp, letterSpacing = 1.4.sp); Text("KLAR’s response posture", color = Muted, fontFamily = Body, fontSize = 11.sp, modifier = Modifier.padding(top = 9.dp)); Field(tone, { tone = it }, "Tone", "Warm, concise, reflective"); ActionButton("SAVE STYLE") { store.updateTone(tone); refresh() } }
        Spacer(Modifier.height(12.dp)); GlassCard { Text("PRIVACY", color = Red, fontFamily = Mono, fontSize = 10.sp, letterSpacing = 1.4.sp); Text("Your API key is encrypted with Android Keystore. Conversations and memory stay in app-private storage. KLAR has no account system and does not send data to a KLAR server.", color = Muted, fontFamily = Body, fontSize = 12.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 10.dp)); Text("Stored locally · ${store.messages().size} messages · ${store.memory().size} signals", color = Gold, fontFamily = Mono, fontSize = 10.sp, modifier = Modifier.padding(top = 12.dp)) }
        Spacer(Modifier.height(12.dp)); GlassCard { Text("NUDGE", color = Orange, fontFamily = Mono, fontSize = 10.sp, letterSpacing = 1.4.sp); Text("Allow KLAR to send a short local notification shaped by your recent context and tone.", color = Muted, fontFamily = Body, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 9.dp)); Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) { Text("Personalized reminders", color = Ink, fontFamily = Body, fontSize = 12.sp, modifier = Modifier.weight(1f)); Switch(settings.notifications, { store.updateNotifications(it); refresh() }) } }
    }
}

@Composable private fun ProviderPicker(selected: Provider, onSelect: (Provider) -> Unit) { var expanded by remember { mutableStateOf(false) }; Box { OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth().padding(top = 9.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink), border = androidx.compose.foundation.BorderStroke(1.dp, Orange.copy(alpha = .35f))) { Text("${selected.title} · ${selected.hint}", fontFamily = Body, fontSize = 12.sp) }; DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) { Provider.values().forEach { p -> DropdownMenuItem(text = { Text(p.title) }, onClick = { onSelect(p); expanded = false }) } } } }

@Composable private fun Field(value: String, onChange: (String) -> Unit, label: String, placeholder: String, secret: Boolean = false) { OutlinedTextField(value, onChange, label = { Text(label) }, placeholder = { Text(placeholder) }, singleLine = true, visualTransformation = if (secret) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None, keyboardOptions = if (secret) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default, modifier = Modifier.fillMaxWidth().padding(top = 9.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Orange, unfocusedBorderColor = Orange.copy(alpha = .25f), focusedLabelColor = Orange, cursorColor = Orange)) }

@Composable private fun ActionButton(label: String, enabled: Boolean = true, onClick: () -> Unit) { Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(25.dp), colors = ButtonDefaults.buttonColors(containerColor = Orange, contentColor = Void, disabledContainerColor = Orange.copy(alpha = .25f))) { Text(label, fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.3.sp) } }
@Composable private fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) { Column(modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Panel).border(1.dp, Orange.copy(alpha = .12f), RoundedCornerShape(22.dp)).padding(17.dp), content = content) }
@Composable private fun StatCard(label: String, value: String, color: Color, modifier: Modifier) { Column(modifier.clip(RoundedCornerShape(17.dp)).background(Panel).border(1.dp, color.copy(alpha = .24f), RoundedCornerShape(17.dp)).padding(13.dp)) { Text(label, color = Muted, fontFamily = Mono, fontSize = 8.sp, letterSpacing = 1.sp); Text(value, color = color, fontFamily = Mono, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(top = 10.dp)) } }
@Composable private fun MessageBubble(message: StoredMessage) { Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = if (message.role == "user") Arrangement.End else Arrangement.Start) { Text(message.text, color = Ink, fontFamily = Body, fontSize = 14.sp, lineHeight = 21.sp, modifier = Modifier.widthIn(max = 310.dp).clip(RoundedCornerShape(18.dp)).background(if (message.role == "user") Orange.copy(alpha = .16f) else Color.White.copy(alpha = .04f)).padding(13.dp)) } }
@Composable private fun EmptyChat(name: String) { Column(Modifier.fillMaxWidth().padding(top = 80.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text("HELLO, ${name.uppercase()}", color = Gold, fontFamily = Mono, fontSize = 10.sp, letterSpacing = 1.4.sp); Text("What should we notice today?", color = Ink, fontFamily = Body, fontSize = 21.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp)); Text("KLAR will remember the useful parts locally and adapt to your way of speaking.", color = Muted, fontFamily = Body, fontSize = 12.sp, lineHeight = 18.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp)) } }
@Composable private fun FloatingNav(selected: Int, onSelect: (Int) -> Unit) { Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp).height(64.dp).clip(RoundedCornerShape(32.dp)).background(Color(0xF21E120D)).border(1.dp, Orange.copy(alpha = .18f), RoundedCornerShape(32.dp)).padding(6.dp), horizontalArrangement = Arrangement.SpaceEvenly) { listOf("HOME", "CHAT", "MEMORY", "SETTINGS").forEachIndexed { i, label -> Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(25.dp)).background(if (i == selected) Orange.copy(alpha = .18f) else Color.Transparent).clickable { onSelect(i) }, contentAlignment = Alignment.Center) { Text(label, color = if (i == selected) Orange else Muted, fontFamily = Mono, fontSize = 9.sp, letterSpacing = .6.sp) } } } }
private fun greeting(name: String): String { val h = java.time.LocalTime.now().hour; val prefix = when { h < 5 -> "Rest well"; h < 12 -> "Good morning"; h < 17 -> "Good afternoon"; else -> "Good evening" }; return "$prefix, ${name.ifBlank { "friend" }}" }
