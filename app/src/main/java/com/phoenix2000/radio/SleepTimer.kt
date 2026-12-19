package com.phoenix2000.radio

import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Minuteur d'arrêt programmé. Vit dans le processus de l'application ;
 * le service de lecture s'abonne à onTick (fondu du volume) et onExpired (pause).
 */
object SleepTimer {
    private const val FADE_MS = 60_000L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var job: Job? = null
    private var endAt = 0L

    private val _remainingMs = MutableStateFlow<Long?>(null)
    /** Temps restant en ms, ou null si aucun minuteur n'est actif. */
    val remainingMs: StateFlow<Long?> = _remainingMs

    private val _totalMs = MutableStateFlow(0L)
    val totalMs: StateFlow<Long> = _totalMs

    /** Baisser le son progressivement pendant la dernière minute. */
    val fadeOut = MutableStateFlow(true)

    var onTick: ((volume: Float) -> Unit)? = null
    var onExpired: (() -> Unit)? = null

    fun start(minutes: Int) {
        _totalMs.value = minutes * 60_000L
        endAt = SystemClock.elapsedRealtime() + _totalMs.value
        run()
    }

    fun extend(minutes: Int) {
        if (_remainingMs.value == null) { start(minutes); return }
        endAt += minutes * 60_000L
        _totalMs.value += minutes * 60_000L
        _remainingMs.value = endAt - SystemClock.elapsedRealtime()
    }

    fun cancel() {
        job?.cancel()
        job = null
        _remainingMs.value = null
        onTick?.invoke(1f)
    }

    private fun run() {
        job?.cancel()
        job = scope.launch {
            while (isActive) {
                val left = endAt - SystemClock.elapsedRealtime()
                if (left <= 0) {
                    _remainingMs.value = null
                    onExpired?.invoke()
                    onTick?.invoke(1f)
                    break
                }
                _remainingMs.value = left
                val volume = if (fadeOut.value && left < FADE_MS) (left.toFloat() / FADE_MS).coerceIn(0f, 1f) else 1f
                onTick?.invoke(volume)
                delay(250)
            }
        }
    }
}
