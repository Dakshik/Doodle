# Doodle — IA08 (Jetpack Compose)

A simple drawing app for Android phones and tablets, built entirely in Kotlin with Jetpack Compose. No XML layouts, no custom `View`, no `invalidate()`.

**Demo video:** _add your YouTube link here_

## Features

**Required**
- **Tool panel** with a brush-size slider (2–60 dp) and a live preview dot, a 12-colour palette, and a **Clear canvas** button (asks for confirmation first).
- **Drawing canvas** made with Compose's `Canvas` and `pointerInput`. Strokes are kept in a `mutableStateListOf`, so Compose redraws the canvas whenever a stroke or point is added.
- Changing size or colour in the panel applies to the next stroke you draw. Strokes you've already drawn keep their own settings.

**Bonus features**
- **Undo / Redo**: steps backward and forward through strokes.
- **Eraser**: a toggle that paints with the canvas background colour.
- **Save to gallery**: exports the drawing as a PNG to `Pictures/Doodle` using MediaStore (no storage permission needed).
- Taps leave dots, lines are smoothed with quadratic curves, the panel moves to the side in landscape, and the drawing survives rotation (state is kept in a `ViewModel`).

## How to run

1. Install **Android Studio** (Ladybug 2024.2 or newer) with Android SDK 35.
2. Clone the repo:
   ```
   git clone https://github.com/<your-username>/<repo-name>.git
   ```
3. In Android Studio choose **File → Open** and select the cloned folder. Let the Gradle sync finish. If Android Studio offers to upgrade AGP or dependencies, you can accept or skip.
4. Start an emulator or plug in a device running **Android 10 (API 29) or newer**, then press **Run ▶** on the `app` configuration.
5. Draw with your finger, or click and drag with the mouse on the emulator.

To build from the command line instead: `./gradlew installDebug` (on Windows: `gradlew.bat installDebug`).

## Project structure

```
app/src/main/java/edu/udel/doodle/
├── MainActivity.kt      Activity + DoodleScreen: layout, clear dialog, save snackbar
├── DoodleViewModel.kt   All state: strokes, redo stack, brush settings, actions
├── DoodleStroke.kt      Stroke model + DrawScope.drawDoodleStroke() (shared by screen and export)
├── DrawingCanvas.kt     Canvas composable + touch handling (awaitEachGesture)
├── ToolPanel.kt         Size slider, colour swatches (LazyRow), eraser, undo/redo/clear/save
├── SketchExporter.kt    Renders strokes to a bitmap and saves it via MediaStore
└── ui/theme/Theme.kt    Material 3 theme (dynamic colour on Android 12+)
```

## How it works

- **State drives the UI.** `DoodleViewModel` holds `strokes` (a `mutableStateListOf<DoodleStroke>`), and each stroke holds its own `mutableStateListOf<Offset>` of points. The `Canvas` reads these lists while drawing, so adding a point while the finger moves tells Compose to redraw.
- **Touch input.** `DrawingCanvas` uses `pointerInput` with `awaitEachGesture`. On finger down it starts a new stroke with the current brush, adds points while the finger moves, and ends the stroke on finger up. It follows only the first finger.
- **One drawing function.** `drawDoodleStroke()` is an extension on `DrawScope`. The on-screen canvas and the PNG export (`CanvasDrawScope` drawing into an `ImageBitmap`) both use it, so a saved image matches the screen.

## References

- Jetpack Compose tutorial — https://developer.android.com/develop/ui/compose/tutorial
- Lists and grids (LazyRow) — https://developer.android.com/develop/ui/compose/lists
- Understand gestures — https://developer.android.com/develop/ui/compose/touch-input/pointer-input/understand-gestures
- Compose phases (why reading state in the draw block redraws) — https://developer.android.com/develop/ui/compose/phases
- Graphics in Compose / Canvas — https://developer.android.com/develop/ui/compose/graphics/draw/overview
- State and Jetpack Compose — https://developer.android.com/develop/ui/compose/state
- ViewModel with Compose — https://developer.android.com/topic/libraries/architecture/viewmodel
- Material 3 components (Slider, FilterChip, AlertDialog) — https://developer.android.com/develop/ui/compose/components
- Saving media with MediaStore — https://developer.android.com/training/data-storage/shared/media
