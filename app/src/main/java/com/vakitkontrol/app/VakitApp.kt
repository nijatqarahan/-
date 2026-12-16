package com.vakitkontrol.app

import android.app.Application
import com.vakitkontrol.app.alarm.Alarms
import com.vakitkontrol.app.data.Store

class VakitApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Store.init(this)
        Alarms.ensureChannels(this)
    }
}
