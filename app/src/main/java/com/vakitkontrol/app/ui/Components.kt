package com.vakitkontrol.app.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vakitkontrol.app.data.ActType
import com.vakitkontrol.app.data.hm
import com.vakitkontrol.app.i18n.Str
import java.time.LocalDate

val LocalStr = androidx.compose.runtime.staticCompositionLocalOf { Str("ug") }

fun Modifier.tap(shape: Shape, onClick: () -> Unit): Modifier = this.clip(shape).clickable(onClick = onClick)

fun toast(ctx: android.content.Context, msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()

fun typeColor(t: ActType): Color = Color(t.color)

@Composable
fun Panel(
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.surfaceContainer,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = container),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text, modifier = modifier, style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold,
    )
}

@Composable
fun Dot(color: Color, size: Dp = 12.dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(size / 3)).background(color))
}

@Composable
fun Pill(text: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, dot: Color? = null) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    Surface(
        shape = shape,
        color = if (selected) cs.primary else cs.surfaceContainerHigh,
        contentColor = if (selected) cs.onPrimary else cs.onSurface,
        modifier = modifier.clip(shape).clickable(onClick = onClick),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            if (dot != null) {
                Dot(dot, 10.dp)
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium, maxLines = 1)
        }
    }
}

/** Seçilebilir tür çipleri (yatay kaydırmalı). */
@Composable
fun TypeChips(types: List<ActType>, selectedId: String, onSelect: (String) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        types.forEach { Pill(it.name, it.id == selectedId, { onSelect(it.id) }, dot = typeColor(it)) }
    }
}

@Composable
fun FormDialog(
    title: String,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onDelete: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val t = LocalStr.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content,
            )
        },
        confirmButton = { TextButton(onClick = onSave) { Text(t["save"], fontWeight = FontWeight.Bold) } },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) { Text(t["del"], color = MaterialTheme.colorScheme.error) }
                }
                TextButton(onClick = onDismiss) { Text(t["cancel"]) }
            }
        },
    )
}

@Composable
fun TimeField(label: String, minute: Int, onChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    OutlinedButton(
        onClick = { TimePickerDialog(ctx, { _, h, m -> onChange(h * 60 + m) }, minute / 60, minute % 60, true).show() },
        modifier = modifier,
    ) { Text("$label  ${hm(minute)}") }
}

@Composable
fun DateField(label: String, epochDay: Long, onChange: (Long) -> Unit, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val t = LocalStr.current
    val d = LocalDate.ofEpochDay(epochDay)
    OutlinedButton(
        onClick = {
            DatePickerDialog(ctx, { _, y, mo, day -> onChange(LocalDate.of(y, mo + 1, day).toEpochDay()) }, d.year, d.monthValue - 1, d.dayOfMonth).show()
        },
        modifier = modifier,
    ) { Text("$label  ${d.dayOfMonth} ${t.months[d.monthValue - 1]} ${d.year}") }
}

@Composable
fun ColorSwatches(colors: List<Long>, selected: Long, onSelect: (Long) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        colors.forEach { c ->
            val sel = c == selected
            Box(
                Modifier.size(36.dp).clip(CircleShape).background(Color(c))
                    .border(if (sel) 3.dp else 0.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                    .clickable { onSelect(c) },
            )
        }
    }
}

@Composable
fun EmptyHint(text: String) {
    Text(
        text, Modifier.fillMaxWidth().padding(vertical = 12.dp), textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium,
    )
}

fun fmtMinutes(t: Str, minutes: Long): String {
    val h = minutes / 60
    val r = minutes % 60
    return if (h > 0) "$h ${t["h"]}" + (if (r > 0) " $r ${t["m"]}" else "") else "$r ${t["m"]}"
}
