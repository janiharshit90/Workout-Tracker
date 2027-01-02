package com.example.mentzertracker

import android.app.Application
import com.example.mentzertracker.billing.ProAccess
import com.example.mentzertracker.reminder.ReadyReminder
import com.example.mentzertracker.timer.RestTimer
import com.example.mentzertracker.util.CrashLog

class MentzerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashLog.install(this)
        RestTimer.init(this)
        ProAccess.init(this)
        ReadyReminder.schedule(this)
    }
}
