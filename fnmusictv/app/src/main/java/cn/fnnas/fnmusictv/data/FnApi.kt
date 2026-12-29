package cn.fnnas.fnmusictv.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

class FnException(val code: Int, message: String) : IOException(message)

/** 会话校验结果。 */
enum class SessionState { Valid, Unauthorized, Unreachable }

class FnApi {

    private suspend fun rawCall(
        path: String,
        method: String,
        params: Map<String, String?>,
        body: JSONObject?,
    ): JSONObject = withContext(Dispatchers.IO) {
        val trace = path == "/music/api/v1/lyric/list"
        val traceFavorite = path.contains("favorite-track")
        val traceGuid = params["trackGUID"].orEmpty()
        val startedAt = System.currentTimeMillis()
        val url = FnHttp.apiUrl(path, params)
        val builder = Request.Builder().url(url)
        var bodyText: String? = null
        if (method == "POST") {
            bodyText = (body ?: JSONObject()).toString()
            builder.post(FnHttp.jsonBody(bodyText))
        } else {
            builder.get()
        }
        val response = try {
            FnHttp.client.newCall(builder.build()).execute()
        } catch (e: Exception) {
            if (trace) {
                Diag.w(
                    "http lyric/list exception guid=$traceGuid url=$url " +
                        "${e.javaClass.simpleName}: ${e.message}"
                )
            }
            throw e
        }
        response.use { response ->
            val text = response.body?.string().orEmpty()
            if (trace) {
                Diag.i(
                    "http lyric/list guid=$traceGuid status=${response.code} " +
                        "bytes=${text.toByteArray(Charsets.UTF_8).size} chars=${text.length} " +
                        "ms=${System.currentTimeMillis() - startedAt} " +
                        "ctype=${response.header("Content-Type").orEmpty()}"
                )
            }
            if (traceFavorite) {
                Diag.i(
                    "http favorite $method $path status=${response.code} " +
                        "bytes=${text.toByteArray(Charsets.UTF_8).size} " +
                        "prefix=${text.take(240).replace("\n", "\\n")}"
                )
            }
            if (text.isBlank()) {
                if (trace) Diag.w("http lyric/list blank body guid=$traceGuid status=${response.code}")
                if (traceFavorite) Diag.w("http favorite blank body status=${response.code}")
                throw FnException(response.code, "服务器无响应")
            }
            val json = try {
                JSONObject(text)
            } catch (e: Exception) {
                if (trace) {
                    Diag.w(
                        "http lyric/list invalid json guid=$traceGuid status=${response.code} " +
                            "prefix=${text.take(120).replace("\n", "\\n")}",
                        e,
                    )
                }
                if (traceFavorite) Diag.w("http favorite invalid json status=${response.code}", e)
                throw FnException(response.code, "响应格式错误")
            }
            val code = json.optInt("code", -1)
            if (code != 0 && code != 200) {
                if (trace) {
                    Diag.w(
                        "http lyric/list business error guid=$traceGuid http=${response.code} " +
                            "code=$code msg=${json.optString("msg")}"
                    )
                }
                if (traceFavorite) {
                    Diag.w(
                        "http favorite business error http=${response.code} " +
                            "code=$code msg=${json.optString("msg")}"
                    )
                }
                throw FnException(code, json.optString("msg").ifBlank { "请求失败($code)" })
            }
            val data = json.optJSONObject("data")
            if (trace) {
                Diag.i(
                    "http lyric/list parsed guid=$traceGuid code=$code " +
                        "data=${if (data == null) "null" else "len=${data.length()}"} " +
                        "keys=${data?.keys()?.asSequence()?.joinToString(",").orEmpty()}"
                )
            }
            data ?: JSONObject()
        }
    }

