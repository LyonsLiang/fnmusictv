package cn.fnnas.fnmusictv

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.mocharealm.accompanist.lyrics.core.model.ISyncedLine
import com.mocharealm.accompanist.lyrics.core.model.SyncedLyrics
import com.mocharealm.accompanist.lyrics.core.model.synced.SyncedLine
import com.mocharealm.accompanist.lyrics.ui.composable.lyrics.KaraokeLyricsView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class LyricScrollTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun gapKeepsPreviousLine_andScrollAnimates() {
        val lines: List<ISyncedLine> = listOf(
            SyncedLine("第一行", null, 0, 1000),
            SyncedLine("第二行", null, 1300, 2300),
            SyncedLine("第三行", null, 3000, 4000),
            SyncedLine("第四行", null, 5000, 6000),
        )
        val lyrics = SyncedLyrics(lines = lines, title = "t", id = "i", artists = emptyList())
        val listState = LazyListState()
        val position = mutableLongStateOf(0L)
        rule.mainClock.autoAdvance = false
        rule.setContent {
            Box(Modifier.size(900.dp, 700.dp)) {
                KaraokeLyricsView(
                    listState = listState,
                    lyrics = lyrics,
                    currentPosition = { position.longValue.toInt() },
                    onLineClicked = {},
                    onLinePressed = {},
                    modifier = Modifier.fillMaxSize(),
                    useBlurEffect = false,
                    showTranslation = false,
                    showPhonetic = false,
                    blendMode = BlendMode.SrcOver,
                    offset = 0.dp,
                    keepAliveZone = 0.dp,
                    hidePlayedLines = false,
                    lineVerticalPadding = 42.dp,
                )
            }
        }
        rule.waitForIdle()

        // 第一行结束后、第二行开始前有 300ms 空档：仍锚定第一行，不能提前滚到第二行。
        rule.runOnUiThread { position.longValue = 1000L }
        rule.mainClock.advanceTimeBy(200)
        rule.waitForIdle()
        assertEquals(0, listState.firstVisibleItemIndex)
        assertEquals(0, listState.firstVisibleItemScrollOffset)

        // 第二行 start（1300ms）：开始 320ms 整列上滚，中途应处于动画中间位置。
        rule.runOnUiThread { position.longValue = 1300L }
        rule.mainClock.advanceTimeBy(16)
        rule.waitForIdle()
        val earlyOffset = listState.firstVisibleItemScrollOffset
        rule.mainClock.advanceTimeBy(160)
        rule.waitForIdle()
        val midIndex = listState.firstVisibleItemIndex
        val midOffset = listState.firstVisibleItemScrollOffset
        rule.mainClock.advanceTimeBy(600)
        rule.waitForIdle()
        assertEquals("滚动结束应锚定第二行", 1, listState.firstVisibleItemIndex)
        assertTrue("切行后应立即开始滚动", earlyOffset > 0 || midOffset > 0)
        assertEquals("动画中途仍应从第一行滚出", 0, midIndex)
        assertTrue("动画中途应在起点与终点之间", midOffset > earlyOffset && midOffset > 0)
    }
}
