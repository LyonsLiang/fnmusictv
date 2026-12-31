package cn.fnnas.fnmusictv.ui.screens

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.ui.components.ArtworkTone
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/*
 * 过渡页动画时间轴（2026-12-24 调整；正常加载下总时长 ≈ 1.6s，约 1.5s 的体感）：
 * - t=0       实心主题色背景直接铺满；标题 260ms 内快速淡入（避免硬切出字）。
 * - t=1.00s   标题开始淡出：500ms 内 1 → 0（t=1.50s 完全消失）。
 * - t=1.25s   标题淡到一半时背景开始淡出：350ms 内 1 → 0（t=1.60s 完全消失），随后移除过渡页。
 * 淡入 / 淡出统一用 FastOutSlowIn（ease-in-out）：起止都柔和、中段略快，且曲线左右对称，
 * 标题恰好在中点（0.5）带动背景，时长可精确对上上面各节点。
 *
 * 2026-12-31：把专辑过渡页（AlbumSplash）的视觉与时间轴抽到本组件，歌手过渡页（ArtistSplash）共用，
 * 两处保持完全同款、同时间轴；两个包装只负责各自的「是否过期」判断和状态清理。
 */

/** 标题快速淡入时长：避免一上来硬切出字；此期间背景已经是实心不透明。 */
private const val TitleFadeInMs = 260L

/** 最短完整展示时长：标题至少完整清晰地停留到这一时刻，淡出才允许开始。 */
private const val MinShowMs = 1000L

/** 标题淡出时长：1.00s → 1.50s，1 → 0。 */
private const val TitleFadeOutMs = 500L

/** 背景在标题淡到一半时（1.25s）才开始淡出，所以相对标题淡出起点延后 250ms。 */
private const val BgFadeOutDelayMs = TitleFadeOutMs / 2

/** 背景淡出时长：1.25s → 1.60s，1 → 0。 */
private const val BgFadeOutMs = 350L

/** 详情兜底超时：网络卡死时不能让过渡页一直挡着页面；到时即便详情没回来也强制走同一套淡出时间轴，露出详情页自己的加载态。 */
private const val ReadyTimeoutMs = 5_000L

/**
 * 专辑 / 歌手详情页共用的全屏过渡页（2026-12-31 从 AlbumSplash 抽出）：
 * 先铺一屏**实心不透明**的整屏底色（来自调用方传入的 [tint]，由调用方用 [ArtworkTone.albumBackdropColor]
 * 对专辑封面 / 歌手写真取色，并用同一个 [ArtworkTone.albumBackdropBrush] 绘制；同一张封面永远得到同一个
 * 保留色相的暗色主题底色，白 / 浅色封面也只会得到暗底，不会白底白字或整屏发亮），屏幕正中显示标题，
 * 给详情页的加载 / 首次渲染留时间；标题完整展示满 1000ms 且详情就绪后再走淡出时间轴切入详情内容。
 * 专辑详情页本身就是同一取色结果，淡出可无缝衔接；歌手详情页是整屏写真，取色只用于过渡页自身。
 *
 * 时间轴（与所属详情页无关，两者完全一致）：
 * - t=0：标题 260ms 淡入（[TitleFadeInMs]），背景初始 alpha=1；
 * - t=1.00s 起：最短展示 [MinShowMs] 已满且 `detailReady()` 为 true 才允许淡出；
 *   未就绪则保持完整显示等待，最多等到 5s（[ReadyTimeoutMs]，同样以 [shownAtMs] 起算）兜底强制淡出；
 * - 淡出：标题 500ms 内 1 → 0，背景延后 250ms 再 350ms 内 1 → 0；
 * - 动画结束后调用 [onDismiss]（由调用方清除对应过渡页状态）。
 *
 * 契约：
 * - 整条时间轴只按「这一次打开」启动一次：[LaunchedEffect] 与两个 [Animatable] 的 key 只用
 *   [guid] 与 [shownAtMs]——同一张重新打开（新的一次过渡，shownAtMs 不同）会重新计时；
 *   `detailReady` **不能**放进 key，否则详情恰好在淡出途中回来会把正在跑的淡出动画重启。
 * - [detailReady] 不是 State，但内部读的是 ViewModel 的 mutableState，所以只在 effect 内读取
 *   （首次判断 + `snapshotFlow` 观察，不参与组合期读取），就绪后立即继续淡出；[onDismiss] 同理只在 effect 内调用。
 * - 交互：纯展示层，**没有任何可聚焦 / 可点击节点，也不消费按键**——按键继续由下层页面逻辑处理
 *   （例如过渡期间按返回能正常退回上一页），焦点不会落在过渡页上。
 *
 * @param guid 正在打开的详情 guid；与 [shownAtMs] 一起标识「这一次打开」。
 * @param title 居中显示的标题；空白时不画标题，只铺底色。
 * @param tint 整屏底色（保留色相压暗）；null 时退回 [ArtworkTone.AlbumBackdropFallback]，绝不做半透明。
 * @param shownAtMs 置位时刻（`uptimeMillis`，单调时钟，不受系统时间调整影响），
 *   用来保证标题至少显示 1s、详情 5s 未就绪时兜底消失。
 * @param detailReady 详情是否就绪；由调用方给出对应详情页的就绪条件，只在 effect 内读取。
 * @param onDismiss 淡出时间轴全部走完后调用。
 */
