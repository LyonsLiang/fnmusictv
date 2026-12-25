package cn.fnnas.fnmusictv.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.text.Normalizer

/**
 * 专辑介绍（Apple Music 编辑手记）。
 *
 * 数据是服务端生成的一份同源静态 JSON（无需鉴权）：
 * `GET {BASE}/music/static/album-intros.json`，330 KB，gzip 后约 157 KB。
 * 匹配顺序见 [pick]：先按专辑 guid 查 `albums`，未命中再按归一化专辑名查 `byName`；
 * 都没有就返回 null（调用方**不渲染**任何介绍，而不是显示空框）。
 *
 * 缓存策略：落盘到 `filesDir/album-intros.json` + 记录 `Last-Modified`，
 * 下次带 `If-Modified-Since` 条件请求；304 或请求失败都直接复用本地旧数据。
 */
object AlbumIntroStore {
    private const val TAG = "AlbumIntro"
    private const val URL_PATH = "/music/static/album-intros.json"
    private const val FILE_NAME = "album-intros.json"

    /**
     * 能用**大卡**展示的最短正文字数（2026-11-27）。
     * Apple 对单曲 / EP 只给一句简介（如「X (Deluxe Edition)」33 字），那是真实数据但不适合
     * 1210×600 的大卡；短于这个字数的介绍不进「代表专辑」，避免卡片大片留白。
     */
    const val MIN_CARD_BODY = 60
    private const val META_NAME = "album-intros.meta"

    /** 一条专辑介绍；字段名与 JSON 里的单字母 key 对应。 */
    data class Intro(
        val name: String?,
        val artist: String?,
        val text: String?,
        val short: String?,
        val url: String?,
        /** Apple 侧实际命中的专辑名 / 艺人，用于审计与兜底校验。 */
        val appleName: String? = null,
        val appleArtist: String? = null,
        val appleId: String? = null,
        val matchedBy: String? = null,
        val confidence: String? = null,
    ) {
        /** 正文优先，摘要兜底；两者都空返回 null（= 不渲染）。 */
        val body: String? get() = text?.takeIf { it.isNotBlank() } ?: short?.takeIf { it.isNotBlank() }
    }

    @Volatile
    private var loaded: Data? = null

    /**
     * 解析后的整份数据：guid → Intro、归一化专辑名 → Intro（旧客户端兼容）、
     * 归一化「专辑名|艺人」→ Intro（新客户端兜底）。
     */
    class Data(
        val generated: String?,
        val albums: Map<String, Intro>,
        val byName: Map<String, Intro>,
        val byNameArtist: Map<String, Intro> = emptyMap(),
    ) {
        /**
         * 按服务端规定的顺序查：guid 优先，其次「归一化名字 + 归一化艺人」。
         * 使用纯名字的 byName 会放大同名串台（V / 15 / Drive），新客户端不再使用。
         */
        fun pick(guid: String?, name: String?, artist: String?): Intro? =
            albums[guid]?.takeIf { it.body != null }
                ?: byNameArtist[artistKey(name, artist)]?.takeIf { it.body != null }

        /** 有没有这张专辑的介绍（只判断存在，不关心正文空不空）。 */
        fun has(guid: String?, name: String?, artist: String?): Boolean =
            pick(guid, name, artist) != null

        /** 正文是否够长到能撑起一张大卡（见 [MIN_CARD_BODY]）。 */
        fun hasCardWorthy(guid: String?, name: String?, artist: String?): Boolean =
            (pick(guid, name, artist)?.body?.length ?: 0) >= MIN_CARD_BODY
    }

    /** 「专辑名|艺人」索引的 key；两端都用 [normKey]，与生成端一致。 */
    fun artistKey(name: String?, artist: String?): String =
        normKey(name) + "|" + normKey(artist)

    /** 归一化：NFKC → 小写 → 去所有空白。必须与生成端一致，否则 byNameArtist 永远命中不了。 */
    fun normKey(s: String?): String =
        Normalizer.normalize(s ?: "", Normalizer.Form.NFKC)
            .lowercase()
            .replace(Regex("\\s+"), "")

    /** 已加载的数据（可能来自内存 / 磁盘 / 尚为空）。 */
    val data: Data? get() = loaded

