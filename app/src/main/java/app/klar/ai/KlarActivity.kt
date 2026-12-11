package app.klar.ai

import android.Manifest
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Shapes
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Night = Color(0xFF080A09)
private val Surface0 = Color(0xFF101411)
private val Surface1 = Color(0xFF151B15)
private val Surface2 = Color(0xFF20251C)
private val Amber = Color(0xFFE98B35)
private val AmberBright = Color(0xFFE98B35)
private val Wine = Color(0xFF64283B)
private val Honey = Color(0xFFD6AA32)
private val Sage = Color(0xFF83A95C)
private val Ink = Color(0xFFF4F0E6)
private val Soft = Color(0xFFB7B9A7)
private val Quiet = Color(0xFF78804A)
private val Danger = Color(0xFFE98B72)
private val Outline = Color(0xFF78804A)
private val Display = FontFamily(Font(R.font.space_grotesk))
private val Body = FontFamily(Font(R.font.inter))
private const val KLAR_SITE_URL = "https://vijayarkananduri.github.io/klar-ai/"
private const val KLAR_GUIDE_URL = "https://vijayarkananduri.github.io/klar-ai/guide.html"

private data class GrainSpeck(val x: Float, val y: Float, val light: Boolean, val intensity: Float)

@Composable
private fun GrainOverlay(content: @Composable () -> Unit) {
    val specks = remember {
        val random = Random(0x4b4c4152)
        List(980) { GrainSpeck(random.nextFloat(), random.nextFloat(), random.nextBoolean(), random.nextFloat()) }
    }
    Box(
        Modifier.fillMaxSize().drawWithContent {
            drawContent()
            val radius = 0.48.dp.toPx()
            specks.forEach { speck ->
                val alpha = 0.018f + speck.intensity * 0.025f
                val color = if (speck.light) Color.White.copy(alpha = alpha) else Color.Black.copy(alpha = alpha)
                drawCircle(color, radius, Offset(speck.x * size.width, speck.y * size.height))
            }
        }
    ) {
        content()
    }
}

class KlarActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KlarTheme { GrainOverlay { KlarApp() } } }
    }
}

@Composable
private fun KlarTheme(content: @Composable () -> Unit) {
    val scheme = darkColorScheme(
        primary = AmberBright,
        onPrimary = Night,
        primaryContainer = Wine,
        onPrimaryContainer = Ink,
        secondary = Honey,
        onSecondary = Night,
        tertiary = Sage,
        onTertiary = Night,
        background = Night,
        onBackground = Ink,
        surface = Surface0,
        onSurface = Ink,
        surfaceVariant = Surface1,
        onSurfaceVariant = Soft,
        surfaceContainer = Surface1,
        surfaceContainerLow = Surface0,
        surfaceContainerLowest = Night,
        surfaceContainerHigh = Surface2,
        surfaceContainerHighest = Surface2,
        outline = Outline,
        outlineVariant = Surface2,
        error = Danger,
        onError = Night
    )
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography(
            displayLarge = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp),
            displayMedium = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 38.sp),
            displaySmall = TextStyle(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 34.sp),
            headlineLarge = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 38.sp),
            headlineMedium = TextStyle(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp),
            headlineSmall = TextStyle(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 28.sp),
            titleLarge = TextStyle(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 26.sp),
            titleMedium = TextStyle(fontFamily = Display, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 24.sp),
            titleSmall = TextStyle(fontFamily = Display, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
            bodyLarge = TextStyle(fontFamily = Body, fontSize = 16.sp, lineHeight = 24.sp),
            bodyMedium = TextStyle(fontFamily = Body, fontSize = 14.sp, lineHeight = 21.sp),
            bodySmall = TextStyle(fontFamily = Body, fontSize = 12.sp, lineHeight = 18.sp),
            labelLarge = TextStyle(fontFamily = Body, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
            labelMedium = TextStyle(fontFamily = Body, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 17.sp),
            labelSmall = TextStyle(fontFamily = Body, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp)
        ),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(10.dp),
            small = RoundedCornerShape(14.dp),
            medium = RoundedCornerShape(18.dp),
            large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(30.dp)
        ),
        content = content
    )
}

