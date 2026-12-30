# Plan 008 — Después de la llamada y la pausa del banco

**Estado: EN CURSO** (2026-12-29): el diseño en el kit espera la revisión de JC (S-CALL «Pregunta al colgar» y «Respondió que sí», S-EDU «El banco en una llamada», y las filas en Opciones → Llamadas y Apps). Antes: POR HACER, después del 003 (2026-12-25). Va después del plan 003, del que depende: necesita saber cuándo empieza y termina una llamada (`docs/ROADMAP.md`). Junta las ideas 4 (pregunta al colgar) y 5 (pausa al abrir el banco) del 2026-12-24.

## Por qué

La estafa telefónica termina en dos momentos: justo al colgar, cuando la persona ya dio un código o prometió un pago, y durante la llamada, cuando el estafador le pide que abra la app del banco. Con la app de teléfono propia (plan 003) Nonno sabe en qué momento está cada llamada, y puede preguntar o frenar justo ahí.

Pasa `SCOPE.md` por la regla 2.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | **Solo con números que no están en contactos** y que no son del familiar, favoritos ni «Siempre suena» | Propuesta del plan |
| D3 | La pausa del banco **nunca bloquea:** tiene «Volver» y, después de una espera corta, «Abrir igual» (reglas 1 y 2) | Propuesta del plan |
| D4 | La pausa del banco solo funciona al abrir el banco **desde Nonno**. No puede frenar una app abierta desde otro lado, y los textos lo dicen (regla 11) | Límite de Android |

## Cómo se integra

- **Al colgar** (llamada con un desconocido de más de 1 minuto, propuesta): una pantalla de Nonno, no una notificación suelta: «¿Te pidieron claves, códigos, dinero o tarjetas de regalo?» con «Sí» y «No».
  - «Sí» lleva a «Llama a tu familiar. Si diste una clave o un código, tu banco puede bloquearlo.» + «Llamar a mi familiar» y «Escribir a mi familiar» (mensaje prellenado).
  - «No» cierra.
- **Pausa del banco:** la pantalla de aviso que ya usan las apps de cuidado (`apps/EducationScreen.kt`), con el texto «Estás en una llamada con un número que no tienes guardado. Tu banco nunca te pide abrir la app durante una llamada.», «Volver al inicio» y, a los 15 segundos, «Abrir {banco}».
- **Ajustes:**
  - Llamadas → «Preguntar al colgar con un desconocido» (encendido cuando la app de teléfono de Nonno está activa).
  - Apps → «Apps del banco»: el familiar marca cuáles son, con la misma lista de las apps permitidas.
  - Apps → «Pausa al abrir el banco durante una llamada» (encendido si hay al menos una app del banco marcada).

## Cómo está hoy

- `apps/CarefulApp.kt` y `EducationScreen.kt`: el aviso antes de abrir Play, Facebook, el navegador, Archivos y Ajustes, sin PIN y sin bloquear.
- No hay estado de llamada: `CallScreeningService` solo ve el inicio de una llamada entrante. El plan 003 agrega la `InCallService`.

## Pasos

1. **Estado de llamada** desde la `InCallService` del plan 003: llamada activa, número, si es desconocido, duración.
2. **Pregunta al colgar:** al terminar una llamada que cumple D2, la pantalla. Si la pantalla está bloqueada, una notificación que abre lo mismo.
3. **Apps del banco:** marca en la lista de apps permitidas, guardada con ellas.
4. **Pausa:** `AppLauncher` consulta el estado de llamada antes de abrir una app del banco.
5. **Diseño en el kit** antes del código.
6. **Textos** en en, es y pt-BR.
7. **Pruebas** de la regla de cuándo se pregunta y cuándo se pausa.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 1 y 2 | Frenar a la persona cuando de verdad necesita el banco | D3 |
| 11 | Prometer que frena al banco desde cualquier lado | D4 |
| 15 | Una pregunta después de cada llamada | Solo con desconocidos y llamadas de más de 1 minuto |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador: llamada simulada con un desconocido de 2 minutos, con un contacto, con el familiar; abrir el banco durante una llamada y sin llamada.
- Lista de `INTEGRATION.md` §4.
- Con los papás de JC.

## Abierto

- La duración mínima para preguntar (propuesta: 1 minuto) y la espera de «Abrir igual» (propuesta: 15 segundos). El kit usa las dos propuestas; JC confirma al revisarlo.
