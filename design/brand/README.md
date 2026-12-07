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

## Pendiente (no diseñado todavía)
- Gráfico destacado de Play (1024 × 500).
- Capturas de la ficha de Play (teléfono, 1080 × 1920 o similar) y textos de la ficha.
No inventarlos: pedirlos al diseño.

## Archivos
- `svg/` — marca, wordmark (navy, crema, negro, blanco), ícono, capas del ícono, favicon, notificación.
- `android/drawable/`, `android/mipmap-anydpi-v26/`, `android/mipmap-*dpi/` — recursos listos para `res/`.
- `store/play-icon-512.png`
- `web/favicon-{16,32,48,180,192,512}.png`
- Hoja de marca de referencia: `Logo Nonno.dc.html` (proyecto de diseño, sección 3a).
