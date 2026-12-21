## Turnip Downloader v0.5.2

### Tarjeta de GPU compacta
- En v0.5.1 la tarjeta de GPU (`gpu_card_bg.jpg`) salía demasiado alta: el `FrameLayout` en `WRAP_CONTENT` se estiraba al alto intrínseco de la foto.
- Ahora la tarjeta tiene **altura fija de 114dp** (`MATCH_PARENT × 114dp` con margen superior de 14dp), y el cuerpo de texto va centrado verticalmente (`Gravity.CENTER_VERTICAL`) con padding de 16dp horizontal / 12dp vertical. La foto se recorta con `CENTER_CROP` a esa altura y el gradiente sigue ocultando el lado izquierdo.

### Sin cambios de fondo
- 100 % Java 17, sin dependencias nativas ni AndroidX; validación `ZipCheck`, descarga a `Download/TurnipDownloader/` y caché de 10 minutos intactos.
- **Requisitos:** Android 10 (API 29) o superior. Verifica `app-release.apk.sha256` antes de instalar.
