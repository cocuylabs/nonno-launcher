# Plan 010 — Recordatorios de medicamentos

**Estado: LISTO PARA PUBLICAR** como 0.15.0 (`versionCode` 15), 2026-12-24. Falta lo de JC (ver «Resultado»). Va después del 009 (`docs/ROADMAP.md`). Es la idea 13 del 2026-12-24 (estaba en v1.1).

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

## Resultado (0.15.0, 2026-12-24)

**Hecho:**
- `medicine/MedicineSchedule.kt`, puro y probado (`MedicineScheduleTest`): qué toca ahora (desde la hora y durante una hora, sin lo marcado), la próxima alarma, los días, una toma de las 23:30 que sigue después de medianoche, la hora que el cambio de horario se salta (sale una hora después), limpiar marcas viejas, y leer lo guardado descartando lo roto.
- `MedicineStore`: hasta 12 recordatorios con nombre, horas y días, y las marcas de «Ya la tomé» de hoy y ayer. Solo en el teléfono (D3).
- Alarmas sin el permiso de alarmas exactas: una con ventana de 10 minutos y otra permitida en reposo. **Encontrado en emulador:** la de reposo sola tiene una ventana de hasta una hora, y el aviso habría llegado cuando la banda ya se había ido. Las dos avisan una sola vez. Se reprograman al arrancar, al reiniciar y al cambiar la hora o la zona.
- Banda del inicio con prioridad 3: «Es hora de {nombre}» + «Ya la tomé». Se va sola después de una hora. Notificación a la hora, que abre el inicio y se borra sola en una hora.
- Ajustes → Este teléfono → Medicamentos: la lista, «Agregar un recordatorio» (nombre con sus palabras, horas comunes como interruptores, todos los días o algunos), y quitar **con confirmación** (`ConfirmRemove`, pieza nueva de `ui/`; ahora también la usa Favoritos, que se había quedado sin confirmación en 0.11.0).

**No hecho:** «Otra hora» (solo las horas comunes 7, 8, 12, 14, 18, 20 y 22); «Ya la tomé» dentro de la notificación; el Abierto (que el estado del teléfono diga si se marcó). El diseño en el kit.

**Comprobado en emulador:** la banda con un recordatorio de hace 5 minutos (le gana a la tarjeta de la semana); «Ya la tomé» la quita; las dos alarmas en `dumpsys alarm`; el receptor muestra la notificación una sola vez.

**Las 15 reglas:** 6 (lo guardado roto se descarta); 8 (quitar pide confirmación); 9 (todo detrás del PIN; la persona solo marca «Ya la tomé»); 10 (dato de salud solo en el teléfono; `PRIVACY.md`); 11 (D4: «Nonno recuerda; no puede saber si se tomó»); 13 (se reprograma al arrancar y al reiniciar); 14 (tres idiomas); 15 (prioridad 3, debajo de sin señal y silencio).

**Le toca a JC:**
1. Una semana con un recordatorio real en el teléfono de tus papás (¿llega a tiempo con el teléfono en reposo?).
2. Decidir si hace falta «Otra hora».
3. El AAB de 0.15.0 y `changelogs/15.txt`; la página de privacidad en cocuylabs.xyz.

## Abierto

- Si el familiar puede pedir que el estado del teléfono (o el «estoy bien» del plan 015) diga si se marcó «Ya la tomé». Propuesta: sí, apagado, y solo «sí o no», sin el nombre del medicamento.
