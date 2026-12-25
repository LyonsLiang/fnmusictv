package cn.fnnas.fnmusictv.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cn.fnnas.fnmusictv.ui.components.PlayingWaveform
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.tan
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import cn.fnnas.fnmusictv.data.Album
import cn.fnnas.fnmusictv.data.Cover
import cn.fnnas.fnmusictv.data.CoverLoader
import cn.fnnas.fnmusictv.data.FnHttp
import cn.fnnas.fnmusictv.data.Track
import cn.fnnas.fnmusictv.ui.AppViewModel
import cn.fnnas.fnmusictv.ui.PlayerReturn
import cn.fnnas.fnmusictv.ui.components.ArtworkTone
import cn.fnnas.fnmusictv.ui.components.FnIcons
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.components.TextLink
import cn.fnnas.fnmusictv.ui.player.PlayerFontFamily
import cn.fnnas.fnmusictv.ui.components.isPureLatin
import cn.fnnas.fnmusictv.ui.theme.LocalLatinFontWeight
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * 专辑详情页（2026-12-20 按 Xbox 版 Apple Music 1:1 重构；同日按真机反馈 + 用户标注图修正）。
 *
 * 版式（1920×1080，1dp = 1px，PM 实测数字直接换算）：
 * - 背景：封面主色压成低饱和暖褐，铺满整屏（顶部略亮、底部约暗 10%）。
 * - 封面卡：735×735 @ (80,80)、圆角 28（2026-12-21 上午调大），叠在列表之上（见下「两段式滚动」）。
 * - 右列对齐线（2026-12-20 叠图修正）：聚焦胶囊左缘 x=862（封面右缘 814 + 48）；播放按钮行左缘 x=897
 *   （与标题文字左缘 900 同一条线，差 3px）；文字左缘 x=900（标题 / 歌手 / 流派·年份 / 简介）。
 *   曲目行内容另起一条线：序号槽 865..925（右对齐，单个数字字形左缘≈910）、歌名 950（槽右缘 + 25）。
 * - 表头纵向节奏（2026-12-20 叠图差值修正，PM 实测字形顶）：标题 116 → 歌手 195 → 流派·年份 251 →
 *   简介两行（33 / 行高 47.5，块高 95）→ 按钮行 70 → 第一首文字顶 573。
 *   固定块（块顶）：顶部 103 + 标题块 70 + 14 + 歌手块 57 + 0 + 流派块 38 + 37 + 按钮行 70 + 34 = 423；
 *   有介绍时在流派与按钮之间再加 14 + 95 = 109 → 532。所以有介绍时按钮行 y=428..498、首行顶 532、
 *   首行文字顶≈573（按钮行下沿到首行文字顶 = 75）；没有介绍时简介块（含上方 14 间距）高度为 0，
 *   按钮行 y=319..389、首行顶 423、首行文字顶≈464。
 *   表头高度动态计算（有介绍 532 / 无介绍 423），不写死。
 * - 按钮行（x=897 起，右缘 1850）：210×70 播放胶囊 + 54 + 随机 Ø70 + 54 + ✓ Ø70 + 「…」Ø70 靠右（圆钮直径与播放胶囊高 70 一致）。
 * - 曲目行：高 109；序号槽 865..925 右对齐、歌名 34 x=950、时长 30 右对齐 1850；
 *   聚焦白胶囊 x=862..1872（高 92，左缘比文字左缘多 38 内边距），胶囊下方 42px 柔和阴影
 *   （向下偏移的模糊投影：底边下 3px 处最暗 0.40，42px 处归零；左右各内收 4，两端 10px 淡出）。
 * - 曲目末尾两行 30 灰字（发行日期 / N 首歌曲，M 分钟），之后 60 留白（含在 140 的 [AlbumMetrics.INFO_HEIGHT] 内）：
 *   这 60 就是 Xbox 的「信息块底 → 更多标题顶 60」间距，所以「更多」标题顶 = 信息块底边（infoBottom）。
 *   短专辑（信息块底边在封面下沿 y=815 之上）时信息块底部会补一段留白，使「更多」标题顶至少到
 *   封面底边 + [AlbumMetrics.MORE_MIN_TOP_GAP]（2026-12-21 修复：此前更多标题与卡片上沿被固定封面盖住）。
 * - 「更多{歌手}的作品」（该歌手还有其他专辑时）：标题 31 Medium @ x=80、标题块高 46；标题底 → 卡片顶 45
 *   （卡片顶 = 卡片焦点节点顶，含卡内 24 上行留白）；一行 320 封面卡（左起 80、间距 40），
 *   卡下名称 30 + 年份 28；聚焦封面 1.15×、名称 / 年份下移 24（重构前 HEAD 的样式原样搬回）。
 *
 * 两段式滚动（单一 LazyColumn 承载全部内容，整页只有一个纵向滚动容器）：
 * - 阶段①：焦点在曲目 1–3 时，锚点（= 首行顶 + 2×109：有介绍 750 / 无介绍 641）不小于它们的自然顶，
 *   滚动量被夹在 0，整页不动。
 * - 阶段②：从第 4 首起，焦点项顶被 [AlbumFocusScrollSpec] 锚到该锚点：每按一次 ↓ 滚动量 +109，
 *   右列整体上移一行；封面偏移 = max(0, 滚动量 − 阈值)，阈值 = 信息块底边 − 1080
 *   （内容坐标 infoBottom = headerHeight + N×109 + INFO_HEIGHT；2026-12-20 [UI-6] 由旧「区块项顶 − 888」改来）。
 *   滚到阈值时信息块底边正好贴住屏幕底边（年份 / 歌曲数贴底），「更多」标题顶（= infoBottom）刚到视口底边；
 *   曲目行（项高 109 < 200）的单独滚动在此截止：列表最多滚到阈值（+1px 探出，见 [AlbumMetrics.MORE_TITLE_PEEK]），
 *   倒数第二 / 最后一首停在该位置，封面仍钉在 y≈80；再往下列表不再单独下滚。
 *   边界：阈值 = 0 的短专辑（信息块底边已高于视口底边）不设截止，曲目照常落锚点、封面从第一像素起与列表同步上移；
 *   有「更多」区块且信息块底边仍低于封面下沿时，信息块会补留白把「更多」推到封面下方（见 AlbumScreen
 *   `infoExtraBottom`），避免固定封面盖住标题 / 卡片上沿；无「更多」区块时曲目最多滚到阈值，封面钉住。
 * - 阶段③：焦点进入「更多作品」卡片时，焦点项是 488 高的卡片，改用卡片锚点 390、不受阈值截止限制：
 *   封面偏移 = 滚动量 − 阈值，随列表逐像素同速上移（「更多」标题一冒头，封面就开始跟着动）。
 *   底部留白 32 让第一张卡片聚焦时列表先到最大滚动（卡片到不了 390），终态：
 *   卡片焦点节点顶 y=560、标题块顶 y=469（标题底 515 + 45）、信息块顶 y=329（信息块底 = 标题顶 469；
 *   可见文字 329..409，文字底到信息块底 60）、封面底边 y=204。
 *   这些值由两条关系锁定：coverBottom = 信息块底边屏幕 y − 265（= 815 − 1080），卡片顶 − 封面底边 = 356
 *   （标题底 515 + 45 − 204 = 356）。
 * - 封面是独立 Box，不随列表滚动；纵向偏移 = max(0, 列表滚动量 − 阈值)，滚动量由
 *   `firstVisibleItemIndex/Offset` + 固定项高换算，在 layout 阶段读取，滚动时不触发整页重组。
 *
 * 简介是异步到达的（vm.introOf）：到达前按无介绍布局，到达后表头长高、列表自然下移，不为介绍预留占位。
 * 阈值由动态表头（headerHeight）推出，所以简介到达时 scrollPx 与阈值同步 +109，封面位置不跳。
 *
 * 不回归：
 * - PlayerReturn：改用 Lazy 后快照的 index/offset 语义变为 `firstVisibleItemIndex/ScrollOffset`，
 *   还原时用它初始化 `rememberLazyListState`，再聚焦原点播行（或「播放」钮）。
 * - 回调（onPlay / onShuffle / onArtistClick / onMore / onOpenAlbum）与返回键、双击回顶栏均未改。
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun AlbumScreen(
    album: Album?,
    tracks: List<Track>,
    currentTrackGuid: String? = null,
    moreAlbums: List<Album> = emptyList(),
    onPlay: (Int) -> Unit,
    onShuffle: () -> Unit,
    onArtistClick: (String) -> Unit,
    onOpenAlbum: (Album) -> Unit = {},
    onMore: () -> Unit = {},
    // 详情页由 AppRoot 直接按参数渲染、不经过 PageWithNav，拿不到 vm；播放返回快照存在 AppViewModel，
    // 这里默认从当前 Activity 取与 AppRoot 同一个实例（AppRoot 的调用点无需改动）。
    vm: AppViewModel = viewModel(),
) {
    // 2026-12-19 从播放页返回：播放页是单屏切换，本页整体退出组合树，remember 的滚动状态会丢。
    // 快照属于本页（overlay 匹配）时直接用它初始化 LazyListState，避免先画顶部再滚到位的窜动。
    val returnSnap = remember(album?.guid) { vm.playerReturn?.takeIf { it.overlay == vm.overlay } }
    // LazyListState 按专辑 guid 建：从「更多作品」点进另一张专辑时，上一张的滚动位置不能带过去
    // （旧实现靠详情加载期间内容变短夹回 0，这里不依赖那种巧合）。返回播放页时 guid 已经在，初值生效。
    val listState = key(album?.guid) {
        rememberLazyListState(
            initialFirstVisibleItemIndex = returnSnap?.index ?: 0,
            initialFirstVisibleItemScrollOffset = returnSnap?.offset ?: 0,
        )
    }
    // 从播放页返回时，新出现的 LazyColumn 在拿到窗口焦点后会自动把焦点给「第一个可见项」。
    // 如果此时锚点 spec 生效，这个自动焦点会把刚还原好的深滚位置当成「项不在锚点」而一路拉回顶部
    // （离屏探针复现：还原到第 10 首时先聚焦了第 3 首、滚动量从 763 往回跑）。
    // 因此还原窗口内让 spec 返回 0（快照本身已把目标行放在锚点上），把焦点交回原点播行后再放开。
    val restoreInProgress = remember(album?.guid) { mutableStateOf(returnSnap != null) }
    val playFocus = remember { FocusRequester() }
    val rowFocus = remember(album?.guid, tracks.size) { List(tracks.size) { FocusRequester() } }
    val coverUrl = remember(album?.coverId) { FnHttp.coverUrl(album?.coverId, 1000) }
    // 专辑封面 / 曲目聚焦胶囊的 CSS 阴影都预先烘焙成一张位图，每帧只做一次 blit：
    // 这台电视上直接逐帧重放 32~40 个大面积半透明圆角矩形（多层 box-shadow 近似）会吃满 GPU，
    // 专辑页选曲 50th 帧耗时 ~46ms、整页按钮移动 ~69ms；预烘焙后分别回到 ~18ms / ~17ms。
    val coverShadow = remember {
        buildCssShadowImage(
            width = AlbumMetrics.COVER_SIZE.toFloat(),
            height = AlbumMetrics.COVER_SIZE.toFloat(),
            radius = AlbumMetrics.COVER_RADIUS.toFloat(),
            layers = AlbumMetrics.COVER_SHADOW_CSS_LAYERS,
            steps = AlbumMetrics.COVER_SHADOW_STEPS,
        )
    }
    val trackCapsuleShadow = remember {
        buildCssShadowImage(
            width = AlbumMetrics.TRACK_CAPSULE_WIDTH.toFloat(),
            height = AlbumMetrics.TRACK_CAPSULE_HEIGHT.toFloat(),
            radius = AlbumMetrics.TRACK_CAPSULE_RADIUS.toFloat(),
            layers = AlbumMetrics.TRACK_SHADOW_CSS_LAYERS,
            steps = AlbumMetrics.TRACK_SHADOW_STEPS,
        )
    }

    // 简介（Apple Music 编辑手记）：vm.introOf 读 vm.intros 状态，介绍数据晚到会自动补上。
    // 有则显示两行 + 末尾「更多」；没有（或还没到）时简介块高度为 0：按钮行与曲目整体上移，表头高度随之动态计算。
    val bioRaw = album?.let { vm.introOf(it) }
    val bio = remember(album?.guid, bioRaw) {
        bioRaw?.takeIf { it.isNotBlank() }?.let(::buildBioPreview)
    }

    // ---- 动态表头 / 滚动量 ----
    // 表头高度 = 固定部分（标题 / 歌手 / 流派 + 间距 + 按钮行）+（有介绍 ? 简介块 : 0）：
    // 有介绍 532（首行顶 532、首行文字顶≈573）；无介绍 423（首行顶 423、首行文字顶≈464）。
    // 介绍异步到达前按无介绍布局，到达后表头长高、列表自然下移（不为此预留占位）。
    val hasBio = bio != null
    val headerHeight = AlbumMetrics.headerHeight(hasBio)
    val morePresent = moreAlbums.isNotEmpty()
    // 轨道聚焦锚点 = 首行顶 + 2×109（有介绍 750 / 无介绍 641）：前 3 首自然顶 ≤ 锚点 → 滚动夹回 0；
    // 第 4 首起每 ↓ 一行正好滚 109。锚点随表头高度动态变化，阶段①②在两种表头下都成立。
    val focusAnchor = headerHeight + 2 * AlbumMetrics.TRACK_PITCH

    // 项起点（px）与项高都是固定值（动态表头 / 109 / 140 / 579 / 32），所以滚动量可由
    // firstVisibleItemIndex + firstVisibleItemScrollOffset 精确换算；不用 contentPadding 以免坐标含偏移。
    val infoTop = headerHeight + tracks.size * AlbumMetrics.TRACK_PITCH
    // 信息块底边（内容坐标）：两行灰字 80 + 60 留白 = 140；这 60 留白同时就是到「更多」标题顶的间距，
    // 所以「更多」标题顶 = infoBottom，infoBottom 贴到视口底边 = 标题顶刚到视口底边。
    // 短专辑：若信息块底边（infoTop + 140）还在封面下沿（80 + 735 = 815）之上，「更多」标题顶落在
    // 封面正下方、x=80 与封面重叠（标题完全被盖住、卡片上沿被切平）。有「更多」区块时补一段底部留白，
    // 把标题顶推到「封面底边 + MORE_MIN_TOP_GAP」；长专辑该差值为 0，行为不变。
    val infoBaseHeight = AlbumMetrics.INFO_HEIGHT
    val infoMinBottom = AlbumMetrics.COVER_Y + AlbumMetrics.COVER_SIZE + AlbumMetrics.MORE_MIN_TOP_GAP
    val infoExtraBottom = if (morePresent) {
        (infoMinBottom - (infoTop + infoBaseHeight)).coerceAtLeast(0)
    } else {
        0
    }
    val infoHeight = infoBaseHeight + infoExtraBottom
    val infoBottom = infoTop + infoHeight
    // 阶段③阈值 = 信息块底边 − 视口高（2026-12-20 [UI-6] 替代旧「区块项顶 − 888」触发线）：
    // 滚动到这里时信息块底边贴住屏幕底边（年份 / 歌曲数贴底），「更多」标题顶刚到视口底边；
    // 再往下封面偏移 = 滚动量 − 阈值，与列表逐像素同步上移。阈值由动态表头推出，
    // 简介到达时 scrollPx 与阈值同步 +109，封面位置不跳。
    val coverThreshold = (infoBottom - AlbumMetrics.VIEWPORT_HEIGHT).coerceAtLeast(0)
    // 曲目行单独滚动的上限（null = 不设上限，曲目照常按锚点定位）：
    // - 阈值 > 0 且有「更多」区块：上限 = 阈值 + 1px 探出。停在阈值时「更多」项顶正好在 y=1080，
    //   而 LazyColumn 只测量/放置顶部严格小于视口底边的项 —— 不探出的话最后一首时「更多」整项不在放置集合里，
    //   按 ↓ 焦点搜索（要求节点 isPlaced）找不到卡片。露 1px 行盒顶（31sp/46 行盒字形顶在 +8px 左右，看不见）
    //   即让整项被放置、卡片可聚焦；封面也只差 1px，视觉上仍钉在 y=80。
    // - 阈值 > 0 且没有「更多」区块：上限 = 阈值，封面始终钉住（没有阶段③可进入）。
    // - 阈值 = 0（短专辑：信息块底边已高于视口底边，「更多」标题在滚动 0 就可见）：不设上限。
    //   此时从第一像素起封面就与列表同步上移（「标题已冒头 → 封面跟着动」），曲目仍落锚点 750/641，
    //   不会因为上限 0 把最后几首卡在原地。
    val trackScrollCap: Int? = when {
        coverThreshold == 0 -> null
        morePresent -> coverThreshold + AlbumMetrics.MORE_TITLE_PEEK
        else -> coverThreshold
    }
    val scrollPx by remember(listState, tracks.size, morePresent, headerHeight, infoHeight) {
        derivedStateOf {
            albumItemStart(
                index = listState.firstVisibleItemIndex,
                trackCount = tracks.size,
                morePresent = morePresent,
                headerHeight = headerHeight,
                infoHeight = infoHeight,
            ) + listState.firstVisibleItemScrollOffset
        }
    }
    // spec 通过 lambda 读当前滚动量与曲目截止位置（bringIntoView 在布局阶段调用，读 derivedState 不触发整页重组）。
    val focusScrollSpec = remember(restoreInProgress, focusAnchor, trackScrollCap) {
        AlbumFocusScrollSpec(
            scrollEnabled = { !restoreInProgress.value },
            focusAnchor = focusAnchor,
            currentScroll = { scrollPx },
            maxTrackScroll = { trackScrollCap },
        )
    }

    // 点播前记返回落点：Lazy 的 firstVisibleItemIndex / firstVisibleItemScrollOffset + 所点 track guid；
    // 「播放」钮记 null（返回落回播放钮）。消费即清由下面的还原 effect 负责。
    val recordReturn: (String?) -> Unit = { focusKey ->
        vm.playerReturn = PlayerReturn(
            overlay = vm.overlay,
            index = listState.firstVisibleItemIndex,
            offset = listState.firstVisibleItemScrollOffset,
            focusKey = focusKey,
        )
    }

    // 从播放页返回：Lazy 初值已还原滚动位置，这里把焦点交回离开前点播的那一行（或「播放」钮）。
    // 以 tracks.size 为键：曲目还在加载（快照先到）时不要清快照，等曲目到位后重试一次。
    LaunchedEffect(returnSnap, tracks.size) {
        val snap = returnSnap ?: return@LaunchedEffect
        val rowIndex = snap.focusKey?.let { key -> tracks.indexOfFirst { it.guid == key } } ?: -1
        val target = when {
            snap.focusKey == null -> playFocus
            rowIndex >= 0 -> rowFocus.getOrNull(rowIndex)
            tracks.isEmpty() -> null // 曲目还没到，等 tracks 到位
            else -> playFocus // 点播的那首已不在列表：退回播放钮，避免快照一直卡着
        }
        if (target == null) return@LaunchedEffect
        // 消费即清：清掉 VM 里的快照后，即使焦点重试期间用户离开再重进，也不会被旧快照抢焦点。
        if (vm.playerReturn === snap) vm.playerReturn = null
        // 等首帧布局 / 滚动初值落位后再聚焦（与资料库详情返回同一节奏），避免被默认焦点还原抢走。
        repeat(6) { attempt ->
            delay(if (attempt == 0) 80 else 60)
            if (runCatching { target.requestFocus() }.getOrDefault(false)) {
                restoreInProgress.value = false
                return@LaunchedEffect
            }
        }
        // 聚焦失败也不能让整页一直处于「禁止锚点滚动」的状态。
        restoreInProgress.value = false
    }

    // 进入专辑页：焦点默认落在「播放」按钮上（不再自动落到某一首歌）。
    // 从播放页返回时由上面的快照还原接管，不能再把焦点抢回「播放」钮。
    LaunchedEffect(album?.guid) {
        if (returnSnap != null) return@LaunchedEffect
        repeat(6) { attempt ->
            delay(if (attempt == 0) 150 else 80)
            if (runCatching { playFocus.requestFocus() }.isSuccess) return@LaunchedEffect
        }
    }

    Box(Modifier.fillMaxSize()) {
        AlbumBackdrop(coverUrl)

        CompositionLocalProvider(LocalBringIntoViewSpec provides focusScrollSpec) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
            ) {
                // ① 右列表头（标题 / 歌手 / 信息 / 简介 / 按钮）：高度动态，有介绍 532 / 无介绍 423。
                item(key = "header") {
                    AlbumHeader(
                        album = album,
                        bio = bio,
                        playFocus = playFocus,
                        onPlay = {
                            recordReturn(null)
                            onPlay(0)
                        },
                        onShuffle = onShuffle,
                        onArtistClick = onArtistClick,
                        onMore = onMore,
                    )
                }
                // ② 曲目行：每首一个 109 高的 Lazy 项，行顶 = 动态首行顶 + i×109；聚焦锚点由动态首行顶推出。
                itemsIndexed(
                    items = tracks,
                    key = { _, track -> "track-${track.guid}" },
                ) { index, track ->
                    AlbumTrackRow(
                        track = track,
                        index = index,
                        isCurrent = track.guid == currentTrackGuid,
                        isPlaying = { vm.player.isPlaying },
                        focusRequester = rowFocus.getOrNull(index),
                        capsuleShadow = trackCapsuleShadow,
                        onClick = {
                            recordReturn(track.guid)
                            onPlay(index)
                        },
                    )
                }
                // ③ 曲目末尾信息：两行灰字 + 60px 留白 = 140（60 留白同时是到「更多」标题顶的间距）。
                item(key = "info") {
                    AlbumInfo(album = album, tracks = tracks, extraBottom = infoExtraBottom)
                }
                // ④ 「更多{歌手}的作品」：标题顶紧接信息块底边（60 留白在信息项内）；标题 46 + 间距 45 + 卡片 488 = 579。
                //    整行铺满；该歌手没有其他专辑时整段不渲染。
                if (morePresent) {
                    item(key = "more") {
                        // key(album?.guid)：换到另一张专辑时重置横向滚动位置与打乱顺序（Lazy 项 key 不变会保留 remember）。
                        key(album?.guid) {
                            MoreAlbumsSection(
                                artistName = album?.artistLine.orEmpty(),
                                moreAlbums = moreAlbums,
                                onOpenAlbum = onOpenAlbum,
                            )
                        }
                    }
                }
                // ⑤ 收尾留白：有底部区块时 32（第一张卡片聚焦时列表先到最大滚动 → 卡片顶停 560），否则 60。
                item(key = "bottom") {
                    Spacer(
                        Modifier.height(
                            (if (morePresent) AlbumMetrics.MORE_BOTTOM_SPACER else AlbumMetrics.BOTTOM_SPACER).dp,
                        ),
                    )
                }
            }
        }

        // 封面卡：叠在列表之上，不随列表滚动。
        // 阶段②（滚动量 ≤ 阈值）钉在 y≈80（曲目行最多滚到阈值 +1px 探出）；阶段③（焦点进入「更多作品」卡片，
        // 滚动量 > 阈值）随列表同速上移：偏移 = max(0, 滚动量 − 阈值)——「更多」标题顶刚到视口底边（滚动量 = 阈值）
        // 时封面开始动。在 layout 阶段读 scrollPx，滚动动画期间不触发重组。
        // 圆角 28（[AlbumMetrics.COVER_RADIUS]）：占位底板与封面共用这个 clip，两者圆角始终同步。
        // 2026-12-21 上午：封面阴影按用户提供的新 CSS 替换为 5 层风格（同曲目胶囊的方案 B 近似）：
        //   `0 14px 25px -13px /0.105, 0 4px 6px /0.053, 0 8px 12px /0.053, 0 16px 24px /0.053,
        //    0 32px 48px /0.053`；不再裁掉左侧投影（CSS 本身左右对称），阴影直接在封面 Box 后方绘制。
        Box(
            Modifier
                .offset {
                    val shift = (scrollPx - coverThreshold).coerceAtLeast(0)
                    IntOffset(AlbumMetrics.COVER_X, AlbumMetrics.COVER_Y - shift)
                }
                .size(AlbumMetrics.COVER_SIZE.dp)
                .coverCardShadow(coverShadow)
                .clip(RoundedCornerShape(AlbumMetrics.COVER_RADIUS.dp))
                .background(Color(0xFF2C2C2E)),
        ) {
            Cover(coverUrl, Modifier.fillMaxSize(), targetPx = AlbumMetrics.COVER_TARGET_PX)
        }
    }
}

