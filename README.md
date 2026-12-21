**English** · [Español](README.es.md)

<p align="center">
  <img src="docs/screenshots/en/banner-readme.png" alt="Turnip Downloader — Vulkan GPU Drivers for Android" width="100%" />
</p>

<h1 align="center">Turnip Downloader</h1>

<p align="center">
  <strong>Download and validate Vulkan GPU drivers (Turnip, Qualcomm & PanVK) straight from GitHub.</strong><br/>
  Detects your phone's GPU, highlights compatible packages, and saves ready-to-use <code>.zip</code> files for your emulator.
</p>

<p align="center">
  <a href="https://github.com/mmaiguam/Turnip-Downloader/releases/latest">
    <img src="https://img.shields.io/github/v/release/mmaiguam/Turnip-Downloader?style=flat-square&color=14532D" alt="Latest release" />
  </a>
  <img src="https://img.shields.io/badge/Android-10%2B%20(API%2029)-1E293B?style=flat-square" alt="Android 10+" />
  <img src="https://img.shields.io/badge/Java-17%20no%20NDK-1E293B?style=flat-square" alt="Java 17" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-GPL--3.0--or--later-14532D?style=flat-square" alt="GPL-3.0 License" />
  </a>
</p>

---

## Screenshots

| Sources & GPU | Releases & Matching | ZIP Validation | Theme & Settings |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/en/01-fuentes-gpu.png" width="210" alt="GPU detection and 9 curated sources" /> | <img src="docs/screenshots/en/02-releases-compatibilidad.png" width="210" alt="Releases with GPU compatibility verdict" /> | <img src="docs/screenshots/en/03-validacion-zip.png" width="210" alt="Automatic meta.json validation" /> | <img src="docs/screenshots/en/04-ajustes-bilingue.png" width="210" alt="OLED theme, cache and GPL-3.0 notice" /> |

---

## Highlights

- **Automatic GPU matching:** reads your OpenGL ES renderer name and flags whether each archive targets **Adreno 6xx / 7xx / 8xx** or **Mali / Immortalis**.
- **Pre-publish ZIP validation:** `ZipCheck` confirms every download is a readable archive containing `meta.json` and the referenced `libraryName` before moving it to `Download/TurnipDownloader/`.
- **Zero background requests:** nothing hits the network until you open a source, and nothing downloads until you tap a file. Includes a **10-minute** in-memory cache per source.
- **Minimal pure Java footprint:** Android 10+ (API 29), Java 17, zero native code, no accounts, no GitHub tokens, no trackers.
- **Link & download only:** the app never bundles or loads driver binaries. Each driver remains subject to its upstream repository license.

---

## Built-in Sources (9 Public Repositories)

MrPurple666/purple-turnip · K11MCH1/AdrenoToolsDrivers · whitebelyash/freedreno_turnip-CI · Weab-chan/freedreno_turnip-CI · crueter/GameHub-8Elite-Drivers · StevenMXZ/Adreno-Tools-Drivers · Balemuni/Balemunis-Aurora · JimVulkan/mali-panvk · faux123/panvk-faux123-driver-rp4pro

---

## Build

Requires **JDK 17** and **Android SDK 36**.

```sh
./gradlew testDebugUnitTest assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

See `.github/workflows/build.yml` for automated JVM tests and signed release builds.

## Origin & License

Extracted from [Peanuts Native](https://github.com/igawa6/peanuts-native) (base commit `f96bf82a`). Licensed under **GPL-3.0-or-later** — see [LICENSE](LICENSE) and [NOTICE.md](NOTICE.md).