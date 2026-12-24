# Plan 010 — Recordatorios de medicamentos

**Estado: POR HACER.** Va después del 009 (`docs/ROADMAP.md`). Es la idea 13 del 2026-12-24 (estaba en v1.1).

## Por qué

Olvidar o repetir una pastilla es de los riesgos diarios más comunes de una persona mayor. Las apps de recordatorios están llenas de pantallas y cuentas. Nonno puede hacerlo con lo que ya tiene: un aviso grande en el inicio y una notificación, y el familiar lo configura una vez.

Pasa `SCOPE.md` por la regla 1 y la 2.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | **Los crea el familiar, con PIN**, con palabras de la persona («la pastilla de la presión», no el nombre químico) | Propuesta del plan |
| D3 | **Nada sale del teléfono.** Es un dato de salud: se guarda solo en el teléfono y no entra en el estado del teléfono salvo que el familiar lo active (regla 10) | Propuesta del plan |
| D4 | Nonno avisa; no sabe si la persona la tomó. «Ya la tomé» es lo que la persona dice, y los textos no prometen más (regla 11) | Propuesta del plan |

## Cómo se integra

- **Inicio:** cuando toca, la banda del inicio con prioridad 3 (`INTEGRATION.md` §1): «Es hora de la pastilla de la presión.» + «Ya la tomé». Si no se toca, queda hasta la hora siguiente y después sale sola.
- **Notificación** a la hora, que abre el inicio. Con la pantalla bloqueada, la notificación es lo único que se ve.
- **Ajustes → Este teléfono → «Medicamentos»:** la lista; «Agregar» pide el nombre (texto corto), la hora o las horas (`ChoiceCards` con horas comunes y «Otra hora») y los días (todos los días o algunos). Quitar con confirmación (regla 8).

## Cómo está hoy

- `delivery/DeliveryWindowStore.kt` programa alarmas con `setAndAllowWhileIdle` (inexactas, sin el permiso de alarmas exactas) y `DeliveryAlarmReceiver` las vuelve a programar al reiniciar. Es el patrón a seguir.

## Pasos

1. **Store** (`MedicineStore`): recordatorios con nombre, horas y días; un registro corto de «Ya la tomé» por día. Tolera valores corruptos (regla 6) y sobrevive a una actualización (regla 13).
2. **Alarmas** inexactas con una ventana de pocos minutos, sin pedir `SCHEDULE_EXACT_ALARM` (Play lo limita). Se reprograman al reiniciar y al cambiar de hora.
3. **Banda y notificación** con `HomeBanner` (plan 018) y el canal de notificaciones de Nonno.
4. **Ajustes** como arriba.
5. **Diseño en el kit** antes del código.
6. **Textos** en en, es y pt-BR. `PRIVACY.md`: Nonno guarda los recordatorios en el teléfono.
7. **Pruebas:** cuál toca ahora, días, cambio de horario de verano, reinicio.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 10 | Un dato de salud que sale del teléfono | D3 |
| 11 | Prometer que la persona no va a olvidar | D4 |
| 13 | Perder los recordatorios al actualizar o reiniciar | Store y reprogramación al arrancar |
| 15 | La banda del medicamento tapa un problema del teléfono | Prioridad 3: debajo de sin señal y silencio |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador: un recordatorio que suena con el teléfono en reposo (`adb shell dumpsys deviceidle force-idle`), después de reiniciar y al cambiar la hora.
- Lista de `INTEGRATION.md` §4.
- Con los papás de JC: una semana con un recordatorio real.

## Abierto

- Si el familiar puede pedir que el estado del teléfono (o el «estoy bien» del plan 015) diga si se marcó «Ya la tomé». Propuesta: sí, apagado, y solo «sí o no», sin el nombre del medicamento.
