package com.example.domatbang

import kotlin.math.*

data class WallInput(
    val name: String,
    val lengthMm: Double,
    val thicknessMm: Double,
    val turnDeg: Double = 90.0,
    val endOffsetMm: Double = 0.0
)

data class Opening(
    val wallName: String,
    val fromStartMm: Double,
    val widthMm: Double,
    val label: String,
    val kind: OpeningKind
)
enum class OpeningKind { DOOR, WINDOW }

data class Segment(val label: String, val startMm: Double, val lengthMm: Double, val opening: Boolean = false)
data class PointMm(val x: Double, val y: Double)
data class WallGeometry(val name: String, val start: PointMm, val end: PointMm, val thickness: Double, val length: Double, val segments: List<Segment>)

object FloorPlanEngine {
    fun splitWall(wall: WallInput, openings: List<Opening>): List<Segment> {
        val valid = openings.filter { it.wallName == wall.name && it.fromStartMm >= 0 &&
            it.widthMm > 0 && it.fromStartMm + it.widthMm <= wall.lengthMm }
            .sortedBy { it.fromStartMm }
        val result = mutableListOf<Segment>()
        var cursor = 0.0
        var index = 1
        valid.forEach { opening ->
            if (opening.fromStartMm < cursor) return@forEach
            val gap = opening.fromStartMm - cursor
            if (gap > 0.0) result += Segment("${wall.name}$index", cursor, gap).also { index++ }
            result += Segment(opening.label, opening.fromStartMm, opening.widthMm, true)
            cursor = opening.fromStartMm + opening.widthMm
        }
        if (wall.lengthMm > cursor) result += Segment("${wall.name}$index", cursor, wall.lengthMm - cursor)
        return result
    }

    // Coordinates follow the entered clockwise wall order. Positive offset extends the
    // terminal point along the current wall direction; negative offset shortens it.
    fun build(walls: List<WallInput>, openings: List<Opening>): List<WallGeometry> {
        require(walls.size >= 3) { "Cần ít nhất 3 cạnh tường." }
        val out = mutableListOf<WallGeometry>()
        var x = 0.0; var y = 0.0; var heading = 0.0
        walls.forEachIndexed { i, w ->
            require(w.lengthMm > 0 && w.thicknessMm > 0) { "Chiều dài và độ dày phải lớn hơn 0 (${w.name})." }
            val effective = w.lengthMm + w.endOffsetMm
            require(effective > 0) { "Chiều dài sau độ lệch phải lớn hơn 0 (${w.name})." }
            val start = PointMm(x, y)
            val rad = Math.toRadians(heading)
            x += effective * cos(rad); y += effective * sin(rad)
            val end = PointMm(x, y)
            out += WallGeometry(w.name, start, end, w.thicknessMm, effective, splitWall(w.copy(lengthMm=effective), openings))
            heading += w.turnDeg
        }
        return out
    }
}
