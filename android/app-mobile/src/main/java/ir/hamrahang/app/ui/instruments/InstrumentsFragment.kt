package ir.hamrahang.app.ui.instruments

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import androidx.core.graphics.PathParser
import androidx.fragment.app.Fragment

/**
 * Listener for circular piano note events.
 * Connect a native audio engine (e.g. FluidSynth) here later.
 */
interface NoteListener {
    fun onNoteOn(midiNote: Int, velocity: Float = 1f)
    fun onNoteOff(midiNote: Int)
}

/** Hosts the native CPiano view. */
class InstrumentsFragment : Fragment() {

    var noteListener: NoteListener? = null

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: android.view.ViewGroup?,
        savedInstanceState: android.os.Bundle?
    ): View {
        val view = CPianoView(requireContext())
        view.noteListener = object : NoteListener {
            override fun onNoteOn(midiNote: Int, velocity: Float) {
                noteListener?.onNoteOn(midiNote, velocity)
            }

            override fun onNoteOff(midiNote: Int) {
                noteListener?.onNoteOff(midiNote)
            }
        }
        return view
    }
}

/**
 * Native Canvas circular piano (CPiano).
 *
 * Pressed state matches the web version:
 * - whole petal fill becomes the note circle color
 * - petal outline uses the same color
 * - no white ring around the note-name circles
 */
class CPianoView(context: Context) : View(context) {

    companion object {
        private const val VIEW_BOX_SIZE = 1100f
        private const val VIEW_BOX_MIN = -50f
        private const val CENTER = 500f
        private const val PETAL_TRANSLATE_X = 2f
        private const val PETAL_TRANSLATE_Y = -120f
        private const val NOTE_RADIUS = 85f
        private const val NOTE_DISTANCE = 420f
        private const val NOTE_COUNT = 12
        private const val NOTE_STEP_DEGREES = 30f
        private const val BASE_MIDI = 60 // C4

        // Exact path `d` from cpiano.svg petal
        private const val PETAL_PATH_DATA =
            "M 0,0 a 30,30,0,0,0,25,-20 l 70 -260 a 120,120,0,0,0,2,-20 " +
                "a 100,100,0,0,0,-200,0 a 120,120,0,0,0,2,20 l 70,260 a 30,30,0,0,0,25,20z"

        private val NOTE_LABELS = arrayOf(
            "C", "C#/Db", "D", "D#/Eb", "E", "F",
            "F#/Gb", "G", "G#/Ab", "A", "A#/Bb", "B"
        )

        // Default (unpressed) petal colors: white / dark like the SVG
        private val PETAL_COLORS = intArrayOf(
            Color.WHITE, 0xFF333333.toInt(), Color.WHITE, 0xFF333333.toInt(),
            Color.WHITE, Color.WHITE, 0xFF333333.toInt(), Color.WHITE,
            0xFF333333.toInt(), Color.WHITE, 0xFF333333.toInt(), Color.WHITE
        )

        // Note circle colors — also used for pressed petal fill + stroke
        private val NOTE_CIRCLE_COLORS = intArrayOf(
            0xFFCC0000.toInt(), // C
            0xFFCC5500.toInt(), // C#/Db
            0xFFFF8800.toInt(), // D
            0xFFCCAA00.toInt(), // D#/Eb
            0xFFFFCC00.toInt(), // E
            0xFF66CC00.toInt(), // F
            0xFF009966.toInt(), // F#/Gb
            0xFF00AAAA.toInt(), // G
            0xFF0066CC.toInt(), // G#/Ab
            0xFF3333CC.toInt(), // A
            0xFF9933CC.toInt(), // A#/Bb
            0xFFCC33AA.toInt()  // B
        )
    }

    var noteListener: NoteListener? = null

    /** pointerId → note index (0..11) */
    private val activePointers = mutableMapOf<Int, Int>()

    /** note index → how many pointers are currently pressing it */
    private val notePressCount = IntArray(NOTE_COUNT)

    private val basePetalPath: Path = PathParser.createPathFromPathData(PETAL_PATH_DATA)
        ?: Path()

    private val drawPath = Path()
    private val matrix = Matrix()

