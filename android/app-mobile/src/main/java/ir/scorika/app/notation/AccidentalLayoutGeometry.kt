package ir.scorika.app.notation

import kotlin.math.abs

/**
 * Native port of VexFlow's accidental-column rules used by the bundled OSMD/VexFlow
 * engraving path. Staff-line distances are measured in half-spaces (line/space steps).
 */
internal object AccidentalLayoutGeometry {
    data class Request(
        val id: String,
        val centerX: Float,
        val centerY: Float,
        val glyphWidth: Float,
        val glyphHeight: Float,
        val groupKey: String,
        val line: Float,
        val accidentalType: String,
        val glyphKey: String,
    )

    data class Placement(
        val centerX: Float,
        val centerY: Float,
        val column: Int,
        val visible: Boolean = true,
    )

    private data class LineGroup(
        val line: Float,
        val requests: MutableList<Request>,
        val flatLine: Boolean,
        val doubleSharpLine: Boolean,
        val width: Float,
        var column: Int = 1,
    )

    private val columns = mapOf(
        "1:a" to listOf(1),
        "1:b" to listOf(1),
        "2:a" to listOf(1, 2),
        "2:b" to listOf(1, 2),
        "3:a" to listOf(1, 3, 2),
        "3:b" to listOf(1, 2, 1),
        "3:secondOnBottom" to listOf(1, 2, 3),
        "4:a" to listOf(1, 3, 4, 2),
        "4:b" to listOf(1, 2, 3, 1),
        "4:spacedOutTetrachord" to listOf(1, 2, 1, 2),
        "5:a" to listOf(1, 3, 5, 4, 2),
        "5:b" to listOf(1, 2, 4, 3, 1),
        "5:spacedOutPentachord" to listOf(1, 2, 3, 2, 1),
        "5:verySpacedOutPentachord" to listOf(1, 2, 1, 2, 1),
        "6:a" to listOf(1, 3, 5, 6, 4, 2),
        "6:b" to listOf(1, 2, 4, 5, 3, 1),
        "6:spacedOutHexachord" to listOf(1, 3, 2, 1, 3, 2),
        "6:verySpacedOutHexachord" to listOf(1, 2, 1, 2, 1, 2),
    )

    fun layout(
        requests: List<Request>,
        noteheadHalfWidth: Float = 6f,
        noteGap: Float = 3f,
        columnGap: Float = 2f,
        accidentalGap: Float = 3f,
    ): Map<String, Placement> {
        if (requests.isEmpty()) return emptyMap()
        val groups = mutableListOf<LineGroup>()
        requests.sortedWith(compareByDescending<Request> { it.line }.thenBy { it.id }).forEach { request ->
            val last = groups.lastOrNull()
            if (last != null && abs(last.line - request.line) < 0.001f) {
                last.requests += request
                val flat = request.accidentalType in setOf("b", "bb")
                val dbl = request.accidentalType == "##"
                groups[groups.lastIndex] = last.copy(
                    flatLine = last.flatLine && flat,
                    doubleSharpLine = last.doubleSharpLine && dbl,
                    width = last.width + request.glyphWidth + accidentalGap
                )
            } else {
                groups += LineGroup(
                    line = request.line,
                    requests = mutableListOf(request),
                    flatLine = request.accidentalType in setOf("b", "bb"),
                    doubleSharpLine = request.accidentalType == "##",
                    width = request.glyphWidth,
                )
            }
        }

        var start = 0
        var maxColumn = 1
        while (start < groups.size) {
            var end = start
            while (end + 1 < groups.size && collides(groups[end], groups[end + 1])) end++
            val count = end - start + 1
            val cluster = groups.subList(start, end + 1)
            val firstLastPattern = if (collides(cluster.first(), cluster.last())) "a" else "b"
            var pattern = firstLastPattern
            fun separated(a: Int, b: Int) = !collides(cluster[a], cluster[b])
            fun lineGap(a: Int, b: Int) = cluster[a].line - cluster[b].line
            when (count) {
                3 -> if (pattern == "a" && lineGap(1, 2) == 0.5f && lineGap(0, 1) != 0.5f) {
                    pattern = "secondOnBottom"
                }
                4 -> if (separated(0, 2) && separated(1, 3)) pattern = "spacedOutTetrachord"
                5 -> if (pattern == "b" && separated(1, 3)) {
                    pattern = "spacedOutPentachord"
                    if (separated(0, 2) && separated(2, 4)) pattern = "verySpacedOutPentachord"
                }
                6 -> {
                    if (separated(0, 3) && separated(1, 4) && separated(2, 5)) {
                        pattern = "spacedOutHexachord"
                    } else if (separated(0, 2) && separated(2, 4) &&
                        separated(1, 3) && separated(3, 5)) {
                        pattern = "verySpacedOutHexachord"
                    }
                }
            }
            if (count >= 7) {
                var interval = 2
                var collision = true
                while (collision) {
                    collision = false
                    for (i in 0 until count - interval) {
                        if (collides(cluster[i], cluster[i + interval])) {
                            collision = true
                            interval++
                            break
                        }
                    }
                }
                cluster.forEachIndexed { index, group -> group.column = index % interval + 1 }
            } else {
                val assignment = columns["$count:$pattern"]
                    ?: columns["$count:$firstLastPattern"]
                    ?: List(count) { it + 1 }
                cluster.forEachIndexed { index, group -> group.column = assignment[index] }
            }
            maxColumn = maxOf(maxColumn, cluster.maxOfOrNull { it.column } ?: 1)
            start = end + 1
        }

        val widths = FloatArray(maxColumn + 1)
        groups.forEach { group ->
            widths[group.column] = maxOf(widths[group.column], group.width)
        }
        val anchorX = requests.minOf { it.centerX } - noteheadHalfWidth - noteGap
        val leftEdges = FloatArray(maxColumn + 1)
        var consumed = 0f
        for (column in 1..maxColumn) {
            leftEdges[column] = anchorX - consumed - widths[column]
            consumed += widths[column] + columnGap
        }
        val result = linkedMapOf<String, Placement>()
        groups.forEach { group ->
            val groupWidth = group.requests.sumOf { it.glyphWidth.toDouble() }.toFloat() +
                accidentalGap * (group.requests.size - 1).coerceAtLeast(0)
            var x = leftEdges[group.column] + (widths[group.column] - groupWidth)
            group.requests.forEach { request ->
                result[request.id] = Placement(
                    centerX = x + request.glyphWidth / 2f,
                    centerY = request.centerY,
                    column = group.column
                )
                x += request.glyphWidth + accidentalGap
            }
        }
        return result
    }

    private fun collides(upper: LineGroup, lower: LineGroup): Boolean {
        var distance = lower.line - upper.line
        var threshold = 3f
        if (distance > 0f) {
            if (lower.flatLine || lower.doubleSharpLine) threshold = 2.5f
            if (upper.doubleSharpLine) distance -= 0.5f
        } else {
            if (upper.flatLine || upper.doubleSharpLine) threshold = 2.5f
            if (lower.doubleSharpLine) distance -= 0.5f
        }
        return abs(distance) < threshold
    }
}
