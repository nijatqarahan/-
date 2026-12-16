package com.vakitkontrol.app.alarm

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vakitkontrol.app.data.Store
import com.vakitkontrol.app.i18n.Str
import com.vakitkontrol.app.ui.AppTheme
import com.vakitkontrol.app.ui.LocalExtra
import com.vakitkontrol.app.ui.LocalStr

/** Alarm çaldığında kilit ekranının üstünde açılan tam ekran uyarı. */
class AlarmActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        Store.init(this)
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val src: Intent = intent
        val kind = src.getStringExtra("kind") ?: ""
        val title = src.getStringExtra("title") ?: ""
        val body = src.getStringExtra("body") ?: ""

        setContent {
            val st by Store.state.collectAsState()
            val t = Str(st.prefs.lang)
            AppTheme(st.prefs) {
                CompositionLocalProvider(
                    LocalStr provides t,
                    LocalLayoutDirection provides (if (t.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr),
                ) {
                    val cs = MaterialTheme.colorScheme
                    val run = LocalExtra.current.run
                    Surface(Modifier.fillMaxSize(), color = cs.background) {
                        Column(
                            Modifier.fillMaxSize().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Box(Modifier.size(104.dp).background(run, CircleShape), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Notifications, null, Modifier.size(56.dp), tint = cs.onTertiary)
                            }
                            Text(
                                t["alarmTitle"], Modifier.padding(top = 24.dp), fontSize = 30.sp, fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                title, Modifier.padding(top = 12.dp), fontSize = 24.sp, fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center, color = cs.primary,
                            )
                            Text(body, Modifier.padding(top = 6.dp, bottom = 32.dp), color = cs.onSurfaceVariant, textAlign = TextAlign.Center)
                            if (kind == "slot") {
                                Button(
                                    { act("START", src) }, Modifier.fillMaxWidth().widthIn(max = 360.dp).height(56.dp),
                                ) { Text(t["startNow"]) }
                            }
                            FilledTonalButton(
                                { act("SNOOZE", src) }, Modifier.padding(top = 10.dp).fillMaxWidth().widthIn(max = 360.dp).height(56.dp),
                            ) { Text(t["snooze"]) }
                            FilledTonalButton(
                                { act("DISMISS", src) }, Modifier.padding(top = 10.dp).fillMaxWidth().widthIn(max = 360.dp).height(56.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(),
                            ) { Text(t["dismiss"]) }
                        }
                    }
                }
            }
        }
    }

    private fun act(action: String, src: Intent) {
        ActionReceiver.handle(this, action, src)
        finish()
    }
}
