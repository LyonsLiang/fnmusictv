package cn.fnnas.fnmusictv.data

import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.net.URLEncoder
import java.util.Base64
import java.util.concurrent.TimeUnit
import java.util.zip.InflaterInputStream
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

/**
 * 在线逐字歌词（网易云 YRC）。
 *
 * 服务端只返回行级 LRC；逐字时间轴需要从在线源取。这里用网易云的公开接口：
 * 1) `music.163.com/api/search/get/web` 搜歌（标题 + 歌手，按标题/歌手/时长打分）；
 * 2) `music.163.com/api/song/lyric?id=…&yv=1` 取 `yrc.lyric`；
 * 3) YRC 行格式：`[行开始,行时长](词开始,词时长,0)词…`，时间单位 ms。
 *
 * 这是按接口格式自行实现的版本（参考项目的 core/lyrics 只用于确认接口与格式）。
 * 任何一步失败都返回 null，播放页退回服务端行级 LRC。
 */
object OnlineLyrics {
    private data class Candidate(
        val id: Long,
        val title: String,
        val artists: List<String>,
        val durationMs: Long,
        val album: String?,
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .writeTimeout(6, TimeUnit.SECONDS)
        .build()

    private val cache = object : LruCache<String, List<LyricLine>>(24) {}

    /** 返回带逐字时间轴的歌词；找不到 / 网络失败 / 无逐字数据时返回 null。 */
    suspend fun fetch(track: Track): List<LyricLine>? {
        cache.get(track.guid)?.let { cached ->
            Diag.i(
                "online fetch cache-hit guid=${track.guid} lines=${cached.size} " +
                    "worded=${hasWordTiming(cached)} " +
                    "translated=${cached.any { !it.translation.isNullOrBlank() }}"
            )
            return cached
        }
        Diag.i(
            "online fetch start guid=${track.guid} title=${track.title} " +
                "artist=${track.artistLine} durationMs=${track.durationMs}"
        )
        val result = withContext(Dispatchers.IO) {
            runCatching { withTimeout(12_000) { fetchInner(track) } }
                .onFailure {
                    println("[Lyrics] fetch failed ${track.title}: ${it.message}")
                    Diag.w(
                        "online fetch failed guid=${track.guid} ${it.javaClass.simpleName}: ${it.message}",
                        it,
                    )
                }
                .getOrNull()
        }
        println(
            "[Lyrics] ${track.title} - ${track.artistLine}: lines=${result?.size ?: 0} " +
                "worded=${result?.any { it.words.isNotEmpty() } == true} " +
                "translated=${result?.any { it.translation != null } == true}"
        )
        Diag.i(
            "online fetch result guid=${track.guid} lines=${result?.size ?: 0} " +
                "worded=${result?.any { it.words.isNotEmpty() } == true} " +
                "translated=${result?.any { !it.translation.isNullOrBlank() } == true}"
        )
        if (!result.isNullOrEmpty()) cache.put(track.guid, result)
        return result
    }

    /** 是否含逐字时间轴（服务端 YRC/KRC/TTML 或在线 YRC/KRC）。 */
    internal fun hasWordTiming(lines: List<LyricLine>): Boolean =
        lines.any { line -> line.words.isNotEmpty() }

    /**
     * 服务端 / 在线歌词混合优先级（2026-12-21 晚，方案 C）：
     * 1) 服务端候选本身带逐字时间轴（YRC/KRC）→ 用服务端；
     * 2) 服务端只有行级 LRC、在线源拿到逐字（网易云 YRC / 酷狗 KRC）→ 用在线；
     *    但服务端原文是韩文 / 日文、在线歌词却完全没有对应文字（韩文 / 假名）时，通常是
     *    对齐到了中文「空耳 / 音译」版本，此时仍保留服务端歌词，避免把空耳盖在正确歌词上；
     * 3) 两边都只有行级 LRC → 服务端优先；服务端没有歌词才用在线 LRC。
     *
     * 这样 MusicTag 写入的逐字标签仍能生效，同时不会因为「服务端只有普通 LRC」
     * 就整体丢掉逐字填充和逐词辉光。
     */
    internal fun chooseLyrics(
        serverLines: List<LyricLine>,
        onlineLines: List<LyricLine>?,
    ): List<LyricLine> {
        if (serverLines.isNotEmpty() && hasWordTiming(serverLines)) return serverLines
        if (!onlineLines.isNullOrEmpty() &&
            hasWordTiming(onlineLines) &&
            !isScriptMismatched(serverLines, onlineLines)
        ) {
            return onlineLines
        }
        if (serverLines.isNotEmpty()) return serverLines
        return onlineLines.orEmpty()
    }

    /**
     * 服务端原文有韩文 / 日文假名、在线歌词却完全没有对应文字时，视为空耳/音译版本误匹配。
     *
     * 日文不能只检查汉字：汉字与中文重叠，中文空耳歌词也会包含汉字；假名（平假名 /
     * 片假名 / 半角片假名）才是可靠的日文标记。
     */
    private fun isScriptMismatched(
        serverLines: List<LyricLine>,
        onlineLines: List<LyricLine>,
    ): Boolean {
        if (serverLines.isEmpty() || onlineLines.isEmpty()) return false
        if (hasHangul(serverLines) && !hasHangul(onlineLines)) return true
        if (hasKana(serverLines) && !hasKana(onlineLines)) return true
        return false
    }

    private fun hasHangul(lines: List<LyricLine>): Boolean =
        lines.any { line ->
            val text = buildString {
                append(line.text)
                for (word in line.words) append(word.text)
            }
            text.any { ch ->
                ch in '\uAC00'..'\uD7A3' ||
                    ch in '\u1100'..'\u11FF' ||
                    ch in '\u3130'..'\u318F'
            }
        }

    private fun hasKana(lines: List<LyricLine>): Boolean =
        lines.any { line ->
            val text = buildString {
                append(line.text)
                for (word in line.words) append(word.text)
            }
            text.any { ch ->
                ch in '\u3040'..'\u30FF' ||
                    ch in '\u31F0'..'\u31FF' ||
                    ch in '\uFF66'..'\uFF9D'
            }
        }

    private fun fetchInner(track: Track): List<LyricLine>? {
        val artistQuery = track.artists.joinToString(" ") { it.name }
        val keyword = listOf(track.title, artistQuery).filter { it.isNotBlank() }.joinToString(" ")
        val cleanTitle = cleanTitle(track.title)
        // 搜索词从精确到宽松：带 (feat. …) 的曲名在网易云/酷狗搜不到原曲（会搜到卡拉 OK 版），
        // 去掉 feat 括号再带歌手名就能命中；按顺序尝试，第一个有结果的就用。
        val searchKeys = buildList {
            add(keyword)
            if (cleanTitle != track.title) {
                add(listOf(cleanTitle, artistQuery).filter { it.isNotBlank() }.joinToString(" "))
            }
            add(track.title)
            if (cleanTitle != track.title) add(cleanTitle)
        }.filter { it.isNotBlank() }.distinct()

        // 1) 网易云：优先 YRC（逐字 + 逐词时间 + tlyric 译文）。
        val netease = runCatching {
            fetchNetease(track, searchKeys)
        }.onFailure { println("[Lyrics] netease failed ${track.title}: ${it.message}") }.getOrNull()

        if (netease != null && netease.yrc.isNotBlank()) {
            val lines = parseYrc(netease.yrc)
            if (lines.any { it.words.isNotEmpty() }) {
                // YRC 逐字歌词有对应的逐行译文 `ytlrc`（与 YRC 行时间对齐）；
                // `tlyric` 是按行级 LRC 的旧时间轴对齐的，拿它去配 YRC 会整体错位
                // （实测 Good Time：「（欢呼）」被配到「作曲」行、下一行译文也跟着串位）。
                // 只有 ytlrc 缺失时才退回 tlyric。
                val translation = netease.wordTranslation.ifBlank { netease.translation }
                return mergeTranslation(lines, parseTranslationLrc(translation))
            }
        }

        // 2) 网易云没有 YRC（新专辑常见）→ 酷狗 KRC（同样带逐字时间轴）。
        //    译文仍用网易云 tlyric，按行开始时间对齐；KRC 的断句（按逗号）常比网易云 tlyric 细，
        //    先用网易云行级 LRC 把相邻 KRC 行合并成同一句，译文才能每句都配上、不被拆成半句。
        val neteaseTranslation = netease?.translation?.let(::parseTranslationLrc).orEmpty()
        val kugou = runCatching { fetchKugouKrc(track, searchKeys) }
            .onFailure { println("[Lyrics] kugou failed ${track.title}: ${it.message}") }
            .getOrNull()
        if (!kugou.isNullOrEmpty()) {
            val lrcLines = netease?.lrc?.takeIf { it.isNotBlank() }?.let(::parseLrc).orEmpty()
            val grouped = groupKrcByLrc(kugou, lrcLines)
            return mergeTranslation(grouped, neteaseTranslation)
        }

        // 3) 仍没有逐字源 → 网易云行级 LRC + tlyric 译文（比服务端 LRC 多译文；行级高亮由播放页统一处理）。
        if (netease != null && netease.lrc.isNotBlank()) {
            val lines = parseLrc(netease.lrc)
            if (lines.isNotEmpty()) {
                return mergeTranslation(lines, neteaseTranslation)
            }
        }
        return null
    }

    private fun fetchNetease(track: Track, searchKeys: List<String>): LyricsPayload? {
        for (key in searchKeys) {
            val best = pick(track, search(key)) ?: continue
            fetchLyrics(best)?.let { return it }
        }
        return null
    }

    /**
     * 把酷狗 KRC 的细断句按网易云行级 LRC 合并成同一句（句首时间取 KRC 首行，词时间保持绝对）。
     * 跨 KRC 行的两段之间补一个空格词，避免英文单词粘连。
     */
    private fun groupKrcByLrc(krc: List<LyricLine>, lrc: List<LyricLine>): List<LyricLine> {
        if (krc.isEmpty() || lrc.isEmpty()) return krc
        val groups = Array(lrc.size) { ArrayList<LyricLine>() }
        var index = 0
        for (line in krc) {
            while (index + 1 < lrc.size && lrc[index + 1].timeMs <= line.timeMs) index++
            groups[index].add(line)
        }
        val out = ArrayList<LyricLine>(groups.size)
        for (i in groups.indices) {
            val group = groups[i]
            if (group.isEmpty()) continue
            val start = group.first().timeMs
            val words = ArrayList<LyricWord>()
            for ((j, line) in group.withIndex()) {
                if (j > 0) words.add(LyricWord(line.timeMs, line.timeMs, " "))
                words.addAll(line.words)
            }
            val nextStart = (i + 1 until groups.size)
                .firstOrNull { groups[it].isNotEmpty() }
                ?.let { groups[it].first().timeMs }
                ?: (words.lastOrNull()?.endMs ?: (start + 4_000L))
            out.add(
                LyricLine(
                    timeMs = start,
                    text = words.joinToString("") { it.text },
                    words = words,
                    durationMs = (nextStart - start).coerceAtLeast(0L),
                )
            )
        }
        return out
    }

    /** 去掉 `(feat. …)` / `(ft. …)` / `(with …)` 这类合作署名，让搜索能命中原曲。 */
    private fun cleanTitle(raw: String): String = raw
        .replace(
            Regex("""\s*[\(（\[【]\s*(feat\.?|ft\.?|featuring|with)\b[^\)）\]】]*[\)）\]】]""", RegexOption.IGNORE_CASE),
            "",
        )
        .trim()

    // ---------------- 搜索与匹配 ----------------

    private fun search(keyword: String): List<Candidate> {
        if (keyword.isBlank()) return emptyList()
        val url = "https://music.163.com/api/search/get/web" +
            "?s=${URLEncoder.encode(keyword, "UTF-8")}&type=1&limit=10&offset=0"
        val request = Request.Builder()
            .url(url)
            .header("Referer", "https://music.163.com/")
            .header("User-Agent", UA)
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyList()
            val body = response.body?.string() ?: return emptyList()
            val songs = JSONObject(body).optJSONObject("result")?.optJSONArray("songs") ?: return emptyList()
            val out = ArrayList<Candidate>(songs.length())
            for (i in 0 until songs.length()) {
                val song = songs.optJSONObject(i) ?: continue
                val id = song.optLong("id")
                val title = song.optString("name").takeIf { it.isNotBlank() } ?: continue
                val artists = ArrayList<String>()
                song.optJSONArray("artists")?.let { list ->
                    for (j in 0 until list.length()) {
                        list.optJSONObject(j)?.optString("name")?.takeIf { it.isNotBlank() }?.let(artists::add)
                    }
                }
                val album = song.optJSONObject("album")?.optString("name")?.takeIf { it.isNotBlank() }
                out.add(Candidate(id, title, artists, song.optLong("duration"), album))
            }
            return out
        }
    }

