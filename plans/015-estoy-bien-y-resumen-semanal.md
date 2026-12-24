# Plan 015 — «Estoy bien» y el resumen semanal

**Estado: LISTO PARA PUBLICAR** como 0.19.0 (`versionCode` 19), 2026-12-24. Falta lo de JC (ver «Resultado»). Va después del 014 (`docs/ROADMAP.md`). Es la idea 20 del 2026-12-24 (las dos estaban en v1.1).

## Por qué

El familiar que vive lejos quiere saber, sin llamar todos los días, que la persona está bien, y cada tanto cómo van las llamadas raras. Sin servidor, el teléfono puede preparar el mensaje y la persona lo envía con un toque.

Pasa `SCOPE.md` por la regla 1.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | **La persona toca Enviar.** Nonno prepara el mensaje por WhatsApp o SMS; nunca lo envía solo (regla 10) | `DECISIONS.md`, 2026-12-03 |
| D3 | **El resumen lleva solo conteos**, nunca números de teléfono (`DECISIONS.md`, 2026-12-03, resumen semanal) | `DECISIONS.md` |
| D4 | Nace apagado: envía algo, y eso lo decide el familiar con la persona (`INTEGRATION.md`, valores por defecto) | `INTEGRATION.md` |

## Cómo se integra

- **«Estoy bien»:** a la hora elegida, una notificación y la banda del inicio con la prioridad de la entrega: «¿Le avisas a Ana que estás bien?» + «Avisar a Ana». Un toque abre WhatsApp o Mensajes con «Estoy bien. (Nonno)» y la persona toca Enviar.
- **Resumen semanal:** el lunes, lo mismo con «Esta semana: 3 llamadas de números que no tienes guardados, 1 con señales de estafa, 0 apps nuevas.»
- **Ajustes → Familia y PIN:** «Aviso diario "estoy bien"» (apagado, con la hora en `ChoiceCards`) y «Resumen semanal» (apagado). Solo con un familiar emparejado.

## Cómo está hoy

- `family/PhoneStatus.kt` y `MessageIntents.kt`: el mensaje de estado prellenado que la persona envía desde Familia.
- `callscreening/ScreenedCallLog.kt` y el registro de silenciadas: de ahí salen los conteos.

## Pasos

1. **Conteos semanales** en un store local (por nivel, silenciadas, rechazadas, apps nuevas), sin números.
2. **Constructor de mensajes** puro y probado, junto a `PhoneStatusMessage`.
3. **Recordatorio** con alarma inexacta, como la entrega.
4. **Banda y notificación** con `HomeBanner` (plan 018).
5. **Ajustes** como arriba.
6. **Diseño en el kit** antes del código.
7. **Textos** en en, es y pt-BR. `PRIVACY.md`: qué lleva cada mensaje.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 10 | Mandar algo sin que la persona lo decida | D2 |
| 10 | Números de teléfono en el resumen | D3 y una prueba que lo verifica |
| 15 | Un aviso diario que molesta | D4; si la persona no lo toca, se va solo a las 2 horas |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador: el aviso a la hora elegida, el mensaje en WhatsApp y en Mensajes, el resumen con conteos.
- Lista de `INTEGRATION.md` §4.
- Con los papás de JC: una semana con «estoy bien» encendido.

## Resultado (0.19.0, 2026-12-24)

**Hecho:**
- `checkin/CheckInRules.kt`, puro y probado (`CheckInRulesTest`): conteos por semana ISO (la semana nueva empieza de cero y guarda la anterior), la semana pasada para el resumen, la banda diaria (dos horas desde la hora elegida, hasta que se envía), el resumen solo el lunes, la próxima alarma, y conteos rotos que se descartan.
- `CheckInStore`: la hora (o apagado), el resumen, lo enviado hoy y esta semana, y los conteos. **Solo conteos, nunca un número** (D3): el filtro de llamadas suma llamadas de números no guardados, con señales de estafa (naranja o rojo) y silenciadas o rechazadas, después de que el teléfono ya suena; la cuarentena suma apps nuevas.
- Recordatorio con las dos alarmas inexactas del plan 010; se reprograma al arrancar, al reiniciar y al cambiar la hora. Notificación que se va sola a las 2 horas.
- La banda del inicio (prioridad de «Estoy bien»): «¿Le avisas a tu familiar que estás bien?» + «Avisar a mi familiar», que abre la pantalla de enviar con «Estoy bien. (Nonno)»; la persona toca Enviar (D2). El lunes, después, «¿Le mandas a tu familiar el resumen de la semana?» con los conteos. Solo con un familiar emparejado.
- Ajustes → Familia: «Aviso diario "estoy bien"» (No, 9, 12, 18 o 20, en el formato de hora del teléfono) y «Resumen semanal», los dos apagados (D4), con «Así se ve». Las opciones del catálogo aceptan ahora un texto con valor (`FeatureOption.text`).
- `PRIVACY.md`: qué lleva cada mensaje.

**Decidido al hacerlo:** el resumen comparte la banda del aviso diario (una sola prioridad en el catálogo) y sale a la hora del aviso, o a las 10 si el aviso está apagado. El familiar no tiene nombre guardado en Nonno, así que el botón dice «Avisar a mi familiar», no «Avisar a Ana».

**No hecho:** el diseño en el kit.

**Comprobado en emulador** (con un familiar de prueba y la hora en 18): a las 18:00 sale la banda; «Avisar a mi familiar» abre la pantalla de enviar con «Estoy bien. (Nonno)»; al volver, la banda ya no está.

**Las 15 reglas:** 6 (conteos rotos = cero; hora rota = apagado); 9 (detrás del PIN); 10 (D2 y D3; nada sale sin que la persona toque Enviar); 13 (se reprograma al arrancar); 14 (tres idiomas, con plurales); 15 (apagados; la banda se va sola a las 2 horas).

**Le toca a JC:**
1. Una semana con «estoy bien» encendido en el teléfono de tus papás.
2. El AAB de 0.19.0 y `changelogs/19.txt`; la página de privacidad en cocuylabs.xyz.

