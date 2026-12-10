package app.klar.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KlarChat(
    settings: KlarSettings,
    store: LocalStore,
    seed: String?,
    appScope: CoroutineScope,
    onSeedConsumed: () -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val localScope = remember { kotlinx.coroutines.MainScope() }
    var session by remember { mutableStateOf(store.currentSession()) }
    var sessions by remember { mutableStateOf(store.sessions()) }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var overflow by remember { mutableStateOf(false) }
    var renameOpen by remember { mutableStateOf(false) }
    var renameText by remember { mutableStateOf("") }

    LaunchedEffect(seed) {
        if (!seed.isNullOrBlank()) input = seed
        if (!seed.isNullOrBlank()) onSeedConsumed()
    }

    fun newChat() {
        session = store.createNewSession()
        sessions = store.sessions()
        input = ""
        error = null
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                Column(Modifier.fillMaxSize().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text("KLAR", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 20.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { newChat(); localScope.launch { drawerState.close() } }) { Text("+", fontSize = 28.sp, color = MaterialTheme.colorScheme.primary) }
                    }
                    Text("YOUR CONVERSATIONS", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp, modifier = Modifier.padding(top = 24.dp, bottom = 10.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(sessions) { item ->
                            Row(Modifier.fillMaxWidth().background(if (item.id == session.id) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent, RoundedCornerShape(16.dp)).clickable {
                                store.selectSession(item.id); session = item; localScope.launch { drawerState.close() }
                            }.padding(horizontal = 14.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(item.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, maxLines = 1)
                                    Text("${item.messages.size} messages", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                                }
                                Text("⋮", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 20.sp, modifier = Modifier.clickable { store.selectSession(item.id); session = item; renameText = item.title; renameOpen = true })
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text("Your chats stay on this phone.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.padding(bottom = 8.dp))
                }
            }
        }
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { localScope.launch { drawerState.open() } }) { Text("☰", color = MaterialTheme.colorScheme.onSurface, fontSize = 22.sp) }
                Column(Modifier.weight(1f).padding(start = 4.dp)) {
                    Text(session.title, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1)
                    Text(if (settings.larpMode) "LARP MODE · IN CHARACTER" else "GERMAN LEARNING CHAT", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp, letterSpacing = .8.sp)
                }
                IconButton(onClick = { newChat() }) { Text("+", color = MaterialTheme.colorScheme.primary, fontSize = 28.sp) }
                Box {
                    IconButton(onClick = { overflow = true }) { Text("⋮", color = MaterialTheme.colorScheme.onSurface, fontSize = 24.sp) }
                    DropdownMenu(expanded = overflow, onDismissRequest = { overflow = false }) {
                        DropdownMenuItem(text = { Text("Rename chat") }, onClick = { overflow = false; renameText = session.title; renameOpen = true })
                        DropdownMenuItem(text = { Text("Delete chat") }, onClick = { overflow = false; session = store.deleteSession(session.id); sessions = store.sessions() })
                    }
                }
            }
            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = .35f))
            LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp), contentPadding = PaddingValues(vertical = 18.dp)) {
                if (session.messages.isEmpty()) item { ChatWelcome(settings.name, settings.larpMode) }
                items(session.messages) { MessageItem(it) }
                if (busy) item { SoulThinking() }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp, lineHeight = 16.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)) }
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.Bottom) {
                OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f), placeholder = { Text("Say something…") }, shape = RoundedCornerShape(24.dp), maxLines = 5)
                Button(enabled = input.isNotBlank() && !busy, onClick = {
                    val prompt = input.trim(); input = ""; busy = true; error = null
                    store.addMessages(StoredMessage("user", prompt)); store.addMemory("Learner said: ${prompt.take(220)}"); session = store.currentSession()
                    appScope.launch {
                        val learningContext = "Preferred teaching style: ${settings.tone}\nApp language: ${settings.appLanguage}\nLARP mode: ${settings.larpMode}\n${store.memory().joinToString("\n")}"
                        val result = withContext(Dispatchers.IO) { ProviderClient().ask(settings.provider, settings.model, store.apiKey(), prompt, learningContext, session.messages) }
                        result.onSuccess { answer -> store.addMessages(StoredMessage("assistant", answer)); session = store.currentSession(); sessions = store.sessions() }
                            .onFailure { error = it.message ?: "KLAR could not answer right now. Your message is saved." }
                        busy = false
                    }
                }, modifier = Modifier.padding(start = 8.dp).size(56.dp), shape = RoundedCornerShape(20.dp), contentPadding = PaddingValues(0.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) { Text("↑", fontSize = 24.sp) }
            }
        }
    }

    if (renameOpen) {
        AlertDialog(onDismissRequest = { renameOpen = false }, title = { Text("Name this conversation") }, text = { OutlinedTextField(renameText, { renameText = it }, singleLine = true, label = { Text("Chat name") }) }, confirmButton = { TextButton(onClick = { store.renameSession(session.id, renameText); session = store.currentSession(); sessions = store.sessions(); renameOpen = false }) { Text("SAVE") } }, dismissButton = { TextButton(onClick = { renameOpen = false }) { Text("CANCEL") } })
    }
}

@Composable
private fun ChatWelcome(name: String, larp: Boolean) {
    Column(Modifier.fillMaxWidth().padding(top = 70.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(if (larp) "The scene is yours." else "Hello, ${name.ifBlank { "friend" }}.", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 26.sp)
        Text(if (larp) "Give KLAR a character, a place, or a tiny problem." else "Start in English or German. KLAR will make it useful.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, lineHeight = 21.sp, modifier = Modifier.padding(14.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun MessageItem(message: StoredMessage) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = if (message.role == "user") Arrangement.End else Arrangement.Start) {
        Text(message.text, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, lineHeight = 22.sp, modifier = Modifier.widthIn(max = 420.dp).background(if (message.role == "user") MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(20.dp)).padding(15.dp))
    }
}

@Composable
private fun SoulThinking() {
    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("◌", color = MaterialTheme.colorScheme.primary, fontSize = 28.sp)
        Text(" KLAR is finding the right shape…", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp, modifier = Modifier.padding(start = 6.dp))
    }
}
