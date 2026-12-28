# FurryBootsCar

A small 3D Android stomp game prototype. You control a giant furry creature wearing bright rubber boots and crush abandoned cars scattered around a simple outdoor map.

## Controls
- Touch and drag on the left half of the screen to move.
- Tap the right half or the orange **ТОП!** button to stomp a nearby car.
- Get close to a car before stomping it.

## Build APK using GitHub only
Every push to `main` starts the GitHub Actions workflow. You can also start it manually from **Actions → Build FurryBootsCar APK → Run workflow**.

When the workflow finishes, open its run page and download the artifact named **FurryBootsCar-debug-apk**. Extract the ZIP to get the APK, then install it on your Android device (you may need to allow installation from your browser/files app).

## Prototype notes
- Native Android app using Java and OpenGL ES 2.0.
- No Unity, Godot, external 3D assets, or local build tools required.
- Current build is a playable block-model prototype. More detailed furry character art, improved vehicle deformation, sound, and expanded maps can be added in later versions.
