package ir.hamrahang.app.ui.instruments

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import androidx.fragment.app.Fragment
import com.caverock.androidsvg.SVG

/** Native Android Canvas renderer for the original CPiano SVG. No audio engine is connected. */
class InstrumentsFragment : Fragment() {

    override fun onCreateView(
        inflater: android.view.LayoutInflater,
        container: android.view.ViewGroup?,
        savedInstanceState: Bundle?
    ): View = CPianoSvgView(requireContext())
}

private class CPianoSvgView(context: Context) : View(context) {

    companion object {
        private const val ASSET_PATH = "scorika/instruments/cpiano/cpiano.svg"
        private const val VIEW_BOX_SIZE = 1100f
        private const val VIEW_BOX_MIN = -50f
        private const val CENTER = 500f
        private const val FIRST_PETAL_OFFSET = 2f
        private const val PETAL_ORIGIN_Y = -120f
        private const val NOTE_RADIUS = 85f
        private const val NOTE_CENTER_Y = -300f
        private const val NOTE_COUNT = 12
        private const val NOTE_STEP_DEGREES = 30f
    }

    private val svg: SVG? = try {
        SVG.getFromAsset(context.assets, ASSET_PATH)
    } catch (_: Exception) {
        null
    }

    private var pressedNote = -1
    private var trackingTouch = false

    private val petalPath = Path().apply {
        // A Canvas path matching the silhouette of the petal in cpiano.svg.
        moveTo(0f, 0f)
        quadTo(16f, 0f, 25f, -20f)
        lineTo(95f, -280f)
        quadTo(100f, -290f, 97f, -300f)
        quadTo(-3f, -400f, -103f, -300f)
        quadTo(-106f, -290f, -101f, -280f)
        lineTo(-31f, -20f)
        quadTo(-16f, 0f, 0f, 0f)
        close()
    }

    private val highlightFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        alpha = 72
        style = Paint.Style.FILL
    }

    private val highlightStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        alpha = 210
        strokeWidth = 5f
        style = Paint.Style.STROKE
    }

    private val noteRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        alpha = 220
        strokeWidth = 7f
        style = Paint.Style.STROKE
    }

    init {
        contentDescription = context.getString(ir.hamrahang.app.R.string.instrument_cpiano)
        isClickable = true
        isFocusable = true
        setBackgroundColor(Color.TRANSPARENT)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val document = svg ?: return
        val size = minOf(width, height).toFloat()
        if (size <= 0f) return

        val left = (width - size) / 2f
        val top = (height - size) / 2f
        document.renderToCanvas(canvas, RectF(left, top, left + size, top + size))

        if (pressedNote !in 0 until NOTE_COUNT) return

        val scale = size / VIEW_BOX_SIZE
        canvas.save()
        canvas.translate(left, top)
        canvas.scale(scale, scale)
        canvas.translate(-VIEW_BOX_MIN, -VIEW_BOX_MIN)
        canvas.translate(CENTER, CENTER)
        canvas.rotate(pressedNote * NOTE_STEP_DEGREES)
        canvas.translate(FIRST_PETAL_OFFSET, PETAL_ORIGIN_Y)

        canvas.drawPath(petalPath, highlightFill)
        canvas.drawPath(petalPath, highlightStroke)
        canvas.drawCircle(FIRST_PETAL_OFFSET * -1f, NOTE_CENTER_Y, NOTE_RADIUS, noteRing)

        canvas.restore()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val note = hitTest(event.x, event.y)
                if (note == -1) return false
                trackingTouch = true
                pressedNote = note
                parent?.requestDisallowInterceptTouchEvent(true)
                invalidate()
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (!trackingTouch) return false
                val note = hitTest(event.x, event.y)
                if (pressedNote != note) {
                    pressedNote = note
                    invalidate()
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                if (!trackingTouch) return false
                val hadPressedNote = pressedNote != -1
                trackingTouch = false
                pressedNote = -1
                invalidate()
                if (hadPressedNote) performClick()
                parent?.requestDisallowInterceptTouchEvent(false)
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                trackingTouch = false
                pressedNote = -1
                invalidate()
                parent?.requestDisallowInterceptTouchEvent(false)
                return true
            }
        }
        return trackingTouch
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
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

        // The petals extend from the center ring to the outer note circles.
        if (radius < 105f || radius > 510f) return -1

        var angle = Math.toDegrees(kotlin.math.atan2(dx.toDouble(), -dy.toDouble())).toFloat()
        if (angle < 0f) angle += 360f

        val nearest = Math.round(angle / NOTE_STEP_DEGREES) % NOTE_COUNT
        var difference = kotlin.math.abs(angle - nearest * NOTE_STEP_DEGREES)
        if (difference > 180f) difference = 360f - difference

        return if (difference <= 14.5f) nearest else -1
    }
}
