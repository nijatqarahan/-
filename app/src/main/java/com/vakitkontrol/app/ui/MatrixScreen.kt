package com.vakitkontrol.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.vakitkontrol.app.data.AppState
import com.vakitkontrol.app.data.Store
import com.vakitkontrol.app.data.Task
import com.vakitkontrol.app.data.hm
import com.vakitkontrol.app.data.newId
import com.vakitkontrol.app.data.quadrantOf
import com.vakitkontrol.app.data.todayEpochDay
import com.vakitkontrol.app.data.typeOf
import com.vakitkontrol.app.i18n.Str

/** Kutu rengi: (kap rengi, üstündeki yazı rengi). 1=kırmızımsı, 2=ana renk, 3=üçüncül, 4=nötr. */
private fun quadColors(q: Int, cs: ColorScheme): Pair<Color, Color> = when (q) {
    1 -> cs.errorContainer to cs.onErrorContainer
    2 -> cs.primaryContainer to cs.onPrimaryContainer
    3 -> cs.tertiaryContainer to cs.onTertiaryContainer
    else -> cs.surfaceContainerHigh to cs.onSurface
}

private fun dueLabel(t: Str, k: Task, today: Long): String {
    val d = k.dueDay ?: return t["noDue"]
    val diff = d - today
    val day = when {
        diff == 0L -> t["isToday"]
        diff == 1L -> t["dueTomorrow"]
        diff > 0 -> "$diff ${t["daysLeft"]}"
        else -> "${-diff} ${t["daysAgo"]}"
    }
    return if (k.dueMin >= 0) day + " · " + hm(k.dueMin) else day
}

private fun sortedTasks(list: List<Task>): List<Task> =
    list.sortedWith(compareBy<Task>({ it.dueDay ?: Long.MAX_VALUE }, { it.dueMin }))

