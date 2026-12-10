package app.klar.ai

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver as SystemBroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.time.ZonedDateTime

private const val NUDGE_CHANNEL = "klar_daily_nudge"
private const val NUDGE_ID = 4102
private const val NUDGE_REQUEST = 4103

object NotificationNudges {
    const val ACTION_NUDGE = "app.klar.ai.ACTION_DAILY_NUDGE"

    fun schedule(context: Context, hour: Int, minute: Int) {
        if (!allowed(context)) return
        createChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = ZonedDateTime.now()
        var next = now.withHour(hour.coerceIn(0, 23)).withMinute(minute.coerceIn(0, 59)).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val pendingIntent = reminderIntent(context)
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            next.toInstant().toEpochMilli(),
            pendingIntent
        )
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(reminderIntent(context))
    }

    internal fun onReceive(context: Context, action: String?) {
        val prefs = context.getSharedPreferences("klar_local", Context.MODE_PRIVATE)
        if (action == Intent.ACTION_BOOT_COMPLETED) {
            if (prefs.getBoolean("notifications", false)) {
                schedule(context, prefs.getInt("nudge_hour", 20), prefs.getInt("nudge_minute", 0))
            }
            return
        }
        if (action != ACTION_NUDGE || !prefs.getBoolean("notifications", false) || !allowed(context)) return
        createChannel(context)
        val larpMode = prefs.getBoolean("larp_mode", false)
        val openApp = PendingIntent.getActivity(
            context,
            NUDGE_REQUEST,
            Intent(context, KlarActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, NUDGE_CHANNEL)
            .setSmallIcon(R.drawable.ic_klar_soul)
            .setContentTitle(if (larpMode) "A small quest awaits" else "A small German moment")
            .setContentText(if (larpMode) "Visit your Base for one easy step." else "Open KLAR for one easy German step.")
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(NUDGE_ID, notification) }
        schedule(context, prefs.getInt("nudge_hour", 20), prefs.getInt("nudge_minute", 0))
    }

    private fun allowed(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return false
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(NUDGE_CHANNEL, "Daily German nudges", NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = "A reminder to spend a small moment with German in KLAR." }
            manager.createNotificationChannel(channel)
        }
    }

    private fun reminderIntent(context: Context): PendingIntent = PendingIntent.getBroadcast(
        context,
        NUDGE_REQUEST,
        Intent(context, NudgeReceiver::class.java).setAction(ACTION_NUDGE),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

class NudgeReceiver : SystemBroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        NotificationNudges.onReceive(context, intent?.action)
    }
}
