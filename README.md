# Loupe

Magnifying glass app with selectable zoom levels (`1.5x`, `2x`, `3x`, `4x`) and a movable glass pill lens (90% of the screen width) that minimises to a circle in the corner:

- **`android/` (Kotlin):** System-wide draggable floating lens over any app using `SYSTEM_ALERT_WINDOW` + `MediaProjection` foreground service, with **Live Offset Loupe** (default) and **Direct** snapshot modes.
- **`ios/` (SwiftUI):** In-app photo/screenshot loupe and live camera loupe with zoom presets, freeze-frame and torch (since iOS restricts third-party system-wide overlays), plus a quick guide to built-in iOS Window Zoom.

## Android (`android/`)

### Features
- Requests overlay permission (`SYSTEM_ALERT_WINDOW`) and screen capture consent (`MediaProjection`).
- Runs `MagnifierService` as a `mediaProjection` foreground service.
- **Live Offset Loupe mode (`Live`, default):** drag the aim ring or the pill; the ring surrounds the magnified area (so it never appears inside the lens) and the pill floats above it (below it near the top edge). Frames stream at up to ~30 fps.
- **Direct mode (`Direct`):** hides the ring; drag the pill to pan the magnified point. Lifting your finger or tapping `↻` briefly hides the lens to grab a fresh snapshot.
- The pill's `–` button minimises it to a floating app-icon circle and pauses capture; drag the circle anywhere, tap it to restore the lens.
- Floating control bar to toggle `Live` / `Direct`, switch zoom (`1.5x`, `2x`, `3x`, `4x`), manually refresh in `Direct` mode, and close the overlay.

### Notes
- Build from the CLI with the bundled Gradle wrapper: `cd android && ./gradlew assembleDebug --no-daemon` (Android SDK 36+; set `sdk.dir` in `android/local.properties`). The debug APK lands at `android/app/build/outputs/apk/debug/app-debug.apk`.

## iOS (`ios/`)

### Features
- **Photos tab:** pick any screenshot or image from Photos (`PhotosPicker`), drag the pill lens over it (it reaches both image edges), minimise it to a corner circle, and switch zoom between `1.5x`, `2x`, `3x`, and `4x`.
- **Camera tab:** live back-camera preview (`AVFoundation`) with the same `1.5x`/`2x`/`3x`/`4x` zoom presets, a freeze-frame toggle, and a torch toggle.
- Built-in hint card pointing to **Settings → Accessibility → Zoom → Zoom Region: Window Zoom** for OS-wide magnification over other iOS apps.

### Notes
- Create a new SwiftUI App target in Xcode (iOS 16+) and drop the files from `ios/Loupe/` into it.
- Add `NSCameraUsageDescription` to the target's Info.plist (e.g. "Loupe uses the camera as a live magnifier.") for the Camera tab.

## License

[MIT](LICENSE)