// ── 版式常数（1920×1080、1dp = 1px；改布局时和注释 / docs 一起核对）─────────────────────────────
internal object AlbumMetrics {
    // 屏幕
    const val VIEWPORT_HEIGHT = 1080

    // 封面卡与背景
    const val COVER_X = 80
    const val COVER_Y = 80
    const val COVER_SIZE = 735
    // 封面卡圆角（2026-12-21 上午按用户叠图调大：参考角实测 R≈27–28，取 28；占位底板与封面共用同一 clip，圆角同步）
    const val COVER_RADIUS = 28
    const val COVER_TARGET_PX = 740 // 与 background 取色共用 CoverLoader 缓存键，避免重复下载

    // ---- 专辑详情大封面阴影（2026-12-21 上午用户指定，与曲目胶囊同路数）----
    /**
     * CSS（shadow.design）：
     *   0 14px 25px -28px rgb(0 0 0 / 0.105),
     *   0 4px 6px rgb(0 0 0 / 0.053),
     *   0 8px 12px rgb(0 0 0 / 0.053),
     *   0 16px 24px rgb(0 0 0 / 0.053),
     *   0 32px 48px rgb(0 0 0 / 0)（alpha 0，画了也透明，保留只为与 CSS 一一对应）
     * 与曲目胶囊相同的方案 B 近似：每层 [COVER_SHADOW_STEPS] 个同心圆角矩形从 blur 半径向 spread
     * 后的阴影基体递减叠加；1dp = 1px，px 直接按 dp 用。CSS 左右对称，因此左侧也画阴影。
     */
    const val COVER_SHADOW_STEPS = 8
    val COVER_SHADOW_CSS_LAYERS = listOf(
        CssShadowLayer(offsetY = 14f, blur = 25f, spread = -28f, alpha = 0.105f),
        CssShadowLayer(offsetY = 4f, blur = 6f, spread = 0f, alpha = 0.053f),
        CssShadowLayer(offsetY = 8f, blur = 12f, spread = 0f, alpha = 0.053f),
        CssShadowLayer(offsetY = 16f, blur = 24f, spread = 0f, alpha = 0.053f),
        CssShadowLayer(offsetY = 32f, blur = 48f, spread = 0f, alpha = 0f),
    )

