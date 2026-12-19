package com.phoenix2000.radio.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoenix2000.radio.R
import com.phoenix2000.radio.Station

@Composable
fun PlayerScreen(
    station: Station?,
    ui: PlayerUi,
    remaining: Long?,
    canStep: Boolean,
    onToggle: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onTimer: () -> Unit,
    onAddStation: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(ScreenGlow)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Header()
        Spacer(Modifier.height(28.dp))

        val artShape = RoundedCornerShape(28.dp)
        Box(
            Modifier
                .size(240.dp)
                .shadow(28.dp, artShape, ambientColor = P2K.Magenta, spotColor = P2K.Magenta)
                .clip(artShape)
                .background(Color.Black)
                .border(2.dp, P2K.Magenta, artShape),
            contentAlignment = Alignment.Center
        ) {
            Image(painterResource(R.drawable.phoenix_logo), contentDescription = null, modifier = Modifier.size(190.dp))
        }
        Spacer(Modifier.height(24.dp))

        if (station == null) {
            Text("Aucune station", color = P2K.Text, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Ajoutez le lien d'un stream pour commencer.",
                color = P2K.Muted, fontSize = 14.sp, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))
            NeonButton("Ajouter un stream", Modifier.fillMaxWidth(), onClick = onAddStation)
        } else {
            LiveBadge(ui)
            Spacer(Modifier.height(12.dp))
            Text(
                station.name,
                color = P2K.Text, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(station.url, color = P2K.Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            ui.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = P2K.Error, fontSize = 13.sp, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(18.dp))
            Equalizer(active = ui.isPlaying)
            Spacer(Modifier.height(22.dp))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(30.dp)) {
                RoundButton(Icons.Rounded.SkipPrevious, "Station précédente", canStep, onPrev)
                val playing = ui.isPlaying || ui.isBuffering
                Surface(
                    onClick = onToggle,
                    shape = CircleShape,
                    color = P2K.Magenta,
                    contentColor = P2K.Bg,
                    border = BorderStroke(2.dp, P2K.Green),
                    modifier = Modifier
                        .size(84.dp)
                        .shadow(24.dp, CircleShape, ambientColor = P2K.Magenta, spotColor = P2K.Magenta)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (ui.isBuffering) {
                            CircularProgressIndicator(color = P2K.Bg, strokeWidth = 3.dp, modifier = Modifier.size(34.dp))
                        } else {
                            Icon(
                                if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playing) "Pause" else "Écouter",
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                }
                RoundButton(Icons.Rounded.SkipNext, "Station suivante", canStep, onNext)
            }
        }

        Spacer(Modifier.height(24.dp))
        Surface(
            onClick = onTimer,
            shape = RoundedCornerShape(16.dp),
            color = P2K.Surface,
            border = BorderStroke(1.dp, P2K.Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = P2K.Green)
                Text("Arrêt programmé", color = P2K.Text, fontSize = 14.sp, modifier = Modifier.weight(1f))
                if (remaining != null) {
                    Text(formatDuration(remaining), color = P2K.Green, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                } else {
                    Text("Désactivé", color = P2K.Muted, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun LiveBadge(ui: PlayerUi) {
    val (label, color) = when {
        ui.isBuffering -> "CONNEXION…" to P2K.Muted
        ui.isPlaying -> "EN DIRECT" to P2K.Green
        else -> "EN PAUSE" to P2K.Muted
    }
    Row(
        Modifier
            .border(1.dp, color, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Text(label, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
    }
}

@Composable
private fun RoundButton(icon: ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = P2K.Surface,
        contentColor = if (enabled) P2K.Text else P2K.Border,
        border = BorderStroke(1.dp, P2K.Border),
        modifier = Modifier.size(52.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, modifier = Modifier.size(26.dp))
        }
    }
}
