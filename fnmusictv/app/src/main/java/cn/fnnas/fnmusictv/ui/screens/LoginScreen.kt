package cn.fnnas.fnmusictv.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.R
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.components.isPureLatin
import cn.fnnas.fnmusictv.ui.theme.LocalLatinFontWeight
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import kotlinx.coroutines.delay

/**
 * 登录页（按 `am素材/登录页/登录页.png` 复刻：深黑底 + 品牌 Logo + 圆角深灰输入框 + 粉红胶囊按钮）。
 *
 * 参考图是 2047×1152 的截图，换算到本应用 1920×1080 / density 1 的基准后（×0.938）得到下表数值：
 *
 * - 内容列宽 1114，水平居中；顶部到 Logo 74；
 * - Logo 89×85（`res/drawable-nodpi/login_logo.png`）；
 * - 标题「登录」56 Bold 纯白；副标题「请使用你的 NAS 账号登录」32 #D5D2D0；
 * - 字段标签 32 #E6E2E2（固定 32 行高槽位），标签槽 → 输入框 12；
 * - 输入框 88 高、圆角 10、填充 #191919→#202020 竖向渐变、描边 2 #4A4748，
 *   聚焦描边 6 #FC384C（参考图里 NAS 地址框就是聚焦态）；
 * - 全宽字段（NAS / 密码）宽 1004，右侧 22 间距 + 88 圆钮；双列字段各 545、列距 23；
 * - 复选框行 88 高：左内边距 28、方框 48（圆角 10、选中 #FC384C + 白勾、未选描边 #454344）、
 *   方框 → 文字 24、文字 32 SemiBold；
 * - 状态行 32 #C9C7C6（错误时 #FC384C）；登录钮 88 高胶囊 #FC384C、文字 36 Bold 纯白。
 *
 * 交互沿用上一版：字段只读，OK/回车进入编辑并唤起输入法；编辑中方向键先结束编辑再移动焦点；
 * 返回键先退出编辑。焦点链由显式 focusProperties 指定（满屏根节点下几何搜索不可靠）。
 */
object LoginColors {
    val Background = Color(0xFF050505)
    val SurfaceTop = Color(0xFF191919)
    val SurfaceBottom = Color(0xFF202020)
    val Text = Color(0xFFF2F0EE)
    val Strong = Color(0xFFFFFFFF)
    val Label = Color(0xFFE6E2E2)
    val Muted = Color(0xFFD5D2D0)
    val Status = Color(0xFFC9C7C6)
    val Accent = Color(0xFFFC384C)
    val Border = Color(0xFF4A4748)
    val BorderIdle = Color(0xFF454344)
    val Surface = Color(0xFF262425)
    val ButtonDisabled = Color(0xFF2A2829)
}

/** 登录页版式常量（dp，1920×1080 基准）。 */
private object LoginSpec {
    val COLUMN = 1114.dp
    val FIELD_H = 88.dp
    val FIELD_RADIUS = 10.dp
    val ROUND = 88.dp
    val SQUARE = 48.dp
    val SQUARE_RADIUS = 10.dp
    val FULL_FIELD = 1004.dp
    val COL_GAP = 23.dp
    val ACTION_GAP = 22.dp

    val TOP_TO_LOGO = 74.dp
    val LOGO_TO_TITLE = 36.dp
    val TITLE_TO_SUBTITLE = 25.dp
    val SUBTITLE_TO_LABEL = 62.dp
    val LABEL_TO_FIELD = 12.dp
    val FIELD_TO_LABEL = 9.dp
    val CHECKS_TO_STATUS = 11.dp
    val STATUS_TO_BUTTON = 14.dp
}

/** 登录页的历史记录项（「登录历史」：服务器 + 账号）。 */
data class LoginHistoryEntry(
    val server: String,
    val username: String,
    val useHttps: Boolean,
)

/** 登录页初始状态（由当前会话/上次登录推出，只用于填充表单）。 */
data class LoginFormState(
    val server: String = "",
    val username: String = "",
    val accessCode: String = "",
    val hasSavedPassword: Boolean = false,
    val remember: Boolean = true,
    val useHttps: Boolean = false,
    val history: List<LoginHistoryEntry> = emptyList(),
)