    // 右列三条对齐线（2026-12-20 叠图修正）：聚焦胶囊左缘 862；播放按钮行左缘 897（与文字左缘 900 同一条线）；
    // 文字左缘 900（标题 / 歌手 / 流派·年份 / 简介）。曲目行内容另起一条线（序号槽 865..925、歌名 950）。
    const val ACTIONS_LEFT = 897 // 播放按钮行左缘（与标题文字左缘 900 同一条线，差 3px；旧 874）
    const val COL_LEFT = 900 // 右列文字左缘（标题 / 歌手 / 流派·年份 / 简介）
    const val COL_RIGHT = 1850
    const val COL_WIDTH = COL_RIGHT - COL_LEFT // 950

    // 表头纵向节奏（2026-12-20 叠图差值修正；PM 目标字形顶：标题 116 / 歌手 195 / 流派·年份 251 / 首行文字顶 573）：
    // 块顶 103 → 标题块 70 → 14 → 歌手块 57 → 0 → 流派·年份块 38 → 14 → 简介两行（33 / 行高 47.5，块高 95）
    // → 37 → 按钮行 70 → 34 → 曲目首行。
    // 歌手块 58→57、歌手→流派间距 10→0：按目标字形顶 195→251 反推块顶差须为 57（旧 186→253 为 68）。
    // 第一首文字顶 573 = 按钮行下沿 498 + 34（间距）+ 41（文字在 109 行内的纵向偏移）；按钮行下沿到文字顶 = 75。
    // 表头高度动态：无介绍 423（按钮行 319..389、首行顶 423、首行文字顶≈464）；
    // 有介绍 532（按钮行 428..498、首行顶 532、首行文字顶≈573）。见 [headerHeight]。
    const val HEADER_TOP = 103 // 标题块顶；标题字形顶 = 103 + 13（60sp / 行高 70 的字形偏移）= 116
    const val TITLE_FONT_SIZE = 60
    const val TITLE_LINE_HEIGHT = 70
    const val TITLE_BLOCK_HEIGHT = 70
    const val TITLE_ARTIST_GAP = 14 // 标题块底 173 → 歌手块顶 187（12→14：歌手字形顶 186 → 195）
    const val ARTIST_FONT_SIZE = 36
    const val ARTIST_BLOCK_HEIGHT = 57 // 187..244（58→57：与下面的 0 间距一起使流派块顶落在 244）
    const val ARTIST_META_GAP = 0 // 歌手块底 244 → 流派块顶 244（10→0；流派字形顶 = 244 + 7 = 251）
    const val META_FONT_SIZE = 30
    const val META_BLOCK_HEIGHT = 38
    const val META_BIO_GAP = 14
    const val BIO_FONT_SIZE = 33
    const val BIO_LINE_HEIGHT = 47.5f // 简介行高（用户标注 47.5；两行 = 95）
    const val BIO_HEIGHT = 95
    const val BIO_ACTIONS_GAP = 37 // 简介（或流派·年份）底 → 按钮行
    const val ACTIONS_HEIGHT = 70
    const val ACTIONS_TRACKS_GAP = 34 // 按钮行底 498 → 曲目首行 532（27→34：首行文字顶 568 → 573，下沿到文字顶 75）
    const val ACTIONS_BUTTON_GAP = 54 // 播放胶囊 → 随机 / 随机 → ✓（用户标注 36dp ≈ 54px）
    const val ACTIONS_CIRCLE_SIZE = 70 // 随机 / ✓ / … 圆钮直径 = 播放胶囊高度 70（用户要求三者等高，视觉才连贯）
    const val ACTIONS_CIRCLE_ICON = 34.5f // 圆钮内图标：2026-12-20 晚在 30 基础上放大 15%（30 × 1.15 = 34.5）

    // 歌单详情页（所有歌单）：与专辑页同一条右列对齐线，但没有歌手 / 简介，页头整体比专辑页无介绍态短 57px。
    // 标题 103..173 → 14 → 元信息 187..225 → 37 → 按钮行 262..332 → 34 → 首曲顶 366。
    const val PLAYLIST_HEADER_META_TOP = HEADER_TOP + TITLE_BLOCK_HEIGHT + TITLE_ARTIST_GAP
    const val PLAYLIST_HEADER_ACTIONS_TOP = PLAYLIST_HEADER_META_TOP + META_BLOCK_HEIGHT + BIO_ACTIONS_GAP
    const val PLAYLIST_HEADER_HEIGHT = PLAYLIST_HEADER_ACTIONS_TOP + ACTIONS_HEIGHT + ACTIONS_TRACKS_GAP

    // 曲目区
    const val TRACK_PITCH = 109
    const val TRACK_HEIGHT = 109
    /**
     * 「更多作品」卡片顶的聚焦锚点 390：卡片聚焦时整页滚动的目标位置（不参与曲目行的阈值截止）。
     * 新间距 + 底部留白 32 下列表先到最大滚动，卡片实际停在 [MORE_CARD_TARGET_TOP]（560）；
     * 锚点 390 只决定往最大滚动方向滚的意图与 180ms 动画（目标超过最大滚动量时由 LazyColumn 夹到最大滚动）。
     */
    const val CARD_FOCUS_ANCHOR = 390

    // 曲目行几何（x 坐标相对屏幕；胶囊 862..1872、高 92）
    const val TRACK_CAPSULE_X = 862 // 聚焦胶囊左缘（封面右缘 814 + 48；位置不变，与播放按钮行 897 是两条线）
    const val TRACK_CAPSULE_WIDTH = 1010
    const val TRACK_CAPSULE_HEIGHT = 92
    const val TRACK_CAPSULE_RADIUS = 16
    // 序号槽 865..925（2026-12-20 撤回上一轮的 +38 改回左移；右对齐，单数字字形左缘≈910）；歌名 950（925 + 25）
    const val TRACK_INDEX_LEFT = 865
    const val TRACK_INDEX_WIDTH = 60 // 右对齐到 x=925
    const val TRACK_TITLE_GAP = 25 // 925 → 950
    const val TRACK_ROW_END_PAD = 70 // 时长右缘 = 1920 − 70 = 1850
    const val TRACK_DURATION_GAP = 24
    /**
     * 聚焦胶囊阴影（2026-12-21 用户指定，替换原顶栏气泡风格；同日微调）：
     * 按 shadow.design 的 CSS box-shadow 近似：
     *   0 12px 16px -12px rgb(0 0 0 / 0.32),
     *   0 4px 6px rgb(0 0 0 / 0.053),
     *   0 8px 12px rgb(0 0 0 / 0.053),
     *   0 16px 24px rgb(0 0 0 / 0.053),
     *   0 0 9px -17px rgb(0 0 0 / 0.035)
     * 第 5 层负扩展 -17 后整块藏在胶囊不透明底下面，实际不可见，保留只为与 CSS 一一对应。
     * 项目 1dp = 1px，CSS 的 px 直接按 dp 用；胶囊圆角 16 与网页预览的 16 一致。
     * 方案 B（用户选择，优先电视性能）：不用真实模糊，每层用 [TRACK_SHADOW_STEPS] 个同心圆角矩形
     * 从 blur 半径向阴影基体递减叠加；单步 alpha = 1 − (1 − A)^(1/steps)，整层叠满后中心 alpha ≈ 该层 A，
     * 向外线性衰减到 blur 半径处归零。阴影基体 = 胶囊按 spread 收缩/扩张（负 spread 收缩、圆角同步
     * 收缩且不小于 0）后按 offsetY 下移；再向外扩 grow，两侧与圆角都有阴影。
     * 整层随 focusProgress 淡入淡出。
     */
    const val TRACK_SHADOW_STEPS = 8

    data class CssShadowLayer(
        val offsetY: Float,
        val blur: Float,
        val spread: Float,
        val alpha: Float,
    )

    val TRACK_SHADOW_CSS_LAYERS = listOf(
        CssShadowLayer(offsetY = 12f, blur = 16f, spread = -12f, alpha = 0.32f),
        CssShadowLayer(offsetY = 4f, blur = 6f, spread = 0f, alpha = 0.053f),
        CssShadowLayer(offsetY = 8f, blur = 12f, spread = 0f, alpha = 0.053f),
        CssShadowLayer(offsetY = 16f, blur = 24f, spread = 0f, alpha = 0.053f),
        CssShadowLayer(offsetY = 0f, blur = 9f, spread = -17f, alpha = 0.035f),
    )

