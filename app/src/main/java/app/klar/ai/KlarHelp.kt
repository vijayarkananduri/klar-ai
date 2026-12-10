package app.klar.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LearningHeatmap(store: LocalStore) {
    val active = store.activeDays(System.currentTimeMillis() - 28L * 24L * 60L * 60L * 1000L)
    Column(Modifier.fillMaxWidth().padding(top = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("YOUR RHYTHM", color = Olive, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.3.sp, modifier = Modifier.weight(1f))
            Text("last 28 days", color = Muted, fontFamily = Body, fontSize = 10.sp)
        }
        Column(Modifier.padding(top = 9.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(4) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(7) { column ->
                        val day = row * 7 + column
                        val calendar = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, -(27 - day)) }
                        val color = if (dayKey(calendar.timeInMillis) in active) Amber else Surface
                        Box(Modifier.weight(1f).size(18.dp).background(color, RoundedCornerShape(5.dp)))
                    }
                }
            }
        }
    }
}

@Composable
fun HelpPage(onBack: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(20.dp)) {
        Text("KLAR GUIDE", color = Amber, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.6.sp, modifier = Modifier.clickable { onBack() })
        Text("A friend with a memory", color = Ink, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 35.sp, modifier = Modifier.padding(top = 15.dp))
        Text("KLAR is built for the moment between wanting to learn and knowing what to do next.", color = Muted, fontFamily = Body, fontSize = 14.sp, lineHeight = 21.sp, modifier = Modifier.padding(top = 8.dp, bottom = 22.dp))
        HelpBlock("THE RHYTHM", "Home gives you one useful step. Learn gives you different doors into practice. Chat keeps the conversation alive.")
        HelpBlock("THE SOUL", "The soul is KLAR’s quiet centre. It is not a mascot or a badge. It marks the moments where a thought becomes something you can use.")
        HelpBlock("THE NUDGE", "If Daily nudges is on, KLAR uses recent on-device learning memory to create one short sentence at 9:00. Nothing leaves the phone for the notification.")
        HelpBlock("THE LIMIT", "When a provider limit is reached, your message stays saved. KLAR explains what happened and points you to quota, retry, or provider settings.")
        HelpBlock("YOUR DATA", "Keys are protected with Android Keystore. Chats, memory, rhythm, and nudges remain local. KLAR has no account or KLAR backend.")
        Text("BACK TO MORE", color = Amber, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.2.sp, modifier = Modifier.padding(top = 18.dp).clickable { onBack() })
    }
}

@Composable
private fun HelpBlock(title: String, body: String) {
    Column(Modifier.fillMaxWidth().padding(bottom = 17.dp)) {
        Text(title, color = Gold, fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = 1.4.sp)
        Text(body, color = Ink, fontFamily = Body, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.padding(top = 5.dp))
    }
}

private fun dayKey(time: Long): String = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date(time))

private val Ink = Color(0xFFF5F0E8)
private val Muted = Color(0xFFB4B8A8)
private val Surface = Color(0xFF121713)
private val Amber = Color(0xFFF0A044)
private val Gold = Color(0xFFD9B34A)
private val Olive = Color(0xFF89945B)
private val Display = FontFamily(androidx.compose.ui.text.font.Font(app.klar.ai.R.font.space_grotesk))
private val Body = FontFamily(androidx.compose.ui.text.font.Font(app.klar.ai.R.font.inter))
