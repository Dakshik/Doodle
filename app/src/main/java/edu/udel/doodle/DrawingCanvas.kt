package edu.udel.doodle

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged

/**
 * The drawing surface. Touch input adds points to the view model's strokes, and the
 * Canvas draws every stroke. Because the strokes are snapshot state that is read
 * inside the draw block, Compose redraws the canvas whenever they change.
 */
@Composable
fun DrawingCanvas(
    viewModel: DoodleViewModel,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .clipToBounds()
            .background(viewModel.backgroundColor)
            .onSizeChanged { viewModel.canvasSize = it }
            .pointerInput(viewModel) {
                // One gesture = finger down, any number of moves, finger up.
                // Using awaitEachGesture (instead of detectDragGestures) means a
                // plain tap also counts and leaves a dot.
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    viewModel.startStroke(down.position)

                    while (true) {
                        val event = awaitPointerEvent()
                        // Follow only the finger that started the stroke.
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        viewModel.extendStroke(change.position)
                        change.consume()
                    }
                    viewModel.endStroke()
                }
            },
    ) {
        viewModel.strokes.forEach { drawDoodleStroke(it) }
    }
}
