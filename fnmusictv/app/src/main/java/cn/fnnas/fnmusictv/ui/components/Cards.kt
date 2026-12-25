package cn.fnnas.fnmusictv.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import cn.fnnas.fnmusictv.data.Cover
import cn.fnnas.fnmusictv.data.CoverLoader
import cn.fnnas.fnmusictv.data.HeroCard
import cn.fnnas.fnmusictv.data.HeroStyle
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import cn.fnnas.fnmusictv.ui.theme.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HeroCardView(
    card: HeroCard,
    focusRequester: FocusRequester?,
    index: Int = 0,
    upFocus: FocusRequester? = null,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    var focused by remember { mutableStateOf(false) }
    // 2026-12-20 性能：保留 State 对象，scale 只在 graphicsLayer 的 lambda 里读（layer 阶段）；
    // 参数式 graphicsLayer(scaleX = scale.value, …) 会在组合阶段读 .value，缩放动画每帧重组整张卡片。
    val scale = animateFloatAsState(
        targetValue = if (focused) 1.13f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "heroScale",
    )

    Box(
        modifier = Modifier
            .width(DimensProxy.LargeCardWidth.dp)
            .height(DimensProxy.LargeCardHeight.dp)
            .zIndex(if (focused) 2f else 0f)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            // 最上面这一行按 ↑ 要能回到顶部导航栏：几何搜索在这条边上不可靠，显式指定。
            .then(if (upFocus != null) Modifier.focusProperties { up = upFocus } else Modifier)
            .testTag("hero-$index")
            .onFocusChanged { focused = it.isFocused }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    ) {
        // 放大只作用在内容层（内层 Box），焦点节点自身保持未缩放的 bounds：
        // 否则 Compose 的 bringIntoView 按放大后的包围盒去滚动父容器，横向换卡时整页会上下抖一次。
        Box(Modifier.fillMaxSize().graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }) {
            when (card.style) {
                HeroStyle.Editorial -> EditorialCard(card, focused)
                HeroStyle.CoverPanel -> CoverPanelCard(card, focused)
                HeroStyle.Artists -> ArtistsCard(card, focused)
                else -> FullBleedCard(card, focused)
            }
        }
    }
}

private object DimensProxy {
    const val LargeCardWidth = 410f
    const val LargeCardHeight = 550f
    const val CardWidth = 322f
    const val CardArtSize = 322f
}