    // 当前播放曲目序号位置的小波形：3 根竖条、更小，高度与 34sp 歌名字形高度一致（≈28）。
    // 2026-12-25 用户要求单条宽度 / 间隔与播放页一致：3→4 / 2→3（即 PlayerMetrics.TITLE_WAVE_BAR /
    // TITLE_WAVE_BAR_GAP）；3 根、高度范围、整体位置均不变。
    const val TRACK_WAVE_COUNT = 3
    const val TRACK_WAVE_BAR = 4
    const val TRACK_WAVE_GAP = 3
    // 2026-12-21 用户要求「小动态图标高度减少 30%」：4 → 2.8、28 → 19.6（宽度 / 条数 / 间隔不变）。
    const val TRACK_WAVE_MIN_HEIGHT = 2.8f
    const val TRACK_WAVE_MAX_HEIGHT = 19.6f

    // 曲目末尾信息：两行 30sp（行高 40，共 80）+ 60 留白 = 140。
    // 这 60 留白就是 Xbox 的「信息块底 → 更多标题顶 60」间距（「更多」标题顶 = 信息块底边 infoBottom）；
    // 阶段③阈值 = infoBottom − 1080，所以标题顶刚到视口底边时封面开始上移。两行字顶 = 信息块顶 / 信息块顶 + 40。
    const val INFO_HEIGHT = 140
    const val INFO_LINE_HEIGHT = 40

    // 底部「更多{歌手}的作品」（样式照搬重构前 HEAD：标题 31 Medium @ x=80；卡片 320 封面 + 名称 30 + 年份 28）
    const val MORE_TITLE_SIZE = 31
    const val MORE_TITLE_LINE_HEIGHT = 46
    const val MORE_TITLE_HEIGHT = 46 // 固定标题行盒高：区块总高可精确参与 albumItemStart 换算
    /** 标题底 → 卡片焦点节点顶 45（Xbox 间距；旧版「行上移 5」使标题底到封面顶 19，已废弃）。 */
    const val MORE_TITLE_CARD_GAP = 45
    const val MORE_CARD_SIZE = 320
    const val MORE_CARD_TARGET_PX = 480 // 320 封面 1.15× 聚焦时也够清晰（旧版取 480）
    const val MORE_CARD_GAP = 40
    const val MORE_CARD_TOP_PAD = 24 // 卡内上留白：容纳聚焦 1.15× 向上溢出的 24px
    const val MORE_CARD_BOTTOM_PAD = 48 // 下 24 给放大溢出 + 24 给聚焦时下移的文字
    const val MORE_CARD_COVER_RADIUS = 8
    const val MORE_CARD_LABEL_GAP = 5 // 封面 → 名称
    const val MORE_CARD_TITLE_SIZE = 30
    const val MORE_CARD_YEAR_GAP = 4 // 名称 → 年份
    const val MORE_CARD_YEAR_SIZE = 28
    // 名称 / 年份不设 lineHeight（沿用重构前的自然行高）；按 30sp≈45、28sp≈42 估算高度（与旧版实测高约 1.5 倍字号一致）。
    const val MORE_CARD_TITLE_BOX = 45
    const val MORE_CARD_YEAR_BOX = 42
    // 卡片（焦点节点）高 = 24 + 320 + 5 + 45 + 4 + 42 + 48 = 488；文字自然排布，底部 48 留白在文字更高时自动收窄。
    // 聚焦放大 / 文字下移都不改占位；固定高度让 bringIntoView 的 size 与 albumItemStart 可精确换算。
    const val MORE_CARD_HEIGHT =
        MORE_CARD_TOP_PAD + MORE_CARD_SIZE + MORE_CARD_LABEL_GAP + MORE_CARD_TITLE_BOX +
            MORE_CARD_YEAR_GAP + MORE_CARD_YEAR_BOX + MORE_CARD_BOTTOM_PAD
    /** 卡片焦点节点顶相对区块项顶（= 标题块顶）的偏移 = 标题高 46 + 间距 45 = 91。 */
    const val MORE_CARD_OFFSET_IN_SECTION = MORE_TITLE_HEIGHT + MORE_TITLE_CARD_GAP
    // 区块高 = 标题 46 + 间距 45 + 卡片 488 = 579。
    const val MORE_HEIGHT = MORE_CARD_OFFSET_IN_SECTION + MORE_CARD_HEIGHT

    /**
     * 曲目行截止位置仅在阈值之上再滚 1px：让「更多」项顶 = 1079 < 1080，被 LazyColumn 放置 → 卡片才能被 ↓ 聚焦。
     * 行盒顶部 1px 是字形的空白区（31sp/46 行盒字形顶约在 +8），视觉上看不见；封面只差 1px。
     * 仅用于阈值 > 0 且有「更多」区块的情况；阈值 0 的短专辑不设上限。
     */
    const val MORE_TITLE_PEEK = 1

    /**
     * 短专辑的「更多」标题顶至少低于封面下沿的间距：封面底边 y=815 + 45 = 860，
     * 避免固定封面盖住标题（以及卡片上沿 28px）。仅当信息块底边 < 860 时补底部留白。
     * 2026-12-21 用户看单曲专辑「半句再见」截图发现：标题完全被封面盖住、前两张卡上沿被切平。
     */
    const val MORE_MIN_TOP_GAP = 45

    /**
     * 阶段③终态：第一张「更多」卡片聚焦时列表先到最大滚动，卡片焦点节点顶停在 y=560。
     * 由底部留白 32 实现；卡片锚点 390 到不了（以卡片锚点为目标、由最大滚动夹住）。
     * 推算：标题块顶 560 − 91 = 469；信息块底 = 标题顶 469、可见文字底 409、信息块顶 329；
     * 封面底边 = 469 − 265 = 204（封面偏移 611）。目标 195 / 460–470 / 550–570 均落在 ±20 内。
     */
    const val MORE_CARD_TARGET_TOP = 560

    /** 无底部区块（该歌手没有其他专辑）时的收尾留白。 */
    const val BOTTOM_SPACER = 60
    /**
     * 有底部区块时的收尾留白 32：最大滚动时内容底 = 视口底 1080，卡片焦点节点底 = 1080 − 32 = 1048，
     * 卡片顶 = 1048 − 488 = 560（[MORE_CARD_TARGET_TOP]）。旧值 197 是按旧间距 / 旧卡片锚点 390 推的，
     * 新间距下会把卡片顶压到 592、封面多上移 60，已不适用。
     */
    const val MORE_BOTTOM_SPACER = VIEWPORT_HEIGHT - MORE_CARD_TARGET_TOP - MORE_CARD_HEIGHT // 32

    /**
     * 表头高度（动态）：固定部分 423 = 顶部 103 + 标题 70 + 14 + 歌手 57 + 0 + 流派 38 + 37 + 按钮 70 + 34；
     * 有介绍再加 14 + 95 = 109 → 532。首行顶 = 表头高：有介绍 532（首行文字顶≈573；按钮行下沿 498 → 间距 75）/
     * 无介绍 423（≈464；按钮行下沿 389 → 间距 75）。
     */
    fun headerHeight(hasBio: Boolean): Int =
        HEADER_TOP + TITLE_BLOCK_HEIGHT + TITLE_ARTIST_GAP + ARTIST_BLOCK_HEIGHT + ARTIST_META_GAP +
            META_BLOCK_HEIGHT + (if (hasBio) META_BIO_GAP + BIO_HEIGHT else 0) +
            BIO_ACTIONS_GAP + ACTIONS_HEIGHT + ACTIONS_TRACKS_GAP
}

/**
 * 专辑页的焦点滚动策略（垂直 LazyColumn 专用）：
 * - 曲目行（高 109）/ 顶部按钮（70）/ 歌手链接（≈57）→ 锚点 [focusAnchor]（= 动态首行顶 + 2×109：
 *   有介绍 750 / 无介绍 641）；焦点在曲目 1–3 时目标滚动量为负（第 3 首为 0）、被夹回 0，整页不动；
 *   从第 4 首起每 ↓ 一行滚 109。
 * - 曲目行的单独滚动在 [maxTrackScroll] 处截止（= 阶段③阈值 + 1px 探出；见 AlbumScreen 的 trackScrollCap）：
 *   目标滚动位置 = 当前滚动量 + desired；超过上限就夹到上限。倒数第二 / 最后一首停在这里
 *   （年份 / 歌曲数贴底、封面不动）；当前滚动量已在上限之上（阶段③按 ↑ 回曲目行）时同样先回到上限，
 *   否则第一下 ↑ 不滚、第二下 ↑ 会一次猛跳回锚点。上限为 null（短专辑阈值 0 / 无「更多」区块的短列表）时
 *   不夹，曲目照常落锚点。
 * - 「更多作品」卡片（聚焦节点高 488，>200）不受阈值截止：锚点 [AlbumMetrics.CARD_FOCUS_ANCHOR]（390），
 *   整页滚动（封面偏移 = 滚动量 − 阈值，与列表逐像素同速上移）。是否到 390 由底部留白决定：
 *   留白 32 时列表先到最大滚动，卡片停在 [AlbumMetrics.MORE_CARD_TARGET_TOP]（560）。
 * 水平卡片行有自己的一份 spec（见 [MoreRowBringIntoViewSpec]），不影响这里的垂直锚点。
 *
 * [scrollEnabled] 为 false 时返回 0：仅在「从播放页返回」的还原窗口使用
 * （见 AlbumScreen 里的 restoreInProgress），防止 LazyColumn 首次自动聚焦第一个可见项时把还原好的滚动位置拉走。
 * [currentScroll] / [maxTrackScroll] 用 lambda 读取：bringIntoView 发生在布局阶段，读 derivedState 不触发整页重组。
 */
private class AlbumFocusScrollSpec(
    private val scrollEnabled: () -> Boolean,
    private val focusAnchor: Int,
    private val currentScroll: () -> Int,
    private val maxTrackScroll: () -> Int?,
) : BringIntoViewSpec {
    // 2026-12-20 由 300ms 缩短到 180ms：一次 109px 位移的中间帧更少，减少电视上的滚动卡顿；仍是动画，不瞬时跳变。
    override val scrollAnimationSpec: AnimationSpec<Float> =
        tween(durationMillis = 180, easing = FastOutSlowInEasing)

    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
        if (!scrollEnabled()) return 0f
        // 卡片项（项高 488 ≥ 200）走卡片锚点、不做阈值截止：阶段③整页滚动（封面 + 列表一起上移）。
        if (size > 200f) return offset - AlbumMetrics.CARD_FOCUS_ANCHOR
        val desired = offset - focusAnchor
        val capValue = maxTrackScroll() ?: return desired
        // 曲目行（项高 < 200）单独滚动最多到 maxTrackScroll：目标位置 = 当前滚动量 + desired，超过就收到上限。
        // 当前已在阈值之上（从阶段③按 ↑ 回曲目行）时上限 − 当前为负，先把列表收回上限；
        // 若目标本身已在上限之内（如倒数第二首自然锚点 654 < 阈值），则原样返回 desired，不干扰向上回滚。
        val current = currentScroll().toFloat()
        val cap = capValue.toFloat()
        val target = current + desired
        return if (target > cap) cap - current else desired
    }
}

/**
 * 「更多作品」横向卡片行的 bring-into-view：只在聚焦卡超出左右 80px 安全边距时做最小滚动，
 * 5 张卡（80..1840）能完整放下时不动；第 6 张起才左移，← 回到第 1 张时再滚回 0。
 * 单独一份 spec 是为了不让垂直锚点（动态 750/641 / 390）作用到水平轴上。
 */
