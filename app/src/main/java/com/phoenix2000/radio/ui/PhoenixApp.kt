package com.phoenix2000.radio.ui

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import com.phoenix2000.radio.R
import com.phoenix2000.radio.SleepTimer
import com.phoenix2000.radio.Station
import com.phoenix2000.radio.StationRepository

enum class Tab { Player, Stations, Timer }

const val TEST_ID = "__test__"

data class PlayerUi(
    val isPlaying: Boolean,
    val isBuffering: Boolean,
    val mediaId: String?,
    val error: String?,
)

private const val ERROR_TEXT = "Impossible de lire ce stream. Vérifiez le lien."

@Composable
fun rememberPlayerUi(controller: MediaController?): PlayerUi {
    var isPlaying by remember { mutableStateOf(false) }
    var buffering by remember { mutableStateOf(false) }
    var mediaId by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    DisposableEffect(controller) {
        val listener = object : Player.Listener {
            override fun onEvents(player: Player, events: Player.Events) {
                isPlaying = player.isPlaying
                buffering = player.playWhenReady && player.playbackState == Player.STATE_BUFFERING
                mediaId = player.currentMediaItem?.mediaId
                if (player.isPlaying || buffering) error = null
            }

            override fun onPlayerError(e: PlaybackException) {
                error = ERROR_TEXT
            }
        }
        controller?.let { c ->
            c.addListener(listener)
            isPlaying = c.isPlaying
            buffering = c.playWhenReady && c.playbackState == Player.STATE_BUFFERING
            mediaId = c.currentMediaItem?.mediaId
            error = if (c.playerError != null) ERROR_TEXT else null
        }
        onDispose { controller?.removeListener(listener) }
    }
    return PlayerUi(isPlaying, buffering, mediaId, error)
}

private fun buildItem(s: Station, artwork: ByteArray?): MediaItem {
    val meta = MediaMetadata.Builder()
        .setTitle(s.name)
        .setArtist("Phoenix2000 Radio")
        .setIsPlayable(true)
        .setIsBrowsable(false)
    if (artwork != null) meta.setArtworkData(artwork, MediaMetadata.PICTURE_TYPE_FRONT_COVER)
    return MediaItem.Builder()
        .setMediaId(s.id)
        .setRequestMetadata(MediaItem.RequestMetadata.Builder().setMediaUri(Uri.parse(s.url)).build())
        .setMediaMetadata(meta.build())
        .build()
}

@Composable
fun PhoenixApp(repo: StationRepository, controller: MediaController?) {
    val context = LocalContext.current
    val stations by repo.stations.collectAsStateWithLifecycle()
    val remaining by SleepTimer.remainingMs.collectAsStateWithLifecycle()
    val total by SleepTimer.totalMs.collectAsStateWithLifecycle()
    val fade by SleepTimer.fadeOut.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(Tab.Player) }
    var testUrl by rememberSaveable { mutableStateOf<String?>(null) }
    val player = rememberPlayerUi(controller)
    val artwork = remember {
        runCatching { context.resources.openRawResource(R.drawable.phoenix_logo).use { it.readBytes() } }.getOrNull()
    }

    val current: Station? = when {
        player.mediaId == TEST_ID && testUrl != null -> Station(TEST_ID, "Test du stream", testUrl!!)
        else -> stations.firstOrNull { it.id == player.mediaId }
            ?: stations.firstOrNull { it.id == repo.lastStationId }
            ?: stations.firstOrNull()
    }

    fun play(s: Station) {
        val c = controller ?: return
        if (s.id != TEST_ID) repo.lastStationId = s.id
        c.setMediaItem(buildItem(s, artwork))
        c.prepare()
        c.play()
    }

    fun togglePlay() {
        val c = controller ?: return
        val s = current ?: return
        when {
            c.playWhenReady && c.currentMediaItem?.mediaId == s.id -> c.pause()
            c.currentMediaItem?.mediaId == s.id && c.playerError == null -> {
                // Un direct reprend au présent, pas là où on s'était arrêté.
                c.seekToDefaultPosition()
                c.prepare()
                c.play()
            }
            else -> play(s)
        }
    }

    fun step(delta: Int) {
        if (stations.isEmpty()) return
        val i = stations.indexOfFirst { it.id == current?.id }
        val n = stations.size
        val next = if (i < 0) 0 else ((i + delta) % n + n) % n
        play(stations[next])
    }

    Scaffold(
        containerColor = P2K.Bg,
        bottomBar = {
            Column {
                HorizontalDivider(color = P2K.BorderSoft)
                NavigationBar(containerColor = P2K.Bg, tonalElevation = 0.dp) {
                    listOf(
                        Triple(Tab.Player, "Lecteur", Icons.Rounded.Radio),
                        Triple(Tab.Stations, "Stations", Icons.Rounded.LibraryMusic),
                        Triple(Tab.Timer, "Minuteur", Icons.Rounded.Timer),
                    ).forEach { (t, label, icon) ->
                        NavigationBarItem(
                            selected = tab == t,
                            onClick = { tab = t },
                            icon = { Icon(icon, contentDescription = null) },
                            label = { Text(label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = P2K.Magenta,
                                selectedTextColor = P2K.Magenta,
                                indicatorColor = P2K.Surface,
                                unselectedIconColor = P2K.Muted,
                                unselectedTextColor = P2K.Muted,
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (tab) {
                Tab.Player -> PlayerScreen(
                    station = current,
                    ui = player,
                    remaining = remaining,
                    canStep = stations.size > 1,
                    onToggle = { togglePlay() },
                    onPrev = { step(-1) },
                    onNext = { step(1) },
                    onTimer = { tab = Tab.Timer },
                    onAddStation = { tab = Tab.Stations },
                )

                Tab.Stations -> StationsScreen(
                    stations = stations,
                    currentId = current?.id,
                    isPlaying = player.isPlaying,
                    onPlay = { play(it); tab = Tab.Player },
                    onTest = { url ->
                        testUrl = url
                        play(Station(TEST_ID, "Test du stream", url))
                        tab = Tab.Player
                    },
                    onSave = {
                        repo.upsert(it)
                        Toast.makeText(context, "Station enregistrée", Toast.LENGTH_SHORT).show()
                    },
                    onDelete = { s ->
                        controller?.let { c ->
                            if (c.currentMediaItem?.mediaId == s.id) {
                                c.stop()
                                c.clearMediaItems()
                            }
                        }
                        repo.delete(s.id)
                    },
                )

                Tab.Timer -> TimerScreen(
                    remaining = remaining,
                    total = total,
                    fade = fade,
                    onStart = { SleepTimer.start(it) },
                    onCancel = { SleepTimer.cancel() },
                    onExtend = { SleepTimer.extend(it) },
                    onFade = { SleepTimer.fadeOut.value = it },
                )
            }
        }
    }
}
