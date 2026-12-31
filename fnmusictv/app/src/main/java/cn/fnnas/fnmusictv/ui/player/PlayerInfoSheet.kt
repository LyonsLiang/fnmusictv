package cn.fnnas.fnmusictv.ui.player

import android.graphics.Paint
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.R
import cn.fnnas.fnmusictv.data.Cover
import cn.fnnas.fnmusictv.data.FnHttp
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.components.StretchedText
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * 播放页「简介」信息卡的视觉常量（2026-12-31 参考图实测，1920×1080 基准、1dp = 1px）。
 *
 * 几何值全部是「相对信息卡左上角」的：卡片本身在屏幕 (80, 768)，尺寸 1760×247。
 * 卡片内部：缩略图 (21, 19) 204×204、文案左缘 265、两颗按钮中心 (1526, 65.5 / 160.5)；
 * 换算到屏幕即：缩略图 (101, 787)、文案 x=345、按钮中心 x=1606 / y=833.5、928.5。
 */
object PlayerInfoMetrics {
    // ---- 卡片本体 ----
    val CARD_X = 80.dp
    val CARD_Y = 768.dp
    val CARD_WIDTH = 1760.dp
    val CARD_HEIGHT = 247.dp
    val CARD_RADIUS = 16.dp

    /** 卡片底色：参考实测 rgb(44,34,34)。 */
    val CARD_COLOR = Color(0xFF2C2222)

    // 卡片下方投影（参考实测很淡：只在卡片下沿外约 10px、alpha≈0.1）。
    // top inset 让阴影不往卡片上方漏；左右 inset 让两侧几乎看不到投影（参考图两侧无暗边）。
    val CARD_SHADOW_INSET_X = 8.dp
    val CARD_SHADOW_TOP_INSET = 12.dp
    val CARD_SHADOW_OFFSET_Y = 4.dp
    val CARD_SHADOW_BLUR = 9.dp
    const val CARD_SHADOW_ALPHA = 0.12f
    const val CARD_SHADOW_STEPS = 10

    // ---- 缩略图（屏幕 101,787 / 204×204 / 圆角 14） ----
    val THUMB_X = 21.dp
    val THUMB_Y = 19.dp
    val THUMB_SIZE = 204.dp
    val THUMB_RADIUS = 14.dp
    /** 封面解码目标长边（与信息卡 204 尺寸对应的 2× 左右）。 */
    const val THUMB_TARGET_PX = 240
    /** 无封面时的首字占位字号（PlayerArtworkPlaceholder 默认 128sp 对 204 太大）。 */
    val THUMB_PLACEHOLDER_SIZE = 60.sp

    // ---- 文案（左缘屏幕 x=345 → 卡片内 265） ----
    val TEXT_LEFT = 265.dp
    /** 歌名 / 歌手最长排到按钮左缘前 24px，再长省略号，避免盖到按钮。 */
    val TEXT_MAX_WIDTH = 1040.dp
    /**
     * 三行文案的 Text 盒顶（卡片内坐标）。参考图量到的是**字形顶**（841 / 880 / 934），
     * 盒顶 = 字形顶 − 字体盒顶到字形顶的偏移（本机 30sp 粗体约 10px、26sp 约 9px）。
     * 对应屏幕盒顶：831 / 871 / 925。
     */
    val TITLE_TOP = 63.dp
    val ARTIST_TOP = 103.dp
    val DURATION_TOP = 157.dp
    val TITLE_SIZE = 30.sp
    val TITLE_LINE_HEIGHT = 36.sp
    val ARTIST_SIZE = 26.sp
    val ARTIST_LINE_HEIGHT = 32.sp
    val DURATION_SIZE = 26.sp
    val DURATION_LINE_HEIGHT = 32.sp
    /** 歌名：参考峰值 ≈ rgb(215,211,212)。 */
    val TITLE_COLOR = Color(0xFFD7D3D4)
    /** 歌手：参考峰值 ≈ rgb(161,150,150)。 */
    val ARTIST_COLOR = Color(0xFFA19696)
    /** 时长：与歌手同色。 */
    val DURATION_COLOR = Color(0xFFA19696)

