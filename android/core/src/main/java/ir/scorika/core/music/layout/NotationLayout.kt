package ir.scorika.core.music.layout

import ir.scorika.core.music.model.*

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
    val clefChanges: List<ClefChange>,
)

data class MeasureLayout(
    val partId: String,
    val measureId: String,
    val index: Int,
    val number: String,
    val left: Float,
    val right: Float,
    val prefixWidth: Float,
    val keySignature: KeySignature?,
    val timeSignature: TimeSignature?,
    val keySignatures: List<KeySignature> = emptyList(),
    val keySignatureChanges: List<KeySignatureChange> = emptyList(),
    val eventOffsets: Map<Rational, Float> = emptyMap(),
    val showKeySignature: Boolean,
    val showTimeSignature: Boolean,
    val barlines: List<BarlineMark>,
) {
    /**
     * VexFlow's web renderer omits the default label "1" on the opening measure.
     * Preserve explicit non-default XML labels and show every subsequent measure.
     */
    val displayNumber: String?
        get() {
            val printed = when {
                number.isBlank() || number == "0" -> (index + 1).toString()
                else -> number
            }
            return printed.takeIf { it.isNotBlank() && (index > 0 || it != "1") }
        }
}

data class DynamicLayout(
    val partId: String,
    val staffNumber: Int,
    val x: Float,
    val y: Float,
    val value: String,
    val displayText: String = value,
    val glyphName: String? = null,
    val fontSize: Float = 23f,
    val placement: String = "below",
    val color: String? = null,
    val fontFamily: String? = null,
    val fontStyle: String? = null,
    val fontWeight: String? = null,
    val printObject: Boolean = true,
    val width: Float = fontSize,
)

data class DynamicWedgeLayout(
    val partId: String, val staffNumber: Int, val startX: Float, val endX: Float,
    val centerY: Float, val startSpread: Float, val endSpread: Float,
    val crescendo: Boolean, val lineType: String?, val niente: Boolean,
)

data class LayoutElement(
    val scoreElementId: String,
    val partId: String,
    val measureId: String,
    val staffNumber: Int,
    val bounds: LayoutRect,
    val centerX: Float,
    val centerY: Float,
    val isRest: Boolean,
    val note: Note? = null,
    val rest: Rest? = null,
)

data class NotationLayout(
    val contentWidth: Float,
    val contentHeight: Float,
    val staffs: List<StaffLayout>,
    val measures: List<MeasureLayout>,
    val elements: List<LayoutElement>,
    val dynamics: List<DynamicLayout> = emptyList(),
    val dynamicWedges: List<DynamicWedgeLayout> = emptyList(),
) {
    fun hitTest(x: Float, y: Float): String? =
        elements.lastOrNull { it.bounds.contains(x, y) }?.scoreElementId
}

data class NotationLayoutConfig(
    val leftMargin: Float = 28f,
    val rightMargin: Float = 28f,
    val topMargin: Float = 34f,
    val minimumMeasureWidth: Float = 156f,
    val widthPerQuarter: Float = 58f,
    val minimumEventSpacing: Float = 28f,
    val noteInset: Float = 18f,
    val staffLineSpacing: Float = 10f,
    val staffRowGap: Float = 30f,
    val partGap: Float = 34f,
    val bottomMargin: Float = 24f,
)

