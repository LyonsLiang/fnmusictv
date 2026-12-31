package cn.fnnas.fnmusictv.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.Overlay

/**
 * 打开专辑时的全屏过渡页（2026-12-20，参考 Xbox 版 Apple Music 专辑打开动效）：
 * 先铺一屏**实心不透明**的整屏底色（来自 [AppViewModel.albumSplash] 的 tint，与专辑详情页共用
 * `ArtworkTone.albumBackdropColor` 和 `ArtworkTone.albumBackdropBrush`；同一张封面永远得到同一个保留色相的暗色主题底色，
 * 白 / 浅色封面也只会得到暗底，不会白底白字或整屏发亮），屏幕正中显示专辑名，
 * 给专辑详情页的加载 / 首次渲染留时间；标题完整展示满 1000ms 且详情就绪后再走淡出时间轴切入详情内容。
 *
 * 2026-12-31：视觉与时间轴已抽到共享的 [CoverSplash]（与歌手过渡页 [ArtistSplash] 完全同款），
 * 这里只保留专辑自己的生命周期绑定；行为、视觉、时序与抽取前不变。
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

    // 渲染、淡入 / 淡出时间轴、最短展示与 5s 兜底都在 CoverSplash 里；这里只把专辑的状态和就绪条件接进去。
    CoverSplash(
        guid = splash.guid,
        title = splash.title,
        tint = splash.tint,
        shownAtMs = splash.shownAtMs,
        detailReady = { vm.albumDetail?.album?.guid == splash.guid },
        onDismiss = { vm.dismissAlbumSplash(splash.guid) },
    )
}
