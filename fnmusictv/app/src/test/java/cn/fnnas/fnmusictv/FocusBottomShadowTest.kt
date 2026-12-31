package cn.fnnas.fnmusictv

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import cn.fnnas.fnmusictv.player.PlayMode
import cn.fnnas.fnmusictv.ui.components.focusBottomShadow
import cn.fnnas.fnmusictv.ui.components.rememberFocusShadow
import cn.fnnas.fnmusictv.ui.player.PlayerControlBar
import cn.fnnas.fnmusictv.ui.player.PlayerControlPreviewFocus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 焦点底部阴影（44.72，用户 5 层 CSS）的离线回归：
 *  - 必须走预烘焙位图：直接在窗口 Canvas 上按 8 步叠加 0.053 层时每步 alpha≈2/255，累积不起来
 *    （实测峰值只有 0.32），预烘焙后峰值≈0.41、长尾到 20px 外仍有阴影；
 *  - clipOut 挖掉按钮外形：半透明聚焦底（34% 白）内部不被投影压暗；
 *  - 2026-12-31 用户要求「音频增益的阴影去掉」：增益收起 / 展开聚焦时下方、两侧、上方都不再有阴影，
 *    其余按钮（翻译）仍保留同样的底部阴影。
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
class FocusBottomShadowTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val bg = 0xFF535353.toInt()
    private val bgLum = 83f

    private fun capture(content: @androidx.compose.runtime.Composable () -> Unit): Bitmap {
        rule.setContent { content() }
        rule.waitForIdle()
        val decor: View = rule.activity.window.decorView
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, 1920, 1080)
        val bitmap = Bitmap.createBitmap(1920, 1080, Bitmap.Config.ARGB_8888)
        decor.draw(Canvas(bitmap))
        return bitmap
    }

    private fun lum(bitmap: Bitmap, x: Int, y: Int): Float {
        val c = bitmap.getPixel(x, y)
        return (AndroidColor.red(c) + AndroidColor.green(c) + AndroidColor.blue(c)) / 3f
    }

    private fun alphaAt(bitmap: Bitmap, x: Int, y: Int): Float = 1f - lum(bitmap, x, y) / bgLum

    /** 离屏渲染真实控制栏：背景纯色，便于断言按钮外区域是否被阴影压暗。 */
    private fun focusBar(
        preview: PlayerControlPreviewFocus,
        expanded: Boolean,
    ): Bitmap {
        val requesters = List(11) { FocusRequester() }
        return capture {
            Box(
                Modifier.fillMaxSize().background(Color(bg)),
                contentAlignment = Alignment.BottomCenter,
            ) {
                PlayerControlBar(
                    positionMs = { 0L },
                    durationMs = 245_000L,
                    isPlaying = false,
                    favorite = false,
                    queueCount = 3,
                    gainLevel = if (expanded) 7 else 6,
                    gainExpanded = expanded,
                    showTranslation = true,
                    showLyrics = true,
                    playMode = PlayMode.ListLoop,
                    queuePage = false,
                    progressFocus = requesters[0],
                    translationFocus = requesters[1],
                    shuffleFocus = requesters[2],
                    repeatAllFocus = requesters[3],
                    repeatOneFocus = requesters[4],
                    favoriteFocus = requesters[5],
                    gainFocus = requesters[6],
                    lyricsFocus = requesters[7],
                    queueFocus = requesters[8],
                    introFocus = requesters[9],
                    queueCoverFocus = requesters[10],
                    previewFocused = preview,
                    onInteraction = {},
                    onSeekBy = {},
                    onSeekTo = {},
                    onToggleFavorite = {},
                    onToggleTranslation = {},
                    onToggleLyrics = {},
                    onSelectPlayMode = {},
                    onOpenQueue = {},
                    onOpenInfo = {},
                    onGainClick = {},
                    onGainStep = {},
                )
            }
        }
    }

    @Test
    fun prebakedShadowAccumulatesPeakAndTail() {
        val bitmap = capture {
            Box(Modifier.fillMaxSize().background(Color(bg))) {
                Box(
                    Modifier
                        .offset(100.dp, 100.dp)
                        .size(70.dp)
                        .focusBottomShadow(
                            progress = { 1f },
                            shadow = rememberFocusShadow(70f, 70f, 35f),
                        )
                        .background(Color.White)
                )
            }
        }
        // 按钮底边 y=170；1px 下方峰值（名义 layer1+3×0.053 ≈ 0.42；旧 live 路径只有 ~0.32）。
        val peak = alphaAt(bitmap, 135, 171)
        assertTrue("peak alpha $peak should be near 0.42 (pre-baked)", peak > 0.37f)
        // 20px 下方仍有长尾（旧 live 路径近乎归零）。
        val tail = alphaAt(bitmap, 135, 190)
        assertTrue("tail alpha $tail should be visible", tail > 0.03f)
    }

    @Test
    fun clipOutKeepsTranslucentFocusFillClean() {
        val bitmap = capture {
            Box(Modifier.fillMaxSize().background(Color(bg))) {
                Box(
                    Modifier
                        .offset(100.dp, 100.dp)
                        .size(70.dp)
                        .focusBottomShadow(
                            progress = { 1f },
                            shadow = rememberFocusShadow(70.dp.value, 70.dp.value, 35.dp.value),
                        )
                        .background(Color.White.copy(alpha = 0.34f))
                )
            }
        }
        val top = lum(bitmap, 135, 120)
        val bottom = lum(bitmap, 135, 165)
        // 34% 白叠在 83 上 ≈ 141.5；底部不应被投影透入而变暗。
        assertTrue("translucent fill top $top should be ~142", kotlin.math.abs(top - 141.5f) < 3f)
        assertEquals("clipOut should keep bottom fill same as top", top, bottom, 2f)
    }

    @Test
    fun gainCollapsedFocusHasNoShadow() {
        val bitmap = focusBar(PlayerControlPreviewFocus.Gain, expanded = false)
        // 先确认预览确实处于「增益聚焦」终态（聚焦白底 #F5F2EC），否则「无阴影」断言可能是空跑。
        assertTrue("gain should be in focused state", lum(bitmap, 1778, 832) > 230f)
        // 增益圆钮底边 y=867；原阴影在 868..896 之间（峰值 0.41），现在应还原为纯背景。
        for (y in intArrayOf(868, 872, 880, 890, 895)) {
            val a = alphaAt(bitmap, 1805, y)
            assertTrue("collapsed gain shadow at y=$y should be gone (alpha=$a)", a < 0.012f)
        }
        // 两侧 / 上方的 CSS 光晕也一并去掉。
        assertTrue("gain side halo should be gone", alphaAt(bitmap, 1845, 830) < 0.012f)
    }

    @Test
    fun gainExpandedFocusHasNoShadow() {
        val bitmap = focusBar(PlayerControlPreviewFocus.Gain, expanded = true)
        // 确认展开胶囊确实渲染（底部填充 #F5F2EC）；展开态聚焦除阴影外没有别的视觉差异。
        assertTrue("expanded gain capsule should be rendered", lum(bitmap, 1778, 832) > 230f)
        // 展开胶囊底边 y=867：下方不应再有长尾。
        for (y in intArrayOf(868, 872, 880, 890, 895)) {
            val a = alphaAt(bitmap, 1805, y)
            assertTrue("expanded gain shadow at y=$y should be gone (alpha=$a)", a < 0.012f)
        }
        // 胶囊顶 y=633：旧实现的顶光晕实测在 y≈628..632（最大 α≈0.053，y=625 仅 0.010 抓不到），
        // 所以回归点取 629/630/632；右侧同样不应有侧光晕。
        for (y in intArrayOf(629, 630, 632)) {
            val a = alphaAt(bitmap, 1805, y)
            assertTrue("expanded gain top halo at y=$y should be gone (alpha=$a)", a < 0.012f)
        }
        assertTrue("expanded gain side halo should be gone", alphaAt(bitmap, 1845, 750) < 0.012f)
    }

    @Test
    fun translationFocusStillHasBottomShadow() {
        val bitmap = focusBar(PlayerControlPreviewFocus.Translation, expanded = false)
        // 翻译圆钮（x=1300..1370 / y=797..867）仍带 5 层 CSS 底部阴影：下方峰值与 20px 长尾。
        val peak = alphaAt(bitmap, 1335, 872)
        val tail = alphaAt(bitmap, 1335, 890)
        assertTrue("translation shadow peak $peak should still be visible", peak > 0.25f)
        assertTrue("translation shadow tail $tail should still be visible", tail > 0.02f)
    }
}
