# Plan 001 — Rechazar números

**Estado: LISTO PARA PUBLICAR** como 0.7.0 (`versionCode` 7), 2026-12-24. Falta lo de JC (ver «Resultado»), incluida una pregunta pendiente. Va segundo, después del plan 018 (la base de integración), y nace sobre su catálogo, con su «Así se ve» (`docs/ROADMAP.md`). Sale en su propia versión.

## Por qué

Hoy el familiar solo puede **silenciar** un número: el teléfono no suena, pero la llamada queda en perdidas. Para el estafador que llama todos los días, eso no alcanza: la persona ve la perdida y devuelve la llamada. JC (2026-12-15): «se deben poder rechazar números, también volverlos a aceptar en caso de bloquearlos erróneamente», con una pantalla clara para anotar por qué se rechazó o quién es.

Pasa `SCOPE.md` por la regla 2 (le quita un riesgo real a la persona: el número que insiste) y la 1 (un familiar lo pide por su nombre).

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | **El familiar elige número por número: «Silenciar» (preseleccionado) o «Rechazar».** Rechazar muestra el riesgo: la persona no verá la llamada y no podrá devolverla | JC, 2026-12-24 |
| D2 | Solo el familiar, con PIN, desde los Ajustes de Nonno. La persona no rechaza desde el aviso | JC, 2026-12-15 (regla 9) |
| D3 | **Nunca se rechazan ni se silencian** los números de emergencia ni el familiar emparejado | JC, 2026-12-15 (regla 5) |
| D4 | **Un contacto guardado sí se puede rechazar o silenciar**, pero la pantalla avisa que está en la agenda y muestra su nombre. Cambia la salvaguarda 2 del 2026-12-03 («los contactos nunca se silencian») solo para los números que el familiar agrega a mano | JC, 2026-12-15 |
| D5 | Por defecto nada se rechaza: cada número lo agrega el familiar a mano | JC, 2026-12-15 (regla de producto 1) |
| D6 | **Una nota por número:** por qué se agregó o quién es («llama todos los días diciendo que es del banco») | JC, 2026-12-15 |
| D7 | Volver a aceptar, a un toque, en la misma lista. Cada número muestra cuántas veces llamó y cuándo fue la última | JC, 2026-12-15 (regla 8) |
| D8 | La duración sigue igual: 30 días por defecto, o 7, 90 o para siempre | `DECISIONS.md`, 2026-12-03 |
| D9 | «Silenciar llamadas con señales de riesgo» (naranja y rojo, opt-in) **solo silencia**, nunca rechaza | Regla 5; no cambia |

## Cómo está hoy

- `family/NumberBans.kt`: `NumberBan(e164, bannedAtMillis, untilMillis, silencedCount)`, guardado en una línea con 4 campos separados por tab (`BanList.encode` / `decode`). `quietCall()` devuelve `RING`, `QUIET_BAN` o `QUIET_RISKY`. Un contacto, la lista «Siempre suena», un número de emergencia o un número sin permiso de contactos siempre suena. **El familiar emparejado no está excluido de forma explícita.**
- `family/BanPrefs.kt`: lectura fresca desde disco para el servicio; el registro de silenciadas (`SilencedCall`, hasta 100).
- `callscreening/NonnoCallScreeningService.kt`: `response(silence)` siempre pone `setDisallowCall(false)` y `setRejectCall(false)`; el comentario de la clase dice «PRODUCT RULE: never setRejectCall». Si algo falla, suena (`runCatching`).
- `family/OptionsScreen.kt`: `SilenceListScreen`, `SilenceAddScreen`, `SilenceConfirmScreen` (emergencia → no deja; contacto con nombre → no deja; sin permiso de contactos → lo pide; si no, elige la duración), `AlwaysRingScreen`, `QuietLogScreen`.

## Pasos

