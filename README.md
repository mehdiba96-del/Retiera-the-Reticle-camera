# Retiera — The Reticle Camera (`v1.0`)

An offline-first, general-purpose Android camera app built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **CameraX**. Retiera helps you recreate the exact angle, distance, and framing of any reference photo — completely offline, with zero heavy OpenCV dependencies.

## What You Can Use It For
- **Travel & Poses**: Save a Pinterest shot (for example, a classic **Leaning Tower of Pisa** pose), load it as a frosted edge outline or translucent ghost overlay in Retiera, and line up the exact same angle, pose, and framing on the spot.
- **Products**: Keep consistent framing and scale across catalog or storefront shots.
- **Before & After**: Capture renovations, repairs, styling, or craft transformations from the identical viewpoint.
- **Progress**: Track plants, fitness milestones, or ongoing projects over time.
- **Custom**: Any everyday repeat shot where angle and alignment matter.

> The overlay guide and 3x3 grid are strictly **visual-only** on the viewfinder and are **never** baked into the saved photo in `Pictures/Retiera`.

## Key Features (`v1.0`)
- Live CameraX viewfinder with aspect ratio presets (`4:5`, `9:16`, `1:1`, `3:4`)
- Tap-to-focus + **AE/AF Lock** toggle, exposure compensation slider, pinch & quick zoom, flash toggle, 3s countdown timer, and 3x3 rule-of-thirds grid
- Dual reference overlay engine: **Ghost Photo** and **Frosted Edge Outline** (pure Kotlin Sobel edge detector running on `Dispatchers.Default`)
- Opacity slider (`10%–70%`) and edge line colors (`White`, `Green`, `Orange`, `Black`)
- Named reference profiles saved locally in `filesDir` with captured device `Pitch/Roll` angle via `SensorManager` and a live tilt-match indicator
- Full-resolution captures saved cleanly via `MediaStore` (`Pictures/Retiera`, `IS_PENDING` safe)
- Bilingual **English / Persian** UI switcher (`interface AppStrings` with getter-only objects)
- Offline crash log recorder (`filesDir/last_crash.txt`) with Copy / Clear inside Settings

## GitHub Web Upload Reminder
When uploading files through the **GitHub Web UI**, be careful to keep the two Gradle files separate:
- Upload the **root** `build.gradle.kts` (contains `apply false` and explicit plugin versions) to the **repository root**.
- Upload the **module** `app/build.gradle.kts` (contains `android { ... }` and `dependencies { ... }`) inside the **`app/`** folder.
- Keep `app/retiera-debug.jks` (`retiera_debug` alias) in place across future versions so Android supports in-place updates.

## Building with GitHub Actions
Push a tag like `v1.0` to trigger `.github/workflows/build.yml` and automatically attach `Retiera-v1.0.apk` to a GitHub Release. You can also run the workflow manually via **Actions → Build Retiera APK → Run workflow**.
