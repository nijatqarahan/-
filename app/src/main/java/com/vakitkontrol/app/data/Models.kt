package com.vakitkontrol.app.data

import java.util.UUID

fun newId(): String = UUID.randomUUID().toString().take(8)

/** Etkinlik türü. color: 0xAARRGGBB */
data class ActType(val id: String, val name: String, val color: Long)

/** Tamamlanmış zaman kaydı (milisaniye, epoch). */
data class LogEntry(
    val id: String,
    val typeId: String,
    val start: Long,
    val end: Long,
    val note: String = "",
    val src: String = "",
)

/** Şu an çalışan sayaç. acc: önceki (duraklatılmış) parçaların toplamı. */
data class Running(val typeId: String, val start: Long, val acc: Long, val paused: Boolean, val note: String)

/** Günlük program dilimi. days: 0=Pazartesi … 6=Pazar. startMin/endMin: gün içi dakika. */
data class Slot(
    val id: String,
    val title: String,
    val startMin: Int,
    val endMin: Int,
    val typeId: String,
    val days: Set<Int>,
    val alarm: Boolean,
    val ex: Boolean = false,
)

data class Plan(
    val id: String,
    val title: String,
    val epochDay: Long,
    val timeMin: Int,
    val typeId: String,
    val done: Boolean,
    val remind: Boolean,
)

data class Goal(val id: String, val typeId: String, val weekly: Boolean, val minutes: Int)

data class Countdown(val id: String, val title: String, val epochDay: Long)

/** mode: 0=odak, 1=kısa mola, 2=uzun mola */
data class Pomo(
    val mode: Int = 0,
    val running: Boolean = false,
    val endsAt: Long = 0L,
    val remainMs: Long = 25 * 60_000L,
    val cycle: Int = 0,
    val focus: Int = 25,
    val short: Int = 5,
    val long: Int = 15,
    val typeId: String = "",
)

/** themeMode: 0=sistem, 1=açık, 2=koyu */
data class Prefs(
    val lang: String = "ug",
    val themeMode: Int = 0,
    val amoled: Boolean = false,
    val hue: Float = 187f,
    val sat: Float = 0.75f,
    /** Eisenhower: son tarihi bugünden en fazla bu kadar gün sonra olan görev "acil" sayılır. */
    val urgentDays: Int = 2,
    /** Yazı tipi kimliği (ui/Theme.kt: FontOptions) ve yazı boyutu çarpanı. */
    val font: String = "basma",
    val fontScale: Float = 1f,
)

data class AppState(
    val types: List<ActType> = emptyList(),
    val logs: List<LogEntry> = emptyList(),
    val running: Running? = null,
    val slots: List<Slot> = emptyList(),
    val plans: List<Plan> = emptyList(),
    val goals: List<Goal> = emptyList(),
    val countdowns: List<Countdown> = emptyList(),
    val pomo: Pomo = Pomo(),
    val prefs: Prefs = Prefs(),
    val tasks: List<Task> = emptyList(),
)

/**
 * Eisenhower görevi. dueDay: son tarih (epochDay) ya da null. dueMin: son saat (gün içi dakika).
 * Kutu (çeyrek) kayıtlı değildir; önem + son tarihe göre her zaman otomatik hesaplanır.
 */
data class Task(
    val id: String,
    val title: String,
    val important: Boolean,
    val dueDay: Long?,
    val dueMin: Int,
    val typeId: String,
    val done: Boolean,
    val remind: Boolean,
)

fun isUrgent(t: Task, today: Long, urgentDays: Int): Boolean {
    val d = t.dueDay ?: return false
    return d <= today + urgentDays
}

/** 1 = Hemen yap (önemli+acil), 2 = Planla (önemli), 3 = Hızla bitir/devret (acil), 4 = Sonraya bırak/ele. */
fun quadrantOf(t: Task, today: Long, urgentDays: Int): Int {
    val u = isUrgent(t, today, urgentDays)
    return when {
        t.important && u -> 1
        t.important -> 2
        u -> 3
        else -> 4
    }
}

fun pomoDur(p: Pomo, mode: Int = p.mode): Long =
    when (mode) {
        0 -> p.focus
        1 -> p.short
        else -> p.long
    } * 60_000L
