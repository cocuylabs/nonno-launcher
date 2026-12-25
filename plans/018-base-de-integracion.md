# Plan 018 — Base de integración

**Estado: LISTO PARA PUBLICAR** como 0.5.0 (`versionCode` 5), 2026-12-24. El diseño de «Así se ve» (C-FEATURE en el kit) espera la revisión de JC; ver «Resultado». Va después del plan 019 (el design system Tonal) y antes del 001 (JC, 2026-12-24): todo lo que viene después nace sobre esta base, y sus capturas de referencia ya tienen el aspecto Tonal. Sale en su propia versión.

## Por qué

JC (2026-12-24): «cómo nos aseguramos que cada feature salga con su UI consistente con nuestro design system, que cada feature considere dónde está su espacio y el espacio de las demás, y que encender el flag que habilita la feature sea intuitivo y fácil, con un ejemplo visual de qué hace. Eso en sí mismo es lo que estamos vendiendo.»

Hoy esas tres cosas dependen de que quien escribe el código se acuerde (verificado el 2026-12-24):

- Cada ajuste tiene explicación, ejemplo y límite (`InfoNote` en `ui/NonnoComponents.kt`), pero **el ejemplo es solo texto** («Por ejemplo, …»).
- Cada página de Ajustes arma sus filas a mano en `family/OptionsScreen.kt`. Nada impide que una función ponga su ajuste en otra parte, ni que dos funciones choquen en el inicio.
- No hay ninguna vista previa (`@Preview`) ni prueba de capturas. Una pantalla que se desvía del kit de `design/system/` no rompe nada.
- Colores sueltos fuera del tema: ninguno. Tamaños fijos en `dp` o `sp` fuera de los tokens: 21 (9 en `ui/`, 12 en `home/`, `help/` y `family/`).

Este plan hace que el código lo garantice. Pasa `SCOPE.md` por la regla 3 (destraba todo el roadmap) y por la regla 15 de `CRITICAL.md`.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | El plan va antes que todos los demás | JC, 2026-12-24 |
| D2 | **Las capturas se comparan con Roborazzi y Robolectric**, solo en las pruebas; no van en el APK. Son dependencias nuevas, aprobadas | JC, 2026-12-24 |
| D3 | **Catálogo de funciones:** cada función configurable se declara una vez, con su página, su posición, su control, su valor por defecto, su lugar en el inicio y su vista previa. Las filas de Ajustes salen del catálogo | Propuesta del plan |
| D4 | **«Así se ve»:** cada interruptor lleva una miniatura del teléfono hecha con los **componentes reales** de la función, no con una imagen. Una función sin vista previa no compila | Propuesta del plan |
| D5 | **Guardia en CI:** la prueba del catálogo, las capturas y un script que rechaza piezas fuera del sistema | Propuesta del plan |

## Lo que se construye

### 1. El catálogo (`ui/features/FeatureCatalog.kt`)

```kotlin
internal data class Feature(
    val id: String,
    val page: SettingsPage,          // una de las 7 páginas de Ajustes
    val order: Int,                  // posición dentro de la página
    val control: FeatureControl,     // Switch(default) o Choice(opciones, default)
    val title: Int, val short: Int, val example: Int, val limit: Int?,
    val place: HomePlace,            // None, Tile, Banner(BannerSlot), QuietRow, Clock
    val preview: @Composable (FeaturePreviewState) -> Unit,
)
```

- `BannerSlot` es un enum con la prioridad fija de la banda del inicio (`INTEGRATION.md` §1). Sumar un aviso a la banda obliga a ponerlo en el enum, en un lugar explícito.
- Las páginas de Ajustes dibujan las filas del catálogo en su orden. Una pantalla de detalle (la lista de números, los medicamentos) se abre desde la fila de su función, nunca desde otro lado.
- **Prueba del catálogo** (`FeatureCatalogTest`): ids únicos; ningún par página y posición repetido; ningún `BannerSlot` usado dos veces; un botón del inicio por función como máximo; textos en los tres idiomas.
- **El mapa, generado:** la misma prueba escribe la tabla de todas las funciones (página, posición, lugar en el inicio, prioridad, valor por defecto) en `docs/FEATURES.md`, y falla si el archivo del repo no coincide. Ese archivo es el mapa del espacio que JC lee: ninguna función cambia de lugar sin que el diff lo muestre.

### 2. El interruptor con «Así se ve» (`FeatureToggle`)

