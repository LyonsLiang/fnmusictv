package cn.fnnas.fnmusictv.ui.player

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.R
import cn.fnnas.fnmusictv.ui.components.StretchedText
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.collectLatest

/**
 * 播放页 / 队列页底部控制栏「收藏」圆钮触发的右上角提示卡（2026-12-30 新增需求）。
 *
 * - 只做提示卡；底部收藏圆钮的星标切换、聚焦白底、焦点链一律不动。
 * - 成功：实心星；取消收藏：划线星；接口失败回滚：划线星 + 失败文案。
 * - 原位淡入淡出，默认从开始淡入到完全消失共 1.7 秒（见 [FavoriteToastTiming]，改时间只改这里）。
 * - 显示期间再来新提示：旧提示 120ms 快速淡出，完全消失后新提示才开始淡入。
 */
enum class FavoriteToastKind(
    val title: String,
    val subtitle: String,
    @param:DrawableRes val iconRes: Int,
    /** 图标 testTag 后缀：测试据此区分实心星 / 划线星。 */
    val iconTag: String,
) {
    Added(
        title = "已收藏",
        subtitle = "将为你推荐更多类似的内容。",
        iconRes = R.drawable.player_favorite_toast_add,
        iconTag = "Added",
    ),
    Removed(
        title = "已取消收藏",
        subtitle = "此内容已从你的个人收藏中移除。",
        iconRes = R.drawable.player_favorite_toast_remove,
        iconTag = "Removed",
    ),
    Failed(
        title = "收藏失败",
        subtitle = "请稍后重试。",
        iconRes = R.drawable.player_favorite_toast_remove,
        iconTag = "Failed",
    ),
}

/**
 * 一次提示请求。[id] 递增，哪怕文案相同也会让 UI 当成一条新提示（用来重放淡入）。
 */
data class FavoriteToast(val kind: FavoriteToastKind, val id: Long)

/**
 * 提示卡时长（ms）的唯一入口，调时间改这里即可。
 *
 * 默认：淡入 200 + 停留 1200 + 淡出 300 = 总共 1700。
 * 被新提示顶替时旧提示的快速退场单独用 [REPLACE_OUT_MS]。
 */
object FavoriteToastTiming {
    /** 从开始淡入到完全消失的总时长。 */
    const val TOTAL_MS = 1700
    const val FADE_IN_MS = 200
    const val FADE_OUT_MS = 300
    /** 旧提示被新提示替换时的加速淡出时长。 */
    const val REPLACE_OUT_MS = 120

    /** 完全显示后的停留时长 = 总时长 - 淡入 - 淡出。 */
    val HOLD_MS: Int get() = (TOTAL_MS - FADE_IN_MS - FADE_OUT_MS).coerceAtLeast(0)
}

/** 提示卡在 1920×1080 播放页上的几何与样式（参考图实测，1dp = 1px）。 */
object FavoriteToastMetrics {
    /** 距屏幕右边 80px（卡右缘 x=1840；参考图实测 1839.5）。 */
    val SCREEN_END = 80.dp

    /** 距屏幕顶 58px（参考图实测 57.5）。 */
    val SCREEN_TOP = 58.dp

    val CARD_HEIGHT = 110.dp
    val CARD_RADIUS = 28.dp
    val START_PADDING = 20.dp

    /**
     * 卡右边到文字列右缘的内边距。
     * 参考图文字墨迹右侧留白约 54px，其中句号自带约 15px 的 advance 空白，故布局留 39px。
     */
    val END_PADDING = 39.dp
    /** 图标墨迹 70×68，位于 72×72 槽内（预烘焙时整体下移 2px 使墨迹居中）。 */
    val ICON_SIZE = 72.dp
    val ICON_GAP = 20.dp
    val TITLE_SIZE = 25.sp
    val SUBTITLE_SIZE = 23.sp
    val LINE_HEIGHT = 30.sp
    const val TITLE_ALPHA = 1f
    const val SUBTITLE_ALPHA = 0.50f
    const val ICON_ALPHA = 0.90f
    const val CARD_BLACK_ALPHA = 0.37f

