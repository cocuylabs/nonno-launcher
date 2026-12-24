# Plan 006 — «¿Esto es una estafa?» y la tarjeta de la semana

**Estado: POR HACER.** Va quinto, después del 002 (`docs/ROADMAP.md`). Junta las ideas 7 (¿esto es una estafa?) y 9 (tarjeta de la semana) del 2026-12-24.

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

## Abierto

- Si la tarjeta de la semana nace encendida. Propuesta: sí, porque educa sin sonar ni enviar nada.
- Si el aviso de llamada de riesgo ofrece «¿Esto es una estafa?» después de colgar. Encaja mejor con el plan 008.
