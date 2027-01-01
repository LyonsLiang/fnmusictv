package cn.fnnas.fnmusictv.ui

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.util.DisplayMetrics
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import cn.fnnas.fnmusictv.data.Artist
import cn.fnnas.fnmusictv.data.LyricLine
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.data.UpdateRelease
import cn.fnnas.fnmusictv.player.PlayMode
import cn.fnnas.fnmusictv.ui.components.NavTarget
import cn.fnnas.fnmusictv.ui.player.FavoriteToast
import cn.fnnas.fnmusictv.ui.player.FavoriteToastKind
import cn.fnnas.fnmusictv.ui.player.PlayerControlPreviewFocus
import cn.fnnas.fnmusictv.ui.player.PlayerInfoTarget
import cn.fnnas.fnmusictv.ui.screens.AlbumPreviewFocus
import cn.fnnas.fnmusictv.ui.screens.AlbumScreen
import cn.fnnas.fnmusictv.ui.screens.ArtistScreen
import cn.fnnas.fnmusictv.ui.screens.HomeCallbacks
import cn.fnnas.fnmusictv.ui.screens.HomeContent
import cn.fnnas.fnmusictv.ui.screens.PlayerCallbacks
import cn.fnnas.fnmusictv.ui.screens.PlayerScreen
import cn.fnnas.fnmusictv.ui.screens.PlayerUiState
import cn.fnnas.fnmusictv.ui.theme.Palette

/** 2026-12-31 简介信息卡预览曲：原来你什么都不要 / 张惠妹 / 4:48 / 无封面（走占位封面）。 */
private fun infoPreviewTrack(): Track = MockData.referenceTrack.copy(
    title = "原来你什么都不要",
    artists = listOf(Artist(guid = "a-info", name = "张惠妹", coverId = null)),
    durationMs = 288_000L,
    coverId = null,
)

/** 更新弹窗预览用的假 Release：v0.1.3、真实感中文 Markdown 说明、大小约 25.5 MB（不联网）。 */
private fun updatePreviewRelease(): UpdateRelease = UpdateRelease(
    tagName = "v0.1.3",
    versionName = "0.1.3",
    title = "飞牛音乐 TV v0.1.3",
    notes = """
        ## 本次更新
        - **播放页**：修复长句歌词在部分歌曲上被截断的问题
        - **资料库**：专辑列表滚动更顺滑，封面加载更快
        - **设置**：新增「检查更新」入口，可直接从 GitHub 下载新版本
        - 修复若干已知问题，优化整体稳定性
        > 更新前请保持网络连接，下载完成后按提示安装即可。
    """.trimIndent(),
    releaseUrl = "https://github.com/LyonsLiang/fnmusictv/releases/tag/v0.1.3",
    assetName = "fnmusictv-0.1.3-release.apk",
    assetUrl = "https://github.com/LyonsLiang/fnmusictv/releases/download/v0.1.3/fnmusictv-0.1.3-release.apk",
    assetSize = 26_738_688L,
    assetSha256 = "sha256:3f7c2a1b9d4e5f60718293a4b5c6d7e8f90123456789abcdef0123456789abcd",
)

/** 仅 debug 包：更新弹窗预览，回调全部 no-op，不触碰网络 / 文件。 */
@Composable
private fun UpdatePreview(state: UpdateUiState) {
    UpdateDialog(
        state = state,
        onDismiss = {},
        onRetry = {},
        onStartDownload = {},
        onCancelDownload = {},
        onInstall = {},
        onOpenPermissionSettings = {},
        onResume = {},
    )
}