/** 用户按下「登录」时提交的内容。 */
data class LoginSubmission(
    val server: String,
    val username: String,
    val password: String,
    val accessCode: String,
    val remember: Boolean,
    val useHttps: Boolean,
)

@Composable
fun LoginScreen(
    initial: LoginFormState,
    busy: Boolean,
    error: String?,
    onSubmit: (LoginSubmission) -> Unit,
    onBack: (() -> Unit)? = null,
    onClearHistory: () -> Unit = {},
) {
    var server by remember { mutableStateOf(initial.server) }
    var username by remember { mutableStateOf(initial.username) }
    var accessCode by remember { mutableStateOf(initial.accessCode) }
    var password by remember { mutableStateOf("") }
    var rememberLogin by remember { mutableStateOf(initial.remember) }
    var useHttps by remember { mutableStateOf(initial.useHttps) }
    var hasSavedPassword by remember { mutableStateOf(initial.hasSavedPassword) }
    var passwordVisible by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }

    val serverFocus = remember { FocusRequester() }
    val historyFocus = remember { FocusRequester() }
    val usernameFocus = remember { FocusRequester() }
    val accessCodeFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val visibilityFocus = remember { FocusRequester() }
    val rememberFocus = remember { FocusRequester() }
    val httpsFocus = remember { FocusRequester() }
    val loginFocus = remember { FocusRequester() }

    val hasHistory = initial.history.isNotEmpty()
    val statusText = error ?: if (useHttps) "" else "局域网 HTTP 连接未加密"

    BackHandler(enabled = showHistory) { showHistory = false }
    BackHandler(enabled = !showHistory && onBack != null) { onBack?.invoke() }

    LaunchedEffect(Unit) {
        // 首屏焦点：真机/离屏渲染里焦点都可能晚一帧才可用，重试几次再放弃。
        val target = if (initial.server.isBlank()) serverFocus else usernameFocus
        repeat(4) {
            runCatching { target.requestFocus() }
            delay(120)
        }
    }

    Box(
        Modifier.fillMaxSize().background(LoginColors.Background),
    ) {
        Column(
            Modifier
                .width(LoginSpec.COLUMN)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 40.dp)
                .semantics { contentDescription = "登录表单" },
        ) {
            Spacer(Modifier.height(LoginSpec.TOP_TO_LOGO))
            Image(
                painter = painterResource(R.drawable.login_logo),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(89.dp)
                    .height(85.dp),
            )
            Spacer(Modifier.height(LoginSpec.LOGO_TO_TITLE))
            LoginLine(
                text = "登录",
                size = 56,
                color = LoginColors.Strong,
                weight = FontWeight.Bold,
                slot = 56,
                center = true,
            )
            Spacer(Modifier.height(LoginSpec.TITLE_TO_SUBTITLE))
            LoginLine(
                text = "请使用你的 NAS 账号登录",
                size = 32,
                color = LoginColors.Muted,
                slot = 32,
                center = true,
            )

            Spacer(Modifier.height(LoginSpec.SUBTITLE_TO_LABEL))

            // NAS 地址 + 历史
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(LoginSpec.ACTION_GAP),
                verticalAlignment = Alignment.Bottom,
            ) {
                LoginField(
                    value = server,
                    onValueChange = {
                        server = it
                        hasSavedPassword = false
                    },
                    label = "NAS 地址",
                    modifier = Modifier.width(LoginSpec.FULL_FIELD),
                    upFocus = null,
                    downFocus = usernameFocus,
                    rightFocus = historyFocus.takeIf { hasHistory },
                    inputModifier = Modifier.focusRequester(serverFocus).focusProperties {
                        right = if (hasHistory) historyFocus else FocusRequester.Cancel
                        down = usernameFocus
                    },
                )
                RoundActionButton(
                    onClick = { showHistory = true },
                    enabled = hasHistory,
                    modifier = Modifier
                        .size(LoginSpec.ROUND)
                        .semantics { contentDescription = "历史" }
                        .focusProperties {
                            left = serverFocus
                            down = usernameFocus
                        }
                        .focusRequester(historyFocus),
                ) {
                    HistoryIcon(enabled = hasHistory)
                }
            }

            Spacer(Modifier.height(LoginSpec.FIELD_TO_LABEL))

            // 账号 + 安全码
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(LoginSpec.COL_GAP),
            ) {
                LoginField(
                    value = username,
                    onValueChange = {
                        username = it
                        hasSavedPassword = false
                    },
                    label = "账号",
                    modifier = Modifier.weight(1f),
                    upFocus = serverFocus,
                    downFocus = passwordFocus,
                    rightFocus = accessCodeFocus,
                    inputModifier = Modifier.focusRequester(usernameFocus).focusProperties {
                        up = serverFocus
                        right = accessCodeFocus
                        down = passwordFocus
                    },
                )
                LoginField(
                    value = accessCode,
                    onValueChange = { accessCode = it },
                    label = "安全码（未启用可留空）",
                    modifier = Modifier.weight(1f),
                    upFocus = serverFocus,
                    downFocus = passwordFocus,
                    leftFocus = usernameFocus,
                    secret = true,
                    inputModifier = Modifier.focusRequester(accessCodeFocus).focusProperties {
                        up = serverFocus
                        left = usernameFocus
                        down = passwordFocus
                    },
                )
            }

            Spacer(Modifier.height(LoginSpec.FIELD_TO_LABEL))

            // 密码 + 显示
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(LoginSpec.ACTION_GAP),
                verticalAlignment = Alignment.Bottom,
            ) {
                LoginField(
                    value = password,
                    onValueChange = {
                        password = it
                        hasSavedPassword = false
                    },
                    label = "密码",
                    placeholder = "已保存密码".takeIf { hasSavedPassword },
                    modifier = Modifier.width(LoginSpec.FULL_FIELD),
                    upFocus = usernameFocus,
                    downFocus = rememberFocus,
                    rightFocus = visibilityFocus,
                    secret = !passwordVisible,
                    inputModifier = Modifier.focusRequester(passwordFocus).focusProperties {
                        up = usernameFocus
                        right = visibilityFocus
                        down = rememberFocus
                    },
                )
                RoundActionButton(
                    onClick = { passwordVisible = !passwordVisible },
                    modifier = Modifier
                        .size(LoginSpec.ROUND)
                        .semantics { contentDescription = "显示或隐藏密码" }
                        .focusProperties {
                            up = usernameFocus
                            left = passwordFocus
                            down = rememberFocus
                        }
                        .focusRequester(visibilityFocus),
                ) {
                    VisibilityIcon(hidden = passwordVisible)
                }
            }

            Spacer(Modifier.height(LoginSpec.FIELD_TO_LABEL))

            // 保持登录 / HTTPS
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(LoginSpec.COL_GAP),
            ) {
                LoginCheckRow(
                    label = "保持登录",
                    selected = rememberLogin,
                    modifier = Modifier
                        .weight(1f)
                        .focusProperties {
                            up = passwordFocus
                            right = httpsFocus
                            down = httpsFocus
                        }
                        .focusRequester(rememberFocus),
                ) { rememberLogin = !rememberLogin }
                LoginCheckRow(
                    label = "HTTPS",
                    selected = useHttps,
                    modifier = Modifier
                        .weight(1f)
                        .focusProperties {
                            up = rememberFocus
                            left = rememberFocus
                            down = loginFocus
                        }
                        .focusRequester(httpsFocus),
                ) {
                    useHttps = !useHttps
                    hasSavedPassword = false
                }
            }

            Spacer(Modifier.height(LoginSpec.CHECKS_TO_STATUS))
            LoginLine(
                text = statusText,
                size = 32,
                color = if (error == null) LoginColors.Status else LoginColors.Accent,
                slot = 32,
            )

            Spacer(Modifier.height(LoginSpec.STATUS_TO_BUTTON))
            SubmitButton(
                label = if (busy) "正在登录" else "登录",
                enabled = !busy,
                onClick = {
                    if (busy) return@SubmitButton
                    onSubmit(
                        LoginSubmission(
                            server = server,
                            username = username,
                            password = password,
                            accessCode = accessCode,
                            remember = rememberLogin,
                            useHttps = useHttps,
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(LoginSpec.FIELD_H)
                    .semantics { contentDescription = "登录" }
                    .focusProperties { up = httpsFocus }
                    .focusRequester(loginFocus),
            )
        }
    }

    if (showHistory) {
        LoginHistoryPanel(
            entries = initial.history,
            onPick = { entry ->
                server = entry.server
                username = entry.username
                useHttps = entry.useHttps
                hasSavedPassword = false
                showHistory = false
            },
            onClear = {
                onClearHistory()
                showHistory = false
            },
            onClose = { showHistory = false },
        )
    }
}

