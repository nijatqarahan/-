package com.vakitkontrol.app.data

import android.content.Context
import android.content.SharedPreferences
import com.vakitkontrol.app.alarm.Alarms
import com.vakitkontrol.app.i18n.Str
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/** Tüm uygulama durumunun tek kaynağı. Cihazda SharedPreferences içinde JSON olarak saklanır. */
object Store {
    private const val KEY = "state"
    private lateinit var app: Context
    private lateinit var sp: SharedPreferences
    private var ready = false
    private val _state = MutableStateFlow(AppState())
    val state: StateFlow<AppState> = _state.asStateFlow()

    val TYPE_COLORS: List<Long> = listOf(
        0xFF0B7A85, 0xFFD9822B, 0xFF7A5CD6, 0xFF3D9A58, 0xFFD44C6A, 0xFF3B82C4, 0xFFA8892A, 0xFF7B8794,
    )

    fun init(ctx: Context) {
        if (ready) return
        app = ctx.applicationContext
        sp = app.getSharedPreferences("vakit", Context.MODE_PRIVATE)
        val loaded = sp.getString(KEY, null)?.let { runCatching { Json.decode(it) }.getOrNull() }
        _state.value = loaded ?: initial()
        ready = true
        if (loaded == null) persist()
    }

    private fun initial(): AppState {
        val lang = if (Locale.getDefault().language == "tr") "tr" else "ug"
        val t = Str(lang)
        val ids = listOf("work", "study", "sleep", "sport", "rest")
        val types = ids.mapIndexed { i, id -> ActType(id, t.defaultTypes[i], TYPE_COLORS[i]) }
        val all = (0..6).toSet()
        val ug = lang == "ug"
        val slots = listOf(
            Slot(newId(), if (ug) "كىتاب ئوقۇش" else "Kitap okuma", 8 * 60, 10 * 60, "study", all, false, true),
            Slot(newId(), if (ug) "ئويۇن ئويناش" else "Oyun oynama", 10 * 60, 11 * 60, "rest", all, false, true),
            Slot(newId(), if (ug) "تاماق ئېتىش" else "Yemek yapma", 11 * 60, 12 * 60, "work", all, false, true),
        )
        return AppState(types = types, slots = slots, pomo = Pomo(typeId = "work"), prefs = Prefs(lang = lang))
    }

    private fun persist() {
        sp.edit().putString(KEY, Json.encode(_state.value)).apply()
    }

    fun update(f: (AppState) -> AppState) {
        val old = _state.value
        val new = f(old)
        if (new == old) return
        _state.value = new
        persist()
        if (old.slots != new.slots || old.plans != new.plans || old.tasks != new.tasks || old.pomo.running != new.pomo.running ||
            old.pomo.endsAt != new.pomo.endsAt || old.prefs.lang != new.prefs.lang
        ) Alarms.rescheduleAll(app)
    }

    // ---------- yedek ----------
    fun exportJson(): String = Json.encode(_state.value)
    fun exportCsv(): String = Json.csv(_state.value)
    fun importJson(txt: String): Boolean {
        val s = runCatching { Json.decode(txt) }.getOrNull() ?: return false
        if (s.types.isEmpty()) return false
        _state.value = s
        persist()
        Alarms.rescheduleAll(app)
        return true
    }

    // ---------- tercihler ----------
    fun setPrefs(f: (Prefs) -> Prefs) = update { it.copy(prefs = f(it.prefs)) }

    // ---------- türler ----------
    fun saveType(t: ActType) = update { s ->
        if (s.types.any { it.id == t.id }) s.copy(types = s.types.map { if (it.id == t.id) t else it })
        else s.copy(types = s.types + t)
    }

    fun deleteType(id: String) = update { s ->
        if (s.types.size <= 1) return@update s
        val first = s.types.first { it.id != id }.id
        s.copy(
            types = s.types.filter { it.id != id },
            logs = s.logs.filter { it.typeId != id },
            slots = s.slots.map { if (it.typeId == id) it.copy(typeId = first) else it },
            plans = s.plans.map { if (it.typeId == id) it.copy(typeId = first) else it },
            tasks = s.tasks.map { if (it.typeId == id) it.copy(typeId = first) else it },
            goals = s.goals.filter { it.typeId != id },
            running = if (s.running?.typeId == id) null else s.running,
            pomo = if (s.pomo.typeId == id) s.pomo.copy(typeId = first) else s.pomo,
        )
    }

    // ---------- kayıtlar ----------
    private fun AppState.withLog(typeId: String, start: Long, end: Long, note: String, src: String = ""): AppState =
        if (end - start < 1000) this else copy(logs = logs + LogEntry(newId(), typeId, start, end, note, src))

    fun saveLog(l: LogEntry) = update { s ->
        if (s.logs.any { it.id == l.id }) s.copy(logs = s.logs.map { if (it.id == l.id) l else it })
        else s.copy(logs = s.logs + l)
    }

    fun deleteLog(id: String) = update { s -> s.copy(logs = s.logs.filter { it.id != id }) }

    // ---------- sayaç ----------
    private fun AppState.stopped(now: Long): AppState {
        val r = running ?: return this
        return (if (r.paused) this else withLog(r.typeId, r.start, now, r.note)).copy(running = null)
    }

    fun startType(typeId: String, note: String = "") {
        val now = System.currentTimeMillis()
        update { it.stopped(now).copy(running = Running(typeId, now, 0L, false, note)) }
    }

    fun pauseRun() {
        val now = System.currentTimeMillis()
        update { s ->
            val r = s.running ?: return@update s
            if (r.paused) return@update s
            s.withLog(r.typeId, r.start, now, r.note).copy(running = r.copy(acc = r.acc + (now - r.start), paused = true))
        }
    }

