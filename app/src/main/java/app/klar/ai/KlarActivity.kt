package app.klar.ai

import android.Manifest
import android.app.Activity
import android.content.Context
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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Switch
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.MainCoroutineDispatcher
import kotlinx.coroutines.MainScope

private val Ink = Color(0xFFF5F0E8)
private val Muted = Color(0xFFB4B8A8)
private val Background = Color(0xFF080A09)
private val Surface = Color(0xFF121713)
private val SurfaceRaised = Color(0xFF1A211A)
private val Amber = Color(0xFFF0A044)
private val Gold = Color(0xFFD9B34A)
private val Rose = Color(0xFF713247)
private val Green = Color(0xFF88B865)
private val Olive = Color(0xFF89945B)
private val Danger = Color(0xFFF08A76)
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
        colorScheme = darkColorScheme(
            background = Background, surface = Surface, surfaceContainer = Surface,
            surfaceContainerHigh = SurfaceRaised, primary = Amber, onPrimary = Background,
            secondary = Gold, tertiary = Green, onBackground = Ink, onSurface = Ink,
            onSurfaceVariant = Muted, error = Danger
        ),
        typography = Typography(bodyLarge = androidx.compose.ui.text.TextStyle(fontFamily = Body))
    ) { content() }
}

@Composable
private fun KlarApp() {
    val context = LocalContext.current
    val store = remember { LocalStore(context) }
    var splash by remember { mutableStateOf(true) }
    var settings by remember { mutableStateOf(store.settings()) }
    var tab by remember { mutableIntStateOf(0) }
    var chatSeed by remember { mutableStateOf<String?>(null) }
    var showTour by remember { mutableStateOf(false) }
    val appScope = remember { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }

    LaunchedEffect(Unit) { delay(950); splash = false }
    if (splash) {
        KlarSplash()
        return
    }

    if (!settings.onboarded) {
        Onboarding { name, provider, model, key ->
            store.completeOnboarding(name, provider, model, key)
            NudgeScheduler.schedule(context)
            settings = store.settings()
        }
        return
    }
    if (showTour) {
        Tour { showTour = false }
        return
    }

    Box(Modifier.fillMaxSize().background(Background)) {
        Box(Modifier.fillMaxSize().padding(bottom = 84.dp), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.fillMaxWidth().widthIn(max = 720.dp)) {
                when (tab) {
                0 -> Home(settings, store) { prompt -> chatSeed = prompt; tab = 1 }
                1 -> KlarChat(settings, store, chatSeed, appScope) { chatSeed = null }
                2 -> Learn { prompt -> chatSeed = prompt; tab = 1 }
                else -> Settings(settings, store, { settings = store.settings() }, { showTour = true })
                }
            }
        }
        Box(Modifier.align(Alignment.BottomCenter)) { FloatingNav(tab) { tab = it } }
    }
}

@Composable
private fun Onboarding(onComplete: (String, Provider, String, String) -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf(Provider.GEMINI) }
    var model by remember { mutableStateOf(provider.defaultModel) }
    var key by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Background).verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(18.dp))
        LogoCard(Modifier.size(132.dp))
        Text("KLAR", color = Amber, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 38.sp, letterSpacing = 5.sp, modifier = Modifier.padding(top = 18.dp))
        Text("YOUR GERMAN FRIEND", color = Gold, fontFamily = Display, fontSize = 10.sp, letterSpacing = 2.sp, modifier = Modifier.padding(top = 5.dp))
        Spacer(Modifier.height(28.dp))
        when (page) {
            0 -> {
                OnboardTitle("Learn German for real life")
                Text("Short conversations, useful stories, and gentle corrections that meet you where you are.", color = Muted, fontFamily = Body, fontSize = 14.sp, lineHeight = 21.sp, textAlign = TextAlign.Center)
                FeatureLine("Talk", "Practise one natural sentence at a time.", Amber)
                FeatureLine("Understand", "Get clear explanations without a lecture.", Green)
                FeatureLine("Remember", "Bring useful words back when you need them.", Gold)
                PrimaryButton("SHOW ME HOW IT WORKS") { page = 1 }
            }
            1 -> {
                OnboardTitle("Everything starts with a tap")
                Text("Home gives you the next step. Learn opens guided practice. Chat is where KLAR talks with you. More keeps your provider and data controls close.", color = Muted, fontFamily = Body, fontSize = 14.sp, lineHeight = 21.sp, textAlign = TextAlign.Center)
                HelpStep("01", "Tap a path", "Open a story, conversation, explanation, recall, or practice card.", Amber)
                HelpStep("02", "Answer naturally", "Write in English or German. KLAR keeps the reply short and useful.", Green)
                HelpStep("03", "Keep going", "Your chats stay on this phone, ready for the next small step.", Gold)
                PrimaryButton("SET UP KLAR") { page = 2 }
            }
            else -> {
                OnboardTitle("One minute to begin")
                Field(name, { name = it }, "Your name", "What should KLAR call you?")
                ProviderPicker(provider) { provider = it; model = it.defaultModel }
                Field(model, { model = it }, "Model", provider.defaultModel)
                Field(key, { key = it }, "API key", provider.hint, true)
                Text("Your key is encrypted with Android Keystore and requests go directly from your phone to the provider.", color = Muted, fontFamily = Body, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 10.dp))
                PrimaryButton("START LEARNING", name.isNotBlank() && key.isNotBlank()) { onComplete(name, provider, model, key) }
                TextButton(onClick = { page = 1 }) { Text("Back", color = Muted, fontFamily = Body) }
            }
        }
        Text("${page + 1} / 3", color = Olive, fontFamily = Display, fontSize = 10.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(top = 20.dp, bottom = 14.dp))
    }
}

