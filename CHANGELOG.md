# Changelog

Historial breve de versiones de Turnip Downloader. Las notas detalladas de cada
release vivieron en `RELEASE_NOTES_v<versión>.md` hasta v0.5.2; desde esta
limpieza quedan consolidadas aquí.

## 0.5.3
- Fondo de la tarjeta GPU optimizado: `gpu_card_bg` pasa de JPG 1376×768
  (815 KB) a WebP 1000×360 (crop central, ~39 KB) con el mismo aspecto.
  El APK baja de ~905 KB a ~129 KB.
- Assets de la release con nombre propio: `turnip-downloader-v0.5.3.apk`
  en lugar de `app-release.apk` (también en las releases futuras).

## 0.5.2
- Tarjeta de GPU compacta: altura fija de 114dp y cuerpo centrado en vertical,
  en vez del alto intrínseco de la foto.

## 0.5.1
- Ajustes visuales finales: capturas del repo sin «v0.3.0» y fondo de la
  tarjeta GPU con foto real (`gpu_card_bg.jpg`) bajo gradiente y alpha por tema.
- Cabecera de Fuentes sin texto de versión junto a «Drivers Vulkan».

## 0.5.0
- Paridad visual con las capturas 01/02/03: cabecera con icono y versión,
  tarjeta GPU con circuitos, etiquetas de familia GPU por fuente.
- Botón «Bajar/Get» en Releases y subtítulo `owner/repo · 10 min`.
- Descargas: verificado ZipCheck sobre el recuadro `meta.json` con SHA-256
  real truncado y texto «Listo para el selector…».

## 0.4.2
- Tarjetas de releases como en la captura 02 de GitHub: una única plantilla
  para 1 o varios archivos, con divisores y veredicto a ancho completo.

## 0.4.1
- Pulido visual: descripciones de fuentes localizadas ES/EN, botones
  Notas/Descargar en su propia fila, nombre compacto en Descargas y
  plurales `files_count` / `cache_sources_count`.

## 0.4.0
- Pestañas Fuentes / Descargas / Ajustes, temas Esmeralda OLED / Claro /
  Clásico y selector de idioma del sistema.

## 0.3.0
- Rediseño Esmeralda OLED, buscador y filtros por tipo de fuente,
  tarjeta de GPU detectada y localización completa ES/EN.

## 0.2.0
- Layout de fuentes estilo Peanuts: tarjetas de releases con Notas y
  veredicto de compatibilidad, descarga a `Download/TurnipDownloader/`.