object NotationLayoutEngine {
    fun layout(score: Score, config: NotationLayoutConfig = NotationLayoutConfig()): NotationLayout {
        val maxMeasures = score.parts.maxOfOrNull { it.measures.size } ?: 0
        val measureMetrics = (0 until maxMeasures).map { index ->
            val candidates = score.parts.mapNotNull { part ->
                part.measures.getOrNull(index)?.let { measure ->
                    val duration = measure.duration.quarterNotes.toDouble().coerceAtLeast(0.25)
                    val previous = part.measures.getOrNull(index - 1)
                    val currentKeys = measure.keySignatures.ifEmpty { listOfNotNull(measure.keySignature) }
                    val previousKeys = previous?.let {
                        it.keySignatures.ifEmpty { listOfNotNull(it.keySignature) }
                    }.orEmpty()
                    val showKey = index == 0 || currentKeys != previousKeys
                    val showTime = index == 0 || measure.timeSignature != previous?.timeSignature
                    val clefAtStart = part.staves.any { staff ->
                        staff.clefChanges.any { it.position.quarterNotes == measure.start.quarterNotes }
                    }
                    val clefWidth = if (index == 0 || clefAtStart) 58f else 8f
                    val keyWidth = if (showKey) {
                        currentKeys.filter { it.printObject }.maxOfOrNull { key ->
                            val count = if (key.alterations.isNotEmpty()) key.alterations.size
                                else kotlin.math.abs(key.fifths).coerceAtMost(8)
                            val cancellation = kotlin.math.abs(key.cancelFifths ?: 0).coerceAtMost(8)
                            count * 22f + cancellation * 18f +
                                if (count + cancellation == 0) 0f else 5f
                        } ?: 0f
                    } else 0f
                    val timeWidth = if (showTime && measure.timeSignature != null) {
                        // VexFlow's 30pt music font is about 40 CSS px, plus 15px
                        // padding on each side. Core reserves conservatively; Android measures Bravura.
                        maxOf(
                            measure.timeSignature.beats.toString().length,
                            measure.timeSignature.beatType.toString().length
                        ) * 24f + 30f
                    } else 0f
                    val noteEventExtras = measure.elements
                        .groupBy { it.position.quarterNotes - measure.start.quarterNotes }
                        .mapValues { (_, events) ->
                            val notes = events.filterIsInstance<Note>()
                            // Reserve a conservative glyph column for each simultaneous accidental.
                            val accidentalWidth = notes.count {
                                !it.notation.accidental.isNullOrBlank()
                            } * 18f
                            val restDots = events.filterIsInstance<Rest>().maxOfOrNull { it.dots.coerceIn(0, 4) } ?: 0
                            val dotCount = maxOf(
                                notes.maxOfOrNull { it.notation.dots.coerceIn(0, 4) } ?: 0,
                                restDots
                            )
                            val dotWidth = dotCount * 4f
                            val chordWidth = if (notes.any { it.chordGroupId != null }) 3f else 0f
                            accidentalWidth + dotWidth + chordWidth
                        }
                    val keyChangeExtras = measure.keySignatureChanges
                        .filter { it.position.quarterNotes > measure.start.quarterNotes }
                        .groupBy { it.position.quarterNotes - measure.start.quarterNotes }
                        .mapValues { (_, changes) ->
                            changes.maxOfOrNull { change ->
                                change.changedSignatures.filter { it.printObject }.maxOfOrNull { key ->
                                    val count = if (key.alterations.isNotEmpty()) key.alterations.size
                                        else kotlin.math.abs(key.fifths).coerceAtMost(8)
                                    count * 22f + kotlin.math.abs(key.cancelFifths ?: 0).coerceAtMost(8) * 18f + 5f
                                } ?: 0f
                            } ?: 0f
                        }
                    val dynamicEventExtras = score.dynamics.filter { mark ->
                        mark.partId == part.id && mark.printObject &&
                            mark.position.quarterNotes >= measure.start.quarterNotes &&
                            mark.position.quarterNotes < measure.start.quarterNotes + measure.duration.quarterNotes
                    }.groupBy { it.position.quarterNotes - measure.start.quarterNotes }
                        .mapValues { (_, marks) -> marks.sumOf { mark ->
                            val size = mark.fontSize ?: (config.staffLineSpacing * 2.3f)
                            (maxOf(size * mark.displayText.length * 0.62f, size) + 4f).toDouble()
                        }.toFloat() }
                    val eventExtras = (noteEventExtras.keys + keyChangeExtras.keys + dynamicEventExtras.keys)
                        .associateWith { position ->
                            (noteEventExtras[position] ?: 0f) + (keyChangeExtras[position] ?: 0f) +
                                (dynamicEventExtras[position] ?: 0f)
                        }
                    MeasureCandidate(
                        prefix = clefWidth + keyWidth + timeWidth,
                        duration = duration,
                        eventExtras = eventExtras
                    )
                }
            }
            val prefix = candidates.maxOfOrNull { it.prefix } ?: 12f
            val duration = candidates.maxOfOrNull { it.duration } ?: 4.0
            val eventPositions = candidates.flatMap { it.eventExtras.keys }.distinct().sorted()
            val extras = eventPositions.associateWith { position ->
                candidates.maxOfOrNull { it.eventExtras[position] ?: 0f } ?: 0f
            }
            val gaps = eventPositions.zipWithNext { left, right ->
                config.minimumEventSpacing + ((extras[left] ?: 0f) + (extras[right] ?: 0f)) / 2f
            }
            val firstExtra = eventPositions.firstOrNull()?.let { extras[it] ?: 0f } ?: 0f
            val lastExtra = eventPositions.lastOrNull()?.let { extras[it] ?: 0f } ?: 0f
            val minimumSpan = firstExtra / 2f + lastExtra / 2f + gaps.sum()
            val rhythmic = maxOf(duration.toFloat() * config.widthPerQuarter, minimumSpan)
            val remaining = (rhythmic - minimumSpan).coerceAtLeast(0f)
            val eventOffsets = linkedMapOf<Rational, Float>()
            if (eventPositions.isNotEmpty()) {
                var offset = firstExtra / 2f +
                    remaining * (eventPositions.first().toDouble() / duration).toFloat().coerceIn(0f, 1f)
                eventOffsets[eventPositions.first()] = offset
                for (eventIndex in 1 until eventPositions.size) {
                    val previousPosition = eventPositions[eventIndex - 1]
                    val position = eventPositions[eventIndex]
                    val elapsed = (position - previousPosition).toDouble().toFloat()
                    offset += gaps[eventIndex - 1] + remaining * (elapsed / duration.toFloat()).coerceIn(0f, 1f)
                    eventOffsets[position] = offset
                }
            }
            val width = maxOf(config.minimumMeasureWidth, prefix + rhythmic + config.noteInset * 2f)
            MeasureMetric(prefix, width, eventOffsets)
        }

        val lefts = mutableListOf<Float>()
        var x = config.leftMargin
        measureMetrics.forEach { metric ->
            lefts += x
            x += metric.width
        }

        val staffs = mutableListOf<StaffLayout>()
        val measureLayouts = mutableListOf<MeasureLayout>()
        val elements = mutableListOf<LayoutElement>()
        var y = config.topMargin

        score.parts.forEach { part ->
            part.staves.forEach { staff ->
                val firstClef = staff.clefChanges.firstOrNull {
                    it.position.quarterNotes == Rational.ZERO
                }
                staffs += StaffLayout(
                    partId = part.id,
                    staffNumber = staff.number,
                    top = y,
                    left = config.leftMargin,
                    right = x,
                    clefSign = firstClef?.sign ?: "G",
                    clefChanges = staff.clefChanges.sortedBy { it.position }
                )
                y += config.staffLineSpacing * 4f + config.staffRowGap
            }

            part.measures.forEach { measure ->
                val metric = measureMetrics.getOrNull(measure.index)
                    ?: MeasureMetric(12f, config.minimumMeasureWidth)
                val measureLeft = lefts.getOrElse(measure.index) { config.leftMargin }
                val measureRight = measureLeft + metric.width
                val previous = part.measures.getOrNull(measure.index - 1)
                val currentKeys = measure.keySignatures.ifEmpty { listOfNotNull(measure.keySignature) }
                val previousKeys = previous?.let {
                    it.keySignatures.ifEmpty { listOfNotNull(it.keySignature) }
                }.orEmpty()
                val showKey = measure.index == 0 || currentKeys != previousKeys
                val showTime = measure.index == 0 || measure.timeSignature != previous?.timeSignature
                measureLayouts += MeasureLayout(
                    partId = part.id,
                    measureId = measure.id,
                    index = measure.index,
                    number = measure.number,
                    left = measureLeft,
                    right = measureRight,
                    prefixWidth = metric.prefixWidth,
                    keySignature = measure.keySignature,
                    timeSignature = measure.timeSignature,
                    keySignatures = currentKeys,
                    keySignatureChanges = measure.keySignatureChanges,
                    eventOffsets = metric.eventOffsets,
                    showKeySignature = showKey,
                    showTimeSignature = showTime,
                    barlines = measure.barlines
                )

                val duration = measure.duration.quarterNotes.toDouble().coerceAtLeast(0.25)
                val contentStart = measureLeft + metric.prefixWidth + config.noteInset
                val contentEnd = measureRight - config.noteInset
                val contentSpan = (contentEnd - contentStart).coerceAtLeast(config.minimumEventSpacing)
                measure.elements.forEach { element ->
                    val staff = staffs.lastOrNull {
                        it.partId == part.id && it.staffNumber == element.staffNumber
                    } ?: staffs.lastOrNull { it.partId == part.id }
                    val staffTop = staff?.top ?: config.topMargin
                    val local = (element.position.quarterNotes - measure.start.quarterNotes).toDouble()
                    val localPosition = element.position.quarterNotes - measure.start.quarterNotes
                    val centerOffset = metric.eventOffsets[localPosition]
                        ?: (local / duration).toFloat().coerceIn(0f, 1f) * contentSpan
                    val centerX = contentStart + centerOffset
                    val note = element as? Note
                    val rest = element as? Rest
                    val activeClef = staff?.clefChanges
                        ?.lastOrNull { it.position <= element.position }
                    val clef = activeClef?.sign ?: staff?.clefSign ?: "G"
                    val clefLine = activeClef?.line
                    val centerY = when {
                        note != null -> staffTop + noteVerticalOffset(note.pitch, clef, clefLine)
                        rest?.displayPitch != null -> staffTop + noteVerticalOffset(rest.displayPitch, clef, clefLine)
                        else -> staffTop + 20f
                    }
                    val radiusX = if (note?.chordGroupId != null) 11f else 10f
                    elements += LayoutElement(
                        scoreElementId = element.id,
                        partId = part.id,
                        measureId = measure.id,
                        staffNumber = element.staffNumber,
                        bounds = LayoutRect(centerX - radiusX, centerY - 12f, centerX + radiusX, centerY + 12f),
                        centerX = centerX,
                        centerY = centerY,
                        isRest = rest != null,
                        note = note,
                        rest = rest
                    )
                }
            }
            y += config.partGap
        }

        fun positionX(partId: String, position: Rational): Float? {
            val part = score.parts.firstOrNull { it.id == partId } ?: return null
            val measure = part.measures.firstOrNull {
                position >= it.start.quarterNotes && position < it.start.quarterNotes + it.duration.quarterNotes
            } ?: return null
            val layout = measureLayouts.firstOrNull { it.partId == partId && it.measureId == measure.id } ?: return null
            val duration = measure.duration.quarterNotes.toDouble().coerceAtLeast(0.25)
            val local = position - measure.start.quarterNotes
            val contentStart = layout.left + layout.prefixWidth + config.noteInset
            val contentEnd = layout.right - config.noteInset
            val metric = measureMetrics.getOrNull(measure.index)
            val offset = metric?.eventOffsets?.get(local) ?: (local.toDouble() / duration).toFloat().coerceIn(0f, 1f) *
                (contentEnd - contentStart).coerceAtLeast(config.minimumEventSpacing)
            return contentStart + offset
        }
        val dynamicLayouts = score.dynamics.mapNotNull { mark ->
            if (!mark.printObject) return@mapNotNull null
            val staff = staffs.lastOrNull { it.partId == mark.partId && it.staffNumber == mark.staffNumber }
                ?: staffs.lastOrNull { it.partId == mark.partId } ?: return@mapNotNull null
            val x = positionX(mark.partId, mark.position.quarterNotes) ?: return@mapNotNull null
            val size = mark.fontSize ?: (config.staffLineSpacing * 2.3f)
            val glyphName = dynamicGlyphName(mark.value)
            val measuredWidth = if (glyphName != null) size * 1.05f
                else maxOf(size * mark.displayText.length * 0.62f, size)
            val siblings = score.dynamics.filter {
                it.partId == mark.partId && it.staffNumber == mark.staffNumber &&
                    it.position == mark.position && it.printObject
            }
            val siblingIndex = siblings.indexOfFirst { it === mark }.coerceAtLeast(0)
            val siblingWidths = siblings.map { sibling ->
                val siblingSize = sibling.fontSize ?: (config.staffLineSpacing * 2.3f)
                if (dynamicGlyphName(sibling.value) != null) siblingSize * 1.05f
                else maxOf(siblingSize * sibling.displayText.length * 0.62f, siblingSize)
            }
            val totalRunWidth = siblingWidths.sum() + (siblings.size - 1).coerceAtLeast(0) * 4f
            val precedingWidth = siblingWidths.take(siblingIndex).sum() + siblingIndex * 4f
            val runOffset = -totalRunWidth / 2f + precedingWidth + measuredWidth / 2f
            // OSMD places dynamics against the actual skyline/bottomline over the
            // label's horizontal span. Use the same range-based approach with
            // native notehead, stem, flag, rest and articulation extents.
            val collisionLeft = x + runOffset - measuredWidth / 2f - 3f
            val collisionRight = x + runOffset + measuredWidth / 2f + 3f
            val nearby = elements.filter {
                it.partId == mark.partId && it.staffNumber == mark.staffNumber &&
                    it.bounds.left <= collisionRight && it.bounds.right >= collisionLeft
            }
            val aboveInkTop = nearby.minOfOrNull {
                DynamicCollisionGeometry.topExtent(it, staff.top)
            } ?: staff.top
            val belowInkBottom = nearby.maxOfOrNull {
                DynamicCollisionGeometry.bottomExtent(it, staff.top)
            } ?: (staff.top + config.staffLineSpacing * 4f)
            val isAbove = mark.placement.equals("above", true)
            var baseline = if (isAbove) {
                aboveInkTop - size * 0.85f - config.staffLineSpacing * 0.5f
            } else {
                maxOf(
                    staff.top + config.staffLineSpacing * 4f + size * 0.85f +
                        config.staffLineSpacing * 0.5f,
                    belowInkBottom + size * 0.85f + config.staffLineSpacing * 0.5f
                )
            }

            // In a grand staff, a dynamic below the upper staff must not be
            // allowed to occupy the lower staff's five-line area. If the full
            // glyph box plus clearance does not fit in the inter-staff gap,
            // move it below the next staff instead of drawing over its lines.
            if (!isAbove) {
                val nextStaff = staffs
                    .filter { it.partId == mark.partId && it.top > staff.top }
                    .minByOrNull { it.top }
                if (nextStaff != null) {
                    val currentStaffBottom = staff.top + config.staffLineSpacing * 4f
                    val nextStaffTop = nextStaff.top
                    val dynamicTop = baseline - size * 0.85f
                    val dynamicBottom = baseline + size * 0.25f
                    val clearance = config.staffLineSpacing * 0.5f
                    val fitsBetweenStaves =
                        dynamicTop >= currentStaffBottom + clearance &&
                            dynamicBottom <= nextStaffTop - clearance
                    if (!fitsBetweenStaves) {
                        val nextStaffBottom = nextStaffTop + config.staffLineSpacing * 4f
                        val nextStaffInkBottom = elements.asSequence()
                            .filter {
                                it.partId == mark.partId &&
                                    it.staffNumber == nextStaff.staffNumber &&
                                    it.bounds.left <= collisionRight &&
                                    it.bounds.right >= collisionLeft
                            }
                            .map { DynamicCollisionGeometry.bottomExtent(it, nextStaffTop) }
                            .maxOrNull() ?: nextStaffBottom
                        baseline = maxOf(
                            nextStaffBottom + size * 0.85f + clearance,
                            nextStaffInkBottom + size * 0.85f + clearance
                        )
                    }
                }
            }
            DynamicLayout(
                mark.partId, mark.staffNumber,
                x + runOffset + (mark.defaultX ?: 0f) + (mark.relativeX ?: 0f),
                baseline - (mark.defaultY ?: 0f) - (mark.relativeY ?: 0f),
                mark.value, mark.displayText, glyphName, size, mark.placement ?: "below", mark.color,
                mark.fontFamily, mark.fontStyle, mark.fontWeight, mark.printObject, measuredWidth
            )
        }
        val openWedges = mutableMapOf<String, ir.scorika.core.music.model.DynamicWedgeMark>()
        val wedgeLayouts = mutableListOf<DynamicWedgeLayout>()
        score.dynamicWedges.filter { it.printObject }.sortedBy { it.position }.forEach { wedge ->
            val key = "${wedge.partId}:${wedge.staffNumber}:${wedge.number}"
            when (wedge.type.lowercase()) {
                "crescendo", "diminuendo" -> openWedges[key] = wedge
                "stop" -> {
                    val begin = openWedges.remove(key) ?: return@forEach
                    val staff = staffs.lastOrNull { it.partId == wedge.partId && it.staffNumber == wedge.staffNumber }
                        ?: return@forEach
                    val x1 = positionX(begin.partId, begin.position.quarterNotes) ?: return@forEach
                    val x2 = positionX(wedge.partId, wedge.position.quarterNotes) ?: return@forEach
                    val y = if ((begin.placement ?: wedge.placement).equals("above", true)) staff.top - 12f
                        else maxOf(staff.top + 68f, dynamicLayouts.filter {
                            it.partId == wedge.partId && it.staffNumber == wedge.staffNumber &&
                                it.x >= minOf(x1, x2) - 8f && it.x <= maxOf(x1, x2) + 8f
                        }.maxOfOrNull { it.y + it.fontSize * 0.4f + 8f } ?: (staff.top + 68f))
                    wedgeLayouts += DynamicWedgeLayout(
                        wedge.partId, wedge.staffNumber,
                        x1 + (begin.defaultX ?: 0f) + (begin.relativeX ?: 0f),
                        x2 + (wedge.defaultX ?: 0f) + (wedge.relativeX ?: 0f),
                        y - (begin.defaultY ?: 0f) - (begin.relativeY ?: 0f),
                        begin.spread ?: 0f, wedge.spread ?: 15f,
                        begin.type.equals("crescendo", true), begin.lineType, begin.niente || wedge.niente
                    )
                }
            }
        }

        // The y cursor includes trailing staff-row and part gaps. Those are useful
        // between staves/parts, but must not be counted as blank space below the
        // final rendered staff. Include note/stem and dynamic extents instead.
        val lastStaffBottom = staffs.maxOfOrNull { it.top + config.staffLineSpacing * 4f } ?: config.topMargin
        val noteAndStemBottom = elements.maxOfOrNull { it.centerY + 36f } ?: lastStaffBottom
        val dynamicBottom = dynamicLayouts.maxOfOrNull { it.y + it.fontSize * 0.35f } ?: lastStaffBottom
        val wedgeBottom = wedgeLayouts.maxOfOrNull { it.centerY + it.endSpread / 2f } ?: lastStaffBottom
        val contentBottom = maxOf(lastStaffBottom, noteAndStemBottom, dynamicBottom, wedgeBottom)

        return NotationLayout(
            contentWidth = x + config.rightMargin,
            contentHeight = contentBottom + config.bottomMargin,
            staffs = staffs,
            measures = measureLayouts,
            elements = elements,
            dynamics = dynamicLayouts,
            dynamicWedges = wedgeLayouts
        )
    }

