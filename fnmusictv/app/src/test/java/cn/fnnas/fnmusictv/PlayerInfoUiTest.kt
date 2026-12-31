package cn.fnnas.fnmusictv

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import cn.fnnas.fnmusictv.data.Album
import cn.fnnas.fnmusictv.data.Artist
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.MockData
import cn.fnnas.fnmusictv.ui.player.PlayerInfoTarget
import cn.fnnas.fnmusictv.ui.screens.PlayerCallbacks
import cn.fnnas.fnmusictv.ui.screens.PlayerScreen
import cn.fnnas.fnmusictv.ui.screens.PlayerUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * 播放页「简介」按钮 + 信息卡（2026-12-31，离线 Robolectric）。
 *
 * 覆盖契约（impl-plan §0 / §3.2–§3.3 / §3.6）里可离线稳定验证的部分：
 *  - 播放页控制栏有「简介」；队列页（控制栏显示时）没有；
 *  - 点「简介」→ 信息卡出现、控制栏节点退出组合树；点「前往专辑」/「前往艺人页面」分别回调；
 *  - 卡片文案：歌名 / 歌手 / 中文时长（4:48 → `4 分钟 48 秒钟`）；时长未知时隐藏时长；
 *  - 缺专辑 / 缺艺人 / 都缺：对应按钮禁用；都缺时卡片仍显示且 Back 能关；
 *  - 卡片打开期间不自动收起（播放中 6.5s 仍在，且之后 Back 关卡片控制栏仍能回来）；
 *  - 卡片打开期间只响应 ↑↓OKBack：←/→ 不快进快退、OK 不播放/暂停；
 *  - Back 关卡片 → 控制栏回来、不退出播放页（onClose 不触发）；
 *  - 暂停态也能打开；切歌后卡片文案与按钮可用性刷新；
 *  - `infoInitiallyVisible=true`（模拟从专辑/艺人页返回恢复）：首帧就是信息卡 + 控制栏不在，
 *    并消费一次 `onInfoRestoreConsumed`；Back 关卡片回控制栏；`infoInitialFocus=Artist` 不崩。
 *
 * Robolectric 限制（同 PlayerModesUiTest / ArtistPageLayoutTest 的实测记录）：
 *  - 信息卡两颗按钮是 clickable-only，`FocusRequester.requestFocus()` 在 Robolectric 下拿不到焦点，
 *    所以「初始焦点落前往专辑（不可用则前往艺人）」「↑/↓ 在两颗间移动且不循环」
 *    「Back 关卡片后焦点回简介」「返回播放页焦点落回刚才点的那颗按钮」都只能留给真机遥控器验收；
 *  - 卡片淡入/上移、按钮聚焦放大（368×66 ↔ 376×74）等动画/几何由 Robolectric 截图
 *    （HomeScreenshotTest 的 playerinfo* 三张）与真机目视验收；
 *  - 因此本文件用 `performClick` 驱动按钮，用 root 的 `pressKey(Back)` 驱动返回。
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class PlayerInfoUiTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val playing = mutableStateOf(true)
    private val trackState = mutableStateOf<Track?>(null)
    private var albumClicks = 0
    private var artistClicks = 0
    private var closeClicks = 0
    private var restoreConsumed = 0
    private var toggles = 0
    private var seeks = 0

    // ── 测试数据：与预览/参考图同一首「原来你什么都不要 / 张惠妹 / 4:48」 ────────────────────────

    private fun artist(name: String) = Artist("artist-$name", name, null)

    private fun album(guid: String, name: String) = Album(
        guid = guid,
        name = name,
        coverId = null,
        releaseDate = "1997",
        artists = listOf(artist("张惠妹")),
        trackCount = 10,
        createdAt = 0L,
    )

    private fun trackWithInfo(
        title: String = "原来你什么都不要",
        artistName: String? = "张惠妹",
        albumGuid: String? = "album-amei",
        durationMs: Long = 288_000L,
    ) = Track(
        guid = "t-info-$title",
        title = title,
        coverId = null,
        album = albumGuid?.let { album(it, "姐妹") },
        artists = artistName?.let { listOf(artist(it)) } ?: emptyList(),
        durationMs = durationMs,
        trackNo = 1,
        discNo = 1,
        isFavorite = false,
    )

    // ── 挂载 ──────────────────────────────────────────────────────────────────────────────────

    private fun setPlayer(
        track: Track = trackWithInfo(),
        isPlaying: Boolean = true,
        chromeInitiallyVisible: Boolean = true,
        queueInitiallyVisible: Boolean = false,
        infoInitiallyVisible: Boolean = false,
        infoInitialFocus: PlayerInfoTarget? = null,
        infoPreviewFocus: PlayerInfoTarget? = null,
    ) {
        playing.value = isPlaying
        trackState.value = track
        albumClicks = 0
        artistClicks = 0
        closeClicks = 0
        restoreConsumed = 0
        toggles = 0
        seeks = 0
        rule.mainClock.autoAdvance = false
        rule.setContent {
            val current = trackState.value
            PlayerScreen(
                state = PlayerUiState(
                    track = current,
                    lyrics = emptyList(),
                    queue = MockData.tracks,
                    queueIndex = 0,
                    positionMs = { 0L },
                    // 与 AppRoot 同一口径：state.durationMs 优先，否则回退 track.durationMs（0 = 未知）。
                    durationMs = current?.durationMs ?: 0L,
                    isPlaying = playing.value,
                ),
                callbacks = PlayerCallbacks(
                    onToggle = { toggles++ },
                    onNext = {},
                    onPrevious = {},
                    onSeekBy = { seeks++ },
                    onSeekTo = {},
                    onSelectPlayMode = {},
                    onToggleFavorite = {},
                    onSelectQueueIndex = {},
                    onClose = { closeClicks++ },
                    onOpenInfoAlbum = { albumClicks++ },
                    onOpenInfoArtist = { artistClicks++ },
                ),
                chromeInitiallyVisible = chromeInitiallyVisible,
                queueInitiallyVisible = queueInitiallyVisible,
                infoInitiallyVisible = infoInitiallyVisible,
                infoInitialFocus = infoInitialFocus,
                infoPreviewFocus = infoPreviewFocus,
                onInfoRestoreConsumed = { restoreConsumed++ },
            )
        }
    }

    /** 同时推进 Robolectric 主线程时钟（delay）与 Compose 帧时钟（重组/动画），与现有播放页测试同法。 */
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

    private fun press(key: Key) {
        rule.onRoot().performKeyInput { pressKey(key, 0L) }
        advance(150)
    }

    /**
     * 恢复态（infoInitiallyVisible=true）下，初始 effect 按契约不再 requestFocus 根/封面行，而信息卡按钮
     * 是 clickable-only（Robolectric 里持不了焦）→ 首帧没有任何节点持焦，root 的 onPreviewKeyEvent 收不到
     * 合成的 Key.Back（真机焦点在卡片按钮上，Back 由 BackHandler / 根节点消费，没问题）。
     * 这里让 Activity 的返回派发走 BackHandler → handleDismissChrome → closeInfo，等价于真机 Back 的分层。
     */
    private fun pressBackViaDispatcher() {
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        advance(150)
    }

    /** 控制栏里的「播放队列」tab（contentDescription = `播放队列，共 N 首`，与现有测试同样的 substring 匹配）。 */
    private fun chromeNode() = rule.onNodeWithContentDescription("播放队列", substring = true)

    private fun introNode() = rule.onNodeWithContentDescription("简介")

    private fun card() = rule.onNodeWithTag("playerInfoCard")

    private fun albumButton() = rule.onNodeWithContentDescription("前往专辑")

    private fun artistButton() = rule.onNodeWithContentDescription("前往艺人页面")

    /** 信息卡内的文本（主内容左列也会画歌名/歌手，所以必须限定在卡片子树里找）。 */
    private fun inCard(text: String) =
        rule.onNode(hasText(text) and hasAnyAncestor(hasTestTag("playerInfoCard")))

    private fun inCardNodes(text: String, substring: Boolean = false) =
        rule.onAllNodes(hasText(text, substring = substring) and hasAnyAncestor(hasTestTag("playerInfoCard")))

    /** 点「简介」并等卡片入场（淡入 220 / 上移 260）与控制栏淡出（350）走完。 */
    private fun openInfo() {
        introNode().performClick()
        advance(700)
    }

    // ── 入口：只在播放页；队列页隐藏 ────────────────────────────────────────────────────────────

    @Test
    fun playerPageControlBarShowsIntroEntry() {
        setPlayer()
        advance(600)
        rule.onNodeWithTag("playerIntro").assertIsDisplayed()
        introNode().assertIsDisplayed()
    }

    @Test
    fun queuePageControlBarHasNoIntroEntry() {
        // 队列页 + 控制栏显示：控制栏照常（圆钮 / 队列 tab 在），但「简介」不出现。
        setPlayer(isPlaying = true, queueInitiallyVisible = true, chromeInitiallyVisible = true)
        advance(700)
        chromeNode().assertIsDisplayed()
        rule.onNodeWithContentDescription("随机播放", substring = true).assertIsDisplayed()
        rule.onNodeWithTag("playerIntro").assertDoesNotExist()
        introNode().assertDoesNotExist()
    }

    // ── 打开卡片：控制栏退出组合树 ─────────────────────────────────────────────────────────────

    @Test
    fun clickingIntroOpensCardAndHidesControlBar() {
        setPlayer()
        advance(600)
        introNode().assertIsDisplayed()

        openInfo()
        card().assertIsDisplayed()
        inCard("原来你什么都不要").assertIsDisplayed()
        // 控制栏（AnimatedVisibility 350ms 淡出后）不再在组合树里。
        chromeNode().assertDoesNotExist()
        introNode().assertDoesNotExist()
        rule.onNodeWithContentDescription("随机播放", substring = true).assertDoesNotExist()
        assertEquals("打开信息卡不应关闭播放页", 0, closeClicks)
    }

    // ── 按钮回调 ──────────────────────────────────────────────────────────────────────────────

    @Test
    fun cardButtonsInvokeOpenCallbacks() {
        setPlayer()
        advance(600)
        openInfo()

        albumButton().performClick()
        advance(100)
        assertEquals("点「前往专辑」应触发 onOpenInfoAlbum", 1, albumClicks)
        assertEquals("点「前往专辑」不应触发 onOpenInfoArtist", 0, artistClicks)

        artistButton().performClick()
        advance(100)
        assertEquals("点「前往艺人页面」应触发 onOpenInfoArtist", 1, artistClicks)
        assertEquals("再点「前往专辑」前 onOpenInfoAlbum 不应增加", 1, albumClicks)

        albumButton().performClick()
        advance(100)
        assertEquals(2, albumClicks)
    }

    // ── 文案：歌名 / 歌手 / 时长 ────────────────────────────────────────────────────────────────

    @Test
    fun cardShowsTitleArtistAndChineseDuration() {
        setPlayer(track = trackWithInfo())
        advance(600)
        openInfo()

        inCard("原来你什么都不要").assertIsDisplayed()
        inCard("张惠妹").assertIsDisplayed()
        inCard("4 分钟 48 秒钟").assertIsDisplayed()
    }

    @Test
    fun unknownDurationHidesDurationRow() {
        setPlayer(track = trackWithInfo(durationMs = 0L))
        advance(600)
        openInfo()

        card().assertIsDisplayed()
        inCard("原来你什么都不要").assertIsDisplayed()
        // 0 / 未知 → formatChineseDuration 返回 null → 卡片不画时长行。
        inCardNodes("秒钟", substring = true).assertCountEquals(0)
        inCardNodes("分钟", substring = true).assertCountEquals(0)
    }

    // ── 缺专辑 / 缺艺人 / 都缺 ─────────────────────────────────────────────────────────────────

    @Test
    fun missingAlbumDisablesAlbumButtonOnly() {
        setPlayer(track = trackWithInfo(albumGuid = null))
        advance(600)
        openInfo()

        card().assertIsDisplayed()
        albumButton().assertIsNotEnabled()
        artistButton().assertIsEnabled()
    }

    @Test
    fun missingArtistDisablesArtistButtonOnly() {
        setPlayer(track = trackWithInfo(artistName = null))
        advance(600)
        openInfo()

        card().assertIsDisplayed()
        albumButton().assertIsEnabled()
        artistButton().assertIsNotEnabled()
    }

    @Test
    fun bothMissingStillShowsCardAndBackCloses() {
        setPlayer(track = trackWithInfo(albumGuid = null, artistName = null))
        advance(600)
        openInfo()

        // 两个按钮都灰掉，但卡片仍弹出（只显示歌名 / 歌手 / 时长等信息）。
        card().assertIsDisplayed()
        albumButton().assertIsNotEnabled()
        artistButton().assertIsNotEnabled()

        // Back 关卡片回控制栏（不能退播放页）。
        press(Key.Back)
        advance(900)
        card().assertDoesNotExist()
        chromeNode().assertIsDisplayed()
        introNode().assertIsDisplayed()
        assertEquals("Back 只应关卡片，不应退出播放页", 0, closeClicks)
    }

    // ── Back 分层 / 卡片期间按键 ───────────────────────────────────────────────────────────────

    @Test
    fun backClosesCardAndRestoresControlBar() {
        setPlayer()
        advance(600)
        openInfo()
        card().assertIsDisplayed()
        chromeNode().assertDoesNotExist()

        press(Key.Back)
        advance(900)

        card().assertDoesNotExist()
        // 控制栏回来（淡入 500ms 后），焦点回「简介」由真机验收。
        chromeNode().assertIsDisplayed()
        introNode().assertIsDisplayed()
        assertEquals("Back 关卡片不应退出播放页", 0, closeClicks)
        assertEquals("Back 关卡片不应切换播放/暂停", 0, toggles)
    }

    @Test
    fun cardIgnoresNonInfoKeysWhileOpen() {
        // §0.9：卡片打开期间只响应 ↑↓OKBack；←/→ 不切歌/快进快退、OK 不播放/暂停。
        // 注：Robolectric 下卡片按钮（clickable-only）持不了焦，这个用例实际走的是「卡片按钮聚焦失败 →
        // 根节点兜底」路径，验证的是根守卫（toggles/seeks 均 0）；真机上焦点在卡片按钮的路径由遥控器验收。
        setPlayer(isPlaying = true)
        advance(600)
        openInfo()

        press(Key.DirectionLeft)
        press(Key.DirectionRight)
        press(Key.DirectionCenter)

        assertEquals("卡片打开时 ←/→ 不应快进快退", 0, seeks)
        assertEquals("卡片打开时 OK 不应播放/暂停", 0, toggles)
        card().assertIsDisplayed()
        chromeNode().assertDoesNotExist()
        assertEquals(0, closeClicks)
    }

    @Test
    fun immediateArrowKeysAfterOpeningDoNotLeakIntoExitingBar() {
        // m1 回归：打开卡片后控制栏还有 120ms 退场窗口；此时焦点仍在根节点，根 focusProperties 不能
        // 指进退场中的进度条 / 歌词 / 翻译，否则紧接着的方向键会把焦点带走并触发 seek / 切歌词。
        setPlayer(isPlaying = true)
        advance(600)
        introNode().performClick()
        advance(40) // 仍在 120ms 退场窗口内
        rule.onRoot().performKeyInput { pressKey(Key.DirectionRight, 0L) }
        rule.mainClock.advanceTimeByFrame()
        rule.waitForIdle()
        rule.onRoot().performKeyInput { pressKey(Key.DirectionRight, 0L) }
        rule.mainClock.advanceTimeByFrame()
        rule.waitForIdle()
        rule.onRoot().performKeyInput { pressKey(Key.DirectionCenter, 0L) }
        rule.mainClock.advanceTimeByFrame()
        rule.waitForIdle()

        assertEquals("卡片打开瞬间的 ←/→ 不应落到退场控制栏并触发快进快退", 0, seeks)
        assertEquals("卡片打开瞬间的 OK 不应触发播放/暂停", 0, toggles)
        card().assertIsDisplayed()
    }

    @Test
    fun lateClickDuringCardExitIsIgnored() {
        // m2 回归：Back 关卡片后 180ms 退场期间旧按钮仍挂着；迟到的点击不能触发跳转。
        setPlayer(isPlaying = true)
        advance(600)
        openInfo()

        rule.onRoot().performKeyInput { pressKey(Key.Back, 0L) }
        rule.mainClock.advanceTimeByFrame()
        rule.waitForIdle()
        advance(40) // 卡片退场 180ms 内
        albumButton().performClick()
        advance(400)

        assertEquals("退场窗口内旧「前往专辑」的迟到点击不应触发跳转", 0, albumClicks)
        card().assertDoesNotExist()
        chromeNode().assertIsDisplayed()
        assertEquals(0, closeClicks)
    }

    // ── 不自动收起 / 暂停态 ────────────────────────────────────────────────────────────────────

    @Test
    fun cardDoesNotAutoHideWhileOpen() {
        setPlayer(isPlaying = true)
        advance(600)
        openInfo()

        // 播放中 5 秒自动收起控制栏的计时器不能把打开的信息卡收起，也不能把 controlsVisible 置 false。
        advance(6_500)
        card().assertIsDisplayed()
        chromeNode().assertDoesNotExist()
        assertEquals(0, closeClicks)

        // 再 Back 关卡片：控制栏必须回来（说明 6.5s 期间 controlsVisible 没被自动收起清掉）。
        press(Key.Back)
        advance(900)
        card().assertDoesNotExist()
        chromeNode().assertIsDisplayed()
        introNode().assertIsDisplayed()
        assertEquals(0, closeClicks)
    }

    @Test
    fun cardCanOpenWhilePaused() {
        setPlayer(isPlaying = false, chromeInitiallyVisible = true)
        advance(600)
        introNode().assertIsDisplayed()

        openInfo()
        card().assertIsDisplayed()
        inCard("原来你什么都不要").assertIsDisplayed()

        press(Key.Back)
        advance(900)
        card().assertDoesNotExist()
        chromeNode().assertIsDisplayed()
        assertEquals(0, closeClicks)
    }

    // ── 切歌刷新 ──────────────────────────────────────────────────────────────────────────────

    @Test
    fun cardContentAndButtonsRefreshWhenTrackChanges() {
        // 第一首：无专辑、无艺人、1 分钟 → 两颗按钮都禁用；时长为整分钟（省略秒）。
        setPlayer(
            track = trackWithInfo(
                title = "第一首",
                artistName = null,
                albumGuid = null,
                durationMs = 60_000L,
            ),
        )
        advance(600)
        openInfo()
        card().assertIsDisplayed()
        inCard("第一首").assertIsDisplayed()
        inCard("1 分钟").assertIsDisplayed()
        albumButton().assertIsNotEnabled()
        artistButton().assertIsNotEnabled()

        // 自动切歌：有专辑、有艺人、4:48 → 文案与按钮可用性都跟着刷新。
        rule.runOnUiThread {
            trackState.value = trackWithInfo(
                title = "第二首",
                artistName = "张惠妹",
                albumGuid = "album-amei",
                durationMs = 288_000L,
            )
        }
        advance(700)

        card().assertIsDisplayed()
        inCard("第二首").assertIsDisplayed()
        inCard("张惠妹").assertIsDisplayed()
        inCard("4 分钟 48 秒钟").assertIsDisplayed()
        inCardNodes("第一首").assertCountEquals(0)
        inCardNodes("1 分钟").assertCountEquals(0)
        albumButton().assertIsEnabled()
        artistButton().assertIsEnabled()
    }

    // ── 从详情页返回的恢复态（infoInitiallyVisible） ────────────────────────────────────────────

    @Test
    fun infoInitiallyVisibleShowsCardOnFirstFrameAndBackReturnsToChrome() {
        // AppRoot 恒传 chromeInitiallyVisible=false：恢复态必须靠 controlsVisible = chrome || infoInitiallyVisible
        // 保持控制栏「已显示」，否则关卡片后控制栏回不来（m2 回归）。
        setPlayer(
            isPlaying = true,
            chromeInitiallyVisible = false,
            infoInitiallyVisible = true,
            infoInitialFocus = PlayerInfoTarget.Album,
        )
        // 首帧：动画都还没走完，信息卡节点就应已在组合树里、控制栏节点不在。
        rule.mainClock.advanceTimeByFrame()
        rule.waitForIdle()
        card().assertExists()
        inCard("4 分钟 48 秒钟").assertExists()
        chromeNode().assertDoesNotExist()
        introNode().assertDoesNotExist()

        advance(800)
        assertEquals("进入恢复态应消费一次 playerInfoRestore", 1, restoreConsumed)

        // Back 关卡片 → 回到控制栏（不退出播放页）。恢复态首帧无节点持焦，走 Activity 返回派发。
        pressBackViaDispatcher()
        advance(900)
        card().assertDoesNotExist()
        chromeNode().assertIsDisplayed()
        introNode().assertIsDisplayed()
        assertEquals("Back 关卡片不应退出播放页", 0, closeClicks)
        assertEquals("恢复态不应重复消费 playerInfoRestore", 1, restoreConsumed)
    }

    @Test
    fun infoInitialFocusArtistShowsCardWithoutCrash() {
        // 真实焦点落「前往艺人页面」在 Robolectric 下无法验证（clickable-only 不能持焦），
        // 这里只保证带 infoInitialFocus=Artist 的恢复路径不崩、卡片正常显示、Back 能关。
        setPlayer(
            isPlaying = true,
            infoInitiallyVisible = true,
            infoInitialFocus = PlayerInfoTarget.Artist,
        )
        advance(900)
        card().assertIsDisplayed()
        albumButton().assertIsEnabled()
        artistButton().assertIsEnabled()
        chromeNode().assertDoesNotExist()
        assertEquals(1, restoreConsumed)

        pressBackViaDispatcher()
        advance(900)
        card().assertDoesNotExist()
        chromeNode().assertIsDisplayed()
        assertEquals(0, closeClicks)
    }
}
