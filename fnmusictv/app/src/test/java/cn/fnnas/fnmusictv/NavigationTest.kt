package cn.fnnas.fnmusictv

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * 遥控器按键冒烟：真实 App 冷启动（Robolectric 里没有已保存会话 → 停在登录页），
 * 连按方向/确认/返回不崩溃，登录页仍可渲染。
 *
 * 说明：Robolectric 不会派发窗口焦点事件，Compose 焦点树在此环境下不完整，
 * 因此本用例不断言"焦点落在哪个节点"——焦点行为以真机（MuMu / 电视）验证为准，
 * 见 docs/qa-device.md 阶段五。
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w1920dp-h1080dp-mdpi")
@OptIn(ExperimentalTestApi::class)
class NavigationTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private fun press(key: Key) {
        composeRule.onRoot().performKeyInput { pressKey(key) }
        composeRule.waitForIdle()
    }

    @Test
    fun remoteKeysDoNotCrash() {
        // 新装用户：没有 token，启动后应当是登录页。
        composeRule.waitUntil(timeoutMillis = 40_000) {
            composeRule.onAllNodes(hasText("登录")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.activity.window.decorView.dispatchWindowFocusChanged(true)
        composeRule.waitForIdle()

        // 登录页上的按键：移动焦点、进入/退出编辑、回到表单首项。
        press(Key.DirectionDown)
        println("[Nav] focused nodes after DPAD_DOWN: ${composeRule.onAllNodes(isFocused()).fetchSemanticsNodes().size}")
        press(Key.DirectionRight)
        press(Key.DirectionLeft)
        press(Key.DirectionUp)
        press(Key.Enter)
        press(Key.Back)
        press(Key.DirectionDown)
        press(Key.Back)

        composeRule.waitForIdle()
        // 标题与「登录」按钮都是这段文字，所以按节点数断言。
        assertTrue(composeRule.onAllNodes(hasText("登录")).fetchSemanticsNodes().isNotEmpty())
        assertFalse(composeRule.activity.isFinishing)
    }
}
