package cn.fnnas.fnmusictv.data

/**
 * 在线歌词源（网易云 YRC / 酷狗 KRC / 行级 LRC）经常把版权与制作信息当成普通歌词行返回，
 * 例如：
 *
 *   [00:00.000] 作词 : Adam Young/Matthew Thiessen/Brian Lee
 *   [00:00.775] 作曲 : Adam Young/Matthew Thiessen/Brian Lee
 *   [00:00.000] 编曲 : Jack Antonoff
 *   [00:00.000] 制作人 : Taylor Swift/Jack Antonoff/Louis Bell
 *
 * 这些行不是要唱的歌词，却会在歌曲开头（0:00 附近）成为当前行 / 底部「待播放」行；
 * 它们通常比一句歌词长得多，换行后会叠在控制条上（实测 Good Time 开头就是 3 行的
 * 「作曲 : …」压在进度条 / 三个圆钮上），用户看起来就是「底部待播放的歌词渲染错误」。
 *
 * 这里按「行首标签 + 冒号」识别并剔除；只认明确的制作信息标签，避免误伤正文歌词。
 */
private val CREDIT_LINE = Regex(
    """^\s*(作词|作詞|作曲|编曲|編曲|填词|填詞|谱曲|譜曲|词曲|詞曲|词|詞|曲|制作|製作|制作人|製作人|监制|監製|出品人?|出品|发行|發行|录音师?|錄音師?|混音师?|混音師?|母带(?:工程师)?|母帶(?:工程師)?|和声|和聲|伴唱|配唱|人声|人聲|吉他|贝斯|貝斯|鼓手?|键盘|鍵盤|钢琴|鋼琴|弦乐|弦樂|编配|編配|编写|編寫|演奏|企划|企劃|统筹|統籌|宣发|宣發|封面|设计|設計|版权|版權|OP|SP)\s*[:：].*$|""" +
        """^\s*(Lyricist|Composer|Arranger|Producer|Produced\s+by|Written\s+by|Lyrics?\s+by|Music\s+by|Arranged\s+by|Composed\s+by|Mixed\s+by|Mastered\s+by|Vocals?|Backing\s+Vocals?)\s*[:：].*$""",
    RegexOption.IGNORE_CASE,
)

/** 该行是否为「作词 / 作曲 / 制作人 …」这类版权制作信息，而非需要显示（演唱）的歌词。 */
internal fun isLyricCreditLine(text: String): Boolean =
    CREDIT_LINE.matches(text) || CREDIT_LINE.matches(text.trim())

/**
 * 去掉歌词中的版权制作信息行。纯音乐 / 只有信息行时返回空列表，由播放页显示空态。
 * 译文挂在这些行上时随行一起丢弃。
 */
internal fun filterLyricCredits(lines: List<LyricLine>): List<LyricLine> {
    if (lines.isEmpty()) return lines
    val kept = lines.filterNot { isLyricCreditLine(it.text) }
    return if (kept.size == lines.size) lines else kept
}
