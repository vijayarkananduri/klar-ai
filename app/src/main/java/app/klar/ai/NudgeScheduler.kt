package app.klar.ai

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private const val NUDGE_ACTION = "app.klar.ai.DAILY_NUDGE"
private const val NUDGE_CHANNEL = "klar_learning_nudges"
private const val NUDGE_ID = 1407

object NudgeScheduler {
    fun schedule(context: Context) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = PendingIntent.getBroadcast(
            context, NUDGE_ID, Intent(context, NudgeReceiver::class.java).setAction(NUDGE_ACTION),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        alarm.setInexactRepeating(AlarmManager.RTC_WAKEUP, next.timeInMillis, AlarmManager.INTERVAL_DAY, intent)
    }

    fun cancel(context: Context) {
        val alarm = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = PendingIntent.getBroadcast(
            context, NUDGE_ID, Intent(context, NudgeReceiver::class.java).setAction(NUDGE_ACTION),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarm.cancel(intent)
    }
}

class NudgeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != NUDGE_ACTION) return
        val store = LocalStore(context)
        if (!store.settings().notifications) return
        val latest = store.latestMemory().removePrefix("Learner said: ").trim().take(120)
        val sentence = if (latest.isBlank()) {
            "Say one useful German sentence today. Start with: Heute lerne ich …"
        } else {
            "Use this in a sentence today: ${latest.replace("\n", " ")}"
        }
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(NotificationChannel(NUDGE_CHANNEL, "Learning nudges", NotificationManager.IMPORTANCE_DEFAULT))
        }
        val open = PendingIntent.getActivity(
            context, NUDGE_ID, Intent(context, KlarActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        manager.notify(
            NUDGE_ID,
            NotificationCompat.Builder(context, NUDGE_CHANNEL)
                .setSmallIcon(R.drawable.ic_klar_soul)
                .setContentTitle("KLAR · one small step")
                .setContentText(sentence)
                .setStyle(NotificationCompat.BigTextStyle().bigText("Yesterday you kept a useful idea close. $sentence"))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build()
        )
    }
}
