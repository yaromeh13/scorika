package ir.scorika.core.music.playback

import ir.scorika.core.music.model.MusicalDuration
import ir.scorika.core.music.model.MusicalPosition
import ir.scorika.core.music.model.Note
import ir.scorika.core.music.model.Pitch
import ir.scorika.core.music.model.Score
import ir.scorika.core.music.model.ScoreDiagnostic

data class PlannedNote(
    val noteId: String,
    val trackId: String,
    val position: MusicalPosition,
    val duration: MusicalDuration,
    val pitch: Pitch?,
    /** null means the source omitted velocity; the backend must apply an explicit policy. */
    val velocity16: Int?,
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
)

object PlaybackRouter {
    fun createDefaultTracks(score: Score): List<PlaybackTrack> = buildList {
        score.parts.forEach { part ->
            val sourceInstrument = part.instruments.firstOrNull()
            val isPiano = part.name.contains("piano", true) || part.instruments.any {
                (it.name?.contains("piano", true) == true) || (it.sound?.contains("piano", true) == true)
            }

            if (isPiano && part.staves.size >= 2) {
                part.staves.forEach { staff ->
                    val label = when (staff.number) {
                        1 -> "Upper staff"
                        2 -> "Lower staff"
                        else -> "Staff " + staff.number
                    }
                    add(
                        PlaybackTrack(
                            part.id + ":staff:" + staff.number,
                            part.name + " — " + label,
                            listOf(TrackSource(part.id, setOf(staff.number))),
                            sourceInstrument
                        )
                    )
                }
            } else {
                add(
                    PlaybackTrack(
                        part.id + ":all",
                        part.name,
                        listOf(TrackSource(part.id, part.staves.map { it.number }.toSet())),
                        sourceInstrument
                    )
                )
            }
        }
    }
}

object PlaybackPlanBuilder {
    fun build(score: Score, routing: PlaybackRoutingConfig = PlaybackRoutingConfig()): PlaybackPlan {
        val tracks = routing.explicitTracks.ifEmpty { PlaybackRouter.createDefaultTracks(score) }
        val settings = tracks.associate { it.id to (routing.trackSettings[it.id] ?: TrackSettings()) }
        val hasSolo = settings.values.any { it.solo }
        val activeTracks = tracks.filter { track ->
            val state = settings.getValue(track.id)
            !state.muted && (!hasSolo || state.solo)
        }
        val plannedTracks = activeTracks.map { track ->
            val state = settings.getValue(track.id)
            PlannedTrack(
                track,
                state,
                InstrumentResolver.resolve(track.sourceInstrument, state.instrumentOverride)
            )
        }
        val diagnostics = mutableListOf<ScoreDiagnostic>()
        val notes = mutableListOf<PlannedNote>()

        score.parts.forEach { part ->
            part.measures.flatMap { it.elements }.filterIsInstance<Note>().forEach { note ->
                val matches = activeTracks.filter { track ->
                    track.sources.any { source ->
                        source.partId == note.partId && note.staffNumber in source.staffNumbers
                    }
                }
                when (matches.size) {
                    0 -> Unit
                    1 -> notes += PlannedNote(
                        note.id, matches.single().id, note.position, note.duration, note.pitch, null
                    )
                    else -> diagnostics += ScoreDiagnostic(
                        "ambiguous-playback-route",
                        "Note " + note.id + " matches multiple tracks and was not scheduled."
                    )
                }
            }
        }

        val events = notes.flatMap { note ->
            listOf(
                PlaybackEvent.NoteOn(note.position, note.noteId, note.trackId, note.pitch, note.velocity16),
                PlaybackEvent.NoteOff(note.position + note.duration, note.noteId, note.trackId, note.pitch)
            )
        }.sortedWith(
            compareBy<PlaybackEvent> { it.position }
                .thenBy { if (it is PlaybackEvent.NoteOff) 0 else 1 }
                .thenBy { it.noteId }
        )
        return PlaybackPlan(score.id, plannedTracks, notes, events, diagnostics)
    }
}
