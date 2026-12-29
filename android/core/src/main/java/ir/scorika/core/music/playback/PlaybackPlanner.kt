package ir.scorika.core.music.playback

import ir.scorika.core.music.model.MusicalDuration
import ir.scorika.core.music.model.MusicalPosition
import ir.scorika.core.music.model.Note
import ir.scorika.core.music.model.Pitch
import ir.scorika.core.music.model.Rational
import ir.scorika.core.music.model.Score
import ir.scorika.core.music.model.ScoreDiagnostic
import ir.scorika.core.music.model.TempoChange

data class PlannedNote(
    val noteId: String,
    val trackId: String,
    val position: MusicalPosition,
    /** Written duration keeps the score timeline intact. */
    val duration: MusicalDuration,
    val pitch: Pitch?,
    val velocity16: Int?,
    /** Audible gate duration after articulation; defaults to the written duration. */
    val playbackDuration: MusicalDuration = duration,
)
sealed interface PlaybackEvent {
    val position: MusicalPosition
    val noteId: String
    val trackId: String
    data class NoteOff(
        override val position: MusicalPosition,
        override val noteId: String,
        override val trackId: String,
        val pitch: Pitch?,
    ) : PlaybackEvent
    data class NoteOn(
        override val position: MusicalPosition,
        override val noteId: String,
        override val trackId: String,
        val pitch: Pitch?,
        val velocity16: Int?,
    ) : PlaybackEvent
}
data class PlannedTrack(
    val track: PlaybackTrack,
    val settings: TrackSettings,
    val resolvedInstrument: ResolvedInstrument?,
)
data class PlaybackPlan(
    val scoreId: String,
    val tracks: List<PlannedTrack>,
    val notes: List<PlannedNote>,
    val events: List<PlaybackEvent>,
    val diagnostics: List<ScoreDiagnostic>,
    val playableBars: List<PlaybackBar> = emptyList(),
    val tempoChanges: List<TempoChange> = emptyList(),
)
data class PlaybackBar(
    val index: Int,
    val sourceMeasureId: String,
    val sourceMeasureIndex: Int,
    val measureNumber: String,
    val startQuarter: Double,
    val durationQuarter: Double,
)

object PlaybackRouter {
    /** The web player creates one independent playback track for every MusicXML staff. */
    fun createDefaultTracks(score: Score): List<PlaybackTrack> = buildList {
        var trackNumber = 1
        score.parts.forEach { part ->
            val sourceInstrument = part.instruments.firstOrNull()
            part.staves.forEach { staff ->
                add(
                    PlaybackTrack(
                        id = part.id + ":staff:" + staff.number,
                        name = "Track " + trackNumber,
                        sources = listOf(TrackSource(part.id, setOf(staff.number))),
                        sourceInstrument = sourceInstrument
                    )
                )
                trackNumber++
            }
        }
    }
}

object PlaybackPlanBuilder {
    private data class MeasureOccurrence(val measureIndex: Int, val startQuarter: Rational)