    private fun pick(track: Track, candidates: List<Candidate>): Candidate? {
        val title = norm(track.title)
        val artists = track.artists.map { norm(it.name) }.toSet()
        return candidates
            .filter { it.id > 0 }
            .map { it to score(title, artists, track.durationMs, it) }
            .filter { it.second >= 5 }
            .maxByOrNull { it.second }
            ?.first
    }

    private fun score(title: String, artists: Set<String>, durationMs: Long, c: Candidate): Int {
        return scoreFor(title, artists, durationMs, c.title, c.artists, c.durationMs)
    }

    private fun scoreFor(
        title: String,
        artists: Set<String>,
        durationMs: Long,
        candidateTitle: String,
        candidateArtists: List<String>,
        candidateDurationMs: Long,
    ): Int {
        var score = 0
        val candidateTitleNorm = norm(candidateTitle)
        when {
            candidateTitleNorm == title -> score += 3
            candidateTitleNorm.contains(title) || title.contains(candidateTitleNorm) -> score += 2
        }
        if (candidateArtists.any { norm(it) in artists }) score += 2
        if (durationMs > 0 && candidateDurationMs > 0 && kotlin.math.abs(durationMs - candidateDurationMs) <= 5_000) score += 2
        return score
    }

    private fun norm(value: String): String = value.lowercase()
        .replace(Regex("""[\s\-_/\\.,，。!！?？'"“”‘’()（）\[\]【】]"""), "")
        .trim()

