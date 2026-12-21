# Turnip Downloader

App Android independiente (Java, sin código nativo) para descargar drivers GPU Vulkan
(Turnip y afines) desde las mismas fuentes públicas que usa **Peanuts Native**:
lista las releases de GitHub, marca qué `.zip` es para la GPU de tu teléfono
(Adreno 6xx/7xx/8xx o Mali/Immortalis), lo descarga y lo deja en
`Download/TurnipDownloader/`, listo para instalar desde el selector de drivers
de tu emulador.

- Nada se descarga de la red hasta que tocas una fuente; nada se baja hasta que tocas un archivo.
- Cada descarga se valida antes de publicarla: es un zip con `meta.json` cuyo
  `libraryName` existe dentro del zip (el formato que usan Eden y otros emuladores).
- La app **no empaqueta ni carga** ningún driver: solo enlaza y descarga. Las licencias
  de cada driver son las de su repositorio de origen.

## Fuentes (las mismas 9 de Peanuts)

MrPurple666/purple-turnip · K11MCH1/AdrenoToolsDrivers · whitebelyash/freedreno_turnip-CI ·
Weab-chan/freedreno_turnip-CI · crueter/GameHub-8Elite-Drivers · StevenMXZ/Adreno-Tools-Drivers ·
Balemuni/Balemunis-Aurora · JimVulkan/mali-panvk · faux123/panvk-faux123-driver-rp4pro

## Compilación (GitHub Actions)

Este repo se compila en GitHub Actions (`.github/workflows/build.yml`), en un runner
Ubuntu con JDK 17 y Android SDK 36:

- `push` / PR / manual → tests JVM + APK debug como artifact del run.
- Tag `vX.Y.Z` → APK release firmado (si están los secrets de firma) publicado como
  Release de GitHub con su SHA-256.

En local, con JDK 17 y el SDK de Android 36 instalados, el equivalente es:

```sh
./gradlew testDebugUnitTest assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk
```

Requisitos de la app: Android 10 (API 29) o superior, y red para leer GitHub y descargar.
Sin cuenta ni token: las lecturas anónimas de GitHub tienen límite por hora; la app lo
cachea 10 minutos por fuente y avisa si se alcanza.

## Firma release (opcional)

Secrets del repo: `KEYSTORE_B64` (el `.jks` en base64), `KEYSTORE_PASSWORD`,
`KEY_ALIAS`, `KEY_PASSWORD`. Sin ellos, el job de tag sube el APK release sin firmar
como artifact (no instalable) y avisa. El keystore nunca va al repo.

## Origen y licencia

Extraído de [Peanuts Native](https://github.com/igawa6/peanuts-native) (commit base
`f96bf82a465bbf9f93af7d937a2ceaf6753ae175`), bajo GPL-3.0-or-later: ver `LICENSE`
y `NOTICE.md`. La app fue escrita desde cero a partir de ese código; los drivers
descargados no forman parte de ella.
