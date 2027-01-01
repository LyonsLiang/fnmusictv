package cn.fnnas.fnmusictv.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import cn.fnnas.fnmusictv.data.UpdateRelease
import cn.fnnas.fnmusictv.ui.components.FnButton
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

/**
 * 设置页「检查更新」弹窗。
 *
 * 纯展示：不依赖网络 / 文件 / Context / AppViewModel；所有动作都通过回调交给 AppViewModel。
 * 状态由 [UpdateUiState] 驱动，状态切换时延时重试首个按钮焦点（电视遥控器方向键 + OK + 返回）。
 *
 * 焦点约定：
 * - 首个动作按钮（Checking 时为不可见焦点锚点）挂 [firstFocus]，每次状态关键类型 / phase 变化都重新请求；
 * - 两个按钮时，主按钮 `→` 到次按钮、次按钮 `←` 回主按钮；`↑`/`↓` 与边界方向一律 Cancel，
 *   不会把焦点漏到下层设置页；
 * - 返回键统一走 [onDismiss]（下载中由主 agent 的 onDismiss 负责取消下载）。
 */
@Composable
fun UpdateDialog(
    state: UpdateUiState,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onStartDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onInstall: () -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onResume: () -> Unit,
) {
    // 返回键：关闭 / 取消下载统一收口到 onDismiss，弹窗自己不区分状态。
    BackHandler { onDismiss() }

    // 从系统「安装未知应用」设置返回时 Activity 会 ON_RESUME，这里只通知主 agent 继续安装。
    // rememberUpdatedState 保证 observer 调到最新回调；DisposableEffect 只在 owner 变化时重注册，避免重复监听。
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentOnResume by rememberUpdatedState(onResume)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) currentOnResume()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // 关键类型 / phase 变化才重新抢焦点；Downloading 的进度刷新不会重置焦点。
    val focusKey = focusKeyOf(state)
    val firstFocus = remember { FocusRequester() }
    val secondFocus = remember { FocusRequester() }
    // 首个按钮一旦获焦就停止重试，避免用户已经 → 到「稍后」又被拉回主按钮。
    var firstFocused by remember(focusKey) { mutableStateOf(false) }
    LaunchedEffect(focusKey) {
        // 100/90ms 重试，与 DialogHost 一致；多试几次兼顾 Robolectric 下节点挂载时序。
        for (attempt in 0 until 6) {
            delay(if (attempt == 0) 100L else 90L)
            if (firstFocused) break
            runCatching { firstFocus.requestFocus() }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xB3000000)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .width(960.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color(0xF21C1C1E))
                .padding(horizontal = 44.dp, vertical = 38.dp),
        ) {
            when (state) {
                UpdateUiState.Checking -> {
                    DialogHeading("正在检查更新")
                    Spacer(Modifier.height(14.dp))
                    DialogBody("正在从 GitHub 获取最新版本…")
                    Spacer(Modifier.height(24.dp))
                    // 无按钮：放一个不可见的焦点锚点并锁死方向键，避免焦点漏到下层设置页。
                    Box(
                        Modifier
                            .size(1.dp)
                            .focusRequester(firstFocus)
                            .focusProperties {
                                up = FocusRequester.Cancel
                                down = FocusRequester.Cancel
                                left = FocusRequester.Cancel
                                right = FocusRequester.Cancel
                            }
                            .onFocusChanged { if (it.isFocused) firstFocused = true }
                            .focusable(),
                    )
                }

                is UpdateUiState.UpToDate -> {
                    val current = versionLabel(state.currentVersion)
                    val latest = versionLabel(state.latestVersion)
                    val same = state.currentVersion.trim() == state.latestVersion.trim()
                    DialogHeading(
                        title = "已是最新版本",
                        badge = state.currentVersion.trim().takeIf { it.isNotEmpty() }?.let(::versionLabel),
                    )
                    Spacer(Modifier.height(14.dp))
                    if (same) {
                        DialogBody("当前 $current · GitHub 最新 $latest")
                    } else {
                        // 本地版本可能高于 GitHub 最新正式版（未发布的本地构建）：不能写成「已是最新」。
                        DialogBody("当前版本高于 GitHub 最新版本")
                        Spacer(Modifier.height(8.dp))
                        DialogHint("当前 $current · GitHub 最新 $latest")
                    }
                    Spacer(Modifier.height(28.dp))
                    DialogButtonRow(
                        first = UpdateAction("知道了", primary = true, onClick = onDismiss),
                        second = null,
                        firstFocus = firstFocus,
                        secondFocus = secondFocus,
                        onFirstFocused = { firstFocused = true },
                    )
                }

                is UpdateUiState.Available -> {
                    val release = state.release
                    val notes = cleanReleaseNotes(release.notes)
                    DialogHeading("发现新版本 ${releaseVersion(release)}")
                    Spacer(Modifier.height(12.dp))
                    DialogHint("当前版本 ${versionLabel(state.currentVersion)}")
                    Spacer(Modifier.height(24.dp))
                    val releaseTitle = release.title.trim()
                    if (releaseTitle.isNotEmpty()) {
                        StretchedText(
                            releaseTitle,
                            style = TextStyle(
                                fontFamily = SfProFontFamily,
                                fontSize = 25.sp,
                                lineHeight = 33.sp,
                                color = Color(0xFFEDEDED),
                                fontWeight = FontWeight.Medium,
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                    if (notes.isEmpty()) {
                        DialogHint("本次更新没有附加说明。")
                    } else {
                        DialogNotes(notes)
                    }
                    Spacer(Modifier.height(28.dp))
                    DialogButtonRow(
                        first = UpdateAction("立即更新", primary = true, onClick = onStartDownload),
                        second = UpdateAction("稍后", primary = false, onClick = onDismiss),
                        firstFocus = firstFocus,
                        secondFocus = secondFocus,
                        onFirstFocused = { firstFocused = true },
                    )
                }

                is UpdateUiState.Downloading -> {
                    val release = state.release
                    val version = releaseVersion(release)
                    val total = state.totalBytes
                    val downloaded = state.downloadedBytes.coerceAtLeast(0L)
                    val knownTotal = total > 0L
                    DialogHeading(title = "正在下载更新", badge = releaseBadge(release))
                    Spacer(Modifier.height(12.dp))
                    DialogHint("正在下载 $version 安装包，请保持网络连接。")
                    Spacer(Modifier.height(24.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        if (knownTotal) {
                            StretchedText(
                                "${(state.fraction * 100f).roundToInt().coerceIn(0, 100)}%",
                                style = TextStyle(
                                    fontFamily = SfProFontFamily,
                                    fontSize = 36.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                            Spacer(Modifier.weight(1f))
                            DialogHint("已下载 ${formatMegabytes(downloaded)} / 总大小 ${formatMegabytes(total)}")
                        } else {
                            // 总大小未知：不显示百分比，只显示已下载字节，进度条走不确定样式。
                            StretchedText(
                                "已下载 ${formatMegabytes(downloaded)}",
                                style = TextStyle(
                                    fontFamily = SfProFontFamily,
                                    fontSize = 26.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Medium,
                                ),
                            )
                            Spacer(Modifier.weight(1f))
                            DialogHint("总大小获取中…")
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    UpdateProgressBar(
                        fraction = if (knownTotal) state.fraction else null,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(12.dp))
                    DialogHint("下载完成后会自动校验安装包。")
                    Spacer(Modifier.height(28.dp))
                    DialogButtonRow(
                        first = UpdateAction("取消下载", primary = false, onClick = onCancelDownload),
                        second = null,
                        firstFocus = firstFocus,
                        secondFocus = secondFocus,
                        onFirstFocused = { firstFocused = true },
                    )
                }

                is UpdateUiState.ReadyToInstall -> {
                    val release = state.release
                    val version = releaseVersion(release)
                    when (state.phase) {
                        InstallPhase.Ready -> {
                            DialogHeading(title = "下载完成", badge = releaseBadge(release))
                            Spacer(Modifier.height(12.dp))
                            DialogBody("安装包已校验，可以安装。")
                            Spacer(Modifier.height(8.dp))
                            DialogHint("飞牛音乐 $version")
                            Spacer(Modifier.height(28.dp))
                            DialogButtonRow(
                                first = UpdateAction("安装更新", primary = true, onClick = onInstall),
                                second = UpdateAction("稍后", primary = false, onClick = onDismiss),
                                firstFocus = firstFocus,
                                secondFocus = secondFocus,
                                onFirstFocused = { firstFocused = true },
                            )
                        }

                        InstallPhase.NeedsPermission -> {
                            DialogHeading(title = "需要安装权限", badge = releaseBadge(release))
                            Spacer(Modifier.height(12.dp))
                            DialogBody("请在系统设置中允许「飞牛音乐」安装未知应用，返回后会自动继续。")
                            Spacer(Modifier.height(8.dp))
                            DialogHint("飞牛音乐 $version")
                            Spacer(Modifier.height(28.dp))
                            DialogButtonRow(
                                first = UpdateAction("去设置", primary = true, onClick = onOpenPermissionSettings),
                                second = UpdateAction("稍后", primary = false, onClick = onDismiss),
                                firstFocus = firstFocus,
                                secondFocus = secondFocus,
                                onFirstFocused = { firstFocused = true },
                            )
                        }

                        InstallPhase.InstallerOpened -> {
                            DialogHeading(title = "已打开安装程序", badge = releaseBadge(release))
                            Spacer(Modifier.height(12.dp))
                            DialogBody("请按系统安装界面的提示完成更新。")
                            Spacer(Modifier.height(8.dp))
                            DialogHint("飞牛音乐 $version")
                            Spacer(Modifier.height(28.dp))
                            DialogButtonRow(
                                first = UpdateAction("重新打开安装程序", primary = true, onClick = onInstall),
                                second = UpdateAction("关闭", primary = false, onClick = onDismiss),
                                firstFocus = firstFocus,
                                secondFocus = secondFocus,
                                onFirstFocused = { firstFocused = true },
                            )
                        }
                    }
                }

                is UpdateUiState.Failed -> {
                    DialogHeading(
                        title = state.title.trim().ifEmpty { "更新失败" },
                        badge = state.release?.let(::releaseBadge),
                    )
                    Spacer(Modifier.height(14.dp))
                    DialogBody(state.message.trim().ifEmpty { "请稍后重试。" })
                    Spacer(Modifier.height(28.dp))
                    DialogButtonRow(
                        first = UpdateAction("重试", primary = true, onClick = onRetry),
                        second = UpdateAction("关闭", primary = false, onClick = onDismiss),
                        firstFocus = firstFocus,
                        secondFocus = secondFocus,
                        onFirstFocused = { firstFocused = true },
                    )
                }
            }
        }
    }
}

/** 一次按钮点击：文案、是否主按钮、动作。 */
private data class UpdateAction(
    val label: String,
    val primary: Boolean,
    val onClick: () -> Unit,
)

/**
 * 弹窗底部按钮行。
 *
 * 第一个按钮挂 [firstFocus]（状态切换时的首个焦点）；两个按钮时显式左右互通，
 * 上下与边界方向 Cancel，焦点不会逃出按钮行。取消 / 关闭属于次按钮，不再给 primary。
 */
@Composable
private fun DialogButtonRow(
    first: UpdateAction,
    second: UpdateAction?,
    firstFocus: FocusRequester,
    secondFocus: FocusRequester,
    onFirstFocused: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        FnButton(
            label = first.label,
            onClick = first.onClick,
            primary = first.primary,
            modifier = Modifier
                .focusRequester(firstFocus)
                .focusProperties {
                    up = FocusRequester.Cancel
                    down = FocusRequester.Cancel
                    left = FocusRequester.Cancel
                    right = if (second != null) secondFocus else FocusRequester.Cancel
                }
                .onFocusChanged { if (it.isFocused) onFirstFocused() },
        )
        if (second != null) {
            FnButton(
                label = second.label,
                onClick = second.onClick,
                primary = second.primary,
                modifier = Modifier
                    .focusRequester(secondFocus)
                    .focusProperties {
                        up = FocusRequester.Cancel
                        down = FocusRequester.Cancel
                        left = firstFocus
                        right = FocusRequester.Cancel
                    },
            )
        }
    }
}

/** 标题行：40sp Bold 白色标题 + 可选的小版本徽标（如 `v0.1.3`）。 */
@Composable
private fun DialogHeading(title: String, badge: String? = null) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StretchedText(
            title,
            modifier = Modifier.weight(1f, fill = false),
            style = TextStyle(
                fontFamily = SfProFontFamily,
                fontSize = 40.sp,
                lineHeight = 48.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (badge != null) {
            Spacer(Modifier.width(16.dp))
            VersionBadge(badge)
        }
    }
}

@Composable
private fun VersionBadge(text: String) {
    Box(
        Modifier
            .clip(RoundedCornerShape(15.dp))
            .background(Color(0xFF3A3A3C))
            .padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        StretchedText(
            text,
            style = TextStyle(
                fontFamily = SfProFontFamily,
                fontSize = 18.sp,
                color = Color(0xFFB8B8BA),
                fontWeight = FontWeight.Medium,
            ),
        )
    }
}

/** 正文：23sp、最多 8 行（防止超长错误信息把弹窗撑出 1080）。 */
@Composable
private fun DialogBody(text: String) {
    StretchedText(
        text,
        style = TextStyle(
            fontFamily = SfProFontFamily,
            fontSize = 23.sp,
            lineHeight = 33.sp,
            color = Color(0xFFC8C8CA),
        ),
        maxLines = 8,
        overflow = TextOverflow.Ellipsis,
    )
}

/** 辅助说明：20sp 灰色（当前版本、已下载大小、权限提示等）。 */
@Composable
private fun DialogHint(text: String) {
    StretchedText(
        text,
        style = TextStyle(
            fontFamily = SfProFontFamily,
            fontSize = 20.sp,
            lineHeight = 28.sp,
            color = Color(0xFF8E8E90),
        ),
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
    )
}

/** 更新说明：22sp、最多 6 行，超出省略（避免弹窗超出 1080）。 */
@Composable
private fun DialogNotes(text: String) {
    StretchedText(
        text,
        style = TextStyle(
            fontFamily = SfProFontFamily,
            fontSize = 22.sp,
            lineHeight = 32.sp,
            color = Color(0xFFB8B8BA),
        ),
        maxLines = 6,
        overflow = TextOverflow.Ellipsis,
    )
}

/**
 * 自绘进度条（不引入 material3 进度条，避免样式差异）：
 * - [fraction] 非 null：确定进度，圆角轨道 + 白色填充；
 * - [fraction] 为 null：总大小未知，一段 35% 宽的亮条从左到右循环滑动（不确定进度，不显示百分比）。
 */
@Composable
private fun UpdateProgressBar(fraction: Float?, modifier: Modifier = Modifier) {
    Box(
        modifier
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF3A3A3C)),
    ) {
        if (fraction != null) {
            Box(
                Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White),
            )
        } else {
            val transition = rememberInfiniteTransition(label = "updateProgressIndeterminate")
            val position by transition.animateFloat(
                initialValue = -0.35f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 1200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "updateProgressIndeterminatePosition",
            )
            BoxWithConstraints(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .offset(x = maxWidth * position)
                        .width(maxWidth * 0.35f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White),
                )
            }
        }
    }
}

/** 状态关键类型 / 安装 phase：只有它变化才重新请求首个焦点（进度刷新不重置焦点）。 */
private fun focusKeyOf(state: UpdateUiState): String = when (state) {
    UpdateUiState.Checking -> "checking"
    is UpdateUiState.UpToDate -> "up-to-date"
    is UpdateUiState.Available -> "available"
    is UpdateUiState.Downloading -> "downloading"
    is UpdateUiState.ReadyToInstall -> "ready-${state.phase.name}"
    is UpdateUiState.Failed -> "failed"
}

/** `0.1.2` → `v0.1.2`；已带 `v` 前缀时原样保留；空串显示 `-`。 */
private fun versionLabel(raw: String): String {
    val value = raw.trim()
    return when {
        value.isEmpty() -> "-"
        value.startsWith("v", ignoreCase = true) -> value
        else -> "v$value"
    }
}

/** Release 的展示版本：优先 `versionName`，缺失时退回 `tagName`。 */
private fun releaseVersion(release: UpdateRelease): String =
    versionLabel(release.versionName.trim().ifEmpty { release.tagName.trim() })

/** Release 顶部徽标；版本信息全空时返回 null（不显示徽标）。 */
private fun releaseBadge(release: UpdateRelease): String? {
    val raw = release.versionName.trim().ifEmpty { release.tagName.trim() }
    return if (raw.isEmpty()) null else versionLabel(raw)
}

/** 字节 → MB 一位小数（固定 Locale.US，保证小数点一致）。 */
private fun formatMegabytes(bytes: Long): String =
    String.format(Locale.US, "%.1f MB", bytes.coerceAtLeast(0L) / (1024.0 * 1024.0))

/**
 * 轻量清洗 GitHub Release notes 的 Markdown，只保留适合电视弹窗阅读的纯文本：
 * 去掉标题 `#`、引用 `>`、粗体 / 斜体 / 删除线、行内代码反引号、代码围栏、链接 / 图片语法、
 * HTML 注释与 `<br>`，列表符号统一为 `• `，连续空行压缩为一个空行。不做完整 Markdown 解析。
 */
private fun cleanReleaseNotes(raw: String): String {
    if (raw.isBlank()) return ""
    val normalized = raw
        .replace("\r\n", "\n")
        .replace('\r', '\n')
        .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
    val lines = normalized.split('\n')
    val out = ArrayList<String>(lines.size)
    var inFence = false
    for (rawLine in lines) {
        val line = rawLine.trim()
        if (line.startsWith("```") || line.startsWith("~~~")) {
            inFence = !inFence
            continue
        }
        if (inFence) {
            if (line.isNotEmpty()) out.add(line)
            continue
        }
        var text = line.replace(Regex("<!--.*?-->"), "").trim()
        if (text.isEmpty()) {
            out.add("")
            continue
        }
        // 分割线（--- / *** / ___）。
        if (text.length >= 3 && text.all { it == '-' || it == '*' || it == '_' }) {
            out.add("")
            continue
        }
        text = text
            .replace(Regex("^#{1,6}\\s*"), "")
            .replace(Regex("^>+\\s*"), "")
            .replace(Regex("^[-*+]\\s+\\[([ xX])]\\s+"), "• ")
            .replace(Regex("^[-*+]\\s+"), "• ")
            .replace(Regex("!\\[([^\\]]*)]\\([^)]*\\)"), "$1")
            .replace(Regex("\\[([^\\]]+)]\\([^)]*\\)"), "$1")
            .replace("**", "")
            .replace("__", "")
            .replace("~~", "")
            .replace(Regex("(?<![\\w*])\\*([^*\\n]+)\\*(?![\\w*])"), "$1")
            .replace(Regex("(?<![\\w_])_([^_\\n]+)_(?![\\w_])"), "$1")
            .replace("`", "")
            .trim()
        if (text.isNotEmpty()) out.add(text)
    }
    // 压缩连续空行；首尾空行去掉。
    val sb = StringBuilder()
    var pendingBlank = false
    for (line in out) {
        if (line.isEmpty()) {
            pendingBlank = true
            continue
        }
        if (sb.isNotEmpty()) {
            sb.append(if (pendingBlank) "\n\n" else "\n")
        }
        sb.append(line)
        pendingBlank = false
    }
    return sb.toString().trim()
}
