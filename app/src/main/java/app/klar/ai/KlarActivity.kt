package app.klar.ai

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.ColumnScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.core.content.ContextCompat
import java.util.Locale

private val Amoled = Color(0xFF100F11)
private val Surface0 = Color(0xFF171517)
private val Surface1 = Color(0xFF201D1F)
private val Surface2 = Color(0xFF292426)
private val Amber = Color(0xFFD79A55)
private val Soul = Color(0xFF4D2935)
private val Honey = Color(0xFFD5BC81)
private val Leaf = Color(0xFF9A9B7A)
private val Grass = Color(0xFF9BAE83)
private val Ink = Color(0xFFF3EEE8)
private val Soft = Color(0xFFC3B9B1)
private val Danger = Color(0xFFE3A08E)
private val Display = FontFamily(Font(app.klar.ai.R.font.space_grotesk))
private val Body = FontFamily(Font(app.klar.ai.R.font.inter))

class KlarActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KlarTheme { KlarApp() } }
    }
}

@Composable
private fun KlarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(background = Amoled, surface = Surface0, surfaceContainer = Surface1, surfaceContainerHigh = Surface2, primary = Amber, onPrimary = Amoled, secondary = Honey, tertiary = Grass, onBackground = Ink, onSurface = Ink, onSurfaceVariant = Soft, error = Danger),
        typography = Typography(bodyLarge = androidx.compose.ui.text.TextStyle(fontFamily = Body))
    ) { content() }
}

@Composable
private fun KlarApp() {
    val context = LocalContext.current
    val store = remember { LocalStore(context) }
    var settings by remember { mutableStateOf(store.settings()) }
    var tab by remember { mutableIntStateOf(0) }
    var chatSeed by remember { mutableStateOf<String?>(null) }
    var showTour by remember { mutableStateOf(false) }

    if (!settings.onboarded) {
        Onboarding { name, provider, model, key ->
            store.completeOnboarding(name, provider, model, key)
            settings = store.settings()
        }
        return
    }

    LaunchedEffect(settings.notifications, settings.nudgeHour, settings.nudgeMinute) {
        if (settings.notifications) NotificationNudges.schedule(context, settings.nudgeHour, settings.nudgeMinute)
        else NotificationNudges.cancel(context)
    }

    if (showTour) {
        Tour { showTour = false }
        return
    }

    Scaffold(containerColor = Amoled, bottomBar = {
        if (tab != 3) FloatingNav(tab, settings.larpMode) { tab = it }
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                0 -> Home(settings, store, { tab = 3 }) { prompt -> chatSeed = prompt; tab = 1 }
                1 -> Chat(settings, store, chatSeed, { chatSeed = null }, { tab = 3 })
                2 -> Learn(settings.larpMode, { tab = 3 }) { prompt -> chatSeed = prompt; tab = 1 }
                else -> Settings(settings, store, { settings = store.settings() }, { showTour = true }, { tab = 0 })
            }
        }
    }
}

