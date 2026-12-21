<p align="center">
  <img src="docs/screenshots/es/banner-readme.png" alt="Turnip Downloader — Drivers Vulkan para Android" width="100%" />
</p>

<h1 align="center">Turnip Downloader</h1>

<p align="center">
  <a href="README.md">English</a> · <strong>Español</strong>
</p>

<p align="center">
  <strong>Descarga y valida drivers GPU Vulkan (Turnip, Qualcomm y PanVK) directamente desde GitHub.</strong><br/>
  Detecta tu GPU, filtra los paquetes compatibles y guarda cada <code>.zip</code> listo para tu emulador.
</p>

<p align="center">
  <a href="https://github.com/mmaiguam/Turnip-Downloader/releases/latest">
    <img src="https://img.shields.io/github/v/release/mmaiguam/Turnip-Downloader?style=flat-square&color=14532D" alt="Última versión" />
  </a>
  <img src="https://img.shields.io/badge/Android-10%2B%20(API%2029)-1E293B?style=flat-square" alt="Android 10+" />
  <img src="https://img.shields.io/badge/Java-17%20sin%20NDK-1E293B?style=flat-square" alt="Java 17" />
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/Licencia-GPL--3.0--or--later-14532D?style=flat-square" alt="Licencia GPL-3.0" />
  </a>
</p>

---

## Capturas

| Fuentes y GPU | Releases y compatibilidad | Validación de ZIP | Ajustes y tema |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/es/01-fuentes-gpu.png" width="210" alt="Detección de GPU y las 9 fuentes" /> | <img src="docs/screenshots/es/02-releases-compatibilidad.png" width="210" alt="Lista de releases con compatibilidad por GPU" /> | <img src="docs/screenshots/es/03-validacion-zip.png" width="210" alt="Descarga y validación automática de meta.json" /> | <img src="docs/screenshots/es/04-ajustes-bilingue.png" width="210" alt="Tema OLED, caché y licencia" /> |

---

## Qué hace diferente a Turnip Downloader

- **Detección automática de GPU:** lee el nombre reportado por OpenGL ES y resalta qué paquetes coinciden con tu familia (**Adreno 6xx / 7xx / 8xx** o **Mali / Immortalis**).
- **Verificación real antes de guardar:** cada descarga pasa por `ZipCheck` antes de publicarse en `Download/TurnipDownloader/` (comprueba que sea un ZIP íntegro, contenga `meta.json` y que el archivo indicado en `libraryName` exista dentro).
- **Cero tráfico innecesario:** no consulta la red al abrir la app ni descarga nada sin que pulses un archivo. Caché en memoria de **10 minutos** por fuente para cuidar el límite de la API anónima de GitHub.
- **Ligera y auditable:** escrita 100 % en **Java 17**, sin código nativo, sin librerías pesadas, sin rastreadores y sin requerir cuenta ni token de GitHub.
- **Solo enlaza y descarga:** no empaqueta ni carga binarios de drivers. Cada paquete conserva la licencia de su repositorio de origen.

---

## Fuentes integradas (9 repositorios públicos)

| Fuente | Tipo | GPUs | Notas |
| :--- | :--- | :--- | :--- |
| [Mr. Purple Turnip](https://github.com/MrPurple666/purple-turnip) | Turnip | Adreno 6xx / 7xx / 8xx | Compilación unificada de Mesa Turnip con buen equilibrio general. |
| [KIMCHI Turnip](https://github.com/K11MCH1/AdrenoToolsDrivers) | Turnip + Qualcomm | Adreno 6xx / 7xx / 8xx | Catálogo amplio de Turnip y drivers propietarios extraídos. |
| [whitebelyash Turnip CI](https://github.com/whitebelyash/freedreno_turnip-CI) | Turnip CI | Adreno 8xx | Compilaciones experimentales de pruebas (pueden ser inestables). |
| [Weab-chan Freedreno CI](https://github.com/Weab-chan/freedreno_turnip-CI) | Turnip CI | Adreno 6xx / 7xx / 8xx | Compilación quincenal desde Mesa con variantes para dispositivos concretos. |
| [GameHub Adreno 8xx](https://github.com/crueter/GameHub-8Elite-Drivers) | Qualcomm | Adreno 8xx | Paquetes oficiales de GameHub para Snapdragon 8 Elite. |
| [StevenMXZ](https://github.com/StevenMXZ/Adreno-Tools-Drivers) | Turnip + Qualcomm | Adreno 7xx / 8xx | Builds recientes enfocadas mayoritariamente en Adreno 8xx. |
| [Balemuni Turnip](https://github.com/Balemuni/Balemunis-Aurora) | Turnip | Adreno 6xx / 7xx / 8xx | Incluye una edición ajustada para Snapdragon 8 Gen 2. |
| [PanVK for Mali](https://github.com/JimVulkan/mali-panvk) | PanVK | Mali / Immortalis | Builds de Mesa PanVK para GPUs con driver de kernel Arm `kbase`. |
| [PanVK faux123](https://github.com/faux123/panvk-faux123-driver-rp4pro) | PanVK | Mali / Immortalis | Soporte Mali-G57/G77/G610/G710 y correcciones para Immortalis-G925 (v1.1.4+). |

---

## Instalación rápida

1. Descarga el último APK firmado desde la sección de [Releases](https://github.com/mmaiguam/Turnip-Downloader/releases/latest).
2. Abre la app (Android 10 / API 29 o superior) y comprueba la GPU detectada en la parte superior.
3. Elige una fuente, revisa las notas de la release y pulsa **Bajar** en el `.zip` compatible.
4. Encontrarás el archivo verificado en `Download/TurnipDownloader/`, listo para seleccionarlo en tu emulador (Eden u otros compatibles con paquetes `adpkg`).

---

## Compilación

Requiere **JDK 17** y **Android SDK 36**.

```sh
./gradlew testDebugUnitTest assembleDebug
# APK generado en: app/build/outputs/apk/debug/app-debug.apk
```

El flujo de GitHub Actions (`.github/workflows/build.yml`) ejecuta automáticamente las pruebas JVM y genera los APK en cada push o tag `vX.Y.Z`.

### Firma de release en CI (opcional)

Define los secrets `KEYSTORE_B64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` y `KEY_PASSWORD`. Sin ellos, el tag publica el APK sin firmar como artefacto.

---

## Origen y licencia

Extraído de [Peanuts Native](https://github.com/igawa6/peanuts-native) (commit base `f96bf82a`). Publicado bajo licencia **GPL-3.0-or-later** — consulta [LICENSE](LICENSE) y [NOTICE.md](NOTICE.md).

> **Aviso:** Algunos repositorios externos redistribuyen drivers propietarios de Qualcomm extraídos de otros dispositivos. La app únicamente enlaza sus releases públicas; el uso y la licencia de cada binario dependen de su fuente de origen.