    // ---- 两颗胶囊按钮（屏幕中心 x=1606 / y=833.5、928.5；非聚焦 368×66，聚焦 376×74） ----
    val BUTTON_CENTER_X = 1526.dp
    val ALBUM_BUTTON_CENTER_Y = 65.5.dp
    val ARTIST_BUTTON_CENTER_Y = 160.5.dp
    val BUTTON_WIDTH = 368.dp
    val BUTTON_HEIGHT = 66.dp
    val BUTTON_FOCUS_WIDTH = 376.dp
    val BUTTON_FOCUS_HEIGHT = 74.dp
    /** 图标右缘到文字左缘的间距（参考实测 ≈13–14px，按 13 排，字形的左边距补足视觉 14）。 */
    val BUTTON_ICON_GAP = 13.dp
    val ALBUM_ICON_SIZE = 30.dp
    val ARTIST_ICON_SIZE = 28.dp
    val BUTTON_TEXT_SIZE = 30.sp
    val BUTTON_TEXT_LINE_HEIGHT = 36.sp
    /** 聚焦底：参考 ≈ rgb(207,205,204)。 */
    val BUTTON_FOCUSED_CONTAINER = Color(0xFFCFCDCC)
    /** 聚焦内容（字 + 图标）：近黑 ≈ rgb(10,10,10)。 */
    val BUTTON_FOCUSED_CONTENT = Color(0xFF0A0A0A)
    /** 非聚焦内容：参考 ≈ rgb(232,229,228)。 */
    val BUTTON_CONTENT = Color(0xFFE8E5E4)
    /**
     * 非聚焦底 = 白 8%（叠在卡片底 #2C2222 上实测 ≈ rgb(60,52,53) = #3C3435）。
     * 用半透明白而不是不透明 #3C3435：参考图里聚焦按钮的投影会从下面那颗按钮的半透明底下透出来。
     */
    const val BUTTON_CONTAINER_ALPHA = 0.08f
    /** 禁用底：白 4%。 */
    const val BUTTON_DISABLED_CONTAINER_ALPHA = 0.04f
    /** 禁用内容（字 + 图标）：白 30%。 */
    const val BUTTON_DISABLED_CONTENT_ALPHA = 0.30f
    /** 聚焦放大 / 变色动画时长（ms）。 */
    const val BUTTON_FOCUS_MS = 180

    // 聚焦按钮投影：参考在聚焦按钮下方形成很深的暗影（y≈872..894，卡片底从 44 压到 27–38），
    // 上方与两侧几乎看不到投影，所以阴影基体向下偏、左右各收 12、顶部从按钮内 22px 起。
    val BUTTON_SHADOW_INSET_X = 12.dp
    val BUTTON_SHADOW_TOP_INSET = 22.dp
    val BUTTON_SHADOW_OFFSET_Y = 8.dp
    val BUTTON_SHADOW_BLUR = 20.dp
    const val BUTTON_SHADOW_ALPHA = 0.42f
    const val BUTTON_SHADOW_STEPS = 10
}

