package cn.fnnas.fnmusictv.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import cn.fnnas.fnmusictv.ui.theme.LocalLatinFontWeight
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * 历史常量：PingFang 时代的 1.06× 水平拉伸系数（2026-12-20 已改用真实 SF Pro，不再使用）。
 * 保留常量仅为兼容仍引用它的旧辅助函数；`StretchedText` 已不做任何横向拉伸。
 */
@Deprecated("已改用 SF Pro，不再做拉丁拉伸")
const val LATIN_STRETCH = 1.06f

/**
 * 是否为「纯拉丁」文本：字符串里没有任何 CJK 字符即 true；空串返回 false。
 *
 * CJK 的判定范围（按 code point，覆盖 Unicode 扩展区，含代理对）：
 *  - 汉字：CJK Unified Ideographs 及 Extension A–I、CJK Compatibility Ideographs（含 Supplement）；
 *  - 日文假名：Hiragana / Katakana / Katakana Phonetic Extensions / Kana Supplement 等；
 *  - 韩文：Hangul Syllables / Jamo / Compatibility Jamo / Jamo Extended-A/B；
 *  - 注音：Bopomofo / Bopomofo Extended；以及 CJK 标点、全角 / 半角形式、CJK 兼容区等。
 *
 * 为什么不用 `Character.UnicodeScript` 或 `Character.UnicodeBlock` 逐 `Char` 判断：
 *  - 扩展 B 及以上的汉字（U+20000 起）在 UTF-16 里是代理对，逐 `Char` 的 `UnicodeBlock.of(char)` 会漏；
 *  - 这里直接按 code point 比区间，不依赖 Android API level，也能把假名 / 谚文 / 全角标点一并算进来。
 *
 * 注意：按需求「含中文的行不拉伸」，判定口径是「有没有 CJK」——阿拉伯文 / 西里尔文 / Emoji 等
 * 不含 CJK 的字符串也会返回 true（当前 App 是中文 / 英文，不涉及这些文字）。
 */
fun isPureLatin(s: String): Boolean {
    if (s.isEmpty()) return false
    var i = 0
    while (i < s.length) {
        val codePoint = s.codePointAt(i)
        if (isCjkCodePoint(codePoint)) return false
        i += Character.charCount(codePoint)
    }
    return true
}

/** CJK 相关区块（含汉字扩展区、假名、谚文、注音、CJK 标点与全角形式）。 */
private fun isCjkCodePoint(codePoint: Int): Boolean = when (codePoint) {
    // Hangul Jamo
    in 0x1100..0x11FF -> true
    // CJK Radicals Supplement / Kangxi Radicals / Ideographic Description Characters
    in 0x2E80..0x2EFF -> true
    in 0x2F00..0x2FDF -> true
    in 0x2FF0..0x2FFF -> true
    // CJK Symbols and Punctuation（含全角空格 U+3000、。、「」等）
    in 0x3000..0x303F -> true
    // Hiragana / Katakana / Bopomofo / Hangul Compatibility Jamo / Kanbun
    in 0x3040..0x309F -> true
    in 0x30A0..0x30FF -> true
    in 0x3100..0x312F -> true
    in 0x3130..0x318F -> true
    in 0x3190..0x319F -> true
    // Bopomofo Extended / CJK Strokes / Katakana Phonetic Extensions
    in 0x31A0..0x31BF -> true
    in 0x31C0..0x31EF -> true
    in 0x31F0..0x31FF -> true
    // Enclosed CJK Letters and Months / CJK Compatibility
    in 0x3200..0x32FF -> true
    in 0x3300..0x33FF -> true
    // CJK Unified Ideographs Extension A / CJK Unified Ideographs
    in 0x3400..0x4DBF -> true
    in 0x4E00..0x9FFF -> true
    // Hangul Jamo Extended-A / Hangul Syllables / Hangul Jamo Extended-B
    in 0xA960..0xA97F -> true
    in 0xAC00..0xD7AF -> true
    in 0xD7B0..0xD7FF -> true
    // CJK Compatibility Ideographs / Vertical Forms / CJK Compatibility Forms / Small Form Variants
    in 0xF900..0xFAFF -> true
    in 0xFE10..0xFE1F -> true
    in 0xFE30..0xFE4F -> true
    in 0xFE50..0xFE6F -> true
    // Halfwidth and Fullwidth Forms（含全角英文 / 数字与半角片假名）
    in 0xFF00..0xFFEF -> true
    // Kana Supplement / Kana Extended-A / Small Kana Extension
    in 0x1B000..0x1B16F -> true
    // Enclosed Ideographic Supplement
    in 0x1F200..0x1F2FF -> true
    // CJK Unified Ideographs Extension B / C / D / E / F / I
    in 0x20000..0x2A6DF -> true
    in 0x2A700..0x2B73F -> true
    in 0x2B740..0x2B81F -> true
    in 0x2B820..0x2CEAF -> true
    in 0x2CEB0..0x2EBEF -> true
    in 0x2EBF0..0x2EE5F -> true
    // CJK Compatibility Ideographs Supplement / Extension G / Extension H
    in 0x2F800..0x2FA1F -> true
    in 0x30000..0x3134F -> true
    in 0x31350..0x323AF -> true
    else -> false
}

