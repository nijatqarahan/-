package com.vakitkontrol.app.alarm

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.vakitkontrol.app.MainActivity
import com.vakitkontrol.app.R
import com.vakitkontrol.app.data.Store
import com.vakitkontrol.app.data.hm
import com.vakitkontrol.app.i18n.Str
import java.time.LocalDate
import java.time.ZoneId

/**
 * Tüm alarmlar AlarmManager ile kurulur; uygulama kapalıyken, telefon kilitliyken ve
 * Doze modunda bile çalışır. Telefon yeniden başlayınca BootReceiver hepsini yeniden kurar.
 */
object Alarms {
    const val CH_ALARM = "alarm_v1"
    const val CH_REMIND = "remind_v1"
    private const val PREFS = "alarm_keys"
    private const val SNOOZE_MS = 5 * 60_000L

    fun notifGranted(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun canExact(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < 31 || ctx.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    fun ensureChannels(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        val t = Str(Store.state.value.prefs.lang)
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val sound: Uri? = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val alarm = NotificationChannel(CH_ALARM, t["chAlarm"], NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(sound, attrs)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 600, 400, 600, 400, 600)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        val remind = NotificationChannel(CH_REMIND, t["chRemind"], NotificationManager.IMPORTANCE_HIGH).apply {
            enableVibration(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        nm.createNotificationChannels(listOf(alarm, remind))
    }

    // ---------- PendingIntent ----------
    private fun pending(
        ctx: Context, key: String, kind: String = "", refId: String = "", typeId: String = "",
        title: String = "", body: String = "",
    ): PendingIntent {
        val i = Intent(ctx, AlarmReceiver::class.java)
            .setAction("com.vakitkontrol.app.ALARM")
            .setData(Uri.parse("vakit://alarm/$key"))
            .putExtra("kind", kind).putExtra("refId", refId).putExtra("typeId", typeId)
            .putExtra("title", title).putExtra("body", body)
        return PendingIntent.getBroadcast(ctx, key.hashCode(), i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun cancelKey(ctx: Context, key: String) {
        ctx.getSystemService(AlarmManager::class.java).cancel(pending(ctx, key))
    }

    private fun setAt(ctx: Context, atMs: Long, pi: PendingIntent, clock: Boolean) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        try {
            if (canExact(ctx)) {
                if (clock) {
                    val show = PendingIntent.getActivity(
                        ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
                    )
                    am.setAlarmClock(AlarmManager.AlarmClockInfo(atMs, show), pi)
                } else {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMs, pi)
                }
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMs, pi)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMs, pi)
        }
    }

    /** Verilen haftanın gününe (0=Pzt) ve dakikasına göre bir sonraki tetiklenme anı. */
    private fun nextTrigger(day: Int, minute: Int, now: Long): Long {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        for (i in 0..7) {
            val d = today.plusDays(i.toLong())
            if (d.dayOfWeek.value - 1 == day) {
                val t = d.atTime(minute / 60, minute % 60).atZone(zone).toInstant().toEpochMilli()
                if (t > now + 1000) return t
            }
        }
        return now + 7 * 86_400_000L
    }

    /** Program dilimleri, planlar ve Pomodoro için tüm alarmları baştan kurar. */
    fun rescheduleAll(ctx: Context) {
        val app = ctx.applicationContext
        ensureChannels(app)
        val sp = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        sp.getStringSet("keys", emptySet())?.forEach { cancelKey(app, it) }
        val keys = HashSet<String>()
        val now = System.currentTimeMillis()
        val st = Store.state.value
        val t = Str(st.prefs.lang)

        for (s in st.slots) {
            if (!s.alarm) continue
            for (d in s.days) {
                val key = "slot:${s.id}:$d"
                val body = hm(s.startMin) + "–" + hm(s.endMin)
                val at = nextTrigger(d, s.startMin, now)
                setAt(app, at, pending(app, key, "slot", s.id, s.typeId, s.title, body), true)
                keys.add(key)
            }
        }
        for (p in st.plans) {
            if (!p.remind || p.done) continue
            val at = java.time.LocalDate.ofEpochDay(p.epochDay).atTime(p.timeMin / 60, p.timeMin % 60)
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            if (at <= now) continue
            val key = "plan:${p.id}"
            setAt(app, at, pending(app, key, "plan", p.id, p.typeId, p.title, t["remindTitle"] + " · " + hm(p.timeMin)), false)
            keys.add(key)
        }
        // Eisenhower görevleri: son tarih/saatte hatırlat (saat yoksa 09:00)
        for (k in st.tasks) {
            val day = k.dueDay ?: continue
            if (!k.remind || k.done) continue
            val min = if (k.dueMin >= 0) k.dueMin else 9 * 60
            val at = LocalDate.ofEpochDay(day).atTime(min / 60, min % 60)
                .atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            if (at <= now) continue
            val key = "task:${k.id}"
            setAt(app, at, pending(app, key, "task", k.id, k.typeId, k.title, t["taskDue"] + " · " + hm(min)), false)
            keys.add(key)
        }
        sp.edit().putStringSet("keys", keys).apply()

        val p = st.pomo
        if (p.running && p.endsAt > now) {
            val body = if (p.mode == 0) t["pomoDone"] else t["breakDone"]
            setAt(app, p.endsAt, pending(app, "pomo", "pomo", "pomo", p.typeId, t["focus"], body), false)
        } else {
            cancelKey(app, "pomo")
        }
    }

    fun snooze(ctx: Context, kind: String, refId: String, typeId: String, title: String, body: String) {
        val key = "snooze:$kind:$refId"
        setAt(ctx, System.currentTimeMillis() + SNOOZE_MS, pending(ctx, key, kind, refId, typeId, title, body), false)
    }

    // ---------- bildirim ----------
    fun show(ctx: Context, kind: String, refId: String, typeId: String, title: String, body: String) {
        ensureChannels(ctx)
        val t = Str(Store.state.value.prefs.lang)
        val nm = ctx.getSystemService(NotificationManager::class.java)
        val isAlarm = kind == "slot" || kind == "pomo"
        val nid = (kind + refId).hashCode()

        val extras = { i: Intent ->
            i.putExtra("kind", kind).putExtra("refId", refId).putExtra("typeId", typeId)
                .putExtra("title", title).putExtra("body", body).putExtra("nid", nid)
        }
        val open = PendingIntent.getActivity(
            ctx, nid, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val full = PendingIntent.getActivity(
            ctx, nid + 1, extras(Intent(ctx, AlarmActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        fun act(a: String) = PendingIntent.getBroadcast(
            ctx, (a + refId).hashCode(), extras(Intent(ctx, ActionReceiver::class.java).setAction(a)),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val b = NotificationCompat.Builder(ctx, if (isAlarm) CH_ALARM else CH_REMIND)
            .setSmallIcon(R.drawable.ic_stat_alarm)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(if (isAlarm) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(open)
            .setFullScreenIntent(full, true)
        if (kind == "slot") b.addAction(0, t["startNow"], act("START"))
        b.addAction(0, t["snooze"], act("SNOOZE"))
        b.addAction(0, t["dismiss"], act("DISMISS"))

        val n = b.build()
        if (isAlarm) n.flags = n.flags or Notification.FLAG_INSISTENT   // kapatılana kadar sesi tekrarla
        try {
            nm.notify(nid, n)
        } catch (e: SecurityException) {
            // Bildirim izni yoksa sessizce geç
        }
    }
}