@Composable
internal fun CoverSplash(
    guid: String,
    title: String,
    tint: Color?,
    shownAtMs: Long,
    detailReady: () -> Boolean,
    onDismiss: () -> Unit,
) {
    // 两个 alpha 各自独立：标题快速淡入 / 淡出；背景一直实心不透明，直到标题淡到一半才跟着淡出。
    // 键里带 shownAtMs：同一张重新打开时（新的一次过渡）要重新计时，不能沿用上一次的动画 / LaunchedEffect。
    val titleAlpha = remember(guid, shownAtMs) { Animatable(0f) }
    val bgAlpha = remember(guid, shownAtMs) { Animatable(1f) }

    // 整个时间轴按「这一次打开」只启动一次；详情是否就绪在 effect 内用 snapshotFlow 等，
    // 不把 detailReady 放进 LaunchedEffect 的 key——否则详情恰好在淡出途中回来时会把正在跑的淡出动画重启。
    LaunchedEffect(guid, shownAtMs) {
        // t=0：背景直接以实心主题色出现（bgAlpha 初值 1），标题 260ms 内柔和淡入。
        val titleFadeIn = launch {
            titleAlpha.animateTo(1f, tween(TitleFadeInMs.toInt(), easing = FastOutSlowInEasing))
        }

        // 门控 1：必须已显示满 1.0s 才允许开始淡出；不足则补足等待。
        val elapsed = SystemClock.uptimeMillis() - shownAtMs
        if (elapsed < MinShowMs) delay(MinShowMs - elapsed)

        // 门控 2：详情就绪才开始淡出；没就绪就保持完整显示等，最多等到 5s 兜底超时，
        // 超时后不管详情是否回来都强制走下面的淡出时间轴。
        // detailReady 不是 State，但内部读 ViewModel 的 mutableState，snapshotFlow 能正常观察；
        // 它只在 effect 内读取，不参与组合、也不进 key。
        if (!detailReady()) {
            val remain = ReadyTimeoutMs - (SystemClock.uptimeMillis() - shownAtMs)
            if (remain > 0) {
                withTimeoutOrNull(remain) {
                    snapshotFlow { detailReady() }.first { it }
                }
            }
        }

        // 淡出前确保淡入已结束（正常 260ms 就结束了，这里只是防御）。
        titleFadeIn.join()

        // 淡出时间轴（相对淡出起点）：标题 0→500ms 由 1 淡到 0；背景延后 250ms（标题恰好淡到一半）开始，
        // 350ms 内由 1 淡到 0。标题在 0.50s 归零、背景在 0.60s 归零；正常 1.0s 起淡 → 总时长 1.6s。
        coroutineScope {
            launch {
                delay(BgFadeOutDelayMs)
                bgAlpha.animateTo(0f, tween(BgFadeOutMs.toInt(), easing = FastOutSlowInEasing))
            }
            titleAlpha.animateTo(0f, tween(TitleFadeOutMs.toInt(), easing = FastOutSlowInEasing))
        }

        // 背景与标题都已完全消失，再移除过渡页，露出下面的详情内容。
        onDismiss()
    }

    // 两层：底层是实心不透明背景（单独一层才能只让背景淡出，不把标题的 alpha 乘进去）；
    // 上层是居中标题。背景直接用和详情页同一个最终底色 + 同一套顶部原色 / 底部暗 10% 的纵向渐变，
    // 淡出时不会出现底色跳变；tint 没取到（还在取 / 取色失败）时退回详情页同款中性暗底兜底，绝不做半透明。
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = bgAlpha.value }
                .background(
                    ArtworkTone.albumBackdropBrush(tint ?: ArtworkTone.AlbumBackdropFallback),
                ),
        )
        // 取不到标题（摘要列表里没有这张）时只铺底色，不画空文本；歌手标题为空时同样处理。
        if (title.isNotBlank()) {
            StretchedText(
                text = title,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 160.dp)
                    .graphicsLayer { alpha = titleAlpha.value },
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    fontFamily = SfProFontFamily,
                    fontSize = 72.sp,
                    lineHeight = 84.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    // 主题色可能很亮（浅黄 / 浅粉封面）导致白字发糊：加一层很淡的暗投影把字托起来。
                    // 只加阴影，不改背景（仍是不透明纯色），也不改要求里的白字 / 72px。
                    shadow = Shadow(
                        color = Color(0x59000000),
                        offset = Offset(0f, 2f),
                        blurRadius = 18f,
                    ),
                ),
            )
        }
    }
}
