package com.example.domatbang

import kotlin.math.*

enum class OpeningType { DOOR, WINDOW }
data class OpeningDraft(val type: OpeningType, val widthMm: Double)
data class WallDraft(
    val name: String,
    val piecesMm: List<Double>,
    val openings: List<OpeningDraft>,
    val thicknessMm: Double = 100.0,
    val turnMode: String = "Rẽ phải 90°",
    val customTurnDeg: Double = 90.0,
    val crookedMm: Double = 0.0
) {
    val lengthMm: Double get() = piecesMm.sum() + openings.sumOf { it.widthMm }
}
data class Vec(val x: Double, val y: Double)
data class WallLine(val wall: WallDraft, val start: Vec, val end: Vec, val heading: Double)

object PlanGeometry {
    fun walls(input: List<WallDraft>): List<WallLine> {
        var p = Vec(0.0, 0.0)
        var heading = 180.0 // wall A runs from lower-right to lower-left, matching the reference drawing
        val result = mutableListOf<WallLine>()
        input.forEachIndexed { index, wall ->
            val length = wall.lengthMm.coerceAtLeast(1.0)
            val rad = Math.toRadians(heading)
            val q = Vec(p.x + cos(rad) * length - sin(rad) * wall.crookedMm, p.y + sin(rad) * length + cos(rad) * wall.crookedMm)
            result += WallLine(wall, p, q, heading)
            p = q
            val turn = when (wall.turnMode) {
                "Rẽ trái 90°" -> -90.0
                "Rẽ phải 90°" -> 90.0
                "Góc tùy chỉnh" -> wall.customTurnDeg
                else -> 90.0
            }
            heading += turn
        }
        return result
    }

    fun pieceRanges(w: WallDraft): List<Triple<Double, Double, String>> {
        val out = mutableListOf<Triple<Double, Double, String>>()
        var cursor = 0.0
        var pieceIndex = 1
        w.piecesMm.forEachIndexed { i, piece ->
            val len = piece.coerceAtLeast(0.0)
            if (len > 0) {
                out += Triple(cursor, cursor + len, "${w.name}$pieceIndex")
                cursor += len
                pieceIndex++
            }
            if (i < w.openings.size) {
                val opening = w.openings[i]
                cursor += opening.widthMm.coerceAtLeast(0.0)
            }
        }
        return out
    }
}