@Composable
private fun KlarApp() {
    val context = LocalContext.current
    val store = remember(context) { LocalStore(context) }
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var settings by remember { mutableStateOf(store.settings()) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var settingsReturnTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedSessionId by rememberSaveable { mutableStateOf(store.currentId()) }
    var chatSeed by rememberSaveable { mutableStateOf<String?>(null) }
    var revision by remember { mutableIntStateOf(0) }
    var showTour by rememberSaveable { mutableStateOf(false) }
    val drawerState = androidx.compose.material3.rememberDrawerState(androidx.compose.material3.DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    LaunchedEffect(Unit) {
        delay(1050)
        showSplash = false
    }

    fun refreshStore() {
        settings = store.settings()
        selectedSessionId = store.currentId()
        revision += 1
    }

    if (showSplash) {
        AnimatedSplash()
        return
    }

    if (!settings.onboarded) {
        Onboarding { name, provider, model, key ->
            store.completeOnboarding(name, provider, model, key)
            refreshStore()
            selectedTab = 0
        }
        return
    }

    LaunchedEffect(settings.notifications, settings.nudgeHour, settings.nudgeMinute) {
        if (settings.notifications) NotificationNudges.schedule(context, settings.nudgeHour, settings.nudgeMinute)
        else NotificationNudges.cancel(context)
    }

    if (showTour) {
        Tour(settings.larpMode) { showTour = false }
        return
    }

    BackHandler(enabled = selectedTab == 3) { selectedTab = settingsReturnTab }
    val sessions = remember(revision) { store.sessions() }
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = selectedTab == 1,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.fillMaxWidth(0.9f),
                drawerContainerColor = Surface0,
                drawerContentColor = Ink
            ) {
                ChatHistoryDrawer(
                    sessions = sessions,
                    selectedId = selectedSessionId,
                    larpMode = settings.larpMode,
                    onNewChat = {
                        val newSession = store.createNewSession()
                        selectedSessionId = newSession.id
                        chatSeed = null
                        selectedTab = 1
                        revision += 1
                        scope.launch { drawerState.close() }
                    },
                    onSelect = { session ->
                        store.selectSession(session.id)
                        selectedSessionId = session.id
                        selectedTab = 1
                        revision += 1
                        scope.launch { drawerState.close() }
                    },
                    onRename = { id, title ->
                        if (store.renameSession(id, title)) {
                            refreshStore()
                            Toast.makeText(context, "Conversation renamed", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDelete = { id ->
                        val current = store.deleteSession(id)
                        selectedSessionId = current.id
                        revision += 1
                        Toast.makeText(context, "Conversation deleted", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    ) {
        Scaffold(
            containerColor = Night,
            bottomBar = {
                if (selectedTab != 3 && !keyboardVisible) {
                    FloatingNav(
                        selectedTab,
                        settings.larpMode,
                        onSelect = { selectedTab = it },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                    )
                }
            }
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding)) {
                when (selectedTab) {
                    0 -> Home(
                        settings = settings,
                        store = store,
                        onOpenSettings = { settingsReturnTab = selectedTab; selectedTab = 3 },
                        onContinue = {
                            val current = store.currentSession()
                            selectedSessionId = current.id
                            selectedTab = 1
                        },
                        onPractice = { prompt ->
                            val newSession = store.createNewSession()
                            selectedSessionId = newSession.id
                            chatSeed = prompt
                            selectedTab = 1
                            revision += 1
                        }
                    )
                    1 -> Chat(
                        settings = settings,
                        store = store,
                        sessionId = selectedSessionId,
                        revision = revision,
                        seed = chatSeed,
                        onSeedConsumed = { chatSeed = null },
                        onOpenHistory = { scope.launch { drawerState.open() } },
                        onNewChat = {
                            val newSession = store.createNewSession()
                            selectedSessionId = newSession.id
                            chatSeed = null
                            revision += 1
                        },
                        onOpenSettings = { settingsReturnTab = selectedTab; selectedTab = 3 },
                        onDataChanged = { refreshStore() }
                    )
                    2 -> Learn(
                        larpMode = settings.larpMode,
                        messages = sessions.flatMap { it.messages },
                        onOpenSettings = { settingsReturnTab = selectedTab; selectedTab = 3 },
                        onPractice = { prompt ->
                            val newSession = store.createNewSession()
                            selectedSessionId = newSession.id
                            chatSeed = prompt
                            selectedTab = 1
                            revision += 1
                        }
                    )
                    else -> SettingsScreen(
                        settings = settings,
                        store = store,
                        onRefresh = { refreshStore() },
                        onReplayTour = { showTour = true },
                        onBack = { selectedTab = settingsReturnTab }
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedSplash() {
    val motion = rememberInfiniteTransition(label = "klarLogoMotion")
    val scale by motion.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "logoBreath"
    )
    val tilt by motion.animateFloat(
        initialValue = -2.4f,
        targetValue = 2.4f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "logoTilt"
    )
    Box(Modifier.fillMaxSize().background(Night), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource(R.drawable.klar_logo_transparent), "KLAR's organic spark logo", contentScale = ContentScale.Fit, colorFilter = ColorFilter.tint(AmberBright), modifier = Modifier.size(184.dp).graphicsLayer { scaleX = scale; scaleY = scale; rotationZ = tilt })
            Text("KLAR", style = MaterialTheme.typography.displayLarge, color = Ink, modifier = Modifier.padding(top = 24.dp))
            Text(
                "A little German, a little more yours.",
                style = MaterialTheme.typography.bodyLarge,
                color = Soft,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp, start = 24.dp, end = 24.dp)
            )
        }
    }
}

@Composable
private fun Onboarding(onComplete: (String, Provider, String, String) -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var provider by rememberSaveable { mutableStateOf(Provider.GEMINI) }
    var model by rememberSaveable { mutableStateOf(provider.defaultModel) }
    var key by rememberSaveable { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().background(Night).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
            BrandIdentity(false)
            Text("GETTING STARTED", style = MaterialTheme.typography.labelSmall, color = Sage, modifier = Modifier.padding(top = 28.dp))
            Text("A little setup, then your first conversation.", style = MaterialTheme.typography.headlineMedium, color = Ink, modifier = Modifier.padding(top = 7.dp))
            LinearProgressIndicator(
                progress = (page + 1) / 3f,
                modifier = Modifier.fillMaxWidth().padding(top = 20.dp).height(4.dp).clip(CircleShape),
                color = AmberBright,
                trackColor = Surface2
            )
            Text("STEP ${page + 1} OF 3", style = MaterialTheme.typography.labelSmall, color = Quiet, modifier = Modifier.padding(top = 18.dp))
            when (page) {
                0 -> {
                    Text("Start with a real moment.", style = MaterialTheme.typography.headlineSmall, color = Ink, modifier = Modifier.padding(top = 6.dp))
                    Text(
                        "A café order. A message to a friend. One sentence you wish came out naturally. KLAR helps you practise the German that belongs to your life.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Soft,
                        modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                    )
                    OnboardingFeature(R.drawable.ic_chat, "Talk it out", "Short conversations and kind corrections.")
                    OnboardingFeature(R.drawable.ic_learn, "Make a scene", "Stories and tiny practice quests.")
                    OnboardingFeature(R.drawable.ic_spark, "Keep your own pace", "Your notes stay on this phone.")
                }
                1 -> {
                    Text("Your space, your voice.", style = MaterialTheme.typography.headlineSmall, color = Ink, modifier = Modifier.padding(top = 6.dp))
                    Text(
                        "There is no KLAR account. Your provider key is encrypted on this phone. When you send a message, KLAR sends that prompt and relevant learning notes directly to the provider you choose.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Soft,
                        modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                    )
                    OnboardingFeature(R.drawable.ic_base, "A calm home", "One useful next step, not a dashboard full of scores.")
                    OnboardingFeature(R.drawable.ic_menu, "Chats stay close", "Open history, start fresh, or tidy up old conversations.")
                    OnboardingFeature(R.drawable.ic_settings, "Make it yours", "Choose your guide's tone and set a gentle daily nudge.")
                }
                else -> {
                    Text("Meet your guide.", style = MaterialTheme.typography.headlineSmall, color = Ink, modifier = Modifier.padding(top = 6.dp))
                    Text("Pick an AI provider and add your own key. KLAR does not include AI usage or provider billing.", style = MaterialTheme.typography.bodyMedium, color = Soft, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                    AppField(name, { name = it }, "Your name", "What should KLAR call you?")
                    ProviderPicker(provider) { provider = it; model = it.defaultModel }
                    AppField(model, { model = it }, "Model", provider.defaultModel)
                    AppField(key, { key = it }, "Provider API key", provider.hint, secret = true)
                    Text("Your key is stored in app-private storage and encrypted with Android Keystore. Provider usage may be billed separately.", style = MaterialTheme.typography.bodySmall, color = Quiet, modifier = Modifier.padding(top = 10.dp))
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                if (page > 0) {
                    OutlinedButton(onClick = { page -= 1 }, modifier = Modifier.heightIn(min = 52.dp), shape = MaterialTheme.shapes.large) {
                        Text("Back", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Button(
                    onClick = { if (page < 2) page += 1 else onComplete(name, provider, model, key) },
                    enabled = page != 2 || key.isNotBlank(),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberBright, contentColor = Night, disabledContainerColor = Surface2, disabledContentColor = Quiet)
                ) {
                    Text(if (page < 2) "Continue" else "Start learning", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun OnboardingFeature(icon: Int, title: String, detail: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(Wine), contentAlignment = Alignment.Center) {
                Icon(painterResource(icon), contentDescription = null, tint = AmberBright, modifier = Modifier.size(21.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Ink)
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = Soft, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}

@Composable
private fun Tour(larpMode: Boolean, onDone: () -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    val titles = if (larpMode) listOf("Camp is for one good next step", "Your tales have a home", "Quests become conversation", "Your field kit keeps you in control") else listOf("Home is for one good next step", "Your chats have a home", "Learn turns into conversation", "You stay in control")
    val bodies = if (larpMode) listOf(
        "Keep a gentle eye on your German rhythm and choose a small quest when you want one.",
        "Open the menu for your questbook, use plus for a new scene, or rename and delete a tale from its three-dot menu.",
        "Every quest opens a real chat. German stays clear, and you can change the prompt before sending.",
        "The field kit holds your provider, teaching style, LARP mode, reminders, and private chat backup."
    ) else listOf(
        "Keep a gentle eye on your German rhythm and pick up a useful prompt when you want one.",
        "Open the menu for history, use plus for a new chat, or rename and delete a conversation from its three-dot menu.",
        "Every practice idea opens a real chat. Change the prompt before you send it.",
        "Settings holds your provider, teaching style, LARP mode, reminder time, and private chat backup."
    )
    Column(Modifier.fillMaxSize().background(Night).verticalScroll(rememberScrollState()).padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
            BrandIdentity(larpMode)
            Text("A QUICK TOUR", style = MaterialTheme.typography.labelSmall, color = Sage, modifier = Modifier.padding(top = 30.dp))
            LinearProgressIndicator(
                progress = (page + 1) / titles.size.toFloat(),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(4.dp).clip(CircleShape),
                color = AmberBright,
                trackColor = Surface2
            )
            Text(titles[page], style = MaterialTheme.typography.headlineMedium, color = Ink, modifier = Modifier.padding(top = 24.dp))
            Text(bodies[page], style = MaterialTheme.typography.bodyLarge, color = Soft, modifier = Modifier.padding(top = 10.dp))
            Row(Modifier.fillMaxWidth().padding(top = 26.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                if (page > 0) OutlinedButton(onClick = { page -= 1 }, modifier = Modifier.heightIn(min = 52.dp), shape = MaterialTheme.shapes.large) { Text("Back") }
                Button(onClick = { if (page == titles.lastIndex) onDone() else page += 1 }, modifier = Modifier.weight(1f).heightIn(min = 52.dp), shape = MaterialTheme.shapes.large) {
                    Text(if (page == titles.lastIndex) "Start using KLAR" else "Next", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun Home(
    settings: KlarSettings,
    store: LocalStore,
    onOpenSettings: () -> Unit,
    onContinue: () -> Unit,
    onPractice: (String) -> Unit
) {
    val sessions = store.sessions()
    val current = store.currentSession()
    val allMessages = sessions.flatMap { it.messages }
    val messages = current.messages
    val name = settings.name.ifBlank { "friend" }
    val levelName = when (settings.level.uppercase()) {
        "A1" -> "Beginner"
        "A2" -> "Elementary"
        "B1" -> "Intermediate"
        "B2" -> "Upper intermediate"
        "C1" -> "Advanced"
        "C2" -> "Proficient"
        else -> "Your level"
    }
    val storyPrompt = "Tell me a short, warm ${settings.level} German story set in a café. Keep the German simple, explain a few useful words in English, and ask one gentle question at the end."
    val conversationPrompt = "Have a relaxed ${settings.level} German conversation with me about my day. Ask one question at a time and correct only the most useful mistake."

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 18.dp)) {
        BrandHeader(settings.larpMode, onOpenSettings)
        Spacer(Modifier.height(24.dp))
        Text(greeting(name), style = MaterialTheme.typography.headlineMedium, color = Ink)
        Text(
            if (settings.larpMode) "One small quest for today." else "A small, useful German step for today.",
            style = MaterialTheme.typography.bodyLarge,
            color = Soft,
            modifier = Modifier.padding(top = 4.dp)
        )

        Card(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = Wine),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(if (settings.larpMode) "YOUR CURRENT QUEST" else "YOUR GERMAN", style = MaterialTheme.typography.labelSmall, color = Soft)
                Text(
                    "${settings.level.uppercase()} · $levelName",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Ink,
                    modifier = Modifier.padding(top = 7.dp)
                )
                Text(
                    if (settings.larpMode) "Gathering words for the road ahead" else "Building words you can actually use",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Soft,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    if (settings.larpMode) "RETURN TO THE TAVERN  →" else "CONTINUE  →",
                    style = MaterialTheme.typography.labelLarge,
                    color = Ink,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }

        Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HomeStatCard("NOTES", settings.memoryCount.toString(), Sage, Modifier.weight(1f))
            HomeStatCard("CHATS", sessions.size.toString(), Honey, Modifier.weight(1f))
            HomeStatCard("MESSAGES", allMessages.size.toString(), AmberBright, Modifier.weight(1f))
        }

        Text(
            if (settings.larpMode) "NEXT FOR YOUR QUEST" else "NEXT FOR YOU",
            style = MaterialTheme.typography.labelSmall,
            color = Sage,
            modifier = Modifier.padding(top = 26.dp, bottom = 2.dp)
        )
        HomePracticeCard(
            title = if (settings.larpMode) "A little tavern story" else "A little story",
            description = "Im Café · asking for what you need",
            action = if (settings.larpMode) "OPEN TALE" else "OPEN STORY",
            accent = AmberBright,
            onClick = { onPractice(storyPrompt) }
        )
        HomePracticeCard(
            title = if (settings.larpMode) "Talk around the campfire" else "Talk like a real person",
            description = "Easy German conversation with gentle corrections",
            action = if (settings.larpMode) "OPEN TAVERN" else "OPEN CHAT",
            accent = Sage,
            onClick = { onPractice(conversationPrompt) }
        )

        Text(
            "${messages.size} messages in this chat · ${if (store.apiKey().isNotBlank()) "${settings.provider.title} connected" else "${settings.provider.title} selected · add your key in Settings"}",
            style = MaterialTheme.typography.bodySmall,
            color = Quiet,
            modifier = Modifier.padding(top = 14.dp, bottom = 12.dp)
        )
    }
}

@Composable
private fun HomeStatCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(modifier.clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceContainer).padding(15.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Quiet, maxLines = 1, overflow = TextOverflow.Clip)
        Text(value, style = MaterialTheme.typography.titleLarge, color = accent, modifier = Modifier.padding(top = 5.dp))
    }
}

@Composable
private fun HomePracticeCard(title: String, description: String, action: String, accent: Color, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Ink)
                Text(description, style = MaterialTheme.typography.bodyMedium, color = Soft, modifier = Modifier.padding(top = 3.dp))
            }
            Text(action, style = MaterialTheme.typography.labelSmall, color = accent, textAlign = TextAlign.End, maxLines = 1)
        }
    }
}

@Composable
private fun ActivityRhythm(messages: List<StoredMessage>, modifier: Modifier = Modifier, larpMode: Boolean = false) {
    val today = remember { LocalDate.now() }
    val counts = remember(messages) {
        messages.groupingBy { message ->
            Instant.ofEpochMilli(message.time).atZone(ZoneId.systemDefault()).toLocalDate()
        }.eachCount()
    }
    val dates = remember(today) {
        val start = today.with(java.time.DayOfWeek.MONDAY).minusWeeks(3)
        (0..27).map { start.plusDays(it.toLong()) }
    }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(if (larpMode) "Your quest rhythm" else "Your little rhythm", style = MaterialTheme.typography.titleMedium, color = Ink)
            Text(if (larpMode) "Four weeks of practice. No streaks to lose." else "Four weeks of showing up. No streaks to lose.", style = MaterialTheme.typography.bodyMedium, color = Soft, modifier = Modifier.padding(top = 3.dp))
            val weekdays = listOf("M", "T", "W", "T", "F", "S", "S")
            Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    weekdays.forEach { day ->
                        Text(day, style = MaterialTheme.typography.labelMedium, color = Quiet, textAlign = TextAlign.Center, modifier = Modifier.width(22.dp))
                    }
                }
                dates.chunked(7).forEach { week ->
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        week.forEach { date ->
                            val count = counts[date] ?: 0
                            val future = date.isAfter(today)
                            val shade = when {
                                future -> Surface0
                                count == 0 -> Surface2
                                count == 1 -> Amber.copy(alpha = 0.42f)
                                count < 5 -> Amber.copy(alpha = 0.72f)
                                else -> AmberBright
                            }
                            Box(
                                Modifier.size(22.dp).clip(RoundedCornerShape(7.dp)).background(shade)
                                    .semantics {
                                        contentDescription = if (future) "Future day" else "${date.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))}: $count ${if (larpMode) "quest messages" else "messages"}"
                                    }
                            )
                        }
                    }
                }
            }
            Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Less", style = MaterialTheme.typography.labelMedium, color = Quiet)
                listOf(Surface2, Amber.copy(alpha = 0.42f), Amber.copy(alpha = 0.72f), AmberBright).forEach { shade ->
                    Box(Modifier.size(12.dp).clip(RoundedCornerShape(4.dp)).background(shade))
                }
                Text("More", style = MaterialTheme.typography.labelMedium, color = Quiet)
            }
            val activeDays = dates.count { !it.isAfter(today) && (counts[it] ?: 0) > 0 }
            Text(
                if (activeDays == 0) { if (larpMode) "Your first little quest is waiting." else "Your first little square is waiting." } else if (larpMode) "$activeDays days with a little German on your questbook." else "$activeDays days with a little German in the last four weeks.",
                style = MaterialTheme.typography.bodyMedium,
                color = Quiet,
                modifier = Modifier.padding(top = 14.dp)
            )
        }
    }
}

@Composable
private fun PracticeCard(icon: Int, title: String, body: String, accent: Color, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(Wine), contentAlignment = Alignment.Center) {
                Icon(painterResource(icon), contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Ink)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = Soft, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Chat(
    settings: KlarSettings,
    store: LocalStore,
    sessionId: String,
    revision: Int,
    seed: String?,
    onSeedConsumed: () -> Unit,
    onOpenHistory: () -> Unit,
    onNewChat: () -> Unit,
    onOpenSettings: () -> Unit,
    onDataChanged: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    var session by remember(sessionId) {
        mutableStateOf(store.sessions().firstOrNull { it.id == sessionId } ?: store.currentSession())
    }
    var draft by rememberSaveable(sessionId) { mutableStateOf("") }
    var busy by rememberSaveable(sessionId) { mutableStateOf(false) }
    var error by rememberSaveable(sessionId) { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(sessionId, revision) {
        session = store.sessions().firstOrNull { it.id == sessionId } ?: store.currentSession()
    }
    LaunchedEffect(seed, sessionId) {
        if (!seed.isNullOrBlank()) {
            draft = seed
            onSeedConsumed()
        }
    }
    LaunchedEffect(session.id, session.messages.size, busy) {
        val lastItem = session.messages.size + if (busy) 1 else 0
        if (lastItem > 0) listState.animateScrollToItem(lastItem - 1)
    }

    fun sendMessage() {
        val prompt = draft.trim()
        if (prompt.isEmpty() || busy) return
        draft = ""
        error = null
        focusManager.clearFocus()
        store.addMessages(StoredMessage("user", prompt))
        store.addMemory("Learner said: ${prompt.take(220)}")
        session = store.currentSession()
        busy = true
        onDataChanged()
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                ProviderClient().ask(
                    settings.provider,
                    settings.model,
                    store.apiKey(),
                    prompt,
                    store.memory().joinToString("\n"),
                    settings.tone,
                    settings.larpMode
                )
            }
            result.onSuccess { answer ->
                store.addMessages(StoredMessage("assistant", answer))
                session = store.currentSession()
                onDataChanged()
            }.onFailure { failure ->
                error = failure.message ?: "KLAR could not answer right now. Try again in a moment."
                session = store.currentSession()
            }
            busy = false
        }
    }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(session.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(if (settings.larpMode) "A quiet tavern for German" else "German, at your pace", style = MaterialTheme.typography.bodySmall, color = Quiet, maxLines = 1)
                }
            },
            navigationIcon = {
                IconButton(onClick = onOpenHistory, modifier = Modifier.semantics { contentDescription = if (settings.larpMode) "Open questbook" else "Open chat history" }) {
                    Icon(painterResource(R.drawable.ic_menu), contentDescription = null)
                }
            },
            actions = {
                IconButton(onClick = onNewChat, modifier = Modifier.semantics { contentDescription = if (settings.larpMode) "Start a new scene" else "Start a new chat" }) {
                    Icon(painterResource(R.drawable.ic_add), contentDescription = null, tint = AmberBright)
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.semantics { contentDescription = if (settings.larpMode) "Open the field kit" else "Open settings" }) {
                    Icon(painterResource(R.drawable.ic_settings), contentDescription = null, tint = Soft)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Night, titleContentColor = Ink)
        )
        HorizontalDivider(color = Surface2)

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 20.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (session.messages.isEmpty()) {
                item(key = "empty-chat") { EmptyChat(settings.name, settings.larpMode) { draft = it } }
            }
            items(session.messages, key = { "${session.id}-${it.time}-${it.role}" }) { message ->
                MessageBubble(message)
            }
            if (busy) {
                item(key = "typing") {
                    Row(
                        Modifier.padding(start = 4.dp, top = 3.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(Modifier.size(18.dp), color = AmberBright, strokeWidth = 2.dp)
                        Text(if (settings.larpMode) "KLAR is dreaming up a reply…" else "KLAR is thinking…", style = MaterialTheme.typography.bodyMedium, color = Soft, modifier = Modifier.padding(start = 10.dp))
                    }
                }
            }
        }

        error?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp))
        }
        ChatComposer(
            value = draft,
            onValueChange = { draft = it },
            enabled = !busy,
            onSend = { sendMessage() },
            larpMode = settings.larpMode
        )
    }
}

@Composable
private fun EmptyChat(name: String, larpMode: Boolean, onSuggestion: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 36.dp, bottom = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(74.dp).clip(RoundedCornerShape(26.dp)).background(Surface1), contentAlignment = Alignment.Center) {
            Image(painterResource(R.drawable.klar_logo_transparent), contentDescription = "KLAR spark", contentScale = ContentScale.Fit, colorFilter = ColorFilter.tint(AmberBright), modifier = Modifier.size(54.dp))
        }
        Text("Hi ${name.ifBlank { "there" }}.", style = MaterialTheme.typography.headlineMedium, color = Ink, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 16.dp))
        Text(
            if (larpMode) "Choose a small quest. We will keep every German line clear." else "What would you like to say in German today?",
            style = MaterialTheme.typography.bodyLarge,
            color = Soft,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 18.dp)
        )
        AssistChip(onClick = { onSuggestion(if (larpMode) "Start a friendly A1 German café quest. Help me order one drink with simple phrases." else "Help me order a coffee in German. Keep it A1 and ask one thing at a time.") }, label = { Text(if (larpMode) "Café quest" else "Order a coffee") }, leadingIcon = { Icon(painterResource(R.drawable.ic_spark), contentDescription = null, modifier = Modifier.size(18.dp)) })
        AssistChip(onClick = { onSuggestion(if (larpMode) "Start a lightly role-played A1 German conversation about my day. Ask one question at a time." else "Start a relaxed A1 German conversation about my day. Ask one question at a time.") }, label = { Text(if (larpMode) "Tell a tale" else "Talk about my day") }, leadingIcon = { Icon(painterResource(R.drawable.ic_chat), contentDescription = null, modifier = Modifier.size(18.dp)) })
    }
}

