## Turnip Downloader v0.5.1

### Ajustes visuales finales (sobre v0.5.0)
- **Tarjeta de GPU con foto real**: el fondo vectorial se sustituye por `drawable-nodpi/gpu_card_bg.jpg` (chip/circuitos en primer plano) dentro del `FrameLayout` con esquinas de 16dp (`clipToOutline`), fondo `#0B1711` y borde `#1E3B2A` en oscuro (`#E5F2EA`/`#C2DEC9` en tema claro), `CENTER_CROP` con alpha 0,30/0,14 según tema y un `GradientDrawable` izquierda→derecha (`#F009150F → #D80B1711 → #8C0B1711`) para que el texto quede nítido a la izquierda y el chip se asome suave a la derecha.
- **Cabecera de Fuentes sin versión**: se quita el texto fijo de versión junto a «Drivers Vulkan»; queda icono + título, como en la captura actualizada.
- **Capturas del repo**: `banner-readme.png` y `01-fuentes-gpu.png` actualizadas (ya sin «v0.3.0»); `02`, `03` y `04` no cambian.

### Sin cambios de fondo
- 100 % Java 17, sin dependencias nativas ni AndroidX; validación `ZipCheck`, descarga a `Download/TurnipDownloader/` y caché de 10 minutos intactos.
- **Requisitos:** Android 10 (API 29) o superior. Verifica `app-release.apk.sha256` antes de instalar.