- Una fila: título, la línea corta, el interruptor o las opciones. Debajo, **«Así se ve»**: un marco de teléfono con la vista previa de la función **encendida**, y dos opciones chicas, «Encendido» y «Apagado», para comparar.
- La vista previa usa los mismos composables que la función usa de verdad (la banda, el botón, la pantalla), con datos de ejemplo. Sigue el tema, el idioma y la foto de fondo, así que nunca queda vieja.
- «Más sobre esto» conserva la explicación, el ejemplo en texto y el límite de hoy.
- **Accesible:** con TalkBack, el marco es un solo elemento que lee el ejemplo en texto. Al 200 % el marco ocupa todo el ancho y las opciones van debajo.
- El asistente (plan 005) usa la misma pieza, así que configurar en el asistente y en Ajustes se ve igual.
- La pieza va a `ui/NonnoComponents.kt` y al kit de `design/system/`.

### 3. El guardia en CI

- **Capturas** (Roborazzi + Robolectric): cada vista previa del catálogo y cada pantalla de la persona, en claro y oscuro, al 100 % y al 200 %, en Básico y Clásico donde aplique. Las imágenes de referencia viven en el repo. Un cambio visual sin actualizar las referencias rompe el CI, y el diff de imágenes es lo que JC revisa.
- **`scripts/ui-guard.sh`**, en CI. Rechaza fuera de `ui/`:
  - un `dp` o `sp` sueltos;
  - un `Color(0x…)`;
  - `Toast`;
  - `AlertDialog`;
  - el `Button` de Material usado directo.

  Las excepciones se anotan con su motivo en el mismo script.
- La lista de `INTEGRATION.md` §4 sigue siendo la revisión humana. Lo que se puede comprobar en código ya no depende de ella.

## Pasos

1. **Dependencias** de prueba: Roborazzi y Robolectric. Verificar al empezar que Robolectric soporta el SDK 37 o fijar el SDK más alto que soporte en `@Config`.
2. **Catálogo y prueba**, con `docs/FEATURES.md` generado.
3. **`FeatureToggle`** y su diseño en el kit, revisado por JC antes del código (`INTEGRATION.md` §3).
4. **Migrar los ajustes que existen** al catálogo, con su vista previa: modo del inicio, bloqueo del Clásico, pantallas y fijas, botones del inicio, texto, tema, foto, apps nuevas, apps de cuidado, silenciar con riesgo, números, entrega, emparejamiento, estado del teléfono. Ninguno cambia de comportamiento ni de valor guardado (regla 13).
5. **`HomeBanner`** como pieza común con `BannerSlot`. La entrega abierta pasa a usarla. Los planes 004, 006, 010 y 015 la reutilizan.
6. **Guardia:** el script, y los 12 tamaños fijos de `home/`, `help/` y `family/` pasan a tokens o a una pieza de `ui/`.
7. **Capturas** de referencia de todo lo que existe.
8. **CI:** el script y las capturas en `.github/workflows/ci.yml`, para los dos sabores.
9. **Docs:** `INTEGRATION.md` (el catálogo y «Así se ve» pasan a ser la regla), `CLAUDE.md` («Screen shell» y cómo se agrega una función), entrada en `DECISIONS.md`.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 13 | La migración cambia un ajuste guardado | Mismas llaves y valores; prueba de actualización sobre 0.3.0 |
| 12 | El marco de la vista previa no se lee al 200 % ni con TalkBack | Ancho completo al 200 %; un solo elemento con el ejemplo en texto |
| 6 | Una vista previa que falla rompe la página de Ajustes | Cada vista previa con datos de ejemplo fijos, sin leer el estado real del teléfono |

## Verificación

- Pruebas (incluidas la del catálogo y las capturas), lint, el guardia y los release de los dos sabores.
- En emulador: cada página de Ajustes, al 200 %, con TalkBack, en claro y oscuro. Las filas y los valores son los mismos que en 0.3.0.
- Actualizar sobre 0.3.0: todos los ajustes conservan su valor.
- Lista de `INTEGRATION.md` §4.
- Con los papás de JC no hay nada nuevo que probar. JC recorre Ajustes y confirma que cada «Así se ve» se entiende sin leer el texto.

## Resultado (0.5.0, 2026-12-24)