/**
 * 播放页「简介」信息卡（2026-12-31）。
 *
 * 无全屏遮罩：卡片 1760×247 @ (80, 768)，圆角 16、底 #2C2222，下方一层很淡的投影；
 * 左侧 204 封面缩略图 + 歌名 / 歌手 / 中文时长；右侧两颗胶囊按钮（前往专辑 / 前往艺人页面），
 * 聚焦时居中放大 8px、浅灰底 + 近黑字 + 下方深色投影。缺专辑 / 缺艺人时对应按钮禁用（灰、不可聚焦）。
 *
 * 本组件只负责视觉与焦点属性 / 回调；「打开哪颗按钮」「Back 分层」「切歌刷新」「跳转与返回恢复」
 * 都由 PlayerScreen / AppViewModel 负责。不画任何点击拦截层，卡片外区域仍可穿透。
 *
 * @param track 当前曲目；切歌时本组件随重建刷新文案与按钮可用性。
 * @param durationMs 已按 `state.durationMs / track.durationMs` 取好的时长；0 或负数隐藏时长行。
 * @param albumFocus 「前往专辑」的 FocusRequester（由 PlayerScreen 持有，用于初始聚焦与焦点链）。
 * @param artistFocus 「前往艺人页面」的 FocusRequester。
 * @param previewFocused 仅供预览 / 截图：强制命中按钮按聚焦终态渲染（Robolectric 场景不推进动画时钟，
 *   且持焦不可靠）。只影响视觉，不参与实际焦点、不触发 [onFocusTarget]；命中禁用按钮时忽略。
 * @param onFocusTarget 按钮**获焦**时回调（失焦不回调，避免旧按钮覆盖新按钮的目标）。
 * @param onAlbum 点「前往专辑」。
 * @param onArtist 点「前往艺人页面」。
 * @param onInteraction 获焦 / 失焦 / 点击都会回调（用于续期自动收起计时）。
 */
