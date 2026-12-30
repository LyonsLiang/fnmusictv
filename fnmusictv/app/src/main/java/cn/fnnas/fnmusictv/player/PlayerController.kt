package cn.fnnas.fnmusictv.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import cn.fnnas.fnmusictv.data.FnHttp
import cn.fnnas.fnmusictv.data.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * 播放模式（三选一、互斥、始终点亮一个）：随机播放 / 列表循环 / 单曲循环。
 * 默认每次冷启动都是列表循环，不持久化；没有「顺序播放（播完停）」。
 */
enum class PlayMode { ListLoop, SingleLoop, Shuffle }

/**
 * 随机重排的纯函数：把 [queue] 中 [firstIndex] 的曲目固定到第 1 位，其余曲目随机打乱。
 *
 * 返回列表长度与 [queue] 相同，元素不丢不重；[firstIndex] 越界时钳制到有效范围；
 * 空队列返回空列表；单曲/双曲也满足「当前曲固定第 1 位」。
 */
internal fun shuffleWithFirst(
    queue: List<Track>,
    firstIndex: Int,
    random: Random = Random.Default,
): List<Track> {
    if (queue.isEmpty()) return emptyList()
    return shuffledIndices(queue.size, firstIndex, random).map { queue[it] }
}

/**
 * 随机重排的索引版本：[firstIndex] 固定第 1 位，其余下标随机打乱。
 * 控制器用它把队列顺序映射到 ExoPlayer 的 media item 顺序（有重复曲目时也不会错位）。
 */
private fun shuffledIndices(count: Int, firstIndex: Int, random: Random = Random.Default): List<Int> {
    if (count <= 0) return emptyList()
    val safeIndex = firstIndex.coerceIn(0, count - 1)
    return listOf(safeIndex) + (0 until count).filter { it != safeIndex }.shuffled(random)
}

/**
 * 把软件增益处理器挂进音频输出链：`DefaultRenderersFactory.buildAudioSink` 是 media3
 * 允许注入自定义 `AudioSink` 的扩展点，`setAudioProcessors` 是追加语义
 * （先做声道映射/位深统一，再执行处理器，最后才是 sonic 与静音跳过）。
 */
@OptIn(UnstableApi::class)
private class GainRenderersFactory(
    context: Context,
    private val gainProcessor: GainAudioProcessor,
) : DefaultRenderersFactory(context) {
    override fun buildAudioSink(
        context: Context,
        enableFloatOutput: Boolean,
        enableAudioTrackPlaybackParams: Boolean,
    ): AudioSink = DefaultAudioSink.Builder(context)
        .setEnableFloatOutput(enableFloatOutput)
        .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
        .setAudioProcessors(arrayOf(gainProcessor))
        .build()
}

class PlayerController(context: Context, private val scope: CoroutineScope) {

    private val dataSourceFactory = OkHttpDataSource.Factory(FnHttp.client)

    /** 软件内音频增益（0 = 关闭，1 级 = 1 dB）。 */
    private val gainProcessor = GainAudioProcessor()

    val player: ExoPlayer = ExoPlayer.Builder(context, GainRenderersFactory(context, gainProcessor))
        .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
        .build()

    fun setGainLevel(level: Int) {
        gainProcessor.setGainDb(level.toFloat())
    }

    var queue by mutableStateOf<List<Track>>(emptyList())
        private set
    /**
     * 队列来源名（首页「为你精选」「喜爱歌曲」、专辑名、歌单名等）。
     * null = 来源没有固定名字（资料库歌曲 / 搜索结果 / 歌手页）——队列封面流顶部改显示当前曲的专辑名。
     */
    var queueTitle by mutableStateOf<String?>(null)
        private set
    var index by mutableStateOf(-1)
        private set
    var isPlaying by mutableStateOf(false)
        private set
    var positionMs by mutableLongStateOf(0L)
        private set
    var durationMs by mutableLongStateOf(0L)
        private set

    private var playModeState by mutableStateOf(PlayMode.ListLoop)

