package ir.scorika.core.music.layout

import ir.scorika.core.music.model.Measure
import ir.scorika.core.music.model.Note
import ir.scorika.core.music.model.Part
import ir.scorika.core.music.model.Pitch
import ir.scorika.core.music.model.Rest
import ir.scorika.core.music.model.Score
import ir.scorika.core.music.model.ScoreElement
import ir.scorika.core.music.model.NoteStep

data class LayoutRect(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    fun contains(x: Float, y: Float) = x >= left && x <= right && y >= top && y <= bottom
}
data class StaffLayout(
    val partId: String,
    val staffNumber: Int,
    val top: Float,
    val left: Float,
    val right: Float,
    val clefSign: String?,
)
data class MeasureLayout(
    val partId: String,
    val measureId: String,
    val index: Int,
    val left: Float,
    val right: Float,
)
data class LayoutElement(
    val scoreElementId: String,
    val partId: String,
    val staffNumber: Int,
    val bounds: LayoutRect,
    val centerX: Float,
    val centerY: Float,
    val isRest: Boolean,
)
data class NotationLayout(
    val contentWidth: Float,
    val contentHeight: Float,
    val staffs: List<StaffLayout>,
    val measures: List<MeasureLayout>,
    val elements: List<LayoutElement>,
) {
    fun hitTest(x: Float, y: Float): String? =
        elements.lastOrNull { it.bounds.contains(x, y) }?.scoreElementId
}
data class NotationLayoutConfig(
    val leftMargin: Float = 28f,
    val topMargin: Float = 28f,
    val minimumMeasureWidth: Float = 132f,
    val widthPerQuarter: Float = 72f,
    val staffLineSpacing: Float = 10f,
    val staffRowGap: Float = 38f,
    val partGap: Float = 38f,
)

object NotationLayoutEngine {
    fun layout(score: Score, config: NotationLayoutConfig = NotationLayoutConfig()): NotationLayout {
        val maxMeasures = score.parts.maxOfOrNull { it.measures.size } ?: 0
        val widths = (0 until maxMeasures).map { index ->
            val duration = score.parts.mapNotNull { it.measures.getOrNull(index)?.duration?.quarterNotes }
                .maxOrNull()?.toDouble() ?: 0.0
            maxOf(config.minimumMeasureWidth, duration.toFloat() * config.widthPerQuarter)
        }
        val lefts = mutableListOf<Float>()
        var x = config.leftMargin
        widths.forEach { width -> lefts += x; x += width }

        val staffs = mutableListOf<StaffLayout>()
        val measureLayouts = mutableListOf<MeasureLayout>()
        val elements = mutableListOf<LayoutElement>()
        var y = config.topMargin

        score.parts.forEach { part ->
            part.staves.forEach { staff ->
                val clef = staff.clefChanges.lastOrNull()?.sign
                staffs += StaffLayout(part.id, staff.number, y, config.leftMargin, x, clef)
                y += 50f + config.staffRowGap
            }
            y += config.partGap

            part.measures.forEach { measure ->
                val measureLeft = lefts.getOrElse(measure.index) { config.leftMargin }
                val measureWidth = widths.getOrElse(measure.index) { config.minimumMeasureWidth }
                val measureRight = measureLeft + measureWidth
                measureLayouts += MeasureLayout(part.id, measure.id, measure.index, measureLeft, measureRight)
                measure.elements.forEach { element ->
                    val staff = staffs.lastOrNull {
                        it.partId == part.id && it.staffNumber == element.staffNumber
                    } ?: staffs.firstOrNull { it.partId == part.id }
                    val staffTop = staff?.top ?: config.topMargin
                    val local = (element.position.quarterNotes - measure.start.quarterNotes).toDouble()
                    val duration = measure.duration.quarterNotes.toDouble().takeIf { it > 0.0 } ?: 1.0
                    val centerX = measureLeft + (local / duration).toFloat().coerceIn(0f, 1f) * measureWidth
                    val centerY = if (element is Note) {
                        staffTop + noteVerticalOffset(element.pitch, staff?.clefSign)
                    } else {
                        staffTop + 20f
                    }
                    elements += LayoutElement(
                        element.id, part.id, element.staffNumber,
                        LayoutRect(centerX - 9f, centerY - 7f, centerX + 9f, centerY + 7f),
                        centerX, centerY, element is Rest
                    )
                }
            }
        }

        return NotationLayout(
            contentWidth = x + config.leftMargin,
            contentHeight = y + config.topMargin,
            staffs = staffs,
            measures = measureLayouts,
            elements = elements
        )
    }

    private fun noteVerticalOffset(pitch: Pitch?, clef: String?): Float {
        if (pitch == null) return 20f
        val stepIndex = when (pitch.step) {
            NoteStep.C -> 0; NoteStep.D -> 1; NoteStep.E -> 2; NoteStep.F -> 3
            NoteStep.G -> 4; NoteStep.A -> 5; NoteStep.B -> 6
        }
        val absolute = pitch.octave * 7 + stepIndex
        val bottomLine = if (clef.equals("F", true)) 2 * 7 + 4 else 4 * 7 + 2
        return 40f - (absolute - bottomLine) * 5f
    }
}
