# Plan 021 — La foto de la familia: de fondo, en su marco, junto al reloj y en la pantalla de bloqueo

**Estado: LISTO PARA PUBLICAR.** Las tres maneras, la foto en grande y la pantalla de bloqueo como 0.9.0 (`versionCode` 9, 2026-12-24); el carrusel (D6) como 0.25.0 (`versionCode` 25, 2026-12-28).

## Por qué

JC (2026-12-24): «la abuela siempre quiere tener en su celular la foto de la nieta». Hoy Nonno tiene una sola manera: la foto de fondo detrás de todo. Los botones opacos la tapan casi entera, así que la nieta casi no se ve. Las maneras están dibujadas en la fila 6 del lienzo «Nonno · Pasada al design system» (https://claude.ai/artifact/GZ3pnDxNeZaUjxrxfCApsm).

Pasa `SCOPE.md` por la regla 1: un familiar lo pide por su nombre.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | **Tres maneras, a elección del familiar:** de fondo (F1, la de hoy), arriba en su marco (F2) y junto al reloj (F3) | JC, 2026-12-24 |
| D2 | **Poner la misma foto en la pantalla de bloqueo del teléfono**, como opción | JC, 2026-12-24 |
| D3 | Por defecto, **F3 (junto al reloj)**: es la única que no cambia la grilla ni le quita botones a nadie | Propuesta del plan |
| D4 | La foto no sale del teléfono, como hoy (regla 10) | `DECISIONS.md`, 2026-12-03 |
| D5 | **En el marco (F2) y junto al reloj (F3), la foto se agranda:** un toque la abre en grande, en su propia pantalla, con Volver | JC, 2026-12-24 |
| D6 | **Puede ser un carrusel de fotos elegidas por el familiar**, en las tres maneras. Absorbe la «rotación de fotos de fondo» que estaba en `ROADMAP.md` → Después | JC, 2026-12-24 |

## Cómo se integra

- **Inicio:**
  - **F1, de fondo:** la foto a pantalla completa; los botones de Tonal profundo y el reloj en su placa.
  - **F2, en su marco:** la foto arriba, con borde de 2 dp en el color y radio 28, y el reloj en una placa crema dentro del marco. En el Básico caben 4 botones grandes y las filas tranquilas; el resto queda en «Botones del inicio», donde el familiar elige cuáles se ven.
  - **F3, junto al reloj:** un círculo de 120 con borde de 3 dp en el color, a la izquierda del reloj. La grilla no cambia.
- **El Clásico:** F1 y F3. F2 no aplica, porque el Clásico tiene sus propias pantallas.
- **La foto en grande** (F2 y F3; D5): un toque sobre la foto abre una pantalla con la foto a pantalla completa y Volver fijo arriba (regla 2). Para TalkBack, la foto es un botón: «Ver la foto en grande». Con F1 no hay toque, porque la foto está detrás de los botones.
- **El carrusel** (D6):
  - **En el inicio:** la foto cambia sola cada tanto, sin animación de deslizar (un cambio directo, o un fundido corto si el teléfono no pide reducir el movimiento). Nunca cambia mientras la persona la está mirando en grande.
  - **En grande:** botones «Anterior» y «Siguiente», con «Foto 2 de 5» en texto. Sin gestos obligatorios: deslizar puede funcionar, pero los botones siempre están (regla 12).
  - **Con una sola foto:** no hay botones ni contador.
- **Ajustes → Inicio y apariencia → «Foto de la familia»:**
  - elegir las fotos: una, como hoy, o varias para el carrusel, en una lista con «Agregar», «Subir», «Bajar» y «Quitar» (sin arrastre obligatorio);
  - la manera con `ChoiceCards` («De fondo», «Arriba, en su marco», «Junto al reloj»), con su «Así se ve» (plan 018);
  - con más de una foto, «Cambiar la foto» con `ChoiceCards` (por ejemplo «Cada hora», «Cada día», «Al encender la pantalla»);
  - **«Ponerla también en la pantalla de bloqueo»**, con un aviso: «Cambia el fondo de la pantalla de bloqueo del teléfono, no solo el de Nonno»;
  - **«Quitar la foto»**.
- **Asistente (plan 005):** un paso opcional para elegir la foto.

## Cómo está hoy

- `home/HomeBackground.kt`: una foto privada de fondo, copiada a la carpeta de Nonno. Las placas del reloj y de los nombres van al 85 % (`PHOTO_PLATE_ALPHA`, decisión de JC del 2026-12-09).
- El familiar la elige en Ajustes y la quita en el mismo lugar, o con la pulsación larga del Clásico desbloqueado.

## Pasos

1. **La manera, guardada:** `FamilySettings` suma `KEY_PHOTO_PLACE` (fondo, marco o reloj). Un valor ausente o corrupto da F3; quien ya tiene una foto de fondo hoy queda en F1, para que su inicio no cambie (regla 13).
2. **F2 y F3 en el Básico; F3 en el Clásico.** Con F2, el Básico muestra los primeros 4 botones del orden del familiar y una nota en «Botones del inicio»: «Con la foto arriba se ven 4 botones».
3. **Pantalla de bloqueo:** `WallpaperManager.setBitmap(…, FLAG_LOCK)` con el permiso `SET_WALLPAPER` (normal, sin diálogo; va en `DECISIONS.md` y en `PRIVACY.md`). Nonno no puede leer el fondo anterior sin un permiso delicado, así que **«Quitarla de la pantalla de bloqueo» vuelve al fondo de fábrica del teléfono**, y la confirmación lo dice (regla 8). Si el fabricante no lo permite, la fila lo explica y no hace nada (regla 6).
4. **Una foto que falla** (borrada, corrupta o demasiado grande) deja el inicio sin foto y con todo funcionando, como hoy (regla 6). En el carrusel, una foto que falla se salta y las demás siguen.
5. **La foto en grande:** una pantalla nueva sobre `NonnoScreen`, con su ruta en `NonnoNavHost`.
6. **El carrusel:**
   - **Las fotos:** `HomeBackground` pasa de una foto a una lista ordenada, copiadas a la carpeta privada de Nonno como hoy, con un máximo (ver Abierto). La foto de hoy pasa a ser la primera de la lista (regla 13).
   - **Cuándo cambia:** una función pura y probada decide qué foto toca según la frecuencia elegida y la hora. Sin alarmas nuevas: se calcula al mostrar el inicio.
   - **En la pantalla de bloqueo:** se pone la foto que esté a la vista al activarla. Cambiarla sola en la pantalla de bloqueo queda fuera de esta versión.
7. **Diseño en el kit** antes del código (`INTEGRATION.md` §3): las tres maneras, la foto en grande y el carrusel, en claro y oscuro, al 200 %.
8. **Textos** en en, es y pt-BR, con la [voz](../docs/VOICE.md).
9. **Pruebas:** la manera por defecto, la migración (con o sin foto de fondo previa) y qué foto del carrusel toca según la frecuencia y la hora.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 3 y 8 | Cambiar la pantalla de bloqueo sin forma de volver | Opción apagada por defecto, con un aviso al ponerla, y «Quitar» que vuelve al fondo de fábrica |
| 6 | Una foto rota deja el inicio en blanco | Paso 4 |
| 12 | El texto sobre la foto no se lee | El reloj siempre en su placa; con F2 y F3 los botones van sobre crema |
| 13 | Quien actualiza ve su inicio cambiado | Quien tiene foto de fondo queda en F1 |
| 12 | Pasar fotos solo deslizando | «Anterior» y «Siguiente» siempre visibles en la foto en grande; nada cambia por un gesto oculto |
| 2 | La foto en grande sin salida | Volver fijo arriba |
| 15 | Una cuarta manera de mostrar la foto que no es ninguna de las tres | Las tres, declaradas en el catálogo, con su «Así se ve» |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador: las tres maneras en Básico y Clásico, en claro y oscuro, al 200 %; la foto en grande desde F2 y F3, con TalkBack; un carrusel de 5 fotos con cada frecuencia y con una foto borrada; poner y quitar la pantalla de bloqueo; borrar la foto del teléfono.
- Actualizar sobre la versión anterior con una foto de fondo: queda en F1.
- Lista de `docs/INTEGRATION.md` §4.
- Con los papás de JC: la foto de la nieta, en las tres maneras.

## Estado del trabajo (2026-12-24)

**Hecho (0.9.0):**
- `PhotoPlace` (fondo, marco, junto al reloj), guardado en `FamilySettings` (`photo_place`). La primera vez se decide solo: quien ya tenía foto de fondo queda en F1 y el resto en F3 (D3, regla 13; `PhotoPlaceTest`).
- F3: un círculo de 120 con borde de 3 dp en el color, a la izquierda del reloj, en el Básico y en el Clásico. F2: la foto arriba en su marco (radio 28, borde en el color) con el reloj en su placa adentro; la grilla deja los primeros 4 botones, y **«Necesito ayuda» siempre queda entre ellos** (regla 1; si estaba más abajo, toma el cuarto lugar). El Clásico pone F2 junto al reloj.
- La foto en grande (`PhotoScreen`, ruta `PhotoKey`): un toque en F2 o F3, Volver fijo arriba; para TalkBack la foto es un botón «Ver la foto en grande».
- La pantalla de bloqueo (D2): `SET_WALLPAPER` (permiso normal, sin diálogo), `FamilyPhoto` y `LockScreenPhoto`. Elegir otra foto la cambia también ahí; quitar la foto, o apagar la opción, vuelve al fondo de fábrica del teléfono, y la fila lo dice. Si el teléfono no deja, la fila lo explica y nada cambia (regla 6).
- Ajustes → Inicio y apariencia: «Dónde va la foto» (opciones, junto al reloj por defecto) y «Ponerla también en la pantalla de bloqueo» (apagado), en el catálogo con «Así se ve».
- Probado en emulador: F3, F2 (con «Necesito ayuda» adentro) y la foto en grande con Volver.

**Pendiente:**
- **El carrusel (D6)**: varias fotos, «Cambiar la foto» y «Anterior»/«Siguiente» en la vista grande. Espera las dos preguntas del Abierto (máximo de fotos y frecuencia por defecto) y su diseño en el kit.
- La pantalla de bloqueo no se probó en el emulador (cambia el fondo real del teléfono): probarla en un teléfono de verdad.
- El paso del asistente (plan 005).

## Abierto

- Cuántas fotos caben en el carrusel. Propuesta: hasta 10, para cuidar el espacio del teléfono.
- Cada cuánto cambia la foto por defecto. Propuesta: «Cada día», para que la abuela no se encuentre con otra foto cada vez que mira.
- Si F2 se puede elegir cuando el familiar tiene más de 4 botones a la vista. Propuesta: sí, con la nota de que se ven 4 y la lista para elegirlos.

## Respuestas de JC (2026-12-25)

- **Carrusel:** hasta 10 fotos, cambia cada día de fábrica, y tocar la foto abre el carrusel.

## Resultado del carrusel (0.25.0, 2026-12-28)

**Hecho:**
- `home/PhotoCarousel.kt`, puro y probado (`PhotoCarouselTest`): hasta 10 fotos en el orden del familiar; la foto de antes del carrusel (`home-background.jpg`) pasa a ser la primera (regla 13); un orden roto, repetido o con nombres raros se limpia, y una foto borrada se salta (regla 6); una foto distinta cada día, en orden; Subir y Bajar sin salirse de la lista.
- `HomeBackground` guarda la lista (`home-photos.txt` con el orden) y tiene en memoria **solo la foto de hoy**: diez fotos decodificadas serían unos 35 MB. La vista grande y la lista abren las demás cuando se miran, fuera del hilo de la pantalla.
- **El inicio** cambia de foto cuando cambia la fecha, sin alarmas nuevas. **La vista grande** abre en la foto de hoy, con «Foto 2 de 5», «Anterior» y «Siguiente» arriba de la foto, siempre a la vista (regla 12); con una sola foto no hay botones ni contador. Cambiar de día no mueve lo que la persona está mirando.
- **Ajustes → Inicio y apariencia → Foto de la familia:** sin fotos, «Elegir una foto»; con fotos, «Fotos del inicio: 3 fotos» abre la lista, con miniatura, «En el inicio hoy», Subir, Bajar y Quitar con confirmación (la foto sigue en las fotos del teléfono), y «Agregar una foto» hasta 10.
- **El Clásico:** «Cambiar la foto de fondo» y «Quitar la foto de fondo» actúan sobre la foto que está a la vista.
- **Pantalla de bloqueo:** muestra la foto del inicio al encenderla; cambiar o quitar esa foto la cambia ahí; quitar la última vuelve al fondo de fábrica. No cambia sola cada día (paso 6).
- `PRIVACY.md`: hasta 10 fotos, solo en el teléfono.

**Decidido al hacerlo** (JC confirma): la foto cambia **cada día**, sin la opción «Cambiar la foto» (cada hora, al encender la pantalla): JC dijo «cambia cada día», y es una fila menos. Agregar una foto no cambia la que se ve hoy.

**Comprobado en emulador** (fotos puestas a mano en la carpeta de Nonno, para no entrar a Ajustes con el PIN): la foto del día en el inicio, la vista grande con «Anterior», «Siguiente» y la vuelta completa, una foto borrada que se salta, y una sola foto de antes del carrusel, sin botones.

**No hecho:** la lista de Ajustes no se vio en el emulador (está detrás del PIN); el diseño en el kit; el paso del asistente.

**Las 15 reglas:** 2 (Volver siempre); 6 (una foto rota se salta); 8 (quitar pide confirmación y dice que la foto sigue en el teléfono); 10 (nada sale del teléfono); 12 (botones, no deslizar); 13 (la foto de antes queda primera); 14 (tres idiomas).

**Le toca a JC:**
1. Revisar la lista en Ajustes y el carrusel con fotos reales, en un teléfono.
2. El AAB de 0.25.0 y `changelogs/25.txt`; actualizar la página de privacidad en cocuylabs.xyz (hasta 10 fotos).
