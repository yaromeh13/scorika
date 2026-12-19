package ir.scorika.app.notation

import kotlin.math.floor

/**
 * Computes ledger-line Y coordinates for the native linear staff renderer.
 *
 * VexFlow numbers staff positions in half-spaces: the five staff lines occupy
 * positions 1..5, with ledger lines beginning at position 0 below and 6 above.
 * A note in the space just outside the staff therefore does not get a ledger
 * line on the staff's outermost line.
 */
internal object LedgerLineGeometry {
    fun positions(
        noteCenterY: Float,
        staffTop: Float,
        staffLineSpacing: Float,
    ): List<Float> {
        if (staffLineSpacing <= 0f) return emptyList()

        val staffBottom = staffTop + staffLineSpacing * 4f
        val result = mutableListOf<Float>()

        val linesAbove = floor(
            ((staffTop - noteCenterY).coerceAtLeast(0f) + 0.001f) / staffLineSpacing
        ).toInt()
        repeat(linesAbove) { index ->
            result += staffTop - (index + 1) * staffLineSpacing
        }

        val linesBelow = floor(
            ((noteCenterY - staffBottom).coerceAtLeast(0f) + 0.001f) / staffLineSpacing
        ).toInt()
        repeat(linesBelow) { index ->
            result += staffBottom + (index + 1) * staffLineSpacing
        }

        return result
    }
}