**Hecho:**
- `ui/features/FeatureCatalog.kt`: `SettingsPage` (las 7), `BannerSlot` (la prioridad fija de la banda, con los lugares que reservan los planes 004, 010, 015, 020 y 006), `HomePlace`, `FeatureControl` (`Switch` y `Choice` traen su vista previa obligatoria; `Screen` para listas y pantallas) y las 24 funciones que existen.
- Cada página de Ajustes recorre su lista del catálogo. Los interruptores y las opciones (modo del inicio, bloqueo del Clásico, tamaño del texto, tema, color, silenciar con riesgo, ventana de entrega) se dibujan con `FeatureToggle` y «Así se ve»; las listas y pantallas conservan su contenido, en el orden del catálogo. Ningún valor guardado cambia (mismas llaves).
- `ui/features/FeaturePreviews.kt`: las vistas previas con las piezas reales (`HomeTilesSample`, `HomeQuietRowSample`, `ClassicIconsSample`, `Note`), con datos fijos de ejemplo.
- `ui/HomeBanner.kt` con `BannerNotice` y `topNotice`: la entrega abierta del Básico pasa a usarlo. El «botón ancho» deja de existir.
- `FeatureCatalogTest`: ids únicos, ningún par página y posición repetido, ningún `BannerSlot` dos veces, un botón del inicio por función, cada texto en los tres idiomas, y `docs/FEATURES.md` generado entre marcas.
- `CatalogScreenshotTest` (Roborazzi 1.81.0 y Robolectric 4.18.1, aprobadas en D2): 32 capturas de referencia en `app/src/test/screenshots/`. Robolectric corre con el SDK 34, porque el 36 pide Java 21 y el proyecto usa 17.
- `scripts/ui-guard.sh` y los 8 tamaños sueltos fuera de `ui/` pasados a tokens (`Measure.quietMark`, `previewCell`, `handleBar`, `handleGap`, `labelInset`, `row`, `key`).
- CI: el guardia y `verifyRoborazziPlayDebug verifyRoborazziFossDebug`.
- Kit: C-FEATURE (`components/forms/FeatureToggle.jsx`), en la tarjeta de formularios; `scripts/build-design-bundle.mjs` suma componentes nuevos.

**Abierto, resuelto con la propuesta del plan (JC confirma al final):** «Así se ve» siempre a la vista; la miniatura usa el tamaño de letra de la persona.

**No hecho todavía:** las capturas de las pantallas completas de la persona (Ayuda, SOS, PIN, Familia). Las del catálogo y las piezas del inicio sí están. Las pantallas completas necesitan sus ViewModels con datos de ejemplo; van con el plan que toque cada pantalla.

**Comprobado:** spotlessCheck, el guardia, las pruebas de `play` y `foss` (incluidas la del catálogo y las capturas), lint de los dos y los release de los dos. En emulador: Inicio y apariencia con «Así se ve» bajo cada control, y Encendido y Apagado comparando sin cambiar el ajuste.

**Las 15 reglas:**
1. No cambia ningún valor por defecto.
2. Sin pantallas nuevas; Volver no cambia.
3. No toca el rol de inicio.
4. Teléfono y Ayuda siguen igual.
5. No toca el filtro de llamadas: el interruptor de silenciar llama a la misma función que antes.
6. Las vistas previas usan datos fijos y no leen el estado del teléfono.
7. No toca el PIN.
8. Todo se deshace igual que antes.
9. Todo sigue detrás del PIN.
10. Sin permisos nuevos; las dependencias nuevas son solo de prueba y no van en el APK de release.
11. Las notas de la versión dicen solo lo que cambia.
12. «Así se ve» es un solo elemento para TalkBack que lee el ejemplo en palabras; al 200 % ocupa todo el ancho (capturas al 200 %). Falta probarlo con TalkBack en un teléfono.
13. Mismas llaves y valores guardados.
14. Textos nuevos en los tres idiomas (`feature_preview`); la prueba del catálogo lo comprueba.
15. Es esta regla, ahora en código.

**`INTEGRATION.md` §4:** se cumple para las siete funciones con «Así se ve»; las capturas están en el repo. JC revisa C-FEATURE en el kit y las capturas.

**Le toca a JC:**
1. Revisar C-FEATURE en el design system y las capturas de `app/src/test/screenshots/` (sobre todo `feature_*_light_100.png`).
2. Si aprueba: el AAB de 0.5.0 (`bundlePlayRelease`), Play Console y las notas de `changelogs/5.txt`. Con los papás no hay nada nuevo que probar.

## Abierto

- Si «Así se ve» está siempre a la vista o se pliega cuando la función ya está encendida. Propuesta: siempre a la vista; las páginas tienen pocas filas.
- Si la miniatura usa el tamaño de letra de la persona o uno fijo. Propuesta: el de la persona, porque muestra lo que ella va a ver.

## Respuestas de JC (2026-12-25)

- **«Así se ve» se pliega:** cada fila muestra título, frase y control, y la muestra se abre con «Ver cómo se ve». Sigue con la letra de la persona.
