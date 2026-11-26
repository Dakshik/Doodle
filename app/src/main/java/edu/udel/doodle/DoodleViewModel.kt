package edu.udel.doodle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.ViewModel

/**
 * Holds everything the drawing screen needs: the finished strokes, the redo stack,
 * and the current brush settings.
 *
 * All of it is Compose snapshot state, so the tool panel and the canvas recompose or
 * redraw on their own whenever something changes. Nothing ever calls invalidate().
 * Keeping it in a ViewModel means the drawing survives screen rotation.
 */
class DoodleViewModel : ViewModel() {

    /** Strokes in the order they were drawn. The last one may still be in progress. */
    val strokes = mutableStateListOf<DoodleStroke>()

    /** Strokes removed by Undo, most recent last, so Redo can put them back. */
    private val redoStack = mutableStateListOf<DoodleStroke>()

    var brushColor by mutableStateOf(Palette.first())
        private set

    /** Brush diameter in dp, so it looks the same on phones and tablets. */
    var brushSizeDp by mutableFloatStateOf(DEFAULT_BRUSH_DP)

    var isEraser by mutableStateOf(false)
        private set

    val backgroundColor: Color = Color.White

    /** Size of the drawing surface in pixels, used when exporting a PNG. */
    var canvasSize by mutableStateOf(IntSize.Zero)

    val canUndo: Boolean get() = strokes.isNotEmpty()
    val canRedo: Boolean get() = redoStack.isNotEmpty()

    private var activeStroke: DoodleStroke? = null

    fun selectColor(color: Color) {
        brushColor = color
        isEraser = false
    }

    fun toggleEraser() {
        isEraser = !isEraser
    }

    // ----- Touch handling, called from DrawingCanvas -----

    fun startStroke(point: Offset) {
        // The eraser paints with the background colour, so it also works in saved images.
        val color = if (isEraser) backgroundColor else brushColor
        val stroke = DoodleStroke(color = color, widthDp = brushSizeDp).apply { points.add(point) }
        strokes.add(stroke)
        activeStroke = stroke
        // A new stroke makes the old redo history meaningless.
        redoStack.clear()
    }

    fun extendStroke(point: Offset) {
        val stroke = activeStroke ?: return
        // Skip sub-pixel moves; they add points without changing the line.
        val last = stroke.points.last()
        if ((point - last).getDistanceSquared() >= MIN_POINT_DISTANCE_PX * MIN_POINT_DISTANCE_PX) {
            stroke.points.add(point)
        }
    }

    fun endStroke() {
        activeStroke = null
    }

    // ----- Tool panel actions -----

    fun undo() {
        if (strokes.isEmpty()) return
        redoStack.add(strokes.removeAt(strokes.lastIndex))
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        strokes.add(redoStack.removeAt(redoStack.lastIndex))
    }

    fun clear() {
        strokes.clear()
        redoStack.clear()
        activeStroke = null
    }

    companion object {
        const val MIN_BRUSH_DP = 2f
        const val MAX_BRUSH_DP = 60f
        const val DEFAULT_BRUSH_DP = 10f
        private const val MIN_POINT_DISTANCE_PX = 1.5f

        val Palette = listOf(
            Color(0xFF000000), // black
            Color(0xFF5F6368), // grey
            Color(0xFFE53935), // red
            Color(0xFFFB8C00), // orange
            Color(0xFFFDD835), // yellow
            Color(0xFF43A047), // green
            Color(0xFF00ACC1), // teal
            Color(0xFF1E88E5), // blue
            Color(0xFF3949AB), // indigo
            Color(0xFF8E24AA), // purple
            Color(0xFFD81B60), // pink
            Color(0xFF6D4C41), // brown
        )
    }
}
