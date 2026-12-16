package com.vakitkontrol.app.data

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private fun zone(): ZoneId = ZoneId.systemDefault()

fun todayEpochDay(): Long = LocalDate.now(zone()).toEpochDay()

fun dayStartMs(epochDay: Long): Long =
    LocalDate.ofEpochDay(epochDay).atStartOfDay(zone()).toInstant().toEpochMilli()

fun epochDayOf(ms: Long): Long =
    Instant.ofEpochMilli(ms).atZone(zone()).toLocalDate().toEpochDay()

fun minuteOfDay(ms: Long): Int {
    val t = Instant.ofEpochMilli(ms).atZone(zone())
    return t.hour * 60 + t.minute
}

/** Verilen günün haftasının Pazartesi günü. */
fun weekStartDay(epochDay: Long): Long =
    epochDay - (LocalDate.ofEpochDay(epochDay).dayOfWeek.value - 1)

/** 0=Pazartesi … 6=Pazar */
fun dayIndexOf(epochDay: Long): Int = LocalDate.ofEpochDay(epochDay).dayOfWeek.value - 1

fun overlapMs(s: Long, e: Long, a: Long, b: Long): Long = maxOf(0L, minOf(e, b) - maxOf(s, a))

fun p2(n: Int): String = n.toString().padStart(2, '0')

fun hm(minuteOfDay: Int): String = p2(minuteOfDay / 60) + ":" + p2(minuteOfDay % 60)

fun hmMs(ms: Long): String = hm(minuteOfDay(ms))

fun fmtClock(ms: Long): String {
    val s = (ms / 1000).coerceAtLeast(0)
    return if (s >= 3600) "${s / 3600}:${p2(((s % 3600) / 60).toInt())}:${p2((s % 60).toInt())}"
    else "${p2((s / 60).toInt())}:${p2((s % 60).toInt())}"
}

fun AppState.typeOf(id: String): ActType =
    types.firstOrNull { it.id == id } ?: types.firstOrNull() ?: ActType(id, "?", 0xFF7B8794)

/** typeId == null → tüm türler. Çalışan sayaç da dahil. */
fun AppState.totalMs(a: Long, b: Long, typeId: String?, now: Long): Long {
    var sum = 0L
    for (l in logs) if (typeId == null || l.typeId == typeId) sum += overlapMs(l.start, l.end, a, b)
    val r = running
    if (r != null && !r.paused && (typeId == null || r.typeId == typeId)) sum += overlapMs(r.start, now, a, b)
    return sum
}

fun AppState.streak(now: Long): Int {
    val days = HashSet<Long>()
    for (l in logs) {
        var d = epochDayOf(l.start)
        val last = epochDayOf(l.end)
        while (d <= last) { days.add(d); d++ }
    }
    var d = epochDayOf(now)
    if (!days.contains(d)) d -= 1
    var n = 0
    while (days.contains(d)) { n++; d-- }
    return n
}
