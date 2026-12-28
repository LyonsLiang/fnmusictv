package cn.fnnas.fnmusictv.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.compose.animation.core.animateFloat
import androidx.compose.runtime.produceState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import okhttp3.Request

/**
 * 轻量封面加载：LRU 内存缓存 + OkHttp（共享签名与 Cookie）。
 *
 * 实现参考「回声台」的 `ArtworkBitmapCache`（GPL-3.0，只借鉴做法）：
 * - 缓存键 = (url, targetPx)：同一张封面按用途取不同分辨率，避免「322 的卡片解 640 的图」；
 * - 解码时按目标长边做 `inSampleSize` 降采样（`decodeArtwork`），内存和 CPU 都省；
 * - 同一 key 的并发请求合并成一个 `Deferred`（首页「最近播放 / 最新发行」会出现同一张封面）；
 * - 下载/解码并发上限 4，给 4 核电视的主线程留出时间。
 */
object CoverLoader {
    private const val MAX_CONCURRENT_LOADS = 4
    private const val CACHE_KB = 48 * 1024

    private data class Key(val url: String, val targetPx: Int)

    private val cache = object : LruCache<Key, Bitmap>(CACHE_KB) {
        override fun sizeOf(key: Key, value: Bitmap): Int = value.allocationByteCount / 1024
    }
    private val loadPermits = Semaphore(MAX_CONCURRENT_LOADS)
    private val inFlight = mutableMapOf<Key, Deferred<Bitmap?>>()
    private val lock = Any()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** 正在下载 / 解码的封面数量（供界面判断「是否还有封面没到」，见 [KeepFramesWhileCoversLoading]）。 */
    private val _pending = kotlinx.coroutines.flow.MutableStateFlow(0)
    val pending: kotlinx.coroutines.flow.StateFlow<Int> get() = _pending

    /** [targetPx] = 0 表示不降采样（大图 / 播放页封面用）。 */
    fun cached(url: String?, targetPx: Int = 0): Bitmap? {
        if (url.isNullOrBlank()) return null
        return synchronized(lock) { cache.get(Key(url, targetPx)) }
    }

    suspend fun load(url: String?, targetPx: Int = 0): Bitmap? {
        if (url.isNullOrBlank()) return null
        val key = Key(url, targetPx)
        synchronized(lock) { cache.get(key) }?.let { return it }
        val request = synchronized(lock) {
            cache.get(key)?.let { return it }
            inFlight.getOrPut(key) { createRequestLocked(key) }
        }
        return request.await()
    }

    /**
     * 预取：提前把封面解码进 LruCache（2026-12-20 性能）。
     *
     * 资料库网格 / 歌曲列表在焦点换排时调用，把后面几排的封面在空闲时间解码好，
     * 避免卡片第一次进入视口时同时解码 4 张封面卡出一帧（真机实测 66~83ms）。
     * - 命中缓存 / 已经在加载中直接返回，不重复请求；
     * - 未命中时在 [scope]（Dispatchers.IO）上 fire-and-forget，不阻塞调用方（焦点回调 / 主线程）；
     * - 与 [load] 走同一套 Key = (url, targetPx)，预取时 URL / targetPx 必须与卡片绘制完全一致。
     */
    fun prefetch(url: String?, targetPx: Int = 0) {
        if (url.isNullOrBlank()) return
        val key = Key(url, targetPx)
        val busy = synchronized(lock) { cache.get(key) != null || inFlight.containsKey(key) }
        if (busy) return
        scope.launch { load(url, targetPx) }
    }

    private fun createRequestLocked(key: Key): Deferred<Bitmap?> {
        _pending.value = _pending.value + 1
        val request = scope.async {
            loadPermits.withPermit { fetch(key) }?.also { bitmap ->
                synchronized(lock) { cache.put(key, bitmap) }
            }
        }
        request.invokeOnCompletion {
            _pending.value = (_pending.value - 1).coerceAtLeast(0)
            synchronized(lock) { if (inFlight[key] === request) inFlight.remove(key) }
        }
        return request
    }

