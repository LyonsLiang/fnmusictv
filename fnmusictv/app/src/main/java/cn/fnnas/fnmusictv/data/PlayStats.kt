package cn.fnnas.fnmusictv.data

import android.content.Context
import org.json.JSONObject

/** 本机播放计数（用于「最近播放」的播放次数排序）。 */
class PlayStats(private val ctx: Context) {

    private val prefs = ctx.getSharedPreferences("fnmusic_stats", Context.MODE_PRIVATE)

    private fun load(): JSONObject = runCatching {
        JSONObject(prefs.getString("counts", "{}") ?: "{}")
    }.getOrDefault(JSONObject())

    private fun save(json: JSONObject) {
        prefs.edit().putString("counts", json.toString()).apply()
    }

    fun recordAlbum(albumGuid: String?) {
        if (albumGuid.isNullOrBlank()) return
        val json = load()
        val obj = json.optJSONObject(albumGuid) ?: JSONObject()
        obj.put("count", obj.optInt("count", 0) + 1)
        obj.put("last", System.currentTimeMillis())
        json.put(albumGuid, obj)
        save(json)
    }

    fun albumCounts(): Map<String, Int> {
        val json = load()
        val out = HashMap<String, Int>()
        json.keys().forEach { key ->
            out[key] = json.optJSONObject(key)?.optInt("count", 0) ?: 0
        }
        return out
    }

    fun albumLastPlayed(): Map<String, Long> {
        val json = load()
        val out = HashMap<String, Long>()
        json.keys().forEach { key ->
            out[key] = json.optJSONObject(key)?.optLong("last", 0L) ?: 0L
        }
        return out
    }

    fun clear() {
        prefs.edit().remove("counts").apply()
    }
}