/** 输入框填充：参考图里是极淡的竖向渐变（上 #191919 → 下 #202020）。 */
private val FieldFill = Brush.verticalGradient(
    listOf(LoginColors.SurfaceTop, LoginColors.SurfaceBottom),
)

/** 只读输入框：OK/回车进入编辑，方向键显式切换焦点。 */
@Composable
private fun LoginField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    secret: Boolean = false,
    inputModifier: Modifier = Modifier,
    upFocus: FocusRequester? = null,
    downFocus: FocusRequester? = null,
    leftFocus: FocusRequester? = null,
    rightFocus: FocusRequester? = null,
) {
    var focused by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(editing) {
        if (editing) {
            delay(200)
            keyboard?.show()
        }
    }
    BackHandler(enabled = focused && editing) {
        editing = false
        keyboard?.hide()
    }

    fun finishEditing(target: FocusRequester?) {
        editing = false
        keyboard?.hide()
        target?.requestFocus()
    }

    Column(
        modifier.onPreviewKeyEvent { event ->
            if (editing) {
                // 返回键先退出编辑（不靠 BackHandler：真机上输入法窗口有可能先吃掉返回键）。
                if (event.key == Key.Back && event.type == KeyEventType.KeyDown) {
                    editing = false
                    keyboard?.hide()
                    return@onPreviewKeyEvent true
                }
                // 编辑中按下方向键：先结束编辑，再把焦点交给目标控件。
                // 不去判断输入法是否可见——真机上输入法可见时按键根本到不了这里，
                // 能到这里的按键就该按「离开输入框」处理。
                val target = when (event.key) {
                    Key.DirectionUp -> upFocus
                    Key.DirectionDown -> downFocus
                    Key.DirectionLeft -> leftFocus
                    Key.DirectionRight -> rightFocus
                    else -> null
                }
                if (event.type == KeyEventType.KeyDown && target != null) {
                    finishEditing(target)
                    return@onPreviewKeyEvent true
                }
                return@onPreviewKeyEvent false
            }
            if (event.key == Key.Enter || event.key == Key.DirectionCenter) {
                if (event.type == KeyEventType.KeyDown) editing = true
                return@onPreviewKeyEvent true
            }
            if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            val target = when (event.key) {
                Key.DirectionUp -> upFocus
                Key.DirectionDown -> downFocus
                Key.DirectionLeft -> leftFocus
                Key.DirectionRight -> rightFocus
                else -> null
            }
            if (target != null) {
                target.requestFocus()
                true
            } else {
                false
            }
        },
    ) {
        LoginLine(text = label, size = 32, color = LoginColors.Label, slot = 32)
        Spacer(Modifier.height(LoginSpec.LABEL_TO_FIELD))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = inputModifier
                .fillMaxWidth()
                .height(LoginSpec.FIELD_H)
                .semantics { contentDescription = label }
                .onFocusChanged {
                    focused = it.isFocused
                    if (!it.isFocused) {
                        editing = false
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { editing = true }
                }
                .background(FieldFill, RoundedCornerShape(LoginSpec.FIELD_RADIUS))
                .border(
                    width = if (focused) 6.dp else 2.dp,
                    color = if (focused) LoginColors.Accent else LoginColors.Border,
                    shape = RoundedCornerShape(LoginSpec.FIELD_RADIUS),
                ),
            readOnly = !editing,
            textStyle = TextStyle(
                fontFamily = SfProFontFamily,
                fontWeight = if (isPureLatin(value)) LocalLatinFontWeight.current else null,
                color = LoginColors.Text,
                fontSize = 40.sp,
            ),
            cursorBrush = SolidColor(LoginColors.Accent),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                imeAction = if (downFocus == null) ImeAction.Done else ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = { finishEditing(downFocus) },
                onDone = { finishEditing(null) },
            ),
            visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
            decorationBox = { innerTextField ->
                Box(
                    Modifier.fillMaxSize().padding(horizontal = 32.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty() && placeholder != null) {
                        StretchedText(
                            placeholder,
                            style = TextStyle(fontFamily = SfProFontFamily, fontSize = 40.sp, color = LoginColors.Muted),
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}

/** 复选框行：整行可聚焦、点击切换；方框 48 + 文字。 */
@Composable
private fun LoginCheckRow(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier
            .fillMaxWidth()
            .height(LoginSpec.FIELD_H)
            .onFocusChanged { focused = it.isFocused }
            .background(FieldFill, RoundedCornerShape(LoginSpec.FIELD_RADIUS))
            .border(
                width = if (focused) 6.dp else 2.dp,
                color = if (focused) LoginColors.Accent else LoginColors.Border,
                shape = RoundedCornerShape(LoginSpec.FIELD_RADIUS),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .semantics { contentDescription = label }
            .padding(start = 28.dp, end = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Box(
            Modifier
                .size(LoginSpec.SQUARE)
                .background(
                    if (selected) LoginColors.Accent else Color.Transparent,
                    RoundedCornerShape(LoginSpec.SQUARE_RADIUS),
                )
                .then(
                    if (selected) Modifier
                    else Modifier.border(
                        2.dp,
                        LoginColors.BorderIdle,
                        RoundedCornerShape(LoginSpec.SQUARE_RADIUS),
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) CheckMark()
        }
        StretchedText(
            label,
            style = loginStyle(32, LoginColors.Strong, FontWeight.SemiBold),
            maxLines = 1,
        )
    }
}

/** 白勾：两段圆头折线（不用字体符号，避免字形/基线差异）。 */
@Composable
private fun CheckMark() {
    Canvas(Modifier.size(28.dp)) {
        val stroke = 5.dp.toPx()
        val left = Offset(size.width * 0.06f, size.height * 0.52f)
        val mid = Offset(size.width * 0.38f, size.height * 0.86f)
        val right = Offset(size.width * 0.96f, size.height * 0.16f)
        drawLine(LoginColors.Strong, left, mid, stroke, StrokeCap.Round)
        drawLine(LoginColors.Strong, mid, right, stroke, StrokeCap.Round)
    }
}

/** 88 圆形动作钮（历史 / 显示密码）：KeyUp 触发，避免 OK 按下与抬起各点一次。 */
@Composable
private fun RoundActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    var centerDown by remember { mutableStateOf(false) }
    Box(
        modifier
            .onFocusChanged {
                focused = it.isFocused
                if (!it.isFocused) centerDown = false
            }
            .background(LoginColors.Surface, RoundedCornerShape(50))
            .border(
                width = if (focused) 6.dp else 2.dp,
                color = if (focused) LoginColors.Accent else LoginColors.Border,
                shape = RoundedCornerShape(50),
            )
            .onPreviewKeyEvent { event ->
                if (!enabled || (event.key != Key.Enter && event.key != Key.DirectionCenter)) {
                    return@onPreviewKeyEvent false
                }
                when (event.type) {
                    KeyEventType.KeyDown -> {
                        centerDown = true
                        true
                    }

                    KeyEventType.KeyUp -> {
                        if (centerDown) onClick()
                        centerDown = false
                        true
                    }

                    else -> false
                }
            }
            .then(
                if (enabled) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClick,
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** 登录钮：88 高胶囊，粉红实底（参考图里输入框为空时也是满色）；聚焦时加白描边。 */
@Composable
private fun SubmitButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    var centerDown by remember { mutableStateOf(false) }
    Box(
        modifier
            .onFocusChanged {
                focused = it.isFocused
                if (!it.isFocused) centerDown = false
            }
            .background(
                if (enabled) LoginColors.Accent else LoginColors.ButtonDisabled,
                RoundedCornerShape(50),
            )
            .border(
                width = if (focused && enabled) 4.dp else 0.dp,
                color = if (focused && enabled) LoginColors.Strong else Color.Transparent,
                shape = RoundedCornerShape(50),
            )
            .onPreviewKeyEvent { event ->
                if (!enabled || (event.key != Key.Enter && event.key != Key.DirectionCenter)) {
                    return@onPreviewKeyEvent false
                }
                when (event.type) {
                    KeyEventType.KeyDown -> {
                        centerDown = true
                        true
                    }

                    KeyEventType.KeyUp -> {
                        if (centerDown) onClick()
                        centerDown = false
                        true
                    }

                    else -> false
                }
            }
            .then(
                if (enabled) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onClick,
                    )
                } else Modifier
            ),
        contentAlignment = Alignment.Center,
    ) {
        StretchedText(
            label,
            style = loginStyle(
                36,
                if (enabled) LoginColors.Strong else LoginColors.Muted,
                FontWeight.Bold,
            ),
        )
    }
}

/** 时钟图标：环形 + 指针 + 左上回拨箭头。 */
@Composable
private fun HistoryIcon(enabled: Boolean) {
    Canvas(Modifier.size(44.dp)) {
        val ink = if (enabled) LoginColors.Label else LoginColors.Status
        val stroke = 3.4.dp.toPx()
        val radius = size.minDimension * 0.34f
        drawArc(
            color = ink,
            startAngle = 35f,
            sweepAngle = 285f,
            useCenter = false,
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
        drawLine(
            color = ink,
            start = Offset(center.x - radius, center.y - radius * 0.2f),
            end = Offset(center.x - radius * 1.05f, center.y - radius * 0.9f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = ink,
            start = center,
            end = Offset(center.x, center.y - radius * 0.58f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = ink,
            start = center,
            end = Offset(center.x + radius * 0.48f, center.y),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

/** 眼睛图标；隐藏态加一道强调色斜杠。 */
@Composable
private fun VisibilityIcon(hidden: Boolean) {
    Canvas(Modifier.size(44.dp)) {
        val stroke = 3.4.dp.toPx()
        val eye = Path().apply {
            moveTo(size.width * 0.08f, size.height * 0.5f)
            cubicTo(
                size.width * 0.27f, size.height * 0.18f,
                size.width * 0.73f, size.height * 0.18f,
                size.width * 0.92f, size.height * 0.5f,
            )
            cubicTo(
                size.width * 0.73f, size.height * 0.82f,
                size.width * 0.27f, size.height * 0.82f,
                size.width * 0.08f, size.height * 0.5f,
            )
        }
        drawPath(eye, LoginColors.Strong, style = Stroke(stroke, cap = StrokeCap.Round))
        drawCircle(
            LoginColors.Strong,
            radius = size.minDimension * 0.12f,
            center = center,
            style = Stroke(stroke),
        )
        if (hidden) {
            drawLine(
                color = LoginColors.Accent,
                start = Offset(size.width * 0.14f, size.height * 0.14f),
                end = Offset(size.width * 0.86f, size.height * 0.86f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}

/**
 * 登录页统一文字样式：只定字号/颜色/字重，行盒交给 [LoginLine] 的固定槽位管。
 * （系统字体的自然行盒约为 1.47em，比版式行距高；靠槽位钉死节奏，避免不同字体度量把整页撑高。）
 */
private fun loginStyle(
    size: Int,
    color: Color,
    weight: FontWeight = FontWeight.Normal,
): TextStyle = TextStyle(
    fontFamily = SfProFontFamily,
    fontSize = size.sp,
    color = color,
    fontWeight = weight,
)

/**
 * 固定行高的一行文字：版式里每个文字块都占 [slot] dp 高，文字在槽位里垂直居中。
 *
 * 用 `wrapContentHeight(unbounded = true)` 让 Text 按自身度量排版（不会被槽位高度裁掉），
 * 再把排版结果在槽内居中——槽位高度可预期，字体度量差异只影响墨迹在槽内的 ±1dp。
 */
@Composable
private fun LoginLine(
    text: String,
    size: Int,
    color: Color,
    weight: FontWeight = FontWeight.Normal,
    modifier: Modifier = Modifier,
    slot: Int = size,
    center: Boolean = false,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(slot.dp)
            .wrapContentHeight(Alignment.CenterVertically, unbounded = true),
        contentAlignment = if (center) Alignment.Center else Alignment.CenterStart,
    ) {
        StretchedText(
            text,
            style = loginStyle(size, color, weight),
            maxLines = 1,
        )
    }
}

/** 登录历史浮层：同页浮层，焦点链自己管，返回键关闭。 */
@Composable
private fun LoginHistoryPanel(
    entries: List<LoginHistoryEntry>,
    onPick: (LoginHistoryEntry) -> Unit,
    onClear: () -> Unit,
    onClose: () -> Unit,
) {
    val rowFocus = remember(entries) { List(entries.size) { FocusRequester() } }
    val clearFocus = remember { FocusRequester() }
    LaunchedEffect(entries) { runCatching { rowFocus.firstOrNull()?.requestFocus() } }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xCC000000))
            // 返回键关闭浮层：显式消费按键，不依赖 BackHandler（焦点在浮层内部时更可靠）。
            .onPreviewKeyEvent { event ->
                if (event.key == Key.Back && event.type == KeyEventType.KeyDown) {
                    onClose()
                    true
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .width(1200.dp)
                .background(LoginColors.SurfaceTop, RoundedCornerShape(16.dp))
                .border(2.dp, LoginColors.Border, RoundedCornerShape(16.dp))
                .padding(40.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            StretchedText(
                "登录历史",
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 54.sp, fontWeight = FontWeight.SemiBold, color = LoginColors.Strong),
                modifier = Modifier.padding(bottom = 8.dp),
            )
            entries.forEachIndexed { index, entry ->
                MicroRow(
                    text = entry.username,
                    sub = entry.server + if (entry.useHttps) " (HTTPS)" else " (HTTP)",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .focusProperties {
                            up = rowFocus.getOrNull(index - 1) ?: FocusRequester.Cancel
                            down = rowFocus.getOrNull(index + 1) ?: clearFocus
                        }
                        .focusRequester(rowFocus[index]),
                ) { onPick(entry) }
            }
            MicroRow(
                text = "清除所有历史记录",
                sub = null,
                accent = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .focusProperties {
                        up = rowFocus.lastOrNull() ?: FocusRequester.Cancel
                    }
                    .focusRequester(clearFocus),
            ) {
                onClear()
            }
        }
    }
}

@Composable
private fun MicroRow(
    text: String,
    sub: String?,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    onClick: () -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier
            .onFocusChanged { focused = it.isFocused }
            .background(FieldFill, RoundedCornerShape(LoginSpec.FIELD_RADIUS))
            .border(
                width = if (focused) 6.dp else 2.dp,
                color = if (focused) LoginColors.Accent else LoginColors.Border,
                shape = RoundedCornerShape(LoginSpec.FIELD_RADIUS),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (sub == null) {
            StretchedText(
                text,
                style = TextStyle(
                    fontFamily = SfProFontFamily,
                    fontSize = 36.sp,
                    color = if (accent) LoginColors.Accent else LoginColors.Text,
                ),
            )
        } else {
            Column {
                StretchedText(
                    text,
                    style = TextStyle(fontFamily = SfProFontFamily, fontSize = 36.sp, fontWeight = FontWeight.SemiBold, color = LoginColors.Strong),
                )
                StretchedText(
                    sub,
                    style = TextStyle(fontFamily = SfProFontFamily, fontSize = 28.sp, color = LoginColors.Muted),
                )
            }
        }
    }
}