@Composable
fun PlayerInfoSheet(
    track: Track?,
    durationMs: Long,
    albumFocus: FocusRequester,
    artistFocus: FocusRequester,
    previewFocused: PlayerInfoTarget? = null,
    onFocusTarget: (PlayerInfoTarget) -> Unit = {},
    onAlbum: () -> Unit,
    onArtist: () -> Unit,
    onInteraction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val albumAvailable = infoAlbumAvailable(track)
    val artistAvailable = infoArtistAvailable(track)
    val title = track?.title.orEmpty()
    val artist = track?.artistLine.orEmpty()
    val durationText = PlayerMath.formatChineseDuration(durationMs)
    val coverUrl = FnHttp.coverUrl(track?.coverId, 1000)

    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .offset(x = PlayerInfoMetrics.CARD_X, y = PlayerInfoMetrics.CARD_Y)
                .size(PlayerInfoMetrics.CARD_WIDTH, PlayerInfoMetrics.CARD_HEIGHT)
                // 投影画在卡外（drawBehind 在 clip 之前，不被卡片圆角裁掉），卡面本身盖住内侧部分。
                .drawBehind { drawInfoCardShadow() }
                .clip(RoundedCornerShape(PlayerInfoMetrics.CARD_RADIUS))
                .background(PlayerInfoMetrics.CARD_COLOR)
                .testTag("playerInfoCard"),
        ) {
            // 左侧缩略图：有封面用 Cover（204×204、圆角 14、targetPx=240），无封面用首字占位。
            val thumbShape = RoundedCornerShape(PlayerInfoMetrics.THUMB_RADIUS)
            val thumbModifier = Modifier
                .offset(x = PlayerInfoMetrics.THUMB_X, y = PlayerInfoMetrics.THUMB_Y)
                .size(PlayerInfoMetrics.THUMB_SIZE)
            if (!coverUrl.isNullOrBlank()) {
                Cover(
                    url = coverUrl,
                    modifier = thumbModifier.clip(thumbShape),
                    contentScale = ContentScale.Crop,
                    targetPx = PlayerInfoMetrics.THUMB_TARGET_PX,
                )
            } else {
                PlayerArtworkPlaceholder(
                    text = title,
                    accent = Ambience.playerFallback,
                    modifier = thumbModifier,
                    shape = thumbShape,
                    fontSize = PlayerInfoMetrics.THUMB_PLACEHOLDER_SIZE,
                )
            }

            // 文案列：三行按参考图实测字形顶绝对定位（盒顶常量见 PlayerInfoMetrics）。
            if (title.isNotBlank()) {
                StretchedText(
                    title,
                    color = PlayerInfoMetrics.TITLE_COLOR,
                    fontSize = PlayerInfoMetrics.TITLE_SIZE,
                    lineHeight = PlayerInfoMetrics.TITLE_LINE_HEIGHT,
                    fontWeight = FontWeight.Bold,
                    fontFamily = PlayerFontFamily,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .offset(x = PlayerInfoMetrics.TEXT_LEFT, y = PlayerInfoMetrics.TITLE_TOP)
                        .widthIn(max = PlayerInfoMetrics.TEXT_MAX_WIDTH)
                        .testTag("playerInfoTitle"),
                )
            }
            if (artist.isNotBlank()) {
                StretchedText(
                    artist,
                    color = PlayerInfoMetrics.ARTIST_COLOR,
                    fontSize = PlayerInfoMetrics.ARTIST_SIZE,
                    lineHeight = PlayerInfoMetrics.ARTIST_LINE_HEIGHT,
                    fontWeight = FontWeight.Normal,
                    latinWeightOverride = FontWeight(500),
                    fontFamily = PlayerFontFamily,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .offset(x = PlayerInfoMetrics.TEXT_LEFT, y = PlayerInfoMetrics.ARTIST_TOP)
                        .widthIn(max = PlayerInfoMetrics.TEXT_MAX_WIDTH)
                        .testTag("playerInfoArtistText"),
                )
            }
            if (durationText != null) {
                StretchedText(
                    durationText,
                    color = PlayerInfoMetrics.DURATION_COLOR,
                    fontSize = PlayerInfoMetrics.DURATION_SIZE,
                    lineHeight = PlayerInfoMetrics.DURATION_LINE_HEIGHT,
                    fontWeight = FontWeight.Normal,
                    latinWeightOverride = FontWeight(500),
                    fontFamily = PlayerFontFamily,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier
                        .offset(x = PlayerInfoMetrics.TEXT_LEFT, y = PlayerInfoMetrics.DURATION_TOP)
                        .testTag("playerInfoDuration"),
                )
            }

            // 两颗按钮：后声明的那颗（艺人）画在上面，聚焦专辑的投影会从它 8% 白的半透明底下透出来
            // （参考图 y≈896..900 比按钮中段暗约 5，就是这个叠层）。
            PlayerInfoButton(
                target = PlayerInfoTarget.Album,
                available = albumAvailable,
                focusRequester = albumFocus,
                upFocus = FocusRequester.Cancel,
                downFocus = if (artistAvailable) artistFocus else FocusRequester.Cancel,
                iconRes = R.drawable.player_info_album,
                iconSize = PlayerInfoMetrics.ALBUM_ICON_SIZE,
                label = "前往专辑",
                centerX = PlayerInfoMetrics.BUTTON_CENTER_X,
                centerY = PlayerInfoMetrics.ALBUM_BUTTON_CENTER_Y,
                previewFocused = previewFocused,
                onFocusTarget = onFocusTarget,
                onInteraction = onInteraction,
                onClick = onAlbum,
                modifier = Modifier.testTag("playerInfoAlbum"),
            )
            PlayerInfoButton(
                target = PlayerInfoTarget.Artist,
                available = artistAvailable,
                focusRequester = artistFocus,
                upFocus = if (albumAvailable) albumFocus else FocusRequester.Cancel,
                downFocus = FocusRequester.Cancel,
                iconRes = R.drawable.player_info_artist,
                iconSize = PlayerInfoMetrics.ARTIST_ICON_SIZE,
                label = "前往艺人页面",
                centerX = PlayerInfoMetrics.BUTTON_CENTER_X,
                centerY = PlayerInfoMetrics.ARTIST_BUTTON_CENTER_Y,
                previewFocused = previewFocused,
                onFocusTarget = onFocusTarget,
                onInteraction = onInteraction,
                onClick = onArtist,
                modifier = Modifier.testTag("playerInfoArtist"),
            )
        }
    }
}

/**
 * 信息卡里的一颗胶囊按钮。
 *
 * 同一个节点上同时挂：testTag / contentDescription / clickable(enabled=可用) / focusRequester /
 * focusProperties(canFocus=可用) / onFocusChanged；禁用时 clickable 关掉、canFocus=false、灰显。
 * 聚焦视觉：宽高 368×66 ↔ 376×74（180ms，中心不动）、底 白8% ↔ #CFCDCC、内容 #E8E5E4 ↔ #0A0A0A，
 * 并在下方画深色投影。[previewFocused] 命中时直接取聚焦终态（不走动画）。
 */
