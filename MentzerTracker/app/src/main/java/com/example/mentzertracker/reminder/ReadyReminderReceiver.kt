package com.example.mentzertracker.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** Daily check alarm, plus re-arming after a reboot or an app update (alarms don't survive either). */
class ReadyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ReadyReminder.ACTION_CHECK) {
            ReadyReminder.schedule(context)
            return
        }
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try { ReadyReminder.check(context.applicationContext) }
            catch (_: Exception) { }
            finally {
                ReadyReminder.schedule(context.applicationContext)
                pending.finish()
            }
        }
    }
}
