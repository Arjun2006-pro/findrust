# OBSIDIAN — RustBrowser

> A minimalist, monochrome Android browser with a native Rust core.

[![Build Android APK](https://github.com/Arjun2006-pro/findrust/actions/workflows/build.yml/badge.svg)](https://github.com/Arjun2006-pro/findrust/actions/workflows/build.yml)

OBSIDIAN combines Rust-based address and search processing with Android's system WebView and a Java interface. Its AMOLED-black design uses grayscale controls, rounded panels and minimal visual clutter.

## Features

- Address bar with URL detection and DuckDuckGo search.
- Back, forward, reload and page loading indicator.
- Multiple tabs with a tab manager, tab switching and closing.
- Custom homepage and dedicated Home button.
- Persistent browser settings, JavaScript toggle and adjustable text size (50–150%).
- HTTPS-first navigation and automatic HTTP upgrades.
- Third-party cookie blocking and restricted camera, microphone, location and local file access.
- WebView Safe Browsing and default certificate validation.
- Privacy & Security information panel.

## Download and install

1. Open [GitHub Actions](https://github.com/Arjun2006-pro/findrust/actions).
2. Select a successful **Build Android APK** run.
3. Download the **apk** artifact and extract its ZIP archive.
4. Install the APK on a compatible Android device.

The current build targets ARM64 (arm64-v8a) devices running Android 8.0 (API 26) or newer. Artifacts are debug APKs, not Play Store releases. Availability depends on a successful workflow run.

## Architecture

| Component | Technology |
| --- | --- |
| Native core | Rust, JNI |
| Browser engine | Android system WebView |
| Android interface | Java |
| Build system | Gradle 8.13, Android Gradle Plugin 8.13.0 |
| Android SDK | compileSdk 36, targetSdk 34 |
| CI | GitHub Actions |

GeckoView is no longer used. This is not a pure-Rust rendering engine.

## Build from source

Install JDK 17, Gradle 8.13, Android SDK 36, Android NDK 27.2.12479018, Rust and cargo-ndk. Configure ANDROID_HOME and ANDROID_NDK_HOME, then run:

```sh
rustup target add aarch64-linux-android
cargo install cargo-ndk --locked
cargo test
cargo ndk -t arm64-v8a -o app/src/main/jniLibs build --release
gradle :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/`.

## Current limitations

- Incognito mode and dedicated tracker filtering are not implemented.
- Firefox extensions are not supported by the WebView implementation.
- Multiple tabs are not restored across app restarts.
- HTTP-only websites may not load.
- Privacy protections do not provide anonymity from websites, network providers or device administrators.
- The latest changes require successful CI compilation and on-device testing.

## Project

[Source code](https://github.com/Arjun2006-pro/findrust) · [Builds](https://github.com/Arjun2006-pro/findrust/actions) · [Issues](https://github.com/Arjun2006-pro/findrust/issues)