    private fun file(ctx: android.content.Context) = File(ctx.filesDir, FILE_NAME)
    private fun metaFile(ctx: android.content.Context) = File(ctx.filesDir, META_NAME)

    /**
     * 首次使用时把磁盘缓存读进内存（同步、很快）；没有缓存返回 null。
     * 电视冷启动后列表页第一帧就需要判断「这张专辑有没有介绍」，所以走同步读盘。
     */
    fun ensureLoaded(ctx: android.content.Context): Data? {
        loaded?.let { return it }
        return runCatching {
            val f = file(ctx)
            if (!f.isFile || f.length() == 0L) return null
            parse(f.readText())
                .also { loaded = it }
        }.onFailure { Log.w(TAG, "读取本地缓存失败: ${it.message}") }.getOrNull()
    }

    /**
     * 预取 / 刷新：有本地缓存时带 If-Modified-Since，服务端 304 就什么都不做。
     * 失败一律吞掉（用旧缓存），**不能影响任何页面的加载**。
     */
    suspend fun refresh(ctx: android.content.Context): Data? = withContext(Dispatchers.IO) {
        ensureLoaded(ctx)
        val url = FnSession.baseUrl.trimEnd('/') + URL_PATH
        val lastModified = runCatching {
            metaFile(ctx).takeIf { it.isFile }?.readText()?.trim()
        }.getOrNull()
        runCatching {
            // 不要手动设置 Accept-Encoding：只有让 OkHttp 自己协商 gzip，它才会自动解压响应。
            // 手动加这个头会让 body 保持压缩字节，JSONObject 直接解析失败（2026-11-27 实测）。
            val builder = Request.Builder().url(url)
            if (!lastModified.isNullOrBlank()) builder.header("If-Modified-Since", lastModified)
            FnHttp.client.newCall(builder.build()).execute().use { resp ->
                when {
                    resp.code == 304 -> {
                        Log.d(TAG, "304 Not Modified，使用本地缓存")
                        loaded
                    }
                    !resp.isSuccessful -> {
                        Log.w(TAG, "HTTP ${resp.code}，保留本地缓存")
                        loaded
                    }
                    else -> {
                        val body = resp.body?.bytes() ?: return@use loaded
                        val text = String(body, Charsets.UTF_8)
                        val parsed = parse(text)
                        // 先写文件再换内存：写盘失败也不影响本次使用。
                        runCatching { file(ctx).writeText(text) }
                        runCatching { resp.header("Last-Modified")?.let { metaFile(ctx).writeText(it) } }
                        loaded = parsed
                        Log.d(TAG, "已更新：${parsed.albums.size} 条介绍（generated=${parsed.generated}）")
                        parsed
                    }
                }
            }
        }.onFailure { Log.w(TAG, "拉取失败，保留本地缓存: ${it.message}") }.getOrNull()
    }

    /** 解析整份 JSON；兼容字段全名（name/artist/text/short/url）与单字母 key。 */
    fun parse(text: String): Data {
        val root = JSONObject(text)
        val albums = parseMap(root.optJSONObject("albums"))
        val byName = parseMap(root.optJSONObject("byName"))
        val byNameArtist = parseMap(root.optJSONObject("byNameArtist"))
        return Data(root.optString("generated").takeIf { it.isNotBlank() }, albums, byName, byNameArtist)
    }

    private fun parseMap(obj: JSONObject?): Map<String, Intro> {
        if (obj == null) return emptyMap()
        val out = HashMap<String, Intro>(obj.length() * 2)
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val o = obj.optJSONObject(key) ?: continue
            out[key] = Intro(
                name = str(o, "n", "name"),
                artist = str(o, "a", "artist"),
                text = str(o, "t", "text"),
                short = str(o, "s", "short"),
                url = str(o, "u", "url"),
                appleName = str(o, "an", "appleName"),
                appleArtist = str(o, "aa", "appleArtist"),
                appleId = str(o, "aid", "appleId"),
                matchedBy = str(o, "mt", "matchedBy"),
                confidence = str(o, "cf", "confidence"),
            )
        }
        return out
    }

    private fun str(o: JSONObject, shortKey: String, longKey: String): String? {
        val v = if (o.has(shortKey)) o.optString(shortKey) else o.optString(longKey)
        return v.takeIf { it.isNotBlank() && it != "null" }
    }
}