package cn.fnnas.fnmusictv

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import cn.fnnas.fnmusictv.data.Album
import cn.fnnas.fnmusictv.data.AlbumIntroStore
import cn.fnnas.fnmusictv.data.AppContextHolder
import cn.fnnas.fnmusictv.data.Artist
import cn.fnnas.fnmusictv.data.FnApi
import cn.fnnas.fnmusictv.data.Prefs
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.screens.ArtistScreen
import cn.fnnas.fnmusictv.ui.screens.artistRevealDelta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * 歌手页（2026-12-28 改版）离线验收：Robolectric + Compose 语义树，不联网、不碰电视。
 *
 * 覆盖：
 * 1) 默认渲染：没有「最新发行」「热门歌曲」；「歌曲排行」最多 14 首；2 行横向滚动、每列上下两首；
 *    气泡槽 560×112、列/行间距 40、左边距 80；三圆钮 68×68、同水平线、收藏/更多间距 22、右边距 80。
 * 2) 滚动：横向能滚到第 14 首；纵向按页面锚点公式滚动后第二行歌曲在视口顶部（≈15px）、
 *    代表专辑大卡完整可见；再滚回顶部恢复。并据此保存默认页 / 代表专辑锚点页截图。
 * 3) 数据逻辑：陶喆代表专辑固定《黑色柳丁》《I'm O.K.》（顺序、缺一张、其它歌手走 intro 逻辑）；
 *    artistRankedTracks 最多 14 首、空 playCounts 保持原序、按 playCounts 稳定降序。
 * 4) 焦点：Robolectric 下 Compose 焦点不完整（详见 focusKeyInputSmoke 注释与 _work/artist-page 日志），
 *    仅做按键不崩溃冒烟；默认焦点 / 上下同列切换 / 焦点触发滚动以真机为准。
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class ArtistPageLayoutTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val outDir = File("/vol2/1000/intel/agent/am_tv/_work/artist-page")
    private val metrics = StringBuilder()

    // ── 测试数据（与 MockData 同风格；14 首用真实歌名、彼此不重名） ─────────────────────────

    private val artist = Artist("artist-tao", "陶喆", null, trackCount = 18, albumCount = 6)

    private fun album(guid: String, name: String, year: String, artistName: String = "陶喆") =
        Album(guid, name, null, year, listOf(Artist("a-$artistName", artistName, null)), 10, 0L)

    private val albums = listOf(
        album("al-heise", "黑色柳丁", "2002"),
        album("al-ok", "I'm O.K.", "1999"),
        album("al-soul", "Soul Power (現場原音專輯)", "2003"),
        album("al-le", "乐之路", "2003"),
        album("al-taiping", "太平盛世", "2005"),
        album("al-taimei", "太美丽", "2006"),
    )

    private val trackTitles = listOf(
        "找自己", "月亮代表谁的心", "普通朋友", "Melody", "沙滩", "小镇姑娘",
        "爱，很简单", "天天", "飞机场的10:30", "流沙", "就是爱你", "今天你要嫁给我",
        "寂寞的季节", "蝴蝶",
        // 15..18：只用于验证页面最多只渲染 14 首（take(14)）。
        "不该出现的第十五首", "不该出现的第十六首", "不该出现的第十七首", "不该出现的第十八首",
    )

    private val tracks: List<Track> = trackTitles.mapIndexed { i, title ->
        Track(
            guid = "t-$i",
            title = title,
            coverId = null,
            album = albums[i % albums.size],
            artists = listOf(artist),
            durationMs = 240_000L,
            trackNo = i + 1,
            discNo = 1,
            isFavorite = false,
        )
    }

    // ── 公共工具 ────────────────────────────────────────────────────────────────────────────

    /** 推进 Robolectric 主线程时钟 + Compose 帧时钟，让重组 / 动画 / LaunchedEffect 落地。 */
    private fun settle(realMs: Long = 500) {
        var remaining = realMs
        while (remaining > 0) {
            Thread.sleep(20)
            shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(20))
            composeRule.mainClock.advanceTimeBy(20)
            composeRule.waitForIdle()
            remaining -= 20
        }
    }

    private fun mountArtist() {
        composeRule.setContent {
            ArtistScreen(
                artist = artist,
                albums = albums,
                topAlbums = albums.take(2),
                tracks = tracks,
                onPlayAll = {},
                onOpenAlbum = {},
            )
        }
        settle(800)
    }

    private fun log(line: String) {
        println("[artist-verify] $line")
        metrics.appendLine(line)
    }

    private fun saveScreenshot(name: String) {
        val decor: View = composeRule.activity.window.decorView
        // 语义树里量到的 1920×1080（w1920dp-h1080dp-mdpi，1dp=1px）；保险起见再按 1920×1080 布局一次。
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, 1920, 1080)
        composeRule.waitForIdle()
        val bitmap = Bitmap.createBitmap(1920, 1080, Bitmap.Config.ARGB_8888)
        decor.draw(Canvas(bitmap))
        outDir.mkdirs()
        File(outDir, name).outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        log("screenshot: ${File(outDir, name).absolutePath}")
    }

    private fun clickables(): List<SemanticsNode> =
        composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes()

    private fun texts(node: SemanticsNode): List<String> =
        node.config.getOrNull(SemanticsProperties.Text)?.map { it.text }.orEmpty()

    private fun songNode(title: String): SemanticsNode? =
        clickables().firstOrNull { n -> texts(n).contains(title) }

    private fun scrollNodes(): List<SemanticsNode> =
        composeRule.onAllNodes(hasScrollAction()).fetchSemanticsNodes()

    private fun scrollIndexOf(predicate: (SemanticsNode) -> Boolean): Int =
        scrollNodes().indexOfFirst(predicate)

    private fun near(actual: Float, expected: Float, tolerance: Float = 2f): Boolean =
        kotlin.math.abs(actual - expected) <= tolerance

    // ── 1) 默认渲染 + 几何 + 横向/纵向滚动 + 截图 ────────────────────────────────────────────

    @Test
    fun defaultLayoutGeometryAndScrollAnchors() {
        mountArtist()

        // 1.1 区块文字：有「歌曲排行」，没有「最新发行」「热门歌曲」「音乐视频」。
        composeRule.onNodeWithText("歌曲排行").assertExists()
        composeRule.onNodeWithText("陶喆").assertExists()
        for (removed in listOf("最新发行", "热门歌曲", "音乐视频")) {
            assertTrue(
                "不应再出现「$removed」",
                composeRule.onAllNodesWithText(removed, substring = true).fetchSemanticsNodes().isEmpty(),
            )
        }
        log("sections: 歌曲排行=present, 最新发行/热门歌曲/音乐视频=absent")

        // 1.2 三个圆钮：68×68、同水平线、收藏与更多间距 22、右边距 80、播放左边距 80。
        val circles = clickables().filter { n ->
            texts(n).isEmpty() && n.size.width in 60..80 && n.size.height in 60..80
        }.sortedBy { it.boundsInRoot.left }
        assertEquals("标题行应有 3 个圆钮（播放/收藏/更多）", 3, circles.size)
        circles.forEach { n ->
            assertEquals("圆钮宽 68", 68f, n.size.width.toFloat(), 0.5f)
            assertEquals("圆钮高 68", 68f, n.size.height.toFloat(), 0.5f)
        }
        assertEquals("三圆钮同一水平线", 1, circles.map { it.boundsInRoot.top }.distinct().size)
        val (play, heart, more) = circles
        assertEquals("播放钮左边距 80", 80f, play.boundsInRoot.left, 0.5f)
        assertEquals("收藏钮右边 1750", 1750f, heart.boundsInRoot.right, 0.5f)
        assertEquals("收藏与更多间距 22", 22f, more.boundsInRoot.left - heart.boundsInRoot.right, 0.5f)
        assertEquals("更多右边距 80", 1840f, more.boundsInRoot.right, 0.5f)
        assertEquals("标题行右边距（1920-1840）", 80f, 1920f - more.boundsInRoot.right, 0.5f)
        log(
            "title circles: play=${play.boundsInRoot}, heart=${heart.boundsInRoot}, more=${more.boundsInRoot} " +
                "(size 68x68, gap ${more.boundsInRoot.left - heart.boundsInRoot.right}, right margin ${1920f - more.boundsInRoot.right})",
        )

        // 1.3 歌曲卡：可见 3 整列（+ 第 7 列局部）。槽 560×112；列 x=80/680/1280；行 y 差 152；列/行间距 40。
        // 注意：滚动后旧的 SemanticsNode 快照坐标会随节点复用变化，几何数值先在默认状态量好存成原始值。
        val firstRow = listOf("找自己", "普通朋友", "沙滩").map { title ->
            val n = songNode(title)
            assertNotNull("第一行歌曲「$title」应已渲染", n)
            n!!
        }
        val secondRow = listOf("月亮代表谁的心", "Melody", "小镇姑娘").map { title ->
            val n = songNode(title)
            assertNotNull("第二行歌曲「$title」应已渲染", n)
            n!!
        }
        firstRow.forEachIndexed { i, n ->
            assertEquals("气泡槽宽 560", 560f, n.size.width.toFloat(), 0.5f)
            assertEquals("气泡槽高 112", 112f, n.size.height.toFloat(), 0.5f)
            assertEquals("第 ${i + 1} 列左边距 80+600*i", 80f + 600f * i, n.boundsInRoot.left, 0.5f)
            assertEquals("第一行统一 top", firstRow[0].boundsInRoot.top, n.boundsInRoot.top, 0.5f)
        }
        secondRow.forEachIndexed { i, n ->
            assertEquals("第二行气泡槽宽 560", 560f, n.size.width.toFloat(), 0.5f)
            assertEquals("第二行气泡槽高 112", 112f, n.size.height.toFloat(), 0.5f)
            assertEquals("第 ${i + 1} 列同列（第二行）", firstRow[i].boundsInRoot.left, n.boundsInRoot.left, 0.5f)
            assertEquals("第二行统一 top", secondRow[0].boundsInRoot.top, n.boundsInRoot.top, 0.5f)
            assertEquals("行间距 40", 40f, n.boundsInRoot.top - firstRow[0].boundsInRoot.bottom, 0.5f)
            if (i < firstRow.lastIndex) {
                assertEquals("列间距 40", 40f, firstRow[i + 1].boundsInRoot.left - firstRow[i].boundsInRoot.right, 0.5f)
            }
        }
        // 第三列右边正好 = 1920-80；左边距 = 80。
        assertEquals("第三列右边距 80", 1840f, firstRow[2].boundsInRoot.right, 0.5f)
        assertEquals("首列左边距 80", 80f, firstRow[0].boundsInRoot.left, 0.5f)
        // 列优先：第一首与第三首同排、第一首与第二首同列。
        assertEquals("找自己/普通朋友 同排", firstRow[0].boundsInRoot.top, firstRow[1].boundsInRoot.top, 0.5f)
        assertEquals("找自己/普通朋友 不同列", 600f, firstRow[1].boundsInRoot.left - firstRow[0].boundsInRoot.left, 0.5f)
        assertEquals("找自己/月亮代表谁的心 同列", firstRow[0].boundsInRoot.left, secondRow[0].boundsInRoot.left, 0.5f)
        selfCheck("firstRow[0] 找自己", firstRow[0])
        selfCheck("firstRow[1] 普通朋友", firstRow[1])
        selfCheck("firstRow[2] 沙滩", firstRow[2])
        selfCheck("secondRow[0] 月亮代表谁的心", secondRow[0])
        selfCheck("secondRow[1] Melody", secondRow[1])
        selfCheck("secondRow[2] 小镇姑娘", secondRow[2])
        val defaultRow1Top = firstRow[0].boundsInRoot.top
        log(
            "song grid: row1 top=${firstRow[0].boundsInRoot.top}, row2 top=${secondRow[0].boundsInRoot.top}, " +
                "cols=${firstRow.map { it.boundsInRoot.left }}, card=${firstRow[0].size}, rowGap=${secondRow[0].boundsInRoot.top - firstRow[0].boundsInRoot.bottom}, " +
                "colGap=${firstRow[1].boundsInRoot.left - firstRow[0].boundsInRoot.right}",
        )

        saveScreenshot("new-artist-default.png")

        // 1.4 横向滚动：14 首都能逐首滚到；第 15~18 首不应存在（页面 take(14)）。
        val rowIdx = scrollIndexOf { it.boundsInRoot.height in 200f..400f && it.boundsInRoot.width >= 1900f }
        assertTrue("应能找到歌曲排行横向滚动容器（高 274）", rowIdx >= 0)
        val row = composeRule.onAllNodes(hasScrollAction())[rowIdx]
        for (title in trackTitles.take(14)) {
            row.performScrollToNode(hasText(title))
            composeRule.waitForIdle()
            assertNotNull("滚动后应能看到「$title」", songNode(title))
        }
        for (extra in trackTitles.drop(14)) {
            assertTrue(
                "页面最多渲染 14 首，不应出现「$extra」",
                composeRule.onAllNodesWithText(extra, substring = true).fetchSemanticsNodes().isEmpty(),
            )
        }
        log("horizontal scroll: 14 首全部可达；第 15~18 首不存在（take(14) 生效）")

        // 回到歌曲排行头部，再量一次行位置作为纵向锚点基准。
        row.performScrollToNode(hasText("找自己"))
        composeRule.waitForIdle()
        settle(200)
        val rowTop = scrollNodes().first { it.boundsInRoot.height in 200f..400f && it.boundsInRoot.width >= 1900f }
            .boundsInRoot.top
        // 页面锚点公式（ArtistScreen.focusFeaturedCard）：delta = rankRowTop + (5 + 112 + 40) - 26。
        // Robolectric 里焦点不可用，这里用语义 ScrollBy 施加同一段位移，验证锚点几何结果与截图。
        val anchorDelta = rowTop + (5f + 112f + 40f) - 26f
        val colIdx = scrollIndexOf { it.boundsInRoot.height >= 1000f && it.boundsInRoot.width >= 1900f }
        assertTrue("应能找到整页纵向 LazyColumn", colIdx >= 0)
        val column = composeRule.onAllNodes(hasScrollAction())[colIdx]
        column.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, anchorDelta) }
        settle(400)

        // 1.5 锚点状态：第二行歌曲顶 ≈ 26；代表专辑两张 1160×580 大卡纵向完整可见、左卡横向完整。
        val anchored = songNode("月亮代表谁的心")
        assertNotNull("锚点滚动后应能看到第二行「月亮代表谁的心」", anchored)
        val secondTop = anchored!!.boundsInRoot.top
        assertTrue("第二行歌曲应滚到视口顶部（期望 ≈26，实际 $secondTop）", near(secondTop, 26f, 3f))
        // 第一行被滚出视口顶部之外（若仍组合，其 bottom 应 <= 0 左右；若被回收则不存在）。
        songNode("找自己")?.let { first ->
            assertTrue("锚点状态下第一行应已滚出视口（bottom=${first.boundsInRoot.bottom}）", first.boundsInRoot.bottom <= 2f)
        }
        // 2026-12-29（参考 5/6）：未聚焦 1160×580，聚焦 1.043× 绕中心放大到 1210×605（只缩放绘制，布局槽不变）。
        val featuredCards = clickables().filter { it.size.width == 1160 && it.size.height == 580 }
        assertEquals("代表专辑应有两张 1160×580 卡片", 2, featuredCards.size)
        val featuredSorted = featuredCards.sortedBy { it.boundsInRoot.left }
        val leftCard = featuredSorted[0].boundsInRoot
        val rightCard = featuredSorted[1].boundsInRoot
        assertEquals("左卡左边距 80", 80f, leftCard.left, 0.5f)
        assertEquals("左卡右边 1240", 1240f, leftCard.right, 0.5f)
        assertEquals("卡间距 40", 40f, rightCard.left - leftCard.right, 0.5f)
        assertEquals("右卡左边 1280", 1280f, rightCard.left, 0.5f)
        assertEquals("聚焦锚点下未聚焦卡顶 250", 250f, leftCard.top, 1.5f)
        assertEquals("聚焦锚点下未聚焦卡底 830", 830f, leftCard.bottom, 1.5f)
        assertTrue("左卡完整可见: $leftCard", leftCard.left >= 0f && leftCard.right <= 1920f)
        assertTrue("左卡纵向完整可见: $leftCard", leftCard.top >= 0f && leftCard.bottom <= 1080f)
        assertTrue("右卡进入视口: $rightCard", rightCard.left > 0f && rightCard.left < 1920f)
        assertTrue("右卡纵向完整可见: $rightCard", rightCard.top >= 0f && rightCard.bottom <= 1080f)
        composeRule.onNodeWithText("代表专辑").assertExists()
        log(
            "anchor scroll (manual scrollBy ${anchorDelta}px): row2 top=$secondTop, " +
                "featuredLeft=$leftCard, featuredRight=$rightCard",
        )
        saveScreenshot("new-artist-featured.png")

        // 1.6 滚回顶部（模拟焦点回歌曲排行时的「滚回默认顶部」）：第一行回到默认 top。
        column.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, -anchorDelta) }
        settle(400)
        val back = songNode("找自己")
        assertNotNull("滚回顶部后应能看到第一行「找自己」", back)
        assertEquals("滚回顶部后第一行 top 回到默认位置", defaultRow1Top, back!!.boundsInRoot.top, 3f)
        log("scroll back to top: row1 top=${back.boundsInRoot.top}（默认 $defaultRow1Top）")
        // 顶部/底部区块都检查一遍：滚动到底部也不应出现旧区块。
        column.performScrollToNode(hasText("专辑"))
        settle(200)
        for (removed in listOf("最新发行", "热门歌曲")) {
            assertTrue(
                "滚动到底部也不应出现「$removed」",
                composeRule.onAllNodesWithText(removed, substring = true).fetchSemanticsNodes().isEmpty(),
            )
        }
        // 专辑横排仍保留（底部「专辑」区块），能看到专辑卡。
        val albumCards = clickables().filter { it.size.width == 320 && it.size.height >= 320 }
        assertTrue("底部「专辑」横排应有 320 宽专辑卡（实际 ${albumCards.size}）", albumCards.isNotEmpty())
        log(
            "bottom album row: ${albumCards.size} 张 320 宽专辑卡可见; " +
                "card sizes=${albumCards.map { "${it.size.width}x${it.size.height}" }.distinct()}",
        )

        outDir.mkdirs()
        File(outDir, "new-artist-metrics.txt").writeText(metrics.toString(), Charsets.UTF_8)
    }

    private fun selfCheck(label: String, node: SemanticsNode) {
        // 语义节点是合并后的卡片节点：文字应含歌名 + 「专辑 · 歌手」副标题。
        val t = texts(node)
        assertTrue("$label 语义应含歌名（实际 $t）", t.size >= 2)
        assertTrue("$label 状态：Focused 属性存在", node.config.getOrNull(SemanticsProperties.Focused) != null)
    }

    // ── 2) 焦点/按键：Robolectric 限制记录 + 不崩溃冒烟 ───────────────────────────────────────

    /**
     * Robolectric（4.18.1 + Compose 1.9.2 + AndroidJUnit4）下本页焦点不可用，已实测：
     * - `createAndroidComposeRule<ComponentActivity>()` 的窗口 `hasWindowFocus()==true`、`LocalWindowInfo.isWindowFocused==true`；
     * - 纯 `Modifier.clickable` 节点（本页所有可聚焦控件都是 clickable，含播放/收藏/更多/歌曲卡/专辑卡）：
     *   `FocusRequester.requestFocus()` 返回 false、`SemanticsActions.RequestFocus` 不抛错但 `Focused` 仍为 false、
     *   按键 `DirectionDown` 不产生焦点、`AndroidComposeView.requestFocus()` 返回 false；
     * - 同样环境里给节点额外加 `Modifier.focusable()` 时焦点正常（可以作为对照）。
     * 因此默认焦点、上下键同列切换、焦点触发锚点滚动只能真机验证；这里只做按键不崩溃冒烟并把
     * 实测焦点状态写进日志，不把环境限制伪装成通过。
     */
    @Test
    fun focusKeyInputSmoke() {
        mountArtist()
        val before = composeRule.onAllNodes(isFocused()).fetchSemanticsNodes().size
        log("focus smoke: focused before keys=$before (Robolectric 预期 0)")
        for (key in listOf(
            Key.DirectionDown, Key.DirectionDown, Key.DirectionUp,
            Key.DirectionRight, Key.DirectionLeft, Key.DirectionDown,
            Key.Enter, Key.Back,
        )) {
            composeRule.onRoot().performKeyInput { pressKey(key) }
            settle(120)
        }
        val after = composeRule.onAllNodes(isFocused()).fetchSemanticsNodes()
        log(
            "focus smoke: after keys focused=${after.size}; 焦点限制：Robolectric 无法驱动 clickable-only 焦点树，" +
                "默认焦点/同列上下/焦点锚点滚动需真机验证",
        )
        // 按键后页面仍正常渲染、未崩溃。
        composeRule.onNodeWithText("歌曲排行").assertExists()
        composeRule.onNodeWithText("陶喆").assertExists()
        // 记录可达的焦点属性：所有控件都有 RequestFocus 语义动作（即真机上可聚焦）。
        val clickableNodes = clickables()
        val focusableCount = clickableNodes.count { it.config.getOrNull(SemanticsActions.RequestFocus) != null }
        log("focus smoke: clickables=${clickableNodes.size}, 带 RequestFocus 语义=$focusableCount")
        assertEquals("所有可点击控件都应带 RequestFocus（真机可聚焦）", clickableNodes.size, focusableCount)
        // 默认焦点是播放钮（代码事实，非本环境可观测）：第一个可聚焦节点为播放圆钮。
        val firstTitleRow = clickableNodes.filter { it.boundsInRoot.top < 700f }.minByOrNull { it.boundsInRoot.left }
        assertNotNull(firstTitleRow)
        assertEquals("播放钮是最左的标题行控件（默认焦点目标）", 80f, firstTitleRow!!.boundsInRoot.left, 0.5f)

        outDir.mkdirs()
        File(outDir, "new-artist-focus-smoke.txt").writeText(metrics.toString(), Charsets.UTF_8)
    }

    // ── 3) 数据逻辑：陶喆代表专辑固定 + 歌曲排行快照 ──────────────────────────────────────────

    private fun newViewModel(): AppViewModel {
        val app = RuntimeEnvironment.getApplication()
        AppContextHolder.ctx = app
        // 清掉会话，避免 AppViewModel.init 在单测里访问 NAS（与 LyricsToggleViewModelTest 同法）。
        app.getSharedPreferences("fnmusic", 0).edit()
            .remove("showLyrics")
            .remove("showTranslation")
            .remove("token")
            .remove("server")
            .commit()
        return AppViewModel(app)
    }

    @Suppress("UNCHECKED_CAST")
    private fun setBackingField(target: Any, name: String, value: Any?) {
        // Kotlin `by mutableStateOf(...)` 属性在类里的真实字段名是 `<name>$delegate`。
        val field = runCatching { target.javaClass.getDeclaredField(name) }
            .getOrElse { target.javaClass.getDeclaredField("$name\$delegate") }
        field.isAccessible = true
        field.set(target, value)
    }

    private fun cardWorthyIntro(name: String, artistName: String): AlbumIntroStore.Intro =
        AlbumIntroStore.Intro(
            name = name,
            artist = artistName,
            text = "这是一段用于离线验收的专辑编辑手记正文，长度超过六十个字，确保能通过 hasCardWorthy 的大卡门槛。" +
                "它描述专辑的创作背景、编曲层次和听感，足够撑起代表专辑卡片的三行简介。",
            short = null,
            url = null,
        )

    @Test
    fun taoZheFeaturedAlbumsArePinned() {
        val vm = newViewModel()
        try {
            // 其它歌手：无 intro 数据 → 代表专辑为空（走 introAlbums 逻辑）。
            val jay = Artist("a-jay", "周杰伦", null)
            val jayAlbums = listOf(
                album("al-jay1", "范特西", "2001", "周杰伦"),
                album("al-jay2", "叶惠美", "2003", "周杰伦"),
                album("al-jay3", "七里香", "2004", "周杰伦"),
            )
            assertTrue("无 intro 时其它歌手代表专辑为空", vm.featuredAlbums(jay, jayAlbums).isEmpty())

            // 陶喆：顺序固定《黑色柳丁》《I'm O.K.》，与入参顺序无关，也不需要 intro。
            val shuffled = listOf(albums[3], albums[1], albums[4], albums[0], albums[2])
            val pinned = vm.featuredAlbums(artist, shuffled)
            assertEquals("陶喆代表专辑固定两张且顺序固定", listOf("黑色柳丁", "I'm O.K."), pinned.map { it.name })

            // 只找到其中一张时只返回找到的那张。
            val onlyHeise = listOf(albums[3], albums[0], albums[2])
            assertEquals(listOf("黑色柳丁"), vm.featuredAlbums(artist, onlyHeise).map { it.name })
            val onlyOk = listOf(albums[3], albums[1], albums[2])
            assertEquals(listOf("I'm O.K."), vm.featuredAlbums(artist, onlyOk).map { it.name })

            // 大小写 / 全角撇号也能命中（featuredAlbumNameKey 归一化）。
            val curly = listOf(album("al-ok2", "I’m O.K.", "1999"), album("al-heise2", "黑色柳丁", "2002"))
            assertEquals(listOf("黑色柳丁", "I’m O.K."), vm.featuredAlbums(artist, curly).map { it.name })

            // 用英文名 David Tao 兜底也能识别为陶喆。
            val david = Artist("a-david", "David Tao", null)
            assertEquals(listOf("黑色柳丁", "I'm O.K."), vm.featuredAlbums(david, albums).map { it.name })
            // 2026-12-29：服务端专辑名仍是 David Tao 时，客户端解析统一显示中文正式名；
            // 其它专辑原样返回（不改 NAS 标签）。
            assertEquals(
                "David Tao 显示为陶喆同名专辑",
                "陶喆同名专辑",
                FnApi.parseAlbum(org.json.JSONObject().put("guid", "al-david-tao").put("name", "David Tao")).name,
            )
            assertEquals(
                "未命中的专辑名原样返回",
                "黑色柳丁",
                FnApi.parseAlbum(org.json.JSONObject().put("guid", "al-heise").put("name", "黑色柳丁")).name,
            )

            // 其它歌手 + intro 数据：仍按 intro 逻辑挑（带介绍且正文够长、哈希取两张）。
            val intros = AlbumIntroStore.Data(
                generated = "test",
                albums = emptyMap(),
                byName = emptyMap(),
                byNameArtist = mapOf(
                    AlbumIntroStore.artistKey("范特西", "周杰伦") to cardWorthyIntro("范特西", "周杰伦"),
                    AlbumIntroStore.artistKey("叶惠美", "周杰伦") to cardWorthyIntro("叶惠美", "周杰伦"),
                    AlbumIntroStore.artistKey("七里香", "周杰伦") to cardWorthyIntro("七里香", "周杰伦"),
                ),
            )
            setBackingField(vm, "intros", mutableStateOf(intros))
            val viaIntro = vm.featuredAlbums(jay, jayAlbums)
            assertEquals("有 intro 的其它歌手仍走 introAlbums 取两张", 2, viaIntro.size)
            assertTrue("只从带介绍的专辑里挑", viaIntro.all { it.name in setOf("范特西", "叶惠美", "七里香") })
            // 陶喆即使有 intro 也优先固定两张。
            assertEquals(
                listOf("黑色柳丁", "I'm O.K."),
                vm.featuredAlbums(artist, albums.map { a -> if (a.name == "黑色柳丁" || a.name == "I'm O.K.") a else a }).map { it.name },
            )
            // introOf 取到的就是手记正文（没有介绍时为 null）。
            assertTrue("introOf 取到正文", (vm.introOf(jayAlbums[0]) ?: "").length >= AlbumIntroStore.MIN_CARD_BODY)
            assertEquals(null, vm.introOf(albums[0]))
            log("featuredAlbums: 陶喆=[黑色柳丁, I'm O.K.]（顺序固定/缺一张/归一化/David Tao 兜底）；其它歌手仍走 introAlbums")
        } finally {
            vm.player.player.release()
        }
    }

    @Test
    fun artistRankedTracksUsesPlayCountSnapshotAndCapsAt14() {
        val vm = newViewModel()
        try {
            val twenty = (0 until 20).map { i ->
                Track("g-$i", "曲目$i", null, null, listOf(artist), 180_000L, i + 1, 1, false)
            }
            // 空 playCounts：保持原顺序，最多 14 首。
            val empty = vm.artistRankedTracks(twenty)
            assertEquals("空 playCounts 最多 14 首", 14, empty.size)
            assertEquals("空 playCounts 保持原序", (0 until 14).map { "g-$it" }, empty.map { it.guid })

            // 非空快照：按次数稳定降序，同次数保持原序；最多 14 首。
            setBackingField(
                vm,
                "playCounts",
                mutableStateOf(mapOf("g-3" to 5, "g-1" to 2, "g-2" to 2, "g-10" to 1)),
            )
            val ranked = vm.artistRankedTracks(twenty)
            assertEquals("按计数排序后仍最多 14 首", 14, ranked.size)
            assertEquals("按播放次数稳定降序（同次数保持原序）", "g-3", ranked[0].guid)
            assertEquals("g-1 在 g-2 前（同为 2 次、原序在前）", listOf("g-1", "g-2"), ranked.subList(1, 3).map { it.guid })
            assertEquals("g-10 紧随其后", "g-10", ranked[3].guid)
            assertEquals("无记录曲目保持原序", listOf("g-0", "g-4", "g-5"), ranked.subList(4, 7).map { it.guid })
            assertFalse("被截掉的曲目（g-17/g-18/g-19）不在结果中", ranked.any { it.guid in setOf("g-17", "g-18", "g-19") })
            // 少于 14 首时全部返回。
            assertEquals(3, vm.artistRankedTracks(twenty.take(3)).size)
            log("artistRankedTracks: 空快照保序+take(14)；非空快照稳定降序+take(14)；短列表原样返回")
        } finally {
            vm.player.player.release()
        }
    }

    /**
     * 2026-12-28 真机缺陷回归：焦点回到最左卡时，旧实现（animateScrollToItem / 默认
     * bringIntoView）把左内边距一起滚走，代表专辑 / 专辑整排贴到屏幕左边界（x=0）。
     * 横向露出必须把左右 80px 当安全区：卡片在 x=0 时要滚回 x=80，而不是停在 0。
     */
    @Test
    fun horizontalRevealKeepsAlbumMargins() {
        // 专辑卡（320 宽）在旧实现下被对齐到视口左边 → 应向右（负滚动）补回 80。
        assertEquals(
            "卡片贴左边界时应滚回 80 左边距",
            -80f,
            artistRevealDelta(
                itemOffsetPx = 0f,
                itemSizePx = 320f,
                viewportStartOffsetPx = 0,
                viewportSizePx = 1920,
                edgeInsetPx = 80f,
            ),
            0.01f,
        )
        // 卡片已经完整落在 [80, 1840] 内：不动（不能因为「可见」就重新对齐到 0）。
        assertEquals(
            "卡片已在安全区内不应滚动",
            0f,
            artistRevealDelta(
                itemOffsetPx = 80f,
                itemSizePx = 560f,
                viewportStartOffsetPx = 0,
                viewportSizePx = 1920,
                edgeInsetPx = 80f,
            ),
            0.01f,
        )
        // 右侧溢出：往右滚出 overflow 量，保留 80 右边距。
        assertEquals(
            "卡片右侧超过 1840 时应向左滚出 120",
            120f,
            artistRevealDelta(
                itemOffsetPx = 1400f,
                itemSizePx = 560f,
                viewportStartOffsetPx = 0,
                viewportSizePx = 1920,
                edgeInsetPx = 80f,
            ),
            0.01f,
        )
        // contentPadding 的 viewportStartOffset 计入后，左边距仍按屏幕坐标 80 判断
        // （offset=0、viewportStart=-80 等价于卡片正好在屏幕 x=80）。
        assertEquals(
            "viewportStartOffset 参与屏幕坐标换算",
            0f,
            artistRevealDelta(
                itemOffsetPx = 0f,
                itemSizePx = 320f,
                viewportStartOffsetPx = -80,
                viewportSizePx = 1920,
                edgeInsetPx = 80f,
            ),
            0.01f,
        )
    }
}
