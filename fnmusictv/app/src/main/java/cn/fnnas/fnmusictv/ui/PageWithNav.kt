package cn.fnnas.fnmusictv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import cn.fnnas.fnmusictv.ui.components.NavBar
import cn.fnnas.fnmusictv.ui.components.NavTarget
import cn.fnnas.fnmusictv.ui.theme.Palette

/**
 * 二级页面里「按 ↑ 回到顶部导航栏」的目标：当前页对应的导航项。
 * 页面内容的首个可聚焦元素用 Modifier.focusProperties { up = LocalNavUpFocus.current } 指过来，
 * 否则几何搜索会落到导航第一项（主页），出现「页面是新发现、高亮却在主页」。
 */
val LocalNavUpFocus = staticCompositionLocalOf<FocusRequester?> { null }

/** 页面内容里「第一个该被 ↓ 进入」的焦点目标（由内容挂到自己的首个可聚焦元素上）。 */
val LocalPageFocus = staticCompositionLocalOf<FocusRequester?> { null }

/**
 * 顶栏当前是否持有焦点（提供 State 对象本身：只有真正读取 `.value` 的组件随焦点进出顶栏重组，
 * 不会让整页内容跟着重组）。资料库左栏用它避免「顶栏白色焦点气泡 + 左栏当前节深灰胶囊」两个高亮同时出现。
 */
val LocalNavHasFocus = staticCompositionLocalOf<State<Boolean>?> { null }

/** 二级页面统一外观：顶部导航 + 页面内容。 */
@Composable
fun PageWithNav(
    vm: AppViewModel,
    selected: NavTarget,
    content: @Composable () -> Unit,
) {
    val searchFocus = remember { FocusRequester() }
    val settingsFocus = remember { FocusRequester() }
    val selectedFocus = remember { FocusRequester() }
    val contentFocus = remember { FocusRequester() }
    // 从详情页返回资料库、且 LibraryScreen 要把焦点还给刚才那张卡时：
    // 不要在进入页面时先抢到「资料库」顶栏项（否则顶部胶囊先亮一下再消失，和内容焦点打架）。
    // 用 remember(selected) 冻结进入时的判断：libraryFocusKey 在还原完成后会被清空，不能让 effect 二次接管。
    // 2026-12-19 修 BUG-#1：从播放页返回时，页面同样要自己还原滚动位置与焦点（如资料库「歌曲」页），
    // 只要快照的 overlay 属于本页就先别抢顶栏；没有快照 / 快照属于别的页时判断与原来完全一致。
    // NavTarget → Overlay 的对应关系与 AppRoot 的整页渲染保持一致。
    val skipNavFocusOnEnter = remember(selected) {
        val pageOverlay = when (selected) {
            NavTarget.Home -> null
            NavTarget.New -> Overlay.NewReleases
            NavTarget.Library -> Overlay.Library
            NavTarget.NowPlaying -> Overlay.NowPlaying
            NavTarget.Search -> Overlay.Search
            NavTarget.Settings -> Overlay.Settings
        }
        (selected == NavTarget.Library && vm.libraryFocusKey != null) ||
            (pageOverlay != null && vm.playerReturn?.overlay == pageOverlay)
    }
    // 进入页面时（除「返回资料库还原卡片焦点」外）都会立刻把焦点放到顶栏当前项：
    // 初值先按预期置位，避免首帧「顶栏白色气泡 + 左栏当前节深灰胶囊」闪一下（2026-12-19 用户反馈）。
    val navHasFocus = remember(selected) { mutableStateOf(!skipNavFocusOnEnter) }
    // 顶栏真正拿到过焦点之后，才让 onFocusChanged 的 false 覆盖初值：
    // 节点初次挂载时可能先回调一次 isFocused=false，不能让它把「即将聚焦顶栏」的初值冲掉。
    val navFocusedOnce = remember(selected) { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(selected) {
        // 立刻把焦点放到「当前页」那一项：延时会让滑块先消失一下。
        // 例外：返回资料库并还原卡片焦点时把焦点让给内容（见上）。
        if (!skipNavFocusOnEnter) {
            val ok = runCatching { selectedFocus.requestFocus() }.getOrDefault(false)
            if (!ok) navHasFocus.value = false
        }
    }

    // 双击返回键的落点（AppRoot 的 vm.jumpToTopNav 触发）：焦点挪到本页顶栏那一项，页面不动。
    // 只在计数变化时执行（首次组合不触发，避免正常进入页面时抢焦点）。
    var seenNavTick by remember { mutableIntStateOf(vm.navFocusTick) }
    LaunchedEffect(vm.navFocusTick) {
        if (vm.navFocusTick != seenNavTick) {
            seenNavTick = vm.navFocusTick
            runCatching { selectedFocus.requestFocus() }
        }
    }

    // 单击返回分层（2026-11-25）：焦点在内容里 → 先回顶栏；顶栏上 → 放行关闭本页。
    // 挂在 onKeyEvent（子节点处理完之后）：资料库自己的「内容 → 左栏 → 顶栏」在 preview 里先行，
    // 不会被这里截胡。与双击返回配合：内容里双击返回 = 第一下回顶栏、第二下跳顶栏（页面不动）。
    var eatBackUp by remember { mutableStateOf(false) }
    Box(
        Modifier
            .fillMaxSize()
            .background(Palette.Bg)
            .onKeyEvent { event ->
                if (event.key != Key.Back) return@onKeyEvent false
                if (event.type == KeyEventType.KeyUp) {
                    val eat = eatBackUp
                    eatBackUp = false
                    eat
                } else if (event.type == KeyEventType.KeyDown && !navHasFocus.value) {
                    eatBackUp = true
                    runCatching { selectedFocus.requestFocus() }
                    true
                } else {
                    false
                }
            }
    ) {
        CompositionLocalProvider(
            LocalNavUpFocus provides selectedFocus,
            LocalPageFocus provides contentFocus,
            LocalNavHasFocus provides navHasFocus,
        ) {
            content()
        }
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 44.dp)
                .onFocusChanged {
                    if (it.hasFocus) navFocusedOnce.value = true
                    if (it.hasFocus || navFocusedOnce.value) navHasFocus.value = it.hasFocus
                }
        ) {
            NavBar(
                selected = selected,
                onSelect = { target ->
                    // 顶栏「主页」入口：焦点落顶栏，不还原上次点开的首页卡片（清掉首页返回快照再回首页）。
                    if (target == NavTarget.Home) vm.goHomeByNav() else vm.selectNav(target)
                },
                searchFocus = searchFocus,
                settingsFocus = settingsFocus,
                selectedFocus = selectedFocus,
                downFocus = contentFocus,
                entryPillVisible = !skipNavFocusOnEnter,
            )
        }
    }
}
