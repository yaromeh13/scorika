package ir.scorika.app.playback

import android.os.SystemClock
import ir.scorika.core.audio.AudioEngine
import ir.scorika.core.audio.NoOpAudioEngine
import ir.scorika.core.music.model.Score
import ir.scorika.core.music.playback.CoreTransport
import ir.scorika.core.music.playback.TransportSnapshot
import ir.scorika.core.music.playback.PlaybackEvent
import ir.scorika.core.music.playback.PlaybackPlan
import ir.scorika.core.music.playback.PlannedNote
import ir.scorika.core.music.playback.MidiChannelVolume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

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
    private data class ActiveNote(
        val trackId: String,
        val channel: Int,
        val key: Int,
        val cents: Int,
    )

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mutableState = MutableStateFlow(ScorePlaybackState())
    val state: StateFlow<ScorePlaybackState> = mutableState

    private val tempo = TempoTimeline(plan.tempoChanges.ifEmpty { score.tempoChanges }, defaultTempoBpm.toDouble())
    private var repeatEnabled = false
    private val durationQuarter = maxOf(
        plan.notes.maxOfOrNull {
            it.position.quarterNotes.toDouble() + it.duration.quarterNotes.toDouble()
        } ?: 0.0,
        plan.playableBars.maxOfOrNull { it.startQuarter + it.durationQuarter } ?: 0.0,
    )
    private val activeNotes = linkedMapOf<String, ActiveNote>()
    private val trackMuted = plan.tracks.associate { it.track.id to it.settings.muted }.toMutableMap()
    private val trackSolo = plan.tracks.associate { it.track.id to it.settings.solo }.toMutableMap()
    private val trackPrograms = plan.tracks.associate {
        it.track.id to (it.resolvedInstrument?.program ?: 0)
    }.toMutableMap()
    private val trackVolumes = plan.tracks.associate { plannedTrack ->
        plannedTrack.track.id to MidiChannelVolume.fromMusicXml(
            plannedTrack.track.sourceInstrument?.volumePercent,
            plannedTrack.settings.volume,
        )
    }
    private var playbackJob: Job? = null
    private var engine: AudioEngine? = null
    private var sustainEnabled = false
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
        publishTransport(isReady = true, playing = true)

        val futureEvents = plan.events.filter {
            it.position.quarterNotes.toDouble() >= startPosition
        }
        playbackJob = scope.launch {
            val progressJob = launch {
                while (isActive) {
                    publishTransport(isReady = true, playing = true)
                    delay(50L)
                }
            }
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
            progressJob.cancel()
            releaseActiveNotes()
            if (repeatEnabled) {
                positionQuarter = 0.0
                mutableState.value = ScorePlaybackState(ScorePlaybackStatus.READY)
                publishTransport(isReady = true, playing = false)
                play()
            } else {
                positionQuarter = durationQuarter
                mutableState.value = ScorePlaybackState(ScorePlaybackStatus.COMPLETED)
                publishTransport(isReady = true, playing = false)
            }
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
        releaseActiveNotesForTransportChange()
        mutableState.value = ScorePlaybackState(ScorePlaybackStatus.PAUSED)
        publishTransport(isReady = true, playing = false, paused = true)
    }

    fun stop() {
        playbackJob?.cancel()
        playbackJob = null
        releaseActiveNotes()
        positionQuarter = 0.0
        mutableState.value = ScorePlaybackState(ScorePlaybackStatus.READY)
        publishTransport(isReady = true, playing = false)
    }

    fun seekToQuarter(quarter: Double) {
        val wasPlaying = mutableState.value.status == ScorePlaybackStatus.PLAYING
        playbackJob?.cancel()
        playbackJob = null
        releaseActiveNotesForTransportChange()
        positionQuarter = quarter.coerceIn(0.0, durationQuarter)
        mutableState.value = ScorePlaybackState(
            if (wasPlaying) ScorePlaybackStatus.READY else ScorePlaybackStatus.PAUSED
        )
        publishTransport(isReady = plan.events.isNotEmpty(), playing = false, paused = !wasPlaying)
        if (wasPlaying) play()
    }

    fun setTrackMuted(trackId: String, muted: Boolean) {
        if (trackId !in trackMuted) return
        trackMuted[trackId] = muted
        if (!isTrackAudible(trackId)) releaseTrackNotes(trackId)
    }

    fun setTrackSolo(trackId: String, solo: Boolean) {
        if (trackId !in trackSolo) return
        trackSolo[trackId] = solo
        activeNotes.values.map { it.trackId }.distinct()
            .filterNot(::isTrackAudible)
            .forEach(::releaseTrackNotes)
    }

    fun setTrackInstrument(trackId: String, program: Int) {
        if (trackId !in trackPrograms) return
        trackPrograms[trackId] = program.coerceIn(0, 127)
    }

    private fun isTrackAudible(trackId: String): Boolean {
        if (trackMuted[trackId] == true) return false
        val hasSolo = trackSolo.values.any { it }
        return !hasSolo || trackSolo[trackId] == true
    }

    private fun releaseTrackNotes(trackId: String) {
        val target = engine ?: return
        val releasedChannels = linkedSetOf<Int>()
        val iterator = activeNotes.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (entry.value.trackId == trackId) {
                target.noteOff(entry.value.channel, entry.value.key)
                releasedChannels += entry.value.channel
                iterator.remove()
            }
        }
        releasedChannels.forEach { channel ->
            if (activeNotes.values.none { it.channel == channel }) target.setPitchBend(channel, 0)
        }
        mutableState.value = mutableState.value.copy(activeNoteIds = activeNotes.keys.toSet())
    }

    fun setRepeatEnabled(enabled: Boolean) {
        repeatEnabled = enabled
        publishTransport(isReady = plan.events.isNotEmpty(), playing = mutableState.value.status == ScorePlaybackStatus.PLAYING, paused = mutableState.value.status == ScorePlaybackStatus.PAUSED)
    }

    fun tempoBpmAt(quarter: Double = positionQuarter): Int =
        tempo.bpmAt(quarter).roundToInt()

    fun setTempoBpm(bpm: Int) {
        val safeBpm = bpm.coerceIn(40, 240)
        val isPlaying = mutableState.value.status == ScorePlaybackStatus.PLAYING
        val currentQuarter = if (isPlaying) {
            val elapsed = (SystemClock.elapsedRealtime() - startedAtElapsed).toDouble()
            tempo.quarterAt(startedAtTimelineMs + elapsed)
                .coerceIn(0.0, durationQuarter)
        } else {
            positionQuarter
        }

        // Change the global playback-rate multiplier, not the score's tempo map.
        // This keeps all MusicXML tempo changes and their relative proportions.
        tempo.setBpmAt(currentQuarter, safeBpm.toDouble())
        if (isPlaying) {
            positionQuarter = currentQuarter
            startedAtTimelineMs = tempo.millisAt(currentQuarter)
            startedAtElapsed = SystemClock.elapsedRealtime()
        }
        publishTransport(
            isReady = plan.events.isNotEmpty(),
            playing = isPlaying,
            paused = mutableState.value.status == ScorePlaybackStatus.PAUSED,
        )
    }

    private fun publishTransport(isReady: Boolean, playing: Boolean, paused: Boolean = false) {
        val quarter = if (playing) {
            tempo.quarterAt(startedAtTimelineMs + (SystemClock.elapsedRealtime() - startedAtElapsed))
                .coerceIn(0.0, durationQuarter)
        } else positionQuarter
        CoreTransport.update(
            TransportSnapshot(
                title = CoreTransport.current().title,
                isReady = isReady,
                isPlaying = playing,
                isPaused = paused,
                positionMillis = tempo.millisAt(quarter).toLong().coerceAtLeast(0L),
                positionQuarter = quarter,
                durationMillis = tempo.millisAt(durationQuarter).toLong().coerceAtLeast(0L),
                tempoBpm = tempo.bpmAt(quarter).roundToInt(),
                repeatEnabled = repeatEnabled,
            )
        )
    }

    fun setSustainEnabled(enabled: Boolean): Boolean {
        val target = engine ?: engineProvider()
        if (target === NoOpAudioEngine) return false
        engine = target
        var applied = true
        for (channel in 0..15) {
            val channelApplied = target.setSustainEnabled(channel, enabled)
            applied = channelApplied && applied
        }
        if (!applied) {
            for (channel in 0..15) target.setSustainEnabled(channel, sustainEnabled)
            return false
        }
        sustainEnabled = enabled
        return true
    }

    fun close() {
        stop()
        if (sustainEnabled) setSustainEnabled(false)
        scope.cancel()
        engine = null
    }

    private fun dispatch(target: AudioEngine, event: PlaybackEvent) {
        when (event) {
            is PlaybackEvent.NoteOn -> startNote(
                target, event.noteId, event.trackId, event.pitch, event.velocity16
            )
            is PlaybackEvent.NoteOff -> {
                val active = activeNotes.remove(event.noteId) ?: return
                target.noteOff(active.channel, active.key)
                if (activeNotes.values.none { it.channel == active.channel }) {
                    target.setPitchBend(active.channel, 0)
                }
            }
        }
    }

    private fun channelForCents(trackId: String, cents: Int): Int? {
        // A MIDI channel has one CC7/program/pitch-bend state. Reuse it only for
        // notes belonging to the same track with the same active pitch bend.
        if (activeNotes.values.any { it.trackId == trackId && it.cents == cents }) {
            return activeNotes.values.first { it.trackId == trackId && it.cents == cents }.channel
        }
        // Different tracks must not share a channel: their CC7 volume and programs
        // are independent, and changing either would affect already sounding notes.
        return (0..15).firstOrNull { channel -> activeNotes.values.none { it.channel == channel } }
    }

    private fun startNote(target: AudioEngine, note: PlannedNote) {
        startNote(target, note.noteId, note.trackId, note.pitch, note.velocity16)
    }

    private fun startNote(
        target: AudioEngine,
        noteId: String,
        trackId: String,
        pitch: ir.scorika.core.music.model.Pitch?,
        velocity16: Int?,
    ) {
        if (!isTrackAudible(trackId)) return
        val midiPitch = pitch?.midiPitch() ?: return
        val channel = channelForCents(trackId, midiPitch.cents) ?: return
        if (midiPitch.cents != 0 && !target.setPitchBend(channel, midiPitch.cents)) return
        if (midiPitch.cents == 0 && activeNotes.values.none { it.channel == channel }) {
            target.setPitchBend(channel, 0)
        }
        target.setChannelVolume(channel, trackVolumes[trackId] ?: MidiChannelVolume.DEFAULT_CC7)
        target.setProgram(channel, trackPrograms[trackId] ?: 0)
        val velocity = velocity16?.let { it / 65535f } ?: DEFAULT_VELOCITY
        target.noteOn(channel, midiPitch.key, velocity.coerceIn(0f, 1f))
        activeNotes[noteId] = ActiveNote(trackId, channel, midiPitch.key, midiPitch.cents)
    }

    private fun noteEnd(note: PlannedNote): Double =
        note.position.quarterNotes.toDouble() + note.playbackDuration.quarterNotes.toDouble()

    private fun releaseActiveNotes() {
        val target = engine
        if (target != null) {
            val channels = activeNotes.values.map { it.channel }.toSet()
            activeNotes.values.forEach { target.noteOff(it.channel, it.key) }
            channels.forEach { target.setPitchBend(it, 0) }
        }
        activeNotes.clear()
    }

    /** Pause/seek must silence current notes without changing the user's pedal setting. */
    private fun releaseActiveNotesForTransportChange() {
        val target = engine
        if (target == null || !sustainEnabled) {
            releaseActiveNotes()
            return
        }
        for (channel in 0..15) target.setSustainEnabled(channel, false)
        releaseActiveNotes()
        for (channel in 0..15) target.setSustainEnabled(channel, true)
    }

    private class TempoTimeline(
        changes: List<ir.scorika.core.music.model.TempoChange>,
        private val defaultBpm: Double,
    ) {
        private val changes = changes.sortedBy { it.position.quarterNotes }
        private var speedMultiplier = 1.0
        private var timeOffsetMs = 0.0

        fun bpmAt(position: Double): Double = baseBpmAt(position) * speedMultiplier

        fun setBpmAt(position: Double, bpm: Double) {
            val baseBpm = baseBpmAt(position)
            if (baseBpm > 0.0 && bpm > 0.0) {
                val currentTimelineMs = millisAt(position)
                speedMultiplier = bpm / baseBpm
                // Keep the displayed playhead time continuous when speed changes.
                timeOffsetMs = currentTimelineMs - baseMillisAt(position) / speedMultiplier
            }
        }

        fun millisAt(position: Double): Double =
            baseMillisAt(position) / speedMultiplier + timeOffsetMs

        fun quarterAt(milliseconds: Double): Double =
            baseQuarterAt((milliseconds - timeOffsetMs) * speedMultiplier)

        private fun baseBpmAt(position: Double): Double {
            val target = position.coerceAtLeast(0.0)
            var bpm = defaultBpm
            for (change in changes) {
                if (change.position.quarterNotes.toDouble() > target) break
                bpm = change.beatsPerMinute.toDouble().takeIf { it > 0.0 } ?: bpm
            }
            return bpm
        }

        private fun baseMillisAt(position: Double): Double {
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

        private fun baseQuarterAt(milliseconds: Double): Double {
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
