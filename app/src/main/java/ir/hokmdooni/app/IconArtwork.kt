package ir.hokmdooni.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
internal fun IconArtwork(
    name: String,
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF34405C),
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f
        scale(sx, sy, pivot = Offset.Zero) {
            val w = 2.0f
            fun line(x1: Float, y1: Float, x2: Float, y2: Float, width: Float = w) {
                drawLine(tint, Offset(x1, y1), Offset(x2, y2), width, cap = StrokeCap.Round)
            }
            fun circle(x: Float, y: Float, r: Float, width: Float = w) {
                drawCircle(tint, r, Offset(x, y), style = Stroke(width))
            }
            fun path(points: List<Pair<Float, Float>>, close: Boolean = false, width: Float = w) {
                val p = Path().apply {
                    points.forEachIndexed { index, point ->
                        if (index == 0) moveTo(point.first, point.second) else lineTo(point.first, point.second)
                    }
                    if (close) close()
                }
                drawPath(p, tint, style = if (close) androidx.compose.ui.graphics.drawscope.Fill else Stroke(width))
            }
            when (name) {
                "home" -> {
                    path(listOf(3f to 11f, 12f to 3.5f, 21f to 11f), width = 2.2f)
                    line(5.5f, 10f, 5.5f, 20f); line(18.5f, 10f, 18.5f, 20f)
                    line(5.5f, 20f, 18.5f, 20f)
                    line(10f, 20f, 10f, 14f); line(10f, 14f, 14f, 14f); line(14f, 14f, 14f, 20f)
                }
                "score" -> {
                    drawRoundRect(tint, Offset(4f, 3f), Size(16f, 18f), CornerRadius(3f), style = Stroke(w))
                    line(8f, 8f, 16f, 8f); line(8f, 12f, 13f, 12f); line(8f, 16f, 16f, 16f)
                    circle(17f, 12f, 1f, 1.5f)
                }
                "people", "team" -> {
                    circle(9f, 8f, 3.1f)
                    circle(17f, 9f, 2.5f, 1.8f)
                    val left = Path().apply { moveTo(3f, 20f); quadraticTo(3.5f, 14f, 9f, 14f); quadraticTo(14.5f, 14f, 15f, 20f) }
                    drawPath(left, tint, style = Stroke(w, cap = StrokeCap.Round))
                    val right = Path().apply { moveTo(15f, 15f); quadraticTo(20f, 14.5f, 21f, 20f) }
                    drawPath(right, tint, style = Stroke(w, cap = StrokeCap.Round))
                    if (name == "team") line(11f, 5f, 14f, 5f, 1.5f)
                }
                "grid" -> {
                    listOf(4f to 4f, 14f to 4f, 4f to 14f, 14f to 14f).forEach {
                        drawRoundRect(tint, Offset(it.first, it.second), Size(6f, 6f), CornerRadius(1.7f), style = Stroke(w))
                    }
                }
                "wallet" -> {
                    drawRoundRect(tint, Offset(3f, 6f), Size(18f, 14f), CornerRadius(3f), style = Stroke(w))
                    line(4f, 8f, 18f, 8f)
                    drawRoundRect(tint, Offset(14f, 11f), Size(8f, 6f), CornerRadius(2f), style = Stroke(w))
                    circle(17f, 14f, .8f, 1.5f)
                }
                "trophy" -> {
                    path(listOf(7f to 4f, 17f to 4f, 16f to 11f, 14f to 14f, 10f to 14f, 8f to 11f, 7f to 4f), width = 1.8f)
                    val handles = Path().apply {
                        moveTo(7f, 6f); lineTo(4f, 6f); lineTo(4f, 9f); quadraticTo(4f, 12f, 9f, 12f)
                        moveTo(17f, 6f); lineTo(20f, 6f); lineTo(20f, 9f); quadraticTo(20f, 12f, 15f, 12f)
                    }
                    drawPath(handles, tint, style = Stroke(w, cap = StrokeCap.Round))
                    line(12f, 14f, 12f, 19f); line(8f, 20f, 16f, 20f); line(9f, 17f, 15f, 17f)
                }
                "update" -> {
                    val arc = Path().apply { moveTo(19f, 8f); quadraticTo(16f, 3f, 10f, 4f); quadraticTo(4f, 5f, 4f, 11f) }
                    drawPath(arc, tint, style = Stroke(w, cap = StrokeCap.Round))
                    line(4f, 6f, 4f, 11f); line(4f, 11f, 9f, 10f)
                    val lower = Path().apply { moveTo(5f, 16f); quadraticTo(8f, 21f, 14f, 20f); quadraticTo(20f, 19f, 20f, 13f) }
                    drawPath(lower, tint, style = Stroke(w, cap = StrokeCap.Round))
                    line(20f, 18f, 20f, 13f); line(20f, 13f, 15f, 14f)
                }
                "crown" -> {
                    path(listOf(3f to 7f, 8f to 11f, 12f to 4f, 16f to 11f, 21f to 7f, 19f to 18f, 5f to 18f), close = true)
                    line(5f, 21f, 19f, 21f)
                    circle(3f, 6f, 1.3f, 1.5f); circle(12f, 3f, 1.3f, 1.5f); circle(21f, 6f, 1.3f, 1.5f)
                }
                "star" -> {
                    val pts = (0 until 10).map { i ->
                        val a = -Math.PI / 2 + i * Math.PI / 5
                        val r = if (i % 2 == 0) 10.0 else 4.5
                        (12 + kotlin.math.cos(a) * r).toFloat() to (12 + kotlin.math.sin(a) * r).toFloat()
                    }
                    path(pts, close = true)
                }
                else -> circle(12f, 12f, 8f)
            }
        }
    }
}
