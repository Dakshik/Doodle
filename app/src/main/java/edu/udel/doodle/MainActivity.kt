package edu.udel.doodle

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.udel.doodle.ui.theme.DoodleTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DoodleTheme {
                DoodleScreen()
            }
        }
    }
}

/**
 * The whole app: tool panel plus canvas. The panel sits on top in portrait and on
 * the left in landscape so the canvas always gets most of the screen.
 */
@Composable
fun DoodleScreen(viewModel: DoodleViewModel = viewModel()) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showClearDialog by remember { mutableStateOf(false) }

    val onSave: () -> Unit = {
        // Render on the main thread (it reads Compose state), write the file off it.
        val image = SketchExporter.render(viewModel, density)
        scope.launch {
            val uri = image?.let { SketchExporter.saveToGallery(context, it) }
            snackbarHostState.showSnackbar(
                if (uri != null) "Saved to Pictures/Doodle" else "Couldn't save the sketch"
            )
        }
    }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        if (isLandscape) {
            Row(Modifier.padding(innerPadding).fillMaxSize()) {
                ToolPanel(
                    viewModel = viewModel,
                    onClearRequest = { showClearDialog = true },
                    onSave = onSave,
                    modifier = Modifier
                        .width(320.dp)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                )
                DrawingCanvas(viewModel, Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(Modifier.padding(innerPadding).fillMaxSize()) {
                ToolPanel(
                    viewModel = viewModel,
                    onClearRequest = { showClearDialog = true },
                    onSave = onSave,
                    modifier = Modifier.fillMaxWidth(),
                )
                DrawingCanvas(viewModel, Modifier.weight(1f).fillMaxWidth())
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear canvas?") },
            text = { Text("This erases the whole drawing and can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clear()
                    showClearDialog = false
                }) { Text("Clear") }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            },
        )
    }
}
