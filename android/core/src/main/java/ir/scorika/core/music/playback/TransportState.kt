package ir.scorika.core.music.playback

import java.util.concurrent.CopyOnWriteArrayList

/**
 * UI-independent transport snapshot shared by platform screens and playback engines.
 * The transport exists before a score is loaded; loading a score only updates its data.
 */
data class TransportSnapshot(
    val title: String = "",
    val isReady: Boolean = false,
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val positionMillis: Long = 0L,
    val positionQuarter: Double = 0.0,
    val durationMillis: Long = 0L,
    val tempoBpm: Int = 120,
    val repeatEnabled: Boolean = false,
)

object CoreTransport {
    @Volatile
    private var snapshot = TransportSnapshot()

    private val listeners = CopyOnWriteArrayList<(TransportSnapshot) -> Unit>()

    fun current(): TransportSnapshot = snapshot

    fun update(value: TransportSnapshot) {
        snapshot = value
        listeners.forEach { listener -> runCatching { listener(value) } }
    }

    fun subscribe(listener: (TransportSnapshot) -> Unit): AutoCloseable {
        listeners.add(listener)
        listener(snapshot)
        return AutoCloseable { listeners.remove(listener) }
    }
}
