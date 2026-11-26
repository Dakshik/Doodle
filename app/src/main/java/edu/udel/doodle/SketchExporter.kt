package edu.udel.doodle

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Bonus feature: save the sketch as a PNG in the device gallery (Pictures/Doodle).
 */
object SketchExporter {

    /**
     * Redraws all strokes into an off-screen bitmap the same size as the canvas,
     * reusing [drawDoodleStroke] so the image matches the screen.
     * Returns null if the canvas hasn't been laid out yet.
     */
    fun render(viewModel: DoodleViewModel, density: Density): ImageBitmap? {
        val size = viewModel.canvasSize
        if (size.width <= 0 || size.height <= 0) return null

        val image = ImageBitmap(size.width, size.height)
        CanvasDrawScope().draw(
            density = density,
            layoutDirection = LayoutDirection.Ltr,
            canvas = Canvas(image),
            size = Size(size.width.toFloat(), size.height.toFloat()),
        ) {
            drawRect(viewModel.backgroundColor)
            viewModel.strokes.forEach { drawDoodleStroke(it) }
        }
        return image
    }

    /**
     * Writes the bitmap to MediaStore on a background thread. On API 29+ this
     * needs no storage permission. Returns the new image's Uri, or null on failure.
     */
    suspend fun saveToGallery(context: Context, image: ImageBitmap): Uri? =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "doodle_${System.currentTimeMillis()}.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Doodle")
                // Hide the file from other apps until it is fully written.
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }

            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContext null

            try {
                val written = resolver.openOutputStream(uri)?.use { out ->
                    image.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, out)
                } ?: false
                if (!written) throw IllegalStateException("Could not write PNG")

                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                uri
            } catch (e: Exception) {
                resolver.delete(uri, null, null)
                null
            }
        }
}