@Composable
private fun Onboarding(onComplete: (String, Provider, String, String) -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf(Provider.GEMINI) }
    var model by remember { mutableStateOf(provider.defaultModel) }
    var key by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Amoled).verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(18.dp))
        LogoCard(Modifier.fillMaxWidth().height(150.dp))
        Text("KLAR", color = Amber, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 34.sp, letterSpacing = 4.sp, modifier = Modifier.padding(top = 16.dp))
        Text("A GERMAN FRIEND THAT TEACHES", color = Honey, fontFamily = Display, fontSize = 10.sp, letterSpacing = 1.4.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(22.dp))
        when (page) {
            0 -> {
                OnboardTitle("Learn German in real life")
                Text("KLAR turns your conversations, stories, mistakes, and interests into a personal German path. You can chat freely or practise with a clear next step.", color = Soft, fontFamily = Body, fontSize = 14.sp, lineHeight = 21.sp, textAlign = TextAlign.Center)
                FeatureLine("Stories", "Build language around a scene you can remember.", Amber)
                FeatureLine("Conversation", "Speak naturally and get gentle corrections.", Grass)
                FeatureLine("Progress", "Grow from A1 to C1 without unexplained scores.", Honey)
                PrimaryButton("SHOW ME AROUND") { page = 1 }
            }
            1 -> {
                OnboardTitle("A private learning space")
                Text("Your API key, chats, and learning memory stay in this app. KLAR has no KLAR account or backend. Requests go directly from your phone to the provider you choose.", color = Soft, fontFamily = Body, fontSize = 14.sp, lineHeight = 21.sp, textAlign = TextAlign.Center)
                FeatureLine("Home", "See your level and the next useful step.", Honey)
                FeatureLine("Chat", "New chat and history are always one tap away.", Amber)
                FeatureLine("Learn", "Open a story, conversation, explanation, or practice prompt.", Grass)
                PrimaryButton("CHOOSE MY PROVIDER") { page = 2 }
            }
            else -> {
                OnboardTitle("Set up your first lesson")
                Field(name, { name = it }, "Your name", "What should KLAR call you?")
                ProviderPicker(provider) { provider = it; model = it.defaultModel }
                Field(model, { model = it }, "Model", provider.defaultModel)
                Field(key, { key = it }, "API key", provider.hint, true)
                Text("The key is encrypted with Android Keystore and never sent to KLAR.", color = Soft, fontFamily = Body, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 10.dp))
                PrimaryButton("START LEARNING", name.isNotBlank() && key.isNotBlank()) { onComplete(name, provider, model, key) }
                TextButton(onClick = { page = 1 }) { Text("Back", color = Soft, fontFamily = Body) }
            }
        }
        Text("${page + 1} / 3", color = Leaf, fontFamily = Display, fontSize = 10.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(top = 18.dp, bottom = 12.dp))
    }
}

@Composable
private fun Tour(onDone: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val titles = listOf("Home is your starting point", "Chat stays simple", "Learn is interactive", "You are in control")
    val bodies = listOf("Your level, words, chats, and next practice live here. Tap a path card to open it in Chat.", "Use New chat for a clean conversation. Use History to return to anything you have already practised.", "Every Learn card opens a real KLAR prompt. Stories, conversation, explanations, memory, and practice all lead into Chat.", "Settings lets you change providers, replay this tour, and export or import your local chats.")
    Column(Modifier.fillMaxSize().background(Amoled).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        LogoCard(Modifier.fillMaxWidth().height(132.dp))
        Text("${page + 1} / ${titles.size}", color = Amber, fontFamily = Display, fontSize = 11.sp, letterSpacing = 1.5.sp, modifier = Modifier.padding(top = 24.dp))
        Text(titles[page], color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 25.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp))
        Text(bodies[page], color = Soft, fontFamily = Body, fontSize = 14.sp, lineHeight = 21.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp))
        Spacer(Modifier.height(26.dp))
        PrimaryButton(if (page == titles.lastIndex) "START USING KLAR" else "NEXT") { if (page == titles.lastIndex) onDone() else page += 1 }
        if (page > 0) TextButton(onClick = { page -= 1 }) { Text("Back", color = Soft) }
    }
}

