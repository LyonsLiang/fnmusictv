package cn.fnnas.fnmusictv.ui.player

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.fnnas.fnmusictv.data.LyricLine
import cn.fnnas.fnmusictv.data.LyricWord
import cn.fnnas.fnmusictv.data.filterLyricCredits
import cn.fnnas.fnmusictv.ui.components.StretchedText
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import com.mocharealm.accompanist.lyrics.core.model.ISyncedLine
import com.mocharealm.accompanist.lyrics.core.model.synced.SyncedLine
import com.mocharealm.accompanist.lyrics.core.model.SyncedLyrics
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeAlignment
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeLine
import com.mocharealm.accompanist.lyrics.core.model.karaoke.KaraokeSyllable
import com.mocharealm.accompanist.lyrics.ui.composable.lyrics.KaraokeBreathingDotsDefaults
import com.mocharealm.accompanist.lyrics.ui.composable.lyrics.KaraokeLyricsView
import kotlin.math.roundToInt

/** 2026-12-20 晚：播放页纯拉丁歌词行相对基础字号 / 字距放大 5%。 */
private const val LATIN_LYRIC_FONT_SCALE = 1.05f
private const val LATIN_LYRIC_LETTER_SPACING_FACTOR = 0.05f

/**
 * 歌词行高必须显式用 [LineHeightStyle.Trim.None]。
 *
 * Compose 默认（`Trim.Both`）会把首行顶部 / 末行底部的行高「裁掉」：单行文本因此退回字体自然高度
 * （74sp 时只有 87，而不是要的 92；30sp 译文只有 40，而不是 60）。行距 92 与译文行高 60
 * 是 Xbox 实测的纵向节奏（当前行末行基线 581 → 下一行基线 833），必须让 lineHeight 真正生效。
 * 居中对齐让首行基线落在「行高 − 下沿」处：主歌词 92sp 时基线偏移 71、译文 60sp 时 42
 * （截图实测 88sp/102sp 时基线偏移 82，与同一套公式一致）。
 */
private val LyricLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None,
)

/**
 * 播放页歌词——直接使用「回声台」同款歌词组件（Apache-2.0，源码见
 * `app/src/main/java/com/mocharealm/...` 与 `third_party/accompanist-lyrics-ui`），
 * 尺寸/位置/颜色按 **Xbox 版 Apple Music 截图**（2026-12-20）逐项实测，按 1dp=1px 换算：
 *
 * - 主歌词 **74sp / 92sp** Bold（Xbox：字形 cap 53、x-height 40.5、降部 15.5、行距 91–92）；
 *   行高必须显式 `Trim.None` 才生效（见 [LyricLineHeightStyle]）——首行基线落在
 *   视口顶 376 + 行块内边距 42 + 基线偏移 71 = 489，字形顶 436（Xbox 实测 436/490）；
 * - 译文 **30sp**，行高 **60sp**（Xbox：字高 29、advance≈31；行高 60 是为了让
 *   主行基线→译文顶 = 47、译文底→下一行顶 = 122，见 [PlayerMetrics.LYRIC_TRANSLATION_LINE_HEIGHT]；
 *   基线偏移 42，译文 Text 盒顶 = 当前行 Canvas 底 + 4）；
 * - 行块上下 padding **42sp**（Xbox：当前行末行基线 581 → 下一行基线 833，差 252）；
 * - 和声行 66sp/78sp 保持不回退（截图里没有和声行）；
 * - offset / keepAliveZone = 0（当前行 item 顶对齐视口顶）；
 * - 隐藏已唱行、关模糊（useBlurEffect=false）、SrcOver（与回声台一致）；
 * - **不指定字体**：安装版歌词继承系统字体（本机：拉丁 = Roboto 可变字重 Bold，
 *   中文译文 = MiSans），行高按其自然度量。
 *
 * 颜色（2026-12-20 按 Xbox 截图校准，常量在组件里）：
 * - 已唱 / 当前填充 = 白色 [PlayerColors.Text]（Xbox 实心白 (242,241,235)）；
 * - 未唱部分、下一行、译文三者是**同一个灰** = 背景 + 39（#706156 上 = (151,136,125)）；
 * - 不再按「离当前行距离」逐级变暗（Xbox 下一行和未唱尾部一样亮），靠歌词区底部淡出收边。
 *
 * 逐字填充 / 逐字「弹一下」的辉光 / 译文行 / 上下淡出都由该组件负责；
 * 服务端只有行级 LRC（拿不到在线 YRC）时走 `SyncedLineText`：已按同一套
 * 行块内边距 / 行距 / 译文灰 / 译文行高对齐，但逐字填充退化为整句，换行用 Text 自己的贪心规则。
 */
