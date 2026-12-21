## Turnip Downloader v0.4.0

Una actualización centrada en claridad visual, filtrado rápido y mejor control sobre tus descargas.

### Novedades de interfaz
- Nueva paleta **Esmeralda OLED** y soporte para **tema claro**, manteniendo contraste alto y lectura cómoda.
- Buscador y filtros por tipo de fuente (**Todas**, **Turnip**, **Qualcomm**, **PanVK**) en la pantalla principal.
- Tarjeta de **GPU detectada** más legible con acceso rápido al catálogo compatible.
- Progreso de descarga integrado con estado de verificación de `meta.json` y vista de archivos guardados en `Download/TurnipDownloader/`.
- Localización completa en **Español** e **Inglés** mediante `values/strings.xml` y `values-es/strings.xml`.

### Sin cambios en la filosofía
- 100 % Java 17, sin dependencias nativas ni AndroidX.
- Sin tráfico automático en segundo plano y con caché de 10 minutos por repositorio.
- Validación estricta `ZipCheck` (máx. 512 MB, `meta.json` ≤ 64 KB y verificación de `libraryName`).

### Requisitos y SHA-256
- Android 10 (API 29) o superior.
- Verifica el archivo `app-release.apk.sha256` adjunto a esta release antes de instalar.