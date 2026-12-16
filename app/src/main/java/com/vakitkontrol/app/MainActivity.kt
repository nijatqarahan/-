package com.vakitkontrol.app

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.vakitkontrol.app.alarm.Alarms
import com.vakitkontrol.app.data.Store
import com.vakitkontrol.app.i18n.Str
import com.vakitkontrol.app.ui.App
import com.vakitkontrol.app.ui.HostActions
import com.vakitkontrol.app.ui.toast

class MainActivity : ComponentActivity() {

    private val notifPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) openNotificationSettings()
            Alarms.rescheduleAll(this)
        }

    private val csvOut = registerForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) report(writeText(uri, Store.exportCsv()))
    }

    private val backupOut = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) report(writeText(uri, Store.exportJson()))
    }

    private val backupIn = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val txt = runCatching {
                contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) }
            }.getOrNull()
            report(txt != null && Store.importJson(txt))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        Store.init(this)
        Alarms.rescheduleAll(this)

        val host = HostActions(
            askNotif = { askNotifications() },
            askExact = { openExactAlarmSettings() },
            exportCsv = { csvOut.launch("vakit-kontrol.csv") },
            exportBackup = { backupOut.launch("vakit-kontrol-yedek.json") },
            importBackup = { backupIn.launch(arrayOf("application/json", "text/plain", "*/*")) },
        )
        setContent { App(host) }
    }

    override fun onResume() {
        super.onResume()
        // İzin ayarlarından dönünce alarmları (tam zamanlı olarak) yeniden kur
        Store.settlePomo(System.currentTimeMillis())
        Alarms.rescheduleAll(this)
    }

    private fun askNotifications() {
        if (Build.VERSION.SDK_INT >= 33) notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        else openNotificationSettings()
    }

    private fun openNotificationSettings() {
        runCatching {
            startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName),
            )
        }
    }

    private fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT >= 31) {
            runCatching {
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
            }
        }
    }

    private fun writeText(uri: Uri, text: String): Boolean = runCatching {
        contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray(Charsets.UTF_8)) } != null
    }.getOrDefault(false)

    private fun report(ok: Boolean) {
        val t = Str(Store.state.value.prefs.lang)
        toast(this, if (ok) t["backupOk"] else t["backupFail"])
    }
}