    // 参考图卡下方有一层柔和投影（底部最深约 19%，两侧 8–10px，顶部约 6%）。
    const val SHADOW_ALPHA = 0.20f
    val SHADOW_BLUR = 30.dp
    val SHADOW_OFFSET_Y = 5.dp
    val SHADOW_INSET_X = 8.dp
}

/**
 * 右上角收藏提示宿主：维护「一条提示的淡入 → 停留 → 淡出」以及「被新提示替换时先快退再进场」。
 *
 * [request] 为 null 表示收起（切歌 / 进出队列页 / 离开播放页时由 VM 清空）；此时立即开始正常淡出。
 * 只有正在显示时才会把卡片放进组合树，淡出完成后立即移除以避免透明节点挡在页面上。
 */
@Composable
fun PlayerFavoriteToastHost(
    request: FavoriteToast?,
    modifier: Modifier = Modifier,
    /** 仅预览/截图用：false 时停留到被替换 / 清空，不自动淡出。正常播放页为 true。 */
    autoHide: Boolean = true,
) {
    var shown by remember { mutableStateOf<FavoriteToast?>(null) }
    val alpha = remember { Animatable(0f) }
    val latestRequest by rememberUpdatedState(request)

    LaunchedEffect(Unit) {
        snapshotFlow { latestRequest }.collectLatest { req ->
            if (req == null) {
                // 收起：立即开始正常淡出；不广播给 VM，避免重入。
                if (shown != null) {
                    alpha.animateTo(
                        0f,
                        tween(FavoriteToastTiming.FADE_OUT_MS, easing = FastOutSlowInEasing),
                    )
                    shown = null
                }
            } else {
                if (!autoHide) {
                    // 仅预览/截图：跳过淡入淡出，直接以满透明度停留。
                    // （PreviewActivity 的 Robolectric 场景不推进 Compose 动画时钟，动画版本截不到卡。）
                    if (alpha.value != 1f) alpha.snapTo(1f)
                    shown = req
                    awaitCancellation()
                }
                // 旧提示还没消失：先用 120ms 加速退场，完全消失后再换新提示。
                if (alpha.value > 0f) {
                    alpha.animateTo(
                        0f,
                        tween(FavoriteToastTiming.REPLACE_OUT_MS, easing = FastOutSlowInEasing),
                    )
                }
                shown = req
                alpha.animateTo(
                    1f,
                    tween(FavoriteToastTiming.FADE_IN_MS, easing = FastOutSlowInEasing),
                )
                awaitFrames(FavoriteToastTiming.HOLD_MS)
                alpha.animateTo(
                    0f,
                    tween(FavoriteToastTiming.FADE_OUT_MS, easing = FastOutSlowInEasing),
                )
                shown = null
            }
        }
    }

    val active = shown
    if (active != null) {
        FavoriteToastCard(
            kind = active.kind,
            modifier = modifier
                // alpha 只在绘制阶段读取，动画每一帧不会让整张卡重组。
                .graphicsLayer { this.alpha = alpha.value }
                .testTag("favoriteToast"),
        )
    }
}

/**
 * 完全显示后的停留：按 Compose 帧时钟计时，和淡入淡出用同一条动画时钟。
 * （不用 delay：Robolectric 下 Looper 时钟与 Compose 测试时钟会漂移，单测难以精确断言 1.7s。）
 */
private suspend fun awaitFrames(durationMs: Int) {
    if (durationMs <= 0) return
    val start = withFrameNanos { it }
    var now = start
    while (now - start < durationMs * 1_000_000L) {
        now = withFrameNanos { it }
    }
}

