package ir.scorika.app.notation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccidentalLayoutGeometryTest {
    @Test fun verticallyCollidingAccidentalsUseSeparateColumns() {
        val placements = AccidentalLayoutGeometry.layout(
            listOf(
                request("upper", 100f, 10f, "n", line = 4f),
                request("lower", 105f, 14f, "n", line = 3f),
            )
        )
        assertEquals(2, placements.values.map { it.column }.distinct().size)
        assertTrue(placements.getValue("lower").centerX < placements.getValue("upper").centerX)
    }

    @Test fun separatedAccidentalsShareOneColumn() {
        val placements = AccidentalLayoutGeometry.layout(
            listOf(
                request("upper", 90f, 10f, "n", line = 6f),
                request("lower", 120f, 14f, "n", line = 0f),
            )
        )
        assertEquals(1, placements.values.map { it.column }.distinct().size)
        assertEquals(1, placements.values.map { it.centerX }.distinct().size)
    }

    @Test fun widerGlyphMovesTheColumnFartherLeft() {
        val single = AccidentalLayoutGeometry.layout(
            listOf(request("single", 100f, 10f, "n", line = 4f))
        ).getValue("single")
        val wide = AccidentalLayoutGeometry.layout(
            listOf(request("wide", 100f, 20f, "n", line = 4f))
        ).getValue("wide")
        assertTrue(wide.centerX < single.centerX)
    }

    @Test fun flatAndDoubleSharpLinesUseVexFlowCollisionThresholds() {
        val ordinary = AccidentalLayoutGeometry.layout(
            listOf(
                request("a", 100f, 10f, "n", line = 4f),
                request("b", 110f, 10f, "n", line = 2f),
            )
        )
        val flat = AccidentalLayoutGeometry.layout(
            listOf(
                request("a", 100f, 10f, "b", line = 4f),
                request("b", 110f, 10f, "n", line = 1.5f),
            )
        )
        val doubleSharp = AccidentalLayoutGeometry.layout(
            listOf(
                request("a", 100f, 10f, "n", line = 4f),
                request("b", 110f, 10f, "##", line = 1.5f),
            )
        )
        assertTrue(ordinary.getValue("a").column != ordinary.getValue("b").column)
        // The flat-line and double-sharp adjustments reduce the effective collision reach.
        assertEquals(flat.getValue("a").column, flat.getValue("b").column)
        assertEquals(doubleSharp.getValue("a").column, doubleSharp.getValue("b").column)
    }

    @Test fun sevenOrMoreAccidentalLinesUseTheDynamicColumnInterval() {
        val requests = (0..6).map { index ->
            request("note-$index", 100f + index * 5f, 10f, "n", line = 6f - index)
        }
        val placements = AccidentalLayoutGeometry.layout(requests)
        assertEquals(setOf(1, 2, 3, 4), placements.values.map { it.column }.toSet())
        assertEquals(3, placements.getValue("note-6").column)
    }

    @Test fun multipleAccidentalsOnOneStaffLineShareAColumnButKeepSeparateGlyphSlots() {
        val placements = AccidentalLayoutGeometry.layout(
            listOf(
                request("first", 100f, 10f, "b", line = 4f),
                request("second", 100f, 12f, "b", line = 4f),
            )
        )
        assertEquals(1, placements.getValue("first").column)
        assertEquals(1, placements.getValue("second").column)
        assertTrue(placements.getValue("second").centerX > placements.getValue("first").centerX)
    }

    private fun request(
        id: String,
        y: Float,
        width: Float,
        type: String,
        line: Float,
    ) = AccidentalLayoutGeometry.Request(
        id, 100f, y, width, 18f, "staff-1-onset-1", line, type, type
    )
}
