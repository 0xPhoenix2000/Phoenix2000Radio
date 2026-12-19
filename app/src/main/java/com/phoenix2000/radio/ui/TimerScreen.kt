package com.phoenix2000.radio.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val PRESETS = listOf(15 to "15 min", 30 to "30 min", 45 to "45 min", 60 to "1 h", 90 to "1 h 30", 120 to "2 h")

@Composable
fun TimerScreen(
    remaining: Long?,
    total: Long,
    fade: Boolean,
    onStart: (Int) -> Unit,
    onCancel: () -> Unit,
    onExtend: (Int) -> Unit,
    onFade: (Boolean) -> Unit,
) {
    var selected by rememberSaveable { mutableIntStateOf(30) }
    var showCustom by remember { mutableStateOf(false) }
    val running = remaining != null
    val shownMs = remaining ?: (selected * 60_000L)
    val progress = if (remaining != null && total > 0) (remaining.toFloat() / total).coerceIn(0f, 1f) else 1f

    fun pick(minutes: Int) {
        selected = minutes
        if (running) onStart(minutes)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenGlow)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Header(title = "Arrêt programmé")
        Spacer(Modifier.height(24.dp))

        Box(
            Modifier
                .size(240.dp)
                .semantics { contentDescription = "Temps restant ${formatDuration(shownMs)}" },
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 14.dp.toPx()
                val topLeft = Offset(stroke / 2, stroke / 2)
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(P2K.Track, 0f, 360f, false, topLeft, arcSize, style = Stroke(stroke))
                drawArc(
                    P2K.Magenta, -90f, 360f * progress, false, topLeft, arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(formatDuration(shownMs), style = neonText(P2K.Green, 50))
                Text(
                    if (remaining != null) "arrêt à ${clockIn(remaining)}" else "durée choisie",
                    color = P2K.Muted, fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        SectionLabel("DURÉE D'ÉCOUTE", Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))

        val isCustom = PRESETS.none { it.first == selected }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PRESETS.take(4).forEach { (min, label) ->
                Chip(label, selected == min, Modifier.weight(1f)) { pick(min) }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PRESETS.drop(4).forEach { (min, label) ->
                Chip(label, selected == min, Modifier.weight(1f)) { pick(min) }
            }
            Chip(
                if (isCustom) "$selected min" else "Personnalisé…",
                selected = isCustom,
                modifier = Modifier.weight(2f),
                accent = P2K.Green
            ) { showCustom = true }
        }

        Spacer(Modifier.height(16.dp))
        Surface(
            onClick = { onFade(!fade) },
            shape = RoundedCornerShape(16.dp),
            color = P2K.Surface,
            border = BorderStroke(1.dp, P2K.BorderSoft),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Baisser le son progressivement", color = P2K.Text, fontSize = 14.sp)
                    Text("sur la dernière minute", color = P2K.Muted, fontSize = 12.sp)
                }
                Switch(
                    checked = fade,
                    onCheckedChange = onFade,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = P2K.Bg,
                        checkedTrackColor = P2K.Green,
                        uncheckedThumbColor = P2K.Muted,
                        uncheckedTrackColor = P2K.Bg,
                        uncheckedBorderColor = P2K.Border,
                    )
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        if (running) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NeonOutlineButton("Annuler", P2K.Magenta, Modifier.weight(1f), onClick = onCancel)
                NeonButton("+ 15 min", Modifier.weight(2f)) { onExtend(15) }
            }
        } else {
            NeonButton("Démarrer l'arrêt programmé", Modifier.fillMaxWidth()) { onStart(selected) }
        }
    }

    if (showCustom) {
        var value by remember { mutableIntStateOf(selected.coerceIn(5, 240)) }
        AlertDialog(
            onDismissRequest = { showCustom = false },
            containerColor = P2K.Surface,
            title = { Text("Durée personnalisée", color = P2K.Text) },
            text = {
                Column {
                    Text(formatDuration(value * 60_000L), style = neonText(P2K.Green, 28))
                    Spacer(Modifier.height(8.dp))
                    Slider(
                        value = value.toFloat(),
                        onValueChange = { value = ((it / 5f).roundToInt() * 5).coerceIn(5, 240) },
                        valueRange = 5f..240f,
                        steps = 46,
                        colors = SliderDefaults.colors(
                            thumbColor = P2K.Magenta,
                            activeTrackColor = P2K.Magenta,
                            inactiveTrackColor = P2K.Track,
                        )
                    )
                    Text("De 5 minutes à 4 heures", color = P2K.Muted, fontSize = 12.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showCustom = false; pick(value) }) {
                    Text("OK", color = P2K.Green, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustom = false }) { Text("Annuler", color = P2K.Text) }
            }
        )
    }
}
