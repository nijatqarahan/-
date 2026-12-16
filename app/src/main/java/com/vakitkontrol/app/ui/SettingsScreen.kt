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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vakitkontrol.app.data.AppState
import com.vakitkontrol.app.data.Store

@Composable
fun SettingsScreen(st: AppState, onBack: () -> Unit, onExportBackup: () -> Unit, onImportBackup: () -> Unit) {
    val t = LocalStr.current
    val cs = MaterialTheme.colorScheme
    val p = st.prefs

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, t["close"]) }
            Text(t["settings"], style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // ---- Dil ----
            Panel {
                SectionTitle(t["language"])
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("ئۇيغۇرچە", p.lang == "ug", { Store.setPrefs { it.copy(lang = "ug") } }, Modifier.weight(1f))
                    Pill("Türkçe", p.lang == "tr", { Store.setPrefs { it.copy(lang = "tr") } }, Modifier.weight(1f))
                }
            }

            // ---- Tema ----
            Panel {
                SectionTitle(t["theme"])
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(t["themeSystem"], p.themeMode == 0, { Store.setPrefs { it.copy(themeMode = 0) } }, Modifier.weight(1f))
                    Pill(t["themeLight"], p.themeMode == 1, { Store.setPrefs { it.copy(themeMode = 1) } }, Modifier.weight(1f))
                    Pill(t["themeDark"], p.themeMode == 2, { Store.setPrefs { it.copy(themeMode = 2) } }, Modifier.weight(1f))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(t["amoled"], Modifier.weight(1f))
                    Switch(p.amoled, { v -> Store.setPrefs { it.copy(amoled = v) } })
                }
            }

            // ---- Renk ----
            Panel {
                SectionTitle(t["accent"])
                // Hazır renkler (iki satır, dörder)
                AccentPresets.chunked(4).forEach { rowPresets ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        rowPresets.forEach { (h, s) ->
                            val selected = kotlin.math.abs(p.hue - h) < 0.5f && kotlin.math.abs(p.sat - s) < 0.005f
                            Box(
                                Modifier.size(48.dp).clip(CircleShape)
                                    .background(Color.hsl(h, s, 0.40f))
                                    .border(if (selected) 3.dp else 0.dp, cs.onSurface, CircleShape)
                                    .clickable { Store.setPrefs { it.copy(hue = h, sat = s) } },
                            )
                        }
                    }
                }
                Text(t["hue"], style = MaterialTheme.typography.labelLarge)
                Slider(value = p.hue, onValueChange = { v -> Store.setPrefs { it.copy(hue = v) } }, valueRange = 0f..360f)
                Text(t["sat"], style = MaterialTheme.typography.labelLarge)
                Slider(value = p.sat, onValueChange = { v -> Store.setPrefs { it.copy(sat = v) } }, valueRange = 0.25f..1f)
                // Önizleme
                SectionTitle(t["preview"])
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button({}) { Text(t["start"]) }
                    Box(
                        Modifier.weight(1f).height(40.dp)
                            .background(cs.primaryContainer, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center,
                    ) { Text(t["app"], color = cs.onPrimaryContainer, fontWeight = FontWeight.Bold) }
                }
            }

            // ---- Yazı tipi ----
            Panel {
                SectionTitle(t["font"])
                FontOptions.forEach { o ->
                    val sel = p.font == o.id
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(if (sel) cs.primaryContainer else cs.surfaceContainerHigh)
                            .border(if (sel) 2.dp else 0.dp, cs.primary, RoundedCornerShape(14.dp))
                            .clickable { Store.setPrefs { it.copy(font = o.id) } }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(o.label ?: t[o.labelKey ?: "fontSys"], style = MaterialTheme.typography.labelSmall,
                                color = if (sel) cs.onPrimaryContainer else cs.onSurfaceVariant)
                            Text(t["fontSample"], fontFamily = o.family, fontSize = 20.sp,
                                color = if (sel) cs.onPrimaryContainer else cs.onSurface)
                        }
                        if (sel) Icon(Icons.Rounded.Check, null, tint = cs.primary)
                    }
                }
                Text(t["fontSize"] + ": " + (p.fontScale * 100).toInt() + "%", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = p.fontScale,
                    onValueChange = { v -> Store.setPrefs { it.copy(fontScale = (Math.round(v * 20f) / 20f).coerceIn(0.8f, 1.4f)) } },
                    valueRange = 0.8f..1.4f,
                )
            }

            // ---- Eisenhower: aciliyet eşiği ----
            Panel {
                SectionTitle(t["matrix"])
                Text(t["urgentWithin"] + ": " + p.urgentDays, style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = p.urgentDays.toFloat(),
                    onValueChange = { v -> Store.setPrefs { it.copy(urgentDays = v.toInt().coerceIn(0, 14)) } },
                    valueRange = 0f..14f, steps = 13,
                )
                Text(t["autoSort"], style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }

            // ---- Yedek ----
            Panel {
                SectionTitle(t["backup"])
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onExportBackup, Modifier.weight(1f)) { Text(t["exportBackup"]) }
                    OutlinedButton(onImportBackup, Modifier.weight(1f)) { Text(t["importBackup"]) }
                }
                Text(t["privacy"], style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