@Composable
private fun Tour(onDone: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val titles = listOf("Home is your starting point", "Chat stays focused", "Learn is interactive", "You stay in control")
    val bodies = listOf("Follow one small German step, then tap a card to open it in Chat.", "Use New chat for a fresh thread, History to return to practice, or Delete to remove one.", "Each Learn card becomes a real prompt, not a dead-end article.", "More lets you change providers, replay this guide, and export your local chats.")
    Column(Modifier.fillMaxSize().background(Background).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        LogoCard(Modifier.size(124.dp))
        Text("${page + 1} / ${titles.size}", color = Amber, fontFamily = Display, fontSize = 11.sp, letterSpacing = 1.5.sp, modifier = Modifier.padding(top = 24.dp))
        Text(titles[page], color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 25.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp))
        Text(bodies[page], color = Muted, fontFamily = Body, fontSize = 14.sp, lineHeight = 21.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp))
        Spacer(Modifier.height(26.dp))
        PrimaryButton(if (page == titles.lastIndex) "START USING KLAR" else "NEXT") { if (page == titles.lastIndex) onDone() else page += 1 }
        if (page > 0) TextButton(onClick = { page -= 1 }) { Text("Back", color = Muted) }
    }
}

@Composable
private fun Home(settings: KlarSettings, store: LocalStore, openPrompt: (String) -> Unit) {
    val sessions = store.sessions()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 22.dp)) {
        BrandHeader()
        Text(greeting(settings.name), color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 28.sp, modifier = Modifier.padding(top = 24.dp))
        Text("One small, useful German step for today.", color = Muted, fontFamily = Body, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp))
        SurfaceCard(Rose, Modifier.padding(top = 18.dp)) {
            Text("YOUR NEXT STEP", color = Gold, fontFamily = Display, fontSize = 10.sp, letterSpacing = 1.4.sp)
            Text("A1 · Café conversation", color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 23.sp, modifier = Modifier.padding(top = 8.dp))
            Text("Order something, ask one question, and learn the phrases you will actually use.", color = Color(0xFFE4C0C2), fontFamily = Body, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 5.dp))
            Text("CONTINUE →", color = Amber, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.1.sp, modifier = Modifier.padding(top = 16.dp).clickable { openPrompt("Start a short A1 German café conversation. Use one question at a time, English support, and gentle corrections.") })
        }
        Text("${settings.level} · ${settings.wordsLearned} useful words", color = Olive, fontFamily = Display, fontSize = 11.sp, letterSpacing = .7.sp, modifier = Modifier.padding(top = 16.dp))
        LearningHeatmap(store)
        SectionLabel("ONE WAY IN")
        ActionCard("A little story", "Im Café · choose what happens next", "START", Amber) { openPrompt("Start a short A1 German story about ordering food. Use simple sentences and let me choose the next action.") }
        Text("${store.messages().size} messages · ${settings.provider.title} connected", color = Olive, fontFamily = Display, fontSize = 9.sp, modifier = Modifier.padding(top = 16.dp, bottom = 12.dp))
    }
}

