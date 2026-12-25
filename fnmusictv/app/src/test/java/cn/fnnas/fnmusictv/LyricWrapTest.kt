package cn.fnnas.fnmusictv

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeSyllable
import com.mocharealm.accompanist.lyrics.ui.composable.lyrics.WrappedLine
import com.mocharealm.accompanist.lyrics.ui.composable.lyrics.calculateGreedyWrappedLines
import com.mocharealm.accompanist.lyrics.ui.composable.lyrics.measureSyllablesAndDetermineAnimation
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 在线 YRC 里整句只有一个时间标记的行（例如版权信息行）会变成「单个音节」，
 * 它的宽度远超一整行。重构前 `calculateGreedyWrappedLines` 会把这个音节整块放进一行，
 * 文字被右侧裁掉；这里验证它会被拆成多行且每行都不超宽。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class LyricWrapTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun oversizedSingleSyllableIsWrappedIntoLines() {
        val availableWidthPx = 833f
        var wrapped by mutableStateOf<List<WrappedLine>?>(null)
        rule.setContent {
            val measurer = rememberTextMeasurer()
            LaunchedEffect(Unit) {
                val style = TextStyle(
                    fontSize = 74.sp,
                    lineHeight = 92.sp,
                    fontWeight = FontWeight.Bold,
                )
                val spaceWidth = measurer.measure(" ", style).size.width.toFloat()
                val syllables = listOf(
                    KaraokeSyllable(" 作词 : Adam Young/Matthew Thiessen/Brian Lee", 0, 1000)
                )
                val layouts = measureSyllablesAndDetermineAnimation(
                    syllables = syllables,
                    textMeasurer = measurer,
                    style = style,
                    phoneticStyle = style,
                    isAccompanimentLine = false,
                    spaceWidth = spaceWidth,
                )
                wrapped = calculateGreedyWrappedLines(layouts, availableWidthPx, measurer, style)
            }
        }
        rule.waitUntil(5_000) { wrapped != null }
        val lines = wrapped!!
        assertTrue("超长单音节应被拆成多行，实际 ${lines.size} 行", lines.size > 1)
        lines.forEach { line ->
            assertTrue(
                "每行宽度不应超过可用宽度：${line.totalWidth} > $availableWidthPx",
                line.totalWidth <= availableWidthPx + 1f,
            )
        }
        val joined = lines.joinToString("") { line -> line.syllables.joinToString("") { it.syllable.content } }
        assertTrue("拆行后文字不应丢失", joined.replace(" ", "").contains("作词"))
        assertTrue("拆行后文字不应丢失", joined.replace(" ", "").contains("BrianLee"))
    }
}