@Composable
private fun ChatComposer(value: String, onValueChange: (String) -> Unit, enabled: Boolean, onSend: () -> Unit, larpMode: Boolean) {
    Row(
        Modifier.fillMaxWidth().imePadding().padding(horizontal = 12.dp, vertical = 10.dp)
            .clip(MaterialTheme.shapes.extraLarge).background(MaterialTheme.colorScheme.surfaceContainer)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.extraLarge).padding(start = 8.dp, end = 8.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            placeholder = { Text(if (larpMode) "Write your next line…" else "Write in English or Deutsch…", color = Quiet) },
            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 54.dp).heightIn(max = 140.dp),
            shape = MaterialTheme.shapes.large,
            maxLines = 5,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { onSend() }),
            textStyle = MaterialTheme.typography.bodyLarge,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent,
                cursorColor = AmberBright
            )
        )
        IconButton(
            onClick = onSend,
            enabled = enabled && value.isNotBlank(),
            modifier = Modifier.padding(start = 3.dp, bottom = 3.dp).size(48.dp).clip(CircleShape).background(if (enabled && value.isNotBlank()) AmberBright else Surface2).semantics { contentDescription = if (larpMode) "Send line" else "Send message" }
        ) {
            Icon(painterResource(R.drawable.ic_send), contentDescription = null, tint = if (enabled && value.isNotBlank()) Night else Quiet)
        }
    }
}

