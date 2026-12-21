## Turnip Downloader v0.5.0

Iguala las tres pantallas principales a las capturas de `docs/screenshots/` (01 Fuentes/GPU, 02 Releases y 03 Verificación ZipCheck).

### Fuentes (01)
- Cabecera en una fila: icono de la app (34 dp) + **Drivers Vulkan** a la izquierda y `v0.5.0` en monoespaciada tenue a la derecha. Sin título grande ni párrafo introductorio.
- Tarjeta de GPU con fondo de circuitos geométricos sutiles y degradado oscuro a la izquierda («GPU detectada en este teléfono»).
- Sin la cabecera «Fuentes públicas / N» ni el texto de ayuda: se ven 4–5 fuentes sin hacer scroll.
- Cada fuente: **descripción en 1 línea** con elipsis y etiqueta corta de familias GPU debajo («Unificado · Estable · Adreno 6xx, 7xx y 8xx») en verde si coincide con tu familia GPU, o en gris si no.

### Releases (02)
- Botón de descarga más corto: **Bajar** (ES) / **Get** (EN), para dejar aire al nombre del archivo.
- Subtítulo de la fuente en monoespaciada: `owner/repo · 10 min`.

### Descargas (03)
- «✓ Verificado con ZipCheck (meta.json válido)» justo encima del recuadro `meta.json`.
- Recuadro con encabezado `meta.json` en verde, filas monoespaciadas alineadas (`libraryName`, `driverVersion`) y `sha256:` con el **hash SHA-256 real del zip** truncado a 16 caracteres + `…`.
- Debajo: «Listo para el selector de drivers de tu emulador.»

### Sin cambios de fondo
- 100 % Java 17, sin dependencias nativas ni AndroidX; validación `ZipCheck`, descarga a `Download/TurnipDownloader/` y caché de 10 minutos intactos.
- **Requisitos:** Android 10 (API 29) o superior. Verifica `app-release.apk.sha256` antes de instalar.
