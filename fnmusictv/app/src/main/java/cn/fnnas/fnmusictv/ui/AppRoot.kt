package cn.fnnas.fnmusictv.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.fnnas.fnmusictv.R
import cn.fnnas.fnmusictv.player.PlayMode
import cn.fnnas.fnmusictv.ui.components.FnButton
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.screens.AlbumScreen
import cn.fnnas.fnmusictv.ui.screens.AlbumSplash
import cn.fnnas.fnmusictv.ui.screens.ArtistScreen
import cn.fnnas.fnmusictv.ui.screens.ArtistSplash
import cn.fnnas.fnmusictv.ui.screens.HomeScreen
import cn.fnnas.fnmusictv.ui.screens.LibraryScreen
import cn.fnnas.fnmusictv.ui.screens.LoginScreen
import cn.fnnas.fnmusictv.ui.screens.NewScreen
import cn.fnnas.fnmusictv.ui.screens.NowPlayingEmptyScreen
import cn.fnnas.fnmusictv.ui.screens.PlaylistScreen
import cn.fnnas.fnmusictv.ui.screens.PlayerScreen
import cn.fnnas.fnmusictv.ui.screens.SearchScreen
import cn.fnnas.fnmusictv.ui.screens.SettingsScreen
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import cn.fnnas.fnmusictv.ui.theme.Palette

/**
 * 播放中保持屏幕常亮（2026-11-25）：只要歌曲在播放，屏幕不息（歌词/进度一直可见）；
 * 暂停或播放结束后交还给系统超时（这台电视是 60 分钟）。
 */
@Composable
private fun KeepScreenOnWhilePlaying(playing: Boolean) {
    val view = androidx.compose.ui.platform.LocalView.current
    DisposableEffect(playing) {
        view.keepScreenOn = playing
        onDispose { view.keepScreenOn = false }
    }
}

/** 双击返回键的判定窗口：两次「按下」间隔不超过它才算双击。 */
private const val DoubleBackMs = 400L

/** 首页「再按一下返回退出应用」的判定窗口。 */
internal const val HOME_EXIT_BACK_MS = 2_000L

private const val HOME_EXIT_TOAST = "再按一下返回退出应用"

/** 首页第一次返回已记录且仍在窗口内，才真正退出；单独抽出来便于单测。 */
internal fun isHomeExitBack(now: Long, lastHomeBackAt: Long): Boolean =
    lastHomeBackAt != 0L && now >= lastHomeBackAt && now - lastHomeBackAt <= HOME_EXIT_BACK_MS

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * 全 App 统一字体的根级入口（2026-12-20）：把默认 `LocalTextStyle` 换成内嵌 PingFang Medium。
 *
 * 为什么包在根上而不是逐页设置：`Text(...)` 不传 style 时默认取 `LocalTextStyle`，`Text(fontSize = ...)`
 * 等参数也从它合并；根级覆盖后，Splash / 登录页 / 加载中 / 加载失败 / 首页与所有子页面、弹窗、toast
 * 都在 AppRoot 之下，一次生效（登录页也走 AppRoot，不经过主内容但同样被这层包住）。
 * 显式 `TextStyle(...)` 已由 codemod 补 `fontFamily = SfProFontFamily`；搜索 / 弹窗里的原生
 * `EditText` 不读 Compose 的 LocalTextStyle，在各自 factory 里单独设 typeface。
 */
@Composable
fun AppRoot(vm: AppViewModel = viewModel()) {
    CompositionLocalProvider(LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = SfProFontFamily)) {
        AppRootContent(vm)
    }
}

