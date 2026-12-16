package com.vakitkontrol.app.data

import org.json.JSONArray
import org.json.JSONObject

/** Hiçbir yansıma/kod üretimi kullanmadan elle JSON dönüşümü (R8 ile sorunsuz). */
object Json {
    private fun <T> List<T>.arr(f: (T) -> JSONObject): JSONArray {
        val a = JSONArray()
        for (x in this) a.put(f(x))
        return a
    }

    private fun JSONArray.objs(): List<JSONObject> = (0 until length()).map { getJSONObject(it) }

    fun encode(s: AppState): String {
        val o = JSONObject()
        o.put("v", 1)
        o.put("types", s.types.arr { JSONObject().put("id", it.id).put("name", it.name).put("color", it.color) })
        o.put("logs", s.logs.arr {
            JSONObject().put("id", it.id).put("type", it.typeId).put("start", it.start).put("end", it.end)
                .put("note", it.note).put("src", it.src)
        })
        val r = s.running
        if (r != null) {
            o.put("running", JSONObject().put("type", r.typeId).put("start", r.start).put("acc", r.acc)
                .put("paused", r.paused).put("note", r.note))
        }
        o.put("slots", s.slots.arr {
            JSONObject().put("id", it.id).put("title", it.title).put("s", it.startMin).put("e", it.endMin)
                .put("type", it.typeId).put("days", JSONArray(it.days.toList())).put("alarm", it.alarm).put("ex", it.ex)
        })
        o.put("plans", s.plans.arr {
            JSONObject().put("id", it.id).put("title", it.title).put("day", it.epochDay).put("t", it.timeMin)
                .put("type", it.typeId).put("done", it.done).put("remind", it.remind)
        })
        o.put("goals", s.goals.arr {
            JSONObject().put("id", it.id).put("type", it.typeId).put("weekly", it.weekly).put("min", it.minutes)
        })
        o.put("cds", s.countdowns.arr { JSONObject().put("id", it.id).put("title", it.title).put("day", it.epochDay) })
        o.put("tasks", s.tasks.arr {
            val j = JSONObject().put("id", it.id).put("title", it.title).put("imp", it.important).put("t", it.dueMin)
                .put("type", it.typeId).put("done", it.done).put("remind", it.remind)
            if (it.dueDay != null) j.put("day", it.dueDay)
            j
        })
        val p = s.pomo
        o.put("pomo", JSONObject().put("mode", p.mode).put("running", p.running).put("endsAt", p.endsAt)
            .put("remain", p.remainMs).put("cycle", p.cycle).put("focus", p.focus).put("short", p.short)
            .put("long", p.long).put("type", p.typeId))
        val f = s.prefs
        o.put("prefs", JSONObject().put("lang", f.lang).put("theme", f.themeMode).put("amoled", f.amoled)
            .put("hue", f.hue.toDouble()).put("sat", f.sat.toDouble()).put("urgent", f.urgentDays)
            .put("font", f.font).put("fscale", f.fontScale.toDouble()))
        return o.toString()
    }

    fun decode(txt: String): AppState {
        val o = JSONObject(txt)
        val types = o.optJSONArray("types")?.objs()?.map { ActType(it.getString("id"), it.getString("name"), it.getLong("color")) }
            ?: emptyList()
        val logs = o.optJSONArray("logs")?.objs()?.map {
            LogEntry(it.getString("id"), it.getString("type"), it.getLong("start"), it.getLong("end"),
                it.optString("note", ""), it.optString("src", ""))
        } ?: emptyList()
        val running = o.optJSONObject("running")?.let {
            Running(it.getString("type"), it.getLong("start"), it.optLong("acc", 0L), it.optBoolean("paused", false),
                it.optString("note", ""))
        }
        val slots = o.optJSONArray("slots")?.objs()?.map {
            val d = it.optJSONArray("days")
            val days = if (d == null) emptySet() else (0 until d.length()).map { i -> d.getInt(i) }.toSet()
            Slot(it.getString("id"), it.getString("title"), it.getInt("s"), it.getInt("e"), it.getString("type"),
                days, it.optBoolean("alarm", false), it.optBoolean("ex", false))
        } ?: emptyList()
        val plans = o.optJSONArray("plans")?.objs()?.map {
            Plan(it.getString("id"), it.getString("title"), it.getLong("day"), it.optInt("t", 540),
                it.getString("type"), it.optBoolean("done", false), it.optBoolean("remind", true))
        } ?: emptyList()
        val goals = o.optJSONArray("goals")?.objs()?.map {
            Goal(it.getString("id"), it.getString("type"), it.optBoolean("weekly", false), it.optInt("min", 60))
        } ?: emptyList()
        val cds = o.optJSONArray("cds")?.objs()?.map { Countdown(it.getString("id"), it.getString("title"), it.getLong("day")) }
            ?: emptyList()
        val pomo = o.optJSONObject("pomo")?.let {
            Pomo(it.optInt("mode", 0), it.optBoolean("running", false), it.optLong("endsAt", 0L),
                it.optLong("remain", 25 * 60_000L), it.optInt("cycle", 0), it.optInt("focus", 25),
                it.optInt("short", 5), it.optInt("long", 15), it.optString("type", ""))
        } ?: Pomo()
        val prefs = o.optJSONObject("prefs")?.let {
            Prefs(it.optString("lang", "ug"), it.optInt("theme", 0), it.optBoolean("amoled", false),
                it.optDouble("hue", 187.0).toFloat(), it.optDouble("sat", 0.75).toFloat(), it.optInt("urgent", 2),
                it.optString("font", "basma"), it.optDouble("fscale", 1.0).toFloat().coerceIn(0.8f, 1.4f))
        } ?: Prefs()
        val tasks = o.optJSONArray("tasks")?.objs()?.map {
            Task(it.getString("id"), it.getString("title"), it.optBoolean("imp", false),
                if (it.has("day")) it.getLong("day") else null, it.optInt("t", 18 * 60),
                it.optString("type", ""), it.optBoolean("done", false), it.optBoolean("remind", true))
        } ?: emptyList()
        return AppState(types, logs, running, slots, plans, goals, cds, pomo, prefs, tasks)
    }

    fun csv(s: AppState): String {
        val sb = StringBuilder("﻿date,start,end,minutes,type,note\r\n")
        fun q(x: String) = "\"" + x.replace("\"", "\"\"") + "\""
        for (l in s.logs.sortedBy { it.start }) {
            val d = java.time.LocalDate.ofEpochDay(epochDayOf(l.start)).toString()
            sb.append(d).append(',').append(hmMs(l.start)).append(',').append(hmMs(l.end)).append(',')
                .append((l.end - l.start) / 60000).append(',').append(q(s.typeOf(l.typeId).name)).append(',')
                .append(q(l.note)).append("\r\n")
        }
        return sb.toString()
    }
}
