package app.klar.ai

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.foundation.layout.ColumnScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Amoled = Color(0xFF080A09)
private val Surface0 = Color(0xFF101411)
private val Surface1 = Color(0xFF151B15)
private val Surface2 = Color(0xFF20251C)
private val Amber = Color(0xFFE98B35)
private val Soul = Color(0xFF64283B)
private val Honey = Color(0xFFD6AA32)
private val Leaf = Color(0xFF78804A)
private val Grass = Color(0xFF83A95C)
private val Ink = Color(0xFFF4F0E6)
private val Soft = Color(0xFFB7B9A7)
private val Danger = Color(0xFFE98B72)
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
    if (showTour) {
        Tour { showTour = false }
        return
    }

    Scaffold(containerColor = Amoled, bottomBar = { FloatingNav(tab) { tab = it } }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                0 -> Home(settings, store) { prompt -> chatSeed = prompt; tab = 1 }
                1 -> Chat(settings, store, chatSeed) { chatSeed = null }
                2 -> Learn { prompt -> chatSeed = prompt; tab = 1 }
                else -> Settings(settings, store, { settings = store.settings() }, { showTour = true })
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
    var introVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { introVisible = true }
    val introProgress by animateFloatAsState(if (introVisible) 1f else 0f, tween(650), label = "onboardingIntro")
    Column(Modifier.fillMaxSize().background(Amoled).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp).graphicsLayer { alpha = introProgress; scaleX = .96f + introProgress * .04f; scaleY = .96f + introProgress * .04f }, horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(10.dp))
        LogoCard(Modifier.size(width = 230.dp, height = 128.dp))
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
private fun Home(settings: KlarSettings, store: LocalStore, openPrompt: (String) -> Unit) {
    val sessions = store.sessions(); val messages = store.messages(); val memory = store.memory()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 18.dp)) {
        BrandHeader()
        Text(greeting(settings.name), color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 27.sp, modifier = Modifier.padding(top = 22.dp))
        Text("A small, useful German step for today.", color = Soft, fontFamily = Body, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(16.dp))
        Surface(color = Soul, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("YOUR GERMAN", color = Honey, fontFamily = Display, fontSize = 10.sp, letterSpacing = 1.4.sp)
                Text("${settings.level} · Beginner", color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 23.sp, modifier = Modifier.padding(top = 7.dp))
                Text("Building words you can actually use", color = Color(0xFFE1B7B6), fontFamily = Body, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                Text("CONTINUE →", color = Amber, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.1.sp, modifier = Modifier.padding(top = 16.dp).clickable { openPrompt("Give me a short A1 German story about my day. Ask me one easy question at the end.") })
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StatCard("WORDS", settings.wordsLearned.toString(), Grass, Modifier.weight(1f))
            StatCard("CHATS", sessions.size.toString(), Honey, Modifier.weight(1f))
            StatCard("MEMORY", memory.size.toString(), Amber, Modifier.weight(1f))
        }
        SectionLabel("NEXT FOR YOU")
        ActionCard("A little story", "Im Café · asking for what you need", "OPEN STORY", Amber) { openPrompt("Start a short A1 story in a café. Use simple German, English support, and ask me to choose what happens next.") }
        ActionCard("Talk like a real person", "Easy German conversation with gentle corrections", "OPEN CHAT", Grass) { openPrompt("Start a relaxed German conversation with me about my day. Keep it A1 and correct only the most useful mistake.") }
        Text("${messages.size} messages in this chat · ${settings.provider.title} connected", color = Leaf, fontFamily = Display, fontSize = 9.sp, modifier = Modifier.padding(top = 14.dp, bottom = 12.dp))
    }
}

