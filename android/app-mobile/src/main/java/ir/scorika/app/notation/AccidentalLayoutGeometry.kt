package ir.scorika.app.notation

import kotlin.math.abs

/** Places simultaneous accidental glyphs in the fewest non-overlapping columns. */
internal object AccidentalLayoutGeometry {
    data class Request(
        val id: String,
        val centerX: Float,
        val centerY: Float,
        val glyphWidth: Float,
        val glyphHeight: Float,
        val groupKey: String,
    )

    data class Placement(val centerX: Float, val centerY: Float, val column: Int)

    private data class Column(
        val requests: MutableList<Request> = mutableListOf(),
        var width: Float = 0f,
    )

    fun layout(
        requests: List<Request>,
        noteheadHalfWidth: Float = 6f,
        noteGap: Float = 3f,
        columnGap: Float = 2f,
        verticalGap: Float = 1.5f,
    ): Map<String, Placement> {
        if (requests.isEmpty()) return emptyMap()
        val columns = mutableListOf<Column>()
        requests.sortedWith(compareBy<Request> { it.centerY }.thenBy { it.id }).forEach { request ->
            val column = columns.firstOrNull { candidate ->
                candidate.requests.none { placed ->
                    val required = (request.glyphHeight + placed.glyphHeight) / 2f + verticalGap
                    abs(request.centerY - placed.centerY) < required
                }
            } ?: Column().also(columns::add)
            column.requests += request
            column.width = maxOf(column.width, request.glyphWidth)
        }

        val anchorX = requests.minOf { it.centerX } - noteheadHalfWidth - noteGap
        var consumedWidth = 0f
        val placements = linkedMapOf<String, Placement>()
        columns.forEachIndexed { index, column ->
            val centerX = anchorX - consumedWidth - column.width / 2f
            column.requests.forEach { request ->
                placements[request.id] = Placement(centerX, request.centerY, index)
            }
            consumedWidth += column.width + columnGap
        }
        return placements
    }
}
