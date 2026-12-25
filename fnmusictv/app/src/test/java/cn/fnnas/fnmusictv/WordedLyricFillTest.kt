package cn.fnnas.fnmusictv

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.ui.player.PlayerColors
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeAlignment
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeLine
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeSyllable
import com.mocharealm.accompanist.lyrics.ui.composable.lyrics.KaraokeLineText
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 回归（同类问题）：逐字路径 `KaraokeLineText` 的中文未唱行也必须是实心灰，不能只剩描边。
 * 与 `LyricFillTest` 的 LRC 回落路径一起覆盖播放页两条歌词渲染路径。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class WordedLyricFillTest {

    @Test
    fun wordedUnsungChineseLineHasSolidFill() {
        val background = Color(0xFF4C443F)
        val bgPixel = 0xFF4C443F.toInt()
        val style = TextStyle(
            fontFamily = SfProFontFamily,
            color = PlayerColors.Text,
            fontSize = 74.sp,
            lineHeight = 92.sp,
            fontWeight = FontWeight.Bold,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None,
            ),
        )
        val line = KaraokeLine.MainKaraokeLine(
            syllables = listOf(KaraokeSyllable("重重重", 100000, 101000)),
            translation = null,
            alignment = KaraokeAlignment.Unspecified,
            start = 100000,
            end = 101000,
        )
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val composeView = ComposeView(activity)
        activity.setContentView(composeView)
        composeView.setContent {
            Box(Modifier.fillMaxSize().background(background)) {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(2) { index ->
                        KaraokeLineText(
                            line = line,
                            // index 0：已唱完（不透明白）；index 1：未开始（28% 层）
                            currentTimeProvider = { if (index == 0) 100000 else 0 },
                            normalLineTextStyle = style,
                            activeColor = PlayerColors.Text,
                            blendMode = BlendMode.SrcOver,
                            showTranslation = false,
                            showPhonetic = false,
                            lineVerticalPadding = 42.dp,
                            fakeBold = true,
                        )
                    }
                }
            }
        }

        idle()
        val decor: View = activity.window.decorView
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, 1920, 1080)
        idle()
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, 1920, 1080)
        idle()

        val bitmap = Bitmap.createBitmap(1920, 1080, Bitmap.Config.ARGB_8888)
        decor.draw(Canvas(bitmap))

        val bands = mutableListOf<IntRange>()
        var bandStart = -1
        for (y in 0 until bitmap.height) {
            var hasInk = false
            for (x in 0 until 1000) {
                if (bitmap.getPixel(x, y) != bgPixel) {
                    hasInk = true
                    break
                }
            }
            if (hasInk && bandStart < 0) bandStart = y
            if (!hasInk && bandStart >= 0) {
                bands += bandStart until y
                bandStart = -1
            }
        }
        if (bandStart >= 0) bands += bandStart until bitmap.height
        assertTrue("应至少渲染出两行歌词，实际 ${bands.size}", bands.size >= 2)

        fun dominantInkCount(band: IntRange): Int {
            val counts = HashMap<Int, Int>()
            for (y in band) {
                for (x in 0 until 1000) {
                    val c = bitmap.getPixel(x, y)
                    if (c != bgPixel) counts[c] = (counts[c] ?: 0) + 1
                }
            }
            return counts.values.maxOrNull() ?: 0
        }

        val finishedInk = dominantInkCount(bands[0])
        val unsungInk = dominantInkCount(bands[1])
        assertTrue("已唱行应实心（$finishedInk）", finishedInk > 1000)
        assertTrue(
            "未开始的中文逐字行应实心、不能只剩描边（unsung=$unsungInk finished=$finishedInk）",
            unsungInk > finishedInk * 0.75f,
        )
    }

    private fun idle() {
        repeat(20) {
            shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(16))
            Thread.sleep(5)
        }
    }
}
