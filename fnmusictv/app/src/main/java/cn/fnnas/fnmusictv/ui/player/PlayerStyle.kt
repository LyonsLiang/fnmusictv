package cn.fnnas.fnmusictv.ui.player

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import cn.fnnas.fnmusictv.ui.theme.SfProFontFamily

/**
 * 播放页的视觉常量，取自「回声台」（fn-music-tv 1.1.2）播放页源码与真机截图实测。
 *
 * 基准 1920 × 1080；应用内 density = 1（1dp = 1px），因此这里所有数字直接就是 px。
 * 回声台本身以 960dp 为基准（1080p 下 density = 2），其源码里的 dp/sp 值在这里统一 ×2。
 */
object PlayerColors {
    /** 页面底色（无封面时的兜底；有封面时由 [PlayerBackdrop] 的取色铺满）。 */
    val Background = Color(0xFF101214)

    /** 封面占位 / 面板底色。 */
    val Surface = Color(0xFF171A1E)

    /** 主文字（标题、歌词、图标）。Xbox 截图实心白实测 (242,241,235)。 */
    val Text = Color(0xFFF4F2EC)

    /** 次要文字（时间、说明、封面流/控制条的冷灰）。播放页歌手行改用 [artistOn]。 */
    val Muted = Color(0xFFA9ADB4)

    /**
     * 播放页歌名下的歌手色：Xbox 实测 = 背景色每通道 + 113
     * （在 #706156 上即 (225,210,199)）。
     *
     * 不用固定灰：底色随封面变化，Apple 的 vibrancy 观感是「在底色上等量提亮」，
     * 这样换一张冷色封面时歌手行仍和底色同色相，不会突然冒出一块冷灰。
     */
    fun artistOn(backdrop: Color): Color {
        val lift = 113f / 255f
        return Color(
            red = (backdrop.red + lift).coerceIn(0f, 1f),
            green = (backdrop.green + lift).coerceIn(0f, 1f),
            blue = (backdrop.blue + lift).coerceIn(0f, 1f),
            alpha = 1f,
        )
    }

    /** 强调色（收藏、增益）。 */
    val Coral = Color(0xFFFF7657)

    /** 音频增益红色：新素材主色 #FC3049（展开态 / 收起态 >0 档图标）。 */
    val GainRed = Color(0xFFFC3049)
}

/** 播放页字体：SF Pro（全 App 主字体；中文走系统 CJK fallback）。纯拉丁播放页字重 700，见 AppFont.kt。 */
val PlayerFontFamily: FontFamily get() = SfProFontFamily

/**
 * 歌词主行描边宽度（px，基准 1920×1080、1dp = 1px）。
 *
 * 2026-12-20 用户叠图反馈：Xbox（SF Pro Bold）的歌词明显比咱们（PingFang Medium）粗。
 * App 只内嵌了 PingFang Medium 一个字重，没有更粗的中文字重文件，所以对**中文 / 混排歌词**用
 * **同色描边合成加粗**：在每次填充绘制前用同一份字形布局以 `Style.STROKE`、`strokeWidth = 1.6`
 * 画一遍同色描边，笔画两侧各外扩 0.8px，视觉厚度 +1.6px，近似 Bold。
 * 纯拉丁行已改用真实 SF Pro Bold（700），不再叠描边（见 KaraokeLyricsView 的 fakeBold）。
 * 只作用于歌词主行（逐字 YRC 与 LRC 回落），标题 / 歌名 / 译文 / 音译不加粗。
 */
const val LYRIC_STROKE_PX = 1.6f

/** 播放页几何常量：全部为 1920×1080 基准下的 px。 */
object PlayerMetrics {
    const val SCREEN_W = 1920f
    const val SCREEN_H = 1080f

