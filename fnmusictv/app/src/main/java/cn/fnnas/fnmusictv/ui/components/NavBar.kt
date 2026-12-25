package cn.fnnas.fnmusictv.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.R
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import cn.fnnas.fnmusictv.ui.theme.Palette
import kotlin.math.roundToInt

/** 导航项。顺序与参考图一致：主页 / 新发现 / 视频 / 广播 / 资料库 / 正在播放 + 搜索 / 设置。 */
enum class NavTarget(val label: String) {
    Home("主页"),
    New("新发现"),
    Library("资料库"),
    NowPlaying("正在播放"),
    Search("搜索"),
    Settings("设置"),
}

private val NavIdle = Color(0xFF9A9A9C)
private val NavPill = Color(0xFFE6E6E6)
private val NavPillText = Color(0xFF161616)
/**
 * 气泡项（白色气泡 / 焦点项）CJK 文字的补粗描边：SF Pro 不含 CJK，系统 fallback 字体在
 * 600 / 700 字重下字形相同（真机截图逐像素一致），所以气泡态再叠一层同色描边模拟
 * 加粗量（与歌词中文行的 fakeBold 同一思路，按 25sp 字号缩小）。
 * 2026-12-21：用户要求「再减少 50 字重」→ 700 → 650，补粗描边 0.8 → 0.4px；
 * ui48 起颜色 / 字重 / 描边全部只跟随白色气泡，当前页不再单独高亮。
 */
private const val NavActiveBoldStrokePx = 0.4f

/** 大胶囊描边（比页面底色 #282829 亮一级，形成「镂空圈」的边）。 */
private val NavOutline = Color(0xFF343436)
private val NavOutlineWidth = 2.dp

/** 胶囊左右内边距：滑块距描边 ≈ 8（15 - 滑块外扩 7.25），与滑块上下留 8 一致。 */
private val NavItemPadding = 15.dp

/* 顶栏图标（素材：`am素材/图标素材`，画布 120×120，墨迹 97 / 104）：
   - 按参考图墨迹 35（搜索）/ 40（设置）反算画布 43 / 46；
   - 图标项内边距 27.5（文字项是 29.75），使聚焦胶囊 ≈ 墨迹 + 77（参考图 112 / 117）。 */
private val SearchIconCanvas = 43.dp
private val SettingsIconCanvas = 46.dp
private val IconItemPad = 27.5.dp

/** 素材自带的未选中灰（搜索 138 / 设置 136），按素材原色取用。 */
private val SearchIconIdle = Color(0xFF8A8A8C)
private val SettingsIconIdle = Color(0xFF888888)

private const val NavBarHeight = 74
private const val NavItemHeight = 58
private val TextItemPad = 29.75.dp

/** 滑块相对导航项边界向左右各外扩 7.25：项宽 = 文字 + 59.5 → 滑块 = 文字 + 74（两字即 124）。 */
private val PillExpand = 7.25.dp

/** 滑块平滑移动时长：遥控器连按时按最短路径滑过去，不做淡入淡出（焦点指示只此一个）。 */
private const val SliderMs = 240

/** 气泡项字重（普通 500 / 气泡 650）与中文补粗描边的过渡时长：与滑块 [SliderMs] 同步。 */
private const val NavBoldMs = SliderMs
private const val NavNormalWeight = 500
private const val NavActiveWeight = 650

/**
 * 顶部导航胶囊（2026-11-24 改为「镂空大胶囊」样式）。
 *
 * 尺寸来自参考图逐像素实测（1920×1080，1dp = 1px）：
 * - 容器高 74、圆角 37、内边距 15；每个导航项高 58；
 * - **外观**：内部填页面底色 `Palette.Bg`（#282829，参考图 JPEG 量到 #28282A）、
 *   外圈 2px 描边 `#343436`（`NavOutline`）——所以看上去是「一枚大胶囊把控件圈住，里面是真空的」；
 *   胶囊下方压一层向下渐隐的投影（模糊底影 + 8 道极淡圆角层），让顶栏从页面上浮起来；
 * - 相邻文字块间距 61（每项左右各 30.5 的留白）；
 * - 焦点滑块 = 项宽 + 14.5，项宽 = 文字宽 + 59.5，即滑块 = **文字 + 74** —— 宽度随文字宽度动态变化；
 * - 滑块是**全栏唯一的一个**，焦点在项间移动时用 [tween] 同时平移 left / width；
 *   不再为「当前页」画暗色胶囊；2026-12-21 ui48 起「当前页」也不再单独用白字 / 加粗区分
 *   （颜色、字重、中文补粗描边全部只跟随白色气泡），因此全栏只有一个强提示。
 */