@Composable
private fun MessageBubble(message: StoredMessage) {
    val fromUser = message.role == "user"
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (fromUser) Arrangement.End else Arrangement.Start) {
        Text(
            text = message.text,
            style = MaterialTheme.typography.bodyLarge,
            color = Ink,
            modifier = Modifier.widthIn(max = 340.dp).clip(
                RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = if (fromUser) 22.dp else 7.dp, bottomEnd = if (fromUser) 7.dp else 22.dp)
            ).background(if (fromUser) Wine else Surface1).padding(horizontal = 17.dp, vertical = 13.dp)
        )
    }
}

@Composable
private fun ChatHistoryDrawer(
    sessions: List<ChatSession>,
    selectedId: String,
    larpMode: Boolean,
    onNewChat: () -> Unit,
    onSelect: (ChatSession) -> Unit,
    onRename: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    var renameTarget by remember { mutableStateOf<ChatSession?>(null) }
    var deleteTarget by remember { mutableStateOf<ChatSession?>(null) }
    var renameText by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.klar_logo_transparent), contentDescription = null, contentScale = ContentScale.Fit, colorFilter = ColorFilter.tint(AmberBright), modifier = Modifier.size(38.dp))
            Column(Modifier.padding(start = 10.dp)) {
                Text("KLAR", style = MaterialTheme.typography.titleLarge, color = AmberBright)
                Text(if (larpMode) "Your questbook" else "Your conversations", style = MaterialTheme.typography.bodyMedium, color = Soft)
            }
        }
        FilledTonalButton(
            onClick = onNewChat,
            modifier = Modifier.fillMaxWidth().padding(top = 22.dp).heightIn(min = 54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.filledTonalButtonColors(containerColor = Wine, contentColor = Ink)
        ) {
            Icon(painterResource(R.drawable.ic_add), contentDescription = null, modifier = Modifier.size(21.dp))
            Text(if (larpMode) "New scene" else "New chat", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 10.dp))
        }
        Text(if (larpMode) "RECENT TALES" else "RECENT CHATS", style = MaterialTheme.typography.labelLarge, color = Quiet, modifier = Modifier.padding(top = 26.dp, bottom = 10.dp))
        HorizontalDivider(color = Surface2)
        if (sessions.isEmpty()) {
            Text(if (larpMode) "Your first story will appear here." else "Your first conversation will appear here.", style = MaterialTheme.typography.bodyMedium, color = Soft, modifier = Modifier.padding(vertical = 22.dp))
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(sessions, key = { it.id }) { item ->
                    ConversationRow(
                        session = item,
                        larpMode = larpMode,
                        selected = item.id == selectedId,
                        onSelect = { onSelect(item) },
                        onRename = { renameTarget = item; renameText = item.title },
                        onDelete = { deleteTarget = item }
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(if (larpMode) "Your tales stay on this phone. No KLAR account needed." else "Saved on this phone. No KLAR account needed.", style = MaterialTheme.typography.bodyMedium, color = Quiet)
    }

    renameTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            title = { Text("Give this chat a name") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it.take(80) },
                    singleLine = true,
                    label = { Text("Chat name") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(enabled = renameText.isNotBlank(), onClick = { onRename(item.id, renameText); renameTarget = null }) { Text("Save name") }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("Cancel") } }
        )
    }
    deleteTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete this conversation?") },
            text = { Text("“${item.title}” and its messages will be removed from this phone. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { onDelete(item.id); deleteTarget = null }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Keep chat") } }
        )
    }
}

