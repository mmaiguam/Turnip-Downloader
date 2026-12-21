<p align="center">
  <img src="docs/screenshots/en/banner-readme.png" alt="Turnip Downloader — Vulkan GPU Drivers for Android" width="100%" />
</p>

<h1 align="center">Turnip Downloader</h1>

<p align="center">
  <strong>English</strong> · <a href="README.es.md">Español</a>
</p>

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

## What Makes Turnip Downloader Different

- **Automatic GPU matching:** reads your OpenGL ES renderer name and flags whether each archive targets **Adreno 6xx / 7xx / 8xx** or **Mali / Immortalis**.
- **Pre-publish ZIP validation:** `ZipCheck` confirms every download is a readable archive containing `meta.json` and the referenced `libraryName` before moving it to `Download/TurnipDownloader/`.
- **Zero background requests:** nothing hits the network until you open a source, and nothing downloads until you tap a file. Includes a **10-minute** in-memory cache per source.
- **Minimal pure Java footprint:** Android 10+ (API 29), Java 17, zero native code, no accounts, no GitHub tokens, no trackers.
- **Link & download only:** the app never bundles or loads driver binaries. Each driver remains subject to its upstream repository license.

---

## Built-in Sources (9 Public Repositories)

| Source | Type | GPUs | Notes |
| :--- | :--- | :--- | :--- |
| [Mr. Purple Turnip](https://github.com/MrPurple666/purple-turnip) | Turnip | Adreno 6xx / 7xx / 8xx | Unified Mesa Turnip build with good overall balance. |
| [KIMCHI Turnip](https://github.com/K11MCH1/AdrenoToolsDrivers) | Turnip + Qualcomm | Adreno 6xx / 7xx / 8xx | Broad catalog of Turnip releases and extracted proprietary drivers. |
| [whitebelyash Turnip CI](https://github.com/whitebelyash/freedreno_turnip-CI) | Turnip CI | Adreno 8xx | Experimental test builds (may be unstable). |
| [Weab-chan Freedreno CI](https://github.com/Weab-chan/freedreno_turnip-CI) | Turnip CI | Adreno 6xx / 7xx / 8xx | Biweekly Mesa builds with variants for specific devices. |
| [GameHub Adreno 8xx](https://github.com/crueter/GameHub-8Elite-Drivers) | Qualcomm | Adreno 8xx | Official GameHub packages for Snapdragon 8 Elite. |
| [StevenMXZ](https://github.com/StevenMXZ/Adreno-Tools-Drivers) | Turnip + Qualcomm | Adreno 7xx / 8xx | Recent builds focused mostly on Adreno 8xx. |
| [Balemuni Turnip](https://github.com/Balemuni/Balemunis-Aurora) | Turnip | Adreno 6xx / 7xx / 8xx | Includes a tuned edition for Snapdragon 8 Gen 2. |
| [PanVK for Mali](https://github.com/JimVulkan/mali-panvk) | PanVK | Mali / Immortalis | Mesa PanVK builds for GPUs with the Arm `kbase` kernel driver. |
| [PanVK faux123](https://github.com/faux123/panvk-faux123-driver-rp4pro) | PanVK | Mali / Immortalis | Mali-G57/G77/G610/G710 support and Immortalis-G925 fixes (v1.1.4+). |

---

## Quick Install

1. Download the latest signed APK from the [Releases](https://github.com/mmaiguam/Turnip-Downloader/releases/latest) section.
2. Open the app (Android 10 / API 29 or higher) and check the detected GPU at the top.
3. Choose a source, read the release notes, and tap **Get** on the compatible `.zip`.
4. You'll find the verified file in `Download/TurnipDownloader/`, ready to select in your emulator (Eden or others supporting `adpkg` packages).

---

## Build

Requires **JDK 17** and **Android SDK 36**.

```sh
./gradlew testDebugUnitTest assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

The GitHub Actions workflow (`.github/workflows/build.yml`) automatically runs the JVM tests and builds the APKs on every push or `vX.Y.Z` tag.

### CI Release Signing (Optional)

Define the `KEYSTORE_B64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` secrets. Without them, the tag publishes the unsigned APK as an artifact.

---

## Origin & License

Extracted from [Peanuts Native](https://github.com/igawa6/peanuts-native) (base commit `f96bf82a`). Licensed under **GPL-3.0-or-later** — see [LICENSE](LICENSE) and [NOTICE.md](NOTICE.md).

> **Notice:** Some external repositories redistribute proprietary Qualcomm drivers extracted from other devices. The app only links their public releases; use and licensing of each binary depend on its source repository.