private object MoreRowBringIntoViewSpec : BringIntoViewSpec {
    // 与垂直列表同步缩短到 180ms（原 300ms）：横向换卡同样减少中间帧。
    override val scrollAnimationSpec: AnimationSpec<Float> =
        tween(durationMillis = 180, easing = FastOutSlowInEasing)

    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float = when {
        offset < AlbumMetrics.COVER_X -> offset - AlbumMetrics.COVER_X
        offset + size > containerSize - AlbumMetrics.COVER_X ->
            offset - (containerSize - AlbumMetrics.COVER_X - size)
        else -> 0f
    }
}

/**
 * 把 Lazy 的 (index, offset) 换算成整页滚动量（px）。
 * 所有项的起点由固定高度推出：header(动态 423/532) → 曲目×N(109) → info(140) → more(579，可选) → bottom(32/60)。
 * 与 [AlbumScreen] 的 items 顺序严格对应；firstVisibleItemScrollOffset 是首可见项已被滚过的距离。
 */
private fun albumItemStart(
    index: Int,
    trackCount: Int,
    morePresent: Boolean,
    headerHeight: Int,
    infoHeight: Int,
): Int {
    val infoStart = headerHeight + trackCount * AlbumMetrics.TRACK_PITCH
    val moreItemStart = infoStart + infoHeight
    val bottomStart = moreItemStart + if (morePresent) AlbumMetrics.MORE_HEIGHT else 0
    return when {
        index <= 0 -> 0
        index <= trackCount -> headerHeight + (index - 1) * AlbumMetrics.TRACK_PITCH
        index == trackCount + 1 -> infoStart
        index == trackCount + 2 -> if (morePresent) moreItemStart else bottomStart
        else -> bottomStart
    }
}

// ── 背景 ────────────────────────────────────────────────────────────────────────────────────

/**
 * 专辑页背景：由封面主色提取的**低饱和暖褐色**铺满整屏（复用 [ArtworkTone] 现有取色）。
 * 与旧版 BlurredBackdrop 的横向渐变 + 压黑不同：Xbox 参考是接近纯色的暖褐底，
 * 这里只保留一层不透明纵向渐变（顶部原色、底部暗约 10%），不产生半透明整屏叠层。
 */
@Composable
internal fun AlbumBackdrop(coverUrl: String?, localBitmap: Bitmap? = null) {
    val fallback = Color(0xFF574A3E) // 取色失败 / 封面未到时的暖褐兜底
    val extracted by produceState(initialValue = fallback, coverUrl, localBitmap) {
        // 与封面卡用同一个 (url, targetPx) 缓存键，避免为取色再下载 / 解码一张大图。
        // 本地资源（例如歌单页的星图封面）可以直接传位图进来，不需要伪造 URL。
        val bitmap = localBitmap ?: coverUrl?.takeIf { it.isNotBlank() }?.let { url ->
            CoverLoader.cached(url, AlbumMetrics.COVER_TARGET_PX)
                ?: runCatching { CoverLoader.load(url, AlbumMetrics.COVER_TARGET_PX) }.getOrNull()
        }
        if (bitmap == null) {
            value = fallback
            return@produceState
        }
        value = withContext(Dispatchers.Default) {
            runCatching {
                // 主色块优先（饱和 × 占比 × 明度）；取不到再退回亮部平均色，再不行用暖褐兜底。
                (ArtworkTone.themeColor(bitmap) ?: ArtworkTone.panelColor(bitmap))
                    ?.let(::albumBackdropColor)
                    ?: fallback
            }.getOrDefault(fallback)
        }
    }
    val bottom = remember(extracted) { lerp(extracted, Color.Black, 0.10f) }
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(0f to extracted, 1f to bottom)),
    )
}

/**
 * 把封面主色压成适合整页背景的暗暖褐：
 * - 向暖褐锚点 `#6B5646` 混 55%（保留封面色相倾向，同时保证整体是暖褐色）；
 * - 饱和度压到 0.16..0.30、明度压到 0.28..0.36（白字可读、不发亮）。
 */
