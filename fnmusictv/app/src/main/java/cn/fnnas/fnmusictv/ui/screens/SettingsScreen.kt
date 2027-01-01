package cn.fnnas.fnmusictv.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.BuildConfig
import cn.fnnas.fnmusictv.data.FnSession
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.LocalNavUpFocus
import cn.fnnas.fnmusictv.ui.LocalPageFocus
import cn.fnnas.fnmusictv.ui.components.FnIcons
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import cn.fnnas.fnmusictv.ui.theme.Palette

/**
 * 设置页（参考图 12）。
 *
 * 实测（1920×1080，1dp = 1px）：
 * - 左侧头像占位 540×540 @ (260,247)，由描边圆环 + 人形剪影组成（#3A3A3C）；
 * - 右侧列表 x=1080、宽 760、首行顶 186；行高 66、圆角 33、行距 14、底色 #2E2E30；
 * - 行内：标签 27 Medium 左侧内边距 22；值 25 灰；右侧箭头 20；
 * - 分组标题 26 灰，与上一行间距 48。
 */
@Composable
fun SettingsScreen(vm: AppViewModel) {
    var labOpen by remember { mutableStateOf(false) }
    // 实验室：占位开关（只存在内存里，纯占位，后续替换成真功能）。
    var labA by remember { mutableStateOf(false) }
    var labB by remember { mutableStateOf(false) }
    // 顶栏 ↓ / 进入本页的落点 = 第一行；首行 ↑ 回顶栏「设置」。
    val pageFocus = LocalPageFocus.current
    val navUp = LocalNavUpFocus.current

    // 五个选项各自的焦点点（账户 / 检查更新 / 关于 / 退出登录 / 实验室）。
    // 显式 up/down 链，不用几何搜索：否则「关于 ↑」会跑到顶栏第一项「主页」（已知问题）。
    val rowRequests = remember { List(5) { FocusRequester() } }
    // 第一行挂的是 PageWithNav 的 LocalPageFocus（顶栏 ↓ 的落点），所以它的 requester 要用那一枚。
    fun requesterOf(index: Int): FocusRequester? = if (index == 0) pageFocus else rowRequests.getOrNull(index)
    fun upOf(index: Int): FocusRequester? = if (index == 0) navUp else requesterOf(index - 1)
    fun downOf(index: Int): FocusRequester? = requesterOf(index + 1)

    // 进入设置页：焦点直接落到第一个选项（用户要求，与其他页「先进顶栏」不同）。
    // 延时 60ms 等 PageWithNav 的顶栏聚焦先发生、行节点挂上 requester。
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(60)
        requesterOf(0)?.let { runCatching { it.requestFocus() } }
    }

    Box(Modifier.fillMaxSize().background(Palette.Bg)) {
        ProfilePlaceholder()

        Column(Modifier.padding(start = 1080.dp, top = 190.dp).width(760.dp)) {
            SectionLabel("账户")
            Spacer(Modifier.height(15.dp))
            SettingsRow(
                label = "账户",
                value = FnSession.userName ?: cn.fnnas.fnmusictv.data.Prefs.username,
                requester = pageFocus,
                upFocus = upOf(0),
                downFocus = downOf(0),
            ) { vm.openLogin() }

            Spacer(Modifier.height(48.dp))
            SectionLabel("通用")
            Spacer(Modifier.height(15.dp))
            SettingsRow(
                label = "检查更新",
                value = "v${BuildConfig.VERSION_NAME}",
                requester = requesterOf(1),
                upFocus = upOf(1),
                downFocus = downOf(1),
            ) { vm.checkForUpdates() }
            Spacer(Modifier.height(14.dp))
            SettingsRow(
                label = "关于",
                value = "",
                requester = requesterOf(2),
                upFocus = upOf(2),
                downFocus = downOf(2),
            ) {
                vm.toast = "服务端 ${FnSession.serverVersion ?: "-"} · 飞牛音乐 ${BuildConfig.VERSION_NAME}"
            }
            Spacer(Modifier.height(14.dp))
            SettingsRow(
                label = "退出登录",
                value = "",
                requester = requesterOf(3),
                upFocus = upOf(3),
                downFocus = downOf(3),
            ) { vm.logout() }

            Spacer(Modifier.height(48.dp))
            SectionLabel("实验室")
            Spacer(Modifier.height(15.dp))
            SettingsRow(
                label = "实验室",
                value = "",
                requester = requesterOf(4),
                upFocus = upOf(4),
                downFocus = downOf(4),
            ) { labOpen = true }
            Spacer(Modifier.height(60.dp))
        }

        if (labOpen) {
            LabPanel(
                onClose = {
                    labOpen = false
                    // 关面板后焦点还回「实验室」行，否则焦点悬空（下一次按键无处可去）。
                    requesterOf(4)?.let { runCatching { it.requestFocus() } }
                },
                a = labA, onA = { labA = !labA },
                b = labB, onB = { labB = !labB },
            )
        }
    }
}

/**
 * 实验室面板（占位）：预设两条无用开关，方便以后挂真功能。
 * 返回键关闭；打开时焦点落到第一行，保证焦点链不丢。
 */
