package ir.scorika.app.playback

import android.os.SystemClock
import ir.scorika.core.audio.AudioEngine
import ir.scorika.core.audio.NoOpAudioEngine
import ir.scorika.core.music.model.Score
import ir.scorika.core.music.playback.PlaybackEvent
import ir.scorika.core.music.playback.PlaybackPlan
import ir.scorika.core.music.playback.PlannedNote
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class ScorePlaybackStatus { READY, PLAYING, PAUSED, COMPLETED }

data class ScorePlaybackState(
    val status: ScorePlaybackStatus = ScorePlaybackStatus.READY,
    val activeNoteIds: Set<String> = emptySet(),
)

class ScorePlaybackController(
    private val score: Score,
    private val plan: PlaybackPlan,
    private val engineProvider: () -> AudioEngine,
    private val defaultTempoBpm: Int = DEFAULT_TEMPO_BPM,
) {
    private data class ActiveNote(val channel: Int, val key: Int)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mutableState = MutableStateFlow(ScorePlaybackState())
    val state: StateFlow<ScorePlaybackState> = mutableState

    private val tempo = TempoTimeline(score, defaultTempoBpm.toDouble())
    private val durationQuarter = plan.notes.maxOfOrNull {
        it.position.quarterNotes.toDouble() + it.duration.quarterNotes.toDouble()
    } ?: 0.0
    private val channelByTrack = plan.tracks.mapIndexed { index, track ->
        track.track.id to index.coerceIn(0, 15)
    }.toMap()

    private val activeNotes = linkedMapOf<String, ActiveNote>()
    private var playbackJob: Job? = null
    private var engine: AudioEngine? = null
    private var positionQuarter = 0.0
    private var startedAtElapsed = 0L
    private var startedAtTimelineMs = 0.0

    fun play(): Boolean {
        if (mutableState.value.status == ScorePlaybackStatus.PLAYING) return true
        if (plan.events.isEmpty()) return false

        val selectedEngine = engineProvider()
        if (selectedEngine === NoOpAudioEngine) return false
        engine = selectedEngine

        if (mutableState.value.status == ScorePlaybackStatus.COMPLETED ||
            positionQuarter >= durationQuarter
        ) {
            positionQuarter = 0.0
        }

        plan.tracks.forEachIndexed { index, planned ->
            selectedEngine.setProgram(
                channel = index.coerceIn(0, 15),
                program = planned.resolvedInstrument?.program ?: 0,
            )
        }

        // Recreate notes that were held when Pause was pressed. Their original
        // NoteOff events remain in the future event list and keep their duration.
        plan.notes.filter { note ->
            note.position.quarterNotes.toDouble() < positionQuarter &&
                noteEnd(note) > positionQuarter
        }.forEach { note ->
            startNote(selectedEngine, note)
        }

        val startPosition = positionQuarter
        startedAtTimelineMs = tempo.millisAt(startPosition)
        startedAtElapsed = SystemClock.elapsedRealtime()
        mutableState.value = ScorePlaybackState(
            ScorePlaybackStatus.PLAYING,
            activeNotes.keys.toSet(),
        )

        val futureEvents = plan.events.filter {
            it.position.quarterNotes.toDouble() >= startPosition
        }
        playbackJob = scope.launch {
            for (event in futureEvents) {
                val targetMs = tempo.millisAt(event.position.quarterNotes.toDouble()) -
                    startedAtTimelineMs
                val elapsed = SystemClock.elapsedRealtime() - startedAtElapsed
                val wait = (targetMs - elapsed).toLong()
                if (wait > 0L) delay(wait)
                dispatch(selectedEngine, event)
                mutableState.value = ScorePlaybackState(
                    ScorePlaybackStatus.PLAYING,
                    activeNotes.keys.toSet(),
                )
            }
            releaseActiveNotes()
            positionQuarter = durationQuarter
            mutableState.value = ScorePlaybackState(ScorePlaybackStatus.COMPLETED)
        }
        return true
    }

    fun pause() {
        if (mutableState.value.status != ScorePlaybackStatus.PLAYING) return
        val elapsed = (SystemClock.elapsedRealtime() - startedAtElapsed).toDouble()
        positionQuarter = tempo.quarterAt(startedAtTimelineMs + elapsed)
            .coerceIn(0.0, durationQuarter)
        playbackJob?.cancel()
        playbackJob = null
        releaseActiveNotes()
        mutableState.value = ScorePlaybackState(ScorePlaybackStatus.PAUSED)
    }

    fun stop() {
        playbackJob?.cancel()
        playbackJob = null
        releaseActiveNotes()
        positionQuarter = 0.0
        mutableState.value = ScorePlaybackState(ScorePlaybackStatus.READY)
    }

    fun close() {
        stop()
        scope.cancel()
        engine = null
    }

    private fun dispatch(target: AudioEngine, event: PlaybackEvent) {
        when (event) {
            is PlaybackEvent.NoteOn -> {
                val key = event.pitch?.midiKey() ?: return
                val channel = channelByTrack[event.trackId] ?: return
                val velocity = event.velocity16?.let { it / 65535f } ?: DEFAULT_VELOCITY
                target.noteOn(channel, key, velocity.coerceIn(0f, 1f))
                activeNotes[event.noteId] = ActiveNote(channel, key)
            }
            is PlaybackEvent.NoteOff -> {
                val active = activeNotes.remove(event.noteId) ?: return
                target.noteOff(active.channel, active.key)
            }
        }
    }

    private fun startNote(target: AudioEngine, note: PlannedNote) {
        val key = note.pitch?.midiKey() ?: return
        val channel = channelByTrack[note.trackId] ?: return
        val velocity = note.velocity16?.let { it / 65535f } ?: DEFAULT_VELOCITY
        target.noteOn(channel, key, velocity.coerceIn(0f, 1f))
        activeNotes[note.noteId] = ActiveNote(channel, key)
    }

    private fun noteEnd(note: PlannedNote): Double =
        note.position.quarterNotes.toDouble() + note.duration.quarterNotes.toDouble()

    private fun releaseActiveNotes() {
        val target = engine
        if (target != null) {
            activeNotes.values.forEach { target.noteOff(it.channel, it.key) }
        }
        activeNotes.clear()
    }

    private class TempoTimeline(score: Score, private val defaultBpm: Double) {
        private val changes = score.tempoChanges.sortedBy { it.position.quarterNotes }

        fun millisAt(position: Double): Double {
            val target = position.coerceAtLeast(0.0)
            var cursorQuarter = 0.0
            var elapsedMs = 0.0
            var bpm = defaultBpm

            for (change in changes) {
                val changeQuarter = change.position.quarterNotes.toDouble()
                if (changeQuarter <= cursorQuarter) {
                    bpm = change.beatsPerMinute.toDouble().takeIf { it > 0.0 } ?: bpm
                    continue
                }
                if (target <= changeQuarter) {
                    return elapsedMs + (target - cursorQuarter) * 60_000.0 / bpm
                }
                elapsedMs += (changeQuarter - cursorQuarter) * 60_000.0 / bpm
                cursorQuarter = changeQuarter
                bpm = change.beatsPerMinute.toDouble().takeIf { it > 0.0 } ?: bpm
            }
            return elapsedMs + (target - cursorQuarter) * 60_000.0 / bpm
        }

        fun quarterAt(milliseconds: Double): Double {
            val target = milliseconds.coerceAtLeast(0.0)
            var cursorQuarter = 0.0
            var elapsedMs = 0.0
            var bpm = defaultBpm

            for (change in changes) {
                val changeQuarter = change.position.quarterNotes.toDouble()
                if (changeQuarter <= cursorQuarter) {
                    bpm = change.beatsPerMinute.toDouble().takeIf { it > 0.0 } ?: bpm
                    continue
                }
                val segmentMs = (changeQuarter - cursorQuarter) * 60_000.0 / bpm
                if (target <= elapsedMs + segmentMs) {
                    return cursorQuarter + (target - elapsedMs) * bpm / 60_000.0
                }
                elapsedMs += segmentMs
                cursorQuarter = changeQuarter
                bpm = change.beatsPerMinute.toDouble().takeIf { it > 0.0 } ?: bpm
            }
            return cursorQuarter + (target - elapsedMs) * bpm / 60_000.0
        }
    }

    companion object {
        const val DEFAULT_TEMPO_BPM = 120
        private const val DEFAULT_VELOCITY = 0.8f
    }
}
