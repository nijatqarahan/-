package com.vakitkontrol.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vakitkontrol.app.data.ActType
import com.vakitkontrol.app.data.AppState
import com.vakitkontrol.app.data.LogEntry
import com.vakitkontrol.app.data.Store
import com.vakitkontrol.app.data.dayStartMs
import com.vakitkontrol.app.data.epochDayOf
import com.vakitkontrol.app.data.fmtClock
import com.vakitkontrol.app.data.hmMs
import com.vakitkontrol.app.data.minuteOfDay
import com.vakitkontrol.app.data.newId
import com.vakitkontrol.app.data.streak
import com.vakitkontrol.app.data.todayEpochDay
import com.vakitkontrol.app.data.totalMs
import com.vakitkontrol.app.data.typeOf

@Composable
fun TodayScreen(st: AppState, now: Long) {
    val t = LocalStr.current
    val cs = MaterialTheme.colorScheme
    val extra = LocalExtra.current
    var editLog by remember { mutableStateOf<LogEntry?>(null) }
    var newLog by remember { mutableStateOf(false) }
    var editType by remember { mutableStateOf<ActType?>(null) }
    var newType by remember { mutableStateOf(false) }

    val today = todayEpochDay()
    val a = dayStartMs(today)
    val b = dayStartMs(today + 1)
    val r = st.running
    val dayTotalMin = st.totalMs(a, b, null, now) / 60000

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // ---- Üst kart: çalışan sayaç ya da günün toplamı ----
        if (r != null) {
            val ty = st.typeOf(r.typeId)
            val elapsed = r.acc + if (r.paused) 0L else now - r.start
            var note by remember(r.typeId, r.acc, r.paused, r.start) { mutableStateOf(r.note) }
            Panel(container = cs.primaryContainer, modifier = Modifier.border(2.dp, extra.run, RoundedCornerShape(24.dp))) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Dot(typeColor(ty), 16.dp)
                    Text(ty.name, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = cs.onPrimaryContainer)
                    Text(
                        if (r.paused) t["paused"] else t["running"], style = MaterialTheme.typography.labelLarge,
                        color = if (r.paused) cs.onPrimaryContainer else extra.run,
                    )
                }
                Text(
                    fmtClock(elapsed), Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                    fontSize = 60.sp, fontWeight = FontWeight.Bold, color = cs.onPrimaryContainer,
                )
                OutlinedTextField(
                    value = note, onValueChange = { note = it; Store.setRunNote(it) },
                    placeholder = { Text(t["noteHint"]) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (r.paused) {
                        FilledTonalButton({ Store.resumeRun() }, Modifier.weight(1f).height(52.dp)) {
                            Icon(Icons.Rounded.PlayArrow, null); Spacer(Modifier.width(6.dp)); Text(t["resume"])
                        }
                    } else {
                        FilledTonalButton({ Store.pauseRun() }, Modifier.weight(1f).height(52.dp)) {
                            Icon(Icons.Rounded.Pause, null); Spacer(Modifier.width(6.dp)); Text(t["pause"])
                        }
                    }
                    Button(
                        { Store.stopRun() }, Modifier.weight(1f).height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = cs.tertiary, contentColor = cs.onTertiary),
                    ) { Icon(Icons.Rounded.Stop, null); Spacer(Modifier.width(6.dp)); Text(t["stop"]) }
                }
            }
        } else {
            Panel(container = cs.primaryContainer) {
                Text(t["today"], style = MaterialTheme.typography.labelLarge, color = cs.onPrimaryContainer)
                Text(
                    fmtMinutes(t, dayTotalMin), fontSize = 44.sp, fontWeight = FontWeight.Bold, color = cs.onPrimaryContainer,
                )
                val sk = st.streak(now)
                Text("$sk ${t["streak"]}", style = MaterialTheme.typography.bodyMedium, color = cs.onPrimaryContainer)
            }
        }

        // ---- Eisenhower: "Hemen yap" kutusundaki görevler ----
        DoNowCard(st)

        // ---- Türler ----
        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(t["chooseType"], Modifier.weight(1f))
            OutlinedButton({ newType = true }, contentPadding = ButtonDefaults.ButtonWithIconContentPadding) {
                Icon(Icons.Rounded.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text(t["newType"])
            }
        }
        st.types.chunked(2).forEach { rowTypes ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowTypes.forEach { ty ->
                    val isRun = r?.typeId == ty.id
                    val shape = RoundedCornerShape(20.dp)
                    Surface(
                        shape = shape, color = cs.surfaceContainer,
                        modifier = Modifier.weight(1f)
                            .then(if (isRun) Modifier.border(2.dp, extra.run, shape) else Modifier)
                            .tap(shape) { Store.startType(ty.id) },
                    ) {
                        Row(Modifier.padding(start = 14.dp, top = 6.dp, bottom = 6.dp, end = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Dot(typeColor(ty), 16.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(ty.name, fontWeight = FontWeight.Bold, maxLines = 1, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    fmtMinutes(t, st.totalMs(a, b, ty.id, now) / 60000),
                                    style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
                                )
                            }
                            IconButton({ editType = ty }) { Icon(Icons.Rounded.Edit, t["editType"], Modifier.size(18.dp), tint = cs.onSurfaceVariant) }
                        }
                    }
                }
                if (rowTypes.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // ---- Bugünün kayıtları ----
        val logs = st.logs.filter { it.end > a && it.start < b }.sortedByDescending { it.start }
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(t["logs"], Modifier.weight(1f))
                Text(t["total"] + ": " + fmtMinutes(t, dayTotalMin), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
            if (logs.isEmpty()) EmptyHint(t["noLogs"])
            logs.forEach { l ->
                val ty = st.typeOf(l.typeId)
                Row(
                    Modifier.fillMaxWidth().tap(RoundedCornerShape(12.dp)) { editLog = l }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(Modifier.width(5.dp).height(36.dp).background(typeColor(ty), RoundedCornerShape(3.dp)))
                    Column(Modifier.weight(1f)) {
                        Text(ty.name, fontWeight = FontWeight.Bold)
                        if (l.note.isNotBlank()) Text(l.note, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant, maxLines = 1)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(fmtMinutes(t, (l.end - l.start) / 60000), fontWeight = FontWeight.Bold)
                        Text(hmMs(l.start) + "–" + hmMs(l.end), style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                    }
                }
            }
            OutlinedButton({ newLog = true }, Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(t["manual"])
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (newLog) LogDialog(st, null) { newLog = false }
    editLog?.let { l -> LogDialog(st, l) { editLog = null } }
    if (newType) TypeDialog(st, null) { newType = false }
    editType?.let { ty -> TypeDialog(st, ty) { editType = null } }
}

@Composable
fun LogDialog(st: AppState, log: LogEntry?, onDismiss: () -> Unit) {
    val t = LocalStr.current
    val ctx = LocalContext.current
    val now = System.currentTimeMillis()
    var typeId by remember { mutableStateOf(log?.typeId ?: st.types.first().id) }
    var day by remember { mutableStateOf(epochDayOf(log?.start ?: now)) }
    var sm by remember { mutableStateOf(minuteOfDay(log?.start ?: (now - 30 * 60_000L))) }
    var em by remember { mutableStateOf(minuteOfDay(log?.end ?: now)) }
    var note by remember { mutableStateOf(log?.note ?: "") }

    FormDialog(
        title = if (log == null) t["manual"] else t["editLog"],
        onDismiss = onDismiss,
        onSave = {
            val s = dayStartMs(day) + sm * 60_000L
            var e = dayStartMs(day) + em * 60_000L
            if (e < s) e += 86_400_000L
            if (e == s) {
                toast(ctx, t["badTime"])
            } else {
                Store.saveLog(LogEntry(log?.id ?: newId(), typeId, s, e, note.trim(), log?.src ?: ""))
                onDismiss()
            }
        },
        onDelete = log?.let { l -> { Store.deleteLog(l.id); onDismiss() } },
    ) {
        TypeChips(st.types, typeId) { typeId = it }
        DateField(t["date"], day, { day = it }, Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TimeField(t["from"], sm, { sm = it }, Modifier.weight(1f))
            TimeField(t["to"], em, { em = it }, Modifier.weight(1f))
        }
        OutlinedTextField(note, { note = it }, label = { Text(t["note"]) }, singleLine = true, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
fun TypeDialog(st: AppState, type: ActType?, onDismiss: () -> Unit) {
    val t = LocalStr.current
    var name by remember { mutableStateOf(type?.name ?: "") }
    var color by remember { mutableStateOf(type?.color ?: Store.TYPE_COLORS[st.types.size % Store.TYPE_COLORS.size]) }
    FormDialog(
        title = if (type == null) t["newType"] else t["editType"],
        onDismiss = onDismiss,
        onSave = {
            if (name.isNotBlank()) {
                Store.saveType(ActType(type?.id ?: newId(), name.trim(), color))
                onDismiss()
            }
        },
        onDelete = if (type != null && st.types.size > 1) ({ Store.deleteType(type.id); onDismiss() }) else null,
    ) {
        OutlinedTextField(name, { name = it }, label = { Text(t["name"]) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Text(t["color"], style = MaterialTheme.typography.labelLarge)
        ColorSwatches(Store.TYPE_COLORS, color) { color = it }
        if (type != null && st.types.size > 1) {
            Text(t["delTypeWarn"], style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
