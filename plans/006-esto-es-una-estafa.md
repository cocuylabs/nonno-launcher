# Plan 006 — «¿Esto es una estafa?» y la tarjeta de la semana

**Estado: LISTO PARA PUBLICAR** como 0.12.0 (`versionCode` 12), 2026-12-24. Falta lo de JC (ver «Resultado»). Va quinto, después del 002 (`docs/ROADMAP.md`). Junta las ideas 7 (¿esto es una estafa?) y 9 (tarjeta de la semana) del 2026-12-24.

## Por qué

La estafa funciona porque apura y aísla: «no cuelgues», «no le cuentes a nadie», «paga ahora con tarjetas de regalo». La persona sola, a las once de la noche, necesita algo que le diga «esto tiene las señales» sin tener que llamar a nadie. Y conocer las estafas comunes antes de que lleguen baja el riesgo. Todo es contenido que viaja con la app: no hace falta servidor.

Pasa `SCOPE.md` por la regla 2.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | **Las dos piezas comparten el contenido:** una lista de estafas comunes, con foco en EE. UU. (Medicare, Seguro Social, IRS, el nieto en apuros, soporte técnico, premios, romance, tarjetas de regalo, el anuncio de la memoria llena) | Propuesta del plan |
| D3 | El resultado nunca dice «es seguro». Lo más que dice es «no vemos señales, y si dudas, pregúntale a tu familiar» (regla 11) | Propuesta del plan |

## Cómo se integra

- **«¿Esto es una estafa?»** es un botón del inicio que el familiar agrega en «Botones del inicio», y además una fila en Ayuda (siempre, sin PIN).
- **La pantalla:** una pregunta por pantalla, con «Sí» y «No» grandes (regla de una acción por pantalla), «Paso N de 5». Preguntas propuestas: ¿te apuran? ¿te piden dinero, tarjetas de regalo o una transferencia? ¿te piden un código o una clave? ¿te piden que no le cuentes a nadie? ¿dicen que eres ganador o que hay un problema con tu cuenta? Un «Sí» basta.
- **Resultado:** con algún «Sí», «Esto tiene señales de estafa. Puedes colgar o no responder. Está bien no hacer nada.» + «Llamar a mi familiar». Sin ninguno, la frase de D3.
- **Tarjeta de la semana:** la banda del inicio con la prioridad más baja (`INTEGRATION.md` §1), una estafa en dos frases y «Leer más». Cambia cada lunes, sin repetirse hasta pasar por todas.
- **Ajustes → Seguridad del teléfono:** «Tarjeta de la semana en el inicio» (interruptor) y «¿Esto es una estafa? en Ayuda» (siempre visible, no se apaga).

## Pasos

1. **Contenido** en `strings.xml` de los tres idiomas: 20 a 30 tarjetas (título, dos frases, qué hacer) y las preguntas. Cada tarjeta cita su fuente (FTC, Medicare, SSA) en `docs/` para poder revisarla.
2. **Elegir la tarjeta** por semana del año, determinista y probado (`WeeklyCard`).
3. **Pantallas** sobre `NonnoScreen`, con `HomeBanner` del plan 018.
4. **Botón del inicio** `HomeTile.ScamCheck`, que el familiar agrega; no aparece solo.
5. **Diseño en el kit** antes del código.
6. **Textos** con la [voz](../docs/VOICE.md): sin asustar, primero lo que pasa y después qué hacer.
7. **Pruebas** de `WeeklyCard` y del resultado de las preguntas.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 11 | Prometer que algo es seguro | D3 |
| 12 | Preguntas con texto largo que no caben al 200 % | Una pregunta corta por pantalla |
| 15 | La tarjeta compite con un aviso real | Prioridad más baja en la banda |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador: el recorrido con un «Sí» y con todo «No»; la tarjeta con un aviso del plan 004 activo (no se ve).
- Lista de `INTEGRATION.md` §4.
- Con los papás de JC: ¿entienden las preguntas sin ayuda?

## Resultado (0.12.0, 2026-12-24)

**Hecho:**
- `scam/ScamCheck.kt`: `ScamCheck.result` (un «Sí» basta; el resultado nunca dice «es seguro», D3) y `WeeklyCard.index` (cambia cada lunes, pasa por todas antes de repetir, sirve con fechas viejas). Probados en `ScamCheckTest`.
- «¿Esto es una estafa?»: una pregunta por pantalla, «Pregunta N de 5», «Sí» y «No» grandes. Con un «Sí», «Esto tiene señales de estafa…» + «Llamar a mi familiar» (si hay uno emparejado). Siempre en Ayuda, sin PIN; además, botón del inicio `scam_check` que **empieza oculto** (lo muestra el familiar).
- Tarjeta de la semana: la banda del inicio con `BannerSlot.WEEKLY_CARD` (la más baja: cualquier aviso real gana), con «Leer más» que abre la tarjeta entera. **Nace encendida** (propuesta del Abierto). Interruptor con «Así se ve» en Ajustes → Seguridad.
- 12 tarjetas en tres idiomas con su fuente en [`docs/ESTAFAS.md`](../docs/ESTAFAS.md).

**No hecho:** el plan pide de 20 a 30 tarjetas; hay 12 (las que más se ven en EE. UU.). El diseño en el kit (usa la banda y las piezas que ya existen). «Para revisar» no cambia.

**Comprobado en emulador:** la tarjeta en la banda del inicio y «Leer más»; Ayuda → «¿Esto es una estafa?» → un «No» y un «Sí» → resultado con señales.

**Las 15 reglas:** 2 (cada pantalla con Volver arriba); 6 (la tarjeta sale de la fecha, sin estado guardado); 9 (el interruptor y el botón, detrás del PIN; las preguntas, sin PIN, porque no cambian nada); 10 (nada sale del teléfono); 11 (D3, nunca «es seguro»); 12 (una pregunta corta por pantalla); 13 (el inicio no cambia al actualizar: el botón empieza oculto; la tarjeta sí aparece, ver pregunta); 14 (tres idiomas); 15 (la banda de siempre, prioridad más baja).

**Le toca a JC:**
1. Revisar las 12 tarjetas y sus fuentes (`docs/ESTAFAS.md`), y decidir si se suman más.
2. Confirmar que la tarjeta nace encendida también para quien actualiza (cambia el inicio sin que el familiar lo decida).
3. Con tus papás: ¿entienden las preguntas sin ayuda?
4. El AAB de 0.12.0 y `changelogs/12.txt`.

## Abierto

- Si la tarjeta de la semana nace encendida. Propuesta: sí, porque educa sin sonar ni enviar nada.
- Si el aviso de llamada de riesgo ofrece «¿Esto es una estafa?» después de colgar. Encaja mejor con el plan 008.
