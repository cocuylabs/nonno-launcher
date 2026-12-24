# Plan 002 — Contactos favoritos

**Estado: POR HACER.** Va cuarto, después del plan 005 (`docs/ROADMAP.md`). Sale en su propia versión.

## Por qué

Llamar a los hijos, al médico o a la vecina tiene que ser un toque, con el nombre grande, sin pasar por la agenda del sistema. Y si el familiar oculta el botón Teléfono para que la persona no marque números desconocidos, la persona igual tiene que poder llamar a su gente. JC (2026-12-15): los favoritos «deberían ser su propia pantalla al presionar el botón del home, así no nos arriesgamos a que se vea feo».

Pasa `SCOPE.md` por la regla 1 (un familiar lo pide por su nombre) y la 3 (la app de teléfono del plan 003 reutiliza la misma lista).

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | **Un botón del inicio, «Favoritos», abre una pantalla con los favoritos.** No van sueltos en el inicio. Reemplaza la idea del 2026-12-03 de un mosaico por persona | JC, 2026-12-15 |
| D2 | Los elige y los ordena el familiar, con PIN, desde los Ajustes de Nonno | JC, 2026-12-15 (regla 9) |
| D3 | **Se pueden llamar aunque el botón Teléfono esté oculto**, porque los eligió el familiar | JC, 2026-12-15 (`CRITICAL.md` regla 4, ya reescrita) |
| D4 | El botón Favoritos es un botón más del inicio: el familiar lo ordena y lo oculta como los demás | Igual que el resto de botones (`DECISIONS.md`, 2026-12-03) |

## Cómo está hoy

- `home/HomeTiles.kt`: `HomeTile` (Phone, Messages, Camera, Photos, Family, Sos, Delivery, Storage, Help, apps) con ids guardados; `HomeTilesScreen` para ordenar y ocultar.
- `family/ContactBook.kt`: Nonno ya lee contactos (`READ_CONTACTS`), hoy solo para no silenciar a alguien guardado.
- `family/MessageIntents.kt`: `call(e164)` (`ACTION_CALL`, permiso `CALL_PHONE`, se pide al primer uso) y `dial(e164)` como respaldo si se niega. «Llamar a mi familiar» ya usa ese camino.

## Pasos

1. **Guardado.** `FavoritesStore` sobre `SharedPreferences` privadas: una lista ordenada de `(e164, nombre)`. El nombre se guarda al elegirlo (si después cambia en la agenda, el familiar lo edita), así la pantalla no depende de tener el permiso de contactos. Tolera valores corruptos (regla 6) y sobrevive a una actualización (regla 13).
2. **Elegir (familiar, con PIN).** En Ajustes de Nonno → Inicio o Familia: «Favoritos» con «Agregar desde la agenda» (el selector de contactos de Android, `ACTION_PICK`, no hace falta leer toda la agenda) y «Escribir un número». Ordenar con Subir y Bajar, quitar con confirmación (reglas 8 y 12, sin arrastre obligatorio).
3. **Pantalla de la persona.** Título «Favoritos», una fila grande por persona con el nombre y el botón «Llamar a {nombre}» (verde de acción, 56 dp o más). Vacía: «Tu familiar todavía no eligió favoritos», con «Llamar a mi familiar» si hay uno emparejado. Volver arriba, fijo (regla 2).
4. **Llamar.** El mismo camino que «Llamar a mi familiar»: `ACTION_CALL` con `CALL_PHONE`, o el marcador si se negó. Funciona con el botón Teléfono oculto (D3). Sin Teléfono, desde Favoritos no se puede marcar otro número.
5. **Botón del inicio.** `HomeTile.Favorites` con id nuevo. No se agrega solo al inicio de quien actualiza; el familiar lo suma desde «Botones del inicio» (o se agrega oculto: ver Abierto).
6. **Textos** en en, es y pt-BR, con la [voz](../docs/VOICE.md), y sus entradas en `docs/TEXTOS-REVISION.md`.
7. **Docs.** `CLAUDE.md` («Current behavior»), entrada en `DECISIONS.md`, `PRIVACY.md` (Nonno guarda nombres y números de favoritos en el teléfono).
8. **Pruebas:** `FavoritesStore` con valores corruptos, orden, duplicados y migración.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 2 | Pantalla vacía sin salida | Estado vacío con texto y Volver fijo |
| 4 | Favoritos como camino para marcar cualquier número con Teléfono oculto | Solo los números que eligió el familiar |
| 9 | La persona cambia los favoritos | Elegir, ordenar y quitar detrás del PIN |
| 12 | Gestos para ordenar | Subir y Bajar, con acciones de TalkBack |

## Verificación

- Diseño en el kit de `design/system/` revisado por JC antes del código, y la lista de `docs/INTEGRATION.md` §4 (regla 15).
- Pruebas, lint y los release de los dos sabores.
- En emulador: con Teléfono oculto, llamar a un favorito funciona; con `CALL_PHONE` negado, abre el marcador con el número; al 200 % de fuente, con TalkBack y en modo oscuro la pantalla se lee entera.
- Actualizar sobre la versión anterior: el inicio queda igual.

## Abierto

- **Cuántos favoritos.** Propuesta: hasta 8, para que la pantalla no pida desplazarse mucho.
- **Foto del contacto.** Propuesta: no en esta versión (pide leer la foto de la agenda y complica el diseño); solo el nombre grande.
- **Si un favorito siempre suena** (pasa a «Siempre suena» y nunca se silencia ni se rechaza). Propuesta: sí, de forma automática, porque lo eligió el familiar.
- **Si el botón Favoritos aparece solo** en el inicio al actualizar o lo agrega el familiar. Propuesta: lo agrega el familiar (el inicio no cambia sin que él lo decida).
