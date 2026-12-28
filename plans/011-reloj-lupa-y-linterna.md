# Plan 011 — Reloj con el momento del día, lupa y linterna

**Estado: LISTO PARA PUBLICAR.** El momento del día y la linterna como 0.16.0 (`versionCode` 16, 2026-12-24); la lupa como 0.24.0 (`versionCode` 24, 2026-12-28). Va después del 010 (`docs/ROADMAP.md`). Junta las ideas 14 (reloj) y 15 (lupa y linterna) del 2026-12-24.

## Por qué

Tres cosas chicas que se usan todos los días. «Martes por la mañana» ayuda a quien se desorienta con la hora. La lupa lee la letra chica de una receta o de un frasco. La linterna se busca en un menú que la persona no encuentra.

Pasa `SCOPE.md` por la regla 1.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | Lupa y Linterna son **botones del inicio** que el familiar agrega; no aparecen solos | `INTEGRATION.md` §1 |
| D3 | La lupa no usa pellizcos: «Acercar», «Alejar», «Luz» y «Congelar» son botones (regla 12) | Propuesta del plan |

## Cómo se integra

- **Reloj:** bajo la fecha, una línea «por la mañana», «por la tarde», «por la noche» o «de madrugada». Ajustes → Inicio y apariencia → «Decir el momento del día» (interruptor).
- **Linterna:** un botón del inicio que enciende y apaga, con su estado en texto («Linterna encendida»). Se apaga sola a los 10 minutos (propuesta).
- **Lupa:** un botón del inicio que abre una pantalla con la cámara a pantalla completa y cuatro botones grandes abajo, y Volver arriba.
- **Ajustes → Inicio y apariencia → «Botones del inicio»:** Lupa y Linterna en la lista para agregar, como cualquier botón.

## Cómo está hoy

- `clock/ClockSource.kt` emite la hora cada minuto; `HomeScreen.kt` dibuja el reloj y la fecha.
- `home/HomeTiles.kt`: los botones del inicio con id guardado.

## Pasos

1. **Momento del día:** función pura y probada (franjas propuestas: 6–12 mañana, 12–19 tarde, 19–24 noche, 0–6 madrugada) y la línea en el reloj del Básico y del Clásico.
2. **Linterna:** `CameraManager.setTorchMode`, sin permiso de cámara. Si el teléfono no tiene flash, el botón no se ofrece. Apagado automático.
3. **Lupa:** CameraX (**dependencia nueva**: se menciona a JC antes de agregarla) con zoom por botones, la luz y congelar la imagen. Pide el permiso de cámara la primera vez, con una frase de para qué (`INTEGRATION.md` §1).
4. **Íconos** sólidos de 24 para Lupa y Linterna, dibujados como los `ic_tile_*`.
5. **Diseño en el kit** antes del código.
6. **Textos** en en, es y pt-BR.
7. **Pruebas** del momento del día.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 6 | Sin flash o sin cámara | El botón no se ofrece o la pantalla explica qué falta |
| 12 | Pellizcar para acercar | D3 |
| 15 | Botones que aparecen solos en el inicio | D2 |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador y en un teléfono real (el emulador no tiene flash).
- Lista de `INTEGRATION.md` §4.

## Resultado parcial (0.16.0, 2026-12-24)

**Hecho:**
- `clock/DayPart.kt`, puro y probado: madrugada (0–6), mañana (6–12), tarde (12–19), noche (19–24).
- **El momento del día va junto al día de la semana, no en una línea aparte:** «Jueves por la tarde». Dice lo mismo y no le quita alto al inicio (decidido al hacerlo; JC confirma). Nace encendido en los dos inicios (propuesta del Abierto), con interruptor y «Así se ve» en Ajustes → Inicio y apariencia.
- Linterna: `home/Torch.kt` con `CameraManager.setTorchMode`, sin permiso de cámara. Botón del inicio que **empieza oculto** (`HomeTiles.OPTIONAL`, D2); dice «Linterna encendida» cuando lo está, sigue a la linterna del panel rápido y se apaga sola a los 10 minutos. Sin flash, el botón no se dibuja.