/**
 * 全 App 文本入口（保留历史名 `StretchedText`，调用点无需改动）。
 *
 * 2026-12-20 晚起：纯拉丁文本用内嵌 SF Pro（字重由页面决定：播放页 700、其他页 500），
 * 含 CJK 的文本用内嵌苹方 Medium；不再做 1.06× 水平拉伸。
 * 参数、默认值、`style` 合并规则、`onTextLayout` 回调全部原样透传给 Material3 `Text`。
 */
@Composable
fun StretchedText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle = LocalTextStyle.current,
    /** 仅覆盖纯拉丁文本的字重；null 时按页面走 LocalLatinFontWeight（播放页 700 / 其余 500）。 */
    latinWeightOverride: FontWeight? = null,
) {
    // 2026-12-20 晚：全 App 主字体统一 SF Pro（中文由系统 CJK fallback 渲染）。
    // 纯拉丁字重按页面走 LocalLatinFontWeight：播放页 700，其余 500；中文沿用调用方字重。
    val latin = isPureLatin(text)
    val resolvedFamily = SfProFontFamily
    val resolvedWeight = if (latin) latinWeightOverride ?: LocalLatinFontWeight.current else fontWeight
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = resolvedWeight,
        fontFamily = resolvedFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = style,
    )
}

/**
 * 行级 / 任意内容级复用入口：当 [text] 是纯拉丁时，把 [content] 的测量宽度按 1 / 1.06 收窄，
 * 布局宽度按 1.06 预留，并在绘制阶段用 `drawWithContent` 横向拉伸 [LATIN_STRETCH] 倍；
 * 含 CJK 时原样放置，不做任何额外处理。
 *
 * 为什么单独导出：歌词主行是在 Canvas 里按逐字排版画的（KaraokeLineText），不是 Compose `Text`，
 * 没法直接用 [StretchedText]；用同一个 Layout 包住整块歌词容器，才能和普通文本共用一套收窄 / 预留 /
 * 锚点规则。`StretchedText` 本身也复用它，保证两处行为一致。
 *
 * 实现注意：[content] 是任意 `@Composable () -> Unit`，调用方拿不到其内部 Modifier，因此纯拉丁时
 * 用一层无离屏图层的 `Box` 承载 `drawWithContent`（`propagateMinConstraints = true` 保证内层拿到的
 * 约束与直接测量 content 完全一致）。`drawWithContent` 对 Canvas 绘制的歌词主行同样适用：它缩放的是
 * 整块 Canvas 的绘制，内部逐字 `withTransform` / `drawText` 先按 Canvas 自身坐标排好，再整体横向拉 1.06。
 *
 * @param text 用来判定是否拉伸的原始文本（主行 / 译文行各判各的：英文主行 + 中文译文时只拉主行）。
 * @param textAlign 决定缩放锚点：End / Right 以右缘为锚、Center 以中心为锚、其它以左缘为锚。
 * @param modifier 加在 Layout 外层（与原来加在 Text 上的 modifier 语义一致：padding / width / fillMaxWidth 等）。
 * @param content 被包裹的内容（一个子节点：Text 或歌词主行的 BoxWithConstraints / Canvas）。
 */
@Composable
fun StretchLatinLayout(
    text: String,
    textAlign: TextAlign?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    // 保留入口以兼容歌词主行容器；使用真实 SF Pro 后不再做横向拉伸。
    content()
}