    fun resumeRun() {
        val now = System.currentTimeMillis()
        update { s ->
            val r = s.running ?: return@update s
            if (!r.paused) s else s.copy(running = r.copy(start = now, paused = false))
        }
    }

    fun stopRun() {
        val now = System.currentTimeMillis()
        update { it.stopped(now) }
    }

    fun setRunNote(note: String) = update { s -> s.copy(running = s.running?.copy(note = note)) }

    // ---------- program dilimleri ----------
    fun saveSlot(x: Slot) = update { s ->
        if (s.slots.any { it.id == x.id }) s.copy(slots = s.slots.map { if (it.id == x.id) x else it })
        else s.copy(slots = s.slots + x)
    }

    fun deleteSlot(id: String) = update { s -> s.copy(slots = s.slots.filter { it.id != id }) }
    fun toggleSlotAlarm(id: String) = update { s ->
        s.copy(slots = s.slots.map { if (it.id == id) it.copy(alarm = !it.alarm) else it })
    }

    fun clearExamples() = update { s -> s.copy(slots = s.slots.filter { !it.ex }) }

    // ---------- planlar / hedefler / geri sayım ----------
    fun savePlan(p: Plan) = update { s ->
        if (s.plans.any { it.id == p.id }) s.copy(plans = s.plans.map { if (it.id == p.id) p else it })
        else s.copy(plans = s.plans + p)
    }

    fun deletePlan(id: String) = update { s -> s.copy(plans = s.plans.filter { it.id != id }) }
    fun togglePlan(id: String) = update { s ->
        s.copy(plans = s.plans.map { if (it.id == id) it.copy(done = !it.done) else it })
    }

    // ---------- Eisenhower görevleri ----------
    fun saveTask(x: Task) = update { s ->
        if (s.tasks.any { it.id == x.id }) s.copy(tasks = s.tasks.map { if (it.id == x.id) x else it })
        else s.copy(tasks = s.tasks + x)
    }

    fun deleteTask(id: String) = update { s -> s.copy(tasks = s.tasks.filter { it.id != id }) }
    fun toggleTask(id: String) = update { s ->
        s.copy(tasks = s.tasks.map { if (it.id == id) it.copy(done = !it.done) else it })
    }

    fun saveGoal(g: Goal) = update { s ->
        if (s.goals.any { it.id == g.id }) s.copy(goals = s.goals.map { if (it.id == g.id) g else it })
        else s.copy(goals = s.goals + g)
    }

    fun deleteGoal(id: String) = update { s -> s.copy(goals = s.goals.filter { it.id != id }) }

    fun saveCountdown(c: Countdown) = update { s ->
        if (s.countdowns.any { it.id == c.id }) s.copy(countdowns = s.countdowns.map { if (it.id == c.id) c else it })
        else s.copy(countdowns = s.countdowns + c)
    }

    fun deleteCountdown(id: String) = update { s -> s.copy(countdowns = s.countdowns.filter { it.id != id }) }

    // ---------- Pomodoro (Ürük) ----------
    fun pomoStart() {
        val now = System.currentTimeMillis()
        update { s -> s.copy(pomo = s.pomo.copy(running = true, endsAt = now + s.pomo.remainMs)) }
    }

    fun pomoPause() {
        val now = System.currentTimeMillis()
        update { s ->
            val p = s.pomo
            if (!p.running) s else s.copy(pomo = p.copy(running = false, remainMs = maxOf(0L, p.endsAt - now)))
        }
    }

    fun pomoReset() = update { s -> s.copy(pomo = s.pomo.copy(running = false, remainMs = pomoDur(s.pomo))) }

    fun pomoMode(mode: Int) = update { s ->
        s.copy(pomo = s.pomo.copy(mode = mode, running = false, remainMs = pomoDur(s.pomo, mode)))
    }

    fun pomoSkip() = update { s ->
        val p = s.pomo
        val cycle = if (p.mode == 0) p.cycle + 1 else p.cycle
        val next = if (p.mode == 0) (if (cycle % 4 == 0) 2 else 1) else 0
        s.copy(pomo = p.copy(mode = next, running = false, cycle = cycle, remainMs = pomoDur(p, next)))
    }

    fun pomoSetMinutes(mode: Int, minutes: Int) = update { s ->
        val v = minutes.coerceIn(1, 180)
        val p = when (mode) {
            0 -> s.pomo.copy(focus = v)
            1 -> s.pomo.copy(short = v)
            else -> s.pomo.copy(long = v)
        }
        s.copy(pomo = if (!p.running && p.mode == mode) p.copy(remainMs = pomoDur(p)) else p)
    }

    fun pomoSetType(id: String) = update { s -> s.copy(pomo = s.pomo.copy(typeId = id)) }

    /** Süre dolmuşsa (uygulama kapalıyken bile) odak kaydını yazar ve sonraki moda geçer. */
    fun settlePomo(now: Long) {
        val p = _state.value.pomo
        if (!p.running || now < p.endsAt) return
        update { s ->
            val q = s.pomo
            if (!q.running || now < q.endsAt) return@update s
            var st = s
            if (q.mode == 0) {
                val tid = q.typeId.ifEmpty { s.types.firstOrNull()?.id ?: "" }
                st = st.withLog(tid, q.endsAt - pomoDur(q), q.endsAt, "", "pomo")
            }
            val cycle = if (q.mode == 0) q.cycle + 1 else q.cycle
            val next = if (q.mode == 0) (if (cycle % 4 == 0) 2 else 1) else 0
            st.copy(pomo = q.copy(mode = next, running = false, cycle = cycle, remainMs = pomoDur(q, next)))
        }
    }
}