    suspend fun login(
        baseUrl: String,
        username: String,
        password: String,
    ): JSONObject = withContext(Dispatchers.IO) {
        FnSession.baseUrl = normalizeBase(baseUrl)
        FnSession.deviceId = FnCrypto.md5(System.currentTimeMillis().toString() + Math.random())
        val body = JSONObject()
            .put("username", username)
            .put("password", FnCrypto.sha256(password))
            .put("deviceId", FnSession.deviceId)
        val data = rawCall("/music/api/v1/user/password-login", "POST", emptyMap(), body)
        val token = data.optString("userToken")
        if (token.isBlank()) throw FnException(0, "登录失败：未获取到令牌")
        FnSession.token = token
        FnSession.userName = data.optJSONObject("user")?.optString("name") ?: username
        data
    }

    suspend fun sysConfig(): JSONObject = runCatching {
        rawCall("/music/api/v1/sys/config", "GET", emptyMap(), null)
    }.getOrDefault(JSONObject())

    suspend fun me(): Boolean = runCatching {
        rawCall("/music/api/v1/user/me", "GET", emptyMap(), null)
    }.isSuccess

    /** 会话状态：区分「token 失效」与「连不上」，启动时据此决定是清 token 还是保留重试。 */
    suspend fun sessionState(): SessionState = try {
        rawCall("/music/api/v1/user/me", "GET", emptyMap(), null)
        SessionState.Valid
    } catch (e: FnException) {
        if (e.code == 120001 || e.code == 401 || e.code == 403) {
            SessionState.Unauthorized
        } else {
            SessionState.Unreachable
        }
    } catch (e: Exception) {
        SessionState.Unreachable
    }

    suspend fun logout() {
        runCatching { rawCall("/music/api/v1/user/logout", "POST", emptyMap(), JSONObject()) }
        FnSession.token = null
    }

    // ---------------- Album ----------------

    suspend fun albums(page: Int = 1, size: Int = 50, sort: String? = null): List<Album> {
        val params = mutableMapOf<String, String?>("page" to page.toString(), "size" to size.toString())
        if (sort != null) params["sort"] = sort
        val data = rawCall("/music/api/v1/album/list", "GET", params, null)
        return parseList(data.optJSONArray("list")).map(::parseAlbum)
    }

    suspend fun albumDetail(guid: String): Album? {
        val data = rawCall("/music/api/v1/album/detail", "GET", mapOf("guid" to guid), null)
        return if (data.length() == 0) null else parseAlbum(data)
    }

    // ---------------- Artist ----------------

    suspend fun artists(page: Int = 1, size: Int = 100, sort: String? = null): List<Artist> {
        val params = mutableMapOf<String, String?>("page" to page.toString(), "size" to size.toString())
        if (sort != null) params["sort"] = sort
        val data = rawCall("/music/api/v1/artist/list", "GET", params, null)
        return parseList(data.optJSONArray("list")).map(::parseArtist)
    }

    suspend fun artistDetail(guid: String): Artist? {
        val data = rawCall("/music/api/v1/artist/detail", "GET", mapOf("guid" to guid), null)
        return if (data.length() == 0) null else parseArtist(data)
    }

    suspend fun albumsByArtist(guid: String): List<Album> {
        val data = rawCall(
            "/music/api/v1/album/artist-detail/list", "GET",
            mapOf("artistGUID" to guid, "page" to "1", "size" to "100"), null
        )
        return parseList(data.optJSONArray("list")).map(::parseAlbum)
    }

    suspend fun tracksByArtist(guid: String): List<Track> {
        val data = rawCall(
            "/music/api/v1/track/artist-detail/list", "GET",
            mapOf("artistGUID" to guid, "page" to "1", "size" to "100"), null
        )
        return parseList(data.optJSONArray("list")).map(::parseTrack)
    }

    // ---------------- Track ----------------

    suspend fun tracks(page: Int = 1, size: Int = 100, sort: String? = null): List<Track> {
        val params = mutableMapOf<String, String?>("page" to page.toString(), "size" to size.toString())
        if (sort != null) params["sort"] = sort
        val data = rawCall("/music/api/v1/track/list", "GET", params, null)
        return parseList(data.optJSONArray("list")).map(::parseTrack)
    }