    // ---- 左列：封面 + 曲名 + 歌手（Xbox 版 Apple Music 截图实测，2026-12-20）----
    /** 封面：Xbox 实测白框外沿 x=80..619、y=212..751（540px 见方）。 */
    const val COVER_LEFT = 80f
    const val COVER_TOP = 212f
    const val COVER_SIZE = 540f
    /**
     * 封面圆角：2026-11-24 按用户「参考图半透明叠图」逐轮收（32 → 40 → 36 → **16**）。
     * 叠图对比显示参考图的圆角远小于我们；按 `am素材/播放页/播放页.png` 实测（480 宽封面、圆角约 13）
     * 折算到 583 封面 ≈ 16，故取 16。2026-12-20 封面缩到 540 后沿用 16
     * （Xbox 截图实测圆角约 12–13，差 2–3px，本轮未要求改、且封面流共用，保持不动）。队列封面流共用此常量。
     */
    const val COVER_RADIUS = 16f

    /**
     * 歌名行（波形指示 + 歌名）的 Text 盒顶。
     *
     * Xbox 实测歌名字形顶 y=764、基线 787.5；本机 SF Pro 30sp 粗体的字形顶在盒顶下约 9px，
     * 所以盒顶最初取 755。2026-12-20 晚续 用户要求「歌名 + 歌手 + 波形框整体往下 10px」→ 765
     * （字形顶约 774、基线约 797.5）。歌名行与歌手行都居中于封面中心（x=80+270=350）。
     *
     * 2026-12-22 叠图复核：Apple 参考图封面底边 y=751 → 歌名字形顶 y=765（7dp@2x=14px），
     * 本机 765 时字形顶在 774（约 11.5dp），整体低了 9px，故回调到 **756**（真机字形顶 765）。
     */
    const val TITLE_TOP = 756f
    /**
     * 歌名 30sp：Xbox 实测 cap 高 23.5px、含降部 30px；本机 44sp 时 cap=35px、含降部 43px
     * （44 → 30 后 cap≈23.9、含降部≈29.6）。比原 44sp 缩小，与截图的「歌名只比歌手大一点」一致。
     * 注：Apple 用 SF Pro，同 cap 高下比 PingFang 宽约 8%，所以字号按「高」对齐后字宽会窄 8px。
     */
    const val TITLE_SIZE = 30f
    const val TITLE_LINE_HEIGHT = 36f
    /**
     * 歌名前的「矩形波形框」：Xbox 截图定格在 4 个 4×4 小方块（间隔 3px、总宽 25、高 4），
     * 2026-12-20 晚续 用户说明它其实是动态指示（随机上下伸缩），并保持同样的横向几何。
     *
     * - 4 根竖条，宽 4、间隔 3、总宽 25；底边对齐歌名（字形底 / 基线），只向上伸缩。
     * - 播放时各条高度随机在 [TITLE_WAVE_MIN_HEIGHT, TITLE_WAVE_MAX_HEIGHT] 间伸缩；
     *   暂停（或未播放）回到 [TITLE_WAVE_MIN_HEIGHT] = 4，即截图里 4 个 4×4 小方块的状态。
     * - 不做任何拾音，随机目标只驱动这一块 25×20 的小 Canvas，读取动画值放在绘制阶段。
     */
    const val TITLE_WAVE_BAR = 4f
    const val TITLE_WAVE_BAR_GAP = 3f
    const val TITLE_WAVE_COUNT = 4
    const val TITLE_WAVE_WIDTH = 25f
    const val TITLE_WAVE_MAX_HEIGHT = 20f
    const val TITLE_WAVE_MIN_HEIGHT = 4f
    /**
     * 波形框底相对歌名盒底的上提量（以 `padding(bottom)` 使用，数值越大波形越往上）。
     *
     * 历史：真机实测（小米电视 S Mini LED 85"，1920×1080）歌名 30sp 字形底在盒顶下约 32.5px、
     * 盒高约 40px，盒底比字形底低 7px；波形框（Row 底对齐歌名盒）上提 7px 即与歌名底部对齐
     * （波形框底 796.5、歌名字形底约 797.5 → 由 8 改 7 后落在 797.5）。
     * **2026-12-25 用户要求播放页波形整体上移 3px：7 → 10**；歌名 / 队列标题文字不动。
     * Robolectric 的 fallback 字体度量不同（盒高 45），离屏截图会差约 1px，以真机为准。
     */
    const val TITLE_WAVE_BOTTOM_INSET = 10f
    /**
     * 波形框与歌名间距。
     *
     * 2026-12-22 叠图：Apple 标注 8dp（波形右缘→歌名左缘约 18px），本机 9dp（约 20px）。
     * 歌名行改成自定义单行 Layout 后，同一个 16 在真机上的可见间距变为约 18px
     * （旧 Row 居中排法下是 20px），正好与 Apple 对齐，故常量保持 **16**。
     */
    const val TITLE_EQ_TITLE_GAP = 16f
    /**
     * 长歌名超出版面时的右缘渐隐宽度（px）。
     *
     * Apple 参考图（《My Boy Only Breaks His Favorite Toys》）歌名一行排到封面右缘后
     * 在约 x=594..620 渐隐，约 26px；超出封面右缘的部分直接裁掉，不换行、不省略号。
     */
    const val TITLE_FADE_WIDTH = 26f
    /**
     * 歌名行的统一行高。
     *
     * 真机实测：含中文的歌名（走系统 CJK fallback）Text 盒高约 40px；纯拉丁歌名
     * 只走 SF Pro，Text 盒高只有 36px（= lineHeight）。若直接拿 Text 高度当行高，
     * 纯拉丁歌名会让歌手行整体上移 4px（Apple《My Boy Only Breaks His Favorite Toys》
     * 参考图里歌手与歌名间距和混排歌名一致）。所以统一按 **40** 排，纯拉丁时把歌名
     * 在行内垂直居中（+2px），让字形顶仍落在 765、歌手行位置不变。
     */
    const val TITLE_ROW_HEIGHT = 40f
    /** 每根竖条一次伸缩的时长区间（毫秒）；每条独立随机，避免整排同步。 */
    const val TITLE_WAVE_MIN_DURATION_MS = 180
    const val TITLE_WAVE_MAX_DURATION_MS = 360
    /** 竖条启动的错峰间隔（毫秒），让几条不会同一拍起步。 */
    const val TITLE_WAVE_START_STAGGER_MS = 45
    /**
     * 歌手行相对「歌名盒底」上拉的量。
     *
     * Xbox：歌名降部到 793、歌手字形顶 799（只隔 6px）；本机歌名盒高 42（1.4em）、
     * 歌手字形顶在自身盒顶下约 9.6px，直接排会多出 8px，故把歌手盒顶拉回到歌名盒底上方。
     *
     * 2026-12-22 叠图：Apple 歌名降部底 → 歌手字形顶 = 8px（4dp）；本机旧值为 3px。
     * 歌名上移 9px 后，歌手需上移 4px 才能把可见间距拉到 8px：8 → **3**。
     */
    const val ARTIST_PULL_UP = 3f
    const val ARTIST_SIZE = 30f
    const val ARTIST_LINE_HEIGHT = 34f

