package com.vakitkontrol.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vakitkontrol.app.data.AppState
import com.vakitkontrol.app.data.Store
import com.vakitkontrol.app.data.dayStartMs
import com.vakitkontrol.app.data.fmtClock
import com.vakitkontrol.app.data.pomoDur
import com.vakitkontrol.app.data.todayEpochDay

@Composable
fun FocusScreen(st: AppState, now: Long) {
    val t = LocalStr.current
    val cs = MaterialTheme.colorScheme
    val extra = LocalExtra.current
    val p = st.pomo
    val total = pomoDur(p)
    val left = if (p.running) maxOf(0L, p.endsAt - now) else p.remainMs
    val progress = (1f - left.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val ringColor = if (p.mode == 0) cs.primary else extra.good
    val track = cs.surfaceContainerHigh
    val a = dayStartMs(todayEpochDay())
    val sessions = st.logs.count { it.src == "pomo" && it.start >= a }

    // Odak sürerken ekranı açık tut
    val view = LocalView.current
    DisposableEffect(p.running) {
        view.keepScreenOn = p.running
        onDispose { view.keepScreenOn = false }
    }

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Panel {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0 to t["focus"], 1 to t["short"], 2 to t["long"]).forEach { (m, label) ->
                    Pill(label, p.mode == m, { Store.pomoMode(m) }, Modifier.weight(1f))
                }
            }
            Box(Modifier.fillMaxWidth().height(280.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(260.dp)) {
                    val w = 18.dp.toPx()
                    val inset = w / 2
                    val sz = Size(size.width - w, size.height - w)
                    drawArc(track, 0f, 360f, false, Offset(inset, inset), sz, style = Stroke(w))
                    drawArc(ringColor, -90f, 360f * progress, false, Offset(inset, inset), sz, style = Stroke(w, cap = StrokeCap.Round))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(fmtClock(left), fontSize = 56.sp, fontWeight = FontWeight.Bold)
                    Text(
                        listOf(t["focus"], t["short"], t["long"])[p.mode] + " · " + (p.cycle % 4) + "/4",
                        style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant,
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                if (p.running) {
                    Button({ Store.pomoPause() }, Modifier.weight(1f).height(56.dp)) {
                        Icon(Icons.Rounded.Pause, null); Spacer(Modifier.width(6.dp)); Text(t["pause"])
                    }
                } else {
                    Button({ Store.pomoStart() }, Modifier.weight(1f).height(56.dp)) {
                        Icon(Icons.Rounded.PlayArrow, null); Spacer(Modifier.width(6.dp)); Text(t["start"])
                    }
                }
                FilledTonalIconButton({ Store.pomoReset() }, Modifier.size(56.dp)) { Icon(Icons.Rounded.Refresh, t["reset"]) }
                FilledTonalIconButton({ Store.pomoSkip() }, Modifier.size(56.dp)) { Icon(Icons.Rounded.SkipNext, t["skip"]) }
            }
            Text(t["sessions"] + ": " + sessions, style = MaterialTheme.typography.labelLarge, color = cs.onSurfaceVariant)
        }

        Panel {
            SectionTitle(t["logTo"])
            TypeChips(st.types, p.typeId.ifEmpty { st.types.first().id }) { Store.pomoSetType(it) }
            listOf(0 to p.focus, 1 to p.short, 2 to p.long).forEach { (m, v) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(listOf(t["focus"], t["short"], t["long"])[m], Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    IconButton({ Store.pomoSetMinutes(m, v - 1) }) { Icon(Icons.Rounded.Remove, null) }
                    Text("$v ${t["m"]}", Modifier.width(72.dp), fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    IconButton({ Store.pomoSetMinutes(m, v + 1) }) { Icon(Icons.Rounded.Add, null) }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