@Composable
private fun AppRootContent(vm: AppViewModel) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    // —— 双击返回键 → 回顶部导航栏（2026-11-25 新增）——
    // 状态放在根上而不是页面里：页面切换后（专辑单击返回先回首页、第二下才识别双击）仍然记得上一次按下。
    // 单击返回零延迟、行为不变；两次按下间隔 ≤400ms 时，第二次按下连同它的抬起一起被吃掉，焦点跳到顶部导航栏。
    // 播放页有自己的分层返回（控制条 → 封面流 → 关闭），整套检测对播放页放行。
    var lastBackDownTime by remember { mutableLongStateOf(0L) }
    var lastBackAt by remember { mutableLongStateOf(0L) }
    var eatBackUp by remember { mutableStateOf(false) }
    // —— 首页双击返回退出应用（2026-12-25）——
    var lastHomeBackAt by remember { mutableLongStateOf(0L) }

    // 离开首页、打开播放页 / 弹窗时清掉退出计时：回到首页后的第一次返回必须重新提示。
    LaunchedEffect(vm.overlay, vm.openPlayer, vm.loggedIn, vm.booting, vm.dialog) {
        lastHomeBackAt = 0L
    }

    KeepScreenOnWhilePlaying(vm.player.isPlaying)

    Box(
        Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                if (event.key != Key.Back || (vm.openPlayer && vm.player.current != null)) {
                    return@onPreviewKeyEvent false
                }
                // 更新弹窗自己处理返回（关闭 / 取消下载）；不要被根级的「双击返回回顶栏」抢先消费。
                if (vm.updateState != null) return@onPreviewKeyEvent false
                // 首页的返回由下方 BackHandler 做「再按一次退出」；这里不再做「双击回顶部导航」，
                // 否则第一次和第二次返回会被它提前吃掉。其他页面仍保留原来的双击回顶栏。
                val atHomeRoot = vm.loggedIn && !vm.booting && vm.overlay == null &&
                    vm.home != null && vm.dialog == null
                if (atHomeRoot) return@onPreviewKeyEvent false
                when (event.type) {
                    KeyEventType.KeyUp -> {
                        val eat = eatBackUp
                        eatBackUp = false
                        eat
                    }
                    KeyEventType.KeyDown -> {
                        val downTime = event.nativeKeyEvent.downTime
                        // 长按返回的连发与上一次是同一次按下（downTime 相同），不当作双击的第二下。
                        if (downTime == lastBackDownTime) return@onPreviewKeyEvent false
                        lastBackDownTime = downTime
                        val now = android.os.SystemClock.uptimeMillis()
                        if (lastBackAt != 0L && now - lastBackAt <= DoubleBackMs) {
                            lastBackAt = 0L
                            eatBackUp = true
                            vm.jumpToTopNav()
                            true
                        } else {
                            lastBackAt = now
                            false
                        }
                    }
                    else -> false
                }
            }
    ) {
    // 播放页自己处理分层返回（控制条 → 封面流 → 关闭），这里只在播放页没打开时消费 BACK。
    // 登录页自己处理返回（从设置进来要回设置页），所以这里把它排除。
    BackHandler(
        enabled = !vm.booting && vm.loggedIn && !vm.openPlayer &&
            vm.overlay !is Overlay.Login && vm.updateState == null,
    ) {
        // 详情页退一级（资料库 → 专辑 → 歌手 …），根级页才回首页；见 AppViewModel.back()。
        when {
            vm.overlay != null -> vm.back()
            vm.home != null && vm.dialog == null -> {
                val now = android.os.SystemClock.uptimeMillis()
                if (isHomeExitBack(now, lastHomeBackAt)) {
                    lastHomeBackAt = 0L
                    // 明确退出时把播放停掉，避免 Activity 结束但 ExoPlayer 还在后台出声。
                    vm.player.player.stop()
                    activity?.finishAndRemoveTask()
                } else {
                    lastHomeBackAt = now
                    Toast.makeText(context, HOME_EXIT_TOAST, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    when {
        vm.booting -> Splash()
        !vm.loggedIn -> LoginRoute(vm, fromSettings = false)
        vm.home == null && vm.bootError != null -> HomeLoadError(vm.bootError!!, vm::retryHome)
        vm.home == null -> LoadingHome()
        else -> {
            Box(Modifier.fillMaxSize().background(Palette.Bg)) {
                // 封面加载期间持续请求帧，避免电视不重绘导致封面「不出来」（见 KeepFramesWhileCoversLoading）。
                cn.fnnas.fnmusictv.data.KeepFramesWhileCoversLoading(alsoWhile = vm.player.isPlaying)
                // 单屏切换：播放页打开时，下层页面整体退出组合树——与回声台一致，
                // 同一时刻只有一个页面持有焦点节点，方向键不会串到被覆盖的页面（旧 ISSUE-01）。
                val playerOpen = vm.openPlayer && vm.player.current != null
                if (!playerOpen) {
                    if (vm.overlay == null) HomeScreen(vm)
                }

                if (!playerOpen) {
                    when (val overlay = vm.overlay) {
                    null -> Unit
                    is Overlay.Album -> AlbumScreen(
                        album = vm.albumDetail?.album,
                        tracks = vm.albumDetail?.tracks.orEmpty(),
                        currentTrackGuid = vm.player.current?.guid,
                        moreAlbums = vm.albumDetail?.album?.let { current ->
                            vm.libraryAlbums.filter { other ->
                                other.guid != current.guid &&
                                    other.artists.any { ar -> current.artists.any { it.guid == ar.guid } }
                            }
                        }.orEmpty(),
                        onOpenAlbum = { vm.openAlbum(it.guid) },
                        onPlay = { index ->
                            vm.albumDetail?.tracks?.takeIf { it.isNotEmpty() }?.let {
                                vm.play(it, index, title = vm.albumDetail?.album?.name)
                            }
                        },
                        onShuffle = {
                            val tracks = vm.albumDetail?.tracks.orEmpty()
                            if (tracks.isNotEmpty()) {
                                // 2026-12-30：统一成「随机播放模式」——当前曲（若属于本专辑）固定第 1 位，
                                // 其余打乱；切回列表循环 / 单曲循环时恢复专辑原顺序。
                                val currentGuid = vm.player.current?.guid
                                val start = tracks.indexOfFirst { it.guid == currentGuid }.takeIf { it >= 0 } ?: 0
                                vm.player.playQueue(
                                    tracks,
                                    start,
                                    title = vm.albumDetail?.album?.name,
                                    mode = PlayMode.Shuffle,
                                )
                            }
                        },
                        onArtistClick = { vm.openArtist(it) },
                        onMore = { vm.albumDetail?.album?.let { album -> vm.showAlbumMenu(album, vm.albumDetail?.tracks.orEmpty()) } },
                    )

                    is Overlay.Artist -> {
                        val detail = vm.artistDetail
                        val artist = detail?.artist
                        val albums = detail?.albums.orEmpty()
                        val rawTracks = detail?.tracks.orEmpty()
                        // 「歌曲排行」按播放计数快照排序（冷启动时拉一次，见 AppViewModel.refreshPlayCounts）；
                        // 进入歌手页不再发网络请求，快照 / 曲目后到时会自动重组。
                        val rankedTracks = remember(rawTracks, vm.playCounts) { vm.artistRankedTracks(rawTracks) }
                        // 「代表专辑」：陶喆固定《黑色柳丁》《I'm O.K.》；其它歌手 = 带 Apple Music 编辑手记的专辑
                        // （哈希固定取两张）；介绍数据后到也没关系，会自动重组。
                        val featured = remember(artist, albums, vm.intros) { vm.featuredAlbums(artist, albums) }
                        val featuredIntros = remember(featured, vm.intros) { featured.map { vm.introOf(it) } }
                        ArtistScreen(
                            artist = artist,
                            albums = albums,
                            topAlbums = featured,
                            topAlbumIntros = featuredIntros,
                            tracks = rankedTracks,
                            onPlayAll = { index ->
                                if (rankedTracks.isNotEmpty()) vm.play(rankedTracks, index)
                            },
                            onOpenAlbum = { vm.openAlbum(it.guid) },
                        )
                    }

                    is Overlay.Playlist -> PlaylistScreen(
                        playlist = vm.playlistDetail?.playlist,
                        tracks = vm.playlistDetail?.tracks.orEmpty(),
                        onPlay = { index ->
                            vm.playlistDetail?.tracks?.takeIf { it.isNotEmpty() }?.let {
                                vm.play(it, index, title = vm.playlistDetail?.playlist?.name)
                            }
                        },
                        onMore = { vm.playlistDetail?.playlist?.let { vm.showPlaylistMenu(it) } },
                        onRemove = { track ->
                            vm.playlistDetail?.playlist?.let { vm.removeFromPlaylist(it.guid, track) }
                        },
                    )

                    Overlay.Queue -> cn.fnnas.fnmusictv.ui.screens.QueueScreen(
                        queue = vm.player.queue,
                        currentIndex = vm.player.index,
                        onSelect = { index ->
                            vm.player.playQueue(vm.player.queue, index, title = vm.player.queueTitle)
                        },
                    )

                    Overlay.Library -> PageWithNav(vm, cn.fnnas.fnmusictv.ui.components.NavTarget.Library) {
                        LibraryScreen(vm)
                    }

                    Overlay.NewReleases -> PageWithNav(vm, cn.fnnas.fnmusictv.ui.components.NavTarget.New) {
                        NewScreen(vm)
                    }

                    Overlay.Search -> PageWithNav(vm, cn.fnnas.fnmusictv.ui.components.NavTarget.Search) {
                        SearchScreen(vm)
                    }

                    Overlay.Settings -> PageWithNav(vm, cn.fnnas.fnmusictv.ui.components.NavTarget.Settings) {
                        SettingsScreen(vm)
                    }

                    Overlay.Login -> LoginRoute(vm, fromSettings = true)

                    // 没有歌曲播放时「正在播放」是空态页（按参考图：占位板 + 音符）；
                    // 有歌的情况在 AppViewModel.selectNav 里已经直接打开全屏播放页。
                    Overlay.NowPlaying -> PageWithNav(vm, cn.fnnas.fnmusictv.ui.components.NavTarget.NowPlaying) {
                        NowPlayingEmptyScreen()
                    }
                }
                }

                // 2026-12-24：不再用 AnimatedVisibility(fadeIn) 淡入播放页。
                // 下层页面在 playerOpen=true 的同一帧就退出组合树，淡入从 alpha 0 开始，
                // 中间会露出 root 的 Palette.Bg（实测约 0.7s 纯 #272727 + 0.5s 淡入）；
                // 直接瞬间切换：首帧就是完整播放页，之前的一帧是旧页面，不再出现全屏底色遮罩。
                if (playerOpen) {
                    val current = vm.player.current
                    PlayerScreen(
                        state = cn.fnnas.fnmusictv.ui.screens.PlayerUiState(
                            track = current,
                            lyrics = vm.lyrics,
                            lyricsLoading = vm.lyricsLoading,
                            queue = vm.player.queue,
                            queueIndex = vm.player.index,
                            queueTitle = vm.player.queueTitle,
                            positionMs = { vm.player.positionMs },
                            durationMs = vm.player.durationMs,
                            isPlaying = vm.player.isPlaying,
                            playMode = vm.player.playMode,
                            gainLevel = vm.gainLevel,
                            showTranslation = vm.showTranslation,
                            showLyrics = vm.showLyrics,
                            favoriteToast = vm.favoriteToast,
                        ),
                        // 44.67：正常进入播放页默认隐藏底部控制栏（即使进入时已暂停），任意键先唤出并消费该键。
                        chromeInitiallyVisible = false,
                        // 简介信息卡 → 专辑 / 艺人页 → 返回：首帧就显示信息卡，焦点落回刚才点的那颗按钮；
                        // 播放页进入后消费一次恢复状态（置空），之后正常进播放页不再显示信息卡。
                        infoInitiallyVisible = vm.playerInfoRestore != null,
                        infoInitialFocus = vm.playerInfoRestore?.focus,
                        onInfoRestoreConsumed = { vm.playerInfoRestore = null },
                        callbacks = cn.fnnas.fnmusictv.ui.screens.PlayerCallbacks(
                            onToggle = { vm.player.toggle() },
                            onNext = { vm.player.next() },
                            onPrevious = { vm.player.previous() },
                            onSeekBy = { vm.seekBy(it) },
                            onSeekTo = { vm.seekTo(it) },
                            onSelectPlayMode = { mode -> vm.player.setPlayMode(mode) },
                            onToggleFavorite = {
                                current?.let { track ->
                                    vm.toggleFavorite(track)
                                }
                            },
                            onDismissFavoriteToast = { vm.dismissFavoriteToast() },
                            onSelectQueueIndex = { index -> vm.player.playAt(index) },
                            onGainStep = { delta -> vm.stepGainLevel(delta) },
                            onGainPreview = { level -> vm.previewGainLevel(level) },
                            onGainCommit = { vm.commitGainLevel() },
                            onToggleTranslation = { vm.toggleTranslation() },
                            onToggleLyrics = { vm.toggleLyrics() },
                            onMore = {
                                vm.dialog = DialogState.Menu(
                                    "播放选项",
                                    listOf(
                                        MenuItem("添加到歌单") {
                                            if (current != null) vm.showAddToPlaylist(listOf(current.guid))
                                        },
                                        MenuItem("查看歌手") {
                                            current?.artists?.firstOrNull()?.let { vm.openArtist(it.guid) }
                                        },
                                    ),
                                )
                            },
                            onClose = { vm.openPlayer = false },
                            // 简介信息卡「前往专辑」/「前往艺人页面」：取当前播放曲的专辑 / 第一位艺人 guid
                            // （空 guid 时 openXxxFromInfo 自己 no-op；按钮不可用时不会触发）。
                            onOpenInfoAlbum = {
                                vm.player.current?.album?.guid?.let { vm.openAlbumFromInfo(it) }
                            },
                            onOpenInfoArtist = {
                                vm.player.current?.artists?.firstOrNull()?.guid?.let { vm.openArtistFromInfo(it) }
                            },
                        ),
                    )
                }

                DialogHost(
                    state = vm.dialog,
                    onDismiss = { vm.dialog = null },
                    onCreatePlaylist = { vm.showCreatePlaylist() },
                    onPickPlaylist = { playlist ->
                        vm.dialog = null
                        vm.addToPlaylist(playlist.guid)
                    },
                )

                // 2026-12-20 对齐 Xbox：从列表点开专辑时，先全屏铺实心主题色 + 居中专辑名，详情就绪后切入
                //（盖在页面 / 播放页 / 弹窗之上、toast 之下，加载失败提示不会被盖住）。
                AlbumSplash(vm)
                // 2026-12-31：进入歌手页时先全屏取色 + 居中歌手名，详情就绪后淡出；
                // 盖在页面 / 播放页 / 弹窗之上、toast 之下（与 AlbumSplash 同层、在其后）。
                ArtistSplash(vm)

                // 2026-12-31 设置页「检查更新」：GitHub Release → 下载校验 → 系统安装器。
                // 盖在页面 / 弹窗 / 过渡页之上、toast 之下；弹窗自带 BackHandler 与焦点管理。
                vm.updateState?.let { state ->
                    UpdateDialog(
                        state = state,
                        onDismiss = { vm.updater.dismiss() },
                        onRetry = { vm.updater.retry() },
                        onStartDownload = { vm.updater.startDownload() },
                        onCancelDownload = { vm.updater.cancelDownload() },
                        onInstall = { vm.updater.install() },
                        onOpenPermissionSettings = { vm.updater.install() },
                        onResume = { vm.updater.onResume() },
                    )
                }

                vm.toast?.let { message ->
                    LaunchedEffect(message) {
                        kotlinx.coroutines.delay(2200)
                        vm.toast = null
                    }
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 56.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xE6EDEDED))
                            .padding(horizontal = 30.dp, vertical = 14.dp)
                    ) {
                        StretchedText(
                            message,
                            style = TextStyle(fontFamily = SfProFontFamily, fontSize = 24.sp, color = Color(0xFF161616)),
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun LoginRoute(vm: AppViewModel, fromSettings: Boolean) {
    // 初始表单只在本次进入登录页时读一次：登录失败重试时保留用户已改的内容。
    val initial = androidx.compose.runtime.remember { vm.loginFormState() }
    LoginScreen(
        initial = initial,
        busy = vm.loginBusy,
        error = vm.loginError,
        onSubmit = { vm.submitLogin(it) },
        onBack = if (fromSettings) ({ vm.closeLogin() }) else null,
        onClearHistory = { vm.clearLoginHistory() },
    )
}

@Composable
private fun Splash() {
    Box(Modifier.fillMaxSize().background(Palette.BgDeep), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.splash_image),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun LoadingHome() {
    Box(Modifier.fillMaxSize().background(Palette.BgDeep), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            StretchedText(
                "飞牛音乐",
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 56.sp, color = Palette.TextPrimary, fontWeight = FontWeight.SemiBold),
            )
            StretchedText(
                "正在载入曲库…",
                modifier = Modifier.padding(top = 18.dp),
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 26.sp, color = Palette.TextSecondary),
            )
        }
    }
}

@Composable
private fun HomeLoadError(message: String, retry: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Palette.Bg), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            StretchedText(
                "曲库载入失败",
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 40.sp, color = Palette.TextPrimary, fontWeight = FontWeight.SemiBold),
            )
            StretchedText(
                message,
                modifier = Modifier.padding(top = 16.dp, bottom = 36.dp),
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 24.sp, color = Palette.TextSecondary),
            )
            FnButton(label = "重试", onClick = retry)
        }
    }
}

@Composable
private fun BootError(message: String, retry: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Palette.Bg), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            StretchedText(
                "无法连接飞牛音乐",
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 40.sp, color = Palette.TextPrimary, fontWeight = FontWeight.SemiBold),
            )
            StretchedText(
                message,
                modifier = Modifier.padding(top = 16.dp, bottom = 40.dp),
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 24.sp, color = Palette.TextSecondary),
            )
            FnButton(label = "重试", onClick = retry)
        }
    }
}
