package cn.fnnas.fnmusictv.ui.player

import cn.fnnas.fnmusictv.data.LyricLine

/**
 * 播放页里所有「播放位置 → 界面数值」的换算。
 *
 * 全部是纯函数：播放页的逐帧插值、进度条、歌词滚动、队列封面流的浏览位置都由这里算，
 * 这样这些容易出错的时间换算可以脱离 Compose / ExoPlayer 单独测试。
 */
object PlayerMath {

    /** `03:07` 形式（分钟补零到两位）；负值按 0 处理。 */
    fun formatTime(ms: Long): String {
        val totalSeconds = ms.coerceAtLeast(0L) / 1000
        return "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)
    }

    /** 剩余时间 `-02:41`（进度条右端的常见写法）。 */
    fun remainingTime(positionMs: Long, durationMs: Long): String =
        "-" + formatTime((durationMs - positionMs).coerceAtLeast(0L))

    fun progressFraction(positionMs: Long, durationMs: Long): Float {
        if (durationMs <= 0L) return 0f
        return (positionMs.toDouble() / durationMs.toDouble()).toFloat().coerceIn(0f, 1f)
    }

    /**
     * 把「最后一次拿到的播放位置快照」按真实经过时间线性外推。
     *
     * Media3 的进度回调大约 1s 一次，直接用会让歌词与进度游标一秒一跳；播放页在
     * `withFrameNanos` 里每帧调用本函数，得到连续位置。快照本身仍在刷新（本项目 250ms），
     * 每次快照都会重建锚点，所以这里的外推只负责补帧，不负责纠偏。
     */
    fun interpolatePosition(
        anchorPositionMs: Long,
        anchorObservedAtMs: Long,
        nowMs: Long,
        durationMs: Long,
        playing: Boolean,
    ): Long {
        val base = anchorPositionMs.coerceAtLeast(0L)
        val elapsed = if (playing) (nowMs - anchorObservedAtMs).coerceAtLeast(0L) else 0L
        val position = base + elapsed
        return if (durationMs > 0L) position.coerceIn(0L, durationMs) else position
    }

    /**
     * 当前歌词行：最后一行 `timeMs <= positionMs`。
     * 没有歌词返回 -1；位置早于第一行时返回 0（让第一行作为引导行保持高亮）。
     */
    fun activeLyricIndex(lines: List<LyricLine>, positionMs: Long): Int {
        if (lines.isEmpty()) return -1
        var low = 0
        var high = lines.lastIndex
        var result = 0
        while (low <= high) {
            val mid = (low + high) ushr 1
            if (lines[mid].timeMs <= positionMs) {
                result = mid
                low = mid + 1
            } else {
                high = mid - 1
            }
        }
        return result
    }

    /**
     * 当前行到下一行的进度（0..1），用于「歌词整列连续上滚」：
     * 每行在自己的时长内匀速上移一格，切行时恰好衔接，不会一顿一跳。
     */
    fun lyricLineProgress(lines: List<LyricLine>, index: Int, positionMs: Long): Float {
        if (index < 0 || index >= lines.lastIndex) return 0f
        val start = lines[index].timeMs
        val end = lines[index + 1].timeMs
        if (end <= start) return 0f
        return ((positionMs - start).toDouble() / (end - start).toDouble())
            .toFloat()
            .coerceIn(0f, 1f)
    }

    /** 封面流里左右移动一格，到两端停住（不回绕，和遥控器直觉一致）。 */
    fun coverFlowIndex(current: Int, delta: Int, count: Int): Int {
        if (count <= 0) return 0
        return (current + delta).coerceIn(0, count - 1)
    }

    /** 打开封面流时的初始浏览项 = 当前播放项；队列为空/索引越界时回到 0。 */
    fun coverFlowStartIndex(currentIndex: Int, count: Int): Int {
        if (count <= 0) return 0
        return currentIndex.coerceIn(0, count - 1)
    }

    /** 拖动进度条时把「条上的比例」换算成毫秒。 */
    fun fractionToPositionMs(fraction: Float, durationMs: Long): Long {
        if (durationMs <= 0L) return 0L
        return (durationMs.toDouble() * fraction.coerceIn(0f, 1f)).toLong().coerceIn(0L, durationMs)
    }

    /**
     * 播放页「简介」信息卡的中文时长（2026-12-31 用户确认口径）。
     *
     * 规则：
     *  - `4 分钟 48 秒钟`；不足 1 分钟只写秒：`48 秒钟`；
     *  - 整分钟省略秒：`4 分钟`（240_000ms）；≥1 小时：`1 小时 2 分钟 3 秒钟`；
     *  - 零的中间单位省略（`1 小时 3 秒钟`、`1 小时 2 分钟`），只写非零单位；
     *  - 按整秒**向下取整**（不足 1 秒的零头丢弃）：245_000ms → `4 分钟 5 秒钟`；
     *  - 0、负数、以及取整后为 0 秒（1..999ms，等同于未知时长）都返回 null，信息卡据此隐藏时长行。
     *
     * 单位之间用单个半角空格分隔；秒数一律带「秒钟」而不是「秒」。
     */
    fun formatChineseDuration(ms: Long): String? {
        if (ms <= 0L) return null
        val totalSeconds = ms / 1000L
        if (totalSeconds <= 0L) return null
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        val parts = ArrayList<String>(3)
        if (hours > 0L) parts += "$hours 小时"
        if (minutes > 0L) parts += "$minutes 分钟"
        if (seconds > 0L) parts += "$seconds 秒钟"
        return parts.joinToString(" ").ifEmpty { null }
    }
}
