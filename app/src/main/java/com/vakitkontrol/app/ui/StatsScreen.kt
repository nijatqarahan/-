package com.vakitkontrol.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vakitkontrol.app.data.AppState
import com.vakitkontrol.app.data.Countdown
import com.vakitkontrol.app.data.Goal
import com.vakitkontrol.app.data.Store
import com.vakitkontrol.app.data.dayStartMs
import com.vakitkontrol.app.data.newId
import com.vakitkontrol.app.data.todayEpochDay
import com.vakitkontrol.app.data.totalMs
import com.vakitkontrol.app.data.typeOf
import com.vakitkontrol.app.data.weekStartDay
import java.time.LocalDate

@Composable
fun StatsScreen(st: AppState, now: Long, onExportCsv: () -> Unit) {
    val t = LocalStr.current
    val cs = MaterialTheme.colorScheme
    val extra = LocalExtra.current
    var rangeDays by remember { mutableStateOf(7) }
    var editGoal by remember { mutableStateOf<Goal?>(null) }
    var newGoal by remember { mutableStateOf(false) }
    var editCd by remember { mutableStateOf<Countdown?>(null) }
    var newCd by remember { mutableStateOf(false) }
    val today = todayEpochDay()

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // ---------- Rapor ----------
        val days = (rangeDays - 1 downTo 0).map { today - it }
        val per: List<List<Float>> = days.map { d ->
            st.types.map { ty -> st.totalMs(dayStartMs(d), dayStartMs(d + 1), ty.id, now) / 60000f }
        }
        val dayTot = per.map { it.sum() }
        val total = dayTot.sum()
        val activeDays = dayTot.count { it > 0f }

        Panel {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pill(t["d7"], rangeDays == 7, { rangeDays = 7 }, Modifier.weight(1f))
                Pill(t["d30"], rangeDays == 30, { rangeDays = 30 }, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatTile(t["total"], fmtMinutes(t, total.toLong()), Modifier.weight(1f))
                StatTile(t["avg"], fmtMinutes(t, (total / rangeDays).toLong()), Modifier.weight(1f))
                StatTile(t["active"], "$activeDays/$rangeDays", Modifier.weight(1f))
            }
            if (total <= 0f) {
                EmptyHint(t["noData"])
            } else {
                // Grafik her zaman soldan sağa çizilir
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    val maxH = (dayTot.maxOrNull() ?: 0f) / 60f
                    val yMax = kotlin.math.ceil(maxH).coerceAtLeast(1f)
                    Column {
                        Text("${yMax.toInt()} ${t["h"]}", style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                        val grid = cs.outlineVariant
                        val colors = st.types.map { Color(it.color) }
                        Canvas(Modifier.fillMaxWidth().height(180.dp)) {
                            for (i in 0..4) {
                                val y = size.height * (1f - i / 4f)
                                drawLine(grid, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                            }
                            val bw = size.width / days.size
                            per.forEachIndexed { i, row ->
                                var acc = 0f
                                row.forEachIndexed { j, m ->
                                    if (m > 0f) {
                                        val hh = m / 60f / yMax * size.height
                                        drawRect(
                                            colors[j],
                                            topLeft = Offset(i * bw + bw * 0.16f, size.height - acc - hh),
                                            size = Size(bw * 0.68f, maxOf(hh - 1f, 0.5f)),
                                        )
                                        acc += hh
                                    }
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth()) {
                            days.forEachIndexed { i, d ->
                                val show = rangeDays == 7 || i % 5 == 4 || i == 0
                                Text(
                                    if (show) LocalDate.ofEpochDay(d).dayOfMonth.toString() else "", Modifier.weight(1f),
                                    textAlign = TextAlign.Center, fontSize = 10.sp, color = cs.onSurfaceVariant, maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }

        // ---------- Türe göre ----------
        val byType = st.types.mapIndexed { j, ty -> ty to per.sumOf { it[j].toDouble() }.toFloat() }
            .filter { it.second > 0f }.sortedByDescending { it.second }
        if (byType.isNotEmpty()) {
            Panel {
                SectionTitle(t["byType"])
                byType.forEach { (ty, m) ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Dot(typeColor(ty), 12.dp)
                            Text(ty.name, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                            Text(fmtMinutes(t, m.toLong()) + " · " + (m / total * 100).toInt() + "%", style = MaterialTheme.typography.bodySmall)
                        }
                        LinearProgressIndicator(
                            progress = { m / byType.first().second },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = typeColor(ty), trackColor = cs.surfaceContainerHigh,
                        )
                    }
                }
                OutlinedButton(onExportCsv, Modifier.fillMaxWidth()) { Text(t["csv"]) }
            }
        }

        // ---------- Hedefler ----------
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(t["goals"], Modifier.weight(1f))
                Button({ newGoal = true }) { Icon(Icons.Rounded.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text(t["newGoal"]) }
            }
            if (st.goals.isEmpty()) EmptyHint(t["noGoals"])
            st.goals.forEach { g ->
                val a = if (g.weekly) weekStartDay(today) else today
                val b = if (g.weekly) a + 7 else a + 1
                val cur = st.totalMs(dayStartMs(a), dayStartMs(b), if (g.typeId == "all") null else g.typeId, now) / 60000f
                val pc = (cur / g.minutes).coerceIn(0f, 1f)
                Column(
                    Modifier.fillMaxWidth().tap(RoundedCornerShape(12.dp)) { editGoal = g }.padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (g.typeId == "all") t["allTypes"] else st.typeOf(g.typeId).name, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                        Text(if (g.weekly) t["weekly"] else t["daily"], style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                    }
                    LinearProgressIndicator(
                        progress = { pc }, modifier = Modifier.fillMaxWidth().height(10.dp),
                        color = if (pc >= 1f) extra.good else cs.primary, trackColor = cs.surfaceContainerHigh,
                    )
                    Text(
                        fmtMinutes(t, cur.toLong()) + " / " + fmtMinutes(t, g.minutes.toLong()),
                        style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
                    )
                }
            }
        }

        // ---------- Geri sayım ----------
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(t["countdown"], Modifier.weight(1f))
                Button({ newCd = true }) { Icon(Icons.Rounded.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text(t["newCd"]) }
            }
            if (st.countdowns.isEmpty()) EmptyHint(t["noCd"])
            st.countdowns.sortedBy { it.epochDay }.forEach { c ->
                val diff = (c.epochDay - today).toInt()
                val d = LocalDate.ofEpochDay(c.epochDay)
                Row(
                    Modifier.fillMaxWidth().tap(RoundedCornerShape(12.dp)) { editCd = c }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        kotlin.math.abs(diff).toString(), Modifier.width(64.dp), textAlign = TextAlign.Center,
                        fontSize = 30.sp, fontWeight = FontWeight.Bold,
                        color = if (diff < 0) cs.onSurfaceVariant else if (diff <= 7) extra.run else cs.primary,
                    )
                    Column(Modifier.weight(1f)) {
                        Text(c.title, fontWeight = FontWeight.Bold)
                        Text(
                            (if (diff == 0) t["isToday"] else if (diff > 0) t["daysLeft"] else t["daysAgo"]) + " · " +
                                d.dayOfMonth + " " + t.months[d.monthValue - 1],
                            style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (newGoal) GoalDialog(st, null) { newGoal = false }
    editGoal?.let { g -> GoalDialog(st, g) { editGoal = null } }
    if (newCd) CountdownDialog(null) { newCd = false }
    editCd?.let { c -> CountdownDialog(c) { editCd = null } }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier.background(cs.surfaceContainerHigh, RoundedCornerShape(16.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(value, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
    }
}

@Composable
fun GoalDialog(st: AppState, goal: Goal?, onDismiss: () -> Unit) {
    val t = LocalStr.current
    var typeId by remember { mutableStateOf(goal?.typeId ?: "all") }
    var weekly by remember { mutableStateOf(goal?.weekly ?: false) }
    var minutes by remember { mutableStateOf((goal?.minutes ?: 120).toString()) }
    FormDialog(
        title = if (goal == null) t["newGoal"] else t["goals"],
        onDismiss = onDismiss,
        onSave = {
            val m = minutes.toIntOrNull() ?: 0
            if (m > 0) {
                Store.saveGoal(Goal(goal?.id ?: newId(), typeId, weekly, m))
                onDismiss()
            }
        },
        onDelete = goal?.let { g -> { Store.deleteGoal(g.id); onDismiss() } },
    ) {
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Pill(t["allTypes"], typeId == "all", { typeId = "all" })
            st.types.forEach { Pill(it.name, typeId == it.id, { typeId = it.id }, dot = typeColor(it)) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill(t["daily"], !weekly, { weekly = false }, Modifier.weight(1f))
            Pill(t["weekly"], weekly, { weekly = true }, Modifier.weight(1f))
        }
        OutlinedTextField(
            minutes, { minutes = it.filter { c -> c.isDigit() }.take(5) }, label = { Text(t["goalMin"]) },
            singleLine = true, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )
    }
}

@Composable
fun CountdownDialog(cd: Countdown?, onDismiss: () -> Unit) {
    val t = LocalStr.current
    var title by remember { mutableStateOf(cd?.title ?: "") }
    var day by remember { mutableStateOf(cd?.epochDay ?: (todayEpochDay() + 7)) }
    FormDialog(
        title = if (cd == null) t["newCd"] else t["countdown"],
        onDismiss = onDismiss,
        onSave = {
            if (title.isNotBlank()) {
                Store.saveCountdown(Countdown(cd?.id ?: newId(), title.trim(), day))
                onDismiss()
            }
        },
        onDelete = cd?.let { c -> { Store.deleteCountdown(c.id); onDismiss() } },
    ) {
        OutlinedTextField(title, { title = it }, label = { Text(t["title"]) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        DateField(t["date"], day, { day = it }, Modifier.fillMaxWidth())
    }
}
