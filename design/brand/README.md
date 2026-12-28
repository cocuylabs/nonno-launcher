# Handoff: marca Nonno (escudo con n calada)

## Resumen
Nueva marca de Nonno Launcher. La tercera letra de «Nonno» es un escudo sólido con la **n calada** (recorte transparente que deja ver el fondo). El mismo escudo, solo, es el ícono de la app. Reemplaza el ícono actual (escudo crema liso sobre navy) en `app/src/main/res`.

Repo destino: `github.com/cocuylabs/nonno-launcher` (Kotlin + Jetpack Compose).

## Sobre estos archivos
Los SVG, los XML de `android/` y los PNG son **finales**: trazados vectoriales listos, con las letras convertidas a curvas (no dependen de la fuente). Se copian tal cual. Lo que hay que hacer es **cablearlos** en el proyecto, no redibujarlos.

## Fidelidad
Alta. No modificar trazados, colores ni proporciones.

## Geometría (referencia)
- Escudo, en caja 80 × 100: `M4 6 Q40 0 76 6 L76 48 C76 72 60 88 40 98 C20 88 4 72 4 48 Z` (arco suave arriba, lados rectos, punta abajo).
- n: Atkinson Hyperlegible Next, peso 800, a 1,087 × la altura de la caja / 100, centrada, línea base en y = 82,6. Llega casi de borde a borde; las patas salen por los lados del escudo en la parte baja (intencional).
- En la wordmark el escudo mide 0,92 em de alto, 0,736 em de ancho, baja 0,16 em por debajo de la línea base, con 0,02 em de aire a cada lado. Resto: «No» y «no» en Atkinson 800, tracking −0,01 em.

## Colores
- Navy `#14213D` (marca sobre crema)
- Crema `#FFFCF5` (marca sobre navy / tema oscuro)
- Negro `#000000` y blanco `#FFFFFF` solo para una tinta o sobre foto
- Fondo del ícono: navy `#14213D`; escudo crema; la n deja ver el navy.

## Tareas para Claude Code
1. **Ícono adaptativo**: copiar `android/drawable/ic_launcher_{foreground,background,monochrome}.xml` a `app/src/main/res/drawable/` y `android/mipmap-anydpi-v26/ic_launcher*.xml` a `app/src/main/res/mipmap-anydpi-v26/`, reemplazando los actuales. Confirmar que `AndroidManifest.xml` usa `@mipmap/ic_launcher` y `@mipmap/ic_launcher_round`.
2. **PNG heredados** (API < 26): `android/mipmap-*/ic_launcher.png` (48–192 px). Si el proyecto tiene minSdk ≥ 26 se pueden omitir.
3. **Ícono de notificación**: `android/drawable/ic_stat_nonno.xml` (24 dp, blanco, silueta). Usarlo en `setSmallIcon(...)` de las notificaciones de Nonno.
4. **Wordmark en la app** (si aparece en Acerca de / bienvenida): convertir `svg/nonno-wordmark-navy.svg` y `-cream.svg` a VectorDrawable (Android Studio › Vector Asset) y elegir según tema claro/oscuro. Mantener alto mínimo legible: 96 px de ancho.
5. **Marca en Compose** (`AppMark` / LogoPlate en `HomeScreen.kt`): si hoy dibuja el escudo liso, reemplazar por el nuevo trazado (`svg/nonno-mark-*.svg`).
6. **Play Store**: `store/play-icon-512.png` es el ícono de la ficha (512 × 512, sin redondeo; Play aplica la máscara).
7. **Web / README del repo**: `web/favicon-*.png` y `svg/nonno-favicon.svg`; wordmark navy en el README.

## Reglas de uso
- Aire alrededor: la altura de la o.
- Mínimos: wordmark 96 px de ancho; marca sola 16 px de alto.
- La n siempre calada: no rellenarla de otro color, no girar ni deformar el escudo, no añadir sombra ni degradado.
- La wordmark no se usa como ícono.

## Ficha de Google Play
Archivos finales en `store/`:
- `feature-graphic-1024x500.png` — gráfico destacado (navy, el principal). `feature-graphic-crema-1024x500.png` es alternativa.
- `phone-1.png` … `phone-4.png` — capturas de teléfono 1080 × 1920, en este orden: inicio básico, aviso de Play Store, aviso de llamada, enviar mensaje.
- El ícono de la ficha está en `store-listing/play-icon-512.png`.

Copias para fastlane en `fastlane/metadata/android/{en-US,es-419,pt-BR}/images/` (`icon.png`, `featureGraphic.png`, `phoneScreenshots/1.png` … `6.png`). Las capturas son por idioma y salen de pantallas reales de la 0.29.0 en un emulador, con el aspecto Tonal profundo y el Dynamic Header: inicio, aviso de llamada, app de control remoto, batería baja en el inicio, «Necesito ayuda» y «¿Esto es una estafa?». Las arma `store/compose.py`. Los números son ficticios (+44 20 7946 0958, del rango de Ofcom para ficción; el familiar, +1 650-555-0100) y la app de control remoto es una app vacía hecha en local, «Remote Help», con el paquete de AnyDesk, así no aparece ninguna marca real. Los `phone-*.png` de esta carpeta son los originales del diseño (solo en español). Subir solo imágenes:
`fastlane supply --skip_upload_apk --skip_upload_aab --skip_upload_metadata --skip_upload_changelogs --package_name xyz.cocuylabs.nonno --json_key <clave.json>`.
La clave de la cuenta de servicio la crea el dueño de la cuenta y nunca entra al repo (`.gitignore`).

### Pendiente
- Textos de la ficha (nombre corto, descripción breve y completa). No inventarlos: pedirlos.
- El gráfico destacado tiene texto en español y va también en en-US y pt-BR. Pedir a diseño versiones en inglés y portugués.

## Archivos
- `svg/` — marca, wordmark (navy, crema, negro, blanco), ícono, capas del ícono, favicon, notificación.
- Los recursos de `android/` ya están en `app/src/main/res/` (`mipmap-anydpi/`; sin PNG heredados porque `minSdk` es 26).
- `store/` — gráfico destacado y capturas de la ficha.
- `web/favicon-{16,32,48,180,192,512}.png`
- Hoja de marca de referencia: `Logo Nonno.dc.html` (proyecto de diseño, sección 3a).