@Composable
private fun ConversationRow(session: ChatSession, larpMode: Boolean, selected: Boolean, onSelect: () -> Unit, onRename: () -> Unit, onDelete: () -> Unit) {
    var menuOpen by rememberSaveable(session.id) { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(if (selected) Surface2 else Color.Transparent).clickable(onClick = onSelect).padding(start = 14.dp, end = 4.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
            Text(session.title, style = MaterialTheme.typography.bodyLarge, color = if (selected) AmberBright else Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(if (larpMode) "${session.messages.size} lines" else "${session.messages.size} messages", style = MaterialTheme.typography.bodyMedium, color = Quiet, modifier = Modifier.padding(top = 2.dp))
        }
        Box {
            IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(48.dp).semantics { contentDescription = "More actions for ${session.title}" }) {
                Icon(painterResource(R.drawable.ic_more), contentDescription = null, tint = Soft)
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("Rename") },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_edit), contentDescription = null) },
                    onClick = { menuOpen = false; onRename() }
                )
                DropdownMenuItem(
                    text = { Text("Delete") },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_delete), contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                    onClick = { menuOpen = false; onDelete() }
                )
            }
        }
    }
}

@Composable
private fun Learn(larpMode: Boolean, messages: List<StoredMessage>, onOpenSettings: () -> Unit, onPractice: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 18.dp)) {
        ScreenHeader(
            title = if (larpMode) "Questbook" else "Learn",
            subtitle = if (larpMode) "One small quest, then one useful phrase." else "A calm path from meeting a phrase to using it.",
            onSettings = onOpenSettings,
            larpMode = larpMode
        )
        Text(if (larpMode) "Your next quest" else "Your learning loop", style = MaterialTheme.typography.headlineMedium, color = Ink, modifier = Modifier.padding(top = 22.dp, bottom = 4.dp))
        Text(if (larpMode) "Meet a phrase, use it in a scene, then bring it back later." else "KLAR moves with you: meet a phrase, use it, understand it, then remember it.", style = MaterialTheme.typography.bodyLarge, color = Soft)
        Card(Modifier.fillMaxWidth().padding(top = 14.dp), shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = Surface1)) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                LearningStep("01", "Meet", "See it", AmberBright, Modifier.weight(1f))
                LearningStep("02", "Use", "Say it", Honey, Modifier.weight(1f))
                LearningStep("03", "Keep", "Recall it", Sage, Modifier.weight(1f))
            }
        }
        Text(if (larpMode) "Choose a quest" else "Choose today's mode", style = MaterialTheme.typography.titleLarge, color = Ink, modifier = Modifier.padding(top = 22.dp, bottom = 2.dp))
        PracticeCard(R.drawable.ic_spark, if (larpMode) "A story quest" else "Start with a story", if (larpMode) "Choose what happens next, in clear German." else "Meet useful language inside a memorable moment.", AmberBright) {
            onPractice(if (larpMode) "Start a playful A1 German role-play about ordering food at a market. Use clear simple sentences and let me choose the next action." else "Start a short A1 German story about ordering food. Use clear simple sentences and let me choose the next action.")
        }
        PracticeCard(R.drawable.ic_chat, if (larpMode) "Tavern talk" else "Use it in conversation", if (larpMode) "A friendly scene with natural phrases and gentle corrections." else "Say what you mean with natural phrases and kind corrections.", Honey) {
            onPractice(if (larpMode) "Have a relaxed, lightly role-played A1 German conversation with me in a tavern about my morning. Ask one question at a time and correct gently." else "Have a relaxed A1 German conversation with me about my morning. Ask one question at a time and correct gently.")
        }
        PracticeCard(R.drawable.ic_learn, if (larpMode) "Decode a phrase" else "Make it make sense", "Understand one useful pattern with examples from real life.", Sage) {
            onPractice("Explain one useful German sentence pattern in plain English, then show three natural A1 examples.")
        }
        PracticeCard(R.drawable.ic_spark, if (larpMode) "Guild word round" else "Bring it back", if (larpMode) "Call five useful words back, one at a time." else "A short recall round that brings useful words back at the right time.", AmberBright) {
            onPractice(if (larpMode) "Give me a five-word A1 German recall quest with everyday words. Ask one word at a time and explain mistakes briefly." else "Give me a five-word everyday A1 German recall practice. Ask one word at a time and explain mistakes briefly.")
        }
        Text(if (larpMode) "No points for speed. One useful phrase is a win." else "No points for speed. A small useful phrase counts.", style = MaterialTheme.typography.bodyMedium, color = Quiet, modifier = Modifier.padding(top = 18.dp, bottom = 28.dp))
    }
}

