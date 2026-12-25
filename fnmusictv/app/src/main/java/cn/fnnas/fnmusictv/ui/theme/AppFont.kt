package cn.fnnas.fnmusictv.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import cn.fnnas.fnmusictv.R

/**
 * 全 App 字体：内嵌 SF Pro 可变字体（`res/font/sf_pro.ttf`，21.5MB）。
 * 2026-12-20 晚用户要求「所有文本全部使用 SF-Pro.ttf」：不再内嵌 PingFang。
 *
 * - 字重按调用方请求的 400 / 500 / 600 / 700 选择，显式写入 `wght` 变量轴；Bold（700）用于
 *   播客 / 歌词主行、标题等原有 Bold 文本；
 * - 2026-12-20 晚用户要求「中文也换成 SF-Pro.ttf」：全 App 主字体统一为 SF Pro；
 *   SF Pro 本身无 CJK 字形，中文 / 日文 / 韩文由 Android 系统 fallback 字体渲染（不是内嵌苹方）；
 * - 字体本身已与 Xbox 版 Apple Music 的 SF Pro 对齐，因此不再需要旧版「PingFang 拉丁字形 × 1.06」的
 *   横向拉伸补偿（[cn.fnnas.fnmusictv.ui.components.StretchedText] 已去掉拉伸）。
 */
@OptIn(ExperimentalTextApi::class)
val SfProFontFamily: FontFamily = FontFamily(
    sfProFont(400),
    sfProFont(500),
    sfProFont(600),
    sfProFont(700),
)

@OptIn(ExperimentalTextApi::class)
private fun sfProFont(weight: Int): Font = Font(
    resId = R.font.sf_pro,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

/**
 * 纯拉丁文本使用 SF Pro 时的字重。
 * 用户指定：播放页 700（Bold），其余页面 500（Medium）。
 * 由播放页根部的 CompositionLocalProvider 临时覆盖为 700，其余地方沿用默认 500。
 */
val LocalLatinFontWeight = compositionLocalOf { FontWeight(500) }