    suspend fun tracksByAlbum(guid: String): List<Track> {
        val out = mutableListOf<Track>()
        var page = 1
        while (true) {
            val data = rawCall(
                "/music/api/v1/track/album-detail/list", "GET",
                mapOf("albumGUID" to guid, "page" to page.toString(), "size" to "100"), null
            )
            val list = parseList(data.optJSONArray("list")).map(::parseTrack)
            out += list
            val total = data.optInt("total", out.size)
            if (list.isEmpty() || out.size >= total || page >= 20) break
            page++
        }
        return out
    }

    // ---------------- Playlist ----------------

    suspend fun playlists(): List<Playlist> {
        val data = rawCall("/music/api/v1/playlist/list", "GET", mapOf("page" to "1", "size" to "200"), null)
        return parseList(data.optJSONArray("list")).map(::parsePlaylist)
    }

    suspend fun playlistDetail(guid: String): Playlist? {
        val data = rawCall("/music/api/v1/playlist/detail", "GET", mapOf("guid" to guid), null)
        return if (data.length() == 0) null else parsePlaylist(data)
    }

    suspend fun tracksByPlaylist(guid: String): List<Track> {
        val out = mutableListOf<Track>()
        var page = 1
        while (true) {
            val data = rawCall(
                "/music/api/v1/track/playlist-detail/list", "GET",
                mapOf("playlistGUID" to guid, "page" to page.toString(), "size" to "200"), null
            )
            val list = parseList(data.optJSONArray("list")).map(::parseTrack)
            out += list
            val total = data.optInt("total", out.size)
            if (list.isEmpty() || out.size >= total || page >= 20) break
            page++
        }
        return out
    }

    suspend fun playlistCreate(name: String): Playlist? {
        val data = rawCall("/music/api/v1/playlist/create", "POST", emptyMap(), JSONObject().put("name", name))
        return if (data.length() == 0) null else parsePlaylist(data)
    }

    suspend fun playlistRename(guid: String, name: String) {
        rawCall("/music/api/v1/playlist/edit", "POST", emptyMap(), JSONObject().put("guid", guid).put("name", name))
    }

    suspend fun playlistDelete(guid: String) {
        rawCall("/music/api/v1/playlist/delete", "POST", emptyMap(), JSONObject().put("guid", guid))
    }

    suspend fun playlistAddTracks(guid: String, trackGuids: List<String>) {
        if (trackGuids.isEmpty()) return
        val arr = JSONArray().apply { trackGuids.forEach { put(it) } }
        rawCall("/music/api/v1/playlist/add-track", "POST", emptyMap(), JSONObject().put("guid", guid).put("trackGUIDs", arr))
    }

    suspend fun playlistRemoveTracks(guid: String, trackGuids: List<String>) {
        if (trackGuids.isEmpty()) return
        val arr = JSONArray().apply { trackGuids.forEach { put(it) } }
        rawCall("/music/api/v1/playlist/remove-track", "POST", emptyMap(), JSONObject().put("guid", guid).put("trackGUIDs", arr))
    }

    // ---------------- Favorites ----------------

    suspend fun favorites(): List<Track> {
        val data = rawCall("/music/api/v1/favorite-track/list", "GET", mapOf("page" to "1", "size" to "300"), null)
        return parseList(data.optJSONArray("list")).map(::parseTrack)
    }

    suspend fun favorite(guid: String, on: Boolean) {
        val path = if (on) "/music/api/v1/favorite-track/create" else "/music/api/v1/favorite-track/delete"
        rawCall(path, "POST", emptyMap(), JSONObject().put("trackGUID", guid))
    }

    // ---------------- History ----------------

    suspend fun playHistory(size: Int = 100): List<Track> {
        val data = rawCall("/music/api/v1/play-history/list", "GET", mapOf("page" to "1", "size" to size.toString()), null)
        return parseList(data.optJSONArray("list")).map(::parseTrack)
    }

    suspend fun reportPlay(trackGuid: String) {
        val event = JSONObject()
            .put("eventType", "track_play")
            .put("occurredAt", System.currentTimeMillis())
            .put("payload", JSONObject().put("trackGUID", trackGuid))
        runCatching {
            rawCall("/music/api/v1/event/report", "POST", emptyMap(), JSONObject().put("events", JSONArray().put(event)))
        }
    }

    // ---------------- Search ----------------

