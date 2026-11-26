package edu.udel.doodle

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * One continuous line the user drew: a colour, a width, and the touch points.
 *
 * [points] is a snapshot state list, so adding a point while the finger moves
 * makes the Canvas redraw without any manual invalidation.
 */
class DoodleStroke(
    val color: Color,
    val widthDp: Float,
) {
    val points = mutableStateListOf<Offset>()
}

/**
 * Draws a stroke onto any DrawScope. The on-screen Canvas and the PNG export
 * both call this, so a saved image looks exactly like the screen.
 */
fun DrawScope.drawDoodleStroke(stroke: DoodleStroke) {
    val points = stroke.points
    if (points.isEmpty()) return
    val widthPx = stroke.widthDp.dp.toPx()

    // A tap with no movement becomes a dot.
    if (points.size == 1) {
        drawCircle(color = stroke.color, radius = widthPx / 2f, center = points[0])
        return
    }

    // Curve through the midpoints between touch samples so the line looks smooth
    // instead of jagged.
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (i in 1 until points.size) {
            val prev = points[i - 1]
            val cur = points[i]
            quadraticTo(prev.x, prev.y, (prev.x + cur.x) / 2f, (prev.y + cur.y) / 2f)
        }
        lineTo(points.last().x, points.last().y)
    }

    drawPath(
        path = path,
        color = stroke.color,
        style = Stroke(width = widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}