    // ---- 右列：歌词（Xbox 版 Apple Music 截图实测，2026-12-20）----
    /** 歌词视口顶（= 当前歌词行 item 顶）：Xbox 当前行首行字形顶 436、基线 490。 */
    const val LYRIC_TOP = 376f
    /** 右列左内边距：右列起点 691.2 + 92 + 组件横向 32 = 文字区左 815.2（Xbox 字形左 817–820）。 */
    const val LYRIC_START_PADDING = 92f
    /**
     * 右列右内边距。
     *
     * 2026-12-22 叠图：Apple 右对齐歌词/译文字形右缘距屏幕右缘 94dp@2x=188px（x≈1732）；
     * 本机为 138dp（x≈1643）。文字区内边距 32，故右内边距 240 → **152**
     * （文字区右边界 1920−152−32=1736，真机字形右缘 1732 = 94dp）。左边界 815.2 不变。
     */
    const val LYRIC_END_PADDING = 152f
    /**
     * 主歌词 74sp：Xbox 实测 cap 53 / x-height 40.5 / 降部 15.5 / 行距 91–92；
     * 本机 Roboto Bold 在 88sp 时 cap=63 / x-height 48 / 降部 18，74sp 正好约 52.6 / 40.4 / 15.4。
     */
    const val LYRIC_SIZE = 74f
    /**
     * 行距 92：Xbox 实测同一歌词行内相邻两行基线间距 91–92px。
     * 必须配合 PlayerLyrics 里的 `LineHeightStyle(Trim.None)` 才生效（否则单行文本退回自然行高 87）。
     */
    const val LYRIC_LINE_HEIGHT = 92f
    /** 译文 30sp：Xbox 实测中文字 advance≈31px、字高 29px；本机 MiSans 30sp 宽 30 / 高 29.2。 */
    const val LYRIC_TRANSLATION_SIZE = 30f
    /**
     * 译文行高 60：看着大，但它决定「主行基线 → 译文」和「译文 → 下一行」的纵向节奏。
     * Xbox 实测主行基线 581 → 译文顶 628（+47）、译文底 656 → 下一行字形顶 778（+122）。
     * 同样依赖 `Trim.None`（否则单行译文退回自然行高 40）。
     */
    const val LYRIC_TRANSLATION_LINE_HEIGHT = 60f
    /**
     * 行块上下内边距 42：和上面的行距/译文行高一起匹配 Xbox 实测的节奏：
     * 当前行末行基线 581 → 下一行基线 833（+252）。
     */
    const val LYRIC_BLOCK_PADDING = 42f

