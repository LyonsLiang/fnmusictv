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
}