@Composable
private fun Home(settings: KlarSettings, store: LocalStore, openSettings: () -> Unit, openPrompt: (String) -> Unit) {
    val sessions = store.sessions(); val messages = store.messages(); val memory = store.memory()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 18.dp)) {
        BrandHeader(openSettings)
        Text(if (settings.larpMode) "Welcome to Base, ${settings.name.ifBlank { "traveler" }}" else greeting(settings.name), color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 27.sp, modifier = Modifier.padding(top = 22.dp))
        Text("A small, useful German step for today.", color = Soft, fontFamily = Body, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(16.dp))
        Surface(color = Soul, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text(if (settings.larpMode) "YOUR CURRENT QUEST" else "YOUR GERMAN", color = Ink, fontFamily = Display, fontSize = 10.sp, letterSpacing = 1.4.sp)
                Text("${settings.level} · Beginner", color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 23.sp, modifier = Modifier.padding(top = 7.dp))
                Text(if (settings.larpMode) "Gathering words for the road ahead" else "Building words you can actually use", color = Soft, fontFamily = Body, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                Text(if (settings.larpMode) "RETURN TO THE TAVERN →" else "CONTINUE →", color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.1.sp, modifier = Modifier.padding(top = 16.dp).clickable { openPrompt("Give me a short A1 German story about my day. Ask me one easy question at the end.") })
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard("NOTES", memory.size.toString(), Grass, Modifier.weight(1f))
            StatCard("CHATS", sessions.size.toString(), Honey, Modifier.weight(1f))
            StatCard("MESSAGES", messages.size.toString(), Amber, Modifier.weight(1f))
        }
        SectionLabel(if (settings.larpMode) "YOUR NEXT QUEST" else "NEXT FOR YOU")
        ActionCard(if (settings.larpMode) "A tale from the café" else "A little story", "Im Café · asking for what you need", if (settings.larpMode) "BEGIN QUEST" else "OPEN STORY", Amber) { openPrompt("Start a short A1 story in a café. Use simple German, English support, and ask me to choose what happens next.") }
        ActionCard(if (settings.larpMode) "A word with a fellow traveller" else "Talk like a real person", "Easy German conversation with gentle corrections", if (settings.larpMode) "ENTER TAVERN" else "OPEN CHAT", Grass) { openPrompt("Start a relaxed German conversation with me about my day. Keep it A1 and correct only the most useful mistake.") }
        Text("${messages.size} messages in this chat · ${settings.provider.title} connected", color = Leaf, fontFamily = Display, fontSize = 9.sp, modifier = Modifier.padding(top = 14.dp, bottom = 12.dp))
    }
}