private fun albumBackdropColor(source: Color): Color {
    val mixed = lerp(source, Color(0xFF6B5646), 0.55f)
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(mixed.toArgb(), hsv)
    hsv[1] = hsv[1].coerceIn(0.16f, 0.30f)
    hsv[2] = hsv[2].coerceIn(0.28f, 0.36f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

// ── 右列表头 ────────────────────────────────────────────────────────────────────────────────

/**
 * 表头：用固定高度的块 + Spacer 按 2026-12-20 叠图修正后的节奏纵向排布（标题 70 → 14 → 歌手 57 → 0 →
 * 流派 38 → 14 → 简介 95 → 37 → 按钮行 70 → 34；按钮行下沿到首行文字顶 75）。简介只在有数据时占位（高度 0 / 95 由
 * [bio] 是否为 null 决定），外层 Box 高度 = [AlbumMetrics.headerHeight]，与 albumItemStart 用同一份计算。
 */
@Composable
private fun AlbumHeader(
    album: Album?,
    bio: AnnotatedString?,
    playFocus: FocusRequester,
    onPlay: () -> Unit,
    onShuffle: () -> Unit,
    onArtistClick: (String) -> Unit,
    onMore: () -> Unit,
) {
    val headerHeight = AlbumMetrics.headerHeight(hasBio = bio != null)
    Box(
        Modifier
            .fillMaxWidth()
            .height(headerHeight.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(top = AlbumMetrics.HEADER_TOP.dp),
        ) {
            // 标题块 70：60 Bold 白，单行（右列 950 宽；超长截断，避免压到歌手行）。
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(AlbumMetrics.TITLE_BLOCK_HEIGHT.dp),
            ) {
                StretchedText(
                    album?.name.orEmpty(),
                    modifier = Modifier
                        .offset(x = AlbumMetrics.COL_LEFT.dp)
                        .width(AlbumMetrics.COL_WIDTH.dp),
                    style = TextStyle(
                        fontFamily = SfProFontFamily,
                        fontSize = AlbumMetrics.TITLE_FONT_SIZE.sp,
                        lineHeight = AlbumMetrics.TITLE_LINE_HEIGHT.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(AlbumMetrics.TITLE_ARTIST_GAP.dp))

            // 歌手块 57：36 浅色；有艺人 guid 时保持可聚焦（TextLink 自带左右 6 / 上下 2 内边距，
            // 所以行起点左移 6px，字形仍从 x=900 起）。
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(AlbumMetrics.ARTIST_BLOCK_HEIGHT.dp),
            ) {
                val artists = album?.artists.orEmpty()
                if (artists.isEmpty()) {
                    StretchedText(
                        album?.artistLine.orEmpty(),
                        // 无艺人 guid 的纯文本兜底：36sp/行高 44 的字形偏移比 TextLink 小约 6px，补平到同一字形顶。
                        modifier = Modifier
                            .offset(x = AlbumMetrics.COL_LEFT.dp, y = 6.dp)
                            .width(AlbumMetrics.COL_WIDTH.dp),
                        style = TextStyle(
                            fontFamily = SfProFontFamily,
                            fontSize = AlbumMetrics.ARTIST_FONT_SIZE.sp,
                            lineHeight = 44.sp,
                            color = Color(0xFFC9C9CB),
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .offset(x = (AlbumMetrics.COL_LEFT - 6).dp)
                            .width((AlbumMetrics.COL_WIDTH + 12).dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        artists.forEach { artist ->
                            TextLink(
                                text = artist.name,
                                onClick = { onArtistClick(artist.guid) },
                                fontSize = AlbumMetrics.ARTIST_FONT_SIZE,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(AlbumMetrics.ARTIST_META_GAP.dp))

            // 「流派 · 年份」块 38：数据层（Album / FnApi.parseAlbum）没有流派字段，不新增数据改动；
            // 用「专辑 · 年份」占位，保持两段式文案与 30 灰的视觉节奏。
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(AlbumMetrics.META_BLOCK_HEIGHT.dp),
            ) {
                StretchedText(
                    buildString {
                        append("专辑")
                        album?.year?.let {
                            append(" · ")
                            append(it)
                        }
                    },
                    modifier = Modifier.offset(x = AlbumMetrics.COL_LEFT.dp),
                    style = TextStyle(
                        fontFamily = SfProFontFamily,
                        fontSize = AlbumMetrics.META_FONT_SIZE.sp,
                        lineHeight = AlbumMetrics.META_BLOCK_HEIGHT.sp,
                        color = Color(0xFFA6A6A8),
                    ),
                    maxLines = 1,
                )
            }

            // 简介块：仅在有介绍时占位（2 行 × 行高 47.5 = 95）；没有介绍时整块（含上方 14 间距）为 0，
            // 按钮行与曲目列表整体上移。末尾「更多」由 buildBioPreview 追加（同字号、略亮）。
            if (bio != null) {
                Spacer(Modifier.height(AlbumMetrics.META_BIO_GAP.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(AlbumMetrics.BIO_HEIGHT.dp),
                ) {
                    Text(
                        bio,
                        modifier = Modifier
                            .offset(x = AlbumMetrics.COL_LEFT.dp)
                            .width(AlbumMetrics.COL_WIDTH.dp),
                        style = TextStyle(
                            // 纯英文简介用 SF Pro（本页默认 500）；含中文的简介仍用苹方。
                            fontFamily = SfProFontFamily,
                            fontWeight = if (isPureLatin(bio.text)) LocalLatinFontWeight.current else null,
                            fontSize = AlbumMetrics.BIO_FONT_SIZE.sp,
                            lineHeight = AlbumMetrics.BIO_LINE_HEIGHT.sp,
                            color = Color(0xFFC4C4C6),
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(AlbumMetrics.BIO_ACTIONS_GAP.dp))

            // 按钮行 70：从 x=897 起（与文字左缘 900 同一条线，差 3px；与聚焦胶囊 862 是两条线）。
            // 播放胶囊 210×70 + 随机 / ✓ 两枚 Ø70 圆钮（间距 54），「…」Ø70 圆钮右对齐到 1850。
            Row(
                modifier = Modifier
                    .offset(x = AlbumMetrics.ACTIONS_LEFT.dp)
                    .width((AlbumMetrics.COL_RIGHT - AlbumMetrics.ACTIONS_LEFT).dp)
                    .height(AlbumMetrics.ACTIONS_HEIGHT.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AlbumPlayButton(onClick = onPlay, focusRequester = playFocus)
                Spacer(Modifier.width(AlbumMetrics.ACTIONS_BUTTON_GAP.dp))
                AlbumCircleButton(onClick = onShuffle) { color ->
                    AlbumVectorIcon(AlbumGlyph.Shuffle, AlbumMetrics.ACTIONS_CIRCLE_ICON.dp, color)
                }
                Spacer(Modifier.width(AlbumMetrics.ACTIONS_BUTTON_GAP.dp))
                AlbumCircleButton(onClick = {}) { color ->
                    AlbumVectorIcon(AlbumGlyph.Check, AlbumMetrics.ACTIONS_CIRCLE_ICON.dp, color)
                }
                Spacer(Modifier.weight(1f))
                AlbumCircleButton(onClick = onMore) { color ->
                    AlbumVectorIcon(AlbumGlyph.More, AlbumMetrics.ACTIONS_CIRCLE_ICON.dp, color)
                }
            }
            Spacer(Modifier.height(AlbumMetrics.ACTIONS_TRACKS_GAP.dp))
        }
    }
}

/**
 * 播放胶囊 210×70：半透明白底 + 白字 30（Xbox 参考未聚焦态）；聚焦时提高白底不透明度并轻微放大，
 * 仍保持白字（与「白胶囊黑字」的曲目焦点行区分开）。
 */
@Composable
internal fun AlbumPlayButton(
    onClick: () -> Unit,
    focusRequester: FocusRequester,
    onFocused: () -> Unit = {},
) {
    val interaction = remember { MutableInteractionSource() }
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "albumPlayScale",
    )
    val background by animateColorAsState(
        targetValue = if (focused) Color.White.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.20f),
        animationSpec = tween(durationMillis = 120),
        label = "albumPlayBg",
    )
    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(210.dp, 70.dp)
            .clip(RoundedCornerShape(35.dp))
            .background(background)
            .focusRequester(focusRequester)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 2026-12-24：改为 Canvas 矢量（形状按 `am素材/图标素材/播放按钮.png` 352×352 源画布拟合，
        // 首帧即按 26dp 栅格化）；父层 1.04× 聚焦缩放由 GPU 重新栅格化，不再对 352px 位图做 13.5× 运行时缩放。
        AlbumVectorIcon(AlbumGlyph.Play, 26.dp, Color.White)
        Spacer(Modifier.width(12.dp))
        StretchedText(
            "播放",
            style = TextStyle(fontFamily = SfProFontFamily, fontSize = 30.sp, color = Color.White, fontWeight = FontWeight.Medium),
        )
    }
}

// ── 专辑页矢量图标（2026-12-24：由 res 位图改为 Canvas 矢量重绘） ─────────────────────────────
//
// 形状来源：`am素材/图标素材/{播放按钮,对号图标,省略号图标,随机播放图标}.png`（均为 352×352 源画布）。
// 下面所有几何都直接以 352 源画布坐标量取（轮廓/圆角/线宽由源 alpha 拟合，见
// `_work/icon-optimization/album/album_icon_preview.py` 与 `metrics.json`），绘制时按 Canvas 实际边长
// / 352 缩放：播放胶囊 26dp、曲目行 24dp（一图两尺寸）、圆钮 34.5dp 共用同一套路径，父层
// 1.04× / 1.06× 聚焦缩放由 GPU 按最终像素重新栅格化，不再有 352px 位图运行时缩放。

/** 专辑页 4 枚矢量图标。 */
private enum class AlbumGlyph { Play, Check, More, Shuffle }

/** 源素材统一画布边长（`am素材/图标素材/` 四张源图均为 352×352）。 */
private const val ALBUM_VECTOR_CANVAS = 352f

/** 播放三角（源可见范围 x 38..351 / y 0..352）：尖角顶点（左上 / 右尖 / 左下）+ 圆角半径。 */
private val ALBUM_PLAY_VERTICES = listOf(Offset(38f, -21f), Offset(374.5f, 175.9f), Offset(38f, 372.8f))
private val ALBUM_PLAY_RADII = listOf(28.4f, 23.6f, 28.4f)

/** 对号：两段 45° 折线 + 圆头/圆角描边（源可见 bbox 约 (44,73)-(308,264)）。 */
private val ALBUM_CHECK_POINTS = listOf(Offset(58.6f, 176.5f), Offset(132f, 249.55f), Offset(292.9f, 88.25f))
private const val ALBUM_CHECK_STROKE = 29.04f

/** 省略号：三圆，r=35.07，圆心 y=175.42，x=35.06 / 172.75 / 310.00（首圆左缘贴源画布 x=0）。 */
private val ALBUM_MORE_CENTERS = listOf(Offset(35.06f, 175.42f), Offset(172.75f, 175.42f), Offset(310f, 175.42f))
private const val ALBUM_MORE_RADIUS = 35.07f

/** 随机播放：两条 S 形曲线（圆头描边 w=24.64）+ 两枚圆角三角箭头（源可见 bbox 约 (0,39)-(347,313)）。 */
private const val ALBUM_SHUFFLE_TOP_Y = 98f
private const val ALBUM_SHUFFLE_BOTTOM_Y = 253.5f
private const val ALBUM_SHUFFLE_CAP_X = 12.5f
private const val ALBUM_SHUFFLE_END_X = 268.25f
private const val ALBUM_SHUFFLE_CURVE_X0 = 58f
private const val ALBUM_SHUFFLE_CURVE_X1 = 227f
private const val ALBUM_SHUFFLE_CURVE_D = 43f
private const val ALBUM_SHUFFLE_STROKE = 24.64f
private const val ALBUM_SHUFFLE_ARROW_BASE_X = 268.25f
private const val ALBUM_SHUFFLE_ARROW_TOP_Y = 28.25f
private const val ALBUM_SHUFFLE_ARROW_BOTTOM_Y = 165.05f
private const val ALBUM_SHUFFLE_ARROW_TIP_X = 351.3f
private const val ALBUM_SHUFFLE_ARROW_TIP_Y = 97.05f
private const val ALBUM_SHUFFLE_ARROW_SHIFT_Y = 158.75f
private val ALBUM_SHUFFLE_ARROW_RADII = listOf(10.2f, 9.2f, 10.2f)

/**
 * 专辑页矢量图标：`size` 为逻辑尺寸（density=1 下 1dp=1px；34.5dp 由 Compose `roundToPx()` 取整为 35px，
 * 与旧 35×35 位图占地一致），`tint` 沿用原 `ColorFilter.tint` 的颜色来源（白 / 黑焦点态、曲目行 indexColor）。
 */
@Composable
private fun AlbumVectorIcon(icon: AlbumGlyph, size: Dp, tint: Color) {
    val mainPath = remember(icon) {
        when (icon) {
            AlbumGlyph.Play -> roundedPolygonPath(ALBUM_PLAY_VERTICES, ALBUM_PLAY_RADII)
            AlbumGlyph.Check -> albumCheckPath()
            AlbumGlyph.More -> Path()
            AlbumGlyph.Shuffle -> albumShuffleCurvePath()
        }
    }
    val arrowHeads = remember(icon) {
        if (icon == AlbumGlyph.Shuffle) albumShuffleArrowHeadPaths() else emptyList()
    }
    ComposeCanvas(modifier = Modifier.size(size)) {
        val u = this.size.minDimension / ALBUM_VECTOR_CANVAS
        withTransform({ scale(u, u, Offset.Zero) }) {
            when (icon) {
                AlbumGlyph.Play -> drawPath(path = mainPath, color = tint)
                AlbumGlyph.Check -> drawPath(
                    path = mainPath,
                    color = tint,
                    style = Stroke(width = ALBUM_CHECK_STROKE, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
                AlbumGlyph.More -> ALBUM_MORE_CENTERS.forEach { center ->
                    drawCircle(color = tint, radius = ALBUM_MORE_RADIUS, center = center)
                }
                AlbumGlyph.Shuffle -> {
                    // 先描曲线（右端圆头落在箭头底边内、被完全盖住），再填箭头
                    drawPath(
                        path = mainPath,
                        color = tint,
                        style = Stroke(width = ALBUM_SHUFFLE_STROKE, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                    arrowHeads.forEach { drawPath(it, tint) }
                }
            }
        }
    }
}

/** 对号折线（描边由调用方给圆头/圆角）。 */
private fun albumCheckPath(): Path = Path().apply {
    moveTo(ALBUM_CHECK_POINTS[0].x, ALBUM_CHECK_POINTS[0].y)
    lineTo(ALBUM_CHECK_POINTS[1].x, ALBUM_CHECK_POINTS[1].y)
    lineTo(ALBUM_CHECK_POINTS[2].x, ALBUM_CHECK_POINTS[2].y)
}

/**
 * 随机播放两条 S 形曲线：A（左上→右下）与 B（左下→右上，上下镜像）。
 * 两端圆头由 [StrokeCap.Round] 给出；右端圆头伸进箭头底边内，被后绘的箭头覆盖。
 */
private fun albumShuffleCurvePath(): Path = Path().apply {
    moveTo(ALBUM_SHUFFLE_CAP_X, ALBUM_SHUFFLE_TOP_Y)
    lineTo(ALBUM_SHUFFLE_CURVE_X0, ALBUM_SHUFFLE_TOP_Y)
    cubicTo(
        ALBUM_SHUFFLE_CURVE_X0 + ALBUM_SHUFFLE_CURVE_D, ALBUM_SHUFFLE_TOP_Y,
        ALBUM_SHUFFLE_CURVE_X1 - ALBUM_SHUFFLE_CURVE_D, ALBUM_SHUFFLE_BOTTOM_Y,
        ALBUM_SHUFFLE_CURVE_X1, ALBUM_SHUFFLE_BOTTOM_Y,
    )
    lineTo(ALBUM_SHUFFLE_END_X, ALBUM_SHUFFLE_BOTTOM_Y)
    moveTo(ALBUM_SHUFFLE_CAP_X, ALBUM_SHUFFLE_BOTTOM_Y)
    lineTo(ALBUM_SHUFFLE_CURVE_X0, ALBUM_SHUFFLE_BOTTOM_Y)
    cubicTo(
        ALBUM_SHUFFLE_CURVE_X0 + ALBUM_SHUFFLE_CURVE_D, ALBUM_SHUFFLE_BOTTOM_Y,
        ALBUM_SHUFFLE_CURVE_X1 - ALBUM_SHUFFLE_CURVE_D, ALBUM_SHUFFLE_TOP_Y,
        ALBUM_SHUFFLE_CURVE_X1, ALBUM_SHUFFLE_TOP_Y,
    )
    lineTo(ALBUM_SHUFFLE_END_X, ALBUM_SHUFFLE_TOP_Y)
}

/** 随机播放两枚箭头（上 / 下，下箭头为上箭头整体下移 158.75）。 */
private fun albumShuffleArrowHeadPaths(): List<Path> =
    listOf(0f, ALBUM_SHUFFLE_ARROW_SHIFT_Y).map { dy ->
        roundedPolygonPath(
            vertices = listOf(
                Offset(ALBUM_SHUFFLE_ARROW_BASE_X, ALBUM_SHUFFLE_ARROW_TOP_Y + dy),
                Offset(ALBUM_SHUFFLE_ARROW_TIP_X, ALBUM_SHUFFLE_ARROW_TIP_Y + dy),
                Offset(ALBUM_SHUFFLE_ARROW_BASE_X, ALBUM_SHUFFLE_ARROW_BOTTOM_Y + dy),
            ),
            radii = ALBUM_SHUFFLE_ARROW_RADII,
        )
    }

/**
 * 圆角凸多边形（顶点按顺时针给出）：每个角按内角 θ 沿两边收切线 t = r / tan(θ/2)，
 * 再用扫角 Δ = π − θ 的三次贝塞尔近似圆弧，控制柄 h = (4/3)·tan(Δ/4)·r（Δ≤120° 时矢高误差 < 0.05 源 px）。
 * 播放三角与随机箭头共用；圆弧切点/控制点与 `album_icon_preview.py` 的 Python 预览完全一致。
 */
private fun roundedPolygonPath(vertices: List<Offset>, radii: List<Float>): Path {
    val n = vertices.size
    val starts = ArrayList<Offset>(n)
    val ends = ArrayList<Offset>(n)
    val inDirs = ArrayList<Offset>(n)
    val outDirs = ArrayList<Offset>(n)
    val handles = FloatArray(n)
    for (i in 0 until n) {
        val prev = vertices[(i + n - 1) % n]
        val cur = vertices[i]
        val next = vertices[(i + 1) % n]
        val inLen = hypot(cur.x - prev.x, cur.y - prev.y)
        val outLen = hypot(next.x - cur.x, next.y - cur.y)
        val inDir = Offset((cur.x - prev.x) / inLen, (cur.y - prev.y) / inLen)
        val outDir = Offset((next.x - cur.x) / outLen, (next.y - cur.y) / outLen)
        val theta = acos((-(inDir.x * outDir.x + inDir.y * outDir.y)).coerceIn(-1f, 1f))
        val r = radii[i]
        val t = r / tan(theta / 2f)
        starts += Offset(cur.x - inDir.x * t, cur.y - inDir.y * t)
        ends += Offset(cur.x + outDir.x * t, cur.y + outDir.y * t)
        inDirs += inDir
        outDirs += outDir
        handles[i] = (4f / 3f) * tan((PI.toFloat() - theta) / 4f) * r
    }
    val path = Path()
    path.moveTo(starts[0].x, starts[0].y)
    for (i in 0 until n) {
        val h = handles[i]
        val c1 = Offset(starts[i].x + inDirs[i].x * h, starts[i].y + inDirs[i].y * h)
        val c2 = Offset(ends[i].x - outDirs[i].x * h, ends[i].y - outDirs[i].y * h)
        path.cubicTo(c1.x, c1.y, c2.x, c2.y, ends[i].x, ends[i].y)
        val nextStart = starts[(i + 1) % n]
        path.lineTo(nextStart.x, nextStart.y)
    }
    path.close()
    return path
}

/** Ø70 圆钮（与播放胶囊等高）：常态半透明白底 + 白图标；聚焦变实白底 + 黑图标（与项目其它白胶囊焦点态一致）。 */
@Composable
internal fun AlbumCircleButton(
    onClick: () -> Unit,
    onFocused: () -> Unit = {},
    content: @Composable (Color) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "albumCircleScale",
    )
    val background by animateColorAsState(
        targetValue = if (focused) Color(0xFFF2F2F2) else Color.White.copy(alpha = 0.18f),
        animationSpec = tween(durationMillis = 120),
        label = "albumCircleBg",
    )
    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(AlbumMetrics.ACTIONS_CIRCLE_SIZE.dp)
            .clip(CircleShape)
            .background(background)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) onFocused()
            }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        content(if (focused) Color(0xFF161616) else Color.White)
    }
}

/** 播放列表页头用的「…」按钮：与专辑页同一套 Ø70 圆钮与矢量图标。 */
@Composable
internal fun AlbumMoreButton(
    onClick: () -> Unit,
    onFocused: () -> Unit = {},
) {
    AlbumCircleButton(onClick = onClick, onFocused = onFocused) { color ->
        AlbumVectorIcon(AlbumGlyph.More, AlbumMetrics.ACTIONS_CIRCLE_ICON.dp, color)
    }
}

// ── 曲目行 ──────────────────────────────────────────────────────────────────────────────────

/**
 * 专辑 / 歌单详情共用的曲目行（2026-12-25 起歌单详情也走这条行；普通自建歌单另带可聚焦「移除」）。
 *
 * - 行高 109；白胶囊 862..1872、高 92、圆角 16（用户明确：焦点行保持白胶囊黑字；▶ 替换序号不变）。
 * - 序号 30 灰、槽 x=865..925 右对齐；歌名 34 x=950；时长 30 灰、右对齐 1850。
 * - 聚焦时胶囊下方 42px 柔和阴影（向下偏移的模糊投影：底边下 3px 处最暗 0.40、42px 处归零；左右各内收 4，
 *   两端 10px 水平淡出；单层 drawBehind 垂直渐变 + 两端小段，不用 blur / elevation）。
 * - 焦点态用 focusProgress 把胶囊透明度与文字颜色一起过渡（120ms）：避免黑字先于白底出现的一帧不可读。
 * - 整行铺满焦点节点（1920×109）：焦点搜索 ↑ 从首行会落到居中的「播放」钮，↓ 从「…」也能进曲目；
 *   同时 bringIntoView 拿到的尺寸固定 109，轨道锚点（动态 750/641）只依赖行顶。
 */
@Composable
internal fun AlbumTrackRow(
    track: Track,
    index: Int,
    isCurrent: Boolean,
    isPlaying: () -> Boolean,
    focusRequester: FocusRequester?,
    capsuleShadow: CssShadowImage,
    onClick: () -> Unit,
    /** 行获得焦点时回调（播放列表用它切换左侧大封面）；默认不做事。 */
    onFocused: () -> Unit = {},
    /** 普通自建歌单的行内「移除」；为空则（如专辑页 / 收藏歌单）不显示移除。 */
    onRemove: (() -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(false) }
    var removeFocused by remember { mutableStateOf(false) }
    val rowRequester = focusRequester ?: remember { FocusRequester() }
    val removeRequester = remember { FocusRequester() }
    val removeVisible = (focused || removeFocused) && onRemove != null
    val focusProgress by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(durationMillis = 120),
        label = "albumTrackFocus",
    )
    val titleColor = lerp(Color(0xFFEDEDED), Color(0xFF161616), focusProgress)
    val indexColor = lerp(Color(0xFF8E8E90), Color(0xFF161616), focusProgress)
    val durationColor = lerp(Color(0xFF8E8E90), Color(0xFF5B5B5B), focusProgress)
    Box(
        Modifier
            .fillMaxWidth()
            .height(AlbumMetrics.TRACK_HEIGHT.dp),
    ) {
        // 白胶囊：x=862、宽 1010、高 92（行高 109 上下各留 8.5）；未聚焦 alpha=0。
        // 聚焦胶囊阴影（2026-12-21 用户指定）：按 5 层 CSS box-shadow 近似（见 AlbumMetrics.TRACK_SHADOW_CSS_LAYERS；
        // 方案 B 同心圆角矩形叠层，不用真实模糊）。逐层按 Y 偏移 + blur 半径向外扩张，左右 / 上下 / 圆角
        // 一起外扩，整层随 focusProgress 淡入淡出。
        val capsuleShape = RoundedCornerShape(AlbumMetrics.TRACK_CAPSULE_RADIUS.dp)
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = AlbumMetrics.TRACK_CAPSULE_X.dp)
            .size(AlbumMetrics.TRACK_CAPSULE_WIDTH.dp, AlbumMetrics.TRACK_CAPSULE_HEIGHT.dp)
            .graphicsLayer { alpha = focusProgress }
                .drawBehind {
                    if (focusProgress > 0f) {
                        drawImage(
                            image = capsuleShadow.image,
                            topLeft = Offset(
                                capsuleShadow.offsetX.toFloat(),
                                capsuleShadow.offsetY.toFloat(),
                            ),
                        )
                    }
                }
                .clip(capsuleShape)
                .background(Color(0xFFE0E0E0)),
        )
        // 焦点 / 点击层放在文字层下面：「移除」按钮在行聚焦后才出现，它需要在最上层才能被
        // 指针或遥控器触发；普通区域没有其他 pointer input，点击会落到这一层。
        Box(
            Modifier
                .matchParentSize()
                .focusRequester(rowRequester)
                .focusProperties {
                    if (onRemove != null) right = removeRequester
                }
                .onFocusChanged {
                    focused = it.isFocused
                    if (it.isFocused) onFocused()
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                ),
        )
        // 内容行：与胶囊同高、垂直居中；x=865 起（序号槽 60 右对齐到 925）→ 间隔 25 → 歌名 950。
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth()
                .height(AlbumMetrics.TRACK_CAPSULE_HEIGHT.dp)
                .padding(start = AlbumMetrics.TRACK_INDEX_LEFT.dp, end = AlbumMetrics.TRACK_ROW_END_PAD.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.width(AlbumMetrics.TRACK_INDEX_WIDTH.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                when {
                    // 规则不变：聚焦 → ▶ 替换序号；未聚焦的当前曲目 → 小圆点 + 跳动条；其余 → 序号。
                    // 2026-12-21：聚焦行「▶ 替换序号」改用 `播放按钮.png` 素材（与播放胶囊同一形状）；同日用户要求
                    // 「尺寸小 20%」：30dp → 24dp。2026-12-24：与播放胶囊共用 Canvas 矢量（按 24dp 栅格化），tint 当前文字色。
                    focused -> AlbumVectorIcon(AlbumGlyph.Play, 24.dp, indexColor)
                    isCurrent -> {
                        // 2026-12-20 深夜：当前播放曲目的小图标改为播放页同款动态波形（3 根竖条、更小；
                        // 2026-12-21 高度减少 30%：上限 19.6；播放时随机伸缩、暂停停在 3 个小方块）。
                        // 2026-12-25：单条宽度 / 间隔与播放页统一为 4 / 3，高度/位置不变。
                        PlayingWaveform(
                            playing = isPlaying(),
                            color = Color(0xFF9A9A9C),
                            barCount = AlbumMetrics.TRACK_WAVE_COUNT,
                            barWidth = AlbumMetrics.TRACK_WAVE_BAR.dp,
                            barGap = AlbumMetrics.TRACK_WAVE_GAP.dp,
                            minHeight = AlbumMetrics.TRACK_WAVE_MIN_HEIGHT.dp,
                            maxHeight = AlbumMetrics.TRACK_WAVE_MAX_HEIGHT.dp,
                        )
                    }
                    else -> StretchedText(
                        (index + 1).toString(),
                        style = TextStyle(
                            fontSize = 30.sp,
                            color = indexColor,
                            fontFamily = PlayerFontFamily,
                        ),
                    )
                }
            }
            Spacer(Modifier.width(AlbumMetrics.TRACK_TITLE_GAP.dp))
            StretchedText(
                track.title,
                style = TextStyle(
                    fontSize = 34.sp,
                    lineHeight = 40.sp,
                    color = titleColor,
                    fontFamily = PlayerFontFamily,
                    fontWeight = if (focused) FontWeight.Medium else FontWeight.Normal,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (removeVisible) {
                Spacer(Modifier.width(AlbumMetrics.TRACK_DURATION_GAP.dp))
                StretchedText(
                    "移除",
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (removeFocused) Color(0xFFEDEDED) else Color.Transparent)
                        .focusRequester(removeRequester)
                        .focusProperties { left = rowRequester }
                        .onFocusChanged { removeFocused = it.isFocused }
                        .clickable { onRemove() }
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    style = TextStyle(
                        fontFamily = SfProFontFamily,
                        fontSize = 24.sp,
                        color = if (removeFocused) Color(0xFF161616) else Color(0xFFFF8A80),
                    ),
                )
            } else if (track.durationMs > 0) {
                Spacer(Modifier.width(AlbumMetrics.TRACK_DURATION_GAP.dp))
                StretchedText(
                    track.durationText,
                    style = TextStyle(
                        fontSize = 30.sp,
                        color = durationColor,
                        fontFamily = PlayerFontFamily,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

// ── 曲目末尾信息 ────────────────────────────────────────────────────────────────────────────

/**
 * 曲目末尾两行灰字（30，行高 40）：发行日期 / N 首歌曲，M 分钟，x=900；之后留 60px（含在 140 高内）。
 * 这 60px 同时是「信息块底 → 更多标题顶」的间距（「更多」标题顶 = 本项底边）；旧版第三行版权文案已去掉。
 * [extraBottom] 为短专辑的额外底部留白（让「更多」标题从固定封面下方开始），0 表示不延长。
 */
@Composable
private fun AlbumInfo(album: Album?, tracks: List<Track>, extraBottom: Int = 0) {
    val dateText = album?.releaseDate?.takeIf { it.isNotBlank() && it != "null" }
    val totalMs = tracks.sumOf { it.durationMs }
    Box(
        Modifier
            .fillMaxWidth()
            .height((AlbumMetrics.INFO_HEIGHT + extraBottom).dp),
    ) {
        Column(
            Modifier
                .offset(x = AlbumMetrics.COL_LEFT.dp)
                .width(AlbumMetrics.COL_WIDTH.dp),
        ) {
            if (dateText != null) {
                StretchedText(
                    formatReleaseDate(dateText),
                    style = TextStyle(
                        fontFamily = SfProFontFamily,
                        fontSize = 30.sp,
                        lineHeight = AlbumMetrics.INFO_LINE_HEIGHT.sp,
                        color = Color(0xFFA6A6A8),
                    ),
                    maxLines = 1,
                )
            } else {
                Spacer(Modifier.height(AlbumMetrics.INFO_LINE_HEIGHT.dp))
            }
            if (tracks.isNotEmpty()) {
                StretchedText(
                    "${tracks.size} 首歌曲，${(totalMs / 60000).coerceAtLeast(1)} 分钟",
                    style = TextStyle(
                        fontFamily = SfProFontFamily,
                        fontSize = 30.sp,
                        lineHeight = AlbumMetrics.INFO_LINE_HEIGHT.sp,
                        color = Color(0xFFA6A6A8),
                    ),
                    maxLines = 1,
                )
            } else {
                Spacer(Modifier.height(AlbumMetrics.INFO_LINE_HEIGHT.dp))
            }
        }
    }
}

// ── 底部区块 ────────────────────────────────────────────────────────────────────────────────

/**
 * 「更多{歌手}的作品」：标题 31 Medium @ x=80 + 一行 320 封面卡（左起 80、间距 40），
 * 样式照搬重构前 HEAD（旧版「更多作品」行）：卡下名称 30 + 年份 28，聚焦封面 1.15×、名称 / 年份下移 24。
 * 作为单个 Lazy 项：高度 = 标题 46 + 间距 45 + 卡片 488 = 579（[AlbumMetrics.MORE_HEIGHT]）：
 * 标题顶 = 上一项（末尾信息）底边（60px 留白在信息项内），标题底到卡片焦点节点顶 45（Xbox 间距）。
 * 给横向滚动单独提供 [MoreRowBringIntoViewSpec]；垂直方向仍由外层 [AlbumFocusScrollSpec] 把聚焦卡滚到 y=390。
 */
@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
private fun MoreAlbumsSection(
    artistName: String,
    moreAlbums: List<Album>,
    onOpenAlbum: (Album) -> Unit,
) {
    // 「同艺人的随机其他专辑」：进入本专辑页时打乱一次（旧版行为）；同一页内顺序保持稳定，焦点移动不重排。
    // 外层已按 album.guid 加 key，换专辑会重新打乱；不筛选、不排序，数据原样使用。
    val shuffled = remember(moreAlbums) { moreAlbums.shuffled() }
    Column(
        Modifier
            .fillMaxWidth()
            .height(AlbumMetrics.MORE_HEIGHT.dp),
    ) {
        // 标题：31 Medium 白 @ x=80（旧版样式）；固定 46 行盒，区块总高可精确参与 albumItemStart 换算。
        Box(
            Modifier
                .fillMaxWidth()
                .height(AlbumMetrics.MORE_TITLE_HEIGHT.dp),
        ) {
            StretchedText(
                "更多${artistName}的作品",
                modifier = Modifier.padding(start = AlbumMetrics.COVER_X.dp),
                style = TextStyle(
                    fontFamily = SfProFontFamily,
                    fontSize = AlbumMetrics.MORE_TITLE_SIZE.sp,
                    lineHeight = AlbumMetrics.MORE_TITLE_LINE_HEIGHT.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        // 标题底 → 卡片焦点节点顶 45（Xbox 间距）；卡内 24 上行留白留给聚焦放大向上溢出，可见封面顶在 45 + 24 = 69 处。
        Spacer(Modifier.height(AlbumMetrics.MORE_TITLE_CARD_GAP.dp))
        CompositionLocalProvider(LocalBringIntoViewSpec provides MoreRowBringIntoViewSpec) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                Spacer(Modifier.width(AlbumMetrics.COVER_X.dp))
                shuffled.forEachIndexed { index, item ->
                    if (index > 0) Spacer(Modifier.width(AlbumMetrics.MORE_CARD_GAP.dp))
                    MoreAlbumCard(item, onOpenAlbum)
                }
                Spacer(Modifier.width(AlbumMetrics.COVER_X.dp))
            }
        }
    }
}

/** 「更多作品」卡（旧版样式）：320 封面 + 名称 30 + 年份 28；聚焦封面放大 1.15×、名称 / 年份整体下移 24。 */
@Composable
private fun MoreAlbumCard(album: Album, onOpen: (Album) -> Unit) {
    var focused by remember { mutableStateOf(false) }
    // 聚焦：封面放大到 1.15 倍（320 → 368，上下左右各溢出 24）；文字不缩放，但整体下移 24，贴在放大后的封面下方。
    val scale by animateFloatAsState(if (focused) 1.15f else 1f, animationSpec = tween(220), label = "moreCardScale")
    val labelShift by animateDpAsState(if (focused) 24.dp else 0.dp, animationSpec = tween(220), label = "moreCardLabelShift")
    Column(
        Modifier
            .width(AlbumMetrics.MORE_CARD_SIZE.dp)
            // 高度固定 488：焦点节点大小 → bringIntoView 拿到的 size（>200 走卡片锚点 390），并供 albumItemStart 精确换算。
            // 上下留白（24 / 48）写在卡内，聚焦放大 / 文字下移的溢出落在行内，不会被裁切。
            .height(AlbumMetrics.MORE_CARD_HEIGHT.dp)
            .onFocusChanged { focused = it.isFocused }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onOpen(album) },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(AlbumMetrics.MORE_CARD_TOP_PAD.dp))
        Box(
            Modifier
                .size(AlbumMetrics.MORE_CARD_SIZE.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RoundedCornerShape(AlbumMetrics.MORE_CARD_COVER_RADIUS.dp))
                .background(Color(0xFF2C2C2E)),
        ) {
            Cover(
                FnHttp.coverUrl(album.coverId, 700),
                Modifier.fillMaxSize(),
                targetPx = AlbumMetrics.MORE_CARD_TARGET_PX,
            )
        }
        Column(
            Modifier
                .width(AlbumMetrics.MORE_CARD_SIZE.dp)
                .offset(y = labelShift),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // 封面与名称 5、名称与年份 4（旧版标注）。
            Spacer(Modifier.height(AlbumMetrics.MORE_CARD_LABEL_GAP.dp))
            StretchedText(
                album.name,
                style = TextStyle(
                    fontFamily = SfProFontFamily,
                    fontSize = AlbumMetrics.MORE_CARD_TITLE_SIZE.sp,
                    color = if (focused) Color.White else Color(0xFFB4B4B6),
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(AlbumMetrics.MORE_CARD_SIZE.dp),
            )
            Spacer(Modifier.height(AlbumMetrics.MORE_CARD_YEAR_GAP.dp))
            StretchedText(
                album.year.orEmpty(),
                style = TextStyle(
                    fontFamily = SfProFontFamily,
                    fontSize = AlbumMetrics.MORE_CARD_YEAR_SIZE.sp,
                    color = if (focused) Color(0xFFC8C8CA) else Color(0xFF8E8E90),
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
                modifier = Modifier.width(AlbumMetrics.MORE_CARD_SIZE.dp),
            )
        }
        Spacer(Modifier.height(AlbumMetrics.MORE_CARD_BOTTOM_PAD.dp))
    }
}

// ── 简介 / 数据小工具 ───────────────────────────────────────────────────────────────────────

/**
 * 简介预览：压成单段、截到两行能放下的长度；「更多」同字号、略亮。
 * 33sp / 950 宽约 28 字/行，两行 ≈ 56 字：50 字 +「… 更多」≈ 54 字，正好两行且「更多」不被省略。
 */
private const val BIO_PREVIEW_LENGTH = 50

private fun buildBioPreview(raw: String): AnnotatedString {
    val clean = raw.replace(Regex("\\s+"), " ").trim()
    val cut = clean.length > BIO_PREVIEW_LENGTH
    val preview = if (cut) clean.take(BIO_PREVIEW_LENGTH).trimEnd() + "…" else clean
    return buildAnnotatedString {
        append(preview)
        append(if (cut) " " else "  ")
        withStyle(SpanStyle(color = Color(0xFFF2F2F4))) { append("更多") }
    }
}

private fun formatReleaseDate(raw: String): String {
    // 2025-07-11 → 2025年7月11日
    val parts = raw.split("-")
    return if (parts.size == 3) {
        val y = parts[0].toIntOrNull()
        val m = parts[1].toIntOrNull()
        val d = parts[2].toIntOrNull()
        if (y != null && m != null && d != null) "${y}年${m}月${d}日" else raw
    } else raw
}

/**
 * 一块预烘焙好的 CSS 阴影位图及其相对节点左上角的偏移（偏移可能为负，阴影会伸出节点外）。
 */
internal class CssShadowImage(
    val image: ImageBitmap,
    val offsetX: Int,
    val offsetY: Int,
)

/**
 * 专辑详情大封面的阴影：按用户提供的 5 层 CSS（[AlbumMetrics.COVER_SHADOW_CSS_LAYERS]）
 * 用与曲目胶囊相同的方案 B 近似预先烘焙成位图（同心圆角矩形叠层，不用真实模糊）。
 * 每帧只画这一张位图，不逐帧重放几十个大面积半透明圆角矩形。
 */
internal fun Modifier.coverCardShadow(shadow: CssShadowImage): Modifier = this
    .drawBehind {
        drawImage(
            image = shadow.image,
            topLeft = Offset(shadow.offsetX.toFloat(), shadow.offsetY.toFloat()),
        )
    }

/**
 * CSS `box-shadow`（多层 offsetY / blur / spread / 黑 alpha）的方案 B 近似，烘成一张位图：
 * 每层先按 spread 求阴影基体（`left=-spread`、`top=offsetY-spread`、`size=原尺寸+2×spread`、
 * 圆角 `max(0, radius+spread)`），再用 [steps] 个同心圆角矩形从 blur 半径向基体递减叠加；
 * 单步 alpha = `1-(1-A)^(1/steps)`，整层中心 alpha ≈ A，向外线性衰减到 blur 半径归零。
 * 负 spread 时基体收缩（甚至圆角收到 0）；左右 / 上下 / 圆角都按同一 grow 外扩。
 *
 * 性能背景（2026-12-21 晚真机实测）：直接每帧 `drawRoundRect` 40 次时，专辑页曲目换行
 * 50th 帧耗时约 46ms、头部按钮移动约 69ms；预烘焙后分别约 18ms / 17ms（详见 qa-device 44.27）。
 */
internal fun buildCssShadowImage(
    width: Float,
    height: Float,
    radius: Float,
    layers: List<AlbumMetrics.CssShadowLayer>,
    steps: Int,
): CssShadowImage {
    var minX = 0f
    var minY = 0f
    var maxX = width
    var maxY = height
    for (layer in layers) {
        if (layer.alpha <= 0f) continue
        val grow = layer.blur
        minX = min(minX, -layer.spread - grow)
        minY = min(minY, layer.offsetY - layer.spread - grow)
        maxX = max(maxX, width + layer.spread + grow)
        maxY = max(maxY, height + layer.offsetY + layer.spread + grow)
    }
    // 留 2px 给抗锯齿边缘，避免最外层圆角被位图边界裁掉。
    minX -= 2f
    minY -= 2f
    maxX += 2f
    maxY += 2f
    val left = floor(minX).toInt()
    val top = floor(minY).toInt()
    val right = ceil(maxX).toInt()
    val bottom = ceil(maxY).toInt()
    val bitmap = Bitmap.createBitmap(
        (right - left).coerceAtLeast(1),
        (bottom - top).coerceAtLeast(1),
        Bitmap.Config.ARGB_8888,
    )
    val canvas = Canvas(bitmap)
    val paint = Paint().apply {
        isAntiAlias = true
        color = android.graphics.Color.BLACK
    }
    for (layer in layers) {
        if (layer.alpha <= 0f) continue
        val stepAlpha = 1f - (1f - layer.alpha).pow(1f / steps)
        paint.alpha = (stepAlpha * 255f).roundToInt().coerceIn(0, 255)
        val baseRadius = (radius + layer.spread).coerceAtLeast(0f)
        val baseLeft = -layer.spread - left
        val baseTop = layer.offsetY - layer.spread - top
        val baseWidth = width + layer.spread * 2f
        val baseHeight = height + layer.spread * 2f
        for (i in steps downTo 1) {
            val grow = layer.blur * i / steps
            canvas.drawRoundRect(
                RectF(
                    baseLeft - grow,
                    baseTop - grow,
                    baseLeft + baseWidth + grow,
                    baseTop + baseHeight + grow,
                ),
                baseRadius + grow,
                baseRadius + grow,
                paint,
            )
        }
    }
    return CssShadowImage(bitmap.asImageBitmap(), left, top)
}
