package com.vakitkontrol.app.alarm

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.vakitkontrol.app.data.Store

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Store.init(context)
        val kind = intent.getStringExtra("kind") ?: return
        val refId = intent.getStringExtra("refId") ?: ""
        val typeId = intent.getStringExtra("typeId") ?: ""
        val title = intent.getStringExtra("title") ?: ""
        val body = intent.getStringExtra("body") ?: ""
        Alarms.show(context, kind, refId, typeId, title, body)
        if (kind == "pomo") Store.settlePomo(System.currentTimeMillis())
        // Haftalık tekrar eden program alarmları için bir sonraki tetiklenmeyi kur
        Alarms.rescheduleAll(context)
    }
}

/** Bildirimdeki "Şimdi başla", "5 dk ertele", "Kapat" düğmeleri. */
class ActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Store.init(context)
        handle(context, intent.action ?: "", intent)
    }

    companion object {
        fun handle(ctx: Context, action: String, src: Intent) {
            val kind = src.getStringExtra("kind") ?: ""
            val refId = src.getStringExtra("refId") ?: ""
            val typeId = src.getStringExtra("typeId") ?: ""
            val title = src.getStringExtra("title") ?: ""
            val body = src.getStringExtra("body") ?: ""
            val nid = src.getIntExtra("nid", 0)
            when (action) {
                "START" -> Store.startType(typeId, title)
                "SNOOZE" -> Alarms.snooze(ctx, kind, refId, typeId, title, body)
            }
            ctx.getSystemService(NotificationManager::class.java).cancel(nid)
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Store.init(context)
        Alarms.rescheduleAll(context)
        Store.settlePomo(System.currentTimeMillis())
    }
}
