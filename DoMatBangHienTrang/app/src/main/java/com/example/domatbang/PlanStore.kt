package com.example.domatbang

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class PlanStore(context: Context) {
    private val prefs = context.getSharedPreferences("plans_offline", Context.MODE_PRIVATE)
    fun save(name: String, walls: List<WallInput>, openings: List<Opening>) {
        val obj = JSONObject().put("walls", JSONArray().apply {
            walls.forEach { put(JSONObject().put("name",it.name).put("length",it.lengthMm)
                .put("thickness",it.thicknessMm).put("turn",it.turnDeg).put("offset",it.endOffsetMm)) }
        }).put("openings", JSONArray().apply {
            openings.forEach { put(JSONObject().put("wall",it.wallName).put("from",it.fromStartMm)
                .put("width",it.widthMm).put("label",it.label).put("kind",it.kind.name)) }
        })
        prefs.edit().putString(name, obj.toString()).apply()
    }
    fun names(): Set<String> = prefs.all.keys
    fun load(name: String): Pair<List<WallInput>,List<Opening>>? = runCatching {
        val obj = JSONObject(prefs.getString(name,null) ?: return null)
        val wa=obj.getJSONArray("walls"); val op=obj.getJSONArray("openings")
        val walls=(0 until wa.length()).map { val a=wa.getJSONObject(it); WallInput(a.getString("name"),a.getDouble("length"),a.getDouble("thickness"),a.getDouble("turn"),a.getDouble("offset")) }
        val openings=(0 until op.length()).map { val a=op.getJSONObject(it); Opening(a.getString("wall"),a.getDouble("from"),a.getDouble("width"),a.getString("label"),OpeningKind.valueOf(a.getString("kind"))) }
        walls to openings
    }.getOrNull()
}