    /**
     * 播放模式：随机 / 列表循环 / 单曲循环三选一、互斥；默认列表循环，不持久化。
     * 本类是 ExoPlayer `repeatMode` 的唯一入口：列表循环 → ALL、单曲循环 → ONE、随机 → OFF；
     * 随机由本类重排队列实现，`shuffleModeEnabled` 恒为 false。
     * 写入只能走 [setPlayMode]（负责队列重排/恢复与 repeatMode 同步）。
     */
    val playMode: PlayMode get() = playModeState

    var showFullPlayer by mutableStateOf(false)

    val current: Track? get() = queue.getOrNull(index)

    var onTrackStarted: ((Track) -> Unit)? = null
    var onError: ((String) -> Unit)? = null

    private var ticker: Job? = null

    /** 当前队列的原始顺序（列表循环/单曲循环下播放的队列）；从随机切回时按它恢复。 */
    private var originalQueue: List<Track> = emptyList()

    /**
     * 随机模式下的映射：当前队列第 i 位 = originalQueue[shuffleOrder[i]]。非随机模式为空。
     * 恢复原顺序时据此把播放项精确还原（同一首歌在队列里出现多次也不会错位）。
     */
    private var shuffleOrder: List<Int> = emptyList()

    init {
        // 默认模式是列表循环：ExoPlayer 从创建起就与 playMode 对齐（旧实现默认 RepeatMode.Off）。
        player.repeatMode = Player.REPEAT_MODE_ALL
        player.shuffleModeEnabled = false
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) startTicker()
                else ticker?.cancel()
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val newIndex = player.currentMediaItemIndex
                if (newIndex in queue.indices) {
                    index = newIndex
                    durationMs = queue[newIndex].durationMs
                    current?.let { onTrackStarted?.invoke(it) }
                }
                positionMs = 0
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    durationMs = player.duration.coerceAtLeast(0L)
                }
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                val reason = error.errorCodeName
                onError?.invoke(reason)
            }
        })
    }

    private fun startTicker() {
        ticker?.cancel()
        ticker = scope.launch {
            while (true) {
                positionMs = player.currentPosition
                delay(250)
            }
        }
    }

    /**
     * 以 [tracks]（原顺序）开播：起播曲 = `tracks[startIndex 钳制]`。
     *
     * - [mode] 非 null：先把 playMode 设为该模式并同步 ExoPlayer 的 repeatMode；
     * - 生效模式为随机：最终队列 = [起播曲] + 其余打乱，播放索引 = 0；
     * - 否则最终队列 = tracks、播放索引 = startIndex（钳制后）。
     *
     * `originalQueue` 始终记为 [tracks] 的原顺序，之后切回列表循环/单曲循环时按它恢复。
     * 空列表直接 return（不改任何状态）。
     */
    fun playQueue(
        tracks: List<Track>,
        startIndex: Int = 0,
        autoPlay: Boolean = true,
        title: String? = null,
        mode: PlayMode? = null,
    ) {
        if (tracks.isEmpty()) return
        val wasPlaying = isPlaying
        val effectiveMode = mode ?: playMode
        if (mode != null) {
            playModeState = mode
            applyRepeatMode(mode)
        }
        val start = startIndex.coerceIn(0, tracks.lastIndex)
        originalQueue = tracks
        val shuffledOrder = if (effectiveMode == PlayMode.Shuffle) shuffledIndices(tracks.size, start) else null
        val finalQueue = if (shuffledOrder != null) shuffledOrder.map { tracks[it] } else tracks
        val finalIndex = if (shuffledOrder != null) 0 else start
        shuffleOrder = shuffledOrder ?: emptyList()
        queue = finalQueue
        queueTitle = title
        index = finalIndex
        player.setMediaItems(finalQueue.map { mediaItemOf(it) }, finalIndex, 0L)
        player.prepare()
        if (autoPlay || wasPlaying) player.play()
        durationMs = finalQueue[finalIndex].durationMs
        current?.let { onTrackStarted?.invoke(it) }
    }

    fun playTrack(tracks: List<Track>, track: Track) {
        val i = tracks.indexOfFirst { it.guid == track.guid }
        playQueue(tracks, if (i >= 0) i else 0)
    }

    fun toggle() {
        if (player.isPlaying) player.pause() else {
            if (player.playbackState == Player.STATE_IDLE) player.prepare()
            player.play()
        }
    }

    fun play() = player.play()

    fun pause() = player.pause()

    fun next() {
        if (queue.isEmpty()) return
        // 重排后的队列与 ExoPlayer 播放项顺序一致：随机模式下 repeatMode=OFF，
        // 末首时 hasNextMediaItem() 为 false 且不满足列表循环，自然不回绕。
        if (player.hasNextMediaItem()) player.seekToNextMediaItem()
        else if (playMode == PlayMode.ListLoop) player.seekTo(0, 0)
    }

    fun previous() {
        if (queue.isEmpty()) return
        if (player.currentPosition > 3000) player.seekTo(0) else if (player.hasPreviousMediaItem()) player.seekToPreviousMediaItem()
    }

    /** 绝对跳转到 [ms]；越界按当前曲目的真实时长钳制。 */
    fun seekTo(ms: Long) {
        val duration = effectiveDuration()
        val target = ms.coerceIn(0L, duration.coerceAtLeast(0L))
        player.seekTo(target)
        positionMs = target
    }

    /** 以真实播放位置为基准快进/快退（不能用心跳里的位置，它会滞后最多 250ms）。 */
    fun seekBy(deltaMs: Long) {
        val base = if (player.playbackState == Player.STATE_IDLE) positionMs else player.currentPosition
        seekTo(base + deltaMs)
    }

    /**
     * 跳播队列里的第 [index] 首，保留整个队列（封面流选曲用）。
     * 不重建 MediaItem 列表，只是 seek 到目标项并继续播放。
     */
    fun playAt(index: Int) {
        if (index !in queue.indices) return
        if (index == this.index) {
            if (!player.isPlaying) player.play()
            return
        }
        player.seekTo(index, 0L)
        if (player.playbackState == Player.STATE_IDLE) player.prepare()
        player.play()
        this.index = index
        positionMs = 0L
        durationMs = queue[index].durationMs
    }

    private fun effectiveDuration(): Long {
        val fromPlayer = player.duration
        return if (fromPlayer > 0L) fromPlayer else durationMs
    }

    /**
     * 切换播放模式（随机 / 列表循环 / 单曲循环互斥）。
     *
     * - 同模式：直接 return，无任何副作用；
     * - 切到随机：保存当前队列为 [originalQueue]，队列重排成 [当前曲] + 其余打乱（当前曲固定第 1 位），
     *   用 `moveMediaItems` 重排现有播放项（不重建 media items，当前曲不重新缓冲、播放位置不变）；
     * - 从随机切回列表循环/单曲循环：恢复 [originalQueue] 原顺序（同样用 `moveMediaItems`，
     *   当前曲不中断、回到它在原顺序中的位置），然后只改 ExoPlayer 的 repeatMode；
     * - 列表循环 ↔ 单曲循环：只改 repeatMode，队列不动。
     */
    fun setPlayMode(mode: PlayMode) {
        if (mode == playMode) return
        if (mode == PlayMode.Shuffle) {
            enterShuffle()
        } else if (playMode == PlayMode.Shuffle) {
            leaveShuffle()
        }
        playModeState = mode
        applyRepeatMode(mode)
    }

    private fun applyRepeatMode(mode: PlayMode) {
        player.repeatMode = when (mode) {
            PlayMode.ListLoop -> Player.REPEAT_MODE_ALL
            PlayMode.SingleLoop -> Player.REPEAT_MODE_ONE
            PlayMode.Shuffle -> Player.REPEAT_MODE_OFF
        }
        player.shuffleModeEnabled = false
    }

    /** 进入随机模式：保存原顺序，把队列重排成 [当前曲] + 其余打乱，当前曲播放不中断。 */
    private fun enterShuffle() {
        val oldQueue = queue
        if (oldQueue.isEmpty()) {
            originalQueue = emptyList()
            shuffleOrder = emptyList()
            return
        }
        val currentIndex = currentPlayerIndex(oldQueue.size).coerceIn(0, oldQueue.lastIndex)
        val order = shuffledIndices(oldQueue.size, currentIndex)
        val reordered = order.map { oldQueue[it] }
        originalQueue = oldQueue
        shuffleOrder = order
        queue = reordered
        index = 0
        if (!movePlayerItems(order)) {
            // 仅当播放器播放项与队列不同步时才走到（正常流程不会）：退回重建，保证队列/索引一致。
            player.setMediaItems(reordered.map { mediaItemOf(it) }, 0, 0L)
        }
    }

    /**
     * 从随机模式切回列表循环/单曲循环：按原顺序还原队列与播放项，当前曲不中断。
     * 当前曲在随机队列里的位置（以播放器当前项为准）经 [shuffleOrder] 反查它在原顺序中的位置。
     */
    private fun leaveShuffle() {
        val currentQueue = queue
        val restored = originalQueue
        val order = shuffleOrder
        if (restored.isEmpty()) {
            shuffleOrder = emptyList()
            return
        }
        if (currentQueue.size != restored.size || order.size != currentQueue.size) {
            // 理论不可达（队列与随机映射始终同步）；兜底按当前曲 guid 找回原位置并重建播放项。
            val currentGuid = current?.guid
            val fallbackIndex = restored.indexOfFirst { it.guid == currentGuid }.coerceAtLeast(0)
            queue = restored
            index = fallbackIndex
            shuffleOrder = emptyList()
            player.setMediaItems(restored.map { mediaItemOf(it) }, fallbackIndex, 0L)
            return
        }
        val currentShuffledIndex = currentPlayerIndex(currentQueue.size).coerceIn(0, currentQueue.lastIndex)
        val restoredIndex = order[currentShuffledIndex]
        // 还原目标顺序（原顺序第 t 位）在当前（随机）播放列表里的位置：order 的逆映射。
        val targetCurrentIndices = List(order.size) { originalPos -> order.indexOf(originalPos) }
        queue = restored
        index = restoredIndex
        shuffleOrder = emptyList()
        if (!movePlayerItems(targetCurrentIndices)) {
            player.setMediaItems(restored.map { mediaItemOf(it) }, restoredIndex, 0L)
        }
    }

    /** 播放器当前曲目在队列里的下标；播放器尚未装载/与队列不同步时退回 [index]。 */
    private fun currentPlayerIndex(queueSize: Int): Int =
        if (player.mediaItemCount == queueSize) player.currentMediaItemIndex else index

    /**
     * 按 [targetCurrentIndices] 用 `moveMediaItems` 重排现有播放项：
     * `targetCurrentIndices[i]` 表示「调用前播放列表中的第几个 media item」应移动到新位置 i。
     *
     * 不重建 MediaItem，当前曲的 media item 身份不变，ExoPlayer 会保持当前曲与播放位置
     * （`moveMediaItems` 按 period 身份映射当前位置）。重复曲目按位置映射，不依赖 guid 匹配。
     *
     * @return false 表示播放项数量/映射与预期不符（调用方回退重建）。
     */
    private fun movePlayerItems(targetCurrentIndices: List<Int>): Boolean {
        val count = player.mediaItemCount
        if (count != targetCurrentIndices.size) return false
        if (targetCurrentIndices.any { it !in 0 until count } || targetCurrentIndices.toSet().size != count) {
            return false
        }
        // order[i] = 当前位于播放列表第 i 位的项在调用前的下标；初始为 0..count-1。
        val order = MutableList(count) { it }
        for (newPos in targetCurrentIndices.indices) {
            val wanted = targetCurrentIndices[newPos]
            var from = newPos
            while (order[from] != wanted) from++
            if (from == newPos) continue
            // 单曲移动：把 from 处的项移到 newPos（移除后的列表第 newPos 位），等价于移动 [from, from+1)。
            player.moveMediaItems(from, from + 1, newPos)
            val moved = order.removeAt(from)
            order.add(newPos, moved)
        }
        return true
    }

    private fun mediaItemOf(track: Track): MediaItem =
        MediaItem.Builder().setMediaId(track.guid).setUri(FnHttp.streamUrl(track.guid)).build()

    /**
     * 只改队列里的收藏标记（不重建 media items）。
     * [originalQueue] 里同一 guid 也要同步，否则切回列表循环/单曲循环后收藏显示会回退。
     */
    fun toggleFavoriteState(trackGuid: String, favorite: Boolean) {
        queue = queue.map { if (it.guid == trackGuid) it.copy(isFavorite = favorite) else it }
        originalQueue = originalQueue.map { if (it.guid == trackGuid) it.copy(isFavorite = favorite) else it }
    }
}