    suspend fun searchTracks(q: String, size: Int = 30): List<Track> =
        parseList(
            rawCall("/music/api/v1/search/track", "GET", mapOf("q" to q, "page" to "1", "size" to size.toString()), null)
                .optJSONArray("list")
        ).map(::parseTrack)

    suspend fun searchAlbums(q: String, size: Int = 30): List<Album> =
        parseList(
            rawCall("/music/api/v1/search/album", "GET", mapOf("q" to q, "page" to "1", "size" to size.toString()), null)
                .optJSONArray("list")
        ).map(::parseAlbum)

    suspend fun searchArtists(q: String, size: Int = 30): List<Artist> =
        parseList(
            rawCall("/music/api/v1/search/artist", "GET", mapOf("q" to q, "page" to "1", "size" to size.toString()), null)
                .optJSONArray("list")
        ).map(::parseArtist)

    suspend fun searchPlaylists(q: String, size: Int = 30): List<Playlist> =
        parseList(
            rawCall("/music/api/v1/search/playlist", "GET", mapOf("q" to q, "page" to "1", "size" to size.toString()), null)
                .optJSONArray("list")
        ).map(::parsePlaylist)

    // ---------------- Lyrics ----------------

    suspend fun lyrics(trackGuid: String): Lyrics? {
        Diag.i(
            "lyrics() start guid=$trackGuid base=${FnSession.baseUrl} " +
                "tokenLen=${FnSession.token?.length ?: 0} " +
                "accessCode=${!FnSession.accessCode.isNullOrBlank()}"
        )
        val data = try {
            rawCall("/music/api/v1/lyric/list", "GET", mapOf("trackGUID" to trackGuid), null)
        } catch (e: Exception) {
            Diag.w("lyrics() rawCall failed guid=$trackGuid ${e.javaClass.simpleName}: ${e.message}")
            throw e
        }
        val list = data.optJSONArray("list")
        val preferredRaw = data.optString("preferred")
        Diag.i(
            "lyrics() data guid=$trackGuid listSize=${list?.length() ?: -1} " +
                "preferredRaw=${preferredRaw.take(64)}"
        )
        if (list == null || list.length() == 0) {
            Diag.i("lyrics() no candidates guid=$trackGuid")
            return null
        }
        val candidates = ArrayList<LyricCandidate>(list.length())
        for (i in 0 until list.length()) {
            val obj = list.optJSONObject(i) ?: continue
            val candidate = LyricCandidate(
                guid = obj.optString("guid"),
                source = obj.optInt("source", 0),
                content = obj.optString("content"),
                isLrc = obj.optBoolean("isLRC", false),
                updatedAt = obj.optLong("updatedAt", 0L),
            )
            candidates.add(candidate)
            Diag.i(
                "lyrics() candidate[$i] guid=${candidate.guid} source=${candidate.source} " +
                    "isLrc=${candidate.isLrc} updatedAt=${candidate.updatedAt} " +
                    "chars=${candidate.content.length} " +
                    "ttml=${TtmlLyricsParser.looksLikeTtml(candidate.content)} " +
                    "pTags=${Regex("<p[\\s>]").findAll(candidate.content).count()} " +
                    "prefix=${candidate.content.take(60).replace("\n", "\\n")}"
            )
        }
        val preferred = preferredRaw
            .takeUnless { it.isBlank() || it == "null" }
            .orEmpty()
        val chosen = pickLyricCandidate(candidates, preferred)
        if (chosen == null) {
            Diag.w(
                "lyrics() no non-empty candidate guid=$trackGuid candidates=${candidates.size} " +
                    "preferred=${preferred.take(64)}"
            )
            return null
        }
        Diag.i(
            "lyrics() chosen guid=${chosen.guid} source=${chosen.source} isLrc=${chosen.isLrc} " +
                "chars=${chosen.content.length} preferredHit=${chosen.guid == preferred} " +
                "ttml=${TtmlLyricsParser.looksLikeTtml(chosen.content)}"
        )
        // 2026-12-21：服务端歌词优先（用户选 A）。标签里可能是 LRC（含同时间戳原词+译文）、
        // 也可能是 YRC / KRC；统一按内容自动识别，不能只看 isLRC。
        val parsed = runCatching { OnlineLyrics.parseAnyLyrics(chosen.content) }
        parsed.exceptionOrNull()?.let { e ->
            Diag.w(
                "lyrics() parse threw guid=$trackGuid chosen=${chosen.guid} " +
                    "${e.javaClass.simpleName}: ${e.message}",
                e,
            )
            throw e
        }
        val lines = parsed.getOrDefault(emptyList())
        Diag.i(
            "lyrics() parsed guid=$trackGuid lines=${lines.size} " +
                "wordedLines=${lines.count { it.words.isNotEmpty() }} " +
                "words=${lines.sumOf { it.words.size }} " +
                "translatedLines=${lines.count { !it.translation.isNullOrBlank() }} " +
                "firstTime=${lines.firstOrNull()?.timeMs ?: -1} " +
                "firstWords=${lines.firstOrNull()?.words?.size ?: 0}"
        )
        if (lines.isEmpty()) {
            Diag.w(
                "lyrics() parsed empty guid=$trackGuid chosen=${chosen.guid} " +
                    "chars=${chosen.content.length} ttml=${TtmlLyricsParser.looksLikeTtml(chosen.content)} " +
                    "prefix=${chosen.content.take(120).replace("\n", "\\n")}"
            )
            return null
        }
        Diag.i("lyrics() success guid=$trackGuid lines=${lines.size} rawChars=${chosen.content.length}")
        return Lyrics(lines, chosen.content, true)
    }