    // ---- 底部控制栏（2026-12-23 对齐新版 Apple Music 播放页右下角）----
    // 参考截图 1920×1080：进度条 x=80..1840 / y=897..911；三圆 70px @ y=797..867，
    // 右缘 1840、间距 24；胶囊 172×70 @ x=1668..1840 / y=960..1030。
    const val BAR_HEIGHT = 300f
    const val BAR_PADDING_H = 80f
    /** 三圆行相对控制栏顶的偏移（栏顶 780 + 17 = 797）。 */
    const val BUTTONS_TOP = 17f
    /** 进度条行相对控制栏顶的偏移（栏顶 780 + 84 = 864；轨道中心 904）。 */
    const val PROGRESS_TOP = 84f
    const val PROGRESS_ROW_HEIGHT = 104f
    const val PROGRESS_CANVAS_HEIGHT = 80f

    const val PROGRESS_TRACK_HEIGHT = 14f
    /** 拇指 3×16：轨道高 14，上下各出 1px（2026-12-30 暂停态整改，参考图实测）。 */
    const val PROGRESS_THUMB_WIDTH = 3f
    const val PROGRESS_THUMB_HEIGHT = 16f
    const val PROGRESS_HALO_WIDTH = 18f
    const val PROGRESS_HALO_HEIGHT = 28f

    const val TIME_TOP = 56f
    const val TIME_SIZE = 26f
    /** 已播放时间 / 剩余时间 / 暂停图标统一 0.92 白（2026-12-30 参考图峰值约 241–248）。 */
    const val TIME_ALPHA = 0.92f

    /** 暂停图标：仅暂停时在已播放时间右侧显示，外径 28×28、与时间右缘间距 16。 */
    const val PAUSE_BADGE_SIZE = 28f
    const val PAUSE_BADGE_GAP = 16f

    /** 三圆：参考图 35–36dp@2x 取 70px；间距 12dp@2x = 24px；右缘距屏幕 40dp@2x = 80px。 */
    const val BUTTON_SIZE = 70f
    const val BUTTON_GAP = 24f
    /** 歌词/队列胶囊：参考图 86dp×35dp@2x = 172×70；底部留白 25dp@2x = 50px。 */
    const val PILL_TOP = 180f
    const val PILL_WIDTH = 172f
    const val PILL_HEIGHT = 70f
    const val PILL_INSET = 4f
    const val PILL_TAB_WIDTH = 72f
    const val PILL_TAB_HEIGHT = 62f