/** 仅 debug 包：按 intent extra 渲染指定页面，用于离线截图比对。 */
class PreviewActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        // 与 MainActivity 相同的 1dp = 1px 基准，否则真机预览会按系统 density 放大一倍。
        val cfg = Configuration(newBase.resources.configuration)
        cfg.densityDpi = DisplayMetrics.DENSITY_MEDIUM
        cfg.fontScale = 1f
        super.attachBaseContext(newBase.createConfigurationContext(cfg))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 真机预览时复用已登录的会话，让封面 / 歌词走真实 NAS（Robolectric 里没有 token，会走占位）。
        runCatching {
            cn.fnnas.fnmusictv.data.FnSession.baseUrl =
                cn.fnnas.fnmusictv.data.FnApi.normalizeBase(cn.fnnas.fnmusictv.data.Prefs.server)
            cn.fnnas.fnmusictv.data.FnSession.token = cn.fnnas.fnmusictv.data.Prefs.token
        }
        val screen = intent?.getStringExtra("screen") ?: "home"
        setContent {
            Box(Modifier.fillMaxSize().background(Palette.Bg)) {
                when (screen) {
                    "album" -> {
                        val album = MockData.home.recentAlbums.first()
                        AlbumScreen(
                            album = album,
                            tracks = MockData.tracks,
                            onPlay = {},
                            onShuffle = {},
                            onArtistClick = {},
                        )
                    }

                    // 2026-12-31 焦点底部阴影：专辑页播放胶囊 / 圆钮聚焦终态（Robolectric 持焦不可靠，预览强制）。
                    "albumfocusplay" -> {
                        val album = MockData.home.recentAlbums.first()
                        AlbumScreen(
                            album = album,
                            tracks = MockData.tracks,
                            onPlay = {},
                            onShuffle = {},
                            onArtistClick = {},
                            previewFocus = AlbumPreviewFocus.Play,
                        )
                    }

                    "albumfocusshuffle" -> {
                        val album = MockData.home.recentAlbums.first()
                        AlbumScreen(
                            album = album,
                            tracks = MockData.tracks,
                            onPlay = {},
                            onShuffle = {},
                            onArtistClick = {},
                            previewFocus = AlbumPreviewFocus.Shuffle,
                        )
                    }

                    // 专辑详情页当前播放行：序号位显示 3 根波形（用于核对单条宽度/间隔）。
                    "albumcurrent" -> {
                        val album = MockData.home.recentAlbums.first()
                        AlbumScreen(
                            album = album,
                            tracks = MockData.tracks,
                            currentTrackGuid = MockData.tracks.getOrNull(1)?.guid,
                            onPlay = {},
                            onShuffle = {},
                            onArtistClick = {},
                        )
                    }

                    "player" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 1,
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = true,
                            playMode = PlayMode.ListLoop,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                    )

                    "playerref" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.referenceTrack,
                            lyrics = MockData.referenceLyrics,
                            queue = MockData.tracks,
                            queueIndex = 2,
                            positionMs = { 3_000L },
                            durationMs = 228_000,
                            isPlaying = true,
                            playMode = PlayMode.ListLoop,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                    )

                    // 2026-12-31 简介信息卡（参考图 default / clicked）：播放页 + 信息卡打开 + 专辑聚焦。
                    // 曲目：原来你什么都不要 / 张惠妹 / 4:48 / 无封面；歌词沿用参考歌词。
                    "playerinfo" -> PlayerScreen(
                        state = PlayerUiState(
                            track = infoPreviewTrack(),
                            lyrics = MockData.referenceLyrics,
                            queue = MockData.tracks,
                            queueIndex = 2,
                            positionMs = { 3_000L },
                            durationMs = 288_000L,
                            isPlaying = true,
                            playMode = PlayMode.ListLoop,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        chromeInitiallyVisible = true,
                        infoInitiallyVisible = true,
                        infoInitialFocus = PlayerInfoTarget.Album,
                        infoPreviewFocus = PlayerInfoTarget.Album,
                    )

                    // 同上，艺人按钮聚焦（参考图 clicked）。初始焦点也指向艺人，避免真机预览时
                    // 逻辑焦点在专辑、视觉聚焦在艺人（两处同时高亮）。
                    "playerinfoartist" -> PlayerScreen(
                        state = PlayerUiState(
                            track = infoPreviewTrack(),
                            lyrics = MockData.referenceLyrics,
                            queue = MockData.tracks,
                            queueIndex = 2,
                            positionMs = { 3_000L },
                            durationMs = 288_000L,
                            isPlaying = true,
                            playMode = PlayMode.ListLoop,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        chromeInitiallyVisible = true,
                        infoInitiallyVisible = true,
                        infoInitialFocus = PlayerInfoTarget.Artist,
                        infoPreviewFocus = PlayerInfoTarget.Artist,
                    )

                    // 信息卡：无专辑、无艺人 → 两颗按钮灰掉不可选，卡片仍弹出（只显示信息，Back 可关）。
                    "playerinfodisabled" -> PlayerScreen(
                        state = PlayerUiState(
                            track = infoPreviewTrack().copy(album = null, artists = emptyList()),
                            lyrics = MockData.referenceLyrics,
                            queue = MockData.tracks,
                            queueIndex = 2,
                            positionMs = { 3_000L },
                            durationMs = 288_000L,
                            isPlaying = true,
                            playMode = PlayMode.ListLoop,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        chromeInitiallyVisible = true,
                        infoInitiallyVisible = true,
                        infoInitialFocus = null,
                        infoPreviewFocus = null,
                    )

                    "playerchrome" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 1,
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = false,
                            playMode = PlayMode.ListLoop,
                            gainLevel = 6,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        chromeInitiallyVisible = true,
                    )

                    // 2026-12-31 焦点底部阴影：播放页控制栏圆钮 / 歌词 tab / 增益展开态聚焦终态（预览强制）。
                    "playerfocustranslation" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 1,
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = false,
                            playMode = PlayMode.ListLoop,
                            gainLevel = 6,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        chromeInitiallyVisible = true,
                        controlPreviewFocus = PlayerControlPreviewFocus.Translation,
                    )

                    "playerfocuslyrics" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 1,
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = false,
                            playMode = PlayMode.ListLoop,
                            gainLevel = 6,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        chromeInitiallyVisible = true,
                        controlPreviewFocus = PlayerControlPreviewFocus.Lyrics,
                    )

                    "playerfocusgain" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 1,
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = false,
                            playMode = PlayMode.ListLoop,
                            gainLevel = 7,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        chromeInitiallyVisible = true,
                        gainInitiallyExpanded = true,
                        controlPreviewFocus = PlayerControlPreviewFocus.Gain,
                    )

                    // 2026-12-31 焦点底部阴影：增益收起态聚焦终态（预览强制；常驻形态）。
                    "playerfocusgaincollapsed" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 1,
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = false,
                            playMode = PlayMode.ListLoop,
                            gainLevel = 6,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        chromeInitiallyVisible = true,
                        controlPreviewFocus = PlayerControlPreviewFocus.Gain,
                    )

                    // 2026-12-31 焦点底部阴影：简介胶囊聚焦终态（预览强制）。
                    "playerfocusintro" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 1,
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = false,
                            playMode = PlayMode.ListLoop,
                            gainLevel = 6,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        chromeInitiallyVisible = true,
                        controlPreviewFocus = PlayerControlPreviewFocus.Intro,
                    )

                    // 音频增益胶囊展开态截图：0 / 7 / 20 档，整根 234 高胶囊都是填充范围。
                    "playergain0" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 1,
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = false,
                            playMode = PlayMode.ListLoop,
                            gainLevel = 0,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        chromeInitiallyVisible = true,
                        gainInitiallyExpanded = true,
                    )

                    "playergain7" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 1,
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = false,
                            playMode = PlayMode.ListLoop,
                            gainLevel = 7,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        chromeInitiallyVisible = true,
                        gainInitiallyExpanded = true,
                    )

                    "playergain20" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 1,
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = false,
                            playMode = PlayMode.ListLoop,
                            gainLevel = 20,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        chromeInitiallyVisible = true,
                        gainInitiallyExpanded = true,
                    )

                    // 歌词关闭：右侧歌词隐藏，左列（封面+歌名/歌手/波形）整体水平移到屏幕中线。
                    "playerlyricsoff" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 1,
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = false,
                            playMode = PlayMode.ListLoop,
                            showLyrics = false,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        chromeInitiallyVisible = true,
                    )

                    "playerqueue" -> {
                        val progress = { 1f }
                        androidx.compose.foundation.layout.Box(
                            androidx.compose.ui.Modifier
                                .fillMaxSize()
                                .background(cn.fnnas.fnmusictv.ui.player.PlayerColors.Background)
                        ) {
                            cn.fnnas.fnmusictv.ui.player.PlayerCoverFlow(
                                queue = MockData.tracks,
                                browseIndex = 2,
                                currentIndex = 2,
                                isPlaying = true,
                                queueTitle = "为你精选",
                                slideOrigin = null,
                                enterProgress = progress,
                                otherCoversProgress = progress,
                                otherCoversSettled = true,
                                labelProgress = progress,
                                labelSettled = true,
                                focusRequester = androidx.compose.runtime.remember {
                                    androidx.compose.ui.focus.FocusRequester()
                                },
                                snapScroll = false,
                                onMove = {},
                                onConfirm = {},
                                onBack = {},
                            )
                        }
                    }

                    // 2026-12-30：播放模式圆钮（随机 / 列表循环 / 单曲循环）。
                    "playershuffle" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 1,
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = false,
                            playMode = PlayMode.Shuffle,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                    )

                    "playersingle" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 1,
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = false,
                            playMode = PlayMode.SingleLoop,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                    )

                    // 队列页（控制栏显示，焦点在队列按钮；翻译渐隐）。
                    "playerqueuebar" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.getOrNull(2),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 2,
                            queueTitle = "为你精选",
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = true,
                            playMode = PlayMode.ListLoop,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        queueInitiallyVisible = true,
                    )

                    // 2026-12-31 焦点底部阴影：队列页控制栏「队列」tab 聚焦终态（预览强制）。
                    "playerqueuefocus" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.getOrNull(2),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 2,
                            queueTitle = "为你精选",
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = true,
                            playMode = PlayMode.ListLoop,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        queueInitiallyVisible = true,
                        controlPreviewFocus = PlayerControlPreviewFocus.Queue,
                    )

                    // 队列页（控制栏隐藏，焦点在当前曲封面）。
                    "playerqueuebarhidden" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.getOrNull(2),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 2,
                            queueTitle = "为你精选",
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = true,
                            playMode = PlayMode.ListLoop,
                        ),
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        chromeInitiallyVisible = false,
                        queueInitiallyVisible = true,
                    )

                    // 队列页（随机播放：当前曲固定第 1 位 + 其余打乱后的顺序）。
                    "playerqueueshuffle" -> {
                        val queue = if (MockData.tracks.size > 1) {
                            listOf(MockData.tracks[2]) +
                                MockData.tracks.filterIndexed { i, _ -> i != 2 }.reversed()
                        } else {
                            MockData.tracks
                        }
                        PlayerScreen(
                            state = PlayerUiState(
                                track = queue.firstOrNull(),
                                lyrics = MockData.lyrics,
                                queue = queue,
                                queueIndex = 0,
                                queueTitle = "为你精选",
                                positionMs = { 98_000L },
                                durationMs = 245_000,
                                isPlaying = true,
                                playMode = PlayMode.Shuffle,
                            ),
                            callbacks = PlayerCallbacks(
                                onToggle = {},
                                onNext = {},
                                onPrevious = {},
                                onSeekBy = {},
                                onSeekTo = {},
                                onSelectPlayMode = {},
                                onToggleFavorite = {},
                                onSelectQueueIndex = {},
                            ),
                            queueInitiallyVisible = true,
                        )
                    }

                    // 2026-12-30 右上角收藏提示（成功 / 取消成功 / 失败），用于离线截图和真机目视。
                    "playerfavoritetoast" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 0,
                            positionMs = { 21_000L },
                            durationMs = 245_000,
                            isPlaying = true,
                            favoriteToast = FavoriteToast(FavoriteToastKind.Added, 1),
                        ),
                        favoriteToastAutoHide = false,
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                    )

                    "playerfavoriteremoved" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.getOrNull(4) ?: MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 4,
                            positionMs = { 28_000L },
                            durationMs = 245_000,
                            isPlaying = true,
                            favoriteToast = FavoriteToast(FavoriteToastKind.Removed, 2),
                        ),
                        favoriteToastAutoHide = false,
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                    )

                    "playerfavoritefailed" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.first(),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 0,
                            positionMs = { 21_000L },
                            durationMs = 245_000,
                            isPlaying = true,
                            favoriteToast = FavoriteToast(FavoriteToastKind.Failed, 3),
                        ),
                        favoriteToastAutoHide = false,
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                    )

                    "playerqueuetoast" -> PlayerScreen(
                        state = PlayerUiState(
                            track = MockData.tracks.getOrNull(2),
                            lyrics = MockData.lyrics,
                            queue = MockData.tracks,
                            queueIndex = 2,
                            queueTitle = "为你精选",
                            positionMs = { 98_000L },
                            durationMs = 245_000,
                            isPlaying = true,
                            favoriteToast = FavoriteToast(FavoriteToastKind.Added, 4),
                        ),
                        favoriteToastAutoHide = false,
                        callbacks = PlayerCallbacks(
                            onToggle = {},
                            onNext = {},
                            onPrevious = {},
                            onSeekBy = {},
                            onSeekTo = {},
                            onSelectPlayMode = {},
                            onToggleFavorite = {},
                            onSelectQueueIndex = {},
                        ),
                        queueInitiallyVisible = true,
                    )

                    "login" -> cn.fnnas.fnmusictv.ui.screens.LoginScreen(
                        initial = cn.fnnas.fnmusictv.ui.screens.LoginFormState(
                            server = "192.168.1.100:5666",
                            username = "admin",
                            hasSavedPassword = true,
                            remember = true,
                            useHttps = false,
                            history = listOf(
                                cn.fnnas.fnmusictv.ui.screens.LoginHistoryEntry(
                                    "192.168.1.100:5666",
                                    "admin",
                                    false,
                                ),
                            ),
                        ),
                        busy = false,
                        error = null,
                        onSubmit = {},
                    )

                    // 与 am素材/登录页/登录页.png 同态：空表单、NAS 地址框聚焦、保持登录已勾选。
                    "loginref" -> cn.fnnas.fnmusictv.ui.screens.LoginScreen(
                        initial = cn.fnnas.fnmusictv.ui.screens.LoginFormState(
                            server = "",
                            username = "",
                            hasSavedPassword = false,
                            remember = true,
                            useHttps = false,
                        ),
                        busy = false,
                        error = null,
                        onSubmit = {},
                    )

                    "artist" -> ArtistScreen(
                        artist = MockData.sampleArtist,
                        albums = MockData.home.recentAlbums,
                        topAlbums = MockData.home.recentAlbums.take(2),
                        tracks = MockData.tracks,
                        onPlayAll = {},
                        onOpenAlbum = {},
                    )

                    "queue" -> cn.fnnas.fnmusictv.ui.screens.QueueScreen(
                        queue = MockData.tracks,
                        currentIndex = 2,
                        onSelect = {},
                    )

                    // 2026-12-31 设置页「检查更新」弹窗：各状态离线预览（假 Release v0.1.3，不联网）。
                    "updateavailable" -> UpdatePreview(
                        UpdateUiState.Available(
                            currentVersion = "0.1.2",
                            release = updatePreviewRelease(),
                        ),
                    )

                    "updatedownloading" -> {
                        val release = updatePreviewRelease()
                        UpdatePreview(
                            UpdateUiState.Downloading(
                                release = release,
                                downloadedBytes = 11_534_336L,
                                totalBytes = release.assetSize,
                            ),
                        )
                    }

                    "updateready" -> UpdatePreview(
                        UpdateUiState.ReadyToInstall(
                            release = updatePreviewRelease(),
                            apk = java.io.File("/data/user/0/cn.fnnas.fnmusictv/cache/updates/fnmusictv-0.1.3-release.apk"),
                            phase = InstallPhase.Ready,
                        ),
                    )

                    "updatepermission" -> UpdatePreview(
                        UpdateUiState.ReadyToInstall(
                            release = updatePreviewRelease(),
                            apk = java.io.File("/data/user/0/cn.fnnas.fnmusictv/cache/updates/fnmusictv-0.1.3-release.apk"),
                            phase = InstallPhase.NeedsPermission,
                        ),
                    )

                    "updateinstaller" -> UpdatePreview(
                        UpdateUiState.ReadyToInstall(
                            release = updatePreviewRelease(),
                            apk = java.io.File("/data/user/0/cn.fnnas.fnmusictv/cache/updates/fnmusictv-0.1.3-release.apk"),
                            phase = InstallPhase.InstallerOpened,
                        ),
                    )

                    "updatefailed" -> UpdatePreview(
                        UpdateUiState.Failed(
                            title = "下载失败",
                            message = "网络连接中断，安装包下载未完成。请检查网络后重试。",
                            retry = UpdateRetry.Download,
                            release = updatePreviewRelease(),
                        ),
                    )

                    "updateuptodate" -> UpdatePreview(
                        UpdateUiState.UpToDate(
                            currentVersion = "0.1.2",
                            latestVersion = "0.1.2",
                        ),
                    )

                    "updatechecking" -> UpdatePreview(UpdateUiState.Checking)

                    "settings" -> {
                        val vm: AppViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                        cn.fnnas.fnmusictv.ui.screens.SettingsScreen(vm)
                    }

                    "library" -> {
                        val vm: AppViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                        var ready by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                        androidx.compose.runtime.LaunchedEffect(Unit) {
                            vm.loadLibrary()
                            var waited = 0
                            while (vm.libraryAlbums.isEmpty() && waited < 60) {
                                kotlinx.coroutines.delay(200)
                                waited++
                            }
                            vm.libraryAlbums.take(12).forEach { album ->
                                cn.fnnas.fnmusictv.data.CoverLoader.load(
                                    cn.fnnas.fnmusictv.data.FnHttp.coverUrl(album.coverId, 600)
                                )
                            }
                            ready = true
                        }
                        if (ready) {
                            PageWithNav(vm, NavTarget.Library) {
                                cn.fnnas.fnmusictv.ui.screens.LibraryScreen(vm)
                            }
                        }
                    }

                    "search" -> {
                        val vm: AppViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                        vm.searchWhenReady("张")
                        PageWithNav(vm, NavTarget.Search) {
                            cn.fnnas.fnmusictv.ui.screens.SearchScreen(vm)
                        }
                    }

                    // 没有歌曲播放时的「正在播放」页：am素材/没有歌曲播放时的“正在播放”页
                    "nowplaying" -> {
                        val vm: AppViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
                        PageWithNav(vm, NavTarget.NowPlaying) {
                            cn.fnnas.fnmusictv.ui.screens.NowPlayingEmptyScreen()
                        }
                    }

                    else -> HomeContent(
                        home = MockData.home,
                        selectedNav = NavTarget.Home,
                        callbacks = HomeCallbacks(
                            onHeroClick = {},
                            onAlbumClick = {},
                            onAlbumPlay = {},
                            onTrackClick = {},
                            onNavSelect = {},
                        ),
                    )
                }
            }
        }
    }
}