@Composable
private fun LearningStep(number: String, title: String, detail: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(number, style = MaterialTheme.typography.labelSmall, color = color)
        Text(title, style = MaterialTheme.typography.titleSmall, color = Ink, modifier = Modifier.padding(top = 4.dp))
        Text(detail, style = MaterialTheme.typography.labelSmall, color = Quiet, modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun FloatingNav(selected: Int, larpMode: Boolean, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val labels = if (larpMode) listOf("Camp", "Tavern", "Questbook") else listOf("Home", "Chat", "Learn")
    val icons = listOf(Icons.Outlined.Home, Icons.Outlined.ChatBubbleOutline, Icons.Outlined.MenuBook)
    Row(modifier, horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        labels.forEachIndexed { index, label ->
            val active = selected == index
            val width by animateDpAsState(if (active) 108.dp else 58.dp, tween(260), label = "navWidth$index")
            Box(Modifier.padding(horizontal = 3.dp).size(width = width, height = 56.dp).clip(RoundedCornerShape(28.dp)).background(if (active) Wine else Color.Transparent).clickable { onSelect(index) }, contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(imageVector = icons[index], contentDescription = label, tint = if (active) AmberBright else Quiet, modifier = Modifier.size(if (active) 22.dp else 19.dp))
                    if (active) Text(label, color = Ink, style = MaterialTheme.typography.labelSmall, maxLines = 1, modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    settings: KlarSettings,
    store: LocalStore,
    onRefresh: () -> Unit,
    onReplayTour: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var provider by remember(settings.provider) { mutableStateOf(settings.provider) }
    var model by remember(settings.model) { mutableStateOf(settings.model) }
    var key by remember { mutableStateOf("") }
    var tone by remember(settings.tone) { mutableStateOf(settings.tone) }
    var nudgeTime by remember(settings.nudgeHour, settings.nudgeMinute) {
        mutableStateOf(String.format(Locale.ROOT, "%02d:%02d", settings.nudgeHour, settings.nudgeMinute))
    }
    val parsedTime = remember(nudgeTime) {
        val parts = nudgeTime.trim().split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull()
        val minute = parts.getOrNull(1)?.toIntOrNull()
        if (parts.size == 2 && hour != null && minute != null && hour in 0..23 && minute in 0..59) hour to minute else null
    }
    var clockOpen by remember { mutableStateOf(false) }
    if (clockOpen) {
        val startHour = parsedTime?.first ?: settings.nudgeHour
        val startMinute = parsedTime?.second ?: settings.nudgeMinute
        DisposableEffect(Unit) {
            val dialog = TimePickerDialog(context, { _, hour, minute ->
                nudgeTime = String.format(Locale.ROOT, "%02d:%02d", hour, minute)
                clockOpen = false
            }, startHour, startMinute, true)
            dialog.setOnDismissListener { clockOpen = false }
            dialog.show()
            onDispose { dialog.dismiss() }
        }
    }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        store.updateNotifications(granted)
        if (granted) NotificationNudges.schedule(context, settings.nudgeHour, settings.nudgeMinute)
        else NotificationNudges.cancel(context)
        onRefresh()
        Toast.makeText(context, if (granted) if (settings.larpMode) "Daily quest is on" else "Daily nudge is on" else "Notifications are still off", Toast.LENGTH_SHORT).show()
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) writeExport(context, uri, store.exportJson())
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val result = readImport(context, uri, store)
            Toast.makeText(context, result, Toast.LENGTH_SHORT).show()
            onRefresh()
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 58.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp).semantics { contentDescription = "Back" }) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = null, tint = Ink)
            }
            Column(Modifier.weight(1f).padding(start = 6.dp)) {
                Text(if (settings.larpMode) "Field kit" else "Settings", style = MaterialTheme.typography.headlineMedium, color = Ink)
                Text(if (settings.larpMode) "Shape the way your practice feels and sounds." else "Shape the way KLAR feels and sounds.", style = MaterialTheme.typography.bodyMedium, color = Soft)
            }
        }
        Spacer(Modifier.height(14.dp))

        SettingsCard(if (settings.larpMode) "Choose your world" else "A little role-play", if (settings.larpMode) "A playful vocabulary across KLAR. German stays clear." else "The names change. German stays clear.") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(if (settings.larpMode) "LARP mode is on" else "LARP mode", style = MaterialTheme.typography.titleMedium, color = Ink)
                    Text(if (settings.larpMode) "Camp · Tavern · Questbook. Your conversations stay clear and useful." else "Turn on a playful vocabulary across your practice space.", style = MaterialTheme.typography.bodyMedium, color = Soft, modifier = Modifier.padding(top = 4.dp))
                }
                Switch(
                    checked = settings.larpMode,
                    onCheckedChange = { store.updateLarpMode(it); onRefresh() }
                )
            }
        }

        SettingsCard(if (settings.larpMode) "Daily quest" else "Daily nudge", if (settings.larpMode) "A small reminder, at a time you choose." else "A gentle reminder, at a time you choose.") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(if (settings.larpMode) "Daily quest reminder" else "Daily German nudge", style = MaterialTheme.typography.titleMedium, color = Ink)
                    Text(if (settings.larpMode) "It is scheduled on this phone. You can end the quest any time." else "It is scheduled on this phone. You can turn it off any time.", style = MaterialTheme.typography.bodyMedium, color = Soft, modifier = Modifier.padding(top = 4.dp))
                }
                Switch(
                    checked = settings.notifications,
                    onCheckedChange = { enabled ->
                        if (!enabled) {
                            store.updateNotifications(false)
                            NotificationNudges.cancel(context)
                            onRefresh()
                            Toast.makeText(context, if (settings.larpMode) "Daily quest is off" else "Daily nudge is off", Toast.LENGTH_SHORT).show()
                        } else if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            store.updateNotifications(true)
                            NotificationNudges.schedule(context, settings.nudgeHour, settings.nudgeMinute)
                            onRefresh()
                            Toast.makeText(context, if (settings.larpMode) "Daily quest is on" else "Daily nudge is on", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
            AppField(nudgeTime, { nudgeTime = it.take(5) }, if (settings.larpMode) "Quest time (24-hour)" else "Reminder time (24-hour)", "20:30")
            SecondaryButton("Choose time with clock") { clockOpen = true }
            PrimaryButton(if (settings.larpMode) "Save daily quest time" else "Save reminder time", enabled = parsedTime != null) {
                parsedTime?.let { (hour, minute) ->
                    store.updateNudgeTime(hour, minute)
                    if (settings.notifications) NotificationNudges.schedule(context, hour, minute)
                    Toast.makeText(context, if (settings.larpMode) "Daily quest time saved" else "Reminder time saved", Toast.LENGTH_SHORT).show()
                    onRefresh()
                }
            }
        }

        SettingsCard("AI provider", "Your key connects directly to the provider you choose.") {
            ProviderPicker(provider) { provider = it; model = it.defaultModel }
            AppField(model, { model = it }, "Model", provider.defaultModel)
            AppField(key, { key = it }, "Replace API key", provider.hint, secret = true)
            Text("Leave the key blank to keep the one already stored on this phone.", style = MaterialTheme.typography.bodyMedium, color = Quiet, modifier = Modifier.padding(top = 8.dp))
            PrimaryButton("Save provider", enabled = provider == settings.provider || key.isNotBlank()) {
                store.updateProvider(provider, model, key)
                key = ""
                onRefresh()
                Toast.makeText(context, "AI provider settings saved", Toast.LENGTH_SHORT).show()
            }
        }

        val toneChanged = tone.trim() != settings.tone
        SettingsCard(if (settings.larpMode) "How KLAR teaches" else "Teaching style", "Tell KLAR how you want explanations and corrections to feel.") {
            AppField(
                value = tone,
                onValueChange = { tone = it },
                label = "How should KLAR teach?",
                placeholder = "Warm, patient, concise. Correct one useful mistake at a time.",
                multiline = true
            )
            Text(
                if (toneChanged) "Unsaved changes · applies to messages you send after saving."
                else "Saved for future messages · older replies stay as they are.",
                style = MaterialTheme.typography.bodyMedium,
                color = if (toneChanged) AmberBright else Sage,
                modifier = Modifier.padding(top = 8.dp)
            )
            PrimaryButton(if (toneChanged) "Save teaching style" else "Saved", enabled = toneChanged && tone.isNotBlank()) {
                store.updateTone(tone)
                onRefresh()
                Toast.makeText(context, "Teaching style saved for future messages", Toast.LENGTH_SHORT).show()
            }
        }

        SettingsCard("Your chats and notes", "Your learning history stays in app-private storage on this phone.") {
            Text("Make a JSON backup before moving to another phone. The export includes your chats and learning notes, so keep it somewhere private.", style = MaterialTheme.typography.bodyMedium, color = Soft)
            SecondaryButton("Export all chats") { exportLauncher.launch("klar-chats.json") }
            SecondaryButton("Import a backup") { importLauncher.launch(arrayOf("application/json", "text/plain")) }
        }

        SettingsCard("Help and app guide", "Clear answers for setup, chat history, privacy, reminders, and troubleshooting.") {
            SecondaryButton("Open the KLAR field guide", icon = R.drawable.ic_arrow_forward) { openWeb(context, KLAR_GUIDE_URL) }
            SecondaryButton("Replay the app tour", icon = R.drawable.ic_spark, onClick = onReplayTour)
        }

        SettingsCard("About KLAR", "German for the life you are already living.") {
            Text("KLAR has no account system or KLAR backend. The provider you select receives the prompt and relevant learning notes only when you send a message.", style = MaterialTheme.typography.bodyMedium, color = Soft)
            Text("Website: vijayarkananduri.github.io/klar-ai", style = MaterialTheme.typography.bodyMedium, color = AmberBright, modifier = Modifier.padding(top = 10.dp))
            SecondaryButton("Visit the KLAR website", icon = R.drawable.ic_arrow_forward) { openWeb(context, KLAR_SITE_URL) }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun BrandHeader(larpMode: Boolean, onSettings: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
        BrandIdentity(larpMode, Modifier.weight(1f))
        IconButton(onClick = onSettings, modifier = Modifier.size(48.dp).semantics { contentDescription = if (larpMode) "Open the field kit" else "Open settings" }) {
            Icon(painterResource(R.drawable.ic_settings), contentDescription = null, tint = Soft)
        }
    }
}

@Composable
private fun BrandIdentity(larpMode: Boolean, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(R.drawable.klar_logo_transparent), contentDescription = "KLAR logo", contentScale = ContentScale.Fit, colorFilter = ColorFilter.tint(AmberBright), modifier = Modifier.size(40.dp))
        Column(Modifier.padding(start = 10.dp)) {
            Text("KLAR", style = MaterialTheme.typography.titleLarge, color = AmberBright)
            Text(if (larpMode) "Your pocket-sized guild" else "German, made personal", style = MaterialTheme.typography.bodySmall, color = Quiet)
        }
    }
}