@Composable
fun MatrixScreen(st: AppState) {
    val t = LocalStr.current
    val cs = MaterialTheme.colorScheme
    val today = todayEpochDay()
    val ud = st.prefs.urgentDays
    var edit by remember { mutableStateOf<Task?>(null) }
    var newTask by remember { mutableStateOf(false) }
    var showDone by remember { mutableStateOf(false) }

    val open = st.tasks.filter { !it.done }
    val groups = (1..4).associateWith { q -> sortedTasks(open.filter { quadrantOf(it, today, ud) == q }) }
    val done = st.tasks.filter { it.done }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(t["matrix"], Modifier.weight(1f))
                Button({ newTask = true }) {
                    Icon(Icons.Rounded.Add, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(t["newTask"])
                }
            }
            Text(t["autoSort"], style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuadTile(1, groups[1]!!.size, Modifier.weight(1f))
                QuadTile(2, groups[2]!!.size, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuadTile(3, groups[3]!!.size, Modifier.weight(1f))
                QuadTile(4, groups[4]!!.size, Modifier.weight(1f))
            }
        }

        for (q in 1..4) {
            val (bg, fg) = quadColors(q, cs)
            val list = groups[q]!!
            Panel(container = bg) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(t["q$q"], style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = fg)
                        Text(t["q${q}h"], style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.75f))
                    }
                    Text(list.size.toString(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = fg)
                }
                if (list.isEmpty()) {
                    Text(t["noTasks"], style = MaterialTheme.typography.bodyMedium, color = fg.copy(alpha = 0.7f))
                }
                list.forEach { k -> TaskRow(st, k, today, fg) { edit = k } }
            }
        }

        if (done.isNotEmpty()) {
            Panel {
                Row(
                    Modifier.fillMaxWidth().tap(RoundedCornerShape(12.dp)) { showDone = !showDone },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionTitle(t["doneTasks"] + " (" + done.size + ")", Modifier.weight(1f))
                }
                if (showDone) done.forEach { k -> TaskRow(st, k, today, cs.onSurface) { edit = k } }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (newTask) TaskDialog(st, null) { newTask = false }
    edit?.let { k -> TaskDialog(st, k) { edit = null } }
}

@Composable
private fun QuadTile(q: Int, count: Int, modifier: Modifier) {
    val t = LocalStr.current
    val (bg, fg) = quadColors(q, MaterialTheme.colorScheme)
    Column(
        modifier.background(bg, RoundedCornerShape(18.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(count.toString(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = fg)
        Text(t["q$q"], style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = fg, maxLines = 2)
        Text(t["q${q}h"], style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.75f), maxLines = 2)
    }
}

@Composable
private fun TaskRow(st: AppState, k: Task, today: Long, fg: Color, onEdit: () -> Unit) {
    val t = LocalStr.current
    Row(
        Modifier.fillMaxWidth().tap(RoundedCornerShape(12.dp), onEdit),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(k.done, { Store.toggleTask(k.id) })
        Column(Modifier.weight(1f)) {
            Text(
                k.title, fontWeight = FontWeight.Bold,
                textDecoration = if (k.done) TextDecoration.LineThrough else TextDecoration.None,
                color = if (k.done) fg.copy(alpha = 0.6f) else fg,
            )
            Text(
                dueLabel(t, k, today) + " · " + st.typeOf(k.typeId).name,
                style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.75f),
            )
        }
        if (!k.done) {
            IconButton({ Store.startType(k.typeId, k.title) }) { Icon(Icons.Rounded.PlayArrow, t["start"], tint = fg) }
        }
    }
}

/** Bugün ekranının üstünde: "Hemen yap" kutusundaki ilk görevler. Yoksa hiçbir şey çizmez. */
@Composable
fun DoNowCard(st: AppState) {
    val t = LocalStr.current
    val cs = MaterialTheme.colorScheme
    val today = todayEpochDay()
    val list = sortedTasks(st.tasks.filter { !it.done && quadrantOf(it, today, st.prefs.urgentDays) == 1 }).take(3)
    if (list.isEmpty()) return
    Panel(container = cs.errorContainer) {
        Text(t["q1"], style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = cs.onErrorContainer)
        list.forEach { k -> TaskRow(st, k, today, cs.onErrorContainer) { } }
    }
}

@Composable
fun TaskDialog(st: AppState, task: Task?, onDismiss: () -> Unit) {
    val t = LocalStr.current
    val cs = MaterialTheme.colorScheme
    val today = todayEpochDay()
    var title by remember { mutableStateOf(task?.title ?: "") }
    var important by remember { mutableStateOf(task?.important ?: false) }
    var hasDue by remember { mutableStateOf(task == null || task.dueDay != null) }
    var day by remember { mutableStateOf(task?.dueDay ?: (today + 3)) }
    var tm by remember { mutableStateOf(if (task != null && task.dueMin >= 0) task.dueMin else 18 * 60) }
    var typeId by remember { mutableStateOf(task?.typeId ?: st.types.first().id) }
    var remind by remember { mutableStateOf(task?.remind ?: true) }

    val draft = Task(task?.id ?: "", title, important, if (hasDue) day else null, tm, typeId, task?.done ?: false, remind && hasDue)
    val q = quadrantOf(draft, today, st.prefs.urgentDays)
    val (qbg, qfg) = quadColors(q, cs)

    FormDialog(
        title = if (task == null) t["newTask"] else t["matrix"],
        onDismiss = onDismiss,
        onSave = {
            if (title.isNotBlank()) {
                Store.saveTask(draft.copy(id = task?.id ?: newId(), title = title.trim()))
                onDismiss()
            }
        },
        onDelete = task?.let { k -> { Store.deleteTask(k.id); onDismiss() } },
    ) {
        OutlinedTextField(title, { title = it }, label = { Text(t["taskTitle"]) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(t["important"], Modifier.weight(1f))
            Switch(important, { important = it })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(t["hasDue"], Modifier.weight(1f))
            Switch(hasDue, { hasDue = it })
        }
        if (hasDue) {
            DateField(t["due"], day, { day = it }, Modifier.fillMaxWidth())
            TimeField(t["time"], tm, { tm = it }, Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(t["taskRemind"], Modifier.weight(1f))
                Switch(remind, { remind = it })
            }
        }
        TypeChips(st.types, typeId) { typeId = it }
        Column(Modifier.fillMaxWidth().background(qbg, RoundedCornerShape(14.dp)).padding(12.dp)) {
            Text(t["autoQ"], style = MaterialTheme.typography.labelSmall, color = qfg.copy(alpha = 0.75f))
            Text(t["q$q"], fontWeight = FontWeight.Bold, color = qfg)
        }
    }
}
