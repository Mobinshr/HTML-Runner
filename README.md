# HTML Runner

**Current release:** 1.2.8 (versionCode 16).
**Release tag:** `v1.2.8`  
**Release APK:** `app-release.apk`

<p align="center">
  <img src="docs/images/html-runner-banner.jpg" alt="HTML Runner promotional banner" width="100%">
</p>

<p align="center">
  <strong>Run your local HTML files on Android.</strong><br>
  A lightweight, immersive Android WebView runtime that runs local web projects edge-to-edge.
</p>

<p align="center">
  <a href="https://github.com/Mobinshr/HTML-Runner/actions/workflows/build.yml">
    <img src="https://github.com/Mobinshr/HTML-Runner/actions/workflows/build.yml/badge.svg" alt="Build APK">
  </a>
  <a href="https://github.com/Mobinshr/HTML-Runner/releases">
    <img src="https://img.shields.io/github/v/release/Mobinshr/HTML-Runner?display_name=tag" alt="Latest release">
  </a>
  <img src="https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/license-not_specified-lightgrey" alt="License not specified">
</p>

---

## 📱 About

**HTML Runner** is an Android application for opening local HTML files and web projects inside a full-screen WebView.

## 🎨 App icon

- Blue globe, white play symbol, and HTML5 badge launcher artwork.

## ✨ Features

- 🖥️ Full-screen, edge-to-edge web execution with no in-app toolbar or preview chrome.
- 📂 Open a complete web project folder or a standalone HTML file using Android's system picker.
- 🌐 Display HTML pages using Android WebView.
- ⚡ JavaScript, DOM storage, local project assets, HTML file inputs, and full-screen media support.
- 📍 Geolocation support for the local project origin after Android permission is granted.
- 📦 Download the signed release APK from GitHub Releases.
- 🤖 Automatically build an APK with GitHub Actions whenever relevant app or build files change, or when the workflow is started manually.
- 🚀 Publish successful builds to GitHub Releases.

## ⬇️ Download

**[Download the latest APK from GitHub Releases](https://github.com/Mobinshr/HTML-Runner/releases/latest)**

1. Open the Releases page using the link above.
2. Download `app-release.apk` from the latest release.

Each release contains exactly one installable APK. The release tag identifies the app version, and `app-release.apk` is the canonical file used by the in-app updater.
3. Open the downloaded APK on your Android device and follow the installation prompts.
4. If Android asks for permission to install apps from that source, allow it for your browser or file manager, then retry.

> The release APK is signed with the project's permanent signing key.

## 🧪 Automated quality checks

GitHub Actions runs JVM unit tests before signing or publishing the APK. The tests cover the project-resource path segment validator, including empty segments, dot segments, parent traversal, slash and backslash separators, and valid nested asset names.

The Android WebView, Storage Access Framework providers, and full-screen behavior still require manual device testing.

## ⚛️ React and Vite projects

HTML Runner uses Android WebView; it does not bundle Node.js, npm, or a development server. To run a React/Vite project, build it first on a computer or build environment (`npm install` then `npm run build`). You can select either the project root or its generated `dist/` folder: when the root contains a source `index.html`, HTML Runner automatically checks for a built `dist/index.html` or `build/index.html` and serves that output folder. If no built output is found, it falls back to the selected root. In Vite projects, use a relative base such as `base: './'` when the deployment folder may be hosted under a local origin. Opening the source `src/` folder or raw `.jsx`/`.tsx` files is not supported as a build step.

A small React/Vite smoke-test project and its build workflow are available in `samples/react-vite-smoke-test/` and `.github/workflows/build-react-vite-sample.yml`.

## 🧭 How to use

1. Install and open **HTML Runner**.
2. On first launch, choose the project folder containing `index.html` in Android's system picker. The last selected folder is restored automatically on later launches.
3. To open a standalone HTML file, use Android's **Open with / Share** action. On the empty screen, a short tap opens the folder picker and a long press opens the HTML file picker.
4. Web content occupies the full screen; there are no in-app toolbars or controls.

## 🛠️ Build from source

This project uses **Gradle** and **Android Gradle Plugin 8.5.2**.

### Requirements

- JDK 17
- Gradle 8.7 (the GitHub Actions workflow installs it automatically)
- Android SDK / Android build tools available in your build environment

### Build a debug APK

From the project root, run:

```bash
gradle assembleDebug
```

The APK is generated at:

```
app/build/outputs/apk/debug/app-debug.apk
```

### Build a signed release APK

The release build requires the signing environment variables used by GitHub Actions:

- `ANDROID_KEYSTORE_PATH`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

Then run:

```bash
gradle assembleRelease
```

The APK is generated at:

```
app/build/outputs/apk/release/app-release.apk
```

## ⚙️ Automatic builds

The workflow is located at [`.github/workflows/build.yml`](.github/workflows/build.yml).

- Relevant app and build-file changes pushed to `main` trigger an APK build.
- You can also start a build manually from the **Actions** tab.
- The generated signed APK is uploaded as an Actions artifact.
- Successful builds are published to GitHub Releases using a versioned tag.

Useful links:

- [Build history](https://github.com/Mobinshr/HTML-Runner/actions)
- [Latest APK release](https://github.com/Mobinshr/HTML-Runner/releases/latest)
- [All releases](https://github.com/Mobinshr/HTML-Runner/releases)

## 📁 Project structure

```text
.
├── app/
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/...
├── .github/
│   └── workflows/
│       └── build.yml
├── build.gradle
├── gradle.properties
└── settings.gradle
```

## 🤝 Contributing

Suggestions, bug reports, and improvements are welcome. Please open an issue before submitting major changes.

---

<p align="center">
  Made with ❤️ by <a href="https://github.com/Mobinshr">Mobinshr</a>
</p>


## Performance and safety notes (1.2.7)

- Selecting a Vite or Create React App project root now auto-detects `dist/` or `build/` output when the root entry is a source module.
- Project assets are resolved relative to the detected output folder; nested single-page-app routes continue to fall back to that folder's `index.html`.


- Opening a standalone HTML document is performed on a background executor, not on the UI thread.
- Standalone HTML files are limited to 5 MB to avoid excessive memory use on lower-memory devices.
- SAF directory lookups are cached for the active project and cleared when the project changes.
- Release builds enable R8 code shrinking and resource shrinking.