/** 提示卡本体：深色圆角卡 + 左侧图标 + 右侧两行文字；宽度随文案（最长一行）自适应。 */
@Composable
private fun FavoriteToastCard(
    kind: FavoriteToastKind,
    modifier: Modifier = Modifier,
) {
    val textColor = PlayerColors.Text
    Row(
        modifier = modifier
            .height(FavoriteToastMetrics.CARD_HEIGHT)
            // 投影画在卡后面，并把卡面本身从阴影里挖掉：卡底是半透明黑（参考图卡内
            // = 背景 × 0.63），若阴影透上来会把卡内颜色压暗。
            .drawBehind { drawFavoriteToastShadow() }
            .clip(RoundedCornerShape(FavoriteToastMetrics.CARD_RADIUS))
            .background(Color.Black.copy(alpha = FavoriteToastMetrics.CARD_BLACK_ALPHA))
            .padding(
                start = FavoriteToastMetrics.START_PADDING,
                end = FavoriteToastMetrics.END_PADDING,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(kind.iconRes),
            contentDescription = null,
            colorFilter = ColorFilter.tint(textColor.copy(alpha = FavoriteToastMetrics.ICON_ALPHA)),
            modifier = Modifier
                .size(FavoriteToastMetrics.ICON_SIZE)
                .testTag("favoriteToastIcon-${kind.iconTag}"),
        )
        Spacer(Modifier.width(FavoriteToastMetrics.ICON_GAP))
        Column(verticalArrangement = Arrangement.Center) {
            StretchedText(
                kind.title,
                color = textColor.copy(alpha = FavoriteToastMetrics.TITLE_ALPHA),
                fontSize = FavoriteToastMetrics.TITLE_SIZE,
                lineHeight = FavoriteToastMetrics.LINE_HEIGHT,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                // 真机实测（小米电视 MiSans）：标题墨迹比参考图高 1px、左 3px；
                // 下 1 / 左 2 后与参考图 p2/p3 的标题墨迹对齐（字体度量差异，非布局口径）。
                modifier = Modifier
                    .offset(x = (-2).dp, y = 1.dp)
                    .testTag("favoriteToastTitle"),
            )
            StretchedText(
                kind.subtitle,
                color = textColor.copy(alpha = FavoriteToastMetrics.SUBTITLE_ALPHA),
                fontSize = FavoriteToastMetrics.SUBTITLE_SIZE,
                lineHeight = FavoriteToastMetrics.LINE_HEIGHT,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                // 真机实测副标题墨迹比参考图低 2px，上移 2px。
                modifier = Modifier
                    .offset(y = (-2).dp)
                    .testTag("favoriteToastSubtitle"),
            )
        }
    }
}

/** 提示卡下方的柔和投影；只画卡外形之外的部分（卡面内部不让阴影透上来）。 */
private fun DrawScope.drawFavoriteToastShadow() {
    val radius = FavoriteToastMetrics.CARD_RADIUS.toPx()
    val inset = FavoriteToastMetrics.SHADOW_INSET_X.toPx()
    val offset = FavoriteToastMetrics.SHADOW_OFFSET_Y.toPx()
    val left = inset
    val top = offset
    val right = size.width - inset
    val bottom = size.height + offset
    if (right <= left || bottom <= top) return

    val paint = Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.BLACK
        alpha = (255f * FavoriteToastMetrics.SHADOW_ALPHA).toInt()
        maskFilter = BlurMaskFilter(
            FavoriteToastMetrics.SHADOW_BLUR.toPx(),
            BlurMaskFilter.Blur.NORMAL,
        )
    }
    val cardShape = Path().apply {
        addRoundRect(
            RoundRect(
                0f,
                0f,
                size.width,
                size.height,
                CornerRadius(radius),
            )
        )
    }
    drawIntoCanvas { canvas ->
        val native = canvas.nativeCanvas
        val save = native.save()
        native.clipOutPath(cardShape.asAndroidPath())
        native.drawRoundRect(left, top, right, bottom, radius, radius, paint)
        native.restoreToCount(save)
    }
}