    private val petalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val petalStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }

    private val petalShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = 0x33000000
    }

    private val noteCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val noteTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
        textSize = 48f
    }

    private val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.DKGRAY
        style = Paint.Style.FILL
    }

    private val octaveTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GRAY
        textAlign = Paint.Align.CENTER
        textSize = 28f
        alpha = 160
    }

    init {
        contentDescription = try {
            context.getString(ir.hamrahang.app.R.string.instrument_cpiano)
        } catch (_: Exception) {
            "Circular Piano"
        }
        isClickable = true
        isFocusable = true
        setBackgroundColor(Color.TRANSPARENT)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val size = minOf(width, height).toFloat()
        if (size <= 0f) return

        val left = (width - size) / 2f
        val top = (height - size) / 2f
        val scale = size / VIEW_BOX_SIZE

        canvas.save()
        canvas.translate(left, top)
        canvas.scale(scale, scale)
        canvas.translate(-VIEW_BOX_MIN, -VIEW_BOX_MIN)
        canvas.translate(CENTER, CENTER)

        // Petals
        for (i in 0 until NOTE_COUNT) {
            val angle = i * NOTE_STEP_DEGREES
            val pressed = notePressCount[i] > 0
            val noteColor = NOTE_CIRCLE_COLORS[i]

            matrix.reset()
            matrix.postTranslate(PETAL_TRANSLATE_X, PETAL_TRANSLATE_Y)
            matrix.postRotate(angle)

            drawPath.reset()
            basePetalPath.transform(matrix, drawPath)

            // Soft shadow
            canvas.save()
            canvas.translate(3f, 5f)
            canvas.drawPath(drawPath, petalShadowPaint)
            canvas.restore()

            if (pressed) {
                // Whole petal becomes the note color (like web)
                petalPaint.color = noteColor
                petalPaint.alpha = 255
                canvas.drawPath(drawPath, petalPaint)

                petalStrokePaint.color = noteColor
                petalStrokePaint.alpha = 255
                canvas.drawPath(drawPath, petalStrokePaint)
            } else {
                petalPaint.color = PETAL_COLORS[i]
                petalPaint.alpha = 255
                canvas.drawPath(drawPath, petalPaint)
            }
        }

        // Note circles + labels (no white border ring)
        for (i in 0 until NOTE_COUNT) {
            val angleRad = Math.toRadians((i * NOTE_STEP_DEGREES).toDouble())
            val cx = (Math.sin(angleRad) * NOTE_DISTANCE).toFloat()
            val cy = (-Math.cos(angleRad) * NOTE_DISTANCE).toFloat()

            noteCirclePaint.color = NOTE_CIRCLE_COLORS[i]
            noteCirclePaint.alpha = 255
            canvas.drawCircle(cx, cy, NOTE_RADIUS, noteCirclePaint)

            val label = NOTE_LABELS[i]
            val textY = cy - (noteTextPaint.descent() + noteTextPaint.ascent()) / 2f
            canvas.drawText(label, cx, textY, noteTextPaint)
        }

        canvas.drawCircle(0f, 0f, 4f, centerPaint)
        canvas.drawText("OCT 4", 0f, -70f, octaveTextPaint)

        canvas.restore()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val action = event.actionMasked
        val pointerIndex = event.actionIndex
        val pointerId = event.getPointerId(pointerIndex)

        when (action) {
            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_POINTER_DOWN -> {
                val note = hitTest(event.getX(pointerIndex), event.getY(pointerIndex))
                if (note == -1) {
                    if (action == MotionEvent.ACTION_DOWN) return false
                    return true
                }
                pressNote(pointerId, note)
                parent?.requestDisallowInterceptTouchEvent(true)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                var handled = false
                for (i in 0 until event.pointerCount) {
                    val id = event.getPointerId(i)
                    val note = hitTest(event.getX(i), event.getY(i))
                    val previous = activePointers[id]

                    when {
                        previous == null && note != -1 -> {
                            pressNote(id, note)
                            handled = true
                        }
                        previous != null && note == -1 -> {
                            releaseNote(id)
                            handled = true
                        }
                        previous != null && note != previous -> {
                            releaseNote(id)
                            pressNote(id, note)
                            handled = true
                        }
                        previous != null -> handled = true
                    }
                }
                return handled || activePointers.isNotEmpty()
            }

            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_POINTER_UP -> {
                releaseNote(pointerId)
                if (activePointers.isEmpty()) {
                    parent?.requestDisallowInterceptTouchEvent(false)
                    if (action == MotionEvent.ACTION_UP) performClick()
                }
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                val ids = activePointers.keys.toList()
                for (id in ids) releaseNote(id)
                parent?.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }
        return activePointers.isNotEmpty()
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun pressNote(pointerId: Int, note: Int) {
        if (note !in 0 until NOTE_COUNT) return
        if (activePointers[pointerId] == note) return

        activePointers[pointerId]?.let { old ->
            notePressCount[old] = (notePressCount[old] - 1).coerceAtLeast(0)
            if (notePressCount[old] == 0) {
                noteListener?.onNoteOff(BASE_MIDI + old)
            }
        }

        activePointers[pointerId] = note
        val wasZero = notePressCount[note] == 0
        notePressCount[note]++

        if (wasZero) {
            noteListener?.onNoteOn(BASE_MIDI + note)
        }
        invalidate()
    }

    private fun releaseNote(pointerId: Int) {
        val note = activePointers.remove(pointerId) ?: return
        notePressCount[note] = (notePressCount[note] - 1).coerceAtLeast(0)
        if (notePressCount[note] == 0) {
            noteListener?.onNoteOff(BASE_MIDI + note)
        }
        invalidate()
    }

    private fun hitTest(touchX: Float, touchY: Float): Int {
        val size = minOf(width, height).toFloat()
        if (size <= 0f) return -1

        val left = (width - size) / 2f
        val top = (height - size) / 2f
        val scale = size / VIEW_BOX_SIZE

        val svgX = (touchX - left) / scale + VIEW_BOX_MIN
        val svgY = (touchY - top) / scale + VIEW_BOX_MIN
        val dx = svgX - CENTER
        val dy = svgY - CENTER
        val radius = kotlin.math.hypot(dx, dy)

        if (radius < 100f || radius > 520f) return -1

        var angle = Math.toDegrees(kotlin.math.atan2(dx.toDouble(), -dy.toDouble())).toFloat()
        if (angle < 0f) angle += 360f

        val nearest = Math.round(angle / NOTE_STEP_DEGREES) % NOTE_COUNT
        var difference = kotlin.math.abs(angle - nearest * NOTE_STEP_DEGREES)
        if (difference > 180f) difference = 360f - difference

        return if (difference <= 14.5f) nearest else -1
    }
}