@Composable
private fun ScreenHeader(title: String, subtitle: String, onSettings: () -> Unit, larpMode: Boolean = false) {
    Row(Modifier.fillMaxWidth().heightIn(min = 58.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = Ink)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Soft)
        }
        IconButton(onClick = onSettings, modifier = Modifier.size(48.dp).semantics { contentDescription = if (larpMode) "Open the field kit" else "Open settings" }) {
            Icon(painterResource(R.drawable.ic_settings), contentDescription = null, tint = Soft)
        }
    }
}

@Composable
private fun LogoCard(modifier: Modifier) {
    Image(painterResource(R.drawable.klar_logo_transparent), contentDescription = "KLAR organic spark logo", contentScale = ContentScale.Fit, colorFilter = ColorFilter.tint(AmberBright), modifier = modifier)
}

@Composable
private fun SettingsCard(title: String, detail: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = Ink)
            Text(detail, style = MaterialTheme.typography.bodyMedium, color = Soft, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))
            content()
        }
    }
}

@Composable
private fun PrimaryButton(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp).heightIn(min = 54.dp),
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary, disabledContainerColor = Surface2, disabledContentColor = Quiet)
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun SecondaryButton(label: String, icon: Int? = null, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp).heightIn(min = 52.dp),
        shape = MaterialTheme.shapes.large,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        if (icon != null) Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = if (icon != null) 10.dp else 0.dp))
    }
}

