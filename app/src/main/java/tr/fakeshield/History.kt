package tr.fakeshield

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

class History(private val prefs: SharedPreferences) {
    var enabled: Boolean
        get() = prefs.getBoolean("enabled", false)
        set(value) { prefs.edit().putBoolean("enabled",value).apply() }
    fun clear() = prefs.edit().remove("entries").apply()
    fun rows() = JSONArray(prefs.getString("entries","[]") ?: "[]")
    fun save(report: Report) {
        if (!enabled) return
        val previous = rows()
        val records = JSONArray().put(JSONObject()
            .put("time",System.currentTimeMillis())
            .put("score",report.score)
            .put("level",report.level)
            .put("labels",report.signals.joinToString(" • ") { it.label }))
        repeat(minOf(previous.length(),49)) { records.put(previous.getJSONObject(it)) }
        prefs.edit().putString("entries",records.toString()).apply()
    }
}
