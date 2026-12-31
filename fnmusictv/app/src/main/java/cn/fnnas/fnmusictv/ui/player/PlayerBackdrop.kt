package cn.fnnas.fnmusictv.ui.player

import android.graphics.Bitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.data.CoverLoader
import cn.fnnas.fnmusictv.ui.components.StretchedText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * 读取封面并取氛围色。取色在后台调度器完成后写回 State；取不到时用中性色，
 * 播放页不会因为一张封面挂掉。
 */
@Composable
fun rememberArtworkAmbience(coverUrl: String?): Color {
    val state = produceState(initialValue = Ambience.fallback, coverUrl) {
        val sampled = sampleCoverPixels(coverUrl) ?: return@produceState
        value = withContext(Dispatchers.Default) {
            runCatching {
                Ambience.fromPixels(sampled.pixels, sampled.width, sampled.height)
                    ?: Ambience.fallback
            }.getOrDefault(Ambience.fallback)
        }
    }
    return state.value
}

/**
 * 播放页背景色（Xbox 版 Apple Music 观感）：封面取色的**纯色**，换曲时 650ms 线性过渡。
 *
 * Xbox 截图实测整屏是同一个暖褐色（#706156），四角/中心一致、没有渐变也没有底部压暗，
 * 所以这里不再用 [PlayerBackdrop] 以前的「横向渐变 + 底部 45% 压暗」。
 * 和 [rememberArtworkAmbience]（专辑页氛围色）分开取色，避免牵动专辑页背景。
 */
@Composable
fun rememberPlayerBackdropTone(coverUrl: String?, deferWhile: Boolean = false): Color {
    // deferWhile = 封面流正在退场飞回：新曲目的背景色先算好但不切换，
    // 避免整屏背景色动画（650ms，整窗重绘）与封面飞回抢 GPU；飞回结束后再应用。
    val deferState = rememberUpdatedState(deferWhile)
    val state = produceState(initialValue = Ambience.playerFallback, coverUrl) {
        // 复用播放页封面同尺寸的解码结果（640），不再单独下载/解码一张原尺寸大图。
        val sampled = sampleCoverPixels(coverUrl, PlayerMetrics.COVER_TARGET_PX) ?: return@produceState
        val tone = withContext(Dispatchers.Default) {
            runCatching {
                Ambience.playerToneFromPixels(sampled.pixels, sampled.width, sampled.height)
                    ?: Ambience.playerFallback
            }.getOrDefault(Ambience.playerFallback)
        }
        if (deferState.value) snapshotFlow { deferState.value }.first { !it }
        value = tone
    }
    return state.value
}

/** 从封面取一张 ≤96px 的采样图（取色共用；采样分辨率与整图取色结果基本一致，成本低一个数量级）。 */
private class SampledCover(val pixels: IntArray, val width: Int, val height: Int)

private suspend fun sampleCoverPixels(coverUrl: String?, targetPx: Int = 0): SampledCover? {
    if (coverUrl.isNullOrBlank()) return null
    val bitmap = CoverLoader.cached(coverUrl, targetPx)
        ?: runCatching { CoverLoader.load(coverUrl, targetPx) }.getOrNull()
        ?: return null
    return withContext(Dispatchers.Default) {
        val longest = maxOf(bitmap.width, bitmap.height).coerceAtLeast(1)
        val scale = (96f / longest).coerceAtMost(1f)
        val width = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val height = (bitmap.height * scale).toInt().coerceAtLeast(1)
        val scaled: Bitmap = if (width == bitmap.width && height == bitmap.height) {
            bitmap
        } else {
            Bitmap.createScaledBitmap(bitmap, width, height, true)
        }
        val pixels = IntArray(width * height)
        scaled.getPixels(pixels, 0, width, 0, 0, width, height)
        SampledCover(pixels, width, height)
    }
}

/**
 * 播放页背景：封面取色的纯色铺满，换曲时 650ms 线性过渡（颜色变化能被感知但不会闪）。
 *
 * @param backdrop 由 [rememberPlayerBackdropTone] 取出的纯色（Xbox 实测暖褐、低饱和、不发亮）。
 */
@Composable
fun PlayerBackdrop(backdrop: Color, modifier: Modifier = Modifier) {
    var fromColor by remember { mutableStateOf(backdrop) }
    var toColor by remember { mutableStateOf(backdrop) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(backdrop) {
        fromColor = lerp(fromColor, toColor, progress.value)
        toColor = backdrop
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 650, easing = LinearEasing))
    }
    val animated = lerp(fromColor, toColor, progress.value)
    Box(modifier.fillMaxSize().background(animated))
}

/**
 * 没有封面时的占位：氛围色压暗后的底板 + 曲名首字。
 * 尺寸/字号与回声台的 `PlayerArtworkPlaceholder` 相同（64sp @ density 2 = 128px）。
 *
 * @param fontSize 首字字号，默认 128sp（播放页 540 封面）；简介信息卡的 204 缩略图传约 60sp。
 */
@Composable
fun PlayerArtworkPlaceholder(
    text: String,
    accent: Color,
    modifier: Modifier,
    shape: Shape,
    fontSize: TextUnit = 128.sp,
) {
    val background = lerp(accent, PlayerColors.Background, 0.58f)
    Box(modifier.clip(shape).background(background), contentAlignment = Alignment.Center) {
        StretchedText(
            text.take(1).ifBlank { "音" },
            color = PlayerColors.Text.copy(alpha = 0.9f),
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            fontFamily = PlayerFontFamily,
        )
    }
}