1. **Modelo.** `NumberBan` suma `action: SILENCE | REJECT`, `note: String` y `lastCallMillis: Long`. El formato guardado gana campos al final; un registro viejo de 4 campos se lee como `SILENCE`, sin nota (regla 13). La nota se escapa (tab y salto de línea) y tiene un largo máximo. Un registro corrupto se descarta, no rompe la lista (regla 6).
2. **Decisión.** `quietCall()` pasa a devolver `RING`, `SILENCE` o `REJECT`. Un número con baneo activo devuelve su `action`, aunque esté en contactos (D4). Siempre suenan: emergencia, el familiar emparejado (nuevo, D3), la lista «Siempre suena», un número oculto y cualquier error. El riesgo naranja y rojo con opt-in sigue en `SILENCE` (D9).
3. **Servicio.** `response()` recibe la decisión. `REJECT` = `setDisallowCall(true)` + `setRejectCall(true)`, con `setSkipCallLog(false)` para que quede rastro en el registro del sistema. Cualquier excepción antes de responder sigue respondiendo «sonar» (regla 5). Se reescribe el comentario de la clase.
4. **Pantallas** (detrás del PIN):
   - Confirmar: número grande, el nombre si es un contacto con el aviso «Está en tu agenda», «Silenciar» o «Rechazar» (choices, silenciar preseleccionado), la duración, la nota (opcional) y una frase de resumen («Se rechaza hasta el 23 de enero»). Al elegir rechazar: «No sonará y no quedará en perdidas. Si es un error, quítalo de esta lista».
   - Lista: cada número con su nota, «Silenciado» o «Rechazado» (texto, no solo color), cuántas veces llamó, la última vez y «Volver a aceptar». Cambiar de silenciar a rechazar se hace en la misma fila.
   - El registro de silenciadas pasa a ser el de «silenciadas y rechazadas».
   - Emergencia y el familiar emparejado: pantalla que explica que no se puede, sin botón de guardar.
5. **Textos** en en, es y pt-BR, con la [voz](../docs/VOICE.md), y sus entradas en `docs/TEXTOS-REVISION.md`. Revisar que ningún texto de la app, de la ficha ni de Ayuda siga diciendo que Nonno «nunca rechaza una llamada» (`what_cannot`): pasa a «nunca rechaza una llamada si tu familiar no lo pidió» (regla 11).
6. **Docs.** `CLAUDE.md` (regla de producto 1 y «Current behavior»), `CRITICAL.md` regla 5 si hace falta, `PRIVACY.md` si la nota cambia lo que se guarda, entrada en `DECISIONS.md`.
7. **Pruebas** (lógica delicada, `SCOPE.md`): `BanList` con registros de 4 y de 6 campos, nota con tab y salto de línea, registro corrupto; `quietCall()` para contacto baneado, emergencia baneada, familiar emparejado baneado, lista «Siempre suena», baneo vencido, riesgo con opt-in; `response()` para las tres decisiones.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 1 y 5 | Rechazar al médico o a la farmacia | Solo a mano, silenciar preseleccionado, caducidad de 30 días, aviso de riesgo, nunca emergencia ni familiar |
| 6 | Un registro corrupto o un error en el servicio | Se descarta el registro; el servicio responde «sonar» ante cualquier error |
| 8 | No poder deshacer | «Volver a aceptar» a un toque en la lista, conteo y última llamada a la vista |
| 9 | La persona rechaza por accidente | Todo detrás del PIN |
| 11 | Textos que dicen «nunca rechaza» | Paso 5 |
| 13 | Perder los baneos al actualizar | Lectura de los registros viejos y su prueba |

## Verificación

- Diseño en el kit de `design/system/` revisado por JC antes del código, y la lista de `docs/INTEGRATION.md` §4 (regla 15).
- `./gradlew spotlessCheck`, pruebas, lint y los release de los dos sabores.
- En emulador (llamada entrante simulada): un número rechazado no suena y queda en el registro del sistema; uno silenciado no suena y queda en perdidas; uno de emergencia y el del familiar suenan aunque estén en la lista; «Volver a aceptar» hace que vuelva a sonar.
- Actualizar sobre 0.3.0 con números silenciados guardados: siguen ahí, como «Silenciado».
- **En un teléfono real (JC):** una llamada rechazada de verdad, con Google Phone y con Samsung Phone.

## Resultado (0.7.0, 2026-12-24)

