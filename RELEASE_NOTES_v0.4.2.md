## Turnip Downloader v0.4.2

### Tarjetas de release como en la captura de GitHub
- La pantalla de releases ahora sigue el diseño de `docs/screenshots/02-releases-compatibilidad.png`: título de la release con **Notas** a la derecha en la misma fila, línea de fecha y divisor.
- **Una sola plantilla** para releases de 1 o varios archivos. Cada archivo muestra su nombre en monoespaciada y el tamaño/GPU a la izquierda, el botón **Descargar** a la derecha y el veredicto debajo a ancho completo (`✓ Compatible…` o insignia `▲` si no es para tu GPU), sin apretar ni partir el texto.
- Las releases de un solo archivo ahora también enseñan el nombre del archivo; la cabecera pasa a ser `fecha · 1 archivo`.

### Sin cambios de fondo
- 100 % Java 17, sin dependencias nativas ni AndroidX.
- La descarga sigue yendo a `Download/TurnipDownloader/` vía MediaStore, con la validación `ZipCheck` intacta y caché de 10 minutos por repositorio.
- **Requisitos:** Android 10 (API 29) o superior. Verifica `app-release.apk.sha256` antes de instalar.
