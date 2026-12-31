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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import cn.fnnas.fnmusictv.ui.components.focusBottomShadow
import cn.fnnas.fnmusictv.ui.components.focusBottomShadowTall
import cn.fnnas.fnmusictv.ui.components.rememberFocusShadow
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
 *  - 增益 70×234 预烘焙阴影在 70×70 收起态按底边对齐且不向上溢出。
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
    fun tallShadowAnchorsToBottomWhenCollapsed() {
        val bitmap = capture {
            Box(Modifier.fillMaxSize().background(Color(bg))) {
                Box(
                    Modifier
                        .offset(100.dp, 100.dp)
                        .size(70.dp)
                        .focusBottomShadowTall(
                            progress = { 1f },
                            shadow = rememberFocusShadow(70f, 234f, 35f),
                            shadowCapsuleHeight = 234f,
                        )
                        .background(Color.White)
                )
            }
        }
        // 70×70 节点用 70×234 预烘焙阴影：底边仍对齐当前节点底边，峰值/长尾与 70 圆钮一致。
        val peak = alphaAt(bitmap, 135, 171)
        val tail = alphaAt(bitmap, 135, 190)
        assertTrue("tall shadow peak $peak should be near 0.42", peak > 0.37f)
        assertTrue("tall shadow tail $tail should be visible", tail > 0.03f)
        // 234 胶囊的顶部光晕不应提前出现在收起态上方。
        val above = alphaAt(bitmap, 135, 90)
        assertTrue("tall shadow above $above should be ~0", above < 0.02f)
    }
}