**Hecho:**
- `NumberBan` suma `action` (`SILENCE` o `REJECT`), `note` (una línea, 80 caracteres como máximo) y `lastCallMillis`. Se guarda en 7 campos; un registro de 0.3.0 (4 campos) se lee como silenciado sin nota, y uno corrupto se descarta.
- `quietCall()` decide `RING`, `QUIET_BAN`, `REJECT_BAN` o `QUIET_RISKY`. Un número de la lista aplica aunque sea un contacto (D4) y aunque no haya permiso de contactos; siempre suenan una emergencia, el familiar emparejado (nuevo), la lista «Siempre suenan», un número oculto y cualquier error. El opt-in de riesgo solo silencia.
- `screeningAnswer()` (pura y probada): solo `REJECT_BAN` pone `setDisallowCall` y `setRejectCall`, sin aviso de perdida y con rastro en el registro del sistema. El comentario del servicio dice la regla nueva. Si la decisión falla, el servicio lo anota (sin números) y suena.
- Pantallas: confirmar con «Silenciar» (elegido) o «Rechazar», el aviso de riesgo al rechazar, el aviso «Está en tu agenda como…», la duración, la nota y el resumen; emergencia y familiar sin botón de guardar. La lista con «Silenciado» o «Rechazado» en palabras, la nota, cuántas detuvo, la última llamada y «Volver a aceptar». El registro marca «Rechazada».
- Textos en los tres idiomas; «nunca rechaza» pasa a «nunca rechaza si tu familiar no lo pidió» en Ayuda, en «Qué no hace», en la ficha y en `VOICE.md`. `PRIVACY.md` dice que se guarda la nota.
- Kit: S-SILENCE con los estados nuevos (incluido «Es el familiar»).
- Pruebas: `RejectNumbersTest` (decisión, respuesta del servicio, registros viejos y nuevos, nota con tab y salto de línea, registro corrupto, conteo y última llamada, registro) y las de silenciar actualizadas a D4. 189 pruebas.

**Comprobado en emulador** (llamadas simuladas): el número rechazado no suena y queda en el registro del sistema como bloqueado; el silenciado queda como perdida; un desconocido suena; los dos suman su conteo y su última llamada; la lista en Ajustes los muestra bien.

**Abierto, resuelto con la propuesta:** sin notificación al rechazar (queda en el registro de Ajustes); nota de 80 caracteres.

**Pregunta pendiente para JC** (pedida antes de empezar el 001): ¿rechazar un contacto de la agenda necesita además que la persona lo confirme en su propia pantalla? Hoy, como dice D4, lo decide el familiar con el PIN y la pantalla le avisa que está en la agenda.

**Las 15 reglas:**
1. Silenciar viene elegido; rechazar muestra el riesgo; nada se rechaza solo.
2. Las pantallas nuevas tienen Volver; emergencia y familiar no tienen un callejón: solo Volver.
3. No toca el inicio.
4. Emergencias y el familiar emparejado siempre suenan (prueba).
5. Nunca por defecto: solo un número agregado a mano; cualquier error suena (prueba y `runCatching`).
6. Un registro corrupto se descarta (prueba).
7. No toca el PIN.
8. «Volver a aceptar» a un toque, con conteo y última llamada a la vista.
9. Todo detrás del PIN.
10. La nota se guarda solo en el teléfono; `PRIVACY.md` actualizado; el registro del servicio no lleva números.
11. Los textos ya no dicen «nunca rechaza» sin más.
12. Estados en palabras («Silenciado», «Rechazado»); falta TalkBack en un teléfono.
13. Los baneos de 0.3.0 se leen como silenciados (prueba).
14. Tres idiomas; lint pasa.
15. Mismas piezas (`ChoiceCards`, `DisclaimerNote`, `StatusChip`, `WideButton`).

**Le toca a JC:**
1. Responder la pregunta pendiente de arriba.
2. **En un teléfono real:** una llamada rechazada de verdad con Google Phone y con Samsung Phone.
3. Actualizar la política de privacidad en cocuylabs.xyz (los tres idiomas) con el cambio de `PRIVACY.md`, y «Seguridad de los datos» en Play Console si hace falta.
4. El AAB de 0.7.0, Play Console, las notas de `changelogs/7.txt` y la ficha actualizada en `store-listing/`.

## Abierto

- Si un número rechazado debe dejar una notificación discreta para el familiar o la persona («Nonno rechazó una llamada»). Propuesta: no; queda en el registro de Ajustes.
- El largo máximo de la nota. Propuesta: 80 caracteres.

## Respuestas de JC (2026-12-25)

- **Rechazar a un contacto guardado no necesita que la persona lo confirme.** Antes de confirmar, la pantalla del familiar dice «Este número está en sus contactos como {nombre}». Hecho en 0.23.0.
