package ir.scorika.app.notation

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import org.json.JSONObject
import ir.scorika.core.music.layout.DynamicLayout
import ir.scorika.core.music.layout.LayoutElement
import ir.scorika.core.music.layout.MeasureLayout
import ir.scorika.core.music.layout.NotationLayout
import ir.scorika.core.music.layout.NotationLayoutEngine
import ir.scorika.core.music.layout.StaffLayout
import ir.scorika.core.music.model.KeySignature
import ir.scorika.core.music.model.KeySignatureAlteration
import ir.scorika.core.music.model.Note
import ir.scorika.core.music.model.NotationMark
import ir.scorika.core.music.model.NoteStep
import ir.scorika.core.music.model.Pitch
import ir.scorika.core.music.model.Rational
import ir.scorika.core.music.model.Score
import ir.scorika.core.music.playback.PlaybackBar
import kotlin.math.abs

/**
 * Native, horizontally-linear score renderer.
 *
 * The renderer deliberately keeps one continuous staff per part/staff. It does not
 * introduce page/system wrapping; the surrounding HorizontalScrollView owns navigation.
 */
class ScoreCanvasView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    var score: Score? = null
        set(value) {
            field = value
            layoutModel = value?.let { NotationLayoutEngine.layout(it) }
            requestLayout()
            invalidate()
        }

    var selectedElementId: String? = null
        set(value) { field = value; invalidate() }

    var activeNoteIds: Set<String> = emptySet()
        set(value) { field = value; invalidate() }

    /** Absolute quarter-note position supplied by the shared transport. */
    var playbackPositionQuarter: Double? = null
        set(value) { field = value; invalidate() }

    /** Expanded playback timeline mapped back to the source score measures. */
    var playbackBars: List<PlaybackBar> = emptyList()
        set(value) { field = value; invalidate() }

    var onElementSelected: ((String) -> Unit)? = null

    /** Called only when the hit-tested element is a note, with its exact score time. */
    var onNoteSeek: ((Double) -> Unit)? = null

    private var layoutModel: NotationLayout? = null
    private val density get() = resources.displayMetrics.density
    private val staffLineSpacing = 10f
    // VexFlow stores its default music font size as 30pt. Canvas renders points
    // at 4/3 CSS px, so the equivalent Android logical size is 40 units.
    private val timeSignatureGlyphSize = 40f
    private val timeSignatureHorizontalPadding = 15f
    private val musicTypeface: Typeface = runCatching {
        Typeface.createFromAsset(context.assets, "scorika/fonts/Bravura.otf")
    }.getOrDefault(Typeface.create(Typeface.SERIF, Typeface.NORMAL))
    private val engravingEngine by lazy(LazyThreadSafetyMode.NONE) { EngravingEngine(musicTypeface) }
    private val smuflGlyphCodepoints: Map<String, Int> by lazy(LazyThreadSafetyMode.NONE) {
        runCatching {
            val json = context.assets.open(
                "scorika/music-fonts/bravura/glyphnames.json"
            ).bufferedReader().use { JSONObject(it.readText()) }
            buildMap {
                val keys = json.keys()
                while (keys.hasNext()) {
                    val name = keys.next()
                    val codepoint = json.getJSONObject(name).getString("codepoint")
                        .removePrefix("U+").toInt(16)
                    put(name, codepoint)
                }
            }
        }.getOrDefault(emptyMap())
    }
    /**
     * Bravura metadata expresses glyph bounds in staff spaces (four staff spaces per em).
     * These bounds, rather than guessed pixel offsets, anchor note-attached symbols.
     */
    private data class SmuflGlyphMetrics(
        val left: Float,
        val bottom: Float,
        val right: Float,
        val top: Float,
    )

    private val smuflGlyphMetrics: Map<String, SmuflGlyphMetrics> by lazy(LazyThreadSafetyMode.NONE) {
        runCatching {
            val metadata = context.assets.open(
                "scorika/music-fonts/bravura/Bravura.json"
            ).bufferedReader().use { JSONObject(it.readText()) }
            val boxes = metadata.getJSONObject("glyphBBoxes")
            buildMap {
                val keys = boxes.keys()
                while (keys.hasNext()) {
                    val name = keys.next()
                    val box = boxes.getJSONObject(name)
                    val southWest = box.getJSONArray("bBoxSW")
                    val northEast = box.getJSONArray("bBoxNE")
                    put(
                        name,
                        SmuflGlyphMetrics(
                            left = southWest.getDouble(0).toFloat(),
                            bottom = southWest.getDouble(1).toFloat(),
                            right = northEast.getDouble(0).toFloat(),
                            top = northEast.getDouble(1).toFloat()
                        )
                    )
                }
            }
        }.getOrDefault(emptyMap())
    }

    private val staffPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF777777.toInt()
        strokeWidth = 0.9f
        style = Paint.Style.STROKE
    }
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF777777.toInt()
        strokeWidth = 1.1f
        style = Paint.Style.STROKE
    }
    private val heavyBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF555555.toInt()
        strokeWidth = 3.2f
        style = Paint.Style.STROKE
    }
    private val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF202020.toInt()
        style = Paint.Style.FILL
    }
    private val selectedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1976D2.toInt()
        style = Paint.Style.FILL
    }
    private val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFE53935.toInt()
        style = Paint.Style.FILL
    }
    private val playbackCursorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF1976D2.toInt()
        strokeWidth = 2f
        style = Paint.Style.STROKE
    }
    private val restPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF555555.toInt()
        style = Paint.Style.FILL
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF202020.toInt()
        // VexFlow 5.11 uses the Stave text font at 8pt (10.67 CSS px).
        textSize = 10.67f
        textAlign = Paint.Align.CENTER
        // Academico is VexFlow's preferred text face; Android currently bundles
        // Bravura only, so use the platform serif face as the closest text fallback.
        typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
    }
    private val musicTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF202020.toInt()
        textAlign = Paint.Align.CENTER
        typeface = musicTypeface
    }
    private val stemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF202020.toInt()
        strokeWidth = 1.5f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.BUTT
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF202020.toInt()
        style = Paint.Style.FILL
    }
    private val dynamicPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF333333.toInt()
        textSize = 16f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val model = layoutModel
        val desiredWidth = ((model?.contentWidth ?: 0f) * density).toInt()
            .coerceAtLeast(suggestedMinimumWidth)
        val desiredHeight = ((model?.contentHeight ?: 0f) * density).toInt()
            .coerceAtLeast(suggestedMinimumHeight)
        setMeasuredDimension(
            resolveSize(desiredWidth, widthMeasureSpec),
            resolveSize(desiredHeight, heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val model = layoutModel ?: return
        val save = canvas.save()
        canvas.scale(density, density)
        model.staffs.forEach { staff -> drawStaff(canvas, staff) }
        model.measures.forEach { measure ->
            val partStaffs = model.staffs.filter { it.partId == measure.partId }
            partStaffs.forEach { staff ->
                drawMeasureLabel(canvas, measure, staff)
                drawClefAndSignatures(canvas, measure, staff)
                drawMeasureBarlines(canvas, measure, staff)
            }
        }

        val beamStemTips = buildBeamStemTips(model)
        val accidentalPlacements = buildAccidentalPlacements(model)
        model.elements.forEach { element ->
            drawElement(
                canvas, element, model, beamStemTips[element.scoreElementId],
                accidentalPlacements[element.scoreElementId]
            )
        }
        model.dynamics.forEach { drawDynamic(canvas, it) }
        model.dynamicWedges.forEach { drawDynamicWedge(canvas, it) }
        drawBeamGroups(canvas, model)
        playbackPositionQuarter?.let { quarter ->
            xForQuarter(quarter)?.let { cursorX ->
                val firstStaff = model.staffs.minOfOrNull { it.top } ?: 0f
                val lastStaff = model.staffs.maxOfOrNull { it.top + staffLineSpacing * 4f } ?: firstStaff
                canvas.drawLine(
                    cursorX,
                    firstStaff - 12f,
                    cursorX,
                    lastStaff + 12f,
                    playbackCursorPaint
                )
            }
        }
        canvas.restoreToCount(save)
    }

    private fun drawStaff(canvas: Canvas, staff: StaffLayout) {
        // The Canvas is scaled to dp in onDraw, so all layout values remain density-independent.
        for (line in 0..4) {
            val y = staff.top + line * staffLineSpacing
            canvas.drawLine(staff.left, y, staff.right, y, staffPaint)
        }
    }

    private fun drawMeasureLabel(canvas: Canvas, measure: MeasureLayout, staff: StaffLayout) {
        if (staff.staffNumber != 1) return
        val displayNumber = measure.displayNumber ?: return
        // VexFlow centers the number on Stave.x and draws it at getYForTopText(0) + 3.
        // With the current 10-unit spacing and default stave settings, the baseline is top - 7.
        canvas.drawText(displayNumber, measure.left, staff.top - 7f, labelPaint)
    }

    private fun drawClefAndSignatures(canvas: Canvas, measure: MeasureLayout, staff: StaffLayout) {
        val start = measureStart(measure)
        val end = measureEnd(measure)
        val changes = staff.clefChanges.filter {
            it.position.quarterNotes >= start && it.position.quarterNotes < end
        }
        val clefAtStart = changes.firstOrNull { it.position.quarterNotes == start }
        val hasClefAtStart = measure.index == 0 || clefAtStart != null
        val activeClef = staff.clefChanges.lastOrNull { it.position.quarterNotes <= start }
        val clefSign = activeClef?.sign ?: staff.clefSign ?: "G"
        val clefLine = activeClef?.line

        if (hasClefAtStart) {
            drawClef(canvas, clefSign, measure.left + 25f, staff, clefLine)
        }
        changes.filter { it.position.quarterNotes > start }.forEach { change ->
            drawClef(
                canvas,
                change.sign,
                xForPosition(measure, change.position.quarterNotes),
                staff,
                change.line
            )
        }

        var x = measure.left + if (hasClefAtStart) 58f else 8f
        if (measure.showKeySignature) {
            val keySignature = measure.keySignatures.firstOrNull {
                it.staffNumber == staff.staffNumber
            } ?: measure.keySignatures.firstOrNull { it.staffNumber == null }
                ?: measure.keySignature?.takeIf { it.staffNumber == null }
            if (keySignature != null && keySignature.printObject) {
                x = drawKeySignature(canvas, keySignature, x, staff, clefSign, clefLine)
            }
        }
        measure.keySignatureChanges
            .filter { it.position.quarterNotes > start }
            .forEach { change ->
                val key = change.changedSignatures.firstOrNull { it.staffNumber == staff.staffNumber }
                    ?: change.changedSignatures.firstOrNull { it.staffNumber == null }
                if (key != null && key.printObject) {
                    val clefAtChange = staff.clefChanges.lastOrNull {
                        it.position <= change.position
                    }
                    val changeClef = clefAtChange?.sign ?: clefSign
                    val changeLine = clefAtChange?.line ?: clefLine
                    val estimatedWidth = keySignatureVisualWidth(key)
                    val keyX = xForPosition(measure, change.position.quarterNotes) - estimatedWidth - 8f
                    drawKeySignature(canvas, key, keyX, staff, changeClef, changeLine)
                }
            }
        val timeSignature = measure.timeSignature
        if (measure.showTimeSignature && timeSignature != null) {
            val beatsText = timeSignatureText(timeSignature.beats)
            val beatTypeText = timeSignatureText(timeSignature.beatType)
            val beatsWidth = timeSignatureTextWidth(beatsText)
            val beatTypeWidth = timeSignatureTextWidth(beatTypeText)
            val widestRun = maxOf(beatsWidth, beatTypeWidth)
            val lineShift = timeSignatureLineShift(beatsText, beatTypeText)
            val textStartX = x + timeSignatureHorizontalPadding
            drawTimeSignatureText(
                canvas,
                beatsText,
                textStartX + (widestRun - beatsWidth) / 2f,
                staff.top + staffLineSpacing * (1f - lineShift)
            )
            drawTimeSignatureText(
                canvas,
                beatTypeText,
                textStartX + (widestRun - beatTypeWidth) / 2f,
                staff.top + staffLineSpacing * (3f + lineShift)
            )
        }
    }

    private fun drawClef(
        canvas: Canvas,
        rawSign: String,
        x: Float,
        staff: StaffLayout,
        clefLine: Int?,
    ) {
        // VexFlow 5.11 stores the default clef size as 30pt (40 CSS px).
        // Android Canvas uses pixel-sized Paint text in this density-scaled coordinate space.
        val size = 40f
        val (glyph, defaultLine) = when (rawSign.uppercase()) {
            "F" -> "fClef" to 4
            "C" -> "cClef" to 3
            "PERCUSSION" -> "unpitchedPercussionClef1" to 3
            else -> "gClef" to 2
        }
        val anchorLine = (clefLine ?: defaultLine).coerceIn(1, 5)
        // VexFlow places the clef glyph's font baseline on its reference staff line.
        val anchorY = staff.top + (5 - anchorLine) * staffLineSpacing
        drawMusicGlyph(canvas, glyph, x, anchorY, size)
    }

    /**
     * Maps the transport's absolute quarter-note clock to the same horizontal
     * engraving coordinates used by noteheads. Event offsets preserve the
     * spacing chosen by the notation layout, including variable measure widths.
     */
    fun xForQuarter(quarter: Double): Float? {
        if (!quarter.isFinite() || quarter < 0.0) return null
        val currentScore = score ?: return null
        val part = currentScore.parts.firstOrNull() ?: return null

        // Playback bars are expanded in execution order. A repeated source measure
        // therefore has a new timeline range but must map back to its original
        // engraving position in the score.
        val occurrence = playbackBars.firstOrNull { bar ->
            quarter >= bar.startQuarter &&
                quarter < bar.startQuarter + bar.durationQuarter
        } ?: playbackBars.lastOrNull()?.takeIf { bar ->
            quarter == bar.startQuarter + bar.durationQuarter
        }

        if (occurrence != null) {
            val sourceMeasure = part.measures.getOrNull(occurrence.sourceMeasureIndex)
                ?: return null
            val measureLayout = layoutModel?.measures?.firstOrNull {
                it.partId == part.id && it.measureId == sourceMeasure.id
            } ?: return null
            val localQuarter = (quarter - occurrence.startQuarter)
                .coerceIn(0.0, occurrence.durationQuarter)
            val sourcePosition = sourceMeasure.start.quarterNotes +
                Rational.fromDecimal(localQuarter.toString())
            return xForPosition(measureLayout, sourcePosition)
        }

        // Retain the original linear mapping for callers without an expanded plan.
        val position = Rational.fromDecimal(quarter.toString())
        val sourceMeasure = part.measures.firstOrNull { measure ->
            position >= measure.start.quarterNotes &&
                position < measure.start.quarterNotes + measure.duration.quarterNotes
        } ?: part.measures.lastOrNull()?.takeIf { measure ->
            position == measure.start.quarterNotes + measure.duration.quarterNotes
        } ?: return null
        val measureLayout = layoutModel?.measures?.firstOrNull {
            it.partId == part.id && it.measureId == sourceMeasure.id
        } ?: return null
        return xForPosition(measureLayout, position)
    }

    private fun xForPosition(measure: MeasureLayout, position: Rational): Float {
        val source = score?.parts?.firstOrNull { it.id == measure.partId }
            ?.measures?.getOrNull(measure.index) ?: return measure.left + measure.prefixWidth
        val duration = source.duration.quarterNotes.toDouble().coerceAtLeast(0.25)
        val localPosition = position - source.start.quarterNotes
        val contentStart = measure.left + measure.prefixWidth + 18f
        val contentEnd = measure.right - 18f
        val contentSpan = (contentEnd - contentStart).coerceAtLeast(28f)
        val offsets = measure.eventOffsets.entries.sortedBy { it.key }
        measure.eventOffsets[localPosition]?.let { return contentStart + it }

        val before = offsets.lastOrNull { it.key < localPosition }
        val after = offsets.firstOrNull { it.key > localPosition }
        val offset = when {
            before != null && after != null -> {
                val span = (after.key - before.key).toDouble()
                val fraction = if (span > 0.0) {
                    ((localPosition - before.key).toDouble() / span).coerceIn(0.0, 1.0)
                } else 0.0
                before.value + (after.value - before.value) * fraction.toFloat()
            }
            before != null -> {
                val durationRational = Rational.fromDecimal(duration.toString())
                val span = (durationRational - before.key).toDouble()
                val fraction = if (span > 0.0) {
                    ((localPosition - before.key).toDouble() / span).coerceIn(0.0, 1.0)
                } else 0.0
                before.value + (contentSpan - before.value) * fraction.toFloat()
            }
            after != null -> {
                val fraction = (localPosition.toDouble() / after.key.toDouble()).coerceIn(0.0, 1.0)
                after.value * fraction.toFloat()
            }
            else -> (localPosition.toDouble() / duration).toFloat().coerceIn(0f, 1f) * contentSpan
        }
        return contentStart + offset
    }

    private data class KeyGlyphEntry(
        val step: NoteStep,
        val octave: Int,
        val glyphName: String,
    )

    private fun keySignatureVisualWidth(key: KeySignature): Float {
        val count = if (key.alterations.isNotEmpty()) key.alterations.size
            else abs(key.fifths).coerceAtMost(8)
        val cancel = abs(key.cancelFifths ?: 0).coerceAtMost(8)
        return count * 22f + cancel * 18f + if (count + cancel == 0) 0f else 5f
    }

    private fun drawKeySignature(
        canvas: Canvas,
        key: KeySignature,
        startX: Float,
        staff: StaffLayout,
        clefSign: String,
        clefLine: Int?,
    ): Float {
        val cancellation = key.cancelFifths?.let { cancelledFifths ->
            standardKeyEntries(cancelledFifths, clefSign, clefLine, key.keyOctaves, cancel = true)
                .map { it.copy(glyphName = "accidentalNatural") }
        }.orEmpty()
        val current = if (key.alterations.isNotEmpty()) {
            customKeyEntries(key.alterations, clefSign, key.keyOctaves)
        } else {
            standardKeyEntries(key.fifths, clefSign, clefLine, key.keyOctaves, cancel = false)
        }
        val cancelOnRight = key.cancelLocation.equals("right", ignoreCase = true)
        var x = startX
        if (!cancelOnRight) x = drawKeyGlyphEntries(canvas, cancellation, x, staff, clefSign, clefLine)
        x = drawKeyGlyphEntries(canvas, current, x, staff, clefSign, clefLine)
        if (cancelOnRight) x = drawKeyGlyphEntries(canvas, cancellation, x, staff, clefSign, clefLine)
        return x
    }

    private fun drawKeyGlyphEntries(
        canvas: Canvas,
        entries: List<KeyGlyphEntry>,
        startX: Float,
        staff: StaffLayout,
        clefSign: String,
        clefLine: Int?,
    ): Float {
        var x = startX
        entries.forEach { entry ->
            val text = smuflGlyphText(entry.glyphName) ?: return@forEach
            val width = engravingEngine.glyphAdvance(text, 20f).coerceAtLeast(5f)
            val y = staff.top + noteOffset(Pitch(entry.step, entry.octave), clefSign, clefLine)
            drawMusicGlyphCentered(canvas, entry.glyphName, x + width / 2f, y, 20f)
            x += width + 2.5f
        }
        return if (entries.isEmpty()) startX else x + 1.5f
    }

    private fun standardKeyEntries(
        fifths: Int,
        clefSign: String,
        clefLine: Int?,
        keyOctaves: List<ir.scorika.core.music.model.KeySignatureOctave>,
        cancel: Boolean,
    ): List<KeyGlyphEntry> {
        if (fifths == 0) return emptyList()
        val sharpOrder = listOf(NoteStep.F, NoteStep.C, NoteStep.G, NoteStep.D, NoteStep.A, NoteStep.E, NoteStep.B)
        val flatOrder = listOf(NoteStep.B, NoteStep.E, NoteStep.A, NoteStep.D, NoteStep.G, NoteStep.C, NoteStep.F)
        val base = if (fifths > 0) sharpOrder else flatOrder
        val count = abs(fifths).coerceAtMost(8)
        val steps = base.take(count.coerceAtMost(7)).toMutableList()
        if (count == 8) steps += if (fifths > 0) NoteStep.F else NoteStep.B
        val defaultOctaves = when (clefSign.uppercase()) {
            "F" -> if (fifths > 0) mapOf(
                NoteStep.F to 3, NoteStep.C to 3, NoteStep.G to 3, NoteStep.D to 3,
                NoteStep.A to 2, NoteStep.E to 3, NoteStep.B to 2
            ) else mapOf(
                NoteStep.B to 2, NoteStep.E to 3, NoteStep.A to 2, NoteStep.D to 3,
                NoteStep.G to 2, NoteStep.C to 3, NoteStep.F to 2
            )
            "C" -> if (fifths > 0) mapOf(
                NoteStep.F to 4, NoteStep.C to 4, NoteStep.G to 4, NoteStep.D to 4,
                NoteStep.A to 3, NoteStep.E to 4, NoteStep.B to 3
            ) else mapOf(
                NoteStep.B to 3, NoteStep.E to 4, NoteStep.A to 3, NoteStep.D to 4,
                NoteStep.G to 3, NoteStep.C to 4, NoteStep.F to 3
            )
            else -> if (fifths > 0) mapOf(
                NoteStep.F to 5, NoteStep.C to 5, NoteStep.G to 5, NoteStep.D to 5,
                NoteStep.A to 4, NoteStep.E to 5, NoteStep.B to 4
            ) else mapOf(
                NoteStep.B to 4, NoteStep.E to 5, NoteStep.A to 4, NoteStep.D to 5,
                NoteStep.G to 4, NoteStep.C to 5, NoteStep.F to 4
            )
        }
        return steps.mapIndexed { index, step ->
            val octave = keyOctaves.firstOrNull {
                it.number == index + 1 && it.cancel == cancel
            }?.octave ?: defaultOctaves.getValue(step)
            val glyph = when {
                index == 7 && fifths > 0 -> "accidentalDoubleSharp"
                index == 7 -> "accidentalDoubleFlat"
                fifths > 0 -> "accidentalSharp"
                else -> "accidentalFlat"
            }
            KeyGlyphEntry(step, octave, glyph)
        }
    }

    private fun customKeyEntries(
        alterations: List<KeySignatureAlteration>,
        clefSign: String,
        keyOctaves: List<ir.scorika.core.music.model.KeySignatureOctave>,
    ): List<KeyGlyphEntry> {
        return alterations.mapIndexedNotNull { index, alteration ->
            val octave = keyOctaves.firstOrNull {
                it.number == index + 1 && !it.cancel
            }?.octave ?: defaultKeySignatureOctave(
                alteration.step, clefSign, alteration.alter < Rational.ZERO
            )
            val glyph = alteration.smuflGlyphName
                ?.takeIf { smuflGlyphText(it) != null }
                ?: keyAccidentalGlyph(alteration.accidental, alteration.alter)
                ?: return@mapIndexedNotNull null
            KeyGlyphEntry(alteration.step, octave, glyph)
        }
    }

    private fun defaultKeySignatureOctave(
        step: NoteStep,
        clefSign: String,
        flatStyle: Boolean,
    ): Int {
        val values = when (clefSign.uppercase()) {
            "F" -> if (flatStyle) mapOf(
                NoteStep.B to 2, NoteStep.E to 3, NoteStep.A to 2, NoteStep.D to 3,
                NoteStep.G to 2, NoteStep.C to 3, NoteStep.F to 2
            ) else mapOf(
                NoteStep.F to 3, NoteStep.C to 3, NoteStep.G to 3, NoteStep.D to 3,
                NoteStep.A to 2, NoteStep.E to 3, NoteStep.B to 2
            )
            "C" -> if (flatStyle) mapOf(
                NoteStep.B to 3, NoteStep.E to 4, NoteStep.A to 3, NoteStep.D to 4,
                NoteStep.G to 3, NoteStep.C to 4, NoteStep.F to 3
            ) else mapOf(
                NoteStep.F to 4, NoteStep.C to 4, NoteStep.G to 4, NoteStep.D to 4,
                NoteStep.A to 3, NoteStep.E to 4, NoteStep.B to 3
            )
            else -> if (flatStyle) mapOf(
                NoteStep.B to 4, NoteStep.E to 5, NoteStep.A to 4, NoteStep.D to 5,
                NoteStep.G to 4, NoteStep.C to 5, NoteStep.F to 4
            ) else mapOf(
                NoteStep.F to 5, NoteStep.C to 5, NoteStep.G to 5, NoteStep.D to 5,
                NoteStep.A to 4, NoteStep.E to 5, NoteStep.B to 4
            )
        }
        return values.getValue(step)
    }

    private fun keyAccidentalGlyph(accidental: String?, alter: Rational): String? {
        val explicit = when (accidental?.lowercase()) {
            "natural" -> "accidentalNatural"
            "sharp" -> "accidentalSharp"
            "flat" -> "accidentalFlat"
            "double-sharp" -> "accidentalDoubleSharp"
            "sharp-sharp" -> "accidentalSharpSharp"
            "double-flat", "flat-flat" -> "accidentalDoubleFlat"
            "natural-sharp" -> "accidentalNaturalSharp"
            "natural-flat" -> "accidentalNaturalFlat"
            "triple-sharp" -> "accidentalTripleSharp"
            "triple-flat" -> "accidentalTripleFlat"
            "quarter-sharp" -> "accidentalQuarterToneSharpStein"
            "quarter-flat" -> "accidentalQuarterToneFlatStein"
            "three-quarters-sharp" -> "accidentalThreeQuarterTonesSharpStein"
            "three-quarters-flat" -> "accidentalThreeQuarterTonesFlatTartini"
            "sharp-down" -> "accidentalSharpOneArrowDown"
            "sharp-up" -> "accidentalSharpOneArrowUp"
            "natural-down" -> "accidentalNaturalOneArrowDown"
            "natural-up" -> "accidentalNaturalOneArrowUp"
            "flat-down" -> "accidentalFlatOneArrowDown"
            "flat-up" -> "accidentalFlatOneArrowUp"
            "double-sharp-down" -> "accidentalDoubleSharpOneArrowDown"
            "double-sharp-up" -> "accidentalDoubleSharpOneArrowUp"
            "flat-flat-down" -> "accidentalDoubleFlatOneArrowDown"
            "flat-flat-up" -> "accidentalDoubleFlatOneArrowUp"
            "arrow-down" -> "accidentalArrowDown"
            "arrow-up" -> "accidentalArrowUp"
            "sharp-1" -> "accidental1CommaSharp"
            "sharp-2" -> "accidental2CommaSharp"
            "sharp-3" -> "accidental3CommaSharp"
            "sharp-5" -> "accidental5CommaSharp"
            "flat-1" -> "accidental1CommaFlat"
            "flat-2" -> "accidental2CommaFlat"
            "flat-3" -> "accidental3CommaFlat"
            "flat-4" -> "accidental4CommaFlat"
            "slash-quarter-sharp" -> "accidentalKucukMucennebSharp"
            "slash-sharp" -> "accidentalBuyukMucennebSharp"
            "slash-flat" -> "accidentalBakiyeFlat"
            "double-slash-flat" -> "accidentalBuyukMucennebFlat"
            "sori" -> "accidentalSori"
            "koron" -> "accidentalKoron"
            else -> null
        }
        if (explicit != null) return explicit
        return when (alter.toString()) {
            "0" -> "accidentalNatural"
            "1" -> "accidentalSharp"
            "-1" -> "accidentalFlat"
            "2" -> "accidentalDoubleSharp"
            "-2" -> "accidentalDoubleFlat"
            "3" -> "accidentalTripleSharp"
            "-3" -> "accidentalTripleFlat"
            "1/2" -> "accidentalQuarterToneSharpStein"
            "-1/2" -> "accidentalQuarterToneFlatStein"
            "3/2" -> "accidentalThreeQuarterTonesSharpStein"
            "-3/2" -> "accidentalThreeQuarterTonesFlatTartini"
            else -> null
        }
    }

    private fun drawMeasureBarlines(canvas: Canvas, measure: MeasureLayout, staff: StaffLayout) {
        val leftMarks = measure.barlines.filter { it.location.equals("left", true) }
        val rightMarks = measure.barlines.filter { it.location.equals("right", true) }
        val middleMarks = measure.barlines.filter { it.location.equals("middle", true) }

        leftMarks.forEach { drawBarline(canvas, measure.left, staff, it.style, it.repeatDirection) }
        middleMarks.forEach { drawBarline(canvas, (measure.left + measure.right) / 2f, staff, it.style, it.repeatDirection) }
        if (rightMarks.isNotEmpty()) {
            rightMarks.forEach { drawBarline(canvas, measure.right, staff, it.style, it.repeatDirection) }
        } else {
            drawBarline(canvas, measure.right, staff, "regular", null)
        }
    }

    private fun drawBarline(
        canvas: Canvas,
        x: Float,
        staff: StaffLayout,
        rawStyle: String?,
        repeatDirection: String?,
    ) {
        val style = rawStyle?.lowercase() ?: "regular"
        val top = staff.top
        val bottom = staff.top + 40f
        when (style) {
            "none" -> Unit
            "heavy" -> canvas.drawLine(x, top, x, bottom, heavyBarPaint)
            "tick" -> canvas.drawLine(x, top + 16f, x, top + 24f, barPaint)
            "short" -> canvas.drawLine(x, top + 10f, x, bottom - 10f, barPaint)
            "dashed", "dotted" -> {
                val old = barPaint.pathEffect
                barPaint.pathEffect = android.graphics.DashPathEffect(
                    if (style == "dotted") floatArrayOf(1.5f, 3f) else floatArrayOf(5f, 3f), 0f
                )
                canvas.drawLine(x, top, x, bottom, barPaint)
                barPaint.pathEffect = old
            }
            "light-light" -> {
                canvas.drawLine(x - 2.5f, top, x - 2.5f, bottom, barPaint)
                canvas.drawLine(x + 2.5f, top, x + 2.5f, bottom, barPaint)
            }
            "light-heavy" -> {
                canvas.drawLine(x - 3f, top, x - 3f, bottom, barPaint)
                canvas.drawLine(x + 1.5f, top, x + 1.5f, bottom, heavyBarPaint)
            }
            "heavy-light" -> {
                canvas.drawLine(x - 2f, top, x - 2f, bottom, heavyBarPaint)
                canvas.drawLine(x + 3f, top, x + 3f, bottom, barPaint)
            }
            "heavy-heavy" -> {
                canvas.drawLine(x - 3f, top, x - 3f, bottom, heavyBarPaint)
                canvas.drawLine(x + 2f, top, x + 2f, bottom, heavyBarPaint)
            }
            else -> canvas.drawLine(x, top, x, bottom, barPaint)
        }
        when (repeatDirection?.lowercase()) {
            "forward" -> drawRepeatDots(canvas, x + 6f, staff)
            "backward" -> drawRepeatDots(canvas, x - 6f, staff)
        }
    }

    private fun drawRepeatDots(canvas: Canvas, x: Float, staff: StaffLayout) {
        canvas.drawCircle(x, staff.top + 15f, 1.7f, dotPaint)
        canvas.drawCircle(x, staff.top + 25f, 1.7f, dotPaint)
    }

    private fun drawElement(
        canvas: Canvas,
        element: LayoutElement,
        model: NotationLayout,
        beamStemTip: Float?,
        accidentalPlacement: AccidentalLayoutGeometry.Placement?,
    ) {
        val paint = when {
            element.scoreElementId in activeNoteIds -> activePaint
            element.scoreElementId == selectedElementId -> selectedPaint
            element.isRest -> restPaint
            else -> notePaint
        }
        val note = element.note
        if (note != null) {
            drawNote(canvas, element, note, paint, model, beamStemTip, accidentalPlacement)
        } else {
            drawRest(canvas, element, paint, model)
        }
    }

    private fun drawNote(
        canvas: Canvas,
        element: LayoutElement,
        note: Note,
        paint: Paint,
        model: NotationLayout,
        beamStemTip: Float?,
        accidentalPlacement: AccidentalLayoutGeometry.Placement?,
    ) {
        val cx = element.centerX
        val cy = element.centerY
        val staff = model.staffs.lastOrNull {
            it.partId == element.partId && it.staffNumber == element.staffNumber
        }
        drawLedgerLines(canvas, cx, cy, staff?.top ?: (cy - 20f))
        val accidental = note.notation.accidental
        if (!accidental.isNullOrBlank()) {
            val glyphName = note.notation.accidentalSmufl?.takeIf(String::isNotBlank)
                ?: accidentalGlyphName(accidental)
            val placement = accidentalPlacement
                ?: AccidentalLayoutGeometry.Placement(cx - 18f, cy, 0)
            if (placement.visible) {
                if (smuflGlyphText(glyphName) != null) {
                    drawMusicGlyphCentered(canvas, glyphName, placement.centerX, placement.centerY, 21f)
                } else {
                    drawMusicGlyph(
                        canvas, glyphName, placement.centerX, placement.centerY + 7f, 21f,
                        fallbackText = accidental
                    )
                }
            }
        }

        val type = note.notation.noteType ?: durationType(note.duration.quarterNotes.toDouble())
        val hollow = type == "whole" || type == "half" || type == "breve" || type == "long"
        drawNotehead(
            canvas, cx, cy, paint, hollow, note.notation.notehead, type
        )

        val stemDirection = note.notation.stemDirection?.lowercase()
        val stemUp = stemUp(note, element, model)
        val noteInkPaint = Paint(stemPaint).apply { color = paint.color }
        val noteDotPaint = Paint(dotPaint).apply { color = paint.color }
        val hasStem = type != "whole" && type != "breve" && type != "long" &&
            stemDirection != "none"
        if (hasStem) {
            val noteheadGlyph = engravingEngine.noteheadGlyph(note.notation.notehead, type)
            val stemGeometry = engravingEngine.stemGeometry(
                centerX = cx,
                centerY = cy,
                stemUp = stemUp,
                noteheadGlyph = noteheadGlyph?.let(::smuflGlyphText),
                noteheadSize = 36f,
                staffTop = staff?.top ?: (cy - 20f),
            )
            val stemX = stemGeometry.x
            val stemEndY = beamStemTip ?: stemGeometry.tipY
            canvas.drawLine(stemX, stemGeometry.baseY, stemX, stemEndY, noteInkPaint)
            val flagCount = flagCount(type)
            if (flagCount > 0 && note.notation.beams.none { it.value in setOf("begin", "continue", "end") }) {
                drawFlags(canvas, stemX, stemEndY, stemUp, flagCount, noteInkPaint)
            }
        }
        repeat(note.notation.dots.coerceIn(0, 4)) { index ->
            canvas.drawCircle(cx + 11f + index * 5f, cy - 1f, 1.5f, noteDotPaint)
        }
        drawArticulations(canvas, note, cx, cy, stemUp, noteInkPaint, staff?.top)
    }

    private fun drawArticulations(
        canvas: Canvas,
        note: Note,
        x: Float,
        y: Float,
        stemUp: Boolean,
        paint: Paint,
        staffTop: Float?,
    ) {
        // Music glyphs must be filled. Passing the stem's STROKE paint made the tiny
        // Bravura staccato dot render as an almost invisible outline.
        val glyphPaint = Paint(paint).apply {
            style = Paint.Style.FILL
            textAlign = Paint.Align.LEFT
            typeface = musicTypeface
        }
        val defaultArticulationSide = if (stemUp) "below" else "above"
        val articulationMarks = note.notation.articulationMarks.ifEmpty {
            note.notation.articulations.map { NotationMark(name = it) }
        }
        articulationMarks.forEachIndexed { index, mark ->
            if (!mark.printObject) return@forEachIndexed
            val side = mark.placement?.lowercase()
                ?.takeIf { it == "above" || it == "below" }
                ?: defaultArticulationSide
            val glyph = mark.smuflGlyphName?.takeIf { smuflGlyphCodepoints.containsKey(it) }
                ?: when (mark.name.lowercase()) {
                    "staccato", "spiccato" -> "articStaccato" + side.replaceFirstChar { it.uppercase() }
                    "tenuto" -> "articTenuto" + side.replaceFirstChar { it.uppercase() }
                    "detached-legato" -> "articTenutoStaccato" + side.replaceFirstChar { it.uppercase() }
                    "accent" -> "articAccent" + side.replaceFirstChar { it.uppercase() }
                    "strong-accent", "marcato" -> "articMarcato" + side.replaceFirstChar { it.uppercase() }
                    "staccatissimo" -> "articStaccatissimo" + side.replaceFirstChar { it.uppercase() }
                    "stress" -> "articStress" + side.replaceFirstChar { it.uppercase() }
                    "unstress" -> "articUnstress" + side.replaceFirstChar { it.uppercase() }
                    else -> null
                }
            glyph?.let {
                drawNotationGlyph(
                    canvas, it, x, y, side, staffTop, glyphPaint,
                    mark.defaultX, mark.defaultY, mark.relativeX, mark.relativeY,
                    stackOffset = index * 6f
                )
            }
        }

        val ornamentMarks = note.notation.ornamentMarks.ifEmpty {
            note.notation.ornaments.map { NotationMark(name = it) }
        }
        ornamentMarks.forEachIndexed { index, mark ->
            if (!mark.printObject) return@forEachIndexed
            val side = mark.placement?.lowercase()
                ?.takeIf { it == "above" || it == "below" } ?: "above"
            val glyph = mark.smuflGlyphName?.takeIf { smuflGlyphCodepoints.containsKey(it) }
                ?: when (mark.name.lowercase()) {
                    "trill-mark" -> "ornamentTrill"
                    "mordent" -> "ornamentMordent"
                    "inverted-mordent" -> "ornamentMordent"
                    "turn" -> "ornamentTurn"
                    "inverted-turn" -> "ornamentTurnInverted"
                    else -> null
                }
            glyph?.let {
                drawNotationGlyph(
                    canvas, it, x, y, side, staffTop, glyphPaint,
                    mark.defaultX, mark.defaultY, mark.relativeX, mark.relativeY,
                    stackOffset = index * 7f
                )
            }
        }

        // Bowing and string techniques are MusicXML <technical> marks.
        note.notation.technical.forEachIndexed { index, mark ->
            if (!mark.printObject) return@forEachIndexed
            val side = mark.placement?.lowercase()
                ?.takeIf { it == "above" || it == "below" } ?: "above"
            val glyph = mark.smuflGlyphName?.takeIf { smuflGlyphCodepoints.containsKey(it) }
                ?: when (mark.name.lowercase()) {
                    "up-bow" -> "stringsUpBow"
                    "down-bow" -> "stringsDownBow"
                    "harmonic" -> "stringsHarmonic"
                    "thumb-position" -> "stringsThumbPosition"
                    else -> null
                }
            glyph?.let {
                drawNotationGlyph(
                    canvas, it, x, y, side, staffTop, glyphPaint,
                    mark.defaultX, mark.defaultY, mark.relativeX, mark.relativeY,
                    stackOffset = index * 8f
                )
            }
        }
    }

    /**
     * Draw a Bravura SMuFL glyph using the actual Android font metrics.
     * The previous implementation treated SMuFL bounding-box coordinates as
     * Android baseline offsets. Those coordinate systems have opposite Y axes,
     * which could push small glyphs such as staccato into the notehead.
     */
    private fun drawNotationGlyph(
        canvas: Canvas,
        glyphName: String,
        noteX: Float,
        noteY: Float,
        placement: String,
        staffTop: Float?,
        paint: Paint,
        defaultX: Float?,
        defaultY: Float?,
        relativeX: Float?,
        relativeY: Float?,
        stackOffset: Float,
    ) {
        val codepoint = smuflGlyphCodepoints[glyphName] ?: return
        val text = String(Character.toChars(codepoint))
        val size = 40f
        val oldSize = paint.textSize
        val oldAlign = paint.textAlign
        val oldTypeface = paint.typeface
        val oldStyle = paint.style
        val oldScaleX = paint.textScaleX
        paint.textSize = size
        paint.textAlign = Paint.Align.LEFT
        paint.typeface = musicTypeface
        paint.style = Paint.Style.FILL
        paint.textScaleX = 1f

        val bounds = android.graphics.Rect()
        paint.getTextBounds(text, 0, text.length, bounds)
        if (bounds.isEmpty) {
            paint.textSize = oldSize
            paint.textAlign = oldAlign
            paint.typeface = oldTypeface
            paint.style = oldStyle
            paint.textScaleX = oldScaleX
            return
        }

        // Bravura's glyph origin is centered using the real font bounds, not
        // the notehead center or an estimated advance width.
        val xTenths = (defaultX ?: 0f) + (relativeX ?: 0f)
        val centerX = noteX + xTenths
        val originX = centerX - (bounds.left + bounds.right) / 2f

        val yTenths = (defaultY ?: 0f) + (relativeY ?: 0f)
        val baselineY = if (defaultY != null || relativeY != null) {
            // MusicXML positive Y is upward from the staff's top line.
            val targetCenterY = (staffTop ?: noteY) - yTenths
            targetCenterY - (bounds.top + bounds.bottom) / 2f
        } else if (placement == "below") {
            val desiredTop = noteY + 5.5f + stackOffset
            desiredTop - bounds.top
        } else {
            val desiredBottom = noteY - 5.5f - stackOffset
            desiredBottom - bounds.bottom
        }

        canvas.drawText(text, originX, baselineY, paint)
        paint.textSize = oldSize
        paint.textAlign = oldAlign
        paint.typeface = oldTypeface
        paint.style = oldStyle
        paint.textScaleX = oldScaleX
    }

    private fun drawDynamic(canvas: Canvas, dynamic: DynamicLayout) {
        if (!dynamic.printObject || dynamic.displayText.isBlank()) return
        dynamic.glyphName?.let { glyph ->
            if (smuflGlyphText(glyph) != null) {
                val oldColor = dynamicPaint.color
                dynamicPaint.color = dynamic.color?.let {
                    runCatching { android.graphics.Color.parseColor(it) }.getOrNull()
                } ?: 0xFF333333.toInt()
                val centerY = dynamic.y - dynamic.fontSize * 0.32f
                drawMusicGlyphCentered(canvas, glyph, dynamic.x, centerY, dynamic.fontSize, dynamicPaint)
                dynamicPaint.color = oldColor
                return
            }
        }
        val oldSize = dynamicPaint.textSize
        val oldTypeface = dynamicPaint.typeface
        val oldAlign = dynamicPaint.textAlign
        val oldColor = dynamicPaint.color
        dynamicPaint.textSize = dynamic.fontSize
        dynamicPaint.textAlign = Paint.Align.CENTER
        val style = when {
            dynamic.fontWeight.equals("bold", true) && dynamic.fontStyle.equals("italic", true) -> Typeface.BOLD_ITALIC
            dynamic.fontWeight.equals("bold", true) -> Typeface.BOLD
            dynamic.fontStyle.equals("italic", true) -> Typeface.ITALIC
            dynamic.fontWeight == null && dynamic.fontStyle == null -> Typeface.BOLD_ITALIC
            else -> Typeface.NORMAL
        }
        val family = when (dynamic.fontFamily?.lowercase()) {
            "sans-serif", "arial", "helvetica" -> Typeface.SANS_SERIF
            "monospace" -> Typeface.MONOSPACE
            else -> Typeface.SERIF
        }
        dynamicPaint.typeface = Typeface.create(family, style)
        dynamicPaint.color = dynamic.color?.let {
            runCatching { android.graphics.Color.parseColor(it) }.getOrNull()
        } ?: 0xFF333333.toInt()
        canvas.drawText(dynamic.displayText, dynamic.x, dynamic.y, dynamicPaint)
        dynamicPaint.textSize = oldSize
        dynamicPaint.typeface = oldTypeface
        dynamicPaint.textAlign = oldAlign
        dynamicPaint.color = oldColor
    }

    private fun drawDynamicWedge(canvas: Canvas, wedge: ir.scorika.core.music.layout.DynamicWedgeLayout) {
        if (wedge.endX <= wedge.startX) return
        val oldWidth = stemPaint.strokeWidth
        val oldEffect = stemPaint.pathEffect
        stemPaint.strokeWidth = 1.15f
        stemPaint.pathEffect = when (wedge.lineType?.lowercase()) {
            "dashed" -> android.graphics.DashPathEffect(floatArrayOf(5f, 3f), 0f)
            "dotted" -> android.graphics.DashPathEffect(floatArrayOf(1.5f, 3f), 0f)
            else -> null
        }
        val a = wedge.startSpread / 2f
        val b = wedge.endSpread / 2f
        val upper = Path().apply {
            moveTo(wedge.startX, wedge.centerY - (if (wedge.crescendo) a else b))
            lineTo(wedge.endX, wedge.centerY - (if (wedge.crescendo) b else a))
        }
        val lower = Path().apply {
            moveTo(wedge.startX, wedge.centerY + (if (wedge.crescendo) a else b))
            lineTo(wedge.endX, wedge.centerY + (if (wedge.crescendo) b else a))
        }
        canvas.drawPath(upper, stemPaint)
        canvas.drawPath(lower, stemPaint)
        if (wedge.niente) canvas.drawCircle(if (wedge.crescendo) wedge.startX else wedge.endX, wedge.centerY, 2.4f, dotPaint)
        stemPaint.strokeWidth = oldWidth
        stemPaint.pathEffect = oldEffect
    }

    private fun drawNotehead(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        paint: Paint,
        hollow: Boolean,
        rawShape: String?,
        type: String,
    ) {
        val shape = rawShape?.lowercase() ?: "normal"
        val glyph = engravingEngine.noteheadGlyph(shape, type)
        if (glyph != null && smuflGlyphCodepoints.containsKey(glyph)) {
            // SMuFL notehead glyphs are one staff-space high (one quarter of the font em).
            // A 36px em therefore gives a ~9px head, close to the previous native oval.
            drawMusicGlyphCentered(canvas, glyph, cx, cy, 36f, paint)
            return
        }
        val oldStyle = paint.style
        val oldWidth = paint.strokeWidth
        if (hollow) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1.5f
        }
        when (shape) {
            "x" -> {
                canvas.drawLine(cx - 5f, cy - 5f, cx + 5f, cy + 5f, stemPaint)
                canvas.drawLine(cx - 5f, cy + 5f, cx + 5f, cy - 5f, stemPaint)
            }
            "diamond" -> {
                val path = Path().apply {
                    moveTo(cx, cy - 6f); lineTo(cx + 5f, cy)
                    lineTo(cx, cy + 6f); lineTo(cx - 5f, cy); close()
                }
                canvas.drawPath(path, paint)
            }
            "triangle" -> {
                val path = Path().apply {
                    moveTo(cx, cy - 6f); lineTo(cx + 6f, cy + 5f)
                    lineTo(cx - 6f, cy + 5f); close()
                }
                canvas.drawPath(path, paint)
            }
            "square" -> canvas.drawRect(cx - 5f, cy - 5f, cx + 5f, cy + 5f, paint)
            "slash" -> canvas.drawLine(cx - 6f, cy + 6f, cx + 6f, cy - 6f, stemPaint)
            "circle-x" -> {
                canvas.drawCircle(cx, cy, 5f, paint)
                canvas.drawLine(cx - 4f, cy - 4f, cx + 4f, cy + 4f, stemPaint)
                canvas.drawLine(cx - 4f, cy + 4f, cx + 4f, cy - 4f, stemPaint)
            }
            else -> {
                canvas.save()
                canvas.rotate(-18f, cx, cy)
                canvas.drawOval(RectF(cx - 6.2f, cy - 4.1f, cx + 6.2f, cy + 4.1f), paint)
                canvas.restore()
            }
        }
        paint.style = oldStyle
        paint.strokeWidth = oldWidth
    }

    private fun stemUp(note: Note, element: LayoutElement, model: NotationLayout?): Boolean {
        when (note.notation.stemDirection?.lowercase()) {
            "up" -> return true
            "down" -> return false
            "none" -> return true
        }
        val staffTop = model?.staffs?.lastOrNull {
            it.partId == element.partId && it.staffNumber == element.staffNumber
        }?.top ?: (element.centerY - 20f)
        return element.centerY >= staffTop + 20f
    }

    private fun drawLedgerLines(canvas: Canvas, x: Float, y: Float, staffTop: Float) {
        // VexFlow starts ledger lines at staff positions 0 and 6, not on the
        // bottom/top staff lines when a note is merely in the adjacent space.
        LedgerLineGeometry.positions(y, staffTop, staffLineSpacing).forEach { lineY ->
            canvas.drawLine(x - 10f, lineY, x + 10f, lineY, staffPaint)
        }
    }

    private fun drawFlags(
        canvas: Canvas,
        x: Float,
        endY: Float,
        stemUp: Boolean,
        count: Int,
        paint: Paint,
    ) {
        repeat(count.coerceIn(1, 5)) { index ->
            val offset = index * 5f
            val path = Path().apply {
                if (stemUp) {
                    moveTo(x, endY + offset)
                    cubicTo(x + 12f, endY + 4f + offset, x + 13f, endY + 12f + offset, x + 5f, endY + 17f + offset)
                } else {
                    moveTo(x, endY - offset)
                    cubicTo(x - 12f, endY - 4f - offset, x - 13f, endY - 12f - offset, x - 5f, endY - 17f - offset)
                }
            }
            canvas.drawPath(path, paint)
        }
    }

    private fun drawRest(
        canvas: Canvas,
        element: LayoutElement,
        paint: Paint,
        model: NotationLayout,
    ) {
        val rest = element.rest
        val parsedType = rest?.let { durationType(it.duration.quarterNotes.toDouble()) } ?: "quarter"
        val type = RestEngravingGeometry.vexFlowDurationType(parsedType)
        val glyph = when (type) {
            "breve" -> "restDoubleWhole"
            "long" -> "restLonga"
            "whole" -> "restWhole"
            "half" -> "restHalf"
            "eighth" -> "rest8th"
            "16th" -> "rest16th"
            "32nd" -> "rest32nd"
            "64th" -> "rest64th"
            "128th" -> "rest128th"
            else -> "restQuarter"
        }
        val staffTop = model.staffs.lastOrNull {
            it.partId == element.partId && it.staffNumber == element.staffNumber
        }?.top ?: (element.centerY - 20f)
        // OSMD uses rest/display-step + display-octave as the rest's written pitch.
        // Shift the duration-specific default glyph baseline by the same staff-grid
        // delta used by note positioning. With no XML display pitch, this is zero.
        val customPositionShift = element.centerY - (staffTop + 20f)
        val baselineY = RestEngravingGeometry.baselineY(staffTop, staffLineSpacing, type) + customPositionShift
        val glyphSize = RestEngravingGeometry.VEXFLOW_MUSIC_GLYPH_SIZE
        drawMusicGlyph(canvas, glyph, element.centerX, baselineY, glyphSize, paint)

        val dotCount = rest?.dots?.coerceIn(0, 4) ?: 0
        if (dotCount == 0) return

        // VexFlow attaches augmentation-dot glyphs to the right edge of the rest.
        // Measure both SMuFL glyphs at the same 30pt (40px) music-font size.
        val restText = smuflGlyphText(glyph)
        val dotText = smuflGlyphText("augmentationDot")
        if (restText != null && dotText != null) {
            val metricsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = musicTypeface
                textSize = glyphSize
            }
            val restWidth = metricsPaint.measureText(restText)
            val dotWidth = metricsPaint.measureText(dotText)
            val firstDotCenterX = element.centerX + restWidth / 2f + 2f + dotWidth / 2f
            val dotY = RestEngravingGeometry.dotBaselineY(baselineY, staffLineSpacing, type)
            repeat(dotCount) { index ->
                drawMusicGlyph(
                    canvas, "augmentationDot",
                    firstDotCenterX + index * (dotWidth + 1f),
                    dotY, glyphSize, paint
                )
            }
        } else {
            // Keep rests readable if the SMuFL augmentation-dot mapping is unavailable.
            repeat(dotCount) { index ->
                canvas.drawCircle(
                    element.centerX + 10f + index * 5f,
                    RestEngravingGeometry.dotBaselineY(baselineY, staffLineSpacing, type),
                    1.5f, paint
                )
            }
        }
    }

    private fun beamSegments(model: NotationLayout): List<List<BeamElement>> {
        // Keep rests in the ordered event stream so a rest or an unmarked note
        // cannot accidentally bridge two independent MusicXML beam groups.
        val groups = model.elements.groupBy { element ->
            val voiceId = element.note?.voiceId ?: element.rest?.voiceId.orEmpty()
            "${element.partId}|${element.measureId}|${element.staffNumber}|$voiceId"
        }
        return groups.values.flatMap { group ->
            val ordered = group.sortedBy { it.centerX }
            val segments = mutableListOf<List<BeamElement>>()
            val current = mutableListOf<BeamElement>()
            fun finishGroup() {
                if (current.size >= 2) segments += current.toList()
                current.clear()
            }
            ordered.forEach { element ->
                val note = element.note
                if (note == null) { finishGroup(); return@forEach }
                val mark = note.notation.beams.firstOrNull { it.number == 1 }?.value?.lowercase()
                val item = BeamElement(element, note, note.notation.beams)
                when (mark) {
                    "begin" -> { finishGroup(); current += item }
                    "continue" -> current += item
                    "end" -> { current += item; finishGroup() }
                    else -> finishGroup()
                }
            }
            finishGroup()
            segments
        }
    }

    private fun beamStemGeometry(item: BeamElement, model: NotationLayout, groupStemUp: Boolean): EngravingEngine.StemGeometry {
        val staffTop = model.staffs.lastOrNull {
            it.partId == item.element.partId && it.staffNumber == item.element.staffNumber
        }?.top ?: (item.element.centerY - 20f)
        val type = item.note.notation.noteType ?: durationType(item.note.duration.quarterNotes.toDouble())
        val glyph = engravingEngine.noteheadGlyph(item.note.notation.notehead, type)
        return engravingEngine.stemGeometry(item.element.centerX, item.element.centerY, groupStemUp,
            glyph?.let(::smuflGlyphText), 36f, staffTop)
    }

    // Fit one group-wide line to every stem tip, then clamp to VexFlow's default slope range.
    // This is more stable than allowing only the first and last note to determine the angle.
    private fun beamLine(segment: List<BeamElement>, model: NotationLayout): BeamLine? {
        if (segment.size < 2) return null
        val groupStemUp = stemUp(segment.first().note, segment.first().element, model)
        val points = segment.map { item ->
            val stem = beamStemGeometry(item, model, groupStemUp)
            stem.x to stem.tipY
        }
        val meanX = points.map { it.first }.average().toFloat()
        val meanY = points.map { it.second }.average().toFloat()
        val variance = points.sumOf { (x, _) -> ((x - meanX).toDouble() * (x - meanX)) }
        val slope = if (variance <= 0.001) 0f else {
            (points.sumOf { (x, y) -> ((x - meanX) * (y - meanY)).toDouble() } / variance)
                .toFloat().coerceIn(-0.25f, 0.25f)
        }
        return BeamLine(meanX, meanY, slope)
    }

    private fun buildBeamStemTips(model: NotationLayout): Map<String, Float> {
        val tips = mutableMapOf<String, Float>()
        beamSegments(model).forEach { segment ->
            val line = beamLine(segment, model) ?: return@forEach
            val groupStemUp = stemUp(segment.first().note, segment.first().element, model)
            val innerEdgeOffset = if (groupStemUp) staffLineSpacing * 0.5f else 0f
            segment.forEach { item ->
                tips[item.element.scoreElementId] = line.yAt(stemX(item, model, groupStemUp)) + innerEdgeOffset
            }
        }
        return tips
    }

    private fun drawBeamGroups(canvas: Canvas, model: NotationLayout) {
        beamSegments(model).forEach { drawBeamSegment(canvas, it, model) }
    }

    private fun drawBeamSegment(canvas: Canvas, segment: List<BeamElement>, model: NotationLayout) {
        if (segment.size < 2) return
        val stemUp = stemUp(segment.first().note, segment.first().element, model)
        val line = beamLine(segment, model) ?: return
        val beamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = when {
                segment.any { it.element.scoreElementId in activeNoteIds } -> activePaint.color
                segment.any { it.element.scoreElementId == selectedElementId } -> selectedPaint.color
                else -> notePaint.color
            }
            style = Paint.Style.FILL
        }
        val maxLevel = segment.maxOf { item -> item.beams.maxOfOrNull { it.number } ?: 1 }.coerceIn(1, 8)
        val beamThickness = staffLineSpacing * 0.5f
        val beamLevelGap = staffLineSpacing * 0.75f
        fun yAt(x: Float, level: Int): Float =
            line.yAt(x) + (level - 1) * beamLevelGap * if (stemUp) 1f else -1f
        fun drawFilledBeam(x1: Float, x2: Float, level: Int) {
            if (x2 - x1 < 0.5f) return
            val y1 = yAt(x1, level)
            val y2 = yAt(x2, level)
            val inner = if (stemUp) 1f else -1f
            val path = Path().apply {
                moveTo(x1, y1); lineTo(x2, y2)
                lineTo(x2, y2 + beamThickness * inner)
                lineTo(x1, y1 + beamThickness * inner); close()
            }
            canvas.drawPath(path, beamPaint)
        }
        for (level in 1..maxLevel) {
            val marked = segment.map { item ->
                item to item.beams.firstOrNull { it.number == level }?.value?.lowercase()
            }
            marked.zipWithNext().forEach { (left, right) ->
                val lv = left.second; val rv = right.second
                val leftHook = lv == "forward hook" || lv == "backward hook"
                val rightHook = rv == "forward hook" || rv == "backward hook"
                if (lv != null && rv != null && !leftHook && !rightHook) {
                    drawFilledBeam(stemX(left.first, model, stemUp), stemX(right.first, model, stemUp), level)
                }
            }
            // VexFlow's default partialBeamLength is 10 logical units.
            marked.forEachIndexed { index, (item, value) ->
                if (level == 1 || value !in setOf("forward hook", "backward hook")) return@forEachIndexed
                val neighbor = if (value == "forward hook") segment.getOrNull(index + 1)
                    else segment.getOrNull(index - 1)
                if (neighbor == null) return@forEachIndexed
                val x = stemX(item, model, stemUp); val nx = stemX(neighbor, model, stemUp)
                val direction = if (nx >= x) 1f else -1f
                val hookEnd = x + direction * minOf(10f, kotlin.math.abs(nx - x))
                drawFilledBeam(minOf(x, hookEnd), maxOf(x, hookEnd), level)
            }
        }
    }

    private fun stemX(item: BeamElement, model: NotationLayout, groupStemUp: Boolean? = null): Float {
        val staffTop = model.staffs.lastOrNull {
            it.partId == item.element.partId && it.staffNumber == item.element.staffNumber
        }?.top ?: (item.element.centerY - 20f)
        val type = item.note.notation.noteType ?: durationType(item.note.duration.quarterNotes.toDouble())
        val glyph = engravingEngine.noteheadGlyph(item.note.notation.notehead, type)
        return engravingEngine.stemGeometry(item.element.centerX, item.element.centerY,
            groupStemUp ?: stemUp(item.note, item.element, model), glyph?.let(::smuflGlyphText), 36f, staffTop).x
    }

    private fun buildAccidentalPlacements(
        model: NotationLayout,
    ): Map<String, AccidentalLayoutGeometry.Placement> {
        val requests = model.elements.mapNotNull { element ->
            val note = element.note ?: return@mapNotNull null
            val accidental = note.notation.accidental?.takeIf(String::isNotBlank)
                ?: return@mapNotNull null
            val glyphName = note.notation.accidentalSmufl?.takeIf(String::isNotBlank)
                ?: accidentalGlyphName(accidental)
            val glyphText = smuflGlyphText(glyphName) ?: accidental
            val bounds = engravingEngine.glyphBounds(glyphText, 21f)
            val staffTop = model.staffs.lastOrNull {
                it.partId == element.partId && it.staffNumber == element.staffNumber
            }?.top ?: (element.centerY - 20f)
            AccidentalLayoutGeometry.Request(
                id = element.scoreElementId,
                centerX = element.centerX,
                centerY = element.centerY,
                glyphWidth = maxOf(bounds.width(), engravingEngine.glyphAdvance(glyphText, 21f)),
                glyphHeight = maxOf(bounds.height(), 10f),
                groupKey = "${element.partId}:${element.staffNumber}:${element.centerX.toBits()}",
                line = (staffTop + 40f - element.centerY) / 5f,
                accidentalType = accidentalColumnType(glyphName, accidental),
                glyphKey = glyphName,
            )
        }
        val result = linkedMapOf<String, AccidentalLayoutGeometry.Placement>()
        requests.groupBy { it.groupKey }.values.forEach { group ->
            // OSMD/VexFlow share one accidental for unison notes at the same staff position.
            val unique = group.distinctBy { it.line.toBits().toString() + ":" + it.glyphKey }
            val calculated = AccidentalLayoutGeometry.layout(unique)
            val firstIdByKey = unique.associateBy {
                it.line.toBits().toString() + ":" + it.glyphKey
            }.mapValues { it.value.id }
            group.forEach { request ->
                val key = request.line.toBits().toString() + ":" + request.glyphKey
                val firstId = firstIdByKey.getValue(key)
                calculated[firstId]?.let { placement ->
                    result[request.id] = placement.copy(visible = request.id == firstId)
                }
            }
        }
        return result
    }

    private fun accidentalColumnType(glyphName: String, sourceValue: String): String {
        val normalized = glyphName.lowercase()
        return when {
            normalized == "accidentaldoubleflat" || sourceValue == "flat-flat" || sourceValue == "double-flat" -> "bb"
            normalized == "accidentalflat" || sourceValue == "flat" -> "b"
            normalized == "accidentaldoublesharp" || sourceValue == "double-sharp" -> "##"
            else -> "n"
        }
    }

    private fun accidentalGlyphName(value: String): String = when (value.lowercase()) {
        "sharp" -> "accidentalSharp"
        "flat" -> "accidentalFlat"
        "natural" -> "accidentalNatural"
        "double-sharp" -> "accidentalDoubleSharp"
        "sharp-sharp" -> "accidentalSharpSharp"
        "triple-sharp" -> "accidentalTripleSharp"
        "flat-flat", "double-flat" -> "accidentalDoubleFlat"
        "triple-flat" -> "accidentalTripleFlat"
        "natural-sharp" -> "accidentalNaturalSharp"
        "natural-flat" -> "accidentalNaturalFlat"
        "quarter-sharp" -> "accidentalQuarterToneSharpStein"
        "quarter-flat" -> "accidentalQuarterToneFlatStein"
        "three-quarters-sharp" -> "accidentalThreeQuarterTonesSharpStein"
        "three-quarters-flat" -> "accidentalThreeQuarterTonesFlatTartini"
        "sharp-down" -> "accidentalSharpOneArrowDown"
        "sharp-up" -> "accidentalSharpOneArrowUp"
        "natural-down" -> "accidentalNaturalOneArrowDown"
        "natural-up" -> "accidentalNaturalOneArrowUp"
        "flat-down" -> "accidentalFlatOneArrowDown"
        "flat-up" -> "accidentalFlatOneArrowUp"
        "double-sharp-down" -> "accidentalDoubleSharpOneArrowDown"
        "double-sharp-up" -> "accidentalDoubleSharpOneArrowUp"
        "flat-flat-down" -> "accidentalDoubleFlatOneArrowDown"
        "flat-flat-up" -> "accidentalDoubleFlatOneArrowUp"
        "arrow-down" -> "accidentalArrowDown"
        "arrow-up" -> "accidentalArrowUp"
        "sharp-1" -> "accidental1CommaSharp"
        "sharp-2" -> "accidental2CommaSharp"
        "sharp-3" -> "accidental3CommaSharp"
        "sharp-5" -> "accidental5CommaSharp"
        "flat-1" -> "accidental1CommaFlat"
        "flat-2" -> "accidental2CommaFlat"
        "flat-3" -> "accidental3CommaFlat"
        "flat-4" -> "accidental4CommaFlat"
        "slash-quarter-sharp" -> "accidentalKucukMucennebSharp"
        "slash-sharp" -> "accidentalBuyukMucennebSharp"
        "slash-flat" -> "accidentalBakiyeFlat"
        "double-slash-flat" -> "accidentalBuyukMucennebFlat"
        "sori" -> "accidentalSori"
        "koron" -> "accidentalKoron"
        else -> value
    }

    private fun timeSignatureText(value: Int): String =
        value.toString().map { smuflGlyphText("timeSig$it") ?: it.toString() }.joinToString("")

    private fun timeSignatureTextWidth(text: String): Float {
        val paint = musicTextPaint
        val oldSize = paint.textSize
        val oldTypeface = paint.typeface
        paint.textSize = timeSignatureGlyphSize
        paint.typeface = musicTypeface
        val width = paint.measureText(text)
        paint.textSize = oldSize
        paint.typeface = oldTypeface
        return width
    }

    private fun timeSignatureLineShift(topText: String, bottomText: String): Float {
        val paint = musicTextPaint
        val oldSize = paint.textSize
        val oldTypeface = paint.typeface
        paint.textSize = timeSignatureGlyphSize
        paint.typeface = musicTypeface
        val bounds = android.graphics.Rect()
        paint.getTextBounds(topText, 0, topText.length, bounds)
        val topHeight = bounds.height()
        paint.getTextBounds(bottomText, 0, bottomText.length, bounds)
        val glyphHeight = maxOf(topHeight, bounds.height())
        paint.textSize = oldSize
        paint.typeface = oldTypeface

        // VexFlow shifts numeric signature baselines by half a staff space
        // when the taller text run's measured ink height exceeds 30px.
        return if (glyphHeight > 30) 0.5f else 0f
    }

    private fun drawTimeSignatureText(canvas: Canvas, text: String, leftX: Float, baselineY: Float) {
        val paint = musicTextPaint
        val oldSize = paint.textSize
        val oldAlign = paint.textAlign
        val oldTypeface = paint.typeface
        paint.textSize = timeSignatureGlyphSize
        paint.textAlign = Paint.Align.LEFT
        paint.typeface = musicTypeface
        canvas.drawText(text, leftX, baselineY, paint)
        paint.textSize = oldSize
        paint.textAlign = oldAlign
        paint.typeface = oldTypeface
    }

    private fun smuflGlyphText(glyphName: String): String? =
        smuflGlyphCodepoints[glyphName]?.let { String(Character.toChars(it)) }

    private fun drawMusicGlyphCentered(
        canvas: Canvas,
        glyphName: String,
        centerX: Float,
        centerY: Float,
        size: Float,
        paint: Paint = musicTextPaint,
    ) {
        val codepoint = smuflGlyphCodepoints[glyphName] ?: return
        val text = String(Character.toChars(codepoint))
        val oldSize = paint.textSize
        val oldAlign = paint.textAlign
        val oldTypeface = paint.typeface
        paint.textSize = size
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = musicTypeface
        val bounds = android.graphics.Rect()
        paint.getTextBounds(text, 0, text.length, bounds)
        val baselineY = centerY - (bounds.top + bounds.bottom) / 2f
        canvas.drawText(text, centerX, baselineY, paint)
        paint.textSize = oldSize
        paint.textAlign = oldAlign
        paint.typeface = oldTypeface
    }

    private fun drawMusicGlyph(
        canvas: Canvas,
        glyphName: String,
        x: Float,
        baselineY: Float,
        size: Float,
        paint: Paint = musicTextPaint,
        fallbackText: String? = null,
    ) {
        val codepoint = smuflGlyphCodepoints[glyphName]
        val text = codepoint?.let { it.toChar().toString() } ?: fallbackText ?: return
        val oldSize = paint.textSize
        val oldAlign = paint.textAlign
        val oldTypeface = paint.typeface
        paint.textSize = size
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = musicTypeface
        canvas.drawText(text, x, baselineY, paint)
        paint.textSize = oldSize
        paint.textAlign = oldAlign
        paint.typeface = oldTypeface
    }

    private fun durationType(quarters: Double): String = when {
        quarters >= 8.0 -> "breve"
        quarters >= 4.0 -> "whole"
        quarters >= 2.0 -> "half"
        quarters >= 1.0 -> "quarter"
        quarters >= 0.5 -> "eighth"
        quarters >= 0.25 -> "16th"
        quarters >= 0.125 -> "32nd"
        quarters >= 0.0625 -> "64th"
        else -> "128th"
    }

    private fun flagCount(type: String): Int = when (type) {
        "eighth" -> 1
        "16th" -> 2
        "32nd" -> 3
        "64th" -> 4
        "128th" -> 5
        else -> 0
    }

    private fun noteOffset(pitch: Pitch, clef: String?, clefLine: Int?): Float {
        val step = when (pitch.step) {
            NoteStep.C -> 0; NoteStep.D -> 1; NoteStep.E -> 2; NoteStep.F -> 3
            NoteStep.G -> 4; NoteStep.A -> 5; NoteStep.B -> 6
        }
        val absolute = pitch.octave * 7 + step
        val (reference, line) = when (clef?.uppercase()) {
            "F" -> (3 * 7 + 3) to (clefLine ?: 4)
            "C" -> (4 * 7) to (clefLine ?: 3)
            else -> (4 * 7 + 4) to (clefLine ?: 2)
        }
        return 40f - ((line - 1) * 2 + absolute - reference) * 5f
    }

    private fun measureStart(measure: MeasureLayout) =
        score?.parts?.firstOrNull { it.id == measure.partId }?.measures
            ?.getOrNull(measure.index)?.start?.quarterNotes ?: ir.scorika.core.music.model.Rational.ZERO

    private fun measureEnd(measure: MeasureLayout) =
        score?.parts?.firstOrNull { it.id == measure.partId }?.measures
            ?.getOrNull(measure.index)?.let { it.start.quarterNotes + it.duration.quarterNotes }
            ?: measureStart(measure)

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_UP) {
            val model = layoutModel ?: return false
            val selected = model.hitTest(event.x / density, event.y / density)
            if (selected != null) {
                selectedElementId = selected
                onElementSelected?.invoke(selected)
                val selectedNote = model.elements.firstOrNull {
                    it.scoreElementId == selected
                }?.note
                selectedNote?.let { note ->
                    onNoteSeek?.invoke(note.position.quarterNotes.toDouble())
                }
                performClick()
                return true
            }
        }
        return event.actionMasked == MotionEvent.ACTION_DOWN
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private data class BeamElement(
        val element: LayoutElement,
        val note: Note,
        val beams: List<ir.scorika.core.music.model.BeamMark>,
    )
    private data class BeamLine(val originX: Float, val originY: Float, val slope: Float) {
        fun yAt(x: Float): Float = originY + (x - originX) * slope
    }
}