    fun build(score: Score, routing: PlaybackRoutingConfig = PlaybackRoutingConfig()): PlaybackPlan {
        val tracks = routing.explicitTracks.ifEmpty { PlaybackRouter.createDefaultTracks(score) }
        val settings = tracks.associate { it.id to (routing.trackSettings[it.id] ?: TrackSettings()) }
        // Keep every track in the plan. Mute/Solo are live controls, not reasons to
        // remove a track from the timeline or from the track-bar UI.
        val plannedTracks = tracks.map { track ->
            val state = settings.getValue(track.id)
            PlannedTrack(track, state, InstrumentResolver.resolve(track.sourceInstrument, state.instrumentOverride))
        }
        val diagnostics = mutableListOf<ScoreDiagnostic>()
        val referenceMeasures = score.parts.firstOrNull()?.measures.orEmpty()
        val occurrences = expandMeasureOrder(score, referenceMeasures)
        val playableBars = mutableListOf<PlaybackBar>()
        val notes = mutableListOf<PlannedNote>()
        val expandedTempos = mutableListOf<TempoChange>()
        var timelineEnd = Rational.ZERO

        occurrences.forEachIndexed { occurrenceIndex, occurrence ->
            val measure = referenceMeasures.getOrNull(occurrence.measureIndex) ?: return@forEachIndexed
            val start = occurrence.startQuarter
            val duration = measure.duration.quarterNotes.toDouble().coerceAtLeast(0.0)
            playableBars += PlaybackBar(
                index = occurrenceIndex,
                sourceMeasureId = measure.id,
                sourceMeasureIndex = measure.index,
                measureNumber = measure.number,
                startQuarter = start.toDouble(),
                durationQuarter = duration
            )
            timelineEnd = maxOf(timelineEnd, start + measure.duration.quarterNotes)

            score.parts.forEach { part ->
                val partMeasure = part.measures.getOrNull(occurrence.measureIndex) ?: return@forEach
                val sourceStart = partMeasure.start.quarterNotes
                partMeasure.elements.filterIsInstance<Note>().forEach { note ->
                    val matches = tracks.filter { track ->
                        track.sources.any { source ->
                            source.partId == note.partId && note.staffNumber in source.staffNumbers
                        }
                    }
                    when (matches.size) {
                        0 -> Unit
                        1 -> {
                            val relative = note.position.quarterNotes - sourceStart
                            notes += PlannedNote(
                                noteId = note.id + "@play:" + occurrenceIndex,
                                trackId = matches.single().id,
                                position = MusicalPosition(start + relative),
                                duration = note.duration,
                                playbackDuration = articulationGateDuration(note),
                                pitch = note.pitch,
                                velocity16 = null
                            )
                        }
                        else -> diagnostics += ScoreDiagnostic(
                            "ambiguous-playback-route",
                            "Note " + note.id + " matches multiple tracks and was not scheduled."
                        )
                    }
                }
            }

            score.tempoChanges.filter { change ->
                change.position.quarterNotes >= measure.start.quarterNotes &&
                    change.position.quarterNotes < measure.start.quarterNotes + measure.duration.quarterNotes
            }.forEach { change ->
                val relative = change.position.quarterNotes - measure.start.quarterNotes
                expandedTempos += TempoChange(
                    MusicalPosition(start + relative),
                    change.beatsPerMinute
                )
            }
        }

        // A tempo change at the very end belongs to the final timeline boundary.
        val lastMeasure = referenceMeasures.lastOrNull()
        if (lastMeasure != null) {
            score.tempoChanges.filter { it.position.quarterNotes >= lastMeasure.start.quarterNotes + lastMeasure.duration.quarterNotes }
                .forEach { change ->
                    expandedTempos += TempoChange(
                        MusicalPosition(timelineEnd),
                        change.beatsPerMinute
                    )
                }
        }

        val events = notes.flatMap { note ->
            listOf(
                PlaybackEvent.NoteOn(note.position, note.noteId, note.trackId, note.pitch, note.velocity16),
                PlaybackEvent.NoteOff(note.position + note.playbackDuration, note.noteId, note.trackId, note.pitch)
            )
        }.sortedWith(
            compareBy<PlaybackEvent> { it.position }
                .thenBy { if (it is PlaybackEvent.NoteOff) 0 else 1 }
                .thenBy { it.noteId }
        )
        return PlaybackPlan(
            score.id, plannedTracks, notes, events, diagnostics,
            playableBars, expandedTempos.distinctBy { it.position to it.beatsPerMinute }
        )
    }

    /**
     * Staccato changes only the sounding gate, never the written score duration.
     * Tied notes retain their full duration so a tie is not broken by articulation.
     */
    private fun articulationGateDuration(note: Note): MusicalDuration {
        if (note.notation.ties.isNotEmpty()) return note.duration
        val articulations = note.notation.articulations.map { it.lowercase() }.toSet()
        val ratio = when {
            "staccatissimo" in articulations -> Rational.of(1, 4)
            "staccato" in articulations -> Rational.of(1, 2)
            else -> Rational.ONE
        }
        return MusicalDuration(note.duration.quarterNotes * ratio)
    }

    private fun expandMeasureOrder(
        score: Score,
        measures: List<ir.scorika.core.music.model.Measure>,
    ): List<MeasureOccurrence> {
        if (measures.isEmpty()) return emptyList()
        val markers = score.repeats.groupBy { it.measureId }
        var index = 0
        var repeatStart = 0
        val passes = mutableMapOf<Int, Int>()
        val output = mutableListOf<MeasureOccurrence>()
        var cursor = Rational.ZERO
        var guard = 0
        while (index < measures.size && guard++ < MAX_PLAYBACK_MEASURES) {
            val measure = measures[index]
            val measureMarkers = markers[measure.id].orEmpty()
            if (measureMarkers.any { it.direction.equals("forward", true) }) {
                repeatStart = index
            }
            output += MeasureOccurrence(index, cursor)
            cursor += measure.duration.quarterNotes

            val backward = measureMarkers.firstOrNull { it.direction.equals("backward", true) }
            if (backward != null) {
                val count = passes[repeatStart] ?: 1
                val totalPasses = (backward.times?.takeIf { it > 0 } ?: 2).coerceAtMost(MAX_PLAYBACK_MEASURES)
                if (count < totalPasses) {
                    passes[repeatStart] = count + 1
                    index = repeatStart
                    continue
                }
                passes.remove(repeatStart)
            }
            index++
        }
        return output
    }

    private const val MAX_PLAYBACK_MEASURES = 20_000
}
