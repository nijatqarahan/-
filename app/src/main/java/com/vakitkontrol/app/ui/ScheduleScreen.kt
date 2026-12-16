package com.vakitkontrol.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vakitkontrol.app.data.AppState
import com.vakitkontrol.app.data.Slot
import com.vakitkontrol.app.data.Store
import com.vakitkontrol.app.data.dayIndexOf
import com.vakitkontrol.app.data.hm
import com.vakitkontrol.app.data.minuteOfDay
import com.vakitkontrol.app.data.newId
import com.vakitkontrol.app.data.todayEpochDay
import com.vakitkontrol.app.data.typeOf

class PermState(val notif: Boolean, val exact: Boolean)

@Composable
fun ScheduleScreen(st: AppState, now: Long, perm: PermState, onAskNotif: () -> Unit, onAskExact: () -> Unit) {
    val t = LocalStr.current
    val cs = MaterialTheme.colorScheme
    var editSlot by remember { mutableStateOf<Slot?>(null) }
    var newSlot by remember { mutableStateOf(false) }

    val nowMin = minuteOfDay(now)
    val di = dayIndexOf(todayEpochDay())
    val sorted = st.slots.sortedBy { it.startMin }
    val todays = sorted.filter { di in it.days }
    val current = todays.firstOrNull { nowMin >= it.startMin && nowMin < it.endMin }
    val next = todays.firstOrNull { nowMin < it.startMin }
    val focus = current ?: next
    val anyAlarm = st.slots.any { it.alarm }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // ---- İzin uyarıları ----
        if (anyAlarm && !perm.notif) PermCard(t["permNotif"], t["allow"], onAskNotif)
        if (anyAlarm && perm.notif && !perm.exact) PermCard(t["permExact"], t["allow"], onAskExact)

        // ---- Şu an / sıradaki ----
        Panel(container = cs.primaryContainer) {
            Text(
                if (focus == null) t["sched"] else if (current != null) t["nowL"] else t["nextL"],
                style = MaterialTheme.typography.labelLarge, color = cs.onPrimaryContainer,
            )
            if (focus != null) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Dot(typeColor(st.typeOf(focus.typeId)), 18.dp)
                    Column(Modifier.weight(1f)) {
                        Text(focus.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = cs.onPrimaryContainer)
                        Text(hm(focus.startMin) + "–" + hm(focus.endMin), style = MaterialTheme.typography.titleMedium, color = cs.onPrimaryContainer)
                    }
                }
            } else {
                Text(t["nothingNow"], color = cs.onPrimaryContainer)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(t["sched"], Modifier.weight(1f))
            Button({ newSlot = true }) { Icon(Icons.Rounded.Add, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp)); Text(t["newSlot"]) }
        }

        if (st.slots.isEmpty()) EmptyHint(t["noSlots"])
        if (st.slots.any { it.ex }) {
            Row(
                Modifier.fillMaxWidth().background(cs.surfaceContainerHigh, RoundedCornerShape(16.dp)).padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(t["example"], Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                TextButton({ Store.clearExamples() }) { Text(t["del"]) }
            }
        }

        sorted.forEach { s ->
            val ty = st.typeOf(s.typeId)
            val isNow = di in s.days && nowMin >= s.startMin && nowMin < s.endMin
            val shape = RoundedCornerShape(18.dp)
            Surface(
                shape = shape, color = if (isNow) cs.primaryContainer else cs.surfaceContainer,
                modifier = Modifier.fillMaxWidth().tap(shape) { editSlot = s },
            ) {
                Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(7.dp).fillMaxHeight().background(typeColor(ty)))
                    Column(Modifier.weight(1f).padding(start = 12.dp, top = 12.dp, bottom = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(hm(s.startMin) + "–" + hm(s.endMin), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            if (s.ex) Text(t["exTag"], style = MaterialTheme.typography.labelSmall, color = cs.onSurfaceVariant)
                        }
                        Text(s.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Text(
                            ty.name + " · " + if (s.days.size == 7) t["everyDay"] else s.days.sorted().joinToString(" ") { t.wd[it] },
                            style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
                        )
                    }
                    IconButton({ Store.toggleSlotAlarm(s.id) }) {
                        Icon(
                            if (s.alarm) Icons.Rounded.Notifications else Icons.Rounded.NotificationsOff, t["alarmOn"],
                            tint = if (s.alarm) cs.primary else cs.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }

    if (newSlot) SlotDialog(st, null) { newSlot = false }
    editSlot?.let { s -> SlotDialog(st, s) { editSlot = null } }
}

@Composable
private fun PermCard(text: String, button: String, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Panel(container = cs.tertiary.copy(alpha = 0.16f)) {
        Text(text, style = MaterialTheme.typography.bodyMedium)
        OutlinedButton(onClick) { Text(button) }
    }
}

@Composable
fun SlotDialog(st: AppState, slot: Slot?, onDismiss: () -> Unit) {
    val t = LocalStr.current
    val ctx = LocalContext.current
    var title by remember { mutableStateOf(slot?.title ?: "") }
    var sm by remember { mutableStateOf(slot?.startMin ?: 8 * 60) }
    var em by remember { mutableStateOf(slot?.endMin ?: 9 * 60) }
    var typeId by remember { mutableStateOf(slot?.typeId ?: st.types.first().id) }
    var days by remember { mutableStateOf(slot?.days ?: (0..6).toSet()) }
    var alarm by remember { mutableStateOf(slot?.alarm ?: true) }

    FormDialog(
        title = if (slot == null) t["newSlot"] else t["sched"],
        onDismiss = onDismiss,
        onSave = {
            when {
                title.isBlank() || days.isEmpty() -> {}
                em <= sm -> toast(ctx, t["badTime"])
                else -> {
                    Store.saveSlot(Slot(slot?.id ?: newId(), title.trim(), sm, em, typeId, days, alarm, false))
                    onDismiss()
                }
            }
        },
        onDelete = slot?.let { s -> { Store.deleteSlot(s.id); onDismiss() } },
    ) {
        OutlinedTextField(title, { title = it }, label = { Text(t["slotTitle"]) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TimeField(t["from"], sm, { sm = it }, Modifier.weight(1f))
            TimeField(t["to"], em, { em = it }, Modifier.weight(1f))
        }
        TypeChips(st.types, typeId) { typeId = it }
        Text(t["daysL"], style = MaterialTheme.typography.labelLarge)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (i in 0..6) {
                val on = i in days
                val cs = MaterialTheme.colorScheme
                Box(
                    Modifier.size(34.dp)
                        .background(if (on) cs.primary else cs.surfaceContainerHigh, CircleShape)
                        .tap(CircleShape) { days = if (on) days - i else days + i },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(t.wd[i], style = MaterialTheme.typography.labelSmall, color = if (on) cs.onPrimary else cs.onSurface, maxLines = 1)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(t["alarmOn"], Modifier.weight(1f))
            Switch(alarm, { alarm = it })
        }
    }
}