@Composable
fun NavBar(
    selected: NavTarget,
    onSelect: (NavTarget) -> Unit,
    searchFocus: FocusRequester,
    settingsFocus: FocusRequester,
    homeFocus: FocusRequester? = null,
    selectedFocus: FocusRequester? = null,
    downFocus: FocusRequester? = null,
    entryPillVisible: Boolean = true,
) {
    val focusFor: (NavTarget) -> FocusRequester? = { target ->
        when {
            target == NavTarget.Home && homeFocus != null -> homeFocus
            target == selected && selectedFocus != null -> selectedFocus
            else -> null
        }
    }

    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()

    // 每项宽度（px）：文字项 = 文字宽 + 2×29.75，图标项 = 画布 + 2×27.5。
    // 文字按 500 / 650 两种字重（2026-12-21 普通 500、气泡项 700 后再减 50 → 650）的较大值取，避免加粗过渡时行宽跳动。
    val itemWidthPx = remember(density, measurer) {
        val normal = TextStyle(fontFamily = SfProFontFamily, fontSize = 25.sp, lineHeight = 25.sp, fontWeight = FontWeight(500))
        val activeStyle = normal.copy(fontWeight = FontWeight(650))
        val textPad = with(density) { TextItemPad.toPx() } * 2f
        val iconPad = with(density) { IconItemPad.toPx() } * 2f
        NavTarget.entries.associateWith { target ->
            when (target) {
                NavTarget.Search -> with(density) { SearchIconCanvas.toPx() } + iconPad
                NavTarget.Settings -> with(density) { SettingsIconCanvas.toPx() } + iconPad
                else -> maxOf(
                    measurer.measure(target.label, style = normal).size.width,
                    measurer.measure(target.label, style = activeStyle).size.width,
                ).toFloat() + textPad
            }
        }
    }
    val itemStartPx = remember(itemWidthPx) {
        var acc = 0f
        NavTarget.entries.associateWith { target -> acc.also { acc += itemWidthPx.getValue(target) } }
    }
    val itemWidth = remember(itemWidthPx, density) {
        itemWidthPx.mapValues { (_, px) -> with(density) { px.toDp() } }
    }

    // 焦点落在哪一项 → 滑块滑到哪；焦点离开导航栏 → 滑块淡出（位置保持在最后一项）。
    // 初值取「当前页那一项」：换页时导航栏是新建的，若从 Home 起步会先闪到「主页」再滑过来。
    val focusedItems = remember { mutableStateListOf<NavTarget>() }
    var sliderTarget by remember { mutableStateOf(selected) }
    val onItemFocus: (NavTarget, Boolean) -> Unit = { target, focused ->
        if (focused) {
            if (!focusedItems.contains(target)) focusedItems.add(target)
            sliderTarget = target
        } else {
            focusedItems.remove(target)
        }
    }

    val expandPx = with(density) { PillExpand.toPx() }
    val pillTop = with(density) { ((NavBarHeight - NavItemHeight) / 2).dp.toPx() }

    // 页面刚进入的 ~400ms：滑块先按「当前页」显示；焦点状态接管后（或超时后）再跟随焦点。
    // 从详情页返回资料库且马上要把焦点还给内容时传 false：顶栏滑块不要先按「当前页」亮 400ms 再消失
    //（用户反馈：返回时顶部「资料库」胶囊闪一下/消失，同时画面还在上下窜）。
    var entryGrace by remember { mutableStateOf(entryPillVisible) }
    LaunchedEffect(Unit) {
        if (entryGrace) {
            kotlinx.coroutines.delay(400)
            entryGrace = false
        }
    }

    // 注意：这里保留动画的 State 对象（不 by 解构），滑块在 layout/draw 阶段读取 value。
    // 若在组合阶段读取，滑块每帧都会让整个 NavBar 重组（6 个文字项 + 图标），
    // 在电视上实测会把 16.7ms 的帧拖到 50~100ms（2026-11-25 真机 A/B）。
    val pillAlpha = animateFloatAsState(
        // 刚进入页面的一小段时间里先按「当前页」显示滑块：等焦点落到导航项（或落到内容）再交给焦点状态，
        // 避免换页瞬间滑块先消失一下。
        targetValue = if (focusedItems.isEmpty() && entryGrace) 1f else if (focusedItems.isEmpty()) 0f else 1f,
        animationSpec = tween(140),
        label = "navPillAlpha",
    )
    // 气泡是否可见（焦点在顶栏内，或刚进页面的展示期）。加粗只跟随「白色气泡所在项」：
    // 气泡移走（含焦点进内容、气泡淡出）该项即回默认字重；使用非动画的当前意图值即可，
    // 每项内部再用与滑块同参数的 240ms tween 过渡字重 / 描边，实现平滑加重与恢复。
    val pillVisible = focusedItems.isNotEmpty() || entryGrace
    val pillLeft = animateFloatAsState(
        targetValue = itemStartPx.getValue(sliderTarget) - expandPx,
        animationSpec = tween(SliderMs, easing = FastOutSlowInEasing),
        label = "navPillLeft",
    )
    val pillWidth = animateFloatAsState(
        targetValue = itemWidthPx.getValue(sliderTarget) + expandPx * 2f,
        animationSpec = tween(SliderMs, easing = FastOutSlowInEasing),
        label = "navPillWidth",
    )

    // 顶栏是一枚「大镂空胶囊」：内圈填页面底色（#282829，参考图 JPEG 量到 #28282A），外圈 2px 描边 #343436。
    // 大胶囊**不带**投影；立体感全在**左右横移的白色小胶囊**上——它的投影要「明显」，
    // 所以滑块不再被大胶囊的 clip 裁掉：胶囊底色 / 描边改用 drawRoundRect 手绘（不裁剪子项）。
    val outlinePx = with(density) { NavOutlineWidth.toPx() }
    val padPx = with(density) { NavItemPadding.toPx() }
    Box(
        modifier = Modifier
            .height(NavBarHeight.dp)
            .drawBehind {
                val radius = CornerRadius(size.height / 2f)
                drawRoundRect(color = Palette.Bg, cornerRadius = radius)
                drawRoundRect(
                    color = NavOutline,
                    topLeft = Offset(outlinePx / 2f, outlinePx / 2f),
                    size = Size(size.width - outlinePx, size.height - outlinePx),
                    cornerRadius = radius,
                    style = Stroke(width = outlinePx),
                )
            },
    ) {
        // 白色焦点滑块：真阴影打底 + 12 层向外扩张的柔和投影（参考图里阴影很明显，光靠 elevation 不够）。
        // 画在子项之前 = 永远在文字 / 图标下面，全栏只有这一个高亮。
        NavPill(
            alpha = pillAlpha,
            leftPx = pillLeft,
            widthPx = pillWidth,
            padPx = padPx,
            topPx = pillTop,
        )
        Row(
            // 高度撑满胶囊（74）+ 左右各 15 的内边距 = 胶囊总宽；**不能 fillMaxWidth**（会把胶囊拉成整屏宽）。
            Modifier.height(NavBarHeight.dp).padding(horizontal = NavItemPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavTextItem(NavTarget.Home, pillVisible && sliderTarget == NavTarget.Home, itemWidth.getValue(NavTarget.Home), focusFor(NavTarget.Home), downFocus, onItemFocus) { onSelect(NavTarget.Home) }
            NavTextItem(NavTarget.New, pillVisible && sliderTarget == NavTarget.New, itemWidth.getValue(NavTarget.New), focusFor(NavTarget.New), downFocus, onItemFocus) { onSelect(NavTarget.New) }
            NavTextItem(NavTarget.Library, pillVisible && sliderTarget == NavTarget.Library, itemWidth.getValue(NavTarget.Library), focusFor(NavTarget.Library), downFocus, onItemFocus) { onSelect(NavTarget.Library) }
            NavTextItem(NavTarget.NowPlaying, pillVisible && sliderTarget == NavTarget.NowPlaying, itemWidth.getValue(NavTarget.NowPlaying), focusFor(NavTarget.NowPlaying), downFocus, onItemFocus) { onSelect(NavTarget.NowPlaying) }
            // 图标项也要挂 `selectedFocus`（= 当前页那一项的 requester），否则「设置 / 搜索页里按 ↑ 回顶栏」
            // 指向的是一个没挂到任何节点上的 requester，焦点原地不动（2026-11-27 修）。
            NavIconItem(focusFor(NavTarget.Search) ?: searchFocus, NavTarget.Search, pillVisible && sliderTarget == NavTarget.Search, itemWidth.getValue(NavTarget.Search), downFocus, onItemFocus) { onSelect(NavTarget.Search) }
            NavIconItem(focusFor(NavTarget.Settings) ?: settingsFocus, NavTarget.Settings, pillVisible && sliderTarget == NavTarget.Settings, itemWidth.getValue(NavTarget.Settings), downFocus, onItemFocus) { onSelect(NavTarget.Settings) }
        }
    }
}

/**
 * 白色焦点滑块。
 *
 * 动画值**只在 layout / draw 阶段读取**：宽度在 measure 阶段读（只触发 remeasure，不触发重组），
 * 位置在 `offset{}`（placement）里读，透明度在 `graphicsLayer`（draw）里读。
 * 这样 240ms 的滑块平移动画不会让 NavBar（6 个文字项 / 图标项）每帧重组。
 */
@Composable
private fun NavPill(
    alpha: State<Float>,
    leftPx: State<Float>,
    widthPx: State<Float>,
    padPx: Float,
    topPx: Float,
) {
    Layout(
        content = {},
        modifier = Modifier
            .offset { IntOffset((padPx + leftPx.value).roundToInt(), topPx.roundToInt()) }
            .graphicsLayer { this.alpha = alpha.value }
            .shadow(
                elevation = 6.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = Color.Black,
                spotColor = Color.Black,
            )
            .drawBehind {
                // 12 层逐层向外扩张、每层 2.2% 黑（≈ 满强度的一半）：越靠胶囊越深、约 24~33px 外衰减到 0，
                // 层数多所以看不出台阶。形状**向下偏重**（参考图里阴影几乎都在下方）：上扩 0.2×、下扩 1.4×。
                for (i in 1..12) {
                    val grow = i * 2f
                    val up = grow * 0.2f
                    val down = grow * 1.4f
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.022f),
                        topLeft = Offset(-grow, -up),
                        size = Size(size.width + grow * 2f, size.height + up + down),
                        cornerRadius = CornerRadius(size.height / 2f + grow),
                    )
                }
            }
            .clip(CircleShape)
            .background(NavPill),
    ) { _, _ ->
        val w = widthPx.value.roundToInt().coerceAtLeast(1)
        val h = NavItemHeight.dp.roundToPx()
        layout(w, h) {}
    }
}