@Composable
fun PlayerLyrics(
    lines: List<LyricLine>,
    positionMs: () -> Long,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    showTranslation: Boolean = true,
) {
    // 版权 / 制作信息行（「作词 : …」「作曲 : …」「制作人 : …」）不是歌词：
    // 在线源会把它们放在 0:00 附近，成为当前行与底部「待播放」行；在歌曲开头那段
    // 时间它们又长又占位，换行后会压到控制条上。显示前统一剔除，只看真正要唱的行。
    val displayLines = remember(lines) { filterLyricCredits(lines) }
    if (displayLines.isEmpty()) {
        Box(modifier, contentAlignment = Alignment.CenterStart) {
            StretchedText(
                if (loading) "歌词加载中" else "纯音乐或暂无歌词",
                color = PlayerColors.Text.copy(alpha = 0.4f),
                fontSize = 52.sp,
            )
        }
        return
    }

    val synced = remember(displayLines) { displayLines.toSyncedLyrics() }
    val latestPosition = rememberUpdatedState(positionMs)
    val currentPosition = remember {
        { latestPosition.value().coerceIn(0L, Int.MAX_VALUE.toLong()).toInt() }
    }

    // 字体按行判定：纯拉丁行 → SF Pro（播放页由 PlayerScreen 提供 700 字重），含中文 / 混排行 →
    // 苹方 Medium（保留 1.6px 描边模拟 Bold）。主行与译文行分别判定，逐字路径见 KaraokeLineText、
    // LRC 回落路径见 SyncedLineText；不再做 1.06 拉丁拉伸。
    // 歌词会「先服务端 LRC、后在线逐字版」两次到达：必须重建列表状态，
    // 否则旧的滚动位置会带到新列表上（实测会出现歌词区空白/错位）。
    key(synced) {
    val listState = rememberLazyListState()
    CompositionLocalProvider(
        // 译文行：组件里的译文 Text 未指定 style，继承这里。
        // 字号 30sp（Xbox 实测中文字高 29）；颜色由组件统一按「未唱灰」画（见文件头）。
        LocalTextStyle provides TextStyle(
            fontFamily = SfProFontFamily,
            color = PlayerColors.Text,
            fontSize = PlayerMetrics.LYRIC_TRANSLATION_SIZE.sp,
            lineHeight = PlayerMetrics.LYRIC_TRANSLATION_LINE_HEIGHT.sp,
            fontWeight = FontWeight(400),
            lineHeightStyle = LyricLineHeightStyle,
        ),
    ) {
        KaraokeLyricsView(
            listState = listState,
            lyrics = synced,
            currentPosition = currentPosition,
            onLineClicked = {},
            onLinePressed = {},
            modifier = modifier.fillMaxSize(),
            normalLineTextStyle = TextStyle(
                fontFamily = SfProFontFamily,
                color = PlayerColors.Text,
                fontSize = PlayerMetrics.LYRIC_SIZE.sp,
                lineHeight = PlayerMetrics.LYRIC_LINE_HEIGHT.sp,
                fontWeight = FontWeight.Bold,
                lineHeightStyle = LyricLineHeightStyle,
            ),
            accompanimentLineTextStyle = TextStyle(
                fontFamily = SfProFontFamily,
                color = PlayerColors.Text,
                fontSize = 66.sp,
                lineHeight = 78.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeightStyle = LyricLineHeightStyle,
            ),
            textColor = PlayerColors.Text,
            blendMode = BlendMode.SrcOver,
            useBlurEffect = false,
            showTranslation = showTranslation,
            showPhonetic = false,
            offset = 0.dp,
            keepAliveZone = 0.dp,
            // 不隐藏已唱行：已唱行要留在列表里随滚动一起向上滑出视口（顶部淡出收边）。
            // 若在切行瞬间把旧行移除，旧行会直接消失、只剩新行「凭空出现」，真机上表现为
            // 新行提前显示 + 与上行重叠，也不是卷轴式上滚；切行时机与滚动动画见
            // KaraokeLyricsView（等下一行真正 start 再滚，整列 320ms tween）。
            hidePlayedLines = false,
            lineVerticalPadding = PlayerMetrics.LYRIC_BLOCK_PADDING.dp,
            latinFontSizeScale = LATIN_LYRIC_FONT_SCALE,
            latinLetterSpacingFactor = LATIN_LYRIC_LETTER_SPACING_FACTOR,
            breathingDotsDefaults = KaraokeBreathingDotsDefaults(
                number = 1,
                size = 0.dp,
                margin = 0.dp,
            ),
        )
    }
    }
}

