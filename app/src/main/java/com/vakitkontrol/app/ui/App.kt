package com.vakitkontrol.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.vakitkontrol.app.alarm.Alarms
import com.vakitkontrol.app.data.AppState
import com.vakitkontrol.app.data.Store
import com.vakitkontrol.app.i18n.Str
import kotlinx.coroutines.delay

class HostActions(
    val askNotif: () -> Unit,
    val askExact: () -> Unit,
    val exportCsv: () -> Unit,
    val exportBackup: () -> Unit,
    val importBackup: () -> Unit,
)

@Composable
fun App(host: HostActions) {
    val st by Store.state.collectAsState()
    val t = remember(st.prefs.lang) { Str(st.prefs.lang) }
    AppTheme(st.prefs) {
        CompositionLocalProvider(
            LocalStr provides t,
            LocalLayoutDirection provides (if (t.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr),
        ) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { AppBody(st, t, host) }
        }
    }
}

@Composable
private fun AppBody(st: AppState, t: Str, host: HostActions) {
    val ctx = LocalContext.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var settings by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = settings) { settings = false }

    // Saniyelik saat: sayaçlar canlı güncellenir; süresi dolan Pomodoro kaydı işlenir
    val now by produceState(System.currentTimeMillis()) {
        while (true) {
            value = System.currentTimeMillis()
            Store.settlePomo(value)
            delay(1000)
        }
    }
    val perm = PermState(Alarms.notifGranted(ctx), Alarms.canExact(ctx))

    val icons = listOf(Icons.Rounded.Today, Icons.Rounded.Alarm, Icons.Rounded.Timer, Icons.Rounded.CalendarMonth, Icons.Rounded.BarChart)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (!settings) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                    t.tabs.forEachIndexed { i, label ->
                        NavigationBarItem(
                            selected = tab == i, onClick = { tab = i },
                            icon = { Icon(icons[i], label) },
                            label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }
        },
    ) { inner ->
        Column(Modifier.padding(inner).fillMaxSize()) {
            if (settings) {
                SettingsScreen(st, { settings = false }, host.exportBackup, host.importBackup)
            } else {
                Row(
                    Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        t["app"], Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                    )
                    IconButton({ settings = true }) { Icon(Icons.Rounded.Settings, t["settings"]) }
                }
                when (tab) {
                    0 -> TodayScreen(st, now)
                    1 -> ScheduleScreen(st, now, perm, host.askNotif, host.askExact)
                    2 -> FocusScreen(st, now)
                    3 -> PlanScreen(st)
                    else -> StatsScreen(st, now, host.exportCsv)
                }
            }
        }
    }
}