@Composable
private fun Chat(settings: KlarSettings, store: LocalStore, seed: String?, onSeedConsumed: () -> Unit, onOpenSettings: () -> Unit) {
    val context = LocalContext.current; val scope = rememberCoroutineScope()
    var session by remember { mutableStateOf(store.currentSession()) }; var input by remember { mutableStateOf("") }; var busy by remember { mutableStateOf(false) }; var error by remember { mutableStateOf<String?>(null) }; var historyOpen by remember { mutableStateOf(false) }
    LaunchedEffect(seed) { if (!seed.isNullOrBlank()) input = seed; if (!seed.isNullOrBlank()) onSeedConsumed() }
    Column(Modifier.fillMaxSize().imePadding()) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            LogoMark(Modifier.size(36.dp)); Column(Modifier.weight(1f).padding(start = 8.dp)) { Text(session.title, color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1); Text(if (settings.larpMode) "A quiet table for German" else "German learning chat", color = Leaf, fontFamily = Display, fontSize = 9.sp, letterSpacing = .5.sp) }
            OutlinedButton(onClick = { session = store.createNewSession(); input = "" }, shape = RoundedCornerShape(17.dp), contentPadding = PaddingValues(horizontal = 9.dp, vertical = 0.dp)) { Text(if (settings.larpMode) "NEW SCENE" else "NEW CHAT", color = Amber, fontFamily = Display, fontSize = 8.sp, fontWeight = FontWeight.Bold) }
            SettingsButton(onOpenSettings)
        }
        Row(Modifier.padding(horizontal = 14.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallButton(if (settings.larpMode) "ARCHIVES" else "HISTORY", Soul) { historyOpen = !historyOpen }
            SmallButton(if (settings.larpMode) "SHARE SCENE" else "EXPORT CHAT", Surface2) { shareCurrentChat(context, session) }
        }
        if (historyOpen) Surface(color = Surface2, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(14.dp, 7.dp, 14.dp, 0.dp)) { Column(Modifier.padding(7.dp)) { store.sessions().take(8).forEach { item -> Text(item.title, color = if (item.id == session.id) Amber else Ink, fontFamily = Body, fontSize = 13.sp, modifier = Modifier.fillMaxWidth().clickable { store.selectSession(item.id); session = item; historyOpen = false }.padding(10.dp)) } } }
        HorizontalDivider(color = Leaf.copy(alpha = .18f), modifier = Modifier.padding(top = 9.dp))
        LazyColumn(Modifier.weight(1f).padding(horizontal = 13.dp), contentPadding = PaddingValues(vertical = 14.dp)) { if (session.messages.isEmpty()) item { EmptyChat(settings.name) }; items(session.messages) { MessageBubble(it) }; if (busy) item { Text("KLAR is thinking…", color = Honey, fontFamily = Display, fontSize = 11.sp, modifier = Modifier.padding(12.dp)) } }
        error?.let { Text(it, color = Danger, fontFamily = Body, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 3.dp)) }
        Row(Modifier.padding(10.dp).clip(RoundedCornerShape(23.dp)).background(Surface1).border(1.dp, Leaf.copy(alpha = .28f), RoundedCornerShape(23.dp)).padding(start = 11.dp, end = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(input, { input = it }, placeholder = { Text("Write in English or Deutsch…", color = Soft, fontSize = 13.sp) }, modifier = Modifier.weight(1f), colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent), singleLine = false)
            TextButton(enabled = input.isNotBlank() && !busy, onClick = { val prompt = input.trim(); input = ""; busy = true; error = null; store.addMessages(StoredMessage("user", prompt)); store.addMemory("Learner said: ${prompt.take(220)}"); session = store.currentSession(); scope.launch { val result = withContext(Dispatchers.IO) { ProviderClient().ask(settings.provider, settings.model, store.apiKey(), prompt, store.memory().joinToString("\n"), settings.tone, settings.larpMode) }; result.onSuccess { answer -> store.addMessages(StoredMessage("assistant", answer)); session = store.currentSession() }.onFailure { error = it.message ?: "KLAR could not answer right now." }; busy = false } }) { Text("SEND", color = Amber, fontFamily = Display, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun Learn(larpMode: Boolean, openSettings: () -> Unit, openPrompt: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(if (larpMode) "QUESTBOOK" else "LEARN", color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 27.sp); Text(if (larpMode) "Choose a path. Each quest opens a practice chat." else "Choose a way in. Each one opens a real practice chat.", color = Soft, fontFamily = Body, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp)) }
            SettingsButton(openSettings)
        }
        Spacer(Modifier.height(10.dp))
        ActionCard(if (larpMode) "Story quests" else "Stories", "Scenes you can remember and continue", if (larpMode) "BEGIN QUEST" else "START STORY", Amber) { openPrompt("Start a short A1 German story about ordering food. Use simple sentences and let me choose the next action.") }
        ActionCard(if (larpMode) "Tavern conversation" else "Conversation", "Everyday German with natural phrasing", if (larpMode) "START TALK" else "START TALK", Grass) { openPrompt("Have a relaxed A1 German conversation with me about my morning. Ask one question at a time and correct gently.") }
        ActionCard(if (larpMode) "Decode a phrase" else "Understand", "A clear explanation when a pattern feels strange", "EXPLAIN", Honey) { openPrompt("Teach me one useful German pattern in a Language Transfer-style explanation. Use English briefly, then give three simple examples.") }
        ActionCard("Remember", "Bring useful frequency words back at the right time", "RECALL", Amber) { openPrompt("Give me a five-word German recall practice from everyday A1 vocabulary. Ask me one word at a time and explain mistakes briefly.") }
        ActionCard("Practice", "Short contextual prompts from your life", "PRACTISE", Grass) { openPrompt("Give me a tiny Seedlang-style German practice scene based on everyday life. Let me answer and respond naturally.") }
        Text("KLAR adapts the next step to your level, interests, mistakes, and pace.", color = Leaf, fontFamily = Body, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 5.dp, bottom = 18.dp))
    }
}

