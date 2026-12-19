package com.phoenix2000.radio.ui

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phoenix2000.radio.Station
import java.util.UUID

@Composable
fun StationsScreen(
    stations: List<Station>,
    currentId: String?,
    isPlaying: Boolean,
    onPlay: (Station) -> Unit,
    onTest: (String) -> Unit,
    onSave: (Station) -> Unit,
    onDelete: (Station) -> Unit,
) {
    var url by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var editingId by rememberSaveable { mutableStateOf<String?>(null) }
    var urlError by remember { mutableStateOf<String?>(null) }

    fun checkedUrl(): String? {
        val u = url.trim()
        val ok = u.startsWith("http://", ignoreCase = true) || u.startsWith("https://", ignoreCase = true)
        urlError = if (ok) null else "Le lien doit commencer par http:// ou https://"
        return if (ok) u else null
    }

    fun resetForm() {
        url = ""; name = ""; editingId = null; urlError = null
    }

    LazyColumn(
        Modifier.fillMaxSize().background(P2K.Bg).imePadding(),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Header(title = "Mes stations") }
        item { Spacer(Modifier.height(10.dp)) }

        item {
            val shape = RoundedCornerShape(20.dp)
            Column(
                Modifier
                    .fillMaxWidth()
                    .shadow(16.dp, shape, ambientColor = P2K.Magenta, spotColor = P2K.Magenta)
                    .clip(shape)
                    .background(P2K.Surface)
                    .border(1.dp, P2K.Magenta, shape)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionLabel(if (editingId != null) "MODIFIER LA STATION" else "AJOUTER UN STREAM", color = P2K.Green)
                NeonField(
                    label = "Lien du stream",
                    value = url,
                    onValueChange = { url = it; urlError = null },
                    placeholder = "https://…/stream.mp3",
                    keyboardType = KeyboardType.Uri,
                    isError = urlError != null,
                )
                urlError?.let { Text(it, color = P2K.Error, fontSize = 12.sp) }
                NeonField(
                    label = "Nom de la station",
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "Ex. : Ma radio préférée",
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NeonOutlineButton("Tester", P2K.Green, Modifier.weight(1f)) {
                        checkedUrl()?.let(onTest)
                    }
                    NeonButton("Enregistrer", Modifier.weight(2f)) {
                        val u = checkedUrl()
                        if (u != null) {
                            val n = name.trim().ifBlank { Uri.parse(u).host ?: "Station" }
                            onSave(Station(editingId ?: UUID.randomUUID().toString(), n, u))
                            resetForm()
                        }
                    }
                }
                if (editingId != null) {
                    TextButton(onClick = { resetForm() }) {
                        Text("Annuler la modification", color = P2K.Muted)
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            SectionLabel("ENREGISTRÉES (${stations.size})")
        }
        if (stations.isEmpty()) {
            item {
                Text("Aucune station enregistrée pour l'instant.", color = P2K.Muted, fontSize = 14.sp)
            }
        }
        items(stations, key = { it.id }) { s ->
            StationRow(
                station = s,
                isCurrent = s.id == currentId,
                isPlaying = isPlaying && s.id == currentId,
                onPlay = { onPlay(s) },
                onEdit = { editingId = s.id; name = s.name; url = s.url; urlError = null },
                onDelete = { onDelete(s); if (editingId == s.id) resetForm() },
            )
        }
    }
}

@Composable
private fun StationRow(
    station: Station,
    isCurrent: Boolean,
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)

    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (isCurrent) P2K.SurfaceHi else P2K.Surface)
            .border(1.dp, if (isCurrent) P2K.Green else P2K.BorderSoft, shape)
            .clickable(onClickLabel = "Écouter ${station.name}", onClick = onPlay)
            .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isCurrent) Color.Black else P2K.Magenta),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = if (isCurrent) P2K.Green else P2K.Bg
            )
        }
        Column(Modifier.weight(1f)) {
            Text(
                station.name, color = P2K.Text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Text(
                if (isPlaying) "En lecture" else station.url,
                color = if (isPlaying) P2K.Green else P2K.Muted,
                fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
        Box {
            IconButton(onClick = { menu = true }) {
                Icon(Icons.Rounded.MoreVert, contentDescription = "Options de ${station.name}", tint = P2K.Muted)
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text("Modifier") },
                    leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                    onClick = { menu = false; onEdit() }
                )
                DropdownMenuItem(
                    text = { Text("Supprimer") },
                    leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null) },
                    onClick = { menu = false; confirm = true }
                )
            }
        }
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            containerColor = P2K.Surface,
            title = { Text("Supprimer « ${station.name} » ?", color = P2K.Text) },
            text = { Text("La station sera retirée de votre liste.", color = P2K.Muted) },
            confirmButton = {
                TextButton(onClick = { confirm = false; onDelete() }) { Text("Supprimer", color = P2K.Error) }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text("Annuler", color = P2K.Text) }
            }
        )
    }
}
