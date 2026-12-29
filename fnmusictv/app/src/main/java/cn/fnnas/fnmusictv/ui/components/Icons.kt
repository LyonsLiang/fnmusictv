package cn.fnnas.fnmusictv.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 手绘图标，避免额外依赖，同时保证 1:1 像素控制。 */
object FnIcons {

    @Composable
    fun Search(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.085f
            drawCircle(
                color = color,
                radius = s * 0.33f,
                center = Offset(s * 0.42f, s * 0.42f),
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawLine(
                color = color,
                start = Offset(s * 0.66f, s * 0.66f),
                end = Offset(s * 0.93f, s * 0.93f),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }
    }

    @Composable
    fun Settings(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val c = Offset(s / 2, s / 2)
            val ring = s * 0.30f
            val stroke = s * 0.085f
            // 齿轮外圈
            drawCircle(color = color, radius = ring, center = c, style = Stroke(stroke))
            // 8 个齿
            for (i in 0 until 8) {
                val a = Math.toRadians((i * 45).toDouble())
                val r1 = ring * 0.92f
                val r2 = ring * 1.42f
                drawLine(
                    color = color,
                    start = Offset((c.x + r1 * kotlin.math.cos(a)).toFloat(), (c.y + r1 * kotlin.math.sin(a)).toFloat()),
                    end = Offset((c.x + r2 * kotlin.math.cos(a)).toFloat(), (c.y + r2 * kotlin.math.sin(a)).toFloat()),
                    strokeWidth = stroke * 1.5f,
                    cap = StrokeCap.Round
                )
            }
            // 中心孔
            drawCircle(color = color, radius = s * 0.085f, center = c, style = Stroke(stroke))
        }
    }