    // ---- 音频增益竖胶囊（2026-12-25 参考图实测）----
    // 增益槽固定占位 70×234 @ x=1770..1840 / y=633..867；与翻译/收藏圆钮同列、底边 867 对齐。
    // 收起时可视胶囊是槽底部的 70×70 圆钮，展开时向上长到 234；槽本身始终 70×234（焦点节点不换）。
    const val GAIN_CAPSULE_WIDTH = 70f
    const val GAIN_CAPSULE_HEIGHT = 234f
    /** 展开后胶囊顶 y=633（标注 317dp@2x=634，mock 实测 633；与底边 867 对齐后取 633）。 */
    const val GAIN_CAPSULE_TOP = 633f
    /** 顶部圆 / 图标盒直径 70；收起态圆钮直径同为 70。 */
    const val GAIN_TOP_CIRCLE = 70f
    /** 顶部圆以下的轨道高度（文档/语义用）：234 − 70 = 164；实际填充覆盖整个 234。 */
    const val GAIN_TRACK_HEIGHT = 164f
    const val GAIN_CAPSULE_RADIUS = 35f
    /** 展开时顶部圆叠加的黑色纵向渐变（相对白 8% 底）：顶部 2% → 底部 10%。 */
    const val GAIN_TOP_SHADE_TOP = 0.02f
    const val GAIN_TOP_SHADE_BOTTOM = 0.10f
    /**
     * 增益展开/收起与填充动画的 nominal 时长（ms）。
     *
     * 目标电视的 animator_duration_scale = 0.5×：nominal 400ms 在电视上约 200ms（展开/收起），
     * 填充每档 nominal 200ms 在电视上约 100ms。改电视设置前不要按 400/200 的体感去调小。
     */
    const val GAIN_EXPAND_MS = 400
    const val GAIN_FILL_MS = 200

    // ---- 队列封面流 ----
    const val FLOW_GAP = 16f
    /**
     * 队列封面流聚焦封面的放大倍数。
     *
     * Xbox Apple Music 实测：中间聚焦封面约 585px、两侧约 538px（基准 540px），
     * 585 / 540 ≈ 1.083；按用户确认取 1.09。只放大封面，标签文字不缩放。
     */
    const val FLOW_FOCUS_SCALE = 1.09f
    const val FLOW_TOP = 0.414f * SCREEN_H - COVER_SIZE / 2f
    const val FLOW_ARTIST_TOP = 58f
    const val FLOW_LABEL_GAP = 8f
    /** 播放页封面 / 队列封面 / 背景取色共用的解码目标长边（缓存键一致，只解码一次）。 */
    const val COVER_TARGET_PX = 640

    // ---- 入场 / 退场 ----
    const val FLOW_ENTER_MS = 520
    const val FLOW_COVERS_MS = 300
    const val FLOW_LABELS_MS = 220
    /** 整排封面退场 / 当前封面飞回左列的时长；与内容推入同长，收尾同步。 */
    const val FLOW_EXIT_MS = 460
    const val CHROME_FADE_IN_MS = 500
    const val CHROME_FADE_OUT_MS = 350
    const val CHROME_IDLE_TIMEOUT_MS = 5_000L
    /** 增益胶囊展开时的无操作自动收回时间（2026-12-25 用户要求 5s → 3s；普通控制条仍是 5s）。 */
    const val GAIN_IDLE_TIMEOUT_MS = 3_000L
}

/**
 * 音频增益填充比例（0..1）：整个胶囊 234 高，level / 20。
 * 纯函数，供绘制与单测共用；越界 level 夹到 0..MAX_AUDIO_GAIN_LEVEL。
 */
fun gainFillFraction(level: Int): Float =
    level.coerceIn(0, MAX_AUDIO_GAIN_LEVEL) / MAX_AUDIO_GAIN_LEVEL.toFloat()

/** 音频增益填充高度（App 单位 px）：234 × level/20；level=0 时为 0。 */
fun gainFillHeightPx(level: Int): Float =
    PlayerMetrics.GAIN_CAPSULE_HEIGHT * gainFillFraction(level)
