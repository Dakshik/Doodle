package edu.udel.doodle

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Brush controls: size slider, colour palette, eraser, and the canvas actions
 * (undo, redo, clear, save). It only reads and changes view model state; the
 * canvas picks up the new settings on the next stroke.
 */
@Composable
fun ToolPanel(
    viewModel: DoodleViewModel,
    onClearRequest: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, tonalElevation = 3.dp) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // Brush size
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Size ${viewModel.brushSizeDp.roundToInt()}",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.width(64.dp),
                )
                Slider(
                    value = viewModel.brushSizeDp,
                    onValueChange = { viewModel.brushSizeDp = it },
                    valueRange = DoodleViewModel.MIN_BRUSH_DP..DoodleViewModel.MAX_BRUSH_DP,
                    modifier = Modifier.weight(1f),
                )
                BrushPreview(
                    sizeDp = viewModel.brushSizeDp,
                    color = if (viewModel.isEraser) viewModel.backgroundColor else viewModel.brushColor,
                )
            }

            // Brush colour
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DoodleViewModel.Palette) { color ->
                    ColorSwatch(
                        color = color,
                        selected = !viewModel.isEraser && color == viewModel.brushColor,
                        onClick = { viewModel.selectColor(color) },
                    )
                }
            }

            // Eraser and canvas actions
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilterChip(
                    selected = viewModel.isEraser,
                    onClick = viewModel::toggleEraser,
                    label = { Text("Eraser") },
                    leadingIcon = if (viewModel.isEraser) {
                        { Icon(Icons.Filled.Check, null, Modifier.size(FilterChipDefaults.IconSize)) }
                    } else {
                        null
                    },
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = viewModel::undo, enabled = viewModel.canUndo) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                }
                IconButton(onClick = viewModel::redo, enabled = viewModel.canRedo) {
                    Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                }
                IconButton(onClick = onClearRequest, enabled = viewModel.canUndo) {
                    Icon(Icons.Filled.Delete, contentDescription = "Clear canvas")
                }
                IconButton(onClick = onSave, enabled = viewModel.canUndo) {
                    Icon(Icons.Filled.Save, contentDescription = "Save to gallery")
                }
            }
        }
    }
}

/** Shows the current brush as a dot at its real size (capped to fit the box). */
@Composable
private fun BrushPreview(sizeDp: Float, color: Color) {
    val outline = MaterialTheme.colorScheme.outline
    Box(
        modifier = Modifier
            .padding(start = 8.dp)
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(1.dp, outline, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(48.dp)) {
            val radius = (sizeDp.dp.toPx() / 2f).coerceAtMost(size.minDimension / 2f - 2.dp.toPx())
            drawCircle(color = color, radius = radius)
            // Outline so the white eraser dot is still visible.
            drawCircle(
                color = outline,
                radius = radius,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
            )
        }
    }
}

@Composable
private fun ColorSwatch(color: Color, selected: Boolean, onClick: () -> Unit) {
    val ring = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .border(if (selected) 3.dp else 1.dp, ring, CircleShape)
            .padding(if (selected) 5.dp else 2.dp)
            .clip(CircleShape)
            .background(color),
    )
}
