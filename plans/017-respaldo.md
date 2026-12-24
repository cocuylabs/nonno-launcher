# Plan 017 — Respaldo de la configuración

**Estado: POR HACER.** Va al final de la lista (`docs/ROADMAP.md`). Es la idea 21 del 2026-12-24 (estaba en v1.1, `DECISIONS.md`, 2026-12-03).

## Por qué

Cuando la persona cambia de teléfono, o hay que borrar los datos de Nonno, se pierde todo: el inicio, las apps permitidas, los números, los favoritos, los recordatorios. Rehacerlo pide al familiar en persona. Un archivo de respaldo cifrado, que se guarda donde el familiar elija, lo resuelve sin servidor.

Pasa `SCOPE.md` por la regla 1.

## Decisiones

| # | Decisión | Fuente |
| --- | --- | --- |
| D1 | Entra, con una UI integrada y fácil de configurar | JC, 2026-12-24 |
| D2 | **El archivo sale del teléfono solo si el familiar elige dónde guardarlo** (el selector de archivos de Android), y va cifrado (regla 10) | Propuesta del plan |
| D3 | **El PIN no va en el respaldo.** En el teléfono nuevo se elige otra vez | Propuesta del plan |

## Cómo se integra

- **Ajustes → Este teléfono → «Respaldo»:** «Guardar un respaldo» (elige dónde, muestra un código de 8 para abrirlo, en el mismo «papel» que el código de recuperación) y «Restaurar un respaldo» (elige el archivo, pide el código, muestra qué se va a cambiar y pide confirmación; regla 8).
- **Asistente (plan 005):** en un teléfono nuevo, el primer paso pregunta «¿Tienes un respaldo de Nonno?».

## Cómo está hoy

- `AndroidManifest.xml`: `allowBackup="false"`, con reglas de respaldo propias. Nada se respalda hoy.
- Cada store usa sus propias `SharedPreferences` privadas.

## Pasos

1. **Qué entra:** inicio y botones, apps permitidas, números silenciados y rechazados, «Siempre suena», favoritos, recordatorios, palabra secreta, ajustes. **No entra:** el PIN, el código de recuperación ni el secreto del emparejamiento (se empareja otra vez).
2. **Formato** con versión, para que un respaldo viejo se lea en una versión nueva (regla 13). Cifrado con una clave derivada del código de 8.
3. **Guardar y restaurar** con `ACTION_CREATE_DOCUMENT` y `ACTION_OPEN_DOCUMENT`, sin permisos nuevos.
4. **Pantallas** sobre `NonnoForm`, con `PaperCode` para el código.
5. **Diseño en el kit** antes del código.
6. **Textos** en en, es y pt-BR. `PRIVACY.md`: qué lleva el respaldo y que solo sale si el familiar lo guarda fuera.
7. **Pruebas:** guardar y restaurar, código equivocado, archivo corrupto o de otra versión.

## Reglas en riesgo

| Regla | Riesgo | Cómo se evita |
| --- | --- | --- |
| 10 | Datos que salen del teléfono | D2: cifrado y solo donde el familiar elige |
| 6 y 13 | Un respaldo corrupto o viejo rompe Nonno | Se valida todo antes de aplicar; si falla, no cambia nada |
| 9 | Restaurar sin el familiar | Detrás del PIN y con el código del respaldo |

## Verificación

- Pruebas, lint y los release de los dos sabores.
- En emulador: guardar, borrar los datos, restaurar; restaurar en otro emulador.
- Lista de `INTEGRATION.md` §4.
