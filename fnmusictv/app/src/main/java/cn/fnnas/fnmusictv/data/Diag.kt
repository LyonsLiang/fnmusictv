package cn.fnnas.fnmusictv.data

import android.util.Log
import cn.fnnas.fnmusictv.BuildConfig

/**
 * TTML / 歌词源诊断日志（仅 debug 构建生效）。
 *
 * 2026-12-23：电视播放《Run Away With Me》时实际走了在线歌词，需要确认
 * `lyric/list` 是否返回、TTML 是否解析成功、`hasWordTiming` 与选择分支。
 * 用 `adb logcat -s FnMusicDiag` 过滤。
 */
internal object Diag {
    const val TAG = "FnMusicDiag"
    private val enabled: Boolean get() = BuildConfig.DEBUG

    fun i(message: String) {
        if (!enabled) return
        // 纯 JUnit（非 Robolectric）里 android.util.Log 是未实现的桩；诊断日志不能影响解析器测试。
        runCatching { Log.i(TAG, message) }
    }

    fun w(message: String, cause: Throwable? = null) {
        if (!enabled) return
        runCatching {
            if (cause == null) Log.w(TAG, message) else Log.w(TAG, message, cause)
        }
    }
}