    private suspend fun fetch(key: Key): Bitmap? = runCatching {
        val request = Request.Builder().url(key.url).build()
        FnHttp.client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                println("[Cover] HTTP ${response.code} ${key.url}")
                return null
            }
            val bytes = response.body?.bytes() ?: return null
            decodeArtwork(bytes, key.targetPx)
        }
    }.onFailure { println("[Cover] fail ${key.url} ${it.message}") }.getOrNull()
}

/** 按目标长边降采样解码；[targetPx] <= 0 时按原图解码。 */
internal fun decodeArtwork(bytes: ByteArray, targetPx: Int): Bitmap? {
    if (bytes.isEmpty() || bytes.size > 20 * 1024 * 1024) return null
    if (targetPx <= 0) return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / sample > targetPx || bounds.outHeight / sample > targetPx) sample *= 2
    return BitmapFactory.decodeByteArray(
        bytes,
        0,
        bytes.size,
        BitmapFactory.Options().apply { inSampleSize = sample },
    )
}

@Composable
fun Cover(
    url: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    placeholderColor: Color = Color(0xFF3A3A3C),
    targetPx: Int = 0,
) {
    val bitmap by produceState<ImageBitmap?>(
        initialValue = CoverLoader.cached(url, targetPx)?.asImageBitmap(),
        url,
        targetPx,
    ) {
        // 注意：url/targetPx 变化时 produceState 会重启协程，但 value 仍保留**上一张图**（非 null）。
        // 所以这里不能再用 `if (value == null)` 跳过加载——否则同一个 Cover 实例换了 url
        // （例如主播放页切到下一首）会一直显示上一首的封面；队列里每项是独立实例才看不出问题。
        val cached = CoverLoader.cached(url, targetPx)?.asImageBitmap()
        value = cached ?: url?.let { CoverLoader.load(it, targetPx) }?.asImageBitmap()
        if (value != null) {
            // 这台电视（小米电视 S Mini LED，Android 14）的 vsync 时间戳有偏差
            // （logcat: "Frame time is ... in the future"），一次性状态写入偶尔不会排到下一帧：
            // 现象是「封面已经下载好但不显示，随便按一下遥控器才全部出现」。
            // 拿到图后显式等一帧，确保这次状态更新被画出来。
            withFrameNanos { }
        }
    }
    // 图片就绪后不要再画一层不透明占位色：整屏背景 / 大封面每帧都会多一遍 overdraw。
    // 仅当 bitmap 尚未加载时才铺占位色（透明图仍可正常叠在下层内容上）。
    val backgroundModifier = if (bitmap == null) Modifier.background(placeholderColor) else Modifier
    Box(modifier = modifier.then(backgroundModifier)) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

/**
 * 首屏封面「不刷新」的临时对策（见 docs / 本轮排查）：这台电视在封面加载完成后不会自动重绘，
 * 必须有输入事件才显示。只要还有封面在下载 / 解码，就跑一个无限动画持续请求帧；
 * 全部加载完后再保持 400ms 才停，保证最后一批封面也被画出来。代价：加载期间有少量额外耗电。
 */
@Composable
fun KeepFramesWhileCoversLoading(alsoWhile: Boolean = false) {
    val pending by CoverLoader.pending.collectAsState()
    val busy = pending > 0 || alsoWhile
    var keepAlive by remember { mutableStateOf(false) }
    LaunchedEffect(busy) {
        if (busy) {
            keepAlive = true
        } else if (keepAlive) {
            kotlinx.coroutines.delay(400)
            keepAlive = false
        }
    }
    if (busy || keepAlive) {
        val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "keepFrames")
        val tick by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                animation = androidx.compose.animation.core.tween(durationMillis = 16, easing = androidx.compose.animation.core.LinearEasing),
                repeatMode = androidx.compose.animation.core.RepeatMode.Restart,
            ),
            label = "keepFramesTick",
        )
        // 1dp 透明方块：只为驱动重绘，不影响画面。
        Box(Modifier.size(1.dp).graphicsLayer { alpha = if (tick < 0f) 0f else 0.001f })
    }
}
