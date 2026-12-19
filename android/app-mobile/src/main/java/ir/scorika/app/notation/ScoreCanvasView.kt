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
import ir.scorika.core.music.model.Note
import ir.scorika.core.music.model.NoteStep
import ir.scorika.core.music.model.Pitch
import ir.scorika.core.music.model.Score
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

    var onElementSelected: ((String) -> Unit)? = null

    private var layoutModel: NotationLayout? = null
    private val density get() = resources.displayMetrics.density
    private val staffLineSpacing = 10f
    // VexFlow-like beam metrics in the shared logical staff space.
    private val beamThickness = staffLineSpacing * 0.5f
    private val beamLevelStep = staffLineSpacing * 0.75f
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
    private val restPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF555555.toInt()
        style = Paint.Style.FILL
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF777777.toInt()
        textSize = 10f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }
    private val musicTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF202020.toInt()
        textAlign = Paint.Align.CENTER
        typeface = musicTypeface
    }
    private val stemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF202020.toInt()
        strokeWidth = 1.35f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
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
        model.elements.forEach { element ->
            drawElement(canvas, element, model, beamStemTips[element.scoreElementId])
        }
        model.dynamics.forEach { drawDynamic(canvas, it) }
        drawBeamGroups(canvas, model)
        canvas.restoreToCount(save)
    }

    private fun drawStaff(canvas: Canvas, staff: StaffLayout) {
        for (line in 0..4) {
            val y = staff.top + line * staffLineSpacing
            canvas.drawLine(staff.left, y, staff.right, y, staffPaint)
        }
    }

    private fun drawMeasureLabel(canvas: Canvas, measure: MeasureLayout, staff: StaffLayout) {
        if (staff.staffNumber != 1) return
        labelPaint.textAlign = Paint.Align.LEFT
        val displayNumber = if (measure.number == "0") (measure.index + 1).toString() else measure.number
        canvas.drawText(displayNumber, measure.left + 2f, staff.top - 8f, labelPaint)
    }