@Composable
private fun Settings(settings: KlarSettings, store: LocalStore, refresh: () -> Unit, replayTour: () -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    var provider by remember(settings.provider) { mutableStateOf(settings.provider) }; var model by remember(settings.model) { mutableStateOf(settings.model) }; var key by remember { mutableStateOf("") }; var tone by remember(settings.tone) { mutableStateOf(settings.tone) }
    var nudgeTime by remember(settings.nudgeHour, settings.nudgeMinute) { mutableStateOf(String.format(Locale.ROOT, "%02d:%02d", settings.nudgeHour, settings.nudgeMinute)) }
    val parsedNudgeTime = remember(nudgeTime) {
        val parts = nudgeTime.trim().split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull()
        val minute = parts.getOrNull(1)?.toIntOrNull()
        if (parts.size == 2 && hour != null && minute != null && hour in 0..23 && minute in 0..59) hour to minute else null
    }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        store.updateNotifications(granted)
        if (granted) NotificationNudges.schedule(context, settings.nudgeHour, settings.nudgeMinute) else NotificationNudges.cancel(context)
        refresh()
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri -> if (uri != null) writeExport(context, uri, store.exportJson()) }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) { val result = readImport(context, uri, store); Toast.makeText(context, result, Toast.LENGTH_SHORT).show(); refresh() } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(if (settings.larpMode) "THE CAMP KIT" else "SETTINGS", color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 27.sp); Text("Keep KLAR private, personal, and easy to change.", color = Soft, fontFamily = Body, fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp)) }
            TextButton(onClick = onClose) { Text(if (settings.larpMode) "← BASE" else "← HOME", color = Honey, fontFamily = Display, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(12.dp))
        Panel(if (settings.larpMode) "VOICE & WORLD" else "APP VOICE", Honey) {
            Text(if (settings.larpMode) "Use playful role-playing names throughout the main navigation and practice prompts." else "Turn on a gentle role-playing vocabulary for the main app screens.", color = Soft, fontFamily = Body, fontSize = 12.sp, lineHeight = 18.sp)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (settings.larpMode) "LARP mode is on" else "LARP mode", color = Ink, fontFamily = Display, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Switch(checked = settings.larpMode, onCheckedChange = { store.updateLarpMode(it); refresh() })
            }
        }
        Panel("DAILY NUDGE", Amber) {
            Text("Choose one local reminder each day. Use 24-hour time.", color = Soft, fontFamily = Body, fontSize = 12.sp, lineHeight = 18.sp)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end = 8.dp)) { Text(if (settings.larpMode) "Daily quest reminder" else "Daily reminder", color = Ink, fontFamily = Display, fontSize = 12.sp); Text("You can change or turn this off any time.", color = Soft, fontFamily = Body, fontSize = 10.sp) }
                Switch(checked = settings.notifications, onCheckedChange = { enabled ->
                    if (!enabled) { store.updateNotifications(false); NotificationNudges.cancel(context); refresh() }
                    else if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else { store.updateNotifications(true); NotificationNudges.schedule(context, settings.nudgeHour, settings.nudgeMinute); refresh() }
                })
            }
            Field(nudgeTime, { nudgeTime = it.take(5) }, "Time (HH:MM)", "20:30")
            PrimaryButton("SAVE NUDGE TIME", parsedNudgeTime != null) { parsedNudgeTime?.let { (hour, minute) -> store.updateNudgeTime(hour, minute); if (settings.notifications) NotificationNudges.schedule(context, hour, minute); Toast.makeText(context, "Daily nudge time saved", Toast.LENGTH_SHORT).show(); refresh() } }
        }
        Panel("AI PROVIDER", Amber) { ProviderPicker(provider) { provider = it; model = it.defaultModel }; Field(model, { model = it }, "Model", provider.defaultModel); Field(key, { key = it }, "Replace API key", provider.hint, true); PrimaryButton("SAVE PROVIDER", key.isNotBlank()) { store.updateProvider(provider, model, key); key = ""; refresh() } }
        Panel("TEACHING STYLE", Grass) { Field(tone, { tone = it }, "Style", "Friendly, patient, concise"); PrimaryButton("SAVE STYLE") { store.updateTone(tone); refresh() } }
        Panel("YOUR DATA", Honey) {
            Text("Chats and memory stay on this device. Export a JSON backup or import one from another KLAR install.", color = Soft, fontFamily = Body, fontSize = 12.sp, lineHeight = 18.sp)
            OutlineAction("EXPORT ALL CHATS") { exportLauncher.launch("klar-chats.json") }
            OutlineAction("IMPORT CHATS") { importLauncher.launch(arrayOf("application/json", "text/plain")) }
        }
        Panel("HELP", Soul) { Text("See the app tour again to learn where New chat, History, Learn, and data tools live.", color = Soft, fontFamily = Body, fontSize = 12.sp, lineHeight = 18.sp); OutlineAction("REPLAY APP TOUR", Ink, replayTour) }
    }
}