@Composable
private fun FullBleedCard(card: HeroCard, focused: Boolean) {
    val shape = RoundedCornerShape(18.dp)
    Box(Modifier.fillMaxSize().clip(shape)) {
        if (card.bgRes != null) {
            Image(
                painter = painterResource(card.bgRes),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else if (card.images.size >= 4) {
            Collage(card.images.take(4))
        } else if (card.images.isNotEmpty()) {
            Cover(card.images.first(), Modifier.fillMaxSize(), targetPx = 480)
        } else {
            GradientArtwork(card.accent)
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.42f to Color.Transparent,
                        1f to Color(0xC4000000),
                    )
                )
        )
        Column(Modifier.align(Alignment.BottomStart).padding(start = 20.dp, end = 20.dp, bottom = 24.dp)) {
            StretchedText(
                card.label,
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 21.sp, color = Color(0xCCFFFFFF), fontWeight = FontWeight.Medium),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(1.dp))
            StretchedText(
                card.title,
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 24.sp, color = Color(0xFFEFEFEF), fontWeight = FontWeight.Bold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (card.subtitle.isNotBlank()) {
                Spacer(Modifier.height(0.dp))
                StretchedText(
                    card.subtitle,
                    style = TextStyle(fontFamily = SfProFontFamily, fontSize = 24.sp, color = Color(0xFFEFEFEF), lineHeight = 30.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (focused) {
            Box(Modifier.fillMaxSize().background(Color(0x14FFFFFF)))
        }
    }
}

@Composable
private fun EditorialCard(card: HeroCard, focused: Boolean) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        Modifier
            .fillMaxSize()
            .clip(shape)
            .background(if (focused) Color(0xFF454547) else Color(0xFF3A3A3C))
            .padding(20.dp)
    ) {
        Box(
            Modifier
                .width(370.dp)
                .height(370.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF2C2C2E))
        ) {
            when {
                card.artRes != null -> Image(
                    painter = painterResource(card.artRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                card.images.size >= 4 -> Collage(card.images.take(4))
                card.images.isNotEmpty() -> Cover(card.images.first(), Modifier.fillMaxSize(), targetPx = 480)
                else -> GradientArtwork(card.accent)
            }
        }
        Spacer(Modifier.weight(1f))
        StretchedText(
            card.label,
            style = TextStyle(fontFamily = SfProFontFamily, fontSize = 21.sp, color = Color(0xFFB2B2B2)),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(3.dp))
        StretchedText(
            card.title,
            style = TextStyle(fontFamily = SfProFontFamily, fontSize = 24.sp, color = Color(0xFFEFEFEF), fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(3.dp))
        StretchedText(
            card.subtitle,
            style = TextStyle(fontFamily = SfProFontFamily, fontSize = 24.sp, color = Color(0xFFE8E8E8), lineHeight = 30.sp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * 「更多<歌手>的作品」卡（参考 `am素材/首页` 第 3 张卡）：上 410×410 方形封面（满宽），
 * 下 140 高文字背板；背板色取自封面亮部主色（[ArtworkTone]），纵向 100% → 88% 渐变，
 * 封面底 16px 渐隐入背板（方形封面与长方形卡片的过渡）。
 *
 * 文字颜色不写死：按背板**文字所在区域**的平均明度选墨色（亮底用 `#222222`、暗底用白色），
 * 并用 [TextContrast.fitStops] 把背板明度微调到 WCAG AA（4.5:1）——浅粉 / 浅黄这类高亮封面
 * 也不会再出现「白字糊在浅底上」。
 */
@Composable
private fun CoverPanelCard(card: HeroCard, focused: Boolean) {
    val shape = RoundedCornerShape(18.dp)
    val coverUrl = card.images.firstOrNull()
    var panelColor by remember(coverUrl) { mutableStateOf(Color(card.accent)) }
    LaunchedEffect(coverUrl) {
        val bitmap = CoverLoader.load(coverUrl) ?: return@LaunchedEffect
        withContext(Dispatchers.Default) { ArtworkTone.panelColor(bitmap) }?.let { panelColor = it }
    }
    val rawBottom = Color(panelColor.red * 0.88f, panelColor.green * 0.88f, panelColor.blue * 0.88f)
    // 文字落在背板下半部分（距底 20）：取偏下的混合色判断明暗，再把渐变两端整体微调到达标。
    val ink = TextContrast.inkFor(TextContrast.mix(panelColor, rawBottom, 0.75f))
    val fitted = TextContrast.fitStops(ink, listOf(panelColor, rawBottom))
    val panelTop = fitted[0]
    val panelBottom = fitted[1]
    val inkShadow = TextContrast.inkShadow(ink)
    Box(Modifier.fillMaxSize().clip(shape).background(Color(0xFF2C2C2E))) {
        Cover(
            coverUrl,
            Modifier.fillMaxWidth().height(410.dp),
            contentScale = ContentScale.Crop,
            targetPx = 480,
        )
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .offset(y = 394.dp)
                .fillMaxWidth()
                .height(16.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, panelTop)))
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(140.dp)
                .background(Brush.verticalGradient(listOf(panelTop, panelBottom)))
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp)
        ) {
            StretchedText(
                card.label,
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 21.sp, color = ink, shadow = inkShadow),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            StretchedText(
                card.title,
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 24.sp, color = ink, fontWeight = FontWeight.Bold, shadow = inkShadow),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            StretchedText(
                card.subtitle,
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 24.sp, color = ink, lineHeight = 30.sp, shadow = inkShadow),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (focused) {
            Box(Modifier.fillMaxSize().background(Color(0x10FFFFFF)))
        }
    }
}

/**
 * 「<歌手>与类似艺人」卡（参考 `am素材/首页`/mockup）：三个不同直径的圆形头像 +
 * 主歌手头像主题色的竖直渐变背景。位置按 mockup 实测（410×550、1dp=1px）：
 * 大圆 30,20 ⌀244；相机圆 274,123 ⌀136；小圆 128,268 ⌀122；文字左 24、距底 26。
 *
 * **封面取色保留**（[ArtworkTone.themeColor] → 0.72× 到 1.55× 的竖直渐变）；
 * 文字颜色按卡片下部（文字所在区域）的平均明度选墨色，并把渐变明度微调到 WCAG AA。
 */
@Composable
private fun ArtistsCard(card: HeroCard, focused: Boolean) {
    val shape = RoundedCornerShape(18.dp)
    val leadUrl = card.images.getOrNull(0)
    var theme by remember(card.id) { mutableStateOf(Color(card.accent)) }
    LaunchedEffect(leadUrl) {
        val bitmap = CoverLoader.load(leadUrl) ?: return@LaunchedEffect
        withContext(Dispatchers.Default) { ArtworkTone.themeColor(bitmap) }?.let { theme = it }
    }
    val rawTop = Color(theme.red * 0.72f, theme.green * 0.72f, theme.blue * 0.72f)
    val rawBottom = Color(
        (theme.red * 1.55f).coerceAtMost(1f),
        (theme.green * 1.55f).coerceAtMost(1f),
        (theme.blue * 1.55f).coerceAtMost(1f),
    )
    // 文字压在卡片底部（距底 26）→ 用偏下的混合色判断明暗。
    val ink = TextContrast.inkFor(TextContrast.mix(rawTop, rawBottom, 0.85f))
    val fitted = TextContrast.fitStops(ink, listOf(rawTop, rawBottom))
    val inkShadow = TextContrast.inkShadow(ink)
    Box(
        Modifier
            .fillMaxSize()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(fitted[0], fitted[1])))
    ) {
        CircleAvatar(card.images.getOrNull(0), x = 30.dp, y = 20.dp, size = 244.dp)
        CircleAvatar(card.images.getOrNull(1), x = 274.dp, y = 123.dp, size = 136.dp)
        CircleAvatar(card.images.getOrNull(2), x = 128.dp, y = 268.dp, size = 122.dp)
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(start = 24.dp, end = 24.dp, bottom = 26.dp)
        ) {
            StretchedText(
                card.label,
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 21.sp, color = ink, shadow = inkShadow),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            StretchedText(
                card.title,
                style = TextStyle(fontFamily = SfProFontFamily, fontSize = 24.sp, color = ink, fontWeight = FontWeight.Bold, shadow = inkShadow),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (focused) {
            Box(Modifier.fillMaxSize().background(Color(0x10FFFFFF)))
        }
    }
}

@Composable
private fun CircleAvatar(url: String?, x: Dp, y: Dp, size: Dp) {
    Cover(
        url,
        Modifier
            .offset(x = x, y = y)
            .size(size)
            .clip(CircleShape),
        contentScale = ContentScale.Crop,
        // 圆形头像最大 244dp，按显示尺寸解码（原来是全尺寸）
        targetPx = size.value.toInt(),
    )
}

@Composable
private fun Collage(images: List<String>) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.weight(1f)) {
            Cover(images[0], Modifier.weight(1f).fillMaxSize(), targetPx = 240)
            Spacer(Modifier.width(2.dp))
            Cover(images[1], Modifier.weight(1f).fillMaxSize(), targetPx = 240)
        }
        Spacer(Modifier.height(2.dp))
        Row(Modifier.weight(1f)) {
            Cover(images[2], Modifier.weight(1f).fillMaxSize(), targetPx = 240)
            Spacer(Modifier.width(2.dp))
            Cover(images[3], Modifier.weight(1f).fillMaxSize(), targetPx = 240)
        }
    }
}

/** 普通方形封面卡片（320 封面 + 两行文字）。*/
@Composable
fun MediaCard(
    title: String,
    subtitle: String,
    imageUrl: String?,
    focusRequester: FocusRequester? = null,
    upFocus: FocusRequester? = null,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    var focused by remember { mutableStateOf(false) }
    // 2026-12-20 性能：保留 State 对象，缩放只在 graphicsLayer 的 lambda 里读，动画每帧不重组卡片。
    val scale = animateFloatAsState(
        targetValue = if (focused) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "cardScale",
    )
    Column(
        modifier = Modifier
            .width(DimensProxy.CardWidth.dp)
            .zIndex(if (focused) 2f else 0f)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .then(if (upFocus != null) Modifier.focusProperties { up = upFocus } else Modifier)
            .onFocusChanged { focused = it.isFocused }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    ) {
        // 放大只作用在内容层：焦点节点的 bounds 保持原尺寸，bringIntoView 才不会把父容器
        // 按放大后的包围盒滚动（2026-11-27：横向换卡时整页上下抖 48px 的根因）。
        Column(Modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        }) {
            Box(
                Modifier
                    .size(DimensProxy.CardArtSize.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF333335))
            ) {
                Cover(imageUrl, Modifier.fillMaxSize(), targetPx = 480)
                if (focused) {
                    Box(Modifier.fillMaxSize().background(Color(0x18FFFFFF)))
                }
            }
            Spacer(Modifier.height(12.dp))
            StretchedText(
                title,
                style = TextStyle(
                    fontFamily = SfProFontFamily,
                    fontSize = 25.sp,
                    color = if (focused) Color(0xFFEEEEEE) else Color(0xFF8F8F90),
                    fontWeight = if (focused) FontWeight.Medium else FontWeight.Normal,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(9.dp))
            StretchedText(
                subtitle,
                style = TextStyle(
                    fontFamily = SfProFontFamily,
                    fontSize = 24.sp,
                    color = if (focused) Color(0xFF909091) else Color(0xFF6D6D6D),
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun GradientArtwork(accent: Int) {
    val base = Color(accent)
    val variant = (accent ushr 8) % 3
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(base, base.copy(alpha = 0.85f), Color(0xFF2A1A1E)),
                )
            )
    ) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (variant) {
                0 -> {
                    val p1 = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, h * 0.05f)
                        lineTo(w * 0.72f, h * 0.42f)
                        lineTo(0f, h * 0.92f)
                        close()
                    }
                    drawPath(p1, Color(0x55FF7AA2))
                    val p2 = androidx.compose.ui.graphics.Path().apply {
                        moveTo(w * 0.28f, h * 0.18f)
                        lineTo(w, h * 0.52f)
                        lineTo(w * 0.28f, h * 0.92f)
                        close()
                    }
                    drawPath(p2, Color(0x33FFD1A6))
                }

                1 -> {
                    drawCircle(Color(0x44FFFFFF), radius = w * 0.42f, center = androidx.compose.ui.geometry.Offset(w * 0.78f, h * 0.30f))
                    drawCircle(Color(0x33FFD1A6), radius = w * 0.30f, center = androidx.compose.ui.geometry.Offset(w * 0.24f, h * 0.62f))
                    val p = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, h)
                        lineTo(w, h * 0.55f)
                        lineTo(w, h)
                        close()
                    }
                    drawPath(p, Color(0x44000000))
                }

                else -> {
                    val p1 = androidx.compose.ui.graphics.Path().apply {
                        moveTo(w * 0.12f, 0f)
                        lineTo(w * 0.9f, 0f)
                        lineTo(w * 0.45f, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(p1, Color(0x33FFFFFF))
                    val p2 = androidx.compose.ui.graphics.Path().apply {
                        moveTo(w * 0.55f, 0f)
                        lineTo(w, h * 0.35f)
                        lineTo(w, h)
                        close()
                    }
                    drawPath(p2, Color(0x33000000))
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, active: Boolean = false) {
    StretchedText(
        title,
        modifier = modifier,
        style = TextStyle(
            fontFamily = SfProFontFamily,
            fontSize = 31.sp,
            lineHeight = 31.sp,
            color = if (active) Color(0xFFF2F2F2) else Color(0xFFA3A3A5),
            fontWeight = FontWeight.Medium,
        ),
    )
}

/** 通用可聚焦表面：轻微放大 + 焦点高亮，供自定义卡片复用。*/
@Composable
fun FocusableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusScale: Float = 1.03f,
    content: @Composable (Boolean) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    var focused by remember { mutableStateOf(false) }
    // 2026-12-20 性能：保留 State 对象，缩放只在 graphicsLayer 的 lambda 里读，动画每帧不重组卡片。
    val scale = animateFloatAsState(
        targetValue = if (focused) focusScale else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "surfaceScale",
    )
    Box(
        modifier
            .zIndex(if (focused) 2f else 0f)
            .onFocusChanged { focused = it.isFocused }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    ) {
        // 同上：放大放在内层，焦点节点自身 bounds 不变。
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
        ) {
            content(focused)
        }
    }
}