**No hecho:** la lupa (paso 3): necesita CameraX, una dependencia nueva que JC no aprobó. El diseño en el kit.

**Comprobado en emulador:** «Thursday afternoon» en el reloj. La linterna no se puede probar en el emulador (no tiene flash): falta en un teléfono real.

**Las 15 reglas:** 6 (sin flash no hay botón; el cambio de la linterna que falla no cambia el texto); 12 (botones con texto, sin gestos); 13 (los botones nuevos empiezan ocultos; el momento del día sí cambia el reloj al actualizar, ver pregunta); 14 (tres idiomas); 15 (D2).

**Le toca a JC:**
1. Aprobar o no CameraX para la lupa.
2. Confirmar «Jueves por la tarde» en la misma línea y que nace encendido para quien actualiza.
3. Probar la linterna en un teléfono real.
4. El AAB de 0.16.0 y `changelogs/16.txt`.

## Abierto

- Si «Decir el momento del día» nace encendido. Propuesta: sí en el Básico, porque solo agrega una línea y ayuda.
- Las franjas exactas del día en cada idioma.

## Respuestas de JC (2026-12-25)

- **CameraX aprobada** para la lupa (dependencia nueva, `androidx.camera`, Apache 2.0).
- **El momento del día pasa a apagado por defecto,** configurable con su «Así se ve». Cambia lo de 0.16.0 (que nacía encendido). Hecho en 0.23.0.

## Resultado de la lupa (0.24.0, 2026-12-28)

**Hecho:**
- CameraX 1.7.0 (`camera-camera2`, `camera-lifecycle`, `camera-view`; Apache 2.0, aprobada por JC). El manifiesto final no gana `INTERNET`.
- `magnifier/MagnifierZoom.kt`, puro y probado (`MagnifierZoomTest`): pasos de 1×, 2×, 3×, 4×, 6× y 8×, cortados en lo que la cámara alcanza; una cámara sin zoom se queda en 1×.
- `MagnifierActivity`, su propia pantalla para que la cámara se cierre en cuanto la persona sale (comprobado: la cámara queda cerrada al volver). Volver arriba; el botón de inicio lleva al inicio.
- La pantalla: la imagen grande en un marco, «Aumento: 2×» y cuatro botones (D3): «Acercar», «Alejar», «Luz» (solo si la cámara tiene flash) y «Congelar» / «Seguir». Congelar copia la imagen de la pantalla; no toma una foto ni la guarda.
- El permiso de cámara se pide al abrirla por primera vez, después de una frase de para qué. Si Android ya no muestra su diálogo, la pantalla dice dónde activarlo y abre los ajustes de Nonno. Si la cámara no abre, lo dice (regla 2).
- Botón del inicio **oculto de inicio** (`HomeTiles.OPTIONAL`, D2), en Ajustes → Herramientas con «Así se ve». Sin cámara, el botón no se dibuja. Con solo cámara delantera (una tablet), usa esa.
- `CAMERA` con `uses-feature` de cámara no obligatoria, para que Play no esconda Nonno de los teléfonos sin cámara. `PRIVACY.md`: la cámara solo en la lupa, nada se guarda ni se envía.

**Comprobado en emulador** (cámara simulada): el pedido del permiso, la imagen, Acercar hasta 3×, Alejar, Congelar y Seguir, Luz y Apagar la luz, y Volver con la cámara cerrada.

**No hecho:** el diseño en el kit. Acercar o alejar una imagen congelada (los botones de zoom se apagan mientras está congelada).

**Las 15 reglas:** 2 (Volver siempre; sin cámara o sin permiso, la pantalla dice qué hacer); 4 (nada sale del teléfono); 6 (una llamada a la cámara que falla no cambia nada; sin cámara no hay botón); 12 (botones con texto, sin pellizcos); 13 (el botón nuevo empieza oculto); 14 (tres idiomas); 15 (D2).

**Le toca a JC:**
1. Probar la lupa con una receta o un frasco en un teléfono real, también con la luz.
2. El AAB de 0.24.0 y `changelogs/24.txt`; actualizar la página de privacidad en cocuylabs.xyz (la cámara).