@Composable
private fun Chat(settings: KlarSettings, store: LocalStore, seed: String?, onSeedConsumed: () -> Unit) {
    val context = LocalContext.current; val scope = rememberCoroutineScope()
    var session by remember { mutableStateOf(store.currentSession()) }; var input by remember { mutableStateOf("") }; var busy by remember { mutableStateOf(false) }; var error by remember { mutableStateOf<String?>(null) }; var historyOpen by remember { mutableStateOf(false) }
    LaunchedEffect(seed) { if (!seed.isNullOrBlank()) input = seed; if (!seed.isNullOrBlank()) onSeedConsumed() }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            LogoMark(Modifier.size(38.dp)); Column(Modifier.weight(1f).padding(start = 9.dp)) { Text(session.title, color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 16.sp); Text("German learning chat", color = Leaf, fontFamily = Display, fontSize = 9.sp, letterSpacing = .8.sp) }
            OutlinedButton(onClick = { session = store.createNewSession(); input = "" }, shape = RoundedCornerShape(17.dp), contentPadding = PaddingValues(horizontal = 11.dp, vertical = 0.dp)) { Text("NEW CHAT", color = Amber, fontFamily = Display, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
        }
        Row(Modifier.padding(horizontal = 14.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallButton("HISTORY", Soul) { historyOpen = !historyOpen }
            SmallButton("EXPORT CHAT", Surface2) { shareCurrentChat(context, session) }
        }
        if (historyOpen) Surface(color = Surface2, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(14.dp, 7.dp, 14.dp, 0.dp)) { Column(Modifier.padding(7.dp)) { store.sessions().take(8).forEach { item -> Text(item.title, color = if (item.id == session.id) Amber else Ink, fontFamily = Body, fontSize = 13.sp, modifier = Modifier.fillMaxWidth().clickable { store.selectSession(item.id); session = item; historyOpen = false }.padding(10.dp)) } } }
        HorizontalDivider(color = Leaf.copy(alpha = .18f), modifier = Modifier.padding(top = 9.dp))
        LazyColumn(Modifier.weight(1f).padding(horizontal = 13.dp), contentPadding = PaddingValues(vertical = 14.dp)) { if (session.messages.isEmpty()) item { EmptyChat(settings.name) }; items(session.messages) { MessageBubble(it) }; if (busy) item { Text("KLAR is thinking…", color = Honey, fontFamily = Display, fontSize = 11.sp, modifier = Modifier.padding(12.dp)) } }
        error?.let { Text(it, color = Danger, fontFamily = Body, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 3.dp)) }
        Row(Modifier.padding(10.dp).clip(RoundedCornerShape(23.dp)).background(Surface1).border(1.dp, Leaf.copy(alpha = .28f), RoundedCornerShape(23.dp)).padding(start = 11.dp, end = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(input, { input = it }, placeholder = { Text("Write in English or Deutsch…", color = Soft, fontSize = 13.sp) }, modifier = Modifier.weight(1f), colors = TextFieldDefaults.colors(focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent, focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent), singleLine = false)
            TextButton(enabled = input.isNotBlank() && !busy, onClick = { val prompt = input.trim(); input = ""; busy = true; error = null; store.addMessages(StoredMessage("user", prompt)); store.addMemory("Learner said: ${prompt.take(220)}"); session = store.currentSession(); scope.launch { val result = withContext(Dispatchers.IO) { ProviderClient().ask(settings.provider, settings.model, store.apiKey(), prompt, store.memory().joinToString("\n")) }; result.onSuccess { answer -> store.addMessages(StoredMessage("assistant", answer)); session = store.currentSession() }.onFailure { error = it.message ?: "KLAR could not answer right now." }; busy = false } }) { Text("SEND", color = Amber, fontFamily = Display, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun Learn(openPrompt: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("LEARN", color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 27.sp)
        Text("Choose a way in. Each one opens a real practice chat.", color = Soft, fontFamily = Body, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, bottom = 15.dp))
        ActionCard("Stories", "Scenes you can remember and continue", "START STORY", Amber) { openPrompt("Start a short A1 German story about ordering food. Use simple sentences and let me choose the next action.") }
        ActionCard("Conversation", "Everyday German with natural phrasing", "START TALK", Grass) { openPrompt("Have a relaxed A1 German conversation with me about my morning. Ask one question at a time and correct gently.") }
        ActionCard("Understand", "A clear explanation when a pattern feels strange", "EXPLAIN", Honey) { openPrompt("Teach me one useful German pattern in a Language Transfer-style explanation. Use English briefly, then give three simple examples.") }
        ActionCard("Remember", "Bring useful frequency words back at the right time", "RECALL", Amber) { openPrompt("Give me a five-word German recall practice from everyday A1 vocabulary. Ask me one word at a time and explain mistakes briefly.") }
        ActionCard("Practice", "Short contextual prompts from your life", "PRACTISE", Grass) { openPrompt("Give me a tiny Seedlang-style German practice scene based on everyday life. Let me answer and respond naturally.") }
        Text("KLAR adapts the next step to your level, interests, mistakes, and pace.", color = Leaf, fontFamily = Body, fontSize = 12.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 5.dp, bottom = 18.dp))
    }
}

@Composable
private fun Settings(settings: KlarSettings, store: LocalStore, refresh: () -> Unit, replayTour: () -> Unit) {
    val context = LocalContext.current
    var provider by remember(settings.provider) { mutableStateOf(settings.provider) }; var model by remember(settings.model) { mutableStateOf(settings.model) }; var key by remember { mutableStateOf("") }; var tone by remember(settings.tone) { mutableStateOf(settings.tone) }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri -> if (uri != null) writeExport(context, uri, store.exportJson()) }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) { val result = readImport(context, uri, store); Toast.makeText(context, result, Toast.LENGTH_SHORT).show(); refresh() } }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("SETTINGS", color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 27.sp)
        Text("Keep KLAR private, personal, and easy to change.", color = Soft, fontFamily = Body, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, bottom = 15.dp))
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

