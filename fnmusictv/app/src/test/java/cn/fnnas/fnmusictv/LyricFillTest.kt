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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.ui.player.PlayerColors
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import com.mocharealm.accompanist.lyrics.core.model.synced.SyncedLine
import com.mocharealm.accompanist.lyrics.ui.composable.lyrics.SyncedLineText
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 回归：LRC 回落路径的非当前行必须是「实心 28% 白」，不能只剩描边（空心字）。
 *
 * 2026-12-21 真机 / 离屏复现：在 KaraokeLyricsView 的 LazyColumn 里，给描边层 + 填充层
 * 传半透明颜色时，填充层会被吞掉，只剩 28% 的描边。修复是主行颜色保持不透明，把 28%
 * 加在整行（描边 + 填充）外层的 graphicsLayer alpha 上。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class LyricFillTest {

    @Test
    fun unfocusedSyncedLineHasSolidFill() {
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
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val composeView = ComposeView(activity)
        activity.setContentView(composeView)
        composeView.setContent {
            Box(Modifier.fillMaxSize().background(background)) {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(3) { index ->
                        SyncedLineText(
                            line = SyncedLine("重重重", null, index * 100000, (index + 1) * 100000),
                            isLineRtl = false,
                            textStyle = style,
                            textColor = PlayerColors.Text,
                            isFocused = index == 0,
                            showTranslation = false,
                            lineVerticalPadding = 42.dp,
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

        // 逐行扫描出每条歌词的墨迹带（居中 x 范围 0..1000 足够覆盖「重重重」）。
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

        // 每行取「最多的非背景色」像素数：实心字时该颜色就是填充色，空心时只剩描边。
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

        val focusedInk = dominantInkCount(bands[0])
        val unfocusedInk = dominantInkCount(bands[1])
        assertTrue("当前行应实心（$focusedInk）", focusedInk > 1000)
        assertTrue(
            "非当前行应实心、不能只剩描边（unfocused=$unfocusedInk focused=$focusedInk）",
            unfocusedInk > focusedInk * 0.75f,
        )
    }

    private fun idle() {
        repeat(20) {
            shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(16))
            Thread.sleep(5)
        }
    }
}
