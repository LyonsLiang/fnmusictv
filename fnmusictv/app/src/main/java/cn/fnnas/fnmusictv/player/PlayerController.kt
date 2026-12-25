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

enum class RepeatMode { Off, All, One }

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
    var shuffle by mutableStateOf(false)
        private set
    var repeatMode by mutableStateOf(RepeatMode.Off)
        private set
    var showFullPlayer by mutableStateOf(false)

    val current: Track? get() = queue.getOrNull(index)

    var onTrackStarted: ((Track) -> Unit)? = null
    var onError: ((String) -> Unit)? = null

    private var ticker: Job? = null

    init {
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

    fun playQueue(
        tracks: List<Track>,
        startIndex: Int = 0,
        autoPlay: Boolean = true,
        title: String? = null,
    ) {
        if (tracks.isEmpty()) return
        val wasPlaying = isPlaying
        queue = tracks
        queueTitle = title
        index = startIndex.coerceIn(0, tracks.lastIndex)
        player.setMediaItems(
            tracks.map { MediaItem.Builder().setMediaId(it.guid).setUri(FnHttp.streamUrl(it.guid)).build() },
            index,
            0L,
        )
        player.prepare()
        if (autoPlay || wasPlaying) player.play()
        durationMs = tracks[startIndex].durationMs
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
        if (player.hasNextMediaItem()) player.seekToNextMediaItem()
        else if (repeatMode == RepeatMode.All) player.seekTo(0, 0)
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

    fun toggleShuffle() {
        shuffle = !shuffle
        player.shuffleModeEnabled = shuffle
    }

    fun cycleRepeat() {
        repeatMode = when (repeatMode) {
            RepeatMode.Off -> RepeatMode.All
            RepeatMode.All -> RepeatMode.One
            RepeatMode.One -> RepeatMode.Off
        }
        player.repeatMode = when (repeatMode) {
            RepeatMode.Off -> Player.REPEAT_MODE_OFF
            RepeatMode.All -> Player.REPEAT_MODE_ALL
            RepeatMode.One -> Player.REPEAT_MODE_ONE
        }
    }

    fun toggleFavoriteState(trackGuid: String, favorite: Boolean) {
        queue = queue.map { if (it.guid == trackGuid) it.copy(isFavorite = favorite) else it }
    }
}
