package com.example.mentzertracker.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.mentzertracker.MainActivity
import com.example.mentzertracker.R
import com.example.mentzertracker.WorkoutViewModel
import com.example.mentzertracker.data.AppDatabase
import com.example.mentzertracker.util.MAX_UNANSWERED_REMINDERS
import com.example.mentzertracker.util.ReadyTemplate
import com.example.mentzertracker.util.readyReminderText
import java.util.Calendar

/**
 * An optional daily check at a time you choose: if your recovery is up, one notification says which
 * workout is ready. It uses an inexact alarm (no special permission), and goes quiet after a few
 * unanswered nudges until you train again, so it never turns into nagging.
 */
object ReadyReminder {
    const val ACTION_CHECK = "com.example.mentzertracker.READY_CHECK"

    private const val PREFS = "mentzer_prefs"  // same file as the ViewModel's settings
    private const val KEY_ON = "reminder_on"
    private const val KEY_HOUR = "reminder_hour"
    private const val KEY_SENT = "reminder_sent"
    private const val KEY_ANCHOR = "reminder_anchor"
    private const val CHANNEL = "ready_reminder"
    private const val NOTIF_ID = 2001
    const val DEFAULT_HOUR = 18

    private fun prefs(ctx: Context) = ctx.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isEnabled(ctx: Context) = prefs(ctx).getBoolean(KEY_ON, false)
    fun hour(ctx: Context) = prefs(ctx).getInt(KEY_HOUR, DEFAULT_HOUR)

    fun setEnabled(ctx: Context, on: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_ON, on).putInt(KEY_SENT, 0).apply()
        schedule(ctx)
    }

    fun setHour(ctx: Context, hour: Int) {
        prefs(ctx).edit().putInt(KEY_HOUR, hour.coerceIn(0, 23)).apply()
        schedule(ctx)
    }

    private fun pending(ctx: Context): PendingIntent = PendingIntent.getBroadcast(
        ctx, 77, Intent(ctx, ReadyReminderReceiver::class.java).setAction(ACTION_CHECK),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    /** (Re)schedules the next check, or cancels it if reminders are off. Safe to call any time. */
    fun schedule(ctx: Context) {
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        if (!isEnabled(ctx)) { am.cancel(pending(ctx)); return }
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour(ctx)); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 60_000L) add(Calendar.DAY_OF_YEAR, 1)
        }.timeInMillis
        try { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pending(ctx)) } catch (_: Exception) { }
    }

    /** Runs off the main thread (see the receiver). Posts at most one notification. */
    suspend fun check(ctx: Context) {
        if (!isEnabled(ctx)) return
        val db = AppDatabase.get(ctx)
        val history = db.workoutDao().getAllWithExerciseOnce()
        val lastWorkout = history.filter { !it.isWarmup }.maxOfOrNull { it.sessionDate } ?: return

        val p = prefs(ctx)
        // Training resets the "unanswered" count.
        if (p.getLong(KEY_ANCHOR, 0L) != lastWorkout) p.edit().putLong(KEY_ANCHOR, lastWorkout).putInt(KEY_SENT, 0).apply()
        if (p.getInt(KEY_SENT, 0) >= MAX_UNANSWERED_REMINDERS) return

        val tDao = db.templateDao()
        val rows = tDao.getAllTemplateExercisesOnce().groupBy { it.templateId }
        val templates = tDao.getAllTemplatesOnce().map { t ->
            ReadyTemplate(t.name, rows[t.id].orEmpty().map { it.exerciseId }.toSet())
        }
        val recovery = p.getInt("recovery_days", WorkoutViewModel.DEFAULT_RECOVERY_DAYS)
        val text = readyReminderText(history, templates, recovery, System.currentTimeMillis()) ?: return
        if (post(ctx, text)) p.edit().putInt(KEY_SENT, p.getInt(KEY_SENT, 0) + 1).apply()
    }

    private fun post(ctx: Context, text: String): Boolean {
        val nm = NotificationManagerCompat.from(ctx)
        if (!nm.areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ctx.getSystemService(NotificationManager::class.java)?.createNotificationChannel(
                NotificationChannel(CHANNEL, "Training reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "A nudge when you've recovered and a workout is ready"
                }
            )
        }
        val open = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_timer)
            .setContentTitle("Time to train")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setAutoCancel(true)
            .setContentIntent(open)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()
        return try { nm.notify(NOTIF_ID, n); true } catch (_: SecurityException) { false }
    }
}