    private fun dynamicGlyphName(value: String): String? = when (value.lowercase()) {
        "p" -> "dynamicPiano"
        "pp" -> "dynamicPP"
        "ppp" -> "dynamicPPP"
        "pppp" -> "dynamicPPPP"
        "ppppp" -> "dynamicPPPPP"
        "pppppp" -> "dynamicPPPPPP"
        "mp" -> "dynamicMP"
        "mf" -> "dynamicMF"
        "f" -> "dynamicForte"
        "ff" -> "dynamicFF"
        "fff" -> "dynamicFFF"
        "ffff" -> "dynamicFFFF"
        "fffff" -> "dynamicFFFFF"
        "ffffff" -> "dynamicFFFFFF"
        "fp" -> "dynamicFortePiano"
        "pf" -> "dynamicPF"
        "sf" -> "dynamicSforzando"
        "sfp" -> "dynamicSforzandoPiano"
        "sfpp" -> "dynamicSforzandoPianissimo"
        "sfz" -> "dynamicSforzando"
        "sffz" -> "dynamicSforzatoFF"
        "fz" -> "dynamicForzando"
        "rf", "rfz" -> "dynamicRinforzando"
        "m" -> "dynamicMezzo"
        "n" -> "dynamicNiente"
        "z" -> "dynamicZ"
        else -> null
    }

