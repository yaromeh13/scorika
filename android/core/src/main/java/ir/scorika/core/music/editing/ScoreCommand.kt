package ir.scorika.core.music.editing

import ir.scorika.core.music.model.*

sealed interface ScoreCommand {
    fun apply(score: Score): Score
    fun inverse(before: Score): ScoreCommand
    fun affectedElementIds(): Set<String>
}

data class ChangePitch(val noteId: String, val newPitch: Pitch?) : ScoreCommand {
    override fun apply(score: Score) = score.updateElement(noteId) { element ->
        require(element is Note) { "Element is not a note: " + noteId }
        element.copy(pitch = newPitch)
    }
    override fun inverse(before: Score): ScoreCommand {
        val note = before.findElement(noteId) as? Note ?: error("Note not found: " + noteId)
        return ChangePitch(noteId, note.pitch)
    }
    override fun affectedElementIds() = setOf(noteId)
}

data class ChangeDuration(val elementId: String, val newDuration: MusicalDuration) : ScoreCommand {
    override fun apply(score: Score) = score.updateElement(elementId) { element ->
        when (element) {
            is Note -> element.copy(duration = newDuration)
            is Rest -> element.copy(duration = newDuration)
        }
    }
    override fun inverse(before: Score): ScoreCommand {
        val element = before.findElement(elementId) ?: error("Element not found: " + elementId)
        return ChangeDuration(elementId, element.duration)
    }
    override fun affectedElementIds() = setOf(elementId)
}

data class DeleteElement(val elementId: String) : ScoreCommand {
    override fun apply(score: Score): Score {
        var found = false
        val parts = score.parts.map { part ->
            part.copy(measures = part.measures.map { measure ->
                val filtered = measure.elements.filterNot {
                    if (it.id == elementId) found = true
                    it.id == elementId
                }
                measure.copy(elements = filtered)
            })
        }
        require(found) { "Element not found: " + elementId }
        return score.copy(parts = parts)
    }
    override fun inverse(before: Score): ScoreCommand {
        val element = before.findElement(elementId) ?: error("Element not found: " + elementId)
        return AddElement(element)
    }
    override fun affectedElementIds() = setOf(elementId)
}

data class AddElement(val element: ScoreElement) : ScoreCommand {
    override fun apply(score: Score): Score {
        require(score.findElement(element.id) == null) { "Duplicate score element id: " + element.id }
        var inserted = false
        val parts = score.parts.map { part ->
            if (part.id != element.partId) part else part.copy(measures = part.measures.map { measure ->
                if (measure.id != element.measureId) measure else {
                    inserted = true
                    measure.copy(elements = measure.elements + element)
                }
            })
        }
        require(inserted) { "Target part or measure not found for element: " + element.id }
        return score.copy(parts = parts)
    }
    override fun inverse(before: Score) = DeleteElement(element.id)
    override fun affectedElementIds() = setOf(element.id)
}

data class CompositeCommand(val commands: List<ScoreCommand>) : ScoreCommand {
    override fun apply(score: Score) = commands.fold(score) { current, command -> command.apply(current) }
    override fun inverse(before: Score): ScoreCommand {
        var current = before
        val inverses = commands.map { command ->
            val inverse = command.inverse(current)
            current = command.apply(current)
            inverse
        }.asReversed()
        return CompositeCommand(inverses)
    }
    override fun affectedElementIds() = commands.flatMap { it.affectedElementIds() }.toSet()
}

data class ScoreChangeSet(
    val changedElementIds: Set<String>,
    val changedMeasureIds: Set<String>,
    val changedPartIds: Set<String>,
    val affectsLayout: Boolean,
    val affectsPlayback: Boolean,
    val revision: Long,
)

class ScoreEditor(initialScore: Score) {
    private data class HistoryEntry(val forward: ScoreCommand, val inverse: ScoreCommand)
    private val history = mutableListOf<HistoryEntry>()
    private var cursor = 0

    var score: Score = initialScore
        private set
    var revision: Long = 0L
        private set

    fun execute(command: ScoreCommand): ScoreChangeSet {
        val inverse = command.inverse(score)
        val before = score
        score = command.apply(score)
        while (history.size > cursor) history.removeAt(history.lastIndex)
        history += HistoryEntry(command, inverse)
        cursor++
        revision++
        return changeSet(command.affectedElementIds(), before, score)
    }

    fun undo(): ScoreChangeSet? {
        if (cursor == 0) return null
        val entry = history[cursor - 1]
        val before = score
        score = entry.inverse.apply(score)
        cursor--
        revision++
        return changeSet(entry.forward.affectedElementIds(), before, score)
    }

    fun redo(): ScoreChangeSet? {
        if (cursor >= history.size) return null
        val entry = history[cursor]
        val before = score
        score = entry.forward.apply(score)
        cursor++
        revision++
        return changeSet(entry.forward.affectedElementIds(), before, score)
    }

    private fun changeSet(ids: Set<String>, before: Score, after: Score): ScoreChangeSet {
        val elements = (ids.mapNotNull(before::findElement) + ids.mapNotNull(after::findElement))
        return ScoreChangeSet(
            changedElementIds = ids,
            changedMeasureIds = elements.map { it.measureId }.toSet(),
            changedPartIds = elements.map { it.partId }.toSet(),
            affectsLayout = true,
            affectsPlayback = true,
            revision = revision
        )
    }
}

private fun Score.findElement(id: String): ScoreElement? =
    parts.asSequence().flatMap { it.measures.asSequence() }
        .flatMap { it.elements.asSequence() }
        .firstOrNull { it.id == id }

private fun Score.updateElement(id: String, transform: (ScoreElement) -> ScoreElement): Score {
    var found = false
    val updatedParts = parts.map { part ->
        part.copy(measures = part.measures.map { measure ->
            measure.copy(elements = measure.elements.map { element ->
                if (element.id == id) {
                    found = true
                    transform(element)
                } else element
            })
        })
    }
    require(found) { "Element not found: " + id }
    return copy(parts = updatedParts)
}
