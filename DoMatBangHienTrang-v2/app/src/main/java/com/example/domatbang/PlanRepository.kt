package com.example.domatbang

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class PlanRepository(context: Context) {
    private val prefs = context.getSharedPreferences("floor_plans_v2", Context.MODE_PRIVATE)
    fun save(name: String, walls: List<WallDraft>) {
        val array = JSONArray()
        walls.forEach { w ->
            val pieces = JSONArray().apply { w.piecesMm.forEach { put(it) } }
            val openings = JSONArray().apply { w.openings.forEach { put(JSONObject().put("type",it.type.name).put("width",it.widthMm)) } }
            array.put(JSONObject().put("name",w.name).put("pieces",pieces).put("openings",openings)
                .put("thickness",w.thicknessMm).put("turnMode",w.turnMode).put("customTurn",w.customTurnDeg).put("crooked",w.crookedMm))
        }
        prefs.edit().putString(name,array.toString()).apply()
    }
    fun names(): List<String> = prefs.all.keys.sorted()
    fun load(name: String): List<WallDraft>? = runCatching {
        val a=JSONArray(prefs.getString(name,null) ?: return null)
        (0 until a.length()).map { i ->
            val o=a.getJSONObject(i); val ps=o.getJSONArray("pieces"); val os=o.getJSONArray("openings")
            WallDraft(o.getString("name"),(0 until ps.length()).map{ps.getDouble(it)},
                (0 until os.length()).map{val x=os.getJSONObject(it); OpeningDraft(OpeningType.valueOf(x.getString("type")),x.getDouble("width"))},
                o.getDouble("thickness"),o.getString("turnMode"),o.getDouble("customTurn"),o.getDouble("crooked"))
        }
    }.getOrNull()
}