@Composable private fun BrandHeader() { Row(verticalAlignment = Alignment.CenterVertically) { LogoMark(Modifier.size(42.dp)); Column(Modifier.padding(start = 10.dp)) { Text("KLAR", color = Amber, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 18.sp, letterSpacing = 1.8.sp); Text("German, made personal", color = Leaf, fontFamily = Body, fontSize = 10.sp) } } }
@Composable private fun LogoCard(modifier: Modifier) { Image(painterResource(app.klar.ai.R.drawable.klar_logo_transparent), "KLAR organic logo", contentScale = ContentScale.Fit, modifier = modifier) }
@Composable private fun LogoMark(modifier: Modifier) { Image(painterResource(app.klar.ai.R.drawable.klar_logo_transparent), "KLAR logo", contentScale = ContentScale.Fit, modifier = modifier) }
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
@Composable private fun FloatingNav(selected: Int, onSelect: (Int) -> Unit) {
    val items = listOf("⌂" to "Home", "◌" to "Chat", "▦" to "Learn", "⋯" to "More")
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).height(64.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        items.forEachIndexed { index, item ->
            val active = selected == index
            val width by animateDpAsState(if (active) 94.dp else 54.dp, tween(260), label = "navWidth$index")
            Box(Modifier.padding(horizontal = 3.dp).size(width = width, height = 54.dp).clip(RoundedCornerShape(27.dp)).background(if (active) Soul else Color.Transparent).clickable { onSelect(index) }, contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text(item.first, color = if (active) Amber else Soft, fontFamily = Display, fontSize = if (active) 22.sp else 18.sp, lineHeight = 22.sp)
                    if (active) Text(item.second, color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = .3.sp, modifier = Modifier.padding(top = 1.dp))
                }
            }
        }
    }
}
private fun greeting(name: String): String { val hour = java.time.LocalTime.now().hour; val prefix = when { hour < 5 -> "Good night"; hour < 12 -> "Good morning"; hour < 17 -> "Good afternoon"; else -> "Good evening" }; return "$prefix, ${name.ifBlank { "friend" }}" }
private fun shareCurrentChat(context: Context, session: ChatSession) { val text = buildString { appendLine("KLAR · ${session.title}"); appendLine(); session.messages.forEach { appendLine("${if (it.role == "user") "You" else "KLAR"}: ${it.text}"); appendLine() } }; context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }, "Export chat")) }
private fun writeExport(context: Context, uri: Uri, text: String) { runCatching { context.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) }; Toast.makeText(context, "KLAR chats exported", Toast.LENGTH_SHORT).show() }.onFailure { Toast.makeText(context, "Could not export chats", Toast.LENGTH_SHORT).show() } }
private fun readImport(context: Context, uri: Uri, store: LocalStore): String = runCatching { val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("Empty file"); "Imported ${store.importJson(raw).getOrThrow()} chats" }.getOrElse { it.message ?: "Could not import chats" }
