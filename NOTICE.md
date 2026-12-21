# Notice

Turnip Downloader is a standalone extraction of the GPU-driver download feature of
[Peanuts Native](https://github.com/igawa6/peanuts-native)
(`igawa6/peanuts-native`, base commit `f96bf82a465bbf9f93af7d937a2ceaf6753ae175`),
written for this repository under the GNU General Public License v3.0 or later
(`LICENSE`).

Portions ported from Peanuts Native (package names changed; logic kept):

| Here | There |
|---|---|
| `DriverMatch.java` | `android/app/src/main/java/dev/peanuts/ui/DriverMatch.java` |
| `Sources.java` | `DriverFetch.REPOS` in `dev/nxnative/android/DriverFetch.java`, and the `ABOUT` notes in `dev/peanuts/ui/DriverActivity.java` |
| `GitHubReleases.java` | `DriverActivity.releases()` / `open()` and `DriverFetch.why()` |
| `Downloader.java` | the download half of `DriverActivity.download()` / `DriverFetch.fetch()` |
| `ZipCheck.java` | the validation half of `dev/nxnative/android/DriverZip.java` |
| `Streams.java` | `dev/nxnative/android/Streams.java` (loop only) |
| `GpuProbe.java` | `dev/nxnative/android/GpuGl.java` plus `Readiness.gpuName`, stripped of the launcher's preferences |
| `DriverMatchTest.java`, `ZipCheckTest.java` | `DriverMatchJvmTest.java` and `DriverZipJvmTest.java`, adapted to JUnit |

Not ported: Peanuts' driver loading (`dm/gfx/vk_android/vka_driver.c`, libadrenotools),
its per-game driver settings, its `PUi`/`Sheet` UI framework, and the reflection bridge
(`DriverPort`). The two Activities and the Actions workflow are new.

Driver binaries are never part of this repository or its APK. The app downloads zips
published by the repositories in `Sources.REPOS`; each driver's own licence applies to
what it publishes. Some of those repositories republish Qualcomm drivers taken from
other devices: downloading them is the user's responsibility, and this app only links
to releases its sources publish.