@Composable
private fun PlayerInfoButton(
    target: PlayerInfoTarget,
    available: Boolean,
    focusRequester: FocusRequester,
    upFocus: FocusRequester,
    downFocus: FocusRequester,
    @DrawableRes iconRes: Int,
    iconSize: Dp,
    label: String,
    centerX: Dp,
    centerY: Dp,
    previewFocused: PlayerInfoTarget?,
    onFocusTarget: (PlayerInfoTarget) -> Unit,
    onInteraction: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var realFocused by remember { mutableStateOf(false) }
    val previewOnly = previewFocused != null
    val targetFocused = if (previewOnly) {
        previewFocused == target && available
    } else {
        realFocused && available
    }
    val animatedProgress by animateFloatAsState(
        targetValue = if (targetFocused) 1f else 0f,
        animationSpec = tween(PlayerInfoMetrics.BUTTON_FOCUS_MS, easing = FastOutSlowInEasing),
        label = "playerInfoButtonFocus",
    )
    // 预览/截图强制直接取终态：PreviewActivity 的 Robolectric 场景不推进 Compose 动画时钟。
    val focusProgress = if (previewOnly) {
        if (previewFocused == target && available) 1f else 0f
    } else {
        animatedProgress
    }

    val width = PlayerInfoMetrics.BUTTON_WIDTH +
        (PlayerInfoMetrics.BUTTON_FOCUS_WIDTH - PlayerInfoMetrics.BUTTON_WIDTH) * focusProgress
    val height = PlayerInfoMetrics.BUTTON_HEIGHT +
        (PlayerInfoMetrics.BUTTON_FOCUS_HEIGHT - PlayerInfoMetrics.BUTTON_HEIGHT) * focusProgress
    val containerColor = if (available) {
        lerp(
            Color.White.copy(alpha = PlayerInfoMetrics.BUTTON_CONTAINER_ALPHA),
            PlayerInfoMetrics.BUTTON_FOCUSED_CONTAINER,
            focusProgress,
        )
    } else {
        Color.White.copy(alpha = PlayerInfoMetrics.BUTTON_DISABLED_CONTAINER_ALPHA)
    }
    val contentColor = if (available) {
        lerp(
            PlayerInfoMetrics.BUTTON_CONTENT,
            PlayerInfoMetrics.BUTTON_FOCUSED_CONTENT,
            focusProgress,
        )
    } else {
        Color.White.copy(alpha = PlayerInfoMetrics.BUTTON_DISABLED_CONTENT_ALPHA)
    }

    Box(
        modifier
            // 中心固定：只随聚焦进度改宽高，位置按中心反推，放大时四周各出 4px。
            .offset(x = centerX - width * 0.5f, y = centerY - height * 0.5f)
            .size(width, height)
            .drawBehind { drawInfoButtonShadow(focusProgress) }
            .clip(RoundedCornerShape(percent = 50))
            .background(containerColor)
            .focusProperties {
                canFocus = available
                up = upFocus
                down = downFocus
                left = FocusRequester.Cancel
                right = FocusRequester.Cancel
            }
            .focusRequester(focusRequester)
            .onFocusChanged {
                val wasFocused = realFocused
                realFocused = it.isFocused
                if (it.isFocused) {
                    // onFocusTarget 只在获焦时回调：失焦不回调，避免「新按钮已获焦」之后把目标覆盖回旧按钮。
                    onFocusTarget(target)
                    onInteraction()
                } else if (wasFocused) {
                    onInteraction()
                }
            }
            .clickable(
                enabled = available,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                onInteraction()
                onClick()
            }
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(PlayerInfoMetrics.BUTTON_ICON_GAP),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                colorFilter = ColorFilter.tint(contentColor),
                modifier = Modifier.size(iconSize),
            )
            StretchedText(
                label,
                color = contentColor,
                fontSize = PlayerInfoMetrics.BUTTON_TEXT_SIZE,
                lineHeight = PlayerInfoMetrics.BUTTON_TEXT_LINE_HEIGHT,
                fontWeight = FontWeight.Bold,
                fontFamily = PlayerFontFamily,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
            )
        }
    }
}