    private fun noteVerticalOffset(pitch: Pitch?, clef: String?, clefLine: Int?): Float {
        if (pitch == null) return 20f
        val stepIndex = when (pitch.step) {
            NoteStep.C -> 0; NoteStep.D -> 1; NoteStep.E -> 2; NoteStep.F -> 3
            NoteStep.G -> 4; NoteStep.A -> 5; NoteStep.B -> 6
        }
        val absolutePitch = pitch.octave * 7 + stepIndex
        val (referencePitch, referenceLine) = when (clef?.uppercase()) {
            "F" -> (3 * 7 + 3) to (clefLine ?: 4)
            "C" -> (4 * 7) to (clefLine ?: 3)
            "PERCUSSION", "percussion" -> (4 * 7 + 2) to (clefLine ?: 3)
            else -> (4 * 7 + 4) to (clefLine ?: 2)
        }
        val staffPositionFromBottom = (referenceLine - 1) * 2 + absolutePitch - referencePitch
        return 40f - staffPositionFromBottom * 5f
    }

    private data class MeasureCandidate(
        val prefix: Float,
        val duration: Double,
        val eventExtras: Map<Rational, Float>,
    )

    private data class MeasureMetric(
        val prefixWidth: Float,
        val width: Float,
        val eventOffsets: Map<Rational, Float> = emptyMap(),
    )
}