@Composable
private fun NavTextItem(
    target: NavTarget,
    /** 白色气泡当前是否落在这一项上（只看气泡，不看「当前页」）。 */
    bubbleOn: Boolean,
    itemWidth: Dp,
    focusRequester: FocusRequester? = null,
    downFocus: FocusRequester? = null,
    onFocusChange: (NavTarget, Boolean) -> Unit,
    onClick: () -> Unit,
) {
    // 文字颜色同样只跟随白色气泡：气泡在哪项，哪项黑字；气泡移走即恢复默认暗灰
    //（「当前页」不再保留白色高亮，避免气泡之外出现第二处强提示）。
    val textColor by animateColorAsState(
        targetValue = if (bubbleOn) NavPillText else NavIdle,
        animationSpec = tween(140),
        label = "navText",
    )
    // 字重 / 中文补粗描边只跟随白色气泡：500 ↔ 650 + 0 → 0.4px 描边，与滑块同为 240ms tween。
    val boldProgress by animateFloatAsState(
        targetValue = if (bubbleOn) 1f else 0f,
        animationSpec = tween(NavBoldMs, easing = FastOutSlowInEasing),
        label = "navBold",
    )
    Box(
        modifier = Modifier
            .width(itemWidth)
            .height(NavItemHeight.dp)
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .then(
                if (downFocus != null) Modifier.focusProperties { down = downFocus }
                else Modifier
            )
            .onFocusChanged {
                onFocusChange(target, it.isFocused)
            }
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick,
            )
            .testTag("nav-" + target.name.lowercase()),
        contentAlignment = Alignment.Center,
    ) {
        val navTextStyle = TextStyle(
            fontFamily = SfProFontFamily,
            fontSize = 25.sp,
            lineHeight = 25.sp,
            // 2026-12-21 用户要求：普通 400 → 500；气泡项 500 → 600 → 700 → 650（再减 50）。
            // 2026-12-21 晚：加粗只跟白色气泡走，并随滑块同步平滑加重 / 恢复（默认假设见 NavBar）。
            fontWeight = FontWeight((NavNormalWeight + (NavActiveWeight - NavNormalWeight) * boldProgress).roundToInt()),
        )
        val boldStrokePx = NavActiveBoldStrokePx * boldProgress
        // 气泡项中文再补一层 0.4px 描边：系统 CJK fallback 不区分 600 / 700，纯改权值真机无变化。
        // 描边宽度随 boldProgress 0 → 0.4px 平滑变化；为 0 时只画填充层（Stroke(0) 会画成发丝线）。
        if (boldStrokePx > 0.01f && !isPureLatin(target.label)) {
            Box(contentAlignment = Alignment.Center) {
                StretchedText(
                    text = target.label,
                    style = navTextStyle.copy(
                        drawStyle = Stroke(width = boldStrokePx, join = StrokeJoin.Round)
                    ),
                    color = textColor,
                    maxLines = 1,
                    softWrap = false,
                )
                StretchedText(
                    text = target.label,
                    style = navTextStyle,
                    color = textColor,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        } else {
            StretchedText(
                text = target.label,
                style = navTextStyle,
                color = textColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

/**
 * 顶栏图标项（搜索 / 设置）。
 *
 * 图形取自 `am素材/图标素材`：`*_off` 是未选中态、`*_on` 是被选中态，
 * 两组素材形状一致、只有颜色不同（搜索 #8A8A8C→#000000，设置 #888888→#E6E6E6）。
 * 参考图里聚焦态（#E6E6E6 白胶囊）的图标是黑色；
 * 2026-12-21 ui48 起图标颜色也只跟随白色气泡（气泡内黑图标，气泡外回素材原灰，
 * 当前页不再保留白色高亮），用 [ColorFilter] 给位图着色，位图只提供轮廓——
 * 这样 140ms 换色与文字项完全同步，滑块本身不参与着色。
 */
@Composable
private fun NavIconItem(
    focusRequester: FocusRequester,
    target: NavTarget,
    /** 白色气泡当前是否落在这一项上（只看气泡，不看「当前页」）。 */
    bubbleOn: Boolean,
    itemWidth: Dp,
    downFocus: FocusRequester? = null,
    onFocusChange: (NavTarget, Boolean) -> Unit,
    onClick: () -> Unit,
) {
    val isSearch = target == NavTarget.Search
    val iconColor by animateColorAsState(
        targetValue = if (bubbleOn) NavPillText else if (isSearch) SearchIconIdle else SettingsIconIdle,
        animationSpec = tween(140),
        label = "navIconColor",
    )
    val art = when {
        isSearch && bubbleOn -> R.drawable.nav_search_on
        isSearch -> R.drawable.nav_search_off
        bubbleOn -> R.drawable.nav_settings_on
        else -> R.drawable.nav_settings_off
    }
    Box(
        modifier = Modifier
            .width(itemWidth)
            .height(NavItemHeight.dp)
            .focusRequester(focusRequester)
            .then(
                if (downFocus != null) Modifier.focusProperties { down = downFocus }
                else Modifier
            )
            .onFocusChanged {
                onFocusChange(target, it.isFocused)
            }
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onClick,
            )
            .testTag("nav-" + target.name.lowercase()),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(art),
            contentDescription = null,
            colorFilter = ColorFilter.tint(iconColor),
            modifier = Modifier.size(if (isSearch) SearchIconCanvas else SettingsIconCanvas),
        )
    }
}