@Composable
private fun LabPanel(onClose: () -> Unit, a: Boolean, onA: () -> Unit, b: Boolean, onB: () -> Unit) {
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { first.requestFocus() } }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xB3000000))
            .onPreviewKeyEvent { e ->
                if (e.type == KeyEventType.KeyDown && (e.key == Key.Back || e.key == Key.Escape)) {
                    onClose(); true
                } else {
                    false
                }
            },
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        Column(
            Modifier
                .width(820.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xF21C1C1E))
                .padding(horizontal = 40.dp, vertical = 36.dp),
        ) {
            StretchedText("实验室", style = TextStyle(fontFamily = SfProFontFamily, fontSize = 40.sp, color = Color.White, fontWeight = FontWeight.Bold))
            Spacer(Modifier.height(8.dp))
            StretchedText(
                "这里的开关都是占位，用来验证后续实验性功能的位置与焦点链。",
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 22.sp, color = Color(0xFF8E8E90)),
            )
            Spacer(Modifier.height(26.dp))
            LabRow("实验一 · 卡片聚焦动效 2.0", "占位功能，暂不影响任何界面", a, onA, first)
            Spacer(Modifier.height(14.dp))
            LabRow("实验二 · 歌词平滑滚动", "占位功能，暂不影响任何界面", b, onB, null)
            Spacer(Modifier.height(28.dp))
            StretchedText(
                "按「返回」关闭",
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 20.sp, color = Color(0xFF7E7E80)),
            )
        }
    }
}

@Composable
private fun LabRow(label: String, desc: String, checked: Boolean, onToggle: () -> Unit, requester: FocusRequester?) {
    var focused by remember { mutableStateOf(false) }
    val base = Modifier
        .width(740.dp)
        .height(88.dp)
        .clip(RoundedCornerShape(18.dp))
        .background(if (focused) Color(0xFF3A3A3C) else Color(0xFF2A2A2C))
        .onFocusChanged { focused = it.isFocused }
    val withFocus = if (requester != null) base.focusRequester(requester) else base
    Row(
        withFocus
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onToggle)
            .padding(horizontal = 24.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            StretchedText(label, style = TextStyle(fontFamily = SfProFontFamily, fontSize = 27.sp, color = Color.White, fontWeight = FontWeight.Medium))
            Spacer(Modifier.height(4.dp))
            StretchedText(desc, style = TextStyle(fontFamily = SfProFontFamily, fontSize = 20.sp, color = Color(0xFF9A9A9C)))
        }
        Box(
            Modifier
                .width(74.dp)
                .height(38.dp)
                .clip(RoundedCornerShape(19.dp))
                .background(if (checked) Color(0xFF34C759) else Color(0xFF4A4A4C)),
        ) {
            Box(
                Modifier
                    .padding(start = if (checked) 40.dp else 4.dp, top = 4.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
    }
}

/** 参考图的账户占位：描边圆环 + 实心人形。 */
@Composable
private fun ProfilePlaceholder() {
    Box(
        Modifier
            .padding(start = 260.dp, top = 247.dp)
            .size(540.dp),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val s = size.minDimension
            val ink = Color(0xFF3A3A3C)
            drawCircle(
                color = ink,
                radius = s * 0.47f,
                center = Offset(s / 2, s / 2),
                style = Stroke(width = s * 0.055f),
            )
            // 头
            drawCircle(color = ink, radius = s * 0.105f, center = Offset(s * 0.5f, s * 0.40f))
            // 肩
            val body = androidx.compose.ui.graphics.Path().apply {
                moveTo(s * 0.27f, s * 0.76f)
                cubicTo(s * 0.29f, s * 0.60f, s * 0.40f, s * 0.55f, s * 0.5f, s * 0.55f)
                cubicTo(s * 0.60f, s * 0.55f, s * 0.71f, s * 0.60f, s * 0.73f, s * 0.76f)
                close()
            }
            drawPath(body, ink)
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    StretchedText(
        text,
        style = TextStyle(fontFamily = SfProFontFamily, fontSize = 26.sp, color = Color(0xFF8E8E90)),
    )
}

@Composable
private fun SettingsRow(
    label: String,
    value: String,
    requester: FocusRequester? = null,
    upFocus: FocusRequester? = null,
    downFocus: FocusRequester? = null,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    var focused by remember { mutableStateOf(false) }
    Row(
        Modifier
            .width(760.dp)
            .height(66.dp)
            .clip(RoundedCornerShape(33.dp))
            .background(if (focused) Color(0xFF4A4A4C) else Color(0xFF2E2E30))
            .then(if (requester != null) Modifier.focusRequester(requester) else Modifier)
            .then(
                if (upFocus != null || downFocus != null) Modifier.focusProperties {
                    if (upFocus != null) up = upFocus
                    if (downFocus != null) down = downFocus
                } else Modifier
            )
            .onFocusChanged { focused = it.isFocused }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 22.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        StretchedText(label, style = TextStyle(fontFamily = SfProFontFamily, fontSize = 28.sp, color = Color.White, fontWeight = FontWeight.Medium))
        Spacer(Modifier.weight(1f))
        if (value.isNotBlank()) {
            StretchedText(value, style = TextStyle(fontFamily = SfProFontFamily, fontSize = 25.sp, color = Color(0xFFB8B8BA)))
            Spacer(Modifier.width(14.dp))
        }
        FnIcons.ChevronRight(20.dp, Color(0xFFB8B8BA))
    }
}
