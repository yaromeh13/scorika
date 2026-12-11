package ir.scorika.app.notation

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import ir.scorika.core.music.layout.NotationLayout
import ir.scorika.core.music.layout.NotationLayoutEngine
import ir.scorika.core.music.model.Score

/**
 * Initial native notation renderer. It intentionally draws directly to Canvas and does not
 * embed the Web App or rasterize VexFlow output.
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

    var onElementSelected: ((String) -> Unit)? = null

    private var layoutModel: NotationLayout? = null
    private val staffPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF777777.toInt()
        strokeWidth = dp(1f)
        style = Paint.Style.STROKE
    }
    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF999999.toInt()
        strokeWidth = dp(1f)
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
    private val restPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF555555.toInt()
        style = Paint.Style.FILL
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val model = layoutModel
        val density = resources.displayMetrics.density
        val desiredWidth = ((model?.contentWidth ?: 0f) * density).toInt().coerceAtLeast(suggestedMinimumWidth)
        val desiredHeight = ((model?.contentHeight ?: 0f) * density).toInt().coerceAtLeast(suggestedMinimumHeight)
        setMeasuredDimension(
            resolveSize(desiredWidth, widthMeasureSpec),
            resolveSize(desiredHeight, heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val model = layoutModel ?: return

        model.staffs.forEach { staff ->
            for (line in 0..4) {
                val y = dp(staff.top + line * 10f)
                canvas.drawLine(dp(staff.left), y, dp(staff.right), y, staffPaint)
            }
        }

        model.measures.forEach { measure ->
            val partStaffs = model.staffs.filter { it.partId == measure.partId }
            partStaffs.forEach { staff ->
                canvas.drawLine(
                    dp(measure.left), dp(staff.top),
                    dp(measure.left), dp(staff.top + 40f), barPaint
                )
                canvas.drawLine(
                    dp(measure.right), dp(staff.top),
                    dp(measure.right), dp(staff.top + 40f), barPaint
                )
            }
        }

        model.elements.forEach { element ->
            val paint = when {
                element.scoreElementId in activeNoteIds -> activePaint
                element.scoreElementId == selectedElementId -> selectedPaint
                element.isRest -> restPaint
                else -> notePaint
            }
            val cx = dp(element.centerX)
            val cy = dp(element.centerY)
            if (element.isRest) {
                canvas.drawRect(
                    RectF(cx - dp(5f), cy - dp(4f), cx + dp(5f), cy + dp(4f)),
                    paint
                )
            } else {
                canvas.save()
                canvas.rotate(-18f, cx, cy)
                canvas.drawOval(
                    RectF(cx - dp(6f), cy - dp(4f), cx + dp(6f), cy + dp(4f)),
                    paint
                )
                canvas.restore()
                canvas.drawLine(cx + dp(5f), cy, cx + dp(5f), cy - dp(30f), paint)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_UP) {
            val model = layoutModel ?: return false
            val density = resources.displayMetrics.density
            val selected = model.hitTest(event.x / density, event.y / density)
            if (selected != null) {
                selectedElementId = selected
                onElementSelected?.invoke(selected)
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

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}