@Composable
private fun AppField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    secret: Boolean = false,
    multiline: Boolean = false
) {
    val fieldModifier = if (multiline) Modifier.fillMaxWidth().padding(top = 10.dp).heightIn(min = 112.dp) else Modifier.fillMaxWidth().padding(top = 10.dp)
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = !multiline,
        maxLines = if (multiline) 5 else 1,
        visualTransformation = if (secret) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        keyboardOptions = if (secret) KeyboardOptions(keyboardType = KeyboardType.Password) else KeyboardOptions.Default,
        modifier = fieldModifier,
        shape = MaterialTheme.shapes.small,
        textStyle = MaterialTheme.typography.bodyLarge,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AmberBright,
            unfocusedBorderColor = Quiet.copy(alpha = 0.55f),
            focusedLabelColor = AmberBright,
            cursorColor = AmberBright
        )
    )
}

@Composable
private fun ProviderPicker(selected: Provider, onSelect: (Provider) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = 54.dp),
            shape = MaterialTheme.shapes.small
        ) {
            Text("${selected.title} · ${selected.hint}", style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Provider.values().forEach { provider ->
                DropdownMenuItem(
                    text = { Text(provider.title, style = MaterialTheme.typography.bodyLarge) },
                    onClick = { onSelect(provider); expanded = false }
                )
            }
        }
    }
}

private fun greeting(name: String): String {
    val hour = java.time.LocalTime.now().hour
    val prefix = when {
        hour < 5 -> "A quiet hello"
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
    return "$prefix, ${name.ifBlank { "friend" }}"
}

private fun openWeb(context: Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
        .onFailure { Toast.makeText(context, "Could not open the KLAR guide", Toast.LENGTH_SHORT).show() }
}

private fun shareCurrentChat(context: Context, session: ChatSession) {
    val text = buildString {
        appendLine("KLAR · ${session.title}")
        appendLine()
        session.messages.forEach { message ->
            appendLine("${if (message.role == "user") "You" else "KLAR"}: ${message.text}")
            appendLine()
        }
    }
    runCatching {
        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }, "Share this chat"))
    }.onFailure { Toast.makeText(context, "Could not open a sharing app", Toast.LENGTH_SHORT).show() }
}

private fun writeExport(context: Context, uri: Uri, text: String) {
    runCatching {
        context.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) }
        Toast.makeText(context, "KLAR backup saved", Toast.LENGTH_SHORT).show()
    }.onFailure { Toast.makeText(context, "Could not export chats", Toast.LENGTH_SHORT).show() }
}

private fun readImport(context: Context, uri: Uri, store: LocalStore): String = runCatching {
    val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("The file is empty.")
    "Imported ${store.importJson(raw).getOrThrow()} conversations"
}.getOrElse { it.message ?: "Could not import chats" }