    // ---------------- YRC 下载与解析 ----------------

    private data class LyricsPayload(
        val yrc: String,
        val lrc: String,
        val translation: String,
        /** 与 YRC 逐字时间轴对齐的译文（`ytlrc`）；可能为空。 */
        val wordTranslation: String = "",
    )

    private fun fetchLyrics(candidate: Candidate): LyricsPayload? {
        val url = "https://music.163.com/api/song/lyric" +
            "?id=${candidate.id}&lv=1&kv=1&tv=1&yv=1&rv=1"
        val request = Request.Builder()
            .url(url)
            .header("Referer", "https://music.163.com/")
            .header("User-Agent", UA)
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body?.string() ?: return null
            val json = JSONObject(body)
            val yrc = json.optJSONObject("yrc")?.optString("lyric").orEmpty()
            val lrc = json.optJSONObject("lrc")?.optString("lyric").orEmpty()
            if (yrc.isBlank() && lrc.isBlank()) return null
            val translation = json.optJSONObject("tlyric")?.optString("lyric").orEmpty()
            val wordTranslation = json.optJSONObject("ytlrc")?.optString("lyric").orEmpty()
            return LyricsPayload(yrc, lrc, translation, wordTranslation)
        }
    }

    /** 译文是行级 LRC：`[mm:ss.xx]text`；按开始时间与 YRC 行一一就近对齐（±1.5s）。 */
    internal fun parseTranslationLrc(text: String): List<Pair<Long, String>> {
        if (text.isBlank()) return emptyList()
        val result = ArrayList<Pair<Long, String>>()
        for (raw in text.lineSequence()) {
            val match = LRC_LINE.find(raw.trim()) ?: continue
            val minutes = match.groupValues[1].toLongOrNull() ?: continue
            val seconds = match.groupValues[2].toLongOrNull() ?: continue
            val fraction = match.groupValues[3].padEnd(3, '0').take(3).toLongOrNull() ?: 0L
            val content = match.groupValues[4].trim()
            if (content.isNotEmpty()) result.add(minutes * 60_000 + seconds * 1_000 + fraction to content)
        }
        return result
    }

    private fun mergeTranslation(
        lines: List<LyricLine>,
        translation: List<Pair<Long, String>>,
    ): List<LyricLine> {
        if (translation.isEmpty()) return lines
        val available = translation.toMutableList()
        return lines.map { line ->
            val best = available
                .minByOrNull { kotlin.math.abs(it.first - line.timeMs) }
                ?.takeIf { kotlin.math.abs(it.first - line.timeMs) <= 1_500L }
            if (best != null) {
                available.remove(best)
                line.copy(translation = best.second)
            } else line
        }
    }

    /**
     * 服务端标签歌词统一入口（2026-12-21）：按内容自动识别 TTML / YRC / KRC / 标准 LRC。
     * - TTML：Apple Music 风格 XML（`<p>` 行 + `<span>` 词），见 [TtmlLyricsParser]；
     * - YRC：行首 `[行开始,行时长](词开始,词时长,0)…`（`isLRC=false`）；
     * - KRC：行首 `[行开始,行时长]<词相对开始,词时长,0>…`（`isLRC=false`）；
     * - LRC：`[mm:ss.xx]…`，同时间戳两行按「先原词、后译文」合并（复用 FnApi.parseLrc，含 offset）。
     * 服务端返回的 `isLRC` 只表示标准 LRC 格式，不能作为唯一格式判断依据。
     */
    internal fun parseAnyLyrics(content: String): List<LyricLine> {
        val text = content.trim()
        if (text.isEmpty()) return emptyList()
        if (TtmlLyricsParser.looksLikeTtml(text)) {
            return TtmlLyricsParser.parse(text)
        }
        val trimmedLines = text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        if (trimmedLines.any { KRC_LINE.matches(it) && KRC_WORD.containsMatchIn(it) }) {
            return parseKrc(text)
        }
        if (trimmedLines.any { YRC_LINE.matches(it) && YRC_WORD.containsMatchIn(it) }) {
            return parseYrc(text)
        }
        return FnApi.parseLrc(content)?.lines.orEmpty()
    }

    internal fun parseYrc(text: String): List<LyricLine> {
        val lines = ArrayList<LyricLine>()
        for (raw in text.lineSequence()) {
            val match = YRC_LINE.find(raw.trim()) ?: continue
            val start = match.groupValues[1].toLongOrNull() ?: continue
            val duration = match.groupValues[2].toLongOrNull() ?: 0L
            val body = match.groupValues[3]
            // YRC 的词格式是「(词开始,词时长,0)词」——文字在**自己的**时间标记之后，直到下一个标记。
            val markers = YRC_WORD.findAll(body).toList()
            // 标准 YRC 词时间是绝对毫秒；但服务端标签里也出现过相对行首的词时间
            // （如 `[5000,12000](0,800,0)…`：行开始 5000，词开始 0）。首词早于行开始 → 按相对时间兼容。
            val firstWordStart = markers.firstOrNull()?.groupValues?.get(1)?.toLongOrNull()
            val relativeWords = firstWordStart != null && firstWordStart < start
            val words = ArrayList<LyricWord>(markers.size)
            for (index in markers.indices) {
                val marker = markers[index]
                val textStart = marker.range.last + 1
                val textEnd = if (index + 1 < markers.size) markers[index + 1].range.first else body.length
                if (textEnd <= textStart) continue
                val textPart = body.substring(textStart, textEnd)
                if (textPart.isEmpty()) continue
                val rawWordStart = marker.groupValues[1].toLongOrNull() ?: continue
                val wordDuration = marker.groupValues[2].toLongOrNull() ?: continue
                val wordStart = if (relativeWords) start + rawWordStart else rawWordStart
                words.add(LyricWord(wordStart, wordStart + wordDuration, textPart))
            }
            if (words.isEmpty()) continue
            lines.add(LyricLine(start, words.joinToString("") { it.text }, words, duration))
        }
        return lines.sortedBy { it.timeMs }
    }

    // ---------------- 酷狗 KRC（网易云没有 YRC 时的逐字兜底） ----------------

    private data class KugouSong(
        val title: String,
        val artists: List<String>,
        val durationMs: Long,
        val fileHash: String?,
    )

    internal data class KugouLyricCandidate(
        val id: String,
        val accessKey: String,
        val durationMs: Long,
        val score: Long,
    )

    /**
     * 酷狗歌词候选选择。
     *
     * 先前按「时长差最小」优先，候选里 score=10 的空耳版只差 9ms，
     * 而 score=60 的韩文原词差 42ms，结果总是选到空耳。
     * 这里先筛掉时长明显不对的版本，再按 score 优先、时长差其次。
     */
    internal fun chooseKugouLyricCandidate(
        candidates: List<KugouLyricCandidate>,
        durationMs: Long,
    ): KugouLyricCandidate? {
        if (candidates.isEmpty()) return null
        val nearby = candidates.filter { candidate ->
            durationMs <= 0 || candidate.durationMs <= 0 ||
                kotlin.math.abs(candidate.durationMs - durationMs) <= 5_000L
        }
        val pool = if (nearby.isNotEmpty()) nearby else candidates
        return pool.sortedWith(
            compareByDescending<KugouLyricCandidate> { it.score }
                .thenBy { candidate ->
                    if (durationMs > 0 && candidate.durationMs > 0) {
                        kotlin.math.abs(candidate.durationMs - durationMs)
                    } else {
                        Long.MAX_VALUE / 2
                    }
                }
        ).firstOrNull()
    }

    /**
     * 网易云对新专辑（如 Taylor Swift 的 TTPD / Showgirl）只返回 lrc + tlyric、没有 yrc。
     * 此时用酷狗 KRC 兜底拿逐字时间轴；译文仍用网易云 tlyric（按行开始时间对齐）。
     * 酷狗失败时外层会退回网易云行级 LRC。
     */
    private fun fetchKugouKrc(track: Track, searchKeys: List<String>): List<LyricLine>? {
        val title = norm(track.title)
        val artists = track.artists.map { norm(it.name) }.toSet()
        for (key in searchKeys) {
            val songs = searchKugou(key)
            val best = songs
                .map { it to scoreFor(title, artists, track.durationMs, it.title, it.artists, it.durationMs) }
                .filter { it.second >= 5 }
                .maxByOrNull { it.second }
                ?.first
                ?: continue
            val lyricCandidate = searchKugouLyrics(best, track.durationMs) ?: continue
            downloadKugouKrc(lyricCandidate)?.let { return it }
        }
        return null
    }

    private fun searchKugou(keyword: String): List<KugouSong> {
        if (keyword.isBlank()) return emptyList()
        val url = "https://songsearch.kugou.com/song_search_v2" +
            "?keyword=${URLEncoder.encode(keyword, "UTF-8")}" +
            "&page=1&pagesize=20&platform=WebFilter&userid=-1&clientver=2000"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", UA)
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyList()
            val body = response.body?.string() ?: return emptyList()
            val list = JSONObject(body).optJSONObject("data")?.optJSONArray("lists") ?: return emptyList()
            val out = ArrayList<KugouSong>(list.length())
            for (i in 0 until list.length()) {
                val song = list.optJSONObject(i) ?: continue
                val title = stripMarkup(song.optString("SongName"))
                if (title.isBlank()) continue
                val artists = song.optString("SingerName")
                    .split("、", "/", "&")
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                val durationSec = listOf("Duration", "SQDuration", "HQDuration")
                    .map { song.optLong(it, 0L) }
                    .firstOrNull { it > 0 } ?: 0L
                val fileHash = listOf("FileHash", "SQFileHash", "HQFileHash")
                    .map { song.optString(it) }
                    .firstOrNull { it.isNotBlank() }
                out.add(KugouSong(title, artists, durationSec * 1_000L, fileHash))
            }
            return out
        }
    }

    private fun searchKugouLyrics(song: KugouSong, fallbackDurationMs: Long): KugouLyricCandidate? {
        val artist = song.artists.firstOrNull()
        val keyword = (if (artist != null) "$artist - " else "") + song.title
        val duration = if (fallbackDurationMs > 0) fallbackDurationMs else song.durationMs
        val url = buildString {
            append("https://lyrics.kugou.com/search?ver=1&man=yes&client=pc&keyword=")
            append(URLEncoder.encode(keyword, "UTF-8"))
            if (duration > 0) append("&duration=").append(duration)
            if (!song.fileHash.isNullOrBlank()) append("&hash=").append(song.fileHash)
        }
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", UA)
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body?.string() ?: return null
            val candidates = JSONObject(body).optJSONArray("candidates") ?: return null
            val out = ArrayList<KugouLyricCandidate>(candidates.length())
            for (i in 0 until candidates.length()) {
                val candidate = candidates.optJSONObject(i) ?: continue
                val id = candidate.optString("id")
                val accessKey = candidate.optString("accesskey")
                if (id.isBlank() || accessKey.isBlank()) continue
                out.add(
                    KugouLyricCandidate(
                        id = id,
                        accessKey = accessKey,
                        durationMs = candidate.optLong("duration", 0L),
                        score = candidate.optLong("score", 0L),
                    )
                )
            }
            return chooseKugouLyricCandidate(out, duration)
        }
    }

    private fun downloadKugouKrc(candidate: KugouLyricCandidate): List<LyricLine>? {
        val url = "https://lyrics.kugou.com/download?ver=1&client=pc" +
            "&id=${URLEncoder.encode(candidate.id, "UTF-8")}" +
            "&accesskey=${URLEncoder.encode(candidate.accessKey, "UTF-8")}" +
            "&fmt=krc&charset=utf8"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", UA)
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body?.string() ?: return null
            val json = JSONObject(body)
            val content = json.optString("content")
            if (content.isBlank()) return null
            val decoded = if (json.optLong("contenttype", 0L) != 2L) {
                decryptKrc(content)
            } else {
                String(Base64.getDecoder().decode(content), Charsets.UTF_8)
            }
            val lines = parseKrc(decoded)
            return lines.takeIf { result -> result.any { it.words.isNotEmpty() } }
        }
    }

    private fun decryptKrc(value: String): String {
        val encoded = Base64.getDecoder().decode(value)
        if (encoded.size < KRC_HEADER.size || !encoded.copyOfRange(0, KRC_HEADER.size).contentEquals(KRC_HEADER)) {
            throw IllegalArgumentException("Invalid Kugou KRC header")
        }
        val encrypted = encoded.copyOfRange(KRC_HEADER.size, encoded.size)
        val decoded = ByteArray(encrypted.size) { index ->
            (encrypted[index].toInt() xor KRC_KEY[index % KRC_KEY.size].toInt()).toByte()
        }
        return InflaterInputStream(ByteArrayInputStream(decoded)).use { stream ->
            stream.readBytes().toString(Charsets.UTF_8)
        }
    }

    /** 酷狗 KRC：`[行开始,行时长]<词相对开始,词时长,0>词…`；词时间相对于行开始，转成绝对时间。 */
    internal fun parseKrc(text: String): List<LyricLine> {
        val lines = ArrayList<LyricLine>()
        for (raw in text.lineSequence()) {
            val match = KRC_LINE.find(raw.trim()) ?: continue
            val start = match.groupValues[1].toLongOrNull() ?: continue
            val duration = match.groupValues[2].toLongOrNull() ?: 0L
            val body = match.groupValues[3]
            val markers = KRC_WORD.findAll(body).toList()
            val words = ArrayList<LyricWord>(markers.size)
            for (index in markers.indices) {
                val marker = markers[index]
                val textStart = marker.range.last + 1
                val textEnd = if (index + 1 < markers.size) markers[index + 1].range.first else body.length
                if (textEnd <= textStart) continue
                val textPart = body.substring(textStart, textEnd)
                if (textPart.isEmpty()) continue
                val relativeStart = marker.groupValues[1].toLongOrNull() ?: continue
                val wordDuration = marker.groupValues[2].toLongOrNull() ?: continue
                val wordStart = start + relativeStart
                words.add(LyricWord(wordStart, wordStart + wordDuration, textPart))
            }
            if (words.isEmpty()) continue
            lines.add(LyricLine(start, words.joinToString("") { it.text }, words, duration))
        }
        return lines.sortedBy { it.timeMs }
    }

    /** 网易云行级 LRC（`[mm:ss.xx]text`）；没有 yrc / KRC 时的最后一道在线兜底。 */
    internal fun parseLrc(text: String): List<LyricLine> {
        val lines = ArrayList<LyricLine>()
        for (raw in text.lineSequence()) {
            val line = raw.trim()
            if (line.isEmpty()) continue
            val matches = LRC_TIME.findAll(line).toList()
            if (matches.isEmpty()) continue
            val content = line.replace(LRC_TIME, "").trim()
            if (content.isEmpty()) continue
            for (match in matches) {
                val minutes = match.groupValues[1].toLongOrNull() ?: continue
                val seconds = match.groupValues[2].toLongOrNull() ?: continue
                val fraction = match.groupValues[3].padEnd(3, '0').take(3).toLongOrNull() ?: 0L
                lines.add(LyricLine(minutes * 60_000 + seconds * 1_000 + fraction, content))
            }
        }
        return lines.sortedBy { it.timeMs }
    }

    private fun stripMarkup(value: String): String = value
        .replace(Regex("<[^>]+>"), "")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .trim()

    private const val UA = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36"
    private val YRC_LINE = Regex("""^\[(\d+),(\d+)\](.*)$""")
    private val LRC_LINE = Regex("""^\[(\d{1,2}):(\d{1,2})(?:[.:](\d{1,3}))?\](.*)$""")
    private val YRC_WORD = Regex("""\((\d+),(\d+),\d+\)""")
    private val LRC_TIME = Regex("""\[(\d{1,2}):(\d{1,2})(?:[.:](\d{1,3}))?\]""")
    private val KRC_LINE = Regex("""^\[(\d+),(\d+)\](.*)$""")
    private val KRC_WORD = Regex("""<(\d+),(\d+),\d+>""")
    private val KRC_HEADER = byteArrayOf('k'.code.toByte(), 'r'.code.toByte(), 'c'.code.toByte(), '1'.code.toByte())
    private val KRC_KEY = byteArrayOf(
        0x40, 0x47, 0x61, 0x77, 0x5e, 0x32, 0x74, 0x47,
        0x51, 0x36, 0x31, 0x2d, 0xce.toByte(), 0xd2.toByte(), 0x6e, 0x69,
    )
}
