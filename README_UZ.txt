# Mening Launcher — Android APK build

## Build with GitHub Actions
1. Create a GitHub repository.
2. Upload the contents of this folder (the `MeningLauncher` folder and `.github` folder) to the repository root.
3. Open the repository's **Actions** tab.
4. Select **Build Android APK** and press **Run workflow** (or push to `main`).
5. When the run finishes, open it and download the `MeningLauncher-debug-apk` artifact.
6. Extract the artifact ZIP; install the `.apk` on your Android phone.

## Requirements
- Android 10 (API 29) or newer.
- This workflow builds a debug APK. It is suitable for testing and personal installation.

## Notes
The project source is in `MeningLauncher/`. The workflow is placed at the required
`.github/workflows/build.yml` path so GitHub Actions can detect it.
