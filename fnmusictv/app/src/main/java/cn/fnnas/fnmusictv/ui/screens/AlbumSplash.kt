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
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.Overlay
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
 * 打开专辑时的全屏过渡页（2026-12-20，参考 Xbox 版 Apple Music 专辑打开动效）：
 * 先铺一屏**实心不透明**的整屏底色（来自 [AppViewModel.albumSplash] 的 tint，与专辑详情页共用
 * [ArtworkTone.albumBackdropColor] 和 [ArtworkTone.albumBackdropBrush]；同一张封面永远得到同一个保留色相的暗色主题底色，
 * 白 / 浅色封面也只会得到暗底，不会白底白字或整屏发亮），屏幕正中显示专辑名，
 * 给专辑详情页的加载 / 首次渲染留时间；标题完整展示满 1000ms 且详情就绪后再走淡出时间轴切入详情内容。
 *
 * 生命周期：
 * - 置位：仅 [AppViewModel.openAlbum]（从列表点开专辑）时；`back()` 从返回栈恢复专辑、播放页返回都不置位；
 * - 清除：调 [AppViewModel.dismissAlbumSplash]——标题展示满 1000ms 且详情就绪（`albumDetail?.album?.guid == guid`）后，
 *   按时间轴完成淡出（标题 1.00–1.50s、背景 1.25–1.60s，随后清除）；若 1000ms 时详情未就绪，则保持完整显示等待，
 *   就绪后立即走同一套淡出时间轴；详情 5s 仍未就绪则兜底强制淡出；另外过渡期间若已离开这张专辑
 *   （返回 / 双击回顶栏 / 进播放页），本组件立即清掉，避免返回列表后还被这张不透明页挡住。
 *
 * 交互：纯展示层，**没有任何可聚焦 / 可点击节点，也不消费按键**——按键继续由下层页面逻辑处理
 * （例如过渡期间按返回能正常退回上一页），焦点不会落在过渡页上。
 */
@Composable
fun AlbumSplash(vm: AppViewModel) {
    val splash = vm.albumSplash ?: return

    // 已经不在打开这张专辑的路上（过渡期间按了返回 / 双击回顶栏 / 进了播放页）：
    // 立刻收起并清状态；否则详情若一直没回来，这张不透明页会在返回后的页面上继续盖最多 5 秒。
    if (vm.overlay != Overlay.Album(splash.guid) || vm.openPlayer) {
        LaunchedEffect(splash.guid, splash.shownAtMs) { vm.dismissAlbumSplash(splash.guid) }
        return
    }

    // 两个 alpha 各自独立：标题快速淡入 / 淡出；背景一直实心不透明，直到标题淡到一半才跟着淡出。
    // 键里带 shownAtMs：同一张专辑重新打开时（新的一次过渡）要重新计时，不能沿用上一次的动画 / LaunchedEffect。
    val titleAlpha = remember(splash.guid, splash.shownAtMs) { Animatable(0f) }
    val bgAlpha = remember(splash.guid, splash.shownAtMs) { Animatable(1f) }

    // 整个时间轴按「这一次打开」只启动一次；详情是否就绪在 effect 内用 snapshotFlow 等，
    // 不把 detailReady 放进 LaunchedEffect 的 key——否则详情恰好在淡出途中回来时会把正在跑的淡出动画重启。
    LaunchedEffect(splash.guid, splash.shownAtMs) {
        // t=0：背景直接以实心主题色出现（bgAlpha 初值 1），标题 260ms 内柔和淡入。
        val titleFadeIn = launch {
            titleAlpha.animateTo(1f, tween(TitleFadeInMs.toInt(), easing = FastOutSlowInEasing))
        }

        // 门控 1：必须已显示满 1.0s 才允许开始淡出；不足则补足等待。
        val elapsed = SystemClock.uptimeMillis() - splash.shownAtMs
        if (elapsed < MinShowMs) delay(MinShowMs - elapsed)

        // 门控 2：详情就绪（albumDetail 的 guid 对得上）才开始淡出；没就绪就保持完整显示等，
        // 最多等到 5s 兜底超时，超时后不管详情是否回来都强制走下面的淡出时间轴。
        val detailReady = vm.albumDetail?.album?.guid == splash.guid
        if (!detailReady) {
            val remain = ReadyTimeoutMs - (SystemClock.uptimeMillis() - splash.shownAtMs)
            if (remain > 0) {
                withTimeoutOrNull(remain) {
                    snapshotFlow { vm.albumDetail?.album?.guid == splash.guid }.first { it }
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
        vm.dismissAlbumSplash(splash.guid)
    }

    // 两层：底层是实心不透明背景（单独一层才能只让背景淡出，不把标题的 alpha 乘进去）；
    // 上层是居中专辑名。背景直接用和专辑详情页同一个最终底色 + 同一套顶部原色 / 底部暗 10% 的纵向渐变，
    // 淡出时不会出现底色跳变；tint 没取到（还在取 / 取色失败）时退回专辑页同款中性暗底兜底，绝不做半透明。
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = bgAlpha.value }
                .background(
                    ArtworkTone.albumBackdropBrush(splash.tint ?: ArtworkTone.AlbumBackdropFallback),
                ),
        )
        // 取不到标题（摘要列表里没有这张专辑）时只铺底色，不画空文本。
        if (splash.title.isNotBlank()) {
            StretchedText(
                text = splash.title,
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