@Composable
private fun Chat(settings: KlarSettings, store: LocalStore, seed: String?, appScope: CoroutineScope, onSeedConsumed: () -> Unit) {
    val context = LocalContext.current
    var session by remember { mutableStateOf(store.currentSession()) }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var historyOpen by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(store.sessions()) }
    LaunchedEffect(seed) { if (!seed.isNullOrBlank()) input = seed; if (!seed.isNullOrBlank()) onSeedConsumed() }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(horizontal = 18.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
            LogoMark(Modifier.size(42.dp))
            Column(Modifier.weight(1f).padding(start = 11.dp)) { Text(session.title, color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 17.sp); Text("GERMAN LEARNING CHAT", color = Olive, fontFamily = Display, fontSize = 9.sp, letterSpacing = .8.sp) }
            OutlinedButton(onClick = { session = store.createNewSession(); history = store.sessions(); input = ""; error = null }, shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)) { Text("NEW", color = Amber, fontFamily = Display, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
        }
        Row(Modifier.padding(horizontal = 15.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallButton(if (historyOpen) "CLOSE HISTORY" else "HISTORY", Rose) { historyOpen = !historyOpen; history = store.sessions() }
            SmallButton("EXPORT", SurfaceRaised) { shareCurrentChat(context, session) }
            SmallButton("DELETE", SurfaceRaised) { session = store.deleteSession(session.id); history = store.sessions(); error = null }
        }
        if (historyOpen) SurfaceCard(SurfaceRaised, Modifier.padding(horizontal = 15.dp, vertical = 8.dp)) {
            if (history.isEmpty()) Text("No saved chats yet.", color = Muted, fontFamily = Body, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
            history.take(8).forEach { item ->
                Row(Modifier.fillMaxWidth().clickable { store.selectSession(item.id); session = item; historyOpen = false }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(item.title, color = if (item.id == session.id) Amber else Ink, fontFamily = Body, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    Text("${item.messages.size}", color = Olive, fontFamily = Display, fontSize = 10.sp)
                }
            }
        }
        HorizontalDivider(color = Olive.copy(alpha = .18f), modifier = Modifier.padding(top = 10.dp))
        LazyColumn(Modifier.weight(1f).padding(horizontal = 14.dp), contentPadding = PaddingValues(vertical = 16.dp)) {
            if (session.messages.isEmpty()) item { EmptyChat(settings.name) }
            items(session.messages) { MessageBubble(it) }
            if (busy) item { Text("KLAR is shaping a reply · you can keep exploring", color = Gold, fontFamily = Display, fontSize = 11.sp, modifier = Modifier.padding(12.dp)) }
        }
        error?.let { Text(it, color = Danger, fontFamily = Body, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(horizontal = 17.dp, vertical = 4.dp)) }
        Row(Modifier.padding(10.dp).clip(RoundedCornerShape(25.dp)).background(Surface).border(1.dp, Olive.copy(alpha = .3f), RoundedCornerShape(25.dp)).padding(start = 12.dp, end = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(input, { input = it }, placeholder = { Text("Write in English or Deutsch…", color = Muted, fontSize = 13.sp) }, modifier = Modifier.weight(1f), colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent), singleLine = false)
            TextButton(enabled = input.isNotBlank() && !busy, onClick = {
                val prompt = input.trim(); input = ""; busy = true; error = null
                store.addMessages(StoredMessage("user", prompt)); store.addMemory("Learner said: ${prompt.take(220)}"); session = store.currentSession()
                appScope.launch {
                    val learningContext = "Preferred teaching style: ${settings.tone}\n${store.memory().joinToString("\n")}"
                    val result = withContext(Dispatchers.IO) { ProviderClient().ask(settings.provider, settings.model, store.apiKey(), prompt, learningContext, session.messages) }
                    result.onSuccess { answer -> store.addMessages(StoredMessage("assistant", answer)); session = store.currentSession() }
                        .onFailure { error = it.message ?: "KLAR could not answer right now. Your message is saved." }
                    busy = false
                }
            }) { Text("SEND", color = Amber, fontFamily = Display, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun Learn(openPrompt: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("LEARN", color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 28.sp)
        Text("Tap a path. KLAR turns it into a live practice chat.", color = Muted, fontFamily = Body, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp, bottom = 16.dp))
        ActionCard("Stories", "Scenes you can remember and continue", "START", Amber) { openPrompt("Start a short A1 German story about ordering food. Use simple sentences and let me choose the next action.") }
        ActionCard("Conversation", "Everyday German with natural phrasing", "START", Green) { openPrompt("Have a relaxed A1 German conversation with me about my morning. Ask one question at a time and correct gently.") }
        ActionCard("Understand", "A clear explanation when a pattern feels strange", "EXPLAIN", Gold) { openPrompt("Teach me one useful German pattern with a short English explanation and three simple examples.") }
        ActionCard("Remember", "Bring useful frequency words back at the right time", "RECALL", Amber) { openPrompt("Give me a five-word German recall practice from everyday A1 vocabulary. Ask me one word at a time.") }
        ActionCard("Practice", "A tiny contextual scene from everyday life", "PRACTISE", Green) { openPrompt("Give me a tiny contextual German practice scene based on everyday life. Let me answer and respond naturally.") }
        ActionCard("Soul spark", "A small surprise from your recent learning", "SURPRISE", Gold) { openPrompt("Give me one playful German surprise using something I recently learned. Keep it short, useful, and ask me to reply with one sentence.") }
    }
}

@Composable
private fun Settings(settings: KlarSettings, store: LocalStore, refresh: () -> Unit, replayTour: () -> Unit) {
    val context = LocalContext.current
    var provider by remember(settings.provider) { mutableStateOf(settings.provider) }
    var model by remember(settings.model) { mutableStateOf(settings.model) }
    var key by remember { mutableStateOf("") }
    var tone by remember(settings.tone) { mutableStateOf(settings.tone) }
    var larpMode by remember(settings.larpMode) { mutableStateOf(settings.larpMode) }
    var appLanguage by remember(settings.appLanguage) { mutableStateOf(settings.appLanguage) }
    var savedMessage by remember { mutableStateOf<String?>(null) }
    var notifications by remember(settings.notifications) { mutableStateOf(settings.notifications) }
    var helpOpen by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notifications = granted
        store.updateNotifications(granted)
        if (granted) NudgeScheduler.schedule(context) else NudgeScheduler.cancel(context)
        refresh()
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri -> if (uri != null) writeExport(context, uri, store.exportJson()) }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) { val result = readImport(context, uri, store); Toast.makeText(context, result, Toast.LENGTH_SHORT).show(); refresh() } }
    if (helpOpen) {
        HelpPage { helpOpen = false }
        return
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("MORE", color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 28.sp)
        Text("Private, personal, and easy to change.", color = Muted, fontFamily = Body, fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp, bottom = 16.dp))
        Panel("AI PROVIDER", Amber) { ProviderPicker(provider) { provider = it; model = it.defaultModel }; Field(model, { model = it }, "Model", provider.defaultModel); Field(key, { key = it }, "Replace API key", provider.hint, true); PrimaryButton("SAVE PROVIDER", key.isNotBlank()) { store.updateProvider(provider, model, key); key = ""; refresh() } }
        Panel("KLAR VOICE", Green) {
            Field(tone, { tone = it }, "Teaching style", "Warm, concise, curious")
            PrimaryButton("SAVE KLAR VOICE") { store.updateTone(tone); savedMessage = "KLAR will use this voice in the next reply."; refresh() }
            Text(if (larpMode) "LARP mode is on: KLAR can stay in a chosen character or world." else "LARP mode is off: KLAR stays as your everyday learning friend.", color = Muted, fontFamily = Body, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 10.dp))
            androidx.compose.material3.Switch(checked = larpMode, onCheckedChange = { larpMode = it; store.updateLarpMode(it); savedMessage = if (it) "LARP mode is on." else "LARP mode is off."; refresh() })
        }
        Panel("APP LANGUAGE", Gold) {
            ProviderPickerLike(appLanguage, listOf("English", "Deutsch")) { appLanguage = it }
            PrimaryButton("SAVE APP LANGUAGE") { store.updateAppLanguage(appLanguage); savedMessage = "App language preference saved."; refresh() }
        }
        savedMessage?.let { Text(it, color = Amber, fontFamily = Body, fontSize = 11.sp, modifier = Modifier.padding(bottom = 10.dp)) }
        Panel("DAILY NUDGES", Amber) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("A small reminder at 9:00", color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("KLAR uses a recent local memory to make one sentence for today.", color = Muted, fontFamily = Body, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 3.dp))
                }
                Switch(checked = notifications, onCheckedChange = { enabled ->
                    if (enabled && Build.VERSION.SDK_INT >= 33) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else { notifications = enabled; store.updateNotifications(enabled); if (enabled) NudgeScheduler.schedule(context) else NudgeScheduler.cancel(context); refresh() }
                })
            }
        }
        Panel("YOUR DATA", Gold) {
            Text("Chats and memory stay on this device. Export a backup or import one from another KLAR install.", color = Muted, fontFamily = Body, fontSize = 12.sp, lineHeight = 18.sp)
            OutlineAction("EXPORT ALL CHATS") { exportLauncher.launch("klar-chats.json") }
            OutlineAction("IMPORT CHATS") { importLauncher.launch(arrayOf("application/json", "text/plain")) }
        }
        Panel("HELP", Rose) { Text("Learn KLAR’s rhythm, privacy model, and what each part is for.", color = Muted, fontFamily = Body, fontSize = 12.sp, lineHeight = 18.sp); OutlineAction("OPEN KLAR GUIDE", Ink) { helpOpen = true }; OutlineAction("REPLAY APP TOUR", Ink, replayTour) }
    }
}

