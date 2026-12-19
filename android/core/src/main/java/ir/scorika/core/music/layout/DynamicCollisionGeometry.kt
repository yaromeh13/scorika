package ir.scorika.core.music.layout

import ir.scorika.core.music.model.Note

/**
 * Native approximation of OSMD's skyline/bottomline collision checks for
 * instantaneous dynamics. Extents are evaluated only for elements whose
 * horizontal bounds overlap the dynamic label.
 */
internal object DynamicCollisionGeometry {
    fun topExtent(element: LayoutElement, staffTop: Float): Float {
        val note = element.note ?: return element.bounds.top
        val stemUp = stemUp(note, element, staffTop)
        var top = minOf(element.bounds.top, element.centerY - 12f)
        if (hasStem(note) && stemUp) {
            top = minOf(top, element.centerY - 36f - flagExtension(note))
        }
        if (!stemUp && note.notation.articulations.isNotEmpty()) {
            top = minOf(top, element.centerY - 24f -
                (note.notation.articulations.size - 1) * 5f)
        }
        return top
    }

    fun bottomExtent(element: LayoutElement, staffTop: Float): Float {
        val note = element.note ?: return element.bounds.bottom
        val stemUp = stemUp(note, element, staffTop)
        var bottom = maxOf(element.bounds.bottom, element.centerY + 12f)
        if (hasStem(note) && !stemUp) {
            bottom = maxOf(bottom, element.centerY + 36f + flagExtension(note))
        }
        if (stemUp && note.notation.articulations.isNotEmpty()) {
            bottom = maxOf(bottom, element.centerY + 24f +
                (note.notation.articulations.size - 1) * 5f)
        }
        return bottom
    }

    private fun stemUp(note: Note, element: LayoutElement, staffTop: Float): Boolean =
        when (note.notation.stemDirection?.lowercase()) {
            "up", "none" -> true
            "down" -> false
            else -> element.centerY >= staffTop + 20f
        }

    private fun hasStem(note: Note): Boolean {
        if (note.notation.stemDirection.equals("none", true)) return false
        val type = note.notation.noteType?.lowercase()
        if (type in setOf("whole", "breve", "long")) return false
        return note.duration.quarterNotes.toDouble() < 4.0
    }

    private fun flagExtension(note: Note): Float =
        if (note.duration.quarterNotes.toDouble() < 1.0 &&
            note.notation.beams.none { it.value in setOf("begin", "continue", "end") }
        ) 9f else 0f
}