    @Composable
    fun Play(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val p = Path().apply {
                moveTo(s * 0.22f, s * 0.12f)
                lineTo(s * 0.86f, s * 0.5f)
                lineTo(s * 0.22f, s * 0.88f)
                close()
            }
            drawPath(p, color)
        }
    }

    @Composable
    fun Pause(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val w = s * 0.2f
            drawRoundRect(color, Offset(s * 0.2f, s * 0.15f), Size(w, s * 0.7f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.25f))
            drawRoundRect(color, Offset(s * 0.6f, s * 0.15f), Size(w, s * 0.7f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.25f))
        }
    }

    @Composable
    fun Next(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val p = Path().apply {
                moveTo(s * 0.14f, s * 0.14f)
                lineTo(s * 0.62f, s * 0.5f)
                lineTo(s * 0.14f, s * 0.86f)
                close()
            }
            drawPath(p, color)
            drawRoundRect(
                color,
                Offset(s * 0.68f, s * 0.14f),
                Size(s * 0.16f, s * 0.72f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.03f)
            )
        }
    }

    @Composable
    fun Previous(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val p = Path().apply {
                moveTo(s * 0.86f, s * 0.14f)
                lineTo(s * 0.38f, s * 0.5f)
                lineTo(s * 0.86f, s * 0.86f)
                close()
            }
            drawPath(p, color)
            drawRoundRect(
                color,
                Offset(s * 0.16f, s * 0.14f),
                Size(s * 0.16f, s * 0.72f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.03f)
            )
        }
    }

    @Composable
    fun Shuffle(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.075f
            drawLine(color, Offset(s * 0.08f, s * 0.24f), Offset(s * 0.34f, s * 0.24f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.34f, s * 0.24f), Offset(s * 0.88f, s * 0.76f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.08f, s * 0.76f), Offset(s * 0.34f, s * 0.76f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.34f, s * 0.76f), Offset(s * 0.88f, s * 0.24f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.70f, s * 0.24f), Offset(s * 0.88f, s * 0.24f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.74f, s * 0.74f), Offset(s * 0.88f, s * 0.76f), stroke, cap = StrokeCap.Round)
        }
    }

    @Composable
    fun Repeat(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.075f
            drawLine(color, Offset(s * 0.14f, s * 0.32f), Offset(s * 0.62f, s * 0.32f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.62f, s * 0.32f), Offset(s * 0.62f, s * 0.14f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.62f, s * 0.32f), Offset(s * 0.80f, s * 0.50f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.62f, s * 0.32f), Offset(s * 0.80f, s * 0.16f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.18f, s * 0.68f), Offset(s * 0.86f, s * 0.68f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.18f, s * 0.68f), Offset(s * 0.18f, s * 0.86f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.18f, s * 0.68f), Offset(s * 0.02f, s * 0.50f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.18f, s * 0.68f), Offset(s * 0.02f, s * 0.84f), stroke, cap = StrokeCap.Round)
        }
    }

    @Composable
    fun Heart(size: Dp, color: Color, filled: Boolean) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val p = Path().apply {
                moveTo(s * 0.5f, s * 0.84f)
                cubicTo(s * 0.12f, s * 0.58f, s * 0.06f, s * 0.36f, s * 0.22f, s * 0.22f)
                cubicTo(s * 0.36f, s * 0.09f, s * 0.46f, s * 0.16f, s * 0.5f, s * 0.26f)
                cubicTo(s * 0.54f, s * 0.16f, s * 0.64f, s * 0.09f, s * 0.78f, s * 0.22f)
                cubicTo(s * 0.94f, s * 0.36f, s * 0.88f, s * 0.58f, s * 0.5f, s * 0.84f)
                close()
            }
            if (filled) drawPath(p, color) else drawPath(p, color, style = Stroke(s * 0.075f))
        }
    }

    @Composable
    fun Plus(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.08f
            drawLine(color, Offset(s * 0.5f, s * 0.16f), Offset(s * 0.5f, s * 0.84f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.16f, s * 0.5f), Offset(s * 0.84f, s * 0.5f), stroke, cap = StrokeCap.Round)
        }
    }

    @Composable
    fun More(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val r = s * 0.085f
            drawCircle(color, r, Offset(s * 0.22f, s * 0.5f))
            drawCircle(color, r, Offset(s * 0.5f, s * 0.5f))
            drawCircle(color, r, Offset(s * 0.78f, s * 0.5f))
        }
    }

    @Composable
    fun ChevronRight(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.09f
            drawLine(color, Offset(s * 0.36f, s * 0.2f), Offset(s * 0.66f, s * 0.5f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.66f, s * 0.5f), Offset(s * 0.36f, s * 0.8f), stroke, cap = StrokeCap.Round)
        }
    }

    @Composable
    fun ChevronDown(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.09f
            drawLine(color, Offset(s * 0.2f, s * 0.36f), Offset(s * 0.5f, s * 0.66f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.5f, s * 0.66f), Offset(s * 0.8f, s * 0.36f), stroke, cap = StrokeCap.Round)
        }
    }

    @Composable
    fun Back(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.09f
            drawLine(color, Offset(s * 0.64f, s * 0.2f), Offset(s * 0.34f, s * 0.5f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.34f, s * 0.5f), Offset(s * 0.64f, s * 0.8f), stroke, cap = StrokeCap.Round)
        }
    }

    @Composable
    fun Check(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.1f
            drawLine(color, Offset(s * 0.18f, s * 0.52f), Offset(s * 0.42f, s * 0.76f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.42f, s * 0.76f), Offset(s * 0.84f, s * 0.26f), stroke, cap = StrokeCap.Round)
        }
    }

    /** 账户头像占位：头 + 肩。 */
    @Composable
    fun Person(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            drawCircle(color, radius = s * 0.135f, center = Offset(s * 0.5f, s * 0.36f))
            val body = Path().apply {
                moveTo(s * 0.18f, s * 0.82f)
                cubicTo(s * 0.20f, s * 0.60f, s * 0.34f, s * 0.54f, s * 0.5f, s * 0.54f)
                cubicTo(s * 0.66f, s * 0.54f, s * 0.80f, s * 0.60f, s * 0.82f, s * 0.82f)
                close()
            }
            drawPath(body, color)
        }
    }

    /** 资料库「最近添加」：时钟。 */
    @Composable
    fun Clock(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.075f
            drawCircle(color, radius = s * 0.40f, center = Offset(s * 0.5f, s * 0.5f), style = Stroke(stroke))
            drawLine(color, Offset(s * 0.5f, s * 0.28f), Offset(s * 0.5f, s * 0.52f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.5f, s * 0.52f), Offset(s * 0.66f, s * 0.62f), stroke, cap = StrokeCap.Round)
        }
    }

    /** 资料库「播放列表」：三行列表。 */
    @Composable
    fun ListLines(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.075f
            val left = s * 0.18f
            val right = s * 0.86f
            for (f in listOf(0.30f, 0.50f, 0.70f)) {
                drawLine(color, Offset(left, s * f), Offset(right, s * f), stroke, cap = StrokeCap.Round)
            }
        }
    }

    /** 资料库「专辑」：方形唱片套 + 中心孔。 */
    @Composable
    fun AlbumSquare(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.075f
            val inset = s * 0.16f
            drawRoundRect(
                color = color,
                topLeft = Offset(inset, inset),
                size = Size(s - inset * 2, s - inset * 2),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.08f),
                style = Stroke(stroke),
            )
            drawCircle(color, radius = s * 0.075f, center = Offset(s * 0.5f, s * 0.5f), style = Stroke(stroke))
        }
    }

    /** 资料库「歌曲」：八分音符。 */
    @Composable
    fun Note(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.075f
            drawCircle(color, radius = s * 0.115f, center = Offset(s * 0.34f, s * 0.76f))
            drawLine(color, Offset(s * 0.45f, s * 0.74f), Offset(s * 0.45f, s * 0.22f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.45f, s * 0.22f), Offset(s * 0.74f, s * 0.32f), stroke, cap = StrokeCap.Round)
        }
    }

    /** 排序方向：上下双箭头。 */
    @Composable
    fun SortArrows(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.075f
            // 上箭头
            drawLine(color, Offset(s * 0.36f, s * 0.52f), Offset(s * 0.36f, s * 0.16f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.36f, s * 0.16f), Offset(s * 0.24f, s * 0.30f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.36f, s * 0.16f), Offset(s * 0.48f, s * 0.30f), stroke, cap = StrokeCap.Round)
            // 下箭头
            drawLine(color, Offset(s * 0.64f, s * 0.48f), Offset(s * 0.64f, s * 0.84f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.64f, s * 0.84f), Offset(s * 0.52f, s * 0.70f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.64f, s * 0.84f), Offset(s * 0.76f, s * 0.70f), stroke, cap = StrokeCap.Round)
        }
    }

    /** 菜单「置顶」：图钉。 */
    @Composable
    fun Pin(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.08f
            // 钉帽
            drawLine(color, Offset(s * 0.30f, s * 0.22f), Offset(s * 0.70f, s * 0.22f), stroke, cap = StrokeCap.Round)
            // 钉身
            drawLine(color, Offset(s * 0.38f, s * 0.22f), Offset(s * 0.38f, s * 0.52f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.62f, s * 0.22f), Offset(s * 0.62f, s * 0.52f), stroke, cap = StrokeCap.Round)
            // 横向托
            drawLine(color, Offset(s * 0.26f, s * 0.52f), Offset(s * 0.74f, s * 0.52f), stroke, cap = StrokeCap.Round)
            // 针
            drawLine(color, Offset(s * 0.5f, s * 0.52f), Offset(s * 0.5f, s * 0.82f), stroke, cap = StrokeCap.Round)
        }
    }

    /** 菜单「删除」：垃圾桶。 */
    @Composable
    fun Trash(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.075f
            drawLine(color, Offset(s * 0.22f, s * 0.28f), Offset(s * 0.78f, s * 0.28f), stroke, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.4f, s * 0.2f), Offset(s * 0.6f, s * 0.2f), stroke, cap = StrokeCap.Round)
            val body = Path().apply {
                moveTo(s * 0.3f, s * 0.28f)
                lineTo(s * 0.34f, s * 0.82f)
                lineTo(s * 0.66f, s * 0.82f)
                lineTo(s * 0.7f, s * 0.28f)
            }
            drawPath(body, color, style = Stroke(stroke, cap = StrokeCap.Round))
            drawLine(color, Offset(s * 0.44f, s * 0.42f), Offset(s * 0.45f, s * 0.7f), stroke * 0.8f, cap = StrokeCap.Round)
            drawLine(color, Offset(s * 0.56f, s * 0.42f), Offset(s * 0.55f, s * 0.7f), stroke * 0.8f, cap = StrokeCap.Round)
        }
    }

    /** 资料库「音乐视频」：屏幕 + 播放三角。 */
    @Composable
    fun Video(size: Dp, color: Color) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val stroke = s * 0.07f
            val inset = s * 0.14f
            drawRoundRect(
                color = color,
                topLeft = Offset(inset, inset + s * 0.05f),
                size = Size(s - inset * 2, s - inset * 2 - s * 0.10f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(s * 0.08f),
                style = Stroke(stroke),
            )
            val p = Path().apply {
                moveTo(s * 0.43f, s * 0.36f)
                lineTo(s * 0.64f, s * 0.50f)
                lineTo(s * 0.43f, s * 0.64f)
                close()
            }
            drawPath(p, color)
        }
    }

    /**
     * 收藏星形（歌手页标题行 / 参考 Xbox Apple Music）。
     *
     * 可见字形按参考实测：未聚焦星约 36×34（画布 38dp，含描边），正五角星（rx=ry=0.47s）、
     * 内径 0.47 倍；未填充为描边（参考未聚焦星是空心轮廓），聚焦时随圆钮整体放大。
     */
    @Composable
    fun Star(size: Dp, color: Color, filled: Boolean = false) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            val cx = s * 0.5f
            val cy = s * 0.545f
            val rx = s * 0.47f
            val ry = s * 0.47f
            val p = Path().apply {
                for (i in 0 until 10) {
                    val a = Math.toRadians((-90 + i * 36).toDouble())
                    val k = if (i % 2 == 0) 1f else 0.47f
                    val x = cx + (rx * k * kotlin.math.cos(a)).toFloat()
                    val y = cy + (ry * k * kotlin.math.sin(a)).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            if (filled) {
                drawPath(p, color)
            } else {
                drawPath(
                    p,
                    color,
                    style = Stroke(width = s * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}
