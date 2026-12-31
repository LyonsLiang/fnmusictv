package cn.fnnas.fnmusictv.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.Overlay

/**
 * 打开歌手页时的全屏过渡页（2026-12-31）：
 * 与专辑过渡页 [AlbumSplash] 完全同款、同时间轴——实心主题色背景 + 居中白字歌手名，
 * 标题 260ms 淡入、最短展示 1000ms、等歌手详情就绪（最多 5s 兜底）、
 * 标题 1.00–1.50s 淡出、背景 1.25–1.60s 淡出；视觉与时间轴统一由 [CoverSplash] 承接。
 *
 * 契约（与 [AppViewModel] 对应）：
 * - 状态：`AppViewModel.artistSplash`（数据类 `cn.fnnas.fnmusictv.ui.ArtistSplash`，字段 guid / title / tint / shownAtMs）；
 * - 就绪条件：`artistDetail?.artist?.guid == guid`；
 * - 清除：`AppViewModel.dismissArtistSplash(guid)`——时间轴走完后按时间轴清除；过渡期间若已离开该歌手页
 *   （返回 / 双击回顶栏 / 打开别的详情 / 进播放页）则立即清掉，避免返回后还被这张不透明页挡住。
 *
 * 交互：纯展示层，**没有任何可聚焦 / 可点击节点，也不消费按键**——按键继续由下层页面逻辑处理
 * （例如过渡期间按返回能正常退回上一页），焦点不会落在过渡页上。
 * 标题为空时 [CoverSplash] 只铺底色、不画空文本（与专辑一致）。
 */
@Composable
fun ArtistSplash(vm: AppViewModel) {
    val splash = vm.artistSplash ?: return

    // 已经不在打开这位歌手的路上（过渡期间按了返回 / 进了播放页）：
    // 立刻收起并清状态；否则详情若一直没回来，这张不透明页会在返回后的页面上继续盖最多 5 秒。
    if (vm.overlay != Overlay.Artist(splash.guid) || vm.openPlayer) {
        LaunchedEffect(splash.guid, splash.shownAtMs) { vm.dismissArtistSplash(splash.guid) }
        return
    }

    // 渲染、淡入 / 淡出时间轴、最短展示与 5s 兜底都在 CoverSplash 里；这里只把歌手的状态和就绪条件接进去。
    CoverSplash(
        guid = splash.guid,
        title = splash.title,
        tint = splash.tint,
        shownAtMs = splash.shownAtMs,
        detailReady = { vm.artistDetail?.artist?.guid == splash.guid },
        onDismiss = { vm.dismissArtistSplash(splash.guid) },
    )
}