    // ---------------- parsing ----------------

    private fun parseList(arr: JSONArray?): List<JSONObject> {
        if (arr == null) return emptyList()
        val out = ArrayList<JSONObject>(arr.length())
        for (i in 0 until arr.length()) arr.optJSONObject(i)?.let(out::add)
        return out
    }

    companion object {
        /** 会话恢复 / 预览用：把任意写法的地址补成 base URL（默认 http + 5666，手填端口优先）。 */
        fun normalizeBase(raw: String): String {
            if (raw.isBlank()) return "http://192.168.1.100:5666"
            return ServerAddress.toBaseUrl(raw, false)
        }

        fun parseArtist(json: JSONObject): Artist = Artist(
            guid = json.optString("guid"),
            name = json.optString("name"),
            coverId = json.optString("coverId").takeIf { it.isNotBlank() },
            trackCount = json.optInt("trackCount"),
            albumCount = json.optInt("albumCount"),
        )

        fun parseAlbum(json: JSONObject): Album = Album(
            guid = json.optString("guid"),
            // 2026-12-29：华语专辑显示名映射（David Tao → 陶喆同名专辑）；仅显示，不改 NAS 标签。
            name = displayAlbumName(json.optString("name")),
            coverId = json.optString("coverId").takeIf { it.isNotBlank() },
            releaseDate = json.optString("releaseDate").takeIf { it.isNotBlank() },
            artists = parseArtists(json.optJSONArray("artists")),
            trackCount = json.optInt("trackCount"),
            createdAt = json.optLong("createdAt"),
        )

        fun parseArtists(arr: JSONArray?): List<Artist> {
            if (arr == null) return emptyList()
            val out = ArrayList<Artist>(arr.length())
            for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { out.add(parseArtist(it)) }
            return out
        }

        fun parseTrack(json: JSONObject): Track {
            val spec = json.optJSONObject("audioSpec")
            val albumObj = json.optJSONObject("album")
            return Track(
                guid = json.optString("guid"),
                title = json.optString("title"),
                coverId = json.optString("coverId").takeIf { it.isNotBlank() }
                    ?: albumObj?.optString("coverId")?.takeIf { it.isNotBlank() },
                album = albumObj?.let { parseAlbum(it) },
                artists = parseArtists(json.optJSONArray("artists")),
                durationMs = json.optLong("duration"),
                trackNo = json.optInt("trackNo"),
                discNo = json.optInt("discNo"),
                isFavorite = json.optBoolean("isFavorite"),
                codec = spec?.optString("codec")?.takeIf { it.isNotBlank() },
                bitrate = spec?.optInt("bitrate") ?: 0,
                sampleRate = spec?.optInt("sampleRate") ?: 0,
                bitDepth = spec?.optInt("bitDepth") ?: 0,
                channels = spec?.optInt("channel") ?: 0,
                sizeBytes = spec?.optLong("size") ?: 0,
            )
        }

        fun parsePlaylist(json: JSONObject): Playlist = Playlist(
            guid = json.optString("guid"),
            name = json.optString("name"),
            coverId = json.optString("coverId").takeIf { it.isNotBlank() },
            trackCount = json.optInt("trackCount"),
            createdAt = json.optLong("createdAt"),
        )

        /**
         * 服务端歌词候选选择（2026-12-21）：
         * 1) 优先 `data.preferred` 指向且内容非空的候选；
         * 2) 否则按 `source` 优先级：2 外挂 .lrc > 1 内嵌标签 / 云端 > 3/4 预留 > 其他；
         * 同优先级取 updatedAt 更新的。
         */
        internal fun pickLyricCandidate(
            candidates: List<LyricCandidate>,
            preferred: String,
        ): LyricCandidate? {
            if (candidates.isEmpty()) return null
            if (preferred.isNotBlank()) {
                candidates.firstOrNull { it.guid == preferred && it.content.isNotBlank() }?.let { return it }
            }
            return candidates
                .filter { it.content.isNotBlank() }
                .minWithOrNull(
                    compareBy<LyricCandidate> { lyricSourcePriority(it.source) }
                        .thenByDescending { it.updatedAt }
                )
        }

        private fun lyricSourcePriority(source: Int): Int = when (source) {
            2 -> 0
            1 -> 1
            3, 4 -> 2
            else -> 3
        }

        private val timeTag = Regex("""\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?]""")
        private val lineTag = Regex("""^\[[a-zA-Z]+:.*]$""")

        fun parseLrc(content: String): Lyrics? {
            val lines = ArrayList<LyricLine>()
            var offset = 0L
            for (rawLine in content.split('\n')) {
                val line = rawLine.trim()
                if (line.isEmpty()) continue
                if (line.startsWith("[offset:")) {
                    offset = line.removePrefix("[offset:").removeSuffix("]").trim().toLongOrNull() ?: 0L
                    continue
                }
                if (lineTag.matches(line)) continue
                val matches = timeTag.findAll(line).toList()
                if (matches.isEmpty()) continue
                val text = line.replace(timeTag, "").trim()
                if (text.isEmpty()) continue
                for (m in matches) {
                    val min = m.groupValues[1].toLong()
                    val sec = m.groupValues[2].toLong()
                    val fracRaw = m.groupValues[3]
                    val ms = when (fracRaw.length) {
                        0 -> 0L
                        1 -> fracRaw.toLong() * 100
                        2 -> fracRaw.toLong() * 10
                        else -> fracRaw.take(3).toLong()
                    }
                    lines.add(LyricLine(min * 60000 + sec * 1000 + ms - offset, text))
                }
            }
            if (lines.isEmpty()) return null
            lines.sortBy { it.timeMs }
            // 服务端对「带翻译的外语歌」会把译文作为**同时间戳的第二行**返回，例如：
            //   [00:08.13]나리는 꽃가루에 눈이 따끔해 (아야)
            //   [00:08.13]纷飞的花粉迷眼（啊呀）
            // 不合并的话译文会被当成独立正文行：播放到该时刻「当前行」立刻变成译文，
            // 看起来就像「只滚动译文歌词」。这里合并成「原文 + 译文」。
            val merged = ArrayList<LyricLine>(lines.size)
            for (line in lines) {
                val last = merged.lastOrNull()
                if (last != null && last.timeMs == line.timeMs) {
                    val previous = last.translation
                    merged[merged.lastIndex] = last.copy(
                        translation = if (previous.isNullOrBlank()) line.text else "$previous ${line.text}"
                    )
                } else {
                    merged.add(line)
                }
            }
            return Lyrics(merged, content, true)
        }
    }
}