@Composable private fun BrandHeader() { Row(verticalAlignment = Alignment.CenterVertically) { LogoMark(Modifier.size(44.dp)); Column(Modifier.padding(start = 11.dp)) { Text("KLAR", color = Amber, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 19.sp, letterSpacing = 2.sp); Text("German, made personal", color = Olive, fontFamily = Body, fontSize = 10.sp) } } }
@Composable private fun LogoCard(modifier: Modifier) { Image(painterResource(app.klar.ai.R.drawable.klar_soul), "KLAR soul", contentScale = ContentScale.Fit, modifier = modifier) }
@Composable private fun LogoMark(modifier: Modifier) { Image(painterResource(app.klar.ai.R.drawable.klar_soul), "KLAR soul", contentScale = ContentScale.Fit, modifier = modifier) }
@Composable private fun OnboardTitle(text: String) { Text(text, color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 25.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 10.dp)) }
@Composable private fun FeatureLine(title: String, body: String, color: Color) { Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(9.dp).clip(CircleShape).background(color)); Column(Modifier.padding(start = 12.dp)) { Text(title, color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text(body, color = Muted, fontFamily = Body, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp)) } } }
@Composable private fun HelpStep(number: String, title: String, body: String, color: Color) { Row(Modifier.fillMaxWidth().padding(top = 15.dp), verticalAlignment = Alignment.Top) { Text(number, color = color, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.widthIn(min = 28.dp)); Column { Text(title, color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text(body, color = Muted, fontFamily = Body, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 2.dp)) } } }
@Composable private fun SectionLabel(text: String) { Text(text, color = Olive, fontFamily = Display, fontSize = 10.sp, letterSpacing = 1.5.sp, modifier = Modifier.padding(top = 21.dp, bottom = 2.dp)) }
@Composable private fun StatCard(label: String, value: String, color: Color, modifier: Modifier) { Column(modifier.clip(RoundedCornerShape(18.dp)).background(Surface).padding(13.dp)) { Text(label, color = Olive, fontFamily = Display, fontSize = 8.sp, letterSpacing = 1.sp); Text(value, color = color, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(top = 7.dp)) } }
@Composable private fun ActionCard(title: String, body: String, action: String, color: Color, onClick: () -> Unit) { Row(Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(20.dp)).background(Surface).clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(title, color = color, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 16.sp); Text(body, color = Muted, fontFamily = Body, fontSize = 12.sp, lineHeight = 17.sp, modifier = Modifier.padding(top = 4.dp)) }; Text(action, color = color, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = .5.sp) } }
@Composable private fun SurfaceCard(color: Color, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) { Column(modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(color).padding(18.dp), content = content) }
@Composable private fun Panel(label: String, color: Color, content: @Composable ColumnScope.() -> Unit) { Column(Modifier.fillMaxWidth().padding(bottom = 11.dp).clip(RoundedCornerShape(22.dp)).background(Surface).padding(16.dp)) { Text(label, color = color, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.3.sp); content() } }
@Composable private fun OutlineAction(label: String, color: Color = Amber, onClick: () -> Unit) { OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(top = 10.dp), shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(vertical = 10.dp)) { Text(label, color = color, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = .7.sp) } }
@Composable private fun SmallButton(label: String, color: Color, onClick: () -> Unit) { TextButton(onClick = onClick, modifier = Modifier.height(34.dp), contentPadding = PaddingValues(horizontal = 9.dp, vertical = 0.dp)) { Text(label, color = if (color == SurfaceRaised) Muted else Amber, fontFamily = Display, fontSize = 9.sp, fontWeight = FontWeight.Bold) } }
@Composable private fun MessageBubble(message: StoredMessage) { Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = if (message.role == "user") Arrangement.End else Arrangement.Start) { Text(message.text, color = Ink, fontFamily = Body, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.widthIn(max = 315.dp).clip(RoundedCornerShape(18.dp)).background(if (message.role == "user") Rose else Surface).padding(14.dp)) } }
@Composable private fun EmptyChat(name: String) { Column(Modifier.fillMaxWidth().padding(top = 58.dp), horizontalAlignment = Alignment.CenterHorizontally) { LogoMark(Modifier.size(70.dp)); Text("Hello, ${name.ifBlank { "friend" }}", color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 22.sp, modifier = Modifier.padding(top = 14.dp)); Text("Start in English or German. I will help you make it useful.", color = Muted, fontFamily = Body, fontSize = 13.sp, lineHeight = 19.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(12.dp)) } }
@Composable private fun ProviderPicker(selected: Provider, onSelect: (Provider) -> Unit) { var expanded by remember { mutableStateOf(false) }; Box { OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth().padding(top = 9.dp), shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp)) { Text("${selected.title} · ${selected.hint}", color = Ink, fontFamily = Body, fontSize = 12.sp) }; DropdownMenu(expanded, { expanded = false }) { Provider.values().forEach { provider -> DropdownMenuItem(text = { Text(provider.title) }, onClick = { onSelect(provider); expanded = false }) } } } }
@Composable private fun ProviderPickerLike(selected: String, options: List<String>, onSelect: (String) -> Unit) { var expanded by remember { mutableStateOf(false) }; Box { OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth().padding(top = 9.dp), shape = RoundedCornerShape(18.dp), contentPadding = PaddingValues(horizontal = 13.dp, vertical = 8.dp)) { Text(selected, color = Ink, fontFamily = Body, fontSize = 12.sp) }; DropdownMenu(expanded, { expanded = false }) { options.forEach { option -> DropdownMenuItem(text = { Text(option) }, onClick = { onSelect(option); expanded = false }) } } } }
@Composable private fun Field(value: String, onChange: (String) -> Unit, label: String, placeholder: String, secret: Boolean = false) { OutlinedTextField(value, onChange, label = { Text(label) }, placeholder = { Text(placeholder) }, singleLine = true, visualTransformation = if (secret) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None, keyboardOptions = if (secret) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default, modifier = Modifier.fillMaxWidth().padding(top = 9.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Amber, unfocusedBorderColor = Olive.copy(alpha = .35f), focusedLabelColor = Amber, cursorColor = Amber)) }
@Composable private fun PrimaryButton(label: String, enabled: Boolean = true, onClick: () -> Unit) { Button(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth().height(50.dp).padding(top = 8.dp), shape = RoundedCornerShape(24.dp), colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Background, disabledContainerColor = Amber.copy(alpha = .28f))) { Text(label, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.1.sp) } }
@Composable private fun FloatingNav(selected: Int, onSelect: (Int) -> Unit) { Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp).height(60.dp).clip(CircleShape).background(SurfaceRaised).border(1.dp, Olive.copy(alpha = .25f), CircleShape).padding(5.dp), horizontalArrangement = Arrangement.SpaceEvenly) { listOf("HOME", "CHAT", "LEARN", "MORE").forEachIndexed { index, label -> Box(Modifier.weight(1f).fillMaxSize().clip(CircleShape).background(if (index == selected) Rose else Color.Transparent).clickable { onSelect(index) }, contentAlignment = Alignment.Center) { Text(label, color = if (index == selected) Amber else Muted, fontFamily = Display, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = .4.sp) } } } }
private fun greeting(name: String): String { val hour = java.time.LocalTime.now().hour; val prefix = when { hour < 5 -> "Good night"; hour < 12 -> "Good morning"; hour < 17 -> "Good afternoon"; else -> "Good evening" }; return "$prefix, ${name.ifBlank { "friend" }}" }
private fun shareCurrentChat(context: Context, session: ChatSession) { val text = buildString { appendLine("KLAR · ${session.title}"); appendLine(); session.messages.forEach { appendLine("${if (it.role == "user") "You" else "KLAR"}: ${it.text}"); appendLine() } }; context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }, "Export chat")) }
private fun writeExport(context: Context, uri: Uri, text: String) { runCatching { context.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) }; Toast.makeText(context, "KLAR chats exported", Toast.LENGTH_SHORT).show() }.onFailure { Toast.makeText(context, "Could not export chats", Toast.LENGTH_SHORT).show() } }
private fun readImport(context: Context, uri: Uri, store: LocalStore): String = runCatching { val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("Empty file"); "Imported ${store.importJson(raw).getOrThrow()} chats" }.getOrElse { it.message ?: "Could not import chats" }