/**
 * 把本项目的歌词模型映射成歌词组件的模型（与回声台 `LyricsSdk` 的规则一致）：
 * - 有逐字时间轴（在线 YRC）→ `KaraokeLine`，按字填充；
 * - 只有行级 LRC → 普通 `SyncedLine`（整句显示、自动换行、整句推进），**不再**把整句伪装成单个 syllable
 *   （那样组件会把长句当成一个逐字单元，导致一句一句串行、不换行、两段歌词被提前隐藏）。
 */
private fun List<LyricLine>.toSyncedLyrics(): SyncedLyrics {
    val max = Int.MAX_VALUE.toLong()
    val mapped = ArrayList<ISyncedLine>(size)
    val duetAlignments = duetAgentAlignments(this)
    forEachIndexed { index, line ->
        if (line.text.isBlank()) return@forEachIndexed
        val start = line.timeMs.coerceIn(0L, max).toInt()
        val nextStart = getOrNull(index + 1)?.timeMs ?: (line.timeMs + 4_000L)
        val byDuration = if (line.durationMs > 0) line.timeMs + line.durationMs else nextStart
        if (line.words.isEmpty()) {
            val end = byDuration.coerceIn(line.timeMs + 1, max).toInt()
            mapped.add(
                SyncedLine(
                    content = line.text,
                    translation = line.translation,
                    start = start,
                    end = maxOf(end, start + 1),
                )
            )
        } else {
            val syllables = line.words.map { word ->
                val wordStart = word.startMs.coerceIn(0L, max).toInt()
                val wordEnd = word.endMs.coerceIn(word.startMs, max).toInt()
                KaraokeSyllable(word.text, wordStart, maxOf(wordStart, wordEnd))
            }
            val lastWordEnd = syllables.maxOf { it.end }
            val end = maxOf(lastWordEnd, byDuration.coerceIn(0L, max).toInt(), start + 1)
            mapped.add(
                KaraokeLine.MainKaraokeLine(
                    syllables = syllables,
                    translation = line.translation,
                    alignment = line.agent?.let(duetAlignments::get)
                        ?: KaraokeAlignment.Unspecified,
                    start = start,
                    end = end,
                )
            )
        }
    }
    return SyncedLyrics(mapped)
}

/**
 * 对唱左右对齐：只统计 `type="person"`（或没有声明 type 的旧样本）的 agent。
 * 按时间顺序「第一个出现的在左，第二个在右」；group / other 不计入、
 * 也不左右分列（保持通栏左对齐），因此两人 + 合唱的歌曲仍能分左右。
 * 0 个、1 个或 3 个以上 person 时保持通栏左对齐。
 * 返回 agent id → 对齐方式；没有对唱时返回空映射。
 */
internal fun duetAgentAlignments(lines: List<LyricLine>): Map<String, KaraokeAlignment> {
    val agents = lines
        .filter { it.agentType.isNullOrBlank() || it.agentType.equals("person", ignoreCase = true) }
        .mapNotNull { it.agent?.takeIf(String::isNotBlank) }
        .distinct()
    if (agents.size != 2) return emptyMap()
    return linkedMapOf(
        agents[0] to KaraokeAlignment.Start,
        agents[1] to KaraokeAlignment.End,
    )
}

/**
 * 行级 LRC 的填充进度：本行开始 → 下一行开始（最后一行按 4 秒）的线性比例。
 * 现在渲染由歌词组件负责（单 syllable 整行推进）；这个函数保留给单测与语义说明。
 */
internal fun syntheticLineProgress(lines: List<LyricLine>, index: Int, positionMs: Long): Float {
    val line = lines.getOrNull(index) ?: return 0f
    val start = line.timeMs
    val end = lines.getOrNull(index + 1)?.timeMs ?: (start + 4_000L)
    val span = (end - start).coerceAtLeast(1L)
    return ((positionMs - start).toFloat() / span.toFloat()).coerceIn(0f, 1f)
}

/**
 * 逐字时间轴下的「已唱字数」（仅单测使用；渲染已交给 KaraokeLyricsView）。
 * 保留是因为它表达的是「词时间 → 字符偏移」这一层，便于回归测试。
 */
internal fun filledCharsForWords(words: List<LyricWord>, positionMs: Long): Int {
    var chars = 0
    for (word in words) {
        if (positionMs >= word.endMs) {
            chars += word.text.length
            continue
        }
        if (positionMs <= word.startMs) return chars
        val span = (word.endMs - word.startMs).coerceAtLeast(1L)
        val fraction = ((positionMs - word.startMs).toFloat() / span).coerceIn(0f, 1f)
        return chars + (word.text.length * fraction).roundToInt()
    }
    return chars
}