/** 卡片下方的淡投影：基体左右各收 8、顶部从卡内 12px 起、向下偏移 4，只在下沿外露出一圈很淡的暗影。 */
private fun DrawScope.drawInfoCardShadow() {
    val inset = PlayerInfoMetrics.CARD_SHADOW_INSET_X.toPx()
    val offsetY = PlayerInfoMetrics.CARD_SHADOW_OFFSET_Y.toPx()
    drawSoftShadow(
        left = inset,
        top = PlayerInfoMetrics.CARD_SHADOW_TOP_INSET.toPx(),
        right = size.width - inset,
        bottom = size.height + offsetY,
        radius = PlayerInfoMetrics.CARD_RADIUS.toPx(),
        blur = PlayerInfoMetrics.CARD_SHADOW_BLUR.toPx(),
        alpha = PlayerInfoMetrics.CARD_SHADOW_ALPHA,
        steps = PlayerInfoMetrics.CARD_SHADOW_STEPS,
    )
}

/**
 * 聚焦按钮的深色投影（只画在按钮下方）：基体左右各收 12、顶部从按钮内 22px 起、底边下移 8，
 * 半径取基体半高，alpha 随聚焦进度 0→0.42。上方与两侧基本看不到投影（对齐参考图）。
 */
private fun DrawScope.drawInfoButtonShadow(focusProgress: Float) {
    val alpha = PlayerInfoMetrics.BUTTON_SHADOW_ALPHA * focusProgress
    if (alpha <= 0f) return
    val inset = PlayerInfoMetrics.BUTTON_SHADOW_INSET_X.toPx()
    val top = PlayerInfoMetrics.BUTTON_SHADOW_TOP_INSET.toPx()
    val bottom = size.height + PlayerInfoMetrics.BUTTON_SHADOW_OFFSET_Y.toPx()
    if (bottom <= top) return
    drawSoftShadow(
        left = inset,
        top = top,
        right = (size.width - inset).coerceAtLeast(inset),
        bottom = bottom,
        radius = (bottom - top) * 0.5f,
        blur = PlayerInfoMetrics.BUTTON_SHADOW_BLUR.toPx(),
        alpha = alpha,
        steps = PlayerInfoMetrics.BUTTON_SHADOW_STEPS,
    )
}

/**
 * 软投影（不用 BlurMaskFilter、不建离屏层）：在基体圆角矩形外再叠 [steps] 层同心圆角矩形，
 * 从 blur 半径逐层收到基体；单层 alpha = 1-(1-alpha)^(1/steps)，基体内叠加后 ≈ alpha，
 * 向外线性衰减到 blur 半径处归零。
 *
 * 与 AlbumScreen 的 CSS 阴影近似同一思路（方案 B），只是这里阴影面积小（卡片 1760×247、
 * 按钮 ~376×74）且只在信息卡 / 聚焦时画，直接逐层画即可，Robolectric 与真机表现一致。
 */
private fun DrawScope.drawSoftShadow(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    radius: Float,
    blur: Float,
    alpha: Float,
    steps: Int,
) {
    if (alpha <= 0f || blur <= 0f || right <= left || bottom <= top || steps <= 0) return
    val stepAlpha = 1f - (1f - alpha).pow(1f / steps)
    val paint = Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.BLACK
        this.alpha = (stepAlpha * 255f).roundToInt().coerceIn(0, 255)
    }
    drawIntoCanvas { canvas ->
        val native = canvas.nativeCanvas
        for (i in steps downTo 1) {
            val grow = blur * i / steps
            native.drawRoundRect(
                left - grow,
                top - grow,
                right + grow,
                bottom + grow,
                radius + grow,
                radius + grow,
                paint,
            )
        }
    }
}
