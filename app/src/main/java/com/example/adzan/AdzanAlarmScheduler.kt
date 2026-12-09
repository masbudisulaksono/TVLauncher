package com.example.adzan

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.LauncherPreferencesRepository
import com.example.data.LauncherSettings
import com.example.prayer.PrayerTimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object AdzanAlarmScheduler {

    const val ACTION_ADZAN_TRIGGER = "com.aistudio.nurboxtv.kmpzqx.ACTION_ADZAN_TRIGGER"
    const val EXTRA_PRAYER_ID = "extra_prayer_id"
    const val EXTRA_PRAYER_NAME = "extra_prayer_name"
    const val CHANNEL_ID = "nurbox_adzan_channel"
    private const val ALARM_REQUEST_CODE = 4401

    fun scheduleNextAdzan(context: Context, settings: LauncherSettings) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, AdzanAlarmReceiver::class.java)
        val pendingFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        if (!settings.adzanEnabled) {
            val cancelPending = PendingIntent.getBroadcast(context, ALARM_REQUEST_CODE, intent, pendingFlags)
            alarmManager.cancel(cancelPending)
            return
        }

        val now = System.currentTimeMillis()
        val schedule = PrayerTimeCalculator.calculateSchedule(now, settings)
        val nextEnabled = schedule.items.firstOrNull {
            it.isAdzanCapable && it.isAdzanEnabled && it.timeMillis > now
        } ?: schedule.nextPrayer?.takeIf { it.isAdzanCapable && it.isAdzanEnabled }
            ?: return

        val alarmIntent = Intent(context, AdzanAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PRAYER_ID, nextEnabled.id)
            putExtra(EXTRA_PRAYER_NAME, nextEnabled.name)
        }
        val pi = PendingIntent.getBroadcast(context, ALARM_REQUEST_CODE, alarmIntent, pendingFlags)

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextEnabled.timeMillis, pi)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, nextEnabled.timeMillis, pi)
            }
        }
    }

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Pengingat Adzan Otomatis",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifikasi saat masuk waktu sholat"
                }
                nm.createNotificationChannel(channel)
            }
        }
    }
}

class AdzanAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerId = intent.getStringExtra(AdzanAlarmScheduler.EXTRA_PRAYER_ID) ?: "sholat"
        val prayerName = intent.getStringExtra(AdzanAlarmScheduler.EXTRA_PRAYER_NAME) ?: "Sholat"

        AdzanAlarmScheduler.ensureNotificationChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(AdzanAlarmScheduler.EXTRA_PRAYER_ID, prayerId)
            putExtra(AdzanAlarmScheduler.EXTRA_PRAYER_NAME, prayerName)
        }
        val pendingFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val pi = PendingIntent.getActivity(context, 4402, openIntent, pendingFlags)

        val notification = NotificationCompat.Builder(context, AdzanAlarmScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Telah Masuk Waktu $prayerName")
            .setContentText("Ketuk untuk membuka tampilan Adzan NurBox TV")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(4403, notification)

        // Notify active launcher UI if running
        val broadcast = Intent(AdzanAlarmScheduler.ACTION_ADZAN_TRIGGER).apply {
            setPackage(context.packageName)
            putExtra(AdzanAlarmScheduler.EXTRA_PRAYER_ID, prayerId)
            putExtra(AdzanAlarmScheduler.EXTRA_PRAYER_NAME, prayerName)
        }
        context.sendBroadcast(broadcast)

        // Reschedule the following prayer
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val repo = LauncherPreferencesRepository(context.applicationContext)
                val settings = repo.settingsFlow.first()
                AdzanAlarmScheduler.scheduleNextAdzan(context.applicationContext, settings)
            }
            pendingResult.finish()
        }
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    val repo = LauncherPreferencesRepository(context.applicationContext)
                    val settings = repo.settingsFlow.first()
                    AdzanAlarmScheduler.scheduleNextAdzan(context.applicationContext, settings)
                }
                pendingResult.finish()
            }
        }
    }
}