@Composable private fun BrandHeader(onSettings: () -> Unit) { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { LogoMark(Modifier.size(42.dp)); Column(Modifier.weight(1f).padding(start = 10.dp)) { Text("KLAR", color = Amber, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 18.sp, letterSpacing = 1.8.sp); Text("German, made personal", color = Leaf, fontFamily = Body, fontSize = 10.sp) }; SettingsButton(onSettings) } }
@Composable private fun SettingsButton(onClick: () -> Unit) { OutlinedButton(onClick = onClick, modifier = Modifier.size(42.dp).semantics { contentDescription = "Open settings" }, shape = CircleShape, contentPadding = PaddingValues(0.dp)) { Text("⚙︎", color = Honey, fontFamily = Body, fontSize = 18.sp) } }
@Composable private fun LogoCard(modifier: Modifier) { Surface(color = Color.White, shape = RoundedCornerShape(22.dp), modifier = modifier) { Image(painterResource(app.klar.ai.R.drawable.klar_logo), "KLAR organic logo", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(22.dp))) } }
@Composable private fun LogoMark(modifier: Modifier) { Image(painterResource(app.klar.ai.R.drawable.klar_logo), "KLAR logo", contentScale = ContentScale.Crop, modifier = modifier.clip(CircleShape).background(Color.White)) }
@Composable private fun OnboardTitle(text: String) { Text(text, color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 24.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 10.dp)) }
@Composable private fun FeatureLine(title: String, body: String, color: Color) { Row(Modifier.fillMaxWidth().padding(top = 13.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(9.dp).clip(CircleShape).background(color)); Column(Modifier.padding(start = 11.dp)) { Text(title, color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text(body, color = Soft, fontFamily = Body, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp)) } } }
@Composable private fun SectionLabel(text: String) { Text(text, color = Leaf, fontFamily = Display, fontSize = 10.sp, letterSpacing = 1.5.sp, modifier = Modifier.padding(top = 18.dp, bottom = 2.dp)) }
@Composable private fun StatCard(label: String, value: String, color: Color, modifier: Modifier) { Column(modifier.clip(RoundedCornerShape(17.dp)).background(Surface1).padding(12.dp)) { Text(label, color = Leaf, fontFamily = Display, fontSize = 8.sp, letterSpacing = 1.sp); Text(value, color = color, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(top = 7.dp)) } }
@Composable private fun ActionCard(title: String, body: String, action: String, color: Color, onClick: () -> Unit) { Column(Modifier.fillMaxWidth().padding(top = 9.dp).clip(RoundedCornerShape(20.dp)).background(Surface1).clickable(onClick = onClick).padding(15.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title, color = color, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 16.sp); Text(body, color = Soft, fontFamily = Body, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 4.dp)) }; Text(action, color = color, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = .5.sp) } } }
@Composable private fun Panel(label: String, color: Color, content: @Composable ColumnScope.() -> Unit) { Column(Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(RoundedCornerShape(20.dp)).background(Surface1).padding(15.dp)) { Text(label, color = color, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.3.sp); content() } }
@Composable private fun OutlineAction(label: String, color: Color = Amber, onClick: () -> Unit) { OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(vertical = 10.dp)) { Text(label, color = color, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = .7.sp) } }
@Composable private fun SmallButton(label: String, color: Color, onClick: () -> Unit) { TextButton(onClick = onClick, modifier = Modifier.height(32.dp), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)) { Text(label, color = if (color == Surface2) Soft else Amber, fontFamily = Display, fontSize = 9.sp, fontWeight = FontWeight.Bold) } }
@Composable private fun MessageBubble(message: StoredMessage) { Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = if (message.role == "user") Arrangement.End else Arrangement.Start) { Text(message.text, color = Ink, fontFamily = Body, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.widthIn(max = 315.dp).clip(RoundedCornerShape(18.dp)).background(if (message.role == "user") Soul else Surface1).padding(13.dp)) } }
@Composable private fun EmptyChat(name: String) { Column(Modifier.fillMaxWidth().padding(top = 52.dp), horizontalAlignment = Alignment.CenterHorizontally) { LogoMark(Modifier.size(68.dp)); Text("Hello, ${name.ifBlank { "friend" }}", color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 22.sp, modifier = Modifier.padding(top = 13.dp)); Text("Start in English or German. I will help you make it useful.", color = Soft, fontFamily = Body, fontSize = 13.sp, lineHeight = 19.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(12.dp)) } }
@Composable private fun ProviderPicker(selected: Provider, onSelect: (Provider) -> Unit) { var expanded by remember { mutableStateOf(false) }; Box { OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth().padding(top = 9.dp), shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp)) { Text("${selected.title} · ${selected.hint}", color = Ink, fontFamily = Body, fontSize = 12.sp) }; DropdownMenu(expanded, { expanded = false }) { Provider.values().forEach { provider -> DropdownMenuItem(text = { Text(provider.title) }, onClick = { onSelect(provider); expanded = false }) } } } }
@Composable private fun Field(value: String, onChange: (String) -> Unit, label: String, placeholder: String, secret: Boolean = false) { OutlinedTextField(value, onChange, label = { Text(label) }, placeholder = { Text(placeholder) }, singleLine = true, visualTransformation = if (secret) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None, keyboardOptions = if (secret) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default, modifier = Modifier.fillMaxWidth().padding(top = 9.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Amber, unfocusedBorderColor = Leaf.copy(alpha = .35f), focusedLabelColor = Amber, cursorColor = Amber)) }
@Composable private fun PrimaryButton(label: String, enabled: Boolean = true, onClick: () -> Unit) { Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().height(48.dp).padding(top = 7.dp), shape = RoundedCornerShape(22.dp), colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Amoled, disabledContainerColor = Amber.copy(alpha = .28f))) { Text(label, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.1.sp) } }
@Composable private fun FloatingNav(selected: Int, larpMode: Boolean, onSelect: (Int) -> Unit) {
    val labels = if (larpMode) listOf("BASE", "TAVERN", "QUESTBOOK") else listOf("HOME", "CHAT", "LEARN")
    val glyphs = listOf("⌂", "◌", "✦")
    Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp).height(60.dp).clip(CircleShape).background(Surface1).border(1.dp, Leaf.copy(alpha = .2f), CircleShape).padding(5.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        labels.forEachIndexed { index, label ->
            val active = index == selected
            Box(Modifier.weight(if (active) 1.4f else .8f).fillMaxHeight().clip(CircleShape).background(if (active) Soul else Color.Transparent).clickable { onSelect(index) }.semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
                if (active) Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(glyphs[index], color = Honey, fontFamily = Display, fontSize = 14.sp, lineHeight = 15.sp)
                    Text(label, color = Ink, fontFamily = Display, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = .35.sp, maxLines = 1)
                } else Text(glyphs[index], color = Soft, fontFamily = Display, fontSize = 18.sp, lineHeight = 19.sp)
            }
        }
    }
}
private fun greeting(name: String): String { val hour = java.time.LocalTime.now().hour; val prefix = when { hour < 5 -> "Good night"; hour < 12 -> "Good morning"; hour < 17 -> "Good afternoon"; else -> "Good evening" }; return "$prefix, ${name.ifBlank { "friend" }}" }
private fun shareCurrentChat(context: Context, session: ChatSession) { val text = buildString { appendLine("KLAR · ${session.title}"); appendLine(); session.messages.forEach { appendLine("${if (it.role == "user") "You" else "KLAR"}: ${it.text}"); appendLine() } }; runCatching { context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }, "Export chat")) }.onFailure { Toast.makeText(context, "Could not open a sharing app", Toast.LENGTH_SHORT).show() } }
private fun writeExport(context: Context, uri: Uri, text: String) { runCatching { context.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) }; Toast.makeText(context, "KLAR chats exported", Toast.LENGTH_SHORT).show() }.onFailure { Toast.makeText(context, "Could not export chats", Toast.LENGTH_SHORT).show() } }
private fun readImport(context: Context, uri: Uri, store: LocalStore): String = runCatching { val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("Empty file"); "Imported ${store.importJson(raw).getOrThrow()} chats" }.getOrElse { it.message ?: "Could not import chats" }
