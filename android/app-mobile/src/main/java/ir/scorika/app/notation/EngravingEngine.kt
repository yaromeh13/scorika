package ir.scorika.app.notation

import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.max

/**
 * Font-aware engraving measurements shared by the native score renderer.
 *
 * Geometry is expressed in the same density-independent units as NotationLayout.
 * The engine measures the actual SMuFL font instead of assuming every glyph has
 * the same advance or bounding box.
 */
internal class EngravingEngine(typeface: Typeface) {
    private val measurePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        textAlign = Paint.Align.LEFT
    }

    data class StemGeometry(
        val x: Float,
        val tipY: Float,
        val headBounds: RectF,
    )

    data class TextRun(
        val width: Float,
        val centers: List<Float>,
    )

    fun glyphBounds(glyph: String, size: Float): RectF {
        val text = glyph
        measurePaint.textSize = size
        val bounds = Rect()
        measurePaint.getTextBounds(text, 0, text.length, bounds)
        val advance = measurePaint.measureText(text)
        return RectF(
            bounds.left - advance / 2f,
            (bounds.top - bounds.bottom) / 2f,
            bounds.right - advance / 2f,
            (bounds.bottom - bounds.top) / 2f
        )
    }

    fun glyphAdvance(glyph: String, size: Float): Float {
        measurePaint.textSize = size
        return measurePaint.measureText(glyph)
    }

    fun centeredRun(text: String, centerX: Float, size: Float, gap: Float = 1.5f): TextRun =
        centeredGlyphRun(text.map { it.toString() }, centerX, size, gap)

    fun centeredGlyphRun(
        glyphs: List<String>,
        centerX: Float,
        size: Float,
        gap: Float = 1.5f,
    ): TextRun {
        if (glyphs.isEmpty()) return TextRun(0f, emptyList())
        measurePaint.textSize = size
        val advances = glyphs.map { measurePaint.measureText(it) }
        val width = advances.sum() + gap * (advances.size - 1).coerceAtLeast(0)
        var left = centerX - width / 2f
        val centers = advances.map { advance ->
            val center = left + advance / 2f
            left += advance + gap
            center
        }
        return TextRun(width, centers)
    }

    fun keySignatureCenters(
        glyph: String,
        count: Int,
        startX: Float,
        size: Float,
        gap: Float = 2.5f,
    ): TextRun {
        if (count <= 0) return TextRun(0f, emptyList())
        val advance = glyphAdvance(glyph, size).coerceAtLeast(size * 0.25f)
        val step = advance + gap
        return TextRun(
            width = advance + (count - 1) * step,
            centers = List(count) { index -> startX + advance / 2f + index * step }
        )
    }

    fun stemGeometry(
        centerX: Float,
        centerY: Float,
        stemUp: Boolean,
        noteheadGlyph: String?,
        noteheadSize: Float,
        staffTop: Float,
        staffSpace: Float = 10f,
    ): StemGeometry {
        val measuredBounds = noteheadGlyph?.let { glyphBounds(it, noteheadSize) }
            ?.takeIf { it.width() > 0f && it.height() > 0f }
            ?: RectF(-6f, -4f, 6f, 4f)
        val headBounds = RectF(
            centerX + measuredBounds.left,
            centerY + measuredBounds.top,
            centerX + measuredBounds.right,
            centerY + measuredBounds.bottom
        )
        // SMuFL notehead stems attach at the outer edge, not at a fixed offset
        // from the nominal note center.
        val stemX = if (stemUp) headBounds.right - 0.8f else headBounds.left + 0.8f
        val staffMiddle = staffTop + staffSpace * 2f
        val directionalDistance = if (stemUp) {
            max(0f, centerY - staffMiddle)
        } else {
            max(0f, staffMiddle - centerY)
        }
        val length = max(staffSpace * 3.5f, directionalDistance + staffSpace * 1.5f)
        val tipY = centerY + if (stemUp) -length else length
        return StemGeometry(stemX, tipY, headBounds)
    }

    fun noteheadGlyph(shape: String?, type: String): String? = when (shape?.lowercase() ?: "normal") {
        "normal" -> when (type) {
            "breve" -> "noteheadDoubleWhole"
            "whole" -> "noteheadWhole"
            "half" -> "noteheadHalf"
            else -> "noteheadBlack"
        }
        "x" -> "noteheadXBlack"
        "diamond" -> "noteheadDiamondBlack"
        "triangle" -> "noteheadTriangleUpBlack"
        "square" -> "noteheadSquareBlack"
        "slash" -> "noteheadSlashVerticalEnds"
        "circle-x" -> "noteheadCircleX"
        else -> null
    }
}
