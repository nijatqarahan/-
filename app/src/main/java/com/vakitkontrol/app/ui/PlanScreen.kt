package com.vakitkontrol.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.vakitkontrol.app.data.AppState
import com.vakitkontrol.app.data.Plan
import com.vakitkontrol.app.data.Store
import com.vakitkontrol.app.data.hm
import com.vakitkontrol.app.data.newId
import com.vakitkontrol.app.data.todayEpochDay
import com.vakitkontrol.app.data.typeOf
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanScreen(st: AppState) {
    val t = LocalStr.current
    var page by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            listOf(t["matrix"], t["calendar"]).forEachIndexed { i, label ->
                SegmentedButton(
                    selected = page == i, onClick = { page = i },
                    shape = SegmentedButtonDefaults.itemShape(index = i, count = 2),
                ) { Text(label, maxLines = 1) }
            }
        }
        if (page == 0) MatrixScreen(st) else CalendarScreen(st)
    }
}

@Composable
fun CalendarScreen(st: AppState) {
    val t = LocalStr.current
    val cs = MaterialTheme.colorScheme
    val today = todayEpochDay()
    var month by remember { mutableStateOf(YearMonth.now()) }
    var sel by remember { mutableStateOf(today) }
    var editPlan by remember { mutableStateOf<Plan?>(null) }
    var newPlan by remember { mutableStateOf(false) }

    val byDay = st.plans.groupBy { it.epochDay }
    val first = month.atDay(1)
    val lead = first.dayOfWeek.value - 1
    val gridStart = first.minusDays(lead.toLong())
    val overdue = st.plans.count { !it.done && it.epochDay < today }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton({ month = month.minusMonths(1) }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, null) }
                Text(
                    t.months[month.monthValue - 1] + " " + month.year, Modifier.weight(1f), textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                )
                IconButton({ month = month.plusMonths(1) }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null) }
            }
            Row(Modifier.fillMaxWidth()) {
                t.wd.forEach {
                    Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant)
                }
            }
            for (w in 0 until 6) {
                Row(Modifier.fillMaxWidth()) {
                    for (d in 0 until 7) {
                        val date: LocalDate = gridStart.plusDays((w * 7 + d).toLong())
                        val ed = date.toEpochDay()
                        val isSel = ed == sel
                        val inMonth = date.monthValue == month.monthValue
                        val n = byDay[ed]?.size ?: 0
                        Column(
                            Modifier.weight(1f).aspectRatio(1f).padding(2.dp)
                                .background(if (isSel) cs.primary else androidx.compose.ui.graphics.Color.Transparent, CircleShape)
                                .then(if (ed == today && !isSel) Modifier.border(1.5.dp, cs.primary, CircleShape) else Modifier)
                                .tap(CircleShape) { sel = ed },
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                        ) {
                            Text(
                                date.dayOfMonth.toString(), style = MaterialTheme.typography.bodyMedium,
                                color = if (isSel) cs.onPrimary else if (inMonth) cs.onSurface else cs.onSurfaceVariant.copy(alpha = 0.5f),
                                fontWeight = if (ed == today) FontWeight.Bold else FontWeight.Normal,
                            )
                            Row(Modifier.height(6.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                repeat(minOf(n, 3)) {
                                    Box(Modifier.size(4.dp).background(if (isSel) cs.onPrimary else LocalExtra.current.run, CircleShape))
                                }
                            }
                        }
                    }
                }
            }
        }

        val d = LocalDate.ofEpochDay(sel)
        val list = (byDay[sel] ?: emptyList()).sortedBy { it.timeMin }
        Panel {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle(d.dayOfMonth.toString() + " " + t.months[d.monthValue - 1], Modifier.weight(1f))
                if (overdue > 0) Text(t["overdue"] + ": " + overdue, style = MaterialTheme.typography.labelMedium, color = LocalExtra.current.run)
                Spacer(Modifier.width(8.dp))
                Button({ newPlan = true }) { Icon(Icons.Rounded.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text(t["newPlan"]) }
            }
            if (list.isEmpty()) EmptyHint(t["noPlans"])
            list.forEach { p ->
                Row(
                    Modifier.fillMaxWidth().tap(RoundedCornerShape(12.dp)) { editPlan = p },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(p.done, { Store.togglePlan(p.id) })
                    Column(Modifier.weight(1f)) {
                        Text(
                            p.title, fontWeight = FontWeight.Bold,
                            textDecoration = if (p.done) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (p.done) cs.onSurfaceVariant else cs.onSurface,
                        )
                        Text(
                            hm(p.timeMin) + " · " + st.typeOf(p.typeId).name,
                            style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (newPlan) PlanDialog(st, null, sel) { newPlan = false }
    editPlan?.let { p -> PlanDialog(st, p, p.epochDay) { editPlan = null } }
}

@Composable
fun PlanDialog(st: AppState, plan: Plan?, defaultDay: Long, onDismiss: () -> Unit) {
    val t = LocalStr.current
    var title by remember { mutableStateOf(plan?.title ?: "") }
    var day by remember { mutableStateOf(plan?.epochDay ?: defaultDay) }
    var tm by remember { mutableStateOf(plan?.timeMin ?: 9 * 60) }
    var typeId by remember { mutableStateOf(plan?.typeId ?: st.types.first().id) }
    var remind by remember { mutableStateOf(plan?.remind ?: true) }
    FormDialog(
        title = if (plan == null) t["newPlan"] else t["plan"],
        onDismiss = onDismiss,
        onSave = {
            if (title.isNotBlank()) {
                Store.savePlan(Plan(plan?.id ?: newId(), title.trim(), day, tm, typeId, plan?.done ?: false, remind))
                onDismiss()
            }
        },
        onDelete = plan?.let { p -> { Store.deletePlan(p.id); onDismiss() } },
    ) {
        OutlinedTextField(title, { title = it }, label = { Text(t["title"]) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        DateField(t["date"], day, { day = it }, Modifier.fillMaxWidth())
        TimeField(t["time"], tm, { tm = it }, Modifier.fillMaxWidth())
        TypeChips(st.types, typeId) { typeId = it }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(t["remind"], Modifier.weight(1f))
            Switch(remind, { remind = it })
        }
    }
}