/** [StretchedText] 与 [StretchLatinLayout] 共用的测量 / 放置实现；拉伸绘制由内容 Modifier 负责。 */
@Composable
private fun StretchLatinLayoutCore(
    shouldStretch: Boolean,
    textAlign: TextAlign?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val originX = if (shouldStretch) stretchOriginX(textAlign) else 0f
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val measurable = measurables.first()
        if (!shouldStretch) {
            // 含中文：完全保持改动前 Text 的测量 / 放置行为（无缩放、无额外节点）。
            val placeable = measurable.measure(constraints)
            layout(placeable.width, placeable.height) {
                placeable.place(0, 0)
            }
        } else {
            // 1) 收窄可用宽度：maxWidth / 1.06 是「拉伸后仍不超过原 maxWidth」的上界；
            //    minWidth 同比例收窄，保证 fillMaxWidth / 固定 width 的紧约束不会变成 min > max，
            //    且内层 Text 的 textAlign 仍在收窄后的整行宽度内对齐。
            val innerMinWidth = floor(constraints.minWidth / LATIN_STRETCH).toInt()
            val innerMaxWidth = if (constraints.hasBoundedWidth) {
                floor(constraints.maxWidth / LATIN_STRETCH).toInt()
            } else {
                Constraints.Infinity
            }
            val placeable = measurable.measure(
                constraints.copy(
                    minWidth = innerMinWidth.coerceAtMost(innerMaxWidth),
                    maxWidth = innerMaxWidth,
                )
            )

            // 2) 布局尺寸：宽 = ceil(实测宽 × 1.06)（向上取整保证视觉上不超出布局槽），高不变；
            //    再夹回父约束，满足 minWidth 语义（minWidth=1 等极小值时也安全）。
            val stretchedWidth = ceil(placeable.width * LATIN_STRETCH).toInt()
                .coerceIn(constraints.minWidth, constraints.maxWidth)

            // 3) 放置：绘制阶段的缩放锚点相对「内容自身尺寸」（见 latinStretchDraw），不是相对外层
            //    布局槽。若只 place(0, 0)，右对齐文本缩放后会向左溢出 6%、居中文本会左移约 3%。
            //    所以按锚点补一个 place 偏移：
            //      - 左缘锚：placeX = 0，缩放后 [0, w×1.06]；
            //      - 中心锚：placeX = (L - w) / 2，缩放后视觉中心正好在 L/2；
            //      - 右缘锚：placeX = L - w，缩放后右缘正好在 L。
            //    这样「缩放锚点按 textAlign 推断」与「视觉对齐到布局槽」同时成立。
            val placeX = when (originX) {
                1f -> stretchedWidth - placeable.width
                0.5f -> ((stretchedWidth - placeable.width) / 2f).roundToInt()
                else -> 0
            }
            layout(stretchedWidth, placeable.height) {
                // 普通 place：横向拉伸已在内容绘制阶段完成，不再创建离屏图层。
                placeable.place(placeX, 0)
            }
        }
    }
}

/**
 * 在绘制阶段横向拉伸内容（不创建离屏图层）：以内容自身尺寸为基准按 [textAlign] 取锚点，
 * 与旧实现的离屏缩放（scaleX = [LATIN_STRETCH]）在几何上完全一致。
 */
private fun Modifier.latinStretchDraw(textAlign: TextAlign?): Modifier =
    drawWithContent {
        val pivotPx = stretchPivotPx(textAlign, size.width, size.height)
        withTransform({
            scale(scaleX = LATIN_STRETCH, scaleY = 1f, pivot = pivotPx)
        }) {
            this@drawWithContent.drawContent()
        }
    }

/** textAlign → 水平缩放锚点：右缘 1f、中心 0.5f、其它（Start / Left / Justify / Unspecified）0f。 */
private fun stretchOriginX(textAlign: TextAlign?): Float = when (textAlign) {
    TextAlign.End, TextAlign.Right -> 1f
    TextAlign.Center -> 0.5f
    else -> 0f
}

/**
 * textAlign → 绘制阶段缩放的像素锚点（相对内容自身宽高）：
 * End / Right 以右缘为锚、Center 以中心为锚、其它以左缘为锚；垂直方向一律居中。
 */
private fun stretchPivotPx(textAlign: TextAlign?, width: Float, height: Float): Offset = when (textAlign) {
    TextAlign.End, TextAlign.Right -> Offset(width, height / 2f)
    TextAlign.Center -> Offset(width / 2f, height / 2f)
    else -> Offset(0f, height / 2f)
}
