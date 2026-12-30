package cn.fnnas.fnmusictv

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import cn.fnnas.fnmusictv.data.Album
import cn.fnnas.fnmusictv.data.AppContextHolder
import cn.fnnas.fnmusictv.data.FnSession
import cn.fnnas.fnmusictv.data.HomeData
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.HomeReturn
import cn.fnnas.fnmusictv.ui.MockData
import cn.fnnas.fnmusictv.ui.Overlay
import cn.fnnas.fnmusictv.ui.components.NavTarget
import cn.fnnas.fnmusictv.ui.screens.HomeCallbacks
import cn.fnnas.fnmusictv.ui.screens.HomeContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration
import java.util.concurrent.atomic.AtomicInteger

/**
 * 44.68 首页卡片焦点还原（44.68 补充：返回首帧直达卡片）：从首页点开卡片后返回首页，
 * 焦点回到刚才那张卡、页面与横向行停在离开时的位置，而不是顶栏「主页」。
 *
 * 可离线验证的部分：
 *  - 点 hero / 最近播放 / 最新发行 / 喜爱歌曲曲目卡时，先上报 `HomeReturn`（focusKey + 当前页面纵向与
 *    四条横向行的滚动位置），再调原有回调；
 *  - `HomeContent` 用 `restoreHome` 的滚动快照初始化 `rememberScrollState`：首帧页面/行就停在快照位置，
 *    点击卡片时读回同样的滚动值；
 *  - `HomeContent` 带 `restoreHome` 进场时，处理完（成功还原 / 卡已不在首页数据 / 回退顶栏）会消费该快照，
 *    且不会重复消费；冷启动（restoreHome=null）不会消费；
 *  - AppViewModel 契约：`open`、`play`、`openAlbum`、`openArtist`、`closeOverlay` 保留 `homeReturn`；
 *    `goHomeByNav`（顶栏「主页」入口）、`selectNav`、`jumpToTopNav` 清掉它。
 *
 * Robolectric 限制（同 ArtistPageLayoutTest / PlayerModesUiTest 的实测记录）：首页卡片是 clickable-only，
 * `FocusRequester.requestFocus()` 返回 false，无法观察「焦点真的落在卡片上」「焦点回卡后 focusSection/revealCard
 * 是否再滚」以及顶栏白色入场气泡是否真的没闪。这些以真机遥控器验收为准：
 *   1) 点「为你精选」hero → 播放页 → 返回首页：第一帧就在原位置、无顶栏白气泡闪、焦点回到第一张 hero 卡；
 *   2) 点「最近播放」/「最新发行」/「喜爱歌曲」里非首张卡 → 详情/播放 → 返回：第一帧就停在离开时的纵向和横向位置，
 *      焦点回原卡、顶栏不闪「主页」气泡；按方向键切卡时滚动手感与原来一致；
 *   3) 顶栏切到资料库/新发现等页，再点顶栏「主页」回首页：焦点落顶栏「主页」并出现气泡，不还原卡片；
 *   4) 返回键 / 关闭播放页 / 详情返回仍还原卡片（含 hero 的「最近播放 / 最新发行」根页 Back 返回）；
 *   5) 卡片已不在首页数据 / 双击返回落顶栏 / 退出重登后：回首页焦点在顶栏「主页」；首次冷启动仍聚焦顶栏。
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class HomeFocusReturnTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val recentAlbum = album("recent-1", "最近播放测试专辑")
    private val newAlbum = album("new-1", "最新发行测试专辑")
    private val favoriteTrack = track("favorite-1", "喜爱歌曲测试曲目", recentAlbum)

    private val testHome = MockData.home.copy(
        recentAlbums = listOf(recentAlbum),
        newAlbums = listOf(newAlbum),
        favorites = listOf(favoriteTrack),
        allTracks = listOf(favoriteTrack),
    )

    // ── 1) 点卡片上报 HomeReturn（focusKey + 滚动快照，在原有回调之前） ─────────────────────────

    @Test
    fun clickingHeroCardReportsHomeReturnBeforeOriginalCallback() {
        val events = mutableListOf<String>()
        val returns = mutableListOf<HomeReturn>()
        mount(events = events, returns = returns)

        // 专属精选推荐第一张（testTag 由 HeroCardView 提供）。
        rule.onNodeWithTag("hero-0").performClick()
        advance(60)

        assertEquals(listOf("activated:hero:picks", "heroClick:0"), events)
        assertEquals(HomeReturn(focusKey = "hero:picks"), returns.single())
    }

    @Test
    fun clickingRecentAlbumCardReportsHomeReturnBeforeOriginalCallback() {
        val events = mutableListOf<String>()
        val returns = mutableListOf<HomeReturn>()
        // 单独只留「最近播放」一张卡，卡片在首屏可见（Robolectric 下滚动后的卡片 performClick 点不到，
        // 点按语义用 OnClick 验证过；这里直接用可见卡片走真实 performClick）。
        mount(events = events, returns = returns, home = homeWith(recent = listOf(recentAlbum)))
        rule.onNodeWithText("最近播放测试专辑").performClick()
        advance(60)

        assertEquals(listOf("activated:recent:recent-1", "albumClick:recent-1"), events)
        assertEquals(HomeReturn(focusKey = "recent:recent-1"), returns.single())
    }

    @Test
    fun clickingNewAlbumCardReportsHomeReturnBeforeOriginalCallback() {
        val events = mutableListOf<String>()
        val returns = mutableListOf<HomeReturn>()
        mount(events = events, returns = returns, home = homeWith(new = listOf(newAlbum)))
        rule.onNodeWithText("最新发行测试专辑").performClick()
        advance(60)

        assertEquals(listOf("activated:new:new-1", "albumClick:new-1"), events)
        assertEquals(HomeReturn(focusKey = "new:new-1"), returns.single())
    }

    @Test
    fun clickingFavoriteTrackCardReportsHomeReturnBeforeOriginalCallback() {
        val events = mutableListOf<String>()
        val returns = mutableListOf<HomeReturn>()
        mount(events = events, returns = returns, home = homeWith(favorites = listOf(favoriteTrack)))
        rule.onNodeWithText("喜爱歌曲测试曲目").performClick()
        advance(60)

        assertEquals(listOf("activated:favorite:favorite-1", "trackClick:favorite-1"), events)
        assertEquals(HomeReturn(focusKey = "favorite:favorite-1"), returns.single())
    }

    // ── 2) 滚动快照：首帧用 restoreHome 的 initial 值，点卡时把当前滚动值带上 ────────────────────

    @Test
    fun restoreHomeScrollValuesAreAppliedAndCapturedOnCardClick() {
        val restored = HomeReturn(
            focusKey = "hero:gone",
            pageScroll = 300,
            heroScroll = 100,
            recentScroll = 360,
            newScroll = 180,
            favoriteScroll = 90,
        )
        val events = mutableListOf<String>()
        val returns = mutableListOf<HomeReturn>()
        val consumed = AtomicInteger(0)
        // MockData.home 的 4 条横向行各有 10 张卡、5 张 hero，纵向与横向都能滚到快照值。
        mount(
            home = MockData.home,
            restoreHome = restored,
            consumed = consumed,
            events = events,
            returns = returns,
        )
        // 卡片已不存在：快照应被消费并回退顶栏（焦点 Robolectric 不可观测）。
        assertEquals("卡不在数据时也应消费返回快照", 1, consumed.get())

        // 滚动后卡片不在首屏，用语义 OnClick 触发（与真机点按走同一个 clickable onClick）。
        rule.onNodeWithTag("hero-0").performSemanticsAction(SemanticsActions.OnClick)
        advance(60)

        assertEquals(listOf("activated:hero:picks", "heroClick:0"), events)
        assertEquals(
            "点卡时应带上离开时的页面纵向 + 四条横向行滚动快照（说明首帧已按 initial 恢复）",
            HomeReturn(
                focusKey = "hero:picks",
                pageScroll = 300,
                heroScroll = 100,
                recentScroll = 360,
                newScroll = 180,
                favoriteScroll = 90,
            ),
            returns.single(),
        )
    }

    // ── 3) 返回快照的消费 ──────────────────────────────────────────────────────────────────────

    @Test
    fun existingCardRestoreHomeIsConsumedOnce() {
        val consumed = AtomicInteger(0)
        mount(restoreHome = HomeReturn(focusKey = "recent:recent-1"), consumed = consumed)
        // 10 次卡片重试（16 + 32×9）后回退顶栏；Robolectric 里顶栏也持不了焦，循环最多 12×150ms。
        advance(2_800)

        assertEquals("返回快照应被消费且只消费一次", 1, consumed.get())
        // 页面仍正常渲染（还原失败回退顶栏不应影响首页内容）。
        rule.onNodeWithTag("hero-0").assertExists()
        rule.onNodeWithText("最近播放测试专辑").assertExists()
    }

    @Test
    fun missingCardRestoreHomeIsConsumedAndFallsBack() {
        val consumed = AtomicInteger(0)
        mount(restoreHome = HomeReturn(focusKey = "favorite:gone"), consumed = consumed)
        advance(2_800)

        assertEquals("卡已不在首页数据时也要消费掉返回快照（回退顶栏）", 1, consumed.get())
        rule.onNodeWithTag("hero-0").assertExists()
    }

    @Test
    fun coldStartWithoutRestoreHomeDoesNotConsume() {
        val consumed = AtomicInteger(0)
        mount(restoreHome = null, consumed = consumed)
        advance(2_800)

        assertEquals("首次冷启动没有返回快照，不应调用 onRestoreHomeConsumed", 0, consumed.get())
        rule.onNodeWithTag("hero-0").assertExists()
    }

    // ── 4) AppViewModel：哪些路径清 / 不清 homeReturn ─────────────────────────────────────────

    @Test
    fun appViewModelKeepsOrClearsHomeReturnPerContract() {
        val app = RuntimeEnvironment.getApplication()
        AppContextHolder.ctx = app
        // 清掉会话，避免 AppViewModel.init 在单测里访问 NAS（与 LyricsToggleViewModelTest 同法）。
        app.getSharedPreferences("fnmusic", 0).edit()
            .remove("token")
            .remove("server")
            .commit()
        val originalBaseUrl = FnSession.baseUrl
        // 本机拒绝连接：openAlbum/openArtist/play 里启动的网络请求快速失败，不访问 NAS / 外网。
        FnSession.baseUrl = "http://127.0.0.1:1"
        val vm = AppViewModel(app)
        try {
            // 首页刷新节流时间设为 now：closeOverlay / goHomeByNav 不再发起首页刷新。
            val lastHomeRefresh = AppViewModel::class.java
                .getDeclaredField("lastHomeRefresh")
                .apply { isAccessible = true }
            lastHomeRefresh.setLong(vm, System.currentTimeMillis())
            // 播放回调置空：play 不触发歌词 / 上报等网络副作用（仍走真实的 playQueue + openPlayer）。
            vm.player.onTrackStarted = {}
            vm.player.onError = {}

            val ret = HomeReturn(
                focusKey = "hero:new",
                pageScroll = 120,
                heroScroll = 40,
                recentScroll = 80,
                newScroll = 160,
                favoriteScroll = 200,
            )

            // 首页 hero「最近播放 / 最新发行」→ vm.open(Overlay.*)：打开根页前刚记下的快照不能丢。
            vm.homeReturn = ret
            vm.open(Overlay.NewReleases)
            assertEquals("open（hero 打开根页）不能清掉首页返回快照", ret, vm.homeReturn)

            // 顶栏「主页」入口（PageWithNav 用）：清掉快照再回首页，让焦点落顶栏、不还原卡片。
            vm.goHomeByNav()
            assertNull("goHomeByNav 要清掉首页返回快照（焦点落顶栏）", vm.homeReturn)
            assertNull("goHomeByNav 后应回到首页", vm.overlay)

            // 顶栏换根：快照作废（与 libraryFocusKey / playerReturn 同类清理）。
            vm.homeReturn = ret
            vm.selectNav(NavTarget.Library)
            assertNull("selectNav 要清掉首页返回快照", vm.homeReturn)

            // 双击返回落顶栏：不能再把焦点抢回卡片。
            vm.homeReturn = ret
            vm.jumpToTopNav()
            assertNull("jumpToTopNav 要清掉首页返回快照", vm.homeReturn)

            // 以下都是「返回首页要还原卡片」的路径，不能清快照。
            vm.homeReturn = ret
            vm.openAlbum("album-x")
            assertEquals("openAlbum（详情返回路径）不能清掉首页返回快照", ret, vm.homeReturn)
            vm.openArtist("artist-x")
            assertEquals("openArtist（详情返回路径）不能清掉首页返回快照", ret, vm.homeReturn)
            vm.play(listOf(MockData.tracks.first()))
            assertEquals("play（播放页返回路径）不能清掉首页返回快照", ret, vm.homeReturn)
            vm.closeOverlay()
            assertEquals("closeOverlay（关闭 overlay 回首页路径）不能清掉首页返回快照", ret, vm.homeReturn)
            assertNull("closeOverlay 后应回到首页", vm.overlay)
        } finally {
            // 等 openAlbum/openArtist/play 快速失败的网络协程落回主线程，避免留到后续用例。
            repeat(6) {
                shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
                Thread.sleep(10)
            }
            FnSession.baseUrl = originalBaseUrl
            vm.player.player.release()
        }
    }

    // ── 工具 ──────────────────────────────────────────────────────────────────────────────────

    private fun mount(
        home: HomeData = testHome,
        restoreHome: HomeReturn? = null,
        consumed: AtomicInteger? = null,
        events: MutableList<String>? = null,
        returns: MutableList<HomeReturn>? = null,
    ) {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            HomeContent(
                home = home,
                selectedNav = NavTarget.Home,
                callbacks = HomeCallbacks(
                    onHeroClick = { events?.add("heroClick:$it") },
                    onAlbumClick = { events?.add("albumClick:${it.guid}") },
                    onAlbumPlay = { events?.add("albumPlay:${it.guid}") },
                    onTrackClick = { events?.add("trackClick:${it.guid}") },
                    onNavSelect = { events?.add("nav:$it") },
                    onHomeCardActivated = { ret ->
                        events?.add("activated:${ret.focusKey}")
                        returns?.add(ret)
                    },
                ),
                restoreHome = restoreHome,
                onRestoreHomeConsumed = { consumed?.incrementAndGet() },
            )
        }
        advance(600)
    }

    /** 同时推进 Robolectric 主线程时钟（delay）与 Compose 帧时钟（重组/布局/动画）。 */
    private fun advance(ms: Long) {
        var remaining = ms
        while (remaining > 0) {
            val step = minOf(remaining, 50L)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(step))
            rule.mainClock.advanceTimeBy(step)
            rule.waitForIdle()
            remaining -= step
        }
    }

    /** 只保留指定行、其余行清空的首页数据：让目标卡片在首屏可见，避免依赖 Robolectric 的滚动点按。 */
    private fun homeWith(
        recent: List<Album> = emptyList(),
        new: List<Album> = emptyList(),
        favorites: List<Track> = emptyList(),
    ) = testHome.copy(
        heroCards = emptyList(),
        recentAlbums = recent,
        newAlbums = new,
        favorites = favorites,
        allTracks = favorites,
    )

    private fun album(guid: String, name: String) = Album(
        guid = guid,
        name = name,
        coverId = null,
        releaseDate = "2003",
        artists = emptyList(),
        trackCount = 1,
        createdAt = 0L,
    )

    private fun track(guid: String, title: String, album: Album?) = Track(
        guid = guid,
        title = title,
        coverId = null,
        album = album,
        artists = emptyList(),
        durationMs = 200_000L,
        trackNo = 1,
        discNo = 1,
        isFavorite = true,
    )
}
