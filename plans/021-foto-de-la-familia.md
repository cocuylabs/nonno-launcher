# Plan 021 — La foto de la familia: de fondo, en su marco, junto al reloj y en la pantalla de bloqueo

**Estado: POR HACER.** Propuesta de orden: después del 004, porque es corto y la persona lo nota de inmediato (`docs/ROADMAP.md`). Necesita el plan 019, que deja la foto de fondo en Tonal profundo. Sale en su propia versión.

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

## Cómo se integra

- **Inicio:**
  - **F1, de fondo:** la foto a pantalla completa; los botones de Tonal profundo y el reloj en su placa.
  - **F2, en su marco:** la foto arriba, con borde de 2 dp en el color y radio 28, y el reloj en una placa crema dentro del marco. En el Básico caben 4 botones grandes y las filas tranquilas; el resto queda en «Botones del inicio», donde el familiar elige cuáles se ven.
  - **F3, junto al reloj:** un círculo de 120 con borde de 3 dp en el color, a la izquierda del reloj. La grilla no cambia.
- **El Clásico:** F1 y F3. F2 no aplica, porque el Clásico tiene sus propias pantallas.
- **Ajustes → Inicio y apariencia → «Foto de la familia»:**
  - elegir la foto (como hoy) y la manera con `ChoiceCards` («De fondo», «Arriba, en su marco», «Junto al reloj»), con su «Así se ve» (plan 018);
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
4. **Una foto que falla** (borrada, corrupta o demasiado grande) deja el inicio sin foto y con todo funcionando, como hoy (regla 6).
5. **Diseño en el kit** antes del código (`INTEGRATION.md` §3): las tres maneras en claro y oscuro, al 200 %.
6. **Textos** en en, es y pt-BR, con la [voz](../docs/VOICE.md).
7. **Pruebas:** la manera por defecto y la migración (con o sin foto de fondo previa).

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 3 y 8 | Cambiar la pantalla de bloqueo sin forma de volver | Opción apagada por defecto, con un aviso al ponerla, y «Quitar» que vuelve al fondo de fábrica |
| 6 | Una foto rota deja el inicio en blanco | Paso 4 |
| 12 | El texto sobre la foto no se lee | El reloj siempre en su placa; con F2 y F3 los botones van sobre crema |
| 13 | Quien actualiza ve su inicio cambiado | Quien tiene foto de fondo queda en F1 |
| 15 | Una cuarta manera de mostrar la foto que no es ninguna de las tres | Las tres, declaradas en el catálogo, con su «Así se ve» |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador: las tres maneras en Básico y Clásico, en claro y oscuro, al 200 %; poner y quitar la pantalla de bloqueo; borrar la foto del teléfono.
- Actualizar sobre la versión anterior con una foto de fondo: queda en F1.
- Lista de `docs/INTEGRATION.md` §4.
- Con los papás de JC: la foto de la nieta, en las tres maneras.

## Abierto

- Si F2 se puede elegir cuando el familiar tiene más de 4 botones a la vista. Propuesta: sí, con la nota de que se ven 4 y la lista para elegirlos.
