# NOVA VECTOR

**A Professional Mobile Vector Design Studio**  
Created & Published by Samarth Chougule

NOVA VECTOR is a native Android vector-drawing starter editor using Java. This refreshed build applies the supplied white, yellow and gold visual identity and uses the supplied artwork as the launcher icon.

## Android configuration

- Package: `com.nova.vector`
- Language: Java
- Minimum Android: 6.0 (API 23)
- Compile SDK: 35
- Target SDK: 35
- Android Gradle Plugin: 8.7.3
- Gradle: 8.9
- JDK: 17

## Included working editor functions

- White artboard on a warm light workspace with subtle grid
- Selection and drag-move of objects
- Rectangle and ellipse drawing
- Freehand pen and straight-line drawing
- Eraser by selecting/tapping an object
- Undo and redo history
- Zoom controls
- Fill color presets and stroke-width setting
- Duplicate and delete selected objects
- Object list / layer-selection dialog
- Clear artboard with confirmation
- PNG export and SVG vector export through Android's Save dialog
- Supplied square artwork used as the launcher icon

## Build on GitHub using a phone

1. Create a GitHub repository.
2. Extract this ZIP and upload the project while preserving its folder paths if your GitHub upload interface supports it.
3. Ensure `.github/workflows/build-apk.yml` is committed at that exact path.
4. If you upload Java files individually into the repository root, the workflow moves the Java files and manifest into the Android module and creates the module Gradle file. The project ZIP itself already contains the normal Android folder structure.
5. Open **Actions**, select **NOVA VECTOR - Android APK Build**, and run the workflow. A push to `main` or `master` also starts a build.
6. Download `NOVA-VECTOR-APK` from the completed workflow run's **Artifacts** section.

## Important implementation note

This release is a working drawing-editor foundation, not a claim that every advanced feature in the larger product specification is complete. Advanced Bezier node editing, professional brush families, typography/font management, image import/cropping, multi-artboard documents, full layer compositing, gradient/effect engines, and native editable project serialization are not implemented in this release. Build success must be confirmed by GitHub Actions; this environment did not have an Android SDK/Gradle installation available to run a local APK build.
